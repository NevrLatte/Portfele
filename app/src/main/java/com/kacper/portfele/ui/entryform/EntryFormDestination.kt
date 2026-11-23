package com.kacper.portfele.ui.entryform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kacper.portfele.ui.common.rememberAppContainer

@Composable
fun EntryFormDestination(
    walletId: String,
    entryId: String?,
    onDone: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: EntryFormViewModel = viewModel(
        factory = EntryFormViewModel.factory(container, walletId, entryId)
    )
    val state by viewModel.state.collectAsState()
    val result by viewModel.result.collectAsState()

    LaunchedEffect(result) {
        if (result != null) onDone()
    }

    EntryFormScreen(
        state = state,
        onBack = onDone,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onDateChange = viewModel::onDateChange,
        onTimeChange = viewModel::onTimeChange,
        onRateChange = viewModel::onRateChange,
        onRetryRate = viewModel::onRetryRate,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}
