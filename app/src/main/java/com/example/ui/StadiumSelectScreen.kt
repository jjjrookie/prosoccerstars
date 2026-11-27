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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.entities.ArenaId
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate

@Composable
fun StadiumSelectScreen(
    selectedArena: ArenaId,
    onSelectArena: (ArenaId) -> Unit,
    onPlayInArena: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ScreenTopBar(
                title = "Select 3D Stadium",
                onBack = onBack,
                trailing = {
                    Button(
                        onClick = onPlayInArena,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("stadium_play_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = DeepNavy)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Play Here", fontWeight = FontWeight.Bold)
                    }
                }
            )

            // Leave center open so user immediately previews the live 3D arena behind the cards!
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, selectedArena.accentUiColor),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(selectedArena.displayName, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Text(selectedArena.subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ArenaId.entries) { arena ->
                    val isSelected = arena == selectedArena
                    Surface(
                        modifier = Modifier
                            .width(200.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectArena(arena) }
                            .testTag("arena_card_${arena.name.lowercase()}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) NavyCard else NavySurface.copy(alpha = 0.90f),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) arena.accentUiColor else NavyBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(arena.previewColorA, arena.previewColorB, arena.previewColorA)
                                        )
                                    )
                                    .border(1.dp, PureWhite.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.TopEnd
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = PureWhite,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(20.dp)
                                            .background(DeepNavy.copy(alpha = 0.6f), CircleShape)
                                    )
                                }
                            }
                            Text(arena.displayName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                            Text(
                                arena.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftSlate,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
