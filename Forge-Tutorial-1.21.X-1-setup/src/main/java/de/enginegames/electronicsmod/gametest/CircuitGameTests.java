package de.enginegames.electronicsmod.gametest;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.block.StatefulComponentBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.blockentity.PassiveParts;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import de.enginegames.electronicsmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;

/**
 * In-world tests: build real circuits and check the simulation.
 * Run with: ./gradlew runGameTestServer
 */
@GameTestHolder(ElectronicsMod.MOD_ID)
@Mod.EventBusSubscriber(modid = ElectronicsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CircuitGameTests {
    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        event.register(CircuitGameTests.class);
    }

    private static final String FLOOR = "electronicsmod:test_floor";

    private static void place(GameTestHelper h, int x, int z, Block block, Direction facing, boolean soldered) {
        BlockState s = block.defaultBlockState();
        if (s.hasProperty(ComponentBlock.FACING)) s = s.setValue(ComponentBlock.FACING, facing);
        if (s.hasProperty(ComponentBlock.SOLDERED)) s = s.setValue(ComponentBlock.SOLDERED, soldered);
        h.setBlock(new BlockPos(x, 1, z), s);
    }

    private static void wire(GameTestHelper h, int x, int z) {
        h.setBlock(new BlockPos(x, 1, z), ModBlocks.COPPER_WIRE.get().defaultBlockState());
    }

    /**
     * Battery(east) -> resistor -> LED -> wire loop back to battery minus.
     *   z=2:  [W][BAT>][R][LED<][W]
     *   z=3:  [W][W]   [W][W]   [W]
     */
    private static void ledLoop(GameTestHelper h, Block middle, boolean solder) {
        place(h, 1, 2, ModBlocks.BATTERY.get(), Direction.EAST, true);
        if (middle == ModBlocks.COPPER_WIRE.get()) wire(h, 2, 2);
        else place(h, 2, 2, middle, Direction.EAST, solder);
        place(h, 3, 2, ModBlocks.LED_RED.get(), Direction.WEST, solder);
        wire(h, 4, 2);
        for (int x = 0; x <= 4; x++) wire(h, x, 3);
        wire(h, 0, 2);
    }

    private static int light(GameTestHelper h, int x, int z) {
        BlockState s = h.getBlockState(new BlockPos(x, 1, z));
        return s.hasProperty(StatefulComponentBlock.LIGHT) ? s.getValue(StatefulComponentBlock.LIGHT) : -1;
    }

    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void ledLightsWithResistor(GameTestHelper h) {
        ledLoop(h, ModBlocks.RESISTOR.get(), true);
        h.runAfterDelay(2, () -> {
            PassiveParts.Resistor r = h.getBlockEntity(new BlockPos(2, 1, 2));
            r.setValue(330);
        });
        h.succeedWhen(() -> {
            int l = light(h, 3, 2);
            if (l < 10) throw new GameTestAssertException("LED light too low: " + l);
            ComponentBlockEntity led = h.getBlockEntity(new BlockPos(3, 1, 2));
            double i = led.measureCurrent();
            double expected = (9 - 1.8) / (330 + 12 + 1.5);
            if (Math.abs(i - expected) > 0.001) throw new GameTestAssertException("LED current " + i + " expected " + expected);
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 40)
    public static void unsolderedPartsDoNotConduct(GameTestHelper h) {
        ledLoop(h, ModBlocks.RESISTOR.get(), false);
        h.runAfterDelay(20, () -> {
            if (light(h, 3, 2) != 0) throw new GameTestAssertException("unsoldered LED must stay dark");
            h.succeed();
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 100)
    public static void ledWithoutResistorBurnsOut(GameTestHelper h) {
        // battery + directly into the LED anode, cathode back to battery minus
        place(h, 1, 2, ModBlocks.BATTERY.get(), Direction.EAST, true);
        place(h, 2, 2, ModBlocks.LED_RED.get(), Direction.WEST, true);
        wire(h, 3, 2);
        for (int x = 0; x <= 3; x++) wire(h, x, 3);
        wire(h, 0, 2);
        h.succeedWhenBlockPresent(ModBlocks.BURNT_COMPONENT.get(), new BlockPos(2, 1, 2));
    }

    /** A short circuit across the battery: the wire right next to the LED bypasses it, LED stays dark. */
    @GameTest(template = FLOOR, timeoutTicks = 40)
    public static void shortCircuitBypassesLed(GameTestHelper h) {
        ledLoop(h, ModBlocks.COPPER_WIRE.get(), true);
        h.runAfterDelay(20, () -> {
            if (light(h, 3, 2) != 0) throw new GameTestAssertException("shorted LED must stay dark");
            h.succeed();
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void circuitTopologyAndVoltage(GameTestHelper h) {
        ledLoop(h, ModBlocks.RESISTOR.get(), true);
        h.succeedWhen(() -> {
            BlockPos abs = h.absolutePos(new BlockPos(4, 1, 3));
            Circuit c = CircuitManager.get(h.getLevel()).circuitAt(abs);
            if (c == null) throw new GameTestAssertException("no circuit found");
            if (c.componentCount() != 3) throw new GameTestAssertException("expected 3 components, got " + c.componentCount());
            BlockPos bat = h.absolutePos(new BlockPos(1, 1, 2));
            double u = c.voltageAt(bat, 0) - c.voltageAt(bat, 1);
            if (u < 8.5 || u > 9.01) throw new GameTestAssertException("battery voltage " + u);
        });
    }

    /** Lever -> redstone input (1 V / level) -> 1 k -> voltage-to-redstone converter reads 15. */
    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void redstoneRoundTrip(GameTestHelper h) {
        h.setBlock(new BlockPos(1, 1, 1), Blocks.REDSTONE_BLOCK);
        place(h, 1, 2, ModBlocks.REDSTONE_INPUT.get(), Direction.NORTH, true);
        wire(h, 2, 2);
        place(h, 3, 2, ModBlocks.REDSTONE_OUTPUT.get(), Direction.NORTH, true);
        h.succeedWhen(() -> {
            int p = h.getBlockState(new BlockPos(3, 1, 2)).getValue(StatefulComponentBlock.POWER);
            if (p != 14 && p != 15) throw new GameTestAssertException("redstone output " + p);
        });
    }

    /** Power supply 12 V into an RC network; the capacitor must charge over time. */
    @GameTest(template = FLOOR, timeoutTicks = 200)
    public static void capacitorCharges(GameTestHelper h) {
        // PSU facing south: plus jack on its east side, minus on its west side
        place(h, 3, 2, ModBlocks.POWER_SUPPLY.get(), Direction.SOUTH, true);
        place(h, 4, 2, ModBlocks.RESISTOR.get(), Direction.EAST, true);
        place(h, 5, 2, ModBlocks.CAPACITOR.get(), Direction.WEST, true);
        wire(h, 6, 2);
        for (int x = 2; x <= 6; x++) wire(h, x, 3);
        wire(h, 2, 2);
        h.runAfterDelay(1, () -> {
            PassiveParts.Resistor r = h.getBlockEntity(new BlockPos(4, 1, 2));
            r.setValue(1000);
            ComponentBlockEntity c = h.getBlockEntity(new BlockPos(5, 1, 2));
            c.setValue(1000e-6); // tau = 1 s
        });
        h.runAfterDelay(30, () -> {
            ComponentBlockEntity c = h.getBlockEntity(new BlockPos(5, 1, 2));
            double v = c.measureVoltage();
            if (v < 3.0 || v > 4.6) throw new GameTestAssertException("capacitor after ~1.5 tau should be ~3.8 V (5 V supply): " + v);
        });
        h.runAfterDelay(140, () -> {
            ComponentBlockEntity c = h.getBlockEntity(new BlockPos(5, 1, 2));
            double v = c.measureVoltage();
            if (Math.abs(v - 5.0) > 0.05) throw new GameTestAssertException("capacitor should be full (5 V): " + v);
            h.succeed();
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 40)
    public static void oscilloscopeRecords(GameTestHelper h) {
        place(h, 1, 2, ModBlocks.BATTERY.get(), Direction.EAST, true);
        place(h, 2, 2, ModBlocks.OSCILLOSCOPE.get(), Direction.NORTH, true);
        place(h, 0, 2, ModBlocks.GROUND.get(), Direction.NORTH, true);
        h.runAfterDelay(20, () -> {
            Loads.Oscilloscope o = h.getBlockEntity(new BlockPos(2, 1, 2));
            double v = o.measureVoltage();
            if (Math.abs(v - 9) > 0.1) throw new GameTestAssertException("scope reads " + v);
            h.succeed();
        });
    }

    /** 12 V power supply -> 7805 -> 100 Ohm load: the load must see 5 V. */
    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void voltageRegulatorGivesFiveVolts(GameTestHelper h) {
        place(h, 3, 2, ModBlocks.POWER_SUPPLY.get(), Direction.SOUTH, true);
        place(h, 4, 2, ModBlocks.VOLTAGE_REGULATOR.get(), Direction.EAST, true);
        place(h, 5, 2, ModBlocks.RESISTOR.get(), Direction.EAST, true);
        int[][] wires = {{2, 2}, {2, 1}, {3, 1}, {4, 1}, {5, 1}, {6, 1}, {6, 2}};
        for (int[] w : wires) wire(h, w[0], w[1]);
        h.runAfterDelay(1, () -> {
            ComponentBlockEntity psu = h.getBlockEntity(new BlockPos(3, 1, 2));
            psu.setValue(12);
            ComponentBlockEntity r = h.getBlockEntity(new BlockPos(5, 1, 2));
            r.setValue(100);
        });
        h.succeedWhen(() -> {
            ComponentBlockEntity r = h.getBlockEntity(new BlockPos(5, 1, 2));
            double v = Math.abs(r.measureVoltage());
            if (Math.abs(v - 5.0) > 0.05) throw new GameTestAssertException("load voltage " + v);
        });
    }

    /** 9 V -> 1 k -> zener 5.1 V (cathode towards plus): the zener clamps to 5.1 V. */
    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void zenerClamps(GameTestHelper h) {
        place(h, 1, 2, ModBlocks.BATTERY.get(), Direction.EAST, true);
        place(h, 2, 2, ModBlocks.RESISTOR.get(), Direction.EAST, true);
        place(h, 3, 2, ModBlocks.ZENER_DIODE.get(), Direction.EAST, true);
        wire(h, 4, 2);
        for (int x = 0; x <= 4; x++) wire(h, x, 3);
        wire(h, 0, 2);
        h.succeedWhen(() -> {
            ComponentBlockEntity z = h.getBlockEntity(new BlockPos(3, 1, 2));
            double v = Math.abs(z.measureVoltage());
            if (Math.abs(v - 5.1) > 0.1) throw new GameTestAssertException("zener voltage " + v);
        });
    }

    /** NOT gate with grounded input drives an LED through a resistor. */
    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void notGateDrivesLed(GameTestHelper h) {
        place(h, 1, 2, ModBlocks.GROUND.get(), Direction.NORTH, true);
        place(h, 2, 2, ModBlocks.LOGIC_NOT.get(), Direction.EAST, true);
        place(h, 3, 2, ModBlocks.RESISTOR.get(), Direction.EAST, true);
        place(h, 4, 2, ModBlocks.LED_RED.get(), Direction.WEST, true);
        place(h, 5, 2, ModBlocks.GROUND.get(), Direction.NORTH, true);
        h.runAfterDelay(1, () -> {
            ComponentBlockEntity r = h.getBlockEntity(new BlockPos(3, 1, 2));
            r.setValue(330);
        });
        h.succeedWhen(() -> {
            if (light(h, 4, 2) <= 0) throw new GameTestAssertException("LED behind NOT gate should light");
        });
    }

    /** Regression test: editing a network larger than maxCircuitBlocks must not leak circuits. */
    @GameTest(template = FLOOR, timeoutTicks = 120, batch = "isolated_limits")
    public static void oversizedNetworkDoesNotLeak(GameTestHelper h) {
        de.enginegames.electronicsmod.Config.overrideMaxCircuitBlocksForTests(16);
        for (int x = 0; x < 8; x++) for (int z = 0; z < 7; z++) wire(h, x, z);
        CircuitManager m = CircuitManager.get(h.getLevel());
        int[] baseline = new int[1];
        h.runAfterDelay(2, () -> baseline[0] = m.circuitCount());
        for (int i = 0; i < 40; i++) {
            int tick = 3 + i * 2;
            boolean remove = i % 2 == 0;
            h.runAfterDelay(tick, () -> {
                if (remove) h.setBlock(new BlockPos(3, 1, 3), Blocks.AIR.defaultBlockState());
                else wire(h, 3, 3);
            });
        }
        h.runAfterDelay(90, () -> {
            int count = m.circuitCount();
            de.enginegames.electronicsmod.Config.overrideMaxCircuitBlocksForTests(null);
            Circuit c = m.circuitAt(h.absolutePos(new BlockPos(0, 1, 0)));
            if (c == null || !c.isTooLarge()) throw new GameTestAssertException("network should be marked too large");
            if (count > baseline[0] + 2) throw new GameTestAssertException("circuits leaked: " + baseline[0] + " -> " + count);
            h.succeed();
        });
    }

    /** The push button closes when used and releases itself after one second. */
    @GameTest(template = FLOOR, timeoutTicks = 60)
    public static void pushButtonReleases(GameTestHelper h) {
        place(h, 2, 2, ModBlocks.PUSH_BUTTON.get(), Direction.NORTH, true);
        BlockPos p = new BlockPos(2, 1, 2);
        h.runAfterDelay(2, () -> {
            ComponentBlockEntity be = h.getBlockEntity(p);
            be.onUse(null, false);
            if (!h.getBlockState(p).getValue(StatefulComponentBlock.POWERED)) throw new GameTestAssertException("button should close");
        });
        h.runAfterDelay(35, () -> {
            if (h.getBlockState(p).getValue(StatefulComponentBlock.POWERED)) throw new GameTestAssertException("button should release");
            h.succeed();
        });
    }
}
