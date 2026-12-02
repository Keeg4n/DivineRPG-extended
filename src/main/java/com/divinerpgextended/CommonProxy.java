package com.divinerpgextended;

import net.divinerpg.utils.blocks.ArcanaBlocks;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.IceikaItems;
import net.divinerpg.utils.items.TwilightItemsOther;
import net.divinerpg.utils.items.VanillaItemsOther;
import net.divinerpg.utils.items.VanillaItemsWeapons;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.oredict.RecipeSorter;

import com.divinerpgextended.asm.Bridge;
import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.compat.Bukkit;
import com.divinerpgextended.compat.DivineFeatures;
import com.divinerpgextended.core.EventHub;
import com.divinerpgextended.core.Net;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.fishing.Rod;
import com.divinerpgextended.gear.ArmorSets;
import com.divinerpgextended.gear.ColorGear;
import com.divinerpgextended.halite.HaliteRecipes;
import com.divinerpgextended.item.ClockUpgradeRecipe;
import com.divinerpgextended.item.ItemArcanePick;
import com.divinerpgextended.item.ItemLairMap;
import com.divinerpgextended.item.ItemWandererClock;
import com.divinerpgextended.item.TemperRecipe;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcanaPrices;
import com.divinerpgextended.magic.PotionArcane;
import com.divinerpgextended.mining.MiningGuard;
import com.divinerpgextended.ranged.NetherArsenal;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.rules.Combat;
import com.divinerpgextended.rules.EntityRules;
import com.divinerpgextended.rules.LivingTicks;
import com.divinerpgextended.rules.PlayerActions;
import com.divinerpgextended.rules.PlayerSessions;
import com.divinerpgextended.rules.Ticks;
import com.divinerpgextended.rules.WorldRules;
import com.divinerpgextended.station.GuiHandler;
import com.divinerpgextended.vethea.DreamPie;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.VetheaCombat;
import com.divinerpgextended.vethea.VetheaStash;
import com.divinerpgextended.wanderer.RecipeWandererDye;
import com.divinerpgextended.weapon.AquatoothEffects;
import com.divinerpgextended.weapon.DreEnchants;
import com.divinerpgextended.weapon.EarlyWeapons;
import com.divinerpgextended.weapon.MeleeRoles;
import com.divinerpgextended.world.ForeignTweaks;
import com.divinerpgextended.world.Generators;
import com.divinerpgextended.world.ScatterGen;
import com.divinerpgextended.world.twilight.TwilightClimate;
import com.divinerpgextended.world.twilight.TwilightCrafts;
import com.divinerpgextended.world.twilight.TwilightMaterial;
import com.divinerpgextended.world.twilight.TwilightWorld;
import com.divinerpgextended.world.twilight.WorldWood;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        ScatterGen.register();
        Config.load(event.getSuggestedConfigurationFile());
        MeleeRoles.config(Config.file()); // melee.<subtype>: windows and damage
        DreEnchants.config(Config.file()); // enchants.*
        Config.save();
        ModItems.register();
        ModBlocks.register();
        ColdHandler.init();
        Net.register(); // all network messages
    }

    public void init(FMLInitializationEvent event) {
        Items.snowball.setMaxStackSize(64);
        NetworkRegistry.INSTANCE.registerGuiHandler(DivineRPGExtended.instance, new GuiHandler());

        ArcanaCombat.init();
        ArcanaPrices.init();
        EventHub.forge(new Combat()); // all combat rules, in order
        EventHub.fml(new Ticks()); // all timed rules, in order
        EventHub.forge(new EntityRules()); // entities in the world, in order
        PlayerActions actions = new PlayerActions(); // what players do, in order
        EventHub.forge(actions);
        EventHub.fml(actions);
        PlayerSessions sessions = new PlayerSessions(); // logins, logouts, respawns, in order
        EventHub.fml(sessions);
        EventHub.forge(sessions);
        EventHub.forge(new WorldRules()); // worlds and chunks
        MinecraftForge.TERRAIN_GEN_BUS.register(new WorldRules.Generation()); // map generators, population
        EventHub.forge(new LivingTicks()); // the living update of every entity, in order

        Easter.registerRecipes();

        GameRegistry.addRecipe(new ItemStack(ModBlocks.wandererAnvil), "RRR", " A ", "III", 'R',
            VanillaBlocks.realmiteBlock, 'A', Blocks.anvil, 'I', Items.iron_ingot);

        // Wanderer's Clock I: like the Divine twilight clock, from 9 ordinary clocks
        GameRegistry.addRecipe(ItemWandererClock.withTier(ModItems.wandererClock, 1), "CCC", "CCC", "CCC", 'C',
            Items.clock);
        RecipeSorter.register("divinerpgextended:clock_upgrade", ClockUpgradeRecipe.class,
            RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new ClockUpgradeRecipe());
        RecipeSorter.register("divinerpgextended:temper", TemperRecipe.class,
            RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new TemperRecipe());
        RecipeSorter.register("divinerpgextended:wanderer_dye", RecipeWandererDye.class,
            RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new RecipeWandererDye());
        RecipeSorter.register("divinerpgextended:nether_reload", NetherArsenal.Reload.class,
            RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new NetherArsenal.Reload());

        // Wanderer Anvil: leaving the server and death close the window - items from the slots are returned to the player
        Nightmare nightmare = new Nightmare();
        // DebugEvents and DebugWatch are on the buses only while someone has /dredebug on (Debug.start, Debug.stop)
        fishingRecipes();
        DreAchievements.register();

        Generators.register(); // world generators by weight, equal weights in a fixed order

        // Lair maps: paper surrounded by the biome's materials
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, 0), "CCC", "CPC", "CCC", 'C',
            VanillaItemsOther.crabClaw, 'P', Items.paper);
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, 1), "SIS", "IPI", "SIS", 'S', Items.snowball, 'I',
            Blocks.packed_ice, 'P', Items.paper);

        // Rime ore smelts into an ingot only in the Iceika coal furnace (the vanilla furnace is blocked by RimeSmelting); Rime Pickaxe
        GameRegistry.addSmelting(ModBlocks.rimeOre, new ItemStack(ModItems.rimeIngot), 1.0F);
        GameRegistry.addRecipe(new ItemStack(ModItems.rimePick), "III", " S ", " S ", 'I', ModItems.rimeIngot, 'S',
            TwilightCrafts.stick(WorldWood.FROZEN));

        // Suspicious Sandstone (tomb trap): smooth sandstone with a helmet
        GameRegistry.addRecipe(new ItemStack(ModBlocks.trapFloor, 5), "PPP", "P P", 'P', new ItemStack(Blocks.sandstone, 1, 2));

        // Map to the Jungle Temple (Ancient Dramcryx lair): paper surrounded by cocoa beans
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.JUNGLE), "SSS", "SPS", "SSS", 'S',
            new ItemStack(Items.dye, 1, 3), 'P', Items.paper);

        // Map to the Ancient Tomb: paper surrounded by chiseled sandstone
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, 3), "SSS", "SPS", "SSS", 'S', new ItemStack(Blocks.sandstone,
            1, 1), 'P', Items.paper);

        // Map to the Great Cadillion nest: paper surrounded by Eden shards; to the Demonic Circle - by Mortum shards
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.NEST), "SSS", "SPS", "SSS", 'S',
            TwilightItemsOther.edenFragments, 'P', Items.paper);
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.CIRCLE), "SSS", "SPS", "SSS", 'S',
            TwilightItemsOther.mortumFragments, 'P', Items.paper);

        // Maps to the Nether and End lairs: paper surrounded by nether brick (Watcher), blaze powder (Scorchers), end stone (Ayeraco)
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.WATCHER), "SSS", "SPS", "SSS", 'S',
            Items.netherbrick, 'P', Items.paper);
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.SCORCHERS), "SSS", "SPS", "SSS", 'S',
            Items.blaze_powder, 'P', Items.paper);
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, ItemLairMap.AYERACO), "SSS", "SPS", "SSS", 'S',
            Blocks.end_stone, 'P', Items.paper);

        // Frozen Throne Map: paper surrounded by ice shards
        GameRegistry.addRecipe(new ItemStack(ModItems.lairMap, 1, 2), "SSS", "SPS", "SSS", 'S', IceikaItems.iceShards,
            'P', Items.paper);

        // Ice Pick: ice stones (dropped by Frosts in the snow cave) on sticks
        GameRegistry.addRecipe(new ItemStack(ModItems.icePick), "III", " S ", " S ", 'I', IceikaItems.iceStone,
            'S', TwilightCrafts.stick(WorldWood.FROZEN));

        // Call of the Great Cadillion: world souls, world stone, a horn (for Skythern - an essence) from the world's mobs, and a sanctum seal
        // from the island dungeon - the boss cannot be reached without exploring the world
        for (TwilightWorld w : TwilightWorld.GROVES) {
            GameRegistry.addRecipe(new ItemStack(ModItems.cadillionCall, 1, w.meta), "SHS", "SGS", "SPS", 'S', w.soul(), 'G', w.gem(),
                'H', new ItemStack(ModItems.twilightMaterial, 1, TwilightMaterial.call(w).ordinal()),
                'P', new ItemStack(ModItems.sanctumSeal, 1, w.meta));
        }
    }

    /**
     * Fishing rods like Divine swords: the base ones from ingots, the twilight ones from pieces of their own world, and each next one from the previous one
     * (handle). The Eden one requires Leorna's Arcana fishing rod, then the chain goes up to Mortum; Jack, the Hunger and Golden are not craftable.
     */
    private static void fishingRecipes() {
        // worm shovel: iron shovel + string + bowl (worms drop only from it)
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.wormShovel), Items.iron_shovel, Items.string, Items.bowl);
        rodRecipe(Rod.REALMITE, VanillaItemsOther.realmiteIngot, Items.stick);
        rodRecipe(Rod.ARLEMITE, VanillaItemsOther.arlemiteIngot,
            rodOf(Rod.REALMITE));
        rodRecipe(Rod.RUPEE, VanillaItemsOther.rupeeIngot,
            rodOf(Rod.ARLEMITE));
        rodRecipe(Rod.EDEN, TwilightItemsOther.edenChunk,
            rodOf(Rod.ARCANA));
        rodRecipe(Rod.WILDWOOD, TwilightItemsOther.wildwoodChunk,
            rodOf(Rod.EDEN));
        rodRecipe(Rod.APALACHIA, TwilightItemsOther.apalachiaChunk,
            rodOf(Rod.WILDWOOD));
        rodRecipe(Rod.SKYTHERN, TwilightItemsOther.skythernChunk,
            rodOf(Rod.APALACHIA));
        rodRecipe(Rod.MORTUM, TwilightItemsOther.mortumChunk,
            rodOf(Rod.SKYTHERN));
    }

    private static Item rodOf(Rod r) {
        return ModItems.rods[r.ordinal()];
    }

    private static void rodRecipe(Rod r, Item material, Item handle) {
        GameRegistry.addRecipe(new ItemStack(rodOf(r)), "  M", " MS", "H S", 'M', material, 'S', Items.string, 'H',
            handle);
    }

    /** The player of this client (null on the server). */
    public EntityPlayer clientPlayer() {
        return null;
    }

    /** Client-only steps of the player's tick (Ticks.playerTick); none on a dedicated server. */
    public void playerTickClient(cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent e) {}

    /** Client-only steps of a click (PlayerActions.interact); none on a dedicated server. */
    public void interactClient(PlayerInteractEvent e) {}

    /** Client-only steps when the client's world unloads: disconnect, world change (WorldRules.worldUnload); none on a dedicated server. */
    public void worldUnloadClient(WorldEvent.Unload e) {}

    public void postInit(FMLPostInitializationEvent event) {
        HatsCompat.apply();
        PotionArcane.register(Config.arcanePotionIds); // after all mods: their effects are already in place
        TwilightClimate.apply();
        ItemArcanePick.makeBreakable();
        MiningGuard.guardOres();
        if (Config.replaceTwilightClock) DreUtil.removeRecipes(TwilightItemsOther.twilightClock);
        if (Config.snowGlobeOnlyFromBoss) DreUtil.removeRecipes(IceikaItems.snowGlobe);
        if (Config.snowflakesInSummons) {
            // Order: first Iceika, then Ancient Entity and Watcher - snowflakes were added to the summoners (bottom corners)
            DreUtil.removeRecipes(VanillaItemsOther.mysteriousClock);
            // Mysterious Clock (Ancient Entity summon) - from Frozen Throne Shards: Lich King first
            GameRegistry.addRecipe(new ItemStack(VanillaItemsOther.mysteriousClock), " H ", "SCS", "FSF", 'H',
                VanillaItemsOther.hellstoneIngot, 'S', VanillaItemsOther.corruptedStone, 'C', Items.clock, 'F',
                ModItems.throneShard);
            DreUtil.removeRecipes(VanillaItemsOther.callWatcher);
            GameRegistry.addRecipe(new ItemStack(VanillaItemsOther.callWatcher), " H ", "SES", "FSF", 'H',
                VanillaItemsOther.hellstoneIngot, 'S', VanillaItemsOther.moltenStone, 'E', VanillaItemsOther.watchingEye,
                'F', IceikaItems.snowflake);
        }
        // Arcana portal frames - only with the Eye of the Watcher (the blue flame stones of the King of Scorchers stay in the recipe)
        DreUtil.removeRecipes(Item.getItemFromBlock(ArcanaBlocks.arcanaPortalFrame));
        GameRegistry.addRecipe(new ItemStack(ArcanaBlocks.arcanaPortalFrame, 12), " c ", "iEi",
            " c ", 'c', VanillaItemsOther.bluefireStone, 'i', Blocks.iron_block, 'E', ModItems.watcherEye);
        // altar of doom - with the Eye of the Watcher in the center instead of dark stone: after the Watcher (its 56 levels are just right for a 50 enchant)
        if (Config.corruptAltar) {
            DreUtil.removeRecipes(Item.getItemFromBlock(VanillaBlocks.altarOfCorruption));
            GameRegistry.addRecipe(new ItemStack(VanillaBlocks.altarOfCorruption), "sss", "dEd", "ddd", 's',
                VanillaItemsOther.corruptedStone, 'd', VanillaBlocks.darkStone, 'E', ModItems.watcherEye);
        }

        // summoners: the Scorcher Brand from Fury Fire, the Ayeraco Prism from the six Ender swords around an Ayeraco Scale
        GameRegistry.addRecipe(new ItemStack(ModItems.scorcherBrand), "BMB", "MFM", "BMB", 'B', Items.blaze_rod, 'M', Items.magma_cream, 'F',
            VanillaItemsOther.furyFire);
        GameRegistry.addRecipe(new ItemStack(ModItems.ayeracoPrism), "RYG", "BSP", "EAE", 'R', VanillaItemsWeapons.redEnderSword,
            'Y', VanillaItemsWeapons.yellowEnderSword, 'G', VanillaItemsWeapons.greenEnderSword,
            'B', VanillaItemsWeapons.blueEnderSword, 'P', VanillaItemsWeapons.enderSword,
            'A', VanillaItemsWeapons.grayEnderSword, 'S', ModItems.ayeracoScale, 'E', Items.ender_eye);

        TwilightCrafts.postInit();
        AquatoothEffects.postInit(); // toothed weapon damage, summon anchors without recipes
        EarlyWeapons.postInit(); // Serenade of Death from Serenade of Health, cyclops rod - summon
        RangedRoles.setupDust();
        ColorGear.setup();
        MeleeRoles.setup();
        ForeignTweaks.apply(); // bedrock armor, Tinkers islands
        ArmorSets.replaceDivine(); // DivineRPG's armor set handler off the bus, the add-on applies every set bonus
        // entrance to Vethea - the Nightmare Bed only with the Spirit of the Universe
        DreUtil.removeRecipes(VetheaItems.nightmareBed);
        HaliteRecipes.register();
        DreamPie.register(); // Dazing Dust from Vethea plants, Dream Pie recipe, it fills 8
        Bestiary.build(); // chapters - when all mobs and spawns are already recorded

        // what the admin's DivineRPG does itself and what the coremod's temporary bridges did (one log line)
        DivineFeatures.detect(Loader.instance().getConfigDir(), Bridge.summary());
        Bukkit.logRoute(); // how the claim checks reach Bukkit: BukkitEventsLib, reflection or no Bukkit (one log line)
        VetheaStash.warnVetheaInventory();
        VetheaCombat.warnLheivaBelt();
    }

}
