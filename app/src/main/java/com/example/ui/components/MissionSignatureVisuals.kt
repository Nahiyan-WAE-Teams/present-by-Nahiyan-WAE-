package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MissionAnimationType
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MissionSignatureVisualCard(
    animationType: MissionAnimationType,
    missionTitle: String,
    currentStepIndex: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(true) }
    val reduceMotion = LocalReduceMotion.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeepSlate.copy(alpha = 0.94f),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .minimumInteractiveComponentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SignalCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (animationType) {
                            MissionAnimationType.CLOCK_OFFSET -> "CLOCK DRIFT TELEMETRY"
                            MissionAnimationType.BEACON_PULSE -> "SIMULATED BEACON CADENCE"
                            MissionAnimationType.PROCESS_TREE -> "INTERACTIVE PROCESS TREE"
                            MissionAnimationType.CONVENIENT_LOG -> "CROSS-SOURCE CORRELATION"
                            MissionAnimationType.DETECTION_GATE -> "DETECTION FILTER GATE"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalCyan
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse telemetry visual" else "Expand telemetry visual",
                    tint = SlateMuted
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    when (animationType) {
                        MissionAnimationType.CLOCK_OFFSET -> ClockOffsetVisualizer(
                            corroborated = currentStepIndex >= 2,
                            reduceMotion = reduceMotion
                        )
                        MissionAnimationType.BEACON_PULSE -> BeaconPulseVisualizer(
                            reduceMotion = reduceMotion
                        )
                        MissionAnimationType.PROCESS_TREE -> ProcessTreeVisualizer(
                            reduceMotion = reduceMotion
                        )
                        MissionAnimationType.CONVENIENT_LOG -> ConvenientLogVisualizer(
                            reduceMotion = reduceMotion
                        )
                        MissionAnimationType.DETECTION_GATE -> DetectionGateVisualizer(
                            tuned = currentStepIndex >= 2,
                            reduceMotion = reduceMotion
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockOffsetVisualizer(corroborated: Boolean, reduceMotion: Boolean) {
    val transition = rememberInfiniteTransition(label = "clock")
    val phase by if (!reduceMotion) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "clock_phase"
        )
    } else remember { mutableFloatStateOf(0.5f) }

    val driftPx = if (corroborated) 0f else if (reduceMotion) 18f else sin(phase) * 22f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("WKST-04 LOCAL", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                Text(
                    text = if (corroborated) "10:42:18 +15m -> 10:57:18Z" else "10:42:18 (UNVERIFIED)",
                    style = LocalMonoTextStyle.current,
                    color = if (corroborated) VerifiedTeal else WarningAmber
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("NTP UTC ANCHOR", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
                Text("10:57:20Z", style = LocalMonoTextStyle.current, color = SignalCyan)
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(VoidNavy)
        ) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val ntpPath = Path()
            val hostPath = Path()
            var x = 0f
            while (x <= w) {
                val yNtp = cy + sin((x / w) * 4f * PI.toFloat() + phase) * (h * 0.28f)
                val yHost = cy + sin(((x + driftPx) / w) * 4f * PI.toFloat() + phase + (if (corroborated) 0f else 1.1f)) * (h * 0.28f)
                if (x == 0f) {
                    ntpPath.moveTo(x, yNtp)
                    hostPath.moveTo(x, yHost)
                } else {
                    ntpPath.lineTo(x, yNtp)
                    hostPath.lineTo(x, yHost)
                }
                x += 8f
            }
            drawPath(ntpPath, color = SignalCyan, style = Stroke(width = 3f, cap = StrokeCap.Round))
            drawPath(
                hostPath,
                color = if (corroborated) VerifiedTeal else WarningAmber.copy(alpha = 0.85f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun BeaconPulseVisualizer(reduceMotion: Boolean) {
    val transition = rememberInfiniteTransition(label = "beacon")
    val pulseProgress by if (!reduceMotion) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
            label = "packet_travel"
        )
    } else remember { mutableFloatStateOf(0.55f) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("dev-12 (192.0.2.88)", style = MaterialTheme.typography.labelSmall, color = CoolWhite)
            Text("300s CADENCE · SIMULATED", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
            Text("203.0.113.50:443", style = MaterialTheme.typography.labelSmall, color = SignalViolet)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(VoidNavy)
        ) {
            val y = size.height * 0.45f
            val startX = 28f
            val midX = size.width * 0.48f
            val endX = size.width - 28f
            drawLine(GlassBorder, Offset(startX, y), Offset(endX, y), strokeWidth = 3f)
            // Nodes
            drawCircle(SignalCyan, radius = 8f, center = Offset(startX, y))
            drawCircle(SignalViolet, radius = 8f, center = Offset(midX, y))
            drawCircle(WarningAmber, radius = 8f, center = Offset(endX, y))
            // Packet pulse
            val px = startX + (endX - startX) * pulseProgress
            drawCircle(SignalCyan.copy(alpha = 0.28f), radius = 14f, center = Offset(px, y))
            drawCircle(CoolWhite, radius = 5f, center = Offset(px, y))
            // 4 interval ticks at bottom
            for (i in 0..3) {
                val tx = size.width * (0.20f + i * 0.20f)
                val active = !reduceMotion && ((pulseProgress * 4).toInt() == i)
                drawRoundRect(
                    color = if (active) SignalCyan else SignalCyanDim,
                    topLeft = Offset(tx - 10f, size.height - 10f),
                    size = Size(20f, 5f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }
    }
}

@Composable
private fun ProcessTreeVisualizer(reduceMotion: Boolean) {
    var selectedNode by remember { mutableIntStateOf(2) }
    val nodes = listOf(
        Triple("explorer.exe", "PID 1420 · Desktop Shell", CoolWhite),
        Triple("└─ winword.exe", "PID 4812 · Opened Q4_Invoice_Review.docx", SignalCyan),
        Triple("   └─ pwsh_sim.exe", "PID 5104 · Anomalous Office Child Shell", WarningAmber),
        Triple("      └─ whoami.exe", "PID 5390 · Identity Discovery [INERT]", AlertCoral)
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        nodes.forEachIndexed { idx, (name, detail, color) ->
            val isSelected = selectedNode == idx
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedNode = idx },
                color = if (isSelected) color.copy(alpha = 0.14f) else VoidNavy,
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) color else SubtleDivider
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(name, style = LocalMonoTextStyle.current, color = color, fontWeight = FontWeight.Bold)
                    if (isSelected) {
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConvenientLogVisualizer(reduceMotion: Boolean) {
    val transition = rememberInfiniteTransition(label = "conv_log")
    val pulse by if (!reduceMotion) {
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
            label = "corr"
        )
    } else remember { mutableFloatStateOf(0.8f) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(VoidNavy)
            .padding(8.dp)
    ) {
        val w = size.width
        val h = size.height
        // Left: app-portal (Amber contradiction)
        drawRoundRect(
            color = WarningAmber.copy(alpha = 0.25f * pulse + 0.15f),
            topLeft = Offset(0f, 4f),
            size = Size(w * 0.36f, h - 8f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 2.5f)
        )
        // Right top: proxy-egress, Right bottom: USN Journal (Teal corroborated)
        val pBox = Offset(w * 0.56f, 2f)
        val uBox = Offset(w * 0.56f, h * 0.54f)
        drawRoundRect(
            color = VerifiedTeal.copy(alpha = 0.8f),
            topLeft = pBox,
            size = Size(w * 0.44f, h * 0.40f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.5f)
        )
        drawRoundRect(
            color = VerifiedTeal.copy(alpha = 0.8f),
            topLeft = uBox,
            size = Size(w * 0.44f, h * 0.40f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.5f)
        )
        // Contradiction line
        drawLine(
            color = WarningAmber.copy(alpha = pulse),
            start = Offset(w * 0.36f, h * 0.5f),
            end = Offset(w * 0.56f, h * 0.22f),
            strokeWidth = 2.5f
        )
        // Corroboration link
        drawLine(
            color = SignalCyan.copy(alpha = pulse),
            start = Offset(w * 0.78f, h * 0.42f),
            end = Offset(w * 0.78f, h * 0.54f),
            strokeWidth = 3f
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("app-portal.log (CONTRADICTS)", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
        Text("proxy + USN (CORROBORATED)", style = MaterialTheme.typography.labelSmall, color = VerifiedTeal)
    }
}

@Composable
private fun DetectionGateVisualizer(tuned: Boolean, reduceMotion: Boolean) {
    val transition = rememberInfiniteTransition(label = "det_gate")
    val flow by if (!reduceMotion) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
            label = "tile_flow"
        )
    } else remember { mutableFloatStateOf(0.75f) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("INCOMING EVENTS", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            Text(if (tuned) "TUNED RULE GATE" else "NOISY RULE v0.1", style = MaterialTheme.typography.labelSmall, color = if (tuned) VerifiedTeal else WarningAmber)
            Text("ALERT LANE", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(VoidNavy)
        ) {
            val w = size.width
            val h = size.height
            val gateX = w * 0.48f
            // Gate bar
            drawRoundRect(
                color = if (tuned) VerifiedTeal else WarningAmber,
                topLeft = Offset(gateX - 4f, 6f),
                size = Size(8f, h - 12f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Benign tile (EV-B)
            val bX = w * 0.1f + (w * 0.75f) * flow
            val bY = if (bX > gateX && tuned) h * 0.74f else h * 0.28f
            drawRoundRect(
                color = if (tuned) SlateDim else WarningAmber,
                topLeft = Offset(bX, bY - 6f),
                size = Size(18f, 12f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Suspicious tile (EV-D)
            val sX = w * 0.1f + (w * 0.75f) * ((flow + 0.5f) % 1f)
            drawRoundRect(
                color = SignalCyan,
                topLeft = Offset(sX, h * 0.28f - 6f),
                size = Size(18f, 12f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}
