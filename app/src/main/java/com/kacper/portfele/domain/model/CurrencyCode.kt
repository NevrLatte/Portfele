package com.kacper.portfele.domain.model

/** Obsługiwane waluty i ich symbole. */
enum class CurrencyCode(val symbol: String) {
    PLN("zł"),
    EUR("€"),
    USD("$"),
    GBP("£"),
    CHF("CHF");

    companion object {
        fun fromCode(code: String): CurrencyCode? =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) }
    }
}