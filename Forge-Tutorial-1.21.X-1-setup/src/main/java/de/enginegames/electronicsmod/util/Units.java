package de.enginegames.electronicsmod.util;

import java.util.Locale;

/** Formats physical values with SI prefixes, e.g. 4700 -> "4.7 k". */
public final class Units {
    private static final String[] PREFIX = {"p", "n", "µ", "m", "", "k", "M", "G"};

    private Units() {
    }

    public static String format(double value, String unit) {
        if (Double.isNaN(value)) return "---";
        if (Double.isInfinite(value)) return (value > 0 ? "∞ " : "-∞ ") + unit;
        double abs = Math.abs(value);
        if (abs < 1e-12) return "0 " + unit;
        int exp = (int) Math.floor(Math.log10(abs) / 3.0);
        exp = Math.max(-4, Math.min(3, exp));
        double scaled = value / Math.pow(1000, exp);
        String prefix = PREFIX[exp + 4];
        double as = Math.abs(scaled);
        String num;
        if (as >= 100) num = String.format(Locale.ROOT, "%.0f", scaled);
        else if (as >= 10) num = String.format(Locale.ROOT, "%.1f", scaled);
        else num = String.format(Locale.ROOT, "%.2f", scaled);
        return num + " " + prefix + unit;
    }

    /** Compact formatting for nominal component values: 4700 -> "4.7k". */
    public static String nominal(double value, String unit) {
        double abs = Math.abs(value);
        if (abs < 1e-15) return "0" + unit;
        int exp = (int) Math.floor(Math.log10(abs * 1.0000001) / 3.0);
        exp = Math.max(-4, Math.min(3, exp));
        double scaled = value / Math.pow(1000, exp);
        String num = String.format(Locale.ROOT, "%.3g", scaled);
        if (num.contains(".")) {
            num = num.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return num + " " + PREFIX[exp + 4] + unit;
    }
}
