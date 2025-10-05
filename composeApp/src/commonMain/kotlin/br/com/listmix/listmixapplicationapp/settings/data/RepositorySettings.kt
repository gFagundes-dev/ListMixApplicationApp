package br.com.listmix.listmixapplicationapp.settings.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent

class RepositorySettings {
    fun getSettingsSections(): List<SettingsOptionsItem> {
        return listOf(
            SettingsOptionsItem(
                title = "Perfil",
                icon = Icons.Default.Person,
                section = SectionSettings.MAIN,
                onClick = {} // vazio aqui
            ),
            SettingsOptionsItem(
                title = "Segurança",
                icon = Icons.Default.LockPerson,
                section = SectionSettings.MAIN,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Tela inicial",
                icon = Icons.Default.Home,
                section = SectionSettings.SUB,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Pedidos",
                icon = Icons.Default.Receipt,
                section = SectionSettings.SUB,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Produtos",
                icon = Icons.Default.Inventory2,
                section = SectionSettings.SUB,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Configuração",
                icon = Icons.Default.Settings,
                section = SectionSettings.SUB,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Sobre",
                icon = Icons.Default.Info,
                section = SectionSettings.FINAL,
                onClick = {}
            ),
            SettingsOptionsItem(
                title = "Suporte técnico",
                icon = Icons.Default.SupportAgent,
                section = SectionSettings.FINAL,
                onClick = {}
            )
        )
    }
}