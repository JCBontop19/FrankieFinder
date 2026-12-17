// Theme.kt: The Material theme that wraps every screen.
package com.example.frankiefinder.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** The colors used in dark mode when dynamic color isn't available. */
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

/** The colors used in light mode when dynamic color isn't available. */
private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

/**
 * Applies the app's colors and text styles to everything inside it.
 * @param darkTheme (Boolean) true to use dark colors; follows the phone's setting by default.
 * @param dynamicColor (Boolean) true to use colors from the user's wallpaper on Android 12+.
 * @param content (@Composable () -> Unit) the UI to apply the theme to.
 * @return (Unit) nothing; draws the content with the theme.
 */
@Composable
fun FrankieFinderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Wallpaper colors only exist on Android 12 (S) and newer
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}