package com.nura.calendar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.nura.calendar.data.settings.AppLanguage
import com.nura.calendar.data.settings.AppThemeMode
import com.nura.calendar.ui.i18n.LocalAppLanguage
import com.nura.calendar.ui.i18n.LocalAppStrings
import com.nura.calendar.ui.i18n.stringsForLanguage

private val LightColorScheme = lightColorScheme(
    primary = NuraAzurePrimary,
    onPrimary = Color.White,
    primaryContainer = NuraAzureContainerLight,
    onPrimaryContainer = NuraOnAzureContainerLight,
    secondary = NuraAmberAccent,
    onSecondary = Color.White,
    background = NuraBackgroundLight,
    onBackground = Color(0xFF18222C),
    surface = NuraSurfaceLight,
    onSurface = Color(0xFF18222C),
    surfaceVariant = Color(0xFFE5EDF3),
    onSurfaceVariant = Color(0xFF475866),
    error = HolidayRedOnLight,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = NuraAzurePrimaryDark,
    onPrimary = Color(0xFF003549),
    primaryContainer = NuraAzureContainerDark,
    onPrimaryContainer = NuraOnAzureContainerDark,
    secondary = NuraAmberAccent,
    onSecondary = Color(0xFF2B1700),
    background = NuraBackgroundDark,
    onBackground = Color(0xFFE3EBF2),
    surface = NuraSurfaceDark,
    onSurface = Color(0xFFE3EBF2),
    surfaceVariant = Color(0xFF22313D),
    onSurfaceVariant = Color(0xFFA9BAC7),
    error = HolidayRedOnDark,
    onError = Color(0xFF490005)
)

@Composable
fun isNuraDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
}

@Composable
fun NuraTheme(
    language: AppLanguage = AppLanguage.PERSIAN,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = isNuraDarkTheme(themeMode)
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = when (language) {
        AppLanguage.PERSIAN -> LayoutDirection.Rtl
        AppLanguage.ENGLISH -> LayoutDirection.Ltr
    }
    val strings = stringsForLanguage(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppLanguage provides language,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NuraTypography,
            content = content
        )
    }
}
