package com.divinerpgextended.setup;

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

import com.divinerpgextended.arcana.ItemFurnaceModule;
import com.divinerpgextended.arcana.ItemMemoryCrystal;
import com.divinerpgextended.arcana.ItemPetCarrier;
import com.divinerpgextended.bestiary.ItemBestiary;
import com.divinerpgextended.core.Dre;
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
import com.divinerpgextended.model.Rod;
import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.ItemTrinket;
import com.divinerpgextended.vethea.DreamItem;
import com.divinerpgextended.wanderer.ItemWandererArmor;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Makes and registers the add-on's items, their recipes and its entities, once in preInit (CommonProxy). The items are held by
 * registry/ModItems, which every feature reads; making them is here, so that ModItems needs none of the feature classes.
 */
public final class ItemRegistration {

    private static final String[] NAMES = { "wandererHelmet", "wandererChestplate", "wandererLeggings",
        "wandererBoots" };

    private ItemRegistration() {}

    /** Items, their recipes, the add-on's entities; the Boss Egg stays registered last, as it always was (the item order gives item ids in new worlds). */
    public static void register() {
        registerItems();
        addRecipes();
        registerEntities();
        ModItems.bossEgg = new ItemBossEgg();
        GameRegistry.registerItem(ModItems.bossEgg, "bossEgg");
    }

