package de.enginegames.electronicsmod.block;

import de.enginegames.electronicsmod.registry.ModBlockEntities;
import de.enginegames.electronicsmod.sim.LogicGateElement;

/** A 5 V logic gate chip. */
public class LogicGateBlock extends ComponentBlock {
    private final LogicGateElement.Type type;

    public LogicGateBlock(Properties props, LogicGateElement.Type type) {
        super(props, type.inputs > 1 ? Layout.THREE : Layout.TWO, true, false, ModBlockEntities.LOGIC_GATE,
                type.inputs > 1 ? new String[]{"output", "input_a", "input_b"} : new String[]{"output", "input"});
        this.type = type;
    }

    public LogicGateElement.Type type() {
        return type;
    }
}
