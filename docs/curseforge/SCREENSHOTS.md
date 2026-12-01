# Images

`DESCRIPTION.md` names each image by its URL. Once a new shot is on the project's Images tab, put its URL in the
table and swap it into `DESCRIPTION.md`.

Scenes are in the `Backport Showcase` instance. The 2026-12 revamp (R2-R5 in
`Releases/screenshot-scenes/REVAMP_PLAN.md`) added or replaced the rows that have a "Replaces" entry. Its scenes were built on the
`G:\VBPTest\showcase-uabb` rig, in `AquaticBeesShowcase`, a copy of the instance's seed 171 world, so the
coordinates below are the instance's. The finals are in `Releases/screenshot-scenes/uabb-review/finals/`, named as below: shot with Complementary Reimagined r5.7.1 (default settings) under OptiFine HD U G5, from a client with the instance's mods joined to the rig, so the instance itself was not used. Older
scenes are numbered as in `Releases/screenshot-scenes/SCENES.md`.

| File | Where it sits | Replaces | Scene | Taken | URL |
| --- | --- | --- | --- | --- | --- |
| `bb-meadow-hero.jpg` | header | `bb-beehives-flower-field` | Hero meadow | yes | |
| `bb-angry-bees-close.jpg` | Bees | `bb-angry-bees-zombie` | Angry bees | yes | |
| `bb-bees-pollinating-crops.jpg` | Bees | new | Farm | yes | |
| `bb-bees-flying-home.gif` | Bees | new | Farm GIF | yes | |
| `bb-bee-nest-oak-tree.jpg` | Nests and hives | | 12 (`SCENES.md`) | yes | `2180/908/bb-bee-nest-oak-tree-jpg.jpg` |
| `bb-honey-dripping.gif` | Nests and hives | new | Farm GIF | yes | |
| `bb-honeycomb-hive-sunset.jpg` | Honey | | 15 (`SCENES.md`) | yes | `2180/905/bb-honeycomb-hive-sunset-jpg.jpg` |
| `bb-honey-bottle.jpg` | Honey | new | Farm | yes | |
| `bb-honey-block-tower.jpg` | Honey | new | Honey tower | yes | |
| `bb-cracked-iron-golems.jpg` | Iron golems | | 14 (`SCENES.md`) | yes | `2180/909/bb-cracked-iron-golems-jpg.jpg` |

All URLs are prefixed with `https://media.forgecdn.net/attachments/`. Delete each replaced image from the Images tab
once its replacement is live.

## Building the revamp scenes in the instance

Each scene is a command list in `G:\VBPTest\showcase-uabb\scenes\<scene>.txt`, written by the script of the same
name in `G:\VBPTest\showcase-uabb\tools\scenes\`. To build one in another copy of the world, copy the `.txt` into
that server's scenes folder and run `/sch file <scene>` (ShowcaseHelper). Never build over plain RCON.

*   `bb_hero_meadow`, `bb_angry_close`, `bb_farm`, `bb_honey_slide`.
*   `bb_hero_meadow` also needs the honey bottle on the table, summoned after the build:
    `/summon minecraft:item -598.55 68.02 -787.5 {Item:{id:"buzzybeesbackport:honey_bottle",Count:1b},NoGravity:1b,Age:-32768,PickupDelay:32767,Invulnerable:1b,Motion:[0d,0d,0d]}`
*   For the flying-home GIF, rebuild the farm with `python bb_farm.py ai`, which spawns AI bees instead of frozen ones.
*   A hive's honey level is in its tile entity, not its block state: `/setblock ... honey_level=5` leaves it empty.
    Fill one with `/blockdata <x> <y> <z> {HoneyLevel:5}`. The scripts do this.

## Stills

| Scene | Teleport | Time | Notes |
| --- | --- | --- | --- |
| Hero meadow | `/tp @p -594.5 68 -782.5 180 16` | 1500 | Morning sun from the right. Five hives round a flower bed, two full; bees frozen in flight. |
| Angry bees | `/tp @p -515.5 64 -895.5 163.1 -6` | 6000 | Swarm on a zombie 3-4 blocks ahead; the full nest on the oak above. |
| Farm (crops) | `/tp @p -617.5 69 -756.5 -90 14` | 2500 | Low along the rows toward the hives. 1000 for warmer light. |
| Honey bottle | `/tp @p -602.0 69 -753.5 -90 -12` | 2500 | First person, honey bottle in the main hand, the full hive over the campfire ahead. |
| Honey tower | `/tp @p -565.5 67 -785.5 90 -16` | 3000 | The draft has no slide in it. For the final, a second player at `-570.6 67 -785.5`, pressed into the tower's east face mid-slide. |

## GIFs

4 to 6 seconds, daylight, full opaque frames with one palette, under 4 MB. Stand still.

| GIF | Teleport | Time | Setup |
| --- | --- | --- | --- |
| Honey dripping | `/tp @p -602.4 69 -759.5 -90 10` | 2500 | The three full hives under the slab beam. |
| Bees flying home | `/tp @p -605.5 69 -749.5 -124 6` | 2500 | Farm built with `ai`. Replace the campfire hive at `-600 71 -754` so it is empty (`/blockdata ... {HoneyLevel:5}` after), kill every bee nearby, then summon four bees behind the camera with `HasNectar:1b` and `HivePos:{X:-600,Y:71,Z:-754}`. They fly in over the camera and into the hive, so the loop starts and ends with no bees (commands in `tools/gif_bb_home2.py`). |
