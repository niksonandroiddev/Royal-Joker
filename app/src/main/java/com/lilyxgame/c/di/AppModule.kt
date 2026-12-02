package com.lilyxgame.c.di

import com.lilyxgame.c.audio.HapticsManager
import com.lilyxgame.c.audio.MusicManager
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.data.m1.A7
import com.lilyxgame.c.data.m1.J2
import com.lilyxgame.c.data.m1.R6
import com.lilyxgame.c.data.jewelsDataStore
import com.lilyxgame.c.data.v8.K3
import com.lilyxgame.c.data.v8.Q5
import com.lilyxgame.c.data.u6.D4
import com.lilyxgame.c.domain.GameClock
import com.lilyxgame.c.domain.p4.M8
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.presentation.t6.U3
import com.lilyxgame.c.presentation.game.GameViewModel
import com.lilyxgame.c.presentation.k7.N4
import com.lilyxgame.c.presentation.k7.W2
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single { SaveRepository(androidContext().jewelsDataStore, get()) }
    single { SoundManager(androidContext()) }
    single { MusicManager(androidContext()) }
    single { HapticsManager(androidContext()) }
    single { GameClock() }

    viewModel { AppViewModel(get(), get(), get(), get()) }
    viewModel { params -> GameViewModel(levelId = params.get(), get(), get(), get(), get()) }


    single { D4(androidContext()) }
    single { K3(androidContext()) }
    single { A7(androidContext()) }
    single { R6(androidContext()) }
    single { J2(androidContext(), get()) }
    single { Q5() }
    single { N4() }
    single { M8(get(), get(), get(), get(), get(), get()) }

    viewModel { U3(get()) }
    viewModel { W2(androidContext(), get()) }
}
