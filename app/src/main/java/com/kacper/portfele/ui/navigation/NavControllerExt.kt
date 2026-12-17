package com.kacper.portfele.ui.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

private val NavController.isCurrentScreenResumed: Boolean
    get() = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

/** Cofa tylko wtedy, gdy jest dokąd i ekran jest aktywny. Chroni przed podwójnym cofnięciem (czarny ekran). */
fun NavController.popBackStackSafely(): Boolean {
    if (previousBackStackEntry == null || !isCurrentScreenResumed) return false
    return popBackStack()
}

/** Przechodzi dalej tylko z aktywnego ekranu, więc szybkie podwójne kliknięcie nie otworzy ekranu dwa razy. */
fun <T : Any> NavController.navigateSafely(route: T) {
    if (isCurrentScreenResumed) navigate(route)
}
