package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AscentDesignTokens(
    val screenMargin: Dp = 22.dp,
    val cardRadius: Dp = 14.dp,
    val buttonRadius: Dp = 10.dp,
    val hairlineWidth: Dp = 1.dp,
    val brassAccent: Color = AscentBrass,
    val brassSurface: Color = AscentBrassSoft,
    val hairlineBorder: Color = AscentHairlineLight,
    val statusDone: Color = AscentSageGreen,
    val statusDoneBg: Color = AscentSageBgLight,
    val statusSoon: Color = AscentAmberSoon,
    val statusSoonBg: Color = AscentAmberBgLight,
    val statusOverdue: Color = AscentBrickRed,
    val statusOverdueBg: Color = AscentBrickBgLight,
    val isDark: Boolean = false
)

val LocalAscentTokens = staticCompositionLocalOf { AscentDesignTokens() }

private val LightColorScheme = lightColorScheme(
    primary = AscentNavy,
    onPrimary = Color.White,
    primaryContainer = AscentLightBlue,
    onPrimaryContainer = AscentNavyDeep,
    secondary = AscentBrass,
    onSecondary = Color.White,
    secondaryContainer = AscentBrassSoft,
    onSecondaryContainer = AscentNavyDeep,
    tertiary = AscentSageGreen,
    onTertiary = Color.White,
    background = AscentIvoryBg,
    onBackground = AscentTextPrimaryLight,
    surface = AscentCardLight,
    onSurface = AscentTextPrimaryLight,
    surfaceVariant = AscentSurfaceVariantLight,
    onSurfaceVariant = AscentTextSecondaryLight,
    outline = AscentHairlineLight,
    error = AscentBrickRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = AscentLightBlue,
    onPrimary = AscentDarkBg,
    primaryContainer = AscentNavy,
    onPrimaryContainer = Color.White,
    secondary = AscentBrass,
    onSecondary = AscentDarkBg,
    secondaryContainer = Color(0xFF33291A),
    onSecondaryContainer = AscentBrassSoft,
    tertiary = Color(0xFF77B288),
    onTertiary = AscentDarkBg,
    background = AscentDarkBg,
    onBackground = AscentTextPrimaryDark,
    surface = AscentCardDark,
    onSurface = AscentTextPrimaryDark,
    surfaceVariant = AscentSurfaceVariantDark,
    onSurfaceVariant = AscentTextSecondaryDark,
    outline = AscentHairlineDark,
    error = Color(0xFFE07A7A),
    onError = AscentDarkBg
)

val AscentShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun AscentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tokens = if (darkTheme) {
        AscentDesignTokens(
            brassAccent = AscentBrass,
            brassSurface = Color(0xFF2B2318),
            hairlineBorder = AscentHairlineDark,
            statusDone = Color(0xFF7AC28E),
            statusDoneBg = AscentSageBgDark,
            statusSoon = Color(0xFFE5AA55),
            statusSoonBg = AscentAmberBgDark,
            statusOverdue = Color(0xFFE57373),
            statusOverdueBg = AscentBrickBgDark,
            isDark = true
        )
    } else {
        AscentDesignTokens()
    }

    CompositionLocalProvider(LocalAscentTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AscentShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    AscentTheme(darkTheme = darkTheme, content = content)
}
