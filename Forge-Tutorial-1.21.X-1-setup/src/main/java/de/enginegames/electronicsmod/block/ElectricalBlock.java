package de.enginegames.electronicsmod.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** A block that takes part in circuits. Terminals are connected through horizontal sides. */
public interface ElectricalBlock {
    /** Terminal index exposed on the given side, or -1 if this side does not connect. */
    int terminalAt(BlockState state, Direction side);

    /** Whether the given terminal is hard-wired to ground (0 V reference). */
    default boolean isGroundTerminal(BlockState state, int terminal) {
        return false;
    }

    /** Translation key suffix for a terminal, used by the multimeter. */
    default String terminalName(BlockState state, int terminal) {
        return "node";
    }

    static boolean connects(BlockState neighbor, Direction sideOfNeighbor) {
        return neighbor.getBlock() instanceof ElectricalBlock eb && eb.terminalAt(neighbor, sideOfNeighbor) >= 0;
    }
}
