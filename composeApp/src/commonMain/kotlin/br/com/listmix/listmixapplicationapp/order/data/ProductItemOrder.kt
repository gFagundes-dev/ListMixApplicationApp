package br.com.listmix.listmixapplicationapp.order.data

import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.WeightType

data class ProductItemOrder(
    val productOrder: ProductDataPresentation,
    val quantity: Int,
    val weightType: WeightType? = null
)
