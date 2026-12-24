package de.enginegames.electronicsmod.item;

import de.enginegames.electronicsmod.block.ElectricalBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.circuit.Circuit;
import de.enginegames.electronicsmod.circuit.CircuitManager;
import de.enginegames.electronicsmod.registry.ModDataComponents;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Digital multimeter. Shows a live reading of the block you look at in the action bar.
 * Right click: change mode. Sneak + right click on a block: set the black COM probe there
 * (voltages are then measured against that point). Sneak + right click in the air: remove probe.
 */
public class MultimeterItem extends Item implements ElectronicsTool {
    public enum Mode {
        VOLTAGE("V"), CURRENT("A"), RESISTANCE("Ω"), POWER("W");
        final String unit;

        Mode(String unit) {
            this.unit = unit;
        }
    }

    public MultimeterItem(Properties props) {
        super(props);
    }

    public static Mode mode(ItemStack stack) {
        int m = stack.getOrDefault(ModDataComponents.METER_MODE.get(), 0);
        return Mode.values()[Math.floorMod(m, Mode.values().length)];
    }

    private static void cycle(ItemStack stack, Player player) {
        Mode next = Mode.values()[(mode(stack).ordinal() + 1) % Mode.values().length];
        stack.set(ModDataComponents.METER_MODE.get(), next.ordinal());
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.3f, 1.8f);
        player.sendOverlayMessage(Component.translatable("message.electronicsmod.meter_mode",
                Component.translatable("meter.electronicsmod." + next.name().toLowerCase())).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                stack.remove(ModDataComponents.PROBE.get());
                player.sendOverlayMessage(Component.translatable("message.electronicsmod.probe_removed"));
            } else {
                cycle(stack, player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = ctx.getLevel();
        if (!level.isClientSide()) {
            ItemStack stack = ctx.getItemInHand();
            BlockState state = level.getBlockState(ctx.getClickedPos());
            if (player.isShiftKeyDown() && state.getBlock() instanceof ElectricalBlock eb) {
                int t = terminalAtHit(eb, state, ctx.getClickedPos(), ctx.getClickLocation());
                stack.set(ModDataComponents.PROBE.get(), new ModDataComponents.Probe(ctx.getClickedPos().immutable(), t));
                player.sendOverlayMessage(Component.translatable("message.electronicsmod.probe_set",
                        Component.translatable("terminal.electronicsmod." + eb.terminalName(state, t))).withStyle(ChatFormatting.GRAY));
                level.playSound(null, ctx.getClickedPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 2f);
            } else {
                cycle(stack, player);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Picks the terminal on the side of the block closest to where the player is pointing. */
    public static int terminalAtHit(ElectricalBlock eb, BlockState state, BlockPos pos, Vec3 hit) {
        double dx = hit.x - (pos.getX() + 0.5);
        double dz = hit.z - (pos.getZ() + 0.5);
        Direction primary = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        int t = eb.terminalAt(state, primary);
        if (t >= 0) return t;
        Direction secondary = Math.abs(dx) > Math.abs(dz) ? (dz > 0 ? Direction.SOUTH : Direction.NORTH) : (dx > 0 ? Direction.EAST : Direction.WEST);
        t = eb.terminalAt(state, secondary);
        if (t >= 0) return t;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            t = eb.terminalAt(state, d);
            if (t >= 0) return t;
        }
        return 0;
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity,
                              net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND || !(entity instanceof ServerPlayer player) || level.getGameTime() % 4 != 0) return;
        HitResult hit = player.pick(player.blockInteractionRange(), 1f, false);
        if (!(hit instanceof BlockHitResult bhr) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = bhr.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ElectricalBlock eb)) return;
        player.sendOverlayMessage(reading(stack, level, pos, state, eb, bhr.getLocation()));
    }

    private static Component reading(ItemStack stack, ServerLevel level, BlockPos pos, BlockState state, ElectricalBlock eb, Vec3 hitLoc) {
        Mode mode = mode(stack);
        MutableComponent out = Component.literal("[" + mode.unit + "] ").withStyle(ChatFormatting.AQUA);
        Circuit c = CircuitManager.get(level).circuitAt(pos);
        if (c == null) return out.append(Component.translatable("meter.electronicsmod.no_circuit").withStyle(ChatFormatting.GRAY));
        if (c.isTooLarge()) return out.append(Component.translatable("meter.electronicsmod.too_large").withStyle(ChatFormatting.RED));

        ComponentBlockEntity be = level.getBlockEntity(pos) instanceof ComponentBlockEntity cbe ? cbe : null;
        int terminal = terminalAtHit(eb, state, pos, hitLoc);
        ModDataComponents.Probe probe = stack.get(ModDataComponents.PROBE.get());

        List<Component> extra = new ArrayList<>();
        String value;
        switch (mode) {
            case VOLTAGE -> {
                if (probe != null) {
                    Circuit pc = CircuitManager.get(level).circuitAt(probe.pos());
                    if (pc != c) {
                        return out.append(Component.translatable("meter.electronicsmod.probe_other_circuit").withStyle(ChatFormatting.RED));
                    }
                    double v = c.voltageAt(pos, terminal) - c.voltageAt(probe.pos(), probe.terminal());
                    value = Units.format(v, "V");
                    extra.add(Component.translatable("meter.electronicsmod.vs_probe",
                            Component.translatable("terminal.electronicsmod." + eb.terminalName(state, terminal))));
                } else if (be != null && be.isActive() && state.getBlock() instanceof de.enginegames.electronicsmod.block.ComponentBlock cb
                        && cb.layout().terminalCount() > 1) {
                    value = Units.format(be.measureVoltage(), "V");
                    extra.add(Component.translatable("meter.electronicsmod.across"));
                } else {
                    value = Units.format(c.voltageAt(pos, terminal), "V");
                    extra.add(Component.translatable("meter.electronicsmod.vs_ground",
                            Component.translatable("terminal.electronicsmod." + eb.terminalName(state, terminal))));
                }
            }
            case CURRENT -> value = be == null ? "---" : Units.format(be.measureCurrent(), "A");
            case RESISTANCE -> {
                if (be == null) value = "0 Ω";
                else if (!be.isSoldered()) value = "OL";
                else {
                    double r = be.measureResistance();
                    value = Double.isNaN(r) ? "---" : Double.isInfinite(r) ? "OL" : Units.format(r, "Ω");
                }
            }
            default -> value = be == null ? "---" : Units.format(be.measurePower(), "W");
        }
        out.append(Component.literal(value).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD));
        for (Component e : extra) out.append(Component.literal("  ")).append(e.copy().withStyle(ChatFormatting.GRAY));
        if (be != null) {
            if (!be.isSoldered()) {
                out.append(Component.literal("  ")).append(Component.translatable("meter.electronicsmod.unsoldered").withStyle(ChatFormatting.RED));
            } else {
                List<Component> info = new ArrayList<>();
                be.appendInfo(info);
                if (!info.isEmpty()) out.append(Component.literal("  | ").withStyle(ChatFormatting.DARK_GRAY)).append(info.get(0).copy().withStyle(ChatFormatting.YELLOW));
                if (be.isOverheating()) out.append(Component.literal("  ")).append(Component.translatable("meter.electronicsmod.overheating").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
            }
        }
        if (!c.isConverged()) out.append(Component.literal(" ~").withStyle(ChatFormatting.DARK_RED));
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.electronicsmod.meter_mode",
                Component.translatable("meter.electronicsmod." + mode(stack).name().toLowerCase())).withStyle(ChatFormatting.AQUA));
        ModDataComponents.Probe probe = stack.get(ModDataComponents.PROBE.get());
        if (probe != null) {
            tooltip.accept(Component.translatable("tooltip.electronicsmod.probe_at", probe.pos().toShortString()).withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.accept(Component.translatable("item.electronicsmod.multimeter.desc").withStyle(ChatFormatting.GRAY));
    }
}