    /** The add-on's items in their registration order (the order gives item ids in new worlds - add new ones at the end). */
    private static void registerItems() {
        for (int i = 0; i < 4; i++) {
            ModItems.wanderer[i] = new ItemWandererArmor(i, NAMES[i]);
            GameRegistry.registerItem(ModItems.wanderer[i], NAMES[i]);
        }
        ModItems.wandererClock = new ItemWandererClock();
        GameRegistry.registerItem(ModItems.wandererClock, "wandererClock");
        ModItems.timeGear = new ItemTimeGear();
        GameRegistry.registerItem(ModItems.timeGear, "timeGear");
        ModItems.cadillionCall = new ItemCadillionCall();
        GameRegistry.registerItem(ModItems.cadillionCall, "cadillionCall");
        // Shell of the Deep: a Carcinus drop, the key to the Snow Glacon altar
        ModItems.deepShell = new ItemTrophy("dre.deepShell", "divinerpgextended:deep_shell", "dre.tooltip.deep_shell", true, EnumChatFormatting.GRAY);
        GameRegistry.registerItem(ModItems.deepShell, "deepShell");
        ModItems.lairMap = new ItemLairMap();
        GameRegistry.registerItem(ModItems.lairMap, "lairMap");
        ModItems.twilightMaterial = new ItemTwilightMaterial(false);
        GameRegistry.registerItem(ModItems.twilightMaterial, "twilightMaterial");
        ModItems.sanctumSeal = new ItemTwilightMaterial(true);
        GameRegistry.registerItem(ModItems.sanctumSeal, "sanctumSeal");
        ModItems.icePick = new ItemIcePick(false);
        GameRegistry.registerItem(ModItems.icePick, "icePick");
        ModItems.rimePick = new ItemIcePick(true);
        GameRegistry.registerItem(ModItems.rimePick, "rimePick");
        ModItems.rimeIngot = new ItemTrophy("dre.rimeIngot", "divinerpgextended:rimeIngot", "dre.tooltip.rime_ingot", false);
        GameRegistry.registerItem(ModItems.rimeIngot, "rimeIngot");
        ModItems.watcherEye = new ItemTrophy("dre.watcherEye", "divinerpgextended:watcherEye", "dre.tooltip.watcher_eye", true);
        GameRegistry.registerItem(ModItems.watcherEye, "watcherEye");
        ModItems.scorcherBrand = new Item().setUnlocalizedName("dre.scorcherBrand").setTextureName("divinerpgextended:scorcherBrand").setMaxStackSize(1)
            .setCreativeTab(DreTab.TAB).setFull3D();
        GameRegistry.registerItem(ModItems.scorcherBrand, "scorcherBrand");
        ModItems.ayeracoPrism = new Item().setUnlocalizedName("dre.ayeracoPrism").setTextureName("divinerpgextended:ayeracoPrism").setMaxStackSize(1)
            .setCreativeTab(DreTab.TAB).setFull3D();
        GameRegistry.registerItem(ModItems.ayeracoPrism, "ayeracoPrism");
        ModItems.ayeracoScale = new ItemTrophy("dre.ayeracoScale", "divinerpgextended:ayeracoScale", "dre.tooltip.ayeraco_scale", false);
        GameRegistry.registerItem(ModItems.ayeracoScale, "ayeracoScale");
        ModItems.frozenHeart = new ItemTrophy("dre.frozenHeart", "divinerpgextended:frozenHeart", "dre.tooltip.frozen_heart", true);
        GameRegistry.registerItem(ModItems.frozenHeart, "frozenHeart");
        ModItems.throneShard = new ItemTrophy("dre.throneShard", "divinerpgextended:throneShard", "dre.tooltip.throne_shard", false);
        GameRegistry.registerItem(ModItems.throneShard, "throneShard");

        ModItems.fish = new ItemDreFish();
        GameRegistry.registerItem(ModItems.fish, "fish");
        ModItems.crate = new ItemCrate();
        GameRegistry.registerItem(ModItems.crate, "crate");
        for (Rod r : Rod.values()) {
            if (r == Rod.VANILLA) continue;
            ModItems.rods[r.ordinal()] = new ItemDreRod(r);
            GameRegistry.registerItem(ModItems.rods[r.ordinal()], "rod_" + r.key);
        }
        ModItems.worm = new ItemTrophy("dre.worm", "divinerpgextended:worm", "dre.tooltip.worm", false);
        GameRegistry.registerItem(ModItems.worm, "worm");
        ModItems.wormShovel = new ItemWormShovel();
        GameRegistry.registerItem(ModItems.wormShovel, "wormShovel");
        for (int i = 0; i < 3; i++) {
            ModItems.angler[i] = new ItemAnglerArmor(i);
            GameRegistry.registerItem(ModItems.angler[i], ItemAnglerArmor.name(i));
        }
        ModItems.fishGuide = new ItemFishGuide();
        GameRegistry.registerItem(ModItems.fishGuide, "fishGuide");
        ModItems.baitBag = new ItemTrophy("dre.baitBag", "divinerpgextended:baitBag", "dre.tooltip.bait_bag", true).setMaxStackSize(1);
        GameRegistry.registerItem(ModItems.baitBag, "baitBag");
        ModItems.nightmareDrill = new ItemNightmareDrill();
        GameRegistry.registerItem(ModItems.nightmareDrill, "nightmareDrill");
        ModItems.memoryCrystal = new ItemMemoryCrystal();
        GameRegistry.registerItem(ModItems.memoryCrystal, "memoryCrystal");
        ModItems.furnaceModule = new ItemFurnaceModule();
        GameRegistry.registerItem(ModItems.furnaceModule, "furnaceModule");
        ModItems.trinket = new ItemTrinket();
        GameRegistry.registerItem(ModItems.trinket, "trinket");
        ModItems.bestiary = new ItemBestiary();
        GameRegistry.registerItem(ModItems.bestiary, "bestiary");
        ModItems.jungleGem = new ItemTrophy("dre.jungleGem", "divinerpgextended:jungleGem", "dre.tooltip.jungle_gem", false);
        GameRegistry.registerItem(ModItems.jungleGem, "jungleGem");
        ModItems.jungleTotem = new ItemTrophy("dre.jungleTotem", "divinerpgextended:jungleTotem", "dre.tooltip.jungle_totem", true);
        GameRegistry.registerItem(ModItems.jungleTotem, "jungleTotem");
        ModItems.haliteMaterial = new ItemMeta("haliteMaterial", keys(Halite.Part.values()), 64, false);
        GameRegistry.registerItem(ModItems.haliteMaterial, "haliteMaterial");
        ModItems.mortumTrophy = new ItemMeta("mortumTrophy", keys(Halite.Trophy.values()), 16, true);
        GameRegistry.registerItem(ModItems.mortumTrophy, "mortumTrophy");
        ModItems.spiritSpark = new ItemMeta("spiritSpark", keys(Halite.Spark.values()), 16, true);
        GameRegistry.registerItem(ModItems.spiritSpark, "spiritSpark");
        ModItems.worldSpirit = new ItemMeta("worldSpirit", keys(Halite.Spirit.values()), 16, true);
        GameRegistry.registerItem(ModItems.worldSpirit, "worldSpirit");
        ModItems.halitePickaxe = new HaliteTools.Pickaxe();
        GameRegistry.registerItem(ModItems.halitePickaxe, "halitePickaxe");
        ModItems.haliteAxe = new HaliteTools.Axe();
        GameRegistry.registerItem(ModItems.haliteAxe, "haliteAxe");
        ModItems.haliteShovel = new HaliteTools.Shovel();
        GameRegistry.registerItem(ModItems.haliteShovel, "haliteShovel");
        ModItems.haliteMultitool = new HaliteTools.Multitool();
        GameRegistry.registerItem(ModItems.haliteMultitool, "haliteMultitool");
        ModItems.petCarrier = new ItemPetCarrier();
        GameRegistry.registerItem(ModItems.petCarrier, "petCarrier");
        ModItems.worldStick = new ItemWorldStick();
        GameRegistry.registerItem(ModItems.worldStick, "worldStick");
        OreDictionary.registerOre("stickWood", new ItemStack(ModItems.worldStick, 1, OreDictionary.WILDCARD_VALUE));
        ModItems.guardianHeart = new ItemGuardianHeart();
        GameRegistry.registerItem(ModItems.guardianHeart, "guardianHeart");
        ModItems.skyCart = new ItemSkyCart();
        GameRegistry.registerItem(ModItems.skyCart, "skyCart");
        ModItems.apalachiaRails = new ItemApalachiaRails(false);
        GameRegistry.registerItem(ModItems.apalachiaRails, "apalachiaRails");
        ModItems.gondola = new ItemGondola();
        GameRegistry.registerItem(ModItems.gondola, "gondola");
        ModItems.arcanaRails = new ItemApalachiaRails(true);
        GameRegistry.registerItem(ModItems.arcanaRails, "arcanaRails");
        ModItems.dreamItem = new ItemMeta("dreamItem", DreamItem.keys(), 64, false);
        GameRegistry.registerItem(ModItems.dreamItem, "dreamItem");
        ModItems.arcanePick = new ItemArcanePick(false);
        GameRegistry.registerItem(ModItems.arcanePick, "arcanePick");
        ModItems.arcanePickCharged = new ItemArcanePick(true);
        GameRegistry.registerItem(ModItems.arcanePickCharged, "arcanePickCharged");
        ModItems.wandererEgg = new ItemWandererEgg();
        GameRegistry.registerItem(ModItems.wandererEgg, "wandererEgg");
        ModItems.mageStaff = new ItemMageStaff();
        GameRegistry.registerItem(ModItems.mageStaff, "mageStaff");
        ModItems.arcanePotion = new ItemArcanePotion();
        GameRegistry.registerItem(ModItems.arcanePotion, "arcanePotion");
        ModItems.trainingDummy = new ItemTrainingDummy();
        GameRegistry.registerItem(ModItems.trainingDummy, "trainingDummy");
        ModItems.petWhistle = new ItemPetWhistle();
        GameRegistry.registerItem(ModItems.petWhistle, "petWhistle");
        ModItems.worldKey = new ItemWorldKey();
        GameRegistry.registerItem(ModItems.worldKey, "worldKey");
        ModItems.stormBow = new ItemStormBow();
        GameRegistry.registerItem(ModItems.stormBow, "stormBow");
        ModItems.tomahawk = new ItemTomahawk();
        GameRegistry.registerItem(ModItems.tomahawk, "tomahawk");
        ModItems.cloudStaff = new ItemCloudStaff();
        GameRegistry.registerItem(ModItems.cloudStaff, "cloudStaff");
        ModItems.soulHarvest = new ItemSoulHarvest();
        GameRegistry.registerItem(ModItems.soulHarvest, "soulHarvest");
        ModItems.sunLure = new Item().setUnlocalizedName("dre.sunLure").setTextureName("divinerpgextended:sun_lure").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(ModItems.sunLure, "sunLure");
        ModItems.cyclopsBait = new Item().setUnlocalizedName("dre.cyclopsBait").setTextureName("divinerpgextended:cyclops_bait").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(ModItems.cyclopsBait, "cyclopsBait");
        ModItems.wanderingSoul = new ItemWanderingSoul();
        GameRegistry.registerItem(ModItems.wanderingSoul, "wanderingSoul");
        ModItems.tsunami = new ItemTsunamiBow();
        GameRegistry.registerItem(ModItems.tsunami, "tsunami");
        ModItems.bloodBait = new ItemTrophy("dre.bloodBait", "divinerpgextended:blood_bait", "dre.tooltip.blood_bait", false);
        GameRegistry.registerItem(ModItems.bloodBait, "bloodBait");
    }

