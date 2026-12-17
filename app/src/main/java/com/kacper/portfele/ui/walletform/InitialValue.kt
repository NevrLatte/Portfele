package com.kacper.portfele.ui.walletform

import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.Wallet
import java.time.temporal.ChronoUnit

const val INITIAL_VALUE_NOTE = "Stan początkowy"

/** Tworzy wpłatę „Stan początkowy” dla nowego portfela. Dla kwoty 0 zwraca null (nie ma czego zapisać). */
fun initialValueEntry(wallet: Wallet, amountMinor: Long, id: String): Entry? {
    if (amountMinor <= 0L) return null
    return Entry(
        id = id,
        walletId = wallet.id,
        type = EntryType.DEPOSIT,
        amountMinor = amountMinor,
        currency = wallet.currency,
        rateToWalletCurrency = null,
        amountInWalletMinor = amountMinor,
        occurredAt = wallet.createdAt.truncatedTo(ChronoUnit.MINUTES),
        createdAt = wallet.createdAt,
        note = INITIAL_VALUE_NOTE
    )
}
