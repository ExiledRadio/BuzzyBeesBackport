# Architecture

A map of this repository. Buzzy Bees Backport brings Minecraft 1.15 (Buzzy Bees) to 1.12.2 and requires Backport
Core. The plan is [docs/PLAN.md](docs/PLAN.md); this file only says where things are.

Code: `src/main/java/com/exiledradio/buzzybeesbackport/`. Entry points: `BuzzyBeesBackport` (the `@Mod` class) and
`ModConfig` (`config/buzzybeesbackport.cfg`).

## Layout

| Class | Path | What it does |
| --- | --- | --- |
| `ModConfig` | `ModConfig.java` | Every setting, one category per stream |
| `Content` | `common/Content.java` | Names and registers every block and item; places them in creative tabs |
| `ClientSetup` | `client/ClientSetup.java` | Client-only setup: item models, starts the client self-test |
| `Owners` | `common/Owners.java` | Which family mod owns a shared block; `Owners.ours(name)` lookups |
| `NetworkHandler` | `network/NetworkHandler.java` | The one channel; a block of five packet ids per stream |
| `LookAndFeel` | `lookfeel/LookAndFeel.java` | Declares 1.15 and 1.15.2 to Core's look system; the bee panorama |

Other classes in `common/`:

- `Advancements`: grants the mod's advancements from code (1.12.2 has no 1.15 triggers).
- `Compat`: soft integrations with other family mods and this mod's ownership declarations.

## Features

| Package | What it is | Vanilla version |
| --- | --- | --- |
| `api` | `BeeFlowers`, `BeeNests`, `BeeSmoke`: what later backports add flowers, nest trees and smoke through | 1.15 |
| `babies` | The redrawn baby bee model, shown with Game Drops Backport (`BabyModels` picks it) | 26.1 |
| `bee` | Bees, bee nests and beehives (stream B) | 1.15 |
| `golem` | Iron golem cracking and iron-ingot repair (stream I) | 1.15 |
| `honey` | Honey bottle, honeycomb, honey block, honeycomb block, honey/slime piston rule (stream H) | 1.15 |
| `nestgen` | Nests on generated trees and grown saplings, Dynamic Trees included (stream G) | 1.15 |
| `tweaks` | 1.15's smaller changes, one config switch each (stream X) | 1.15 |
| `worldgen` | `Placement115`: 1.15.2's structure spacings and salts for Core's placement table | 1.15.2 |
| `migrate` | Future MC bee blocks and bees carried over (stream F) | - |
| `asm` | The coremod | - |
| `client` | `ClientSetup` | - |
| `common` | Shared registration, ownership, advancements | - |
| `lookfeel` | `LookAndFeel` and the Sneak/Sprint toggle migration | - |
| `network` | `NetworkHandler` | - |

Each stream has its own doc in [docs/streams/](docs/streams/).

## What comes from Backport Core

Requires `backportcore@[1.5.1,)`. From the imports:

- `creative.CreativePlacement`: vanilla creative tab placement (`common/Content`, `bee/BeeContent`).
- `ownership.BlockOwnership`: ownership declarations (`common/Compat`).
- `shared.campfire`, `tweak.RecipeTweaks`: the campfire is Core's shared block; this mod passes its settings and
  recipe hook (`BuzzyBeesBackport`).
- `gameevent.*`: game events from beehives (`bee/BlockBeehive`).
- `presentation.*`: the look system, `Look115`, options (`lookfeel/`, `babies/client/BabyModels`).
- `settings.Setting`: the settings screen (`ModConfig`).
- `duplicate.DuplicateBlocks`, `migrate.FutureMcTable`: Future MC duplicates and migration (`migrate/`, `ModConfig`).
- `worldgen.StructurePlacements`, `structure.Structures`: structure placement table (`worldgen/Placement115`).
- `worldgen.FlatWorlds`, `terrain.DecorationSource`: nests in flat worlds and other generators (`nestgen/`).

