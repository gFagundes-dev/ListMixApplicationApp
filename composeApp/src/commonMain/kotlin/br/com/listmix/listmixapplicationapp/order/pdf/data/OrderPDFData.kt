package br.com.listmix.listmixapplicationapp.order.pdf.data

/**
 * Dados necessários para gerar o PDF do pedido
 */
data class OrderPDFData(
    val orderId: Int,
    val createdDate: String,
    val createdTime: String,
    val isActive: Boolean,
    val totalProducts: Int,
    val totalItems: Int,
    val items: List<OrderPDFItem>
)

