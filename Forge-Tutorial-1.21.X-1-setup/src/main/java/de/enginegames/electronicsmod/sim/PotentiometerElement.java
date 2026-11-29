package de.enginegames.electronicsmod.sim;

/** Potentiometer. Terminals: 0 = A, 1 = wiper, 2 = B. Position 0..1 measured from A. */
public class PotentiometerElement extends SimElement {
    private double total;
    private double position;
    private double currentAW;
    private double currentWB;

    public PotentiometerElement(double total, double position) {
        this.total = total;
        this.position = position;
    }

    public void set(double total, double position) {
        this.total = total;
        this.position = Math.max(0, Math.min(1, position));
    }

    private double rAW() {
        return Math.max(total * position, 0.5);
    }

    private double rWB() {
        return Math.max(total * (1 - position), 0.5);
    }

    @Override
    public int terminalCount() {
        return 3;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        sys.conductance(n(0), n(1), 1.0 / rAW());
        sys.conductance(n(1), n(2), 1.0 / rWB());
    }

    @Override
    public void commit(double[] v, double dt) {
        double va = v(v, 0), vw = v(v, 1), vb = v(v, 2);
        currentAW = (va - vw) / rAW();
        currentWB = (vw - vb) / rWB();
        voltage = va - vb;
        current = currentAW;
    }

    @Override
    public double getPower() {
        double p1 = currentAW * currentAW * rAW();
        double p2 = currentWB * currentWB * rWB();
        return p1 + p2;
    }
}
