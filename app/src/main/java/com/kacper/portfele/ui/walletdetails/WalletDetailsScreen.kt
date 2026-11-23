package com.kacper.portfele.ui.walletdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.domain.model.EntryType
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.common.formatMoney
import com.kacper.portfele.ui.common.formatPercent
import com.kacper.portfele.ui.common.maskedMoney
import com.kacper.portfele.ui.theme.PortfeleTheme
import com.kacper.portfele.ui.theme.amount
import com.kacper.portfele.ui.walletlist.WalletListSampleData
import java.math.BigDecimal
import kotlin.math.roundToInt

data class EntryRowUi(
    val id: String,
    val type: EntryType,
    val dateTime: String,
    val note: String,
    val amountInWalletMinor: Long,
    val foreignText: String?
)

data class EntryMonthUi(
    val label: String,
    val entries: List<EntryRowUi>
)

data class WalletDetailsUiState(
    val isLoading: Boolean = false,
    val walletId: String = "",
    val name: String = "",
    val currency: CurrencyCode = CurrencyCode.PLN,
    val valueMinor: Long = 0,
    val netDepositedMinor: Long = 0,
    val profitMinor: Long = 0,
    val profitPercent: BigDecimal? = BigDecimal.ZERO,
    val goalMinor: Long? = null,
    val lastValuationDate: String? = null,
    val months: List<EntryMonthUi> = emptyList()
)

object WalletDetailsSampleData {
    val emerytura = WalletDetailsUiState(
        walletId = "emerytura",
        name = "Emerytura",
        currency = CurrencyCode.PLN,
        valueMinor = 1_245_697,
        netDepositedMinor = 1_160_000,
        profitMinor = 85_697,
        profitPercent = BigDecimal("7.39"),
        goalMinor = 5_000_000,
        lastValuationDate = "15.10.2026",
        months = listOf(
            EntryMonthUi(
                label = "Październik 2026",
                entries = listOf(
                    EntryRowUi("e1", EntryType.DEPOSIT, "27.10.2026, 18:20", "Pensja", 50_000, null),
                    EntryRowUi("e2", EntryType.VALUATION, "15.10.2026, 15:00", "Stan rachunku maklerskiego", 1_195_697, null),
                    EntryRowUi("e3", EntryType.DEPOSIT, "15.10.2026, 10:00", "Premia", 42_512, "100,00 EUR × 4,2512")
                )
            ),
            EntryMonthUi(
                label = "Wrzesień 2026",
                entries = listOf(
                    EntryRowUi("e4", EntryType.WITHDRAWAL, "30.09.2026, 12:40", "Naprawa auta", 30_000, null),
                    EntryRowUi("e5", EntryType.DEPOSIT, "05.09.2026, 09:00", "", 100_000, null)
                )
            )
        )
    )

    fun forWallet(walletId: String): WalletDetailsUiState {
        if (walletId == emerytura.walletId) return emerytura
        val summary = WalletListSampleData.state.wallets.firstOrNull { it.id == walletId }
            ?: return emerytura.copy(walletId = walletId)
        return WalletDetailsUiState(
            walletId = summary.id,
            name = summary.name,
            currency = summary.currency,
            valueMinor = summary.valueMinor,
            netDepositedMinor = summary.valueMinor - summary.profitMinor,
            profitMinor = summary.profitMinor,
            profitPercent = summary.profitPercent,
            goalMinor = summary.goalMinor,
            lastValuationDate = null,
            months = emptyList()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletDetailsScreen(
    state: WalletDetailsUiState,
    privacyMode: Boolean,
    onBack: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onEditWallet: () -> Unit,
    onAddEntry: () -> Unit,
    onEntryClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = AppIcons.ArrowBack, contentDescription = "Wstecz")
                    }
                },
                actions = {
                    IconButton(onClick = onTogglePrivacy) {
                        Icon(
                            imageVector = if (privacyMode) AppIcons.EyeOff else AppIcons.Eye,
                            contentDescription = "Przełącz tryb prywatności"
                        )
                    }
                    IconButton(onClick = onEditWallet) {
                        Icon(imageVector = AppIcons.Pencil, contentDescription = "Edytuj portfel")
                    }
                }
            )
        },
        floatingActionButton = {
            if (!state.isLoading) {
                ExtendedFloatingActionButton(
                    onClick = onAddEntry,
                    icon = { Icon(imageVector = AppIcons.Plus, contentDescription = null) },
                    text = { Text("Wpis") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            DetailsContent(state, privacyMode, onAddEntry, onEntryClick, innerPadding)
        }
    }
}

@Composable
private fun DetailsContent(
    state: WalletDetailsUiState,
    privacyMode: Boolean,
    onAddEntry: () -> Unit,
    onEntryClick: (String) -> Unit,
    innerPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp)
    ) {
        item { SummaryCard(state, privacyMode) }
        item {
            Text(
                text = "Historia",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
            )
        }
        if (state.months.isEmpty()) {
            item { EmptyHistory(onAddEntry) }
        }
        state.months.forEach { month ->
            item(key = "month-${month.label}") {
                Text(
                    text = month.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }
            items(month.entries, key = { it.id }) { entry ->
                EntryRow(
                    entry = entry,
                    currency = state.currency,
                    privacyMode = privacyMode,
                    onClick = { onEntryClick(entry.id) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun SummaryCard(state: WalletDetailsUiState, privacyMode: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = "Wartość portfela", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = money(state.valueMinor, state.currency, privacyMode),
                    style = MaterialTheme.typography.displaySmall.amount()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SmallLabel("Wpłacone netto")
                    Text(
                        text = money(state.netDepositedMinor, state.currency, privacyMode),
                        style = MaterialTheme.typography.titleMedium.amount()
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SmallLabel("Zysk / strata")
                    ProfitBlock(state.profitMinor, state.profitPercent, state.currency, privacyMode)
                }
            }
            GoalSection(state, privacyMode)
        }
    }
}

@Composable
private fun SmallLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalContentColor.current.copy(alpha = 0.8f)
    )
}

@Composable
private fun ProfitBlock(
    profitMinor: Long,
    percent: BigDecimal?,
    currency: CurrencyCode,
    privacyMode: Boolean
) {
    val finance = PortfeleTheme.financeColors
    val color = when {
        profitMinor > 0 -> finance.gain
        profitMinor < 0 -> finance.loss
        else -> LocalContentColor.current
    }
    val icon = when {
        profitMinor > 0 -> AppIcons.TrendUp
        profitMinor < 0 -> AppIcons.TrendDown
        else -> null
    }
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null && !privacyMode) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (privacyMode) maskedMoney(currency) else formatMoney(profitMinor, currency, showPlus = true),
                style = MaterialTheme.typography.titleMedium.amount(),
                color = color
            )
        }
        Text(
            text = if (privacyMode) "•••%" else percent?.let { formatPercent(it) } ?: "—",
            style = MaterialTheme.typography.bodySmall.amount(),
            color = color
        )
    }
}

