package de.enginegames.electronicsmod.blockentity;

import de.enginegames.electronicsmod.Config;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.sim.SimElement;
import de.enginegames.electronicsmod.sim.VoltageSourceElement;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Battery, solar cell, lab power supply, function generator and redstone-to-voltage converter. */
public final class Sources {
    private Sources() {
    }

    /** 9 V block battery. 'value' = state of charge 0..1. Rechargeable by applying a higher voltage. */
    public static class Battery extends ComponentBlockEntity {
        public static final double NOMINAL = 9.0;
        private final VoltageSourceElement el = new VoltageSourceElement(NOMINAL, 1.5);
        private double lastShown = -1;

        public Battery(BlockPos pos, BlockState state) {
            super(ModBlockEntities.BATTERY.get(), pos, state, 1.0);
        }

        public static double emf(double soc) {
            if (soc <= 0) return 0;
            if (soc < 0.1) return NOMINAL * 0.8 * soc / 0.1;
            return NOMINAL * (0.8 + 0.2 * soc);
        }

        @Override
        protected double sanitizeValue(double v) {
            return clamp(v, 0, 1, 1);
        }

        @Override
        public SimElement element() {
            el.setEmf(emf(value));
            return el;
        }

        @Override
        public void afterSubstep(double dt) {
            double capacity = Config.batteryCapacity(); // Coulomb
            value = Math.max(0, Math.min(1, value - el.getCurrent() * dt / capacity));
            el.setEmf(emf(value));
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double i = Math.abs(el.getCurrent());
            checkOverload(level, i > 2.0, false, 100, deferred);
            if (Math.abs(lastShown - value) > 0.002) {
                lastShown = value;
                setChanged();
            }
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.battery", Math.round(value * 100), Units.format(emf(value), "V")));
        }
    }

    /** Solar cell: up to 6 V, inner resistance 30 Ohm, depends on sky light. */
    public static class Solar extends ComponentBlockEntity {
        private final VoltageSourceElement el = new VoltageSourceElement(0, 30);
        private int light;

