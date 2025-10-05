package br.com.listmix.listmixapplicationapp.core.platform

import androidx.compose.runtime.Composable
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIDevice

actual object PlatformInfo {
    actual val isDesktop: Boolean = false

    private val userDefaults = NSUserDefaults.standardUserDefaults

    @Composable
    actual fun shouldUseDesktopLayout(): Boolean {
        val model = UIDevice.currentDevice.model
        return model.contains("iPad")
    }

    /**
     * Retorna o nome do dispositivo
     */
    actual fun getDeviceName(): String {
        val device = UIDevice.currentDevice
        return "${device.systemName} ${device.systemVersion} (${device.model})"
    }

    /**
     * Obtém um valor de preferência pelo nome da chave
     */
    actual fun getPreference(key: String): String? {
        return userDefaults.stringForKey(key)
    }

    /**
     * Salva um valor nas preferências
     */
    actual fun setPreference(key: String, value: String) {
        userDefaults.setObject(value, key)
    }
}