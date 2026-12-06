package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SheruDarkColorScheme =
  darkColorScheme(
    primary = SheruRoyalGold,
    onPrimary = SheruObsidian,
    secondary = SheruElectricBlue,
    onSecondary = SheruObsidian,
    tertiary = SheruBrightGold,
    background = SheruObsidian,
    onBackground = SheruTextPrimary,
    surface = SheruSurface,
    onSurface = SheruTextPrimary,
    surfaceVariant = SheruSurfaceElevated,
    onSurfaceVariant = SheruTextSecondary,
    outline = SheruBorder,
    error = SheruCrimson,
  )

@Composable
fun SheruGamingTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = SheruDarkColorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  SheruGamingTheme(content = content)
}
