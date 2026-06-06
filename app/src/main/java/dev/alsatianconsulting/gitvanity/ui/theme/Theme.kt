package dev.alsatianconsulting.gitvanity.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = OnOrange,
    primaryContainer = OrangeContainer,
    onPrimaryContainer = OnOrangeContainer,
    secondary = OrangeDark,
    onSecondary = OnOrange,
    secondaryContainer = OrangeContainer,
    onSecondaryContainer = OnOrangeContainer,
    tertiary = OrangeDark,
    onTertiary = OnOrange,
)

private val DarkColorScheme = darkColorScheme(
    primary = OrangeLight,
    onPrimary = OnOrangeContainer,
    primaryContainer = OrangeDarker,
    onPrimaryContainer = OrangeContainer,
    secondary = OrangeLight,
    onSecondary = OnOrangeContainer,
    secondaryContainer = OrangeDark,
    onSecondaryContainer = OrangeContainer,
    tertiary = OrangeContainer,
    onTertiary = OnOrangeContainer,
)

@Composable
fun GitVanityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
