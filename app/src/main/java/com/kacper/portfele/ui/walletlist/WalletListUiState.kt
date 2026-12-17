package com.kacper.portfele.ui.walletlist

import com.kacper.portfele.domain.model.CurrencyCode
import java.math.BigDecimal

data class WalletSummaryUi(
    val id: String,
    val name: String,
    val currency: CurrencyCode,
    val valueMinor: Long,
    val valuePlnMinor: Long,
    val profitMinor: Long,
    val profitPercent: BigDecimal?,
    val goalMinor: Long?
)

data class WalletListUiState(
    val isLoading: Boolean = false,
    val wallets: List<WalletSummaryUi> = emptyList(),
    val totalPlnMinor: Long = 0,
    val totalProfitPlnMinor: Long = 0,
    val totalProfitPercent: BigDecimal? = BigDecimal.ZERO,
    val ratesDate: String = "",
    val isOffline: Boolean = false,
    val missingRatesFor: List<CurrencyCode> = emptyList()
)
