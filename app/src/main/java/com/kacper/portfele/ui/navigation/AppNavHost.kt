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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = WalletListRoute,
        modifier = modifier
    ) {
        composable<WalletListRoute> {
            PlaceholderScreen(
                title = "A · Lista portfeli",
                actions = listOf(
                    PlaceholderAction("Szczegóły portfela") {
                        navController.navigate(WalletDetailsRoute(walletId = "demo"))
                    },
                    PlaceholderAction("Nowy portfel") {
                        navController.navigate(WalletFormRoute())
                    },
                    PlaceholderAction("Ustawienia") {
                        navController.navigate(SettingsRoute)
                    }
                )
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
            PlaceholderScreen(
                title = "C · Szczegóły portfela: ${route.walletId}",
                actions = listOf(
                    PlaceholderAction("Edytuj portfel") {
                        navController.navigate(WalletFormRoute(walletId = route.walletId))
                    },
                    PlaceholderAction("Nowy wpis") {
                        navController.navigate(EntryFormRoute(walletId = route.walletId))
                    },
                    PlaceholderAction("Wstecz") { navController.popBackStack() }
                )
            )
        }

        composable<EntryFormRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EntryFormRoute>()
            PlaceholderScreen(
                title = if (route.entryId == null) "D · Nowy wpis" else "D · Edytuj wpis",
                actions = listOf(
                    PlaceholderAction("Wstecz") { navController.popBackStack() }
                )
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