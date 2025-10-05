package br.com.listmix.listmixapplicationapp.core.presentation.components.ui

import androidx.compose.ui.graphics.Color

fun String.hexToColor(): Color {
    val cleaned = this.removePrefix("#")
    val colorInt = cleaned.toLong(16)

    return when (cleaned.length) {
        6 -> Color(
            red = ((colorInt shr 16) and 0xFF) / 255f,
            green = ((colorInt shr 8) and 0xFF) / 255f,
            blue = (colorInt and 0xFF) / 255f,
            alpha = 1f
        )
        8 -> Color(
            alpha = ((colorInt shr 24) and 0xFF) / 255f,
            red = ((colorInt shr 16) and 0xFF) / 255f,
            green = ((colorInt shr 8) and 0xFF) / 255f,
            blue = (colorInt and 0xFF) / 255f
        )
        else -> throw IllegalArgumentException("Invalid hex color format: $this")
    }
}

// Cores principais do design

const val YELLOW: String = "#FFBE00"

const val Black: String = "#000000"
const val BACKGROUND: String = "#FFFFFF"
const val PRIMARY: String = "#0065AD"
const val FILTER_GREEN: String = "#377047"
const val ACTION_GREEN: String = "#C9DD00"
const val ACTION_RED: String = "#FE2725"
const val SYNC_GRAY: String = "#616161"
const val GRAY_DARK: String = "FF2C2C2C"

// Cores de texto
const val TEXT_PRIMARY: String = "#1C1C1C"
const val TEXT_SECONDARY: String = "#801C1C1C"


// Cores para Material3 ColorScheme
const val PRIMARY_CONTAINER: String = "#1A0065AD"
const val ON_PRIMARY: String = "#FFFFFF"
const val ON_PRIMARY_CONTAINER: String = PRIMARY

const val SECONDARY: String = FILTER_GREEN
const val ON_SECONDARY: String = "#FFFFFF"
const val SECONDARY_CONTAINER: String = "#1A377047"
const val ON_SECONDARY_CONTAINER: String = FILTER_GREEN

const val TERTIARY: String = ACTION_GREEN
const val ON_TERTIARY: String = "#000000"
const val TERTIARY_CONTAINER: String = "#1AC9DD00"
const val ON_TERTIARY_CONTAINER: String = ACTION_GREEN

const val ERROR: String = ACTION_RED
const val ON_ERROR: String = "#FFFFFF"
const val ERROR_CONTAINER: String = "#1AFE2725"
const val ON_ERROR_CONTAINER: String = ACTION_RED

const val SURFACE: String = BACKGROUND
const val ON_SURFACE: String = TEXT_PRIMARY
const val ON_SURFACE_VARIANT: String = TEXT_SECONDARY

const val OUTLINE_VARIANT: String = "#EEEEEE"

const val INVERSE_SURFACE: String = "#1C1C1C"
const val INVERSE_ON_SURFACE: String = "#FFFFFF"
const val SCRIM: String = "#52000000"

// Cores adicionais do código do colega
const val MENU_GRAY: String = "#333333"
const val GRAY_CARD: String = "#FF6B7280"
const val MENU_SELECTED_BLUE: String = "#98C9F1"
const val YELLOW_LIGHT: String = "#FFF9E6"
const val WHITE: String = "#FFFFFF"
const val GREEN_D: String = "#2E7D32"
const val DIVIDER: String = "#E0E0E0" // Cor para divisores de conteúdo

const val CARD_YELLOW_PRIMARY: String = "#FFF7BE" // Amarelo principal de fundo
const val CARD_YELLOW_VARIANT1: String = "#94551F"


object ListMixColors {
    // Cores principais do design
    val yellow = YELLOW.hexToColor()
    val black = Black.hexToColor()
    val background = BACKGROUND.hexToColor()
    val primary = PRIMARY.hexToColor()
    val filterGreen = FILTER_GREEN.hexToColor()
    val actionGreen = ACTION_GREEN.hexToColor()
    val actionRed = ACTION_RED.hexToColor()
    val syncGray = SYNC_GRAY.hexToColor()
    val grayCard = GRAY_CARD.hexToColor()

    val grayDark = GRAY_DARK.hexToColor()

    // Cores de texto
    val textPrimary = TEXT_PRIMARY.hexToColor()
    val textSecondary = TEXT_SECONDARY.hexToColor()


    // Cores para Material3 ColorScheme
    val primaryContainer = PRIMARY_CONTAINER.hexToColor()
    val onPrimary = ON_PRIMARY.hexToColor()
    val onPrimaryContainer = ON_PRIMARY_CONTAINER.hexToColor()

    val onSecondary = ON_SECONDARY.hexToColor()

    val tertiary = TERTIARY.hexToColor()

    val error = ERROR.hexToColor()
    val onError = ON_ERROR.hexToColor()

    val surface = SURFACE.hexToColor()
    val onSurfaceVariant = ON_SURFACE_VARIANT.hexToColor()

    val outlineVariant = OUTLINE_VARIANT.hexToColor()

    // Cores adicionais do colega
    val menuGray = MENU_GRAY.hexToColor()
    val menuSelectedBlue = MENU_SELECTED_BLUE.hexToColor()
    val yellowLight = YELLOW_LIGHT.hexToColor()
    val white = WHITE.hexToColor()
    val greenD = GREEN_D.hexToColor()
    val divider = DIVIDER.hexToColor() // Cor para divisores de conteúdo

    // Card selected infosSales
    val cardYellowPrimary = CARD_YELLOW_PRIMARY.hexToColor()
    val cardYellowVariant1 = CARD_YELLOW_VARIANT1.hexToColor()

}
