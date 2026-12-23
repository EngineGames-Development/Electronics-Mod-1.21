package de.enginegames.electronicsmod.menu;

import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.registry.ModBlocks;
import de.enginegames.electronicsmod.registry.ModMenus;
import de.enginegames.electronicsmod.util.ValueSeries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * One slot. Buttons: 0 = one decade down, 1 = one value down, 2 = one value up, 3 = one decade up.
 * Changes the value of the whole stack in the slot.
 */
public class WorkbenchMenu extends AbstractContainerMenu {
    private final Container container = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            WorkbenchMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;

    public WorkbenchMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public WorkbenchMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(ModMenus.WORKBENCH.get(), id);
        this.access = access;
        addSlot(new Slot(container, 0, 80, 47, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ComponentBlockItem c && c.series() != null;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inv, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
    }

    public ItemStack input() {
        return container.getItem(0);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack stack = container.getItem(0);
        if (!(stack.getItem() instanceof ComponentBlockItem cbi) || cbi.series() == null) return false;
        ValueSeries s = cbi.series();
        double v = cbi.value(stack);
        double nv = switch (id) {
            case 0 -> s.step(v, -1, true);
            case 1 -> s.step(v, -1, false);
            case 2 -> s.step(v, 1, false);
            case 3 -> s.step(v, 1, true);
            default -> v;
        };
        ComponentBlockItem.withValue(stack, nv);
        container.setChanged();
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3f, 1.4f));
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
        } else if (slots.get(0).mayPlace(stack)) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (index < 28) {
            if (!moveItemStackTo(stack, 28, 37, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 1, 28, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, container));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ELECTRONICS_WORKBENCH.get());
    }
}
