package at.fightplan.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

class MacroCalculatorTest {
    private val plan = TestPlan.plan

    @Test
    fun doubleDayAt78kg() {
        val m = MacroCalculator.forDay(78.0, plan.dayTypes.getValue("DOUBLE"))
        assertEquals(160, m.proteinG)
        assertEquals(465, m.carbsG)
        assertEquals(55, m.fatG)
        assertEquals(2995, m.kcal) // 4·160 + 4·465 + 9·55
    }

    @Test
    fun lightDayAt78kg() {
        val m = MacroCalculator.forDay(78.0, plan.dayTypes.getValue("LIGHT"))
        assertEquals(160, m.proteinG)
        assertEquals(355, m.carbsG)
        assertEquals(60, m.fatG)
        assertEquals(2600, m.kcal)
    }

    @Test
    fun macrosScaleWithWeight() {
        val m = MacroCalculator.forDay(74.0, plan.dayTypes.getValue("DOUBLE"))
        assertEquals(152, m.proteinG) // 2,0513 × 74
        assertEquals(441, m.carbsG)   // 5,9615 × 74
    }

    @Test
    fun weeklyAverageAbout2830() {
        // 4 Doppeltage, 3 Einzel-/Ruhetage
        val avg = MacroCalculator.weeklyAverageKcal(plan, 78.0)
        assertEquals((4 * 2995 + 3 * 2600) / 7.0, avg, 1.0)
        assertEquals(2830.0, avg, 10.0)
    }

    @Test
    fun kcalFormula() {
        val m = MacroCalculator.forDay(70.0, DayType("x", 4.0, 2.0, 1.0))
        assertEquals(4 * 280 + 4 * 140 + 9 * 70, m.kcal)
    }

    @Test
    fun offsetGoesThroughCarbs() {
        val type = plan.dayTypes.getValue("LIGHT")
        val base = MacroCalculator.forDay(78.0, type)
        val minus = MacroCalculator.forDay(78.0, type, -150)
        assertEquals(base.kcal - 150, minus.kcal)
        assertEquals(base.proteinG, minus.proteinG)
        assertEquals(base.fatG, minus.fatG)
        assertEquals(355 - 37.5, minus.carbsG.toDouble(), 0.6)
    }

    @Test
    fun carbsNeverNegative() {
        val m = MacroCalculator.forDay(50.0, DayType("x", 0.5, 2.0, 1.0), -5000)
        assertEquals(0, m.carbsG)
    }

    @Test
    fun dayTypesMatchWeekdays() {
        listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY).forEach {
            assertEquals("DOUBLE", plan.day(it).type)
        }
        listOf(DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY).forEach { assertEquals("LIGHT", plan.day(it).type) }
    }

    @Test
    fun dayTypeFollowsTrainingCount() {
        // Doppeltag = 2 Einheiten, sonst Einzel- & Ruhetag
        plan.days.forEach { d ->
            val expected = if (d.sessions.count { it.training } >= 2) "DOUBLE" else "LIGHT"
            assertEquals(d.day, expected, d.type)
        }
    }
}
