package de.enginegames.electronicsmod.block;

import com.mojang.serialization.MapCodec;
import de.enginegames.electronicsmod.menu.WorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Electronics workbench: programs the value of resistors, capacitors, potentiometers and fuses. */
public class WorkbenchBlock extends Block {
    public WorkbenchBlock(Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(WorkbenchBlock::new);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new WorkbenchMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("container.electronicsmod.electronics_workbench")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
