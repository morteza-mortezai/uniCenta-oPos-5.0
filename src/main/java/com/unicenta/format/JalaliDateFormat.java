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

import java.text.FieldPosition;
import java.text.ParsePosition;
import java.util.Date;
import java.util.TimeZone;

/**
 * A {@link java.text.DateFormat} implementation backed by
 * {@link JalaliDateUtils}.
 *
 * <p>This class exists so that {@link Formats} can keep using the standard
 * {@code DateFormat} API for both display and parsing. All existing callers of
 * {@code Formats.DATE}, {@code Formats.TIMESTAMP}, {@code Formats.TIME} and
 * {@code Formats.HOURMIN} therefore keep working without changes.</p>
 */
public class JalaliDateFormat extends java.text.DateFormat {

    private final String pattern;
    private final boolean persianDigits;
    private TimeZone timeZone;

    /**
     * @param pattern {@link java.text.SimpleDateFormat} compatible pattern
     * @param persianDigits whether to render Persian digits
     * @param timeZone time zone used for local fields, may be {@code null}
     */
    public JalaliDateFormat(String pattern, boolean persianDigits, TimeZone timeZone) {
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern must not be empty");
        }
        this.pattern = pattern;
        this.persianDigits = persianDigits;
        this.timeZone = timeZone == null ? TimeZone.getDefault() : timeZone;
    }

    public String getPattern() {
        return pattern;
    }

    public boolean isPersianDigits() {
        return persianDigits;
    }

    @Override
    public TimeZone getTimeZone() {
        return timeZone;
    }

    @Override
    public void setTimeZone(TimeZone zone) {
        this.timeZone = zone == null ? TimeZone.getDefault() : zone;
    }

    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        if (isTimeOnly()) {
            java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat(pattern, java.util.Locale.US);
            formatter.setTimeZone(timeZone);
            String formatted = formatter.format(date);
            toAppendTo.append(persianDigits
                    ? JalaliDateUtils.toPersianDigits(formatted)
                    : JalaliDateUtils.toLatinDigits(formatted));
        } else {
            toAppendTo.append(JalaliDateUtils.format(date, pattern, persianDigits, timeZone));
        }
        return toAppendTo;
    }

    @Override
    public Date parse(String source, ParsePosition pos) {
        try {
            if (isTimeOnly()) {
                java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat(pattern, java.util.Locale.US);
                formatter.setTimeZone(timeZone);
                formatter.setLenient(false);
                ParsePosition parsedAt = new ParsePosition(0);
                Date parsed = formatter.parse(
                        JalaliDateUtils.normalizeDigits(source), parsedAt);
                if (parsed == null || parsedAt.getIndex() != source.length()) {
                    pos.setErrorIndex(0);
                    return null;
                }
                pos.setIndex(source.length());
                return parsed;
            }
            Date parsed = JalaliDateUtils.parse(source, pattern, timeZone);
            pos.setIndex(source.length());
            return parsed;
        } catch (Exception ex) {
            pos.setErrorIndex(0);
            return null;
        }
    }

    /**
     * @return whether the pattern contains time fields but no date fields
     */
    private boolean isTimeOnly() {
        boolean hasTime = false;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == 'y' || c == 'M' || c == 'd' || c == 'E') {
                return false;
            }
            if (c == 'H' || c == 'h' || c == 'm' || c == 's' || c == 'a') {
                hasTime = true;
            }
        }
        return hasTime;
    }

    @Override
    public Object clone() {
        return super.clone();
    }
}
