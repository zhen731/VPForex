package com.vpforex.app.domain

import java.math.BigInteger

enum class NumberBase(val radix: Int, val label: String, val chineseName: String) {
    DEC(10, "DEC", "十进制"),
    HEX(16, "HEX", "十六进制"),
    BIN(2, "BIN", "二进制"),
    OCT(8, "OCT", "八进制")
}

data class BaseConversionResult(
    val dec: String = "",
    val hex: String = "",
    val bin: String = "",
    val oct: String = "",
    val isError: Boolean = false
)

/**
 * Arbitrary-precision integer base converter powered by BigInteger.
 */
object BaseConverter {
    fun convert(input: String, source: NumberBase): BaseConversionResult {
        val cleaned = input.trim().replace(" ", "").replace("_", "")
        if (cleaned.isEmpty()) return BaseConversionResult()

        return try {
            val value = BigInteger(cleaned, source.radix)
            BaseConversionResult(
                dec = if (source == NumberBase.DEC) cleaned else value.toString(10),
                hex = if (source == NumberBase.HEX) cleaned.uppercase() else value.toString(16).uppercase(),
                bin = if (source == NumberBase.BIN) cleaned else value.toString(2),
                oct = if (source == NumberBase.OCT) cleaned else value.toString(8),
                isError = false
            )
        } catch (_: NumberFormatException) {
            BaseConversionResult(isError = true)
        }
    }
}
