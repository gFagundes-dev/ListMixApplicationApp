package br.com.listmix.listmixapplicationapp.products.data

data class ProductDataPresentation(
    val id: Long,
    val imageUrl: String? = null,
    val name: String,
    val category: String,
    val pluCode: Int
)