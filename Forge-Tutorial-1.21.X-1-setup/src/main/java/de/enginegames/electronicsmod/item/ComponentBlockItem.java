package de.enginegames.electronicsmod.item;

import de.enginegames.electronicsmod.registry.ModDataComponents;
import de.enginegames.electronicsmod.util.ResistorColors;
import de.enginegames.electronicsmod.util.Units;
import de.enginegames.electronicsmod.util.ValueSeries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.List;

/** Block item for components. Programmable components carry their value as a data component. */
public class ComponentBlockItem extends BlockItem {
    @Nullable
    private final ValueSeries series;
    private final boolean battery;

    public ComponentBlockItem(Block block, Properties props, @Nullable ValueSeries series, boolean battery) {
        super(block, props);
        this.series = series;
        this.battery = battery;
    }

    @Nullable
    public ValueSeries series() {
        return series;
    }

    public double value(ItemStack stack) {
        double def = series != null ? series.defaultValue() : battery ? 1.0 : 0;
        return stack.getOrDefault(ModDataComponents.VALUE.get(), def);
    }

    public static ItemStack withValue(ItemStack stack, double v) {
        stack.set(ModDataComponents.VALUE.get(), v);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        Component base = super.getName(stack);
        if (series != null) return Component.empty().append(base).append(" (" + series.format(value(stack)) + ")");
        return base;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        String id = getDescriptionId();
        tooltip.accept(Component.translatable(id + ".desc").withStyle(ChatFormatting.GRAY));
        if (series != null && series.unit().equals("Ω") && id.endsWith("resistor")) {
            double v = value(stack);
            tooltip.accept(Component.translatable("tooltip.electronicsmod.color_code",
                    Component.translatable("color.electronicsmod." + ResistorColors.bandName(v, 0)),
                    Component.translatable("color.electronicsmod." + ResistorColors.bandName(v, 1)),
                    Component.translatable("color.electronicsmod." + ResistorColors.bandName(v, 2)),
                    Component.translatable("color.electronicsmod.gold")).withStyle(ChatFormatting.DARK_AQUA));
        }
        if (battery) {
            tooltip.accept(Component.translatable("tooltip.electronicsmod.charge", Math.round(value(stack) * 100)).withStyle(ChatFormatting.GREEN));
        }
        tooltip.accept(Component.translatable(id + ".pins").withStyle(ChatFormatting.YELLOW));
        if (series != null) {
            tooltip.accept(Component.translatable("tooltip.electronicsmod.programmable").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** Helper used by tooltips elsewhere. */
    public static String fmt(double v, String unit) {
        return Units.format(v, unit);
    }
}
