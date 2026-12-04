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

package com.unicenta.pos.reports;

import com.unicenta.format.CalendarMode;
import com.unicenta.format.Formats;
import com.unicenta.format.JalaliDateFormat;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.TimeZone;
import net.sf.jasperreports.engine.util.DefaultFormatFactory;
import net.sf.jasperreports.engine.util.FormatFactory;

/**
 * JasperReports format factory that routes date patterns through the configured
 * presentation calendar.
 *
 * <p>Reports are compiled from {@code .jrxml} at runtime. When a text field has
 * a {@code pattern} attribute, JasperReports asks this factory for a
 * {@link DateFormat}. In Jalali mode we return a {@link JalaliDateFormat}, so
 * existing report patterns render Jalali dates without changing every
 * expression. In Gregorian mode the standard JasperReports factory is used,
 * keeping current behaviour exactly the same.</p>
 */
public class JalaliReportFormatFactory implements FormatFactory {

    private static final String JALALI_DATETIME = "yyyy/MM/dd HH:mm:ss";

    private static final FormatFactory GREGORIAN = new DefaultFormatFactory();

    @Override
    public DateFormat createDateFormat(String pattern, Locale locale, TimeZone timeZone) {
        if (Formats.getCalendarMode() != CalendarMode.JALALI) {
            return GREGORIAN.createDateFormat(pattern, locale, timeZone);
        }

        if (pattern != null && "hide".equalsIgnoreCase(pattern.trim())) {
            // Hidden date fields must stay hidden in Jalali mode too.
            return GREGORIAN.createDateFormat(pattern, locale, timeZone);
        }

        TimeZone effectiveTimeZone = timeZone == null
                ? Formats.getCalendarTimeZone() : timeZone;

        return new JalaliDateFormat(
                jalaliPattern(pattern, locale, effectiveTimeZone),
                Formats.isPersianDigits(), effectiveTimeZone);
    }

    /**
     * Translates JasperReports standard pattern names to Jalali patterns and
     * falls back to the Iranian default when no pattern is supplied.
     */
    private static String jalaliPattern(String pattern, Locale locale, TimeZone timeZone) {
        if (pattern == null || pattern.trim().isEmpty()) {
            return JALALI_DATETIME;
        }

        String value = pattern.trim();
        if ("default".equalsIgnoreCase(value)
                || "medium".equalsIgnoreCase(value)) {
            return "yyyy/MM/dd HH:mm:ss";
        }
        if ("short".equalsIgnoreCase(value)) {
            return "yy/MM/dd HH:mm";
        }
        if ("long".equalsIgnoreCase(value)
                || "full".equalsIgnoreCase(value)) {
            return "EEEE d MMMM yyyy HH:mm:ss";
        }
        if ("hide".equalsIgnoreCase(value)) {
            return "";
        }
        if (value.indexOf(',') >= 0) {
            String[] parts = value.split(",", 2);
            return jalaliPattern(parts[0], locale, timeZone)
                    + " " + jalaliPattern(parts[1], locale, timeZone);
        }
        return value;
    }

    @Override
    public NumberFormat createNumberFormat(String pattern, Locale locale) {
        return GREGORIAN.createNumberFormat(pattern, locale);
    }
}
