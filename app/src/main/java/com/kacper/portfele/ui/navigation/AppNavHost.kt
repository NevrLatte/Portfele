package com.kacper.portfele.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kacper.portfele.ui.entryform.EntryFormDestination
import com.kacper.portfele.ui.settings.SettingsDestination
import com.kacper.portfele.ui.walletdetails.WalletDetailsSampleData
import com.kacper.portfele.ui.walletdetails.WalletDetailsScreen
import com.kacper.portfele.ui.walletform.WalletFormDemoRoute
import com.kacper.portfele.ui.walletlist.WalletListDestination

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var privacyMode by rememberSaveable { mutableStateOf(false) }
    var sensorEnabled by rememberSaveable { mutableStateOf(true) }

    NavHost(
        navController = navController,
        startDestination = WalletListRoute,
        modifier = modifier
    ) {
        composable<WalletListRoute> {
            WalletListDestination(
                privacyMode = privacyMode,
                onTogglePrivacy = { privacyMode = !privacyMode },
                onWalletClick = { walletId -> navController.navigateSafely(WalletDetailsRoute(walletId = walletId)) },
                onAddWallet = { navController.navigateSafely(WalletFormRoute()) },
                onOpenSettings = { navController.navigateSafely(SettingsRoute) }
            )
        }

        composable<WalletFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletFormRoute>()
            WalletFormDemoRoute(
                walletId = route.walletId,
                onBack = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
                onDeleted = { navController.popBackStack(WalletListRoute, inclusive = false) }
            )
        }

        composable<WalletDetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletDetailsRoute>()
            WalletDetailsScreen(
                state = WalletDetailsSampleData.forWallet(route.walletId),
                privacyMode = privacyMode,
                onBack = { navController.popBackStackSafely() },
                onTogglePrivacy = { privacyMode = !privacyMode },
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
                privacyMode = privacyMode,
                onPrivacyModeChange = { privacyMode = it },
                sensorEnabled = sensorEnabled,
                onSensorEnabledChange = { sensorEnabled = it },
                onBack = { navController.popBackStackSafely() }
            )
        }
    }
}