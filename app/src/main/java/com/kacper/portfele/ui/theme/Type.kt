package com.kacper.portfele.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

val Typography = Typography()

fun TextStyle.amount(): TextStyle = copy(fontFeatureSettings = "tnum")