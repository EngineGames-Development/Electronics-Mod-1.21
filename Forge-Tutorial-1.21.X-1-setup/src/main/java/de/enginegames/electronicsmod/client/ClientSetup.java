package de.enginegames.electronicsmod.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModMenus;
import de.enginegames.electronicsmod.util.ResistorColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Client-only registrations: screens, display renderers and resistor colour bands. */
@Mod.EventBusSubscriber(modid = ElectronicsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ElectronicsMod.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        // Menu screens are keyed by the menu type id.
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            helper.register(ModMenus.WORKBENCH.getId(), (MenuScreens.ScreenConstructor<?, ?>) (MenuScreens.ScreenConstructor<
                    de.enginegames.electronicsmod.menu.WorkbenchMenu, WorkbenchScreen>) WorkbenchScreen::new);
            helper.register(ModMenus.OSCILLOSCOPE.getId(), (MenuScreens.ScreenConstructor<?, ?>) (MenuScreens.ScreenConstructor<
                    de.enginegames.electronicsmod.menu.OscilloscopeMenu, OscilloscopeScreen>) OscilloscopeScreen::new);
        });
        // Block entity renderers are keyed by the block entity type id.
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            helper.register(ModBlockEntities.POWER_SUPPLY.getId(), instrumentRenderer());
            helper.register(ModBlockEntities.FUNCTION_GENERATOR.getId(), instrumentRenderer());
            helper.register(ModBlockEntities.PANEL_METER.getId(), instrumentRenderer());
        });
        // Item tint source for resistor colour bands (used by assets/electronicsmod/items/resistor.json).
        event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, helper -> helper.register(id("resistor_band"), ResistorBand.MAP_CODEC));
    }

    /** A new provider object per block entity type: registries reject the same value twice. */
    private static BlockEntityRendererProvider<?, ?> instrumentRenderer() {
        return new BlockEntityRendererProvider<ComponentBlockEntity, InstrumentRenderer.State>() {
            @Override
            public InstrumentRenderer<ComponentBlockEntity> create(Context ctx) {
                return new InstrumentRenderer<>(ctx);
            }
        };
    }

    /** Events that Forge 68 posts on the default bus (not the mod bus). */
    @Mod.EventBusSubscriber(modid = ElectronicsMod.MOD_ID, value = Dist.CLIENT)
    public static final class DefaultBus {
        private DefaultBus() {
        }

        /** Block tint: index 0 = untinted, 1..3 = colour bands of the resistor at this position. */
        @SubscribeEvent
        public static void blockColors(RegisterColorHandlersEvent.Block event) {
            event.register(List.of(constant(), band(0), band(1), band(2)), ModBlocks.RESISTOR.get());
        }
    }

    private static BlockTintSource constant() {
        return state -> 0xFFFFFFFF;
    }

    private static BlockTintSource band(int band) {
        return new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return 0xFF000000 | ResistorColors.bandColor(1000, band);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                if (level.getBlockEntity(pos) instanceof ComponentBlockEntity be) {
                    return 0xFF000000 | ResistorColors.bandColor(be.getValue(), band);
                }
                return color(state);
            }
        };
    }

    /** Item tint source: colour of one resistor band, read from the item's value component. */
    public record ResistorBand(int band) implements ItemTintSource {
        public static final MapCodec<ResistorBand> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                com.mojang.serialization.Codec.INT.fieldOf("band").forGetter(ResistorBand::band)).apply(i, ResistorBand::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            if (stack.getItem() instanceof ComponentBlockItem cbi) return 0xFF000000 | ResistorColors.bandColor(cbi.value(stack), band);
            return 0xFFFFFFFF;
        }

        @Override
        public MapCodec<ResistorBand> type() {
            return MAP_CODEC;
        }
    }
}
