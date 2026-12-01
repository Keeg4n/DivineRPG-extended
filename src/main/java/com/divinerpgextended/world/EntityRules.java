package com.divinerpgextended.world;

import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

import com.divinerpgextended.arcana.ArcanaMerchants;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.boss.AltarGuard;
import com.divinerpgextended.boss.ArenaCalm;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.boss.ProgressSpawns;
import com.divinerpgextended.boss.TorchWards;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.fishing.FishingEvents;
import com.divinerpgextended.fishing.GoldenHearts;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcaneEffects;
import com.divinerpgextended.magic.ArcaneSummons;
import com.divinerpgextended.perk.ArrowCleanup;
import com.divinerpgextended.perk.EarlyWeapons;
import com.divinerpgextended.perk.EnderGear;
import com.divinerpgextended.perk.HomeArmor;
import com.divinerpgextended.perk.HomingArrows;
import com.divinerpgextended.perk.IceikaCombat;
import com.divinerpgextended.perk.PerkEffects;
import com.divinerpgextended.perk.RangedRoles;
import com.divinerpgextended.perk.Scythe;
import com.divinerpgextended.perk.SmeltNoFortune;
import com.divinerpgextended.trinket.TrinketEffects;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.VetheaCombat;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.world.twilight.MortumWorld;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The add-on's rules for entities in the world, in the order they apply: an entity joins the world, a mob may spawn, picks a target,
 * falls, heals, is struck by lightning, an explosion goes off. Forge calls each event by priority; within one priority the steps go top
 * to bottom, and once a step cancels the event the rest is skipped (as the event bus does). Combat is in Combat, timed rules in Ticks.
 */
public class EntityRules {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void joinHighest(EntityJoinWorldEvent e) {
        ArcaneSummons.onJoin(e);
    }

    @SubscribeEvent
    public void join(EntityJoinWorldEvent e) {
        ArcanaCombat.onJoin(e);
        if (e.isCanceled()) return;
        ArrowCleanup.onJoin(e);
        EarlyWeapons.onJoin(e);
        AyeracoHorde.onJoin(e);
        AltarGuard.onJoin(e);
        if (e.isCanceled()) return;
        ArcaneEffects.onArrow(e);
        Scythe.onJoin(e);
        LairSummons.onJoin(e);
        SmeltNoFortune.onJoin(e);
        WorldWeather.Events.onJoin(e);
        SeaWeapons.onJoin(e);
        RangedRoles.onArrow(e);
        RangedRoles.onFrostArcher(e);
        RangedRoles.onJoin(e);
        EnderGear.onJoin(e);
        BossMinions.onJoin(e);
        HomingArrows.onJoin(e);
        FishingEvents.onJoin(e);
        if (e.isCanceled()) return;
        PetTraining.onItemJoin(e);
        PetTraining.onJoin(e);
        TrinketEffects.onArrow(e);
        GoldenHearts.onJoin(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void checkSpawnHigh(LivingSpawnEvent.CheckSpawn e) {
        DivineSpawns.onCheck(e);
    }

    @SubscribeEvent
    public void checkSpawn(LivingSpawnEvent.CheckSpawn e) {
        ArenaCalm.onSpawn(e);
        TorchWards.onCheckSpawn(e);
        LairDomes.NoSpawns.onCheckSpawn(e);
        WorldGenOuterLairs.NoSpawns.onCheckSpawn(e);
        ProgressSpawns.onCheckSpawn(e);
        ArcanaMerchants.onCheckSpawn(e);
        WorldGenThrone.NoSpawns.onCheckSpawn(e);
    }

    @SubscribeEvent
    public void setTarget(LivingSetAttackTargetEvent e) {
        ArcaneSummons.onTarget(e);
        AnchorSummons.onTarget(e);
        Scythe.onTarget(e);
        MortumWorld.onTarget(e);
        ItemPetWhistle.Events.onTarget(e);
        BossMinions.onTarget(e);
        ProgressSpawns.onTarget(e);
        TrinketEffects.onTarget(e);
    }

    @SubscribeEvent
    public void fall(LivingFallEvent e) {
        PerkEffects.onFall(e);
        HomeArmor.onFall(e);
        VetheaFloors.onFall(e);
    }

    @SubscribeEvent
    public void heal(LivingHealEvent e) {
        EarlyWeapons.onHeal(e);
    }

    @SubscribeEvent
    public void lightning(EntityStruckByLightningEvent e) {
        ArcanaCombat.onLightning(e);
        if (e.isCanceled()) return;
        Easter.Events.onLightning(e);
        if (e.isCanceled()) return;
        EarlyWeapons.onStruck(e); // was LOW: nothing else in the pack listens to lightning
    }

    @SubscribeEvent
    public void explosion(ExplosionEvent.Detonate e) {
        WatcherHunt.onDetonate(e);
        IceikaCombat.onDetonate(e);
        Nightmare.onDetonate(e);
        VetheaFloors.onExplode(e);
        VetheaCombat.onExplode(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void teleport(EnderTeleportEvent e) {
        EnderGear.onTeleport(e);
    }
}
