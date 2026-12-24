package de.enginegames.electronicsmod.registry;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.blockentity.PassiveParts;
import de.enginegames.electronicsmod.blockentity.Semiconductors;
import de.enginegames.electronicsmod.blockentity.Sources;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ElectronicsMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<PassiveParts.Resistor>> RESISTOR =
            reg("resistor", PassiveParts.Resistor::new, ModBlocks.RESISTOR);
    public static final RegistryObject<BlockEntityType<PassiveParts.Potentiometer>> POTENTIOMETER =
            reg("potentiometer", PassiveParts.Potentiometer::new, ModBlocks.POTENTIOMETER);
    public static final RegistryObject<BlockEntityType<PassiveParts.Capacitor>> CAPACITOR =
            reg("capacitor", PassiveParts.Capacitor::new, ModBlocks.CAPACITOR);
    public static final RegistryObject<BlockEntityType<PassiveParts.Fuse>> FUSE =
            reg("fuse", PassiveParts.Fuse::new, ModBlocks.FUSE);
    public static final RegistryObject<BlockEntityType<PassiveParts.Switch>> SWITCH =
            reg("switch", PassiveParts.Switch::new, ModBlocks.TOGGLE_SWITCH, ModBlocks.RELAY, ModBlocks.PUSH_BUTTON);
    @SuppressWarnings("unchecked")
    public static final RegistryObject<BlockEntityType<Semiconductors.Diode>> DIODE =
            reg("diode", Semiconductors.Diode::new, ModBlocks.DIODE, ModBlocks.LED_RED, ModBlocks.LED_YELLOW,
                    ModBlocks.LED_GREEN, ModBlocks.LED_BLUE, ModBlocks.LED_WHITE);
    public static final RegistryObject<BlockEntityType<Semiconductors.Bjt>> BJT =
            reg("npn_transistor", Semiconductors.Bjt::new, ModBlocks.NPN_TRANSISTOR, ModBlocks.PNP_TRANSISTOR);
    public static final RegistryObject<BlockEntityType<Semiconductors.Mosfet>> MOSFET =
            reg("n_mosfet", Semiconductors.Mosfet::new, ModBlocks.N_MOSFET, ModBlocks.P_MOSFET);
    public static final RegistryObject<BlockEntityType<Semiconductors.OpAmp>> OP_AMP =
            reg("op_amp", Semiconductors.OpAmp::new, ModBlocks.OP_AMP);
    public static final RegistryObject<BlockEntityType<PassiveParts.Inductor>> INDUCTOR =
            reg("inductor", PassiveParts.Inductor::new, ModBlocks.INDUCTOR);
    public static final RegistryObject<BlockEntityType<PassiveParts.Photoresistor>> PHOTORESISTOR =
            reg("photoresistor", PassiveParts.Photoresistor::new, ModBlocks.PHOTORESISTOR);
    public static final RegistryObject<BlockEntityType<Semiconductors.Zener>> ZENER =
            reg("zener_diode", Semiconductors.Zener::new, ModBlocks.ZENER_DIODE);
    public static final RegistryObject<BlockEntityType<Semiconductors.Regulator>> REGULATOR =
            reg("voltage_regulator", Semiconductors.Regulator::new, ModBlocks.VOLTAGE_REGULATOR);
    @SuppressWarnings("unchecked")
    public static final RegistryObject<BlockEntityType<Semiconductors.LogicGate>> LOGIC_GATE =
            reg("logic_gate", Semiconductors.LogicGate::new, ModBlocks.LOGIC_NOT, ModBlocks.LOGIC_AND, ModBlocks.LOGIC_OR,
                    ModBlocks.LOGIC_NAND, ModBlocks.LOGIC_NOR, ModBlocks.LOGIC_XOR);
    public static final RegistryObject<BlockEntityType<Sources.Battery>> BATTERY =
            reg("battery", Sources.Battery::new, ModBlocks.BATTERY);
    public static final RegistryObject<BlockEntityType<Sources.Solar>> SOLAR =
            reg("solar_cell", Sources.Solar::new, ModBlocks.SOLAR_CELL);
    public static final RegistryObject<BlockEntityType<Sources.PowerSupply>> POWER_SUPPLY =
            reg("power_supply", Sources.PowerSupply::new, ModBlocks.POWER_SUPPLY);
    public static final RegistryObject<BlockEntityType<Sources.FunctionGenerator>> FUNCTION_GENERATOR =
            reg("function_generator", Sources.FunctionGenerator::new, ModBlocks.FUNCTION_GENERATOR);
    public static final RegistryObject<BlockEntityType<Sources.RedstoneInput>> REDSTONE_INPUT =
            reg("redstone_input", Sources.RedstoneInput::new, ModBlocks.REDSTONE_INPUT);
    public static final RegistryObject<BlockEntityType<Loads.Lamp>> LAMP =
            reg("lamp", Loads.Lamp::new, ModBlocks.LAMP);
    public static final RegistryObject<BlockEntityType<Loads.Buzzer>> BUZZER =
            reg("buzzer", Loads.Buzzer::new, ModBlocks.BUZZER);
    public static final RegistryObject<BlockEntityType<Loads.PanelMeter>> PANEL_METER =
            reg("panel_meter", Loads.PanelMeter::new, ModBlocks.PANEL_METER);
    public static final RegistryObject<BlockEntityType<Loads.RedstoneOutput>> REDSTONE_OUTPUT =
            reg("redstone_output", Loads.RedstoneOutput::new, ModBlocks.REDSTONE_OUTPUT);
    public static final RegistryObject<BlockEntityType<Loads.Oscilloscope>> OSCILLOSCOPE =
            reg("oscilloscope", Loads.Oscilloscope::new, ModBlocks.OSCILLOSCOPE);

    @SafeVarargs
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> RegistryObject<BlockEntityType<T>> reg(
            String name, BlockEntityType.BlockEntitySupplier<T> factory, Supplier<? extends Block>... blocks) {
        return TYPES.register(name, () -> {
            java.util.Set<Block> set = new java.util.HashSet<>();
            for (Supplier<? extends Block> b : blocks) set.add(b.get());
            return new OpOnlyType<>(factory, set);
        });
    }

    /** Raw block entity data (block_entity_data component) may only be set by operators. */
    private static final class OpOnlyType<T extends net.minecraft.world.level.block.entity.BlockEntity> extends BlockEntityType<T> {
        OpOnlyType(BlockEntityType.BlockEntitySupplier<? extends T> factory, java.util.Set<Block> blocks) {
            super(factory, blocks);
        }

        @Override
        public boolean onlyOpCanSetNbt() {
            return true;
        }
    }

    private ModBlockEntities() {
    }
}
