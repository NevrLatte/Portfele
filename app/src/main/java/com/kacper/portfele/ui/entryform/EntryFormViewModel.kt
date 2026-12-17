package com.kacper.portfele.ui.entryform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.repository.ExchangeRateRepository
import com.kacper.portfele.data.repository.WalletRepository
import com.kacper.portfele.domain.logic.summarizeWallet
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.LoadResult
import com.kacper.portfele.ui.common.formatRate
import com.kacper.portfele.ui.common.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID

enum class EntryFormResult { SAVED, DELETED }

/** Formularz wpisu: wczytuje portfel i edytowany wpis, pobiera kurs NBP i zapisuje wynik w bazie. */
class EntryFormViewModel(
    private val walletId: String,
    private val entryId: String?,
    private val walletRepository: WalletRepository,
    private val rateRepository: ExchangeRateRepository,
    private val clock: () -> Instant = { Instant.now() },
    private val zone: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val _state = MutableStateFlow(EntryFormUiState(isEdit = entryId != null))
    val state: StateFlow<EntryFormUiState> = _state.asStateFlow()

    private val _result = MutableStateFlow<EntryFormResult?>(null)
    val result: StateFlow<EntryFormResult?> = _result.asStateFlow()

    private var existing: Entry? = null
    private var rateJob: Job? = null
    private var isBusy = false

    init {
        viewModelScope.launch {
            val wallet = walletRepository.getWallet(walletId) ?: return@launch
            val entry = entryId?.let { walletRepository.getEntry(it) }
            existing = entry
            val otherEntries = walletRepository.observeEntries(walletId).first().filter { it.id != entryId }
            val summary = summarizeWallet(otherEntries, wallet.targetMinor)
            _state.value = entryFormStateFor(
                wallet = wallet,
                walletValueMinor = summary.valueMinor,
                entry = entry,
                zone = zone,
                now = clock(),
                walletNetDepositedMinor = summary.netDepositedMinor
            )
            val loaded = _state.value
            if (loaded.needsRate && loaded.rateText.isBlank()) loadRate()
        }
    }

    fun onTypeChange(type: EntryType) {
        val neededRateBefore = _state.value.needsRate
        _state.update { current ->
            if (type == EntryType.VALUATION) {
                current.copy(type = type, currency = current.walletCurrency)
            } else {
                current.copy(type = type)
            }
        }
        if (neededRateBefore != _state.value.needsRate) loadRate()
    }

    fun onAmountChange(text: String) {
        _state.update { it.copy(amountText = text) }
    }

    fun onCurrencyChange(currency: CurrencyCode) {
        _state.update { it.copy(currency = currency) }
        loadRate()
    }

    fun onDateChange(date: LocalDate) {
        _state.update { it.copy(date = date) }
        loadRate()
    }

    fun onTimeChange(time: LocalTime) {
        _state.update { it.copy(time = time) }
    }

    fun onRateChange(text: String) {
        _state.update { it.copy(rateText = text) }
    }

    fun onRetryRate() {
        loadRate()
    }

    fun onNoteChange(note: String) {
        _state.update { it.copy(note = note) }
    }

    /** Zamienia stan formularza na Entry i zapisuje go w bazie. */
    fun save() {
        val current = _state.value
        if (!current.canSave || isBusy) return
        isBusy = true
        viewModelScope.launch {
            val base = existing
            val entry = current.toEntry(
                id = base?.id ?: UUID.randomUUID().toString(),
                walletId = walletId,
                createdAt = base?.createdAt ?: clock().truncatedTo(ChronoUnit.MILLIS),
                zone = zone
            )
            if (entry == null) {
                isBusy = false
                return@launch
            }
            walletRepository.saveEntry(entry)
            _result.value = EntryFormResult.SAVED
        }
    }

    fun delete() {
        val id = existing?.id ?: return
        if (isBusy) return
        isBusy = true
        viewModelScope.launch {
            walletRepository.deleteEntry(id)
            _result.value = EntryFormResult.DELETED
        }
    }

    /**
     * Pobiera kurs z dnia wpisu, gdy waluta wpisu różni się od waluty portfela.
     * Wcześniejsze, niedokończone pobieranie jest anulowane.
     */
    private fun loadRate() {
        rateJob?.cancel()
        val current = _state.value
        if (!current.needsRate) {
            _state.update { it.copy(rateStatus = RateStatus.NOT_NEEDED, rateText = "", rateDate = null, rateErrorMessage = null) }
            return
        }
        _state.update { it.copy(rateStatus = RateStatus.LOADING, rateErrorMessage = null) }
        rateJob = viewModelScope.launch {
            when (val result = rateRepository.getCrossRateForDate(current.currency, current.walletCurrency, current.date)) {
                is LoadResult.Success -> _state.update {
                    it.copy(
                        rateStatus = RateStatus.LOADED,
                        rateText = formatRate(result.data.rate),
                        rateDate = result.data.effectiveDate,
                        rateErrorMessage = null
                    )
                }
                is LoadResult.Error -> _state.update {
                    it.copy(
                        rateStatus = RateStatus.ERROR,
                        rateText = "",
                        rateDate = null,
                        rateErrorMessage = result.error.toUserMessage()
                    )
                }
                LoadResult.Loading -> Unit
            }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            walletId: String,
            entryId: String?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                EntryFormViewModel(
                    walletId = walletId,
                    entryId = entryId,
                    walletRepository = container.walletRepository,
                    rateRepository = container.exchangeRateRepository
                )
            }
        }
    }
}
