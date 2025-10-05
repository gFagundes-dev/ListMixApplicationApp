package br.com.listmix.listmixapplicationapp.core.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val error: String? = null,
    val total: Int? = null
)

@Serializable
data class CategoryApi(
    val id: Int,
    val nameCategoria: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class ProductApi(
    val id: Int,
    val description_product: String,
    val codPlu: String,
    val imageUrl: String? = null, // Novo
    val categoryId: Int,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val category: CategoryApi? = null
)

@Serializable
data class OrderApi(
    val id: Int,
    val dataPedido: String,
    val dataCriacao: String? = null,
    val horario: String,
    val quantityProducts: Int,
    val quantityItems: Int,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class OrderItemApi(
    val id: Int,
    val orderId: Int,
    val productId: Int,
    val quantity: Double,
    val unitType: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val product: ProductApi? = null,
    val order: OrderApi? = null
)