package de.enginegames.electronicsmod.registry;

import de.enginegames.electronicsmod.ElectronicsMod;
import de.enginegames.electronicsmod.menu.OscilloscopeMenu;
import de.enginegames.electronicsmod.menu.WorkbenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ElectronicsMod.MOD_ID);

    public static final RegistryObject<MenuType<WorkbenchMenu>> WORKBENCH = MENUS.register("electronics_workbench",
            () -> new MenuType<>(WorkbenchMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final RegistryObject<MenuType<OscilloscopeMenu>> OSCILLOSCOPE = MENUS.register("oscilloscope",
            () -> new MenuType<>(OscilloscopeMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }
}
