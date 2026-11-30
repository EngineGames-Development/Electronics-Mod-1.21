package de.enginegames.electronicsmod;

import com.mojang.logging.LogUtils;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModCreativeTabs;
import de.enginegames.electronicsmod.registry.ModDataComponents;
import de.enginegames.electronicsmod.registry.ModItems;
import de.enginegames.electronicsmod.registry.ModMenus;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Electronics Mod: real electronic components (resistors, capacitors, diodes, LEDs, transistors,
 * op-amps...) simulated with nodal analysis, plus soldering, a multimeter, a lab power supply,
 * a function generator and an oscilloscope.
 */
@Mod(ElectronicsMod.MOD_ID)
public class ElectronicsMod {
    public static final String MOD_ID = "electronicsmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ElectronicsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModDataComponents.COMPONENTS.register(bus);
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.TYPES.register(bus);
        ModMenus.MENUS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
