package de.enginegames.electronicsmod.block;

import com.mojang.serialization.MapCodec;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import de.enginegames.electronicsmod.item.ElectronicsTool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Generic electronic component. Either a flat part lying on the floor (resistor, LED, ...)
 * or a full block instrument (power supply, oscilloscope, ...).
 */
public class ComponentBlock extends BaseEntityBlock implements ElectricalBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SOLDERED = BooleanProperty.create("soldered");

    protected static final VoxelShape FLOOR_SHAPE = Block.box(0, 0, 0, 16, 3, 16);

    private final Layout layout;
    private final boolean needsSoldering;
    private final boolean instrument;
    private final String[] terminalNames;
    private final Supplier<? extends BlockEntityType<? extends ComponentBlockEntity>> type;

    public ComponentBlock(Properties props, Layout layout, boolean needsSoldering, boolean instrument,
                          Supplier<? extends BlockEntityType<? extends ComponentBlockEntity>> type, String... terminalNames) {
        super(props);
        this.layout = layout;
        this.needsSoldering = needsSoldering;
        this.instrument = instrument;
        this.type = type;
        this.terminalNames = terminalNames;
        registerDefaultState(defaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SOLDERED, !needsSoldering)));
    }

    protected BlockState defaultState(BlockState state) {
        return state;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public Layout layout() {
        return layout;
    }

    public boolean needsSoldering() {
        return needsSoldering;
    }

    public boolean isInstrument() {
        return instrument;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SOLDERED);
    }

    @Override
    public int terminalAt(BlockState state, Direction side) {
        return layout.terminalAt(state.getValue(FACING), side);
    }

    @Override
    public String terminalName(BlockState state, int terminal) {
        return terminal >= 0 && terminal < terminalNames.length ? terminalNames[terminal] : "node";
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction dir = ctx.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, instrument ? dir.getOpposite() : dir);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return instrument ? super.getShape(state, level, pos, ctx) : FLOOR_SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return instrument || canSupportRigidBlock(level, pos.below());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type.get().create(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!old.is(state.getBlock())) CircuitManager.markDirty(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) CircuitManager.markDirty(level, pos);
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof ElectronicsTool) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ComponentBlockEntity be && be.hasUseAction()) {
            if (!level.isClientSide) be.onUse(player, player.isShiftKeyDown());
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
