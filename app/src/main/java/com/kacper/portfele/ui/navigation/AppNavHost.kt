package com.kacper.portfele.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kacper.portfele.ui.entryform.EntryFormDemoRoute
import com.kacper.portfele.ui.walletdetails.WalletDetailsSampleData
import com.kacper.portfele.ui.walletdetails.WalletDetailsScreen
import com.kacper.portfele.ui.walletlist.WalletListSampleData
import com.kacper.portfele.ui.walletlist.WalletListScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var privacyMode by rememberSaveable { mutableStateOf(false) }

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
            PlaceholderScreen(
                title = if (route.walletId == null) "B · Nowy portfel" else "B · Edytuj portfel",
                actions = listOf(
                    PlaceholderAction("Wstecz") { navController.popBackStack() }
                )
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
            PlaceholderScreen(
                title = "E · Ustawienia",
                actions = listOf(
                    PlaceholderAction("Wstecz") { navController.popBackStack() }
                )
            )
        }
    }
}

private class PlaceholderAction(
    val label: String,
    val onClick: () -> Unit
)

@Composable
private fun PlaceholderScreen(
    title: String,
    actions: List<PlaceholderAction>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        actions.forEach { action ->
            Button(onClick = action.onClick) {
                Text(action.label)
            }
        }
    }
}