package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.ContentPasteGo
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HomeMini
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
import listmixapplicationapp.composeapp.generated.resources.Res
import listmixapplicationapp.composeapp.generated.resources.home
import listmixapplicationapp.composeapp.generated.resources.receipt
import listmixapplicationapp.composeapp.generated.resources.users
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


enum class TopLevelDestinations(
    val stringKey: String,
    val icon: @Composable () -> Unit,
    val displayName: String
) {
    HOME(
        stringKey = "homeLabel",
        icon = { Icon(painter = painterResource(Res.drawable.home), contentDescription = "Inicio") },
        displayName = "Início"
    ),
    PRODUCTS(
        stringKey = "productsLabel",
        icon = { Icon(imageVector = Icons.Outlined.Inventory2, contentDescription = "Produtos") },
        displayName = "Produtos"
    ),
    ORDER(
        stringKey = "orderLabel",
        icon = { Icon(painter = painterResource(Res.drawable.receipt), contentDescription = "Pedidos") },
        displayName = "Pedidos"
    ),
    SENDS_ORDER(
        stringKey = "sendsLabel",
        icon = { Icon(imageVector = Icons.Outlined.ContentPasteGo, contentDescription = "Enviados") },
        displayName = "Enviados"
    ),
    SETTINGS(
        stringKey = "settingsLabel",
        icon = {  Icon(imageVector = Icons.Outlined.Menu, contentDescription = "Configurações") },
        displayName = "Configurações"
    )
}

sealed interface DestinationRoute {

    @Serializable
    data object Home : DestinationRoute

    @Serializable
    data object Order : DestinationRoute

    @Serializable
    data object Sends_Order : DestinationRoute

    @Serializable
    data object Products : DestinationRoute

    @Serializable
    data class ProductsOrder(
        val productId: Long,
        val productName: String,
        val productCategory: String,
        val productPluCode: Int,
        val imageUrl: String? = null
    ) : DestinationRoute

    @Serializable
    data object Settings : DestinationRoute

    @Serializable
    data class DetailsOrderItens(
        val orderId: Int
    ) : DestinationRoute

}