package de.enginegames.electronicsmod.blockentity;

import de.enginegames.electronicsmod.block.StatefulComponentBlock;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.menu.OscilloscopeMenu;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.sim.ResistorElement;
import de.enginegames.electronicsmod.sim.SimElement;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Lamp, buzzer, panel meter, voltage-to-redstone converter and oscilloscope. */
public final class Loads {
    private Loads() {
    }

    /** 12 V / 6 W incandescent lamp. */
    public static class Lamp extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(24);

        public Lamp(BlockPos pos, BlockState state) {
            super(ModBlockEntities.LAMP.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public double measureResistance() {
            return 24;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double p = el.getPower();
            int light = p < 0.05 ? 0 : (int) Math.max(1, Math.min(15, Math.round(15 * p / 6.0)));
            BlockState s = getBlockState();
            if (s.getValue(StatefulComponentBlock.LIGHT) != light) {
                deferState(deferred, s.setValue(StatefulComponentBlock.LIGHT, light), Block.UPDATE_CLIENTS);
            }
            checkOverload(level, p > 12, p > 40, 40, deferred);
        }
    }

    /** Piezo buzzer: beeps when current flows, pitch depends on the voltage. */
    public static class Buzzer extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(150);

        public Buzzer(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BUZZER.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public double measureResistance() {
            return 150;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double v = Math.abs(el.getVoltage());
            if (Math.abs(el.getCurrent()) > 0.005 && level.getGameTime() % 4 == 0) {
                float pitch = (float) Math.max(0.5, Math.min(2.0, 0.5 + v / 10.0));
                level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.4f, pitch);
            }
            checkOverload(level, el.getPower() > 1.5, el.getPower() > 10, 40, deferred);
        }
    }

    /** Panel meter with display: voltmeter (1 MOhm) or ammeter (10 mOhm). */
    public static class PanelMeter extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(1e6);
        private boolean ammeter;
        private double reading;

        public PanelMeter(BlockPos pos, BlockState state) {
            super(ModBlockEntities.PANEL_METER.get(), pos, state, 0);
        }

        public boolean isAmmeter() {
            return ammeter;
        }

        public double reading() {
            return reading;
        }

        @Override
        public SimElement element() {
            el.setResistance(ammeter ? 0.01 : 1e6);
            return el;
        }

        @Override
        public boolean hasUseAction() {
            return true;
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            ammeter = !ammeter;
            if (level != null) level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3f, 1.2f);
            player.displayClientMessage(Component.translatable(ammeter ? "message.electronicsmod.meter_ammeter" : "message.electronicsmod.meter_voltmeter"), true);
            sync();
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double r = ammeter ? el.getCurrent() : el.getVoltage();
            boolean changed = Math.abs(r - reading) > Math.max(1e-4, Math.abs(reading) * 0.002);
            if (changed) reading = r;
            throttledSync(changed);
            if (ammeter) checkOverload(level, Math.abs(r) > 10, Math.abs(r) > 30, 20, deferred);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putBoolean("amp", ammeter);
            tag.putDouble("reading", reading);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            ammeter = tag.getBoolean("amp");
            reading = clamp(tag.getDouble("reading"), -1e9, 1e9, 0);
            super.loadAdditional(tag, r);
        }
    }

    /** Voltage to redstone: emits 1 redstone level per volt (high impedance input). */
    public static class RedstoneOutput extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(1e6);

        public RedstoneOutput(BlockPos pos, BlockState state) {
            super(ModBlockEntities.REDSTONE_OUTPUT.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            int power = (int) Math.max(0, Math.min(15, Math.floor(el.getVoltage() + 0.05)));
            BlockState s = getBlockState();
            if (s.getValue(StatefulComponentBlock.POWER) != power) {
                deferState(deferred, s.setValue(StatefulComponentBlock.POWER, power), Block.UPDATE_ALL);
            }
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.redstone_out", getBlockState().getValue(StatefulComponentBlock.POWER)));
        }
    }

    /** Single channel oscilloscope measuring its probe node against ground. */
    public static class Oscilloscope extends ComponentBlockEntity implements MenuProvider {
        public static final int SAMPLES = 100;
        public static final int[] TIMEBASE_TICKS = {1, 2, 5, 10, 20};
        public static final double[] VOLTS_PER_DIV = {0.1, 0.2, 0.5, 1, 2, 5, 10};
        public static final int DATA_SIZE = SAMPLES + 3;

        private final ResistorElement el = new ResistorElement(1e6);
        private final short[] buffer = new short[SAMPLES];
        private int head;
        private int timebase = 1;
        private int vdiv = 4;
        private int tickCounter;

        private final ContainerData data = new ContainerData() {
            @Override
            public int get(int i) {
                if (i < SAMPLES) return buffer[(head + i) % SAMPLES];
                if (i == SAMPLES) return timebase;
                if (i == SAMPLES + 1) return vdiv;
                return buffer[(head + SAMPLES - 1) % SAMPLES];
            }

            @Override
            public void set(int i, int v) {
                if (i == SAMPLES) timebase = Math.max(0, Math.min(TIMEBASE_TICKS.length - 1, v));
                if (i == SAMPLES + 1) vdiv = Math.max(0, Math.min(VOLTS_PER_DIV.length - 1, v));
            }

            @Override
            public int getCount() {
                return DATA_SIZE;
            }
        };

        public Oscilloscope(BlockPos pos, BlockState state) {
            super(ModBlockEntities.OSCILLOSCOPE.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            if (++tickCounter >= TIMEBASE_TICKS[timebase]) {
                tickCounter = 0;
                double v = el.getVoltage();
                buffer[head] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(v * 100)));
                head = (head + 1) % SAMPLES;
            }
        }

        @Override
        public boolean hasUseAction() {
            return true;
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            player.openMenu(this);
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.electronicsmod.oscilloscope");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new OscilloscopeMenu(id, inv, data, ContainerLevelAccess.create(player.level(), worldPosition));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putInt("tb", timebase);
            tag.putInt("vdiv", vdiv);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            timebase = Math.max(0, Math.min(TIMEBASE_TICKS.length - 1, tag.getInt("tb")));
            if (tag.contains("vdiv")) vdiv = Math.max(0, Math.min(VOLTS_PER_DIV.length - 1, tag.getInt("vdiv")));
            super.loadAdditional(tag, r);
        }
    }
}
