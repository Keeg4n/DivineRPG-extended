package com.divinerpgextended.vethea;

import java.util.List;

import net.divinerpg.entities.vethea.EntityHiveQueen;
import net.divinerpg.entities.vethea.EntityHiveSoldier;
import net.divinerpg.entities.vethea.EntityHoverStinger;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.core.Trace;

/**
 * The Hive Queen, the first Vethea boss, cannot be hurt: her swarm must be killed. As soon as a player comes within {@link #ENGAGE}
 * blocks she releases the swarm, and her health bar shows how much of it is left ({@link #swarmSize}: 20 and 6 more for each player
 * beyond the first). In the last third the swarm is thicker and the dream presses down (weakness and nausea). Everyone left the arena -
 * the fight starts over. The swarm is killed - she dies, with the usual trophies credited to the one who killed the last of it.
 * <p>
 * The swarm, released with a limit and counted, replaces Divine's spawner, which added an uncounted hover stinger or hive soldier every
 * 2 s without end while a player was within 20 blocks: its counter (spawnTick, it spawns at a multiple of 40) is held off it on every turn.
 */
public class HiveSwarm {

    public static final int BASE_SWARM = 20, SWARM_PER_PLAYER = 6, ENGAGE = 16, LEAVE = 32;
    static final String LEFT = "dreSwarmLeft", SWARM = "dreSwarmNeed", WOKEN = "dreWake";
    /** Divine's spawner counter at every turn: never a multiple of 40 when Divine checks it right after. */
    static final int SPAWNER_HOLD = 1;
    /** How far a dying swarm member looks for its Queen. */
    static final double QUEEN_RANGE = 96;

    /** The swarm to kill for this many players. */
    public static int swarmSize(int players) {
        return BASE_SWARM + SWARM_PER_PLAYER * Math.max(0, players - 1);
    }

    // ---------------------------------------------------------------- steps of the rule listeners

    /** Her server turn (a step of LivingTicks, before Divine's onLivingUpdate of the tick): Divine's spawner is silent, the swarm fight. */
    public static void onUpdate(LivingUpdateEvent e) {
        if (!(e.entityLiving instanceof EntityHiveQueen)) return;
        EntityHiveQueen q = (EntityHiveQueen) e.entityLiving;
        q.spawnTick = SPAWNER_HOLD;
        if (q.getHealth() > 0 && !q.getEntityData().getBoolean(WOKEN)) swarmFight(q);
    }

    /** Nothing hurts her but the awakening (and the void): a step of Combat, before the other hit rules. */
    public static void onAttack(LivingAttackEvent e) {
        if (e.entityLiving instanceof EntityHiveQueen && !e.entityLiving.worldObj.isRemote && e.source != DamageSource.outOfWorld
            && !e.entityLiving.getEntityData().getBoolean(WOKEN)) e.setCanceled(true);
    }

    /** A hover stinger or hive soldier of her swarm was killed by a player (a step of Combat): the last one wakes her. */
    public static void onDeath(LivingDeathEvent e) {
        EntityLivingBase minion = e.entityLiving;
        if (!(minion instanceof EntityHoverStinger || minion instanceof EntityHiveSoldier) || minion.worldObj.isRemote || !BossMinions.isMinion(minion)
            || !(e.source.getEntity() instanceof EntityPlayer)) return;
        EntityPlayer killer = (EntityPlayer) e.source.getEntity();
        String owner = minion.getEntityData().getString(BossMinions.OWNER);
        for (Object o : minion.worldObj.getEntitiesWithinAABB(EntityHiveQueen.class, minion.boundingBox.expand(QUEEN_RANGE, QUEEN_RANGE / 2, QUEEN_RANGE))) {
            EntityHiveQueen q = (EntityHiveQueen) o;
            if (!q.getUniqueID().toString().equals(owner) || q.getHealth() <= 0) continue;
            int left = q.getEntityData().getInteger(LEFT);
            if (left <= 0) return;
            q.getEntityData().setInteger(LEFT, --left);
            if (Trace.on(killer)) Trace.note(killer, "Hive Queen: swarm -1, remaining " + left);
            if (left == 0) wake(q, killer);
            return;
        }
    }

    // ---------------------------------------------------------------- the fight

    private static void swarmFight(EntityHiveQueen q) {
        NBTTagCompound data = q.getEntityData();
        int left = data.getInteger(LEFT);
        List<EntityPlayer> near = playersWithin(q, left > 0 ? LEAVE : ENGAGE);
        if (near.isEmpty()) {
            if (left > 0) { // everyone left - the dream let go, start over
                data.setInteger(LEFT, 0);
                q.setHealth(q.getMaxHealth());
            }
            return;
        }
        if (left == 0) {
            left = swarmSize(near.size());
            data.setInteger(LEFT, left);
            data.setInteger(SWARM, left);
            q.worldObj.playSoundAtEntity(q, "mob.wither.spawn", 1.0F, 1.6F);
        }
        int swarm = Math.max(1, data.getInteger(SWARM));
        q.setHealth(Math.max(1, q.getMaxHealth() * left / swarm)); // the bar shows how much of the swarm remains
        boolean lastThird = left * 3 <= swarm;
        if (q.ticksExisted % (lastThird ? 30 : 50) == 0 && BossMinions.count(q) < 4 + 2 * near.size()) release(q, lastThird ? 2 : 1);
        if (lastThird && q.ticksExisted % 100 == 0) {
            for (EntityPlayer p : near) {
                p.addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 0));
                p.addPotionEffect(new PotionEffect(Potion.confusion.id, 80, 0));
            }
        }
        if (q.ticksExisted % 20 == 0) ((WorldServer) q.worldObj).func_147487_a("witchMagic", q.posX, q.posY + 2, q.posZ, 6, 1, 1, 1, 0);
    }

    @SuppressWarnings("unchecked")
    private static List<EntityPlayer> playersWithin(EntityHiveQueen q, double r) {
        return q.worldObj.getEntitiesWithinAABB(EntityPlayer.class, q.boundingBox.expand(r, r / 2, r));
    }

    private static void release(EntityHiveQueen q, int n) {
        for (int i = 0; i < n; i++) {
            EntityLiving m = q.getRNG().nextBoolean() ? new EntityHoverStinger(q.worldObj) : new EntityHiveSoldier(q.worldObj);
            m.setLocationAndAngles(q.posX + q.getRNG().nextGaussian() * 2, q.posY + 1, q.posZ + q.getRNG().nextGaussian() * 2, q.getRNG().nextFloat() * 360, 0);
            BossMinions.mark(m, q);
            q.worldObj.spawnEntityInWorld(m);
        }
    }

    /** The swarm is killed: she dies from "awakening" - a hit on behalf of the finisher (credit and trophies as usual). */
    private static void wake(EntityHiveQueen q, EntityPlayer by) {
        q.getEntityData().setBoolean(WOKEN, true);
        q.hurtResistantTime = 0;
        q.attackEntityFrom(DamageSource.causePlayerDamage(by), q.getMaxHealth() * 10);
        q.worldObj.playSoundAtEntity(q, "random.levelup", 1.0F, 0.6F);
    }
}
