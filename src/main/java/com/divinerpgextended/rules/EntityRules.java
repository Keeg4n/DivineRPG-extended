package com.divinerpgextended.rules;

import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.ExplosionEvent;

import com.divinerpgextended.arcana.ArcanaMerchants;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.boss.AltarGuard;
import com.divinerpgextended.boss.ArenaCalm;
import com.divinerpgextended.boss.AyeracoHorde;
import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.KingRace;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.boss.WatcherHunt;
import com.divinerpgextended.core.Steps;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.fishing.FishingEvents;
import com.divinerpgextended.fishing.GoldenHearts;
import com.divinerpgextended.gear.HomeArmor;
import com.divinerpgextended.gear.IceikaCombat;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.magic.ArcaneEffects;
import com.divinerpgextended.magic.ArcaneSummons;
import com.divinerpgextended.mining.SmeltNoFortune;
import com.divinerpgextended.progress.ProgressSpawns;
import com.divinerpgextended.ranged.ArrowCleanup;
import com.divinerpgextended.ranged.HomingArrows;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.trinket.TrinketEffects;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.VetheaCombat;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.wanderer.PerkEffects;
import com.divinerpgextended.weapon.EarlyWeapons;
import com.divinerpgextended.weapon.EnderGear;
import com.divinerpgextended.weapon.Scythe;
import com.divinerpgextended.world.DivineSpawns;
import com.divinerpgextended.world.LairDomes;
import com.divinerpgextended.world.TorchWards;
import com.divinerpgextended.world.WorldGenOuterLairs;
import com.divinerpgextended.world.WorldGenThrone;
import com.divinerpgextended.world.twilight.MortumWorld;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.WorldWeather;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The add-on's rules for entities in the world, in the order they apply: an entity joins the world, a mob may spawn, picks a target,
 * falls, heals, is struck by lightning, an explosion goes off. Forge calls each event by priority; within one priority the steps go top
 * to bottom, and once a step cancels the event the rest is skipped (as the event bus does, {@link Steps#run}). Combat is in Combat,
 * timed rules in Ticks.
 */
public class EntityRules {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void joinHighest(EntityJoinWorldEvent e) {
        Steps.run(e, ArcaneSummons::onJoin);
    }

    @SubscribeEvent
    public void join(EntityJoinWorldEvent e) {
        Steps.run(e,
            MortumArenaBosses::onJoin, // Divine projectiles and spawns that the add-on's boss fights replace never join
            MortumBosses::onJoin,
            KingRace::onJoin,
            ArcanaCombat::onJoin,
            ArrowCleanup::onJoin,
            EarlyWeapons::onJoin,
            AyeracoHorde::onJoin,
            AltarGuard::onJoin,
            ArcaneEffects::onArrow,
            Scythe::onJoin,
            LairSummons::onJoin,
            SmeltNoFortune::onJoin,
            WorldWeather.Events::onJoin,
            SeaWeapons::onJoin,
            RangedRoles::onArrow,
            RangedRoles::onFrostArcher,
            RangedRoles::onJoin,
            EnderGear::onJoin,
            BossMinions::onJoin,
            HomingArrows::onJoin,
            FishingEvents::onJoin,
            PetTraining::onItemJoin,
            PetTraining::onJoin,
            TrinketEffects::onArrow,
            GoldenHearts::onJoin);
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
        Steps.run(e,
            PerkEffects::onFall,
            HomeArmor::onFall,
            VetheaFloors::onFall);
    }

    @SubscribeEvent
    public void heal(LivingHealEvent e) {
        Steps.run(e, EarlyWeapons::onHeal);
    }

    @SubscribeEvent
    public void lightning(EntityStruckByLightningEvent e) {
        Steps.run(e,
            ArcanaCombat::onLightning,
            Easter.Events::onLightning,
            EarlyWeapons::onStruck); // was LOW: nothing else in the pack listens to lightning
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
        Steps.run(e, EnderGear::onTeleport);
    }
}
