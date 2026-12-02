package com.divinerpgextended.registry;

import net.divinerpg.utils.items.TwilightItemsOther;
import net.divinerpg.utils.items.VanillaItemsOther;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.oredict.OreDictionary;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.DreTab;
import com.divinerpgextended.arcana.ItemFurnaceModule;
import com.divinerpgextended.arcana.ItemMemoryCrystal;
import com.divinerpgextended.arcana.ItemPetCarrier;
import com.divinerpgextended.bestiary.ItemBestiary;
import com.divinerpgextended.dummy.EntityTrainingDummy;
import com.divinerpgextended.dummy.ItemTrainingDummy;
import com.divinerpgextended.easter.EntitySeat;
import com.divinerpgextended.entity.EntityAncientDramcryx;
import com.divinerpgextended.entity.EntityAncientGolem;
import com.divinerpgextended.entity.EntityAttractorPull;
import com.divinerpgextended.entity.EntityBoulder;
import com.divinerpgextended.entity.EntityCarcinus;
import com.divinerpgextended.entity.EntityCarolNote;
import com.divinerpgextended.entity.EntityCharon;
import com.divinerpgextended.entity.EntityFrostCharge;
import com.divinerpgextended.entity.EntityFrostColossus;
import com.divinerpgextended.entity.EntityGondola;
import com.divinerpgextended.entity.EntityGreatCadillion;
import com.divinerpgextended.entity.EntityIcicle;
import com.divinerpgextended.entity.EntityLairCrab;
import com.divinerpgextended.entity.EntityLichKing;
import com.divinerpgextended.entity.EntityLiopleurodonBoss;
import com.divinerpgextended.entity.EntityLostSoul;
import com.divinerpgextended.entity.EntityMusicNote;
import com.divinerpgextended.entity.EntityRockfall;
import com.divinerpgextended.entity.EntityShadowBolt;
import com.divinerpgextended.entity.EntitySkyCart;
import com.divinerpgextended.entity.EntitySnowGlacon;
import com.divinerpgextended.entity.EntityTomahawk;
import com.divinerpgextended.entity.EntityWanderer;
import com.divinerpgextended.entity.EntityWarriorKing;
import com.divinerpgextended.entity.EntityWatcherEye;
import com.divinerpgextended.entity.EntityWaterJet;
import com.divinerpgextended.entity.EntityWindLord;
import com.divinerpgextended.entity.mini.EntityBlizzardSnowman;
import com.divinerpgextended.entity.mini.EntityBlizzardSpruce;
import com.divinerpgextended.entity.mini.EntityMourner;
import com.divinerpgextended.entity.mini.EntityNoonCori;
import com.divinerpgextended.entity.mini.EntityOldVerek;
import com.divinerpgextended.entity.mini.EntitySkyGrabber;
import com.divinerpgextended.entity.mini.EntitySleepwalker;
import com.divinerpgextended.entity.mini.EntitySnowClump;
import com.divinerpgextended.entity.mini.EntityStonebreaker;
import com.divinerpgextended.fishing.EntityDreHook;
import com.divinerpgextended.fishing.Fish;
import com.divinerpgextended.fishing.ItemAnglerArmor;
import com.divinerpgextended.fishing.ItemCrate;
import com.divinerpgextended.fishing.ItemDreFish;
import com.divinerpgextended.fishing.ItemDreRod;
import com.divinerpgextended.fishing.ItemFishGuide;
import com.divinerpgextended.fishing.ItemNightmareDrill;
import com.divinerpgextended.fishing.ItemWanderingSoul;
import com.divinerpgextended.fishing.ItemWormShovel;
import com.divinerpgextended.fishing.Rod;
import com.divinerpgextended.halite.Halite;
import com.divinerpgextended.halite.HaliteTools;
import com.divinerpgextended.halite.ItemMeta;
import com.divinerpgextended.item.ItemApalachiaRails;
import com.divinerpgextended.item.ItemArcanePick;
import com.divinerpgextended.item.ItemBossEgg;
import com.divinerpgextended.item.ItemCadillionCall;
import com.divinerpgextended.item.ItemCloudStaff;
import com.divinerpgextended.item.ItemGondola;
import com.divinerpgextended.item.ItemGuardianHeart;
import com.divinerpgextended.item.ItemIcePick;
import com.divinerpgextended.item.ItemLairMap;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.item.ItemSkyCart;
import com.divinerpgextended.item.ItemSoulHarvest;
import com.divinerpgextended.item.ItemStormBow;
import com.divinerpgextended.item.ItemTimeGear;
import com.divinerpgextended.item.ItemTomahawk;
import com.divinerpgextended.item.ItemTrophy;
import com.divinerpgextended.item.ItemTsunamiBow;
import com.divinerpgextended.item.ItemTwilightMaterial;
import com.divinerpgextended.item.ItemWandererClock;
import com.divinerpgextended.item.ItemWandererEgg;
import com.divinerpgextended.item.ItemWorldKey;
import com.divinerpgextended.item.ItemWorldStick;
import com.divinerpgextended.magic.EntityArcaneWraith;
import com.divinerpgextended.magic.EntityFrostShard;
import com.divinerpgextended.magic.EntitySummonAyeraco;
import com.divinerpgextended.magic.EntitySummonCrab;
import com.divinerpgextended.magic.EntitySummonEye;
import com.divinerpgextended.magic.EntitySummonFrost;
import com.divinerpgextended.magic.EntitySummonScorcher;
import com.divinerpgextended.magic.EntitySummonShark;
import com.divinerpgextended.magic.EntitySummonSlime;
import com.divinerpgextended.magic.ItemArcanePotion;
import com.divinerpgextended.magic.ItemMageStaff;
import com.divinerpgextended.trinket.ItemTrinket;
import com.divinerpgextended.vethea.DreamItem;
import com.divinerpgextended.wanderer.ItemWandererArmor;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

