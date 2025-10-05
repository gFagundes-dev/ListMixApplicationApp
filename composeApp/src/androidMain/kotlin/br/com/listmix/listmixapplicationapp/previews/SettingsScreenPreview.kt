package br.com.listmix.listmixapplicationapp.previews

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import br.com.listmix.listmixapplicationapp.settings.presentation.SettingsScreen

@Preview (
    name = "Tela de configuracoes",
    showBackground = true,
    backgroundColor = 0xFFFFFF
)
@Composable
fun SettingsScreenPreview(){
    MaterialTheme {
        //SettingsScreen(navController)
    }
}