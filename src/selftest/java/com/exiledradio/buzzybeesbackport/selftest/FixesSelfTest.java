package com.exiledradio.buzzybeesbackport.selftest;

import com.exiledradio.backportcore.gameevent.GameEvent;
import com.exiledradio.backportcore.gameevent.GameEventContext;
import com.exiledradio.backportcore.gameevent.GameEventListener;
import com.exiledradio.backportcore.gameevent.GameEvents;
import com.exiledradio.backportcore.gameevent.PositionSource;
import com.exiledradio.buzzybeesbackport.bee.BeeContent;
import com.exiledradio.buzzybeesbackport.bee.TileEntityBeehive;
import com.exiledradio.buzzybeesbackport.tweaks.AdvancementTweaks;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockSourceImpl;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerHorseChest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** 1.15's smaller fixes from the xisumavoid audit (round 3). */
public final class FixesSelfTest implements SelfTest {

    @Override
    public String name() {
        return "fixes";
    }

    @Override
    public void run(Check c) throws Exception {
        recipes(c);
        horse(c);
        pearl(c);
        buckets(c);
        slimes(c);
        beeXp(c);
        hiveVibration(c);
    }

    /** The inventory criterion of a recipe advancement, tested against an inventory (no rewards are given). */
    private static boolean unlocks(MinecraftServer server, String path, InventoryPlayer inventory) {
        Advancement advancement = server.getAdvancementManager().getAdvancement(new ResourceLocation("minecraft", path));
        if (advancement == null) {
            return false;
        }
        for (Criterion criterion : advancement.getCriteria().values()) {
            if (criterion.getCriterionInstance() instanceof InventoryChangeTrigger.Instance
                    && ((InventoryChangeTrigger.Instance) criterion.getCriterionInstance()).test(inventory)) {
                return true;
            }
        }
        return false;
    }

    /** 19w46a: storage-block recipes unlock on holding one of the item. */
    private void recipes(Check c) {
        MinecraftServer server = c.world.getMinecraftServer();
        AdvancementTweaks.recipeUnlocks(server);
        c.ok(server.getAdvancementManager().getAdvancement(AdvancementTweaks.IRON_BLOCK_RECIPE) != null, "the iron block's recipe advancement is loaded");
        EntityPlayerMP player = Players.real(c.world, "recipes");
        c.ok(!unlocks(server, "recipes/building_blocks/iron_block", player.inventory), "an empty inventory doesn't unlock the iron block");
        player.inventory.addItemStackToInventory(new ItemStack(Items.IRON_INGOT));
        c.ok(unlocks(server, "recipes/building_blocks/iron_block", player.inventory), "one iron ingot unlocks the iron block");
        player.inventory.addItemStackToInventory(new ItemStack(Items.WHEAT));
        c.ok(unlocks(server, "recipes/building_blocks/hay_block", player.inventory), "one wheat unlocks the hay bale");
        player.inventory.addItemStackToInventory(new ItemStack(Items.DIAMOND));
        c.ok(unlocks(server, "recipes/building_blocks/diamond_block", player.inventory), "one diamond unlocks the diamond block");
        c.ok(!unlocks(server, "recipes/building_blocks/gold_block", player.inventory), "gold still needs gold");
    }

    /** 19w37a: Curse of Vanishing items in a horse's inventory vanish when it dies. */
    private void horse(Check c) {
        BlockPos at = c.area().add(6, 1, 6);
        EntityHorse horse = new EntityHorse(c.world);
        horse.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        horse.setNoAI(true);
        c.world.spawnEntity(horse);
        ContainerHorseChest chest = ReflectionHelper.getPrivateValue(AbstractHorse.class, horse, "horseChest", "field_110296_bG");
        ItemStack cursed = new ItemStack(Items.SADDLE);
        cursed.addEnchantment(Enchantments.VANISHING_CURSE, 1);
        chest.setInventorySlotContents(0, cursed);
        chest.setInventorySlotContents(1, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        horse.onDeath(DamageSource.GENERIC);
        boolean saddle = false;
        boolean armor = false;
        for (EntityItem item : c.world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(at).grow(3))) {
            saddle |= item.getItem().getItem() == Items.SADDLE;
            armor |= item.getItem().getItem() == Items.DIAMOND_HORSE_ARMOR;
            item.setDead();
        }
        c.ok(!saddle, "a saddle with Curse of Vanishing vanishes with its horse");
        c.ok(armor, "plain horse armor still drops");
        horse.setDead();
    }

