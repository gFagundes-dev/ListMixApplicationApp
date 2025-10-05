package br.com.listmix.listmixapplicationapp.settings.data

import androidx.compose.ui.graphics.vector.ImageVector


enum class SectionSettings { MAIN, SUB, FINAL}

data class SettingsOptionsItem(
    val title: String,
    val icon: ImageVector? = null,
    val section: SectionSettings,
    val onClick: () -> Unit
)