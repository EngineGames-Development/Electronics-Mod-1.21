package de.enginegames.electronicsmod.circuit;

import de.enginegames.electronicsmod.Config;
import de.enginegames.electronicsmod.block.ElectricalBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.sim.CircuitSolver;
import de.enginegames.electronicsmod.sim.SimElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Keeps track of all circuits in a level, rebuilds them when blocks change and
 * simulates every circuit once per game tick.
 */
public final class CircuitManager {
    public static final double TICK_SECONDS = 0.05;
    private static final Map<ResourceKey<Level>, CircuitManager> MANAGERS = new HashMap<>();

    private final ServerLevel level;
    private final Map<BlockPos, Circuit> byPos = new HashMap<>();
    private final List<Circuit> circuits = new ArrayList<>();
    private final Set<BlockPos> dirty = new HashSet<>();

    private CircuitManager(ServerLevel level) {
        this.level = level;
    }

    public static CircuitManager get(ServerLevel level) {
        CircuitManager m = MANAGERS.get(level.dimension());
        if (m == null || m.level != level) {
            m = new CircuitManager(level);
            MANAGERS.put(level.dimension(), m);
        }
        return m;
    }

    public static void markDirty(Level level, BlockPos pos) {
        if (level instanceof ServerLevel sl) get(sl).dirty.add(pos.immutable());
    }

    public Circuit circuitAt(BlockPos pos) {
        rebuildIfNeeded();
        return byPos.get(pos);
    }

    /** Hooks the manager into the game loop; called once from the mod constructor. */
    public static void registerEvents() {
        TickEvent.LevelTickEvent.Post.BUS.addListener(CircuitManager::onLevelTick);
        ServerStoppedEvent.BUS.addListener(CircuitManager::onServerStopped);
    }

