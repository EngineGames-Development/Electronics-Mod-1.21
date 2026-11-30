package de.enginegames.electronicsmod.registry;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.block.BurntComponentBlock;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.block.CrossoverBlock;
import de.enginegames.electronicsmod.block.LedBlock;
import de.enginegames.electronicsmod.block.LedColor;
import de.enginegames.electronicsmod.block.LogicGateBlock;
import de.enginegames.electronicsmod.sim.LogicGateElement;
import de.enginegames.electronicsmod.block.Layout;
import de.enginegames.electronicsmod.block.SolderingStationBlock;
import de.enginegames.electronicsmod.block.StatefulComponentBlock;
import de.enginegames.electronicsmod.block.WireBlock;
import de.enginegames.electronicsmod.block.WorkbenchBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ElectronicsMod.MOD_ID);
    /** Floor components and instruments, in creative tab order. */
    public static final List<RegistryObject<? extends Block>> ELECTRICAL = new ArrayList<>();

    // --- resources -----------------------------------------------------------------------
    public static final RegistryObject<Block> TIN_ORE = BLOCKS.register("tin_ore", () -> new DropExperienceBlock(UniformInt.of(0, 1),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3f, 3f).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> DEEPSLATE_TIN_ORE = BLOCKS.register("deepslate_tin_ore", () -> new DropExperienceBlock(UniformInt.of(0, 1),
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.5f, 3f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> TIN_BLOCK = BLOCKS.register("tin_block", () -> new Block(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5f, 6f).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    // --- wiring --------------------------------------------------------------------------
    public static final RegistryObject<Block> COPPER_WIRE = electrical("copper_wire", () -> new WireBlock(part().noCollission()));
    public static final RegistryObject<Block> WIRE_CROSSOVER = electrical("wire_crossover", () -> new CrossoverBlock(part(), false));
    public static final RegistryObject<Block> GROUND = electrical("ground", () -> new CrossoverBlock(part(), true));

    // --- passive components --------------------------------------------------------------
    public static final RegistryObject<Block> RESISTOR = electrical("resistor",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.RESISTOR, "pin", "pin"));
    public static final RegistryObject<Block> POTENTIOMETER = electrical("potentiometer",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.POTENTIOMETER, "pot_a", "wiper", "pot_b"));
    public static final RegistryObject<Block> CAPACITOR = electrical("capacitor",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.CAPACITOR, "plus", "minus"));
    public static final RegistryObject<Block> FUSE = electrical("fuse",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.FUSE, "pin", "pin"));
    public static final RegistryObject<Block> TOGGLE_SWITCH = electrical("toggle_switch",
            () -> new StatefulComponentBlock.Powered(part(), Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> RELAY = electrical("relay",
            () -> new StatefulComponentBlock.Powered(part(), Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> PUSH_BUTTON = electrical("push_button",
            () -> new StatefulComponentBlock.Powered(part(), Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> INDUCTOR = electrical("inductor",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.INDUCTOR, "pin", "pin"));
    public static final RegistryObject<Block> PHOTORESISTOR = electrical("photoresistor",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.PHOTORESISTOR, "pin", "pin"));

    // --- semiconductors ------------------------------------------------------------------
    public static final RegistryObject<Block> DIODE = electrical("diode",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.DIODE, "anode", "cathode"));
    public static final RegistryObject<Block> ZENER_DIODE = electrical("zener_diode",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.ZENER, "anode", "cathode"));
    public static final RegistryObject<Block> LED_RED = led(LedColor.RED);
    public static final RegistryObject<Block> LED_YELLOW = led(LedColor.YELLOW);
    public static final RegistryObject<Block> LED_GREEN = led(LedColor.GREEN);
    public static final RegistryObject<Block> LED_BLUE = led(LedColor.BLUE);
    public static final RegistryObject<Block> LED_WHITE = led(LedColor.WHITE);
    public static final RegistryObject<Block> NPN_TRANSISTOR = electrical("npn_transistor",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.BJT, "collector", "base", "emitter"));
    public static final RegistryObject<Block> N_MOSFET = electrical("n_mosfet",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.MOSFET, "drain", "gate", "source"));
    public static final RegistryObject<Block> PNP_TRANSISTOR = electrical("pnp_transistor",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.BJT, "collector", "base", "emitter"));
    public static final RegistryObject<Block> P_MOSFET = electrical("p_mosfet",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.MOSFET, "drain", "gate", "source"));
    public static final RegistryObject<Block> OP_AMP = electrical("op_amp",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.OP_AMP, "output", "inverting", "non_inverting"));
    public static final RegistryObject<Block> VOLTAGE_REGULATOR = electrical("voltage_regulator",
            () -> new ComponentBlock(part(), Layout.THREE, true, false, ModBlockEntities.REGULATOR, "output", "ground", "input"));
    public static final RegistryObject<Block> LOGIC_NOT = gate(LogicGateElement.Type.NOT);
    public static final RegistryObject<Block> LOGIC_AND = gate(LogicGateElement.Type.AND);
    public static final RegistryObject<Block> LOGIC_OR = gate(LogicGateElement.Type.OR);
    public static final RegistryObject<Block> LOGIC_NAND = gate(LogicGateElement.Type.NAND);
    public static final RegistryObject<Block> LOGIC_NOR = gate(LogicGateElement.Type.NOR);
    public static final RegistryObject<Block> LOGIC_XOR = gate(LogicGateElement.Type.XOR);

    // --- sources & loads -----------------------------------------------------------------
    public static final RegistryObject<Block> BATTERY = electrical("battery",
            () -> new ComponentBlock(part(), Layout.TWO, false, false, ModBlockEntities.BATTERY, "plus", "minus"));
    public static final RegistryObject<Block> SOLAR_CELL = electrical("solar_cell",
            () -> new ComponentBlock(part(), Layout.TWO, false, false, ModBlockEntities.SOLAR, "plus", "minus"));
    public static final RegistryObject<Block> LAMP = electrical("lamp",
            () -> new StatefulComponentBlock.Light(part(), Layout.TWO, false, false, ModBlockEntities.LAMP, "pin", "pin"));
    public static final RegistryObject<Block> BUZZER = electrical("buzzer",
            () -> new ComponentBlock(part(), Layout.TWO, true, false, ModBlockEntities.BUZZER, "plus", "minus"));
    public static final RegistryObject<Block> PANEL_METER = electrical("panel_meter",
            () -> new ComponentBlock(part(), Layout.TWO, false, false, ModBlockEntities.PANEL_METER, "plus", "minus"));
    public static final RegistryObject<Block> REDSTONE_INPUT = electrical("redstone_input",
            () -> new ComponentBlock(part(), Layout.ONE, false, false, ModBlockEntities.REDSTONE_INPUT, "output"));
    public static final RegistryObject<Block> REDSTONE_OUTPUT = electrical("redstone_output",
            () -> new StatefulComponentBlock.RedstoneOut(part(), Layout.ONE, false, false, ModBlockEntities.REDSTONE_OUTPUT, "input"));

    // --- instruments ---------------------------------------------------------------------
    public static final RegistryObject<Block> POWER_SUPPLY = electrical("power_supply",
            () -> new ComponentBlock(instrument(), Layout.SIDES, false, true, ModBlockEntities.POWER_SUPPLY, "plus", "minus"));
    public static final RegistryObject<Block> FUNCTION_GENERATOR = electrical("function_generator",
            () -> new ComponentBlock(instrument(), Layout.SIDES, false, true, ModBlockEntities.FUNCTION_GENERATOR, "plus", "minus"));
    public static final RegistryObject<Block> OSCILLOSCOPE = electrical("oscilloscope",
            () -> new ComponentBlock(instrument(), Layout.PROBE, false, true, ModBlockEntities.OSCILLOSCOPE, "probe"));

    // --- workshop ------------------------------------------------------------------------
    public static final RegistryObject<Block> SOLDERING_STATION = BLOCKS.register("soldering_station",
            () -> new SolderingStationBlock(instrument().noOcclusion()));
    public static final RegistryObject<Block> ELECTRONICS_WORKBENCH = BLOCKS.register("electronics_workbench",
            () -> new WorkbenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> BURNT_COMPONENT = BLOCKS.register("burnt_component",
            () -> new BurntComponentBlock(part()));

    private static BlockBehaviour.Properties part() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instabreak().sound(SoundType.METAL)
                .noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties instrument() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.METAL);
    }

    private static RegistryObject<Block> electrical(String name, Supplier<? extends Block> s) {
        RegistryObject<Block> ro = BLOCKS.register(name, s);
        ELECTRICAL.add(ro);
        return ro;
    }

    private static RegistryObject<Block> gate(LogicGateElement.Type t) {
        return electrical("logic_" + t.name().toLowerCase(java.util.Locale.ROOT), () -> new LogicGateBlock(part(), t));
    }

    private static RegistryObject<Block> led(LedColor c) {
        return electrical("led_" + c.id(), () -> new LedBlock(part(), c));
    }

    private ModBlocks() {
    }
}
