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
import com.kacper.portfele.ui.entryform.EntryFormDemoRoute
import com.kacper.portfele.ui.settings.SettingsDemoRoute
import com.kacper.portfele.ui.walletdetails.WalletDetailsSampleData
import com.kacper.portfele.ui.walletdetails.WalletDetailsScreen
import com.kacper.portfele.ui.walletform.WalletFormDemoRoute
import com.kacper.portfele.ui.walletlist.WalletListSampleData
import com.kacper.portfele.ui.walletlist.WalletListScreen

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
            WalletListScreen(
                state = WalletListSampleData.state,
                privacyMode = privacyMode,
                onTogglePrivacy = { privacyMode = !privacyMode },
                onWalletClick = { walletId -> navController.navigate(WalletDetailsRoute(walletId = walletId)) },
                onAddWallet = { navController.navigate(WalletFormRoute()) },
                onOpenSettings = { navController.navigate(SettingsRoute) }
            )
        }

        composable<WalletFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletFormRoute>()
            WalletFormDemoRoute(
                walletId = route.walletId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onDeleted = { navController.popBackStack(WalletListRoute, inclusive = false) }
            )
        }

        composable<WalletDetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<WalletDetailsRoute>()
            WalletDetailsScreen(
                state = WalletDetailsSampleData.forWallet(route.walletId),
                privacyMode = privacyMode,
                onBack = { navController.popBackStack() },
                onTogglePrivacy = { privacyMode = !privacyMode },
                onEditWallet = { navController.navigate(WalletFormRoute(walletId = route.walletId)) },
                onAddEntry = { navController.navigate(EntryFormRoute(walletId = route.walletId)) },
                onEntryClick = { entryId ->
                    navController.navigate(EntryFormRoute(walletId = route.walletId, entryId = entryId))
                }
            )
        }

        composable<EntryFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EntryFormRoute>()
            EntryFormDemoRoute(
                walletId = route.walletId,
                entryId = route.entryId,
                onDone = { navController.popBackStack() }
            )
        }

        composable<SettingsRoute> {
            SettingsDemoRoute(
                privacyMode = privacyMode,
                onPrivacyModeChange = { privacyMode = it },
                sensorEnabled = sensorEnabled,
                onSensorEnabledChange = { sensorEnabled = it },
                onBack = { navController.popBackStack() }
            )
        }
    }
}