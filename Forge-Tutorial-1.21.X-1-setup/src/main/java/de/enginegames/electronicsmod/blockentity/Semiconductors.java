package de.enginegames.electronicsmod.blockentity;

import de.enginegames.electronicsmod.block.LedBlock;
import de.enginegames.electronicsmod.block.LedColor;
import de.enginegames.electronicsmod.block.StatefulComponentBlock;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.sim.BjtElement;
import de.enginegames.electronicsmod.sim.DiodeElement;
import de.enginegames.electronicsmod.sim.MosfetElement;
import de.enginegames.electronicsmod.sim.OpAmpElement;
import de.enginegames.electronicsmod.sim.SimElement;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Diodes, LEDs, transistors and operational amplifiers. */
public final class Semiconductors {
    private Semiconductors() {
    }

    /** Silicon diode (1N4007-like) or LED, depending on the block. */
    public static class Diode extends ComponentBlockEntity {
        public static final double LED_NOMINAL = 0.020;
        private final DiodeElement el;
        private final LedColor led;

        public Diode(BlockPos pos, BlockState state) {
            super(ModBlockEntities.DIODE.get(), pos, state, 0);
            led = state.getBlock() instanceof LedBlock lb ? lb.color() : null;
            el = led != null ? new DiodeElement(led.forwardVoltage, 12) : new DiodeElement(0.7, 0.1);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double i = isActive() ? el.getCurrent() : 0;
            if (led != null) {
                int light = i < 0.0003 ? 0 : (int) Math.max(1, Math.min(15, Math.ceil(15 * i / LED_NOMINAL)));
                BlockState s = getBlockState();
                if (s.getValue(StatefulComponentBlock.LIGHT) != light) {
                    deferState(deferred, s.setValue(StatefulComponentBlock.LIGHT, light), Block.UPDATE_CLIENTS);
                }
                checkOverload(level, i > 0.040, i > 0.150, 30, deferred);
            } else {
                checkOverload(level, i > 1.0, i > 5.0, 60, deferred);
            }
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable(el.isConducting() ? "info.electronicsmod.conducting" : "info.electronicsmod.blocking"));
            if (led != null) {
                info.add(Component.translatable("info.electronicsmod.led_vf", Units.format(led.forwardVoltage, "V"),
                        Units.format(LED_NOMINAL, "A")));
            }
        }
    }

    /** NPN bipolar transistor (BC547-like). Block: front = collector, left = base, back = emitter. */
    public static class Bjt extends ComponentBlockEntity {
        private final BjtElement el = new BjtElement(150);

        public Bjt(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BJT.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double p = isActive() ? el.getPower() : 0;
            double ic = Math.abs(el.getCollectorCurrent());
            checkOverload(level, p > 0.5 || ic > 0.2, p > 5 || ic > 1.0, 40, deferred);
        }

        @Override
        public double measureCurrent() {
            return isActive() ? el.getCollectorCurrent() : 0;
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.bjt_mode." + el.getMode().name().toLowerCase()));
            info.add(Component.literal("Ib = " + Units.format(el.getBaseCurrent(), "A") + "  Ic = "
                    + Units.format(el.getCollectorCurrent(), "A") + "  Uce = " + Units.format(el.getVce(), "V")));
        }
    }

    /** N-channel MOSFET (IRLZ44-like). Block: front = drain, left = gate, back = source. */
    public static class Mosfet extends ComponentBlockEntity {
        private final MosfetElement el = new MosfetElement(2.0, 0.03);

        public Mosfet(BlockPos pos, BlockState state) {
            super(ModBlockEntities.MOSFET.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double i = Math.abs(el.getCurrent());
            checkOverload(level, i > 20, i > 60, 40, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable(el.isOn() ? "info.electronicsmod.mosfet_on" : "info.electronicsmod.mosfet_off"));
            info.add(Component.literal("Ugs = " + Units.format(el.getVgs(), "V") + "  Id = " + Units.format(el.getCurrent(), "A")));
        }
    }

    /** Op-amp with internal ±12 V supply. Block: back = +in, left = -in, front = output. */
    public static class OpAmp extends ComponentBlockEntity {
        private final OpAmpElement el = new OpAmpElement(1e5, 12, -12);

        public OpAmp(BlockPos pos, BlockState state) {
            super(ModBlockEntities.OP_AMP.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public int[] mapNodes(int[] t) {
            // block terminals: 0 front (out), 1 left (-), 2 back (+) -> element (+, -, out)
            return new int[]{t[2], t[1], t[0]};
        }

        @Override
        public double measureVoltage() {
            return el.getOutputVoltage();
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.opamp_mode." + el.getMode().name().toLowerCase()));
            info.add(Component.literal("Ud = " + Units.format(el.getVoltage(), "V") + "  Ua = " + Units.format(el.getOutputVoltage(), "V")));
        }
    }
}
