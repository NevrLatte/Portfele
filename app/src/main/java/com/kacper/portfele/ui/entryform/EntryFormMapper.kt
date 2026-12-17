package com.kacper.portfele.ui.entryform

import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.common.formatAmountInput
import com.kacper.portfele.ui.common.formatRate
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Zamienia wypełniony formularz na Entry, razem z kursem i kwotą w walucie portfela. */
fun EntryFormUiState.toEntry(
    id: String,
    walletId: String,
    createdAt: Instant,
    zone: ZoneId
): Entry? {
    if (!canSave) return null
    val amount = amountMinor ?: return null
    val amountInWallet = amountInWalletMinor ?: return null
    val rateInfo = if (needsRate) {
        val entryRate = rate ?: return null
        ExchangeRateInfo(rate = entryRate, effectiveDate = rateDate ?: date)
    } else {
        null
    }
    return Entry(
        id = id,
        walletId = walletId,
        type = type,
        amountMinor = amount,
        currency = if (type == EntryType.VALUATION) walletCurrency else currency,
        rateToWalletCurrency = rateInfo,
        amountInWalletMinor = amountInWallet,
        occurredAt = LocalDateTime.of(date, time).atZone(zone).toInstant(),
        createdAt = createdAt,
        note = note.trim()
    )
}

/** Przygotowuje stan formularza: pusty dla nowego wpisu albo wypełniony danymi edytowanego wpisu. */
fun entryFormStateFor(
    wallet: Wallet,
    walletValueMinor: Long,
    entry: Entry?,
    zone: ZoneId,
    now: Instant,
    walletNetDepositedMinor: Long = 0L
): EntryFormUiState {
    val nowLocal = LocalDateTime.ofInstant(now, zone)
    val base = EntryFormUiState(
        isEdit = false,
        walletName = wallet.name,
        walletCurrency = wallet.currency,
        walletValueMinor = walletValueMinor,
        walletNetDepositedMinor = walletNetDepositedMinor,
        currency = wallet.currency,
        date = nowLocal.toLocalDate(),
        time = nowLocal.toLocalTime().withSecond(0).withNano(0)
    )
    if (entry == null) return base
    val occurredAt = LocalDateTime.ofInstant(entry.occurredAt, zone)
    val rateInfo = entry.rateToWalletCurrency
    return base.copy(
        isEdit = true,
        type = entry.type,
        amountText = formatAmountInput(entry.amountMinor),
        currency = entry.currency,
        date = occurredAt.toLocalDate(),
        time = occurredAt.toLocalTime().withSecond(0).withNano(0),
        rateText = rateInfo?.let { formatRate(it.rate) } ?: "",
        rateStatus = if (rateInfo != null) RateStatus.LOADED else RateStatus.NOT_NEEDED,
        rateDate = rateInfo?.effectiveDate,
        note = entry.note
    )
}
