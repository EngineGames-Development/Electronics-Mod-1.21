package de.enginegames.electronicsmod;

import net.minecraftforge.common.ForgeConfigSpec;

/** Common configuration (config/electronicsmod-common.toml). */
public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue BURNOUT = BUILDER
            .comment("Components burn out when they are overloaded (too much power, current or voltage).")
            .define("componentBurnout", true);

    private static final ForgeConfigSpec.IntValue SUBSTEPS = BUILDER
            .comment("Simulation sub-steps per game tick. Higher = more accurate RC curves, more CPU.")
            .defineInRange("simulationSubsteps", 2, 1, 20);

    private static final ForgeConfigSpec.IntValue MAX_BLOCKS = BUILDER
            .comment("Maximum number of blocks in one circuit. Larger circuits are not simulated.")
            .defineInRange("maxCircuitBlocks", 4096, 16, 100_000);

    private static final ForgeConfigSpec.IntValue MAX_NODES = BUILDER
            .comment("Maximum number of electrical nodes in one circuit. The solver cost grows with the cube of",
                    "this number, so large values can freeze a server. Larger circuits are not simulated.")
            .defineInRange("maxCircuitNodes", 256, 8, 2000);

    private static final ForgeConfigSpec.DoubleValue BATTERY_CAPACITY = BUILDER
            .comment("Capacity of a 9V battery in mAh.")
            .defineInRange("batteryCapacityMah", 500.0, 1.0, 1_000_000.0);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {
    }

    public static boolean burnout() {
        return SPEC.isLoaded() ? BURNOUT.get() : true;
    }

    public static int substeps() {
        return SPEC.isLoaded() ? SUBSTEPS.get() : 2;
    }

    private static volatile Integer testMaxBlocks;

    public static int maxCircuitBlocks() {
        if (testMaxBlocks != null) return testMaxBlocks;
        return SPEC.isLoaded() ? MAX_BLOCKS.get() : 4096;
    }

    /** GameTests only: temporarily lower the block limit (null = use the config). */
    public static void overrideMaxCircuitBlocksForTests(Integer value) {
        testMaxBlocks = value;
    }

    public static int maxCircuitNodes() {
        return SPEC.isLoaded() ? MAX_NODES.get() : 256;
    }

    /** Battery capacity in Coulomb. */
    public static double batteryCapacity() {
        return (SPEC.isLoaded() ? BATTERY_CAPACITY.get() : 500.0) * 3.6;
    }
}
