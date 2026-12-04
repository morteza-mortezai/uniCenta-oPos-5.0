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

/**
 * Calendar used for presentation and user input.
 *
 * <p>Database values and business calculations always stay Gregorian. This enum
 * only controls how dates are shown to and entered by the user.</p>
 */
public enum CalendarMode {

    GREGORIAN,
    JALALI;

    /**
     * Parses a configuration value. Unknown or empty values fall back to
     * {@link #GREGORIAN} so existing installations keep their current behaviour.
     *
     * @param value configuration value, for example {@code "jalali"}
     * @return the matching mode, never {@code null}
     */
    public static CalendarMode fromConfig(String value) {
        if (value == null) {
            return GREGORIAN;
        }
        String normalized = value.trim().toLowerCase();
        if ("jalali".equals(normalized)
                || "persian".equals(normalized)
                || "shamsi".equals(normalized)
                || "solar".equals(normalized)) {
            return JALALI;
        }
        return GREGORIAN;
    }
}
