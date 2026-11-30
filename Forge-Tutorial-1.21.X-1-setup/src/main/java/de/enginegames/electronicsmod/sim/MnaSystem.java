package de.enginegames.electronicsmod.sim;

import java.util.Arrays;

/**
 * Linear equation system for Modified Nodal Analysis.
 * <p>
 * Node 0 is always ground (0 V) and is not part of the matrix. All elements are stamped
 * as conductances, (voltage controlled) current sources and Norton equivalents, so the
 * unknowns are only the node voltages 1..n-1.
 * <p>
 * Convention: {@code currentSource(a, b, i)} means a current {@code i} flows from node a
 * through the element into node b.
 */
public final class MnaSystem {
    private final int nodeCount;
    private final int size;
    private final double[][] a;
    private final double[] z;

    public MnaSystem(int nodeCount) {
        this.nodeCount = nodeCount;
        this.size = Math.max(0, nodeCount - 1);
        this.a = new double[size][size];
        this.z = new double[size];
    }

    public int nodeCount() {
        return nodeCount;
    }

    public void clear() {
        for (double[] row : a) Arrays.fill(row, 0.0);
        Arrays.fill(z, 0.0);
    }

    private void addA(int r, int c, double v) {
        if (r <= 0 || c <= 0) return;
        a[r - 1][c - 1] += v;
    }

    private void addZ(int r, double v) {
        if (r <= 0) return;
        z[r - 1] += v;
    }

    /** Conductance g (Siemens) between nodes n1 and n2. */
    public void conductance(int n1, int n2, double g) {
        if (n1 == n2 || g == 0) return;
        addA(n1, n1, g);
        addA(n2, n2, g);
        addA(n1, n2, -g);
        addA(n2, n1, -g);
    }

    /** Constant current i flowing from node 'from' through the element into node 'to'. */
    public void currentSource(int from, int to, double i) {
        if (from == to || i == 0) return;
        addZ(from, -i);
        addZ(to, i);
    }

    /**
     * Voltage controlled current source: current gm * (V(cp) - V(cn)) flows from 'from'
     * through the element into 'to'.
     */
    public void vccs(int from, int to, int cp, int cn, double gm) {
        if (gm == 0) return;
        addA(from, cp, gm);
        addA(from, cn, -gm);
        addA(to, cp, -gm);
        addA(to, cn, gm);
    }

    /** Norton equivalent of a voltage source with EMF e (V(plus)-V(minus)) and inner resistance r. */
    public void voltageSource(int plus, int minus, double e, double r) {
        double g = 1.0 / Math.max(r, 1e-6);
        conductance(plus, minus, g);
        currentSource(plus, minus, -e * g);
    }

    /** Adds a tiny conductance from every node to ground, so floating nodes stay solvable. */
    public void gmin(double g) {
        for (int i = 0; i < size; i++) a[i][i] += g;
    }

    /**
     * Solves the system with Gaussian elimination and partial pivoting.
     *
     * @return node voltages, index 0 = ground, or null if singular
     */
    public double[] solve() {
        int n = size;
        double[][] m = new double[n][];
        for (int i = 0; i < n; i++) m[i] = a[i].clone();
        double[] b = z.clone();

        for (int col = 0; col < n; col++) {
            int pivot = col;
            double best = Math.abs(m[col][col]);
            for (int r = col + 1; r < n; r++) {
                double v = Math.abs(m[r][col]);
                if (v > best) {
                    best = v;
                    pivot = r;
                }
            }
            if (best < 1e-18) return null;
            if (pivot != col) {
                double[] tmp = m[pivot];
                m[pivot] = m[col];
                m[col] = tmp;
                double tb = b[pivot];
                b[pivot] = b[col];
                b[col] = tb;
            }
            double[] prow = m[col];
            double pv = prow[col];
            for (int r = col + 1; r < n; r++) {
                double[] row = m[r];
                double f = row[col] / pv;
                if (f == 0) continue;
                for (int c = col; c < n; c++) row[c] -= f * prow[c];
                b[r] -= f * b[col];
            }
        }

        double[] x = new double[n + 1];
        for (int r = n - 1; r >= 0; r--) {
            double s = b[r];
            double[] row = m[r];
            for (int c = r + 1; c < n; c++) s -= row[c] * x[c + 1];
            double v = s / row[r];
            if (Double.isNaN(v) || Double.isInfinite(v)) return null;
            x[r + 1] = v;
        }
        x[0] = 0.0;
        return x;
    }
}
