package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate

@Composable
fun PauseMenuOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onReturnMenu: () -> Unit
) {
    var showControls by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .testTag("pause_menu_dialog"),
            borderColor = ElectricBlue
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Match Paused", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("resume_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = DeepNavy)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Resume Match", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("restart_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Restart Match", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("pause_settings_button"),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = PureWhite)
                    Spacer(Modifier.width(8.dp))
                    Text("Settings", color = PureWhite)
                }

                OutlinedButton(
                    onClick = { showControls = true },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("pause_controls_button"),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = PureWhite)
                    Spacer(Modifier.width(8.dp))
                    Text("Controls", color = PureWhite)
                }

                OutlinedButton(
                    onClick = onReturnMenu,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("pause_main_menu_button"),
                    border = BorderStroke(1.dp, CoralOrange.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = CoralOrange)
                    Spacer(Modifier.width(8.dp))
                    Text("Return to Main Menu", color = CoralOrange)
                }
            }
        }
    }

    if (showControls) {
        ControlsGuideDialog(onDismiss = { showControls = false })
    }
}
