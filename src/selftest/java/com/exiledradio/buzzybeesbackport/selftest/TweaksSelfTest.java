package com.exiledradio.buzzybeesbackport.selftest;

import com.exiledradio.buzzybeesbackport.asm.BedReachTransformer;
import com.exiledradio.buzzybeesbackport.tweaks.PlayerTweaks;
import com.exiledradio.buzzybeesbackport.tweaks.Tweaks;

import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockCake;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockSourceImpl;
import net.minecraft.block.BlockSponge;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.potion.PotionUtils;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Map;
import java.util.Random;

/** Stream X: 1.15's smaller changes. */
public final class TweaksSelfTest implements SelfTest {

    @Override
    public String name() {
        return "tweaks";
    }

    private EntityPlayerMP player(Check c, WorldServer world, String name, BlockPos at) {
        EntityPlayerMP p = Players.real(world, name);
        world.spawnEntity(p);
        p.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        p.setGameType(GameType.SURVIVAL);
        ReflectionHelper.setPrivateValue(EntityPlayerMP.class, p, 0, "respawnInvulnerabilityTicks", "field_147101_bU");
        return p;
    }

    @Override
    public void run(Check c) {
        blocksAndItems(c);
        placing(c);
        mobs(c);
        players(c);
        creativeThrown(c);
        bedReach(c);
        dispensers(c);
    }

    /** 1.15-pre1: V&P's scaffolding burns for 400 ticks; a stand-in carries its name when V&P isn't here. */
    private void scaffoldingFuel(Check c) {
        Item scaffolding = ForgeRegistries.ITEMS.getValue(new ResourceLocation("villagerbackport", "scaffolding"));
        if (scaffolding != null) {
            c.eq(400, TileEntityFurnace.getItemBurnTime(new ItemStack(scaffolding)), "V&P's scaffolding burns for 2 items");
        }
        Item standIn = new Item().setRegistryName(new ResourceLocation("villagerbackport", "scaffolding"));
        FurnaceFuelBurnTimeEvent low = new FurnaceFuelBurnTimeEvent(new ItemStack(standIn), 50);
        low.setBurnTime(50);
        MinecraftForge.EVENT_BUS.post(low);
        c.eq(400, low.getBurnTime(), "scaffolding's 1.14 burn time of 50 is raised to 400");
        FurnaceFuelBurnTimeEvent high = new FurnaceFuelBurnTimeEvent(new ItemStack(standIn), 1600);
        high.setBurnTime(1600);
        MinecraftForge.EVENT_BUS.post(high);
        c.eq(1600, high.getBurnTime(), "a pack's longer scaffolding burn time is kept");
        Item other = new Item().setRegistryName(new ResourceLocation("villagerbackport", "bamboo"));
        FurnaceFuelBurnTimeEvent bamboo = new FurnaceFuelBurnTimeEvent(new ItemStack(other), 50);
        bamboo.setBurnTime(50);
        MinecraftForge.EVENT_BUS.post(bamboo);
        c.eq(50, bamboo.getBurnTime(), "bamboo keeps 50");
    }

