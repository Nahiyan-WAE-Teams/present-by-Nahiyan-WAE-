package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core WAE: Signal Zero Messenger Palette (Signal-Inspired Matte Obsidian & Cyan)
val VoidNavy = Color(0xFF0A0D12)
val ChatWallpaper = Color(0xFF090C11)
val DockSurface = Color(0xFF0F131A)
val DeepSlate = Color(0xFF151B24)
val IncomingBubble = Color(0xFF1C232F)
val ElevatedSlate = Color(0xFF1D2533)
val CardSlate = Color(0xFF242D3D)
val GlassBorder = Color(0xFF2B3548)
val SubtleDivider = Color(0xFF1D2430)

val SignalCyan = Color(0xFF39D5E5)
val SignalCyanDim = Color(0xFF134857)
val SignalViolet = Color(0xFF9B7BFF)
val SignalVioletDim = Color(0xFF342A5E)

val OutgoingBubbleStart = Color(0xFF145976)
val OutgoingBubbleEnd = Color(0xFF1A4B84)

val VerifiedTeal = Color(0xFF42C98A)
val VerifiedTealDim = Color(0xFF163D2F)
val WarningAmber = Color(0xFFF2B84B)
val WarningAmberDim = Color(0xFF423217)
val AlertCoral = Color(0xFFF16B78)
val AlertCoralDim = Color(0xFF472028)

val CoolWhite = Color(0xFFF0F4FA)
val SlateMuted = Color(0xFF9AA7BC)
val SlateDim = Color(0xFF66748A)

// Player Accent & Avatar Swatches
val AccentSwatches = listOf(
    "#39D5E5", // Signal Cyan
    "#9B7BFF", // Signal Violet
    "#42C98A", // Verified Teal
    "#F2B84B", // Amber Pulse
    "#5BA4FC", // Cobalt Node
    "#F472B6"  // Rose Telemetry
)

val AvatarBgSwatches = listOf(
    "#13263E",
    "#1E1B3A",
    "#122F2B",
    "#2E2318",
    "#182234",
    "#2C1829"
)

val ClothingSwatches = listOf(
    "#253B56",
    "#3A2D5C",
    "#1E4D45",
    "#513B22",
    "#2C3548",
    "#4B263B"
)

fun parseHexColor(hex: String, fallback: Color = SignalCyan): Color {
    return try {
        val clean = hex.removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
