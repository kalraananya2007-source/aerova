package com.aerova.util;

import java.util.Scanner;

/** Shared console scanner so menu classes do not compete for System.in. */
public final class ConsoleInput {
    public static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }
}
