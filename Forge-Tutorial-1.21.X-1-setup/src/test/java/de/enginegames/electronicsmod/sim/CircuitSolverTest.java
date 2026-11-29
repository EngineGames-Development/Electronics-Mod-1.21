package de.enginegames.electronicsmod.sim;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CircuitSolverTest {
    private static final double DT = 0.05;

    private static <T extends SimElement> T at(T e, int... nodes) {
        e.setNodes(nodes);
        return e;
    }

    @Test
    void voltageDivider() {
        // 10 V source between node1 and ground, 1k + 1k divider
        var src = at(new VoltageSourceElement(10, 0.001), 1, 0);
        var r1 = at(new ResistorElement(1000), 1, 2);
        var r2 = at(new ResistorElement(1000), 2, 0);
        var res = CircuitSolver.solve(3, List.of(src, r1, r2), DT);
        assertTrue(res.converged());
        assertEquals(5.0, res.voltages()[2], 1e-3);
        assertEquals(0.005, r1.getCurrent(), 1e-6);
        assertEquals(0.005, src.getCurrent(), 1e-5);
        assertEquals(0.025, r1.getPower(), 1e-5);
    }

    @Test
    void ledWithSeriesResistor() {
        // 9 V -> 330 Ohm -> red LED (1.8 V) -> ground
        var src = at(new VoltageSourceElement(9, 0.5), 1, 0);
        var r = at(new ResistorElement(330), 1, 2);
        var led = at(new DiodeElement(1.8, 10), 2, 0);
        var res = CircuitSolver.solve(3, List.of(src, r, led), DT);
        assertTrue(res.converged());
        assertTrue(led.isConducting());
        double expected = (9 - 1.8) / (330 + 10 + 0.5);
        assertEquals(expected, led.getCurrent(), 1e-4);
    }

    @Test
    void reverseDiodeBlocks() {
        var src = at(new VoltageSourceElement(9, 0.5), 1, 0);
        var r = at(new ResistorElement(100), 1, 2);
        var d = at(new DiodeElement(0.7, 1), 0, 2); // anode at ground
        CircuitSolver.solve(3, List.of(src, r, d), DT);
        assertFalse(d.isConducting());
        assertTrue(Math.abs(d.getCurrent()) < 1e-6);
    }

    @Test
    void rcChargingFollowsExponential() {
        // 10 V -> 10k -> 100uF, tau = 1 s = 20 ticks
        var src = at(new VoltageSourceElement(10, 0.001), 1, 0);
        var r = at(new ResistorElement(10_000), 1, 2);
        var c = at(new CapacitorElement(100e-6), 2, 0);
        List<SimElement> els = List.of(src, r, c);
        double dt = 0.01;
        for (int i = 0; i < 100; i++) CircuitSolver.solve(3, els, dt); // 1 s
        double expected = 10 * (1 - Math.exp(-1));
        assertEquals(expected, c.getStoredVoltage(), 0.1);
    }

    @Test
    void npnSwitchSaturates() {
        // 9V -> 1k -> collector ; base via 10k from 9V ; emitter ground
        var src = at(new VoltageSourceElement(9, 0.01), 1, 0);
        var rc = at(new ResistorElement(1000), 1, 2);
        var rb = at(new ResistorElement(10_000), 1, 3);
        var q = at(new BjtElement(100), 2, 3, 0);
        var res = CircuitSolver.solve(4, List.of(src, rc, rb, q), DT);
        assertTrue(res.converged());
        assertEquals(BjtElement.Mode.SATURATED, q.getMode());
        assertTrue(q.getVce() < 0.3);
        assertEquals(0.0089, q.getCollectorCurrent(), 3e-4);
    }

    @Test
    void npnActiveRegionAmplifies() {
        // base current ~ (9-0.65)/1M = 8.35uA -> Ic = 0.835 mA, Rc = 1k -> Vce ~ 8.2 V
        var src = at(new VoltageSourceElement(9, 0.01), 1, 0);
        var rc = at(new ResistorElement(1000), 1, 2);
        var rb = at(new ResistorElement(1_000_000), 1, 3);
        var q = at(new BjtElement(100), 2, 3, 0);
        var res = CircuitSolver.solve(4, List.of(src, rc, rb, q), DT);
        assertTrue(res.converged());
        assertEquals(BjtElement.Mode.ACTIVE, q.getMode());
        assertEquals(100 * q.getBaseCurrent(), q.getCollectorCurrent(), 1e-9);
        assertEquals(8.35e-4, q.getCollectorCurrent(), 2e-5);
    }

    @Test
    void mosfetSwitch() {
        var src = at(new VoltageSourceElement(12, 0.01), 1, 0);
        var load = at(new ResistorElement(100), 1, 2);
        var gate = at(new VoltageSourceElement(5, 1), 3, 0);
        var m = at(new MosfetElement(2.0, 0.05), 2, 3, 0);
        CircuitSolver.solve(4, List.of(src, load, gate, m), DT);
        assertTrue(m.isOn());
        assertEquals(0.12, load.getCurrent(), 1e-3);
        gate.setEmf(0);
        CircuitSolver.solve(4, List.of(src, load, gate, m), DT);
        assertFalse(m.isOn());
        assertTrue(load.getCurrent() < 1e-6);
    }

    @Test
    void opAmpNonInvertingAmplifier() {
        // Vin = 1V at +, feedback: out -> 9k -> (-) -> 1k -> gnd  => gain 10
        var vin = at(new VoltageSourceElement(1, 0.001), 1, 0);
        var op = at(new OpAmpElement(1e5, 13.5, -13.5), 1, 2, 3);
        var rf = at(new ResistorElement(9000), 3, 2);
        var rg = at(new ResistorElement(1000), 2, 0);
        var res = CircuitSolver.solve(4, List.of(vin, op, rf, rg), DT);
        assertTrue(res.converged());
        assertEquals(OpAmpElement.Mode.LINEAR, op.getMode());
        assertEquals(10.0, res.voltages()[3], 0.01);
    }

    @Test
    void opAmpComparatorClamps() {
        var vin = at(new VoltageSourceElement(3, 0.001), 1, 0);
        var ref = at(new VoltageSourceElement(2, 0.001), 2, 0);
        var op = at(new OpAmpElement(1e5, 13.5, -13.5), 1, 2, 3);
        var load = at(new ResistorElement(10_000), 3, 0);
        var res = CircuitSolver.solve(4, List.of(vin, ref, op, load), DT);
        assertEquals(OpAmpElement.Mode.HIGH, op.getMode());
        assertEquals(13.5, res.voltages()[3], 0.1);
    }

    @Test
    void potentiometerDivides() {
        var src = at(new VoltageSourceElement(10, 0.001), 1, 0);
        var pot = at(new PotentiometerElement(10_000, 0.25), 1, 2, 0);
        var res = CircuitSolver.solve(3, List.of(src, pot), DT);
        assertEquals(7.5, res.voltages()[2], 0.01);
    }

    @Test
    void floatingCircuitStillSolves() {
        var src = at(new VoltageSourceElement(9, 1), 1, 2);
        var r = at(new ResistorElement(1000), 1, 2);
        var res = CircuitSolver.solve(3, List.of(src, r), DT);
        assertNotNull(res.voltages());
        assertEquals(9 * 1000 / 1001.0, res.voltages()[1] - res.voltages()[2], 1e-3);
    }
}
