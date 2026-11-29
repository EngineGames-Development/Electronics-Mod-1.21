package de.enginegames.electronicsmod.block;

import com.mojang.serialization.MapCodec;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Wire crossing: north-south and east-west are two separate, insulated conductors.
 * Ground block: connects all sides to the 0 V reference.
 */
public class CrossoverBlock extends Block implements ElectricalBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);
    private final boolean ground;

    public CrossoverBlock(Properties props, boolean ground) {
        super(props);
        this.ground = ground;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public int terminalAt(BlockState state, Direction side) {
        if (side.getAxis().isVertical()) return -1;
        if (ground) return 0;
        return side.getAxis() == Direction.Axis.Z ? 0 : 1;
    }

    @Override
    public boolean isGroundTerminal(BlockState state, int terminal) {
        return ground;
    }

    @Override
    public String terminalName(BlockState state, int terminal) {
        return ground ? "ground" : terminal == 0 ? "north_south" : "east_west";
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(state.getBlock())) CircuitManager.markDirty(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) CircuitManager.markDirty(level, pos);
        super.onRemove(state, level, pos, newState, moving);
    }
}
