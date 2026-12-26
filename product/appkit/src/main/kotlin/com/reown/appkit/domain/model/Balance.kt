package com.reown.appkit.domain.model

import com.reown.appkit.client.Modal
import com.reown.appkit.utils.hexToBigDecimal
import java.math.BigDecimal

internal data class Balance(
    private val token: Modal.Model.Token,
    private val hexValue: String
) {
    private val weiFactor = BigDecimal.TEN.pow(token.decimal)

    private val value = hexValue.hexToBigDecimal().toWei(weiFactor)
    private val symbol = token.symbol

    val valueWithSymbol: String
        get() = "$value $symbol"
}

private fun BigDecimal.toWei(weiFactor: BigDecimal) = this.divide(weiFactor)
