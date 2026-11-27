package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersistedSetup
import com.example.entities.ArenaId
import com.example.gameplay.Formation
import com.example.gameplay.GameMode
import com.example.gameplay.MatchConfig
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

@Composable
fun MatchSetupScreen(
    mode: GameMode,
    setup: PersistedSetup,
    onArenaChanged: (ArenaId) -> Unit,
    onStartMatch: (MatchConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedArena by remember { mutableStateOf(setup.selectedArena) }
    var blueFormation by remember { mutableStateOf(setup.blueFormation) }
    var orangeFormation by remember { mutableStateOf(setup.orangeFormation) }
    var winningScore by remember { mutableIntStateOf(5) }
    var matchDurationSec by remember { mutableIntStateOf(if (mode == GameMode.CUSTOM_MATCH) 180 else 0) }
    var turnTimerSec by remember { mutableIntStateOf(15) }
    var discsPerTeam by remember { mutableIntStateOf(5) }
    var ballSpeed by remember { mutableFloatStateOf(1.0f) }
    var physicsIntensity by remember { mutableFloatStateOf(1.0f) }
    var goldenGoal by remember { mutableStateOf(true) }
    var allowUndo by remember { mutableStateOf(mode == GameMode.CUSTOM_MATCH) }

    val bluePreset = setup.customization.bluePreset()
    val orangePreset = setup.customization.orangePreset()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.80f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = if (mode == GameMode.CUSTOM_MATCH) "Custom Match Setup" else "Local 2-Player Setup",
                onBack = onBack,
                trailing = {
                    Button(
                        onClick = {
                            onStartMatch(
                                MatchConfig(
                                    mode = mode,
                                    arena = selectedArena,
                                    blueFormation = blueFormation,
                                    orangeFormation = orangeFormation,
                                    winningScore = winningScore,
                                    matchDurationSeconds = matchDurationSec,
                                    turnTimerSeconds = turnTimerSec,
                                    discsPerTeam = discsPerTeam,
                                    ballSpeedMultiplier = ballSpeed,
                                    physicsIntensity = physicsIntensity,
                                    goldenGoalOvertime = goldenGoal,
                                    allowUndo = allowUndo
                                )
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("kick_off_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = DeepNavy)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("KICK OFF!", fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Pane: Formations & Live Tactical Preview
                GlassPanel(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Formations & Lineup", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        MiniPitchFormationPreview(
                            blueFormation = blueFormation,
                            orangeFormation = orangeFormation,
                            discsPerTeam = discsPerTeam,
                            blueColor = bluePreset.primaryComposeColor(),
                            orangeColor = orangePreset.primaryComposeColor(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        )

                        FormationPickerRow(
                            label = "${setup.customization.blueTeam.name} (${blueFormation.code})",
                            accent = bluePreset.primaryComposeColor(),
                            selected = blueFormation,
                            onSelect = { blueFormation = it }
                        )

                        FormationPickerRow(
                            label = "${setup.customization.orangeTeam.name} (${orangeFormation.code})",
                            accent = orangePreset.primaryComposeColor(),
                            selected = orangeFormation,
                            onSelect = { orangeFormation = it }
                        )

                        Text("Stadium", style = MaterialTheme.typography.titleMedium, color = SoftSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ArenaId.entries) { arena ->
                                val active = arena == selectedArena
                                Surface(
                                    onClick = {
                                        selectedArena = arena
                                        onArenaChanged(arena)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) arena.accentUiColor.copy(alpha = 0.25f) else NavyCard,
                                    border = BorderStroke(1.5.dp, if (active) arena.accentUiColor else NavyBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = arena.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Right Pane: Match Rules & Custom Physics/Timers
                GlassPanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Match Rules", style = MaterialTheme.typography.titleLarge, color = PureWhite)

                        ChipOptionRow(
                            title = "Winning Score",
                            options = listOf(3 to "3 Goals", 5 to "5 Goals", 7 to "7 Goals", 10 to "10 Goals"),
                            selected = winningScore,
                            onSelect = { winningScore = it }
                        )

                        ChipOptionRow(
                            title = "Turn Timer",
                            options = listOf(0 to "Off", 10 to "10s", 15 to "15s", 25 to "25s"),
                            selected = turnTimerSec,
                            onSelect = { turnTimerSec = it }
                        )

                        if (mode == GameMode.CUSTOM_MATCH) {
                            ChipOptionRow(
                                title = "Match Duration",
                                options = listOf(0 to "Unlimited", 120 to "2 Min", 180 to "3 Min", 300 to "5 Min"),
                                selected = matchDurationSec,
                                onSelect = { matchDurationSec = it }
                            )

                            ChipOptionRow(
                                title = "Discs Per Team",
                                options = listOf(3 to "3v3", 4 to "4v4", 5 to "5v5"),
                                selected = discsPerTeam,
                                onSelect = { discsPerTeam = it }
                            )

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ball Speed", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text("${(ballSpeed * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = WarmYellow)
                                }
                                Slider(
                                    value = ballSpeed,
                                    onValueChange = { ballSpeed = it },
                                    valueRange = 0.8f..1.35f,
                                    colors = SliderDefaults.colors(thumbColor = EmeraldBright, activeTrackColor = EmeraldBright)
                                )
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Physics Intensity", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text("${(physicsIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                                }
                                Slider(
                                    value = physicsIntensity,
                                    onValueChange = { physicsIntensity = it },
                                    valueRange = 0.8f..1.35f,
                                    colors = SliderDefaults.colors(thumbColor = ElectricBlue, activeTrackColor = ElectricBlue)
                                )
                            }

                            RuleSwitchRow("Golden Goal Overtime", goldenGoal) { goldenGoal = it }
                        }

                        RuleSwitchRow("Allow Undo Shot", allowUndo) { allowUndo = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormationPickerRow(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    selected: Formation,
    onSelect: (Formation) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = accent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Formation.entries) { f ->
                val isSel = f == selected
                Surface(
                    onClick = { onSelect(f) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) accent.copy(alpha = 0.25f) else NavyCard,
                    border = BorderStroke(1.dp, if (isSel) accent else NavyBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(f.code, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                        Text(f.displayName, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> ChipOptionRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (value, label) ->
                val active = value == selected
                Surface(
                    onClick = { onSelect(value) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) EmeraldBright.copy(alpha = 0.22f) else NavyCard,
                    border = BorderStroke(1.2.dp, if (active) EmeraldBright else NavyBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) EmeraldBright else PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = EmeraldBright)
        )
    }
}
