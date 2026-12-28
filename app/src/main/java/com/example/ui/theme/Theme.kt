package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val cardBorder: Color,
    val surfaceSubtle: Color,
    val primaryTint: Color,
    val accentGold: Color,
    val accentGoldSoft: Color,
    val accentGoldText: Color,
    val infoIconTint: Color,
    val infoContainer: Color
)

private val LightSemanticColors = SemanticColors(
    success = HarborGreen,
    successContainer = HarborGreenSoft,
    onSuccessContainer = OnSuccessContainer,
    warning = HarborOrange,
    warningContainer = HarborOrangeSoft,
    onWarningContainer = OnWarningContainer,
    danger = ErrorTextRed,
    dangerContainer = HarborRedSoft,
    onDangerContainer = OnErrorContainerRed,
    cardBorder = OceanBorder,
    surfaceSubtle = SurfaceSubtle,
    primaryTint = OceanMist,
    accentGold = SignalGold,
    accentGoldSoft = SignalGoldSoft,
    accentGoldText = SignalAmberText,
    infoIconTint = OceanBright,
    infoContainer = SecondaryContainerBlue
)

private val DarkSemanticColors = SemanticColors(
    success = Color(0xFF56D48C),
    successContainer = Color(0xFF103725),
    onSuccessContainer = Color(0xFFC5FFC8),
    warning = Color(0xFFFFB25E),
    warningContainer = Color(0xFF3E260B),
    onWarningContainer = Color(0xFFFFEEDE),
    danger = Color(0xFFFF8686),
    dangerContainer = Color(0xFF42171A),
    onDangerContainer = Color(0xFFFFDAD6),
    cardBorder = DarkBorder,
    surfaceSubtle = DarkSurfaceElevated,
    primaryTint = Color(0xFF123654),
    accentGold = SignalGold,
    accentGoldSoft = Color(0xFF3B2809),
    accentGoldText = Color(0xFFFFD18A),
    infoIconTint = OceanSky,
    infoContainer = Color(0xFF13395B)
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = OceanDeep,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerBlue,
    onPrimaryContainer = OceanMidnight,
    secondary = OceanBright,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainerBlue,
    onSecondaryContainer = OnSecondaryContainerBlue,
    tertiary = OceanSky,
    onTertiary = Color(0xFF001D35),
    tertiaryContainer = OceanMist,
    onTertiaryContainer = OceanDeep,
    background = OceanFoam,
    onBackground = TextNavy,
    surface = SurfaceWhite,
    onSurface = TextNavy,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSlate,
    outline = OutlineSlate,
    outlineVariant = OceanBorder,
    error = HarborRed,
    onError = Color.White,
    errorContainer = HarborRedSoft,
    onErrorContainer = OnErrorContainerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = OceanSky,
    onPrimary = OceanMidnight,
    primaryContainer = Color(0xFF103B5E),
    onPrimaryContainer = Color(0xFFD8ECFF),
    secondary = Color(0xFF5BC0F8),
    onSecondary = OceanMidnight,
    secondaryContainer = Color(0xFF10364D),
    onSecondaryContainer = Color(0xFFCDEEFF),
    tertiary = SignalGold,
    onTertiary = OceanMidnight,
    tertiaryContainer = Color(0xFF3B2809),
    onTertiaryContainer = Color(0xFFFFD18A),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFFF8686),
    onError = Color(0xFF3D0C0E),
    errorContainer = Color(0xFF42171A),
    onErrorContainer = Color(0xFFFFC1C1)
)

// Stitch shape tokens: sm=8dp, button/input=12dp, card=16dp, dialog=18dp
private val MyCrewShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyCrewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semantics = if (darkTheme) DarkSemanticColors else LightSemanticColors
    androidx.compose.runtime.CompositionLocalProvider(LocalSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MyCrewTypography,
            shapes = MyCrewShapes,
            content = content
        )
    }
}

object MyCrewColors {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}
