package com.divinerpgextended.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.divinerpgextended.boss.BossMinions;
import com.divinerpgextended.boss.LairSummons;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.world.twilight.TwilightWorld;

/**
 * A boss of a twilight grove: the Great Cadillion and the grove guardians ({@link EntityGroveGuardian}). It belongs to a dimension (its
 * trophies follow it), it is fought only from the grove glade, and its minions carry its id under the boss's own tag.
 */
public abstract class EntityGroveBoss extends EntityDreBoss {

    public EntityGroveBoss(World world) {
        super(world);
    }

    /** This boss's dimension. */
    public abstract TwilightWorld world();

    @Override
    protected void fall(float distance) {}

    /** The attacker stands outside the grove glade (shooting from afar) - no damage. */
    public boolean outOfLair(Entity attacker) {
        int[] home = LairSummons.home(this);
        if (home == null || !(attacker instanceof EntityPlayer)) return false;
        double dx = attacker.posX - home[0] - 0.5, dz = attacker.posZ - home[2] - 0.5;
        return dx * dx + dz * dz > (home[3] + 4) * (home[3] + 4) || attacker.posY < home[1] - 4;
    }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (outOfLair(src.getEntity())) {
            EntityPlayer p = (EntityPlayer) src.getEntity();
            if (p.ticksExisted % 20 == 0 || src.isProjectile()) p.addChatMessage(new ChatComponentTranslation("dre.chat.cadillion_out_of_lair"));
            return false;
        }
        return hit(src, amount);
    }

    /** A hit from within the glade. */
    protected boolean hit(DamageSource src, float amount) {
        return super.attackEntityFrom(src, amount);
    }

    /** Its own living minions nearby: marked with its id under tag (the dimension's ordinary mobs in the grove do not count). */
    protected int minionsAlive(String tag) {
        int n = 0;
        for (Object o : worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(40, 24, 40))) {
            if (((Entity) o).getEntityData().getInteger(tag) == getEntityId()) n++;
        }
        return n;
    }

    /** A minion already in place joins the fight: at the boss's target, marked with its id under tag and as a boss minion, with a portal puff. */
    protected void addMinion(EntityLiving m, String tag) {
        m.setAttackTarget(getAttackTarget());
        m.getEntityData().setInteger(tag, getEntityId());
        BossMinions.mark(m, this);
        worldObj.spawnEntityInWorld(m);
        ((WorldServer) worldObj).func_147487_a("portal", m.posX, m.posY + 1, m.posZ, 20, 0.5, 0.8, 0.5, 0.1);
    }

    /** Trophies of its dimension: the time gear, the guardian heart (gate stones to the next dimension) and souls. */
    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        entityDropItem(new ItemStack(ModItems.timeGear, 1, world().meta), 0.5F);
        entityDropItem(new ItemStack(ModItems.guardianHeart, 1, world().meta), 0.5F);
        entityDropItem(new ItemStack(world().soul(), 4 + rand.nextInt(5 + looting)), 0.5F);
    }
}
