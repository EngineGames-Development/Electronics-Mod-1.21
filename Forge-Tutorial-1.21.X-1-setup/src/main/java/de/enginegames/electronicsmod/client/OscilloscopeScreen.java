package de.enginegames.electronicsmod.client;

import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.menu.OscilloscopeMenu;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class OscilloscopeScreen extends AbstractContainerScreen<OscilloscopeMenu> {
    private static final int GRID_W = 200, GRID_H = 128, DIV_X = 10, DIV_Y = 8;

    public OscilloscopeScreen(OscilloscopeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 216;
        imageHeight = 184;
    }

    @Override
    protected void init() {
        super.init();
        String[] labels = {"T-", "T+", "V-", "V+"};
        for (int i = 0; i < 4; i++) {
            int id = i;
            addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            }).bounds(leftPos + 8 + i * 26, topPos + 158, 24, 18).build());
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
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF20242A);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF3A4048);
        int gx = x + 8, gy = y + 18;
        g.fill(gx - 1, gy - 1, gx + GRID_W + 1, gy + GRID_H + 1, 0xFF000000);
        g.fill(gx, gy, gx + GRID_W, gy + GRID_H, 0xFF061208);
        for (int i = 0; i <= DIV_X; i++) {
            int lx = gx + i * GRID_W / DIV_X;
            g.fill(lx, gy, lx + 1, gy + GRID_H, i == DIV_X / 2 ? 0xFF2F5A35 : 0xFF17301B);
        }
        for (int i = 0; i <= DIV_Y; i++) {
            int ly = gy + i * GRID_H / DIV_Y;
            g.fill(gx, ly, gx + GRID_W, ly + 1, i == DIV_Y / 2 ? 0xFF2F5A35 : 0xFF17301B);
        }
        double vdiv = Loads.Oscilloscope.VOLTS_PER_DIV[clamp(menu.vdivIndex(), Loads.Oscilloscope.VOLTS_PER_DIV.length)];
        double pxPerVolt = (GRID_H / (double) DIV_Y) / vdiv;
        int center = gy + GRID_H / 2;
        int n = OscilloscopeMenu.SAMPLES;
        int prevY = 0;
        for (int i = 0; i < n; i++) {
            int px = gx + (int) Math.round(i * (GRID_W - 1) / (double) (n - 1));
            int py = center - (int) Math.round(menu.sample(i) * pxPerVolt);
            py = Math.max(gy, Math.min(gy + GRID_H - 1, py));
            if (i == 0) prevY = py;
            int y0 = Math.min(prevY, py), y1 = Math.max(prevY, py);
            int nx = gx + (int) Math.round((i + 1) * (GRID_W - 1) / (double) (n - 1));
            g.fill(px, y0, Math.max(px + 1, Math.min(nx, gx + GRID_W)), y1 + 1, 0xFF5CFF6A);
            prevY = py;
        }
    }

    private static int clamp(int i, int len) {
        return Math.max(0, Math.min(len - 1, i));
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 6, 0xE0E0E0, false);
        int tb = Loads.Oscilloscope.TIMEBASE_TICKS[clamp(menu.timebaseIndex(), Loads.Oscilloscope.TIMEBASE_TICKS.length)];
        double perDiv = tb * 0.05 * OscilloscopeMenu.SAMPLES / 10.0;
        double vdiv = Loads.Oscilloscope.VOLTS_PER_DIV[clamp(menu.vdivIndex(), Loads.Oscilloscope.VOLTS_PER_DIV.length)];
        g.drawString(font, Units.format(perDiv, "s") + "/div", 112, 155, 0x9CFFA6, false);
        g.drawString(font, Units.format(vdiv, "V") + "/div", 112, 166, 0x9CFFA6, false);
        String now = Units.format(menu.latest(), "V");
        g.drawString(font, now, imageWidth - 8 - font.width(now), 6, 0xFFE070, false);
    }
}
