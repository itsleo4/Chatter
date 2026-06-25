package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CyanPrimary,
    secondary = BlueSecondary,
    background = DeepBlack,
    surface = DarkCardSurface,
    onPrimary = DeepBlack,
    onSecondary = TextLight,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = GlassySurface,
    onSurfaceVariant = TextSecondary,
    error = AlertPink
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BlueSecondary,
    secondary = CyanPrimary,
    background = TextLight,
    surface = Color(0xFFF0F4F8),
    onPrimary = Color.White,
    onSecondary = DeepBlack,
    onBackground = DeepBlack,
    onSurface = DeepBlack,
    error = AlertPink
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to dark for CHATTR
  dynamicColor: Boolean = false, // Force CHATTR premium brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
