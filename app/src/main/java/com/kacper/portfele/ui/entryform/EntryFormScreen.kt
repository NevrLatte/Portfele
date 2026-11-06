package com.kacper.portfele.ui.entryform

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.common.formatMoney
import com.kacper.portfele.ui.common.formatRate
import com.kacper.portfele.ui.common.parseAmountToMinor
import com.kacper.portfele.ui.common.parseRate
import com.kacper.portfele.ui.theme.PortfeleTheme
import com.kacper.portfele.ui.theme.amount
import com.kacper.portfele.ui.walletdetails.WalletDetailsSampleData
import com.kacper.portfele.ui.walletlist.WalletListSampleData
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.format.TextStyle as JavaTextStyle

enum class RateStatus { NOT_NEEDED, LOADING, LOADED, ERROR }

data class EntryFormUiState(
    val isEdit: Boolean = false,
    val walletName: String = "",
    val walletCurrency: CurrencyCode = CurrencyCode.PLN,
    val walletValueMinor: Long = 0,
    val type: EntryType = EntryType.DEPOSIT,
    val amountText: String = "",
    val currency: CurrencyCode = CurrencyCode.PLN,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val rateText: String = "",
    val rateStatus: RateStatus = RateStatus.NOT_NEEDED,
    val rateDate: LocalDate? = null,
    val note: String = "",
    val rateErrorMessage: String? = null
) {
    val needsRate: Boolean
        get() = type != EntryType.VALUATION && currency != walletCurrency

    val amountMinor: Long?
        get() = parseAmountToMinor(amountText)

    val rate: BigDecimal?
        get() = if (needsRate) parseRate(rateText) else BigDecimal.ONE

    val amountInWalletMinor: Long?
        get() {
            val amount = amountMinor ?: return null
            val currentRate = rate ?: return null
            return BigDecimal(amount).multiply(currentRate).setScale(0, RoundingMode.HALF_UP).toLong()
        }

    val amountError: Boolean
        get() = amountText.isNotBlank() &&
                (amountMinor == null || (type != EntryType.VALUATION && amountMinor == 0L))

    val rateError: Boolean
        get() = needsRate && rateText.isNotBlank() && parseRate(rateText) == null

    val exceedsWalletValue: Boolean
        get() = type == EntryType.WITHDRAWAL && (amountInWalletMinor ?: 0L) > walletValueMinor

    val canSave: Boolean
        get() {
            val amount = amountMinor ?: return false
            if (type != EntryType.VALUATION && amount == 0L) return false
            if (needsRate && (rateStatus == RateStatus.LOADING || parseRate(rateText) == null)) return false
            return true
        }
}

object EntryFormSampleData {
    private val ratesToPln = mapOf(
        CurrencyCode.PLN to BigDecimal.ONE,
        CurrencyCode.EUR to BigDecimal("4.2480"),
        CurrencyCode.USD to BigDecimal("3.8915"),
        CurrencyCode.GBP to BigDecimal("4.9120"),
        CurrencyCode.CHF to BigDecimal("4.5230")
    )

    fun crossRate(from: CurrencyCode, to: CurrencyCode): BigDecimal {
        val fromPln = ratesToPln.getValue(from)
        val toPln = ratesToPln.getValue(to)
        return fromPln.divide(toPln, 6, RoundingMode.HALF_UP)
    }

    fun rateDateFor(date: LocalDate): LocalDate {
        var result = date
        while (result.dayOfWeek == DayOfWeek.SATURDAY || result.dayOfWeek == DayOfWeek.SUNDAY) {
            result = result.minusDays(1)
        }
        return result
    }