    private void blocksAndItems(Check c) {
        c.eq(3.0F, Blocks.END_BRICKS.getDefaultState().getBlockHardness(c.world, BlockPos.ORIGIN), "end stone bricks hardness 3");
        c.ok(Math.abs(Blocks.END_BRICKS.getExplosionResistance(null) - 9.0F) < 1e-4, "end stone bricks blast resistance 9: " + Blocks.END_BRICKS.getExplosionResistance(null));
        c.eq(1200, TileEntityFurnace.getItemBurnTime(new ItemStack(Items.BOAT)), "a boat burns for 6 items");
        c.eq(1200, TileEntityFurnace.getItemBurnTime(new ItemStack(Items.BIRCH_BOAT)), "any wooden boat");
        scaffoldingFuel(c);
        // Large ferns: about 1 in 8 drops wheat seeds.
        IBlockState fern = Blocks.DOUBLE_PLANT.getDefaultState().withProperty(BlockDoublePlant.VARIANT, BlockDoublePlant.EnumPlantType.FERN)
                .withProperty(BlockDoublePlant.HALF, BlockDoublePlant.EnumBlockHalf.LOWER);
        int seeds = 0;
        for (int i = 0; i < 800; i++) {
            NonNullList<ItemStack> drops = NonNullList.create();
            BlockEvent.HarvestDropsEvent event = new BlockEvent.HarvestDropsEvent(c.world, BlockPos.ORIGIN, fern, 0, 1.0F, drops, null, false);
            MinecraftForge.EVENT_BUS.post(event);
            for (ItemStack s : event.getDrops()) {
                if (s.getItem() == Items.WHEAT_SEEDS) {
                    seeds++;
                }
            }
        }
        c.ok(seeds > 60 && seeds < 150, "large ferns drop wheat seeds about 1 in 8: " + seeds + "/800");
        // Attached stems already drop seeds in 1.12.2 (same block as the growing stem).
        // Each of its three tries succeeds 8 in 15 times, so one harvest gives none 1 time in 10: try 20.
        NonNullList<ItemStack> stem = NonNullList.create();
        for (int i = 0; i < 20; i++) {
            Blocks.MELON_STEM.getDrops(stem, c.world, BlockPos.ORIGIN, Blocks.MELON_STEM.getDefaultState().withProperty(net.minecraft.block.BlockStem.AGE, 7), 0);
        }
        c.ok(!stem.isEmpty(), "a grown melon stem drops seeds (vanilla 1.12.2 already)");
    }

