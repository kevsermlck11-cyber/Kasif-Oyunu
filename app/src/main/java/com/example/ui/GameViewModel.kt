package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameProgressRepository
import com.example.data.SavedGameProgress
import com.example.data.WorldMapData
import com.example.data.initialDiscoveredCoords
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.MapTile
import com.example.model.Quest
import com.example.tts.TurkishTtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GameOverlay {
    data object None : GameOverlay
    data object ParchmentMap : GameOverlay
    data object ExplorerBag : GameOverlay
    data class QuestInspector(val quest: Quest) : GameOverlay
    data object TreasureVictory : GameOverlay
}

data class FeedbackMessage(
    val text: String,
    val isPositive: Boolean
)

data class GameUiState(
    val isInitialized: Boolean = false,
    val isOnWelcomeScreen: Boolean = true,
    val hasSavedAdventure: Boolean = false,
    val worldGrid: List<List<MapTile>> = WorldMapData.createWorldGrid(),
    val playerX: Int = WorldMapData.START_X,
    val playerY: Int = WorldMapData.START_Y,
    val lastMoveDirection: Direction = Direction.KUZEY,
    val discoveredCoords: Set<Pair<Int, Int>> = initialDiscoveredCoords(),
    val completedQuestIds: Set<String> = emptySet(),
    val treasureFound: Boolean = false,
    val totalStars: Int = 0,
    val ttsEnabled: Boolean = true,
    val activeOverlay: GameOverlay = GameOverlay.None,
    val feedback: FeedbackMessage? = null
) {
    val currentTile: MapTile
        get() = worldGrid[playerY][playerX]

    val mainQuests: List<Quest>
        get() = WorldMapData.quests.filter { it.isMainStory }.sortedBy { it.stageOrder }

    val freeQuests: List<Quest>
        get() = WorldMapData.quests.filter { !it.isMainStory }

    val completedMainCount: Int
        get() = mainQuests.count { it.id in completedQuestIds }

    val completedFreeCount: Int
        get() = freeQuests.count { it.id in completedQuestIds }

    val nextMainTargetCoord: Pair<Int, Int>?
        get() {
            val nextQuest = mainQuests.firstOrNull { it.id !in completedQuestIds }
            return when {
                nextQuest != null -> nextQuest.tileX to nextQuest.tileY
                !treasureFound -> WorldMapData.TREASURE_X to WorldMapData.TREASURE_Y
                else -> null
            }
        }

    val currentObjectiveText: String
        get() {
            val nextQuest = mainQuests.firstOrNull { it.id !in completedQuestIds }
            return when {
                nextQuest != null -> {
                    val dirHint = WorldMapData.getRelativeDirectionHint(
                        playerX,
                        playerY,
                        nextQuest.tileX,
                        nextQuest.tileY
                    )
                    "Ana Görev: ${nextQuest.title} ($dirHint)"
                }
                !treasureFound -> {
                    val dirHint = WorldMapData.getRelativeDirectionHint(
                        playerX,
                        playerY,
                        WorldMapData.TREASURE_X,
                        WorldMapData.TREASURE_Y
                    )
                    "Büyük Hazine Sandığı ($dirHint)"
                }
                else -> "Hazine Bulundu! Serbest görevlerle adayı keşfet ($completedFreeCount/${freeQuests.size})"
            }
        }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameProgressRepository(application)
    private val ttsManager = TurkishTtsManager(application)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            _uiState.update { state ->
                state.copy(
                    isInitialized = true,
                    hasSavedAdventure = saved.hasStarted,
                    playerX = saved.playerX,
                    playerY = saved.playerY,
                    discoveredCoords = saved.discoveredCoords,
                    completedQuestIds = saved.completedQuestIds,
                    treasureFound = saved.treasureFound,
                    totalStars = saved.totalStars,
                    ttsEnabled = saved.ttsEnabled
                )
            }
        }
    }

    fun startNewAdventure() {
        val currentTts = _uiState.value.ttsEnabled
        val initialCoords = initialDiscoveredCoords()
        _uiState.update { state ->
            state.copy(
                isOnWelcomeScreen = false,
                hasSavedAdventure = true,
                playerX = WorldMapData.START_X,
                playerY = WorldMapData.START_Y,
                discoveredCoords = initialCoords,
                completedQuestIds = emptySet(),
                treasureFound = false,
                totalStars = 0,
                activeOverlay = GameOverlay.None,
                feedback = FeedbackMessage(
                    text = "Pıtır: 'Haritana dokunarak ilk hedefin Kuzey'de olduğunu görebilirsin!'",
                    isPositive = true
                )
            )
        }
        viewModelScope.launch {
            repository.resetProgress(keepTts = currentTts)
        }
        speakIfEnabled("Maceramız başlıyor! Sağdaki haritaya dokunup ilk doğa ipucunun hangi yönde olduğuna bakalım.")
    }

    fun continueAdventure() {
        _uiState.update { state ->
            state.copy(
                isOnWelcomeScreen = false,
                activeOverlay = GameOverlay.None
            )
        }
        speakIfEnabled(_uiState.value.currentObjectiveText)
    }

    fun movePlayer(direction: Direction) {
        val current = _uiState.value
        val nextX = current.playerX + direction.dx
        val nextY = current.playerY + direction.dy

        if (nextX !in 0 until WorldMapData.GRID_SIZE || nextY !in 0 until WorldMapData.GRID_SIZE) {
            val edgeMessage = "Pıtır: '${direction.turkishName} ucuna ulaştık! Ada sınırının dışına çıkamayız.'"
            _uiState.update { it.copy(feedback = FeedbackMessage(edgeMessage, isPositive = false)) }
            speakIfEnabled(edgeMessage)
            return
        }

        val targetTile = current.worldGrid[nextY][nextX]
        if (!targetTile.isWalkable) {
            val waterMessage = "Pıtır: '${direction.turkishName} tarafında derin su var! Başka bir yoldan dolaşalım.'"
            _uiState.update { it.copy(feedback = FeedbackMessage(waterMessage, isPositive = false)) }
            speakIfEnabled(waterMessage)
            return
        }

        val newlyDiscovered = revealSurroundingTiles(nextX, nextY, current.discoveredCoords)
        val tileQuest = targetTile.questId?.let { WorldMapData.questById[it] }

        var nextOverlay: GameOverlay = GameOverlay.None
        var newFeedback: FeedbackMessage? = null
        var updatedTreasureFound = current.treasureFound
        var updatedStars = current.totalStars

        if (targetTile.landmark == LandmarkType.TREASURE_CHEST) {
            if (current.completedMainCount >= current.mainQuests.size) {
                if (!current.treasureFound) {
                    updatedTreasureFound = true
                    updatedStars += 5
                }
                nextOverlay = GameOverlay.TreasureVictory
                speakIfEnabled("Yaşasın! Büyük Hazine Sandığı'nı buldun!")
            } else {
                val missingCount = current.mainQuests.size - current.completedMainCount
                val lockMsg = "Pıtır: 'Hazine sandığı burada ama kilitli! Açmak için $missingCount ana doğa ipucunu daha çözmeliyiz.'"
                newFeedback = FeedbackMessage(lockMsg, isPositive = false)
                speakIfEnabled(lockMsg)
            }
        } else if (tileQuest != null && tileQuest.id !in current.completedQuestIds) {
            nextOverlay = GameOverlay.QuestInspector(tileQuest)
            speakIfEnabled(tileQuest.storyIntro)
        } else if (tileQuest != null) {
            newFeedback = FeedbackMessage(
                text = "Pıtır: '${tileQuest.title} görevini zaten tamamladın. İstersen tekrar inceleyebilirsin!'",
                isPositive = true
            )
        } else {
            val stepHint = "Kaşif Efe ${direction.turkishName} yönüne 1 adım ilerledi (${targetTile.title})."
            newFeedback = FeedbackMessage(stepHint, isPositive = true)
        }

        _uiState.update { state ->
            state.copy(
                playerX = nextX,
                playerY = nextY,
                lastMoveDirection = direction,
                discoveredCoords = newlyDiscovered,
                treasureFound = updatedTreasureFound,
                totalStars = updatedStars,
                activeOverlay = nextOverlay,
                feedback = newFeedback
            )
        }
        persistCurrentState()
    }

    fun moveToAdjacentTile(targetX: Int, targetY: Int) {
        val current = _uiState.value
        val dx = targetX - current.playerX
        val dy = targetY - current.playerY
        val direction = Direction.entries.firstOrNull { it.dx == dx && it.dy == dy }
        if (direction != null) {
            movePlayer(direction)
        }
    }

    fun openMapOverlay() {
        _uiState.update { it.copy(activeOverlay = GameOverlay.ParchmentMap) }
        speakIfEnabled(_uiState.value.currentObjectiveText)
    }

    fun openBagOverlay() {
        _uiState.update { it.copy(activeOverlay = GameOverlay.ExplorerBag) }
    }

    fun openCurrentTileInspector() {
        val current = _uiState.value
        val tile = current.currentTile
        if (tile.landmark == LandmarkType.TREASURE_CHEST && current.completedMainCount >= current.mainQuests.size) {
            _uiState.update { it.copy(activeOverlay = GameOverlay.TreasureVictory) }
            return
        }
        val quest = tile.questId?.let { WorldMapData.questById[it] }
        if (quest != null) {
            _uiState.update { it.copy(activeOverlay = GameOverlay.QuestInspector(quest)) }
            speakIfEnabled(quest.storyIntro)
        }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(activeOverlay = GameOverlay.None) }
    }

    fun submitQuestDirection(quest: Quest, chosenDirection: Direction): Boolean {
        val isCorrect = chosenDirection == quest.correctDirection
        if (isCorrect) {
            val current = _uiState.value
            val alreadyCompleted = quest.id in current.completedQuestIds
            val updatedCompleted = current.completedQuestIds + quest.id
            val updatedStars = if (alreadyCompleted) current.totalStars else current.totalStars + quest.rewardStars

            _uiState.update { state ->
                state.copy(
                    completedQuestIds = updatedCompleted,
                    totalStars = updatedStars,
                    feedback = FeedbackMessage(
                        text = "${quest.successMessage} ${quest.nextMapClue}",
                        isPositive = true
                    )
                )
            }
            persistCurrentState()
            speakIfEnabled("${quest.successMessage} ${quest.nextMapClue}")
        } else {
            speakIfEnabled("Tekrar doğa ipucuna bakalım. ${quest.natureLesson}")
        }
        return isCorrect
    }

    fun toggleTts() {
        val nextEnabled = !_uiState.value.ttsEnabled
        _uiState.update { it.copy(ttsEnabled = nextEnabled) }
        if (!nextEnabled) {
            ttsManager.stop()
        } else {
            ttsManager.speak("Sesli okuma açıldı.")
        }
        persistCurrentState()
    }

    fun speakText(text: String) {
        if (_uiState.value.ttsEnabled) {
            ttsManager.speak(text)
        }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedback = null) }
    }

    fun returnToWelcome() {
        ttsManager.stop()
        _uiState.update { it.copy(isOnWelcomeScreen = true, activeOverlay = GameOverlay.None) }
    }

    private fun speakIfEnabled(text: String) {
        if (_uiState.value.ttsEnabled) {
            ttsManager.speak(text)
        }
    }

    private fun revealSurroundingTiles(
        centerX: Int,
        centerY: Int,
        existing: Set<Pair<Int, Int>>
    ): Set<Pair<Int, Int>> {
        val next = existing.toMutableSet()
        for (dy in -1..1) {
            for (dx in -1..1) {
                val nx = centerX + dx
                val ny = centerY + dy
                if (nx in 0 until WorldMapData.GRID_SIZE && ny in 0 until WorldMapData.GRID_SIZE) {
                    next.add(nx to ny)
                }
            }
        }
        return next
    }

    private fun persistCurrentState() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.saveProgress(
                SavedGameProgress(
                    hasStarted = state.hasSavedAdventure,
                    playerX = state.playerX,
                    playerY = state.playerY,
                    discoveredCoords = state.discoveredCoords,
                    completedQuestIds = state.completedQuestIds,
                    treasureFound = state.treasureFound,
                    totalStars = state.totalStars,
                    ttsEnabled = state.ttsEnabled
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
