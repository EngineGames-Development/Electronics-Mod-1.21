package de.enginegames.electronicsmod.block;

import com.mojang.serialization.MapCodec;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** Copper wire lying on the floor. Connects to every neighbouring terminal. Ideal conductor. */
public class WireBlock extends Block implements ElectricalBlock {
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final Map<Direction, BooleanProperty> PROPS = Map.of(
            Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public WireBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public int terminalAt(BlockState state, Direction side) {
        return side.getAxis().isHorizontal() ? 0 : -1;
    }

    @Override
    public String terminalName(BlockState state, int terminal) {
        return "wire";
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return connections(defaultBlockState(), ctx.getLevel(), ctx.getClickedPos());
    }

    protected BlockState connections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Map.Entry<Direction, BooleanProperty> e : PROPS.entrySet()) {
            BlockState n = level.getBlockState(pos.relative(e.getKey()));
            state = state.setValue(e.getValue(), ElectricalBlock.connects(n, e.getKey().getOpposite()));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        BooleanProperty prop = PROPS.get(dir);
        if (prop != null) return state.setValue(prop, ElectricalBlock.connects(neighbor, dir.getOpposite()));
        return state;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        BlockState s = state;
        for (Map.Entry<Direction, BooleanProperty> e : PROPS.entrySet()) {
            s = s.setValue(PROPS.get(rot.rotate(e.getKey())), state.getValue(e.getValue()));
        }
        return s;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState s = state;
        for (Map.Entry<Direction, BooleanProperty> e : PROPS.entrySet()) {
            s = s.setValue(PROPS.get(mirror.mirror(e.getKey())), state.getValue(e.getValue()));
        }
        return s;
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
