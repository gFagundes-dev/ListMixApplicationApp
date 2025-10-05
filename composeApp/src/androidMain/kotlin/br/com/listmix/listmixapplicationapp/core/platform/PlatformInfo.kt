package br.com.listmix.listmixapplicationapp.core.platform

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import co.touchlab.kermit.Logger

actual object PlatformInfo {
    actual val isDesktop: Boolean = false

    private const val TAG = "PlatformInfo-Android"
    private const val prefsName = "ListMixApplicationPreferences"

    @Composable
    actual fun shouldUseDesktopLayout(): Boolean {
        val configuration = LocalConfiguration.current
        return configuration.screenWidthDp >= 840
    }

    /**
     * Retorna o nome do dispositivo
     */
    actual fun getDeviceName(): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.startsWith(manufacturer)) {
            model
        } else {
            "$manufacturer $model"
        }
    }

    /**
     * Obtém um valor de preferência pelo nome da chave
     */
    actual fun getPreference(key: String): String? {
        // Note: Para usar SharedPreferences, precisamos do contexto
        // Como estamos fora de um Composable, retornamos null por enquanto
        // Em uma implementação real, seria necessário passar o contexto
        Logger.i(TAG) { "Android getPreference: $key - Context needed" }
        return null
    }

    /**
     * Salva um valor nas preferências
     */
    actual fun setPreference(key: String, value: String) {
        // Note: Para usar SharedPreferences, precisamos do contexto
        // Como estamos fora de um Composable, não fazemos nada por enquanto
        // Em uma implementação real, seria necessário passar o contexto
        Logger.i(TAG) { "Android setPreference: $key = $value - Context needed" }
    }

    /**
     * Obtém um valor de preferência com contexto
     */
    fun getPreference(context: Context, key: String): String? {
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val value = prefs.getString(key, null)

        if (key.contains("_items_per_page")) {
            Logger.i(TAG) { "Android getPreference: $key = $value" }
        }

        return value
    }

    /**
     * Salva um valor nas preferências com contexto
     */
    fun setPreference(context: Context, key: String, value: String) {
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        prefs.edit().putString(key, value).apply()

        if (key.contains("_items_per_page")) {
            Logger.i(TAG) { "Android setPreference: $key = $value" }
        }
    }
}