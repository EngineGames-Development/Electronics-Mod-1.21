package de.enginegames.electronicsmod.sim;

/** Capacitor using the backward Euler companion model. Terminal 0 = plus. */
public class CapacitorElement extends SimElement {
    private double capacitance;
    private double vPrev;

    public CapacitorElement(double capacitance) {
        this.capacitance = capacitance;
    }

    public void setCapacitance(double c) {
        this.capacitance = c;
    }

    public double getStoredVoltage() {
        return vPrev;
    }

    public void setStoredVoltage(double v) {
        this.vPrev = v;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        double g = capacitance / dt;
        sys.conductance(n(0), n(1), g);
        sys.currentSource(n(0), n(1), -g * vPrev);
        sys.conductance(n(0), n(1), 1e-9); // leakage
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        double g = capacitance / dt;
        current = g * (voltage - vPrev);
        vPrev = voltage;
    }

    /** Stored energy in Joule. */
    public double getEnergy() {
        return 0.5 * capacitance * vPrev * vPrev;
    }
}
