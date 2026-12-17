package com.kacper.portfele.ui.walletlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kacper.portfele.domain.logic.compositionPercents
import com.kacper.portfele.ui.common.formatPercent
import com.kacper.portfele.ui.theme.PortfeleTheme
import com.kacper.portfele.ui.theme.amount
import java.math.BigDecimal

private data class ChartSlice(
    val label: String,
    val percent: BigDecimal,
    val color: Color
)

/** Karta z wykresem kołowym pokazującym, jaką część wszystkich oszczędności stanowi każdy portfel. */
@Composable
fun PortfolioCompositionCard(
    wallets: List<WalletSummaryUi>,
    privacyMode: Boolean,
    modifier: Modifier = Modifier
) {
    val positive = wallets.filter { it.valuePlnMinor > 0 }
    if (positive.isEmpty()) return
    val percents = compositionPercents(positive.map { it.valuePlnMinor })
    val palette = chartPalette()
    val slices = positive.mapIndexed { index, wallet ->
        ChartSlice(
            label = wallet.name,
            percent = percents[index],
            color = palette[index % palette.size]
        )
    }
    val description = if (privacyMode) {
        "Wykres składu portfeli"
    } else {
        "Skład portfeli: " + slices.joinToString(", ") { "${it.label} ${formatPercent(it.percent, showPlus = false)}" }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Skład portfeli", style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                DonutChart(
                    slices = slices,
                    modifier = Modifier
                        .size(128.dp)
                        .semantics { contentDescription = description }
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    slices.forEach { slice ->
                        LegendRow(slice = slice, privacyMode = privacyMode)
                    }
                }
            }
            Text(
                text = "Udział w łącznej wartości przeliczonej na PLN",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DonutChart(slices: List<ChartSlice>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.22f
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        val gap = if (slices.size > 1) 2f else 0f
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = slice.percent.toFloat() * 3.6f
            drawArc(
                color = slice.color,
                startAngle = startAngle + gap / 2f,
                sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun LegendRow(slice: ChartSlice, privacyMode: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(slice.color, CircleShape)
        )
        Text(
            text = slice.label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (privacyMode) "•••%" else formatPercent(slice.percent, showPlus = false),
            style = MaterialTheme.typography.bodyMedium.amount()
        )
    }
}

@Composable
private fun chartPalette(): List<Color> {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return if (isDark) {
        listOf(
            Color(0xFFADC6FF),
            Color(0xFFFFB77C),
            Color(0xFF7FD6CB),
            Color(0xFFCDB4F0),
            Color(0xFFF4A6C5),
            Color(0xFFC4C6D0)
        )
    } else {
        listOf(
            Color(0xFF2B5BA8),
            Color(0xFFD9772B),
            Color(0xFF2A8F83),
            Color(0xFF8155B8),
            Color(0xFFB93F74),
            Color(0xFF74777F)
        )
    }
}

@Preview(name = "Wykres – jasny", showBackground = true, widthDp = 390)
@Composable
private fun PortfolioCompositionLightPreview() {
    PortfeleTheme(darkTheme = false) {
        PortfolioCompositionCard(WalletListSampleData.state.wallets, privacyMode = false, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Wykres – ciemny", showBackground = true, widthDp = 390)
@Composable
private fun PortfolioCompositionDarkPreview() {
    PortfeleTheme(darkTheme = true) {
        PortfolioCompositionCard(WalletListSampleData.state.wallets, privacyMode = false, modifier = Modifier.padding(16.dp))
    }
}
