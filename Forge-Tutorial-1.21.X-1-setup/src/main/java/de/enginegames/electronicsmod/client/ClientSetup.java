package de.enginegames.electronicsmod.client;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModItems;
import de.enginegames.electronicsmod.registry.ModMenus;
import de.enginegames.electronicsmod.util.ResistorColors;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ElectronicsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    @SuppressWarnings("deprecation")
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.WORKBENCH.get(), WorkbenchScreen::new);
            MenuScreens.register(ModMenus.OSCILLOSCOPE.get(), OscilloscopeScreen::new);
            for (RegistryObject<? extends Block> b : ModBlocks.ELECTRICAL) {
                ItemBlockRenderTypes.setRenderLayer(b.get(), RenderType.cutout());
            }
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.BURNT_COMPONENT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOLDERING_STATION.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.POWER_SUPPLY.get(), InstrumentRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FUNCTION_GENERATOR.get(), InstrumentRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PANEL_METER.get(), InstrumentRenderer::new);
    }

    /** Tint index 1..3 = resistor colour bands, 4 = LED colour. */
    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> {
            if (tint < 1 || tint > 3 || level == null || pos == null) return 0xFFFFFFFF;
            if (level.getBlockEntity(pos) instanceof ComponentBlockEntity be) {
                return 0xFF000000 | ResistorColors.bandColor(be.getValue(), tint - 1);
            }
            return 0xFFFFFFFF;
        }, ModBlocks.RESISTOR.get());
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((ItemStack stack, int tint) -> {
            if (tint < 1 || tint > 4 || !(stack.getItem() instanceof ComponentBlockItem cbi)) return 0xFFFFFFFF;
            return 0xFF000000 | ResistorColors.bandColor(cbi.value(stack), tint - 1);
        }, ModItems.TAB_ORDER.stream().map(RegistryObject::get)
                .filter(i -> i instanceof ComponentBlockItem c && c.getBlock() == ModBlocks.RESISTOR.get())
                .toArray(net.minecraft.world.level.ItemLike[]::new));
    }
}
