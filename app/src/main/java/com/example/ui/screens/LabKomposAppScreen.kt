package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.LabContent
import com.example.ui.components.BioTechHudHeader
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.DetektifBioMascotCard
import com.example.ui.components.MissionStepperBar
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MintBorder
import com.example.ui.theme.PageBgEnd
import com.example.ui.theme.PageBgStart
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@Composable
fun LabKomposAppScreen(
    uiState: LabUiState,
    viewModel: LabViewModel,
    onSavePdfClick: () -> Unit,
    onSharePdfClick: () -> Unit
) {
    val mission = uiState.mission
    val scrollState = rememberScrollState()

    // Scroll smoothly to top when switching stages
    LaunchedEffect(mission.currentStage) {
        scrollState.animateScrollTo(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PageBgStart, PageBgEnd)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 920.dp)
            ) {
                BioTechHudHeader(
                    uiState = uiState,
                    onDecreaseFont = viewModel::decreaseFontScale,
                    onIncreaseFont = viewModel::increaseFontScale,
                    onToggleSound = viewModel::toggleSound,
                    onResetClick = viewModel::openResetDialog
                )

                Spacer(modifier = Modifier.height(10.dp))

                MissionStepperBar(
                    currentStage = mission.currentStage,
                    maxUnlocked = mission.maxUnlocked,
                    badgesEarned = mission.badgesEarned,
                    onStageClick = viewModel::goToStage
                )

                Spacer(modifier = Modifier.height(10.dp))

                val mascotMsg = LabContent.STAGES.getOrNull(mission.currentStage)?.mascotMessage.orEmpty()
                DetektifBioMascotCard(message = mascotMsg)

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, MintBorder),
                    shadowElevation = 4.dp
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        AnimatedContent(
                            targetState = mission.currentStage,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "stage_transition"
                        ) { stageId ->
                            when (stageId) {
                                0 -> Stage0IdentityScreen(uiState, viewModel)
                                1 -> Stage1ProblemScreen(uiState, viewModel)
                                2 -> Stage2ConceptScreen(uiState, viewModel)
                                3 -> Stage3LabScreen(uiState, viewModel)
                                4 -> Stage4DataMathScreen(uiState, viewModel)
                                5 -> Stage5PrototypeScreen(uiState, viewModel)
                                6 -> Stage6ReflectionScreen(uiState, viewModel)
                                7 -> Stage7EvaluationScreen(uiState, viewModel)
                                else -> Stage8RecapScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onSavePdfClick = onSavePdfClick,
                                    onSharePdfClick = onSharePdfClick
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Confetti Celebration Overlay
        ConfettiOverlay(triggerCount = uiState.confettiTrigger)

        // Floating Toast Banner
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Surface(
                color = EmeraldDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LuminousEmerald),
                shadowElevation = 8.dp
            ) {
                Text(
                    text = uiState.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        if (uiState.showResetDialog) {
            ResetConfirmDialog(
                onDismiss = viewModel::dismissResetDialog,
                onConfirm = viewModel::confirmResetAll
            )
        }
    }
}
