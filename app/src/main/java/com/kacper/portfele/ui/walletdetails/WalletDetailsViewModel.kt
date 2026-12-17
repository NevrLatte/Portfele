package com.kacper.portfele.ui.walletdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.repository.WalletRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId

/** Szczegóły portfela: łączy portfel z jego wpisami i zamienia je na UiState (buildWalletDetails). */
class WalletDetailsViewModel(
    walletId: String,
    repository: WalletRepository,
    zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    val uiState: StateFlow<WalletDetailsUiState> = combine(
        repository.observeWallet(walletId),
        repository.observeEntries(walletId)
    ) { wallet, entries ->
        if (wallet == null) {
            WalletDetailsUiState(isLoading = false, walletId = walletId)
        } else {
            buildWalletDetails(wallet, entries, zone)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        WalletDetailsUiState(isLoading = true, walletId = walletId)
    )

    companion object {
        fun factory(container: AppContainer, walletId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WalletDetailsViewModel(walletId, container.walletRepository)
            }
        }
    }
}
