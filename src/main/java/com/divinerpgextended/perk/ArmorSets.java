package com.divinerpgextended.perk;

import java.util.List;
import java.util.Locale;

import net.divinerpg.blocks.base.BlockMod;
import net.divinerpg.utils.Util;
import net.divinerpg.utils.events.EventArmorFullSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.core.EventHub;
import com.divinerpgextended.core.Trace;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.progress.BossProgress;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.vethea.Nightmare;
import com.divinerpgextended.world.twilight.SkythernWinds;


/**
 * Properties of Divine full sets - the numbers of DivineRPG's EventArmorFullSet, but armor is read from the right player right in
 * the step. DivineRPG's own handler is taken off the event bus at startup ({@link #replaceDivine}), so these steps are the only set
 * bonuses: hurt and attack (server), the jump (on the side that moves the player) and the Eden ore drops (server).
 * <p>
 * In Vethea, sets not from Vethea give nothing on hurt and attack (nightmare in reverse). Explosion protection (Bedrock, Ender) - only for
 * those who defeated the Watcher: his fight is about explosions, and the reward for it must not cancel them in advance. The Jungle set
 * spares only the poison tick, the Divine set's melee bonus grows with the target ({@link PerkEffects#divineMelee}), arcane hits are not
 * melee. The jump boosts and the Eden drops are Divine's as they are, except the Skythern set, which floats instead ({@link SkythernWinds}).
 */
public class ArmorSets {

    /** Divine's set numbers (EventArmorFullSet), kept by the add-on. */
    static final float ARLEMITE_SHOTS = 0.3F, RUPEE_MOBS = 0.3F, SANTA_ICEIKA = 0.2F, CORRUPTED_SHOTS = 1.2F, SANTA_MELEE = 6.0F,
        HALITE_MELEE = 16.0F;
    /** Divine's jump boosts (EventArmorFullSet.onJump): upward speed added to the jump. */
    static final double DIVINE_JUMP = 0.2, SKYTHERN_JUMP = 0.5;
    /** Divine's Eden set: copies of the first drop added to a twilight ore mined without silk touch (EventArmorFullSet.onBlockDrops). */
    static final int EDEN_ORE_EXTRA = 3;
    /** Which head of a Vethea set the hood is ({@link Gear#head}). */
    private static final int HOOD = 2;

    /** DivineRPG's set handler is off the bus and these steps apply the set bonuses; false - it could not be taken off, they stand down. */
    private static boolean replaced;

    /** The Vethea sets: protection by the head worn, the melee bonus with the helmet and the jump with the hood (Divine's numbers). */
    enum Vethean {
        DEGRADED(DivineSet.DEGRADED, 0.82F, 0, 0), FINISHED(DivineSet.FINISHED, 0.773F, 0, 0), GLISTENING(DivineSet.GLISTENING, 0.7F, 3, 0.2),
        DEMONIZED(DivineSet.DEMONIZED, 0.625F, 6, 0.3), TORMENTED(DivineSet.TORMENTED, 0.348F, 9, 0.4);

        final DivineSet set;
        /** Damage taken x guard against what the head worn protects from. */
        final float guard;
        /** Melee damage dealt + melee with the full set (the helmet as the head). */
        final float melee;
        /** Jump + hoodJump with the set and its hood. */
        final double hoodJump;

        Vethean(DivineSet set, float guard, float melee, double hoodJump) {
            this.set = set;
            this.guard = guard;
            this.melee = melee;
            this.hoodJump = hoodJump;
        }

        /** Chestplate, leggings, boots worn: the helmet protects against melee, the mask against arrows, the hood against magic. */
        boolean guards(EntityPlayer p, DamageSource s) {
            if (!Gear.wearsBody(p, set)) return false;
            int head = Gear.head(p, set);
            boolean proj = s.isProjectile(), magic = s.isMagicDamage();
            return head == 0 && !proj && !magic || head == 1 && proj && !magic || head == 2 && magic;
        }

