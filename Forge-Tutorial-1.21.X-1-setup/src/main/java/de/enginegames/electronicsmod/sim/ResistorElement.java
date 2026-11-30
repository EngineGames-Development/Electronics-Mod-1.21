package de.enginegames.electronicsmod.sim;

/** Linear resistor. Resistance &lt;= 0 or infinite means open circuit. */
public class ResistorElement extends SimElement {
    private double resistance;

    public ResistorElement(double resistance) {
        this.resistance = resistance;
    }

    public void setResistance(double r) {
        this.resistance = r;
    }

    public double getResistance() {
        return resistance;
    }

    public boolean isOpen() {
        return !(resistance > 0) || Double.isInfinite(resistance);
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        if (isOpen()) return;
        sys.conductance(n(0), n(1), 1.0 / resistance);
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        current = isOpen() ? 0 : voltage / resistance;
    }
}
