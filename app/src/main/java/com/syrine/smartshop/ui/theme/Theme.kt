package com.syrine.smartshop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BabyPink,           // Couleur principale - Baby Pink
    onPrimary = DarkBurgundy,     // Texte sur primary
    primaryContainer = Burgundy,   // Container primary
    onPrimaryContainer = LightPink, // Texte sur container

    secondary = BurgundyDark,      // Couleur secondaire - Burgundy foncé
    onSecondary = BabyPink,        // Texte sur secondary
    secondaryContainer = DarkBurgundy,
    onSecondaryContainer = PinkLight,

    tertiary = AccentPink,         // Accent rose
    onTertiary = DarkBurgundy,

    background = Color(0xFF1A0811), // Fond très sombre burgundy
    onBackground = LightPink,       // Texte sur fond

    surface = Color(0xFF2A1219),    // Surface sombre
    onSurface = BabyPink,           // Texte sur surface

    surfaceVariant = Color(0xFF3A1A25),
    onSurfaceVariant = PinkLight,

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val LightColorScheme = lightColorScheme(
    primary = Burgundy,            // Couleur principale - Burgundy
    onPrimary = Color.White,       // Texte sur primary
    primaryContainer = LightPink,  // Container primary rose clair
    onPrimaryContainer = DarkBurgundy, // Texte sur container

    secondary = BabyPink,          // Couleur secondaire - Baby Pink
    onSecondary = Burgundy,        // Texte sur secondary
    secondaryContainer = PinkLight,
    onSecondaryContainer = DarkBurgundy,

    tertiary = BurgundyLight,      // Accent burgundy clair
    onTertiary = Color.White,

    background = Color(0xFFFFFBFE), // Fond blanc cassé
    onBackground = DarkBurgundy,    // Texte sur fond

    surface = Color.White,          // Surface blanche
    onSurface = Burgundy,           // Texte sur surface

    surfaceVariant = LightPink,
    onSurfaceVariant = Burgundy,

    error = Color(0xFFBA1A1A),
    onError = Color.White
)

@Composable
fun SmartShopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color désactivé pour utiliser notre palette personnalisée
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}