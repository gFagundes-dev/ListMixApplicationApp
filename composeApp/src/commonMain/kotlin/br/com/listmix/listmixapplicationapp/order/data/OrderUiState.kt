package br.com.listmix.listmixapplicationapp.order.data

data class OrderUiState(
    val orders: List<OrderInfo> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val activeOrder: OrderInfo? = null
)