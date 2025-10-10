package br.com.listmix.listmixapplicationapp.sendsOrder.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import br.com.listmix.listmixapplicationapp.order.data.ProductItemOrder

data class SendOrder(
    val id: Int,
    val date: LocalDate,
    val time: LocalTime,
    val productCount: Int,
    val itemCount: Int,
    val isFinalized: Boolean = true,
    val products: List<ProductItemOrder> = emptyList()
)