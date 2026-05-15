package com.gandhasiri.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Sandalwood Colour Palette ──────────────────────────────────────────────
val SandalDark    = Color(0xFF4A2C0A)   // deep sandalwood brown
val SandalMid     = Color(0xFF7B4A1E)   // warm chestnut
val SandalLight   = Color(0xFFC8864B)   // sandalwood tan
val SandalCream   = Color(0xFFFDF6EC)   // parchment / cream
val ForestGreen   = Color(0xFF2E7D32)   // forest green
val HeartwoodGold = Color(0xFFD4A017)   // heartwood gold
val SandalBg      = Color(0xFFF5ECD7)   // warm background
val ErrorRed      = Color(0xFFB00020)
val White         = Color(0xFFFFFFFF)
val TextDark      = Color(0xFF1C1B1F)

private val LightColorScheme = lightColorScheme(
    primary          = SandalMid,
    onPrimary        = White,
    primaryContainer = Color(0xFFFFDDB8),
    onPrimaryContainer = SandalDark,
    secondary        = ForestGreen,
    onSecondary      = White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = Color(0xFF1B5E20),
    tertiary         = HeartwoodGold,
    onTertiary       = White,
    tertiaryContainer= Color(0xFFFFF8E1),
    onTertiaryContainer = Color(0xFF7B5800),
    background       = SandalCream,
    onBackground     = SandalDark,
    surface          = White,
    onSurface        = SandalDark,
    surfaceVariant   = Color(0xFFF3E5D0),
    onSurfaceVariant = SandalMid,
    error            = ErrorRed,
    onError          = White,
    outline          = SandalLight,
)

@Composable
fun GandhaSiriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = GandhaSiriTypography,
        content     = content
    )
}
