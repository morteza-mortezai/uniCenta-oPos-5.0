//    uniCenta oPOS  - Touch Friendly Point Of Sale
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

import java.text.*;
import com.unicenta.basic.BasicException;
import java.util.Date;
import java.util.TimeZone;

/**
 *
 * @author JG uniCenta
 */
public abstract class Formats {
    
    public final static Formats NULL = new FormatsNULL();
    public final static Formats INT = new FormatsINT();
    public final static Formats STRING = new FormatsSTRING();
    public final static Formats DOUBLE = new FormatsDOUBLE();
    public final static Formats CURRENCY = new FormatsCURRENCY();
    public final static Formats PERCENT = new FormatsPERCENT();
    public final static Formats BOOLEAN = new FormatsBOOLEAN();
    public final static Formats TIMESTAMP = new FormatsTIMESTAMP();
    public final static Formats DATE = new FormatsDATE();
    public final static Formats TIME = new FormatsTIME();
    public final static Formats BYTEA = new FormatsBYTEA();
    public final static Formats HOURMIN = new FormatsHOURMIN();
    public final static Formats SIMPLEDATE = new FormatsSIMPLEDATE();
    
    private static NumberFormat m_integerformat = NumberFormat.getIntegerInstance();
    private static NumberFormat m_doubleformat = NumberFormat.getNumberInstance();
    private static NumberFormat m_currencyformat = NumberFormat.getCurrencyInstance();
    private static NumberFormat m_percentformat = new DecimalFormat("#,##0.##%");
    private static DateFormat m_dateformat = DateFormat.getDateInstance();
    private static DateFormat m_timeformat = DateFormat.getTimeInstance();
    private static DateFormat m_datetimeformat = DateFormat.getDateTimeInstance();
   
    private static final DateFormat m_hourminformat = new SimpleDateFormat("H:mm:ss");
    private static final DateFormat m_simpledate = new SimpleDateFormat("dd-MM-yyyy");

    private static CalendarMode m_calendarMode = CalendarMode.GREGORIAN;
    private static boolean m_persianDigits = true;
    private static boolean m_printPersianDigits = true;
    private static TimeZone m_calendarTimeZone = TimeZone.getDefault();
    private static String m_datePattern;
    private static String m_timePattern;
    private static String m_datetimePattern;
    /** Creates a new instance of Formats */

    
    protected Formats() {
    }
    
    /**
     *
     * @return
     */
    public static int getCurrencyDecimals() {

        return m_currencyformat.getMaximumFractionDigits();
    }
    
    /**
     *
     * @param value
     * @return
     */
    public String formatValue(Object value) {
        if (value == null) {
            return "";
        } else {
        return formatValueInt(value);
        }
    }
    
    /**
     *
     * @param value
     * @param defvalue
     * @return
     * @throws BasicException
     */
    public Object parseValue(String value, Object defvalue) throws BasicException {
        if (value == null || "".equals(value)) {
            return defvalue;
        } else {
            try {
                return parseValueInt(value);
            } catch (ParseException e) {
                throw new BasicException(e.getMessage(), e);
            }
        }  
    }
    
    /**
     *
     * @param value
     * @return
     * @throws BasicException
     */
    public Object parseValue(String value) throws BasicException {
        return parseValue(value, null);
    }

    /**
     *
     * @param pattern
     */
    public static void setIntegerPattern(String pattern) {
        if (pattern == null || pattern.equals("")) {
            m_integerformat = NumberFormat.getIntegerInstance();
        } else {
            m_integerformat = new DecimalFormat(pattern);
        }
    }

    /**
     *
     * @param pattern
     */
    public static void setDoublePattern(String pattern) {
        if (pattern == null || pattern.equals("")) {
            m_doubleformat = NumberFormat.getNumberInstance();
        } else {
            m_doubleformat = new DecimalFormat(pattern);
        }
    }

    /**
     *
     * @param pattern
     */
    public static void setCurrencyPattern(String pattern) {
        if (pattern == null || pattern.equals("")) {
            m_currencyformat = new DecimalFormat("# تومان");
        } else {
            m_currencyformat = new DecimalFormat(pattern);
        }
    }    

    /**
     *
     * @param pattern
     */
    public static void setPercentPattern(String pattern) {
        if (pattern == null || pattern.equals("")) {
            m_percentformat = new DecimalFormat("#,##0.##%");
        } else {
            m_percentformat = new DecimalFormat(pattern);
        }
    }

