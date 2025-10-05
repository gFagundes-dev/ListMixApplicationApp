package br.com.listmix.listmixapplicationapp.settings.state

import androidx.lifecycle.ViewModel
import br.com.listmix.listmixapplicationapp.settings.data.RepositorySettings
import org.koin.core.component.KoinComponent

class SettingsViewModel(
    private val repositorySettings: RepositorySettings
) : ViewModel(), KoinComponent{

    val settingsItems = repositorySettings.getSettingsSections()


}