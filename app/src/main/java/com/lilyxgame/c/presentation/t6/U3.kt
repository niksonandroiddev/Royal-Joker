package com.lilyxgame.c.presentation.t6

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.domain.p4.C9
import com.lilyxgame.c.domain.p4.M8
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class U3(private val a: M8) : ViewModel() {

    sealed interface Q {
        data object A : Q
        data class B(val x: C9) : Q
    }

    private val c = MutableStateFlow<Q>(Q.A)
    val d: StateFlow<Q> = c.asStateFlow()

    private var e = false

    fun a() {
        if (e) return
        e = true
        viewModelScope.launch {
            val x = try {
                a.k()
            } catch (_: Throwable) {
                C9.Aa
            }
            c.value = Q.B(x)
        }
    }

    fun b() {
        e = false
        c.value = Q.A
        a()
    }
}
