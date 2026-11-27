package com.talkcalc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.talkcalc.data.ThemeMode

data class CalculatorColors(
    val numberButtonBg: Color,
    val numberButtonText: Color,
    val operatorButtonBg: Color,
    val operatorButtonText: Color,
    val functionButtonBg: Color,
    val functionButtonText: Color,
    val equalsButtonBg: Color,
    val equalsButtonText: Color,
    val clearButtonBg: Color,
    val clearButtonText: Color,
    val displayBg: Color,
    val displayText: Color,
    val displaySubText: Color,
    val buttonBorderColor: Color,
    val isHighContrast: Boolean
)

val LocalCalculatorColors = staticCompositionLocalOf {
    CalculatorColors(
        numberButtonBg = HighContrastSurface,
        numberButtonText = HighContrastWhite,
        operatorButtonBg = HighContrastSurfaceVariant,
        operatorButtonText = HighContrastYellow,
        functionButtonBg = HighContrastSurfaceVariant,
        functionButtonText = HighContrastYellow,
        equalsButtonBg = HighContrastYellow,
        equalsButtonText = HighContrastBlack,
        clearButtonBg = HighContrastSurfaceVariant,
        clearButtonText = HighContrastOrange,
        displayBg = HighContrastBlack,
        displayText = HighContrastYellow,
        displaySubText = HighContrastWhite,
        buttonBorderColor = HighContrastBorder,
        isHighContrast = true
    )
}

private val HighContrastColorScheme = darkColorScheme(
    primary = HighContrastYellow,
    onPrimary = HighContrastBlack,
    primaryContainer = HighContrastYellowVariant,
    onPrimaryContainer = HighContrastBlack,
    secondary = HighContrastOrange,
    onSecondary = HighContrastBlack,
    background = HighContrastBlack,
    onBackground = HighContrastYellow,
    surface = HighContrastSurface,
    onSurface = HighContrastWhite,
    surfaceVariant = HighContrastSurfaceVariant,
    onSurfaceVariant = HighContrastYellow,
    outline = HighContrastBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.Black,
    secondary = DarkSecondary,
    onSecondary = Color.Black,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkText,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = LightSecondary,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightText,
    outline = LightBorder
)

@Composable
fun TalkCalcTheme(
    themeMode: ThemeMode = ThemeMode.HIGH_CONTRAST_YELLOW,
    content: @Composable () -> Unit
) {
    val (colorScheme, calcColors) = when (themeMode) {
        ThemeMode.HIGH_CONTRAST_YELLOW -> {
            HighContrastColorScheme to CalculatorColors(
                numberButtonBg = Color(0xFF181818),
                numberButtonText = HighContrastWhite,
                operatorButtonBg = Color(0xFF242424),
                operatorButtonText = HighContrastYellow,
                functionButtonBg = Color(0xFF242424),
                functionButtonText = HighContrastYellow,
                equalsButtonBg = HighContrastYellow,
                equalsButtonText = HighContrastBlack,
                clearButtonBg = Color(0xFF2D1515),
                clearButtonText = Color(0xFFFF5252),
                displayBg = HighContrastBlack,
                displayText = HighContrastYellow,
                displaySubText = HighContrastWhite,
                buttonBorderColor = HighContrastBorder,
                isHighContrast = true
            )
        }
        ThemeMode.DARK -> {
            DarkColorScheme to CalculatorColors(
                numberButtonBg = Color(0xFF262626),
                numberButtonText = Color.White,
                operatorButtonBg = Color(0xFF333D47),
                operatorButtonText = Color(0xFF90CAF9),
                functionButtonBg = Color(0xFF37474F),
                functionButtonText = Color(0xFF80CBC4),
                equalsButtonBg = Color(0xFF1976D2),
                equalsButtonText = Color.White,
                clearButtonBg = Color(0xFF3E2723),
                clearButtonText = Color(0xFFFF8A80),
                displayBg = Color(0xFF121212),
                displayText = Color.White,
                displaySubText = Color(0xFFB0BEC5),
                buttonBorderColor = Color(0xFF424242),
                isHighContrast = false
            )
        }
        ThemeMode.LIGHT -> {
            LightColorScheme to CalculatorColors(
                numberButtonBg = Color.White,
                numberButtonText = Color(0xFF212121),
                operatorButtonBg = Color(0xFFE3F2FD),
                operatorButtonText = Color(0xFF0D47A1),
                functionButtonBg = Color(0xFFE0F2F1),
                functionButtonText = Color(0xFF004D40),
                equalsButtonBg = Color(0xFF1565C0),
                equalsButtonText = Color.White,
                clearButtonBg = Color(0xFFFFEBEE),
                clearButtonText = Color(0xFFC62828),
                displayBg = Color(0xFFFAFAFA),
                displayText = Color(0xFF212121),
                displaySubText = Color(0xFF616161),
                buttonBorderColor = Color(0xFFBDBDBD),
                isHighContrast = false
            )
        }
    }

    CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
