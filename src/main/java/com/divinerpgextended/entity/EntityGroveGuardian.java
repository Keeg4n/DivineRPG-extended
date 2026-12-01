package com.divinerpgextended.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.divinerpgextended.Config;
import com.divinerpgextended.boss.BossDamage;
import com.divinerpgextended.world.CadillionWorld;

/**
 * Guardian of the sacred grove of a twilight dimension (except Eden - there it is the Great Cadillion): what they share - strength by dimension (like
 * the Cadillion of that dimension), combat only from the grove glade, trophies (time gear, guardian heart, souls) and minions.
 */
public abstract class EntityGroveGuardian extends EntityGroveBoss {

    public static final String ADD_TAG = "dreGuardianAdd";

    public EntityGroveGuardian(World world) {
        super(world);
        experienceValue = 250;
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 20.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        int v = world().ordinal();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Config.cadillionHealth[Math.min(v, Config.cadillionHealth.length - 1)]);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(BossDamage.cadillionRawDamage(v));
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0D);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0D);
    }

    @Override
    public String getCommandSenderName() {
        return StatCollector.translateToLocal("dre.entity.guardian." + world().key());
    }

    /** Its own living minions (by marker). */
    public int addsAlive() {
        return minionsAlive(ADD_TAG);
    }

    /** Call a minion next to itself (with a marker), null - no room found. */
    public EntityLiving summon(Class<? extends EntityLiving> kind, double radius) {
        double a = rand.nextDouble() * Math.PI * 2;
        return summonAt(kind, posX + Math.cos(a) * radius, posY + 0.5, posZ + Math.sin(a) * radius);
    }

    /** Call a minion to a point (with a marker), null - no room found. */
    public EntityLiving summonAt(Class<? extends EntityLiving> kind, double x, double y, double z) {
        try {
            EntityLiving m = kind.getConstructor(World.class).newInstance(worldObj);
            m.setLocationAndAngles(x, y, z, rand.nextFloat() * 360, 0);
            if (!worldObj.getCollidingBoundingBoxes(m, m.boundingBox).isEmpty()) return null;
            addMinion(m, ADD_TAG);
            return m;
        } catch (Exception e) {
            return null;
        }
    }

    /** The guardian of the needed dimension for the grove altar and the Call: Eden - Great Cadillion, Wildwood - Ancient Golem, Apalachia - Warrior King, Skythern - Wind Lord. */
    public static EntityLiving create(World world, CadillionWorld w) {
        if (w == CadillionWorld.WILDWOOD) return new EntityAncientGolem(world);
        if (w == CadillionWorld.APALACHIA) return new EntityWarriorKing(world);
        if (w == CadillionWorld.SKYTHERN) return new EntityWindLord(world);
        EntityGreatCadillion c = new EntityGreatCadillion(world);
        c.setVariant(w.ordinal());
        return c;
    }
}
