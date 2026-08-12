package com.Knight.Gran.ui.nav

import kotlinx.serialization.Serializable

sealed interface NavRoutes {
    @Serializable
    data object Menu : NavRoutes

    @Serializable
    data object Info : NavRoutes

    @Serializable
    data object Game : NavRoutes

    @Serializable
    data object Stats : NavRoutes

    @Serializable
    data object Launch : NavRoutes

    @Serializable
    data class Pokie(val po: String) : NavRoutes
}