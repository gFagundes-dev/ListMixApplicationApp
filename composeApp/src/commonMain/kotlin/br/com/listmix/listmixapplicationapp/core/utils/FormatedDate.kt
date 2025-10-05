package br.com.listmix.listmixapplicationapp.core.utils

import kotlinx.datetime.LocalDate

/**
 * Função auxiliar para formatar o LocalDate no formato brasileiro dd/MM/yyyy.
 * Implementação multiplataforma compatível de alta precisão.
 *
 * @return String formatada (ex: dd/mm/aaaa)
 */
fun formatLocalDate(date: LocalDate): String {
    val day = date.dayOfMonth.toString().padStart(2, '0')
    val month = date.monthNumber.toString().padStart(2, '0')
    val year = date.year
    return "$day/$month/$year"
}