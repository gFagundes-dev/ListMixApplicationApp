package br.com.listmix.listmixapplicationapp.order.pdf.service

import br.com.listmix.listmixapplicationapp.core.utils.formatLocalDate
import br.com.listmix.listmixapplicationapp.core.utils.formatLocalTime
import br.com.listmix.listmixapplicationapp.order.pdf.data.OrderPDFData
import br.com.listmix.listmixapplicationapp.order.pdf.data.OrderPDFItem
import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class OrderPDFService : KoinComponent {
    private val orderViewModel: OrderViewModel by inject()

    private val logger = Logger.withTag("OrderPDFService")

    /**
     * Prepara os dados do pedido para gerar o PDF
     */
    suspend fun prepareOrderDataForPDF(orderId: Int): Result<OrderPDFData> = withContext(Dispatchers.IO) {
        try {
            logger.d { "Preparando dados do pedido $orderId para PDF" }

            // Buscar o pedido
            val order = orderViewModel.uiState.value.orders.find { it.id == orderId }
                ?: throw Exception("Pedido não encontrado")

            // Buscar os produtos do pedido
            val products = orderViewModel.getProductsInOrder(orderId)

            // Converter para o formato do PDF
            val pdfItems = products.map { productItem ->
                OrderPDFItem(
                    productName = productItem.productOrder.name,
                    productCode = productItem.productOrder.pluCode,
                    category = productItem.productOrder.category,
                    quantity = productItem.quantity,
                    weightType = productItem.weightType,
                    imageUrl = productItem.productOrder.imageUrl
                )
            }

            // Calcular totais
            val totalProducts = products.size
            val totalItems = products.sumOf { it.quantity }

            // Criar objeto com os dados do PDF
            val pdfData = OrderPDFData(
                orderId = order.id,
                createdDate = formatLocalDate(order.createdDate),
                createdTime = formatLocalTime(order.createdTime),
                isActive = order.isActive,
                totalProducts = totalProducts,
                totalItems = totalItems,
                items = pdfItems
            )

            logger.d { "Dados preparados: $totalProducts produtos, $totalItems itens" }
            Result.success(pdfData)

        } catch (e: Exception) {
            logger.e(e) { "Erro ao preparar dados para PDF: ${e.message}" }
            Result.failure(e)
        }
    }
}