    private static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (!(event.level() instanceof ServerLevel sl)) return;
        CircuitManager m = MANAGERS.get(sl.dimension());
        if (m == null || m.level != sl) return;
        m.tick();
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        MANAGERS.clear();
    }

    private void tick() {
        rebuildIfNeeded();
        List<Runnable> deferred = new ArrayList<>();
        int substeps = Config.substeps();
        for (Circuit c : circuits) {
            if (c.removed || c.tooLarge || c.components.isEmpty()) continue;
            simulate(c, substeps, deferred);
        }
        for (Runnable r : deferred) r.run();
    }

    private void simulate(Circuit c, int substeps, List<Runnable> deferred) {
        List<SimElement> elements = new ArrayList<>(c.components.size());
        List<ComponentBlockEntity> active = new ArrayList<>(c.components.size());
        long time = level.getGameTime();
        for (ComponentBlockEntity be : c.components) {
            if (be.isRemoved()) continue;
            be.prepare(level, time);
            SimElement e = be.element();
            if (e == null) continue;
            int[] nodes = c.nodeMap.get(be.getBlockPos());
            if (nodes == null) continue;
            if (be.isActive()) {
                e.setNodes(be.mapNodes(nodes));
                elements.add(e);
            }
            active.add(be);
        }
        double dt = TICK_SECONDS / substeps;
        for (int s = 0; s < substeps; s++) {
            double t = (time + (double) s / substeps) * TICK_SECONDS;
            for (ComponentBlockEntity be : active) be.beforeSubstep(t);
            CircuitSolver.Result res = CircuitSolver.solve(c.nodeCount, elements, dt);
            c.voltages = res.voltages();
            c.converged = res.converged();
            c.lastIterations = res.iterations();
            for (ComponentBlockEntity be : active) be.afterSubstep(dt);
        }
        for (ComponentBlockEntity be : active) be.afterTick(level, c, deferred);
    }

    private void rebuildIfNeeded() {
        if (dirty.isEmpty()) return;
        Set<BlockPos> seeds = new HashSet<>();
        for (BlockPos p : dirty) {
            seeds.add(p);
            invalidate(p, seeds);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos q = p.relative(d);
                seeds.add(q);
                invalidate(q, seeds);
            }
        }
        dirty.clear();
        circuits.removeIf(c -> c.removed);
        for (BlockPos seed : seeds) {
            if (byPos.containsKey(seed) || !level.isLoaded(seed)) continue;
            if (!(level.getBlockState(seed).getBlock() instanceof ElectricalBlock)) continue;
            Circuit c = build(seed);
            circuits.add(c);
        }
        circuits.removeIf(c -> c.removed);
    }

    private void invalidate(BlockPos p, Set<BlockPos> seeds) {
        Circuit c = byPos.get(p);
        if (c == null || c.removed) return;
        c.removed = true;
        for (BlockPos q : c.nodeMap.keySet()) {
            byPos.remove(q);
            seeds.add(q);
        }
        for (ComponentBlockEntity be : c.components) be.setCircuit(null);
    }

    /** Flood fill from a seed block and assign node numbers with union-find. */
    private Circuit build(BlockPos seed) {
        Circuit c = new Circuit();
        int maxBlocks = Config.maxCircuitBlocks();

        // key index 0 = ground
        Map<BlockPos, int[]> keys = new HashMap<>();
        UnionFind uf = new UnionFind();
        uf.add(); // ground

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(seed);
        visited.add(seed);
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            BlockState state = level.getBlockState(p);
            if (!(state.getBlock() instanceof ElectricalBlock eb)) continue;
            if (!c.tooLarge && keys.size() >= maxBlocks) c.tooLarge = true;
            if (c.tooLarge) {
                // keep flood-filling cheaply (positions only) so the whole network belongs to this one
                // "too large" circuit; otherwise every seed would build another overlapping circuit
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (eb.terminalAt(state, d) < 0) continue;
                    BlockPos q = p.relative(d);
                    if (!level.isLoaded(q)) continue;
                    BlockState qs = level.getBlockState(q);
                    if (qs.getBlock() instanceof ElectricalBlock qb && qb.terminalAt(qs, d.getOpposite()) >= 0
                            && visited.size() < maxBlocks * 4 && visited.add(q)) {
                        queue.add(q);
                    }
                }
                continue;
            }
            int[] pk = keysFor(keys, uf, p, state, eb);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int t = eb.terminalAt(state, d);
                if (t < 0) continue;
                BlockPos q = p.relative(d);
                if (!level.isLoaded(q)) continue;
                BlockState qs = level.getBlockState(q);
                if (!(qs.getBlock() instanceof ElectricalBlock qb)) continue;
                int tq = qb.terminalAt(qs, d.getOpposite());
                if (tq < 0) continue;
                int[] qk = keysFor(keys, uf, q, qs, qb);
                uf.union(pk[t], qk[tq]);
                if (visited.add(q)) queue.add(q);
            }
        }

        // assign node numbers
        Set<Circuit> stale = new HashSet<>();
        Map<Integer, Integer> rootToNode = new HashMap<>();
        rootToNode.put(uf.find(0), 0);
        int next = 1;
        for (Map.Entry<BlockPos, int[]> e : keys.entrySet()) {
            int[] k = e.getValue();
            int[] nodes = new int[k.length];
            for (int i = 0; i < k.length; i++) {
                int root = uf.find(k[i]);
                Integer node = rootToNode.get(root);
                if (node == null) {
                    node = next++;
                    rootToNode.put(root, node);
                }
                nodes[i] = node;
            }
            c.nodeMap.put(e.getKey(), nodes);
            claim(e.getKey(), c, stale);
            if (!c.tooLarge && level.getBlockEntity(e.getKey()) instanceof ComponentBlockEntity be) {
                c.components.add(be);
                be.setCircuit(c);
            }
        }
        if (c.tooLarge) {
            for (BlockPos p : visited) {
                if (c.nodeMap.containsKey(p)) continue;
                c.nodeMap.put(p, new int[0]);
                claim(p, c, stale);
            }
        }
        // circuits that lost positions to this one are stale: drop them and rebuild their rest next tick
        for (Circuit old : stale) {
            old.removed = true;
            for (ComponentBlockEntity be : old.components) be.setCircuit(null);
            for (BlockPos q : old.nodeMap.keySet()) {
                if (byPos.get(q) == old) {
                    byPos.remove(q);
                    dirty.add(q);
                }
            }
        }
        c.nodeCount = next;
        c.voltages = new double[next];
        // the dense solver costs O(n^3): refuse to simulate huge circuits instead of freezing the server
        if (next > Config.maxCircuitNodes()) c.tooLarge = true;
        return c;
    }

    private void claim(BlockPos p, Circuit c, Set<Circuit> stale) {
        Circuit old = byPos.put(p, c);
        if (old != null && old != c && !old.removed) stale.add(old);
    }

    /** Number of circuits currently tracked (for tests and debugging). */
    public int circuitCount() {
        return circuits.size();
    }

    /** Number of live circuits that own at least one block inside the given box (inclusive). */
    public int circuitCountWithin(BlockPos min, BlockPos max) {
        rebuildIfNeeded();
        int n = 0;
        for (Circuit c : circuits) {
            if (c.removed) continue;
            for (BlockPos p : c.nodeMap.keySet()) {
                if (p.getX() >= min.getX() && p.getX() <= max.getX() && p.getY() >= min.getY() && p.getY() <= max.getY()
                        && p.getZ() >= min.getZ() && p.getZ() <= max.getZ()) {
                    n++;
                    break;
                }
            }
        }
        return n;
    }

    private static int[] keysFor(Map<BlockPos, int[]> keys, UnionFind uf, BlockPos p, BlockState state, ElectricalBlock eb) {
        int[] k = keys.get(p);
        if (k != null) return k;
        int count = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) count = Math.max(count, eb.terminalAt(state, d) + 1);
        k = new int[count];
        for (int i = 0; i < count; i++) {
            k[i] = uf.add();
            if (eb.isGroundTerminal(state, i)) uf.union(k[i], 0);
        }
        keys.put(p.immutable(), k);
        return k;
    }

    private static final class UnionFind {
        private int[] parent = new int[64];
        private int size;

        int add() {
            if (size == parent.length) parent = java.util.Arrays.copyOf(parent, size * 2);
            parent[size] = size;
            return size++;
        }

        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return;
            if (rb == find(0)) parent[ra] = rb; // keep ground as root when possible
            else parent[rb] = ra;
        }
    }
}
