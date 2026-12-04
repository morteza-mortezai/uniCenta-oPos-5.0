package com.unicenta.format;

import com.unicenta.pos.reports.JalaliReportFormatFactory;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class FormatsJalaliTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        Formats.setCalendarTimeZone("UTC");
    }

    @After
    public void tearDown() {
        Formats.setCalendarMode(CalendarMode.GREGORIAN);
        Formats.setCalendarDigits("latin");
        Formats.setPrintDigits("persian");
        Formats.setDatePattern("");
        Formats.setTimePattern("");
        Formats.setDateTimePattern("");
        Formats.setCalendarTimeZone("");
    }

    @Test
    public void jalaliModeFormatsAndParsesThroughFormatsFacade() throws Exception {
        Formats.setCalendarMode("jalali");
        Formats.setCalendarDigits("latin");
        Formats.setDatePattern("yyyy/MM/dd");

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals("1405/09/13", Formats.DATE.formatValue(date));
        Assert.assertEquals(date, Formats.DATE.parseValue("1405/09/13"));
        Assert.assertEquals(date, Formats.DATE.parseValue("۱۴۰۵/۰۹/۱۳"));
    }

    @Test
    public void jalaliModeUsesDefaultPatternsWhenPatternIsEmpty() throws Exception {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setCalendarDigits("latin");
        Formats.setDatePattern(null);
        Formats.setDateTimePattern(null);

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 13, 45, 30, UTC);
        Assert.assertEquals("13 آذر 1405", Formats.DATE.formatValue(date));
        Assert.assertEquals("13 آذر 1405 13:45:30", Formats.TIMESTAMP.formatValue(date));
        Assert.assertEquals(date, Formats.TIMESTAMP.parseValue("13 آذر 1405 13:45:30"));
    }

    @Test
    public void timestampFallsBackToDateWhenTimeIsMissing() throws Exception {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setCalendarDigits("latin");
        Formats.setDateTimePattern("yyyy/MM/dd HH:mm:ss");
        Formats.setDatePattern("yyyy/MM/dd");

        Date expected = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals(expected, Formats.TIMESTAMP.parseValue("1405/09/13"));
    }

    @Test
    public void timeOnlyValuesKeepGregorianAnchor() throws Exception {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setCalendarDigits("persian");
        Formats.setTimePattern("HH:mm:ss");

        Date parsed = (Date) Formats.TIME.parseValue("۱۳:۴۵:۳۰");
        java.util.Calendar calendar = java.util.Calendar.getInstance(UTC);
        calendar.setTime(parsed);

        Assert.assertEquals(1970, calendar.get(java.util.Calendar.YEAR));
        Assert.assertEquals(0, calendar.get(java.util.Calendar.MONTH));
        Assert.assertEquals(1, calendar.get(java.util.Calendar.DAY_OF_MONTH));
        Assert.assertEquals(13, calendar.get(java.util.Calendar.HOUR_OF_DAY));
        Assert.assertEquals(45, calendar.get(java.util.Calendar.MINUTE));
        Assert.assertEquals(30, calendar.get(java.util.Calendar.SECOND));
    }

    @Test
    public void calendarModeParsesConfigValuesTolerantly() {
        Formats.setCalendarMode("  Jalali ");
        Assert.assertEquals(CalendarMode.JALALI, Formats.getCalendarMode());

        Formats.setCalendarMode("unknown");
        Assert.assertEquals(CalendarMode.GREGORIAN, Formats.getCalendarMode());
    }

    @Test
    public void changingDigitsRefreshesExistingPatterns() {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setDatePattern("yyyy/MM/dd");
        Formats.setCalendarDigits("latin");

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals("1405/09/13", Formats.DATE.formatValue(date));

        Formats.setCalendarDigits("persian");
        Assert.assertEquals("۱۴۰۵/۰۹/۱۳", Formats.DATE.formatValue(date));
    }

    @Test
    public void gregorianModeIsUnchanged() {
        Formats.setCalendarMode("gregorian");
        Formats.setDatePattern("yyyy-MM-dd");

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals("2026-12-04", Formats.DATE.formatValue(date));
    }

    @Test
    public void reportFactoryReturnsJalaliFormatInJalaliMode() {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setCalendarDigits("latin");
        Formats.setCalendarTimeZone("UTC");

        JalaliReportFormatFactory factory = new JalaliReportFormatFactory();
        DateFormat format = factory.createDateFormat("yyyy/MM/dd", Locale.ENGLISH, UTC);

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals("1405/09/13", format.format(date));
    }

    @Test
    public void reportFactoryReturnsGregorianFormatInGregorianMode() {
        Formats.setCalendarMode(CalendarMode.GREGORIAN);

        JalaliReportFormatFactory factory = new JalaliReportFormatFactory();
        DateFormat format = factory.createDateFormat("yyyy-MM-dd", Locale.ENGLISH, UTC);

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC);
        Assert.assertEquals("2026-12-04", format.format(date));
    }

    @Test
    public void reportFactoryPreservesJasperDefaultsInGregorianMode() {
        Formats.setCalendarMode(CalendarMode.GREGORIAN);

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 15, 30, 0, UTC);
        DateFormat expected = new net.sf.jasperreports.engine.util.DefaultFormatFactory()
                .createDateFormat("", Locale.ENGLISH, UTC);
        DateFormat actual = new JalaliReportFormatFactory()
                .createDateFormat("", Locale.ENGLISH, UTC);

        Assert.assertEquals(expected.format(date), actual.format(date));
    }

    @Test
    public void reportFactoryUsesJalaliDefaultForEmptyPattern() {
        Formats.setCalendarMode(CalendarMode.JALALI);
        Formats.setCalendarDigits("latin");
        Formats.setCalendarTimeZone("UTC");

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 15, 30, 0, UTC);
        DateFormat format = new JalaliReportFormatFactory()
                .createDateFormat("", Locale.ENGLISH, UTC);

        Assert.assertEquals("1405/09/13 15:30:00", format.format(date));
    }
}
