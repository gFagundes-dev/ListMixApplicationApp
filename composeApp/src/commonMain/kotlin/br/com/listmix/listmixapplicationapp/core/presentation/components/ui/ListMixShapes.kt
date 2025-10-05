package br.com.listmix.listmixapplicationapp.core.presentation.components.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Esquema de cores claro (modo padrão)
private val LightColorScheme = lightColorScheme(
    primary = PRIMARY.hexToColor(),
    onPrimary = ON_PRIMARY.hexToColor(),
    primaryContainer = PRIMARY_CONTAINER.hexToColor(),
    onPrimaryContainer = ON_PRIMARY_CONTAINER.hexToColor(),
    secondary = SECONDARY.hexToColor(),
    onSecondary = ON_SECONDARY.hexToColor(),
    secondaryContainer = SECONDARY_CONTAINER.hexToColor(),
    onSecondaryContainer = ON_SECONDARY_CONTAINER.hexToColor(),
    tertiary = TERTIARY.hexToColor(),
    onTertiary = ON_TERTIARY.hexToColor(),
    tertiaryContainer = TERTIARY_CONTAINER.hexToColor(),
    onTertiaryContainer = ON_TERTIARY_CONTAINER.hexToColor(),
    error = ERROR.hexToColor(),
    onError = ON_ERROR.hexToColor(),
    errorContainer = ERROR_CONTAINER.hexToColor(),
    onErrorContainer = ON_ERROR_CONTAINER.hexToColor(),
    background = BACKGROUND.hexToColor(),
    onBackground = TEXT_PRIMARY.hexToColor(),
    surface = SURFACE.hexToColor(),
    onSurface = ON_SURFACE.hexToColor(),
    //surfaceVariant = SURFACE_VARIANT.hexToColor(),
    onSurfaceVariant = ON_SURFACE_VARIANT.hexToColor(),
    //outline = OUTLINE.hexToColor(),
    outlineVariant = OUTLINE_VARIANT.hexToColor(),
    scrim = SCRIM.hexToColor()
)

// Esquema de cores escuro (mantido para o futuro se necessário)
private val DarkColorScheme = darkColorScheme(
    primary = PRIMARY.hexToColor(),
    onPrimary = ON_PRIMARY.hexToColor(),
    primaryContainer = PRIMARY_CONTAINER.hexToColor(),
    onPrimaryContainer = ON_PRIMARY_CONTAINER.hexToColor(),
    secondary = SECONDARY.hexToColor(),
    onSecondary = ON_SECONDARY.hexToColor(),
    secondaryContainer = SECONDARY_CONTAINER.hexToColor(),
    onSecondaryContainer = ON_SECONDARY_CONTAINER.hexToColor(),
    tertiary = TERTIARY.hexToColor(),
    onTertiary = ON_TERTIARY.hexToColor(),
    tertiaryContainer = TERTIARY_CONTAINER.hexToColor(),
    onTertiaryContainer = ON_TERTIARY_CONTAINER.hexToColor(),
    error = ERROR.hexToColor(),
    onError = ON_ERROR.hexToColor(),
    errorContainer = ERROR_CONTAINER.hexToColor(),
    onErrorContainer = ON_ERROR_CONTAINER.hexToColor(),
    background = INVERSE_SURFACE.hexToColor(),
    onBackground = INVERSE_ON_SURFACE.hexToColor(),
    surface = INVERSE_SURFACE.hexToColor(),
    onSurface = INVERSE_ON_SURFACE.hexToColor(),
    //surfaceVariant = SURFACE_VARIANT.hexToColor(),
    onSurfaceVariant = ON_SURFACE_VARIANT.hexToColor(),
    //outline = OUTLINE.hexToColor(),
    outlineVariant = OUTLINE_VARIANT.hexToColor(),
    scrim = SCRIM.hexToColor()
)

@Composable
fun TrovataTheme(
    darkTheme: Boolean = false, // Forçando tema claro como padrão
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val typography = Typography(
        displayLarge = ListMixTypography.displayLarge,
        displayMedium = ListMixTypography.displayMedium,
        displaySmall = ListMixTypography.displaySmall,
        headlineLarge = ListMixTypography.headlineLarge,
        headlineMedium = ListMixTypography.headlineMedium,
        headlineSmall = ListMixTypography.headlineSmall,
        titleLarge = ListMixTypography.titleLarge,
        titleMedium = ListMixTypography.titleMedium,
        titleSmall = ListMixTypography.titleSmall,
        bodyLarge = ListMixTypography.bodyLarge,
        bodyMedium = ListMixTypography.bodyMedium,
        bodySmall = ListMixTypography.bodySmall,
        labelLarge = ListMixTypography.labelLarge,
        labelMedium = ListMixTypography.labelMedium,
        labelSmall = ListMixTypography.labelSmall
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
