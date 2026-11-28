package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WaeSignalAvatar(
    size: Dp,
    modifier: Modifier = Modifier,
    showPulse: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val infiniteTransition = rememberInfiniteTransition(label = "wae_avatar")
    val angle by if (!reduceMotion && showPulse) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing)
            ),
            label = "ring_rot"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }
    val scanY by if (!reduceMotion && showPulse) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scan_y"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = (size.toPx() * 0.055f).coerceAtLeast(2f)
            val r = (this.size.minDimension - strokePx) / 2f
            rotate(degrees = angle) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(SignalCyan, SignalViolet, SignalCyan.copy(alpha = 0.15f), SignalCyan)
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2, r * 2),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(size * 0.84f)
                .clip(CircleShape)
                .background(VoidNavy),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.wae_app_icon),
                contentDescription = stringResource(id = R.string.cd_wae_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!reduceMotion && showPulse) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val yPos = this.size.height * scanY
                    drawLine(
                        color = SignalCyan.copy(alpha = 0.22f),
                        start = Offset(0f, yPos),
                        end = Offset(this.size.width, yPos),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerCustomAvatar(
    profile: PlayerProfile,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(profile.accentColorHex, SignalCyan)
    val bgColor = parseHexColor(profile.backgroundColorHex, Color(0xFF13263E))
    val clothColor = parseHexColor(profile.clothingColorHex, Color(0xFF253B56))

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(width = (size * 0.055f).coerceAtLeast(2.dp), color = accent, shape = CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(bgColor.copy(alpha = 0.95f), VoidNavy)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f

            // Subtle telemetry grid circle behind avatar
            drawCircle(
                color = accent.copy(alpha = 0.14f),
                radius = w * 0.39f,
                center = Offset(cx, h * 0.48f),
                style = Stroke(width = 1.5f)
            )

            // Shoulders / jacket
            val shoulderPath = Path().apply {
                moveTo(w * 0.14f, h * 1.02f)
                cubicTo(w * 0.16f, h * 0.72f, w * 0.30f, h * 0.67f, cx, h * 0.68f)
                cubicTo(w * 0.70f, h * 0.67f, w * 0.84f, h * 0.72f, w * 0.86f, h * 1.02f)
                close()
            }
            drawPath(shoulderPath, color = clothColor)
            // Collar accent V-trim
            drawLine(
                color = accent.copy(alpha = 0.85f),
                start = Offset(w * 0.37f, h * 0.71f),
                end = Offset(cx, h * 0.84f),
                strokeWidth = w * 0.028f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = accent.copy(alpha = 0.85f),
                start = Offset(w * 0.63f, h * 0.71f),
                end = Offset(cx, h * 0.84f),
                strokeWidth = w * 0.028f,
                cap = StrokeCap.Round
            )

            // Neck
            drawRoundRect(
                color = Color(0xFF9EB3CE),
                topLeft = Offset(cx - w * 0.08f, h * 0.56f),
                size = Size(w * 0.16f, h * 0.15f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )

            // Head silhouette (adjusted softly by preset)
            val headColor = when (profile.avatarPreset) {
                AvatarPreset.OPERATIVE -> Color(0xFFD6E2F0)
                AvatarPreset.ANALYST -> Color(0xFFC8D7EA)
                AvatarPreset.ARCHITECT -> Color(0xFFE0E8F5)
                AvatarPreset.SENTINEL -> Color(0xFFB7C7DD)
            }
            val headWidth = when (profile.avatarPreset) {
                AvatarPreset.SENTINEL -> w * 0.34f
                AvatarPreset.ANALYST -> w * 0.31f
                else -> w * 0.32f
            }
            drawOval(
                color = headColor,
                topLeft = Offset(cx - headWidth / 2f, h * 0.24f),
                size = Size(headWidth, h * 0.38f)
            )

            // Hair style layer
            val hairColor = when (profile.avatarPreset) {
                AvatarPreset.OPERATIVE -> Color(0xFF141E30)
                AvatarPreset.ANALYST -> Color(0xFF282442)
                AvatarPreset.ARCHITECT -> Color(0xFF1D3042)
                AvatarPreset.SENTINEL -> Color(0xFF101824)
            }
            when (profile.hairStyle) {
                HairStyle.SHORT_CROP -> {
                    drawArc(
                        color = hairColor,
                        startAngle = 185f,
                        sweepAngle = 170f,
                        useCenter = true,
                        topLeft = Offset(cx - headWidth * 0.54f, h * 0.21f),
                        size = Size(headWidth * 1.08f, h * 0.25f)
                    )
                }
                HairStyle.SIDE_SWEPT -> {
                    val hair = Path().apply {
                        moveTo(cx - headWidth * 0.54f, h * 0.40f)
                        cubicTo(cx - headWidth * 0.58f, h * 0.18f, cx + headWidth * 0.45f, h * 0.16f, cx + headWidth * 0.54f, h * 0.36f)
                        cubicTo(cx + headWidth * 0.22f, h * 0.29f, cx - headWidth * 0.18f, h * 0.31f, cx - headWidth * 0.54f, h * 0.40f)
                        close()
                    }
                    drawPath(hair, color = hairColor)
                }
                HairStyle.LONG_LAYER -> {
                    drawRoundRect(
                        color = hairColor,
                        topLeft = Offset(cx - headWidth * 0.58f, h * 0.22f),
                        size = Size(headWidth * 1.16f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    // Redraw inner face over hair backdrop
                    drawOval(
                        color = headColor,
                        topLeft = Offset(cx - headWidth * 0.46f, h * 0.27f),
                        size = Size(headWidth * 0.92f, h * 0.35f)
                    )
                }
                HairStyle.CURLY_TOP -> {
                    listOf(-0.34f, -0.15f, 0.05f, 0.24f, 0.38f).forEachIndexed { idx, xOff ->
                        drawCircle(
                            color = hairColor,
                            radius = w * (if (idx % 2 == 0) 0.085f else 0.095f),
                            center = Offset(cx + headWidth * xOff, h * 0.25f)
                        )
                    }
                }
                HairStyle.BUZZ -> {
                    drawArc(
                        color = hairColor.copy(alpha = 0.72f),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = Offset(cx - headWidth * 0.5f, h * 0.22f),
                        size = Size(headWidth, h * 0.20f)
                    )
                }
                HairStyle.HOODED_COLLAR -> {
                    drawArc(
                        color = hairColor,
                        startAngle = 165f,
                        sweepAngle = 210f,
                        useCenter = true,
                        topLeft = Offset(cx - headWidth * 0.60f, h * 0.20f),
                        size = Size(headWidth * 1.20f, h * 0.38f)
                    )
                    drawOval(
                        color = headColor,
                        topLeft = Offset(cx - headWidth * 0.44f, h * 0.27f),
                        size = Size(headWidth * 0.88f, h * 0.34f)
                    )
                }
            }

            // Minimalist calm eyes
            val eyeY = h * 0.43f
            drawCircle(color = VoidNavy, radius = w * 0.022f, center = Offset(cx - w * 0.065f, eyeY))
            drawCircle(color = VoidNavy, radius = w * 0.022f, center = Offset(cx + w * 0.065f, eyeY))

            // Subtle smile / composed expression
            drawArc(
                color = VoidNavy.copy(alpha = 0.65f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.05f, h * 0.48f),
                size = Size(w * 0.10f, h * 0.05f),
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
            )

            // Accessory layer
            when (profile.accessory) {
                AvatarAccessory.NONE -> Unit
                AvatarAccessory.GLASSES -> {
                    val gw = w * 0.11f
                    val gh = h * 0.075f
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(cx - w * 0.135f, eyeY - gh / 2f),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
                        style = Stroke(width = w * 0.02f)
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(cx + w * 0.025f, eyeY - gh / 2f),
                        size = Size(gw, gh),
                        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
                        style = Stroke(width = w * 0.02f)
                    )
                    drawLine(
                        color = accent,
                        start = Offset(cx - w * 0.025f, eyeY),
                        end = Offset(cx + w * 0.025f, eyeY),
                        strokeWidth = w * 0.02f
                    )
                }
                AvatarAccessory.HEADSET -> {
                    drawArc(
                        color = accent,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - headWidth * 0.60f, h * 0.21f),
                        size = Size(headWidth * 1.20f, h * 0.36f),
                        style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(cx + headWidth * 0.46f, h * 0.37f),
                        size = Size(w * 0.07f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                }
                AvatarAccessory.VISOR -> {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.80f),
                        topLeft = Offset(cx - headWidth * 0.46f, eyeY - h * 0.045f),
                        size = Size(headWidth * 0.92f, h * 0.09f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                }
                AvatarAccessory.EARPIECE -> {
                    drawCircle(
                        color = accent,
                        radius = w * 0.036f,
                        center = Offset(cx + headWidth * 0.50f, h * 0.45f)
                    )
                    drawLine(
                        color = accent,
                        start = Offset(cx + headWidth * 0.48f, h * 0.47f),
                        end = Offset(cx + w * 0.06f, h * 0.52f),
                        strokeWidth = w * 0.02f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun SignalBannerArtwork(
    theme: CoverTheme,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val infiniteTransition = rememberInfiniteTransition(label = "banner_art")
    val phase by if (!reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing)
            ),
            label = "wave_phase"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.8f) }
    }

    Canvas(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(VoidNavy, DeepSlate, ElevatedSlate)
                )
            )
    ) {
        val w = size.width
        val h = size.height

        // Base subtle grid
        val step = 34f
        var x = 0f
        while (x < w) {
            drawLine(
                color = accentColor.copy(alpha = 0.06f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f
            )
            x += step
        }
        var y = 0f
        while (y < h) {
            drawLine(
                color = accentColor.copy(alpha = 0.05f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
            y += step
        }

        when (theme) {
            CoverTheme.SIGNAL_GRID -> {
                for (i in 0..2) {
                    val path = Path()
                    val yMid = h * (0.38f + i * 0.16f)
                    var px = 0f
                    while (px <= w) {
                        val py = yMid + sin((px / w) * 4.5f * PI.toFloat() + phase + i) * (h * 0.09f)
                        if (px == 0f) path.moveTo(px, py) else path.lineTo(px, py)
                        px += 12f
                    }
                    drawPath(
                        path = path,
                        color = if (i == 1) accentColor.copy(alpha = 0.55f) else SignalViolet.copy(alpha = 0.32f),
                        style = Stroke(width = if (i == 1) 3f else 1.8f, cap = StrokeCap.Round)
                    )
                }
            }
            CoverTheme.TELEMETRY_WAVE -> {
                val bars = 28
                val barW = w / bars
                for (i in 0 until bars) {
                    val norm = (sin(i * 0.48f + phase) + 1f) / 2f
                    val bh = h * (0.14f + norm * 0.52f)
                    drawRoundRect(
                        color = if (i % 4 == 0) SignalViolet.copy(alpha = 0.45f) else accentColor.copy(alpha = 0.30f),
                        topLeft = Offset(i * barW + 4f, h - bh),
                        size = Size((barW - 8f).coerceAtLeast(3f), bh),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            CoverTheme.NODE_CONSTELLATION -> {
                val pts = listOf(
                    Offset(w * 0.14f, h * 0.32f),
                    Offset(w * 0.34f, h * 0.62f),
                    Offset(w * 0.54f, h * 0.28f),
                    Offset(w * 0.72f, h * 0.58f),
                    Offset(w * 0.88f, h * 0.30f)
                )
                for (i in 0 until pts.size - 1) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.36f),
                        start = pts[i],
                        end = pts[i + 1],
                        strokeWidth = 2f
                    )
                }
                pts.forEachIndexed { idx, p ->
                    val pulse = 7f + sin(phase + idx) * 2.5f
                    drawCircle(color = accentColor.copy(alpha = 0.25f), radius = pulse * 2f, center = p)
                    drawCircle(color = if (idx % 2 == 0) accentColor else SignalViolet, radius = 5f, center = p)
                }
            }
            CoverTheme.PACKET_STREAM -> {
                for (row in 0..4) {
                    val ry = h * (0.20f + row * 0.16f)
                    drawLine(
                        color = GlassBorder.copy(alpha = 0.5f),
                        start = Offset(0f, ry),
                        end = Offset(w, ry),
                        strokeWidth = 1.5f
                    )
                    val offsetNorm = ((phase / (2f * PI.toFloat())) + row * 0.23f) % 1f
                    val packetX = offsetNorm * w
                    drawRoundRect(
                        color = if (row % 2 == 0) accentColor else SignalViolet,
                        topLeft = Offset(packetX, ry - 4f),
                        size = Size(28f, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelEmblem(
    iconType: ChannelIconType,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val icon = when (iconType) {
        ChannelIconType.SIGNAL_INTAKE -> Icons.Rounded.GraphicEq
        ChannelIconType.PACKET_TRAIL -> Icons.Rounded.Hub
        ChannelIconType.ENDPOINT_ECHO -> Icons.Rounded.AccountTree
        ChannelIconType.WEB_BREACH -> Icons.Rounded.Language
        ChannelIconType.THREAT_MAP -> Icons.Rounded.Radar
        ChannelIconType.DETECTION_LAB -> Icons.Rounded.Tune
        ChannelIconType.INCIDENT_ROOM -> Icons.Rounded.VerifiedUser
    }
    val tint = when {
        isLocked -> SlateDim
        iconType == ChannelIconType.INCIDENT_ROOM -> VerifiedTeal
        iconType == ChannelIconType.DETECTION_LAB -> SignalViolet
        iconType == ChannelIconType.ENDPOINT_ECHO -> WarningAmber
        else -> SignalCyan
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isLocked) DeepSlate else tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isLocked) Icons.Rounded.Lock else icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SimulatedEvidenceBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SignalCyan.copy(alpha = 0.13f),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = SignalCyan,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stringResource(id = R.string.simulated_evidence_badge),
                style = MaterialTheme.typography.labelSmall,
                color = SignalCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WaeTypingBubble(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "typing_dots")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        WaeSignalAvatar(size = 28.dp, showPulse = false)
        Spacer(Modifier.width(8.dp))
        Surface(
            color = IncomingBubble,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 5.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..2) {
                    val dotAlpha by if (!reduceMotion) {
                        transition.animateFloat(
                            initialValue = 0.25f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(480, delayMillis = i * 140),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "dot_$i"
                        )
                    } else {
                        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.75f) }
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SlateMuted.copy(alpha = dotAlpha))
                    )
                }
            }
        }
    }
}

