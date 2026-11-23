package com.kacper.portfele.ui.walletlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun WalletListDestination(
    privacyMode: Boolean,
    onTogglePrivacy: () -> Unit,
    onWalletClick: (String) -> Unit,
    onAddWallet: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: WalletListViewModel = viewModel(factory = WalletListViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    WalletListScreen(
        state = state,
        privacyMode = privacyMode,
        onTogglePrivacy = onTogglePrivacy,
        onWalletClick = onWalletClick,
        onAddWallet = onAddWallet,
        onOpenSettings = onOpenSettings
    )
}
