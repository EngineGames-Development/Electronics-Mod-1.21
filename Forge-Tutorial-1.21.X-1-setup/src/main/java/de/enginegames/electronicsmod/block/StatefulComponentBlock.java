package de.enginegames.electronicsmod.block;

import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.function.Supplier;

/** Component blocks with additional block state (light level, switch state, redstone output). */
public final class StatefulComponentBlock {
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    private StatefulComponentBlock() {
    }

    /** LEDs and lamps: light level depends on the current. */
    public static class Light extends ComponentBlock {
        public Light(Properties props, Layout layout, boolean solder, boolean instrument,
                     Supplier<? extends BlockEntityType<? extends ComponentBlockEntity>> type, String... names) {
            super(props.lightLevel(s -> s.getValue(LIGHT)), layout, solder, instrument, type, names);
        }

        @Override
        protected BlockState defaultState(BlockState state) {
            return state.setValue(LIGHT, 0);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LIGHT);
        }
    }

    /** Switches and relays. */
    public static class Powered extends ComponentBlock {
        public Powered(Properties props, Layout layout, boolean solder, boolean instrument,
                       Supplier<? extends BlockEntityType<? extends ComponentBlockEntity>> type, String... names) {
            super(props, layout, solder, instrument, type, names);
        }

        @Override
        protected BlockState defaultState(BlockState state) {
            return state.setValue(POWERED, false);
        }

        /** Push buttons release themselves via a scheduled tick. */
        @Override
        protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
            if (state.is(de.enginegames.electronicsmod.registry.ModBlocks.PUSH_BUTTON.get()) && state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, false), net.minecraft.world.level.block.Block.UPDATE_ALL);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_OFF,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.4f, 0.6f);
            }
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(POWERED);
        }
    }

    /** Voltage to redstone converter: emits a redstone signal. */
    public static class RedstoneOut extends ComponentBlock {
        public RedstoneOut(Properties props, Layout layout, boolean solder, boolean instrument,
                           Supplier<? extends BlockEntityType<? extends ComponentBlockEntity>> type, String... names) {
            super(props, layout, solder, instrument, type, names);
        }

        @Override
        protected BlockState defaultState(BlockState state) {
            return state.setValue(POWER, 0);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(POWER);
        }

        @Override
        protected boolean isSignalSource(BlockState state) {
            return true;
        }

        @Override
        protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
            return state.getValue(POWER);
        }
    }
}
