package ru.playwright.factory.listener;

import java.util.ArrayList;
import java.util.List;

public final class TestLogCollector {

    private static final ThreadLocal<List<String>> LOGS = ThreadLocal.withInitial(ArrayList::new);

    private TestLogCollector() {
    }

    public static void clear() {
        LOGS.get().clear();
    }

    public static void append(String line) {
        LOGS.get().add(line);
    }

    public static String get() {
        return String.join("", LOGS.get());
    }
}
