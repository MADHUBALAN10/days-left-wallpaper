package com.madhubalan.daysleft;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.Test;

/**
 * Plain JUnit tests for the date maths.
 * They run on your computer, no phone needed:
 * Android Studio -> right-click this file -> Run 'MonthMathTest'.
 *
 * Testing idea: check the NORMAL case and the EDGE cases
 * (first day, last day, leap year, singular "1 day").
 */
public class MonthMathTest {

    private static final LocalDate DEC_6_2026 = LocalDate.of(2026, 12, 6);

    // ----- daysLeft -----

    @Test
    public void daysLeft_middleOfMonth() {
        assertEquals(25, MonthMath.daysLeft(DEC_6_2026));
    }

    @Test
    public void daysLeft_firstDayOfMonth() {
        assertEquals(30, MonthMath.daysLeft(LocalDate.of(2026, 12, 1)));
    }

    @Test
    public void daysLeft_lastDayOfMonthIsZero() {
        assertEquals(0, MonthMath.daysLeft(LocalDate.of(2026, 12, 31)));
    }

    // ----- daysInMonth (leap years) -----

    @Test
    public void february_inLeapYear_has29Days() {
        assertEquals(29, MonthMath.daysInMonth(LocalDate.of(2028, 2, 10)));
    }

    @Test
    public void february_inNormalYear_has28Days() {
        assertEquals(28, MonthMath.daysInMonth(LocalDate.of(2027, 2, 10)));
    }

    // ----- calendar grid -----

    @Test
    public void december2026_startsOnTuesday() {
        // 1 Dec 2026 is a Tuesday
        assertEquals(1, MonthMath.firstColumn(DEC_6_2026, true));  // M [T] W T F S S
        assertEquals(2, MonthMath.firstColumn(DEC_6_2026, false)); // S M [T] W T F S
    }

    @Test
    public void february2027_fitsInFourRows() {
        // Starts on a Monday and has 28 days -> exactly 4 full weeks
        assertEquals(4, MonthMath.rowsNeeded(LocalDate.of(2027, 2, 1), true));
    }

    // ----- midnight timer -----

    @Test
    public void oneMinuteBeforeMidnight_isSixtyThousandMillis() {
        ZonedDateTime now = ZonedDateTime.of(2026, 12, 6, 23, 59, 0, 0, ZoneId.of("Asia/Kolkata"));
        assertEquals(60_000L, MonthMath.millisUntilNextMidnight(now));
    }

    // ----- text -----

    @Test
    public void title_isMonthAndYearInCapitals() {
        assertEquals("DECEMBER 2026", MonthMath.title(DEC_6_2026));
    }

    @Test
    public void label_normalDay() {
        assertEquals("days left until Dec 31", MonthMath.label(DEC_6_2026));
    }

    @Test
    public void label_lastDay() {
        assertEquals("Last day of December", MonthMath.label(LocalDate.of(2026, 12, 31)));
    }

    @Test
    public void footer_showsDayNumber() {
        assertEquals("Day 6 of 31", MonthMath.footer(DEC_6_2026));
    }

    // YOUR TURN: add a test for 30 Dec 2026.
    // Only 1 day is left, so the label must say "day" (singular), not "days".
}
