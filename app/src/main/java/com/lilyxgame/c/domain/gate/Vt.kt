package com.lilyxgame.c.domain.gate

/**
 * Launch decision outcome.
 *
 * - [Aa]  proceed to the local game (hand off to the existing splash flow)
 * - [Bb]  stay on the launch screen and surface the offline notice
 * - [Cc]  open the WebView route with [target]
 */
sealed interface Vt {
    data object Aa : Vt
    data object Bb : Vt
    data class Cc(val target: String) : Vt
}
