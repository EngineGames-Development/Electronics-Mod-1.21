package de.enginegames.electronicsmod.circuit;

import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A connected group of electrical blocks that is solved as one equation system. */
public final class Circuit {
    final Map<BlockPos, int[]> nodeMap = new HashMap<>();
    final List<ComponentBlockEntity> components = new ArrayList<>();
    int nodeCount = 1;
    boolean tooLarge;
    boolean removed;
    boolean converged = true;
    double[] voltages = new double[1];
    int lastIterations;

    public int nodeCount() {
        return nodeCount;
    }

    public boolean isTooLarge() {
        return tooLarge;
    }

    public boolean isConverged() {
        return converged;
    }

    public int blockCount() {
        return nodeMap.size();
    }

    public int componentCount() {
        return components.size();
    }

    public int nodeOf(BlockPos pos, int terminal) {
        int[] n = nodeMap.get(pos);
        if (n == null || terminal < 0 || terminal >= n.length) return -1;
        return n[terminal];
    }

    public int[] nodesOf(BlockPos pos) {
        return nodeMap.get(pos);
    }

    /** Voltage of a node relative to ground. */
    public double voltage(int node) {
        if (node < 0 || node >= voltages.length) return Double.NaN;
        return voltages[node];
    }

    public double voltageAt(BlockPos pos, int terminal) {
        return voltage(nodeOf(pos, terminal));
    }
}
