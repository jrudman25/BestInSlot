package com.bestinslot.client.query;

import java.util.Locale;

public final class StatFormatter {
    private StatFormatter() {
    }

    public static String format(double value) {
        if (value >= Double.MAX_VALUE / 2) {
            return "\u221E";
        }
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
