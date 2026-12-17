package com.cliagenda.common.cli;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class ConsoleReader {
    public static final String CLEAR_VALUE = "-";

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

    private final Scanner scanner;

    public ConsoleReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            Integer value = parseInt(line);
            if (value != null) {
                return value;
            }

            System.out.println("Please enter a whole number.");
        }
    }

    public Integer readOptionalInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return null;
            }

            Integer value = parseInt(line);
            if (value != null) {
                return value;
            }

            System.out.println("Please enter a whole number or press Enter to skip.");
        }
    }

    public String readText(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    public String readOptionalText(String prompt) {
        String line = readLine(prompt);
        if (line.isEmpty()) {
            return null;
        }

        return line;
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt + " (yyyy-MM-dd)");
            LocalDate date = parseDate(line);
            if (date != null) {
                return date;
            }

            System.out.println("Invalid date. Use the format yyyy-MM-dd.");
        }
    }

    public LocalDate readOptionalDate(String prompt) {
        while (true) {
            String line = readLine(prompt + " (yyyy-MM-dd, Enter to skip)");
            if (line.isEmpty()) {
                return null;
            }

            LocalDate date = parseDate(line);
            if (date != null) {
                return date;
            }

            System.out.println("Invalid date. Use the format yyyy-MM-dd.");
        }
    }

    public LocalDateTime readDateTime(String prompt) {
        while (true) {
            String line = readLine(prompt + " (" + DATE_TIME_PATTERN + ")");
            LocalDateTime dateTime = parseDateTime(line);
            if (dateTime != null) {
                return dateTime;
            }

            System.out.println("Invalid date and time. Use the format " + DATE_TIME_PATTERN + ".");
        }
    }

    public LocalDateTime readOptionalDateTime(String prompt) {
        while (true) {
            String line = readLine(prompt + " (" + DATE_TIME_PATTERN + ", Enter to skip)");
            if (line.isEmpty()) {
                return null;
            }

            LocalDateTime dateTime = parseDateTime(line);
            if (dateTime != null) {
                return dateTime;
            }

            System.out.println("Invalid date and time. Use the format " + DATE_TIME_PATTERN + ".");
        }
    }

    public int readOption(String prompt, String[] options) {
        printOptions(options);
        while (true) {
            String line = readLine(prompt);
            int index = toOptionIndex(line, options);
            if (index != -1) {
                return index;
            }

            System.out.println("Invalid option. Enter a number from 1 to " + options.length + ".");
        }
    }

    public int readOptionalOption(String prompt, String[] options) {
        printOptions(options);
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return -1;
            }

            int index = toOptionIndex(line, options);
            if (index != -1) {
                return index;
            }

            System.out.println("Invalid option. Enter a number from 1 to " + options.length + ".");
        }
    }

    public int readOptionOrKeep(String prompt, String[] options, int current) {
        printOptions(options);
        while (true) {
            String line = readLine(prompt + " [" + options[current] + "]");
            if (line.isEmpty()) {
                return current;
            }

            int index = toOptionIndex(line, options);
            if (index != -1) {
                return index;
            }

            System.out.println("Invalid option. Enter a number from 1 to " + options.length + ".");
        }
    }

    public String readTextOrKeep(String prompt, String current) {
        String line = readLine(prompt + " [" + current + "]");
        if (line.isEmpty()) {
            return current;
        }

        return line;
    }

    public String readOptionalTextOrKeep(String prompt, String current) {
        String line = readLine(prompt + " [" + show(current) + "]" + keepOrClearHint());
        if (line.isEmpty()) {
            return current;
        }

        if (line.equals(CLEAR_VALUE)) {
            return null;
        }

        return line;
    }

    public Integer readOptionalIntOrKeep(String prompt, Integer current) {
        while (true) {
            String line = readLine(prompt + " [" + show(current) + "]" + keepOrClearHint());
            if (line.isEmpty()) {
                return current;
            }

            if (line.equals(CLEAR_VALUE)) {
                return null;
            }

            Integer value = parseInt(line);
            if (value != null) {
                return value;
            }

            System.out.println("Invalid value, try again.");
        }
    }

    public LocalDate readOptionalDateOrKeep(String prompt, LocalDate current) {
        while (true) {
            String line = readLine(prompt + " (yyyy-MM-dd) [" + show(current) + "]" + keepOrClearHint());
            if (line.isEmpty()) {
                return current;
            }

            if (line.equals(CLEAR_VALUE)) {
                return null;
            }

            LocalDate date = parseDate(line);
            if (date != null) {
                return date;
            }

            System.out.println("Invalid value, try again.");
        }
    }

    public LocalDateTime readDateTimeOrKeep(String prompt, LocalDateTime current) {
        while (true) {
            String line = readLine(prompt + " (" + DATE_TIME_PATTERN + ") [" + current.format(DATE_TIME_FORMAT) + "]");
            if (line.isEmpty()) {
                return current;
            }

            LocalDateTime dateTime = parseDateTime(line);
            if (dateTime != null) {
                return dateTime;
            }
            System.out.println("Invalid value, try again.");
        }
    }

    public LocalDateTime readOptionalDateTimeOrKeep(String prompt, LocalDateTime current) {
        String shown = current == null ? show(null) : current.format(DATE_TIME_FORMAT);

        while (true) {
            String line = readLine(prompt + " (" + DATE_TIME_PATTERN + ") [" + shown + "]" + keepOrClearHint());
            if (line.isEmpty()) {
                return current;
            }
            if (line.equals(CLEAR_VALUE)) {
                return null;
            }
            LocalDateTime dateTime = parseDateTime(line);
            if (dateTime != null) {
                return dateTime;
            }
            System.out.println("Invalid value, try again.");
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String line = readLine(prompt + " (y/n)").toLowerCase();
            if (line.equals("y")) {
                return true;
            } else if (line.equals("n")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt + ": ");
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No more console input available");
        }

        return scanner.nextLine().strip();
    }

    private void printOptions(String[] options) {
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
    }

    private int toOptionIndex(String line, String[] options) {
        Integer number = parseInt(line);
        if (number == null || number < 1 || number > options.length) {
            return -1;
        }
        return number - 1;
    }

    private String show(Object value) {
        if (value == null) {
            return "empty";
        }
        return value.toString();
    }

    private String keepOrClearHint() {
        return " (Enter keeps, '" + CLEAR_VALUE + "' clears)";
    }

    private Integer parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String text) {
        try {
            return LocalDateTime.parse(text, DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String tooEarlyMessage(LocalDate earliest) {
        return "The date cannot be earlier than " + earliest + ".";
    }

    public LocalDateTime readOptionalDateTimeAfterOrKeep(String prompt, LocalDateTime current,
                                                         LocalDateTime lowerBound) {
        while (true) {
            LocalDateTime dateTime = readOptionalDateTimeOrKeep(prompt, current);
            if (dateTime == null || dateTime.isAfter(lowerBound)) {
                return dateTime;
            }

            System.out.println(notLaterMessage(lowerBound));
        }
    }

    private String tooEarlyMessage(LocalDateTime earliest) {
        return "The date and time cannot be earlier than " + earliest.format(DATE_TIME_FORMAT) + ".";
    }

    private String notLaterMessage(LocalDateTime lowerBound) {
        return "The date and time must be later than " + lowerBound.format(DATE_TIME_FORMAT) + ".";
    }

    public LocalDateTime readDateTimeOrKeep(String prompt, LocalDateTime current, LocalDateTime earliest) {
        while (true) {
            LocalDateTime dateTime = readDateTimeOrKeep(prompt, current);
            if (dateTime.equals(current) || !dateTime.isBefore(earliest)) {
                return dateTime;
            }

            System.out.println(tooEarlyMessage(earliest));
        }
    }

    public LocalDate readOptionalDateOrKeep(String prompt, LocalDate current, LocalDate earliest) {
        while (true) {
            LocalDate date = readOptionalDateOrKeep(prompt, current);
            if (date == null || date.equals(current) || !date.isBefore(earliest)) {
                return date;
            }

            System.out.println(tooEarlyMessage(earliest));
        }
    }

    public LocalDateTime readDateTime(String prompt, LocalDateTime earliest) {
        while (true) {
            LocalDateTime dateTime = readDateTime(prompt);
            if (!dateTime.isBefore(earliest)) {
                return dateTime;
            }

            System.out.println(tooEarlyMessage(earliest));
        }
    }

    public LocalDateTime readOptionalDateTimeAfter(String prompt, LocalDateTime lowerBound) {
        while (true) {
            LocalDateTime dateTime = readOptionalDateTime(prompt);
            if (dateTime == null || dateTime.isAfter(lowerBound)) {
                return dateTime;
            }

            System.out.println(notLaterMessage(lowerBound));
        }
    }

    public LocalDate readOptionalDate(String prompt, LocalDate earliest) {
        while (true) {
            LocalDate date = readOptionalDate(prompt);
            if (date == null || !date.isBefore(earliest)) {
                return date;
            }

            System.out.println(tooEarlyMessage(earliest));
        }
    }
}