    /**
     * Sets the presentation calendar. Unknown or empty values keep the
     * Gregorian calendar; the shipped configuration defaults to Jalali.
     *
     * @param mode {@code "gregorian"} or {@code "jalali"}
     */
    public static void setCalendarMode(String mode) {
        m_calendarMode = CalendarMode.fromConfig(mode);
        refreshDateFormats();
    }

    /**
     * Sets the presentation calendar.
     *
     * @param mode calendar mode, {@code null} means Gregorian
     */
    public static void setCalendarMode(CalendarMode mode) {
        m_calendarMode = mode == null ? CalendarMode.GREGORIAN : mode;
        refreshDateFormats();
    }

    private static void refreshDateFormats() {
        setDatePattern(m_datePattern);
        setTimePattern(m_timePattern);
        setDateTimePattern(m_datetimePattern);
    }

    /**
     * @return the current presentation calendar
     */
    public static CalendarMode getCalendarMode() {
        return m_calendarMode;
    }

    /**
     * Selects Persian or Latin digits for Jalali output. Parsing always accepts
     * both styles.
     *
     * @param digits {@code "persian"} or {@code "latin"}; empty means Persian
     */
    public static void setCalendarDigits(String digits) {
        m_persianDigits = digits == null
                || digits.trim().isEmpty()
                || "persian".equalsIgnoreCase(digits.trim());
        refreshDateFormats();
    }

    /**
     * @return whether Jalali output uses Persian digits
     */
    public static boolean isPersianDigits() {
        return m_persianDigits;
    }

    /**
     * Selects Persian or Latin digits for printed output. This is separate from
     * the on-screen digits because many ESC/POS printers cannot render Persian
     * digits.
     *
     * @param digits {@code "persian"} or {@code "latin"}; empty means Persian
     */
    public static void setPrintDigits(String digits) {
        m_printPersianDigits = digits == null
                || digits.trim().isEmpty()
                || "persian".equalsIgnoreCase(digits.trim());
    }

    /**
     * @return whether printed output keeps Persian digits
     */
    public static boolean isPrintPersianDigits() {
        return m_printPersianDigits;
    }

    /**
     * Sets the time zone used for Jalali presentation and parsing.
     *
     * @param timeZoneId a time zone id such as {@code Asia/Tehran}; empty means
     *                   the JVM default
     */
    public static void setCalendarTimeZone(String timeZoneId) {
        if (timeZoneId == null || timeZoneId.trim().isEmpty()) {
            m_calendarTimeZone = TimeZone.getDefault();
        } else {
            m_calendarTimeZone = TimeZone.getTimeZone(timeZoneId.trim());
        }
        refreshDateFormats();
    }

    /**
     * @return the time zone used for Jalali presentation and parsing
     */
    public static TimeZone getCalendarTimeZone() {
        return m_calendarTimeZone;
    }

    /**
     *
     * @param pattern
     */
    public static void setDatePattern(String pattern) {
        m_datePattern = pattern;
        if (m_calendarMode == CalendarMode.JALALI) {
            m_dateformat = new JalaliDateFormat(
                    defaultPattern(pattern, "dd MMM yyyy"),
                    m_persianDigits,
                    m_calendarTimeZone);
        } else if (pattern == null || pattern.equals("")) {
            m_dateformat = new SimpleDateFormat("dd MMM yyyy");
        } else {
            m_dateformat = new SimpleDateFormat(pattern);
        }
    }
    
    /**
     *
     * @param pattern
     */
    public static void setTimePattern(String pattern) {
        m_timePattern = pattern;
        if (m_calendarMode == CalendarMode.JALALI) {
            m_timeformat = new JalaliDateFormat(
                    defaultPattern(pattern, "HH:mm:ss"),
                    m_persianDigits,
                    m_calendarTimeZone);
        } else if (pattern == null || pattern.equals("")) {
            m_timeformat = new SimpleDateFormat("HH:mm:ss");
        } else {
            m_timeformat = new SimpleDateFormat(pattern);
        }
    }
    
    /**
     *
     * @param pattern
     */
    public static void setDateTimePattern(String pattern) {
        m_datetimePattern = pattern;
        if (m_calendarMode == CalendarMode.JALALI) {
            m_datetimeformat = new JalaliDateFormat(
                    defaultPattern(pattern, "dd MMM yyyy HH:mm:ss"),
                    m_persianDigits,
                    m_calendarTimeZone);
        } else if (pattern == null || pattern.equals("")) {
            m_datetimeformat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");
        } else {
            m_datetimeformat = new SimpleDateFormat(pattern);
        }
    }

    private static String defaultPattern(String pattern, String fallback) {
        return pattern == null || pattern.trim().isEmpty() ? fallback : pattern;
    }
    
