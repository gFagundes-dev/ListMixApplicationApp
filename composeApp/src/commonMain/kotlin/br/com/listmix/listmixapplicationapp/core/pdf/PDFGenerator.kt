package br.com.listmix.listmixapplicationapp.core.pdf

import br.com.listmix.listmixapplicationapp.order.pdf.data.OrderPDFData

/**
 * Interface comum para geração de PDF em ambas as plataformas
 */
expect class PDFGenerator {
    /**
     * Gera e exibe o PDF do pedido
     */
    suspend fun generateAndShowOrderPDF(orderData: OrderPDFData): Result<String>

    /**
     * Gera o PDF do pedido e retorna o caminho do arquivo
     */
    suspend fun generateOrderPDF(orderData: OrderPDFData): Result<String>
}