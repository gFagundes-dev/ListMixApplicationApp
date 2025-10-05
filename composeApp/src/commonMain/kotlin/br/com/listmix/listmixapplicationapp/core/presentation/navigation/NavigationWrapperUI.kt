package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import co.touchlab.kermit.Logger


@Composable
fun NavigationWrapperUI(
    //innerPadding: PaddingValues,
) {
    val navController = rememberNavController()
    var selectedNavigationIndex by remember { mutableStateOf(0) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sincronizar o índice selecionado com a rota atual
    LaunchedEffect(navBackStackEntry) {
        Logger.d("NavigationDebug") { "Current route: $currentRoute" }

        val hierarchy = when {
            currentRoute?.contains("Home") == true -> {
                selectedNavigationIndex = 0
                ScreenIndex.ScreenHierarchy.HOME
            }
            currentRoute?.contains("Products") == true -> {
                selectedNavigationIndex = 1
                ScreenIndex.ScreenHierarchy.PRODUCTS
            }
            currentRoute?.contains("Sends") == true -> {
                selectedNavigationIndex = 3
                ScreenIndex.ScreenHierarchy.SENDS_ORDER
            }
            currentRoute?.contains("Order") == true -> {
                selectedNavigationIndex = 2
                ScreenIndex.ScreenHierarchy.ORDER
            }
            currentRoute?.contains("Settings") == true -> {
                selectedNavigationIndex = 4
                ScreenIndex.ScreenHierarchy.SETTINGS
            }
            else -> {
                selectedNavigationIndex = 0
                ScreenIndex.ScreenHierarchy.HOME
            }
        }

        ScreenIndex.updateCurrentScreen(hierarchy)
        Logger.d("NavigationDebug") { "Updated hierarchy: $hierarchy, index: $selectedNavigationIndex" }
    }

    val updateIndexAndNavigate: (DestinationRoute, Int) -> Unit = { destination, index ->
        Logger.d("NavigationDebug") { "Navigate clicked: $destination, index: $index" }

        // Navegar apenas se não estivermos já na tela de destino
        if (selectedNavigationIndex != index) {
            val hierarchy = ScreenIndex.mapDestinationToHierarchy(destination)
            ScreenIndex.updateCurrentScreen(hierarchy)

            navController.navigate(destination) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Logger.d("NavigationDebug") { "Navigation executed to: $destination" }
    }

    // Lista única de rotas que não devem mostrar a barra de navegação
    val routesWithoutNavBar = listOf(
        "ProductsOrder",
        "DetailsOrderItens",
    )

    // Verifica se deve mostrar a barra de navegação baseado na rota atual
    val showNavBar = currentRoute?.let { route ->
        // A rota NÃO deve conter nenhum padrão da lista
        val isExcluded = routesWithoutNavBar.any { pattern ->
            route == pattern || route.startsWith("$pattern/") || route.startsWith("$pattern?") || route.contains(
                pattern
            )
        }
        !isExcluded
    } != false // Se currentRoute for null, mostra a barra por padrão != false



    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        bottomBar = {
            if (showNavBar) {
                ListMixNavigationBar(
                    selectedIndex = selectedNavigationIndex,
                    onNavigationClick = updateIndexAndNavigate,
                    modifier = Modifier.height(80.dp) // Define a altura da barra de navegação
                )
            }

            // Quando showNavBar = false, não renderiza nada (esconde a barra)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ListMixNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}