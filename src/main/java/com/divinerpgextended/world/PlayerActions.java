package com.divinerpgextended.world;

import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;

import com.divinerpgextended.arcana.FurnaceRoles;
import com.divinerpgextended.arcana.ItemPetCarrier;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.block.BlockJungleOre;
import com.divinerpgextended.block.DreamCrops;
import com.divinerpgextended.boss.BossArena;
import com.divinerpgextended.boss.ClockGuard;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.boss.TorchWards;
import com.divinerpgextended.boss.WorldGates;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.dummy.EntityTrainingDummy;
import com.divinerpgextended.fishing.ItemWormShovel;
import com.divinerpgextended.halite.HaliteDrops;
import com.divinerpgextended.item.ItemArcanePick;
import com.divinerpgextended.item.ItemIcePick;
import com.divinerpgextended.item.ItemLetheBucket;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.item.RecipeWandererDye;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.perk.AquatoothEffects;
import com.divinerpgextended.perk.CorruptedGear;
import com.divinerpgextended.perk.EarlyWeapons;
import com.divinerpgextended.perk.IceikaCombat;
import com.divinerpgextended.perk.MeleeRoles;
import com.divinerpgextended.perk.MiningTiers;
import com.divinerpgextended.perk.PerkEffects;
import com.divinerpgextended.perk.RangedRoles;
import com.divinerpgextended.perk.SmeltNoFortune;
import com.divinerpgextended.portal.PortalFrames;
import com.divinerpgextended.station.AltarLogic;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.NightmareHands;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.world.twilight.Campfire;
import com.divinerpgextended.world.twilight.TwilightCrafts;
import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.accessory.SocketGuard;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The add-on's rules for what a player does, in the order they apply: clicks on blocks and air, hits and clicks on entities, mining
 * speed, breaking and placing blocks with their drops, picking up and tossing items, using items, bows, buckets. Forge calls each
 * event by priority; within one priority the steps go top to bottom, and once a step cancels the event the rest is skipped (as the event
 * bus does, steps that also see cancelled events excepted).
 */
public class PlayerActions {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void interactHigh(PlayerInteractEvent e) {
        ItemPetWhistle.Events.onUseEgg(e);
        if (e.isCanceled()) return;
        BossArena.onInteract(e);
        if (e.isCanceled()) return;
        NightmareHands.onInteract(e);
    }

