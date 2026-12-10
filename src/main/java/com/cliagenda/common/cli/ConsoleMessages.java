package com.cliagenda.common.cli;

public final class ConsoleMessages {
    private static final String RED_BOLD = "\u001B[1;31m";
    private static final String RESET = "\u001B[0m";

    private ConsoleMessages() { }

    public static void printError(String message) {
        System.out.println();
        System.out.println(RED_BOLD + "[ERROR] " + message + RESET);
    }
}
