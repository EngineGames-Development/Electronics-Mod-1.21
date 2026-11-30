package de.enginegames.electronicsmod.dev;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

/**
 * Developer showcase: only active when the environment variable ELECTRONICSMOD_SHOWCASE is set.
 * Builds a few demo circuits next to the player when they join a world.
 */
@Mod.EventBusSubscriber(modid = ElectronicsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Showcase {
    private Showcase() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        String mode = System.getenv("ELECTRONICSMOD_SHOWCASE");
        if (mode == null || !(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        BlockPos o = new BlockPos(0, 100, 0);
        // platform
        for (int x = -2; x <= 14; x++) for (int z = -2; z <= 19; z++) {
            level.setBlock(o.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_ALL);
            for (int y = 0; y < 4; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        // 1) battery -> 330R -> red LED -> back
        part(level, o.offset(1, 0, 1), ModBlocks.BATTERY.get(), Direction.EAST, be -> { });
        part(level, o.offset(2, 0, 1), ModBlocks.RESISTOR.get(), Direction.EAST, be -> be.setValue(330));
        part(level, o.offset(3, 0, 1), ModBlocks.LED_RED.get(), Direction.WEST, be -> { });
        wire(level, o.offset(4, 0, 1));
        for (int x = 0; x <= 4; x++) wire(level, o.offset(x, 0, 2));
        wire(level, o.offset(0, 0, 1));

        // 2) lab power supply 12 V -> panel meter (ammeter) -> lamp
        part(level, o.offset(8, 0, 1), ModBlocks.POWER_SUPPLY.get(), Direction.SOUTH, be -> be.setValue(12));
        part(level, o.offset(9, 0, 1), ModBlocks.PANEL_METER.get(), Direction.EAST, be -> be.onUse(player, false));
        part(level, o.offset(10, 0, 1), ModBlocks.LAMP.get(), Direction.EAST, be -> { });
        wire(level, o.offset(11, 0, 1));
        for (int x = 7; x <= 11; x++) wire(level, o.offset(x, 0, 2));
        wire(level, o.offset(7, 0, 1));

        // 3) function generator -> 150R -> green LED, oscilloscope probing the generator output
        part(level, o.offset(1, 0, 5), ModBlocks.FUNCTION_GENERATOR.get(), Direction.SOUTH, be -> { });
        wire(level, o.offset(2, 0, 5));
        part(level, o.offset(3, 0, 5), ModBlocks.RESISTOR.get(), Direction.EAST, be -> be.setValue(150));
        part(level, o.offset(4, 0, 5), ModBlocks.LED_GREEN.get(), Direction.WEST, be -> { });
        wire(level, o.offset(5, 0, 5));
        // return path one row further away, so it does not short the generator output
        for (int x = 0; x <= 5; x++) wire(level, o.offset(x, 0, 7));
        wire(level, o.offset(0, 0, 6));
        wire(level, o.offset(5, 0, 6));
        wire(level, o.offset(0, 0, 5));
        part(level, o.offset(0, 0, 4), ModBlocks.GROUND.get(), Direction.NORTH, be -> { });
        part(level, o.offset(2, 0, 4), ModBlocks.OSCILLOSCOPE.get(), Direction.NORTH, be -> { });

        // 4) transistor switch: switch -> 10k -> base, collector -> blue LED -> 470R -> +9 V
        part(level, o.offset(12, 0, 8), ModBlocks.BATTERY.get(), Direction.NORTH, be -> { });
        for (int z = 4; z <= 7; z++) wire(level, o.offset(12, 0, z));
        part(level, o.offset(11, 0, 6), ModBlocks.RESISTOR.get(), Direction.EAST, be -> be.setValue(470));
        part(level, o.offset(10, 0, 6), ModBlocks.LED_BLUE.get(), Direction.EAST, be -> { });
        part(level, o.offset(9, 0, 6), ModBlocks.NPN_TRANSISTOR.get(), Direction.EAST, be -> { });
        for (int z = 6; z <= 9; z++) wire(level, o.offset(8, 0, z));
        for (int x = 9; x <= 12; x++) wire(level, o.offset(x, 0, 9));
        part(level, o.offset(9, 0, 5), ModBlocks.RESISTOR.get(), Direction.NORTH, be -> be.setValue(10_000));
        wire(level, o.offset(9, 0, 4));
        part(level, o.offset(10, 0, 4), ModBlocks.TOGGLE_SWITCH.get(), Direction.EAST, be -> be.onUse(player, false));
        wire(level, o.offset(11, 0, 4));

        // 5) parts gallery
        Block[] gallery = {ModBlocks.CAPACITOR.get(), ModBlocks.DIODE.get(), ModBlocks.N_MOSFET.get(), ModBlocks.OP_AMP.get(),
                ModBlocks.POTENTIOMETER.get(), ModBlocks.FUSE.get(), ModBlocks.RELAY.get(), ModBlocks.BUZZER.get(),
                ModBlocks.SOLAR_CELL.get(), ModBlocks.LED_YELLOW.get(), ModBlocks.LED_WHITE.get(), ModBlocks.REDSTONE_INPUT.get(),
                ModBlocks.REDSTONE_OUTPUT.get(), ModBlocks.GROUND.get(), ModBlocks.WIRE_CROSSOVER.get(), ModBlocks.BURNT_COMPONENT.get(),
                ModBlocks.ZENER_DIODE.get(), ModBlocks.INDUCTOR.get(), ModBlocks.PNP_TRANSISTOR.get(), ModBlocks.P_MOSFET.get(),
                ModBlocks.VOLTAGE_REGULATOR.get(), ModBlocks.PHOTORESISTOR.get(), ModBlocks.PUSH_BUTTON.get(), ModBlocks.LOGIC_NOT.get(),
                ModBlocks.LOGIC_AND.get(), ModBlocks.LOGIC_OR.get(), ModBlocks.LOGIC_NAND.get(), ModBlocks.LOGIC_NOR.get(),
                ModBlocks.LOGIC_XOR.get()};
        for (int i = 0; i < gallery.length; i++) part(level, o.offset(i % 8 * 2 - 1, 0, 11 + i / 8 * 2), gallery[i], Direction.NORTH, be -> { });
        level.setBlock(o.offset(14, 0, 11), ModBlocks.SOLDERING_STATION.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(o.offset(14, 0, 13), ModBlocks.ELECTRONICS_WORKBENCH.get().defaultBlockState(), Block.UPDATE_ALL);

        player.setGameMode(GameType.CREATIVE);
        player.getInventory().add(new ItemStack(ModItems.MULTIMETER.get()));
        player.getInventory().add(new ItemStack(ModItems.SOLDERING_IRON.get()));
        player.getInventory().add(new ItemStack(ModItems.SCREWDRIVER.get()));
        level.setDayTime(6000);
        double[] view = switch (mode) {
            case "gallery" -> new double[]{6.5, 4.5, 16.5, 180, 40};
            case "close" -> new double[]{2.5, 2.2, -1.5, 0, 45};
            default -> new double[]{6.5, 6, -5.5, 0, 45};
        };
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 40, () ->
                player.teleportTo(level, o.getX() + view[0], o.getY() + view[1], o.getZ() + view[2], (float) view[3], (float) view[4])));
    }

    private static void wire(ServerLevel level, BlockPos p) {
        BlockState s = ModBlocks.COPPER_WIRE.get().defaultBlockState();
        level.setBlock(p, s, Block.UPDATE_ALL);
        level.setBlock(p, s.getBlock().getStateForPlacement(
                new net.minecraft.world.item.context.DirectionalPlaceContext(level, p, Direction.DOWN, ItemStack.EMPTY, Direction.UP)), Block.UPDATE_ALL);
    }

    private static void part(ServerLevel level, BlockPos p, Block block, Direction facing, Consumer<ComponentBlockEntity> setup) {
        BlockState s = block.defaultBlockState();
        if (s.hasProperty(ComponentBlock.FACING)) s = s.setValue(ComponentBlock.FACING, facing);
        if (s.hasProperty(ComponentBlock.SOLDERED)) s = s.setValue(ComponentBlock.SOLDERED, true);
        level.setBlock(p, s, Block.UPDATE_ALL);
        if (level.getBlockEntity(p) instanceof ComponentBlockEntity be) setup.accept(be);
    }
}
