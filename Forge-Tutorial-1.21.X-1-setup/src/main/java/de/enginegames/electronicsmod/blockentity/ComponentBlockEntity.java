package de.enginegames.electronicsmod.blockentity;

import de.enginegames.electronicsmod.Config;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModDataComponents;
import de.enginegames.electronicsmod.sim.SimElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Base block entity for every simulated component. */
public abstract class ComponentBlockEntity extends BlockEntity {
    protected double value;
    private final double defaultValue;
    private Circuit circuit;
    private int overloadTicks;
    private int syncCooldown;

    protected ComponentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, double defaultValue) {
        super(type, pos, state);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    /** The simulation element; may be null if the component has nothing to simulate. */
    public abstract SimElement element();

    public Circuit getCircuit() {
        return circuit;
    }

    public void setCircuit(Circuit circuit) {
        this.circuit = circuit;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = sanitizeValue(value);
        sync();
    }

    /**
     * Validates the primary value. Values can come from untrusted sources (item data components
     * sent by creative clients, edited NBT), so non-finite values are replaced and subclasses clamp
     * to their physical range.
     */
    protected double sanitizeValue(double v) {
        return Double.isFinite(v) ? v : defaultValue;
    }

    /** Helper for subclasses: finite and inside [min, max], otherwise 'fallback'. */
    protected static double clamp(double v, double min, double max, double fallback) {
        if (!Double.isFinite(v)) return fallback;
        return Math.max(min, Math.min(max, v));
    }

    /** Only operators may write raw block entity data (e.g. via the block_entity_data component). */
    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public boolean isSoldered() {
        BlockState s = getBlockState();
        return !s.hasProperty(ComponentBlock.SOLDERED) || s.getValue(ComponentBlock.SOLDERED);
    }

    /** Whether the element takes part in the simulation (unsoldered parts are open circuits). */
    public boolean isActive() {
        return isSoldered();
    }

    /** Maps block terminal nodes to element terminal order. Single terminal blocks use ground as 2nd pole. */
    public int[] mapNodes(int[] terminalNodes) {
        if (terminalNodes.length == 1) return new int[]{terminalNodes[0], 0};
        return terminalNodes;
    }

    // --- simulation hooks ---------------------------------------------------------------

    /** Called once per tick before solving. Update element parameters here. */
    public void prepare(ServerLevel level, long gameTime) {
    }

    public void beforeSubstep(double time) {
    }

    public void afterSubstep(double dt) {
    }

    /** Called after all substeps; world changes must be added to 'deferred'. */
    public void afterTick(ServerLevel level, Circuit circuit, List<Runnable> deferred) {
    }

    // --- interaction --------------------------------------------------------------------

    public boolean hasUseAction() {
        return false;
    }

    public void onUse(Player player, boolean sneaking) {
    }

    /** Screwdriver adjustment, direction +1 or -1. Returns the message to show or null. */
    public Component adjust(Player player, int direction) {
        return null;
    }

    // --- measurement --------------------------------------------------------------------

    public double measureVoltage() {
        SimElement e = element();
        return e == null || !isActive() ? 0 : e.getVoltage();
    }

    public double measureCurrent() {
        SimElement e = element();
        return e == null || !isActive() ? 0 : e.getCurrent();
    }

    public double measurePower() {
        SimElement e = element();
        return e == null || !isActive() ? 0 : Math.abs(e.getPower());
    }

    /** Nominal resistance, NaN if not meaningful. */
    public double measureResistance() {
        return Double.NaN;
    }

    /** Extra lines for the multimeter / info. */
    public void appendInfo(List<Component> info) {
    }

    // --- overload / burnout -------------------------------------------------------------

    /**
     * Tracks overload. If 'overloaded' stays true for 'limitTicks' ticks, or 'instant' is true,
     * the component burns out.
     */
    protected void checkOverload(ServerLevel level, boolean overloaded, boolean instant, int limitTicks, List<Runnable> deferred) {
        if (!Config.burnout()) return;
        if (instant) {
            deferred.add(this::burnOut);
            return;
        }
        if (overloaded) {
            overloadTicks++;
            if (overloadTicks % 4 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.3,
                        worldPosition.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.01);
            }
            if (overloadTicks >= limitTicks) deferred.add(this::burnOut);
        } else if (overloadTicks > 0) {
            overloadTicks--;
        }
    }

    public boolean isOverheating() {
        return overloadTicks > 0;
    }

    public void burnOut() {
        if (!(level instanceof ServerLevel sl) || isRemoved()) return;
        BlockPos p = worldPosition;
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 12, 0.2, 0.1, 0.2, 0.02);
        sl.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 3, 0.1, 0.05, 0.1, 0.0);
        sl.playSound(null, p, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8f, 1.6f);
        sl.playSound(null, p, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 0.5f, 1.4f);
        BlockState burnt = ModBlocks.BURNT_COMPONENT.get().defaultBlockState();
        if (getBlockState().hasProperty(ComponentBlock.FACING) && burnt.hasProperty(ComponentBlock.FACING)) {
            burnt = burnt.setValue(ComponentBlock.FACING, getBlockState().getValue(ComponentBlock.FACING));
        }
        sl.setBlock(p, burnt, Block.UPDATE_ALL);
    }

    // --- world state helpers ------------------------------------------------------------

    /** Changes the block state later (outside of the simulation loop) if it differs. */
    protected void deferState(List<Runnable> deferred, BlockState newState, int flags) {
        if (newState == getBlockState()) return;
        deferred.add(() -> {
            if (level != null && !isRemoved() && level.getBlockState(worldPosition).is(newState.getBlock())) {
                level.setBlock(worldPosition, newState, flags);
            }
        });
    }

    /** Sends block entity data to clients, at most every few ticks. */
    protected void throttledSync(boolean changed) {
        if (syncCooldown > 0) syncCooldown--;
        if (changed && syncCooldown <= 0) {
            syncCooldown = 4;
            sync();
        }
    }

    public void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // --- lifecycle ----------------------------------------------------------------------

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) CircuitManager.markDirty(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) CircuitManager.markDirty(level, worldPosition);
    }

    // --- persistence --------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("value", value);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("value")) value = sanitizeValue(tag.getDouble("value"));
        if (level != null && level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        value = sanitizeValue(input.getOrDefault(ModDataComponents.VALUE.get(), defaultValue));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(ModDataComponents.VALUE.get(), value);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("value");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
