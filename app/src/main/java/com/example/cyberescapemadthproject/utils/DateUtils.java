package com.example.cyberescapemadthproject.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility class to handle local device dates and streak calculations.
 */
public class DateUtils {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String TIMESTAMP_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static String getTodayDateString() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    public static String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat(TIMESTAMP_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Calculates streak count based on current local date and last active date.
     * Returns 0 if missed more than 1 day, maintaining or incrementing appropriately.
     */
    public static int calculateNewStreak(String lastActiveDateStr, int currentStreak) {
        if (lastActiveDateStr == null || lastActiveDateStr.trim().isEmpty()) {
            return 1;
        }

        String todayStr = getTodayDateString();
        if (todayStr.equals(lastActiveDateStr)) {
            return Math.max(currentStreak, 1);
        }

        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        try {
            Date lastDate = sdf.parse(lastActiveDateStr);
            Date todayDate = sdf.parse(todayStr);

            if (lastDate != null && todayDate != null) {
                long diffInMillis = todayDate.getTime() - lastDate.getTime();
                long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                if (diffInDays == 1) {
                    return currentStreak + 1;
                } else if (diffInDays > 1) {
                    return 1;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return 1;
    }
}
