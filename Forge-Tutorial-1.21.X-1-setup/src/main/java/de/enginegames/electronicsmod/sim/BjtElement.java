package de.enginegames.electronicsmod.sim;

/**
 * Simplified NPN bipolar transistor. Terminals: 0 = collector, 1 = base, 2 = emitter.
 * Base-emitter is a piecewise linear diode, collector-emitter is either off, a current
 * source beta*Ib (active region) or a small saturation voltage (saturated).
 */
public class BjtElement extends SimElement {
    public enum Mode { OFF, ACTIVE, SATURATED }

    private final boolean pnp;
    private final double beta;
    private final double vbe;
    private final double rbe;
    private final double vceSat;
    private final double rSat;
    private boolean beOn;
    private Mode mode = Mode.OFF;
    private double baseCurrent;
    private double collectorCurrent;
    private double vce;
    private double vbeNow;

    public BjtElement(double beta) {
        this(beta, false);
    }

    /** @param pnp true for a PNP transistor (all voltages and currents mirrored) */
    public BjtElement(double beta, boolean pnp) {
        this.pnp = pnp;
        this.beta = beta;
        this.vbe = 0.65;
        this.rbe = 25.0;
        this.vceSat = 0.1;
        this.rSat = 0.5;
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

    public double getBaseCurrent() {
        return baseCurrent;
    }

    public double getCollectorCurrent() {
        return collectorCurrent;
    }

    public double getVce() {
        return vce;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        int c = n(0), b = n(1), e = n(2);
        // for PNP the junction and the collector current point the other way
        if (pnp) DiodeElement.stampDiode(sys, e, b, beOn, vbe, rbe);
        else DiodeElement.stampDiode(sys, b, e, beOn, vbe, rbe);
        sys.conductance(c, e, DiodeElement.G_OFF);
        int from = pnp ? e : c, to = pnp ? c : e;
        switch (mode) {
            case ACTIVE -> {
                double g = 1.0 / rbe;
                double gm = beta * g;
                if (pnp) sys.vccs(from, to, e, b, gm);
                else sys.vccs(from, to, b, e, gm);
                sys.currentSource(from, to, -gm * vbe);
            }
            case SATURATED -> {
                double g = 1.0 / rSat;
                sys.conductance(c, e, g);
                sys.currentSource(from, to, -g * vceSat);
            }
            default -> {
            }
        }
    }

    @Override
    public boolean updateState(double[] v) {
        double vc = v(v, 0), vb = v(v, 1), ve = v(v, 2);
        double sign = pnp ? -1 : 1;
        double vbeNow = sign * (vb - ve);
        double vceNow = sign * (vc - ve);
        boolean changed = false;
        if (!beOn && vbeNow > vbe + 1e-7) {
            beOn = true;
            changed = true;
        } else if (beOn && vbeNow < vbe - 1e-7) {
            beOn = false;
            changed = true;
        }
        Mode newMode = mode;
        if (!beOn) {
            newMode = Mode.OFF;
        } else {
            double ib = (vbeNow - vbe) / rbe;
            switch (mode) {
                case OFF -> newMode = Mode.ACTIVE;
                case ACTIVE -> {
                    if (vceNow < vceSat - 1e-6) newMode = Mode.SATURATED;
                }
                case SATURATED -> {
                    double ic = (vceNow - vceSat) / rSat;
                    if (ic > beta * ib + 1e-9) newMode = Mode.ACTIVE;
                }
            }
        }
        if (newMode != mode) {
            mode = newMode;
            changed = true;
        }
        return changed;
    }

    @Override
    public void commit(double[] v, double dt) {
        double vc = v(v, 0), vb = v(v, 1), ve = v(v, 2);
        double sign = pnp ? -1 : 1;
        vbeNow = sign * (vb - ve);
        vce = sign * (vc - ve);
        baseCurrent = beOn ? (vbeNow - vbe) / rbe : vbeNow * DiodeElement.G_OFF;
        collectorCurrent = switch (mode) {
            case ACTIVE -> beta * baseCurrent;
            case SATURATED -> (vce - vceSat) / rSat;
            default -> vce * DiodeElement.G_OFF;
        };
        voltage = vce;
        current = collectorCurrent;
    }

    @Override
    public double getPower() {
        return vce * collectorCurrent + vbeNow * baseCurrent;
    }
}
