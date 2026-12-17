package com.kacper.portfele.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.kacper.portfele.AppContainer
import com.kacper.portfele.PortfeleApp

/** Daje ekranom dostęp do AppContainer z klasy aplikacji. */
@Composable
fun rememberAppContainer(): AppContainer {
    val context = LocalContext.current
    return remember(context) { (context.applicationContext as PortfeleApp).container }
}
