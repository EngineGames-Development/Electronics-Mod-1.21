package de.enginegames.electronicsmod.blockentity;

import de.enginegames.electronicsmod.block.StatefulComponentBlock;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.sim.CapacitorElement;
import de.enginegames.electronicsmod.sim.InductorElement;
import de.enginegames.electronicsmod.sim.PotentiometerElement;
import de.enginegames.electronicsmod.sim.ResistorElement;
import de.enginegames.electronicsmod.sim.SimElement;
import de.enginegames.electronicsmod.util.Units;
import de.enginegames.electronicsmod.util.ValueSeries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Resistor, potentiometer, capacitor, fuse, switch and relay. */
public final class PassiveParts {
    private PassiveParts() {
    }

    public static class Resistor extends ComponentBlockEntity {
        public static final double RATED_POWER = 0.5;
        private final ResistorElement el = new ResistorElement(1000);

        public Resistor(BlockPos pos, BlockState state) {
            super(ModBlockEntities.RESISTOR.get(), pos, state, ValueSeries.RESISTOR.defaultValue());
        }

        @Override
        protected double sanitizeValue(double v) {
            return ValueSeries.RESISTOR.clamp(v);
        }

        @Override
        public SimElement element() {
            el.setResistance(value);
            return el;
        }

        @Override
        public double measureResistance() {
            return value;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double p = el.getPower();
            checkOverload(level, p > RATED_POWER, p > RATED_POWER * 10, 60, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.rated_power", Units.format(RATED_POWER, "W")));
        }
    }

    public static class Potentiometer extends ComponentBlockEntity {
        private final PotentiometerElement el = new PotentiometerElement(10_000, 0.5);
        private double position = 0.5;

        public Potentiometer(BlockPos pos, BlockState state) {
            super(ModBlockEntities.POTENTIOMETER.get(), pos, state, ValueSeries.POTENTIOMETER.defaultValue());
        }

        @Override
        protected double sanitizeValue(double v) {
            return ValueSeries.POTENTIOMETER.clamp(v);
        }

        @Override
        public SimElement element() {
            el.set(value, position);
            return el;
        }

        @Override
        public double measureResistance() {
            return value;
        }

        @Override
        public boolean hasUseAction() {
            return true;
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            player.displayClientMessage(adjust(player, sneaking ? -1 : 1), true);
        }

        @Override
        public Component adjust(Player player, int direction) {
            position = Math.max(0, Math.min(1, Math.round((position + direction * 0.05) * 100) / 100.0));
            sync();
            if (level != null) level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3f, 1.5f + (float) position * 0.5f);
            return Component.translatable("message.electronicsmod.pot_position", Math.round(position * 100),
                    Units.format(value * position, "Ω"), Units.format(value * (1 - position), "Ω"));
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double p = el.getPower();
            checkOverload(level, p > 1.0, p > 10.0, 60, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.wiper", Math.round(position * 100)));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putDouble("pos", position);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.loadAdditional(tag, r);
            if (tag.contains("pos")) position = clamp(tag.getDouble("pos"), 0, 1, 0.5);
        }
    }

    public static class Capacitor extends ComponentBlockEntity {
        public static final double RATED_VOLTAGE = 35;
        private final CapacitorElement el = new CapacitorElement(100e-6);

        public Capacitor(BlockPos pos, BlockState state) {
            super(ModBlockEntities.CAPACITOR.get(), pos, state, ValueSeries.CAPACITOR.defaultValue());
        }

        @Override
        protected double sanitizeValue(double v) {
            return ValueSeries.CAPACITOR.clamp(v);
        }

        @Override
        public SimElement element() {
            el.setCapacitance(value);
            return el;
        }

        @Override
        public double measureResistance() {
            return Double.POSITIVE_INFINITY;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double v = el.getStoredVoltage();
            // electrolytic: reverse polarity or over-voltage destroys it
            checkOverload(level, v < -1.5 || v > RATED_VOLTAGE, v < -6 || v > RATED_VOLTAGE * 1.5, 40, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.charge", Units.format(el.getStoredVoltage(), "V"),
                    Units.format(el.getEnergy(), "J")));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putDouble("vc", el.getStoredVoltage());
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.loadAdditional(tag, r);
            el.setStoredVoltage(clamp(tag.getDouble("vc"), -1000, 1000, 0));
        }
    }

    public static class Fuse extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(0.05);

