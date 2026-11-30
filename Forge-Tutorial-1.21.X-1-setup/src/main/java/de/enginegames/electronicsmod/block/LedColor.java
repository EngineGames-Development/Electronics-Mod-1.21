package de.enginegames.electronicsmod.block;

/** LED colours with their typical forward voltage. */
public enum LedColor {
    RED(1.8, 0xFF2020),
    YELLOW(2.0, 0xFFD020),
    GREEN(2.1, 0x30FF40),
    BLUE(3.0, 0x3070FF),
    WHITE(3.1, 0xF0F0FF);

    public final double forwardVoltage;
    public final int rgb;

    LedColor(double vf, int rgb) {
        this.forwardVoltage = vf;
        this.rgb = rgb;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
