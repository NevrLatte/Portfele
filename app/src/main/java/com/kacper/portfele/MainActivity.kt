package com.kacper.portfele

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kacper.portfele.ui.navigation.AppNavHost
import com.kacper.portfele.ui.theme.PortfeleTheme

/** Jedyne okno aplikacji. Ustawia motyw i nawigację, a ekrany przełącza AppNavHost. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PortfeleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost()
                }
            }
        }
    }

    /** Aplikacja pojawiła się na ekranie: włączamy czujniki prywatności. */
    override fun onStart() {
        super.onStart()
        (application as PortfeleApp).container.privacySensors.start()
    }

    /** Aplikacja zniknęła z ekranu: wyłączamy czujniki, żeby nie zużywały baterii. */
    override fun onStop() {
        (application as PortfeleApp).container.privacySensors.stop()
        super.onStop()
    }
}