package com.unicenta.format;

import com.unicenta.data.loader.DataWriteUtils;
import com.unicenta.data.loader.Datas;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * Guards the interaction between the Persian default locale and the
 * presentation/SQL formatters.
 *
 * <p>Iranian users get Persian digits on screen and in reports, but SQL
 * literals and database-facing strings must stay Latin so that MariaDB,
 * MySQL and the other supported databases keep working.</p>
 */
public class IranianDefaultsTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private Locale previousLocale;
    private TimeZone previousTimeZone;

    @Before
    public void setUp() {
        previousLocale = Locale.getDefault();
        previousTimeZone = TimeZone.getDefault();
        Locale.setDefault(new Locale("fa", "IR", ""));
        TimeZone.setDefault(UTC);
        Formats.setCalendarTimeZone("UTC");
    }

    @After
    public void tearDown() {
        Formats.setCalendarMode(CalendarMode.GREGORIAN);
        Formats.setCalendarDigits("persian");
        Formats.setPrintDigits("persian");
        Formats.setDatePattern("");
        Formats.setTimePattern("");
        Formats.setDateTimePattern("");
        Formats.setCalendarTimeZone("");
        Formats.setCurrencyPattern("");
        Locale.setDefault(previousLocale);
        TimeZone.setDefault(previousTimeZone);
    }

    @Test
    public void jalaliDisplayUsesPersianDigitsWithPersianLocale() throws Exception {
        Formats.setCalendarMode("jalali");
        Formats.setCalendarDigits("persian");
        Formats.setDatePattern("yyyy/MM/dd");

        Date date = JalaliDateUtils.toDate(1405, 9, 13, 13, 45, 30, UTC);
        Assert.assertEquals("۱۴۰۵/۰۹/۱۳", Formats.DATE.formatValue(date));
        Assert.assertEquals(JalaliDateUtils.toDate(1405, 9, 13, 0, 0, 0, UTC),
                Formats.DATE.parseValue("1405/09/13"));
    }

    @Test
    public void sqlDateLiteralsStayLatinWithPersianLocale() {
        Date date = JalaliDateUtils.toDate(1405, 9, 13, 13, 45, 30, UTC);

        String sql = DataWriteUtils.getSQLValue(date);
        Assert.assertTrue("SQL literal was " + sql,
                sql.matches("'\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}'"));

        String serialized = Datas.TIMESTAMP.toString(date);
        Assert.assertTrue("Serialized timestamp was " + serialized,
                serialized.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}"));
    }

    @Test
    public void currencyDefaultsToToman() {
        Formats.setCurrencyPattern("");
        String formatted = Formats.CURRENCY.formatValue(1234.0);
        Assert.assertTrue("Currency was " + formatted, formatted.contains("تومان"));
    }

    @Test
    public void gregorianDefaultsUseDayMonthNameYear() throws Exception {
        Formats.setCalendarMode(CalendarMode.GREGORIAN);
        Formats.setDatePattern("dd MMM yyyy");

        // 2026-12-04, formatted explicitly to avoid locale-dependent patterns.
        Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("2026-12-04");
        String formatted = Formats.DATE.formatValue(date);
        Assert.assertTrue("Date was " + formatted, formatted.contains("۲۰۲۶"));
        Assert.assertTrue("Date was " + formatted, formatted.contains("دسامبر"));
    }
}
