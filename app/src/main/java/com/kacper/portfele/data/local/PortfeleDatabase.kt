package com.kacper.portfele.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** Baza Room zapisana w pliku portfele.db: portfele, wpisy i zapamiętane kursy walut. */
@Database(
    entities = [
        WalletEntity::class,
        EntryEntity::class,
        CurrentRateEntity::class,
        HistoricalRateEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PortfeleDatabase : RoomDatabase() {

    abstract fun walletDao(): WalletDao

    abstract fun entryDao(): EntryDao

    abstract fun rateDao(): RateDao

    companion object {
        const val NAME = "portfele.db"

        fun create(context: Context): PortfeleDatabase =
            Room.databaseBuilder(context.applicationContext, PortfeleDatabase::class.java, NAME).build()
    }
}
