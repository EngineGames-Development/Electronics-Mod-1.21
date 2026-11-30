package de.enginegames.electronicsmod.sim;

/**
 * 5 V logic gate with internal supply. Terminals: 0 = output, 1 = input A, 2 = input B (unused
 * for NOT). Inputs are high impedance against ground; the output is a 5 V / 0 V source against
 * ground. The output follows the inputs with one simulation step delay (gate propagation delay),
 * so feedback loops such as ring oscillators work.
 */
public class LogicGateElement extends SimElement {
    public enum Type {
        NOT(1), AND(2), OR(2), NAND(2), NOR(2), XOR(2);
        public final int inputs;

        Type(int inputs) {
            this.inputs = inputs;
        }

        boolean eval(boolean a, boolean b) {
            return switch (this) {
                case NOT -> !a;
                case AND -> a && b;
                case OR -> a || b;
                case NAND -> !(a && b);
                case NOR -> !(a || b);
                case XOR -> a ^ b;
            };
        }
    }

    public static final double HIGH = 5.0;
    public static final double THRESHOLD = 2.5;
    private final Type type;
    private final double rOut = 50;
    private final double rIn = 1e6;
    private boolean output;
    private boolean inA;
    private boolean inB;

    public LogicGateElement(Type type) {
        this.type = type;
        this.output = type.eval(false, false);
    }

    public Type type() {
        return type;
    }

    public boolean output() {
        return output;
    }

    public boolean inputA() {
        return inA;
    }

    public boolean inputB() {
        return inB;
    }

    public void setOutput(boolean output) {
        this.output = output;
    }

    @Override
    public int terminalCount() {
        return 1 + type.inputs;
    }

    @Override
    public void stamp(MnaSystem sys, double dt) {
        sys.voltageSource(n(0), 0, output ? HIGH : 0, rOut);
        sys.conductance(n(1), 0, 1.0 / rIn);
        if (type.inputs > 1) sys.conductance(n(2), 0, 1.0 / rIn);
    }

    @Override
    public void commit(double[] v, double dt) {
        double vo = v(v, 0);
        voltage = vo;
        current = ((output ? HIGH : 0) - vo) / rOut;
        inA = v(v, 1) > THRESHOLD;
        inB = type.inputs > 1 && v(v, 2) > THRESHOLD;
        output = type.eval(inA, inB);
    }
}
