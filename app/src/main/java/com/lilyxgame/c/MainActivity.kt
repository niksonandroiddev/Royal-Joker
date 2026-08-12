package com.lilyxgame.c

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lilyxgame.c.audio.MusicManager
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.navigation.AppNavHost
import com.lilyxgame.c.ui.theme.ClassicJewelsTheme
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val musicManager: MusicManager by inject()
    private val repository: SaveRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            repository.save.collect { musicManager.setEnabled(it.settings.musicEnabled) }
        }
        setContent {
            ClassicJewelsTheme {
                val navController = rememberNavController()
                AppNavHost(navController)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        musicManager.onForeground()
    }

    override fun onStop() {
        super.onStop()
        musicManager.onBackground()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) musicManager.release()
    }
}
