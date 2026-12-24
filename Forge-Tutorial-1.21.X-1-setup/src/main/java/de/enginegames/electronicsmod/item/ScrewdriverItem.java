package de.enginegames.electronicsmod.item;

import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/** Adjusts instruments: right click = increase, sneak + right click = decrease. */
public class ScrewdriverItem extends Item implements ElectronicsTool {
    public ScrewdriverItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof ComponentBlockEntity be)) return InteractionResult.PASS;
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!ctx.getLevel().isClientSide()) {
            Component msg = be.adjust(player, player.isShiftKeyDown() ? -1 : 1);
            if (msg == null) msg = Component.translatable("message.electronicsmod.not_adjustable");
            player.sendOverlayMessage(msg);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.electronicsmod.screwdriver.desc").withStyle(ChatFormatting.GRAY));
    }
}
