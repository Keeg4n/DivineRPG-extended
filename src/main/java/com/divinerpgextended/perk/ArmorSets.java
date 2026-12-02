package com.divinerpgextended.perk;

import java.util.Locale;

import net.divinerpg.utils.Util;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.boss.BossProgress;
import com.divinerpgextended.core.Trace;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.magic.ArcanaCombat;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.vethea.Nightmare;


/**
 * Properties of Divine full sets - the same numbers as in EventArmorFullSet, but armor is read from the right player right in
 * the handler and only on the server.
 * <p>
 * In Vethea, sets not from Vethea give nothing (nightmare in reverse). Explosion protection (Bedrock, Ender) - only for those who defeated
 * the Watcher: his fight is about explosions, and the reward for it must not cancel them in advance. The Jungle set spares only the poison
 * tick, the Divine set's melee bonus grows with the target ({@link PerkEffects#divineMelee}), arcane hits are not melee.
 * <p>
 * DivineRPG's own hurt and attack set handlers (EventArmorFullSet, NORMAL, registered before the add-on) still run. What they did to a hit
 * is taken back first ({@link #undoDivineAttack}, {@link #undoDivineHurt}, at the start of Combat's NORMAL listeners), and the add-on's
 * rules below apply at their place in Combat, as they did when Divine's handlers were off.
 */
public class ArmorSets {

    /** Divine's set numbers (EventArmorFullSet), kept by the add-on. */
    static final float ARLEMITE_SHOTS = 0.3F, RUPEE_MOBS = 0.3F, SANTA_ICEIKA = 0.2F, CORRUPTED_SHOTS = 1.2F, SANTA_MELEE = 6.0F,
        HALITE_MELEE = 16.0F, DIVINE_MELEE = 6.0F;

    /** The Vethea sets: protection by the head worn and the melee bonus with the helmet (Divine's numbers). */
    enum Vethean {
        DEGRADED(DivineSet.DEGRADED, 0.82F, 0), FINISHED(DivineSet.FINISHED, 0.773F, 0), GLISTENING(DivineSet.GLISTENING, 0.7F, 3),
        DEMONIZED(DivineSet.DEMONIZED, 0.625F, 6), TORMENTED(DivineSet.TORMENTED, 0.348F, 9);

        final DivineSet set;
        /** Damage taken x guard against what the head worn protects from. */
        final float guard;
        /** Melee damage dealt + melee with the full set (the helmet as the head). */
        final float melee;

        Vethean(DivineSet set, float guard, float melee) {
            this.set = set;
            this.guard = guard;
            this.melee = melee;
        }

        /** Chestplate, leggings, boots worn: the helmet protects against melee, the mask against arrows, the hood against magic. */
        boolean guards(EntityPlayer p, DamageSource s) {
            if (!Gear.wearsBody(p, set)) return false;
            int head = Gear.head(p, set);
            boolean proj = s.isProjectile(), magic = s.isMagicDamage();
            return head == 0 && !proj && !magic || head == 1 && proj && !magic || head == 2 && magic;
        }

        String label() {
            return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
        }
    }

