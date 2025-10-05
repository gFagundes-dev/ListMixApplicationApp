package br.com.listmix.listmixapplicationapp.home.data

import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation

data class TopProduct(
    val product: ProductDataPresentation,
    val totalQuantity: Int,
    val orderCount: Int

)
