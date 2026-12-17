package com.kacper.portfele.domain.logic

import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

/** Podsumowanie portfela wyliczone z jego wpisów. Wszystkie kwoty są w walucie portfela. */
data class WalletSummary(
    val netDepositedMinor: Long,
    val valueMinor: Long,
    val profitMinor: Long,
    val profitPercent: BigDecimal?,
    val goalPercent: Int?,
    val lastValuationAt: Instant?
)

/**
 * Najważniejsza logika aplikacji.
 * Wartość = ostatnia wycena + późniejsze wpłaty − późniejsze wypłaty.
 * Zysk = wartość − (suma wpłat − suma wypłat).
 * Wpisy są liczone w kolejności daty, a przy tej samej dacie w kolejności dodania.
 */
fun summarizeWallet(entries: List<Entry>, targetMinor: Long?): WalletSummary {
    val ordered = entries.sortedWith(compareBy<Entry>({ it.occurredAt }, { it.createdAt }))
    var netDeposited = 0L
    var value = 0L
    var lastValuationAt: Instant? = null

    ordered.forEach { entry ->
        when (entry.type) {
            EntryType.DEPOSIT -> {
                netDeposited += entry.amountInWalletMinor
                value += entry.amountInWalletMinor
            }
            EntryType.WITHDRAWAL -> {
                netDeposited -= entry.amountInWalletMinor
                value -= entry.amountInWalletMinor
            }
            EntryType.VALUATION -> {
                value = entry.amountInWalletMinor
                lastValuationAt = entry.occurredAt
            }
        }
    }

    val profit = value - netDeposited
    return WalletSummary(
        netDepositedMinor = netDeposited,
        valueMinor = value,
        profitMinor = profit,
        profitPercent = if (netDeposited > 0) percentOf(profit, netDeposited) else null,
        goalPercent = goalPercent(value, targetMinor),
        lastValuationAt = lastValuationAt
    )
}

private fun goalPercent(valueMinor: Long, targetMinor: Long?): Int? {
    if (targetMinor == null || targetMinor <= 0) return null
    val percent = BigDecimal(valueMinor)
        .multiply(BigDecimal(100))
        .divide(BigDecimal(targetMinor), 0, RoundingMode.HALF_UP)
        .toInt()
    return percent.coerceAtLeast(0)
}
