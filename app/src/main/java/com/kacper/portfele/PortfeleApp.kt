package com.kacper.portfele

import android.app.Application

/**
 * Klasa aplikacji. Android tworzy ją raz, przed pierwszym ekranem.
 * Tworzy AppContainer, z którego korzystają wszystkie ekrany.
 */
class PortfeleApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
