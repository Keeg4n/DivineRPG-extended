package com.divinerpgextended.combat;

import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.arcana.MerikForge;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.arcana.WarGeneral;
import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.AyeracoScales;
import com.divinerpgextended.boss.BossDamage;
import com.divinerpgextended.boss.BossLoot;
import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.BossTracker;
import com.divinerpgextended.boss.KingRace;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.boss.NetherArsenal;
import com.divinerpgextended.boss.ProgressSpawns;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.boss.WorldGates;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.entity.mini.MiniBosses;
import com.divinerpgextended.halite.HaliteDrops;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcaneEffects;
import com.divinerpgextended.magic.ArcanePhases;
import com.divinerpgextended.magic.ArcaneSummons;
import com.divinerpgextended.perk.AquatoothEffects;
import com.divinerpgextended.perk.ArmorSets;
import com.divinerpgextended.perk.ColdMobs;
import com.divinerpgextended.perk.ColorGear;
import com.divinerpgextended.perk.CorruptedGear;
import com.divinerpgextended.perk.DreEnchants;
import com.divinerpgextended.perk.EarlyWeapons;
import com.divinerpgextended.perk.EnderGear;
import com.divinerpgextended.perk.FrostBite;
import com.divinerpgextended.perk.HomeArmor;
import com.divinerpgextended.perk.IceikaCombat;
import com.divinerpgextended.perk.MeleeRoles;
import com.divinerpgextended.perk.PerkEffects;
import com.divinerpgextended.perk.RangedRoles;
import com.divinerpgextended.perk.RelicEffects;
import com.divinerpgextended.perk.Satiety;
import com.divinerpgextended.perk.Scythe;
import com.divinerpgextended.perk.SetPerks;
import com.divinerpgextended.perk.TwilightDrops;
import com.divinerpgextended.perk.WholeGear;
import com.divinerpgextended.station.AnvilWork;
import com.divinerpgextended.trinket.AccessorySources;
import com.divinerpgextended.trinket.JackOMan;
import com.divinerpgextended.trinket.TrinketEffects;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.VetheaCombat;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.world.twilight.MortumAfterlife;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.SkythernWinds;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Every combat rule of the add-on in one place, in the order they apply: a hit (attack - before armor, the hit can still be refused),
 * damage (hurt - the amount is final after it), death and drops. Forge calls these four events by priority; within one priority the
 * steps go top to bottom, and once a step cancels the event the rest of it is skipped (as the event bus does). The rules themselves
 * live with their subjects (bosses, weapons, armor, trinkets); hit logging for /dre debug wraps all of this (DebugEvents).
 */
public class Combat {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void attackHigh(LivingAttackEvent e) {
        ArcanaCombat.onAttack(e);
        FrostBite.onAttack(e);
        if (e.isCanceled()) return;
        AyeracoHorde.onAttack(e);
        if (e.isCanceled()) return;
        Scythe.onAttack(e);
        if (e.isCanceled()) return;
        ItemPetWhistle.Events.onHurt(e);
        if (e.isCanceled()) return;
        BossMinions.onAttack(e);
    }

    @SubscribeEvent
    public void attack(LivingAttackEvent e) {
        ArcaneSummons.onAttack(e);
        AnchorSummons.onAttack(e);
        PerkEffects.onAttack(e);
        if (e.isCanceled()) return;
        Satiety.onAttack(e);
        if (e.isCanceled()) return;
        CorruptedGear.onAttack(e);
        RangedRoles.onAttack(e);
        EnderGear.onAttack(e);
        if (e.isCanceled()) return;
        ProgressSpawns.onAttack(e);
        if (e.isCanceled()) return;
        ArmorSets.onAttack(e);
        if (e.isCanceled()) return;
        TrinketEffects.onAttack(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void attackLowest(LivingAttackEvent e) {
        Nightmare.onAttack(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void hurtHigh(LivingHurtEvent e) {
        ArcanaCombat.onHurtDealt(e);
        MeleeRoles.onHurt(e);
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent e) {
        EarlyWeapons.onHurt(e);
        AyeracoHorde.onHurt(e);
        ArcaneEffects.onHurtTaken(e);
        ArcaneEffects.onHurtDealt(e);
        PerkEffects.onHurt(e);
        BossTracker.onHurt(e);
        HomeArmor.onHurt(e);
        SetPerks.onHurt(e);
        WorldWeather.Events.onHurt(e);
        MortumBosses.onHurt(e);
        MortumArenaBosses.onHurt(e);
        RangedRoles.onHurt(e);
        EnderGear.onHurt(e);
        KingRace.onHurt(e);
        NetherArsenal.onHurt(e);
        BossDamage.onHurt(e);
        ColdMobs.onHurt(e);
        ArmorSets.onHurt(e);
        if (e.isCanceled()) return;
        IceikaCombat.onHurt(e);
        ColdHandler.onHurt(e);
        PetTraining.onOwnerHurt(e);
        PetTraining.onHurt(e);
        Bestiary.onHurt(e);
        TrinketEffects.onHurt(e);
        DreAchievements.Handler.onHurt(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void hurtLow(LivingHurtEvent e) {
        ArcanaCombat.onHurtTaken(e);
        ArcanePhases.onHurt(e);
        AquatoothEffects.onHurt(e);
        FrostBite.onHurt(e);
        SeaWeapons.onHurt(e);
        WatcherHunt.onHurt(e);
        ColorGear.onHurt(e);
        MerikForge.onHurt(e);
        RelicEffects.onHurt(e);
        VetheaCombat.onHurt(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void hurtLowest(LivingHurtEvent e) {
        EarlyWeapons.onVampire(e);
        Scythe.onHurt(e);
        SkythernWinds.onHurt(e);
        DreEnchants.onHurt(e);
        Easter.Events.onHurt(e);
        VetheaCombat.onBossHurt(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void deathHigh(LivingDeathEvent e) {
        EarlyWeapons.onDeath(e);
    }

    @SubscribeEvent
    public void death(LivingDeathEvent e) {
        ArcanaCombat.onDeath(e);
        AyeracoHorde.onDeath(e);
        BossTracker.onDeath(e);
        MortumAfterlife.onDeath(e);
        MiniBosses.onDeath(e);
        BossMinions.onDeath(e);
        ProgressSpawns.onDeath(e);
        Bestiary.onDeath(e);
        RelicEffects.onDeath(e);
        AnvilWork.Events.onDeath(e);
        WarGeneral.onDeath(e);
        VetheaFloors.onDeath(e);
        DreAchievements.Handler.onKill(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void deathLow(LivingDeathEvent e) {
        MiniBosses.onKill(e);
        TrinketEffects.onDeath(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void dropsHigh(LivingDropsEvent e) {
        HaliteDrops.onDrops(e);
    }

    @SubscribeEvent
    public void drops(LivingDropsEvent e) {
        ArcanaCombat.onDrops(e);
        AyeracoScales.onDrops(e);
        EarlyWeapons.onDrops(e);
        MortumArenaBosses.onDrops(e);
        RangedRoles.onDrops(e);
        TwilightDrops.onDrops(e);
        WholeGear.onDrops(e);
        BossLoot.onDrops(e);
        WorldGates.onDrops(e);
        JackOMan.onDrops(e);
        AccessorySources.onDrops(e);
        VetheaCombat.onDrops(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void dropsLowest(LivingDropsEvent e) {
        MortumAfterlife.onDrops(e);
        BossMinions.onDrops(e);
        ProgressSpawns.onDrops(e);
    }
}
