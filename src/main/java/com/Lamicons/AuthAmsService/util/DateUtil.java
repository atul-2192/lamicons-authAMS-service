package com.Lamicons.AuthAmsService.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@UtilityClass
@Slf4j
public class DateUtil {

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

    /**
     * Parse string to LocalDate
     */
    public static LocalDate parseToLocalDate(String dateString) {
        log.debug("DateUtil :: parseToLocalDate() :: parsing :: date string: {}", dateString);
        try {
            LocalDate result = LocalDate.parse(dateString, DATE_FORMATTER);
            log.debug("DateUtil :: parseToLocalDate() :: completed :: parsed date: {}", result);
            return result;
        } catch (DateTimeParseException e) {
            log.error("DateUtil :: parseToLocalDate() :: parse_failed :: invalid date format: {}", dateString);
            throw new IllegalArgumentException("Invalid date format. Expected: " + DATE_PATTERN);
        }
    }

    /**
     * Parse string to LocalDateTime
     */
    public static LocalDateTime parseToLocalDateTime(String dateTimeString) {
        log.debug("DateUtil :: parseToLocalDateTime() :: parsing :: datetime string: {}", dateTimeString);
        try {
            LocalDateTime result = LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);
            log.debug("DateUtil :: parseToLocalDateTime() :: completed :: parsed datetime: {}", result);
            return result;
        } catch (DateTimeParseException e) {
            log.error("DateUtil :: parseToLocalDateTime() :: parse_failed :: invalid datetime format: {}", dateTimeString);
            throw new IllegalArgumentException("Invalid datetime format. Expected: " + DATE_TIME_PATTERN);
        }
    }

    /**
     * Format LocalDate to string
     */
    public static String formatLocalDate(LocalDate date) {
        if (date == null) {
            log.debug("DateUtil :: formatLocalDate() :: null_input :: returning null");
            return null;
        }
        log.debug("DateUtil :: formatLocalDate() :: formatting :: date: {}", date);
        String result = date.format(DATE_FORMATTER);
        log.debug("DateUtil :: formatLocalDate() :: completed :: formatted string: {}", result);
        return result;
    }

    /**
     * Format LocalDateTime to string
     */
    public static String formatLocalDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            log.debug("DateUtil :: formatLocalDateTime() :: null_input :: returning null");
            return null;
        }
        log.debug("DateUtil :: formatLocalDateTime() :: formatting :: datetime: {}", dateTime);
        String result = dateTime.format(DATE_TIME_FORMATTER);
        log.debug("DateUtil :: formatLocalDateTime() :: completed :: formatted string: {}", result);
        return result;
    }

    /**
     * Get current date
     */
    public static LocalDate getCurrentDate() {
        LocalDate current = LocalDate.now();
        log.debug("DateUtil :: getCurrentDate() :: completed :: current date: {}", current);
        return current;
    }

    /**
     * Get current date time
     */
    public static LocalDateTime getCurrentDateTime() {
        LocalDateTime current = LocalDateTime.now();
        log.debug("DateUtil :: getCurrentDateTime() :: completed :: current datetime: {}", current);
        return current;
    }

    /**
     * Check if date is in the past
     */
    public static boolean isInThePast(LocalDate date) {
        if (date == null) {
            log.debug("DateUtil :: isInThePast() :: null_input :: returning false");
            return false;
        }
        boolean result = date.isBefore(getCurrentDate());
        log.debug("DateUtil :: isInThePast() :: completed :: date: {} is in past: {}", date, result);
        return result;
    }

    /**
     * Check if date is in the future
     */
    public static boolean isInTheFuture(LocalDate date) {
        if (date == null) {
            log.debug("DateUtil :: isInTheFuture() :: null_input :: returning false");
            return false;
        }
        boolean result = date.isAfter(getCurrentDate());
        log.debug("DateUtil :: isInTheFuture() :: completed :: date: {} is in future: {}", date, result);
        return result;
    }
}