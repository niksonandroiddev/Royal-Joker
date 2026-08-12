package com.Knight.Gran.a

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.Knight.Gran.ui.nav.Nav
import com.Knight.Gran.ui.theme.Pokie7WinTheme

class A1 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pokie7WinTheme {
                Nav()
            }
        }
    }
}
