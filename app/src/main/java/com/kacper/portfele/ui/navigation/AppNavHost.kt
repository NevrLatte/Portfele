package com.kacper.portfele.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kacper.portfele.ui.AppViewModel
import com.kacper.portfele.ui.common.rememberAppContainer
import com.kacper.portfele.ui.entryform.EntryFormDestination
import com.kacper.portfele.ui.login.LoginDestination
import com.kacper.portfele.ui.settings.SettingsDestination
import com.kacper.portfele.ui.walletdetails.WalletDetailsDestination
import com.kacper.portfele.ui.walletform.WalletFormDestination
import com.kacper.portfele.ui.walletlist.WalletListDestination

/**
 * Bramka logowania: bez zalogowanego użytkownika pokazuje ekran logowania,
 * a po zalogowaniu nawigację między ekranami aplikacji.
 */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModel.factory(rememberAppContainer()))
    val user by appViewModel.currentUser.collectAsState()

    if (user == null) {
        LoginDestination()
    } else {
        MainNavHost(appViewModel = appViewModel, accountEmail = user?.email, modifier = modifier)
    }
}

/** Mapa ekranów: każda trasa (Route) ma swój ekran. Ekran startowy to lista portfeli. */
@Composable
private fun MainNavHost(
    appViewModel: AppViewModel,
    accountEmail: String?,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val settings by appViewModel.settings.collectAsState()
    val privacyMode by appViewModel.privacyMode.collectAsState()

    NavHost(
        navController = navController,
        startDestination = WalletListRoute,
        modifier = modifier
    ) {
        composable<WalletListRoute> {
            WalletListDestination(
                privacyMode = privacyMode,
                onTogglePrivacy = { appViewModel.togglePrivacy() },
                onWalletClick = { walletId -> navController.navigateSafely(WalletDetailsRoute(walletId = walletId)) },
                onAddWallet = { navController.navigateSafely(WalletFormRoute()) },
                onOpenSettings = { navController.navigateSafely(SettingsRoute) }
            )
        }

        composable<WalletFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletFormRoute>()
            WalletFormDestination(
                walletId = route.walletId,
                onBack = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
                onDeleted = { navController.popBackStack(WalletListRoute, inclusive = false) }
            )
        }

        composable<WalletDetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletDetailsRoute>()
            WalletDetailsDestination(
                walletId = route.walletId,
                privacyMode = privacyMode,
                onBack = { navController.popBackStackSafely() },
                onTogglePrivacy = { appViewModel.togglePrivacy() },
                onEditWallet = { navController.navigateSafely(WalletFormRoute(walletId = route.walletId)) },
                onAddEntry = { navController.navigateSafely(EntryFormRoute(walletId = route.walletId)) },
                onEntryClick = { entryId ->
                    navController.navigateSafely(EntryFormRoute(walletId = route.walletId, entryId = entryId))
                }
            )
        }

        composable<EntryFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EntryFormRoute>()
            EntryFormDestination(
                walletId = route.walletId,
                entryId = route.entryId,
                onDone = { navController.popBackStackSafely() }
            )
        }

        composable<SettingsRoute> {
            SettingsDestination(
                hideAmounts = settings.hideAmounts,
                onHideAmountsChange = { appViewModel.setHideAmounts(it) },
                sensorEnabled = settings.proximitySensorEnabled,
                onSensorEnabledChange = { appViewModel.setProximitySensorEnabled(it) },
                shakeEnabled = settings.shakeEnabled,
                onShakeEnabledChange = { appViewModel.setShakeEnabled(it) },
                accountEmail = accountEmail,
                onSignOut = { appViewModel.signOut() },
                onBack = { navController.popBackStackSafely() }
            )
        }
    }
}