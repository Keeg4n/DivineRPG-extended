package com.divinerpgextended.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.core.Config;
import com.divinerpgextended.core.Trace;
import com.divinerpgextended.wanderer.ArmorData;


/**
 * Tiered boss damage depends on the player's armor: in armor of the required tier (or better) the fight is fair, and for each
 * tier below the damage is multiplied by underTierMultiplier. Applied before the armor calculation.
 */
public class BossDamage {

    /** Armor tier required against the boss, or -1 if the boss is not tiered. */
    public static int requiredTier(Boss boss) {
        if (boss == null) return -1;
        if (boss.grove != null) return Config.cadillionRequiredTier[Math.min(boss.grove.meta, Config.cadillionRequiredTier.length - 1)];
        // Karot is a mirror: his strength is set by the player's gear, not by the armor tier
        return boss == Boss.TWILIGHT_DEMON ? Config.twilightDemonRequiredTier : -1;
    }

    /** Raw damage of the Great Cadillion: so that in armor of the required tier a hit takes off cadillionHit health. */
    public static float cadillionRawDamage(int variant) {
        int v = Math.min(variant, Config.cadillionHit.length - 1);
        int req = Config.cadillionRequiredTier[Math.min(variant, Config.cadillionRequiredTier.length - 1)];
        double reduction = Config.fullReduction(req) / 100.0;
        return (float) (Config.cadillionHit[v] / Math.max(0.05, 1.0 - reduction));
    }

    public static void onHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || Config.underTierMultiplier <= 1.0) return;
        Entity attacker = event.source.getEntity();
        if (attacker == null) return;
        int req = requiredTier(Boss.of(attacker));
        if (req < 0) return;
        int have = ArmorData.effectiveTier((EntityPlayer) event.entityLiving);
        if (have >= req) return;
        event.ammount *= (float) Math.pow(Config.underTierMultiplier, req - have);
        if (Trace.on(event.entityLiving)) Trace.note(event.entityLiving, "Armor of tier " + have + " is below the required " + req + ": boss damage x" + Math.pow(Config.underTierMultiplier, req - have));
    }
}
