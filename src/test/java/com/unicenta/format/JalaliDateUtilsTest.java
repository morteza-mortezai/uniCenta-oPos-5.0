package com.unicenta.format;

import java.text.ParseException;
import java.util.Date;
import java.util.TimeZone;
import org.junit.Assert;
import org.junit.Test;

public class JalaliDateUtilsTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone TEHRAN = TimeZone.getTimeZone("Asia/Tehran");

    // ------------------------------------------------------------------
    // Gregorian <-> Jalali conversion
    // ------------------------------------------------------------------

    @Test
    public void gregorianToJalaliKnownDates() {
        assertJalali(2024, 3, 19, 1402, 12, 29);
        assertJalali(2024, 3, 20, 1403, 1, 1);
        assertJalali(2025, 3, 20, 1403, 12, 30);
        assertJalali(2025, 3, 21, 1404, 1, 1);
        assertJalali(2026, 3, 20, 1404, 12, 29);
        assertJalali(2026, 3, 21, 1405, 1, 1);
        assertJalali(2026, 12, 4, 1405, 9, 13);
    }

    @Test
    public void jalaliToGregorianKnownDates() {
        assertGregorian(1403, 1, 1, 2024, 3, 20);
        assertGregorian(1403, 12, 30, 2025, 3, 20);
        assertGregorian(1404, 1, 1, 2025, 3, 21);
        assertGregorian(1404, 12, 29, 2026, 3, 20);
        assertGregorian(1405, 1, 1, 2026, 3, 21);
        assertGregorian(1405, 9, 13, 2026, 12, 4);
    }

    // ------------------------------------------------------------------
    // Leap years and month lengths
    // ------------------------------------------------------------------

    @Test
    public void leapYears() {
        Assert.assertTrue(JalaliDateUtils.isLeapYear(1403));
        Assert.assertTrue(JalaliDateUtils.isLeapYear(1408));
        Assert.assertFalse(JalaliDateUtils.isLeapYear(1402));
        Assert.assertFalse(JalaliDateUtils.isLeapYear(1404));
        Assert.assertFalse(JalaliDateUtils.isLeapYear(1405));
    }

    @Test
    public void monthLengths() {
        Assert.assertEquals(31, JalaliDateUtils.lengthOfMonth(1405, 1));
        Assert.assertEquals(31, JalaliDateUtils.lengthOfMonth(1405, 6));
        Assert.assertEquals(30, JalaliDateUtils.lengthOfMonth(1405, 7));
        Assert.assertEquals(30, JalaliDateUtils.lengthOfMonth(1405, 11));
        Assert.assertEquals(29, JalaliDateUtils.lengthOfMonth(1405, 12));
        Assert.assertEquals(30, JalaliDateUtils.lengthOfMonth(1403, 12));
    }

    @Test
    public void validAndInvalidDates() {
        Assert.assertTrue(JalaliDateUtils.isValidJalaliDate(1405, 9, 13));
        Assert.assertTrue(JalaliDateUtils.isValidJalaliDate(1405, 9, 30));
        Assert.assertFalse(JalaliDateUtils.isValidJalaliDate(1405, 9, 31));
        Assert.assertFalse(JalaliDateUtils.isValidJalaliDate(1404, 12, 30));
        Assert.assertFalse(JalaliDateUtils.isValidJalaliDate(1405, 13, 1));
        Assert.assertFalse(JalaliDateUtils.isValidJalaliDate(1405, 0, 1));
    }

    // ------------------------------------------------------------------
    // Formatting and parsing
    // ------------------------------------------------------------------

    @Test
    public void formatWithLatinAndPersianDigits() {
        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);

        Assert.assertEquals("1405/09/13",
                JalaliDateUtils.format(date, "yyyy/MM/dd", false, UTC));
        Assert.assertEquals("۱۴۰۵/۰۹/۱۳",
                JalaliDateUtils.format(date, "yyyy/MM/dd", true, UTC));
    }

    @Test
    public void formatDateTime() {
        Date date = JalaliDateUtils.toDate(1405, 9, 13, 13, 45, 30, UTC);

        Assert.assertEquals("1405/09/13 13:45:30",
                JalaliDateUtils.format(date, "yyyy/MM/dd HH:mm:ss", false, UTC));
        Assert.assertEquals("۱۴۰۵/۰۹/۱۳ ۱۳:۴۵:۳۰",
                JalaliDateUtils.format(date, "yyyy/MM/dd HH:mm:ss", true, UTC));
    }

    @Test
    public void parseLatinPersianAndArabicIndicDigits() throws Exception {
        Date expected = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);

        Assert.assertEquals(expected,
                JalaliDateUtils.parse("1405/09/13", "yyyy/MM/dd", UTC));
        Assert.assertEquals(expected,
                JalaliDateUtils.parse("۱۴۰۵/۰۹/۱۳", "yyyy/MM/dd", UTC));
        Assert.assertEquals(expected,
                JalaliDateUtils.parse("١٤٠٥/٠٩/١٣", "yyyy/MM/dd", UTC));
    }

    @Test
    public void parseDateTime() throws Exception {
        Date expected = JalaliDateUtils.toDate(1405, 9, 13, 13, 45, 30, UTC);
        Assert.assertEquals(expected,
                JalaliDateUtils.parse("۱۴۰۵/۰۹/۱۳ ۱۳:۴۵:۳۰", "yyyy/MM/dd HH:mm:ss", UTC));
    }

    @Test
    public void parseRejectsInvalidDates() {
        assertParseFails("1404/12/30", "yyyy/MM/dd");
        assertParseFails("1405/13/01", "yyyy/MM/dd");
        assertParseFails("1405/09/31", "yyyy/MM/dd");
        assertParseFails("1405/00/01", "yyyy/MM/dd");
        assertParseFails("not-a-date", "yyyy/MM/dd");
        assertParseFails("1405/09/13 extra", "yyyy/MM/dd");
    }

    @Test
    public void roundTripKeepsDateAndTime() {
        int[][] cases = {
            {1402, 12, 29, 0, 0, 0},
            {1403, 1, 1, 12, 30, 15},
            {1403, 12, 30, 23, 59, 59},
            {1404, 12, 29, 6, 0, 0},
            {1405, 1, 1, 0, 0, 1},
            {1405, 6, 31, 18, 20, 30},
            {1405, 12, 29, 9, 15, 45}
        };

        for (int[] c : cases) {
            Date date = JalaliDateUtils.toDate(c[0], c[1], c[2], c[3], c[4], c[5], TEHRAN);
            String text = JalaliDateUtils.format(date, "yyyy/MM/dd HH:mm:ss", false, TEHRAN);
            try {
                Date parsed = JalaliDateUtils.parse(text, "yyyy/MM/dd HH:mm:ss", TEHRAN);
                Assert.assertEquals("Round trip failed for " + text, date, parsed);
            } catch (ParseException ex) {
                Assert.fail("Round trip failed for " + text + ": " + ex.getMessage());
            }
        }
    }

    @Test
    public void dateFormatBridgeFormatsAndParses() throws Exception {
        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        JalaliDateFormat format = new JalaliDateFormat("yyyy/MM/dd", false, UTC);

        Assert.assertEquals("1405/09/13", format.format(date));
        Assert.assertEquals(date, format.parse("1405/09/13"));
        Assert.assertEquals(date, format.parse("۱۴۰۵/۰۹/۱۳"));
    }

    // ------------------------------------------------------------------
    // Names, week grid and navigation
    // ------------------------------------------------------------------

    @Test
    public void monthAndWeekdayNames() {
        Assert.assertEquals("فروردین", JalaliDateUtils.getMonthNames()[0]);
        Assert.assertEquals("اسفند", JalaliDateUtils.getMonthNames()[11]);
        Assert.assertEquals("شنبه", JalaliDateUtils.getWeekdayNames()[0]);
        Assert.assertEquals("جمعه", JalaliDateUtils.getWeekdayNames()[6]);
    }

    @Test
    public void weekdayColumnStartsOnSaturday() {
        // 2026-12-05 is a Saturday.
        Date saturday = JalaliDateUtils.toDate(1405, 9, 14, 0, 0, 0, UTC);
        Assert.assertEquals(0, JalaliDateUtils.getWeekdayColumn(saturday, UTC));
    }

    @Test
    public void plusMonthsClampsDay() {
        Date date = JalaliDateUtils.toDate(1405, 6, 31, 0, 0, 0, UTC);
        Date next = JalaliDateUtils.plusMonths(date, 1, UTC);
        int[] fields = JalaliDateUtils.toJalaliFields(next, UTC);

        Assert.assertEquals(1405, fields[0]);
        Assert.assertEquals(7, fields[1]);
        Assert.assertEquals(30, fields[2]);
    }

    @Test
    public void plusYearsClampsEsfand() {
        Date date = JalaliDateUtils.toDate(1403, 12, 30, 0, 0, 0, UTC);
        Date next = JalaliDateUtils.plusYears(date, 1, UTC);
        int[] fields = JalaliDateUtils.toJalaliFields(next, UTC);

        Assert.assertEquals(1404, fields[0]);
        Assert.assertEquals(12, fields[1]);
        Assert.assertEquals(29, fields[2]);
    }

    // ------------------------------------------------------------------
    // Digits
    // ------------------------------------------------------------------

    @Test
    public void digitConversion() {
        Assert.assertEquals("1405/09/13", JalaliDateUtils.normalizeDigits("۱۴۰۵/۰۹/۱۳"));
        Assert.assertEquals("1405/09/13", JalaliDateUtils.normalizeDigits("١٤٠٥/٠٩/١٣"));
        Assert.assertEquals("۱۴۰۵/۰۹/۱۳", JalaliDateUtils.toPersianDigits("1405/09/13"));
        Assert.assertEquals("abc", JalaliDateUtils.normalizeDigits("abc"));
    }

    // ------------------------------------------------------------------
    // Time zones
    // ------------------------------------------------------------------

    @Test
    public void tehranTimezoneKeepsLocalFields() {
        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, TEHRAN);
        int[] fields = JalaliDateUtils.toJalaliFields(date, TEHRAN);

        Assert.assertEquals(1405, fields[0]);
        Assert.assertEquals(9, fields[1]);
        Assert.assertEquals(13, fields[2]);
        Assert.assertEquals(0, fields[3]);
        Assert.assertEquals(0, fields[4]);
    }

    @Test
    public void summerDateRoundTrip() {
        Date date = JalaliDateUtils.toDate(1405, 4, 10, 12, 30, 0, TEHRAN);
        int[] fields = JalaliDateUtils.toJalaliFields(date, TEHRAN);

        Assert.assertEquals(1405, fields[0]);
        Assert.assertEquals(4, fields[1]);
        Assert.assertEquals(10, fields[2]);
        Assert.assertEquals(12, fields[3]);
        Assert.assertEquals(30, fields[4]);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static void assertJalali(int gy, int gm, int gd, int jy, int jm, int jd) {
        int[] actual = JalaliDateUtils.toJalali(gy, gm, gd);
        Assert.assertArrayEquals(
                new int[]{jy, jm, jd},
                new int[]{actual[0], actual[1], actual[2]});
    }

    private static void assertGregorian(int jy, int jm, int jd, int gy, int gm, int gd) {
        int[] actual = JalaliDateUtils.toGregorian(jy, jm, jd);
        Assert.assertArrayEquals(
                new int[]{gy, gm, gd},
                new int[]{actual[0], actual[1], actual[2]});
    }

    private static void assertParseFails(String value, String pattern) {
        try {
            JalaliDateUtils.parse(value, pattern, UTC);
            Assert.fail("Expected ParseException for " + value);
        } catch (ParseException expected) {
            // expected
        }
    }
}