    fun initialState(walletId: String, entryId: String?): EntryFormUiState {
        val wallet = WalletListSampleData.state.wallets.firstOrNull { it.id == walletId }
        val walletCurrency = wallet?.currency ?: CurrencyCode.PLN
        val base = EntryFormUiState(
            walletName = wallet?.name ?: "Emerytura",
            walletCurrency = walletCurrency,
            walletValueMinor = wallet?.valueMinor ?: 0,
            currency = walletCurrency
        )
        if (entryId == null) return base
        val entry = WalletDetailsSampleData.emerytura.months
            .flatMap { it.entries }
            .firstOrNull { it.id == entryId }
            ?: return base
        val dateTime = LocalDateTime.parse(entry.dateTime, DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm"))
        return base.copy(
            isEdit = true,
            type = entry.type,
            amountText = amountInputText(entry.amountInWalletMinor),
            date = dateTime.toLocalDate(),
            time = dateTime.toLocalTime(),
            note = entry.note
        )
    }

    private fun amountInputText(minor: Long): String =
        "${minor / 100},${(minor % 100).toString().padStart(2, '0')}"
}

@Composable
fun EntryFormDemoRoute(
    walletId: String,
    entryId: String?,
    onDone: () -> Unit
) {
    var state by remember(walletId, entryId) {
        mutableStateOf(EntryFormSampleData.initialState(walletId, entryId))
    }
    var rateAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.needsRate, state.currency, state.date, rateAttempt) {
        if (!state.needsRate) {
            state = state.copy(rateStatus = RateStatus.NOT_NEEDED, rateText = "", rateDate = null)
            return@LaunchedEffect
        }
        state = state.copy(rateStatus = RateStatus.LOADING)
        delay(700)
        if (state.currency == CurrencyCode.CHF && rateAttempt == 0) {
            state = state.copy(rateStatus = RateStatus.ERROR, rateText = "", rateDate = null)
        } else {
            val rate = EntryFormSampleData.crossRate(state.currency, state.walletCurrency)
            state = state.copy(
                rateStatus = RateStatus.LOADED,
                rateText = formatRate(rate),
                rateDate = EntryFormSampleData.rateDateFor(state.date)
            )
        }
    }

