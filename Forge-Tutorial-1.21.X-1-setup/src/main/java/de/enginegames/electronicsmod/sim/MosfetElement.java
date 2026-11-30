package de.enginegames.electronicsmod.sim;

/**
 * N-channel enhancement MOSFET used as a switch. Terminals: 0 = drain, 1 = gate, 2 = source.
 * The gate draws no current. When Vgs exceeds the threshold the channel has Rds(on).
 */
public class MosfetElement extends SimElement {
    private final boolean pChannel;
    private final double threshold;
    private final double rdsOn;
    private boolean on;
    private double vgs;

    public MosfetElement(double threshold, double rdsOn) {
        this(threshold, rdsOn, false);
    }

    /** @param pChannel true for a P-channel MOSFET: turns on when the gate is below the source */
    public MosfetElement(double threshold, double rdsOn, boolean pChannel) {
        this.pChannel = pChannel;
        this.threshold = threshold;
        this.rdsOn = rdsOn;
    }

    @Override
    public int terminalCount() {
        return 3;
    }

    @Override
    public boolean isNonlinear() {
        return true;
    }

    public boolean isOn() {
        return on;
    }

    public double getVgs() {
        return vgs;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        sys.conductance(n(0), n(2), on ? 1.0 / rdsOn : DiodeElement.G_OFF);
        // weak gate leakage so a floating gate is defined
        sys.conductance(n(1), n(2), 1e-9);
    }

    @Override
    public boolean updateState(double[] v) {
        double g = v(v, 1) - v(v, 2);
        boolean newOn = pChannel ? -g > threshold : g > threshold;
        if (newOn != on) {
            on = newOn;
            return true;
        }
        return false;
    }

    @Override
    public void commit(double[] v, double dt) {
        double vds = v(v, 0) - v(v, 2);
        vgs = v(v, 1) - v(v, 2);
        voltage = vds;
        current = vds * (on ? 1.0 / rdsOn : DiodeElement.G_OFF);
    }
}
