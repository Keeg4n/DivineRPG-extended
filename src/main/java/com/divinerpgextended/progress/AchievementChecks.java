package com.divinerpgextended.progress;

import net.divinerpg.entities.vanilla.EntityCrab;
import net.divinerpg.entities.vanilla.EntityKingCrab;
import net.divinerpg.libs.DivineRPGAchievements;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.arcana.ArcanaMerchant;
import com.divinerpgextended.arcana.WarGeneral;
import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.cold.ColdHandler;
import com.divinerpgextended.entity.EntityLairCrab;
import com.divinerpgextended.fishing.FishingEvents;
import com.divinerpgextended.magic.ArcanaReserve;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.registry.DreAchievements;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.wanderer.ArmorData;

import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * When the add-on achievements (registry/DreAchievements) are given: the crab, frostbite, the anvil, and on join and every 5 seconds
 * what the saved progress already shows.
 */
public final class AchievementChecks {

    private AchievementChecks() {}

    /** The achievement for killing this boss (null - none). */
    public static Achievement forBoss(Boss b) {
        switch (b) {
            case CARCINUS: return DreAchievements.carcinus;
            case SNOW_GLACON: return DreAchievements.snowGlacon;
            case LICH_KING: return DreAchievements.lichKing;
            case ANCIENT_ENTITY: return DreAchievements.ancientEntity;
            case WATCHER: return DreAchievements.watcher;
            case CADILLION_EDEN: return DreAchievements.eden;
            case CADILLION_WILDWOOD: return DreAchievements.wildwood;
            case CADILLION_APALACHIA: return DreAchievements.apalachia;
            case CADILLION_SKYTHERN: return DreAchievements.skythern;
            case TWILIGHT_DEMON: return DreAchievements.twilightDemon;
            case KAROT: return DreAchievements.karot;
            default: return null;
        }
    }

    public static void onKill(LivingDeathEvent e) {
        if (!(e.source.getEntity() instanceof EntityPlayer)) return;
        if (e.entityLiving instanceof EntityCrab || e.entityLiving instanceof EntityKingCrab || e.entityLiving instanceof EntityLairCrab) {
            DreAchievements.give((EntityPlayer) e.source.getEntity(), DreAchievements.crab);
        }
    }

    /** Numbed: frostbite from the cold of Iceika. */
    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving instanceof EntityPlayer && e.source == ColdHandler.FROSTBITE) {
            DreAchievements.give((EntityPlayer) e.entityLiving, DreAchievements.frostbite);
        }
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        check(e.player);
    }

    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && !e.player.worldObj.isRemote && e.player.ticksExisted % 100 == 0) check(e.player);
    }

    /** Everything that can be learned from the saved progress. */
    private static void check(EntityPlayer p) {
        for (Boss b : Boss.values()) if (BossProgress.has(p, b)) DreAchievements.give(p, forBoss(b));
        if (Realm.ARCANA.is(p.dimension)) DreAchievements.give(p, DivineRPGAchievements.whatLiesWithin);
        if (FishingEvents.quests(p) >= 1) DreAchievements.give(p, DreAchievements.fishQuest);
        if (FishingEvents.quests(p) >= 10) DreAchievements.give(p, DreAchievements.goldenRod);
        if (ArcanaMerchant.metMask(p) != 0) DreAchievements.give(p, DreAchievements.memoryCrystal);
        if (WarGeneral.statueCount(p) >= 1) DreAchievements.give(p, DreAchievements.hallOfFame);
        if (WarGeneral.ordersDone(p) >= 3) DreAchievements.give(p, DreAchievements.corporal);
        if (ArcanaReserve.tasks(p) >= 1) DreAchievements.give(p, DreAchievements.research);
        if (Accessories.unlocked(p) >= Accessories.SIZE) DreAchievements.give(p, DreAchievements.allSlots);
        if (p.inventory.hasItem(ModItems.rimeIngot)) DreAchievements.give(p, DreAchievements.rime);
        int tier = ArmorData.equippedTier(p);
        if (tier >= 2) DreAchievements.give(p, DreAchievements.temper);
        for (ItemStack s : p.inventory.armorInventory) {
            if (s != null && !ArmorData.perks(s).isEmpty()) DreAchievements.give(p, DreAchievements.perk);
        }
    }

    public static void onCraft(PlayerEvent.ItemCraftedEvent e) {
        if (e.crafting != null && e.crafting.getItem() == Item.getItemFromBlock(ModBlocks.wandererAnvil)) {
            DreAchievements.give(e.player, DreAchievements.anvil);
        }
    }
}
