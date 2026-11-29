package de.enginegames.electronicsmod.sim;

/**
 * Voltage source with inner resistance (Norton equivalent). Terminal 0 = plus, terminal 1 = minus.
 * {@link #getCurrent()} returns the current delivered out of the plus terminal.
 */
public class VoltageSourceElement extends SimElement {
    private double emf;
    private double innerResistance;
    private boolean enabled = true;

    public VoltageSourceElement(double emf, double innerResistance) {
        this.emf = emf;
        this.innerResistance = innerResistance;
    }

    public void setEmf(double emf) {
        this.emf = emf;
    }

    public double getEmf() {
        return emf;
    }

    public void setInnerResistance(double r) {
        this.innerResistance = r;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        if (!enabled) return;
        sys.voltageSource(n(0), n(1), emf, innerResistance);
    }

    @Override
    public void commit(double[] v, double dt) {
        super.commit(v, dt);
        current = enabled ? (emf - voltage) / innerResistance : 0;
    }

    /** Power delivered to the external circuit. */
    @Override
    public double getPower() {
        return voltage * current;
    }
}
