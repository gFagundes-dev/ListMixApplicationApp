package br.com.listmix.listmixapplicationapp.products.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.listmix.listmixapplicationapp.core.presentation.components.searchbar.SearchListMixBar
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.ViewMode
import br.com.listmix.listmixapplicationapp.products.presentation.components.ProductCardItem
import br.com.listmix.listmixapplicationapp.products.state.ProductViewModel
import org.koin.compose.koinInject

@Composable
fun ProductsScreen(
    onProductClick: (ProductDataPresentation) -> Unit = {},
    productViewModel: ProductViewModel = koinInject(),
    orderViewModel: OrderViewModel = koinInject()
) {
    val uiState by productViewModel.uiState.collectAsStateWithLifecycle()
    val productsInActiveOrder by orderViewModel.productsInActiveOrder.collectAsStateWithLifecycle()
    val viewMode by productViewModel.viewMode.collectAsStateWithLifecycle()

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
            // Linha com título e botões de visualização
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Produtos",
                    style = ListMixTypography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                // Botões de alternância de visualização
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { productViewModel.toggleViewMode(ViewMode.LIST) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = if (viewMode == ViewMode.LIST)
                                    ListMixColors.primary.copy(alpha = 0.1f)
                                else
                                    Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewList,
                            contentDescription = "Visualização em lista",
                            tint = if (viewMode == ViewMode.LIST)
                                ListMixColors.primary
                            else
                                Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = { productViewModel.toggleViewMode(ViewMode.GRID) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = if (viewMode == ViewMode.GRID)
                                    ListMixColors.primary.copy(alpha = 0.1f)
                                else
                                    Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "Visualização em grade",
                            tint = if (viewMode == ViewMode.GRID)
                                ListMixColors.primary
                            else
                                Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barra de busca
            SearchListMixBar(
                placeholder = "Buscar produtos",
                initialValue = uiState.searchQuery,
                onSearchChange = { query ->
                    productViewModel.onSearchQueryChange(query)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtros de categoria - com scroll horizontal
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(uiState.categories) { category ->
                    FilterButton(
                        text = category,
                        isSelected = category == uiState.selectedCategory,
                        onClick = { productViewModel.onCategorySelected(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Contador de produtos
            Text(
                text = "${uiState.filteredProducts.size} produtos encontrados",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        // Lista de produtos - modo adaptativo
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            when (viewMode) {
                ViewMode.GRID -> {
                    // Visualização em grade (2 colunas)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(
                            horizontal = ListMixDimension.horizontalScreenPadding,
                            vertical = 8.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        items(
                            items = uiState.filteredProducts,
                            key = { it.id }
                        ) { product ->
                            ProductCardItem(
                                productData = product,
                                isInCurrentOrder = product.id in productsInActiveOrder,
                                onClickProductCard = { onProductClick(product) },
                                viewMode = viewMode, // ✅ Passa o viewMode
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                ViewMode.LIST -> {
                    // Visualização em lista (1 coluna)
                    LazyColumn(
                        contentPadding = PaddingValues(
                            horizontal = ListMixDimension.horizontalScreenPadding,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        items(
                            items = uiState.filteredProducts,
                            key = { it.id }
                        ) { product ->
                            ProductCardItem(
                                productData = product,
                                isInCurrentOrder = product.id in productsInActiveOrder,
                                onClickProductCard = { onProductClick(product) },
                                viewMode = viewMode, // ✅ Passa o viewMode
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        ListMixColors.primary
    } else {
        Color.Transparent
    }

    val textColor = if (isSelected) {
        Color.White
    } else {
        ListMixColors.primary
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = ListMixColors.primary,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = ListMixTypography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}