@Composable
private fun GoalSection(state: WalletDetailsUiState, privacyMode: Boolean) {
    val goal = state.goalMinor
    val hasGoal = goal != null && goal > 0
    if (!hasGoal && state.lastValuationDate == null) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (goal != null && goal > 0) {
            val fraction = (state.valueMinor.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            if (goal != null && goal > 0) {
                val percentInt = ((state.valueMinor.toFloat() / goal.toFloat()) * 100).roundToInt()
                Text(
                    text = if (privacyMode) "•••% celu" else "$percentInt% z ${formatMoney(goal, state.currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current.copy(alpha = 0.8f),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (state.lastValuationDate != null) {
                Text(
                    text = "Wycena: ${state.lastValuationDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun EntryRow(
    entry: EntryRowUi,
    currency: CurrencyCode,
    privacyMode: Boolean,
    onClick: () -> Unit
) {
    val finance = PortfeleTheme.financeColors
    val colors = MaterialTheme.colorScheme
    val title: String
    val icon: ImageVector
    val iconBackground: Color
    val iconTint: Color
    val amountColor: Color
    val signedAmount: Long
    val showPlus: Boolean
    when (entry.type) {
        EntryType.DEPOSIT -> {
            title = "Wpłata"
            icon = AppIcons.ArrowDown
            iconBackground = finance.gainContainer
            iconTint = finance.onGainContainer
            amountColor = finance.gain
            signedAmount = entry.amountInWalletMinor
            showPlus = true
        }
        EntryType.WITHDRAWAL -> {
            title = "Wypłata"
            icon = AppIcons.ArrowUp
            iconBackground = finance.lossContainer
            iconTint = finance.onLossContainer
            amountColor = finance.loss
            signedAmount = -entry.amountInWalletMinor
            showPlus = false
        }
        EntryType.VALUATION -> {
            title = "Wycena"
            icon = AppIcons.Chart
            iconBackground = colors.primaryContainer
            iconTint = colors.onPrimaryContainer
            amountColor = colors.onSurface
            signedAmount = entry.amountInWalletMinor
            showPlus = false
        }
    }
    val meta = if (entry.note.isBlank()) entry.dateTime else "${entry.dateTime} · ${entry.note}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (privacyMode) maskedMoney(currency) else formatMoney(signedAmount, currency, showPlus = showPlus),
                style = MaterialTheme.typography.titleMedium.amount(),
                color = amountColor
            )
            if (entry.foreignText != null && !privacyMode) {
                Text(
                    text = entry.foreignText,
                    style = MaterialTheme.typography.bodySmall.amount(),
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyHistory(onAddEntry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Brak wpisów. Dodaj pierwszą wpłatę.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Button(onClick = onAddEntry) {
            Text("Dodaj wpis")
        }
    }
}

private fun money(minor: Long, currency: CurrencyCode, privacyMode: Boolean): String =
    if (privacyMode) maskedMoney(currency) else formatMoney(minor, currency)

@Preview(name = "Jasny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletDetailsLightPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletDetailsScreen(WalletDetailsSampleData.emerytura, false, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Ciemny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletDetailsDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        WalletDetailsScreen(WalletDetailsSampleData.emerytura, false, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Prywatność", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletDetailsPrivacyPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletDetailsScreen(WalletDetailsSampleData.emerytura, true, {}, {}, {}, {}, {})
    }
}

@Preview(name = "Bez wpisów", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletDetailsEmptyPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletDetailsScreen(WalletDetailsSampleData.forWallet("akcje-usa"), false, {}, {}, {}, {}, {})
    }
}