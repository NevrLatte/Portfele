package com.kacper.portfele.ui.walletdetails

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun WalletDetailsDestination(
    walletId: String,
    privacyMode: Boolean,
    onBack: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onEditWallet: () -> Unit,
    onAddEntry: () -> Unit,
    onEntryClick: (String) -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: WalletDetailsViewModel = viewModel(
        factory = WalletDetailsViewModel.factory(container, walletId)
    )
    val state by viewModel.uiState.collectAsState()

    WalletDetailsScreen(
        state = state,
        privacyMode = privacyMode,
        onBack = onBack,
        onTogglePrivacy = onTogglePrivacy,
        onEditWallet = onEditWallet,
        onAddEntry = onAddEntry,
        onEntryClick = onEntryClick
    )
}
