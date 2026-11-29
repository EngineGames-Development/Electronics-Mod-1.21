package de.enginegames.electronicsmod.sim;

/**
 * An element of a circuit. Terminals are mapped to node indices by the circuit builder,
 * node 0 is ground.
 */
public abstract class SimElement {
    protected int[] nodes = new int[0];
    /** Current flowing into terminal 0 and through the element (sign convention per element). */
    protected double current;
    /** Voltage between terminal 0 and terminal 1 after the last solve. */
    protected double voltage;

    public abstract int terminalCount();

    public void setNodes(int[] nodes) {
        this.nodes = nodes;
    }

    public int[] getNodes() {
        return nodes;
    }

    /** Stamps the element into the system using its current (nonlinear) state. */
    public abstract void stamp(MnaSystem sys, double dt);

    public boolean isNonlinear() {
        return false;
    }

    /** Re-evaluates the piecewise-linear state from a trial solution. Returns true if it changed. */
    public boolean updateState(double[] v) {
        return false;
    }

    /** Called once after the solution converged; computes currents and updates history. */
    public void commit(double[] v, double dt) {
        voltage = v(v, 0) - v(v, 1);
    }

    protected double v(double[] volts, int terminal) {
        if (terminal >= nodes.length) return 0;
        int n = nodes[terminal];
        return n < volts.length ? volts[n] : 0;
    }

    protected int n(int terminal) {
        return terminal < nodes.length ? nodes[terminal] : 0;
    }

    public double getCurrent() {
        return current;
    }

    public double getVoltage() {
        return voltage;
    }

    /** Dissipated (positive) or delivered (negative) power. */
    public double getPower() {
        return voltage * current;
    }
}
