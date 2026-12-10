package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AgroLightColorScheme = lightColorScheme(
    primary = AgroColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AgroColors.PrimarySoft,
    onPrimaryContainer = AgroColors.PrimaryDark,
    secondary = AgroColors.Cacao,
    onSecondary = Color.White,
    secondaryContainer = AgroColors.CacaoSoft,
    onSecondaryContainer = AgroColors.Cacao,
    tertiary = AgroColors.Warn,
    onTertiary = AgroColors.Ink,
    tertiaryContainer = AgroColors.WarnSoft,
    onTertiaryContainer = AgroColors.Ink,
    background = AgroColors.Bg,
    onBackground = AgroColors.Ink,
    surface = AgroColors.Surface,
    onSurface = AgroColors.Ink,
    surfaceVariant = AgroColors.Bg,
    onSurfaceVariant = AgroColors.Muted,
    outline = AgroColors.Line,
    error = AgroColors.Danger,
    onError = Color.White,
    errorContainer = AgroColors.DangerSoft,
    onErrorContainer = AgroColors.Danger,
)

val AgroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun AgroSmartTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AgroLightColorScheme,
        typography = AgroTypography,
        shapes = AgroShapes,
        content = content,
    )
}
