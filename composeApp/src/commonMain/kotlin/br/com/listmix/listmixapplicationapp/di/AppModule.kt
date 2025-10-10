package br.com.listmix.listmixapplicationapp.di

import br.com.listmix.listmixapplicationapp.order.state.OrderViewModel
import br.com.listmix.listmixapplicationapp.products.data.RepositoryProducts
import br.com.listmix.listmixapplicationapp.home.state.HomeViewModel
import br.com.listmix.listmixapplicationapp.products.state.ProductViewModel
import br.com.listmix.listmixapplicationapp.products.state.ProductOrderViewModel
import br.com.listmix.listmixapplicationapp.settings.data.RepositorySettings
import br.com.listmix.listmixapplicationapp.settings.state.SettingsViewModel
import br.com.listmix.listmixapplicationapp.core.data.network.HttpClientFactory
import br.com.listmix.listmixapplicationapp.core.data.network.ApiService
import br.com.listmix.listmixapplicationapp.core.pdf.PDFGenerator
import br.com.listmix.listmixapplicationapp.core.pdf.createPDFGenerator
import br.com.listmix.listmixapplicationapp.order.pdf.service.OrderPDFService
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(
    appDeclaration: KoinAppDeclaration? = null
) = startKoin {
    appDeclaration?.invoke(this)
    modules(commonModule, viewModelModule)
}

val commonModule = module {
    // Network
    single { HttpClientFactory.create() }
    single { ApiService(get()) }
    
    // Repositories
    single { RepositorySettings() }
    single { RepositoryProducts(get()) } // ✅ Agora recebe ApiService
    single { OrderViewModel() }
    single { ProductViewModel(get()) } // ✅ Mantém o estado entre navegações

    single { getPDFGenerator() }
    singleOf(::OrderPDFService)
}

val viewModelModule = module {
    viewModelOf(::SettingsViewModel)
    //viewModelOf(::ProductViewModel)
    viewModelOf(::ProductOrderViewModel)
    viewModelOf(::HomeViewModel)
    //viewModelOf(::OrderViewModel)
}

fun getPDFGenerator(): PDFGenerator {
    return createPDFGenerator()
}