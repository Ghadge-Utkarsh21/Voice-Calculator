package com.talkcalc

import com.talkcalc.calculator.AngleUnit
import com.talkcalc.voice.VoiceCommand
import com.talkcalc.voice.VoiceCommandParser
import org.junit.Assert.*
import org.junit.Test

class VoiceCommandParserTest {

    @Test
    fun testBasicCalculations() {
        val c1 = VoiceCommandParser.parse("calculate five plus three")
        assertTrue(c1 is VoiceCommand.Calculate)
        val exp1 = (c1 as VoiceCommand.Calculate).expression
        assertTrue("Expression should contain 5 and 3: $exp1", exp1.contains("5") && exp1.contains("3") && exp1.contains("+"))

        val c2 = VoiceCommandParser.parse("what is twelve multiplied by four")
        assertTrue(c2 is VoiceCommand.Calculate)
        val exp2 = (c2 as VoiceCommand.Calculate).expression
        assertTrue("Expression should contain 12 * 4: $exp2", exp2.contains("12") && exp2.contains("4") && exp2.contains("*"))
    }

    @Test
    fun testScientificVoiceCommands() {
        val c1 = VoiceCommandParser.parse("what is the square root of eighty one")
        assertTrue(c1 is VoiceCommand.Calculate)
        val exp1 = (c1 as VoiceCommand.Calculate).expression
        assertTrue("Expression should contain sqrt(81): $exp1", exp1.contains("sqrt(81)"))

        val c2 = VoiceCommandParser.parse("calculate sine of thirty degrees")
        assertTrue(c2 is VoiceCommand.Calculate)
        val exp2 = (c2 as VoiceCommand.Calculate).expression
        assertTrue("Expression should contain sin(30): $exp2", exp2.contains("sin(30)"))
    }

    @Test
    fun testControlAndNavigationCommands() {
        assertEquals(VoiceCommand.Clear, VoiceCommandParser.parse("clear calculator"))
        assertEquals(VoiceCommand.Clear, VoiceCommandParser.parse("reset"))
        assertEquals(VoiceCommand.DeleteLast, VoiceCommandParser.parse("delete last number"))
        assertEquals(VoiceCommand.ReadExpression, VoiceCommandParser.parse("read current expression"))
        assertEquals(VoiceCommand.RepeatAnswer, VoiceCommandParser.parse("repeat answer"))

        val nav1 = VoiceCommandParser.parse("open scientific calculator")
        assertTrue(nav1 is VoiceCommand.NavigateTo)
        assertEquals("scientific", (nav1 as VoiceCommand.NavigateTo).target)

        val nav2 = VoiceCommandParser.parse("open calculation history")
        assertTrue(nav2 is VoiceCommand.NavigateTo)
        assertEquals("history", (nav2 as VoiceCommand.NavigateTo).target)

        val unit1 = VoiceCommandParser.parse("switch to radians")
        assertTrue(unit1 is VoiceCommand.SwitchAngleUnit)
        assertEquals(AngleUnit.RADIANS, (unit1 as VoiceCommand.SwitchAngleUnit).unit)

        val unit2 = VoiceCommandParser.parse("switch to degrees")
        assertTrue(unit2 is VoiceCommand.SwitchAngleUnit)
        assertEquals(AngleUnit.DEGREES, (unit2 as VoiceCommand.SwitchAngleUnit).unit)
    }
}