    private void placing(Check c) {
        // Wet sponge in the Nether.
        WorldServer nether = c.world.getMinecraftServer().getWorld(-1);
        BlockPos np = new BlockPos(0, 120, 0);
        nether.getChunk(np);
        for (BlockPos p : BlockPos.getAllInBox(np.add(-2, -1, -2), np.add(2, 3, 2))) {
            nether.setBlockState(p, p.getY() == np.getY() - 1 ? Blocks.NETHERRACK.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
        }
        EntityPlayerMP inNether = player(c, nether, "spongenether", np.east(2));
        ItemStack wet = new ItemStack(Blocks.SPONGE, 1, 1);
        inNether.setHeldItem(EnumHand.MAIN_HAND, wet);
        wet.onItemUse(inNether, nether, np.down(), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        IBlockState sponge = nether.getBlockState(np);
        c.ok(sponge.getBlock() == Blocks.SPONGE && !sponge.getValue(BlockSponge.WET), "a wet sponge placed in the Nether dries: " + sponge);
        nether.removeEntity(inNether);
        BlockPos base = c.area();
        EntityPlayerMP placer = player(c, c.world, "spongeworld", base.add(3, 1, 5));
        ItemStack wet2 = new ItemStack(Blocks.SPONGE, 1, 1);
        placer.setHeldItem(EnumHand.MAIN_HAND, wet2);
        wet2.onItemUse(placer, c.world, base.add(5, -1, 5), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        c.ok(c.world.getBlockState(base.add(5, 0, 5)).getValue(BlockSponge.WET), "in the Overworld it stays wet");

        // Rails along the player's facing.
        placer.rotationYaw = -90.0F; // east
        ItemStack rails = new ItemStack(Blocks.RAIL, 4);
        placer.setHeldItem(EnumHand.MAIN_HAND, rails);
        rails.onItemUse(placer, c.world, base.add(10, -1, 10), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        com.exiledradio.buzzybeesbackport.tweaks.Tweaks.facePendingRails(c.world);
        c.eq(BlockRailBase.EnumRailDirection.EAST_WEST, c.world.getBlockState(base.add(10, 0, 10)).getValue(net.minecraft.block.BlockRail.SHAPE),
                "a lone rail placed facing east runs east-west");
        placer.rotationYaw = 180.0F; // north
        rails.onItemUse(placer, c.world, base.add(14, -1, 10), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        com.exiledradio.buzzybeesbackport.tweaks.Tweaks.facePendingRails(c.world);
        c.eq(BlockRailBase.EnumRailDirection.NORTH_SOUTH, c.world.getBlockState(base.add(14, 0, 10)).getValue(net.minecraft.block.BlockRail.SHAPE),
                "facing north it runs north-south");
        placer.rotationYaw = -90.0F;
        c.world.setBlockState(base.add(18, 0, 9), Blocks.RAIL.getDefaultState(), 3);
        rails.onItemUse(placer, c.world, base.add(18, -1, 10), EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        com.exiledradio.buzzybeesbackport.tweaks.Tweaks.facePendingRails(c.world);
        c.eq(BlockRailBase.EnumRailDirection.NORTH_SOUTH, c.world.getBlockState(base.add(18, 0, 10)).getValue(net.minecraft.block.BlockRail.SHAPE),
                "a rail next to another still connects to it");
        c.world.removeEntity(placer);
    }

    @SuppressWarnings("unchecked")
    private void mobs(Check c) {
        Map<Class<? extends Entity>, ?> sounds = (Map<Class<? extends Entity>, ?>) ReflectionHelper.getPrivateValue(EntityParrot.class, null, "MIMIC_SOUNDS");
        c.ok(!sounds.containsKey(EntityEnderman.class), "parrots no longer imitate endermen");
        c.ok(sounds.containsKey(EntityZombie.class), "but still zombies");

        BlockPos base = c.area();
        EntityPlayerMP player = player(c, c.world, "eggs", base.add(4, 1, 4));
        // Zombies saved in this area by an earlier run would be counted too.
        for (EntityZombie old : c.world.getEntitiesWithinAABB(EntityZombie.class, new net.minecraft.util.math.AxisAlignedBB(base).expand(32, 60, 32).grow(0, 60, 0))) {
            old.setDead();
        }
        EntityZombie adult = new EntityZombie(c.world);
        adult.setPosition(base.getX() + 6.5, base.getY() + 1, base.getZ() + 4.5);
        c.world.spawnEntity(adult);
        ItemStack egg = new ItemStack(Items.SPAWN_EGG, 2);
        ItemMonsterPlacer.applyEntityIdToItemStack(egg, EntityList.getKey(EntityZombie.class));
        player.setHeldItem(EnumHand.MAIN_HAND, egg);
        int before = 0;
        for (EntityZombie z : c.world.getEntitiesWithinAABB(EntityZombie.class, adult.getEntityBoundingBox().grow(2))) {
            if (z.isChild() && !z.isDead) {
                before++;
            }
        }
        c.eq(EnumActionResult.SUCCESS, player.interactOn(adult, EnumHand.MAIN_HAND), "a zombie egg on a zombie is used");
        int babies = -before;
        for (EntityZombie z : c.world.getEntitiesWithinAABB(EntityZombie.class, adult.getEntityBoundingBox().grow(2))) {
            if (z.isChild() && !z.isDead) {
                babies++;
            }
        }
        c.eq(1, babies, "and makes a baby zombie");
        c.eq(1, player.getHeldItemMainhand().getCount(), "using one egg");
        ItemStack husk = new ItemStack(Items.SPAWN_EGG);
        ItemMonsterPlacer.applyEntityIdToItemStack(husk, EntityList.getKey(net.minecraft.entity.monster.EntityHusk.class));
        player.setHeldItem(EnumHand.MAIN_HAND, husk);
        player.interactOn(adult, EnumHand.MAIN_HAND);
        c.eq(1, husk.getCount(), "a husk egg on a zombie does nothing");
        for (EntityZombie z : c.world.getEntitiesWithinAABB(EntityZombie.class, adult.getEntityBoundingBox().grow(2))) {
            z.setDead();
        }
        c.world.removeEntity(player);

        // Babies among animals spawned with a chunk.
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Pre(null, c.world, new Random(), 0, 0, false));
        int young = 0;
        for (int i = 0; i < 400; i++) {
            EntityCow cow = new EntityCow(c.world);
            cow.setPosition(base.getX() + 16 + (i % 10), base.getY() + 1, base.getZ() + 16 + (i / 40));
            c.world.spawnEntity(cow);
            if (cow.isChild()) {
                young++;
            }
            cow.setDead();
        }
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Post(null, c.world, new Random(), 0, 0, false));
        c.ok(young > 5 && young < 45, "about 5% of cows spawned with a chunk are calves: " + young + "/400");
        // A neighbor populated in the middle of a chunk's population: its end doesn't end the outer one.
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Pre(null, c.world, new Random(), 0, 0, false));
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Pre(null, c.world, new Random(), 1, 0, false));
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Post(null, c.world, new Random(), 1, 0, false));
        int nested = 0;
        for (int i = 0; i < 400; i++) {
            EntityCow cow = new EntityCow(c.world);
            cow.setPosition(base.getX() + 16 + (i % 10), base.getY() + 1, base.getZ() + 16 + (i / 40));
            c.world.spawnEntity(cow);
            if (cow.isChild()) {
                nested++;
            }
            cow.setDead();
        }
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Post(null, c.world, new Random(), 0, 0, false));
        c.ok(nested > 5 && nested < 45, "after a nested chunk, the outer chunk's cows still get the 5%: " + nested + "/400");
        EntityCow later = new EntityCow(c.world);
        later.setPosition(base.getX() + 16, base.getY() + 1, base.getZ() + 16);
        c.world.spawnEntity(later);
        c.ok(!later.isChild(), "a cow spawned otherwise is not touched");
        later.setDead();
        ocelots(c);
    }