    @SubscribeEvent
    public void interact(PlayerInteractEvent e) {
        AnchorSummons.onInteract(e);
        LairSummons.onInteract(e);
        RangedRoles.onUse(e);
        RecipeWandererDye.Wash.onUse(e);
        if (e.isCanceled()) return;
        DreamCrops.Planting.onInteract(e);
        if (e.isCanceled()) return;
        Campfire.onInteract(e);
        if (e.isCanceled()) return;
        WorldGates.onInteract(e);
        if (e.isCanceled()) return;
        IceikaCombat.onClick(e);
        AltarLogic.Open.onInteract(e);
        if (e.isCanceled()) return;
        ClockGuard.onInteract(e);
        if (e.isCanceled()) return;
        DivineRPGExtended.proxy.interactClient(e); // client-only clicks (ClientProxy)
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void interactLowest(PlayerInteractEvent e) {
        EarlyWeapons.onUse(e);
        FurnaceRoles.onUse(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void attackEntityHighest(AttackEntityEvent e) {
        EarlyWeapons.onSwing(e); // also sees cancelled hits
        if (e.isCanceled()) return;
        // the next steps were HIGH: nothing else in the pack listens to AttackEntityEvent at HIGHEST or HIGH
        AquatoothEffects.onAttack(e);
        if (e.isCanceled()) return;
        ItemPetWhistle.Events.onAttack(e);
        if (e.isCanceled()) return;
        NightmareHands.onMelee(e);
    }

    @SubscribeEvent
    public void attackEntity(AttackEntityEvent e) {
        EntityTrainingDummy.Pickup.onAttack(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void attackEntityLowest(AttackEntityEvent e) {
        MeleeRoles.onSwing(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void interactEntityHighest(EntityInteractEvent e) {
        ItemPetCarrier.Handler.onInteract(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void interactEntityHigh(EntityInteractEvent e) {
        NightmareHands.onEntityInteract(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void breakSpeedHigh(PlayerEvent.BreakSpeed e) {
        ItemArcanePick.Handler.onSpeed(e);
    }

    @SubscribeEvent
    public void breakSpeed(PlayerEvent.BreakSpeed e) {
        PerkEffects.onBreakSpeed(e);
        MiningTiers.onSpeed(e);
        CorruptedGear.onSpeed(e);
        BlockJungleOre.Handler.onSpeed(e);
        ItemIcePick.Handler.onBreakSpeed(e);
        PetTraining.onBreakSpeed(e);
        Nightmare.onBreakSpeed(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void breakBlockHigh(BlockEvent.BreakEvent e) {
        NightmareHands.onBreak(e);
        if (e.isCanceled()) return;
        VetheaFloors.onBreak(e);
        if (e.isCanceled()) return;
        ItemArcanePick.Handler.onBreak(e);
    }

    @SubscribeEvent
    public void breakBlock(BlockEvent.BreakEvent e) {
        MiningTiers.onBreak(e);
        if (e.isCanceled()) return;
        SmeltNoFortune.onBreak(e);
        CorruptedGear.onBreak(e);
        MortumArenaBosses.onBreak(e);
        TorchWards.onBreak(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void breakBlockLowest(BlockEvent.BreakEvent e) {
        FurnaceRoles.onBreak(e);
    }

    @SubscribeEvent
    public void harvestDrops(BlockEvent.HarvestDropsEvent e) {
        PerkEffects.onHarvest(e);
        TwilightCrafts.RailDrops.onDrops(e);
        PortalFrames.Drops.onHarvest(e);
        ItemWormShovel.Handler.onDrops(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void harvestDropsLowest(BlockEvent.HarvestDropsEvent e) {
        ItemArcanePick.Handler.onDrops(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void placeBlockHigh(BlockEvent.PlaceEvent e) {
        VetheaFloors.onPlace(e);
    }

    @SubscribeEvent
    public void placeBlock(BlockEvent.PlaceEvent e) {
        TorchWards.onPlace(e);
        IceikaDecor.Events.onPlace(e);
    }

    @SubscribeEvent
    public void pickup(EntityItemPickupEvent e) {
        HaliteDrops.onPickup(e);
        if (e.isCanceled()) return;
        PetTraining.onPickup(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void pickupLow(EntityItemPickupEvent e) {
        EarlyWeapons.onPickup(e);
    }

    @SubscribeEvent
    public void useStart(PlayerUseItemEvent.Start e) {
        DreamCrops.Planting.onEat(e);
    }

    @SubscribeEvent
    public void useFinish(PlayerUseItemEvent.Finish e) {
        ColdHandler.onEat(e);
        Nightmare.onEaten(e);
    }

    @SubscribeEvent
    public void arrowNock(ArrowNockEvent e) {
        RangedRoles.onNock(e);
    }

    @SubscribeEvent
    public void arrowLoose(ArrowLooseEvent e) {
        MortumBosses.onLoose(e);
        if (e.isCanceled()) return;
        RangedRoles.onLoose(e);
    }

    @SubscribeEvent
    public void fillBucket(FillBucketEvent e) {
        ItemLetheBucket.Fill.onFill(e);
    }

    @SubscribeEvent
    public void useTick(PlayerUseItemEvent.Tick e) {
        EarlyWeapons.onBowTick(e);
    }

    @SubscribeEvent
    public void itemDestroyed(PlayerDestroyItemEvent e) {
        RangedRoles.onBreak(e);
    }

    @SubscribeEvent
    public void harvestCheck(PlayerEvent.HarvestCheck e) {
        BlockJungleOre.Handler.onHarvest(e);
    }

    @SubscribeEvent
    public void anvilUpdate(AnvilUpdateEvent e) {
        EarlyWeapons.onAnvil(e);
    }

    @SubscribeEvent
    public void anvilRepair(AnvilRepairEvent e) {
        SocketGuard.onAnvil(e);
    }

    /** On the FML bus (PlayerActions is registered on both). */
    @SubscribeEvent
    public void craft(cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent e) {
        SocketGuard.onCraft(e);
        DreAchievements.Handler.onCraft(e);
    }
}
