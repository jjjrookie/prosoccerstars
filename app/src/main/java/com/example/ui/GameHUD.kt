package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.GamePhase
import com.example.core.GameSettings
import com.example.core.GameUiSnapshot
import com.example.entities.CustomizationConfig
import com.example.entities.TeamSide
import com.example.gameplay.GameMode
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow
import kotlin.math.roundToInt

@Composable
fun GameHUD(
    uiState: GameUiSnapshot,
    customization: CustomizationConfig,
    settings: GameSettings,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onReturnMenu: () -> Unit,
    onUndoShot: () -> Unit,
    onResetBallPractice: () -> Unit,
    onResetAllPractice: () -> Unit,
    onCycleZoom: () -> Unit,
    onSkipTutorial: () -> Unit,
    onReplayTutorial: () -> Unit
) {
    BackHandler {
        when (uiState.phase) {
            GamePhase.PAUSED -> onResume()
            GamePhase.MATCH_FINISHED -> onReturnMenu()
            else -> onPause()
        }
    }

    val bluePreset = customization.bluePreset()
    val orangePreset = customization.orangePreset()
    val isBlueTurn = uiState.activeTeam == TeamSide.BLUE
    val isPractice = uiState.mode == GameMode.PRACTICE
    val isTutorial = uiState.mode == GameMode.TUTORIAL

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // 1. TOP BAR: Pause + Broadcast Scoreboard + Active Turn Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Pause & Undo / Zoom
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(NavySurface.copy(alpha = 0.88f))
                        .border(1.5.dp, NavyBorder, CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause match", tint = PureWhite)
                }

                if (uiState.canUndo) {
                    IconButton(
                        onClick = onUndoShot,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(NavySurface.copy(alpha = 0.88f))
                            .border(1.5.dp, WarmYellow.copy(alpha = 0.7f), CircleShape)
                            .testTag("undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo last shot", tint = WarmYellow)
                    }
                }

                IconButton(
                    onClick = onCycleZoom,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(NavySurface.copy(alpha = 0.82f))
                        .border(1.dp, NavyBorder, CircleShape)
                        .testTag("camera_zoom_button")
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Cycle camera zoom", tint = PureWhite)
                }
            }

            // Center: Broadcast Scoreboard & Turn Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurface.copy(alpha = 0.90f),
                    border = BorderStroke(
                        1.5.dp,
                        if (isBlueTurn) bluePreset.primaryComposeColor() else orangePreset.primaryComposeColor()
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TeamEmblemBadge(customization.blueTeam.emblem, bluePreset, sizeDp = 28)
                        Text(
                            text = customization.blueTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "${uiState.blueScore}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = bluePreset.accentComposeColor(),
                            modifier = Modifier.testTag("blue_score_text")
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val centerTag = when {
                                isPractice -> "PRACTICE"
                                isTutorial -> "TUTORIAL"
                                uiState.isGoldenGoal -> "GOLDEN GOAL"
                                uiState.hasMatchTimer -> formatTime(uiState.remainingMatchTimeSec)
                                else -> "FIRST TO ${uiState.winningScore}"
                            }
                            Text(
                                text = centerTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isGoldenGoal) WarmYellow else SoftSlate
                            )
                        }

                        Text(
                            text = "${uiState.orangeScore}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = orangePreset.accentComposeColor(),
                            modifier = Modifier.testTag("orange_score_text")
                        )
                        Text(
                            text = customization.orangeTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        TeamEmblemBadge(customization.orangeTeam.emblem, orangePreset, sizeDp = 28)
                    }
                }

                // Active Turn Pill (color-independent symbol + text + turn timer)
                if (!isPractice && !isTutorial && uiState.phase != GamePhase.MATCH_FINISHED) {
                    val activePreset = if (isBlueTurn) bluePreset else orangePreset
                    val activeEmblem = if (isBlueTurn) customization.blueTeam.emblem else customization.orangeTeam.emblem
                    val turnLabel = if (isBlueTurn) "BLUE TURN" else "ORANGE TURN"

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activePreset.primaryComposeColor().copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, activePreset.accentComposeColor()),
                        modifier = Modifier.testTag("turn_indicator_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(activeEmblem.glyph, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(turnLabel, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                            if (uiState.turnTimerLimitSec > 0) {
                                Text(
                                    text = "${uiState.remainingTurnTimeSec.roundToInt()}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.remainingTurnTimeSec <= 4f) DangerRed else WarmYellow
                                )
                            }
                        }
                    }
                }
            }

            // Right: Practice Controls or Match Mode Label
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPractice) {
                    Button(
                        onClick = onResetBallPractice,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_ball_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = EmeraldBright),
                        border = BorderStroke(1.dp, EmeraldBright)
                    ) {
                        Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Ball", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onResetAllPractice,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_all_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = WarmYellow),
                        border = BorderStroke(1.dp, WarmYellow)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Pitch", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavySurface.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, NavyBorder)
                    ) {
                        Text(
                            text = uiState.arena.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = uiState.arena.accentUiColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 2. INTERACTIVE TUTORIAL BANNER
        val tutorialStep = uiState.tutorialStep
        if (isTutorial && tutorialStep != null && uiState.phase != GamePhase.MATCH_FINISHED) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .widthIn(max = 390.dp)
                    .testTag("tutorial_coach_card"),
                shape = RoundedCornerShape(18.dp),
                color = NavySurface.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, PurpleAccent)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STEP ${tutorialStep.stepIndex}/6 • ${tutorialStep.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmYellow
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onReplayTutorial,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("replay_tutorial_button")
                            ) {
                                Icon(Icons.Default.Replay, contentDescription = "Replay tutorial", modifier = Modifier.size(16.dp))
                            }
                            OutlinedButton(
                                onClick = onSkipTutorial,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("skip_tutorial_button")
                            ) {
                                Text("Skip", style = MaterialTheme.typography.labelSmall)
                                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text(tutorialStep.instruction, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                }
            }
        }

        // 3. LIVE SHOT POWER METER (visible when dragging/aiming)
        AnimatedVisibility(
            visible = uiState.phase == GamePhase.PLAYER_AIMING && uiState.isAimValid,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val p = uiState.aimPowerNormalized
            val pct = (p * 100f).roundToInt()
            val barColor = when {
                p < 0.45f -> EmeraldBright
                p < 0.78f -> WarmYellow
                else -> DangerRed
            }
            GlassPanel(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                borderColor = barColor,
                modifier = Modifier.width(300.dp).testTag("shot_power_hud")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SHOT POWER", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    Text("$pct%", style = MaterialTheme.typography.titleLarge, color = barColor)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { p },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = barColor,
                    trackColor = NavyCard
                )
            }
        }

        // 4. BRIEF TURN CHANGE BANNER
        AnimatedVisibility(
            visible = uiState.showTurnBanner && uiState.phase == GamePhase.TURN_SWITCHING,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val isBlue = uiState.activeTeam == TeamSide.BLUE
            val col = if (isBlue) bluePreset.primaryComposeColor() else orangePreset.primaryComposeColor()
            val name = if (isBlue) customization.blueTeam.name else customization.orangeTeam.name
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NavySurface.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, col)
            ) {
                Text(
                    text = "$name's Turn",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                )
            }
        }

        // 5. GOAL CELEBRATION OVERLAY
        AnimatedVisibility(
            visible = uiState.phase == GamePhase.GOAL_SCORED,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val scorerIsBlue = uiState.lastGoalScorer == TeamSide.BLUE
            val col = if (scorerIsBlue) bluePreset.primaryComposeColor() else orangePreset.primaryComposeColor()
            val teamName = if (scorerIsBlue) customization.blueTeam.name else customization.orangeTeam.name
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DeepNavy.copy(alpha = 0.92f),
                border = BorderStroke(3.dp, WarmYellow),
                modifier = Modifier.testTag("goal_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("GOAL!", style = MaterialTheme.typography.displayLarge, color = WarmYellow)
                    Text(
                        text = "$teamName Scores!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = col
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${uiState.blueScore}  -  ${uiState.orangeScore}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite
                    )
                }
            }
        }

        // 6. PAUSE MENU OVERLAY
        if (uiState.phase == GamePhase.PAUSED) {
            PauseMenuOverlay(
                onResume = onResume,
                onRestart = onRestart,
                onSettings = onOpenSettings,
                onReturnMenu = onReturnMenu
            )
        }

        // 7. MATCH FINISHED VICTORY MODAL
        if (uiState.phase == GamePhase.MATCH_FINISHED) {
            MatchFinishedModal(
                uiState = uiState,
                customization = customization,
                onRematch = onRestart,
                onReturnMenu = onReturnMenu
            )
        }
    }
}

