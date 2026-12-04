//    uniCenta oPOS  -  Touch Friendly Point Of Sale
//    Copyright (c) 2009-2018 uniCenta & previous Openbravo POS works
//    https://unicenta.com
//
//    This file is part of uniCenta oPOS
//
//    uniCenta oPOS is free software: you can redistribute it and/or modify
//    it under the terms of the GNU General Public License as published by
//    the Free Software Foundation, either version 3 of the License, or
//    (at your option) any later version.
//
//   uniCenta oPOS is distributed in the hope that it will be useful,
//    but WITHOUT ANY WARRANTY; without even the implied warranty of
//    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
//    GNU General Public License for more details.
//
//    You should have received a copy of the GNU General Public License
//    along with uniCenta oPOS.  If not, see <http://www.gnu.org/licenses/>.

package com.unicenta.format;

import com.ibm.icu.text.DateFormatSymbols;
import com.ibm.icu.text.SimpleDateFormat;
import com.ibm.icu.util.PersianCalendar;
import com.ibm.icu.util.ULocale;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Conversion, formatting and parsing helpers for the Jalali (Solar Hijri)
 * calendar.
 *
 * <p>All public methods take and return {@link java.util.Date} values based on
 * the Unix epoch. Only presentation and user input are converted; database
 * values and business calculations always stay Gregorian.</p>
 *
 * <p>The implementation uses ICU4J's {@link PersianCalendar}. To avoid relying
 * on ICU's time zone database (which can lag behind the JVM), conversions are
 * done in UTC and the local time zone is applied with {@link java.util.Calendar}
 * in a second step.</p>
 */
public final class JalaliDateUtils {

    /** Locale used for display: Persian month names and Persian digits. */
    private static final ULocale FORMAT_LOCALE = new ULocale("fa_IR@calendar=persian");

    /** Locale used for parsing: Latin digits, numeric patterns. */
    private static final ULocale PARSE_LOCALE = new ULocale("en_US@calendar=persian");

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private JalaliDateUtils() {
    }

    // ---------------------------------------------------------------------
    // Field conversion
    // ---------------------------------------------------------------------

    /**
     * Converts a Gregorian date to Jalali year, month and day.
     *
     * @param gregorianYear  Gregorian year
     * @param gregorianMonth Gregorian month, 1-12
     * @param gregorianDay   Gregorian day of month
     * @return {@code int[]{year, month, day}} in the Jalali calendar
     */
    public static int[] toJalali(int gregorianYear, int gregorianMonth, int gregorianDay) {
        Calendar gregorian = Calendar.getInstance(UTC);
        gregorian.clear();
        gregorian.set(gregorianYear, gregorianMonth - 1, gregorianDay, 12, 0, 0);

        PersianCalendar persian = new PersianCalendar(com.ibm.icu.util.TimeZone.GMT_ZONE);
        persian.setTime(gregorian.getTime());

        return new int[]{
            persian.get(com.ibm.icu.util.Calendar.YEAR),
            persian.get(com.ibm.icu.util.Calendar.MONTH) + 1,
            persian.get(com.ibm.icu.util.Calendar.DAY_OF_MONTH)
        };
    }

    /**
     * Converts a Jalali date to Gregorian year, month and day.
     *
     * @param jalaliYear  Jalali year
     * @param jalaliMonth Jalali month, 1-12
     * @param jalaliDay   Jalali day of month
     * @return {@code int[]{year, month, day}} in the Gregorian calendar
     */
    public static int[] toGregorian(int jalaliYear, int jalaliMonth, int jalaliDay) {
        PersianCalendar persian = new PersianCalendar(com.ibm.icu.util.TimeZone.GMT_ZONE);
        persian.clear();
        persian.set(jalaliYear, jalaliMonth - 1, jalaliDay, 12, 0, 0);

        Calendar gregorian = Calendar.getInstance(UTC);
        gregorian.setTime(persian.getTime());

        return new int[]{
            gregorian.get(Calendar.YEAR),
            gregorian.get(Calendar.MONTH) + 1,
            gregorian.get(Calendar.DAY_OF_MONTH)
        };
    }

    /**
     * Returns Jalali year, month, day, hour, minute and second for a date in the
     * given time zone.
     *
     * @param date date to convert
     * @param timeZone time zone used for the local fields, may be {@code null}
     * @return {@code int[]{year, month, day, hour, minute, second}}
     */
    public static int[] toJalaliFields(Date date, TimeZone timeZone) {
        Calendar local = Calendar.getInstance(normalize(timeZone));
        local.setTime(date);

        int[] jalali = toJalali(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH) + 1,
                local.get(Calendar.DAY_OF_MONTH));