        public Solar(BlockPos pos, BlockState state) {
            super(ModBlockEntities.SOLAR.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void prepare(ServerLevel level, long time) {
            if (time % 20 == 0 || light == 0) {
                int sky = level.getBrightness(LightLayer.SKY, worldPosition.above()) - level.getSkyDarken();
                if (level.isRaining()) sky -= 4;
                light = Math.max(0, Math.min(15, sky));
            }
            el.setEmf(6.0 * light / 15.0);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.solar", light, Units.format(el.getEmf(), "V")));
        }
    }

    /** Lab power supply 0..30 V with over current protection. */
    public static class PowerSupply extends ComponentBlockEntity {
        public static final double MAX_VOLTAGE = 30;
        public static final double CURRENT_LIMIT = 5;
        private final VoltageSourceElement el = new VoltageSourceElement(5, 0.02);
        private boolean on = true;
        private boolean tripped;
        private double shownCurrent;
        private double shownVoltage;

        public PowerSupply(BlockPos pos, BlockState state) {
            super(ModBlockEntities.POWER_SUPPLY.get(), pos, state, 5.0);
        }

        public boolean isOn() {
            return on;
        }

        public boolean isTripped() {
            return tripped;
        }

        public double shownCurrent() {
            return shownCurrent;
        }

        public double shownVoltage() {
            return shownVoltage;
        }

        @Override
        protected double sanitizeValue(double v) {
            return clamp(v, 0, MAX_VOLTAGE, 5);
        }

        @Override
        public SimElement element() {
            el.setEmf(value);
            el.setEnabled(on && !tripped);
            return el;
        }

        @Override
        public boolean hasUseAction() {
            return true;
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            if (tripped) {
                tripped = false;
            } else {
                on = !on;
            }
            if (level != null) level.playSound(null, worldPosition, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5f, on ? 1.2f : 0.8f);
            player.displayClientMessage(Component.translatable(on ? "message.electronicsmod.psu_on" : "message.electronicsmod.psu_off",
                    Units.format(value, "V")), true);
            sync();
        }

        @Override
        public Component adjust(Player player, int direction) {
            double step = player.isShiftKeyDown() ? 0.1 : 0.5;
            value = Math.max(0, Math.min(MAX_VOLTAGE, Math.round((value + direction * step) * 10) / 10.0));
            sync();
            return Component.translatable("message.electronicsmod.psu_voltage", Units.format(value, "V"));
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double i = on && !tripped ? el.getCurrent() : 0;
            if (Math.abs(i) > CURRENT_LIMIT) {
                tripped = true;
                level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 1f, 2f);
                sync();
                return;
            }
            double v = on && !tripped ? el.getVoltage() : 0;
            boolean changed = Math.abs(i - shownCurrent) > 0.0005 || Math.abs(v - shownVoltage) > 0.005;
            if (changed) {
                shownCurrent = i;
                shownVoltage = v;
            }
            throttledSync(changed);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.psu", Units.format(value, "V"), Units.format(CURRENT_LIMIT, "A"),
                    Component.translatable(tripped ? "info.electronicsmod.ocp" : on ? "info.electronicsmod.on" : "info.electronicsmod.off")));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putBoolean("on", on);
            tag.putBoolean("tripped", tripped);
            tag.putDouble("si", shownCurrent);
            tag.putDouble("sv", shownVoltage);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            if (tag.contains("on")) on = tag.getBoolean("on");
            tripped = tag.getBoolean("tripped");
            shownCurrent = clamp(tag.getDouble("si"), -1e6, 1e6, 0);
            shownVoltage = clamp(tag.getDouble("sv"), -1e6, 1e6, 0);
            super.loadAdditional(tag, r);
        }
    }

    /** Function generator: square, sine, triangle, sawtooth; unipolar 0..amplitude. */
    public static class FunctionGenerator extends ComponentBlockEntity {
        public static final double[] FREQUENCIES = {0.1, 0.2, 0.5, 1, 2, 5};
        public static final double[] AMPLITUDES = {1, 2, 3.3, 5, 9, 12};
        public static final String[] WAVES = {"square", "sine", "triangle", "sawtooth"};
        private final VoltageSourceElement el = new VoltageSourceElement(0, 50);
        private int wave;
        private int freqIndex = 3;
        private int ampIndex = 3;

        public FunctionGenerator(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FUNCTION_GENERATOR.get(), pos, state, 0);
        }

        public int wave() {
            return wave;
        }

        public double frequency() {
            return FREQUENCIES[freqIndex];
        }

        public double amplitude() {
            return AMPLITUDES[ampIndex];
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void beforeSubstep(double time) {
            double phase = (time * frequency()) % 1.0;
            double a = amplitude();
            double v = switch (wave) {
                case 0 -> phase < 0.5 ? a : 0;
                case 1 -> a * 0.5 * (1 + Math.sin(2 * Math.PI * phase));
                case 2 -> a * (phase < 0.5 ? 2 * phase : 2 - 2 * phase);
                default -> a * phase;
            };
            el.setEmf(v);
        }

        @Override
        public boolean hasUseAction() {
            return true;
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            if (sneaking) ampIndex = (ampIndex + 1) % AMPLITUDES.length;
            else wave = (wave + 1) % WAVES.length;
            sync();
            player.displayClientMessage(status(), true);
        }

        @Override
        public Component adjust(Player player, int direction) {
            freqIndex = Math.max(0, Math.min(FREQUENCIES.length - 1, freqIndex + direction));
            sync();
            return status();
        }

        private Component status() {
            return Component.translatable("message.electronicsmod.fg_status",
                    Component.translatable("wave.electronicsmod." + WAVES[wave]),
                    Units.format(frequency(), "Hz"), Units.format(amplitude(), "V"));
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(status());
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putInt("wave", wave);
            tag.putInt("freq", freqIndex);
            tag.putInt("amp", ampIndex);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            wave = Math.floorMod(tag.getInt("wave"), WAVES.length);
            if (tag.contains("freq")) freqIndex = Math.max(0, Math.min(FREQUENCIES.length - 1, tag.getInt("freq")));
            if (tag.contains("amp")) ampIndex = Math.max(0, Math.min(AMPLITUDES.length - 1, tag.getInt("amp")));
            super.loadAdditional(tag, r);
        }
    }

    /** Redstone to voltage: 1 V per redstone level (0..15 V) against ground. */
    public static class RedstoneInput extends ComponentBlockEntity {
        private final VoltageSourceElement el = new VoltageSourceElement(0, 10);
        private int signal;

        public RedstoneInput(BlockPos pos, BlockState state) {
            super(ModBlockEntities.REDSTONE_INPUT.get(), pos, state, 0);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public void prepare(ServerLevel level, long time) {
            signal = level.getBestNeighborSignal(worldPosition);
            el.setEmf(signal);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.redstone_in", signal, Units.format(signal, "V")));
        }
    }
}
