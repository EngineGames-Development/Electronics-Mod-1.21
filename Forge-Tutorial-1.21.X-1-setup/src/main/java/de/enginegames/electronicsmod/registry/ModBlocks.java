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
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ElectronicsMod.MOD_ID);
    /** Floor components and instruments, in creative tab order. */
    public static final List<RegistryObject<? extends Block>> ELECTRICAL = new ArrayList<>();

    // --- resources -----------------------------------------------------------------------
    public static final RegistryObject<Block> TIN_ORE = block("tin_ore", p -> new DropExperienceBlock(UniformInt.of(0, 1), p), () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3f, 3f).requiresCorrectToolForDrops());
    public static final RegistryObject<Block> DEEPSLATE_TIN_ORE = block("deepslate_tin_ore", p -> new DropExperienceBlock(UniformInt.of(0, 1), p), () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.5f, 3f).requiresCorrectToolForDrops().sound(BlockSoundSets.DEEPSLATE));
    public static final RegistryObject<Block> TIN_BLOCK = block("tin_block", Block::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5f, 6f).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL));

    // --- wiring --------------------------------------------------------------------------
    public static final RegistryObject<Block> COPPER_WIRE = electrical("copper_wire", p -> new WireBlock(p.noCollision()));
    public static final RegistryObject<Block> WIRE_CROSSOVER = electrical("wire_crossover", p -> new CrossoverBlock(p, false));
    public static final RegistryObject<Block> GROUND = electrical("ground", p -> new CrossoverBlock(p, true));

    // --- passive components --------------------------------------------------------------
    public static final RegistryObject<Block> RESISTOR = electrical("resistor", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.RESISTOR, "pin", "pin"));
    public static final RegistryObject<Block> POTENTIOMETER = electrical("potentiometer", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.POTENTIOMETER, "pot_a", "wiper", "pot_b"));
    public static final RegistryObject<Block> CAPACITOR = electrical("capacitor", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.CAPACITOR, "plus", "minus"));
    public static final RegistryObject<Block> FUSE = electrical("fuse", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.FUSE, "pin", "pin"));
    public static final RegistryObject<Block> TOGGLE_SWITCH = electrical("toggle_switch", p -> new StatefulComponentBlock.Powered(p, Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> RELAY = electrical("relay", p -> new StatefulComponentBlock.Powered(p, Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> PUSH_BUTTON = electrical("push_button", p -> new StatefulComponentBlock.Powered(p, Layout.TWO, false, false, ModBlockEntities.SWITCH, "pin", "pin"));
    public static final RegistryObject<Block> INDUCTOR = electrical("inductor", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.INDUCTOR, "pin", "pin"));
    public static final RegistryObject<Block> PHOTORESISTOR = electrical("photoresistor", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.PHOTORESISTOR, "pin", "pin"));

    // --- semiconductors ------------------------------------------------------------------
    public static final RegistryObject<Block> DIODE = electrical("diode", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.DIODE, "anode", "cathode"));
    public static final RegistryObject<Block> ZENER_DIODE = electrical("zener_diode", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.ZENER, "anode", "cathode"));
    public static final RegistryObject<Block> LED_RED = led(LedColor.RED);
    public static final RegistryObject<Block> LED_YELLOW = led(LedColor.YELLOW);
    public static final RegistryObject<Block> LED_GREEN = led(LedColor.GREEN);
    public static final RegistryObject<Block> LED_BLUE = led(LedColor.BLUE);
    public static final RegistryObject<Block> LED_WHITE = led(LedColor.WHITE);
    public static final RegistryObject<Block> NPN_TRANSISTOR = electrical("npn_transistor", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.BJT, "collector", "base", "emitter"));
    public static final RegistryObject<Block> N_MOSFET = electrical("n_mosfet", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.MOSFET, "drain", "gate", "source"));
    public static final RegistryObject<Block> PNP_TRANSISTOR = electrical("pnp_transistor", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.BJT, "collector", "base", "emitter"));
    public static final RegistryObject<Block> P_MOSFET = electrical("p_mosfet", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.MOSFET, "drain", "gate", "source"));
    public static final RegistryObject<Block> OP_AMP = electrical("op_amp", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.OP_AMP, "output", "inverting", "non_inverting"));
    public static final RegistryObject<Block> VOLTAGE_REGULATOR = electrical("voltage_regulator", p -> new ComponentBlock(p, Layout.THREE, true, false, ModBlockEntities.REGULATOR, "output", "ground", "input"));
    public static final RegistryObject<Block> LOGIC_NOT = gate(LogicGateElement.Type.NOT);
    public static final RegistryObject<Block> LOGIC_AND = gate(LogicGateElement.Type.AND);
    public static final RegistryObject<Block> LOGIC_OR = gate(LogicGateElement.Type.OR);
    public static final RegistryObject<Block> LOGIC_NAND = gate(LogicGateElement.Type.NAND);
    public static final RegistryObject<Block> LOGIC_NOR = gate(LogicGateElement.Type.NOR);
    public static final RegistryObject<Block> LOGIC_XOR = gate(LogicGateElement.Type.XOR);

    // --- sources & loads -----------------------------------------------------------------
    public static final RegistryObject<Block> BATTERY = electrical("battery", p -> new ComponentBlock(p, Layout.TWO, false, false, ModBlockEntities.BATTERY, "plus", "minus"));
    public static final RegistryObject<Block> SOLAR_CELL = electrical("solar_cell", p -> new ComponentBlock(p, Layout.TWO, false, false, ModBlockEntities.SOLAR, "plus", "minus"));
    public static final RegistryObject<Block> LAMP = electrical("lamp", p -> new StatefulComponentBlock.Light(p, Layout.TWO, false, false, ModBlockEntities.LAMP, "pin", "pin"));
    public static final RegistryObject<Block> BUZZER = electrical("buzzer", p -> new ComponentBlock(p, Layout.TWO, true, false, ModBlockEntities.BUZZER, "plus", "minus"));
    public static final RegistryObject<Block> PANEL_METER = electrical("panel_meter", p -> new ComponentBlock(p, Layout.TWO, false, false, ModBlockEntities.PANEL_METER, "plus", "minus"));
    public static final RegistryObject<Block> REDSTONE_INPUT = electrical("redstone_input", p -> new ComponentBlock(p, Layout.ONE, false, false, ModBlockEntities.REDSTONE_INPUT, "output"));
    public static final RegistryObject<Block> REDSTONE_OUTPUT = electrical("redstone_output", p -> new StatefulComponentBlock.RedstoneOut(p, Layout.ONE, false, false, ModBlockEntities.REDSTONE_OUTPUT, "input"));

    // --- instruments ---------------------------------------------------------------------
    public static final RegistryObject<Block> POWER_SUPPLY = instrumentBlock("power_supply", p -> new ComponentBlock(p, Layout.SIDES, false, true, ModBlockEntities.POWER_SUPPLY, "plus", "minus"));
    public static final RegistryObject<Block> FUNCTION_GENERATOR = instrumentBlock("function_generator", p -> new ComponentBlock(p, Layout.SIDES, false, true, ModBlockEntities.FUNCTION_GENERATOR, "plus", "minus"));
    public static final RegistryObject<Block> OSCILLOSCOPE = instrumentBlock("oscilloscope", p -> new ComponentBlock(p, Layout.PROBE, false, true, ModBlockEntities.OSCILLOSCOPE, "probe"));

    // --- workshop ------------------------------------------------------------------------
    public static final RegistryObject<Block> SOLDERING_STATION = block("soldering_station", SolderingStationBlock::new, () -> instrument().noOcclusion());
    public static final RegistryObject<Block> ELECTRONICS_WORKBENCH = block("electronics_workbench", WorkbenchBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(BlockSoundSets.WOOD));
    public static final RegistryObject<Block> BURNT_COMPONENT = block("burnt_component", BurntComponentBlock::new, ModBlocks::part);

    private static BlockBehaviour.Properties part() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instabreak().sound(BlockSoundSets.METAL)
                .noOcclusion().pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties instrument() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f).sound(BlockSoundSets.METAL);
    }

    private static RegistryObject<Block> block(String name, Function<BlockBehaviour.Properties, ? extends Block> factory,
                                               java.util.function.Supplier<BlockBehaviour.Properties> props) {
        return BLOCKS.register(name, () -> factory.apply(props.get().setId(BLOCKS.key(name))));
    }

    private static RegistryObject<Block> electrical(String name, Function<BlockBehaviour.Properties, ? extends Block> factory) {
        RegistryObject<Block> ro = block(name, factory, ModBlocks::part);
        ELECTRICAL.add(ro);
        return ro;
    }

    private static RegistryObject<Block> instrumentBlock(String name, Function<BlockBehaviour.Properties, ? extends Block> factory) {
        RegistryObject<Block> ro = block(name, factory, ModBlocks::instrument);
        ELECTRICAL.add(ro);
        return ro;
    }

    private static RegistryObject<Block> gate(LogicGateElement.Type t) {
        return electrical("logic_" + t.name().toLowerCase(java.util.Locale.ROOT), p -> new LogicGateBlock(p, t));
    }

    private static RegistryObject<Block> led(LedColor c) {
        return electrical("led_" + c.id(), p -> new LedBlock(p, c));
    }

    private ModBlocks() {
    }
}
