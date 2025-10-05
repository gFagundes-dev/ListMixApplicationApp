package br.com.listmix.listmixapplicationapp.core.platform

import androidx.compose.runtime.Composable

expect object PlatformInfo {
    val isDesktop: Boolean

    @Composable
    fun shouldUseDesktopLayout(): Boolean

    /**
     * Retorna o nome do dispositivo
     */
    fun getDeviceName(): String

    /**
     * Obtém um valor de preferência pelo nome da chave
     * @param key Nome da chave
     * @return Valor armazenado ou null se não existir
     */
    fun getPreference(key: String): String?

    /**
     * Salva um valor nas preferências
     * @param key Nome da chave
     * @param value Valor a ser salvo
     */
    fun setPreference(key: String, value: String)
}
