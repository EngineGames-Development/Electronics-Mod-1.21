# Changelog

## 0.2.0

- New components: zener diode, inductor, PNP transistor, P-channel MOSFET, 7805 voltage regulator,
  photoresistor (LDR), push button, logic gates (NOT, AND, OR, NAND, NOR, XOR).
- Security: circuits are limited to `maxCircuitNodes` (default 256) so a huge circuit cannot freeze a server.
- Security: networks larger than `maxCircuitBlocks` no longer leak memory on every edit (could crash a server).
- Security: component values from items and saved data are checked for NaN/Infinity and clamped;
  raw block entity data can only be set by operators.
- Fix: push buttons always release, even if their chunk unloads while pressed.
- mods.toml now requires Forge 51.0.32+ instead of accepting any version.
- Release jar no longer contains developer tools or GameTests.
- Publishing: LICENSE, NOTICE, SECURITY, CONTRIBUTING, CI with tests.

## 0.1.0

- First playable version: circuit simulator, wires, resistors, capacitors, diodes, LEDs, NPN,
  N-MOSFET, op-amp, battery, solar cell, lamp, buzzer, panel meter, redstone converters, lab power
  supply, function generator, oscilloscope, soldering, multimeter, workbench, tin ore, handbook.
