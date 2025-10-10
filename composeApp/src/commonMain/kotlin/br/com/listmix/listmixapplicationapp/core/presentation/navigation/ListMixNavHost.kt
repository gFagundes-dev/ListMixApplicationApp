package br.com.listmix.listmixapplicationapp.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import br.com.listmix.listmixapplicationapp.home.presentation.HomeScreen
import br.com.listmix.listmixapplicationapp.order.presentation.DetailsOrderScreen
import br.com.listmix.listmixapplicationapp.order.presentation.OrderScreen
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.presentation.ProductsScreen
import br.com.listmix.listmixapplicationapp.products.presentation.ProductsOrderScreen
import br.com.listmix.listmixapplicationapp.sendsOrder.presentation.SendsOrderScreen
import br.com.listmix.listmixapplicationapp.settings.presentation.SettingsScreen

@Composable
fun ListMixNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {

    NavHost(
        navController = navController,
        startDestination = DestinationRoute.Home,
        modifier = modifier
    ) {

        composable<DestinationRoute.Home> {
            HomeScreen()
        }

        composable<DestinationRoute.Products> {
            ProductsScreen(
                onProductClick = { product ->
                    navController.navigate(
                        DestinationRoute.ProductsOrder(
                            productId = product.id,
                            productName = product.name,
                            productCategory = product.category,
                            productPluCode = product.pluCode,
                            imageUrl = product.imageUrl  // ✅ Passa a imageUrl
                        )
                    )
                }
            )
        }

        composable<DestinationRoute.ProductsOrder> { backStackEntry ->
            val route = backStackEntry.toRoute<DestinationRoute.ProductsOrder>()
            val product = ProductDataPresentation(
                id = route.productId,
                name = route.productName,
                category = route.productCategory,
                pluCode = route.productPluCode,
                imageUrl = route.imageUrl
            )
            
            ProductsOrderScreen(
                product = product,
                onBackClick = {
                    navController.navigate(DestinationRoute.Products)
                }
            )
        }

        composable<DestinationRoute.Order> {
            OrderScreen(navController = navController)
        }

        composable<DestinationRoute.DetailsOrderItens> { backStackEntry ->
            val route = backStackEntry.toRoute<DestinationRoute.DetailsOrderItens>()
            DetailsOrderScreen(
                orderId = route.orderId,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToProducts = {
                    navController.navigate(DestinationRoute.Products) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable<DestinationRoute.Sends_Order> {
            SendsOrderScreen()
        }

        composable<DestinationRoute.Settings> {
            SettingsScreen(navController = navController)
        }
    }

}