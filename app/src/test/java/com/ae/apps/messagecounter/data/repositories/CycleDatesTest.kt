package com.ae.apps.messagecounter.data.repositories

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CycleDatesTest {

    private val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun date(text: String): Date = format.parse(text)!!

    private fun text(date: Date): String = format.format(date)

    private fun nextDay(date: Date): Date =
        Calendar.getInstance().apply {
            time = date
            add(Calendar.DATE, 1)
        }.time

    @Test
    fun startDay1_cyclesAreCalendarMonths() {
        val start = cycleStartDate(1, date("2025-03-17"))
        assertEquals("2025-03-01", text(start))
        assertEquals("2025-03-31", text(getCycleEndDate(start, 1)))
        assertEquals("2025-02-01", text(getPrevCycleStartDate(start, 1)))
    }

    @Test
    fun beforeTheStartDay_theCycleStartedLastMonth() {
        val start = cycleStartDate(15, date("2025-03-10"))
        assertEquals("2025-02-15", text(start))
        assertEquals("2025-03-14", text(getCycleEndDate(start, 15)))
    }

    @Test
    fun onTheStartDay_aNewCycleStarts() {
        assertEquals("2025-03-15", text(cycleStartDate(15, date("2025-03-15"))))
    }

    @Test
    fun cyclesCrossTheYearBoundary() {
        val start = cycleStartDate(15, date("2025-01-05"))
        assertEquals("2024-12-15", text(start))
        assertEquals("2025-01-14", text(getCycleEndDate(start, 15)))
        assertEquals("2024-11-15", text(getPrevCycleStartDate(start, 15)))
    }

    @Test
    fun startDay31_inFebruary_startsOnItsLastDay() {
        val start = cycleStartDate(31, date("2025-03-05"))
        assertEquals("2025-02-28", text(start))
        // Ends the day before March's cycle starts on the 31st, so 28-30 March are not lost
        assertEquals("2025-03-30", text(getCycleEndDate(start, 31)))
    }

    @Test
    fun startDay31_onTheLastDayOfFebruary_aNewCycleStarts() {
        assertEquals("2025-02-28", text(cycleStartDate(31, date("2025-02-28"))))
    }

    @Test
    fun startDay30_inALeapYear_usesThe29th() {
        val start = cycleStartDate(30, date("2024-03-10"))
        assertEquals("2024-02-29", text(start))
        assertEquals("2024-03-29", text(getCycleEndDate(start, 30)))
    }

    @Test
    fun previousCycle_endsTheDayBeforeTheCurrentOne() {
        // Start day 31: the cycle before 31 March starts on 28 February
        val start = date("2025-03-31")
        val previous = getPrevCycleStartDate(start, 31)
        assertEquals("2025-02-28", text(previous))
        assertEquals("2025-03-30", text(getCycleEndDate(previous, 31)))
    }

    @Test
    fun everyDayBelongsToExactlyOneCycle_forEveryStartDay() {
        for (startDay in 1..31) {
            var day = date("2023-01-01")
            val last = date("2025-12-31")
            while (!day.after(last)) {
                val start = cycleStartDate(startDay, day)
                val end = getCycleEndDate(start, startDay)
                val label = "start day $startDay on ${text(day)}"

                assertTrue("$label: cycle starts after the day", !start.after(day))
                assertTrue("$label: cycle ends before the day", !end.before(day))
                // The next cycle starts the day after this one ends
                assertEquals(label, text(cycleStartDate(startDay, nextDay(end))), text(nextDay(end)))
                // The previous cycle ends the day before this one starts
                val previous = getPrevCycleStartDate(start, startDay)
                assertEquals(label, text(nextDay(getCycleEndDate(previous, startDay))), text(start))

                day = nextDay(day)
            }
        }
    }
}
