package com.kacper.portfele.domain.model

import java.time.Instant

/** Portfel, czyli cel oszczędnościowy. Waluta jest ustalana przy tworzeniu, a cel zapisany w groszach (centach). */
data class Wallet(
    val id: String,
    val name: String,
    val currency: CurrencyCode,
    val targetMinor: Long?,
    val createdAt: Instant
) {
    init {
        require(name.isNotBlank()) { "Nazwa portfela nie może być pusta" }
        require(targetMinor == null || targetMinor > 0) { "Cel musi być większy od zera" }
    }
}