package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameOverlay
import com.example.ui.GameViewModel
import com.example.ui.components.ExplorerBagOverlay
import com.example.ui.components.NatureToolsOverlay
import com.example.ui.components.ParchmentMapOverlay
import com.example.ui.components.TreasureVictoryOverlay
import com.example.ui.screens.ExplorationScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.KasifEfeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KasifEfeTheme {
                val viewModel: GameViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.isOnWelcomeScreen) {
                        WelcomeScreen(
                            uiState = uiState,
                            onStartNew = viewModel::startNewAdventure,
                            onContinue = viewModel::continueAdventure,
                            onToggleTts = viewModel::toggleTts
                        )
                    } else {
                        ExplorationScreen(
                            uiState = uiState,
                            onStepDirection = viewModel::stepInDirection,
                            onTapWorld = viewModel::setWalkTarget,
                            onTickWalkTarget = viewModel::stepTowardWalkTarget,
                            onOpenMap = viewModel::openMapOverlay,
                            onOpenBag = viewModel::openBagOverlay,
                            onOpenInspector = viewModel::openCurrentLandmarkInspector,
                            onToggleTts = viewModel::toggleTts,
                            onSpeakText = viewModel::speakText,
                            onDismissFeedback = viewModel::dismissFeedback,
                            onBackHome = viewModel::returnToWelcome
                        )

                        when (val overlay = uiState.activeOverlay) {
                            GameOverlay.None -> Unit
                            GameOverlay.ParchmentMap -> ParchmentMapOverlay(
                                uiState = uiState,
                                onClose = viewModel::closeOverlay
                            )
                            GameOverlay.ExplorerBag -> ExplorerBagOverlay(
                                uiState = uiState,
                                onClose = viewModel::closeOverlay
                            )
                            is GameOverlay.QuestInspector -> NatureToolsOverlay(
                                quest = overlay.quest,
                                alreadyCompleted = overlay.quest.id in uiState.completedQuestIds,
                                onSubmitDirection = { chosen ->
                                    viewModel.submitQuestDirection(overlay.quest, chosen)
                                },
                                onSpeakText = viewModel::speakText,
                                onClose = viewModel::closeOverlay
                            )
                            GameOverlay.TreasureVictory -> TreasureVictoryOverlay(
                                uiState = uiState,
                                onContinueExploring = viewModel::closeOverlay,
                                onPlayAgain = viewModel::startNewAdventure
                            )
                        }
                    }
                }
            }
        }
    }
}