public final class ModItems {

    /** Wanderer armor pieces: [0] helmet, [1] chestplate, [2] leggings, [3] boots (like armorType in Minecraft). */
    public static final Item[] wanderer = new Item[4];
    private static final String[] NAMES = { "wandererHelmet", "wandererChestplate", "wandererLeggings",
        "wandererBoots" };

    public static Item wandererClock;
    /** Lethe Bucket - registered together with Lethe ({@link ModBlocks#register}): the bucket needs the block at creation. */
    public static Item letheBucket;
    public static Item dreamMelonSeeds, dreamWaterBucket;
    public static Item bossEgg;
    public static Item timeGear;
    public static Item cadillionCall;
    public static Item deepShell;
    public static Item lairMap;
    public static Item twilightMaterial, sanctumSeal;
    public static Item icePick;
    public static Item rimePick;
    public static Item rimeIngot;
    public static Item watcherEye;
    public static Item scorcherBrand, ayeracoPrism, ayeracoScale;
    public static Item frozenHeart;
    public static Item throneShard;
    public static Item fish;
    public static Item crate;
    /** Fishing rods by index in {@link Rod}; [VANILLA] is empty - that is the vanilla rod. */
    public static final Item[] rods = new Item[Rod.values().length];
    public static Item worm;
    public static Item wormShovel;
    /** Angler set: [0] hat, [1] vest, [2] pants. */
    public static final Item[] angler = new Item[3];
    public static Item fishGuide;
    public static Item baitBag;
    public static Item nightmareDrill;
    public static Item memoryCrystal;
    public static Item furnaceModule;
    public static Item trinket;
    public static Item petCarrier;
    public static Item bestiary;
    public static Item jungleGem, jungleTotem;
    public static Item haliteMaterial, mortumTrophy, spiritSpark, worldSpirit, halitePickaxe, haliteAxe, haliteShovel, haliteMultitool;
    public static Item worldStick;
    public static Item guardianHeart;
    public static Item skyCart, apalachiaRails, arcanaRails, gondola;
    /** Addon Vethea items: wing templates, lunar shard ({@link com.divinerpgextended.vethea.DreamItem}). */
    public static Item dreamItem;
    /** Arcanite Pickaxe: breaks Arcana dungeon blocks and spawners; charged - 3x3. */
    public static Item arcanePick, arcanePickCharged;
    /** Spawn egg of the Wanderer. */
    public static Item wandererEgg;
    /** Mage staffs of the twilight worlds. */
    public static Item mageStaff;
    /** Arcane potions (from the Arcane Brewing Stand). */
    public static Item arcanePotion;
    /** Training Dummy. */
    public static Item trainingDummy, petWhistle;
    /** World reliquaries: world keys (meta - world) and items from reliquaries. */
    public static Item worldKey, stormBow, tomahawk, cloudStaff, soulHarvest;
    /** World fishing: Sun Lure (bait made of Eden sparks) and Wandering Soul (Mortum catch, charges Soul Harvest). */
    public static Item sunLure, wanderingSoul, cyclopsBait;
    /** Liopleurodon: the Tsunami bow (from the boss) and Bloody Bait (summon). */
    public static Item tsunami, bloodBait;

