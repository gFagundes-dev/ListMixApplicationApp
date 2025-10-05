package br.com.listmix.listmixapplicationapp.order.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class OrderInfo(
    val id: Int,
    val createdDate: LocalDate,
    val createdTime: LocalTime,
    val isActive: Boolean = false
)

