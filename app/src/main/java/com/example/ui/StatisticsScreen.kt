package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameStatistics
import com.example.entities.TeamSide
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

@Composable
fun StatisticsScreen(
    stats: GameStatistics,
    onResetStats: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.86f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = "Match Statistics",
                onBack = onBack,
                trailing = {
                    OutlinedButton(
                        onClick = onResetStats,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_stats_button"),
                        border = BorderStroke(1.dp, DangerRed)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = DangerRed)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Stats", color = DangerRed)
                    }
                }
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Pane: Summary Cards & Shot Records
                GlassPanel(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Career Overview", style = MaterialTheme.typography.titleLarge, color = PureWhite)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile("Matches", "${stats.totalMatches}", EmeraldBright, Modifier.weight(1f))
                            StatTile("Blue Wins", "${stats.blueWins}", ElectricBlue, Modifier.weight(1f))
                            StatTile("Orange Wins", "${stats.orangeWins}", CoralOrange, Modifier.weight(1f))
                            StatTile("Draws", "${stats.draws}", WarmYellow, Modifier.weight(1f))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile("Total Goals", "${stats.totalGoals}", PureWhite, Modifier.weight(1f))
                            StatTile("Blue Goals", "${stats.blueGoals}", ElectricBlue, Modifier.weight(1f))
                            StatTile("Orange Goals", "${stats.orangeGoals}", CoralOrange, Modifier.weight(1f))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NavyCard,
                                border = BorderStroke(1.dp, NavyBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = EmeraldBright)
                                    Column {
                                        Text("Longest Shot", style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
                                        Text(
                                            "${"%.1f".format(stats.longestShotDistance)} m",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NavyCard,
                                border = BorderStroke(1.dp, NavyBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Speed, contentDescription = null, tint = WarmYellow)
                                    Column {
                                        Text("Top Shot Speed", style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
                                        Text(
                                            "${"%.1f".format(stats.mostPowerfulShotSpeed)} u/s",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Pane: Match History
                GlassPanel(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text("Recent Matches", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                    Spacer(Modifier.height(8.dp))

                    if (stats.matchHistory.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SoftSlate)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Complete a 2-player match to record match history!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftSlate
                                )
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(stats.matchHistory) { entry ->
                                val winnerColor = when (entry.winner) {
                                    TeamSide.BLUE -> ElectricBlue
                                    TeamSide.ORANGE -> CoralOrange
                                    null -> WarmYellow
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NavyCard)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "${entry.blueName} vs ${entry.orangeName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite
                                        )
                                        Text(
                                            entry.arena.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SoftSlate
                                        )
                                    }
                                    Text(
                                        "${entry.blueScore} - ${entry.orangeScore}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = winnerColor
                                    )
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
private fun StatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavyCard,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
        }
    }
}
