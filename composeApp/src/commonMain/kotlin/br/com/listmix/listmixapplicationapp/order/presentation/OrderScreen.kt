package br.com.listmix.listmixapplicationapp.order.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import br.com.listmix.listmixapplicationapp.order.presentation.components.OrderCardItems
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import org.koin.compose.koinInject

@Composable
fun OrderScreen(
    navController: NavController,
    orderViewModel: OrderViewModel = koinInject()
) {
    val uiState by orderViewModel.uiState.collectAsState()
    val filteredOrders = orderViewModel.getFilteredOrders()

    // Estado do modal de confirmação
    var showCreateOrderDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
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
                text = "Ordem de pedido",
                style = ListMixTypography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Barra de pesquisa e adicionar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ListMixDimension.horizontalSpacingSmall)
            ) {
                // Barra de busca
                SearchListMixBar(
                    placeholder = "Buscar pedidos",
                    onSearchChange = { searchText ->
                        orderViewModel.onSearchQueryChange(searchText)
                    },
                    initialValue = uiState.searchQuery,
                    suggestions = emptyList(),
                    modifier = Modifier.weight(1f)
                )

                // Botão para criar novo pedido
                FloatingActionButton(
                    onClick = {
                        showCreateOrderDialog = true
                    },
                    modifier = Modifier.size(ListMixDimension.iconButtonSize),
                    shape = RoundedCornerShape(8.dp),
                    containerColor = ListMixColors.primary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = ListMixDimension.buttonElevation,
                        pressedElevation = ListMixDimension.buttonElevation * 2
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Criar novo pedido",
                        tint = ListMixColors.white,
                        modifier = Modifier.size(ListMixDimension.iconSize)
                    )
                }
            }
        }

        // Lista de pedidos ou mensagem de estado vazio
        if (filteredOrders.isEmpty() && !uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = ListMixDimension.horizontalScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Nenhum pedido encontrado",
                    style = ListMixTypography.bodyLarge,
                    color = ListMixColors.syncGray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Clique no botão + para criar seu primeiro pedido",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.syncGray
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders) { order ->
                    OrderCardItems(
                        orderInfo = order,
                        productCount = orderViewModel.getTotalProductsInOrder(order.id),
                        itemCount = orderViewModel.getTotalItemsInOrder(order.id),
                        onActivateOrder = {
                            orderViewModel.activateOrder(order.id)
                        },
                        onDeleteOrder = {
                            orderViewModel.deleteOrder(order.id)
                        },
                        onViewOrder = {
                            navController.navigate(
                                DestinationRoute.DetailsOrderItens(
                                    orderId = order.id
                                )
                            )
                        },
                        onSendPDF = {
                            orderViewModel.generateAndShowPDF(order.id)
                        },
                        onFinalizeOrder = {
                            orderViewModel.finalizarPedido(order.id)
                        }
                    )
                }
            }
        }
    }

    // Modal de confirmação para criar novo pedido
    if (showCreateOrderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateOrderDialog = false },
            title = {
                Text(
                    text = "Novo Pedido",
                    style = ListMixTypography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ListMixColors.black
                )
            },
            text = {
                Text(
                    text = "Deseja criar um novo pedido? Isso permitirá que você adicione produtos à sua lista.",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.syncGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newOrderId = orderViewModel.createNewOrder()
                        showCreateOrderDialog = false
                        // Apenas cria o pedido, não navega automaticamente
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListMixColors.primary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Criar",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.white
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreateOrderDialog = false }
                ) {
                    Text(
                        text = "Cancelar",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.error
                    )
                }
            },
            containerColor = ListMixColors.white,
            shape = RoundedCornerShape(16.dp)
        )
    }
}