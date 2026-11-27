package com.cornerpocket.pos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidionBg = Color(0xFF06110E)
val SurfaceCard = Color(0xFF0E1F1A)
val SurfaceElevated = Color(0xFF152C25)
val EmeraldPrimary = Color(0xFF10B981)
val EmeraldGlow = Color(0xFF34D399)
val GoldAccent = Color(0xFFF59E0B)
val CrimsonAlert = Color(0xFFEF4444)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)
val BorderSubtle = Color(0xFF1F3D34)

private val BilliardDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF022C22),
    secondary = GoldAccent,
    onSecondary = Color(0xFF1F1300),
    background = ObsidionBg,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = CrimsonAlert,
    outline = BorderSubtle
)

@Composable
fun BilliardPosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BilliardDarkColorScheme,
        content = content
    )
}
