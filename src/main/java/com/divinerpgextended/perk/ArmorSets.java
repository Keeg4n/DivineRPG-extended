package com.divinerpgextended.perk;

import net.divinerpg.utils.Util;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.vethea.Nightmare;


/**
 * Properties of Divine full sets - the same numbers as in EventArmorFullSet, but armor is read from the right player right in
 * the handler and only on the server (DivineRPG's own hurt and attack set handlers are removed from EventArmorFullSet).
 * <p>
 * In Vethea, sets not from Vethea give nothing (nightmare in reverse). Explosion protection (Bedrock, Ender) - only for those who defeated
 * the Watcher: his fight is about explosions, and the reward for it must not cancel them in advance.
 */
public class ArmorSets {

    private static void note(Entity e, String s) {
        com.divinerpgextended.debug.Debug.note(e, s);
    }

    /** Protection of a Vethea set (chestplate, leggings, boots worn): helmet - against melee, mask - against arrows, hood - against magic. */
    private static boolean vetheaGuard(EntityPlayer p, DivineSet set, DamageSource s) {
        if (!Gear.wearsBody(p, set)) return false;
        int head = Gear.head(p, set);
        boolean proj = s.isProjectile(), magic = s.isMagicDamage();
        return head == 0 && !proj && !magic || head == 1 && proj && !magic || head == 2 && magic;
    }

    // ---------------- Protection: player is attacked ----------------

    public static void onAttack(LivingAttackEvent e) {
        if (!(e.entityLiving instanceof EntityPlayer) || e.entityLiving.worldObj.isRemote) return;
        EntityPlayer p = (EntityPlayer) e.entityLiving;
        if (Nightmare.active(p)) return; // there are no Vethea sets among these
        DamageSource s = e.source;
        if ((Gear.wears(p, DivineSet.AQUASTRIVE) || Gear.wears(p, DivineSet.KRAKEN))
            && s == DamageSource.drown) {
            e.setCanceled(true);
            note(p, "Kraken or Aquastrive armor: no drowning");
        }
        else if (Gear.wears(p, DivineSet.APALACHIA)
            && (s == DamageSource.cactus || s == DamageSource.fallingBlock || s == DamageSource.anvil || s == DamageSource.inWall
                || s == Util.trapSource)) {
            e.setCanceled(true);
            note(p, "Apalachia set: cactus, traps and blocks do not hurt");
        }
        else if (Gear.wears(p, DivineSet.WITHER_REAPER) && s == DamageSource.wither) {
            e.setCanceled(true);
            note(p, "Wither Reaper set: wither does not hurt");
        }
        else if (Gear.wears(p, DivineSet.JUNGLE) && s == DamageSource.magic && p.isPotionActive(net.minecraft.potion.Potion.poison) && e.ammount <= 1.0F) {
            // only the poison tick (1 damage with poison): the harming potion and foreign magic work as usual
            e.setCanceled(true);
            note(p, "Jungle set: poison does not hurt");
        }
    }

    // ---------------- Damage: victim's protection and attacker's bonus ----------------

    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        if (e.entityLiving instanceof EntityPlayer) defend(e, (EntityPlayer) e.entityLiving);
        if (e.isCanceled()) return;
        Entity src = e.source.getEntity();
        if (src instanceof EntityPlayer) attack(e, (EntityPlayer) src);
    }

    private static void defend(LivingHurtEvent e, EntityPlayer p) {
        DamageSource s = e.source;
        boolean dream = Nightmare.active(p);
        if (!dream) {
            boolean blastProof = com.divinerpgextended.boss.BossProgress.has(p, com.divinerpgextended.boss.Boss.WATCHER); // explosion protection - after the Watcher
            if (Gear.wears(p, DivineSet.BEDROCK) && s.isExplosion() && blastProof) {
                e.setCanceled(true);
                note(p, "Bedrock set: explosion does not hurt");
                return;
            }
            if (Gear.wears(p, DivineSet.ENDER) // colors may be mixed
                && s.isExplosion() && blastProof) {
                e.setCanceled(true);
                note(p, "Ender set: explosion does not hurt");
                return;
            }
            if (Gear.wears(p, DivineSet.ARLEMITE) && (s.isProjectile() || "thrown".equals(s.damageType))) {
            e.ammount *= 0.3F;
            note(p, "Arlemite set: arrows x0.3");
        }
            if (Gear.wears(p, DivineSet.RUPEE) // colors may be mixed
                && "mob".equals(s.damageType) && !s.isProjectile()) {
            e.ammount *= 0.3F;
            note(p, "Rupee set: mob hits x0.3");
        }
            if (Gear.wears(p, DivineSet.SANTA)
                && p.worldObj.provider.dimensionId == ConfigurationHelper.iceika) {
            e.ammount *= 0.2F;
            note(p, "Santa set in Iceika: x0.2");
        }
        }
        // Vethea sets: the helmet, mask or hood decides what it protects against
        if (vetheaGuard(p, DivineSet.DEGRADED, s)) {
            e.ammount *= 0.82F;
            note(p, "Degraded set: x0.82");
        }
        if (vetheaGuard(p, DivineSet.FINISHED, s)) {
            e.ammount *= 0.773F;
            note(p, "Finished set: x0.773");
        }
        if (vetheaGuard(p, DivineSet.GLISTENING, s)) {
            e.ammount *= 0.7F;
            note(p, "Glistening set: x0.7");
        }
        if (vetheaGuard(p, DivineSet.DEMONIZED, s)) {
            e.ammount *= 0.625F;
            note(p, "Demonized set: x0.625");
        }
        if (vetheaGuard(p, DivineSet.TORMENTED, s)) {
            e.ammount *= 0.348F;
            note(p, "Tormented set: x0.348");
        }
    }

    private static void attack(LivingHurtEvent e, EntityPlayer p) {
        DamageSource s = e.source;
        boolean melee = !s.isProjectile() && !s.isMagicDamage() && !com.divinerpgextended.magic.ArcanaCombat.arcaneHit(s), dream = Nightmare.active(p);
        if (!dream) {
            if (melee && Gear.wears(p, DivineSet.SANTA)
                && e.entityLiving.worldObj.provider.dimensionId == ConfigurationHelper.iceika) {
            e.ammount += 6.0F;
            note(p, "Santa set in Iceika: +6");
        }
            if (melee && Gear.wears(p, DivineSet.HALITE)) {
            e.ammount += 16.0F;
            note(p, "Halite set: +16");
        }
            if (melee && Gear.wears(p, DivineSet.DIVINE)) {
            float bonus = PerkEffects.divineMelee(e.entityLiving);
            e.ammount += bonus;
            note(p, "Divine set: +" + bonus);
        }
            if (s.isProjectile() && Gear.wears(p, DivineSet.CORRUPTED)) {
            e.ammount *= 1.2F;
            note(p, "Corrupted set: shooting x1.2");
        }
        }
        if (melee && Gear.wears(p, DivineSet.GLISTENING))
        {
            e.ammount += 3.0F;
            note(p, "Glistening set: +3");
        }
        if (melee && Gear.wears(p, DivineSet.DEMONIZED)) {
            e.ammount += 6.0F;
            note(p, "Demonized set: +6");
        }
        if (melee && Gear.wears(p, DivineSet.TORMENTED))
        {
            e.ammount += 9.0F;
            note(p, "Tormented set: +9");
        }
    }
}
