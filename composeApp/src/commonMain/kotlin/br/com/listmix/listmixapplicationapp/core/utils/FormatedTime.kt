package br.com.listmix.listmixapplicationapp.core.utils

import kotlinx.datetime.LocalTime

/**
 * Função auxiliar para formatar o LocalTime no formato HH:mm.
 * Implementação multiplataforma compatível.
 *
 * @return String formatada (ex: hs:min)
 */
fun formatLocalTime(time: LocalTime): String {
    val hour = time.hour.toString().padStart(2, '0')
    val minute = time.minute.toString().padStart(2, '0')
    return "$hour:$minute"
}