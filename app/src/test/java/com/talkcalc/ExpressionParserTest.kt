package com.talkcalc

import com.talkcalc.calculator.*
import org.junit.Assert.*
import org.junit.Test

class ExpressionParserTest {

    @Test
    fun testBasicArithmetic() {
        val parser = ExpressionParser()

        val r1 = parser.evaluate("8 * 5")
        assertTrue(r1 is CalculationResult.Success)
        assertEquals(40.0, (r1 as CalculationResult.Success).value, 1e-9)
        assertEquals("40", r1.formattedResult)
        assertEquals("forty", r1.spokenResult)

        val r2 = parser.evaluate("12 + 4.5")
        assertTrue(r2 is CalculationResult.Success)
        assertEquals(16.5, (r2 as CalculationResult.Success).value, 1e-9)
        assertEquals("16.5", r2.formattedResult)

        val r3 = parser.evaluate("100 - 45")
        assertTrue(r3 is CalculationResult.Success)
        assertEquals(55.0, (r3 as CalculationResult.Success).value, 1e-9)

        val r4 = parser.evaluate("15 / 3")
        assertTrue(r4 is CalculationResult.Success)
        assertEquals(5.0, (r4 as CalculationResult.Success).value, 1e-9)
        assertEquals("5", r4.formattedResult)
    }

    @Test
    fun testPrecedenceAndParentheses() {
        val parser = ExpressionParser()

        val r1 = parser.evaluate("2 + 3 * 4")
        assertTrue(r1 is CalculationResult.Success)
        assertEquals(14.0, (r1 as CalculationResult.Success).value, 1e-9)

        val r2 = parser.evaluate("(2 + 3) * 4")
        assertTrue(r2 is CalculationResult.Success)
        assertEquals(20.0, (r2 as CalculationResult.Success).value, 1e-9)

        val r3 = parser.evaluate("2 * (3 + 4 * (2 + 1))")
        assertTrue(r3 is CalculationResult.Success)
        assertEquals(30.0, (r3 as CalculationResult.Success).value, 1e-9)
    }

    @Test
    fun testDivisionByZero() {
        val parser = ExpressionParser()
        val res = parser.evaluate("10 / 0")
        assertTrue(res is CalculationResult.Error)
        assertEquals(ErrorType.DIVISION_BY_ZERO, (res as CalculationResult.Error).errorType)
    }

    @Test
    fun testSquareRoot() {
        val parser = ExpressionParser()

        val r1 = parser.evaluate("sqrt(81)")
        assertTrue(r1 is CalculationResult.Success)
        assertEquals(9.0, (r1 as CalculationResult.Success).value, 1e-9)

        val r2 = parser.evaluate("sqrt(-16)")
        assertTrue(r2 is CalculationResult.Error)
        assertEquals(ErrorType.NEGATIVE_SQRT, (r2 as CalculationResult.Error).errorType)
    }

    @Test
    fun testPowersAndFactorials() {
        val parser = ExpressionParser()

        val r1 = parser.evaluate("2 ^ 3")
        assertTrue(r1 is CalculationResult.Success)
        assertEquals(8.0, (r1 as CalculationResult.Success).value, 1e-9)

        val r2 = parser.evaluate("5!")
        assertTrue(r2 is CalculationResult.Success)
        assertEquals(120.0, (r2 as CalculationResult.Success).value, 1e-9)

        val r3 = parser.evaluate("0!")
        assertTrue(r3 is CalculationResult.Success)
        assertEquals(1.0, (r3 as CalculationResult.Success).value, 1e-9)
    }

    @Test
    fun testTrigonometryDegreesAndRadians() {
        val degParser = ExpressionParser(AngleUnit.DEGREES)
        val rDeg = degParser.evaluate("sin(30)")
        assertTrue(rDeg is CalculationResult.Success)
        assertEquals(0.5, (rDeg as CalculationResult.Success).value, 1e-6)

        val rCos = degParser.evaluate("cos(60)")
        assertTrue(rCos is CalculationResult.Success)
        assertEquals(0.5, (rCos as CalculationResult.Success).value, 1e-6)

        val radParser = ExpressionParser(AngleUnit.RADIANS)
        val rRad = radParser.evaluate("sin(pi / 2)")
        assertTrue(rRad is CalculationResult.Success)
        assertEquals(1.0, (rRad as CalculationResult.Success).value, 1e-6)
    }

    @Test
    fun testLogarithms() {
        val parser = ExpressionParser()

        val r1 = parser.evaluate("log(100)")
        assertTrue(r1 is CalculationResult.Success)
        assertEquals(2.0, (r1 as CalculationResult.Success).value, 1e-9)

        val r2 = parser.evaluate("log(0)")
        assertTrue(r2 is CalculationResult.Error)
        assertEquals(ErrorType.INVALID_LOG, (r2 as CalculationResult.Error).errorType)

        val r3 = parser.evaluate("ln(e)")
        assertTrue(r3 is CalculationResult.Success)
        assertEquals(1.0, (r3 as CalculationResult.Success).value, 1e-9)
    }

    @Test
    fun testNumberToWords() {
        assertEquals("zero", NumberToWords.convert(0.0))
        assertEquals("one thousand two hundred thirty-four", NumberToWords.convert(1234.0))
        assertEquals("zero point five", NumberToWords.convert(0.5))
        assertEquals("negative forty-eight", NumberToWords.convert(-48.0))
        assertEquals("forty", NumberToWords.convert(40.0))
    }
}
