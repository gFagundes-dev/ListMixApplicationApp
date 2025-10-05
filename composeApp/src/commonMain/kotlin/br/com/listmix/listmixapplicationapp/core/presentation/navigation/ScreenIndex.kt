package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ScreenIndex {

    enum class ScreenHierarchy {
        HOME,
        PRODUCTS,
        ORDER,
        SENDS_ORDER,
        SETTINGS,
        NONE
    }

    // Estado atual da tela principal selecionada
    private val _currentMainScreen = MutableStateFlow(ScreenHierarchy.HOME)
    val currentMainScreen: StateFlow<ScreenHierarchy> = _currentMainScreen.asStateFlow()

    // Função para atualizar o estado da tela atual
    fun updateCurrentScreen(screen: ScreenHierarchy) {
        _currentMainScreen.value = screen
    }

    // Função para mapear DestinationRoute para ScreenHierarchy
    fun mapDestinationToHierarchy(destination: DestinationRoute): ScreenHierarchy {
        return when (destination) {
            is DestinationRoute.Home -> ScreenHierarchy.HOME
            is DestinationRoute.Products -> ScreenHierarchy.PRODUCTS
            is DestinationRoute.Order -> ScreenHierarchy.ORDER
            is DestinationRoute.Sends_Order -> ScreenHierarchy.SENDS_ORDER
            is DestinationRoute.Settings -> ScreenHierarchy.SETTINGS
            else -> ScreenHierarchy.NONE
        }
    }
}