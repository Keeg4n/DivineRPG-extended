package com.divinerpgextended.magic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;

/**
 * One family of summons ({@link AnchorSummons}, the ghosts of {@link ArcaneSummons}): each owner's live summons in call order and the target
 * they go at - what the owner hit in the last {@link #memory} ticks, otherwise whoever went at the owner. The summons pay their upkeep and keep
 * to the owner through {@link #keep}.
 */
final class SummonRoster<T extends EntityLiving> {

    private final int memory;
    private final Map<UUID, List<T>> live = new HashMap<UUID, List<T>>();
    /** Owner -> {weak reference to the target, when it was marked}: a target in a world that unloads does not keep the world in memory. */
    private final Map<UUID, Object[]> target = new HashMap<UUID, Object[]>();

    SummonRoster(int memory) {
        this.memory = memory;
    }

    /** The owner's live summons, oldest first; entries no longer in a loaded world drop off ({@link #present}). */
    List<T> of(EntityPlayer p) {
        List<T> l = live.get(p.getUniqueID());
        if (l == null) live.put(p.getUniqueID(), l = new ArrayList<T>());
        for (java.util.Iterator<T> it = l.iterator(); it.hasNext();) if (!present(it.next())) it.remove();
        return l;
    }

    /**
     * The summon is still in a loaded world. Summons are not saved: when their chunk unloads they leave the world without dying, and such
     * an entry must not stay on the list - it would hold the world in memory and, being first, would "pay" the upkeep for the live ones.
     */
    static boolean present(Entity e) {
        return !e.isDead && e.worldObj.getEntityByID(e.getEntityId()) == e
            && net.minecraftforge.common.DimensionManager.getWorld(e.worldObj.provider.dimensionId) == e.worldObj;
    }

    /** Place of the summon on its owner's list (0 without an owner): the first one pays for all, the place sets its spot around the owner. */
    int index(Entity e, EntityPlayer o) {
        return o == null ? 0 : Math.max(0, of(o).indexOf(e));
    }

    /** All the owner's summons of this family leave, the list forgets him. */
    void dismissAll(EntityPlayer p) {
        for (T e : new ArrayList<T>(of(p))) AnchorSummons.dismiss(e);
        live.remove(p.getUniqueID());
    }

    /** The owner left the game: his summons leave with him (they would vanish anyway), the target is forgotten. */
    void logout(EntityPlayer p) {
        dismissAll(p);
        target.remove(p.getUniqueID());
    }

    /** A world unloads: its summons leave their owners' lists (the owners stay, as with {@link #present}). */
    void worldUnload(net.minecraft.world.World w) {
        for (List<T> l : live.values()) l.removeIf(m -> m.worldObj == w);
    }

    /**
     * A summon's tick on the server, before it moves: it vanishes when the owner is gone, in another dimension or farther than
     * {@link AnchorSummons#LEASH}; once a second (payTick) the owner's first summon pays for all of them, and when arcana runs out they all leave.
     * false - the summon is gone, the tick ends.
     */
    boolean keep(EntityLiving e, EntityPlayer o, boolean payTick) {
        if (o == null || o.isDead || o.dimension != e.dimension || e.getDistanceSqToEntity(o) > AnchorSummons.LEASH * AnchorSummons.LEASH) {
            e.setDead();
            return false;
        }
        if (payTick && index(e, o) == 0 && !AnchorSummons.pay(o, of(o).size())) {
            dismissAll(o);
            return false;
        }
        return true;
    }

    /** The target of the owner's summons (or null). */
    Entity target(EntityPlayer p) {
        Object[] t = target.get(p.getUniqueID());
        if (t == null) return null;
        Entity e = (Entity) ((java.lang.ref.Reference<?>) t[0]).get(); // null only when nothing holds it: not in a loaded world
        if (e == null || e.isDead || !(e instanceof EntityLivingBase) || ((EntityLivingBase) e).getHealth() <= 0 || e.worldObj != p.worldObj
            || p.worldObj.getTotalWorldTime() - (Long) t[1] > memory || e.getDistanceSqToEntity(p) > 24 * 24
            || com.divinerpgextended.perk.Protection.spare(p, e)) { // a player or a peaceful creature in a no-PvP claim
            target.remove(p.getUniqueID());
            return null;
        }
        return e;
    }

    /** Forget the target of the owner's summons. */
    void forget(EntityPlayer p) {
        target.remove(p.getUniqueID());
    }

    void mark(EntityPlayer p, Entity t) {
        if (t == p || AnchorSummons.own(p, t) || com.divinerpgextended.perk.Protection.spare(p, t)) return; // other people's summons - allowed (PvP); claims protect players and peaceful creatures
        target.put(p.getUniqueID(), new Object[] { new java.lang.ref.WeakReference<Entity>(t), p.worldObj.getTotalWorldTime() });
    }

    /** The owner hits - the summons go to the same target; the owner is hit - they go at the attacker. */
    void onAttack(LivingAttackEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        Entity a = e.source.getEntity();
        if (a instanceof EntityPlayer && live.containsKey(a.getUniqueID())
            && (!(e.entityLiving instanceof EntityPlayer) || !com.divinerpgextended.perk.Protection.spare(a, e.entityLiving))) mark((EntityPlayer) a, e.entityLiving); // a player - where PvP is allowed
        // someone hits the owner - the summons go at the attacker (many mobs use the old AI and never announce their target);
        // a projectile counts by its shooter, a player only where PvP is allowed
        if (e.entityLiving instanceof EntityPlayer && a instanceof EntityLivingBase && a != e.entityLiving && live.containsKey(e.entityLiving.getUniqueID())
            && !(a instanceof EntityPlayer && com.divinerpgextended.perk.Protection.spare(a, e.entityLiving))) mark((EntityPlayer) e.entityLiving, a);
    }

    /** The owner has been targeted - the summons go at this enemy (if the owner is not hitting anyone himself). */
    void onTarget(LivingSetAttackTargetEvent e) {
        if (!(e.target instanceof EntityPlayer) || !(e.entityLiving instanceof EntityLiving) || e.entityLiving.worldObj.isRemote) return;
        EntityPlayer p = (EntityPlayer) e.target;
        if (live.containsKey(p.getUniqueID()) && target(p) == null) mark(p, e.entityLiving);
    }
}
