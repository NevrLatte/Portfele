package com.kacper.portfele.ui.walletlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kacper.portfele.AppContainer
import com.kacper.portfele.data.network.NetworkMonitor
import com.kacper.portfele.data.repository.ExchangeRateRepository
import com.kacper.portfele.data.repository.WalletRepository
import com.kacper.portfele.domain.logic.convertMinor
import com.kacper.portfele.domain.logic.percentOf
import com.kacper.portfele.domain.logic.summarizeWallet
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrentRates
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.Wallet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.format.DateTimeFormatter

class WalletListViewModel(
    walletRepository: WalletRepository,
    private val rateRepository: ExchangeRateRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val isOnline: StateFlow<Boolean> =
        networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val walletsWithEntries = combine(
        walletRepository.observeWallets(),
        walletRepository.observeAllEntries()
    ) { wallets, entries -> wallets to entries.groupBy { it.walletId } }

    val uiState: StateFlow<WalletListUiState> = combine(
        walletsWithEntries,
        rateRepository.currentRates,
        isOnline
    ) { (wallets, entriesByWallet), rates, online ->
        buildState(wallets, entriesByWallet, rates, online)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WalletListUiState(isLoading = true))

    init {
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online) refresh()
            }
        }
    }

    fun refresh() {
        if (isRefreshing.value) return
        isRefreshing.value = true
        viewModelScope.launch {
            rateRepository.refreshCurrentRates()
            isRefreshing.value = false
        }
    }

    private fun buildState(
        wallets: List<Wallet>,
        entriesByWallet: Map<String, List<Entry>>,
        rates: CurrentRates?,
        online: Boolean
    ): WalletListUiState {
        var totalPln = 0L
        var totalProfitPln = 0L
        var totalNetPln = 0L
        val missingRates = mutableSetOf<CurrencyCode>()

        val rows = wallets.map { wallet ->
            val summary = summarizeWallet(entriesByWallet[wallet.id].orEmpty(), wallet.targetMinor)
            val rate = plnRate(wallet.currency, rates)
            if (rate == null) {
                missingRates += wallet.currency
            } else {
                totalPln += convertMinor(summary.valueMinor, rate)
                totalProfitPln += convertMinor(summary.profitMinor, rate)
                totalNetPln += convertMinor(summary.netDepositedMinor, rate)
            }
            WalletSummaryUi(
                id = wallet.id,
                name = wallet.name,
                currency = wallet.currency,
                valueMinor = summary.valueMinor,
                valuePlnMinor = rate?.let { convertMinor(summary.valueMinor, it) } ?: 0L,
                profitMinor = summary.profitMinor,
                profitPercent = summary.profitPercent,
                goalMinor = wallet.targetMinor
            )
        }

        return WalletListUiState(
            isLoading = false,
            wallets = rows,
            totalPlnMinor = totalPln,
            totalProfitPlnMinor = totalProfitPln,
            totalProfitPercent = if (totalNetPln > 0) percentOf(totalProfitPln, totalNetPln) else null,
            ratesDate = rates?.effectiveDate?.format(DATE_FORMAT) ?: "",
            isOffline = !online,
            missingRatesFor = missingRates.sortedBy { it.ordinal }
        )
    }

    private fun plnRate(currency: CurrencyCode, rates: CurrentRates?): BigDecimal? =
        if (currency == CurrencyCode.PLN) BigDecimal.ONE else rates?.plnPerUnit(currency)

    companion object {
        private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WalletListViewModel(
                    walletRepository = container.walletRepository,
                    rateRepository = container.exchangeRateRepository,
                    networkMonitor = container.networkMonitor
                )
            }
        }
    }
}
