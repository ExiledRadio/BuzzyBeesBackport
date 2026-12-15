# 1.4.3

*   Data pack advancements can test for broken bee nests and sliding down honey blocks.
*   Vindicators have their fifth idle sound, as in 1.15. Setting: Core's Newer Sounds (on).
*   Needs Backport Core 1.9.0 or later.

# 1.4.2

*   Fixed: trying to sleep in Game Drops' straw bed said "Respawn point set", though a straw bed never sets your spawn. The message now shows only when the respawn point really changes.
*   Fixed a server crash (ConcurrentModificationException in PlayerAdvancements) when a world loaded or after `/reload` in large packs. Adding bees to Two by Two and honey to A Balanced Diet no longer reloads every player's advancements.
*   Fixed: the game crashed at startup with Aqua Acrobatics installed.
*   Fixed: on Cleanroom 0.7, beds kept 1.12.2's reach instead of 1.15's.
*   Less lag when world generation places blocks next to this mod's blocks.
*   Needs Backport Core 1.8.0 or later.

# 1.4.0

*   Sound effects shared with other backports now come from Backport Core, so the jar is smaller. Nothing sounds different.
*   Needs Backport Core 1.7.0 or later.

# 1.3.0

*   The jar is now named `Backport-BuzzyBees-1.3.0.jar`. If you install by hand, delete the old `BuzzyBeesBackport-*.jar` first, or Forge stops with a duplicate mod error.
*   For mod authors: the coremod helpers and baby models use Backport Core's shared code. Nothing changes in game.

Needs Backport Core 1.6.0 or newer.

# 1.2.1

*   **CraftTweaker**: the campfire takes `mods.backport.Campfire` changes (see Backport Core's guide).
*   **The campfire moved to Backport Core** 1.5.1, so this mod and Village & Pillage Backport share one. A world with this mod's campfires no longer stops at the missing-blocks prompt when Village & Pillage is added: campfires, lit or out, keep what was cooking on them. The `campfire.enabled` setting is gone; the cooking settings stay.

Needs Backport Core 1.5.1 or newer.

# 1.2.0

*   **Honey bottles can be drunk on a full hunger bar**, as in 1.15, so they cure Poison any time.
*   **Mobs avoid walking over honey blocks** when they find a path, as in 1.15: a step on honey costs them as much as one beside fire.
*   **Magma blocks hurt guardians, elder guardians, squid, silverfish, endermites and bats**, as in 1.15. Fire Resistance and Frost Walker still protect.
*   **Ocelots**: 5% of naturally spawned ocelots are kittens, as in 1.15, and jungles list ocelots in groups of 1 to 3, as current Java does.
*   **Fixed**: when one chunk's generation set off a neighbor's, the rest of the first chunk's animals missed the baby chance.
*   **Fixed**: cracked iron golems did not flash red when hit.
*   **Items thrown out of the Creative inventory last 5 minutes**, like any other dropped item, as in 1.15 (they lasted 1).
*   **Bed reach is measured from the middle of the bed**, as in 1.15.2: within 3 blocks of either half, and the monster check is centered the same way.
*   **Storage-block recipes unlock from one item**, as in 1.15: one iron ingot, wheat or diamond teaches you its block (it took 9).
*   **Curse of Vanishing items in a horse's, donkey's, mule's or llama's inventory vanish when it dies**, as in 1.15.
*   **Ender pearls wait for a thrower who logs out**: back before it lands, you're teleported, as in 1.15. The pearl used to vanish.
*   **Water and lava buckets can't wash away end portal blocks**, from a dispenser or by hand, as in 1.15. A dispenser throws the bucket out instead.
*   **Village & Pillage's scaffolding burns for 2 items** in a furnace (400 ticks), as in 1.15. Bamboo still burns for a quarter.
*   **Sculk sensors hear honey being bottled from a hive** (`fluid_pickup`, as in 1.19), with a backport that has vibrations installed.

Needs Backport Core 1.5.0 or newer.

# 1.1.4

*   **Faster world generation with Dynamic Trees**: finding the trunks for bee nests no longer looks up every block's name.

# 1.1.3

*   **Dynamic Trees**: bee nests grow on Dynamic Trees' oaks and birches, with 1.15's chances per biome. With Dynamic Trees installed, worlds had no bee nests.
*   **Nests sit against dynamic trunks**: a Dynamic Trees trunk is often thinner than a block, so up to the nest it grows a full log thick and the nest hangs flush, as on a vanilla tree.

Needs Backport Core 1.4.9 or newer.

# 1.1.2

*   **1.15's look and feel pieces moved into Backport Core**, so every backport of 1.15 or later has them, even without this mod: Sneak and Sprint as Hold or Toggle, the 1.15 button texture, the check box, the multiplayer warning, the window title, the F3 text without chunk updates, the Mojang startup logo, the Accessibility icon, 1.15's splashes and vanilla's text as 1.15 words it.
*   **The Toggle Sneak, Toggle Sprint and 1.15 Splash Texts config settings are gone.** Sneak and Sprint are set on Accessibility Settings, as before; a Toggle you set carries over. The splashes follow Backport Core's Look & Feel settings.
*   The bee panorama stays in this mod.

Needs Backport Core 1.4.7 or newer.

# 1.1.1

*   **26.1's baby bee** when Game Drops Backport is installed: its new model and textures. It follows Game Drops' Baby Models setting; without Game Drops baby bees look as before.

# 1.1.0

*   **More of 1.15's behavior changes**, each with its own switch:
    *   A weaker effect waits under a stronger one of the same kind and comes back when it runs out, so a beacon no longer wipes a potion.
    *   Overworld portals link to portals above y 128 in the Nether instead of building a new one.
    *   Mobs keep away from lava when they find a path.
    *   A block a piston pushes over farmland no longer turns it to dirt.
    *   The Hardcore death screen's **Title Screen** button leaves the world at once.
*   **Bees grow Trails & Tales Backport's torchflower crop** into a torchflower, as in 1.20.
*   **Superflat worlds get bee nests as in vanilla**: none unless the preset has decoration, and then only on its grown oak and birch trees.
*   **Caves & Cliffs Backport's 1.18 terrain**: trees get their bee nests (with bees) from the 1.18 terrain itself, as in 1.18, and no second nest from this mod.

Needs Backport Core 1.3.0 or newer.

# 1.0.1

*   Bee nests no longer generate on the logs around village farms (most noticeable in superflat worlds). Nests now only generate on grown oak and birch trees, as in 1.15.

# 1.0.0

First release: all of 1.15 Buzzy Bees on 1.12.2. Needs Backport Core 1.1.0 or newer. Fluidlogged API comes through Backport Core and only adds waterlogging.

Everything is in vanilla's creative tabs where 1.19.2 lists it (bee nests and beehives with the decoration blocks, the honey block in Redstone, the honey bottle in Foodstuffs, the bee's spawn egg among the others); the mod has no tab of its own.

