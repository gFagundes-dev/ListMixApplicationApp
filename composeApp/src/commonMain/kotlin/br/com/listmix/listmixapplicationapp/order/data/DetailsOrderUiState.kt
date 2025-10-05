package br.com.listmix.listmixapplicationapp.order.data

data class DetailsOrderUiState(
    val orderId: Int = 0,
    val products: List<ProductItemOrder> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)