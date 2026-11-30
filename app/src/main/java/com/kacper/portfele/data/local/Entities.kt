package com.kacper.portfele.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currency: String,
    val targetMinor: Long?,
    val createdAt: Long
)

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("walletId")]
)
data class EntryEntity(
    @PrimaryKey val id: String,
    val walletId: String,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val rate: BigDecimal?,
    val rateDate: LocalDate?,
    val amountInWalletMinor: Long,
    val occurredAt: Long,
    val createdAt: Long,
    val note: String
)

@Entity(tableName = "current_rates")
data class CurrentRateEntity(
    @PrimaryKey val currency: String,
    val plnPerUnit: BigDecimal,
    val effectiveDate: LocalDate,
    val tableNo: String,
    val fetchedAt: Long
)

@Entity(
    tableName = "historical_rates",
    primaryKeys = ["currency", "requestedDate"]
)
data class HistoricalRateEntity(
    val currency: String,
    val requestedDate: LocalDate,
    val plnPerUnit: BigDecimal,
    val effectiveDate: LocalDate,
    val tableNo: String
)
