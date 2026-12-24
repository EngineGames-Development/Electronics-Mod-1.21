package de.enginegames.electronicsmod.item;

import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.block.SolderingStationBlock;
import de.enginegames.electronicsmod.registry.ModDataComponents;
import de.enginegames.electronicsmod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Soldering iron. Heat it up at the soldering station, then right click unsoldered
 * components (with solder in the inventory) to solder their joints. Sneak to desolder.
 */
public class SolderingIronItem extends Item implements ElectronicsTool {
    public static final int ROOM = 20;
    public static final int MAX_HEAT = 380;
    public static final int MIN_SOLDER_HEAT = 220;
    public static final int HEAT_PER_JOINT = 15;

    public SolderingIronItem(Properties props) {
        super(props);
    }

    public static int heat(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.HEAT.get(), ROOM);
    }

    public static void setHeat(ItemStack stack, int heat) {
        stack.set(ModDataComponents.HEAT.get(), Math.max(ROOM, Math.min(MAX_HEAT, heat)));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = ctx.getPlayer();
        ItemStack iron = ctx.getItemInHand();
        if (player == null) return InteractionResult.PASS;

        if (state.getBlock() instanceof SolderingStationBlock) {
            if (!level.isClientSide()) {
                setHeat(iron, MAX_HEAT);
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4f, 1.8f);
                player.sendOverlayMessage(Component.translatable("message.electronicsmod.iron_heated", MAX_HEAT).withStyle(ChatFormatting.GOLD));
            }
            return InteractionResult.SUCCESS;
        }

        if (!(state.getBlock() instanceof ComponentBlock cb) || !cb.needsSoldering()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        boolean soldered = state.getValue(ComponentBlock.SOLDERED);
        int heat = heat(iron);
        if (heat < MIN_SOLDER_HEAT) {
            player.sendOverlayMessage(Component.translatable("message.electronicsmod.iron_cold", heat, MIN_SOLDER_HEAT).withStyle(ChatFormatting.RED));
            return InteractionResult.CONSUME;
        }
        if (soldered) {
            if (player.isShiftKeyDown()) {
                level.setBlock(pos, state.setValue(ComponentBlock.SOLDERED, false), Block.UPDATE_ALL);
                setHeat(iron, heat - HEAT_PER_JOINT);
                effects((ServerLevel) level, pos);
                player.sendOverlayMessage(Component.translatable("message.electronicsmod.desoldered").withStyle(ChatFormatting.YELLOW));
            } else {
                player.sendOverlayMessage(Component.translatable("message.electronicsmod.already_soldered"));
            }
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild && !consumeSolder(player)) {
            player.sendOverlayMessage(Component.translatable("message.electronicsmod.no_solder").withStyle(ChatFormatting.RED));
            return InteractionResult.CONSUME;
        }
        level.setBlock(pos, state.setValue(ComponentBlock.SOLDERED, true), Block.UPDATE_ALL);
        setHeat(iron, heat - HEAT_PER_JOINT);
        effects((ServerLevel) level, pos);
        player.sendOverlayMessage(Component.translatable("message.electronicsmod.soldered").withStyle(ChatFormatting.GREEN));
        return InteractionResult.CONSUME;
    }

    private static boolean consumeSolder(Player player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModItems.SOLDER.get())) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    private static void effects(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3f, 2.0f);
        level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 6, 0.2, 0.05, 0.2, 0.01);
        level.sendParticles(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 3, 0.1, 0.05, 0.1, 0.01);
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity,
                              net.minecraft.world.entity.EquipmentSlot slot) {
        if (level.getGameTime() % 3 != 0) return;
        int heat = heat(stack);
        if (heat > ROOM) setHeat(stack, heat - 1);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return heat(stack) > ROOM;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * (heat(stack) - ROOM) / (MAX_HEAT - ROOM));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return heat(stack) >= MIN_SOLDER_HEAT ? 0xFF6A00 : 0x8080A0;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        int heat = heat(stack);
        tooltip.accept(Component.translatable("tooltip.electronicsmod.temperature", heat)
                .withStyle(heat >= MIN_SOLDER_HEAT ? ChatFormatting.GOLD : ChatFormatting.BLUE));
        tooltip.accept(Component.translatable("item.electronicsmod.soldering_iron.desc").withStyle(ChatFormatting.GRAY));
    }
}
