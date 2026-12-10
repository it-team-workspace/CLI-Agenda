package com.cliagenda;

import com.cliagenda.common.cli.MainMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new MainMenu(scanner).run();
        }
    }
}
