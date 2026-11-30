package de.enginegames.electronicsmod.sim;

/**
 * Zener diode. Terminal 0 = anode, terminal 1 = cathode. Conducts forward like a diode and
 * in reverse once the voltage exceeds the zener voltage.
 */
public class ZenerElement extends SimElement {
    public enum Mode { OFF, FORWARD, BREAKDOWN }

    private final double forwardVoltage;
    private final double zenerVoltage;
    private final double resistance;
    private Mode mode = Mode.OFF;

    public ZenerElement(double zenerVoltage) {
        this.forwardVoltage = 0.7;
        this.zenerVoltage = zenerVoltage;
        this.resistance = 2.0;
    }

    public Mode getMode() {
        return mode;
    }

    public double getZenerVoltage() {
        return zenerVoltage;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public boolean isNonlinear() {
        return true;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        int a = n(0), k = n(1);
        double g = 1.0 / resistance;
        switch (mode) {
            case FORWARD -> {
                sys.conductance(a, k, g);
                sys.currentSource(a, k, -g * forwardVoltage);
            }
            case BREAKDOWN -> {
                // I(a->k) = g * (Vd + Vz), negative while in breakdown
                sys.conductance(a, k, g);
                sys.currentSource(a, k, g * zenerVoltage);
            }
            default -> sys.conductance(a, k, DiodeElement.G_OFF);
        }
    }

    @Override
    public boolean updateState(double[] v) {
        double vd = v(v, 0) - v(v, 1);
        Mode next = mode;
        switch (mode) {
            case OFF -> {
                if (vd > forwardVoltage + 1e-7) next = Mode.FORWARD;
                else if (vd < -zenerVoltage - 1e-7) next = Mode.BREAKDOWN;
            }
            case FORWARD -> {
                if (vd < forwardVoltage - 1e-7) next = Mode.OFF;
            }
            case BREAKDOWN -> {
                if (vd > -zenerVoltage + 1e-7) next = Mode.OFF;
            }
        }
        if (next != mode) {
            mode = next;
            return true;
        }
        return false;
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        double g = 1.0 / resistance;
        current = switch (mode) {
            case FORWARD -> g * (voltage - forwardVoltage);
            case BREAKDOWN -> g * (voltage + zenerVoltage);
            default -> voltage * DiodeElement.G_OFF;
        };
    }
}
