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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.GameSettings
import com.example.core.GraphicsQuality
import com.example.core.TargetFps
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

private enum class SettingsTab(val label: String, val icon: ImageVector) {
    AUDIO("Audio", Icons.Default.GraphicEq),
    GAMEPLAY("Gameplay", Icons.Default.SportsEsports),
    DISPLAY("Display", Icons.Default.Visibility),
    GENERAL("General", Icons.Default.Tune)
}

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onUpdateSettings: (GameSettings) -> Unit,
    onResetSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(SettingsTab.AUDIO) }
    var showAbout by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = "Settings",
                onBack = onBack,
                trailing = {
                    OutlinedButton(
                        onClick = onResetSettings,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_settings_button"),
                        border = BorderStroke(1.dp, CoralOrange)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, tint = CoralOrange)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Defaults", color = CoralOrange)
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Category Rail
                GlassPanel(
                    modifier = Modifier
                        .width(190.dp)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) EmeraldBright.copy(alpha = 0.22f) else NavyCard)
                                    .clickable { activeTab = tab }
                                    .testTag("settings_tab_${tab.name.lowercase()}")
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    tab.icon,
                                    contentDescription = null,
                                    tint = if (selected) EmeraldBright else SoftSlate
                                )
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) EmeraldBright else PureWhite
                                )
                            }
                        }
                    }
                }

                // Right Options Pane
                GlassPanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeTab) {
                            SettingsTab.AUDIO -> {
                                SettingSwitchRow(
                                    title = "Mute All Audio",
                                    subtitle = "Silence sound effects and stadium ambience",
                                    checked = settings.isMuted,
                                    testTag = "switch_mute",
                                    onCheckedChange = { onUpdateSettings(settings.copy(isMuted = it)) }
                                )
                                SettingSliderRow(
                                    title = "Master Volume",
                                    value = settings.masterVolume,
                                    range = 0f..1f,
                                    displayText = "${(settings.masterVolume * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(masterVolume = it)) }
                                )
                                SettingSliderRow(
                                    title = "Stadium Ambience Volume",
                                    value = settings.musicVolume,
                                    range = 0f..1f,
                                    displayText = "${(settings.musicVolume * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(musicVolume = it)) }
                                )
                                SettingSliderRow(
                                    title = "Sound Effects Volume",
                                    value = settings.sfxVolume,
                                    range = 0f..1f,
                                    displayText = "${(settings.sfxVolume * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(sfxVolume = it)) }
                                )
                            }

                            SettingsTab.GAMEPLAY -> {
                                SettingSliderRow(
                                    title = "Aiming Sensitivity",
                                    value = settings.aimSensitivity,
                                    range = 0.6f..1.5f,
                                    displayText = "${(settings.aimSensitivity * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(aimSensitivity = it)) }
                                )
                                SettingSliderRow(
                                    title = "Shot Power Sensitivity",
                                    value = settings.powerSensitivity,
                                    range = 0.6f..1.5f,
                                    displayText = "${(settings.powerSensitivity * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(powerSensitivity = it)) }
                                )
                                SettingSliderRow(
                                    title = "Camera Zoom",
                                    value = settings.cameraZoom,
                                    range = 0.82f..1.22f,
                                    displayText = "${(settings.cameraZoom * 100).toInt()}%",
                                    onValueChange = { onUpdateSettings(settings.copy(cameraZoom = it)) }
                                )
                                SettingSliderRow(
                                    title = "Camera Tilt Angle",
                                    value = settings.cameraAngleDeg,
                                    range = 34f..62f,
                                    displayText = "${settings.cameraAngleDeg.toInt()}°",
                                    onValueChange = { onUpdateSettings(settings.copy(cameraAngleDeg = it)) }
                                )
                                SettingSwitchRow(
                                    title = "Trajectory Preview",
                                    subtitle = "Show dotted physical shot path while aiming",
                                    checked = settings.showTrajectoryPreview,
                                    testTag = "switch_trajectory",
                                    onCheckedChange = { onUpdateSettings(settings.copy(showTrajectoryPreview = it)) }
                                )
                                SettingSwitchRow(
                                    title = "Haptic Feedback",
                                    subtitle = "Subtle vibration on shot release and goals",
                                    checked = settings.hapticFeedbackEnabled,
                                    testTag = "switch_haptics",
                                    onCheckedChange = { onUpdateSettings(settings.copy(hapticFeedbackEnabled = it)) }
                                )
                            }

                            SettingsTab.DISPLAY -> {
                                Text("Graphics Quality", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GraphicsQuality.entries.forEach { q ->
                                        val active = q == settings.graphicsQuality
                                        Surface(
                                            onClick = { onUpdateSettings(settings.copy(graphicsQuality = q)) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) ElectricBlue.copy(alpha = 0.25f) else NavyCard,
                                            border = BorderStroke(1.2.dp, if (active) ElectricBlue else NavyBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                q.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Text("Frame Rate Target", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TargetFps.entries.forEach { fps ->
                                        val active = fps == settings.targetFps
                                        Surface(
                                            onClick = { onUpdateSettings(settings.copy(targetFps = fps)) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) EmeraldBright.copy(alpha = 0.25f) else NavyCard,
                                            border = BorderStroke(1.2.dp, if (active) EmeraldBright else NavyBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                fps.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                SettingSwitchRow(
                                    title = "3D Ground Shadows",
                                    subtitle = "Soft contact shadows beneath discs and ball",
                                    checked = settings.shadowsEnabled,
                                    testTag = "switch_shadows",
                                    onCheckedChange = { onUpdateSettings(settings.copy(shadowsEnabled = it)) }
                                )
                                SettingSwitchRow(
                                    title = "Visual Effects & Confetti",
                                    subtitle = "Impact sparks, speed trails, and goal confetti",
                                    checked = settings.visualEffectsEnabled,
                                    testTag = "switch_vfx",
                                    onCheckedChange = { onUpdateSettings(settings.copy(visualEffectsEnabled = it)) }
                                )
                                SettingSwitchRow(
                                    title = "Reduced Camera Shake",
                                    subtitle = "Accessibility option for steady camera framing",
                                    checked = settings.reducedCameraShake,
                                    testTag = "switch_reduced_shake",
                                    onCheckedChange = { onUpdateSettings(settings.copy(reducedCameraShake = it)) }
                                )
                            }

                            SettingsTab.GENERAL -> {
                                Text("Language", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AppLanguage.entries.forEach { lang ->
                                        val active = lang == settings.language
                                        Surface(
                                            onClick = { onUpdateSettings(settings.copy(language = lang)) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) WarmYellow.copy(alpha = 0.22f) else NavyCard,
                                            border = BorderStroke(1.2.dp, if (active) WarmYellow else NavyBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                lang.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = { showAbout = true },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_about_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = PureWhite)
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = CoralOrange)
                                    Spacer(Modifier.width(8.dp))
                                    Text("About Soccer Strike 3D")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }
}

@Composable
private fun SettingSliderRow(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    displayText: String,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Text(displayText, style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = EmeraldBright, activeTrackColor = EmeraldBright)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = EmeraldBright)
        )
    }
}