        public Fuse(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FUSE.get(), pos, state, ValueSeries.FUSE.defaultValue());
        }

        @Override
        protected double sanitizeValue(double v) {
            return ValueSeries.FUSE.clamp(v);
        }

        @Override
        public SimElement element() {
            return el;
        }

        @Override
        public double measureResistance() {
            return 0.05;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            if (Math.abs(el.getCurrent()) > value) deferred.add(this::burnOut);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.fuse_rating", Units.format(value, "A")));
        }
    }

    /** Toggle switch (right click) or relay (closed while powered by redstone). */
    public static class Switch extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(Double.POSITIVE_INFINITY);

        public Switch(BlockPos pos, BlockState state) {
            super(ModBlockEntities.SWITCH.get(), pos, state, 0);
        }

        private boolean isRelay() {
            return getBlockState().is(ModBlocks.RELAY.get());
        }

        private boolean isButton() {
            return getBlockState().is(ModBlocks.PUSH_BUTTON.get());
        }

        private boolean closed() {
            return getBlockState().getValue(StatefulComponentBlock.POWERED);
        }

        @Override
        public SimElement element() {
            el.setResistance(closed() ? 0.01 : Double.POSITIVE_INFINITY);
            return el;
        }

        @Override
        public double measureResistance() {
            return closed() ? 0.01 : Double.POSITIVE_INFINITY;
        }

        @Override
        public void prepare(ServerLevel level, long time) {
            if (isButton()) return; // released by a scheduled block tick, see StatefulComponentBlock.Powered
            if (!isRelay()) return;
            boolean signal = level.hasNeighborSignal(worldPosition);
            if (signal != closed()) {
                level.setBlock(worldPosition, getBlockState().setValue(StatefulComponentBlock.POWERED, signal), Block.UPDATE_CLIENTS);
                level.playSound(null, worldPosition, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.4f, signal ? 1.8f : 1.4f);
            }
        }

        @Override
        public boolean hasUseAction() {
            return !isRelay();
        }

        @Override
        public void onUse(Player player, boolean sneaking) {
            if (level == null || isRelay()) return;
            if (isButton()) {
                // scheduled ticks are saved with the chunk, so the button always releases
                level.scheduleTick(worldPosition, getBlockState().getBlock(), 20);
                if (!closed()) {
                    level.setBlock(worldPosition, getBlockState().setValue(StatefulComponentBlock.POWERED, true), Block.UPDATE_ALL);
                    level.playSound(null, worldPosition, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.4f, 0.7f);
                }
                return;
            }
            boolean on = !closed();
            level.setBlock(worldPosition, getBlockState().setValue(StatefulComponentBlock.POWERED, on), Block.UPDATE_ALL);
            level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, on ? 0.6f : 0.5f);
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            checkOverload(level, Math.abs(el.getCurrent()) > 10, Math.abs(el.getCurrent()) > 50, 40, deferred);
        }
    }

    /** Inductor (coil). 'value' = inductance in Henry. */
    public static class Inductor extends ComponentBlockEntity {
        private final InductorElement el = new InductorElement(1.0);

        public Inductor(BlockPos pos, BlockState state) {
            super(ModBlockEntities.INDUCTOR.get(), pos, state, ValueSeries.INDUCTOR.defaultValue());
        }

        @Override
        protected double sanitizeValue(double v) {
            return ValueSeries.INDUCTOR.clamp(v);
        }

        @Override
        public SimElement element() {
            el.setInductance(value);
            return el;
        }

        @Override
        public double measureResistance() {
            return 0;
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double i = Math.abs(el.getStoredCurrent());
            checkOverload(level, i > 3, i > 15, 60, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.inductor", Units.format(el.getStoredCurrent(), "A"),
                    Units.format(el.getEnergy(), "J")));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.saveAdditional(tag, r);
            tag.putDouble("il", el.getStoredCurrent());
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
            super.loadAdditional(tag, r);
            el.setStoredCurrent(clamp(tag.getDouble("il"), -1000, 1000, 0));
        }
    }

    /** Light dependent resistor: about 1 MOhm in the dark, 1 kOhm in bright light. */
    public static class Photoresistor extends ComponentBlockEntity {
        private final ResistorElement el = new ResistorElement(1e6);
        private int light = -1;

        public Photoresistor(BlockPos pos, BlockState state) {
            super(ModBlockEntities.PHOTORESISTOR.get(), pos, state, 0);
        }

        private double resistance() {
            return 1e6 * Math.pow(10, -3.0 * Math.max(0, light) / 15.0);
        }

        @Override
        public SimElement element() {
            el.setResistance(resistance());
            return el;
        }

        @Override
        public void prepare(ServerLevel level, long time) {
            if (light < 0 || time % 5 == 0) light = level.getMaxLocalRawBrightness(worldPosition);
        }

        @Override
        public double measureResistance() {
            return resistance();
        }

        @Override
        public void afterTick(ServerLevel level, Circuit c, List<Runnable> deferred) {
            double p = el.getPower();
            checkOverload(level, p > 0.2, p > 2, 40, deferred);
        }

        @Override
        public void appendInfo(List<Component> info) {
            info.add(Component.translatable("info.electronicsmod.ldr", Math.max(0, light), Units.format(resistance(), "Ω")));
        }
    }
}
