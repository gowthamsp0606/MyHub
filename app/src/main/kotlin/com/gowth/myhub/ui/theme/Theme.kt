package com.gowth.myhub.ui.theme

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.gowth.myhub.data.preferences.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkPrimary,
    onSecondary = DarkOnPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardBorder,
    error = DangerDark,
    onError = DarkBackground,
    errorContainer = DangerContainerDark,
    onErrorContainer = DangerDark
)

private val AmoledDarkColorScheme = DarkColorScheme.copy(
    background = DarkAmoledBackground,
    surface = Color(0xFF0F1512),
    surfaceVariant = Color(0xFF16201B),
    outline = Color(0x253E5C4E)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightPrimary,
    onSecondary = LightOnPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightCardBorder,
    error = DangerLight,
    onError = LightOnPrimary,
    errorContainer = DangerContainerLight,
    onErrorContainer = DangerLight
)

val MaterialTheme.hubColors: HubSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalHubSemanticColors.current

@Composable
fun MyHubTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isAmoledBlack: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) {
                if (isAmoledBlack) dynamicDarkColorScheme(context).copy(background = DarkAmoledBackground)
                else dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }
        darkTheme -> {
            if (isAmoledBlack) AmoledDarkColorScheme else DarkColorScheme
        }
        else -> LightColorScheme
    }

    val semanticColors = if (darkTheme) {
        HubSemanticColors(
            success = SuccessDark,
            onSuccess = DarkBackground,
            successContainer = SuccessContainerDark,
            warning = WarningDark,
            onWarning = DarkBackground,
            warningContainer = WarningContainerDark,
            danger = DangerDark,
            onDanger = DarkBackground,
            dangerContainer = DangerContainerDark,
            streakFlame = StreakFlameDark,
            cardBorder = DarkCardBorder,
            chartColors = listOf(ChartMint, ChartTeal, ChartAmber, ChartPurple, ChartGreen)
        )
    } else {
        HubSemanticColors(
            success = SuccessLight,
            onSuccess = LightOnPrimary,
            successContainer = SuccessContainerLight,
            warning = WarningLight,
            onWarning = LightOnPrimary,
            warningContainer = WarningContainerLight,
            danger = DangerLight,
            onDanger = LightOnPrimary,
            dangerContainer = DangerContainerLight,
            streakFlame = StreakFlameLight,
            cardBorder = LightCardBorder,
            chartColors = listOf(ChartGreen, ChartTeal, ChartAmber, ChartPurple, ChartMint)
        )
    }

    val themeTarget = remember(darkTheme, isAmoledBlack, dynamicColor, colorScheme, semanticColors) {
        colorScheme to semanticColors
    }

    Crossfade(
        targetState = themeTarget,
        animationSpec = tween(durationMillis = 200),
        label = "ThemeCrossfade"
    ) { (currentScheme, currentSemantic) ->
        CompositionLocalProvider(LocalHubSemanticColors provides currentSemantic) {
            MaterialTheme(
                colorScheme = currentScheme,
                typography = Typography,
                content = content
            )
        }
    }
}
