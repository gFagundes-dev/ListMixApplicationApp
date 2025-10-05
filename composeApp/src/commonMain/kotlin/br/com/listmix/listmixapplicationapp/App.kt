package br.com.listmix.listmixapplicationapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.NavigationWrapperUI
import br.com.listmix.listmixapplicationapp.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinContext

@Composable
@Preview
internal fun App(
) = AppTheme {
    KoinContext {
        Scaffold(modifier = Modifier.fillMaxSize()) {
            NavigationWrapperUI()
        }
    }
}
