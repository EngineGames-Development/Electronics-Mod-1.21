package de.enginegames.electronicsmod.sim;

/**
 * Linear voltage regulator (7805-like). Terminals: 0 = input, 1 = ground pin, 2 = output.
 * Regulating: output = ground + Vout, the input draws the same current as the output.
 * Dropout: output = input - dropout voltage. Below the dropout voltage the output is off.
 */
public class RegulatorElement extends SimElement {
    public enum Mode { OFF, DROPOUT, REGULATING }

    private final double outputVoltage;
    private final double dropout;
    private final double rOut = 0.05;
    private Mode mode = Mode.OFF;
    private double outputCurrent;
    private double vOut;
    private double vIn;

    public RegulatorElement(double outputVoltage, double dropout) {
        this.outputVoltage = outputVoltage;
        this.dropout = dropout;
    }

    public Mode getMode() {
        return mode;
    }

    public double getOutputCurrent() {
        return outputCurrent;
    }

    public double getOutputVoltage() {
        return vOut;
    }

    public double getInputVoltage() {
        return vIn;
    }

    @Override
    public int terminalCount() {
        return 3;
    }

    @Override
    public boolean isNonlinear() {
        return true;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        int in = n(0), gnd = n(1), out = n(2);
        double g = 1.0 / rOut;
        switch (mode) {
            case REGULATING -> {
                // output: Norton source Vout above the ground pin
                sys.conductance(out, gnd, g);
                sys.currentSource(gnd, out, outputVoltage * g);
                // input: draws I = g * (Vgnd + Vout - Vout_node), returned through the ground pin
                sys.vccs(in, gnd, gnd, out, g);
                sys.currentSource(in, gnd, outputVoltage * g);
            }
            case DROPOUT -> {
                // series pass element: Vout = Vin - dropout
                sys.conductance(in, out, g);
                sys.currentSource(in, out, -dropout * g);
            }
            default -> {
            }
        }
    }

    @Override
    public boolean updateState(double[] v) {
        double vin = v(v, 0) - v(v, 1);
        Mode next;
        if (vin >= outputVoltage + dropout) next = Mode.REGULATING;
        else if (vin > dropout) next = Mode.DROPOUT;
        else next = Mode.OFF;
        if (next != mode) {
            mode = next;
            return true;
        }
        return false;
    }

    @Override
    public void commit(double[] v, double dt) {
        double g = 1.0 / rOut;
        vIn = v(v, 0) - v(v, 1);
        vOut = v(v, 2) - v(v, 1);
        outputCurrent = switch (mode) {
            case REGULATING -> g * (outputVoltage - vOut);
            case DROPOUT -> g * (v(v, 0) - dropout - v(v, 2));
            default -> 0;
        };
        voltage = vOut;
        current = outputCurrent;
    }

    @Override
    public double getPower() {
        return Math.max(0, (vIn - vOut) * outputCurrent);
    }
}