*   **Bees**: pollinating flowers, growing crops, making honey, going home at night and in rain, anger shared with their hive mates, stinging and dying after a sting, breeding and following you for flowers. 1.15's model, textures, sounds and particles, and a spawn egg.
*   **Bee nests** on oak and birch trees in plains, sunflower plains, flower forests, forests and birch forests, and on oak and birch trees grown from saplings near flowers. **Beehives** to build.
*   **Honey**: shears and glass bottles on full nests and hives, by hand or from a dispenser; campfires and fire underneath keep bees calm; Silk Touch moves nests and hives with their bees; comparators read honey.
*   **Honey bottle**, **honeycomb**, **honey block** (slow, sticky, slides, breaks falls, moves with pistons but not with slime) and **honeycomb block**.
*   **Iron golems** crack as they are hurt and are repaired with iron ingots.
*   **1.15's smaller changes**, each with its own switch: end stone bricks, boats as fuel, sponges drying in the Nether, rails facing you, fern seeds, baby zombies from spawn eggs, baby animals, parrots, eating in Creative, beds setting your spawn, five new game rules, dispensers (bottles, armor stands, campfires, fireworks), bells on redstone, splash texts, shift-clicking into the crafting grid, elytra opening while rising, toggle sneak and sprint, the Two by Two and A Balanced Diet advancements, parrots staying on while riding, experience dropping with the loot.
*   **1.15's look and feel**, through Backport Core: the bee panorama on the title screen, 1.15's three new splashes ("Buzzy Bees!" among them), **Sneak** and **Sprint** as Hold or Toggle on Accessibility Settings (the same setting as `tweaks.toggleSneak` and `tweaks.toggleSprint`), a hardcore death screen whose second button is **Title screen**, and a window title that says what you are playing ("Minecraft* 1.12.2 - Singleplayer"). When a newer update backport is installed too, the newest update's look wins, as in vanilla.
*   Advancements *Sticky Situation*, *Bee Our Guest* and *Total Beelocation*.
*   **Seed maps: worlds match 1.15.** A new world generated with this mod (and the 1.13 and 1.14 backports) matches what 1.15 generates for the same seed, so seed map sites set to 1.15 show its biomes and structures where they really are. Checked against Minecraft 1.15.2's own code over six seeds. The biome of each block blends between biomes as in 1.15, so villages, temples and other structures near a biome's edge start where 1.15 starts them. With a backport of a later update installed as well, the world matches that update instead.
*   Works with Village & Pillage Backport's campfires, flowers, berry bushes, bells and golems, and brings its own campfire when Village & Pillage isn't installed.
*   Worlds that had another mod's bees, nests, hives and honey keep them, converted to this mod's, with the bees and honey inside.
*   Every setting is on Backport Core's settings screen, under Mod Options.
*   Eighteen languages.
