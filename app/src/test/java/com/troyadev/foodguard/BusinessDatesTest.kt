package com.troyadev.foodguard

import com.troyadev.foodguard.data.model.BusinessDates
import org.junit.Assert.assertEquals
import org.junit.Test

class BusinessDatesTest {

    @Test
    fun formatIsoTimestamp_convertsUtcToAsiaShanghaiWithMidnightCross() {
        val utcIso = "2026-12-25T16:30:00Z"
        val shanghaiFormatted = BusinessDates.formatIsoTimestamp(utcIso)
        assertEquals("2026-12-26 00:30", shanghaiFormatted)
    }

    @Test
    fun formatIsoTimestamp_handlesNullAndBlankGracefully() {
        assertEquals("—", BusinessDates.formatIsoTimestamp(null))
        assertEquals("—", BusinessDates.formatIsoTimestamp(""))
        assertEquals("—", BusinessDates.formatIsoTimestamp("   "))
    }
    @Test fun handlesNanosecondsOffsetsAndInvalidDates() {
        assertEquals("2026-12-26 00:30", BusinessDates.formatIsoTimestamp("2026-12-25T16:30:00.123456789Z"))
        assertEquals("2026-12-26 00:30", BusinessDates.formatIsoTimestamp("2026-12-25T17:30:00+01:00"))
        assertEquals("—", BusinessDates.formatIsoTimestamp("2026-02-31T12:00:00Z"))
        assertEquals("—", BusinessDates.formatIsoTimestamp("invalid"))
    }
    @Test fun monthNavigationCrossesYearsAndRespectsLowerBound() {
        assertEquals("2025-12", BusinessDates.shiftMonth("2026-01", -1))
        assertEquals("2027-01", BusinessDates.shiftMonth("2026-12", 1))
        assertEquals("1900-01", BusinessDates.shiftMonth("1900-01", -1))
    }
}