    private ModItems() {}

    /** Items, their recipes, the add-on's entities; the Boss Egg stays registered last, as it always was (the item order gives item ids in new worlds). */
    public static void register() {
        registerItems();
        addRecipes();
        registerEntities();
        bossEgg = new ItemBossEgg();
        GameRegistry.registerItem(bossEgg, "bossEgg");
    }

    /** The add-on's items in their registration order (the order gives item ids in new worlds - add new ones at the end). */
    private static void registerItems() {
        for (int i = 0; i < 4; i++) {
            wanderer[i] = new ItemWandererArmor(i, NAMES[i]);
            GameRegistry.registerItem(wanderer[i], NAMES[i]);
        }
        wandererClock = new ItemWandererClock();
        GameRegistry.registerItem(wandererClock, "wandererClock");
        timeGear = new ItemTimeGear();
        GameRegistry.registerItem(timeGear, "timeGear");
        cadillionCall = new ItemCadillionCall();
        GameRegistry.registerItem(cadillionCall, "cadillionCall");
        // Shell of the Deep: a Carcinus drop, the key to the Snow Glacon altar
        deepShell = new ItemTrophy("dre.deepShell", "divinerpgextended:deep_shell", "dre.tooltip.deep_shell", true, EnumChatFormatting.GRAY);
        GameRegistry.registerItem(deepShell, "deepShell");
        lairMap = new ItemLairMap();
        GameRegistry.registerItem(lairMap, "lairMap");
        twilightMaterial = new ItemTwilightMaterial(false);
        GameRegistry.registerItem(twilightMaterial, "twilightMaterial");
        sanctumSeal = new ItemTwilightMaterial(true);
        GameRegistry.registerItem(sanctumSeal, "sanctumSeal");
        icePick = new ItemIcePick(false);
        GameRegistry.registerItem(icePick, "icePick");
        rimePick = new ItemIcePick(true);
        GameRegistry.registerItem(rimePick, "rimePick");
        rimeIngot = new ItemTrophy("dre.rimeIngot", "divinerpgextended:rimeIngot", "dre.tooltip.rime_ingot", false);
        GameRegistry.registerItem(rimeIngot, "rimeIngot");
        watcherEye = new ItemTrophy("dre.watcherEye", "divinerpgextended:watcherEye", "dre.tooltip.watcher_eye", true);
        GameRegistry.registerItem(watcherEye, "watcherEye");
        scorcherBrand = new Item().setUnlocalizedName("dre.scorcherBrand").setTextureName("divinerpgextended:scorcherBrand").setMaxStackSize(1)
            .setCreativeTab(DreTab.TAB).setFull3D();
        GameRegistry.registerItem(scorcherBrand, "scorcherBrand");
        ayeracoPrism = new Item().setUnlocalizedName("dre.ayeracoPrism").setTextureName("divinerpgextended:ayeracoPrism").setMaxStackSize(1)
            .setCreativeTab(DreTab.TAB).setFull3D();
        GameRegistry.registerItem(ayeracoPrism, "ayeracoPrism");
        ayeracoScale = new ItemTrophy("dre.ayeracoScale", "divinerpgextended:ayeracoScale", "dre.tooltip.ayeraco_scale", false);
        GameRegistry.registerItem(ayeracoScale, "ayeracoScale");
        frozenHeart = new ItemTrophy("dre.frozenHeart", "divinerpgextended:frozenHeart", "dre.tooltip.frozen_heart", true);
        GameRegistry.registerItem(frozenHeart, "frozenHeart");
        throneShard = new ItemTrophy("dre.throneShard", "divinerpgextended:throneShard", "dre.tooltip.throne_shard", false);
        GameRegistry.registerItem(throneShard, "throneShard");

        fish = new ItemDreFish();
        GameRegistry.registerItem(fish, "fish");
        crate = new ItemCrate();
        GameRegistry.registerItem(crate, "crate");
        for (Rod r : Rod.values()) {
            if (r == Rod.VANILLA) continue;
            rods[r.ordinal()] = new ItemDreRod(r);
            GameRegistry.registerItem(rods[r.ordinal()], "rod_" + r.key);
        }
        worm = new ItemTrophy("dre.worm", "divinerpgextended:worm", "dre.tooltip.worm", false);
        GameRegistry.registerItem(worm, "worm");
        wormShovel = new ItemWormShovel();
        GameRegistry.registerItem(wormShovel, "wormShovel");
        for (int i = 0; i < 3; i++) {
            angler[i] = new ItemAnglerArmor(i);
            GameRegistry.registerItem(angler[i], ItemAnglerArmor.name(i));
        }
        fishGuide = new ItemFishGuide();
        GameRegistry.registerItem(fishGuide, "fishGuide");
        baitBag = new ItemTrophy("dre.baitBag", "divinerpgextended:baitBag", "dre.tooltip.bait_bag", true).setMaxStackSize(1);
        GameRegistry.registerItem(baitBag, "baitBag");
        nightmareDrill = new ItemNightmareDrill();
        GameRegistry.registerItem(nightmareDrill, "nightmareDrill");
        memoryCrystal = new ItemMemoryCrystal();
        GameRegistry.registerItem(memoryCrystal, "memoryCrystal");
        furnaceModule = new ItemFurnaceModule();
        GameRegistry.registerItem(furnaceModule, "furnaceModule");
        trinket = new ItemTrinket();
        GameRegistry.registerItem(trinket, "trinket");
        bestiary = new ItemBestiary();
        GameRegistry.registerItem(bestiary, "bestiary");
        jungleGem = new ItemTrophy("dre.jungleGem", "divinerpgextended:jungleGem", "dre.tooltip.jungle_gem", false);
        GameRegistry.registerItem(jungleGem, "jungleGem");
        jungleTotem = new ItemTrophy("dre.jungleTotem", "divinerpgextended:jungleTotem", "dre.tooltip.jungle_totem", true);
        GameRegistry.registerItem(jungleTotem, "jungleTotem");
        haliteMaterial = new ItemMeta("haliteMaterial", keys(Halite.Part.values()), 64, false);
        GameRegistry.registerItem(haliteMaterial, "haliteMaterial");
        mortumTrophy = new ItemMeta("mortumTrophy", keys(Halite.Trophy.values()), 16, true);
        GameRegistry.registerItem(mortumTrophy, "mortumTrophy");
        spiritSpark = new ItemMeta("spiritSpark", keys(Halite.Spark.values()), 16, true);
        GameRegistry.registerItem(spiritSpark, "spiritSpark");
        worldSpirit = new ItemMeta("worldSpirit", keys(Halite.Spirit.values()), 16, true);
        GameRegistry.registerItem(worldSpirit, "worldSpirit");
        halitePickaxe = new HaliteTools.Pickaxe();
        GameRegistry.registerItem(halitePickaxe, "halitePickaxe");
        haliteAxe = new HaliteTools.Axe();
        GameRegistry.registerItem(haliteAxe, "haliteAxe");
        haliteShovel = new HaliteTools.Shovel();
        GameRegistry.registerItem(haliteShovel, "haliteShovel");
        haliteMultitool = new HaliteTools.Multitool();
        GameRegistry.registerItem(haliteMultitool, "haliteMultitool");
        petCarrier = new ItemPetCarrier();
        GameRegistry.registerItem(petCarrier, "petCarrier");
        worldStick = new ItemWorldStick();
        GameRegistry.registerItem(worldStick, "worldStick");
        OreDictionary.registerOre("stickWood", new ItemStack(worldStick, 1, OreDictionary.WILDCARD_VALUE));
        guardianHeart = new ItemGuardianHeart();
        GameRegistry.registerItem(guardianHeart, "guardianHeart");
        skyCart = new ItemSkyCart();
        GameRegistry.registerItem(skyCart, "skyCart");
        apalachiaRails = new ItemApalachiaRails(false);
        GameRegistry.registerItem(apalachiaRails, "apalachiaRails");
        gondola = new ItemGondola();
        GameRegistry.registerItem(gondola, "gondola");
        arcanaRails = new ItemApalachiaRails(true);
        GameRegistry.registerItem(arcanaRails, "arcanaRails");
        dreamItem = new ItemMeta("dreamItem", DreamItem.keys(), 64, false);
        GameRegistry.registerItem(dreamItem, "dreamItem");
        arcanePick = new ItemArcanePick(false);
        GameRegistry.registerItem(arcanePick, "arcanePick");
        arcanePickCharged = new ItemArcanePick(true);
        GameRegistry.registerItem(arcanePickCharged, "arcanePickCharged");
        wandererEgg = new ItemWandererEgg();
        GameRegistry.registerItem(wandererEgg, "wandererEgg");
        mageStaff = new ItemMageStaff();
        GameRegistry.registerItem(mageStaff, "mageStaff");
        arcanePotion = new ItemArcanePotion();
        GameRegistry.registerItem(arcanePotion, "arcanePotion");
        trainingDummy = new ItemTrainingDummy();
        GameRegistry.registerItem(trainingDummy, "trainingDummy");
        petWhistle = new ItemPetWhistle();
        GameRegistry.registerItem(petWhistle, "petWhistle");
        worldKey = new ItemWorldKey();
        GameRegistry.registerItem(worldKey, "worldKey");
        stormBow = new ItemStormBow();
        GameRegistry.registerItem(stormBow, "stormBow");
        tomahawk = new ItemTomahawk();
        GameRegistry.registerItem(tomahawk, "tomahawk");
        cloudStaff = new ItemCloudStaff();
        GameRegistry.registerItem(cloudStaff, "cloudStaff");
        soulHarvest = new ItemSoulHarvest();
        GameRegistry.registerItem(soulHarvest, "soulHarvest");
        sunLure = new Item().setUnlocalizedName("dre.sunLure").setTextureName("divinerpgextended:sun_lure").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(sunLure, "sunLure");
        cyclopsBait = new Item().setUnlocalizedName("dre.cyclopsBait").setTextureName("divinerpgextended:cyclops_bait").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(cyclopsBait, "cyclopsBait");
        wanderingSoul = new ItemWanderingSoul();
        GameRegistry.registerItem(wanderingSoul, "wanderingSoul");
        tsunami = new ItemTsunamiBow();
        GameRegistry.registerItem(tsunami, "tsunami");
        bloodBait = new ItemTrophy("dre.bloodBait", "divinerpgextended:blood_bait", "dre.tooltip.blood_bait", false);
        GameRegistry.registerItem(bloodBait, "bloodBait");
    }

