package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.entities.TeamColorPreset
import com.example.entities.TeamEmblem
import com.example.entities.TeamSide
import com.example.gameplay.Formation
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.WarmYellow

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = NavyBorder.copy(alpha = 0.85f),
    backgroundColor: Color = NavySurface.copy(alpha = 0.88f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlossyArcadeButton(
    text: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    contentColor: Color = PureWhite,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(gradientStart, gradientEnd)
                )
            )
            .border(
                width = 1.5.dp,
                color = PureWhite.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(NavyCard.copy(alpha = 0.9f))
                    .border(1.dp, NavyBorder, CircleShape)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = PureWhite
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun TeamEmblemBadge(
    emblem: TeamEmblem,
    preset: TeamColorPreset,
    sizeDp: Int = 34,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(preset.accentComposeColor(), preset.primaryComposeColor())
                )
            )
            .border(2.dp, PureWhite.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emblem.glyph,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun MiniPitchFormationPreview(
    blueFormation: Formation,
    orangeFormation: Formation,
    discsPerTeam: Int,
    blueColor: Color,
    orangeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF137A3A))
            .border(1.5.dp, PureWhite.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        // Halfway line & center circle
        drawLine(
            color = PureWhite.copy(alpha = 0.5f),
            start = Offset(w * 0.5f, 4f),
            end = Offset(w * 0.5f, h - 4f),
            strokeWidth = 2f
        )
        drawCircle(
            color = PureWhite.copy(alpha = 0.5f),
            radius = h * 0.22f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 2f)
        )

        val blueSlots = blueFormation.getPreviewNormalized(discsPerTeam)
        for (slot in blueSlots) {
            val px = slot.x * 0.45f * w + w * 0.04f
            val py = (slot.y * 0.42f + 0.5f) * h
            drawCircle(color = PureWhite, radius = 9.5f, center = Offset(px, py))
            drawCircle(color = blueColor, radius = 7.5f, center = Offset(px, py))
        }

        val orangeSlots = orangeFormation.getPreviewNormalized(discsPerTeam)
        for (slot in orangeSlots) {
            val px = w - (slot.x * 0.45f * w + w * 0.04f)
            val py = (-slot.y * 0.42f + 0.5f) * h
            drawCircle(color = PureWhite, radius = 9.5f, center = Offset(px, py))
            drawCircle(color = orangeColor, radius = 7.5f, center = Offset(px, py))
        }
    }
}

@Composable
fun ControlsGuideDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            borderColor = ElectricBlue
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = EmeraldBright)
                    Text("Controls & Rules", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("close_controls_dialog")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SoftSlate)
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ControlTipRow("1. Select Disc", "Touch and hold any disc belonging to the active team.")
                ControlTipRow("2. Pull Back to Aim", "Drag backward like a slingshot. The 3D arrow points where your disc will shoot.")
                ControlTipRow("3. Adjust Power", "Pull farther for powerful strikes, or short pulls for soft tactical passes.")
                ControlTipRow("4. Release to Shoot", "Let go to launch! Physics runs until all discs and the ball stop.")
                ControlTipRow("5. Score Goals", "Knock the soccer ball completely into the opponent's goal net.")
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End).minimumInteractiveComponentSize(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = DeepNavy)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ControlTipRow(title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard.copy(alpha = 0.7f))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = WarmYellow, modifier = Modifier.size(18.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = SoftSlate)
        }
    }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(),
            borderColor = CoralOrange
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("About Soccer Strike 3D", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("close_about_dialog")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SoftSlate)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Soccer Strike 3D is a 100% offline local multiplayer tabletop soccer game built with native Kotlin, Jetpack Compose, OpenGL ES 3.0, and a deterministic 120Hz physics engine.",
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "• Pass-and-play Local 2-Player, Quick Match, Custom Rules, Practice & Interactive Tutorial\n" +
                    "• 5 handcrafted 3D Arenas & 7 Tactical Formations\n" +
                    "• Original procedural sound effects, team customization & local statistics\n" +
                    "• Zero internet, zero accounts, zero ads",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSlate
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End).minimumInteractiveComponentSize(),
                colors = ButtonDefaults.buttonColors(containerColor = CoralOrange, contentColor = PureWhite)
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    }
}
