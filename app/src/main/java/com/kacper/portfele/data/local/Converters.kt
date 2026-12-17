package com.kacper.portfele.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal
import java.time.LocalDate

/** Uczy Room zapisywać BigDecimal i LocalDate jako tekst. */
class Converters {

    @TypeConverter
    fun bigDecimalToText(value: BigDecimal): String = value.toPlainString()

    @TypeConverter
    fun textToBigDecimal(value: String): BigDecimal = BigDecimal(value)

    @TypeConverter
    fun localDateToText(value: LocalDate): String = value.toString()

    @TypeConverter
    fun textToLocalDate(value: String): LocalDate = LocalDate.parse(value)
}
