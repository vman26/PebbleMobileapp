package coredevices.pebble.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HealthScoresTest {
    private val dayStart = 1_600_000_000L

    @Test
    fun dailyScoresAreAveragedPerHalfHour() {
        val state = buildDailyScoreState(
            listOf(dayStart to 40, dayStart + 60 to 50, dayStart + 1800 to 90, dayStart + 47 * 1800 to 20),
            dayStart,
        )

        assertEquals(48, state.samples.size)
        assertEquals(listOf(45.0, 90.0, null), state.samples.take(3))
        assertEquals(20.0, state.samples.last())
        assertEquals(20, state.latest)
        assertEquals(50, state.average)
        assertEquals(90, state.highest)
        assertEquals(20, state.lowest)
    }

    @Test
    fun extraHourOfDaylightSavingCountsTowardsTheLastHalfHour() {
        val state = buildDailyScoreState(listOf(dayStart + 49 * 1800 to 30), dayStart)

        assertEquals(30.0, state.samples.last())
    }

    @Test
    fun dayWithoutScoresIsEmpty() {
        val state = buildDailyScoreState(emptyList(), dayStart)

        assertNull(state.latest)
        assertTrue(state.samples.isEmpty())
    }

    @Test
    fun barsAverageTheDaysThatHaveScores() {
        val state = buildBarScoreState(listOf(listOf(80, 91), emptyList(), listOf(60)), listOf("a", "b", "c"))

        assertEquals(listOf(86L, 0L, 60L), state.barValues)
        assertEquals(77, state.average)
    }

    @Test
    fun barsWithoutScoresAreEmpty() {
        assertTrue(buildBarScoreState(listOf(emptyList<Int>(), emptyList()), listOf("a", "b")).barValues.isEmpty())
    }
}