See [Core's API](https://github.com/ExiledRadio/BackportCore/blob/main/docs/API.md).

## Moving into Core 1.6.0

- Q1 (mob-model/animation library, still testing; branch `claude/q1-model-lib`): `babies/client/model`'s
  `ModelPart`, `PartPose`, `PartDefinition`, `MeshDefinition`, `Cube`, `CubeDeformation`, `CubeListBuilder`,
  `LayerDefinition` and `BabyModel` move to Core's `client.model`. `babies/client/BabyModels` stays.
- Q2 (coremod helpers `asm.AsmUtil` / `util.PatchCheck`, merged into Core's `release-1128`): `asm/Asm` is deleted and
  the transformers use Core's `asm.AsmUtil`. This repo's branch `claude/q2-asm-helpers` is not merged yet.

## Coremod

`asm/BuzzyBeesCore` (no MixinBooter), named in the jar manifest and by `-Dfml.coreMods.load` in `build.gradle`.
Eight transformers in `asm/`: `PistonStickTransformer`, `WorkbenchShiftTransformer`, `ElytraStartTransformer`,
`FireworkAngleTransformer`, `ShoulderRidingTransformer`, `HiddenEffectsTransformer`, `WorldTweaksTransformer` (P7-P9)
and `BedReachTransformer`, with helpers in `asm/Asm`. Patches P1-P10 are documented in
[docs/PATCHES.md](docs/PATCHES.md).

## Self-tests

Tests live in `src/selftest/java/com/exiledradio/buzzybeesbackport/selftest/` and are compiled in only when
`-Pselftest` is set. The value is a comma-separated list of groups, or `all`:

```
./gradlew runServer -Pselftest=all
./gradlew runServer -Pselftest=honey,bees
./gradlew runClient -Pselftest=client
```

Server groups: `bees`, `campfire`, `family`, `fixes`, `flat`, `futuremc`, `golems`, `honey`, `lookfeel`,
`mechanics`, `nests`, `scaffold`, `tweaks`. The server writes `eclipse/selftest-report.txt` and logs
`SELFTEST DONE pass=N fail=M`. `client` runs `ClientLookFeelTest` at the title screen, logs
`CLIENT SELFTEST DONE pass=N fail=M`, then closes the game.

A test run puts the test classes in the jar, so build the release jar after the last test run.

- `tools/flat/selftest.sh [default|decoration|forest]`: runs the `flat` group in a fresh superflat world, then
  restores `eclipse/server.properties`.

## tools/

| Folder/script | What it does |
| --- | --- |
| `assets.py` | Shared helpers for the asset generators: textures, models, sounds and names from modern Minecraft |
| `check_assets.py` | Checks every block state and item has a model, texture and name, from the self-test's dumps |
| `bees/`, `honey/`, `golems/` | Asset generators for each stream (`generate.py`; `.sounds` lists the sound events) |
| `babies/textures.py` | Copies 26.1's baby textures from the 26.3 client jar |
| `babies/png_rgba.py` | Rewrites keyed (tRNS) PNG transparency as an alpha channel for 1.12.2 |
| `futuremc/states.py` | Writes `migration/futuremc_states.json`, Future MC 0.2.21's bee block metadata |
| `tweaks/switches.py` | The tweaks stream's config switches: field, name, comment, default |
| `tweaks/generate.py` | The tweaks stream's language lines |
| `lang/` | `build_langs.py` (the family's 18 languages, settings in `langs.json`), `vanilla_keys.py`, `vanilla_text.py` |

## docs/

Plain Markdown: hand-written plans, API notes, patch notes and checklists, read on GitHub and in the editor and
diffed with the code. Nothing is generated.

- [PLAN.md](docs/PLAN.md): scope, ownership, streams and their ids, status.
- [streams/](docs/streams/): one doc per stream.
- [PATCHES.md](docs/PATCHES.md): the bytecode patches.
- [CORE_REQUESTS.md](docs/CORE_REQUESTS.md): what this mod needs from Backport Core.
- [CREATIVE_TABS.md](docs/CREATIVE_TABS.md): where each item sits in the creative tabs.
- [IN_GAME_CHECKLIST.md](docs/IN_GAME_CHECKLIST.md): what only a real client can check.
- [curseforge/](docs/curseforge/): the CurseForge description and changelog.
