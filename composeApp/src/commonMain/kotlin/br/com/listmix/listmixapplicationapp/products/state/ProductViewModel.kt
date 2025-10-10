package br.com.listmix.listmixapplicationapp.products.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.listmix.listmixapplicationapp.products.data.ProductUiState
import br.com.listmix.listmixapplicationapp.products.data.RepositoryProducts
import br.com.listmix.listmixapplicationapp.products.enums.ViewMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import co.touchlab.kermit.Logger


class ProductViewModel(
    private val repositoryProducts: RepositoryProducts,
) : ViewModel(), KoinComponent {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private val logger = Logger.withTag("ProductViewModel")

    // ✅ Estado do viewMode separado e persistente
    private val _viewMode = MutableStateFlow(ViewMode.GRID)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    init {
        logger.d { "🔄 ProductViewModel INICIALIZADO - ${this.hashCode()}" }

        // Primeiro testar a conexão com a API
        viewModelScope.launch {
            val testResult = repositoryProducts.testApiConnection()
            logger.d { "🧪 Resultado do teste de conexão: $testResult" }
        }

        loadProducts()
        loadCategories()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                logger.d { "Loading products from repository" }
                val products = repositoryProducts.getAllProducts()
                _uiState.value = _uiState.value.copy(
                    products = products,
                    filteredProducts = products,
                    isLoading = false
                )
                applyFilters()
            } catch (e: Exception) {
                logger.e(e) { "Error loading products" }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erro ao carregar produtos: ${e.message}"
                )
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                logger.d { "Loading categories from repository" }
                val categories = repositoryProducts.getCategories()
                _uiState.value = _uiState.value.copy(categories = categories)
            } catch (e: Exception) {
                logger.e(e) { "Error loading categories, using fallback" }
                // Mantém as categorias padrão em caso de erro
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchProducts(query)
    }

    fun onCategorySelected(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadProductsByCategory(category)
    }

    private fun searchProducts(query: String) {
        if (query.isBlank()) {
            loadProducts()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                logger.d { "Searching products with query: $query" }
                val products = repositoryProducts.searchProducts(query)
                _uiState.value = _uiState.value.copy(
                    products = products,
                    filteredProducts = products,
                    isLoading = false
                )
            } catch (e: Exception) {
                logger.e(e) { "Error searching products" }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erro na busca: ${e.message}"
                )
            }
        }
    }

    private fun loadProductsByCategory(category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                logger.d { "Loading products by category: $category" }
                val products = repositoryProducts.getProductsByCategory(category)
                _uiState.value = _uiState.value.copy(
                    products = products,
                    filteredProducts = products,
                    isLoading = false
                )
            } catch (e: Exception) {
                logger.e(e) { "Error loading products by category" }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erro ao filtrar por categoria: ${e.message}"
                )
            }
        }
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        var filtered = currentState.products

        // Filtrar por categoria
        if (currentState.selectedCategory != "Todos") {
            filtered = filtered.filter { it.category == currentState.selectedCategory }
        }

        // Filtrar por busca
        if (currentState.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(currentState.searchQuery, ignoreCase = true) ||
                        it.pluCode.toString().contains(currentState.searchQuery)
            }
        }

        _uiState.value = currentState.copy(filteredProducts = filtered)
    }

    /**
     * Função para limpar mensagens de erro
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * Função para recarregar produtos
     */
    fun refresh() {
        loadProducts()
        loadCategories()
    }

    /**
     * ✅ Alterna o modo de visualização e PERSISTE o estado
     */
    fun toggleViewMode(newMode: ViewMode) {
        logger.d { "🔄 Alterando viewMode de ${_viewMode.value} para $newMode" }
        _viewMode.value = newMode
    }

    override fun onCleared() {
        super.onCleared()
        logger.d { "❌ ProductViewModel DESTRUÍDO - ${this.hashCode()}" }
    }
}