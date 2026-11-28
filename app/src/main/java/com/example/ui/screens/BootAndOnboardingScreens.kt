package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvatarPreset
import com.example.model.PlayerProfile
import com.example.ui.components.PlayerCustomAvatar
import com.example.ui.components.SimulatedEvidenceBadge
import com.example.ui.components.WaeSignalAvatar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun BootScreen(
    isLoaded: Boolean,
    onBootComplete: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    var visible by remember { mutableStateOf(false) }

    val progressAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(if (reduceMotion) 1f else 1.05f) }

    LaunchedEffect(Unit) {
        visible = true
        if (!reduceMotion) {
            scaleAnim.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(isLoaded) {
        if (isLoaded) {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (reduceMotion) 550 else 2100,
                    easing = FastOutSlowInEasing
                )
            )
            delay(if (reduceMotion) 120L else 280L)
            onBootComplete()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "boot_fx")
    val shimmerPhase by if (!reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
            label = "shimmer"
        )
    } else remember { mutableFloatStateOf(0.5f) }

    val glitchClock by if (!reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing)),
            label = "glitch_clock"
        )
    } else remember { mutableFloatStateOf(0f) }

    val pulseAlpha by if (!reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "pulse_dot"
        )
    } else remember { mutableFloatStateOf(0.9f) }

    val pct = (progressAnim.value * 100).toInt().coerceIn(0, 100)
    // Short, crisp non-strobing glitch bursts at 3 distinct moments in the cycle (only while loading < 98%)
    val isGlitchBurst = !reduceMotion && pct < 98 && (
        (glitchClock in 0.16f..0.22f) ||
            (glitchClock in 0.52f..0.57f) ||
            (glitchClock in 0.80f..0.86f)
        )
    val glitchShiftPx = if (isGlitchBurst) {
        if (glitchClock < 0.5f) 14f else -16f
    } else 0f

    val phaseLabel = when {
        pct < 35 -> "ESTABLISHING SIGNAL ZERO…"
        pct < 72 -> "LOADING SIMULATED ARTIFACTS…"
        pct < 98 -> "SYNCING WAE CHANNEL…"
        else -> "SECURE LINK VERIFIED"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidNavy)
    ) {
        // Full-bleed custom splash artwork with subtle slow zoom + momentary horizontal glitch slice
        Image(
            painter = painterResource(id = R.drawable.wae_loading_bg),
            contentDescription = "WAE: Signal Zero splash artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
        )

        // Chromatic cyan/violet displaced slice bands during micro-glitch bursts
        if (isGlitchBurst) {
            val band1Top = ((glitchClock * 3.1f) % 0.65f) + 0.12f
            val band2Top = ((glitchClock * 5.7f) % 0.60f) + 0.20f

            Image(
                painter = painterResource(id = R.drawable.wae_loading_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix().apply { setToScale(0.35f, 1.15f, 1.35f, 0.55f) }
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val top1 = size.height * band1Top
                        val bot1 = top1 + size.height * 0.055f
                        clipRect(left = 0f, top = top1, right = size.width, bottom = bot1) {
                            this@drawWithContent.drawContent()
                        }
                    }
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        translationX = glitchShiftPx
                    }
            )

            Image(
                painter = painterResource(id = R.drawable.wae_loading_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix().apply { setToScale(1.1f, 0.45f, 1.4f, 0.50f) }
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val top2 = size.height * band2Top
                        val bot2 = top2 + size.height * 0.040f
                        clipRect(left = 0f, top = top2, right = size.width, bottom = bot2) {
                            this@drawWithContent.drawContent()
                        }
                    }
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        translationX = -glitchShiftPx * 1.2f
                    }
            )
        }

        // Subtle atmospheric gradient only at top edge and lower dock so center artwork stays crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to VoidNavy.copy(alpha = 0.35f),
                        0.18f to Color.Transparent,
                        0.64f to Color.Transparent,
                        0.85f to VoidNavy.copy(alpha = 0.78f),
                        1.0f to VoidNavy.copy(alpha = 0.96f)
                    )
                )
        )

        // Subtle CRT scanlines, glitch interference bars & floating telemetry motes
        if (!reduceMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Faint ambient scanlines
                val scanStep = 7.dp.toPx()
                var sy = 0f
                while (sy < h) {
                    drawLine(
                        color = VoidNavy.copy(alpha = 0.16f),
                        start = Offset(0f, sy),
                        end = Offset(w, sy),
                        strokeWidth = 1f
                    )
                    sy += scanStep
                }

                // Drifting cyan scan sweep line
                val sweepY = ((shimmerPhase + 0.25f) % 1f) * h
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, SignalCyan.copy(alpha = 0.12f), Color.Transparent),
                        startY = sweepY - 18f,
                        endY = sweepY + 18f
                    ),
                    topLeft = Offset(0f, sweepY - 18f),
                    size = Size(w, 36f)
                )

                // Crisp horizontal glitch interference bars during bursts
                if (isGlitchBurst) {
                    val bars = 4
                    for (b in 0 until bars) {
                        val yPos = h * (((glitchClock * (b + 2) * 1.37f) % 0.82f) + 0.08f)
                        val barW = w * (0.28f + ((b * 0.19f) % 0.48f))
                        val barX = ((glitchClock * 900f * (b + 1)) % (w - barW).coerceAtLeast(1f))
                        drawRect(
                            color = (if (b % 2 == 0) SignalCyan else SignalViolet).copy(alpha = 0.42f),
                            topLeft = Offset(barX, yPos),
                            size = Size(barW, if (b % 2 == 0) 3.dp.toPx() else 1.8.dp.toPx())
                        )
                    }
                }

                for (i in 0 until 12) {
                    val xNorm = ((i * 0.173f) % 1f)
                    val yOffset = ((shimmerPhase + i * 0.11f) % 1f)
                    val px = xNorm * w + sin(yOffset * 6.28f + i) * 14f
                    val py = h * (0.95f - yOffset * 0.35f)
                    val c = if (i % 2 == 0) SignalCyan else SignalViolet
                    drawCircle(
                        color = c.copy(alpha = (1f - yOffset) * 0.38f),
                        radius = if (i % 3 == 0) 3.5f else 2.2f,
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Frosted Top-Right Skip Pill
        Surface(
            onClick = onBootComplete,
            color = VoidNavy.copy(alpha = 0.62f),
            shape = CircleShape,
            border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.42f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 14.dp, end = 16.dp)
                .minimumInteractiveComponentSize()
                .testTag("skip_boot_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("Skip", style = MaterialTheme.typography.labelLarge, color = CoolWhite)
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = SignalCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Premium Frosted Bottom Loading Console
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Surface(
                color = VoidNavy.copy(alpha = 0.84f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(SignalCyan.copy(alpha = 0.60f), SignalViolet.copy(alpha = 0.60f))
                    )
                ),
                modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pct >= 98) VerifiedTeal else SignalCyan.copy(alpha = pulseAlpha)
                                    )
                            )
                            Box {
                                if (isGlitchBurst) {
                                    Text(
                                        text = phaseLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SignalCyan.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        modifier = Modifier.offset(x = (-2).dp, y = 0.dp)
                                    )
                                    Text(
                                        text = phaseLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SignalViolet.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        modifier = Modifier.offset(x = 2.dp, y = 0.dp)
                                    )
                                }
                                Text(
                                    text = phaseLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (pct >= 98) VerifiedTeal else CoolWhite,
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Custom Precision Glow Loading Bar
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                    ) {
                        val barH = 8.dp.toPx()
                        val topY = (size.height - barH) / 2f
                        val radius = CornerRadius(barH / 2f, barH / 2f)

                        // Recessed track
                        drawRoundRect(
                            color = DeepSlate,
                            topLeft = Offset(0f, topY),
                            size = Size(size.width, barH),
                            cornerRadius = radius
                        )

                        // Precision forensic tick markers on track
                        val segments = 10
                        for (s in 1 until segments) {
                            val tx = size.width * (s.toFloat() / segments)
                            drawLine(
                                color = VoidNavy.copy(alpha = 0.8f),
                                start = Offset(tx, topY),
                                end = Offset(tx, topY + barH),
                                strokeWidth = 1.5f
                            )
                        }

                        val fillW = (size.width * progressAnim.value).coerceAtLeast(if (progressAnim.value > 0f) barH else 0f)
                        if (fillW > 0f) {
                            // Outer glow bloom
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        SignalCyan.copy(alpha = 0.25f),
                                        SignalViolet.copy(alpha = 0.30f)
                                    ),
                                    startX = 0f,
                                    endX = fillW
                                ),
                                topLeft = Offset(0f, topY - 2.dp.toPx()),
                                size = Size(fillW, barH + 4.dp.toPx()),
                                cornerRadius = CornerRadius(barH, barH)
                            )

                            // Core vibrant gradient bar
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(SignalCyan, Color(0xFF6B9BFF), SignalViolet),
                                    startX = 0f,
                                    endX = size.width
                                ),
                                topLeft = Offset(0f, topY),
                                size = Size(fillW, barH),
                                cornerRadius = radius
                            )

                            // Animated specular highlight sweep inside filled bar
                            if (!reduceMotion && fillW > 24f) {
                                val sweepW = 34.dp.toPx()
                                val sweepX = (shimmerPhase * (fillW + sweepW)) - sweepW
                                val clampedStart = sweepX.coerceIn(0f, fillW)
                                val clampedEnd = (sweepX + sweepW).coerceIn(0f, fillW)
                                if (clampedEnd > clampedStart) {
                                    drawRoundRect(
                                        color = CoolWhite.copy(alpha = 0.35f),
                                        topLeft = Offset(clampedStart, topY),
                                        size = Size(clampedEnd - clampedStart, barH),
                                        cornerRadius = radius
                                    )
                                }
                            }

                            // Glowing leading tip orb
                            drawCircle(
                                color = CoolWhite,
                                radius = 4.dp.toPx(),
                                center = Offset(fillW - 2.dp.toPx(), size.height / 2f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "OFFLINE SIMULATION · ZERO LIVE TARGETS",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                        Text(
                            text = "v1.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalViolet
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    initialProfile: PlayerProfile,
    onEnterChannels: (callsign: String, accentHex: String, preset: AvatarPreset) -> Unit
) {
    var callsign by remember { mutableStateOf(if (initialProfile.displayName == "Signal") "" else initialProfile.displayName) }
    var selectedAccent by remember { mutableStateOf(initialProfile.accentColorHex) }
    var selectedPreset by remember { mutableStateOf(initialProfile.avatarPreset) }
    val previewProfile = remember(callsign, selectedAccent, selectedPreset) {
        val clean = callsign.trim().ifBlank { "Signal" }
        initialProfile.copy(
            displayName = clean,
            accentColorHex = selectedAccent,
            avatarPreset = selectedPreset
        )
    }
    val previewHandle = remember(callsign) {
        val base = callsign.trim().lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "signal" }.take(16)
        "@$base.ops"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidNavy)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WaeSignalAvatar(size = 64.dp)
                Spacer(Modifier.height(2.dp))
                Text("WAE: Signal Zero", style = MaterialTheme.typography.headlineMedium, color = CoolWhite)
                Text("@wae.signal · Offline Forensic Messenger", style = MaterialTheme.typography.labelMedium, color = SignalCyan)
            }

            // Signal-Style Incoming Welcome Bubble from WAE
            Surface(
                color = IncomingBubble,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 5.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Channel open. I'm WAE—your guide for forensic reasoning and Purple Team analysis.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CoolWhite
                    )
                    Text(
                        text = "Every case inside these channels uses synthetic logs, documentation IPs, and fictional domains. Nothing connects to real networks or devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SimulatedEvidenceBadge()
                        Text(
                            text = "100% Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedTeal
                        )
                    }
                }
            }

            // Clean Grouped Player Profile Card
            Surface(
                color = DeepSlate,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PlayerCustomAvatar(profile = previewProfile, size = 64.dp)
                        Column {
                            Text(
                                text = previewProfile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = CoolWhite
                            )
                            Text(
                                text = previewHandle,
                                style = MaterialTheme.typography.labelMedium,
                                color = parseHexColor(selectedAccent)
                            )
                            Text(
                                text = "Local profile · No account required",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                    }

                    OutlinedTextField(
                        value = callsign,
                        onValueChange = { if (it.length <= 20) callsign = it },
                        label = { Text("Choose your callsign") },
                        placeholder = { Text("e.g., Signal, Cipher, Nova") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("callsign_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = parseHexColor(selectedAccent),
                            unfocusedBorderColor = SubtleDivider,
                            focusedTextColor = CoolWhite,
                            unfocusedTextColor = CoolWhite
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text("Avatar Preset", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvatarPreset.entries.forEach { preset ->
                            val selected = preset == selectedPreset
                            FilterChip(
                                selected = selected,
                                onClick = { selectedPreset = preset },
                                label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = parseHexColor(selectedAccent).copy(alpha = 0.22f),
                                    selectedLabelColor = CoolWhite
                                )
                            )
                        }
                    }

                    Text("Signal Accent", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AccentSwatches.forEach { hex ->
                            val c = parseHexColor(hex)
                            val active = hex == selectedAccent
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (active) 3.dp else 1.dp,
                                        color = if (active) CoolWhite else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAccent = hex }
                                    .minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = VerifiedTeal, modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(id = R.string.simulated_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }

            Button(
                onClick = {
                    onEnterChannels(callsign.ifBlank { "Signal" }, selectedAccent, selectedPreset)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("enter_channels_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = parseHexColor(selectedAccent),
                    contentColor = VoidNavy
                )
            ) {
                Text("Continue to Chats", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
