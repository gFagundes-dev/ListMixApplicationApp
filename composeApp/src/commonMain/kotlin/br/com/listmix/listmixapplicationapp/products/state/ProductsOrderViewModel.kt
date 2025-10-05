package br.com.listmix.listmixapplicationapp.products.state

import androidx.lifecycle.ViewModel
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.data.ProductOrderUiState
import br.com.listmix.listmixapplicationapp.products.enums.WeightType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.component.KoinComponent

class ProductOrderViewModel(
    private val orderViewModel: OrderViewModel
): ViewModel(), KoinComponent {

    private val _uiState = MutableStateFlow(ProductOrderUiState())
    val uiState: StateFlow<ProductOrderUiState> = _uiState.asStateFlow()

    fun initializeProduct(product: ProductDataPresentation) {
        _uiState.value = _uiState.value.copy(
            product = product,
            quantity = 1,
            selectedWeightType = null // Reset para tornar obrigatório
        )
        calculateTotals()
    }

    fun onWeightTypeSelected(weightType: WeightType) {
        _uiState.value = _uiState.value.copy(selectedWeightType = weightType)
        calculateTotals()
    }

    fun onQuantityIncrease() {
        val currentQuantity = _uiState.value.quantity
        val newQuantity = currentQuantity + 1
        _uiState.value = _uiState.value.copy(quantity = newQuantity)
        calculateTotals()
    }

    fun onQuantityDecrease() {
        val currentQuantity = _uiState.value.quantity
        if (currentQuantity > 1) {
            val newQuantity = currentQuantity - 1
            _uiState.value = _uiState.value.copy(quantity = newQuantity)
            calculateTotals()
        }
    }

    fun updateQuantity(quantity: Int) {
        val validQuantity = when {
            quantity < 1 -> 1
            quantity > 999 -> 999
            else -> quantity
        }
        _uiState.value = _uiState.value.copy(quantity = validQuantity)
        calculateTotals()
    }

    fun hasActiveOrder(): Boolean {
        val hasActive = orderViewModel.hasActiveOrder()
        println("DEBUG ProductOrderViewModel: hasActiveOrder() = $hasActive")
        return hasActive
    }

    fun getActiveOrderId(): Int? {
        val activeId = orderViewModel.getActiveOrderId()
        println("DEBUG ProductOrderViewModel: getActiveOrderId() = $activeId")
        return activeId
    }

    // Função que valida se pode adicionar (tipo de pesagem é obrigatório)
    fun canAddToOrder(): Boolean {
        return _uiState.value.selectedWeightType != null
    }


    fun addToActiveOrder(orderId: Int) {
        val currentState = _uiState.value

        // Validar se o tipo de pesagem foi selecionado
        if (currentState.selectedWeightType == null) {
            showToast("Selecione o tipo de pesagem antes de adicionar")
            return
        }

        currentState.product?.let { product ->
            // Adicionar o produto ao pedido usando o OrderViewModel
            orderViewModel.addProductToOrder(
                orderId = orderId,
                product = product,
                quantity = currentState.quantity,
                weightType = currentState.selectedWeightType
            )

            // Mostrar toast de sucesso
            showToast("Produto adicionado ao pedido")

            println("DEBUG ProductOrderViewModel: Produto ${product.name} adicionado ao pedido $orderId com quantidade ${currentState.quantity}")
        }
    }

    private fun showToast(message: String) {
        _uiState.value = _uiState.value.copy(
            showToast = true,
            toastMessage = message
        )
    }

    fun onToastDismissed() {
        _uiState.value = _uiState.value.copy(
            showToast = false,
            toastMessage = ""
        )
    }


    // TODO: Analisar isso
    private fun calculateTotals() {
        val currentState = _uiState.value
        // Aqui você pode implementar o cálculo dos totais baseado na quantidade
        // e no tipo de pesagem selecionado
    }
}