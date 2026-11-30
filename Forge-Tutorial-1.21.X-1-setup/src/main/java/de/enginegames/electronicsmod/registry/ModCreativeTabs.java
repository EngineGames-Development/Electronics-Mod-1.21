package de.enginegames.electronicsmod.registry;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.util.ValueSeries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ElectronicsMod.MOD_ID);

    private static final double[] SHOWCASE_RESISTORS = {10, 100, 220, 330, 470, 1000, 2200, 4700, 10_000, 47_000, 100_000, 1_000_000};
    private static final double[] SHOWCASE_CAPS = {1e-6, 10e-6, 100e-6, 1000e-6};

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.electronicsmod"))
            .icon(() -> new ItemStack(ModItems.MULTIMETER.get()))
            .displayItems((params, out) -> {
                for (var ro : ModItems.TAB_ORDER) {
                    var item = ro.get();
                    if (item instanceof ComponentBlockItem cbi && cbi.series() == ValueSeries.RESISTOR) {
                        for (double r : SHOWCASE_RESISTORS) out.accept(ComponentBlockItem.withValue(new ItemStack(item), r));
                    } else if (item instanceof ComponentBlockItem cbi && cbi.series() == ValueSeries.CAPACITOR) {
                        for (double c : SHOWCASE_CAPS) out.accept(ComponentBlockItem.withValue(new ItemStack(item), c));
                    } else {
                        out.accept(item);
                    }
                }
            })
            .build());

    private ModCreativeTabs() {
    }
}