    /** Crafting recipes of the items above, in the order they were always added. */
    private static void addRecipes() {
        ItemWorldKey.recipes(worldKey);
        if (TwilightItemsOther.edenSparkles != null) // 2 Eden sparks and a gold nugget - 2 lures
            GameRegistry.addShapelessRecipe(new ItemStack(sunLure, 2), TwilightItemsOther.edenSparkles,
                TwilightItemsOther.edenSparkles, Items.gold_nugget);
        if (VanillaItemsOther.cyclopsEyeShards != null) // cyclops eye shard - 2 eye baits
            GameRegistry.addShapelessRecipe(new ItemStack(cyclopsBait, 2), VanillaItemsOther.cyclopsEyeShards);
        if (TwilightItemsOther.apalachiaChunk != null) // shark pup, raw beef and an Apalachia piece
            GameRegistry.addShapelessRecipe(new ItemStack(bloodBait), new ItemStack(fish, 1,
                Fish.SHARK_PUP.ordinal()), Items.beef, TwilightItemsOther.apalachiaChunk);
        // iron whistle on a string, gold mouthpiece
        GameRegistry.addShapelessRecipe(new ItemStack(petWhistle), Items.iron_ingot, Items.gold_nugget,
            Items.string);
        // pumpkin on a hay bale on a stick
        GameRegistry.addRecipe(new ItemStack(trainingDummy), "P", "H", "S", 'P', Blocks.pumpkin, 'H', Blocks.hay_block, 'S',
            Items.stick);
    }