        /** The Vethea set worn with its hood, null - none. */
        static Vethean hooded(EntityPlayer p) {
            for (Vethean v : values()) if (Gear.wearsBody(p, v.set) && Gear.head(p, v.set) == HOOD) return v;
            return null;
        }

        String label() {
            return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
        }
    }

    private static void note(Entity e, String s) {
        Trace.note(e, s);
    }

    // ---------------- DivineRPG's set handler replaced ----------------

    /**
     * postInit, after DivineRPG registered its EventArmorFullSet (preInit): the handler goes off the Forge bus, so Divine's hurt,
     * attack, jump and ore drop set bonuses never run and the steps of this class are the only ones. When it is not on the bus (another
     * DivineRPG build) or the bus cannot be read, these steps stand down so no bonus counts twice, and the Skythern set does not float.
     */
    public static void replaceDivine() {
        String why;
        try {
            replaced = EventHub.offForeign(EventArmorFullSet.class) > 0;
            why = "it is not on the event bus";
        } catch (LinkageError e) { // another DivineRPG build without the class, or the access transformer line not applied
            replaced = false;
            why = e.toString();
        }
        if (replaced) DivineRPGExtended.LOG.info("DivineRPG armor set handler replaced by the add-on's ArmorSets");
        else DivineRPGExtended.LOG.warn("DivineRPG's armor set handler (EventArmorFullSet) was not taken off: " + why
            + ". DivineRPG's own set bonuses apply; the add-on's set rules stand down so no bonus counts twice");
    }

    /** The add-on applies the set bonuses (DivineRPG's handler is off the bus). */
    public static boolean replaced() {
        return replaced;
    }

    // ---------------- Protection: player is attacked ----------------

    public static void onAttack(LivingAttackEvent e) {
        if (!replaced || !(e.entityLiving instanceof EntityPlayer) || e.entityLiving.worldObj.isRemote) return;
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
        else if (Gear.wears(p, DivineSet.JUNGLE) && s == DamageSource.magic && p.isPotionActive(Potion.poison) && e.ammount <= 1.0F) {
            // only the poison tick (1 damage with poison): the harming potion and foreign magic work as usual
            e.setCanceled(true);
            note(p, "Jungle set: poison does not hurt");
        }
    }

    // ---------------- Damage: victim's protection and attacker's bonus ----------------

    public static void onHurt(LivingHurtEvent e) {
        if (!replaced || e.entityLiving.worldObj.isRemote) return;
        if (e.entityLiving instanceof EntityPlayer) defend(e, (EntityPlayer) e.entityLiving);
        if (e.isCanceled()) return;
        Entity src = e.source.getEntity();
        if (src instanceof EntityPlayer) attack(e, (EntityPlayer) src);
    }

