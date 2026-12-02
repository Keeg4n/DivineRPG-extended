package com.divinerpgextended.rules;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.accessory.MinersAmulet;
import com.divinerpgextended.arcana.ArcanaMerchants;
import com.divinerpgextended.arcana.FurnaceRoles;
import com.divinerpgextended.arcana.Vatticus;
import com.divinerpgextended.arcana.WarGeneral;
import com.divinerpgextended.block.BlockBurrow;
import com.divinerpgextended.block.BlockDreamWater;
import com.divinerpgextended.block.BlockSkyRail;
import com.divinerpgextended.boss.AltarGuard;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.BossArena;
import com.divinerpgextended.boss.BossNoFly;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.cold.Blizzard;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.entity.mini.MiniBosses;
import com.divinerpgextended.fishing.FishSchools;
import com.divinerpgextended.gear.EnderGear;
import com.divinerpgextended.gear.IceikaCombat;
import com.divinerpgextended.gear.OverHealth;
import com.divinerpgextended.item.ExplorerMaps;
import com.divinerpgextended.item.ItemLairMap;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcanaRules;
import com.divinerpgextended.magic.ArcaneEffects;
import com.divinerpgextended.magic.ArcaneHoming;
import com.divinerpgextended.mining.RimeSmelting;
import com.divinerpgextended.portal.PortalEntry;
import com.divinerpgextended.progress.ProgressSync;
import com.divinerpgextended.progress.WorldGates;
import com.divinerpgextended.ranged.ArrowCleanup;
import com.divinerpgextended.ranged.HomingArrows;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.trinket.DoubleJump;
import com.divinerpgextended.trinket.TrinketEffects;
import com.divinerpgextended.vethea.NightmareBaubles;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.vethea.VetheaStash;
import com.divinerpgextended.wanderer.PerkEffects;
import com.divinerpgextended.weapon.EarlyWeapons;
import com.divinerpgextended.weapon.RelicEffects;
import com.divinerpgextended.world.WorldGenLairs;
import com.divinerpgextended.world.WorldGenThrone;
import com.divinerpgextended.world.WorldGenTomb;
import com.divinerpgextended.world.twilight.EdenSun;
import com.divinerpgextended.world.twilight.MortumWorld;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.SkythernWinds;
import com.divinerpgextended.world.twilight.TwilightCrafts;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;

/**
 * Every timed rule of the add-on in one place, in order: the player's tick (both sides), the world's and the server's. Both phases
 * come here; each step checks its own phase and side. The client-only ones are in ClientTicks; /dre debug watches its own way.
 */
public class Ticks {

    @SubscribeEvent
    public void playerTick(PlayerTickEvent e) {
        ArcanaCombat.onPlayerTick(e);
        EarlyWeapons.onPlayerTick(e);
        EnderGear.onTick(e);
        AltarGuard.onTick(e);
        ArcaneEffects.onTick(e);
        PerkEffects.onPlayerTick(e);
        SkythernWinds.onPlayerTick(e);
        MiniBosses.onPlayerTick(e);
        EdenSun.onPlayerTick(e);
        MortumWorld.onPlayerTick(e);
        ExplorerMaps.Marks.onTick(e);
        BossNoFly.onTick(e);
        Easter.Events.onTick(e);
        BossArena.onPlayerTick(e);
        TwilightCrafts.RailDrops.onTick(e);
        RangedRoles.onPlayerTick(e);
        RangedRoles.onBowTick(e);
        BlockBurrow.Convert.onTick(e);
        WorldGates.onPlayerTick(e);
        PortalEntry.onTick(e); // after WorldGates: its pause before a closed world comes first
        OverHealth.onTick(e);
        IceikaCombat.onPlayerTick(e);
        ColdHandler.onPlayerTick(e);
        ProgressSync.onTick(e);
        DoubleJump.onTick(e);
        FishSchools.onPlayerTick(e);
        TrinketEffects.onTick(e);
        MinersAmulet.onTick(e); // after Divine's EventArmorTick (registered before the add-on)
        Vatticus.onPlayerTick(e);
        WarGeneral.onPlayerTick(e);
        ArcanaMerchants.onPlayerTick(e);
        NightmareBaubles.onTick(e);
        VetheaFloors.onTick(e);
        VetheaStash.onTick(e);
        DreAchievements.Handler.onTick(e);
        DivineRPGExtended.proxy.playerTickClient(e); // client-only steps (ClientProxy)
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void playerTickLowest(PlayerTickEvent e) {
        PerkEffects.onWalkSpeed(e);
    }

    @SubscribeEvent
    public void worldTick(WorldTickEvent e) {
        ArcaneHoming.onWorldTick(e);
        EarlyWeapons.onWorldTick(e);
        AyeracoHorde.onTick(e);
        WorldWeather.Events.onWorldTick(e);
        WatcherHunt.onTick(e);
        RangedRoles.onBlitzTick(e);
        RangedRoles.onTick(e);
        BlockDreamWater.Loose.onWorld(e);
        RimeSmelting.onWorldTick(e);
        Blizzard.Ticker.onWorldTick(e);
        RelicEffects.onWorldTick(e);
        FishSchools.onWorldTick(e);
        FurnaceRoles.onWorldTick(e);
        WorldGenThrone.Relight.onTick(e);
        WorldGenTomb.Ticker.onWorldTick(e);
        WorldGenLairs.Ticker.onWorldTick(e);
    }

    @SubscribeEvent
    public void serverTick(ServerTickEvent e) {
        ArcanaCombat.onServerTick(e);
        ArrowCleanup.onTick(e);
        SeaWeapons.onServerTick(e);
        ItemLairMap.Unfold.onTick(e);
        RangedRoles.onServerTick(e);
        ArcanaRules.onServerTick(e);
        BlockSkyRail.Adopt.onTick(e);
        HomingArrows.onTick(e);
    }


}