    EntryFormScreen(
        state = state,
        onBack = onDone,
        onTypeChange = { type ->
            state = if (type == EntryType.VALUATION) {
                state.copy(type = type, currency = state.walletCurrency)
            } else {
                state.copy(type = type)
            }
        },
        onAmountChange = { state = state.copy(amountText = it) },
        onCurrencyChange = { state = state.copy(currency = it) },
        onDateChange = { state = state.copy(date = it) },
        onTimeChange = { state = state.copy(time = it) },
        onRateChange = { state = state.copy(rateText = it) },
        onRetryRate = { rateAttempt++ },
        onNoteChange = { state = state.copy(note = it) },
        onSave = onDone,
        onDelete = onDone
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryFormScreen(
    state: EntryFormUiState,
    onBack: () -> Unit,
    onTypeChange: (EntryType) -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (CurrencyCode) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onRateChange: (String) -> Unit,
    onRetryRate: () -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (state.isEdit) "Edytuj wpis" else "Nowy wpis")
                        Text(
                            text = "Portfel: ${state.walletName} · ${state.walletCurrency.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TypeSelector(selected = state.type, onSelect = onTypeChange)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.amountText,
                    onValueChange = onAmountChange,
                    label = { Text(if (state.type == EntryType.VALUATION) "Wartość portfela" else "Kwota") },
                    isError = state.amountError,
                    supportingText = if (state.amountError) {
                        { Text("Podaj kwotę, np. 100,00") }
                    } else {
                        null
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleLarge.amount(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                CurrencyField(
                    value = state.currency,
                    enabled = state.type != EntryType.VALUATION,
                    onSelect = onCurrencyChange,
                    modifier = Modifier.width(116.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerField(
                    label = "Data",
                    value = state.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                    icon = AppIcons.Calendar,
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                PickerField(
                    label = "Godzina",
                    value = state.time.format(DateTimeFormatter.ofPattern("HH:mm")),
                    icon = AppIcons.Clock,
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }

            if (state.needsRate) {
                RateSection(state = state, onRateChange = onRateChange, onRetry = onRetryRate)
            }

            if (state.exceedsWalletValue) {
                Text(
                    text = "Uwaga: wypłata jest większa niż wartość portfela (${formatMoney(state.walletValueMinor, state.walletCurrency)}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = PortfeleTheme.financeColors.loss
                )
            }

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                label = { Text("Notatka (opcjonalnie)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Zapisz")
            }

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
                    Text("Usuń wpis")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        EntryDatePickerDialog(
            initial = state.date,
            onConfirm = onDateChange,
            onDismiss = { showDatePicker = false }
        )
    }
    if (showTimePicker) {
        EntryTimePickerDialog(
            initial = state.time,
            onConfirm = onTimeChange,
            onDismiss = { showTimePicker = false }
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Usunąć wpis?") },
            text = { Text("Tej operacji nie można cofnąć.") },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TypeSelector(selected: EntryType, onSelect: (EntryType) -> Unit) {
    val options = listOf(
        EntryType.DEPOSIT to "Wpłata",
        EntryType.WITHDRAWAL to "Wypłata",
        EntryType.VALUATION to "Wycena"
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (type, label) ->
            SegmentedButton(
                selected = selected == type,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
            ) {
                Text(label)
            }
        }
    }
}

@Composable
private fun CurrencyField(
    value: CurrencyCode,
    enabled: Boolean,
    onSelect: (CurrencyCode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value.name,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Waluta") },
            singleLine = true,
            trailingIcon = {
                Icon(
                    imageVector = if (enabled) AppIcons.ArrowDown else AppIcons.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CurrencyCode.entries.forEach { currency ->
                DropdownMenuItem(
                    text = { Text("${currency.name} (${currency.symbol})") },
                    onClick = {
                        onSelect(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PickerField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            singleLine = true,
            trailingIcon = {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = onClick)
        )
    }
}

@Composable
private fun RateSection(
    state: EntryFormUiState,
    onRateChange: (String) -> Unit,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (state.rateStatus) {
                RateStatus.LOADING -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text("Pobieram kurs NBP…", style = MaterialTheme.typography.labelMedium)
                }
                RateStatus.ERROR -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Alert,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.rateErrorMessage?.let { "$it Możesz też wpisać kurs ręcznie." }
                            ?: "Nie udało się pobrać kursu (brak internetu). Wpisz kurs ręcznie lub spróbuj ponownie.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRetry) {
                        Text("Ponów")
                    }
                }
                RateStatus.LOADED -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Bank,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = rateCaption(state.rateDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RateStatus.NOT_NEEDED -> Unit
            }
            OutlinedTextField(
                value = state.rateText,
                onValueChange = onRateChange,
                label = { Text("Kurs ${state.currency.name} → ${state.walletCurrency.name}") },
                enabled = state.rateStatus != RateStatus.LOADING,
                isError = state.rateError,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.amount(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            val converted = state.amountInWalletMinor
            Text(
                text = "= ${if (converted != null) formatMoney(converted, state.walletCurrency) else "—"} w walucie portfela",
                style = MaterialTheme.typography.bodyMedium.amount()
            )
        }
    }
}

private fun rateCaption(rateDate: LocalDate?): String {
    if (rateDate == null) return "Kurs NBP"
    val polish = Locale.forLanguageTag("pl")
    val day = rateDate.dayOfWeek.getDisplayName(JavaTextStyle.FULL, polish)
    return "Kurs NBP z ${rateDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))} ($day)"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryDatePickerDialog(
    initial: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryTimePickerDialog(
    initial: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(LocalTime.of(timeState.hour, timeState.minute))
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        },
        text = { TimePicker(state = timeState) }
    )
}

private val previewForeignDeposit = EntryFormUiState(
    walletName = "Emerytura",
    walletCurrency = CurrencyCode.PLN,
    walletValueMinor = 1_245_697,
    type = EntryType.DEPOSIT,
    amountText = "100,00",
    currency = CurrencyCode.EUR,
    date = LocalDate.of(2026, 10, 29),
    time = LocalTime.of(7, 15),
    rateText = "4,2480",
    rateStatus = RateStatus.LOADED,
    rateDate = LocalDate.of(2026, 10, 29),
    note = "Premia"
)

@Preview(name = "Wpłata w EUR", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EntryFormForeignPreview() {
    PortfeleTheme(darkTheme = false) {
        EntryFormScreen(previewForeignDeposit, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Ciemny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EntryFormDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        EntryFormScreen(previewForeignDeposit, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Błąd kursu", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EntryFormRateErrorPreview() {
    PortfeleTheme(darkTheme = false) {
        EntryFormScreen(
            previewForeignDeposit.copy(rateStatus = RateStatus.ERROR, rateText = "", rateDate = null),
            {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}
        )
    }
}

@Preview(name = "Edycja wyceny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EntryFormValuationPreview() {
    PortfeleTheme(darkTheme = false) {
        EntryFormScreen(
            previewForeignDeposit.copy(
                isEdit = true,
                type = EntryType.VALUATION,
                currency = CurrencyCode.PLN,
                amountText = "12 456,97",
                rateStatus = RateStatus.NOT_NEEDED,
                note = "Stan rachunku maklerskiego"
            ),
            {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}
        )
    }
}