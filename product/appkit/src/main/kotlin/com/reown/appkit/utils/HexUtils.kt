package com.reown.appkit.utils

import java.math.BigDecimal

internal fun String.hexToBigDecimal(): BigDecimal {
    val trimmed = trim()
    val cleanHex = when {
        trimmed.startsWith("0x", ignoreCase = true) -> trimmed.substring(2)
        else -> trimmed
    }
    if (cleanHex.isEmpty()) return BigDecimal.ZERO
    if (cleanHex.startsWith('-') || cleanHex.startsWith('+')) {
        throw NumberFormatException("Invalid unsigned hex value: $this")
    }
    return BigDecimal(cleanHex.toBigInteger(16))
}
