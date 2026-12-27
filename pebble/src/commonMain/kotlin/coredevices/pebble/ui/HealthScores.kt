package coredevices.pebble.ui

import kotlin.math.roundToInt

private const val SECONDS_PER_SLOT = 30 * 60L
private const val SLOTS_PER_DAY = 48

/** The energy or stress of a day, or of each day or week in a longer range. */
data class ScoreUiState(
    val latest: Int? = null,
    val average: Int? = null,
    /** Null in weekly/monthly views. */
    val highest: Int? = null,
    /** Null in weekly/monthly views. */
    val lowest: Int? = null,
    /** One entry per half hour. Empty in weekly/monthly views. */
    val samples: List<Double?> = emptyList(),
    /** One entry per day or week. Empty in the daily view. */
    val barValues: List<Long> = emptyList(),
    val barLabels: List<String> = emptyList(),
    val isLoading: Boolean = true,
)

/** @param scores epoch seconds and score, in order of time */
internal fun buildDailyScoreState(scores: List<Pair<Long, Int>>, dayStart: Long): ScoreUiState {
    val slots = scores.groupBy({ ((it.first - dayStart) / SECONDS_PER_SLOT).toInt().coerceIn(0, SLOTS_PER_DAY - 1) }, { it.second })
    val values = scores.map { it.second }
    return ScoreUiState(
        latest = values.lastOrNull(),
        average = values.averageOrNull(),
        highest = values.maxOrNull(),
        lowest = values.minOrNull(),
        samples = if (scores.isEmpty()) emptyList() else List(SLOTS_PER_DAY) { slots[it]?.average() },
        isLoading = false,
    )
}

/** @param bars the scores behind each bar */
internal fun buildBarScoreState(bars: List<List<Int>>, labels: List<String>): ScoreUiState {
    val values = bars.flatten()
    return ScoreUiState(
        average = values.averageOrNull(),
        barValues = if (values.isEmpty()) emptyList() else bars.map { it.averageOrNull()?.toLong() ?: 0L },
        barLabels = labels,
        isLoading = false,
    )
}

private fun List<Int>.averageOrNull(): Int? = if (isEmpty()) null else average().roundToInt()
