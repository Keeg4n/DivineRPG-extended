package com.divinerpgextended.boss;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Minions that a boss summons in battle: no loot and no experience, they die together with the boss. The owner is recorded in the minion
 * (the boss UUID): if the boss died, vanished or unloaded, the minion dies on its own after a few seconds.
 * <p>
 * The addon bosses mark their own minions ({@link #mark}). Divine bosses' own summons (King of Scorchers, Karot, Twilight
 * Demon, the Vethea bosses, etc.) are caught like this: a mob that appeared during the turn of a living Divine boss near it (between its
 * LivingUpdateEvent and the turn of the next creature) is its minion. Spawner mobs, the next form of a boss and other
 * bosses do not count.
 */
public class BossMinions {

    public static final String OWNER = "dreBossOwner";
    /** How far we search for the owner and minions. */
    private static final double RANGE = 96;

    /** Mark a boss minion (call before spawnEntityInWorld). */
    public static void mark(Entity minion, Entity boss) {
        minion.getEntityData().setString(OWNER, boss.getUniqueID().toString());
        if (minion instanceof EntityLiving) noXp((EntityLiving) minion);
    }

    public static boolean isMinion(Entity e) {
        return e != null && e.getEntityData().hasKey(OWNER);
    }

    /** Living minions of this boss near it. */
    public static int count(Entity boss) {
        String id = boss.getUniqueID().toString();
        int n = 0;
        for (Object o : boss.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boss.boundingBox.expand(RANGE, RANGE / 2, RANGE))) {
            EntityLivingBase e = (EntityLivingBase) o;
            if (e.isEntityAlive() && id.equals(e.getEntityData().getString(OWNER))) n++;
        }
        return n;
    }

    public static void noXp(EntityLiving e) {
        try {
            ReflectionHelper.setPrivateValue(EntityLiving.class, e, 0, "experienceValue", "field_70728_aV");
        } catch (Throwable ignored) {}
    }

    /** The Divine boss whose turn is in progress now (null - not a boss turn). */
    private static EntityLivingBase turn;

    @com.divinerpgextended.core.OnLivingUpdate(priority = EventPriority.HIGHEST)
    public void onTurn(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase b = e.entityLiving;
        turn = !b.worldObj.isRemote && b instanceof net.minecraft.entity.boss.IBossDisplayData && b.getHealth() > 0
            && b.getClass().getName().startsWith("net.divinerpg.") ? b : null;
    }

    @SubscribeEvent
    public void onJoin(net.minecraftforge.event.entity.EntityJoinWorldEvent e) {
        EntityLivingBase b = turn;
        if (b == null || e.world.isRemote || b.worldObj != e.world || !(e.entity instanceof EntityLiving) || e.entity == b
            || e.entity instanceof net.minecraft.entity.boss.IBossDisplayData || e.entity instanceof net.minecraft.entity.player.EntityPlayer
            || isMinion(e.entity) || b.getHealth() <= 0 || e.entity.getDistanceSqToEntity(b) > 32 * 32) return;
        for (StackTraceElement f : new Throwable().getStackTrace()) // a spawner near the arena is not a minion
            if (f.getClassName().contains("MobSpawnerBaseLogic") || f.getClassName().contains("TileEntityMobSpawner")) return;
        mark(e.entity, b);
    }

    /** Allies: minions of the same owner, or the owner and its minion. */
    public static boolean allies(Entity a, Entity b) {
        if (a == null || b == null || a == b || !isMinion(a) && !isMinion(b)) return false;
        String oa = a.getEntityData().getString(OWNER), ob = b.getEntityData().getString(OWNER);
        return !oa.isEmpty() && oa.equals(ob) || oa.equals(b.getUniqueID().toString()) || ob.equals(a.getUniqueID().toString());
    }

    /** Allies do not hurt each other (a stray minion shot at another minion) - and do not retaliate for it. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttack(net.minecraftforge.event.entity.living.LivingAttackEvent e) {
        if (!e.entityLiving.worldObj.isRemote && allies(e.entityLiving, e.source.getEntity())) e.setCanceled(true);
    }

    /** The target is an ally: reset. */
    @SubscribeEvent
    public void onTarget(net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent e) {
        if (e.entityLiving.worldObj.isRemote || !allies(e.entityLiving, e.target)) return;
        if (e.entityLiving instanceof EntityLiving && ((EntityLiving) e.entityLiving).getAttackTarget() == e.target) ((EntityLiving) e.entityLiving).setAttackTarget(null);
        if (e.entityLiving.getAITarget() == e.target) e.entityLiving.setRevengeTarget(null);
        if (e.entityLiving instanceof net.minecraft.entity.EntityCreature && ((net.minecraft.entity.EntityCreature) e.entityLiving).getEntityToAttack() == e.target)
            ((net.minecraft.entity.EntityCreature) e.entityLiving).setTarget(null);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrops(LivingDropsEvent e) {
        if (isMinion(e.entityLiving)) e.drops.clear();
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        EntityLivingBase v = e.entityLiving;
        if (v.worldObj.isRemote) return;
        if (isMinion(v)) {
            // experience drops while a player has hit it recently - remove the hit mark
            try {
                ReflectionHelper.setPrivateValue(EntityLivingBase.class, v, 0, "recentlyHit", "field_70718_bc");
            } catch (Throwable ignored) {}
            if (v instanceof EntityLiving) noXp((EntityLiving) v);
            return;
        }
        String id = v.getUniqueID().toString();
        @SuppressWarnings("unchecked")
        List<EntityLivingBase> l = v.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, v.boundingBox.expand(RANGE, RANGE / 2, RANGE));
        for (EntityLivingBase m : l) if (m != v && m.isEntityAlive() && id.equals(m.getEntityData().getString(OWNER))) kill(m);
    }

    /** Every 5 seconds a minion looks for its owner: if there is no living one nearby, it dies. */
    @com.divinerpgextended.core.OnLivingUpdate
    public void onUpdate(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase m = e.entityLiving;
        if (m.worldObj.isRemote || m.ticksExisted % 100 != 50 || !isMinion(m) || !m.isEntityAlive()) return;
        String id = m.getEntityData().getString(OWNER);
        for (Object o : m.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, m.boundingBox.expand(RANGE, RANGE / 2, RANGE))) {
            EntityLivingBase b = (EntityLivingBase) o;
            if (b.isEntityAlive() && id.equals(b.getUniqueID().toString())) return;
        }
        kill(m);
    }

    private static void kill(EntityLivingBase m) {
        if (m instanceof EntityLiving) noXp((EntityLiving) m);
        m.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
        if (m.isEntityAlive()) m.setDead();
    }
}
