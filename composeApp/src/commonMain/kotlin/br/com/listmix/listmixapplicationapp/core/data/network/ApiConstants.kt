package br.com.listmix.listmixapplicationapp.core.data.network

object ApiConstants {
    // URL da API rodando no seu Mac: Sempre Trocar
    const val BASE_URL = "http://192.168.15.13:3000/api"
    
    object Endpoints {
        const val CATEGORIES = "/categories"
        const val PRODUCTS = "/products"
        const val ORDERS = "/orders"
        const val ORDER_ITEMS = "/order-items"
        
        // Health check
        const val HEALTH = "/health"
    }
}