package com.kacper.portfele.ui.walletform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun WalletFormDestination(
    walletId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: WalletFormViewModel = viewModel(factory = WalletFormViewModel.factory(container, walletId))
    val state by viewModel.state.collectAsState()
    val result by viewModel.result.collectAsState()

    LaunchedEffect(result) {
        when (result) {
            WalletFormResult.SAVED -> onSaved()
            WalletFormResult.DELETED -> onDeleted()
            null -> Unit
        }
    }

    WalletFormScreen(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onGoalChange = viewModel::onGoalChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onInitialValueChange = viewModel::onInitialValueChange
    )
}
