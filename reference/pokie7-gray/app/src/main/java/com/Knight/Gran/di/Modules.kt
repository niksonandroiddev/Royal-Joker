package com.Knight.Gran.di

import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.data.repo.datastore.DataStoreRepoImpl
import com.Knight.Gran.data.repo.pokie.pokieG.PokieG
import com.Knight.Gran.data.repo.pokie.pokieG.PokieGImpl
import com.Knight.Gran.data.repo.pokie.pokieR.PokieR
import com.Knight.Gran.data.repo.pokie.pokieR.PokieRImpl
import com.Knight.Gran.data.repo.pokie.pokieU.PokieU
import com.Knight.Gran.data.repo.pokie.pokieU.PokieUImpl
import com.Knight.Gran.data.repo.wi.WiRepo
import com.Knight.Gran.data.repo.wi.WiRepoImpl
import com.Knight.Gran.data.repo.n.NRepo
import com.Knight.Gran.data.repo.n.NRepoImpl
import com.Knight.Gran.domain.usecase.po.PoUseCase
import com.Knight.Gran.domain.usecase.po.PoUseCaseImpl
import com.Knight.Gran.domain.usecase.ven.VenUseCase
import com.Knight.Gran.domain.usecase.ven.VenUseCaseImpl
import com.Knight.Gran.domain.usecase.sev.SevUseCase
import com.Knight.Gran.domain.usecase.sev.SevUseCaseImpl
import com.Knight.Gran.domain.usecase.pokie.PokieUseCase
import com.Knight.Gran.domain.usecase.pokie.PokieUseCaseImpl
import com.Knight.Gran.domain.usecase.k.KUseCase
import com.Knight.Gran.domain.usecase.k.KUseCaseImpl
import com.Knight.Gran.domain.usecase.`in`.InUseCase
import com.Knight.Gran.domain.usecase.`in`.InUseCaseImpl
import com.Knight.Gran.ui.views.screens.game.GameViewModel
import com.Knight.Gran.ui.views.screens.launch.LaunchViewModel
import com.Knight.Gran.ui.views.screens.records.RecordsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single<DataStoreRepo> {
        DataStoreRepoImpl(
            context = androidContext()
        )
    }
    single<NRepo> { NRepoImpl() }
    factory<PokieG> { PokieGImpl(context = androidContext()) }
    factory<PokieR> { PokieRImpl(context = androidContext()) }
    factory<PokieU> { PokieUImpl() }
    factory<WiRepo> { WiRepoImpl(context = androidContext(), dataStoreRepo = get()) }
}

val domainModule = module {
    factory<PokieUseCase> { PokieUseCaseImpl(nRepo = get(), sevUseCase = get()) }
    factory<SevUseCase> { SevUseCaseImpl(dataStoreRepo = get(), kUseCase = get()) }
    factory<KUseCase> {
        KUseCaseImpl(
            dataStoreRepo = get(),
            poUseCase = get(),
            strUseCase = get(),
            sevenService = get()
        )
    }
    factory<InUseCase> { InUseCaseImpl() }
    factory<VenUseCase> { VenUseCaseImpl(dataStoreRepo = get(), pokieUseCase = get()) }
    factory<PoUseCase> { PoUseCaseImpl(pokieG = get(), pokieR = get(), pokieU = get()) }
}

val viewModelModule = module {
    viewModel { RecordsViewModel(dataStoreRepo = get()) }
    viewModel { GameViewModel(dataStoreRepo = get()) }
    viewModel { LaunchViewModel(venUseCase = get()) }
}