    /**
     *
     * @param value
     * @return
     */
    protected abstract String formatValueInt(Object value);

    /**
     *
     * @param value
     * @return
     * @throws ParseException
     */
    protected abstract Object parseValueInt(String value) throws ParseException;

    /**
     *
     * @return
     */
    public abstract int getAlignment();

    private static final class FormatsNULL extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return null;
        }       
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return null;
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.LEFT;
        }
    }
    private static final class FormatsINT extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_integerformat.format(((Number) value).longValue());
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return m_integerformat.parse(value).intValue();
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.RIGHT;
        }
    }
    private static final class FormatsSTRING extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return (String) value;
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return value;
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.LEFT;
        }
    }    
    private static final class FormatsDOUBLE extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_doubleformat.format(DoubleUtils.fixDecimals((Number) value)); // quickfix for 3838
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return m_doubleformat.parse(value).doubleValue();
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.RIGHT;
        }
    }    
    private static final class FormatsPERCENT extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_percentformat.format(DoubleUtils.fixDecimals((Number) value)); // quickfix for 3838
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            try {
                return m_percentformat.parse(value).doubleValue();
            } catch (ParseException e) {
                // Segunda oportunidad como numero normalito
                return m_doubleformat.parse(value).doubleValue() / 100;
            }
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.RIGHT;
        }
    }  
    private static final class FormatsCURRENCY extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_currencyformat.format(DoubleUtils.fixDecimals((Number) value)); // quickfix for 3838
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            try {
                return m_currencyformat.parse(value).doubleValue();
            } catch (ParseException e) {
                // Segunda oportunidad como numero normalito
                return m_doubleformat.parse(value).doubleValue();
            }
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.RIGHT;
        }
    }  
    private static final class FormatsBOOLEAN extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return ((Boolean) value).toString();
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return Boolean.valueOf(value);
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.CENTER;
        }
    }    
    private static final class FormatsTIMESTAMP extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_datetimeformat.format((Date) value);
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            try {
                return m_datetimeformat.parse(value);
            } catch (ParseException e) {
                // segunda oportunidad como fecha normalita
                return m_dateformat.parse(value);
            }
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.CENTER;
        }
    }
    private static final class FormatsDATE extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_dateformat.format((Date) value);
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return m_dateformat.parse(value);
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.CENTER;
        }
    }  
    private static final class FormatsTIME extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            return m_timeformat.format((Date) value);
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            return m_timeformat.parse(value);
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.CENTER;
        }
    }    
    private static final class FormatsBYTEA extends Formats {       
        @Override
        protected String formatValueInt(Object value) {
            try {
                return new String((byte[]) value, "UTF-8");
            } catch (java.io.UnsupportedEncodingException eu) {
                return "";
            }
        }   
        @Override
        protected Object parseValueInt(String value) throws ParseException {
            try {
               return value.getBytes("UTF-8");
            } catch (java.io.UnsupportedEncodingException eu) {
               return new byte[0];
            }
        }
        @Override
        public int getAlignment() {
            return javax.swing.SwingConstants.LEADING;
        }
    }     
		     private static final class FormatsHOURMIN extends Formats {
                         @Override
	protected String formatValueInt(Object value) {
        String formatted = m_hourminformat.format(value);
        return m_calendarMode == CalendarMode.JALALI && m_persianDigits
                ? JalaliDateUtils.toPersianDigits(formatted)
                : formatted;
}
                         @Override
	protected Date parseValueInt(String value) throws ParseException {
	 return m_hourminformat.parse(JalaliDateUtils.normalizeDigits(value));
	 }
                         @Override
                         public int getAlignment() {

             return javax.swing.SwingConstants.CENTER;

         }

     }

/** Added; Thanks  TSirwani 3 Mar 11 */
         private static final class FormatsSIMPLEDATE extends Formats {

             @Override
         protected String formatValueInt(Object value) {

             if (m_calendarMode == CalendarMode.JALALI) {
                 return JalaliDateUtils.format((Date) value, "dd-MM-yyyy",
                         m_persianDigits, m_calendarTimeZone);
             }
             return m_simpledate.format(value);

 }

             @Override
         protected Date parseValueInt(String value) throws ParseException {

             if (m_calendarMode == CalendarMode.JALALI) {
                 return JalaliDateUtils.parse(value, "dd-MM-yyyy", m_calendarTimeZone);
             }
             return m_simpledate.parse(value);

         }

             @Override
         public int getAlignment() {

             return javax.swing.SwingConstants.CENTER;

         }

     }
}
