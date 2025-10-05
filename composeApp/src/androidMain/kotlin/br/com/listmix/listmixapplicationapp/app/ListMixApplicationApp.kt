package br.com.listmix.listmixapplicationapp.app

import android.app.Application
import br.com.listmix.listmixapplicationapp.di.androidModule
import br.com.listmix.listmixapplicationapp.di.initKoin
import org.koin.android.ext.koin.androidContext

class ListMixApplicationApp : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@ListMixApplicationApp)
            modules(androidModule)
        }
    }

}