/*
 * Copyright 2018 Midhun Harikumar
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.ae.apps.messagecounter.data.repositories

import android.telephony.SmsMessage
import com.ae.apps.messagecounter.data.models.Cycle
import java.text.SimpleDateFormat
import java.util.*

// SimpleDateFormat is not thread-safe, and the background worker and the counter screen format
// dates at the same time, so each call makes its own. The index pattern and locale must not
// change: saved counts are keyed by it.
private const val DATE_INDEX_PATTERN = "yyMMdd"
private const val DATE_DISPLAY_PATTERN = "dd MMM"

/**
 * Utility method to run blocks on a dedicated background thread, used for io/database work.
 */

/**
 * Returns the index from the a given date
 *
 * @param date date
 * @return index
 */
fun getIndexFromDate(date: Date): String {
    return SimpleDateFormat(DATE_INDEX_PATTERN, Locale.getDefault()).format(date)
}

fun getDisplayDateString(cycleStartDate: Date): CharSequence {
    return SimpleDateFormat(DATE_DISPLAY_PATTERN, Locale.getDefault()).format(cycleStartDate)
}

/**
 * Calculates the number of messages in a multi part message based on the messageBody
 * @param messageBody the message body
 * @return message count
 */
fun getMessageCount(messageBody: String): Int {
    return SmsMessage.calculateLength(messageBody, false)[0]
}

/**
 * Returns the start of the cycle that contains [today]. A cycle starts on [startDay] (1-31) of
 * each month; in months shorter than that it starts on the month's last day.
 */
fun cycleStartDate(startDay: Int, today: Date = Date()): Date {
    val calendar = Calendar.getInstance()
    calendar.time = today
    val dayOfMonth = calendar.get(Calendar.DATE)
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    return if (dayOfMonth >= startDayIn(year, month, startDay)) {
        cycleStartIn(year, month, startDay)
    } else {
        cycleStartIn(year, month - 1, startDay)
    }
}

/**
 * Returns the last day of the cycle that starts on [startDate]: the day before the next cycle
 * starts. Cycles are a month long and start on [startDay] (1-31) of each month.
 */
fun getCycleEndDate(startDate: Date, startDay: Int): Date {
    val calendar = Calendar.getInstance()
    calendar.time = startDate
    calendar.time = cycleStartIn(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, startDay)
    calendar.add(Calendar.DATE, -1)
    return calendar.time
}

/**
 * Returns the start of the cycle before the one that starts on [startDate].
 */
fun getPrevCycleStartDate(startDate: Date, startDay: Int): Date {
    val calendar = Calendar.getInstance()
    calendar.time = startDate
    return cycleStartIn(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) - 1, startDay)
}

/**
 * The cycle start in the given month (0-based; may be outside 0-11, which moves to another year),
 * at midnight.
 */
private fun cycleStartIn(year: Int, month: Int, startDay: Int): Date {
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(year, month, 1)
    calendar.set(Calendar.DATE, minOf(startDay, calendar.getActualMaximum(Calendar.DATE)))
    return calendar.time
}

/** The day of the month on which the cycle starts in the given month. */
private fun startDayIn(year: Int, month: Int, startDay: Int): Int {
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(year, month, 1)
    return minOf(startDay, calendar.getActualMaximum(Calendar.DATE))
}

/**
 * Returns the start of the week
 *
 * @return
 */
fun getWeekStartDate(): Date {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
    return calendar.time
}

/**
 * Returns the start of the year
 */
fun getYearStartDate(): Date {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.DAY_OF_YEAR, 1)
    return calendar.time
}

/**
 * Get count of messages sent in a cycle
 *
 * @param cycleStartDate cycle start date
 * @return
 */
fun getCycleSentCount(cycleStartDate: Date, startDay: Int): Cycle {
    val cycleEndDate = getCycleEndDate(cycleStartDate, startDay)
    val cycleStartIndex = getIndexFromDate(cycleStartDate)
    val cycleEndIndex = getIndexFromDate(cycleEndDate)
    return Cycle(cycleStartIndex, cycleEndIndex)
}

/**
 * Returns the dates in a startDate - endDate format
 *
 * @param startDate start date
 * @return duration date string
 */
fun getDurationDateString(startDate: Date, startDay: Int): String {
    val endDate = getCycleEndDate(startDate, startDay)
    val startDateString = getDisplayDateString(startDate)
    val endDateString = getDisplayDateString(endDate)
    return  "$startDateString - $endDateString"
}