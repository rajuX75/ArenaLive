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
    primary = Color(0xFF10FF70),
    secondary = Color(0xFF1B1C26),
    tertiary = Color(0xFFFF9800),
    background = Color(0xFF07080F),
    surface = Color(0xFF11121B)
  )

private val LightColorScheme =
  darkColorScheme( // Override with dark scheme by default to reduce eye strain for late-night viewing
    primary = Color(0xFF10FF70),
    secondary = Color(0xFF1B1C26),
    tertiary = Color(0xFFFF9800),
    background = Color(0xFF07080F),
    surface = Color(0xFF11121B)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true for eye protection during late match viewing
  dynamicColor: Boolean = false, // Disable dynamic colors to keep stadium branded style
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
