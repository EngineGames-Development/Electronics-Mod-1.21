package de.enginegames.electronicsmod.block;

import net.minecraft.core.Direction;

/** Defines which side of a block exposes which terminal, relative to its facing. */
public enum Layout {
    /** Every horizontal side is terminal 0 (the other pole is ground). */
    ONE,
    /** Front = terminal 0, back = terminal 1. */
    TWO,
    /** Front = terminal 0, left side = terminal 1, back = terminal 2. */
    THREE,
    /** Instrument: plus jack on the right, minus jack on the left (seen from the front). */
    SIDES,
    /** Instrument probe: every side except the front is terminal 0. */
    PROBE;

    public int terminalAt(Direction facing, Direction side) {
        if (side.getAxis().isVertical()) return -1;
        return switch (this) {
            case ONE -> 0;
            case TWO -> side == facing ? 0 : side == facing.getOpposite() ? 1 : -1;
            case THREE -> side == facing ? 0 : side == facing.getCounterClockWise() ? 1 : side == facing.getOpposite() ? 2 : -1;
            case SIDES -> side == facing.getCounterClockWise() ? 0 : side == facing.getClockWise() ? 1 : -1;
            case PROBE -> side != facing ? 0 : -1;
        };
    }

    public int terminalCount() {
        return switch (this) {
            case ONE, PROBE -> 1;
            case TWO, SIDES -> 2;
            case THREE -> 3;
        };
    }
}