@Composable
private fun MatchFinishedModal(
    uiState: GameUiSnapshot,
    customization: CustomizationConfig,
    onRematch: () -> Unit,
    onReturnMenu: () -> Unit
) {
    val headline = when {
        uiState.mode == GameMode.TUTORIAL -> "Tutorial Complete!"
        uiState.isDraw -> "Match Draw!"
        uiState.winner == TeamSide.BLUE -> "${customization.blueTeam.name} Win!"
        else -> "${customization.orangeTeam.name} Win!"
    }
    val accent = when (uiState.winner) {
        TeamSide.BLUE -> customization.bluePreset().primaryComposeColor()
        TeamSide.ORANGE -> customization.orangePreset().primaryComposeColor()
        null -> WarmYellow
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("match_finished_modal"),
            borderColor = accent
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(WarmYellow, CoralOrange))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(34.dp))
                }
                Text(headline, style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(
                    text = "${uiState.blueScore}  -  ${uiState.orangeScore}",
                    style = MaterialTheme.typography.displayLarge,
                    color = accent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRematch,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("rematch_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = DeepNavy)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Rematch", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onReturnMenu,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("finish_menu_button"),
                        border = BorderStroke(1.5.dp, SoftSlate)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = PureWhite)
                        Spacer(Modifier.width(6.dp))
                        Text("Main Menu", color = PureWhite)
                    }
                }
            }
        }
    }
}

private fun formatTime(secondsFloat: Float): String {
    val total = secondsFloat.toInt().coerceAtLeast(0)
    val mins = total / 60
    val secs = total % 60
    return "%02d:%02d".format(mins, secs)
}
