package com.reown.appkit.engine.coinbase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

internal class CoinbaseMapperTest {

    @Test
    fun `convertHexValueToWeiValue parses values exceeding Long MAX_VALUE without overflow`() {
        assertEquals(BigDecimal("9223372036854775808"), "0x8000000000000000".convertHexValueToWeiValue())
        assertEquals(BigDecimal("10000000000000000000"), "0x8ac7230489e80000".convertHexValueToWeiValue())
    }

    @Test
    fun `convertHexValueToWeiValue handles zero, uppercase prefix, and empty hex`() {
        assertEquals(BigDecimal.ZERO, "0x0".convertHexValueToWeiValue())
        assertEquals(BigDecimal.ZERO, "0x".convertHexValueToWeiValue())
        assertEquals(BigDecimal.ZERO, "".convertHexValueToWeiValue())
        assertEquals(BigDecimal("20000000000"), "0X4a817c800".convertHexValueToWeiValue())
    }

    @Test
    fun `convertHexValueToWeiValue rejects signed and double-prefixed hex`() {
        assertThrows(NumberFormatException::class.java) {
            "0x0X10".convertHexValueToWeiValue()
        }
        assertThrows(NumberFormatException::class.java) {
            "-0x1".convertHexValueToWeiValue()
        }
        assertThrows(NumberFormatException::class.java) {
            "0x-1".convertHexValueToWeiValue()
        }
    }
}
