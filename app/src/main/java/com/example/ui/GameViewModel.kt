package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameProgressRepository
import com.example.data.SavedGameProgress
import com.example.data.WorldMapData
import com.example.model.BiomeType
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.Quest
import com.example.model.WorldLandmark
import com.example.tts.TurkishTtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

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
    val posX: Float = WorldMapData.START_X,
    val posY: Float = WorldMapData.START_Y,
    val walkTarget: Pair<Float, Float>? = null,
    val facingDirection: Direction = Direction.KUZEY,
    val trailPoints: List<Pair<Float, Float>> = listOf(WorldMapData.START_X to WorldMapData.START_Y),
    val completedQuestIds: Set<String> = emptySet(),
    val treasureFound: Boolean = false,
    val totalStars: Int = 0,
    val ttsEnabled: Boolean = true,
    val activeOverlay: GameOverlay = GameOverlay.None,
    val feedback: FeedbackMessage? = null,
    val lastTriggeredLandmarkId: String? = null
) {
    val currentBiome: BiomeType
        get() = WorldMapData.describeBiomeAt(posX, posY)

    val nearbyLandmark: WorldLandmark?
        get() = WorldMapData.findNearestLandmark(posX, posY)

    val mainQuests: List<Quest>
        get() = WorldMapData.quests.filter { it.isMainStory }.sortedBy { it.stageOrder }

    val freeQuests: List<Quest>
        get() = WorldMapData.quests.filter { !it.isMainStory }

    val completedMainCount: Int
        get() = mainQuests.count { it.id in completedQuestIds }

    val completedFreeCount: Int
        get() = freeQuests.count { it.id in completedQuestIds }

    val nextMainTargetCoord: Pair<Float, Float>?
        get() {
            val nextQuest = mainQuests.firstOrNull { it.id !in completedQuestIds }
            return when {
                nextQuest != null -> nextQuest.posX to nextQuest.posY
                !treasureFound -> WorldMapData.TREASURE_X to WorldMapData.TREASURE_Y
                else -> null
            }
        }

    val currentLocationLabel: String
        get() = nearbyLandmark?.title ?: currentBiome.displayName

    val currentObjectiveText: String
        get() {
            val nextQuest = mainQuests.firstOrNull { it.id !in completedQuestIds }
            return when {
                nextQuest != null -> {
                    val dirHint = WorldMapData.getRelativeDirectionHint(
                        posX,
                        posY,
                        nextQuest.posX,
                        nextQuest.posY
                    )
                    "Ana Görev: ${nextQuest.title} ($dirHint)"
                }
                !treasureFound -> {
                    val dirHint = WorldMapData.getRelativeDirectionHint(
                        posX,
                        posY,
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

    private var lastPersistMillis: Long = 0L

    init {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            _uiState.update { state ->
                state.copy(
                    isInitialized = true,
                    hasSavedAdventure = saved.hasStarted,
                    posX = saved.posX,
                    posY = saved.posY,
                    trailPoints = saved.trailPoints,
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
        val startTrail = listOf(WorldMapData.START_X to WorldMapData.START_Y)
        _uiState.update { state ->
            state.copy(
                isOnWelcomeScreen = false,
                hasSavedAdventure = true,
                posX = WorldMapData.START_X,
                posY = WorldMapData.START_Y,
                walkTarget = null,
                facingDirection = Direction.KUZEY,
                trailPoints = startTrail,
                completedQuestIds = emptySet(),
                treasureFound = false,
                totalStars = 0,
                activeOverlay = GameOverlay.None,
                lastTriggeredLandmarkId = null,
                feedback = FeedbackMessage(
                    text = "Pıtır: 'Doğada yürümek için okları basılı tut veya patikaya dokun! Haritana da ara ara bakabilirsin.'",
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
                walkTarget = null,
                activeOverlay = GameOverlay.None
            )
        }
        speakIfEnabled(_uiState.value.currentObjectiveText)
    }

    fun setWalkTarget(targetX: Float, targetY: Float) {
        val clampedX = targetX.coerceIn(0.08f, 0.92f)
        val clampedY = targetY.coerceIn(0.08f, 0.92f)
        _uiState.update { it.copy(walkTarget = clampedX to clampedY) }
    }

    fun clearWalkTarget() {
        _uiState.update { it.copy(walkTarget = null) }
    }

    fun stepInDirection(direction: Direction, stepSize: Float = 0.028f) {
        moveByDelta(direction.dx * stepSize, direction.dy * stepSize, direction)
    }

    fun stepTowardWalkTarget(stepSize: Float = 0.015f) {
        val current = _uiState.value
        val target = current.walkTarget ?: return
        val dx = target.first - current.posX
        val dy = target.second - current.posY
        val distance = hypot(dx, dy)
        if (distance <= stepSize) {
            _uiState.update { it.copy(walkTarget = null) }
            return
        }
        val dominantDir = if (abs(dx) > abs(dy)) {
            if (dx > 0f) Direction.DOGU else Direction.BATI
        } else {
            if (dy < 0f) Direction.KUZEY else Direction.GUNEY
        }
        val moved = moveByDelta(
            deltaX = (dx / distance) * stepSize,
            deltaY = (dy / distance) * stepSize,
            direction = dominantDir
        )
        if (!moved) {
            _uiState.update { it.copy(walkTarget = null) }
        }
    }

    private fun moveByDelta(deltaX: Float, deltaY: Float, direction: Direction): Boolean {
        val current = _uiState.value
        if (current.activeOverlay != GameOverlay.None) return false

        val candidateX = (current.posX + deltaX).coerceIn(0.08f, 0.92f)
        val candidateY = (current.posY + deltaY).coerceIn(0.08f, 0.92f)

        // Allow sliding smoothly along X or Y if hitting diagonal water edge
        val nextCoord: Pair<Float, Float>? = when {
            WorldMapData.isPointWalkable(candidateX, candidateY) -> candidateX to candidateY
            WorldMapData.isPointWalkable(candidateX, current.posY) -> candidateX to current.posY
            WorldMapData.isPointWalkable(current.posX, candidateY) -> current.posX to candidateY
            else -> null
        }

        if (nextCoord == null) {
            val waterMsg = "Pıtır: '${direction.turkishName} tarafında derin su var! Kıyıdan veya patikadan dolaşalım.'"
            _uiState.update {
                it.copy(
                    facingDirection = direction,
                    walkTarget = null,
                    feedback = FeedbackMessage(waterMsg, isPositive = false)
                )
            }
            return false
        }

        val (nx, ny) = nextCoord
        val lastTrail = current.trailPoints.lastOrNull()
        val updatedTrail = if (lastTrail == null || hypot(nx - lastTrail.first, ny - lastTrail.second) >= 0.025f) {
            (current.trailPoints + (nx to ny)).takeLast(120)
        } else {
            current.trailPoints
        }

        val nearby = WorldMapData.findNearestLandmark(nx, ny)
        val quest = nearby?.questId?.let { WorldMapData.questById[it] }

        var nextOverlay: GameOverlay = GameOverlay.None
        var newFeedback: FeedbackMessage? = current.feedback
        var updatedTreasureFound = current.treasureFound
        var updatedStars = current.totalStars
        var updatedLastTrigger = current.lastTriggeredLandmarkId
        var nextWalkTarget = current.walkTarget

        if (nearby == null) {
            updatedLastTrigger = null
            if (current.feedback?.isPositive == false) {
                newFeedback = null
            }
        } else if (nearby.id != current.lastTriggeredLandmarkId) {
            updatedLastTrigger = nearby.id
            if (nearby.landmarkType == LandmarkType.TREASURE_CHEST) {
                if (current.completedMainCount >= current.mainQuests.size) {
                    if (!current.treasureFound) {
                        updatedTreasureFound = true
                        updatedStars += 5
                    }
                    nextWalkTarget = null
                    nextOverlay = GameOverlay.TreasureVictory
                    speakIfEnabled("Yaşasın! Büyük Hazine Sandığı'nı buldun!")
                } else {
                    val missing = current.mainQuests.size - current.completedMainCount
                    val lockMsg = "Pıtır: 'Hazine sandığı burada ama kilitli! Açmak için $missing ana doğa ipucunu daha çözmeliyiz.'"
                    newFeedback = FeedbackMessage(lockMsg, isPositive = false)
                    speakIfEnabled(lockMsg)
                }
            } else if (quest != null && quest.id !in current.completedQuestIds) {
                nextWalkTarget = null
                nextOverlay = GameOverlay.QuestInspector(quest)
                speakIfEnabled(quest.storyIntro)
            } else if (quest != null) {
                newFeedback = FeedbackMessage(
                    text = "Pıtır: '${quest.title} görevini tamamladın. İstersen tekrar inceleyebilirsin!'",
                    isPositive = true
                )
            }
        }

        _uiState.update { state ->
            state.copy(
                posX = nx,
                posY = ny,
                facingDirection = direction,
                trailPoints = updatedTrail,
                treasureFound = updatedTreasureFound,
                totalStars = updatedStars,
                activeOverlay = nextOverlay,
                feedback = newFeedback,
                lastTriggeredLandmarkId = updatedLastTrigger,
                walkTarget = nextWalkTarget
            )
        }

        val now = System.currentTimeMillis()
        if (nextOverlay != GameOverlay.None || now - lastPersistMillis > 600L) {
            lastPersistMillis = now
            persistCurrentState()
        }
        return true
    }

    fun openMapOverlay() {
        _uiState.update { it.copy(walkTarget = null, activeOverlay = GameOverlay.ParchmentMap) }
        speakIfEnabled(_uiState.value.currentObjectiveText)
    }

    fun openBagOverlay() {
        _uiState.update { it.copy(walkTarget = null, activeOverlay = GameOverlay.ExplorerBag) }
    }

    fun openCurrentLandmarkInspector() {
        val current = _uiState.value
        val nearby = current.nearbyLandmark ?: return
        if (nearby.landmarkType == LandmarkType.TREASURE_CHEST &&
            current.completedMainCount >= current.mainQuests.size
        ) {
            _uiState.update { it.copy(walkTarget = null, activeOverlay = GameOverlay.TreasureVictory) }
            return
        }
        val quest = nearby.questId?.let { WorldMapData.questById[it] } ?: return
        _uiState.update { it.copy(walkTarget = null, activeOverlay = GameOverlay.QuestInspector(quest)) }
        speakIfEnabled(quest.storyIntro)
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
        persistCurrentState()
        _uiState.update {
            it.copy(
                isOnWelcomeScreen = true,
                walkTarget = null,
                activeOverlay = GameOverlay.None
            )
        }
    }

    private fun speakIfEnabled(text: String) {
        if (_uiState.value.ttsEnabled) {
            ttsManager.speak(text)
        }
    }

    private fun persistCurrentState() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.saveProgress(
                SavedGameProgress(
                    hasStarted = state.hasSavedAdventure,
                    posX = state.posX,
                    posY = state.posY,
                    trailPoints = state.trailPoints,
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
        persistCurrentState()
        ttsManager.shutdown()
    }
}
