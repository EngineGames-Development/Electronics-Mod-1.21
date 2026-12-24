# Changelog

## Unreleased

- Build: Gradle wrapper 9.9.4 (was 9.7.1), JUnit 6.1.3 for the simulator tests (was 5.10.2).

## 0.3.0

- **Ported to Minecraft 26.4.1 / Forge 68.0.1** (Java 25, Gradle 9.7.1, ForgeGradle 7). The 1.21 version
  stays available in the git history (tag the commit before this change if you need it).
- Gradle wrapper download is now verified with the official SHA-256 checksum.
- Parchment mappings are no longer needed (Minecraft 26 ships without obfuscation).
- Block entities save through the new ValueInput/ValueOutput API, displays use the new render-state
  renderer, screens use the new GUI extraction API, GameTests use data-driven test instances.
- Data files use the 26.x formats (string ingredients, loot `modifier`/`condition`, `worldgen/feature`,
  item model definitions in `assets/electronicsmod/items`, common `c:` tags).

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
