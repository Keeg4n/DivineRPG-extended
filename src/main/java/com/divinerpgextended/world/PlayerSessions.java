package com.divinerpgextended.world;

import cpw.mods.fml.common.gameevent.PlayerEvent;

import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.arcana.Vatticus;
import com.divinerpgextended.arcana.WarGeneral;
import com.divinerpgextended.block.DreamWaterWorlds;
import com.divinerpgextended.boss.ProgressSync;
import com.divinerpgextended.boss.WorldGates;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.perk.DreEnchants;
import com.divinerpgextended.perk.MeleeRoles;
import com.divinerpgextended.perk.PerkEffects;
import com.divinerpgextended.station.AnvilWork;
import com.divinerpgextended.trinket.DoubleJump;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.NightmareBaubles;
import com.divinerpgextended.vethea.NightmareHands;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.vethea.VetheaStash;
import com.divinerpgextended.world.twilight.Campfire;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * What the add-on does when a player logs in or out, respawns or changes dimension (server side), in order: within one priority the
 * steps go top to bottom.
 */
public class PlayerSessions {

    @SubscribeEvent
    public void login(PlayerEvent.PlayerLoggedInEvent e) {
        MeleeRoles.onLogin(e);
        DreEnchants.onLogin(e);
        PerkEffects.onLogin(e);
        Easter.Events.onLogin(e);
        ProgressSync.onLogin(e);
        WarGeneral.onLogin(e);
        VetheaStash.onLogin(e);
        DreAchievements.Handler.onLogin(e);
        DreamWaterWorlds.onLogin(e);
        com.divinerpgextended.ServerBalance.onLogin(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void loginLowest(PlayerEvent.PlayerLoggedInEvent e) {
        ArcanaCombat.onLogin(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void logoutHighest(PlayerEvent.PlayerLoggedOutEvent e) {
        ArcanaCombat.onLogout(e);
    }

    @SubscribeEvent
    public void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        DreEnchants.onLogout(e);
        WorldGates.onLogout(e);
        DoubleJump.onLogout(e);
        AnvilWork.Events.onLogout(e);
        WarGeneral.onLogout(e);
        Nightmare.onLogout(e);
        NightmareHands.onLogout(e);
        NightmareBaubles.onLogout(e);
        VetheaFloors.onLogout(e);
        AnchorSummons.onLogout(e);
        Accessories.onLogout(e);
    }

    @SubscribeEvent
    public void respawn(PlayerEvent.PlayerRespawnEvent e) {
        Campfire.onRespawn(e);
        WarGeneral.onRespawn(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void respawnLowest(PlayerEvent.PlayerRespawnEvent e) {
        Vatticus.onRespawn(e);
    }

    @SubscribeEvent
    public void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        WarGeneral.onDimension(e);
        Nightmare.onEnter(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void dimensionLowest(PlayerEvent.PlayerChangedDimensionEvent e) {
        Vatticus.onDimension(e);
    }

    /** On the Forge bus (PlayerSessions is registered on both). */
    @SubscribeEvent
    public void clone(net.minecraftforge.event.entity.player.PlayerEvent.Clone e) {
        AnvilWork.Events.onClone(e);
    }
}
