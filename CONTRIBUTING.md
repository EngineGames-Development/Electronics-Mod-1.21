# Contributing

Thanks for helping! Please keep pull requests small and focused.

## Development setup

- Java 21, the Gradle wrapper does the rest: `cd Forge-Tutorial-1.21.X-1-setup && ./gradlew build`
- Run the game: `./gradlew runClient`
- Optional: Blender 4.x (models) and Python 3 with Pillow (textures)

## Before you open a pull request

```bash
cd Forge-Tutorial-1.21.X-1-setup
./gradlew build              # compiles and runs the simulator unit tests
./gradlew runGameTestServer  # builds circuits in a real world and checks them
```

- Generated files (`src/main/resources/**` JSON, textures, models) come from the scripts in `tools/`.
  Change the script, re-run it, and commit both.
- New components need: a simulation element with a unit test, a block entity, a Blender model in
  `tools/blender/model_defs.py`, data (`tools/generate_data.py`), translations in English **and** German
  (`tools/generate_lang.py`) and ideally a GameTest.
- Everything the server receives from a client must be validated on the server.
- Only contribute your own work. By contributing you agree that it is licensed under the MIT License.
- Report security problems privately, see [SECURITY.md](SECURITY.md).
