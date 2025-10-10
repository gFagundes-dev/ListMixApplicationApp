package br.com.listmix.listmixapplicationapp.order.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.listmix.listmixapplicationapp.core.pdf.createPDFGenerator
import br.com.listmix.listmixapplicationapp.order.data.DetailsOrderUiState
import br.com.listmix.listmixapplicationapp.order.data.OrderInfo
import br.com.listmix.listmixapplicationapp.order.data.OrderUiState
import br.com.listmix.listmixapplicationapp.order.data.ProductItemOrder
import br.com.listmix.listmixapplicationapp.order.pdf.service.OrderPDFService
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.WeightType
import br.com.listmix.listmixapplicationapp.sendsOrder.data.SendOrder
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class OrderViewModel : ViewModel(), KoinComponent {

    private val orderPDFService: OrderPDFService by inject()

    // --- ESTADO PARA A TELA DE LISTA DE PEDIDOS ---
    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    // --- ESTADO PARA A TELA DE DETALHES DO PEDIDO ---
    private val _detailsUiState = MutableStateFlow(DetailsOrderUiState())
    val detailsUiState: StateFlow<DetailsOrderUiState> = _detailsUiState.asStateFlow()

    // --- ESTADO PARA A TELA DE PEDIDOS FINALIZADOS ---
    private val _finalizedOrders = MutableStateFlow<List<SendOrder>>(emptyList())
    val finalizedOrders: StateFlow<List<SendOrder>> = _finalizedOrders.asStateFlow()

    // --- RASTREAMENTO DE PRODUTOS NO PEDIDO ATIVO ---
    private val _productsInActiveOrder = MutableStateFlow<List<Long>>(emptyList())
    val productsInActiveOrder: StateFlow<List<Long>> = _productsInActiveOrder.asStateFlow()

    // --- FONTE ÚNICA DA VERDADE PARA OS PRODUTOS DOS PEDIDOS ---
    private val orderProducts = mutableMapOf<Int, MutableList<ProductItemOrder>>()

    private var nextOrderId = 1

    init {
        loadOrders()
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val emptyOrders = emptyList<OrderInfo>()
            nextOrderId = 1
            _uiState.value = _uiState.value.copy(
                orders = emptyOrders,
                isLoading = false
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun getFilteredOrders(): List<OrderInfo> {
        val currentState = _uiState.value
        return if (currentState.searchQuery.isBlank()) {
            currentState.orders
        } else {
            currentState.orders.filter { order ->
                order.id.toString().contains(currentState.searchQuery, ignoreCase = true)
            }
        }
    }

    fun createNewOrder(): Int {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val newOrder = OrderInfo(
            id = nextOrderId,
            createdDate = now.date,
            createdTime = now.time,
            isActive = true
        )

        val updatedOrders = _uiState.value.orders.map { it.copy(isActive = false) }
        val ordersWithNew = updatedOrders + newOrder
        nextOrderId++

        _uiState.value = _uiState.value.copy(
            orders = ordersWithNew,
            activeOrder = newOrder
        )

        // Atualizar produtos do pedido ativo
        updateActiveOrderProducts()

        return newOrder.id
    }

    fun activateOrder(orderId: Int) {
        val updatedOrders = _uiState.value.orders.map { order ->
            order.copy(isActive = order.id == orderId)
        }
        val activeOrder = updatedOrders.find { it.isActive }
        _uiState.value = _uiState.value.copy(
            orders = updatedOrders,
            activeOrder = activeOrder
        )

        // Atualizar produtos do pedido ativo
        updateActiveOrderProducts()
    }

    fun deleteOrder(orderId: Int) {
        val updatedOrders = _uiState.value.orders.filter { it.id != orderId }
        val activeOrder = if (_uiState.value.activeOrder?.id == orderId) null else _uiState.value.activeOrder
        _uiState.value = _uiState.value.copy(
            orders = updatedOrders,
            activeOrder = activeOrder
        )
        // Remove os produtos associados a este pedido do nosso mapa
        orderProducts.remove(orderId)

        // Atualizar produtos do pedido ativo
        updateActiveOrderProducts()
    }

    fun hasActiveOrder(): Boolean {
        return _uiState.value.orders.any { it.isActive }
    }

    fun getActiveOrderId(): Int? {
        return _uiState.value.orders.find { it.isActive }?.id
    }

    // --- MÉTODOS COMPLETOS DE GERENCIAMENTO DE PRODUTOS ---

    fun addProductToOrder(
        orderId: Int,
        product: ProductDataPresentation,
        quantity: Int,
        weightType: WeightType?
    ) {
        val productItem = ProductItemOrder(
            productOrder = product,
            quantity = quantity,
            weightType = weightType
        )
        val currentProducts = orderProducts.getOrPut(orderId) { mutableListOf() }
        val existingProductIndex = currentProducts.indexOfFirst {
            it.productOrder.id == product.id && it.weightType == weightType
        }

        if (existingProductIndex >= 0) {
            val existingProduct = currentProducts[existingProductIndex]
            currentProducts[existingProductIndex] = existingProduct.copy(
                quantity = existingProduct.quantity + quantity
            )
        } else {
            currentProducts.add(productItem)
        }
        orderProducts[orderId] = currentProducts

        // Atualizar o StateFlow de produtos no pedido ativo
        if (orderId == getActiveOrderId()) {
            updateActiveOrderProducts()
        }

        if (_detailsUiState.value.orderId == orderId) {
            _detailsUiState.value = _detailsUiState.value.copy(products = currentProducts.toList())
        }
    }

    fun removeProductFromOrder(orderId: Int, productId: Long) {
        val currentProducts = orderProducts[orderId] ?: return
        currentProducts.removeAll { it.productOrder.id == productId }
        orderProducts[orderId] = currentProducts

        // Atualizar o StateFlow de produtos no pedido ativo
        if (orderId == getActiveOrderId()) {
            updateActiveOrderProducts()
        }

        _detailsUiState.value = _detailsUiState.value.copy(products = currentProducts.toList())
    }

    fun getTotalProductsInOrder(orderId: Int): Int {
        return orderProducts[orderId]?.size ?: 0
    }

    fun getTotalItemsInOrder(orderId: Int): Int {
        return orderProducts[orderId]?.sumOf { it.quantity } ?: 0
    }

    // --- TODO: MÉTODOS PARA A TELA DE DETALHES ---

    fun initializeDetails(orderId: Int) {
        val products = orderProducts[orderId] ?: emptyList()
        _detailsUiState.value = DetailsOrderUiState(
            orderId = orderId,
            products = products.toList(),
            isLoading = false
        )
    }

    fun onDetailsSearchQueryChange(query: String) {
        _detailsUiState.value = _detailsUiState.value.copy(searchQuery = query)
    }

    fun getFilteredDetailProducts(): List<ProductItemOrder> {
        val currentState = _detailsUiState.value
        return if (currentState.searchQuery.isBlank()) {
            currentState.products
        } else {
            currentState.products.filter { productItem ->
                productItem.productOrder.name.contains(currentState.searchQuery, ignoreCase = true) ||
                        productItem.productOrder.pluCode.toString().contains(currentState.searchQuery)
            }
        }
    }

    fun getProductsInOrder(orderId: Int): List<ProductItemOrder> {
        return orderProducts[orderId]?.toList() ?: emptyList()
    }

    fun getAllOrdersWithProducts(): Map<Int, List<ProductItemOrder>> {
        return orderProducts.mapValues { it.value.toList() }
    }

    // --- TODO: MÉTODO PRIVADO PARA ATUALIZAR PRODUTOS DO PEDIDO ATIVO ---
    private fun updateActiveOrderProducts() {
        val activeOrderId = getActiveOrderId()
        if (activeOrderId != null) {
            val products = orderProducts[activeOrderId] ?: emptyList()
            _productsInActiveOrder.value = products.map { it.productOrder.id }
        } else {
            _productsInActiveOrder.value = emptyList()
        }
    }

    // Função para finalizar um pedido
    fun finalizarPedido(orderId: Int) {
        val order = _uiState.value.orders.find { it.id == orderId } ?: return
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

        val orderProductsList = getProductsInOrder(orderId)

        // Criar o pedido finalizado
        val finalizedOrder = SendOrder(
            id = order.id,
            date = now.date,
            time = now.time,
            productCount = getTotalProductsInOrder(orderId),
            itemCount = getTotalItemsInOrder(orderId),
            isFinalized = true,
            products = orderProductsList
        )

        // Adicionar à lista de pedidos finalizados
        _finalizedOrders.value = _finalizedOrders.value + finalizedOrder

        // Remover da lista de pedidos ativos
        val updatedOrders = _uiState.value.orders.filter { it.id != orderId }
        _uiState.value = _uiState.value.copy(
            orders = updatedOrders,
            activeOrder = if (_uiState.value.activeOrder?.id == orderId) null else _uiState.value.activeOrder
        )

        orderProducts.remove(orderId)  // Remover os produtos associados ao pedido

        updateActiveOrderProducts() // Limpar os produtos rastreados
    }

    // --- TODO: Gerando o PDF ---
    fun generateAndShowPDF(orderId: Int) {
        viewModelScope.launch {
            try {
                // 1. Preparar dados
                val pdfData = orderPDFService.prepareOrderDataForPDF(orderId).getOrThrow()

                // 2. Gerar PDF
                val pdfGenerator = createPDFGenerator()
                val result = pdfGenerator.generateAndShowOrderPDF(pdfData)

                result.onSuccess { message ->
                    // Mostrar toast/snackbar de sucesso
                    Logger.i { message }
                }.onFailure { error ->
                    // Mostrar erro ao usuário
                    Logger.e { "Erro ao gerar PDF: ${error.message}" }
                }
            } catch (e: Exception) {
                Logger.e(e) { "Erro ao gerar PDF" }
            }
        }
    }

}