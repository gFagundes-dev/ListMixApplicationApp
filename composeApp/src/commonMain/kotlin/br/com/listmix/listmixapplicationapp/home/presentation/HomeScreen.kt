package br.com.listmix.listmixapplicationapp.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixColors
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixDimension
import br.com.listmix.listmixapplicationapp.core.presentation.components.ui.ListMixTypography
import br.com.listmix.listmixapplicationapp.home.data.TopProduct
import br.com.listmix.listmixapplicationapp.home.state.HomeViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = koinInject()
) {
    val uiState by homeViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = ListMixColors.white),
        verticalArrangement = Arrangement.spacedBy(ListMixDimension.verticalSpacingMedium)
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
                text = "Tela Incial",
                style = ListMixTypography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = ListMixColors.white),
                contentPadding = PaddingValues(
                    start = ListMixDimension.horizontalScreenPadding,
                    end = ListMixDimension.horizontalScreenPadding,
                    top = 16.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header com título e ações
                item {
                    HeaderSection(
                        isExporting = uiState.isExporting,
                        onExportClick = { homeViewModel.exportToExcel() },
                        onRefreshClick = { homeViewModel.refreshDashboard() }
                    )
                }

                // Cards de resumo principais (2x2 grid)
                item {
                    AnimatedVisibility(
                        visible = !uiState.isLoading,
                        enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(),
                        exit = fadeOut()
                    ) {
                        MainMetricsGrid(
                            selectedPeriod = uiState.selectedPeriod,
                            totalOrders = uiState.totalOrdersInPeriod,
                            totalItems = uiState.totalItemsInPeriod,
                            averageItems = uiState.averageItemsPerOrder,
                            activeOrders = uiState.activeOrdersCount
                        )
                    }
                }

                // Cards de status de pedidos
                item {
                    AnimatedVisibility(
                        visible = !uiState.isLoading,
                        enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(),
                        exit = fadeOut()
                    ) {
                        OrderStatusCards(
                            activeOrders = uiState.activeOrdersCount,
                            completedOrders = uiState.completedOrdersCount
                        )
                    }
                }

                // Seção de produtos mais pedidos
                item {
                    AnimatedVisibility(
                        visible = !uiState.isLoading && uiState.topProductsThisWeek.isNotEmpty(),
                        enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(),
                        exit = fadeOut()
                    ) {
                        TopProductsSection(topProducts = uiState.topProductsThisWeek)
                    }
                }

                // Loading state
                if (uiState.isLoading) {
                    item {
                        LoadingSection()
                    }
                }
            }

    }
}

@Composable
private fun HeaderSection(
    isExporting: Boolean,
    onExportClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ListMixColors.white
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Dashboard Estratégico",
                        style = ListMixTypography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Visão geral do seu negócio",
                        style = ListMixTypography.bodyMedium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botão de refresh
                    IconButton(
                        onClick = onRefreshClick,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ListMixColors.primary.copy(alpha = 0.8f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Atualizar",
                            tint = ListMixColors.white
                        )
                    }

//                    // Botão de exportar
//                    Button(
//                        onClick = onExportClick,
//                        enabled = !isExporting,
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = ListMixColors.white,
//                            contentColor = ListMixColors.primary
//                        ),
//                        shape = RoundedCornerShape(8.dp)
//                    ) {
//                        if (isExporting) {
//                            CircularProgressIndicator(
//                                modifier = Modifier.size(16.dp),
//                                color = ListMixColors.primary,
//                                strokeWidth = 2.dp
//                            )
//                        } else {
//                            Icon(
//                                imageVector = Icons.Default.Download,
//                                contentDescription = null,
//                                modifier = Modifier.size(16.dp)
//                            )
//                        }
//                        Spacer(modifier = Modifier.width(4.dp))
//                        Text(
//                            text = if (isExporting) "Exportando..." else "Excel",
//                            fontSize = 12.sp
//                        )
//                    }
                }
            }
        }
    }
}

