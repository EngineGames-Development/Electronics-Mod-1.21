package de.enginegames.electronicsmod.sim;

import java.util.List;

/** Solves a circuit for one time step, iterating piecewise linear element states. */
public final class CircuitSolver {
    public static final int MAX_ITERATIONS = 40;
    public static final double GMIN = 1e-9;

    private CircuitSolver() {
    }

    public record Result(double[] voltages, int iterations, boolean converged) {
    }

    public static Result solve(int nodeCount, List<? extends SimElement> elements, double dt) {
        if (nodeCount <= 1) {
            double[] v = new double[Math.max(1, nodeCount)];
            for (SimElement e : elements) e.commit(v, dt);
            return new Result(v, 0, true);
        }
        boolean nonlinear = false;
        for (SimElement e : elements) {
            if (e.isNonlinear()) {
                nonlinear = true;
                break;
            }
        }
        MnaSystem sys = new MnaSystem(nodeCount);
        double[] v = null;
        int it = 0;
        boolean converged = false;
        while (it < MAX_ITERATIONS) {
            it++;
            sys.clear();
            sys.gmin(GMIN);
            for (SimElement e : elements) e.stamp(sys, dt);
            double[] trial = sys.solve();
            if (trial == null) break;
            v = trial;
            if (!nonlinear) {
                converged = true;
                break;
            }
            boolean changed = false;
            for (SimElement e : elements) {
                if (e.isNonlinear() && e.updateState(v)) changed = true;
            }
            if (!changed) {
                converged = true;
                break;
            }
        }
        if (v == null) v = new double[nodeCount];
        for (SimElement e : elements) e.commit(v, dt);
        return new Result(v, it, converged);
    }
}
