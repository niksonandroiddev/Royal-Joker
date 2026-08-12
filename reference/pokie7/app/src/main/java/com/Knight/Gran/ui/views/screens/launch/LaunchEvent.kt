package com.Knight.Gran.ui.views.screens.launch

sealed class LaunchEvent {
    object Po : LaunchEvent()
    object Ki : LaunchEvent()
    data class E(val po: String) : LaunchEvent()
}