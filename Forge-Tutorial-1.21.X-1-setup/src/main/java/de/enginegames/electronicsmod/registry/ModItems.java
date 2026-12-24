package de.enginegames.electronicsmod.registry;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.item.MultimeterItem;
import de.enginegames.electronicsmod.item.ScrewdriverItem;
import de.enginegames.electronicsmod.item.SolderingIronItem;
import de.enginegames.electronicsmod.util.ValueSeries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ElectronicsMod.MOD_ID);
    public static final List<RegistryObject<? extends Item>> TAB_ORDER = new ArrayList<>();

    // materials
    public static final RegistryObject<Item> RAW_TIN = simple("raw_tin");
    public static final RegistryObject<Item> TIN_INGOT = simple("tin_ingot");
    public static final RegistryObject<Item> TIN_NUGGET = simple("tin_nugget");
    public static final RegistryObject<Item> SOLDER = simple("solder");
    public static final RegistryObject<Item> SILICA_BLEND = simple("silica_blend");
    public static final RegistryObject<Item> SILICON = simple("silicon");
    public static final RegistryObject<Item> SILICON_WAFER = simple("silicon_wafer");
    public static final RegistryObject<Item> CARBON_FILM = simple("carbon_film");
    public static final RegistryObject<Item> PCB = simple("pcb");
    public static final RegistryObject<Item> LCD_DISPLAY = simple("lcd_display");

    // tools
    public static final RegistryObject<Item> SOLDERING_IRON = tab(ITEMS.register("soldering_iron",
            () -> new SolderingIronItem(props("soldering_iron").stacksTo(1))));
    public static final RegistryObject<Item> MULTIMETER = tab(ITEMS.register("multimeter",
            () -> new MultimeterItem(props("multimeter").stacksTo(1))));
    public static final RegistryObject<Item> SCREWDRIVER = tab(ITEMS.register("screwdriver",
            () -> new ScrewdriverItem(props("screwdriver").stacksTo(1))));

    // block items
    public static final RegistryObject<Item> TIN_ORE = block(ModBlocks.TIN_ORE);
    public static final RegistryObject<Item> DEEPSLATE_TIN_ORE = block(ModBlocks.DEEPSLATE_TIN_ORE);
    public static final RegistryObject<Item> TIN_BLOCK = block(ModBlocks.TIN_BLOCK);
    public static final RegistryObject<Item> SOLDERING_STATION = block(ModBlocks.SOLDERING_STATION);
    public static final RegistryObject<Item> ELECTRONICS_WORKBENCH = block(ModBlocks.ELECTRONICS_WORKBENCH);
    public static final RegistryObject<Item> BURNT_COMPONENT = ITEMS.register("burnt_component",
            () -> new BlockItem(ModBlocks.BURNT_COMPONENT.get(), props("burnt_component").useBlockDescriptionPrefix()));

    private static final Map<String, ValueSeries> SERIES = Map.of(
            "resistor", ValueSeries.RESISTOR,
            "capacitor", ValueSeries.CAPACITOR,
            "potentiometer", ValueSeries.POTENTIOMETER,
            "fuse", ValueSeries.FUSE,
            "zener_diode", ValueSeries.ZENER,
            "inductor", ValueSeries.INDUCTOR);

    static {
        for (RegistryObject<? extends Block> b : ModBlocks.ELECTRICAL) {
            String name = b.getId().getPath();
            ValueSeries s = SERIES.get(name);
            boolean battery = name.equals("battery");
            tab(ITEMS.register(name, () -> new ComponentBlockItem(b.get(), props(name).useBlockDescriptionPrefix(), s, battery)));
        }
    }

    private static RegistryObject<Item> simple(String name) {
        return tab(ITEMS.register(name, () -> new Item(props(name))));
    }

    private static RegistryObject<Item> block(RegistryObject<Block> b) {
        String name = b.getId().getPath();
        return tab(ITEMS.register(name, () -> new BlockItem(b.get(), props(name).useBlockDescriptionPrefix())));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ITEMS.key(name));
    }

    private static <T extends Item> RegistryObject<T> tab(RegistryObject<T> ro) {
        TAB_ORDER.add(ro);
        return ro;
    }

    private ModItems() {
    }
}
