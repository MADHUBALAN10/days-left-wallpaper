package com.madhubalan.daysleft;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * All the date maths and text for the wallpaper.
 *
 * There is NO Android code in this class on purpose:
 * that way it can be tested with plain JUnit tests on your computer
 * (see app/src/test/.../MonthMathTest.java).
 */
public final class MonthMath {

    private MonthMath() {
        // Only static helper methods, so nobody needs to create a MonthMath object
    }

    /** Number of days in the month of the given date: 28, 29, 30 or 31. */
    public static int daysInMonth(LocalDate date) {
        return date.lengthOfMonth();
    }

    /**
     * Days left until the last day of the month, NOT counting today.
     * Example: 6 Dec -> 31 - 6 = 25.   31 Dec -> 0.
     */
    public static int daysLeft(LocalDate date) {
        return date.lengthOfMonth() - date.getDayOfMonth();
    }

    /**
     * Which column (0 to 6) the 1st day of the month goes in.
     * mondayFirst = true   -> columns are  M T W T F S S
     * mondayFirst = false  -> columns are  S M T W T F S
     */
    public static int firstColumn(LocalDate date, boolean mondayFirst) {
        DayOfWeek first = date.withDayOfMonth(1).getDayOfWeek(); // MONDAY = 1 ... SUNDAY = 7
        int mondayBased = first.getValue() - 1;                    // MONDAY = 0 ... SUNDAY = 6
        return mondayFirst ? mondayBased : (mondayBased + 1) % 7;
    }

    /** How many rows of 7 dots the month needs: 4, 5 or 6. */
    public static int rowsNeeded(LocalDate date, boolean mondayFirst) {
        int cells = firstColumn(date, mondayFirst) + daysInMonth(date);
        return (cells + 6) / 7; // divide by 7 and round UP
    }

    /** Milliseconds from "now" until the next 00:00 in the same time zone. */
    public static long millisUntilNextMidnight(ZonedDateTime now) {
        ZonedDateTime nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.getZone());
        return Duration.between(now, nextMidnight).toMillis();
    }

    /** Title above the dots, for example "DECEMBER 2026". */
    public static String title(LocalDate date) {
        String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return month.toUpperCase(Locale.ENGLISH) + " " + date.getYear();
    }

    /**
     * Text under the big number.
     * 25 left -> "days left until Dec 31"
     *  1 left -> "day left until Dec 31"   (singular!)
     *  0 left -> "Last day of December"
     */
    public static String label(LocalDate date) {
        int left = daysLeft(date);
        if (left == 0) {
            String fullMonth = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            return "Last day of " + fullMonth;
        }
        String shortMonth = date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String unit = (left == 1) ? "day" : "days";
        return unit + " left until " + shortMonth + " " + date.lengthOfMonth();
    }

    /** Small line at the bottom, for example "Day 6 of 31". */
    public static String footer(LocalDate date) {
        return "Day " + date.getDayOfMonth() + " of " + date.lengthOfMonth();
    }
}
