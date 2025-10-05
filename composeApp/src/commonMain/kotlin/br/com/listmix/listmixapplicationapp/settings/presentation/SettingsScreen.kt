package br.com.listmix.listmixapplicationapp.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Person2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar.SearchListMixBar
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute
import br.com.listmix.listmixapplicationapp.settings.data.SettingsOptionsItem
import br.com.listmix.listmixapplicationapp.settings.presentation.components.CardSettingsOptions
import br.com.listmix.listmixapplicationapp.settings.presentation.components.SettingsSection
import br.com.listmix.listmixapplicationapp.settings.state.SettingsViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel = koinInject()
) {
    val items = settingsViewModel.settingsItems.map { item ->
        when (item.title) {
            "Perfil" -> item.copy(onClick = { /**/ })
            "Segurança" -> item.copy(onClick = { /**/ })
            "Tela inicial" -> item.copy(onClick = {
                navController.navigate(DestinationRoute.Home) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })

            "Pedidos" -> item.copy(onClick = {
                navController.navigate(DestinationRoute.Order) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })

            "Produtos" -> item.copy(onClick = {
                navController.navigate(DestinationRoute.Products) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })

            "Configuração" -> item.copy(onClick = { /* Já estamos em Settings */ })
            "Sobre" -> item.copy(onClick = { /**/ })
            "Suporte técnico" -> item.copy(onClick = { /**/ })
            else -> item.copy(onClick = { /**/ })
        }
    }

    // Agrupar itens por seções
    val myDataItems = items.filter {
        it.title in listOf("Perfil", "Segurança")
    }
    val menuAppItems = items.filter {
        it.title in listOf("Tela inicial", "Pedidos", "Produtos", "Configuração")
    }
    val supportItems = items.filter {
        it.title in listOf("Sobre", "Suporte técnico")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ListMixColors.white)
    ) {
        Column(
            modifier = Modifier
                .padding(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = ListMixDimension.verticalSpacingSmall
                )

        ) {
            Text(
                text = "Configurações",
                style = ListMixTypography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // Usando um Spacer para um controle preciso do espaço, como no exemplo.
            Spacer(modifier = Modifier.height(16.dp))

            var searchText by remember { mutableStateOf("") }

            SearchListMixBar(
                placeholder = "Buscar em configurações",
                initialValue = searchText,
                onSearchChange = { newText ->
                    searchText = newText
                },
                modifier = Modifier.fillMaxWidth() // Garante que a barra ocupe a largura
            )
        }

        // LazyColumn para a lista com seções
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Seção: Meus dados
            item {
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = ListMixDimension.horizontalSpacingSmall,
                            vertical = ListMixDimension.verticalSpacingSmall
                        )
                ) {
                    SettingsSection(
                        title = "Meus dados",
                        items = myDataItems
                    )
                }
            }

            // Seção: Menu aplicativo
            item {
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = ListMixDimension.horizontalSpacingSmall,
                            vertical = ListMixDimension.verticalSpacingSmall
                        )
                ) {
                    SettingsSection(
                        title = "Menu aplicativo",
                        items = menuAppItems
                    )
                }
            }

            // Seção: Suporte
            item {
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = ListMixDimension.horizontalSpacingSmall,
                            vertical = ListMixDimension.verticalSpacingSmall
                        )
                ) {
                    SettingsSection(
                        title = "Suporte",
                        items = supportItems
                    )

                    Spacer(Modifier.height(ListMixDimension.space16))

                    Button(
                        onClick = { },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ListMixColors.actionRed
                        )
                    ){
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ListMixDimension.space8)
                        ) {
                            Text(
                                text = "Sair"
                            )
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = null,
                                tint = ListMixColors.white
                            )
                        }
                    }
                }
            }


        }
    }
}