package com.divinerpgextended.registry;

import net.minecraft.item.Item;

import com.divinerpgextended.model.Rod;

/** The add-on's items, which every feature reads; setup/ItemRegistration makes them in preInit. */
public final class ModItems {

    /** Wanderer armor pieces: [0] helmet, [1] chestplate, [2] leggings, [3] boots (like armorType in Minecraft). */
    public static final Item[] wanderer = new Item[4];

    public static Item wandererClock;
    /** Lethe Bucket - registered together with Lethe (setup/BlockRegistration): the bucket needs the block at creation. */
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
}
