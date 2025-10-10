package br.com.listmix.listmixapplicationapp.sendsOrder.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar.SearchListMixBar
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import br.com.listmix.listmixapplicationapp.sendsOrder.presentation.components.SendOrderCard
import br.com.listmix.listmixapplicationapp.sendsOrder.data.SendOrder
import org.koin.compose.koinInject

@Composable
fun SendsOrderScreen(
    modifier: Modifier = Modifier,
    onViewOrder: (Int) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val orderViewModel: OrderViewModel = koinInject()
    val finalizedOrders by orderViewModel.finalizedOrders.collectAsState()
    
    val filteredOrders = remember(searchQuery, finalizedOrders) {
        if (searchQuery.isEmpty()) {
            finalizedOrders
        } else {
            finalizedOrders.filter { it.id.toString().contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = ListMixColors.white)
    ) {
        // Header com título e busca
        Column(
            modifier = Modifier
                .padding(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = ListMixDimension.verticalSpacingSmall
                )
        ) {
            Text(
                text = "Enviados",
                style = ListMixTypography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Search bar
            SearchListMixBar(
                placeholder = "Buscar pedidos finalizados...",
                onSearchChange = { searchQuery = it },
                initialValue = searchQuery,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // List of finalized orders
        if (filteredOrders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = ListMixDimension.horizontalScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Nenhum pedido finalizado encontrado",
                    style = ListMixTypography.bodyLarge,
                    color = ListMixColors.grayCard
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = ListMixDimension.verticalSpacingMedium
                ),
                verticalArrangement = Arrangement.spacedBy(ListMixDimension.verticalSpacingSmall),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders) { order ->
                    SendOrderCard(
                        sendOrder = order,
                        onViewOrder = { onViewOrder(order.id) }
                    )
                }
            }
        }
    }
}