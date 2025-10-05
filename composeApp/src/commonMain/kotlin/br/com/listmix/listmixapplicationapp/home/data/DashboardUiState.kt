package br.com.listmix.listmixapplicationapp.home.data

data class DashboardUiState(
    val selectedPeriod: String = "Este Mês",
    val totalOrdersInPeriod: Int = 0,
    val totalItemsInPeriod: Int = 0,
    val topProductsThisWeek: List<TopProduct> = emptyList(),
    val averageItemsPerOrder: Double = 0.0,
    val activeOrdersCount: Int = 0,
    val completedOrdersCount: Int = 0,
    val isLoading: Boolean = true,
    val isExporting: Boolean = false
)