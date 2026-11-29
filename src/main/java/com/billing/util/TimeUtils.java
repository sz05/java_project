package com.billing.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TimeUtils {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static String now() {
        return LocalDateTime.now().format(FORMAT);
    }

    public static String forFileName() {
        return LocalDateTime.now().format(FILE_FORMAT);
    }

    public static int currentYear() {
        return LocalDate.now().getYear();
    }
}
