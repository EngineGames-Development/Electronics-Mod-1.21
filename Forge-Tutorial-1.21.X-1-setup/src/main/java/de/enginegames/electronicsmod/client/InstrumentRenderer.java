package de.enginegames.electronicsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.enginegames.electronicsmod.block.ComponentBlock;
import de.enginegames.electronicsmod.blockentity.ComponentBlockEntity;
import de.enginegames.electronicsmod.blockentity.Loads;
import de.enginegames.electronicsmod.blockentity.Sources;
import de.enginegames.electronicsmod.util.Units;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Draws the digital displays of the power supply, function generator and panel meter. */
public class InstrumentRenderer<T extends ComponentBlockEntity> implements BlockEntityRenderer<T, InstrumentRenderer.State> {
    private static final int FULL_BRIGHT = 15728880;
    private final Font font;

    public InstrumentRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.font();
    }

    /** Snapshot of everything the display needs, taken on the render thread before drawing. */
    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        boolean top;
        String line1 = "";
        String line2 = "";
        int color1 = 0xFF50FF60;
        int color2 = 0xFFFFB040;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T be, State s, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, s, partialTicks, camera, breakProgress);
        s.facing = be.getBlockState().getValue(ComponentBlock.FACING);
        s.top = false;
        s.line2 = "";
        if (be instanceof Sources.PowerSupply psu) {
            if (psu.isTripped()) {
                s.line1 = "OCP!";
                s.line2 = "RESET";
                s.color1 = 0xFFFF4040;
            } else if (!psu.isOn()) {
                s.line1 = Units.format(psu.getValue(), "V");
                s.line2 = "OFF";
                s.color1 = 0xFF808080;
            } else {
                s.line1 = Units.format(psu.shownVoltage(), "V");
                s.line2 = Units.format(psu.shownCurrent(), "A");
                s.color1 = 0xFF50FF60;
            }
            s.color2 = 0xFFFFB040;
        } else if (be instanceof Sources.FunctionGenerator fg) {
            s.line1 = Component.translatable("wave.electronicsmod." + Sources.FunctionGenerator.WAVES[fg.wave()]).getString();
            s.line2 = Units.format(fg.frequency(), "Hz") + " " + Units.format(fg.amplitude(), "V");
            s.color1 = 0xFF60D0FF;
            s.color2 = 0xFF60D0FF;
        } else if (be instanceof Loads.PanelMeter pm) {
            s.top = true;
            s.line1 = Units.format(pm.reading(), pm.isAmmeter() ? "A" : "V");
            s.color1 = pm.isAmmeter() ? 0xFFFFB040 : 0xFF50FF60;
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        if (s.top) {
            // flat on top of the panel meter, readable from behind its front
            pose.translate(0.5, 3.05 / 16.0, 0.5);
            pose.rotateDegrees(Axis.YP, 180 - s.facing.toYRot());
            pose.rotateDegrees(Axis.XP, 90);
            float k = 1 / 110f;
            pose.scale(k, k, k);
            draw(pose, out, s.line1, -4, s.color1);
        } else {
            // on the front face of the instrument
            pose.translate(0.5, 0.5, 0.5);
            pose.rotateDegrees(Axis.YP, -s.facing.toYRot());
            pose.translate(0, 0.12, 0.5 + 0.002);
            float k = 1 / 90f;
            pose.scale(k, -k, k);
            draw(pose, out, s.line1, -14, s.color1);
            draw(pose, out, s.line2, -2, s.color2);
        }
        pose.popPose();
    }

    private void draw(PoseStack pose, SubmitNodeCollector out, String text, float y, int color) {
        if (text.isEmpty()) return;
        var seq = Component.literal(text).getVisualOrderText();
        float x = -font.width(seq) / 2f;
        out.submitText(pose, x, y, seq, false, Font.DisplayMode.POLYGON_OFFSET, FULL_BRIGHT, color, 0, 0);
    }
}
