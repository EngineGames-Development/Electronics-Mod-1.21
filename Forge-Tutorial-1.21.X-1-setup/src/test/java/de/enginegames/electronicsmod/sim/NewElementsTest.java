package de.enginegames.electronicsmod.sim;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NewElementsTest {
    private static final double DT = 0.05;

    private static <T extends SimElement> T at(T e, int... nodes) {
        e.setNodes(nodes);
        return e;
    }

    @Test
    void zenerClampsVoltage() {
        // 12 V -> 470R -> zener 5.1 V (cathode to the resistor) -> ground
        var src = at(new VoltageSourceElement(12, 0.01), 1, 0);
        var r = at(new ResistorElement(470), 1, 2);
        var z = at(new ZenerElement(5.1), 0, 2);
        var res = CircuitSolver.solve(3, List.of(src, r, z), DT);
        assertTrue(res.converged());
        assertEquals(ZenerElement.Mode.BREAKDOWN, z.getMode());
        assertEquals(5.1, res.voltages()[2], 0.05);
    }

    @Test
    void zenerBelowBreakdownBlocks() {
        var src = at(new VoltageSourceElement(3, 0.01), 1, 0);
        var r = at(new ResistorElement(470), 1, 2);
        var z = at(new ZenerElement(5.1), 0, 2);
        var res = CircuitSolver.solve(3, List.of(src, r, z), DT);
        assertEquals(ZenerElement.Mode.OFF, z.getMode());
        assertEquals(3.0, res.voltages()[2], 0.01);
    }

    @Test
    void inductorCurrentRisesWithTimeConstant() {
        // 10 V -> 10 Ohm -> 10 H, tau = L/R = 1 s
        var src = at(new VoltageSourceElement(10, 0.001), 1, 0);
        var r = at(new ResistorElement(10), 1, 2);
        var l = at(new InductorElement(10), 2, 0);
        double dt = 0.01;
        for (int i = 0; i < 100; i++) CircuitSolver.solve(3, List.of(src, r, l), dt);
        assertEquals(1.0 * (1 - Math.exp(-1)), l.getStoredCurrent(), 0.02);
    }

    @Test
    void pnpHighSideSwitch() {
        // emitter at +9 V, collector -> 1k -> ground, base pulled to ground via 10k: saturated
        var src = at(new VoltageSourceElement(9, 0.01), 1, 0);
        var q = at(new BjtElement(150, true), 2, 3, 1);
        var rc = at(new ResistorElement(1000), 2, 0);
        var rb = at(new ResistorElement(10_000), 3, 0);
        var res = CircuitSolver.solve(4, List.of(src, q, rc, rb), DT);
        assertTrue(res.converged());
        assertEquals(BjtElement.Mode.SATURATED, q.getMode());
        assertEquals(8.9, res.voltages()[2], 0.1);
    }

    @Test
    void pnpOffWhenBaseHigh() {
        var src = at(new VoltageSourceElement(9, 0.01), 1, 0);
        var q = at(new BjtElement(150, true), 2, 3, 1);
        var rc = at(new ResistorElement(1000), 2, 0);
        var rb = at(new ResistorElement(10_000), 3, 1);
        var res = CircuitSolver.solve(4, List.of(src, q, rc, rb), DT);
        assertEquals(BjtElement.Mode.OFF, q.getMode());
        assertTrue(res.voltages()[2] < 0.01);
    }

    @Test
    void pMosfetSwitchesOnWithLowGate() {
        var src = at(new VoltageSourceElement(12, 0.01), 1, 0);
        var m = at(new MosfetElement(2.0, 0.05, true), 2, 3, 1); // drain, gate, source
        var load = at(new ResistorElement(100), 2, 0);
        var gate = at(new VoltageSourceElement(0, 1), 3, 0);
        CircuitSolver.solve(4, List.of(src, m, load, gate), DT);
        assertTrue(m.isOn());
        gate.setEmf(12);
        CircuitSolver.solve(4, List.of(src, m, load, gate), DT);
        assertFalse(m.isOn());
    }

    @Test
    void regulatorOutputsFiveVolts() {
        var src = at(new VoltageSourceElement(12, 0.01), 1, 0);
        var reg = at(new RegulatorElement(5, 2), 1, 0, 2);
        var load = at(new ResistorElement(100), 2, 0);
        var res = CircuitSolver.solve(3, List.of(src, reg, load), DT);
        assertTrue(res.converged());
        assertEquals(RegulatorElement.Mode.REGULATING, reg.getMode());
        assertEquals(5.0, res.voltages()[2], 0.01);
        assertEquals(0.05, src.getCurrent(), 0.002); // input current = output current
    }

    @Test
    void regulatorDropout() {
        var src = at(new VoltageSourceElement(6, 0.01), 1, 0);
        var reg = at(new RegulatorElement(5, 2), 1, 0, 2);
        var load = at(new ResistorElement(100), 2, 0);
        var res = CircuitSolver.solve(3, List.of(src, reg, load), DT);
        assertEquals(RegulatorElement.Mode.DROPOUT, reg.getMode());
        assertEquals(4.0, res.voltages()[2], 0.02);
    }

    @Test
    void notGateInvertsWithOneStepDelay() {
        var in = at(new VoltageSourceElement(5, 1), 1, 0);
        var not = at(new LogicGateElement(LogicGateElement.Type.NOT), 2, 1);
        var load = at(new ResistorElement(10_000), 2, 0);
        List<SimElement> els = List.of(in, not, load);
        var r1 = CircuitSolver.solve(3, els, DT); // output still from initial state (high)
        assertTrue(r1.voltages()[2] > 4);
        var r2 = CircuitSolver.solve(3, els, DT);
        assertTrue(r2.voltages()[2] < 0.1);
    }

    @Test
    void gateTruthTables() {
        boolean[][] in = {{false, false}, {false, true}, {true, false}, {true, true}};
        for (LogicGateElement.Type t : LogicGateElement.Type.values()) {
            if (t.inputs < 2) continue;
            for (boolean[] ab : in) {
                var a = at(new VoltageSourceElement(ab[0] ? 5 : 0, 1), 1, 0);
                var b = at(new VoltageSourceElement(ab[1] ? 5 : 0, 1), 2, 0);
                var g = at(new LogicGateElement(t), 3, 1, 2);
                List<SimElement> els = List.of(a, b, g);
                CircuitSolver.solve(4, els, DT);
                var res = CircuitSolver.solve(4, els, DT);
                boolean expected = switch (t) {
                    case AND -> ab[0] && ab[1];
                    case OR -> ab[0] || ab[1];
                    case NAND -> !(ab[0] && ab[1]);
                    case NOR -> !(ab[0] || ab[1]);
                    case XOR -> ab[0] ^ ab[1];
                    default -> false;
                };
                assertEquals(expected, res.voltages()[3] > 2.5, t + " " + ab[0] + "," + ab[1]);
            }
        }
    }

    @Test
    void ringOscillatorOscillates() {
        // three inverters in a loop must toggle over time
        var n1 = at(new LogicGateElement(LogicGateElement.Type.NOT), 2, 1);
        var n2 = at(new LogicGateElement(LogicGateElement.Type.NOT), 3, 2);
        var n3 = at(new LogicGateElement(LogicGateElement.Type.NOT), 1, 3);
        List<SimElement> els = List.of(n1, n2, n3);
        boolean last = false;
        int toggles = 0;
        for (int i = 0; i < 20; i++) {
            var r = CircuitSolver.solve(4, els, DT);
            boolean high = r.voltages()[1] > 2.5;
            if (i > 0 && high != last) toggles++;
            last = high;
        }
        assertTrue(toggles >= 4, "toggles: " + toggles);
    }
}
