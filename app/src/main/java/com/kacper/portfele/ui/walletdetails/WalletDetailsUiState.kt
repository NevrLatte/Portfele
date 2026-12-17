package com.kacper.portfele.ui.walletdetails

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.EntryType
import java.math.BigDecimal

data class EntryRowUi(
    val id: String,
    val type: EntryType,
    val dateTime: String,
    val note: String,
    val amountInWalletMinor: Long,
    val foreignText: String?
)

data class EntryMonthUi(
    val label: String,
    val entries: List<EntryRowUi>
)

data class WalletDetailsUiState(
    val isLoading: Boolean = false,
    val walletId: String = "",
    val name: String = "",
    val currency: CurrencyCode = CurrencyCode.PLN,
    val valueMinor: Long = 0,
    val netDepositedMinor: Long = 0,
    val profitMinor: Long = 0,
    val profitPercent: BigDecimal? = BigDecimal.ZERO,
    val goalMinor: Long? = null,
    val lastValuationDate: String? = null,
    val months: List<EntryMonthUi> = emptyList()
)
