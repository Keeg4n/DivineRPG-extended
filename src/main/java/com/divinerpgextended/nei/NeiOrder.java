package com.divinerpgextended.nei;

/**
 * Order of addon items inside a creative tab in the NEI list (used by {@link NeiSort}; no NEI classes here, so the selftest checks it on the
 * server). Before 1.1.21 a tab went by registry name, alphabetically, and related things ended up apart (the eight boss altars among maps,
 * materials and summons). Now by meaning: in the main tab - the Wanderer basics, world crafting, light, blocks, liquids and crops,
 * transport, weapons, baits; in the bosses tab - the altars in the order of the path, summons, lairs, then materials from the bosses.
 * Armor and fish keep their own order (sets, meta).
 */
public final class NeiOrder {

    /** Registry names in the order they stand; "name*" - every name with this start; "a|b" - one place for several names. */
    static final String[] ORDER = {
        // main tab
        "wandererClock", "wandererAnvil", "trainingDummy", "wandererEgg", "petWhistle",
        "worldStick", "timeGear", "gateStone*", "worldKey", "lockedChest",
        "worldTorch*", "worldLamp*", "hearth", "brazier",
        "vetheaPlanks*", "cloud", "frostIce", "bubbleCurtain", "trapFloor", "sofa",
        "letheBucket", "lethe", "letheFlowing", "dreamWaterBucket", "dreamWater", "dreamMelonSeeds", "dreamMelon", "dreamMelonStem", "dreamCarrots",
        "skyCart", "skyRail", "skyBoostRail", "apalachiaRails", "apalachiaRail", "arcanaRails", "gondola",
        "tomahawk", "stormBow", "tsunami", "cloudStaff", "soulHarvest", "wanderingSoul",
        "bloodBait", "cyclopsBait", "sunLure",
        // gear: Wanderer armor in sets (NeiSort.armor), then tools
        "wandererHelmet|wandererChestplate|wandererLeggings|wandererBoots",
        "icePick", "rimePick", "halitePickaxe", "haliteAxe", "haliteShovel", "haliteMultitool", "arcanePick", "arcanePickCharged", "mageStaff",
        // accessories
        "trinket", "deepShell",
        // fishing
        "rod_*", "angler*", "fish", "worm", "wormShovel", "baitBag", "crate", "fishGuide", "nightmareDrill",
        // arcana and potions
        "arcanePotion", "arcaneBrewer", "arcaneConcentrate", "memoryCrystal", "furnaceModule", "petCarrier", "lureTorch", "lureTorchLit", "scorcherBrand",
        "ayeracoPrism",
        // bosses and progress: altars together, in the order of the path
        "carcinusAltar", "glaconAltar", "throneAltar", "tombAltar", "ayeracoAltar", "nestAltar", "arenaAltar", "jungleAltar",
        "windTotem", "cadillionCall", "jungleTotem", "bossEgg",
        "lairMap", "burrow", "carcinusHeart", "sharkNest", "lairSpawner",
        "rimeOre", "rimeIngot", "frozenHeart", "throneShard", "watcherEye", "ayeracoScale", "guardianHeart", "sanctumSeal", "twilightMaterial",
        "mortumTrophy", "haliteMaterial", "spiritSpark", "worldSpirit", "jungleOre", "jungleGem", "dreamItem", "bestiary" };

    /** Not in the list - after everything listed, by name. */
    public static final int UNLISTED = 999;

    private NeiOrder() {}

    /** Place of a registry name (without "divinerpgextended:"). */
    public static int rank(String name) {
        for (int i = 0; i < ORDER.length; i++) {
            for (String alt : ORDER[i].split("\\|")) {
                if (alt.endsWith("*") ? name.startsWith(alt.substring(0, alt.length() - 1)) : name.equals(alt)) return i;
            }
        }
        return UNLISTED;
    }
}
