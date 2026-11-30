package de.enginegames.electronicsmod.block;

import de.enginegames.electronicsmod.registry.ModBlockEntities;

/** A light emitting diode of a given colour. */
public class LedBlock extends StatefulComponentBlock.Light {
    private final LedColor color;

    public LedBlock(Properties props, LedColor color) {
        super(props, Layout.TWO, true, false, ModBlockEntities.DIODE, "anode", "cathode");
        this.color = color;
    }

    public LedColor color() {
        return color;
    }
}
