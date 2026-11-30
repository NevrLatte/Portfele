package com.kacper.portfele.ui.walletdetails

import com.kacper.portfele.domain.logic.summarizeWallet
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.Wallet
import com.kacper.portfele.ui.common.formatMoney
import com.kacper.portfele.ui.common.formatRate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")
private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private val POLISH_MONTHS = listOf(
    "Styczeń", "Luty", "Marzec", "Kwiecień", "Maj", "Czerwiec",
    "Lipiec", "Sierpień", "Wrzesień", "Październik", "Listopad", "Grudzień"
)

fun buildWalletDetails(wallet: Wallet, entries: List<Entry>, zone: ZoneId): WalletDetailsUiState {
    val summary = summarizeWallet(entries, wallet.targetMinor)
    val newestFirst = entries.sortedWith(
        compareByDescending<Entry> { it.occurredAt }.thenByDescending { it.createdAt }
    )
    val months = newestFirst
        .groupBy { YearMonth.from(LocalDateTime.ofInstant(it.occurredAt, zone)) }
        .map { (month, monthEntries) ->
            EntryMonthUi(
                label = monthLabel(month),
                entries = monthEntries.map { it.toRow(wallet, zone) }
            )
        }
    return WalletDetailsUiState(
        isLoading = false,
        walletId = wallet.id,
        name = wallet.name,
        currency = wallet.currency,
        valueMinor = summary.valueMinor,
        netDepositedMinor = summary.netDepositedMinor,
        profitMinor = summary.profitMinor,
        profitPercent = summary.profitPercent,
        goalMinor = wallet.targetMinor,
        lastValuationDate = summary.lastValuationAt?.atZone(zone)?.toLocalDate()?.format(DATE_FORMAT),
        months = months
    )
}

fun monthLabel(month: YearMonth): String = "${POLISH_MONTHS[month.monthValue - 1]} ${month.year}"

private fun Entry.toRow(wallet: Wallet, zone: ZoneId): EntryRowUi {
    val rateInfo = rateToWalletCurrency
    val foreignText = if (currency != wallet.currency && rateInfo != null) {
        "${formatMoney(amountMinor, currency)} × ${formatRate(rateInfo.rate)}"
    } else {
        null
    }
    return EntryRowUi(
        id = id,
        type = type,
        dateTime = LocalDateTime.ofInstant(occurredAt, zone).format(DATE_TIME_FORMAT),
        note = note,
        amountInWalletMinor = amountInWalletMinor,
        foreignText = foreignText
    )
}
