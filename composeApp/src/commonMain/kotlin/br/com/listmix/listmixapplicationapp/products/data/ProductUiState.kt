package br.com.listmix.listmixapplicationapp.products.data

data class ProductUiState(
    val products: List<ProductDataPresentation> = emptyList(),
    val filteredProducts: List<ProductDataPresentation> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val categories: List<String> = listOf("Todos", "Fruta", "Legume", "Tubérculo"),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val productsInCurrentOrder: Set<String> = emptySet() // ← ADICIONE ISTO
)
