package br.com.listmix.listmixapplicationapp.core.data.network

import br.com.listmix.listmixapplicationapp.core.data.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import co.touchlab.kermit.Logger

class ApiService(private val client: HttpClient) {
    
    private val logger = Logger.withTag("ApiService")
    
    // ==================== CATEGORIES ====================
    
    suspend fun getCategories(): ApiResponse<List<CategoryApi>> {
        return try {
            logger.d { "Getting all categories" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.CATEGORIES}")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting categories" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting categories"
            )
        }
    }
    
    suspend fun getCategoryById(categoryId: Int): ApiResponse<CategoryApi> {
        return try {
            logger.d { "Getting category by ID: $categoryId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.CATEGORIES}/$categoryId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting category by ID: $categoryId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting category"
            )
        }
    }
    
    suspend fun createCategory(nameCategoria: String): ApiResponse<CategoryApi> {
        return try {
            logger.d { "Creating category: $nameCategoria" }
            client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.CATEGORIES}") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("nameCategoria" to nameCategoria))
            }.body()
        } catch (e: Exception) {
            logger.e(e) { "Error creating category: $nameCategoria" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error creating category"
            )
        }
    }
    
    // ==================== PRODUCTS ====================
    
    suspend fun getProducts(): ApiResponse<List<ProductApi>> {
        return try {
            logger.d { "Getting all products" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting products" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting products"
            )
        }
    }
    
    suspend fun getProductById(productId: Int): ApiResponse<ProductApi> {
        return try {
            logger.d { "Getting product by ID: $productId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}/$productId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting product by ID: $productId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting product"
            )
        }
    }
    
    suspend fun getProductsByCategory(categoryId: Int): ApiResponse<List<ProductApi>> {
        return try {
            logger.d { "Getting products by category ID: $categoryId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}/category/$categoryId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting products by category ID: $categoryId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting products by category"
            )
        }
    }
    
    suspend fun searchProductByPlu(codPlu: String): ApiResponse<ProductApi> {
        return try {
            logger.d { "Searching product by PLU: $codPlu" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}/search/$codPlu")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error searching product by PLU: $codPlu" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error searching product"
            )
        }
    }
    
    suspend fun createProduct(
        descriptionProduct: String,
        codPlu: String,
        categoryId: Int
    ): ApiResponse<ProductApi> {
        return try {
            logger.d { "Creating product: $descriptionProduct" }
            client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}") {
                contentType(ContentType.Application.Json)
                setBody(mapOf(
                    "description_product" to descriptionProduct,
                    "codPlu" to codPlu,
                    "categoryId" to categoryId
                ))
            }.body()
        } catch (e: Exception) {
            logger.e(e) { "Error creating product: $descriptionProduct" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error creating product"
            )
        }
    }
    
    // ==================== ORDERS ====================
    
    suspend fun getOrders(): ApiResponse<List<OrderApi>> {
        return try {
            logger.d { "Getting all orders" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDERS}")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting orders" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting orders"
            )
        }
    }
    
    suspend fun getOrderById(orderId: Int): ApiResponse<OrderApi> {
        return try {
            logger.d { "Getting order by ID: $orderId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDERS}/$orderId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting order by ID: $orderId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting order"
            )
        }
    }
    
    suspend fun createOrder(dataPedido: String, horario: String): ApiResponse<OrderApi> {
        return try {
            logger.d { "Creating order for date: $dataPedido, time: $horario" }
            client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDERS}") {
                contentType(ContentType.Application.Json)
                setBody(mapOf(
                    "dataPedido" to dataPedido,
                    "horario" to horario
                ))
            }.body()
        } catch (e: Exception) {
            logger.e(e) { "Error creating order" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error creating order"
            )
        }
    }
    
    // ==================== ORDER ITEMS ====================
    
    suspend fun getOrderItems(): ApiResponse<List<OrderItemApi>> {
        return try {
            logger.d { "Getting all order items" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting order items" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting order items"
            )
        }
    }
    
    suspend fun getOrderItemById(orderItemId: Int): ApiResponse<OrderItemApi> {
        return try {
            logger.d { "Getting order item by ID: $orderItemId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}/$orderItemId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting order item by ID: $orderItemId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting order item"
            )
        }
    }
    
    suspend fun getOrderItemsByOrderId(orderId: Int): ApiResponse<List<OrderItemApi>> {
        return try {
            logger.d { "Getting order items by order ID: $orderId" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}/order/$orderId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error getting order items by order ID: $orderId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error getting order items by order"
            )
        }
    }
    
    suspend fun createOrderItem(
        orderId: Int,
        productId: Int,
        quantity: Double,
        unitType: String
    ): ApiResponse<OrderItemApi> {
        return try {
            logger.d { "Creating order item for order $orderId, product $productId" }
            client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}") {
                contentType(ContentType.Application.Json)
                setBody(mapOf(
                    "orderId" to orderId,
                    "productId" to productId,
                    "quantity" to quantity,
                    "unitType" to unitType
                ))
            }.body()
        } catch (e: Exception) {
            logger.e(e) { "Error creating order item" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error creating order item"
            )
        }
    }
    
    suspend fun updateOrderItem(
        orderItemId: Int,
        orderId: Int,
        productId: Int,
        quantity: Double,
        unitType: String
    ): ApiResponse<OrderItemApi> {
        return try {
            logger.d { "Updating order item $orderItemId" }
            client.put("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}/$orderItemId") {
                contentType(ContentType.Application.Json)
                setBody(mapOf(
                    "orderId" to orderId,
                    "productId" to productId,
                    "quantity" to quantity,
                    "unitType" to unitType
                ))
            }.body()
        } catch (e: Exception) {
            logger.e(e) { "Error updating order item $orderItemId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error updating order item"
            )
        }
    }
    
    suspend fun deleteOrderItem(orderItemId: Int): ApiResponse<Unit> {
        return try {
            logger.d { "Deleting order item $orderItemId" }
            client.delete("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.ORDER_ITEMS}/$orderItemId")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error deleting order item $orderItemId" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error deleting order item"
            )
        }
    }
    
    // ==================== HEALTH CHECK ====================
    
    suspend fun healthCheck(): ApiResponse<String> {
        return try {
            logger.d { "Performing health check" }
            client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.HEALTH}")
                .body()
        } catch (e: Exception) {
            logger.e(e) { "Error in health check" }
            ApiResponse(
                success = false,
                data = null,
                error = e.message ?: "Unknown error in health check"
            )
        }
    }
}