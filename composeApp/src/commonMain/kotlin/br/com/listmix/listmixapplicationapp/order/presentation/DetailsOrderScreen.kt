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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import br.com.listmix.listmixapplicationapp.core.presentation.components.buttonActions.ButtonGoBack
import br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar.SearchListMixBar
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.core.presentation.navigation.DestinationRoute
import br.com.listmix.listmixapplicationapp.order.presentation.components.CardDetailsProductOrder
import br.com.listmix.listmixapplicationapp.order.presentation.components.ResumeOrderItemsTotalCard
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import org.koin.compose.koinInject

@Composable
fun DetailsOrderScreen(
    orderId: Int,
    onBackClick: () -> Unit,
    onNavigateToProducts: () -> Unit,
    orderViewModel: OrderViewModel = koinInject()
) {
    // Observa o novo estado de detalhes do OrderViewModel
    val uiState by orderViewModel.detailsUiState.collectAsStateWithLifecycle()
    // Obtém os produtos filtrados diretamente do OrderViewModel
    val filteredProducts = orderViewModel.getFilteredDetailProducts()

    // Estados para controle dos dialogs
    var showDeleteDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Long?>(null) }

    // Inicializar o pedido quando a tela for criada
    LaunchedEffect(orderId) {
        orderViewModel.initializeDetails(orderId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ListMixColors.white)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = ListMixDimension.horizontalScreenPadding,
                vertical = ListMixDimension.verticalSpacingMedium
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ButtonGoBack(
                    onClickBack = onBackClick,
                    icon = Icons.Default.KeyboardArrowLeft,
                    iconColor = ListMixColors.primary,
                    iconSize = ListMixDimension.iconSize
                )
                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Voltar",
                    style = ListMixTypography.bodyMedium,
                    color = ListMixColors.primary
                )
            }
            Spacer(modifier = Modifier.height(ListMixDimension.space16))


            SearchListMixBar(
                placeholder = "Buscar produto",
                onSearchChange = { searchText ->
                    orderViewModel.onDetailsSearchQueryChange(searchText)
                },
                initialValue = uiState.searchQuery,
                suggestions = emptyList(),
                onSuggestionClick = { },
                modifier = Modifier.fillMaxWidth()
            )

        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = ListMixDimension.horizontalScreenPadding,
                vertical = ListMixDimension.verticalSpacingMedium
            ),
            // ADICIONE ESTA LINHA para espaçamento entre todos os itens
            verticalArrangement = Arrangement.spacedBy(ListMixDimension.space12)
        ) {
            if (filteredProducts.isEmpty()) {
                item {
                    Text(
                        text = if (uiState.searchQuery.isBlank()) {
                            "Nenhum produto adicionado ainda"
                        } else {
                            "Nenhum produto encontrado para '${uiState.searchQuery}'"
                        },
                        style = ListMixTypography.bodyMedium,
                        color = ListMixColors.syncGray
                    )
                }
            } else {
                item {
                    Text(
                        text = "Detalhes do Pedido: # $orderId",
                        style = ListMixTypography.headlineSmall
                    )
                }
                // Card de resumo
                item {
                    ResumeOrderItemsTotalCard(
                        totalProducts = orderViewModel.getTotalProductsInOrder(orderId),
                        totalItems = orderViewModel.getTotalItemsInOrder(orderId),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(ListMixDimension.space8)) }

                item {
                    Text(
                        text = "Produtos Adicionados",
                        style = ListMixTypography.bodyLarge,
                        color = ListMixColors.primary
                    )
                }

                items(filteredProducts) { productItem ->
                    CardDetailsProductOrder(
                        productItemOrder = productItem,
                        onRemoveClick = {
                            productToDelete = productItem.productOrder.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }

        Button(
            onClick = onNavigateToProducts,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = ListMixDimension.horizontalScreenPadding,
                    vertical = ListMixDimension.verticalSpacingMedium
                ),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ListMixColors.primary
            )
        ) {
            Text(
                text = "Continue adicionando",
                style = ListMixTypography.titleMedium,
                color = ListMixColors.white
            )
        }

    }

    // Dialogs organizados no final do Composable
    if (showDeleteDialog && productToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                productToDelete = null
            },
            title = {
                Text(
                    text = "Remover Produto",
                    style = ListMixTypography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "Tem certeza que deseja remover este produto do carrinho?",
                    style = ListMixTypography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        productToDelete?.let { productId ->
                            orderViewModel.removeProductFromOrder(orderId, productId)
                        }
                        showDeleteDialog = false
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListMixColors.primary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Remover",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.white
                        )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        productToDelete = null
                    }
                ) {
                    Text(
                        text = "Cancelar",
                        style = ListMixTypography.titleMedium,
                        color = ListMixColors.error
                    )
                }
            }
        )
    }
}