    /** The add-on's entities (mod entity ids 0-48) and their names for the minimap. */
    private static void registerEntities() {
        EntityRegistry.registerModEntity(EntityGreatCadillion.class, "GreatCadillion", 0, DivineRPGExtended.instance,
            80, 3, true);
        EntityRegistry.registerModEntity(EntityCarcinus.class, "Carcinus", 1, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySnowGlacon.class, "SnowGlacon", 2, DivineRPGExtended.instance, 80, 3,
            true);
        EntityRegistry.registerModEntity(EntityFrostCharge.class, "FrostCharge", 3, DivineRPGExtended.instance, 64, 10,
            true);
        EntityRegistry.registerModEntity(EntityLairCrab.class, "LairCrab", 4, DivineRPGExtended.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntityLairCrab.King.class, "LairKingCrab", 5, DivineRPGExtended.instance, 64,
            3, true);
        EntityRegistry.registerModEntity(EntityFrostColossus.class, "FrostColossus", 6, DivineRPGExtended.instance,
            128, 3, true);
        EntityRegistry.registerModEntity(EntityLichKing.class, "LichKing", 7, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityIcicle.class, "Icicle", 8, DivineRPGExtended.instance, 64, 10, true);
        EntityRegistry.registerModEntity(EntityDreHook.class, "DreHook", 9, DivineRPGExtended.instance, 64, 5, true);
        EntityRegistry.registerModEntity(EntityWanderer.class, "Wanderer", 10, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityCharon.class, "Charon", 16, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityGondola.class, "Gondola", 17, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityShadowBolt.class, "ShadowBolt", 18, DivineRPGExtended.instance, 64, 5, true);
        EntityRegistry.registerModEntity(EntityAncientGolem.class, "AncientGolem", 11, DivineRPGExtended.instance, 96, 3, true);
        EntityRegistry.registerModEntity(EntityAncientDramcryx.class, "AncientDramcryx", 19, DivineRPGExtended.instance, 96, 3, true);
        EntityRegistry.registerModEntity(EntityWarriorKing.class, "WarriorKing", 12, DivineRPGExtended.instance, 96, 3, true);
        EntityRegistry.registerModEntity(EntityWindLord.class, "WindLord", 13, DivineRPGExtended.instance, 112, 3, true);
        EntityRegistry.registerModEntity(EntityBoulder.class, "Boulder", 14, DivineRPGExtended.instance, 64, 5, true);
        EntityRegistry.registerModEntity(EntitySkyCart.class, "SkyCart", 15, DivineRPGExtended.instance, 80, 1, true);
        EntityRegistry.registerModEntity(EntityTrainingDummy.class, "TrainingDummy", 20, DivineRPGExtended.instance, 64, 20, false);
        EntityRegistry.registerModEntity(EntityArcaneWraith.class, "ArcaneWraith", 21, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySeat.class, "SofaSeat", 22, DivineRPGExtended.instance, 64, 20, false);
        EntityRegistry.registerModEntity(EntityWatcherEye.class, "WatcherEye", 23, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntityLostSoul.class, "LostSoul", 24, DivineRPGExtended.instance, 64, 20, false);
        EntityRegistry.registerModEntity(EntityRockfall.class, "Rockfall", 25, DivineRPGExtended.instance, 64, 5, true);
        EntityRegistry.registerModEntity(EntityNoonCori.class, "NoonCori", 26, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityOldVerek.class, "OldVerek", 27, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityStonebreaker.class, "Stonebreaker", 28, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySkyGrabber.class, "SkyGrabber", 29, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityMourner.class, "Mourner", 30, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySleepwalker.class, "Sleepwalker", 31, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityBlizzardSpruce.class, "BlizzardSpruce", 32, DivineRPGExtended.instance, 80, 3, true);
        EntityRegistry.registerModEntity(EntityBlizzardSnowman.class, "BlizzardSnowman", 33, DivineRPGExtended.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySnowClump.class, "SnowClump", 34, DivineRPGExtended.instance, 64, 10, true);
        EntityRegistry.registerModEntity(EntityTomahawk.class, "Tomahawk", 35, DivineRPGExtended.instance, 64, 1, true);
        EntityRegistry.registerModEntity(EntityLiopleurodonBoss.class, "LioBoss", 36, DivineRPGExtended.instance, 96, 2, true);
        EntityRegistry.registerModEntity(EntityWaterJet.class, "WaterJet", 37, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonCrab.class, "SummonCrab", 38, DivineRPGExtended.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonShark.class, "SummonShark", 39, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonSlime.class, "SummonSlime", 40, DivineRPGExtended.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonEye.class, "SummonEye", 41, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonScorcher.class, "SummonScorcher", 42, DivineRPGExtended.instance, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonAyeraco.class, "SummonAyeraco", 43, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonFrost.class, "SummonFrost", 44, DivineRPGExtended.instance, 64, 2, true);
        EntityRegistry.registerModEntity(EntityFrostShard.class, "FrostShard", 45, DivineRPGExtended.instance, 64, 10, true);
        // projectiles of Divine weapons whose use the add-on performs: tracked as Divine tracks its projectiles, drawn by Divine's renderers
        EntityRegistry.registerModEntity(EntityMusicNote.class, "MusicNote", 46, DivineRPGExtended.instance, 250, 5, true);
        EntityRegistry.registerModEntity(EntityCarolNote.class, "CarolNote", 47, DivineRPGExtended.instance, 250, 5, true);
        EntityRegistry.registerModEntity(EntityAttractorPull.class, "AttractorPull", 48, DivineRPGExtended.instance, 250, 5, true);
        listForMinimap();
    }

