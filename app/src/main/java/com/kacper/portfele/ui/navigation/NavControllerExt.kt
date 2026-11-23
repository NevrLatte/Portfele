package com.kacper.portfele.ui.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

private val NavController.isCurrentScreenResumed: Boolean
    get() = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED

fun NavController.popBackStackSafely(): Boolean {
    if (previousBackStackEntry == null || !isCurrentScreenResumed) return false
    return popBackStack()
}

fun <T : Any> NavController.navigateSafely(route: T) {
    if (isCurrentScreenResumed) navigate(route)
}
