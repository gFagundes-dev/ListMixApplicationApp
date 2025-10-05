package br.com.listmix.listmixapplicationapp.products.data

import br.com.listmix.listmixapplicationapp.products.enums.WeightType


data class ProductOrderUiState(
    val product: ProductDataPresentation? = null,
    val quantity: Int = 1,
    val selectedWeightType: WeightType? = null,
    val quantityInput: String = "1",
    val isEditingQuantity: Boolean = false,
    val showToast: Boolean = false,
    val toastMessage: String = ""
   // val isLoading: Boolean = false,
   // val error: String? = null
)