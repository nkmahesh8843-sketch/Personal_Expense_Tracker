package com.example.expensetracker.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Date helpers. Dates are stored in SQLite as text "yyyy-MM-dd" so they sort correctly.
 * Contains METHOD OVERLOADING: toStorage(Calendar) and toStorage(int, int, int).
 */
public class DateUtils {
    private static final String STORAGE_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "dd MMM yyyy";

    private DateUtils() { }

    public static String today() {
        return toStorage(Calendar.getInstance());
    }

    public static String daysAgo(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -days);
        return toStorage(calendar);
    }

    public static String toStorage(Calendar calendar) {
        return new SimpleDateFormat(STORAGE_PATTERN, Locale.US).format(calendar.getTime());
    }

    /** month is 0-based (as given by DatePickerDialog). */
    public static String toStorage(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }

    public static Calendar fromStorage(String stored) {
        Calendar calendar = Calendar.getInstance();
        try {
            Date date = new SimpleDateFormat(STORAGE_PATTERN, Locale.US).parse(stored);
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (ParseException e) {
            // keep today's date if the stored text is invalid
        }
        return calendar;
    }

    public static String formatForDisplay(String stored) {
        if (stored == null) {
            return "";
        }
        try {
            Date date = new SimpleDateFormat(STORAGE_PATTERN, Locale.US).parse(stored);
            if (date == null) {
                return stored;
            }
            return new SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault()).format(date);
        } catch (ParseException e) {
            return stored;
        }
    }

    /** "2026-12" - used to filter transactions of one month. */
    public static String monthKey(Calendar calendar) {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(calendar.getTime());
    }

    /** "December 2026" - shown on the Analytics screen. */
    public static String monthLabel(Calendar calendar) {
        return new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.getTime());
    }
}
