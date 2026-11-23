package com.kacper.portfele.ui.walletlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.domain.model.CurrencyCode
import com.kacper.portfele.ui.common.AppIcons
import com.kacper.portfele.ui.common.formatMoney
import com.kacper.portfele.ui.common.formatPercent
import com.kacper.portfele.ui.common.maskedMoney
import com.kacper.portfele.ui.theme.PortfeleTheme
import com.kacper.portfele.ui.theme.amount
import java.math.BigDecimal
import kotlin.math.roundToInt

data class WalletSummaryUi(
    val id: String,
    val name: String,
    val currency: CurrencyCode,
    val valueMinor: Long,
    val valuePlnMinor: Long,
    val profitMinor: Long,
    val profitPercent: BigDecimal?,
    val goalMinor: Long?
)

data class WalletListUiState(
    val isLoading: Boolean = false,
    val wallets: List<WalletSummaryUi> = emptyList(),
    val totalPlnMinor: Long = 0,
    val totalProfitPlnMinor: Long = 0,
    val totalProfitPercent: BigDecimal? = BigDecimal.ZERO,
    val ratesDate: String = "",
    val isOffline: Boolean = false,
    val missingRatesFor: List<CurrencyCode> = emptyList()
)

object WalletListSampleData {
    val state = WalletListUiState(
        wallets = listOf(
            WalletSummaryUi(
                id = "emerytura",
                name = "Emerytura",
                currency = CurrencyCode.PLN,
                valueMinor = 1_245_697,
                valuePlnMinor = 1_245_697,
                profitMinor = 85_697,
                profitPercent = BigDecimal("7.39"),
                goalMinor = 5_000_000
            ),
            WalletSummaryUi(
                id = "wakacje",
                name = "Wakacje 2027",
                currency = CurrencyCode.EUR,
                valueMinor = 124_000,
                valuePlnMinor = 526_752,
                profitMinor = 0,
                profitPercent = BigDecimal.ZERO,
                goalMinor = 200_000
            ),
            WalletSummaryUi(
                id = "akcje-usa",
                name = "Akcje USA",
                currency = CurrencyCode.USD,
                valueMinor = 351_240,
                valuePlnMinor = 1_365_332,
                profitMinor = -18_760,
                profitPercent = BigDecimal("-5.07"),
                goalMinor = null
            )
        ),
        totalPlnMinor = 3_137_781,
        totalProfitPlnMinor = 12_721,
        totalProfitPercent = BigDecimal("0.41"),
        ratesDate = "28.10.2026"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletListScreen(
    state: WalletListUiState,
    privacyMode: Boolean,
    onTogglePrivacy: () -> Unit,
    onWalletClick: (String) -> Unit,
    onAddWallet: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Portfele") },
                actions = {
                    IconButton(onClick = onTogglePrivacy) {
                        Icon(
                            imageVector = if (privacyMode) AppIcons.EyeOff else AppIcons.Eye,
                            contentDescription = "Przełącz tryb prywatności"
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = AppIcons.Settings,
                            contentDescription = "Ustawienia"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (!state.isLoading && state.wallets.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onAddWallet,
                    icon = { Icon(imageVector = AppIcons.Plus, contentDescription = null) },
                    text = { Text("Portfel") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading -> LoadingContent(Modifier.padding(innerPadding))
            state.wallets.isEmpty() -> EmptyContent(onAddWallet, Modifier.padding(innerPadding))
            else -> WalletListContent(state, privacyMode, onWalletClick, innerPadding)
        }
    }
}

@Composable
private fun WalletListContent(
    state: WalletListUiState,
    privacyMode: Boolean,
    onWalletClick: (String) -> Unit,
    innerPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.isOffline) {
            item { OfflineBanner(state.ratesDate) }
        }
        item { TotalCard(state, privacyMode) }
        if (state.wallets.any { it.valuePlnMinor > 0 }) {
            item { PortfolioCompositionCard(state.wallets, privacyMode) }
        }
        item {
            Text(
                text = "Twoje portfele",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(state.wallets, key = { it.id }) { wallet ->
            WalletCard(
                wallet = wallet,
                privacyMode = privacyMode,
                onClick = { onWalletClick(wallet.id) }
            )
        }
    }
}

@Composable
private fun TotalCard(state: WalletListUiState, privacyMode: Boolean) {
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "Łączna wartość", style = MaterialTheme.typography.titleSmall)
            Text(
                text = if (privacyMode) maskedMoney(CurrencyCode.PLN) else formatMoney(state.totalPlnMinor, CurrencyCode.PLN),
                style = MaterialTheme.typography.displaySmall.amount()
            )
            ProfitText(
                profitMinor = state.totalProfitPlnMinor,
                percent = state.totalProfitPercent,
                currency = CurrencyCode.PLN,
                privacyMode = privacyMode
            )
            Text(
                text = totalCaption(state),
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColor.current.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun WalletCard(
    wallet: WalletSummaryUi,
    privacyMode: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = wallet.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                CurrencyChip(wallet.currency)
            }
            Text(
                text = if (privacyMode) maskedMoney(wallet.currency) else formatMoney(wallet.valueMinor, wallet.currency),
                style = MaterialTheme.typography.titleLarge.amount()
            )
            ProfitText(
                profitMinor = wallet.profitMinor,
                percent = wallet.profitPercent,
                currency = wallet.currency,
                privacyMode = privacyMode
            )
            val goal = wallet.goalMinor
            if (goal != null && goal > 0) {
                val fraction = (wallet.valueMinor.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                val percentInt = (fraction * 100).roundToInt()
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = if (privacyMode) "•••% celu" else "$percentInt% z ${formatMoney(goal, wallet.currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProfitText(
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
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null && !privacyMode) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = if (privacyMode) {
                "••• (•••%)"
            } else {
                "${formatMoney(profitMinor, currency, showPlus = true)} (${percent?.let { formatPercent(it) } ?: "—"})"
            },
            style = MaterialTheme.typography.titleSmall.amount(),
            color = color
        )
    }
}

@Composable
private fun CurrencyChip(currency: CurrencyCode) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Text(
            text = currency.name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun OfflineBanner(ratesDate: String) {
    val finance = PortfeleTheme.financeColors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = finance.warningContainer,
        contentColor = finance.onWarningContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = AppIcons.WifiOff,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (ratesDate.isBlank()) "Tryb offline · brak zapisanych kursów" else "Tryb offline · kursy z $ratesDate",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun EmptyContent(onAddWallet: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.Wallet,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Nie masz jeszcze portfeli",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Utwórz portfel, np. „Emerytura” albo „Wakacje”, i dodaj pierwszą wpłatę.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAddWallet) {
            Text("Dodaj pierwszy portfel")
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

private fun totalCaption(state: WalletListUiState): String {
    val count = "${state.wallets.size} ${walletsWord(state.wallets.size)}"
    return when {
        state.missingRatesFor.isNotEmpty() ->
            "Suma niepełna – brak kursów: ${state.missingRatesFor.joinToString(", ") { it.name }}"
        state.ratesDate.isBlank() -> count
        else -> "Kursy NBP z ${state.ratesDate} · $count"
    }
}

private fun walletsWord(count: Int): String = when {
    count == 1 -> "portfel"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "portfele"
    else -> "portfeli"
}

@Preview(name = "Jasny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletListLightPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletListScreen(WalletListSampleData.state, false, {}, {}, {}, {})
    }
}

@Preview(name = "Ciemny", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletListDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        WalletListScreen(WalletListSampleData.state, false, {}, {}, {}, {})
    }
}

@Preview(name = "Prywatność + offline", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletListPrivacyPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletListScreen(WalletListSampleData.state.copy(isOffline = true), true, {}, {}, {}, {})
    }
}

@Preview(name = "Pusta lista", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WalletListEmptyPreview() {
    PortfeleTheme(darkTheme = false) {
        WalletListScreen(WalletListUiState(), false, {}, {}, {}, {})
    }
}