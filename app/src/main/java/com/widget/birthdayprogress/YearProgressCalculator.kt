package com.widget.birthdayprogress

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow

object YearProgressCalculator {

    private const val TARGET_TICK_MILLIS = 30.0 * 60.0 * 1000.0 // 30 minutes

    data class ProgressResult(
        val elapsedPercent: Double,
        val totalDurationMillis: Long
    )

    fun calculateAnnual(
        month: Int,
        day: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ): ProgressResult {
        val zone = now.zone
        val thisYearDate = safeDate(now.year, month, day)
        val thisYearStart = thisYearDate.atStartOfDay(zone)

        val (lastOccurrence, nextOccurrence) = if (!now.isBefore(thisYearStart)) {
            thisYearStart to safeDate(now.year + 1, month, day).atStartOfDay(zone)
        } else {
            safeDate(now.year - 1, month, day).atStartOfDay(zone) to thisYearStart
        }

        val elapsedMillis = now.toInstant().toEpochMilli() - lastOccurrence.toInstant().toEpochMilli()
        val totalMillis = nextOccurrence.toInstant().toEpochMilli() - lastOccurrence.toInstant().toEpochMilli()
        if (totalMillis <= 0L) return ProgressResult(0.0, 0L)

        val pct = ((elapsedMillis.toDouble() / totalMillis.toDouble()) * 100.0).coerceIn(0.0, 100.0)
        return ProgressResult(pct, totalMillis)
    }

    fun calculateMilestone(
        startMillis: Long,
        targetYear: Int,
        targetMonth: Int,
        targetDay: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ): ProgressResult {
        val targetMillis = safeDate(targetYear, targetMonth, targetDay)
            .atStartOfDay(now.zone)
            .toInstant()
            .toEpochMilli()
        val nowMillis = now.toInstant().toEpochMilli()
        val totalMillis = targetMillis - startMillis
        if (totalMillis <= 0L) return ProgressResult(100.0, 0L)

        val elapsedMillis = nowMillis - startMillis
        val pct = ((elapsedMillis.toDouble() / totalMillis.toDouble()) * 100.0).coerceIn(0.0, 100.0)
        return ProgressResult(pct, totalMillis)
    }

    /**
     * Picks the number of decimal places (0..4) whose single-tick duration is closest
     * to 30 minutes (in ratio / log space).
     */
    fun optimalDecimals(totalDurationMillis: Long): Int {
        if (totalDurationMillis <= 0L) return 2
        var bestDecimals = 2
        var bestError = Double.MAX_VALUE
        for (d in 0..4) {
            val tickMillis = totalDurationMillis.toDouble() / (100.0 * 10.0.pow(d))
            if (tickMillis <= 0.0) continue
            val error = abs(ln(tickMillis / TARGET_TICK_MILLIS))
            if (error < bestError) {
                bestError = error
                bestDecimals = d
            }
        }
        return bestDecimals
    }

    fun formatPercentage(config: WidgetConfig): String {
        val result = when (config.trackingMode) {
            TrackingMode.ANNUAL -> calculateAnnual(config.month, config.day)
            TrackingMode.MILESTONE -> calculateMilestone(
                startMillis = config.createdAtMillis,
                targetYear = config.targetYear,
                targetMonth = config.month,
                targetDay = config.day
            )
        }
        val value = if (config.showRemaining) {
            (100.0 - result.elapsedPercent).coerceIn(0.0, 100.0)
        } else {
            result.elapsedPercent
        }
        val decimals = optimalDecimals(result.totalDurationMillis)
        return String.format(Locale.US, "%.${decimals}f%%", value)
    }

    private fun safeDate(year: Int, month: Int, day: Int): LocalDate {
        val clampedMonth = month.coerceIn(1, 12)
        val maxDay = YearMonth.of(year, clampedMonth).lengthOfMonth()
        return LocalDate.of(year, clampedMonth, day.coerceIn(1, maxDay))
    }
}
