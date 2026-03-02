package org.haba.habafx.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PeriodUtils {
    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    public static String getCurrentPeriod() {
        return LocalDate.now().format(PERIOD_FORMATTER);
    }

    public static String getPeriod(LocalDate date) {
        return date.format(PERIOD_FORMATTER);
    }

    public static boolean isValidPeriod(String period) {
        try {
            LocalDate.parse(period + "-01", DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static LocalDate getPeriodStartDate(String period) {
        return LocalDate.parse(period + "-01", DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static LocalDate getPeriodEndDate(String period) {
        LocalDate startDate = getPeriodStartDate(period);
        return startDate.withDayOfMonth(startDate.lengthOfMonth());
    }
}


