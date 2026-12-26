package com.wiperz.app.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.ui.graphics.Color

val OledBlack = Color(0xFF000000)
val SurfaceLow = Color(0xFF0A0A0D)
val SurfaceDefault = Color(0xFF121216)
val SurfaceHigh = Color(0xFF1A1A20)
val SurfaceHighest = Color(0xFF23232A)

val WiperZEmerald = Color(0xFF46E6A4)
val WiperZOnEmerald = Color(0xFF003824)
val WiperZEmeraldContainer = Color(0xFF0B5138)
val WiperZOnEmeraldContainer = Color(0xFF9BFFCE)
val WiperZCyan = Color(0xFF66D9EF)
val WiperZAmber = Color(0xFFFFC857)
val WiperZDanger = Color(0xFFFF5C6C)

val WiperZDarkAccentScheme: ColorScheme = darkColorScheme(
    primary = WiperZEmerald,
    onPrimary = WiperZOnEmerald,
    primaryContainer = WiperZEmeraldContainer,
    onPrimaryContainer = WiperZOnEmeraldContainer,
    secondary = WiperZCyan,
    onSecondary = Color(0xFF003542),
    secondaryContainer = Color(0xFF004E60),
    onSecondaryContainer = Color(0xFFB6EEFF),
    tertiary = WiperZAmber,
    onTertiary = Color(0xFF3F2E00),
    tertiaryContainer = Color(0xFF5B4300),
    onTertiaryContainer = Color(0xFFFFE09A),
    error = WiperZDanger,
    onError = Color(0xFF4D000D),
    errorContainer = Color(0xFF7A0019),
    onErrorContainer = Color(0xFFFFD9DE),
    background = OledBlack,
    onBackground = Color(0xFFECECEE),
    surface = OledBlack,
    onSurface = Color(0xFFECECEE),
    surfaceVariant = SurfaceHighest,
    onSurfaceVariant = Color(0xFFB2B2BE),
    outline = Color(0xFF4B4B57),
    outlineVariant = Color(0xFF24242D),
)

/**
 * Forces pure OLED black (#000000) base background & surface while optionally preserving
 * Material You dynamic accent colors on Android 12+.
 */
fun oledColorScheme(context: Context, useDynamicColor: Boolean): ColorScheme {
    val base = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context)
    } else {
        WiperZDarkAccentScheme
    }
    return base.copy(
        background = OledBlack,
        surface = OledBlack,
        surfaceDim = OledBlack,
        surfaceBright = SurfaceHighest,
        surfaceContainerLowest = OledBlack,
        surfaceContainerLow = SurfaceLow,
        surfaceContainer = SurfaceDefault,
        surfaceContainerHigh = SurfaceHigh,
        surfaceContainerHighest = SurfaceHighest,
    )
}