    /** Ocelots as the wiki has current Java: groups of 1 to 3 in jungles, 5% babies in the regular spawn cycle. */
    private void ocelots(Check c) {
        Biome.SpawnListEntry jungle = null;
        for (Biome.SpawnListEntry e : Biomes.JUNGLE.getSpawnableList(EnumCreatureType.MONSTER)) {
            if (e.entityClass == EntityOcelot.class) {
                jungle = e;
            }
        }
        c.ok(jungle != null && jungle.minGroupCount == 1 && jungle.maxGroupCount == 3, "jungle ocelots come in groups of 1 to 3");
        boolean edge = false;
        for (EnumCreatureType type : EnumCreatureType.values()) {
            for (Biome.SpawnListEntry e : Biomes.JUNGLE_EDGE.getSpawnableList(type)) {
                edge |= e.entityClass == EntityOcelot.class;
            }
        }
        c.ok(!edge, "still no ocelots at a jungle's edge");
        c.ok(Math.abs(Tweaks.babyChance(new EntityOcelot(c.world)) - 0.05F) < 1e-6, "an ocelot's baby chance is 5%");

        // One area for all 1,400: an area each would generate and clear 67,200 blocks of terrain.
        BlockPos at = c.area().add(20, 1, 20);
        int young = 0;
        for (int i = 0; i < 1000; i++) {
            if (specialSpawn(c, at, null).isChild()) {
                young++;
            }
        }
        c.ok(young > 15 && young < 95, "about 5% of ocelots from the regular cycle are babies: " + young + "/1000");
        MobSpawnerBaseLogic spawner = new TileEntityMobSpawner().getSpawnerBaseLogic();
        int fromSpawner = 0;
        for (int i = 0; i < 200; i++) {
            if (specialSpawn(c, at, spawner).isChild()) {
                fromSpawner++;
            }
        }
        c.eq(0, fromSpawner, "a spawner's ocelots are left alone");
        // With a chunk, only the chunk-generation chance applies, so the two never stack.
        MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Pre(null, c.world, new Random(), 0, 0, false));
        int populating = 0;
        try {
            for (int i = 0; i < 200; i++) {
                if (specialSpawn(c, at, null).isChild()) {
                    populating++;
                }
            }
        } finally {
            MinecraftForge.EVENT_BUS.post(new PopulateChunkEvent.Post(null, c.world, new Random(), 0, 0, false));
        }
        c.eq(0, populating, "no regular-cycle chance during chunk generation");
    }

    private EntityOcelot specialSpawn(Check c, BlockPos at, MobSpawnerBaseLogic spawner) {
        EntityOcelot ocelot = new EntityOcelot(c.world);
        ocelot.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        MinecraftForge.EVENT_BUS.post(new LivingSpawnEvent.SpecialSpawn(ocelot, c.world, at.getX() + 0.5F, at.getY(), at.getZ() + 0.5F, spawner));
        return ocelot;
    }

    private void players(Check c) {
        BlockPos base = c.area();
        EntityPlayerMP player = player(c, c.world, "tweakplayer", base.add(4, 1, 4));
        // Eating in Creative.
        player.setGameType(GameType.CREATIVE);
        player.getFoodStats().setFoodLevel(20);
        ItemStack bread = new ItemStack(Items.BREAD);
        player.setHeldItem(EnumHand.MAIN_HAND, bread);
        EnumActionResult r = player.interactionManager.processRightClick(player, c.world, bread, EnumHand.MAIN_HAND);
        c.ok(r == EnumActionResult.SUCCESS && player.isHandActive(), "a full player in Creative can eat bread: " + r);
        player.resetActiveHand();
        BlockPos cake = base.add(6, 1, 4);
        c.world.setBlockState(cake, Blocks.CAKE.getDefaultState(), 3);
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, EnumHand.MAIN_HAND, cake, EnumFacing.UP, new Vec3d(0.5, 1, 0.5)));
        c.eq(1, c.world.getBlockState(cake).getValue(BlockCake.BITES).intValue(), "and cake");
        player.setGameType(GameType.SURVIVAL);

        // Beds by day: too early to sleep, but the respawn point is set.
        c.world.setWorldTime(1000L);
        c.world.calculateInitialSkylight();
        BlockPos foot = base.add(4, 1, 6);
        IBlockState bed = Blocks.BED.getDefaultState().withProperty(BlockBed.FACING, EnumFacing.SOUTH);
        c.world.setBlockState(foot, bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT), 3);
        c.world.setBlockState(foot.south(), bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD), 3);
        EntityPlayer.SleepResult result = player.trySleep(foot.south());
        c.eq(EntityPlayer.SleepResult.NOT_POSSIBLE_NOW, result, "too early to sleep");
        c.eq(foot.south(), player.getBedLocation(player.dimension), "but the bed is now the respawn point");

        // Game rules.
        for (String rule : new String[] {PlayerTweaks.FALL_DAMAGE, PlayerTweaks.FIRE_DAMAGE, PlayerTweaks.DROWNING_DAMAGE,
                PlayerTweaks.IMMEDIATE_RESPAWN, PlayerTweaks.INSOMNIA}) {
            c.ok(c.world.getGameRules().hasRule(rule), "game rule " + rule + " exists");
        }
        c.ok(!c.world.getGameRules().getBoolean(PlayerTweaks.IMMEDIATE_RESPAWN), "doImmediateRespawn is off by default");
        c.ok(player.attackEntityFrom(DamageSource.FALL, 2.0F), "fall damage by default");
        player.hurtResistantTime = 0;
        c.world.getGameRules().setOrCreateGameRule(PlayerTweaks.FALL_DAMAGE, "false");
        c.world.getGameRules().setOrCreateGameRule(PlayerTweaks.FIRE_DAMAGE, "false");
        c.world.getGameRules().setOrCreateGameRule(PlayerTweaks.DROWNING_DAMAGE, "false");
        c.ok(!player.attackEntityFrom(DamageSource.FALL, 2.0F), "no fall damage with fallDamage false");
        c.ok(!player.attackEntityFrom(DamageSource.LAVA, 2.0F), "no lava damage with fireDamage false");
        c.ok(!player.attackEntityFrom(DamageSource.DROWN, 2.0F), "no drowning with drowningDamage false");
        c.ok(player.attackEntityFrom(DamageSource.GENERIC, 1.0F), "other damage still hurts");
        for (String rule : new String[] {PlayerTweaks.FALL_DAMAGE, PlayerTweaks.FIRE_DAMAGE, PlayerTweaks.DROWNING_DAMAGE}) {
            c.world.getGameRules().setOrCreateGameRule(rule, "true");
        }
        c.world.removeEntity(player);
    }

    private static int age(EntityItem item) {
        return ReflectionHelper.<Integer, EntityItem>getPrivateValue(EntityItem.class, item, "age", "field_70292_b");
    }

    private static void endTick() {
        MinecraftForge.EVENT_BUS.post(new TickEvent.ServerTickEvent(TickEvent.Phase.END));
    }

    /** 19w44a: an item thrown out of the Creative inventory lasts 5 minutes, not 1. */
    private void creativeThrown(Check c) {
        BlockPos base = c.area();
        EntityPlayerMP player = player(c, c.world, "creativethrow", base.add(12, 1, 4));
        player.setGameType(GameType.CREATIVE);
        // The (slot, stack) constructor is client-only; read the packet from its bytes, as the server does.
        CPacketCreativeInventoryAction drop = new CPacketCreativeInventoryAction();
        PacketBuffer bytes = new PacketBuffer(Unpooled.buffer());
        bytes.writeShort(-1);
        bytes.writeItemStack(new ItemStack(Items.APPLE));
        try {
            drop.readPacketData(bytes);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        player.connection.processCreativeInventoryAction(drop);
        EntityItem thrown = null;
        for (EntityItem e : c.world.getEntitiesWithinAABB(EntityItem.class, player.getEntityBoundingBox().grow(3))) {
            if (e.getItem().getItem() == Items.APPLE) {
                thrown = e;
            }
        }
        c.ok(thrown != null, "the Creative inventory throws the item");
        if (thrown != null) {
            c.eq(4800, age(thrown), "1.12.2 ages it to a minute left");
            endTick();
            c.eq(0, age(thrown), "by the end of the tick it has its full 5 minutes");
            thrown.setDead();
        }
        // An item that was already 4800 when it joined (one loaded from a save) keeps its age.
        EntityItem old = new EntityItem(c.world, player.posX, player.posY, player.posZ, new ItemStack(Items.CARROT));
        ReflectionHelper.setPrivateValue(EntityItem.class, old, 4800, "age", "field_70292_b");
        c.world.spawnEntity(old);
        endTick();
        c.eq(4800, age(old), "an older item keeps its age");
        old.setDead();
        EntityItem plain = new EntityItem(c.world, player.posX, player.posY, player.posZ, new ItemStack(Items.WHEAT));
        c.world.spawnEntity(plain);
        endTick();
        c.eq(0, age(plain), "a plain new item is untouched");
        plain.setDead();
        c.world.removeEntity(player);
    }

    /** 1.15.2: bed reach and the monster check measure from the middle of the bed. */
    private void bedReach(Check c) {
        c.ok(BedReachTransformer.applied, "patch P10 applied to the player");
        BlockPos base = c.area();
        BlockPos foot = base.add(20, 1, 6);
        IBlockState bed = Blocks.BED.getDefaultState().withProperty(BlockBed.FACING, EnumFacing.SOUTH);
        c.world.setBlockState(foot, bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT), 3);
        c.world.setBlockState(foot.south(), bed.withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD), 3);
        for (EntityMob mob : c.world.getEntitiesWithinAABB(EntityMob.class, new AxisAlignedBB(foot).grow(12))) {
            mob.setDead();
        }
        EntityPlayerMP player = player(c, c.world, "bedreach", foot);
        long time = c.world.getWorldTime();
        c.world.setWorldTime(18000L);
        c.world.calculateInitialSkylight();
        try {
            // 2.8 west of the corner: in reach in 1.12.2, 3.3 from the middle in 1.15.2.
            player.setPosition(foot.getX() - 2.8, foot.getY(), foot.getZ() + 0.5);
            c.ok(!PlayerTweaks.bedInRange(player, foot, EnumFacing.SOUTH), "2.8 west of the corner is out of reach");
            c.eq(EntityPlayer.SleepResult.TOO_FAR_AWAY, player.trySleep(foot), "and the bed says too far away");
            // 3.3 east of the corner: out of 1.12.2's reach, 2.8 from the middle.
            player.setPosition(foot.getX() + 3.3, foot.getY(), foot.getZ() + 0.5);
            c.ok(PlayerTweaks.bedInRange(player, foot, EnumFacing.SOUTH), "3.3 east of the corner is in reach");
            c.eq(EntityPlayer.SleepResult.OK, player.trySleep(foot), "and the player sleeps");
            if (player.isPlayerSleeping()) {
                player.wakeUpPlayer(true, true, false);
            }
            // The monster box: 8.4 east of the corner is outside 1.12.2's box, inside 1.15.2's.
            AxisAlignedBB corner = new AxisAlignedBB(foot.getX() - 8.0, foot.getY() - 5.0, foot.getZ() - 8.0,
                    foot.getX() + 8.0, foot.getY() + 5.0, foot.getZ() + 8.0);
            EntityZombie zombie = new EntityZombie(c.world);
            zombie.setPosition(foot.getX() + 8.4, foot.getY(), foot.getZ() + 0.5);
            zombie.setNoAI(true);
            c.world.spawnEntity(zombie);
            c.ok(c.world.getEntitiesWithinAABB(EntityMob.class, corner).isEmpty(), "1.12.2's box misses a zombie 8.4 east of the corner");
            c.ok(!PlayerTweaks.monstersNearBed(c.world, EntityMob.class, corner, null).isEmpty(), "the centered box finds it");
            player.setPosition(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5);
            c.eq(EntityPlayer.SleepResult.NOT_SAFE, player.trySleep(foot), "so the bed is not safe");
            zombie.setDead();
        } finally {
            if (player.isPlayerSleeping()) {
                player.wakeUpPlayer(true, true, false);
            }
            c.world.setWorldTime(time);
            c.world.calculateInitialSkylight();
            c.world.removeEntity(player);
        }
    }

    private void dispensers(Check c) {
        BlockPos base = c.area();
        BlockPos disp = base.add(8, 1, 8);
        c.world.setBlockState(disp, Blocks.DISPENSER.getDefaultState().withProperty(BlockDispenser.FACING, EnumFacing.EAST), 2);
        BlockSourceImpl source = new BlockSourceImpl(c.world, disp);
        c.world.setBlockState(disp.east(), Blocks.WATER.getDefaultState(), 2);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        ItemStack out = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.GLASS_BOTTLE).dispense(source, bottle);
        c.ok(out.getItem() == Items.POTIONITEM && PotionUtils.getPotionFromItem(out) == PotionTypes.WATER, "a dispenser fills a bottle from water: " + out);
        c.world.setBlockToAir(disp.east());
        ItemStack stand = new ItemStack(Items.ARMOR_STAND, 2);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.ARMOR_STAND).dispense(source, stand);
        boolean placed = false;
        for (EntityArmorStand s : c.world.getEntitiesWithinAABB(EntityArmorStand.class, new net.minecraft.util.math.AxisAlignedBB(disp.east()).grow(0.5))) {
            placed |= !s.isDead;
            s.setDead();
        }
        c.ok(placed, "a dispenser places an armor stand");
        c.eq(1, stand.getCount(), "using one");
    }
}
