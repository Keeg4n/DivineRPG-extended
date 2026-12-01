package com.divinerpgextended.magic;

import java.util.List;

import net.divinerpg.entities.arcana.EntityWraith;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;


/**
 * Ghostbane summon: instead of Divine's 6-second ghost - {@link EntityArcaneWraith}, as long as arcana lasts. No more than
 * {@link #CAP} ghosts (with a full Korma set - {@link #CAP_KORMA}), the extra one - the oldest - disperses. The target is what the
 * owner hit in the last {@link #MEMORY} ticks, otherwise whoever targeted the owner.
 */
public class ArcaneSummons {

    public static final int CAP = 2, CAP_KORMA = 3, MEMORY = 200;
    /** Ghost aggro radius - the largest of the summons (slime 6 - crab 8 - eye 10 - shark 12). */
    public static final double AGGRO = 16;
    /** The owners' ghosts and their targets. */
    static final SummonRoster<EntityArcaneWraith> ROSTER = new SummonRoster<EntityArcaneWraith>(MEMORY);

    /** Forget the target of the owner's ghosts (whistle). */
    public static void forget(EntityPlayer p) {
        ROSTER.forget(p);
    }

    public static void mark(EntityPlayer p, Entity t) {
        ROSTER.mark(p, t);
    }

    /** A Divine ghost with a player owner - replace with the addon's summon (before spawn filters: it is a summon, not a mob). */
    public static void onJoin(EntityJoinWorldEvent e) {
        if (e.world.isRemote || e.entity.getClass() != EntityWraith.class) return;
        EntityPlayer o = owner((EntityWraith) e.entity);
        if (o == null) return;
        e.setCanceled(true);
        summon(o, e.entity.posX, e.entity.posY, e.entity.posZ);
    }

    /** Owner of a Divine ghost: Divine writes the player's display name into the owner field, the vanilla lookup expects a UUID. */
    static EntityPlayer owner(EntityWraith w) {
        EntityLivingBase o = w.getOwner();
        if (o instanceof EntityPlayer) return (EntityPlayer) o;
        String n = w.func_152113_b();
        if (n == null || n.isEmpty()) return null;
        EntityPlayer best = null; // several matched by name (fake players of mods) - the nearest
        for (Object x : w.worldObj.playerEntities) {
            EntityPlayer p = (EntityPlayer) x;
            if (!(n.equals(p.getDisplayName()) || n.equals(p.getCommandSenderName()) || n.equals(p.getUniqueID().toString()))) continue;
            if (best == null || p.getDistanceSqToEntity(w) < best.getDistanceSqToEntity(w)) best = p;
        }
        return best;
    }

    public static EntityArcaneWraith summon(EntityPlayer p, double x, double y, double z) {
        List<EntityArcaneWraith> l = ROSTER.of(p);
        AnchorSummons.dismissAll(p); // one owner's summons are of one kind
        int cap = AnchorSummons.summoner(p) ? CAP_KORMA : CAP; // Korma or the R8 arcana Crown
        while (l.size() >= cap) l.remove(0).setDead(); // the extra one is the oldest
        EntityArcaneWraith w = new EntityArcaneWraith(p.worldObj, p);
        w.setLocationAndAngles(x, y + 1, z, p.rotationYaw, 0);
        p.worldObj.spawnEntityInWorld(w);
        l.add(w);
        p.worldObj.playSoundAtEntity(w, "mob.ghast.moan", 0.4F, 1.6F);
        return w;
    }

    /** The owner hits - the ghosts go to the same target; the owner is hit - they go at the attacker. */
    public static void onAttack(LivingAttackEvent e) {
        ROSTER.onAttack(e);
    }

    /** The owner has been targeted - the ghosts go at this enemy (if the owner is not hitting anyone himself). */
    public static void onTarget(LivingSetAttackTargetEvent e) {
        ROSTER.onTarget(e);
    }
}
