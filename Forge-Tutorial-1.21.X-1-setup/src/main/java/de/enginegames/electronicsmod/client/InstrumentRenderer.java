package de.enginegames.electronicsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.blockentity.Sources;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

/** Draws the digital displays of the power supply, function generator and panel meter. */
public class InstrumentRenderer<T extends ComponentBlockEntity> implements BlockEntityRenderer<T> {
    private final Font font;

    public InstrumentRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.getFont();
    }

    @Override
    public void render(T be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = be.getBlockState().getValue(ComponentBlock.FACING);
        if (be instanceof Sources.PowerSupply psu) {
            String l1, l2;
            int color;
            if (psu.isTripped()) {
                l1 = "OCP!";
                l2 = "RESET";
                color = 0xFF4040;
            } else if (!psu.isOn()) {
                l1 = Units.format(psu.getValue(), "V");
                l2 = "OFF";
                color = 0x808080;
            } else {
                l1 = Units.format(psu.shownVoltage(), "V");
                l2 = Units.format(psu.shownCurrent(), "A");
                color = 0x50FF60;
            }
            front(pose, facing, () -> {
                draw(pose, buffers, l1, 0, -14, color);
                draw(pose, buffers, l2, 0, -2, 0xFFB040);
            });
        } else if (be instanceof Sources.FunctionGenerator fg) {
            String wave = Component.translatable("wave.electronicsmod." + Sources.FunctionGenerator.WAVES[fg.wave()]).getString();
            String l2 = Units.format(fg.frequency(), "Hz") + " " + Units.format(fg.amplitude(), "V");
            front(pose, facing, () -> {
                draw(pose, buffers, wave, 0, -14, 0x60D0FF);
                draw(pose, buffers, l2, 0, -2, 0x60D0FF);
            });
        } else if (be instanceof Loads.PanelMeter pm) {
            String text = Units.format(pm.reading(), pm.isAmmeter() ? "A" : "V");
            pose.pushPose();
            pose.translate(0.5, 3.05 / 16.0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            float s = 1 / 110f;
            pose.scale(s, s, s);
            draw(pose, buffers, text, 0, -4, pm.isAmmeter() ? 0xFFB040 : 0x50FF60);
            pose.popPose();
        }
    }

    private void front(PoseStack pose, Direction facing, Runnable body) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(0, 0.12, 0.5 + 0.002);
        float s = 1 / 90f;
        pose.scale(s, -s, s);
        body.run();
        pose.popPose();
    }

    private void draw(PoseStack pose, MultiBufferSource buffers, String text, float x, float y, int color) {
        float w = font.width(text);
        font.drawInBatch(text, x - w / 2f, y, 0xFF000000 | color, false, pose.last().pose(), buffers,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
    }
}
