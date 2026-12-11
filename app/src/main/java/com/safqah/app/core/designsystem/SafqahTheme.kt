package com.safqah.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import com.safqah.app.core.i18n.I18n
import androidx.compose.ui.unit.LayoutDirection

/**
 * ColorScheme كامل: كل خانة في Material3 معرّفة من البالت بتاعنا،
 * عشان ما يظهرش أي لون افتراضي (بنفسجي) في الشرائح والمنتقيات والحوارات.
 */
private fun SafqahPalette.toColorScheme(): ColorScheme {
    val onSecondary = if (isDark) onAccent else background
    return if (isDark) {
        darkColorScheme(
            primary = accent, onPrimary = onAccent,
            primaryContainer = accentContainer, onPrimaryContainer = onAccentContainer,
            inversePrimary = accentText,
            secondary = accentText, onSecondary = onSecondary,
            secondaryContainer = accentContainer, onSecondaryContainer = onAccentContainer,
            tertiary = success, onTertiary = onAccent,
            tertiaryContainer = surfaceHigh, onTertiaryContainer = text,
            error = danger, onError = onDanger,
            errorContainer = errorContainer, onErrorContainer = danger,
            background = background, onBackground = text,
            surface = background, onSurface = text,
            surfaceVariant = surfaceHighest, onSurfaceVariant = textMuted,
            surfaceTint = accent,
            inverseSurface = text, inverseOnSurface = background,
            outline = outline, outlineVariant = outlineSoft,
            scrim = surfaceLowest,
            surfaceBright = surfaceHighest, surfaceDim = surfaceLowest,
            surfaceContainerLowest = surfaceLowest, surfaceContainerLow = surfaceLow,
            surfaceContainer = surfaceMid, surfaceContainerHigh = surfaceHigh,
            surfaceContainerHighest = surfaceHighest,
        )
    } else {
        lightColorScheme(
            primary = accent, onPrimary = onAccent,
            primaryContainer = accentContainer, onPrimaryContainer = onAccentContainer,
            inversePrimary = accent,
            secondary = accentText, onSecondary = onSecondary,
            secondaryContainer = accentContainer, onSecondaryContainer = onAccentContainer,
            tertiary = success, onTertiary = onSecondary,
            tertiaryContainer = surfaceHigh, onTertiaryContainer = text,
            error = danger, onError = onDanger,
            errorContainer = errorContainer, onErrorContainer = danger,
            background = background, onBackground = text,
            surface = background, onSurface = text,
            surfaceVariant = surfaceHighest, onSurfaceVariant = textMuted,
            surfaceTint = accent,
            inverseSurface = text, inverseOnSurface = background,
            outline = outline, outlineVariant = outlineSoft,
            scrim = text,
            surfaceBright = surfaceLowest, surfaceDim = surfaceHigh,
            surfaceContainerLowest = surfaceLowest, surfaceContainerLow = surfaceLow,
            surfaceContainer = surfaceMid, surfaceContainerHigh = surfaceHigh,
            surfaceContainerHighest = surfaceHighest,
        )
    }
}

@Composable
fun SafqahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(
        LocalLayoutDirection provides if (I18n.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalSafqahPalette provides palette,
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = SafqahTypography,
            shapes = SafqahShapes,
            content = content,
        )
    }
}
