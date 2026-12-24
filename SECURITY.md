# Security Policy

## Supported versions

| Version | Minecraft | Forge | Supported |
|---|---|---|---|
| 0.3.x | 26.4.1 | 68.0.1+ | ✅ |
| 0.2.x | 1.21 | 51.0.32+ | ❌ |
| < 0.2 | 1.21 | | ❌ |

Only the latest release receives security fixes.

## Reporting a vulnerability

**Please do not open a public issue for security problems.**

Report them privately through GitHub: open the repository's **Security** tab →
**Report a vulnerability** (GitHub private vulnerability reporting). Include:

- the mod version, Minecraft/Forge version and whether it is single player or a server,
- steps to reproduce (a small world or a list of blocks is ideal),
- what an attacker can achieve.

You can expect a first answer within 7 days. Fixed issues are published as a GitHub Security
Advisory and mentioned in the [CHANGELOG](CHANGELOG.md). Please give us up to 90 days to release a
fix before disclosing details.

## Scope

In scope – anything a player on a multiplayer server can do that they should not be able to, e.g.

- crashing or freezing a server, or using huge amounts of memory/CPU (circuit simulation, packets),
- duplicating items, changing blocks out of reach or bypassing spawn protection / permissions,
- reading data of other players or of the server,
- making the server or another client execute code or load files.

Out of scope – problems that need operator rights, a modified server, or creative mode on
a server where the player is already trusted; bugs in Minecraft, Forge or other mods.

## Hardening for server owners

`config/electronicsmod-common.toml`:

- `maxCircuitNodes` (default 256) and `maxCircuitBlocks` (default 4096) cap how large a simulated
  circuit can get. The solver cost grows with the cube of the node count: **do not raise
  `maxCircuitNodes` on public servers.**
- `simulationSubsteps` (default 2) multiplies the simulation cost; keep it low on busy servers.
- `componentBurnout` can be disabled if burning components cause trouble on your server.

## How the mod is built to be safe

- The server never trusts the client: menu buttons are range checked, every component value coming
  from items or saved data is checked for NaN/Infinity and clamped to its physical range, raw block
  entity data can only be set by operators, and every block interaction goes through vanilla
  reach/permission checks.
- Networks larger than `maxCircuitBlocks` are handled as one "too large" circuit (regression test
  `oversizedNetworkDoesNotLeak`), so editing them cannot leak memory.
- No network access, no file access, no reflection, no command execution, no deserialization of
  untrusted data besides Minecraft's own NBT/codecs.
- Developer tools (showcase world builder, GameTests) are excluded from the release jar.
- Build plugins and dependencies use exact versions; the Gradle distribution is checked against its
  official SHA-256; CI validates the Gradle wrapper and runs with read-only permissions.
