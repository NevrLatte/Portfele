package com.kacper.portfele.ui.entryform

import com.kacper.portfele.domain.logic.convertMinor
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.ui.common.parseAmountToMinor
import com.kacper.portfele.ui.common.parseRate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

enum class RateStatus { NOT_NEEDED, LOADING, LOADED, ERROR }

/** Dane formularza wpisu i reguły walidacji: kiedy pokazać błąd i kiedy można zapisać. */
data class EntryFormUiState(
    val isEdit: Boolean = false,
    val walletName: String = "",
    val walletCurrency: CurrencyCode = CurrencyCode.PLN,
    val walletValueMinor: Long = 0,
    val walletNetDepositedMinor: Long = 0,
    val type: EntryType = EntryType.DEPOSIT,
    val amountText: String = "",
    val currency: CurrencyCode = CurrencyCode.PLN,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val rateText: String = "",
    val rateStatus: RateStatus = RateStatus.NOT_NEEDED,
    val rateDate: LocalDate? = null,
    val note: String = "",
    val rateErrorMessage: String? = null
) {
    val needsRate: Boolean
        get() = type != EntryType.VALUATION && currency != walletCurrency

    val amountMinor: Long?
        get() = parseAmountToMinor(amountText)

    val rate: BigDecimal?
        get() = if (needsRate) parseRate(rateText) else BigDecimal.ONE

    val amountInWalletMinor: Long?
        get() {
            val amount = amountMinor ?: return null
            val currentRate = rate ?: return null
            return convertMinor(amount, currentRate)
        }

    val amountError: Boolean
        get() = amountText.isNotBlank() &&
                (amountMinor == null || (type != EntryType.VALUATION && amountMinor == 0L))

    val rateError: Boolean
        get() = needsRate && rateText.isNotBlank() && parseRate(rateText) == null

    val exceedsWalletValue: Boolean
        get() = type == EntryType.WITHDRAWAL && (amountInWalletMinor ?: 0L) > walletValueMinor

    val valuationWithoutDeposits: Boolean
        get() = type == EntryType.VALUATION && walletNetDepositedMinor <= 0L

    val canSave: Boolean
        get() {
            val amount = amountMinor ?: return false
            if (type != EntryType.VALUATION && amount == 0L) return false
            if (needsRate && (rateStatus == RateStatus.LOADING || parseRate(rateText) == null)) return false
            return true
        }
}
