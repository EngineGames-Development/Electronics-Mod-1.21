package de.enginegames.electronicsmod.sim;

/**
 * Operational amplifier with internal supply rails. Terminals: 0 = non-inverting input (+),
 * 1 = inverting input (-), 2 = output. The output is referenced to ground and clamps at the rails.
 */
public class OpAmpElement extends SimElement {
    public enum Mode { LINEAR, HIGH, LOW }

    private final double gain;
    private final double rOut;
    private final double rIn;
    private double railHigh;
    private double railLow;
    private Mode mode = Mode.LINEAR;
    private double vOut;

    public OpAmpElement(double gain, double railHigh, double railLow) {
        this.gain = gain;
        this.rOut = 10.0;
        this.rIn = 10e6;
        this.railHigh = railHigh;
        this.railLow = railLow;
    }

    @Override
    public int terminalCount() {
        return 3;
    }

    @Override
    public boolean isNonlinear() {
        return true;
    }

    public Mode getMode() {
        return mode;
    }

    public double getOutputVoltage() {
        return vOut;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        int p = n(0), m = n(1), o = n(2);
        sys.conductance(p, m, 1.0 / rIn);
        double g = 1.0 / rOut;
        sys.conductance(o, 0, g);
        switch (mode) {
            case LINEAR -> // I(o->gnd) = (Vo - A(Vp - Vm)) / Rout
                    sys.vccs(o, 0, p, m, -gain * g);
            case HIGH -> sys.currentSource(o, 0, -railHigh * g);
            case LOW -> sys.currentSource(o, 0, -railLow * g);
        }
    }

    @Override
    public boolean updateState(double[] v) {
        double target = gain * (v(v, 0) - v(v, 1));
        Mode newMode;
        if (target > railHigh) newMode = Mode.HIGH;
        else if (target < railLow) newMode = Mode.LOW;
        else newMode = Mode.LINEAR;
        if (newMode != mode) {
            mode = newMode;
            return true;
        }
        return false;
    }

    @Override
    public void commit(double[] v, double dt) {
        vOut = v(v, 2);
        voltage = v(v, 0) - v(v, 1);
        current = (vOut - switch (mode) {
            case LINEAR -> gain * voltage;
            case HIGH -> railHigh;
            case LOW -> railLow;
        }) / rOut;
    }
}