@Composable
private fun MainMetricsGrid(
    selectedPeriod: String,
    totalOrders: Int,
    totalItems: Int,
    averageItems: Double,
    activeOrders: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Métricas - $selectedPeriod",
            style = ListMixTypography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = ListMixColors.black
        )

        // Primeira linha - Cards principais
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Total de Pedidos",
                value = totalOrders.toString(),
                subtitle = "pedidos realizados",
                icon = Icons.Default.ShoppingCart,
                backgroundColor = ListMixColors.greenD,
                contentColor = ListMixColors.white
            )

            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Total de Itens",
                value = totalItems.toString(),
                subtitle = "produtos solicitados",
                icon = Icons.Default.Inventory,
                backgroundColor = ListMixColors.primary,
                contentColor = ListMixColors.white
            )
        }

        // Segunda linha - Métricas avançadas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Média por Pedido",
                value = "", // String.format("%.1f", averageItems)
                subtitle = "itens/pedido",
                icon = Icons.Default.Analytics,
                backgroundColor = ListMixColors.syncGray,
                contentColor = ListMixColors.white
            )

            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Pedidos Ativos",
                value = activeOrders.toString(),
                subtitle = "em andamento",
                icon = Icons.Default.PlayArrow,
                backgroundColor = ListMixColors.yellow,
                contentColor = ListMixColors.white
            )
        }
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color
) {
    Card(
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = ListMixTypography.bodySmall.copy(
                            color = contentColor.copy(alpha = 0.9f),
                            fontSize = 11.sp
                        ),
                        maxLines = 2
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = value,
                    style = ListMixTypography.headlineMedium.copy(
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = ListMixTypography.bodySmall.copy(
                        color = contentColor.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun OrderStatusCards(
    activeOrders: Int,
    completedOrders: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Status dos Pedidos",
            style = ListMixTypography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = ListMixColors.black
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusCard(
                modifier = Modifier.weight(1f),
                title = "Ativos",
                count = activeOrders,
                icon = Icons.Default.PendingActions,
                color = Color(0xFFFF5722)
            )

            StatusCard(
                modifier = Modifier.weight(1f),
                title = "Finalizados",
                count = completedOrders,
                icon = Icons.Default.CheckCircle,
                color = Color(0xFF4CAF50)
            )
        }
    }
}

@Composable
private fun StatusCard(
    modifier: Modifier = Modifier,
    title: String,
    count: Int,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = ListMixColors.white
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Column {
                Text(
                    text = count.toString(),
                    style = ListMixTypography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                )
                Text(
                    text = title,
                    style = ListMixTypography.bodySmall.copy(
                        color = color.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}

@Composable
private fun TopProductsSection(topProducts: List<TopProduct>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Top Produtos da Semana",
                style = ListMixTypography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = ListMixColors.black
            )
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                tint = Color(0xFF4CAF50)
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(topProducts.take(5)) { topProduct ->
                TopProductCard(topProduct = topProduct)
            }
        }
    }
}

@Composable
private fun TopProductCard(topProduct: TopProduct) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = ListMixColors.white
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = topProduct.product.name,
                style = ListMixTypography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = ListMixColors.black,
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${topProduct.totalQuantity}",
                        style = ListMixTypography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ListMixColors.primary
                        )
                    )
                    Text(
                        text = "unidades",
                        style = ListMixTypography.bodySmall.copy(
                            color = ListMixColors.syncGray,
                            fontSize = 10.sp
                        )
                    )
                }

                Text(
                    text = "${topProduct.orderCount} pedidos",
                    style = ListMixTypography.bodySmall.copy(
                        color = ListMixColors.syncGray,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun LoadingSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ListMixColors.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Carregando dashboard...",
            style = ListMixTypography.bodyMedium,
            color = ListMixColors.syncGray,
            textAlign = TextAlign.Center
        )
    }
}