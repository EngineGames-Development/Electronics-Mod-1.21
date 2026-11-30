package de.enginegames.electronicsmod.util;

/** Resistor colour code (4 band: digit, digit, multiplier, tolerance gold). */
public final class ResistorColors {
    public static final int[] COLORS = {
            0x1A1A1A, // black
            0x7B4A1E, // brown
            0xD32020, // red
            0xF28C1C, // orange
            0xF2E01C, // yellow
            0x2E9E3A, // green
            0x2950D6, // blue
            0x8A3BC9, // violet
            0x8C8C8C, // grey
            0xF5F5F5, // white
    };
    public static final int GOLD = 0xD4AF37;
    public static final int SILVER = 0xC0C0C0;
    public static final String[] NAMES = {"black", "brown", "red", "orange", "yellow", "green", "blue", "violet", "grey", "white"};

    private ResistorColors() {
    }

    /** Returns the band indices: [digit1, digit2, multiplier] where multiplier may be -1 (gold) / -2 (silver). */
    public static int[] bands(double ohms) {
        if (ohms <= 0) return new int[]{0, 0, 0};
        int exp = (int) Math.floor(Math.log10(ohms * 1.0000001));
        double mantissa = ohms / Math.pow(10, exp - 1); // two significant digits
        int two = (int) Math.round(mantissa);
        if (two >= 100) {
            two /= 10;
            exp++;
        }
        int d1 = two / 10;
        int d2 = two % 10;
        int mult = exp - 1;
        return new int[]{d1, d2, mult};
    }

    public static int bandColor(double ohms, int band) {
        int[] b = bands(ohms);
        if (band < 2) return COLORS[Math.max(0, Math.min(9, b[band]))];
        if (band == 2) {
            int m = b[2];
            if (m == -1) return GOLD;
            if (m <= -2) return SILVER;
            return COLORS[Math.min(9, m)];
        }
        return GOLD;
    }

    public static String bandName(double ohms, int band) {
        int[] b = bands(ohms);
        if (band < 2) return NAMES[Math.max(0, Math.min(9, b[band]))];
        if (band == 2) {
            if (b[2] == -1) return "gold";
            if (b[2] <= -2) return "silver";
            return NAMES[Math.min(9, b[2])];
        }
        return "gold";
    }
}