        return new int[]{
            jalali[0],
            jalali[1],
            jalali[2],
            local.get(Calendar.HOUR_OF_DAY),
            local.get(Calendar.MINUTE),
            local.get(Calendar.SECOND)
        };
    }

    /**
     * Builds a {@link Date} from Jalali fields in the given time zone.
     *
     * @param jalaliYear Jalali year
     * @param jalaliMonth Jalali month, 1-12
     * @param jalaliDay Jalali day of month
     * @param hour hour of day, 0-23
     * @param minute minute, 0-59
     * @param second second, 0-59
     * @param timeZone time zone for the resulting instant, may be {@code null}
     * @return the corresponding instant
     */
    public static Date toDate(int jalaliYear, int jalaliMonth, int jalaliDay,
            int hour, int minute, int second, TimeZone timeZone) {

        if (!isValidJalaliDate(jalaliYear, jalaliMonth, jalaliDay)) {
            throw new IllegalArgumentException(
                    "Invalid Jalali date: " + jalaliYear + "/" + jalaliMonth + "/" + jalaliDay);
        }

        int[] gregorian = toGregorian(jalaliYear, jalaliMonth, jalaliDay);

        Calendar local = Calendar.getInstance(normalize(timeZone));
        local.clear();
        local.set(gregorian[0], gregorian[1] - 1, gregorian[2], hour, minute, second);
        return local.getTime();
    }

    /**
     * Builds a {@link Date} at midnight from a Jalali date.
     */
    public static Date toDate(int jalaliYear, int jalaliMonth, int jalaliDay, TimeZone timeZone) {
        return toDate(jalaliYear, jalaliMonth, jalaliDay, 0, 0, 0, timeZone);
    }

    // ---------------------------------------------------------------------
    // Leap years and month lengths
    // ---------------------------------------------------------------------

    /**
     * Returns whether a Jalali year is a leap year (Esfand has 30 days).
     */
    public static boolean isLeapYear(int jalaliYear) {
        PersianCalendar persian = new PersianCalendar(com.ibm.icu.util.TimeZone.GMT_ZONE);
        persian.clear();
        persian.set(jalaliYear, 0, 1, 12, 0, 0);
        return persian.getActualMaximum(com.ibm.icu.util.Calendar.DAY_OF_YEAR) == 366;
    }

    /**
     * Returns the number of days in a Jalali month.
     */
    public static int lengthOfMonth(int jalaliYear, int jalaliMonth) {
        if (jalaliMonth < 1 || jalaliMonth > 12) {
            throw new IllegalArgumentException("Invalid Jalali month: " + jalaliMonth);
        }
        PersianCalendar persian = new PersianCalendar(com.ibm.icu.util.TimeZone.GMT_ZONE);
        persian.clear();
        persian.set(jalaliYear, jalaliMonth - 1, 1, 12, 0, 0);
        return persian.getActualMaximum(com.ibm.icu.util.Calendar.DAY_OF_MONTH);
    }

    /**
     * Returns whether the given Jalali date exists.
     */
    public static boolean isValidJalaliDate(int year, int month, int day) {
        if (month < 1 || month > 12 || day < 1) {
            return false;
        }
        return day <= lengthOfMonth(year, month);
    }

    // ---------------------------------------------------------------------
    // Formatting and parsing
    // ---------------------------------------------------------------------

    /**
     * Formats a date as a Jalali string.
     *
     * @param date date to format
     * @param pattern {@link SimpleDateFormat} compatible pattern
     * @param persianDigits whether to use Persian digits
     * @param timeZone time zone used for the local fields, may be {@code null}
     * @return the formatted Jalali string
     */
    public static String format(Date date, String pattern, boolean persianDigits, TimeZone timeZone) {
        Calendar local = Calendar.getInstance(normalize(timeZone));
        local.setTime(date);

        Calendar utc = Calendar.getInstance(UTC);
        utc.clear();
        utc.set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH),
                local.get(Calendar.HOUR_OF_DAY),
                local.get(Calendar.MINUTE),
                local.get(Calendar.SECOND));
        utc.set(Calendar.MILLISECOND, local.get(Calendar.MILLISECOND));

        SimpleDateFormat formatter = new SimpleDateFormat(pattern, FORMAT_LOCALE);
        formatter.setTimeZone(com.ibm.icu.util.TimeZone.GMT_ZONE);

        String formatted = formatter.format(utc.getTime());
        return persianDigits ? toPersianDigits(formatted) : toLatinDigits(formatted);
    }

    /**
     * Formats a date using the JVM default time zone.
     */
    public static String format(Date date, String pattern, boolean persianDigits) {
        return format(date, pattern, persianDigits, TimeZone.getDefault());
    }

    /**
     * Parses a Jalali string into a {@link Date}.
     *
     * <p>Persian, Arabic-Indic and Latin digits are all accepted. Parsing is
     * strict: invalid dates and trailing characters are rejected.</p>
     *
     * @param value text to parse
     * @param pattern {@link SimpleDateFormat} compatible pattern
     * @param timeZone time zone used for the resulting instant, may be {@code null}
     * @return the parsed instant
     * @throws ParseException when the value is not a valid Jalali date
     */
    public static Date parse(String value, String pattern, TimeZone timeZone) throws ParseException {
        if (value == null) {
            throw new ParseException("Null date", 0);
        }
        String input = value.trim();
        if (input.isEmpty()) {
            throw new ParseException("Empty date", 0);
        }

        // First try Latin digits, then the original text (Persian digits/names).
        Date parsed = parseWithLocale(normalizeDigits(input), pattern, PARSE_LOCALE);
        if (parsed == null) {
            parsed = parseWithLocale(input, pattern, FORMAT_LOCALE);
        }
        if (parsed == null) {
            throw new ParseException("Unparseable Jalali date: \"" + value + "\"", 0);
        }

        // The parsed value is expressed in UTC. Rebuild the same local fields in
        // the requested time zone so DST rules come from the JVM, not from ICU.
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTime(parsed);

        Calendar local = Calendar.getInstance(normalize(timeZone));
        local.clear();
        local.set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                utc.get(Calendar.HOUR_OF_DAY),
                utc.get(Calendar.MINUTE),
                utc.get(Calendar.SECOND));
        local.set(Calendar.MILLISECOND, utc.get(Calendar.MILLISECOND));
        return local.getTime();
    }

    /**
     * Parses a Jalali string using the JVM default time zone.
     */
    public static Date parse(String value, String pattern) throws ParseException {
        return parse(value, pattern, TimeZone.getDefault());
    }

    private static Date parseWithLocale(String value, String pattern, ULocale locale) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, locale);
        formatter.setTimeZone(com.ibm.icu.util.TimeZone.GMT_ZONE);
        formatter.setLenient(false);

        java.text.ParsePosition position = new java.text.ParsePosition(0);
        Date parsed = formatter.parse(value, position);
        if (parsed == null || position.getIndex() != value.length()) {
            return null;
        }
        return parsed;
    }

    // ---------------------------------------------------------------------
    // Names, week days and navigation
    // ---------------------------------------------------------------------

    /**
     * Returns the twelve Persian month names.
     */
    public static String[] getMonthNames() {
        String[] months = new DateFormatSymbols(FORMAT_LOCALE).getMonths();
        String[] result = new String[12];
        System.arraycopy(months, 0, result, 0, Math.min(12, months.length));
        return result;
    }

    /**
     * Returns the Persian month name for a Jalali month.
     */
    public static String getMonthName(int jalaliMonth) {
        if (jalaliMonth < 1 || jalaliMonth > 12) {
            throw new IllegalArgumentException("Invalid Jalali month: " + jalaliMonth);
        }
        return getMonthNames()[jalaliMonth - 1];
    }

    /**
     * Returns the weekday names in Iranian order: Saturday first, Friday last.
     */
    public static String[] getWeekdayNames() {
        String[] weekdays = new DateFormatSymbols(FORMAT_LOCALE).getWeekdays();
        // ICU indices: 1=Sunday, 2=Monday, ..., 6=Friday, 7=Saturday.
        return new String[]{
            weekdays[7], weekdays[1], weekdays[2], weekdays[3],
            weekdays[4], weekdays[5], weekdays[6]
        };
    }

    /**
     * Returns the column of a date in an Iranian week grid (Saturday = 0).
     */
    public static int getWeekdayColumn(Date date, TimeZone timeZone) {
        Calendar local = Calendar.getInstance(normalize(timeZone));
        local.setTime(date);
        return local.get(Calendar.DAY_OF_WEEK) % 7;
    }

    /**
     * Returns the Jalali day of month for a date.
     */
    public static int getDayOfMonth(Date date, TimeZone timeZone) {
        return toJalaliFields(date, timeZone)[2];
    }

    /**
     * Adds a number of Jalali months, clamping the day to the target month.
     */
    public static Date plusMonths(Date date, int months, TimeZone timeZone) {
        int[] fields = toJalaliFields(date, timeZone);
        int total = fields[0] * 12 + (fields[1] - 1) + months;
        int year = Math.floorDiv(total, 12);
        int month = Math.floorMod(total, 12) + 1;
        int day = Math.min(fields[2], lengthOfMonth(year, month));
        return toDate(year, month, day, fields[3], fields[4], fields[5], timeZone);
    }

    /**
     * Adds a number of Jalali years, clamping 30 Esfand in non-leap years.
     */
    public static Date plusYears(Date date, int years, TimeZone timeZone) {
        int[] fields = toJalaliFields(date, timeZone);
        int year = fields[0] + years;
        int day = Math.min(fields[2], lengthOfMonth(year, fields[1]));
        return toDate(year, fields[1], day, fields[3], fields[4], fields[5], timeZone);
    }

    // ---------------------------------------------------------------------
    // Digits
    // ---------------------------------------------------------------------

    /**
     * Converts Persian and Arabic-Indic digits to ASCII digits.
     */
    public static String normalizeDigits(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= '\u06F0' && c <= '\u06F9') {
                result.append((char) ('0' + (c - '\u06F0')));
            } else if (c >= '\u0660' && c <= '\u0669') {
                result.append((char) ('0' + (c - '\u0660')));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * Converts ASCII digits to Persian digits. Other characters are unchanged.
     */
    public static String toPersianDigits(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= '0' && c <= '9') {
                result.append((char) ('\u06F0' + (c - '0')));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * Converts Persian and Arabic-Indic digits to ASCII digits.
     */
    public static String toLatinDigits(String value) {
        return normalizeDigits(value);
    }

    private static TimeZone normalize(TimeZone timeZone) {
        return timeZone == null ? TimeZone.getDefault() : timeZone;
    }
}
