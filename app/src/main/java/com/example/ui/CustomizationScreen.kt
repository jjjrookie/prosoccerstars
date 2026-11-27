package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.entities.BallSkin
import com.example.entities.CustomizationConfig
import com.example.entities.DiscPattern
import com.example.entities.TeamColorPreset
import com.example.entities.TeamCustomization
import com.example.entities.TeamEmblem
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

@Composable
fun CustomizationScreen(
    config: CustomizationConfig,
    onUpdateConfig: (CustomizationConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var blueName by remember(config.blueTeam.name) { mutableStateOf(config.blueTeam.name) }
    var orangeName by remember(config.orangeTeam.name) { mutableStateOf(config.orangeTeam.name) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = "Team & Ball Customization",
                onBack = onBack
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Blue Team Card
                TeamCustomizerCard(
                    header = "Player 1 Team",
                    team = config.blueTeam,
                    teamNameDraft = blueName,
                    presets = TeamColorPreset.BLUE_PRESETS,
                    activePreset = config.bluePreset(),
                    onNameChange = { next ->
                        blueName = next.take(18)
                        onUpdateConfig(config.copy(blueTeam = config.blueTeam.copy(name = blueName.ifBlank { "Blue Strikers" })))
                    },
                    onUpdateTeam = { updated -> onUpdateConfig(config.copy(blueTeam = updated)) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )

                // Orange Team Card
                TeamCustomizerCard(
                    header = "Player 2 Team",
                    team = config.orangeTeam,
                    teamNameDraft = orangeName,
                    presets = TeamColorPreset.ORANGE_PRESETS,
                    activePreset = config.orangePreset(),
                    onNameChange = { next ->
                        orangeName = next.take(18)
                        onUpdateConfig(config.copy(orangeTeam = config.orangeTeam.copy(name = orangeName.ifBlank { "Coral Blazers" })))
                    },
                    onUpdateTeam = { updated -> onUpdateConfig(config.copy(orangeTeam = updated)) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            Spacer(Modifier.height(10.dp))

            // Ball Skin Selector Bar
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Match Ball Skin", style = MaterialTheme.typography.titleMedium, color = WarmYellow)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(BallSkin.entries) { skin ->
                            val selected = skin == config.ballSkin
                            Surface(
                                onClick = { onUpdateConfig(config.copy(ballSkin = skin)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) EmeraldBright.copy(alpha = 0.22f) else NavyCard,
                                border = BorderStroke(1.5.dp, if (selected) EmeraldBright else NavyBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("ball_skin_${skin.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(skin.uiColor)
                                            .border(1.5.dp, DeepNavy, CircleShape)
                                    )
                                    Text(skin.displayName, style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamCustomizerCard(
    header: String,
    team: TeamCustomization,
    teamNameDraft: String,
    presets: List<TeamColorPreset>,
    activePreset: TeamColorPreset,
    onNameChange: (String) -> Unit,
    onUpdateTeam: (TeamCustomization) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier,
        borderColor = activePreset.primaryComposeColor(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeamEmblemBadge(team.emblem, activePreset, sizeDp = 42)
                Column {
                    Text(header, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
                    Text(team.name, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                }
            }

            OutlinedTextField(
                value = teamNameDraft,
                onValueChange = onNameChange,
                singleLine = true,
                label = { Text("Team Name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activePreset.accentComposeColor(),
                    unfocusedBorderColor = NavyBorder,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = activePreset.accentComposeColor(),
                    unfocusedLabelColor = SoftSlate
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Team Colors", style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                presets.forEach { preset ->
                    val selected = preset.id == team.colorPresetId
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(preset.primaryComposeColor(), preset.accentComposeColor())
                                )
                            )
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) PureWhite else NavyBorder,
                                shape = CircleShape
                            )
                            .clickable { onUpdateTeam(team.copy(colorPresetId = preset.id)) }
                    )
                }
            }

            Text("Disc Pattern", style = MaterialTheme.typography.titleMedium, color = PureWhite)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DiscPattern.entries) { pat ->
                    val selected = pat == team.pattern
                    Surface(
                        onClick = { onUpdateTeam(team.copy(pattern = pat)) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) activePreset.primaryComposeColor().copy(alpha = 0.28f) else NavyCard,
                        border = BorderStroke(1.2.dp, if (selected) activePreset.accentComposeColor() else NavyBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            pat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Text("Team Emblem", style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TeamEmblem.entries.forEach { emb ->
                    val selected = emb == team.emblem
                    Surface(
                        onClick = { onUpdateTeam(team.copy(emblem = emb)) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) activePreset.primaryComposeColor().copy(alpha = 0.3f) else NavyCard,
                        border = BorderStroke(1.2.dp, if (selected) PureWhite else NavyBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            emb.glyph,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