    private static void note(Entity e, String s) {
        Trace.note(e, s);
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
        else if (Gear.wears(p, DivineSet.JUNGLE) && s == DamageSource.magic && p.isPotionActive(Potion.poison) && e.ammount <= 1.0F) {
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

    // ---------------- DivineRPG's own set handlers, taken back ----------------

    /**
     * Server thread: the last hit and the last damage that passed Combat's HIGH listeners uncancelled - still live before Divine's set
     * handlers (NORMAL). Cleared at NORMAL. Only such an event is taken back: a refusal from elsewhere stays.
     */
    private static LivingAttackEvent attackLive;
    private static LivingHurtEvent hurtLive;

    /** Last step of Combat's HIGH attack listener. */
    public static void liveAttack(LivingAttackEvent e) {
        if (!e.entityLiving.worldObj.isRemote) attackLive = e;
    }

    /** Last step of Combat's HIGH hurt listener. */
    public static void liveHurt(LivingHurtEvent e) {
        if (!e.entityLiving.worldObj.isRemote) hurtLive = e;
    }

    /**
     * Start of Combat's NORMAL attack listener (it also sees cancelled hits): Divine's onPlayerAttackEvent refuses drowning, cactus and
     * blocks, wither and any magic to its sets; that refusal is taken back, {@link #onAttack} decides again.
     */
    public static void undoDivineAttack(LivingAttackEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        boolean live = attackLive == e;
        attackLive = null;
        if (!live || !e.isCanceled() || !(e.entityLiving instanceof EntityPlayer) || !divineRefuses((EntityPlayer) e.entityLiving, e.source)) return;
        e.setCanceled(false);
        note(e.entityLiving, "Divine's set refusal taken back, the add-on's set rules decide");
    }

    /** Divine's EventArmorFullSet.onPlayerAttackEvent: the hit is refused to this player. */
    static boolean divineRefuses(EntityPlayer p, DamageSource s) {
        return (Gear.wears(p, DivineSet.AQUASTRIVE) || Gear.wears(p, DivineSet.KRAKEN)) && s == DamageSource.drown
            || Gear.wears(p, DivineSet.APALACHIA) && (s == DamageSource.cactus || s == DamageSource.fallingBlock || s == DamageSource.anvil
                || s == DamageSource.inWall || s == Util.trapSource)
            || Gear.wears(p, DivineSet.WITHER_REAPER) && s == DamageSource.wither
            || Gear.wears(p, DivineSet.JUNGLE) && s == DamageSource.magic;
    }

    /**
     * Start of Combat's NORMAL hurt listener (it also sees cancelled damage): Divine's onPlayerHurtEvent (the victim's set) and
     * onLivingHurtEvent (the attacker's set) changed the amount - it is computed back; Divine's explosion immunity of Bedrock and Ender is
     * taken back. {@link #onHurt} then applies the add-on's rules. Divine's two handlers are taken as the victim's first, then the
     * attacker's: the other order differs only when a player with a melee bonus set hits a player whose set lowers melee damage.
     */
    public static void undoDivineHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        boolean live = hurtLive == e;
        hurtLive = null;
        if (!live) return;
        DamageSource s = e.source;
        EntityPlayer victim = e.entityLiving instanceof EntityPlayer ? (EntityPlayer) e.entityLiving : null;
        if (e.isCanceled()) {
            if (victim == null || !s.isExplosion() || !Gear.wears(victim, DivineSet.BEDROCK) && !Gear.wears(victim, DivineSet.ENDER)) return;
            e.setCanceled(false);
            note(victim, "Divine's explosion immunity taken back, the add-on's set rules decide");
        }
        float times = victim == null ? 1.0F : divineGuard(victim, s), plus = 0;
        Entity src = s.getEntity();
        if (src instanceof EntityPlayer) {
            EntityPlayer a = (EntityPlayer) src;
            boolean melee = !s.isProjectile() && !s.isMagicDamage();
            if (melee && Gear.wears(a, DivineSet.SANTA) && Realm.ICEIKA.is(e.entityLiving.worldObj)) plus += SANTA_MELEE;
            if (melee && Gear.wears(a, DivineSet.HALITE)) plus += HALITE_MELEE;
            if (melee && Gear.wears(a, DivineSet.DIVINE)) plus += DIVINE_MELEE;
            if (s.isProjectile() && Gear.wears(a, DivineSet.CORRUPTED)) times *= CORRUPTED_SHOTS;
            for (Vethean v : Vethean.values()) if (melee && v.melee > 0 && Gear.wears(a, v.set)) plus += v.melee;
        }
        if (times == 1.0F && plus == 0) return;
        e.ammount = (e.ammount - plus) / times;
        if (Trace.on(e.entityLiving)) note(e.entityLiving, "Divine's set numbers taken back: x" + times + " +" + plus);
    }

    /** Divine's EventArmorFullSet.onPlayerHurtEvent: what the victim's set multiplies the damage by. */
    static float divineGuard(EntityPlayer p, DamageSource s) {
        float m = 1.0F;
        if (Gear.wears(p, DivineSet.ARLEMITE) && (s.isProjectile() || "thrown".equals(s.damageType))) m *= ARLEMITE_SHOTS;
        if (Gear.wears(p, DivineSet.RUPEE) && "mob".equals(s.damageType) && !s.isProjectile()) m *= RUPEE_MOBS;
        if (Gear.wears(p, DivineSet.SANTA) && Realm.ICEIKA.is(p.worldObj)) m *= SANTA_ICEIKA;
        for (Vethean v : Vethean.values()) if (v.guards(p, s)) m *= v.guard;
        return m;
    }
}