    /** Crafting recipes of the items above, in the order they were always added. */
    private static void addRecipes() {
        ItemWorldKey.recipes(ModItems.worldKey);
        if (TwilightItemsOther.edenSparkles != null) // 2 Eden sparks and a gold nugget - 2 lures
            GameRegistry.addShapelessRecipe(new ItemStack(ModItems.sunLure, 2), TwilightItemsOther.edenSparkles,
                TwilightItemsOther.edenSparkles, Items.gold_nugget);
        if (VanillaItemsOther.cyclopsEyeShards != null) // cyclops eye shard - 2 eye baits
            GameRegistry.addShapelessRecipe(new ItemStack(ModItems.cyclopsBait, 2), VanillaItemsOther.cyclopsEyeShards);
        if (TwilightItemsOther.apalachiaChunk != null) // shark pup, raw beef and an Apalachia piece
            GameRegistry.addShapelessRecipe(new ItemStack(ModItems.bloodBait), new ItemStack(ModItems.fish, 1,
                Fish.SHARK_PUP.ordinal()), Items.beef, TwilightItemsOther.apalachiaChunk);
        // iron whistle on a string, gold mouthpiece
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.petWhistle), Items.iron_ingot, Items.gold_nugget,
            Items.string);
        // pumpkin on a hay bale on a stick
        GameRegistry.addRecipe(new ItemStack(ModItems.trainingDummy), "P", "H", "S", 'P', Blocks.pumpkin, 'H', Blocks.hay_block, 'S',
            Items.stick);
    }

    /** The add-on's entities (mod entity ids 0-48) and their names for the minimap. */
    private static void registerEntities() {
        EntityRegistry.registerModEntity(EntityGreatCadillion.class, "GreatCadillion", 0, Dre.mod,
            80, 3, true);
        EntityRegistry.registerModEntity(EntityCarcinus.class, "Carcinus", 1, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySnowGlacon.class, "SnowGlacon", 2, Dre.mod, 80, 3,
            true);
        EntityRegistry.registerModEntity(EntityFrostCharge.class, "FrostCharge", 3, Dre.mod, 64, 10,
            true);
        EntityRegistry.registerModEntity(EntityLairCrab.class, "LairCrab", 4, Dre.mod, 64, 3, true);
        EntityRegistry.registerModEntity(EntityLairCrab.King.class, "LairKingCrab", 5, Dre.mod, 64,
            3, true);
        EntityRegistry.registerModEntity(EntityFrostColossus.class, "FrostColossus", 6, Dre.mod,
            128, 3, true);
        EntityRegistry.registerModEntity(EntityLichKing.class, "LichKing", 7, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityIcicle.class, "Icicle", 8, Dre.mod, 64, 10, true);
        EntityRegistry.registerModEntity(EntityDreHook.class, "DreHook", 9, Dre.mod, 64, 5, true);
        EntityRegistry.registerModEntity(EntityWanderer.class, "Wanderer", 10, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityCharon.class, "Charon", 16, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityGondola.class, "Gondola", 17, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityShadowBolt.class, "ShadowBolt", 18, Dre.mod, 64, 5, true);
        EntityRegistry.registerModEntity(EntityAncientGolem.class, "AncientGolem", 11, Dre.mod, 96, 3, true);
        EntityRegistry.registerModEntity(EntityAncientDramcryx.class, "AncientDramcryx", 19, Dre.mod, 96, 3, true);
        EntityRegistry.registerModEntity(EntityWarriorKing.class, "WarriorKing", 12, Dre.mod, 96, 3, true);
        EntityRegistry.registerModEntity(EntityWindLord.class, "WindLord", 13, Dre.mod, 112, 3, true);
        EntityRegistry.registerModEntity(EntityBoulder.class, "Boulder", 14, Dre.mod, 64, 5, true);
        EntityRegistry.registerModEntity(EntitySkyCart.class, "SkyCart", 15, Dre.mod, 80, 1, true);
        EntityRegistry.registerModEntity(EntityTrainingDummy.class, "TrainingDummy", 20, Dre.mod, 64, 20, false);
        EntityRegistry.registerModEntity(EntityArcaneWraith.class, "ArcaneWraith", 21, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySeat.class, "SofaSeat", 22, Dre.mod, 64, 20, false);
        EntityRegistry.registerModEntity(EntityWatcherEye.class, "WatcherEye", 23, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntityLostSoul.class, "LostSoul", 24, Dre.mod, 64, 20, false);
        EntityRegistry.registerModEntity(EntityRockfall.class, "Rockfall", 25, Dre.mod, 64, 5, true);
        EntityRegistry.registerModEntity(EntityNoonCori.class, "NoonCori", 26, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityOldVerek.class, "OldVerek", 27, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityStonebreaker.class, "Stonebreaker", 28, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySkyGrabber.class, "SkyGrabber", 29, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityMourner.class, "Mourner", 30, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntitySleepwalker.class, "Sleepwalker", 31, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityBlizzardSpruce.class, "BlizzardSpruce", 32, Dre.mod, 80, 3, true);
        EntityRegistry.registerModEntity(EntityBlizzardSnowman.class, "BlizzardSnowman", 33, Dre.mod, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySnowClump.class, "SnowClump", 34, Dre.mod, 64, 10, true);
        EntityRegistry.registerModEntity(EntityTomahawk.class, "Tomahawk", 35, Dre.mod, 64, 1, true);
        EntityRegistry.registerModEntity(EntityLiopleurodonBoss.class, "LioBoss", 36, Dre.mod, 96, 2, true);
        EntityRegistry.registerModEntity(EntityWaterJet.class, "WaterJet", 37, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonCrab.class, "SummonCrab", 38, Dre.mod, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonShark.class, "SummonShark", 39, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonSlime.class, "SummonSlime", 40, Dre.mod, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonEye.class, "SummonEye", 41, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonScorcher.class, "SummonScorcher", 42, Dre.mod, 64, 3, true);
        EntityRegistry.registerModEntity(EntitySummonAyeraco.class, "SummonAyeraco", 43, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntitySummonFrost.class, "SummonFrost", 44, Dre.mod, 64, 2, true);
        EntityRegistry.registerModEntity(EntityFrostShard.class, "FrostShard", 45, Dre.mod, 64, 10, true);
        // projectiles of Divine weapons whose use the add-on performs: tracked as Divine tracks its projectiles, drawn by Divine's renderers
        EntityRegistry.registerModEntity(EntityMusicNote.class, "MusicNote", 46, Dre.mod, 250, 5, true);
        EntityRegistry.registerModEntity(EntityCarolNote.class, "CarolNote", 47, Dre.mod, 250, 5, true);
        EntityRegistry.registerModEntity(EntityAttractorPull.class, "AttractorPull", 48, Dre.mod, 250, 5, true);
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
