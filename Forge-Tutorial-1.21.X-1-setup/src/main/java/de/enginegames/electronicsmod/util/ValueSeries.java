package de.enginegames.electronicsmod.util;

import java.util.ArrayList;
import java.util.List;

/** A list of standard component values (e.g. E12 resistor series) with navigation helpers. */
public final class ValueSeries {
    private static final double[] E12 = {1.0, 1.2, 1.5, 1.8, 2.2, 2.7, 3.3, 3.9, 4.7, 5.6, 6.8, 8.2};
    private static final double[] E6 = {1.0, 1.5, 2.2, 3.3, 4.7, 6.8};
    private static final double[] E3 = {1.0, 2.2, 4.7};

    public static final ValueSeries RESISTOR = decades(E12, 0, 7, "Ω", 1000);
    public static final ValueSeries CAPACITOR = decades(E6, -9, -2, "F", 100e-6);
    public static final ValueSeries POTENTIOMETER = decades(E3, 2, 7, "Ω", 10_000);
    public static final ValueSeries ZENER = new ValueSeries(new double[]{2.7, 3.3, 3.9, 4.7, 5.1, 5.6, 6.2, 6.8, 8.2, 9.1, 10, 12, 15}, 4, "V", 5.1);
    public static final ValueSeries INDUCTOR = decades(E6, -3, 1, "H", 1.0);
    public static final ValueSeries FUSE = new ValueSeries(new double[]{0.05, 0.1, 0.25, 0.5, 1, 2, 5, 10}, 2, "A", 1);

    private final double[] values;
    private final int perDecade;
    private final String unit;
    private final double defaultValue;

    private ValueSeries(double[] values, int perDecade, String unit, double defaultValue) {
        this.values = values;
        this.perDecade = perDecade;
        this.unit = unit;
        this.defaultValue = defaultValue;
    }

    private static ValueSeries decades(double[] base, int fromExp, int toExpInclusive, String unit, double def) {
        List<Double> list = new ArrayList<>();
        for (int e = fromExp; e < toExpInclusive; e++) {
            for (double b : base) list.add(round(b * Math.pow(10, e)));
        }
        list.add(round(Math.pow(10, toExpInclusive)));
        double[] arr = list.stream().mapToDouble(Double::doubleValue).toArray();
        return new ValueSeries(arr, base.length, unit, def);
    }

    private static double round(double v) {
        double mag = Math.pow(10, Math.floor(Math.log10(v)) - 3);
        return Math.round(v / mag) * mag;
    }

    public String unit() {
        return unit;
    }

    public double defaultValue() {
        return defaultValue;
    }

    public int size() {
        return values.length;
    }

    public double min() {
        return values[0];
    }

    public double max() {
        return values[values.length - 1];
    }

    /** Clamps a value into the series range; non-finite values become the default. */
    public double clamp(double v) {
        if (!Double.isFinite(v)) return defaultValue;
        return Math.max(min(), Math.min(max(), v));
    }

    public double get(int i) {
        return values[Math.max(0, Math.min(values.length - 1, i))];
    }

    public int indexOf(double value) {
        int best = 0;
        double bestDiff = Double.MAX_VALUE;
        for (int i = 0; i < values.length; i++) {
            double d = Math.abs(Math.log(values[i]) - Math.log(Math.max(value, 1e-15)));
            if (d < bestDiff) {
                bestDiff = d;
                best = i;
            }
        }
        return best;
    }

    /** Moves by 'steps' values; a "big step" moves one decade. */
    public double step(double current, int steps, boolean decade) {
        int idx = indexOf(current) + (decade ? steps * perDecade : steps);
        return get(idx);
    }

    public String format(double v) {
        return Units.nominal(v, unit);
    }
}
