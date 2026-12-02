package com.divinerpgextended.rules;

import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.accessory.SocketGuard;
import com.divinerpgextended.arcana.DivineMerchants;
import com.divinerpgextended.arcana.FurnaceRoles;
import com.divinerpgextended.arcana.ItemPetCarrier;
import com.divinerpgextended.arcana.PetTraining;
import com.divinerpgextended.block.DreamCrops;
import com.divinerpgextended.boss.BossArena;
import com.divinerpgextended.boss.ClockGuard;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.boss.MortumArenaBosses;
import com.divinerpgextended.boss.MortumBosses;
import com.divinerpgextended.claims.TeleportGuard;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.core.EntityClicks;
import com.divinerpgextended.core.Steps;
import com.divinerpgextended.dummy.EntityTrainingDummy;
import com.divinerpgextended.fishing.ItemWormShovel;
import com.divinerpgextended.gear.ArmorSets;
import com.divinerpgextended.gear.CorruptedGear;
import com.divinerpgextended.gear.IceikaCombat;
import com.divinerpgextended.gear.OverHealth;
import com.divinerpgextended.halite.HaliteDrops;
import com.divinerpgextended.item.ItemArcanePick;
import com.divinerpgextended.item.ItemIcePick;
import com.divinerpgextended.item.ItemLetheBucket;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaRules;
import com.divinerpgextended.mining.MiningTiers;
import com.divinerpgextended.mining.SmeltNoFortune;
import com.divinerpgextended.portal.PortalFrames;
import com.divinerpgextended.progress.WorldGates;
import com.divinerpgextended.ranged.AmmoShots;
import com.divinerpgextended.ranged.NetherArsenal;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.ranged.ThrowStack;
import com.divinerpgextended.station.AltarLogic;
import com.divinerpgextended.vethea.DiskThrow;
import com.divinerpgextended.vethea.Infusion;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.vethea.NightmareHands;
import com.divinerpgextended.vethea.VetheaFloors;
import com.divinerpgextended.wanderer.PerkEffects;
import com.divinerpgextended.wanderer.RecipeWandererDye;
import com.divinerpgextended.weapon.AquatoothEffects;
import com.divinerpgextended.weapon.EarlyWeapons;
import com.divinerpgextended.weapon.MeleeRoles;
import com.divinerpgextended.weapon.WeaponLightning;
import com.divinerpgextended.world.IceikaDecor;
import com.divinerpgextended.world.TorchWards;
import com.divinerpgextended.world.twilight.Campfire;
import com.divinerpgextended.world.twilight.SeaWeapons;
import com.divinerpgextended.world.twilight.TwilightCrafts;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The add-on's rules for what a player does, in the order they apply: clicks on blocks and air, hits and clicks on entities, mining
 * speed, breaking and placing blocks with their drops, picking up and tossing items, using items, bows, buckets. Forge calls each
 * event by priority; within one priority the steps go top to bottom, and once a step cancels the event the rest is skipped (as the event
 * bus does, {@link Steps#run}; steps that also see cancelled events are called before it).
 */
public class PlayerActions {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void interactHigh(PlayerInteractEvent e) {
        Steps.run(e,
            EntityClicks::onUse, // client: no use of the held item after an entity click the add-on answered
            ItemPetWhistle.Events::onUseEgg,
            BossArena::onInteract,
            NightmareHands::onInteract);
    }

    @SubscribeEvent
    public void interact(PlayerInteractEvent e) {
        Steps.run(e,
            AnchorSummons::onInteract,
            LairSummons::onInteract,
            RangedRoles::onUse,
            RecipeWandererDye.Wash::onUse,
            DreamCrops.Planting::onInteract,
            Campfire::onInteract,
            WorldGates::onInteract,
            IceikaCombat::onClick,
            AltarLogic.Open::onInteract,
            Infusion.Open::onInteract,
            ClockGuard::onInteract,
            DivineRPGExtended.proxy::interactClient); // client-only clicks (ClientProxy)
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void interactLowest(PlayerInteractEvent e) {
        Steps.run(e,
            EarlyWeapons::onUse,
            FurnaceRoles::onUse,
            // DivineRPG items used by the add-on's rules, last, once every other rule has had its say: a refusal first, then the uses
            // the add-on performs itself (Divine's use denied on the server; the client cannot deny and is set to show the server's result)
            TeleportGuard::onItemUse,
            AmmoShots::onUse,
            NetherArsenal::onMusicUse,
            ThrowStack::onUse,
            DiskThrow::onUse,
            WeaponLightning::onUse,
            SeaWeapons::onAttractorUse,
            ArcanaRules::onPotionUse);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void attackEntityHighest(AttackEntityEvent e) {
        EarlyWeapons.onSwing(e); // also sees cancelled hits
        Steps.run(e,
            // the next steps were HIGH: nothing else in the pack listens to AttackEntityEvent at HIGHEST or HIGH
            AquatoothEffects::onAttack,
            ItemPetWhistle.Events::onAttack,
            NightmareHands::onMelee,
            EntityTrainingDummy.Pickup::onAttack); // was NORMAL, the only step there; no other mod's listener sits between
    }


    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void attackEntityLowest(AttackEntityEvent e) {
        Steps.run(e,
            MeleeRoles::onSwing,
            WeaponLightning::onAttack); // right before the weapon's own hit effect
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void interactEntityHighest(EntityInteractEvent e) {
        Steps.run(e, ItemPetCarrier.Handler::onInteract);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void interactEntityHigh(EntityInteractEvent e) {
        Steps.run(e, NightmareHands::onEntityInteract);
    }

    /** What is left of the click after every other listener is the entity's own interact: the add-on's answers in its place. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void interactEntityLowest(EntityInteractEvent e) {
        Steps.run(e,
            DivineMerchants::onInteract,
            OverHealth::onFeed);
    }

    /** Set jump boosts at the priority of Divine's EventArmorFullSet.onJump, which ArmorSets took off the bus. */
    @SubscribeEvent
    public void jump(LivingJumpEvent e) {
        ArmorSets.onJump(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void breakSpeedHigh(PlayerEvent.BreakSpeed e) {
        Steps.run(e, ItemArcanePick.Handler::onSpeed);
    }

    @SubscribeEvent
    public void breakSpeed(PlayerEvent.BreakSpeed e) {
        Steps.run(e,
            PerkEffects::onBreakSpeed,
            MiningTiers::onSpeed,
            CorruptedGear::onSpeed,
            ItemIcePick.Handler::onBreakSpeed,
            PetTraining::onBreakSpeed,
            Nightmare::onBreakSpeed);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void breakBlockHigh(BlockEvent.BreakEvent e) {
        Steps.run(e,
            NightmareHands::onBreak,
            VetheaFloors::onBreak,
            ItemArcanePick.Handler::onBreak);
    }

    @SubscribeEvent
    public void breakBlock(BlockEvent.BreakEvent e) {
        Steps.run(e,
            MiningTiers::onBreak,
            SmeltNoFortune::onBreak,
            CorruptedGear::onBreak,
            MortumArenaBosses::onBreak,
            TorchWards::onBreak);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void breakBlockLowest(BlockEvent.BreakEvent e) {
        Steps.run(e, FurnaceRoles::onBreak);
    }

    @SubscribeEvent
    public void harvestDrops(BlockEvent.HarvestDropsEvent e) {
        ArmorSets.onHarvest(e); // first, where Divine's EventArmorFullSet.onBlockDrops ran (registered before the add-on)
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
        Steps.run(e, VetheaFloors::onPlace);
    }

    @SubscribeEvent
    public void placeBlock(BlockEvent.PlaceEvent e) {
        Steps.run(e,
            TorchWards::onPlace,
            IceikaDecor.Events::onPlace,
            FurnaceRoles::onPlace);
    }

    @SubscribeEvent
    public void pickup(EntityItemPickupEvent e) {
        Steps.run(e,
            HaliteDrops::onPickup,
            PetTraining::onPickup);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void pickupLow(EntityItemPickupEvent e) {
        Steps.run(e, EarlyWeapons::onPickup);
    }

    @SubscribeEvent
    public void useStart(PlayerUseItemEvent.Start e) {
        Steps.run(e, DreamCrops.Planting::onEat);
    }

    @SubscribeEvent
    public void useFinish(PlayerUseItemEvent.Finish e) {
        ColdHandler.onEat(e);
        Nightmare.onEaten(e);
        ArcanaRules.onPotionDrunk(e);
    }

    @SubscribeEvent
    public void arrowNock(ArrowNockEvent e) {
        Steps.run(e,
            RangedRoles::onNock,
            AmmoShots::onNock);
    }

    @SubscribeEvent
    public void arrowLoose(ArrowLooseEvent e) {
        Steps.run(e,
            MortumBosses::onLoose,
            RangedRoles::onLoose,
            AmmoShots::onLoose);
    }

    @SubscribeEvent
    public void fillBucket(FillBucketEvent e) {
        Steps.run(e, ItemLetheBucket.Fill::onFill);
    }

    @SubscribeEvent
    public void useTick(PlayerUseItemEvent.Tick e) {
        Steps.run(e, EarlyWeapons::onBowTick);
    }

    @SubscribeEvent
    public void itemDestroyed(PlayerDestroyItemEvent e) {
        RangedRoles.onBreak(e);
    }


    @SubscribeEvent
    public void anvilUpdate(AnvilUpdateEvent e) {
        Steps.run(e, EarlyWeapons::onAnvil);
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
