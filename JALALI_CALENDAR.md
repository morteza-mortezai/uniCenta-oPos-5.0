# Jalali (Persian) calendar support

This document describes how to enable and configure the Jalali (Solar Hijri)
calendar in uniCenta oPOS.

The database, SQL queries and business calculations always stay Gregorian. Only
dates shown to the user and dates typed by the user are converted.

## Enabling Jalali

Open **Configuration → Locale** and set:

| Setting | Value |
|---|---|
| Calendar | `jalali` |
| Calendar Digits | `persian` or `latin` |

Save the configuration and restart the application.

## Defaults

For a new configuration the defaults are already Persian/Jalali:

```properties
user.language=fa
user.country=IR
format.calendar=jalali
format.calendar.digits=persian
format.calendar.timezone=Asia/Tehran
format.currency=# تومان
format.date=dd MMM yyyy
format.time=HH:mm:ss
format.datetime=dd MMM yyyy HH:mm:ss
```

The same settings can be written directly in the POS configuration file:

```properties
format.calendar=jalali
format.calendar.digits=persian
format.calendar.timezone=Asia/Tehran
```

Optional printer digit fallback:

```properties
# Keep Persian digits on screen but send Latin digits to the receipt printer.
format.print.digits=latin
```

The **Configuration → Locale** screen offers these choices:

- Date: `dd MMM yyyy` (default), `yyyy/MM/dd`, `dd/MM/yyyy`, `MM/dd/yyyy`,
  `yyyy-MM-dd`, `dd-MM-yyyy`, `dd.MM.yyyy`
- Time: `HH:mm:ss` (default), `HH:mm`, `hh:mm:ss a`, `h:mm:ss a`
- Date/time: the date choices above combined with `HH:mm:ss`
- Currency: `# تومان` and `#,##0 تومان` are available, and the field is
  editable for other patterns.

Any other pattern can still be entered directly in the configuration file.

### Switching back to Gregorian

Set `format.calendar=gregorian` in **Configuration → Locale** (or in the
configuration file) to use the Gregorian calendar again. Reports in Gregorian
mode keep using JasperReports' own `DefaultFormatFactory`, including its
handling of empty patterns and standard style names.

### Date formats accepted on input

The Jalali parser accepts:

- `yyyy/MM/dd`
- `yyyy-MM-dd`
- `yyyy/MM/dd HH:mm:ss`
- time-only values such as `HH:mm:ss`

Persian digits (`۱۴۰۵/۰۹/۱۳`), Arabic-Indic digits (`١٤٠٥/٠٩/١٣`) and Latin
digits (`1405/09/13`) are all accepted. Invalid dates such as `1404/12/30`,
`1405/13/01` or `1405/09/31` are rejected.

## What changed

- `com.unicenta.format.JalaliDateUtils` — conversion, formatting, parsing,
  leap years, month lengths, Persian/Latin digits and Jalali month navigation.
- `com.unicenta.format.JalaliDateFormat` — a `java.text.DateFormat` bridge so
  the existing `Formats.DATE`, `Formats.TIMESTAMP`, `Formats.TIME` and
  `Formats.HOURMIN` facade keeps working unchanged.
- `com.unicenta.format.Formats` — switchable calendar mode, digit style,
  time zone and printer digit fallback.
- `com.unicenta.format.CalendarMode` — `gregorian` / `jalali`.
- `com.unicenta.pos.config.JPanelConfigLocale` — Calendar and Calendar Digits
  settings in the Locale configuration panel.
- `com.unicenta.pos.forms.StartPOS` — reads the new configuration keys.
- `com.unicenta.beans.JCalendarPanel` — real Jalali month grid, Saturday-first
  week, Jalali month/year navigation and Persian weekday/month names.
- `com.unicenta.beans.JTimePanel` — Persian time digits when configured.
- Customer, supplier, voucher, ticket-header, payment-reprint and receipt date
  displays now go through `Formats`.
- `com.unicenta.pos.reports.JalaliReportFormatFactory` — JasperReports date
  pattern factory. All `.jrxml` reports use it, so existing `pattern=`
  attributes render Jalali dates without editing every report expression.
- `pom.xml` — ICU4J is declared explicitly (it was already present
  transitively through JasperReports).
- `pos_messages.properties` and `pos_messages_fa.properties` — labels for the
  new configuration fields.

## Limitations

1. **PDF report fonts.** Reports currently use `SansSerif` and
   `pdfEncoding="Cp1252"`. Persian glyphs and Persian digits cannot be encoded
   in Cp1252. On-screen reports work, but PDF export needs an embedded Unicode
   font (for example Vazirmatn or IRANSans) and `Identity-H` encoding. Until
   that font work is done, use `format.calendar.digits=latin` for PDF output.
2. **Receipt printers.** ESC/POS printers usually have no Persian code page and
   no bidi support. Jalali dates print correctly with Latin digits when
   `format.print.digits=latin` is set. Persian letters in product names still
   depend on printer support; otherwise the text must be rendered as an image
   with a Persian font.
3. **ICU4J time zone data.** ICU4J 57.1 has old time zone data. Conversion
   therefore uses UTC internally and applies the JVM time zone in a second
   step, so Iran's time zone/DST changes come from the JVM, not from ICU.
4. **Date-only end dates.** Existing behaviour is preserved: a date-only end
   value means midnight, not the end of the day. Change this only after an
   explicit product decision.

## Tests

Jalali coverage is in:

- `src/test/java/com/unicenta/format/JalaliDateUtilsTest.java`
- `src/test/java/com/unicenta/format/FormatsJalaliTest.java`

They cover known Gregorian/Jalali conversions, leap years 1400–1410, month
lengths, Nowruz boundaries, invalid dates, Persian/Arabic-Indic/Latin digits,
round-trips, Tehran summer/winter time, `Formats` integration and report format
factory behaviour.

Run them with:

```bash
mvn -o -Dmaven.legacyLocalRepo=true -Dtest=JalaliDateUtilsTest,FormatsJalaliTest test
```

On Java 21, Mockito's bundled Byte Buddy needs the experimental flag for the
older test classes:

```bash
mvn -o -Dmaven.legacyLocalRepo=true -Dnet.bytebuddy.experimental=true test
```

With that flag the full suite passes (420 tests). Without it, 17 pre-existing
Mockito/Byte Buddy errors appear in `StaticSentenceTest` and
`RestaurantDBUtilsTest`; they are unrelated to this change.
