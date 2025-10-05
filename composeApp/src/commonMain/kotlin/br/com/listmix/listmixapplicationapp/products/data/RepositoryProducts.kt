package br.com.listmix.listmixapplicationapp.products.data

import br.com.listmix.listmixapplicationapp.core.data.network.ApiService
import br.com.listmix.listmixapplicationapp.core.data.network.ApiConstants
import br.com.listmix.listmixapplicationapp.core.data.mappers.toProductDataPresentation
import co.touchlab.kermit.Logger

class RepositoryProducts(private val apiService: ApiService) {
    
    private val logger = Logger.withTag("RepositoryProducts")

    /**
     * Retorna todos os produtos da API
     */
    suspend fun getAllProducts(): List<ProductDataPresentation> {
        return try {
            logger.d { "🚀 Iniciando busca de produtos da API..." }
            logger.d { "URL completa: ${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}" }
            
            val response = apiService.getProducts()
            
            logger.d { "📦 Resposta da API recebida:" }
            logger.d { "  - Success: ${response.success}" }
            logger.d { "  - Data size: ${response.data?.size ?: 0}" }
            logger.d { "  - Total: ${response.total ?: 0}" }
            logger.d { "  - Error: ${response.error}" }
            
            if (response.success && response.data != null) {
                logger.d { "✅ Convertendo ${response.data.size} produtos da API" }
                val convertedProducts = response.data.map { apiProduct ->
                    logger.d { "  - Produto: ${apiProduct.description_product}" }
                    logger.d { "  - ID: ${apiProduct.id}" }
                    logger.d { "  - PLU: '${apiProduct.codPlu}'" }
                    logger.d { "  - Categoria: ${apiProduct.category?.nameCategoria}" }
                    apiProduct.toProductDataPresentation()
                }
                logger.d { "✅ Produtos convertidos com sucesso!" }
                convertedProducts
            } else {
                logger.w { "❌ API retornou erro ou dados nulos - usando fallback" }
                logger.w { "  - Success: ${response.success}" }
                logger.w { "  - Error: ${response.error}" }
                getFallbackProducts()
            }
        } catch (e: Exception) {
            logger.e(e) { "🔥 ERRO ao buscar produtos da API: ${e.message}" }
            logger.e { "Stack trace: ${e.stackTraceToString()}" }
            getFallbackProducts()
        }
    }

    /**
     * Busca produtos por texto (nome ou código)
     */
    suspend fun searchProducts(query: String): List<ProductDataPresentation> {
        val allProducts = getAllProducts()
        if (query.isBlank()) return allProducts
        
        return allProducts.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.pluCode.toString().contains(query)
        }
    }

    /**
     * Busca produtos por categoria
     */
    suspend fun getProductsByCategory(category: String): List<ProductDataPresentation> {
        val allProducts = getAllProducts()
        if (category == "Todos") return allProducts
        
        return allProducts.filter { it.category == category }
    }

    /**
     * Busca produto por código PLU
     */
    suspend fun searchProductByPlu(pluCode: String): ProductDataPresentation? {
        return try {
            logger.d { "Searching product by PLU: $pluCode" }
            val response = apiService.searchProductByPlu(pluCode)
            if (response.success && response.data != null) {
                response.data.toProductDataPresentation()
            } else {
                logger.w { "Product not found for PLU: $pluCode" }
                null
            }
        } catch (e: Exception) {
            logger.e(e) { "Error searching product by PLU: $pluCode" }
            null
        }
    }

    /**
     * Retorna as categorias disponíveis
     */
    suspend fun getCategories(): List<String> {
        return try {
            logger.d { "Getting categories from API" }
            val response = apiService.getCategories()
            if (response.success && response.data != null) {
                listOf("Todos") + response.data.map { it.nameCategoria }
            } else {
                logger.w { "API returned error for categories: ${response.error}" }
                getFallbackCategories()
            }
        } catch (e: Exception) {
            logger.e(e) { "Error getting categories from API, using fallback" }
            getFallbackCategories()
        }
    }

    /**
     * Dados de fallback quando a API não está disponível
     * Agora com lista mínima já que a API está funcionando
     */
    private fun getFallbackProducts(): List<ProductDataPresentation> {
        logger.w { "API indisponível - usando dados de fallback mínimos" }
        return listOf(
            ProductDataPresentation(
                id = 1,
                //imageRes = null,
                name = "API INDISPONÍVEL - Produto de Teste",
                category = "Teste",
                pluCode = 99999
            )
        )
    }

    /**
     * Categorias de fallback quando a API não está disponível
     */
    private fun getFallbackCategories(): List<String> {
        logger.w { "API indisponível - usando categorias de fallback" }
        return listOf("Todos", "Teste")
    }

    /**
     * Método temporário para testar conexão com API
     */
    suspend fun testApiConnection(): String {
        return try {
            logger.d { "🧪 Testando conexão com a API..." }
            logger.d { "🌐 URL: ${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PRODUCTS}" }
            
            val response = apiService.getProducts()
            
            val result = if (response.success) {
                "✅ API funcionando! Produtos encontrados: ${response.data?.size ?: 0}"
            } else {
                "⚠️ API respondeu mas com erro: ${response.error}"
            }
            
            logger.d { "🧪 Resultado do teste: $result" }
            result
            
        } catch (e: Exception) {
            val errorResult = "❌ Erro na conexão com API: ${e.message}"
            logger.e(e) { "🧪 Teste falhou: $errorResult" }
            errorResult
        }
    }
}