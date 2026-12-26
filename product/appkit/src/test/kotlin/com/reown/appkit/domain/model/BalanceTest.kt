package com.reown.appkit.domain.model

import com.reown.appkit.client.Modal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

internal class BalanceTest {

    private val eth = Modal.Model.Token(name = "Ethereum", symbol = "ETH", decimal = 18)
    private val usdc = Modal.Model.Token(name = "USD Coin", symbol = "USDC", decimal = 6)

    @Test
    fun `parses balance at and above Long MAX_VALUE wei without overflow`() {
        // Long.MAX_VALUE = 9_223_372_036_854_775_807 wei = 0x7fffffffffffffff
        assertEquals(
            "9.223372036854775807 ETH",
            Balance(token = eth, hexValue = "0x7fffffffffffffff").valueWithSymbol
        )
        // Long.MAX_VALUE + 1 = 9_223_372_036_854_775_808 wei = 0x8000000000000000
        assertEquals(
            "9.223372036854775808 ETH",
            Balance(token = eth, hexValue = "0x8000000000000000").valueWithSymbol
        )
        // 10 ETH = 10_000_000_000_000_000_000 wei = 0x8ac7230489e80000
        assertEquals(
            "10 ETH",
            Balance(token = eth, hexValue = "0x8ac7230489e80000").valueWithSymbol
        )
    }

    @Test
    fun `parses large 256-bit balances accurately`() {
        // 1_000_000 ETH = 10^24 wei = 0xd3c21bcecceda1000000
        assertEquals(
            "1000000 ETH",
            Balance(token = eth, hexValue = "0xd3c21bcecceda1000000").valueWithSymbol
        )
        // uint256 max = 2^256 - 1
        assertEquals(
            "115792089237316195423570985008687907853269984665640564039457.584007913129639935 ETH",
            Balance(token = eth, hexValue = "0x" + "f".repeat(64)).valueWithSymbol
        )
    }

    @Test
    fun `parses fractional, zero, unprefixed, and empty hex balances`() {
        // 1.5 ETH = 1_500_000_000_000_000_000 wei = 0x14d1120d7b160000
        assertEquals("1.5 ETH", Balance(token = eth, hexValue = "0x14d1120d7b160000").valueWithSymbol)
        assertEquals("0 ETH", Balance(token = eth, hexValue = "0x0").valueWithSymbol)
        assertEquals("0 ETH", Balance(token = eth, hexValue = "0x").valueWithSymbol)
        assertEquals("0 ETH", Balance(token = eth, hexValue = "").valueWithSymbol)
        assertEquals("0 ETH", Balance(token = eth, hexValue = "0000000").valueWithSymbol)
        assertEquals("100 USDC", Balance(token = usdc, hexValue = "0x5f5e100").valueWithSymbol)
    }

    @Test
    fun `handles uppercase hex prefix and surrounding whitespace`() {
        // 1 ETH = 0xde0b6b3a7640000
        assertEquals("1 ETH", Balance(token = eth, hexValue = "0Xde0b6b3a7640000").valueWithSymbol)
        assertEquals("1 ETH", Balance(token = eth, hexValue = "  0xde0b6b3a7640000  ").valueWithSymbol)
    }

    @Test
    fun `rejects signed, double-prefixed, and malformed hex values`() {
        assertThrows(NumberFormatException::class.java) {
            Balance(token = eth, hexValue = "0x0X1")
        }
        assertThrows(NumberFormatException::class.java) {
            Balance(token = eth, hexValue = "-0x1")
        }
        assertThrows(NumberFormatException::class.java) {
            Balance(token = eth, hexValue = "0x-1")
        }
        assertThrows(NumberFormatException::class.java) {
            Balance(token = eth, hexValue = "0x+1")
        }
        assertThrows(NumberFormatException::class.java) {
            Balance(token = eth, hexValue = "0xzz")
        }
    }
}
