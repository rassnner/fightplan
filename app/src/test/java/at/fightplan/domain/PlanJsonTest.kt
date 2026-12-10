package at.fightplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class PlanJsonTest {
    private val plan = TestPlan.plan

    @Test
    fun startValues() {
        assertEquals(78.0, plan.defaults.startWeightKg, 0.0)
        assertEquals(74.0, plan.defaults.goalWeightKg, 0.0)
        assertEquals(0.4, plan.defaults.targetLossMinKgPerWeek, 0.0)
        assertEquals(0.6, plan.defaults.targetLossMaxKgPerWeek, 0.0)
    }

    @Test
    fun allDaysPresent() {
        DayOfWeek.entries.forEach { assertNotNull(plan.day(it)) }
        assertEquals("13:25", plan.day(DayOfWeek.MONDAY).school!!.end)
    }

    @Test
    fun tenTrainingUnits() {
        val training = plan.days.flatMap { it.sessions }.filter { it.training }
        assertEquals(10, training.size)
        assertTrue(training.all { it.start != null && it.end != null })
    }

    @Test
    fun strengthDaysAandB() {
        val a = plan.day(DayOfWeek.MONDAY).sessions.first { it.id == "mo-kraft" }
        assertEquals("Kraft: Tag A", a.title)
        assertEquals("06:50", a.start)
        assertEquals("07:35", a.end)
        assertEquals(8, a.exercises.size)
        assertEquals("Front Squat oder Back Squat", a.exercises[5].name)
        assertEquals("3×4", a.exercises[5].sets)
        assertEquals("3 min", a.exercises[5].rest)

        val b = plan.day(DayOfWeek.THURSDAY).sessions.first { it.id == "do-kraft" }
        assertEquals("Kraft: Tag B", b.title)
        assertEquals("15:30", b.start)
        assertEquals("16:15", b.end)
        assertEquals(8, b.exercises.size)
        assertEquals("Trap-Bar Deadlift", b.exercises[3].name)
        assertEquals("4×4–5", b.exercises[4].sets)
        assertEquals("2,5–3 min", b.exercises[4].rest)
        // Jede Übung hat Sätze, Pause und Hinweis
        (a.exercises + b.exercises).forEach {
            assertTrue(it.name, it.sets.isNotBlank() && it.rest != null && it.note != null)
        }
    }

    @Test
    fun freeMorningsAreNotTraining() {
        listOf(DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY).forEach { d ->
            val first = plan.day(d).sessions.first()
            assertFalse(first.training)
            assertEquals(null, first.start)
        }
    }

    @Test
    fun noMealsInPlan() {
        val text = listOf(java.io.File("src/main/assets/plan.json"), java.io.File("app/src/main/assets/plan.json"))
            .first { it.exists() }.readText()
        assertFalse(text.contains("\"meals\""))
    }

    @Test
    fun guidelines() {
        assertEquals(5, plan.guidelines.size)
        assertTrue(plan.guidelines.any { it.title.startsWith("Deload") })
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidPlanRejected() {
        Plan.parse(
            """{"version":1,"defaults":{"startWeightKg":78,"goalWeightKg":74,"targetLossMinKgPerWeek":0.4,
               "targetLossMaxKgPerWeek":0.6},"dayTypes":{},"days":[]}""",
        )
    }
}
