package com.vpforex.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainLogicTest {

    @Test
    fun testExpressionEvaluatorBasicAndScientific() {
        assertEquals(14.0, ExpressionEvaluator.evaluate("2+3×4"), 1e-9)
        assertEquals(20.0, ExpressionEvaluator.evaluate("(2+3)×4"), 1e-9)
        assertEquals(0.5, ExpressionEvaluator.evaluate("sin(30)"), 1e-9)
        assertEquals(0.5, ExpressionEvaluator.evaluate("cos(60)"), 1e-9)
        assertEquals(3.0, ExpressionEvaluator.evaluate("√(9)"), 1e-9)
        assertEquals(8.0, ExpressionEvaluator.evaluate("2^3"), 1e-9)
        assertEquals(0.5, ExpressionEvaluator.evaluate("50%"), 1e-9)
        assertEquals("14", ExpressionEvaluator.formatResult(14.0))
    }

    @Test
    fun testBaseConverterArbitraryPrecision() {
        val res = BaseConverter.convert("255", NumberBase.DEC)
        assertEquals("255", res.dec)
        assertEquals("FF", res.hex)
        assertEquals("11111111", res.bin)
        assertEquals("377", res.oct)

        val invalid = BaseConverter.convert("102", NumberBase.BIN)
        assertTrue(invalid.isError)
    }
}
