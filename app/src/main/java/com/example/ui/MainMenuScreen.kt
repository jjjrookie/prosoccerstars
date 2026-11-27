package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.core.AppScreen
import com.example.core.PersistedSetup
import com.example.gameplay.GameMode
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

@Composable
fun MainMenuScreen(
    setup: PersistedSetup,
    onQuickPlay: () -> Unit,
    onLocal2Player: () -> Unit,
    onOpenCustomMatch: () -> Unit,
    onStartPractice: () -> Unit,
    onStartTutorial: () -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    var showModesDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        DeepNavy.copy(alpha = 0.72f),
                        DeepNavy.copy(alpha = 0.16f),
                        DeepNavy.copy(alpha = 0.45f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top Header: Original Game Logo + Active Stadium Chip
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_soccer_strike_fg_1795760620946),
                        contentDescription = "Soccer Strike 3D Logo",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, WarmYellow, RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SOCCER STRIKE ",
                                style = MaterialTheme.typography.headlineLarge,
                                color = PureWhite
                            )
                            Surface(
                                color = CoralOrange,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "3D",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Tabletop Pass & Play • Offline Arena",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyBlue
                        )
                    }
                }

                // Active Arena & Tutorial Quick Pill
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onNavigate(AppScreen.STADIUM_SELECT) },
                        shape = RoundedCornerShape(16.dp),
                        color = NavySurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, setup.selectedArena.accentUiColor.copy(alpha = 0.8f)),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("top_stadium_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Stadium, contentDescription = null, tint = setup.selectedArena.accentUiColor, modifier = Modifier.size(18.dp))
                            Text(setup.selectedArena.displayName, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        }
                    }

                    IconButton(
                        onClick = { showAboutDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(NavySurface.copy(alpha = 0.88f))
                            .border(1.dp, NavyBorder, CircleShape)
                            .testTag("about_button")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "About Soccer Strike 3D", tint = PureWhite)
                    }
                }
            }
        }

        // Left Action Stack: Primary Play Buttons (keeps center 3D pitch clearly visible!)
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { it / 3 },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Column(
                modifier = Modifier.width(290.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyArcadeButton(
                    text = "PLAY NOW",
                    subtitle = "Quick Match • First to 5",
                    icon = Icons.Default.PlayArrow,
                    gradientStart = EmeraldBright,
                    gradientEnd = GrassGreen,
                    contentColor = DeepNavy,
                    onClick = onQuickPlay,
                    testTag = "play_quick_button",
                    modifier = Modifier.fillMaxWidth()
                )

                GlossyArcadeButton(
                    text = "LOCAL 2 PLAYER",
                    subtitle = "${setup.customization.blueTeam.name} vs ${setup.customization.orangeTeam.name}",
                    icon = Icons.Default.People,
                    gradientStart = ElectricBlue,
                    gradientEnd = Color(0xFF155EEF),
                    onClick = onLocal2Player,
                    testTag = "local_2p_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyArcadeButton(
                        text = "MODES",
                        icon = Icons.Default.FlashOn,
                        gradientStart = CoralOrange,
                        gradientEnd = Color(0xFFD9480F),
                        onClick = { showModesDialog = true },
                        testTag = "game_modes_button",
                        modifier = Modifier.weight(1f)
                    )
                    GlossyArcadeButton(
                        text = "LEARN",
                        icon = Icons.Default.School,
                        gradientStart = PurpleAccent,
                        gradientEnd = Color(0xFF6D28D9),
                        onClick = onStartTutorial,
                        testTag = "tutorial_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Right-Bottom Team Matchup Preview + Bottom Navigation Dock
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Bottom Dock: Customization, Stadiums, Statistics, Settings
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NavySurface.copy(alpha = 0.88f))
                        .border(1.dp, NavyBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockItem(
                        icon = Icons.Default.Brush,
                        label = "Teams",
                        tint = SkyBlue,
                        testTag = "customization_button",
                        onClick = { onNavigate(AppScreen.CUSTOMIZATION) }
                    )
                    DockItem(
                        icon = Icons.Default.Stadium,
                        label = "Stadiums",
                        tint = EmeraldBright,
                        testTag = "stadiums_button",
                        onClick = { onNavigate(AppScreen.STADIUM_SELECT) }
                    )
                    DockItem(
                        icon = Icons.Default.BarChart,
                        label = "Stats",
                        tint = WarmYellow,
                        testTag = "statistics_button",
                        onClick = { onNavigate(AppScreen.STATISTICS) }
                    )
                    DockItem(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        tint = CoralOrange,
                        testTag = "settings_button",
                        onClick = { onNavigate(AppScreen.SETTINGS) }
                    )
                }

                // Compact Team vs Team Pill
                GlassPanel(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    backgroundColor = NavySurface.copy(alpha = 0.86f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TeamEmblemBadge(
                            emblem = setup.customization.blueTeam.emblem,
                            preset = setup.customization.bluePreset(),
                            sizeDp = 30
                        )
                        Text(
                            text = setup.customization.blueTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text("VS", style = MaterialTheme.typography.labelLarge, color = WarmYellow)
                        Text(
                            text = setup.customization.orangeTeam.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        TeamEmblemBadge(
                            emblem = setup.customization.orangeTeam.emblem,
                            preset = setup.customization.orangePreset(),
                            sizeDp = 30
                        )
                    }
                }
            }
        }
    }

    if (showModesDialog) {
        GameModesDialog(
            onDismiss = { showModesDialog = false },
            onQuickMatch = {
                showModesDialog = false
                onQuickPlay()
            },
            onLocal2P = {
                showModesDialog = false
                onLocal2Player()
            },
            onCustomMatch = {
                showModesDialog = false
                onOpenCustomMatch()
            },
            onPractice = {
                showModesDialog = false
                onStartPractice()
            },
            onTutorial = {
                showModesDialog = false
                onStartTutorial()
            }
        )
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
    }
}

@Composable
private fun GameModesDialog(
    onDismiss: () -> Unit,
    onQuickMatch: () -> Unit,
    onLocal2P: () -> Unit,
    onCustomMatch: () -> Unit,
    onPractice: () -> Unit,
    onTutorial: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            borderColor = CoralOrange
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Game Mode", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("close_modes_dialog")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SoftSlate)
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeRow(GameMode.QUICK_MATCH.title, GameMode.QUICK_MATCH.subtitle, Icons.Default.PlayArrow, EmeraldBright, "mode_quick", onQuickMatch)
                ModeRow(GameMode.LOCAL_2P.title, GameMode.LOCAL_2P.subtitle, Icons.Default.People, ElectricBlue, "mode_local2p", onLocal2P)
                ModeRow(GameMode.CUSTOM_MATCH.title, GameMode.CUSTOM_MATCH.subtitle, Icons.Default.Tune, CoralOrange, "mode_custom", onCustomMatch)
                ModeRow(GameMode.PRACTICE.title, GameMode.PRACTICE.subtitle, Icons.Default.FitnessCenter, WarmYellow, "mode_practice", onPractice)
                ModeRow(GameMode.TUTORIAL.title, GameMode.TUTORIAL.subtitle, Icons.Default.School, PurpleAccent, "mode_tutorial", onTutorial)
            }
        }
    }
}

@Composable
private fun ModeRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
        }
        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = accent.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
    }
}
