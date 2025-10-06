package br.com.listmix.listmixapplicationapp.order.pdf.data

import br.com.listmix.listmixapplicationapp.products.enums.WeightType

/**
 * Item do pedido para o PDF
 */
data class OrderPDFItem(
    val productName: String,
    val productCode: Int,
    val category: String,
    val quantity: Int,
    val weightType: WeightType?,
    val imageUrl: String?
)