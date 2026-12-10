package com.divinerpgextended.rules;

import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.registry.DreAchievements;
import com.divinerpgextended.arcana.MerikForge;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.arcana.WarGeneral;
import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.AyeracoScales;
import com.divinerpgextended.boss.BossDamage;
import com.divinerpgextended.boss.BossLoot;
import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.KingRace;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.cold.ColdMobs;
import com.divinerpgextended.core.Steps;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.entity.mini.MiniBosses;
import com.divinerpgextended.gear.ArmorSets;
import com.divinerpgextended.gear.ColorGear;
import com.divinerpgextended.gear.CorruptedGear;
import com.divinerpgextended.gear.HomeArmor;
import com.divinerpgextended.gear.IceikaCombat;
import com.divinerpgextended.gear.SetPerks;
import com.divinerpgextended.gear.WholeGear;
import com.divinerpgextended.halite.HaliteDrops;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcaneEffects;
import com.divinerpgextended.magic.ArcanePhases;
import com.divinerpgextended.magic.ArcaneSummons;
import com.divinerpgextended.progress.BossTracker;
import com.divinerpgextended.progress.ProgressSpawns;
import com.divinerpgextended.progress.WorldGates;
import com.divinerpgextended.ranged.NetherArsenal;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.station.AnvilWork;
import com.divinerpgextended.trinket.AccessorySources;
import com.divinerpgextended.trinket.JackOMan;
import com.divinerpgextended.trinket.TrinketEffects;
import com.divinerpgextended.vethea.HiveSwarm;
import com.divinerpgextended.vethea.LunaFight;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.VetheaCombat;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.wanderer.PerkEffects;
import com.divinerpgextended.wanderer.Satiety;
import com.divinerpgextended.weapon.AquatoothEffects;
import com.divinerpgextended.weapon.DreEnchants;
import com.divinerpgextended.weapon.EarlyWeapons;
import com.divinerpgextended.weapon.EnderGear;
import com.divinerpgextended.weapon.FrostBite;
import com.divinerpgextended.weapon.MeleeRoles;
import com.divinerpgextended.weapon.RelicEffects;
import com.divinerpgextended.weapon.Scythe;
import com.divinerpgextended.world.twilight.MortumAfterlife;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.SkythernWinds;
import com.divinerpgextended.world.twilight.TwilightDrops;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Every combat rule of the add-on in one place, in the order they apply: a hit (attack - before armor, the hit can still be refused),
 * damage (hurt - the amount is final after it), death and drops. Forge calls these four events by priority; within one priority the
 * steps go top to bottom, and once a step cancels the event the rest of it is skipped (as the event bus does; {@link Steps#run}). The
 * rules themselves live with their subjects (bosses, weapons, armor, trinkets); hit logging for /dre debug wraps all of this
 * (DebugEvents).
 */
public class Combat {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void attackHigh(LivingAttackEvent e) {
        Steps.run(e,
            MortumArenaBosses::onAttack, // the hit rules of Divine bosses come first: they refuse a hit before anything counts it
            MortumBosses::onAttack,
            ArcanePhases::onAttack,
            HiveSwarm::onAttack,
            LunaFight::onAttack,
            WatcherHunt::onAttack,
            ArcanaCombat::onAttack,
            FrostBite::onAttack,
            AyeracoHorde::onAttack,
            Scythe::onAttack,
            ItemPetWhistle.Events::onHurt,
            BossMinions::onAttack);
    }

    @SubscribeEvent
    public void attack(LivingAttackEvent e) {
        Steps.run(e,
            ArcaneSummons::onAttack,
            AnchorSummons::onAttack,
            PerkEffects::onAttack,
            Satiety::onAttack,
            CorruptedGear::onAttack,
            RangedRoles::onAttack,
            EnderGear::onAttack,
            ProgressSpawns::onAttack,
            ArmorSets::onAttack,
            TrinketEffects::onAttack);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void attackLowest(LivingAttackEvent e) {
        Steps.run(e, Nightmare::onAttack);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void hurtHigh(LivingHurtEvent e) {
        Steps.run(e,
            ArcanaCombat::onHurtDealt,
            MeleeRoles::onHurt);
    }

    @SubscribeEvent
    public void hurt(LivingHurtEvent e) {
        Steps.run(e,
            EarlyWeapons::onHurt,
            AyeracoHorde::onHurt,
            ArcaneEffects::onHurtTaken,
            ArcaneEffects::onHurtDealt,
            PerkEffects::onHurt,
            BossTracker::onHurt,
            HomeArmor::onHurt,
            SetPerks::onHurt,
            WorldWeather.Events::onHurt,
            MortumBosses::onHurt,
            MortumArenaBosses::onHurt,
            RangedRoles::onHurt,
            EnderGear::onHurt,
            KingRace::onHurt,
            NetherArsenal::onHurt,
            BossDamage::onHurt,
            ColdMobs::onHurt,
            ArmorSets::onHurt,
            IceikaCombat::onHurt,
            ColdHandler::onHurt,
            PetTraining::onOwnerHurt,
            PetTraining::onHurt,
            Bestiary::onHurt,
            TrinketEffects::onHurt,
            DreAchievements.Handler::onHurt);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void hurtLow(LivingHurtEvent e) {
        Steps.run(e,
            ArcanaCombat::onHurtTaken,
            ArcanePhases::onHurt,
            AquatoothEffects::onHurt,
            FrostBite::onHurt,
            SeaWeapons::onHurt,
            WatcherHunt::onHurt,
            ColorGear::onHurt,
            MerikForge::onHurt,
            RelicEffects::onHurt,
            VetheaCombat::onHurt);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void hurtLowest(LivingHurtEvent e) {
        Steps.run(e,
            EarlyWeapons::onVampire,
            Scythe::onHurt,
            SkythernWinds::onHurt,
            DreEnchants::onHurt,
            Easter.Events::onHurt,
            VetheaCombat::onBossHurt);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void deathHigh(LivingDeathEvent e) {
        Steps.run(e, EarlyWeapons::onDeath);
    }

    @SubscribeEvent
    public void death(LivingDeathEvent e) {
        Steps.run(e,
            ArcanaCombat::onDeath,
            AyeracoHorde::onDeath,
            BossTracker::onDeath,
            MortumAfterlife::onDeath,
            MiniBosses::onDeath,
            BossMinions::onDeath,
            ProgressSpawns::onDeath,
            Bestiary::onDeath,
            RelicEffects::onDeath,
            AnvilWork.Events::onDeath,
            WarGeneral::onDeath,
            VetheaFloors::onDeath,
            DreAchievements.Handler::onKill,
            MortumArenaBosses::onDeath,
            HiveSwarm::onDeath,
            LunaFight::onDeath);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void deathLow(LivingDeathEvent e) {
        Steps.run(e,
            MiniBosses::onKill,
            TrinketEffects::onDeath);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void dropsHigh(LivingDropsEvent e) {
        Steps.run(e,
            MortumBosses::onDrops, // trophies join the drops first, as Divine's dropFewItems would put them
            HaliteDrops::onDrops);
    }

    @SubscribeEvent
    public void drops(LivingDropsEvent e) {
        Steps.run(e,
            ArcanaCombat::onDrops,
            AyeracoScales::onDrops,
            EarlyWeapons::onDrops,
            MortumArenaBosses::onDrops,
            RangedRoles::onDrops,
            TwilightDrops::onDrops,
            WholeGear::onDrops,
            BossLoot::onDrops,
            WorldGates::onDrops,
            JackOMan::onDrops,
            AccessorySources::onDrops,
            VetheaCombat::onDrops);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void dropsLowest(LivingDropsEvent e) {
        Steps.run(e,
            MortumAfterlife::onDrops,
            BossMinions::onDrops,
            ProgressSpawns::onDrops);
    }
}
