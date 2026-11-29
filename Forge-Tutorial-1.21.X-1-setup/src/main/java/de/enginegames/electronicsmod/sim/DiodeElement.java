package de.enginegames.electronicsmod.sim;

/**
 * Piecewise linear diode. Terminal 0 = anode, terminal 1 = cathode.
 * Conducting: Vf in series with Ron. Blocking: tiny leakage conductance.
 */
public class DiodeElement extends SimElement {
    public static final double G_OFF = 1e-9;
    private double forwardVoltage;
    private double onResistance;
    private boolean on;

    public DiodeElement(double forwardVoltage, double onResistance) {
        this.forwardVoltage = forwardVoltage;
        this.onResistance = onResistance;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public boolean isNonlinear() {
        return true;
    }

    public boolean isConducting() {
        return on;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        stampDiode(sys, n(0), n(1), on, forwardVoltage, onResistance);
    }

    static void stampDiode(MnaSystem sys, int a, int k, boolean on, double vf, double ron) {
        if (on) {
            double g = 1.0 / ron;
            sys.conductance(a, k, g);
            sys.currentSource(a, k, -g * vf);
        } else {
            sys.conductance(a, k, G_OFF);
        }
    }

    @Override
    public boolean updateState(double[] v) {
        double vd = v(v, 0) - v(v, 1);
        if (!on && vd > forwardVoltage + 1e-7) {
            on = true;
            return true;
        }
        if (on && vd < forwardVoltage - 1e-7) {
            on = false;
            return true;
        }
        return false;
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        current = on ? (voltage - forwardVoltage) / onResistance : voltage * G_OFF;
    }
}
