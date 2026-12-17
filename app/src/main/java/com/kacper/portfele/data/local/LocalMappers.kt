package com.kacper.portfele.data.local

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.CurrencyRate
import com.kacper.portfele.domain.model.Entry
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.domain.model.ExchangeRateInfo
import com.kacper.portfele.domain.model.Wallet
import java.time.Instant
import java.time.LocalDate

/** Mappery: zamieniają wiersze bazy (…Entity) na modele domeny i z powrotem. */
fun WalletEntity.toDomain(): Wallet = Wallet(
    id = id,
    name = name,
    currency = CurrencyCode.valueOf(currency),
    targetMinor = targetMinor,
    createdAt = Instant.ofEpochMilli(createdAt)
)

fun Wallet.toEntity(): WalletEntity = WalletEntity(
    id = id,
    name = name,
    currency = currency.name,
    targetMinor = targetMinor,
    createdAt = createdAt.toEpochMilli()
)

fun EntryEntity.toDomain(): Entry {
    val entryRate = rate
    val entryRateDate = rateDate
    return Entry(
        id = id,
        walletId = walletId,
        type = EntryType.valueOf(type),
        amountMinor = amountMinor,
        currency = CurrencyCode.valueOf(currency),
        rateToWalletCurrency = if (entryRate != null && entryRateDate != null) {
            ExchangeRateInfo(rate = entryRate, effectiveDate = entryRateDate)
        } else {
            null
        },
        amountInWalletMinor = amountInWalletMinor,
        occurredAt = Instant.ofEpochMilli(occurredAt),
        createdAt = Instant.ofEpochMilli(createdAt),
        note = note
    )
}

fun Entry.toEntity(): EntryEntity = EntryEntity(
    id = id,
    walletId = walletId,
    type = type.name,
    amountMinor = amountMinor,
    currency = currency.name,
    rate = rateToWalletCurrency?.rate,
    rateDate = rateToWalletCurrency?.effectiveDate,
    amountInWalletMinor = amountInWalletMinor,
    occurredAt = occurredAt.toEpochMilli(),
    createdAt = createdAt.toEpochMilli(),
    note = note
)

fun CurrentRateEntity.toDomain(): CurrencyRate = CurrencyRate(
    currency = CurrencyCode.valueOf(currency),
    plnPerUnit = plnPerUnit,
    effectiveDate = effectiveDate,
    tableNo = tableNo
)

fun CurrencyRate.toCurrentEntity(fetchedAt: Instant): CurrentRateEntity = CurrentRateEntity(
    currency = currency.name,
    plnPerUnit = plnPerUnit,
    effectiveDate = effectiveDate,
    tableNo = tableNo,
    fetchedAt = fetchedAt.toEpochMilli()
)

fun HistoricalRateEntity.toDomain(): CurrencyRate = CurrencyRate(
    currency = CurrencyCode.valueOf(currency),
    plnPerUnit = plnPerUnit,
    effectiveDate = effectiveDate,
    tableNo = tableNo
)

fun CurrencyRate.toHistoricalEntity(requestedDate: LocalDate): HistoricalRateEntity = HistoricalRateEntity(
    currency = currency.name,
    requestedDate = requestedDate,
    plnPerUnit = plnPerUnit,
    effectiveDate = effectiveDate,
    tableNo = tableNo
)
