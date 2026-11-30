package de.enginegames.electronicsmod.sim;

/** Inductor using the backward Euler companion model: i(n) = i(n-1) + dt/L * v(n). */
public class InductorElement extends SimElement {
    private double inductance;
    private double iPrev;

    public InductorElement(double inductance) {
        this.inductance = inductance;
    }

    public void setInductance(double l) {
        this.inductance = l;
    }

    public double getStoredCurrent() {
        return iPrev;
    }

    public void setStoredCurrent(double i) {
        this.iPrev = i;
    }

    /** Stored energy in Joule. */
    public double getEnergy() {
        return 0.5 * inductance * iPrev * iPrev;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        double g = dt / inductance;
        sys.conductance(n(0), n(1), g);
        sys.currentSource(n(0), n(1), iPrev);
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        current = iPrev + dt / inductance * voltage;
        iPrev = current;
    }
}
