package br.com.listmix.listmixapplicationapp.home.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.listmix.listmixapplicationapp.home.data.DashboardUiState
import br.com.listmix.listmixapplicationapp.home.data.TopProduct
import br.com.listmix.listmixapplicationapp.order.data.OrderInfo
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt

class HomeViewModel(
    private val orderViewModel: OrderViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Observa a lista de pedidos do OrderViewModel
        orderViewModel.uiState.onEach { orderState ->
            recalculateDashboard(orderState.orders)
        }.launchIn(viewModelScope)
    }

    private fun recalculateDashboard(allOrders: List<OrderInfo>) {
        _uiState.value = _uiState.value.copy(isLoading = true)

        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val currentMonth = now.month
        val currentYear = now.year

        // 1. Pedidos do mês atual
        val ordersInCurrentMonth = allOrders.filter { order ->
            order.createdDate.month == currentMonth && order.createdDate.year == currentYear
        }

        // 2. Pedidos da semana atual (últimos 7 dias)
        val oneWeekAgo = now.date.minus(7, DateTimeUnit.DAY)
        val ordersInCurrentWeek = allOrders.filter { order ->
            order.createdDate >= oneWeekAgo
        }

        // 3. Cálculos básicos
        val totalOrders = ordersInCurrentMonth.size
        val totalItems = ordersInCurrentMonth.sumOf { order ->
            orderViewModel.getTotalItemsInOrder(order.id)
        }

        // 4. Cálculo dos produtos mais pedidos da semana
        val topProducts = calculateTopProductsFromWeek(ordersInCurrentWeek)

        // 5. Estatísticas avançadas
        val averageItemsPerOrder = if (totalOrders > 0) {
            (totalItems.toDouble() / totalOrders * 100).roundToInt() / 100.0
        } else 0.0

        val activeOrdersCount = allOrders.count { it.isActive }
        val completedOrdersCount = ordersInCurrentMonth.size - activeOrdersCount

        // 6. Formata o nome do mês
        val monthName = currentMonth.name.lowercase().replaceFirstChar { it.titlecase() }

        _uiState.value = DashboardUiState(
            selectedPeriod = monthName,
            totalOrdersInPeriod = totalOrders,
            totalItemsInPeriod = totalItems,
            topProductsThisWeek = topProducts,
            averageItemsPerOrder = averageItemsPerOrder,
            activeOrdersCount = activeOrdersCount,
            completedOrdersCount = completedOrdersCount,
            isLoading = false
        )
    }

    private fun calculateTopProductsFromWeek(weekOrders: List<OrderInfo>): List<TopProduct> {
        val productFrequency = mutableMapOf<Long, MutableMap<String, Any>>()
        val ordersWithCountedProducts = mutableSetOf<String>()

        // Para cada pedido da semana
        weekOrders.forEach { order ->
            val productsInOrder = orderViewModel.getProductsInOrder(order.id)

            productsInOrder.forEach { productItem ->
                val productId = productItem.productOrder.id
                val orderProductKey = "${order.id}_${productId}"

                val existing = productFrequency.getOrPut(productId) {
                    mutableMapOf(
                        "product" to productItem.productOrder,
                        "totalQuantity" to 0,
                        "orderCount" to mutableSetOf<Int>()
                    )
                }

                // Soma a quantidade total do produto
                existing["totalQuantity"] = (existing["totalQuantity"] as Int) + productItem.quantity

                // Adiciona o ID do pedido ao conjunto (evita contar o mesmo pedido duas vezes)
                (existing["orderCount"] as MutableSet<Int>).add(order.id)
            }
        }

        // Converte para lista de TopProduct e ordena por quantidade total
        return productFrequency.values
            .map { data ->
                TopProduct(
                    product = data["product"] as br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation,
                    totalQuantity = data["totalQuantity"] as Int,
                    orderCount = (data["orderCount"] as Set<Int>).size
                )
            }
            .sortedByDescending { it.totalQuantity }
            .take(5) // Top 5 produtos
    }

    fun exportToExcel() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true)

            try {
                // TODO: Implementar exportação para Excel
                // Aqui você implementaria a lógica para criar um arquivo Excel
                // com os dados do dashboard usando uma biblioteca como Apache POI

                // Simula tempo de processamento
                kotlinx.coroutines.delay(2000)

                // Em uma implementação real, você salvaria o arquivo ou
                // compartilharia via Intent

            } catch (e: Exception) {
                // Tratar erro de exportação
            } finally {
                _uiState.value = _uiState.value.copy(isExporting = false)
            }
        }
    }

    fun refreshDashboard() {
        // Força recálculo do dashboard
        val currentOrders = orderViewModel.uiState.value.orders
        recalculateDashboard(currentOrders)
    }
}