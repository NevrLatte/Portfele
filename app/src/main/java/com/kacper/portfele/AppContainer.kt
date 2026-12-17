package com.kacper.portfele

import android.content.Context
import android.content.pm.ApplicationInfo
import com.kacper.portfele.data.auth.AuthRepository
import com.kacper.portfele.data.auth.FirebaseAuthRepository
import com.kacper.portfele.data.local.PortfeleDatabase
import com.kacper.portfele.data.network.AndroidNetworkMonitor
import com.kacper.portfele.data.network.NetworkMonitor
import com.kacper.portfele.data.remote.nbp.NbpClient
import com.kacper.portfele.data.repository.ExchangeRateRepository
import com.kacper.portfele.data.repository.NbpExchangeRateRepository
import com.kacper.portfele.data.repository.RoomWalletRepository
import com.kacper.portfele.data.repository.WalletRepository
import com.kacper.portfele.data.sensor.PrivacySensors
import com.kacper.portfele.data.settings.SettingsRepository
import com.kacper.portfele.data.settings.SharedPreferencesSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Jedno miejsce, w którym powstają wszystkie narzędzia aplikacji: baza, repozytoria, API, logowanie i czujniki.
 * Każde narzędzie tworzone jest raz i przekazywane dalej (ręczne wstrzykiwanie zależności).
 */
class AppContainer(context: Context) {

    private val isDebuggable: Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /** Zadania w tle, które żyją tak długo jak aplikacja (kursy walut, czujniki). */
    val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: PortfeleDatabase = PortfeleDatabase.create(context)

    val walletRepository: WalletRepository =
        RoomWalletRepository(database.walletDao(), database.entryDao())

    val exchangeRateRepository: ExchangeRateRepository = NbpExchangeRateRepository(
        api = NbpClient.create(enableLogging = isDebuggable),
        rateDao = database.rateDao(),
        scope = applicationScope
    )

    val networkMonitor: NetworkMonitor = AndroidNetworkMonitor(context.applicationContext)

    val settingsRepository: SettingsRepository = SharedPreferencesSettingsRepository(context.applicationContext)

    val authRepository: AuthRepository = FirebaseAuthRepository()

    val privacySensors: PrivacySensors = PrivacySensors(
        context = context.applicationContext,
        settingsRepository = settingsRepository,
        scope = applicationScope
    )
}
