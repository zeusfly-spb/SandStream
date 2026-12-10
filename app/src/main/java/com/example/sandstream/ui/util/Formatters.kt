package com.example.sandstream.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val amountFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.forLanguageTag("ru-RU")))

/** 150.0 -> "150", 2.5 -> "2,5", 1500.0 -> "1 500" (no trailing ".0"). */
fun formatAmount(value: Double): String = amountFormat.format(value)