    private static String[] keys(Enum<?>[] v) {
        String[] k = new String[v.length];
        for (int i = 0; i < v.length; i++) k[i] = v[i].name().toLowerCase();
        return k;
    }

    /** Values in the name list for addon mobs: above 255, so as not to confuse them with real global ids (in 1.7.10 those go up to 255). */
    public static final int MINIMAP_ID_BASE = 1000;

    /**
     * Xaero's Minimap reads icon descriptions only for names from the global id list (EntityList.func_151515_b), and addon
     * mobs (registerModEntity) are not in it - their descriptions were not read, and the minimap showed a question mark. We append
     * our names to this list; besides Xaero it is used only by the /summon command hint.
     */
    @SuppressWarnings("unchecked")
    static void listForMinimap() {
        java.util.Map<String, Integer> ids = EntityList.stringToIDMapping;
        int n = 0;
        for (Object o : EntityList.classToStringMapping.entrySet()) {
            java.util.Map.Entry<Class<?>, String> e = (java.util.Map.Entry<Class<?>, String>) o;
            if (!e.getKey().getName().startsWith("com.divinerpgextended.") || !EntityLiving.class.isAssignableFrom(e.getKey())) continue;
            if (!ids.containsKey(e.getValue())) ids.put(e.getValue(), MINIMAP_ID_BASE + n++);
        }
    }
}
