package com.example.engine

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Zero-dependency date/time helper compatible with API 24+ (no core library desugaring required).
 */
object DateHelper {

    data class DayKey(val year: Int, val monthZeroBased: Int, val day: Int) : Comparable<DayKey> {
        override fun compareTo(other: DayKey): Int {
            return when {
                year != other.year -> year.compareTo(other.year)
                monthZeroBased != other.monthZeroBased -> monthZeroBased.compareTo(other.monthZeroBased)
                else -> day.compareTo(other.day)
            }
        }

        fun toEpochDayApprox(): Long {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(year, monthZeroBased, day, 12, 0, 0)
            }
            return cal.timeInMillis / 86_400_000L
        }
    }

    fun dayKeyOf(timeMs: Long): DayKey {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMs }
        return DayKey(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            day = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun todayKey(nowMs: Long = System.currentTimeMillis()): DayKey = dayKeyOf(nowMs)

    fun daysBetween(start: DayKey, end: DayKey): Int {
        return (end.toEpochDayApprox() - start.toEpochDayApprox()).toInt()
    }

    fun hourOf(timeMs: Long): Int {
        return Calendar.getInstance().apply { timeInMillis = timeMs }.get(Calendar.HOUR_OF_DAY)
    }

    fun shiftedTimeMs(daysAgo: Int, hoursAgo: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            add(Calendar.HOUR_OF_DAY, -hoursAgo)
        }.timeInMillis
    }

    fun formatDateTime(timeMs: Long): String {
        return SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(timeMs))
    }

    fun formatShortDateTime(timeMs: Long): String {
        return SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timeMs))
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 0 for Monday .. 6 for Sunday. */
    fun firstDayOfMonthOffsetMonday(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
        return if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
    }

    fun shiftMonth(year: Int, monthZeroBased: Int, delta: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
            add(Calendar.MONTH, delta)
        }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }
}
