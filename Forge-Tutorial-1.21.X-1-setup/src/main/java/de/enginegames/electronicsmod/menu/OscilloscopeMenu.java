package de.enginegames.electronicsmod.menu;

import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Screen-only menu; samples and settings are synced through container data. */
public class OscilloscopeMenu extends AbstractContainerMenu {
    public static final int SAMPLES = Loads.Oscilloscope.SAMPLES;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public OscilloscopeMenu(int id, Inventory inv) {
        this(id, inv, new SimpleContainerData(Loads.Oscilloscope.DATA_SIZE), ContainerLevelAccess.NULL);
    }

    public OscilloscopeMenu(int id, Inventory inv, ContainerData data, ContainerLevelAccess access) {
        super(ModMenus.OSCILLOSCOPE.get(), id);
        this.data = data;
        this.access = access;
        addDataSlots(data);
    }

    /** Sample i (0 = oldest) in volts. */
    public double sample(int i) {
        return (short) data.get(i) / 100.0;
    }

    public int timebaseIndex() {
        return data.get(SAMPLES);
    }

    public int vdivIndex() {
        return data.get(SAMPLES + 1);
    }

    public double latest() {
        return (short) data.get(SAMPLES + 2) / 100.0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        switch (id) {
            case 0 -> data.set(SAMPLES, timebaseIndex() - 1);
            case 1 -> data.set(SAMPLES, timebaseIndex() + 1);
            case 2 -> data.set(SAMPLES + 1, vdivIndex() - 1);
            case 3 -> data.set(SAMPLES + 1, vdivIndex() + 1);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.OSCILLOSCOPE.get());
    }
}
