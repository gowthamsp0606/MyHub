package com.gowth.myhub.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Colors
val LightBackground = Color(0xFFF4F6F5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE7ECE9)
val LightPrimary = Color(0xFF2F8F6B) // Deep green
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD6F0E4)
val LightOnPrimaryContainer = Color(0xFF003824)
val LightTextPrimary = Color(0xFF12161A)
val LightTextSecondary = Color(0xFF5B6B63)
val LightCardBorder = Color(0x0F000000) // 6% black

// Dark Colors
val DarkBackground = Color(0xFF0B0F0D)
val DarkAmoledBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF121815)
val DarkSurfaceVariant = Color(0xFF1A221E)
val DarkPrimary = Color(0xFFBFE6D6) // Pale mint
val DarkOnPrimary = Color(0xFF0B2A1F)
val DarkPrimaryContainer = Color(0xFF1B4E3B)
val DarkOnPrimaryContainer = Color(0xFFD6F0E4)
val DarkTextPrimary = Color(0xFFE8EEEA)
val DarkTextSecondary = Color(0xFF9AA8A0)
val DarkCardBorder = Color(0x14FFFFFF) // 8% white

// Semantic Tokens
val SuccessLight = Color(0xFF287A54)
val SuccessDark = Color(0xFF72D99E)
val SuccessContainerLight = Color(0xFFE0F3EA)
val SuccessContainerDark = Color(0xFF163E2B)

val WarningLight = Color(0xFFA15C00)
val WarningDark = Color(0xFFFFB870)
val WarningContainerLight = Color(0xFFFFECCC)
val WarningContainerDark = Color(0xFF4A2B00)

val DangerLight = Color(0xFFBA1A1A)
val DangerDark = Color(0xFFFFB4AB)
val DangerContainerLight = Color(0xFFFFDAD6)
val DangerContainerDark = Color(0xFF5A1414)

val StreakFlameLight = Color(0xFFE65100)
val StreakFlameDark = Color(0xFFFF8A65)

// Chart Colors
val ChartGreen = Color(0xFF2F8F6B)
val ChartMint = Color(0xFF72D99E)
val ChartTeal = Color(0xFF2B9EA0)
val ChartAmber = Color(0xFFFFB870)
val ChartPurple = Color(0xFFA575D6)

@Immutable
data class HubSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerContainer: Color,
    val streakFlame: Color,
    val cardBorder: Color,
    val chartColors: List<Color>
)

val LocalHubSemanticColors = staticCompositionLocalOf {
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
}
