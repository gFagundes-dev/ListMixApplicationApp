package br.com.listmix.listmixapplicationapp.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.ListMixNavigationBar
import br.com.listmix.listmixapplicationapp.home.presentation.HomeScreen

@Preview(
    name = "Tela Home",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF
)
@Composable
fun HomeScreenPreview(){
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HomeScreen()
        }
    }
}