    /** 19w38a: a pearl whose thrower logs out waits for them. */
    private void pearl(Check c) {
        BlockPos at = c.area().add(12, 20, 12);
        EntityPlayerMP first = Players.real(c.world, "pearl");
        first.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        c.world.spawnEntity(first);
        EntityEnderPearl pearl = new EntityEnderPearl(c.world, first);
        pearl.setPosition(at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5);
        pearl.setNoGravity(true);
        c.world.spawnEntity(pearl);
        c.ok(pearl.getThrower() == first, "the pearl knows its thrower");
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(first));
        c.world.removeEntity(first);
        c.ok(pearl.getThrower() == null, "while the thrower is away the pearl has no thrower");
        pearl.onUpdate();
        c.ok(!pearl.isDead, "the pearl doesn't die with the old player object");
        EntityPlayerMP back = Players.real(c.world, "pearl");
        back.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        c.world.spawnEntity(back);
        c.ok(pearl.getThrower() == back, "once they're back the pearl is theirs again");
        pearl.setDead();
        c.world.removeEntity(back);
    }

    /** 19w35a: buckets don't wash an end portal block away. */
    private void buckets(Check c) {
        BlockPos disp = c.area().add(18, 1, 4);
        BlockPos portal = disp.east();
        c.world.setBlockState(disp, Blocks.DISPENSER.getDefaultState().withProperty(BlockDispenser.FACING, EnumFacing.EAST), 2);
        c.world.setBlockState(portal, Blocks.END_PORTAL.getDefaultState(), 2);
        BlockSourceImpl source = new BlockSourceImpl(c.world, disp);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.WATER_BUCKET).dispense(source, new ItemStack(Items.WATER_BUCKET));
        c.eq(Blocks.END_PORTAL, c.world.getBlockState(portal).getBlock(), "a dispensed water bucket leaves the end portal");
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.LAVA_BUCKET).dispense(source, new ItemStack(Items.LAVA_BUCKET));
        c.eq(Blocks.END_PORTAL, c.world.getBlockState(portal).getBlock(), "and so does lava");
        boolean thrown = false;
        for (EntityItem item : c.world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(portal).grow(2))) {
            thrown |= item.getItem().getItem() == Items.WATER_BUCKET;
            item.setDead();
        }
        c.ok(thrown, "the dispenser throws the bucket out instead");
        c.world.setBlockToAir(portal);
        ItemStack left = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.WATER_BUCKET).dispense(source, new ItemStack(Items.WATER_BUCKET));
        c.eq(net.minecraft.block.material.Material.WATER, c.world.getBlockState(portal).getMaterial(), "into air it still pours water");
        c.eq(Items.BUCKET, left.getItem(), "and hands back an empty bucket");
        c.world.setBlockToAir(portal);

        // A player's bucket aimed at the top of the block under a portal.
        c.world.setBlockState(portal, Blocks.END_PORTAL.getDefaultState(), 2);
        c.world.setBlockState(portal.down(), Blocks.STONE.getDefaultState(), 2);
        EntityPlayerMP player = Players.real(c.world, "bucket");
        RayTraceResult hit = new RayTraceResult(new Vec3d(portal.getX() + 0.5, portal.getY(), portal.getZ() + 0.5), EnumFacing.UP, portal.down());
        FillBucketEvent event = new FillBucketEvent(player, new ItemStack(Items.WATER_BUCKET), c.world, hit);
        MinecraftForge.EVENT_BUS.post(event);
        c.ok(event.isCanceled(), "a player's water bucket can't replace an end portal");
        FillBucketEvent elsewhere = new FillBucketEvent(player, new ItemStack(Items.WATER_BUCKET), c.world,
                new RayTraceResult(new Vec3d(disp.getX() + 0.5, disp.getY() + 1, disp.getZ() + 0.5), EnumFacing.UP, disp));
        MinecraftForge.EVENT_BUS.post(elsewhere);
        c.ok(!elsewhere.isCanceled(), "anywhere else it pours as usual");
        c.world.setBlockToAir(portal);
        c.world.setBlockToAir(disp);
    }

    /** 19w40a: slimes may spawn on jack o'lanterns and lit lamps (already so in 1.12.2). */
    private void slimes(Check c) {
        EntitySlime slime = new EntitySlime(c.world);
        BlockPos floor = c.area().add(24, 0, 10);
        for (Block block : new Block[] {Blocks.LIT_PUMPKIN, Blocks.LIT_REDSTONE_LAMP}) {
            c.world.setBlockState(floor, block.getDefaultState(), 2);
            c.world.setBlockToAir(floor.up());
            c.world.setBlockToAir(floor.up(2));
            c.ok(WorldEntitySpawner.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, c.world, floor.up())
                    && c.world.getBlockState(floor).canEntitySpawn(slime), "a slime can spawn on " + block.getRegistryName());
        }
        c.world.setBlockState(floor, Blocks.STONE.getDefaultState(), 2);
    }

    /** Bees drop 1-3 XP, as 1.15's. */
    private void beeXp(Check c) throws Exception {
        Method xp = ReflectionHelper.findMethod(EntityLiving.class, "getExperiencePoints", "func_70693_a", EntityPlayer.class);
        EntityLiving bee = (EntityLiving) EntityList.createEntityByIDFromName(new ResourceLocation("buzzybeesbackport", "bee"), c.world);
        int low = 99;
        int high = 0;
        for (int i = 0; i < 60; i++) {
            int v = (Integer) xp.invoke(bee, (EntityPlayer) null);
            low = Math.min(low, v);
            high = Math.max(high, v);
        }
        c.ok(low == 1 && high == 3, "a bee drops 1 to 3 XP: " + low + "-" + high);
    }

    /** Our own switch for game events, on only while this test listens. */
    private static volatile boolean listening;
    private static boolean required;

    /** 1.19: bottling a full hive is heard as fluid_pickup, once, from the player. */
    private void hiveVibration(Check c) {
        if (!required) {
            GameEvents.require("1.19", () -> listening);
            required = true;
        }
        BlockPos pos = c.area().add(28, 1, 20);
        c.world.setBlockState(pos, BeeContent.beehive.getDefaultState(), 3);
        TileEntityBeehive hive = (TileEntityBeehive) c.world.getTileEntity(pos);
        final List<String> heard = new ArrayList<String>();
        final BlockPos ear = pos.up(2);
        GameEventListener listener = new GameEventListener() {
            @Override
            public PositionSource position() {
                return new PositionSource.Block(ear);
            }

            @Override
            public int radius() {
                return 8;
            }

            @Override
            public boolean handle(WorldServer world, GameEvent event, Vec3d origin, GameEventContext context) {
                heard.add(event.name() + "@" + new BlockPos(origin) + (context.source != null ? " by " + context.source.getName() : ""));
                return true;
            }

            @Override
            public boolean immediate() {
                return true;
            }
        };
        EntityPlayerMP player = Players.real(c.world, "hivebottle");
        player.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5);
        listening = true;
        GameEvents.add(c.world, listener);
        try {
            hive.setHoneyLevel(5);
            calm(c, pos);
            player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, EnumHand.MAIN_HAND, pos, EnumFacing.SOUTH, new Vec3d(0.5, 0.5, 0.5)));
            BeeContent.beehive.onBlockActivated(c.world, pos, c.world.getBlockState(pos), player, EnumHand.MAIN_HAND, EnumFacing.SOUTH, 0.5F, 0.5F, 0.5F);
            MinecraftForge.EVENT_BUS.post(new TickEvent.ServerTickEvent(TickEvent.Phase.END));
            int pickups = 0;
            int changes = 0;
            for (String h : heard) {
                if (h.contains("@" + pos)) {
                    pickups += h.contains("fluid_pickup") && h.contains(player.getName()) ? 1 : 0;
                    changes += h.contains("block_change") ? 1 : 0;
                }
            }
            c.eq(0, hive.getHoneyLevel(), "the bottle took the honey");
            c.eq(1, pickups, "bottling a hive is heard as one fluid_pickup from the player: " + heard);
            c.eq(0, changes, "and not also as a block change");
            heard.clear();
            listening = false;
            hive.setHoneyLevel(5);
            player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            BeeContent.beehive.onBlockActivated(c.world, pos, c.world.getBlockState(pos), player, EnumHand.MAIN_HAND, EnumFacing.SOUTH, 0.5F, 0.5F, 0.5F);
            c.ok(heard.isEmpty(), "with no backport hearing, nothing is emitted: " + heard);
        } finally {
            listening = false;
            GameEvents.remove(c.world, listener);
            c.world.setBlockToAir(pos.down());
            c.world.setBlockToAir(pos);
        }
    }

    /** Fire right under the hive calms it (BeeSmoke), so no bees come out. */
    private static void calm(Check c, BlockPos pos) {
        c.world.setBlockState(pos.down(), Blocks.FIRE.getDefaultState(), 2);
    }
}
