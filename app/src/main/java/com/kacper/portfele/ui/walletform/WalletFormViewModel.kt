package com.kacper.portfele.ui.walletform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.repository.WalletCurrencyLockedException
import com.kacper.portfele.data.repository.WalletRepository
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.common.formatAmountInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

enum class WalletFormResult { SAVED, DELETED }

/** Formularz portfela. Gdy walletId jest null, tworzymy nowy portfel, w przeciwnym razie edytujemy istniejący. */
class WalletFormViewModel(
    private val walletId: String?,
    private val repository: WalletRepository,
    private val clock: () -> Instant = { Instant.now() }
) : ViewModel() {

    private val _state = MutableStateFlow(WalletFormUiState(isEdit = walletId != null))
    val state: StateFlow<WalletFormUiState> = _state.asStateFlow()

    private val _result = MutableStateFlow<WalletFormResult?>(null)
    val result: StateFlow<WalletFormResult?> = _result.asStateFlow()

    private var existing: Wallet? = null
    private var isBusy = false

    init {
        if (walletId != null) {
            viewModelScope.launch {
                val wallet = repository.getWallet(walletId) ?: return@launch
                existing = wallet
                val hasEntries = repository.hasEntries(wallet.id)
                _state.update {
                    it.copy(
                        name = wallet.name,
                        currency = wallet.currency,
                        goalText = wallet.targetMinor?.let { formatAmountInput(it) } ?: "",
                        hasEntries = hasEntries
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name, nameTouched = true) }
    }

    fun onCurrencyChange(currency: CurrencyCode) {
        if (_state.value.currencyLocked) return
        _state.update { it.copy(currency = currency) }
    }

    fun onGoalChange(text: String) {
        _state.update { it.copy(goalText = text) }
    }

    fun onInitialValueChange(text: String) {
        _state.update { it.copy(initialValueText = text) }
    }

    /** Zapisuje portfel. Dla nowego portfela zapisuje też „Stan początkowy” jako pierwszą wpłatę. */
    fun save() {
        val current = _state.value
        if (!current.canSave || isBusy) return
        isBusy = true
        viewModelScope.launch {
            val base = existing
            val wallet = Wallet(
                id = base?.id ?: UUID.randomUUID().toString(),
                name = current.name.trim(),
                currency = current.currency,
                targetMinor = current.goalMinor,
                createdAt = base?.createdAt ?: clock().truncatedTo(ChronoUnit.MILLIS)
            )
            try {
                repository.saveWallet(wallet)
                if (base == null) {
                    initialValueEntry(wallet, current.initialValueMinor ?: 0L, UUID.randomUUID().toString())
                        ?.let { repository.saveEntry(it) }
                }
                _result.value = WalletFormResult.SAVED
            } catch (e: WalletCurrencyLockedException) {
                _state.update { it.copy(hasEntries = true, currency = base?.currency ?: it.currency) }
                isBusy = false
            }
        }
    }

    fun delete() {
        val id = existing?.id ?: return
        if (isBusy) return
        isBusy = true
        viewModelScope.launch {
            repository.deleteWallet(id)
            _result.value = WalletFormResult.DELETED
        }
    }

    companion object {
        fun factory(container: AppContainer, walletId: String?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WalletFormViewModel(walletId, container.walletRepository)
            }
        }
    }
}
