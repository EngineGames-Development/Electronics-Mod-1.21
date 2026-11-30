package de.enginegames.electronicsmod.client;

import de.enginegames.electronicsmod.item.ComponentBlockItem;
import de.enginegames.electronicsmod.menu.WorkbenchMenu;
import de.enginegames.electronicsmod.util.ResistorColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
    public WorkbenchScreen(WorkbenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        String[] labels = {"<<", "<", ">", ">>"};
        int[] xs = {leftPos + 26, leftPos + 52, leftPos + 104, leftPos + 130};
        for (int i = 0; i < 4; i++) {
            int id = i;
            addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            }).bounds(xs[i], topPos + 46, 22, 18).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF2B3A2E);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF3D5A40);
        // display
        g.fill(x + 8, y + 18, x + 168, y + 40, 0xFF0E1A10);
        g.fill(x + 9, y + 19, x + 167, y + 39, 0xFF1F3B22);
        // input slot
        slot(g, x + 79, y + 46);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) slot(g, x + 7 + col * 18, y + 83 + row * 18);
        for (int col = 0; col < 9; col++) slot(g, x + 7 + col * 18, y + 141);

        ItemStack stack = menu.input();
        if (stack.getItem() instanceof ComponentBlockItem cbi && cbi.series() != null) {
            double v = cbi.value(stack);
            g.drawCenteredString(font, cbi.series().format(v), x + 88, y + 21, 0x7CFF7C);
            if (cbi.series().unit().equals("Ω")) {
                for (int b = 0; b < 4; b++) {
                    int c = b < 3 ? ResistorColors.bandColor(v, b) : ResistorColors.GOLD;
                    g.fill(x + 68 + b * 10, y + 31, x + 74 + b * 10, y + 37, 0xFF000000 | c);
                }
            }
        } else {
            g.drawCenteredString(font, Component.translatable("gui.electronicsmod.insert_component"), x + 88, y + 25, 0x6FA06F);
        }
    }

    private static void slot(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF1A1A1A);
        g.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0xE0FFE0, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xE0FFE0, false);
    }
}
