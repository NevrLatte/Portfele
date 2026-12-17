package com.kacper.portfele.ui.walletform

import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.ui.common.parseAmountToMinor

data class WalletFormUiState(
    val isEdit: Boolean = false,
    val hasEntries: Boolean = false,
    val name: String = "",
    val nameTouched: Boolean = false,
    val currency: CurrencyCode = CurrencyCode.PLN,
    val goalText: String = "",
    val initialValueText: String = ""
) {
    val nameError: Boolean
        get() = nameTouched && name.isBlank()

    val goalMinor: Long?
        get() = if (goalText.isBlank()) null else parseAmountToMinor(goalText)

    val goalError: Boolean
        get() {
            if (goalText.isBlank()) return false
            val goal = parseAmountToMinor(goalText) ?: return true
            return goal == 0L
        }

    val initialValueMinor: Long?
        get() = if (initialValueText.isBlank()) 0L else parseAmountToMinor(initialValueText)

    val initialValueError: Boolean
        get() = initialValueMinor == null

    val currencyLocked: Boolean
        get() = isEdit && hasEntries

    val canSave: Boolean
        get() = name.isNotBlank() && !goalError && (isEdit || !initialValueError)
}
