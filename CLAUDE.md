# CLAUDE.md

Guidance for Claude (and humans) working on this repository.

## Project

Electronics Mod for **Minecraft 26.4.1 / Forge 68.0.1**, mod id `electronicsmod`, **Java 25**,
Gradle 9.9.4, ForgeGradle 7. (Versions up to 0.2.0 targeted Minecraft 1.21 / Forge 51.)
Real circuit simulation (Modified Nodal Analysis) with soldering, multimeter, lab power supply,
function generator, oscilloscope, logic gates. The user is German-speaking: talk to them in German,
keep code, comments and commit messages in English, and every player-facing text in **both**
`en_us` and `de_de`.

The Gradle project lives in `Forge-Tutorial-1.21.X-1-setup/` (run all Gradle commands there).

## Commands

```bash
cd Forge-Tutorial-1.21.X-1-setup
./gradlew build                 # compile + JUnit simulator tests -> build/libs/electronicsmod-<version>.jar
./gradlew runGameTestServer     # in-world GameTests (must print "All N required tests passed")
./gradlew runClient             # play; ELECTRONICSMOD_SHOWCASE=overview|close|gallery builds a demo
python3 tools/generate_textures.py   # 16x16 pixel art -> textures/
python3 tools/generate_data.py       # blockstates, item models, loot, recipes, tags, worldgen
python3 tools/generate_lang.py       # en_us.json + de_de.json + handbook pages
python3 tools/generate_gametests.py  # data-driven GameTest instances
blender --background --python tools/blender/build_models.py   # 3D models -> models/block + previews
```

After changing a generator script, re-run it and commit the script **and** its output. Never hand-edit
generated JSON/PNG files. `run/` and `build/` are never committed.

### 26.x API notes (things that differ from older tutorials)

- Blocks/items need `Properties.setId(REGISTER.key(name))`; block items use `useBlockDescriptionPrefix()`.
- Block entities save with `ValueInput`/`ValueOutput`; `onRemove` is gone (use `affectNeighborsAfterRemoval`).
- EventBus 7: events have their own `BUS`; `RegisterColorHandlersEvent` is on the **default** bus,
  `RegisterEvent` on the mod bus. Screens, block entity renderers and item tint sources are registered
  into client registries (`ClientRegistries.*`) via `RegisterEvent`; never register the same object twice.
- Renderers use render states (`extractRenderState` + `submit`); screens use `GuiGraphicsExtractor`.
- GameTests: test functions go into `Registries.TEST_FUNCTION`, test instances are JSON in
  `data/electronicsmod/test_instance` (`tools/generate_gametests.py`), excluded from the release jar.
- Headless client in the cloud: install `libegl1 libegl-mesa0`, run under `xvfb-run` with
  `SDL_VIDEO_FORCE_EGL=1`; send keys with plain `xdotool key` (SDL3 ignores `--window`).

## Architecture

| Path (under `src/main/java/de/enginegames/electronicsmod/`) | Purpose |
|---|---|
| `sim/` | Pure Java solver, no Minecraft imports. `MnaSystem` (matrix), `CircuitSolver` (piecewise-linear iteration), one `*Element` per part. Node 0 = ground. Unit tests in `src/test`. |
| `circuit/` | `CircuitManager`: flood fill + union-find over `ElectricalBlock`s, rebuilds dirty circuits, simulates every server tick. |
| `block/` | `ComponentBlock` (facing + soldered), `Layout` (which side is which terminal), wires, gates. |
| `blockentity/` | Per-part logic: element parameters, burnout, displays, NBT. |
| `item/` | Soldering iron, multimeter, screwdriver, `ComponentBlockItem` (value data component). |
| `menu/`, `client/` | Workbench and oscilloscope GUIs, display renderer, resistor colour tint. |
| `registry/` | DeferredRegisters. New floor parts go into `ModBlocks.ELECTRICAL` via `electrical(...)`. |
| `dev/`, `gametest/` | Developer-only; excluded from the release jar. |

Terminal convention: front = the direction the player looked while placing. `Layout.TWO`: front 0,
back 1. `Layout.THREE`: front 0, left 1, back 2. Instruments face the player (`Layout.SIDES`).

### Adding a component (checklist)

1. `sim/<Name>Element` + unit test in `src/test/.../sim`.
2. Block entity in `blockentity/`, register type in `ModBlockEntities`, block in `ModBlocks`.
3. Model in `tools/blender/model_defs.py`, texture in `tools/generate_textures.py`.
4. Blockstate/item model/loot/recipe in `tools/generate_data.py`, texts in `tools/generate_lang.py`.
5. Ideally a GameTest in `gametest/CircuitGameTests.java` (watch out: wires connect to *every*
   neighbour – a return wire next to a plus wire is a short circuit).
6. Run `./gradlew build` and `./gradlew runGameTestServer`.

## Security rules (multiplayer servers are the threat model)

- Never trust the client. Validate every menu button id, clamp every value from item data
  components or NBT, keep block interactions in vanilla `useOn`/`useItemOn` paths (reach and
  permission checks).
- No network access, file access, reflection, `Runtime.exec`, scripting or Java deserialization in mod code.
- Keep the solver bounded: respect `Config.maxCircuitNodes()` / `maxCircuitBlocks()`, do not add
  unbounded loops or allocations per tick.
- Developer helpers must stay behind environment variables and out of the release jar.
- Pin build plugins and dependencies to exact versions; GitHub Actions are pinned by commit SHA.
- Never commit secrets, `.env`, keystores, IDE folders or personal paths. Never put the user's
  e-mail or personal data into files, commits or requests to external services.

## Legal

MIT License (see `LICENSE`, `NOTICE.md`). Do not copy Minecraft/Mojang assets or code into the repo;
reference vanilla models instead. Keep the "NOT AN OFFICIAL MINECRAFT PRODUCT" notice in README and
`mods.toml`. Only add third-party code with a compatible license and list it in `NOTICE.md`.
