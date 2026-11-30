package com.kacper.portfele.ui.walletform

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.common.parseAmountToMinor
import com.kacper.portfele.ui.theme.PortfeleTheme
import com.kacper.portfele.ui.theme.amount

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletFormScreen(
    state: WalletFormUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onCurrencyChange: (CurrencyCode) -> Unit,
    onGoalChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onInitialValueChange: (String) -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Edytuj portfel" else "Nowy portfel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = AppIcons.ArrowBack, contentDescription = "Wstecz")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text("Nazwa") },
                placeholder = { Text("np. Emerytura") },
                isError = state.nameError,
                supportingText = if (state.nameError) {
                    { Text("Podaj nazwę portfela") }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            WalletCurrencyField(
                value = state.currency,
                locked = state.currencyLocked,
                onSelect = onCurrencyChange
            )

            OutlinedTextField(
                value = state.goalText,
                onValueChange = onGoalChange,
                label = { Text("Cel (opcjonalnie)") },
                suffix = { Text(state.currency.symbol) },
                isError = state.goalError,
                supportingText = {
                    Text(
                        if (state.goalError) {
                            "Nieprawidłowa kwota, np. 2 000,00"
                        } else {
                            "Kwota, do której zmierzasz. Pokażemy postęp w procentach."
                        }
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.amount(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            if (!state.isEdit) {
                OutlinedTextField(
                    value = state.initialValueText,
                    onValueChange = onInitialValueChange,
                    label = { Text("Stan portfela") },
                    placeholder = { Text("0,00") },
                    suffix = { Text(state.currency.symbol) },
                    isError = state.initialValueError,
                    supportingText = if (state.initialValueError) {
                        { Text("Nieprawidłowa kwota, np. 47 000,00") }
                    } else {
                        null
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.amount(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.weight(1f))

            if (state.isEdit) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Trash,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Usuń portfel")
                }
            }

            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Zapisz")
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Usunąć portfel?") },
            text = { Text("Usunie też wszystkie wpisy w tym portfelu. Tej operacji nie można cofnąć.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }
}

@Composable
private fun WalletCurrencyField(
    value: CurrencyCode,
    locked: Boolean,
    onSelect: (CurrencyCode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = currencyLabel(value),
            onValueChange = {},
            readOnly = true,
            enabled = !locked,
            label = { Text("Waluta portfela") },
            singleLine = true,
            trailingIcon = {
                Icon(
                    imageVector = if (locked) AppIcons.Lock else AppIcons.ArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            supportingText = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (locked) {
                            "Nie można zmienić waluty portfela z wpisami"
                        } else {
                            "Waluty nie zmienisz po dodaniu pierwszego wpisu."
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (!locked) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CurrencyCode.entries.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currencyLabel(currency)) },
                    onClick = {
                        onSelect(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun currencyLabel(currency: CurrencyCode): String = when (currency) {
    CurrencyCode.PLN -> "PLN – złoty"
    CurrencyCode.EUR -> "EUR – euro"
    CurrencyCode.USD -> "USD – dolar amerykański"
    CurrencyCode.GBP -> "GBP – funt brytyjski"
    CurrencyCode.CHF -> "CHF – frank szwajcarski"
}

@Preview(name = "Nowy portfel", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletFormNewPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletFormScreen(
            WalletFormUiState(name = "Wakacje 2027", currency = CurrencyCode.EUR, goalText = "2 000,00"),
            {}, {}, {}, {}, {}, {}
        )
    }
}

@Preview(name = "Edycja – waluta zablokowana", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletFormEditPreview() {
    PortfeleTheme(darkTheme = true) {
        WalletFormScreen(
            WalletFormUiState(
                isEdit = true,
                hasEntries = true,
                name = "Emerytura",
                currency = CurrencyCode.PLN,
                goalText = "50 000,00"
            ),
            {}, {}, {}, {}, {}, {}
        )
    }
}

@Preview(name = "Błędy", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletFormErrorPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletFormScreen(
            WalletFormUiState(name = "", nameTouched = true, goalText = "abc"),
            {}, {}, {}, {}, {}, {}
        )
    }
}