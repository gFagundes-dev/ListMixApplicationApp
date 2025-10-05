package br.com.listmix.listmixapplicationapp.core.data.mappers

import br.com.listmix.listmixapplicationapp.core.data.models.*
import br.com.listmix.listmixapplicationapp.products.data.ProductDataPresentation
import br.com.listmix.listmixapplicationapp.products.enums.WeightType
import br.com.listmix.listmixapplicationapp.order.data.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * Converter ProductApi para ProductDataPresentation
 */
fun ProductApi.toProductDataPresentation(): ProductDataPresentation {
    val logger = co.touchlab.kermit.Logger.withTag("ApiMapper")
    
    // Debug do PLU
    logger.d { "🔄 Convertendo produto: ${this.description_product}" }
    logger.d { "📋 PLU original: '${this.codPlu}'" }
    logger.d { "🖼️ Image URL: '${this.imageUrl}'" } // Novo
    
    val pluInt = this.codPlu.toIntOrNull()
    logger.d { "🔢 PLU convertido: $pluInt" }
    
    return ProductDataPresentation(
        id = this.id.toLong(),
        name = this.description_product,
        category = this.category?.nameCategoria ?: "Sem categoria",
        pluCode = pluInt ?: 999999, // Fallback melhor que 0
        imageUrl = this.imageUrl,  // Passa a URL da imagem

    )
}

/**
 * Converter OrderApi para OrderInfo
 */
fun OrderApi.toOrderInfo(): OrderInfo {
    return OrderInfo(
        id = this.id,
        createdDate = parseDate(this.dataPedido), 
        createdTime = parseTime(this.horario),
        isActive = true // Por padrão, consideramos ativos - pode ser ajustado conforme lógica
    )
}

/**
 * Converter OrderItemApi para ProductItemOrder
 */
fun OrderItemApi.toProductItemOrder(): ProductItemOrder {
    return ProductItemOrder(
        productOrder = this.product?.toProductDataPresentation() 
            ?: throw IllegalStateException("Product data is missing in OrderItem"),
        quantity = this.quantity.toInt(),
        weightType = when(this.unitType) {
            "KG" -> WeightType.KG
            "CX" -> WeightType.CAIXA
            else -> WeightType.KG // Default para KG
        }
    )
}

/**
 * Converter WeightType para String da API
 */
fun WeightType.toApiString(): String {
    return when(this) {
        WeightType.KG -> "KG"
        WeightType.CAIXA -> "CX"
    }
}

/**
 * Helper functions para parsing de data e hora
 * TODO: Implementar parsing mais robusto baseado no formato exato da API
 */
private fun parseDate(dateString: String): LocalDate {
    return try {
        // Assumindo formato ISO (YYYY-MM-DD) ou similar
        LocalDate.parse(dateString.substring(0, 10))
    } catch (e: Exception) {
        // Fallback para data atual simples
        LocalDate(2024, 1, 1)
    }
}

private fun parseTime(timeString: String): LocalTime {
    return try {
        // Assumindo formato HH:mm:ss ou HH:mm
        val cleanTime = timeString.substring(0, minOf(timeString.length, 8))
        LocalTime.parse(cleanTime)
    } catch (e: Exception) {
        // Fallback para hora padrão
        LocalTime(12, 0, 0)
    }
}