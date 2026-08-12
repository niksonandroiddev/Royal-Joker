package com.lilyxgame.c.di

import com.lilyxgame.c.audio.HapticsManager
import com.lilyxgame.c.audio.MusicManager
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.data.id.AdvIdProvider
import com.lilyxgame.c.data.id.Identity
import com.lilyxgame.c.data.id.ReferrerProvider
import com.lilyxgame.c.data.jewelsDataStore
import com.lilyxgame.c.data.net.NetProbe
import com.lilyxgame.c.data.net.PostClient
import com.lilyxgame.c.data.net.RcGate
import com.lilyxgame.c.data.store.Hb
import com.lilyxgame.c.domain.GameClock
import com.lilyxgame.c.domain.gate.LaunchDecider
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.presentation.entry.EntryViewModel
import com.lilyxgame.c.presentation.game.GameViewModel
import com.lilyxgame.c.presentation.web.LinkRouter
import com.lilyxgame.c.presentation.web.WebViewModel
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

    // --- launch-routing subsystem ---
    single { Hb(androidContext()) }
    single { NetProbe() }
    single { RcGate() }
    single { AdvIdProvider(androidContext()) }
    single { ReferrerProvider(androidContext()) }
    single { Identity(androidContext(), get()) }
    single { PostClient() }
    single { LinkRouter() }
    single { LaunchDecider(get(), get(), get(), get(), get(), get(), get()) }

    viewModel { EntryViewModel(get()) }
    viewModel { WebViewModel(androidContext(), get()) }
}
