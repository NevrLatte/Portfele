package com.kacper.portfele.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private fun strokeIcon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    paths.forEach { path ->
        builder.addPath(
            pathData = addPathNodes(path),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    return builder.build()
}

object AppIcons {
    val Eye = strokeIcon(
        "Eye",
        "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z",
        "M15 12a3 3 0 1 1-6 0a3 3 0 1 1 6 0z"
    )
    val EyeOff = strokeIcon(
        "EyeOff",
        "M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-10-8-10-8a18.45 18.45 0 0 1 5.06-5.94",
        "M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 10 8 10 8a18.5 18.5 0 0 1-2.16 3.19",
        "M1 1l22 22"
    )
    val Settings = strokeIcon(
        "Settings",
        "M15 12a3 3 0 1 1-6 0a3 3 0 1 1 6 0z",
        "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"
    )
    val Plus = strokeIcon("Plus", "M12 5v14", "M5 12h14")
    val TrendUp = strokeIcon("TrendUp", "M7 17L17 7", "M8 7h9v9")
    val TrendDown = strokeIcon("TrendDown", "M7 7l10 10", "M17 8v9H8")
    val Wallet = strokeIcon(
        "Wallet",
        "M4 6h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z",
        "M16 13h2",
        "M6 6V5a2 2 0 0 1 2-2h10"
    )
    val WifiOff = strokeIcon(
        "WifiOff",
        "M1 1l22 22",
        "M16.72 11.06A10.94 10.94 0 0 1 19 12.55",
        "M5 12.55a10.94 10.94 0 0 1 5.17-2.39",
        "M10.71 5.05A16 16 0 0 1 22.58 9",
        "M1.42 9a15.91 15.91 0 0 1 4.7-2.88",
        "M8.53 16.11a6 6 0 0 1 6.95 0",
        "M12 20h.01"
    )
    val ArrowBack = strokeIcon("ArrowBack", "M19 12H5", "M12 19l-7-7 7-7")
    val Pencil = strokeIcon("Pencil", "M12 20h9", "M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4z")
    val ArrowDown = strokeIcon("ArrowDown", "M12 5v14", "M19 12l-7 7-7-7")
    val ArrowUp = strokeIcon("ArrowUp", "M12 19V5", "M5 12l7-7 7 7")
    val Chart = strokeIcon("Chart", "M3 17l6-6 4 4 8-8", "M15 7h6v6")
    val Calendar = strokeIcon(
        "Calendar",
        "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
        "M16 2v4",
        "M8 2v4",
        "M3 10h18"
    )
    val Clock = strokeIcon("Clock", "M21 12a9 9 0 1 1-18 0a9 9 0 1 1 18 0z", "M12 7v5l3 2")
    val Bank = strokeIcon("Bank", "M3 21h18", "M5 21V10", "M19 21V10", "M9 21V10", "M15 21V10", "M12 3l9 5H3z")
    val Refresh = strokeIcon("Refresh", "M21 12a9 9 0 1 1-3-6.7", "M21 3v6h-6")
    val Trash = strokeIcon("Trash", "M3 6h18", "M8 6V4h8v2", "M19 6l-1 14H6L5 6")
    val Lock = strokeIcon(
        "Lock",
        "M7 11h10a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z",
        "M8 11V7a4 4 0 0 1 8 0v4"
    )
    val Check = strokeIcon("Check", "M20 6L9 17l-5-5")
    val Alert = strokeIcon("Alert", "M22 12a10 10 0 1 1-20 0a10 10 0 1 1 20 0z", "M12 8v4", "M12 16h.01")
}