    private static void defend(LivingHurtEvent e, EntityPlayer p) {
        DamageSource s = e.source;
        boolean dream = Nightmare.active(p);
        if (!dream) {
            boolean blastProof = BossProgress.has(p, Boss.WATCHER); // explosion protection - after the Watcher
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
                e.ammount *= ARLEMITE_SHOTS;
                note(p, "Arlemite set: arrows x" + ARLEMITE_SHOTS);
            }
            if (Gear.wears(p, DivineSet.RUPEE) // colors may be mixed
                && "mob".equals(s.damageType) && !s.isProjectile()) {
                e.ammount *= RUPEE_MOBS;
                note(p, "Rupee set: mob hits x" + RUPEE_MOBS);
            }
            if (Gear.wears(p, DivineSet.SANTA) && Realm.ICEIKA.is(p.worldObj)) {
                e.ammount *= SANTA_ICEIKA;
                note(p, "Santa set in Iceika: x" + SANTA_ICEIKA);
            }
        }
        // Vethea sets: the helmet, mask or hood decides what it protects against
        for (Vethean v : Vethean.values()) {
            if (!v.guards(p, s)) continue;
            e.ammount *= v.guard;
            note(p, v.label() + " set: x" + v.guard);
        }
    }

    private static void attack(LivingHurtEvent e, EntityPlayer p) {
        DamageSource s = e.source;
        boolean melee = !s.isProjectile() && !s.isMagicDamage() && !ArcanaCombat.arcaneHit(s), dream = Nightmare.active(p);
        if (!dream) {
            if (melee && Gear.wears(p, DivineSet.SANTA) && Realm.ICEIKA.is(e.entityLiving.worldObj)) {
                e.ammount += SANTA_MELEE;
                note(p, "Santa set in Iceika: +" + SANTA_MELEE);
            }
            if (melee && Gear.wears(p, DivineSet.HALITE)) {
                e.ammount += HALITE_MELEE;
                note(p, "Halite set: +" + HALITE_MELEE);
            }
            if (melee && Gear.wears(p, DivineSet.DIVINE)) {
                float bonus = PerkEffects.divineMelee(e.entityLiving);
                e.ammount += bonus;
                if (Trace.on(p)) note(p, "Divine set: +" + bonus);
            }
            if (s.isProjectile() && Gear.wears(p, DivineSet.CORRUPTED)) {
                e.ammount *= CORRUPTED_SHOTS;
                note(p, "Corrupted set: shooting x" + CORRUPTED_SHOTS);
            }
        }
        for (Vethean v : Vethean.values()) {
            if (!melee || v.melee <= 0 || !Gear.wears(p, v.set)) continue;
            e.ammount += v.melee;
            note(p, v.label() + " set: +" + v.melee);
        }
    }

    // ---------------- Jump and ore drops ----------------

    /**
     * Jump step, on the side that moves the player (Divine's EventArmorFullSet.onJump, the same boosts): the Divine set, the Skythern
     * set when it does not float, a Vethea set with its hood. In the Vethea nightmare the sets of waking life give nothing, the jump
     * included (as their other bonuses there).
     */
    public static void onJump(LivingJumpEvent e) {
        if (!replaced || !(e.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer p = (EntityPlayer) e.entityLiving;
        boolean dream = Nightmare.active(p);
        double up = jumpBoost(!dream && Gear.wears(p, DivineSet.DIVINE), !dream && Gear.wears(p, DivineSet.SKYTHERN), SkythernWinds.wearsSet(p),
            Vethean.hooded(p));
        if (up > 0) p.addVelocity(0, up, 0);
    }

    /** What the sets worn add to the jump: floats - the Skythern set gives weak gravity instead of its boost; hooded - null for none. */
    static double jumpBoost(boolean divine, boolean skythern, boolean floats, Vethean hooded) {
        double up = 0;
        if (divine) up += DIVINE_JUMP;
        if (skythern && !floats) up += SKYTHERN_JUMP;
        if (hooded != null) up += hooded.hoodJump;
        return up;
    }

    /** Drops step (Divine's EventArmorFullSet.onBlockDrops): the full Eden set mines twilight ores with more drops. */
    public static void onHarvest(HarvestDropsEvent e) {
        EntityPlayer p = e.harvester;
        if (!replaced || p == null || e.isSilkTouching || !(e.block instanceof BlockMod) || !((BlockMod) e.block).isTwilightOre()
            || !Gear.wears(p, DivineSet.EDEN)) return;
        if (edenDrops(e.drops)) note(p, "Eden set: twilight ore drops +" + EDEN_ORE_EXTRA);
    }

    /** Adds {@link #EDEN_ORE_EXTRA} copies of the first drop (Divine reads it without a check: here no drop - nothing). */
    static boolean edenDrops(List<ItemStack> drops) {
        ItemStack first = drops.isEmpty() ? null : drops.get(0);
        if (first == null) return false;
        for (int i = 0; i < EDEN_ORE_EXTRA; i++) drops.add(first.copy());
        return true;
    }
}
