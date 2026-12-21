package com.divinerpgextended;

import com.divinerpgextended.accessory.CommandDreInv;
import com.divinerpgextended.cold.CommandBlizzard;
import com.divinerpgextended.compat.Thaumcraft;
import com.divinerpgextended.core.Config;
import com.divinerpgextended.core.Dre;
import com.divinerpgextended.core.Tags;
import com.divinerpgextended.debug.CommandDreDebug;
import com.divinerpgextended.entity.mini.CommandMiniBoss;
import com.divinerpgextended.mining.MiningGuard;
import com.divinerpgextended.progress.CommandDreBoss;
import com.divinerpgextended.progress.CommandDreRank;
import com.divinerpgextended.wanderer.CommandFlySpeed;
import com.divinerpgextended.weapon.DreEnchants;
import com.divinerpgextended.world.twilight.CommandWorldWeather;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = Dre.MODID,
    name = "DivineRPG Extended",
    version = Tags.VERSION,
    // after RedServer's BukkitEventsLib when it is there (compat/Bukkit); mcmod.info, which FML reads instead, says the same
    dependencies = "required-after:divinerpg;after:BukkitEventsLib",
    acceptedMinecraftVersions = "[1.7.10]")
public class DivineRPGExtended {

    // FML makes exactly one, before any of its events
    public DivineRPGExtended() {
        Dre.mod = this;
    }

    @SidedProxy(
        clientSide = "com.divinerpgextended.ClientProxy",
        serverSide = "com.divinerpgextended.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        MiningGuard.apply();
        event.registerServerCommand(new CommandBlizzard());
        event.registerServerCommand(new CommandWorldWeather());
        event.registerServerCommand(new CommandMiniBoss());
        event.registerServerCommand(new CommandDreBoss());
        event.registerServerCommand(new CommandDreRank());
        event.registerServerCommand(new CommandDreInv());
        event.registerServerCommand(new CommandDreDebug());
        event.registerServerCommand(new CommandFlySpeed());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        // own melee enchantments (only from the corrupt altar): after every mod's init and postInit, so a later one never meets a taken ID
        DreEnchants.register();
        // Thaumcraft aspects of the add-on's table: after Thaumcraft's postInit, whose ore dictionary aspects would overwrite them
        if (Config.thaumcraftAspects) Thaumcraft.registerAspects();
    }
}
