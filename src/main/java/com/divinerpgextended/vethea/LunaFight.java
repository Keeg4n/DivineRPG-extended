package com.divinerpgextended.vethea;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.divinerpg.entities.vethea.EntityLadyLuna;
import net.divinerpg.entities.vethea.projectile.EntityBouncingProjectile;
import net.divinerpg.entities.vethea.projectile.EntityEvernightProjectile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import com.divinerpgextended.DreUtil;

/**
 * Lady Luna, the last boss of the Vethea nightmare. Three phases by health instead of Divine's random immunity:
 * <ol>
 * <li>she walks and fights in melee - hurt only by Vethean melee weapons;</li>
 * <li>she flies around her home point and pulls staff shots to herself - hurt only by Vethean bows and staves;</li>
 * <li>she makes lunar explosions flare under the players (a mark first) - hurt only by the Vethean cannon.</li>
 * </ol>
 * Everyone nearby gets Lunar Shards on her death: at the infusion altar an Arksiane weapon and shards make her weapon. Her wings in the
 * second phase are drawn by the client (LunaWings).
 * <p>
 * Divine's random immunity (a protection type rolled every 10-20 s: magic, ranged or melee refused before the hit reaches the
 * add-on) would refuse the very weapons a phase asks for, so it is held off through Divine's own public setters on every turn: type 0
 * (none of its refusals; her full speed, her melee texture, no sparklers from her acid), the timer never runs out. Explosions still never
 * hurt her (Divine's own rule, kept).
 */
public class LunaFight {

    /** Lunar Shards for everyone within this many blocks on her death. */
    public static final int SHARDS = 3, SHARD_AREA = 48;
    static final String HOME = "dreLunaHome", MARKS = "dreLunaMarks", WAY_X = "dreWpX", WAY_Y = "dreWpY", WAY_Z = "dreWpZ", WAY_COOL = "dreWpCool";
    /** Divine's immunity timer is set back to HOLD whenever it falls below HOLD_MIN: it never reaches zero, where Divine rolls a new type. */
    static final int HOLD = 1000, HOLD_MIN = 100;

    /** Phase 1..3 by the share of health left (the client knows it too: the wings of the second phase). */
    public static int phase(float health) {
        return health > 2F / 3 ? 1 : health > 1F / 3 ? 2 : 3;
    }

    public static int phase(EntityLadyLuna l) {
        return phase(l.getHealth() / l.getMaxHealth());
    }

    /** Whether a hit of this weapon kind hurts her in this phase (foreign weapons and bare hands never do). */
    public static boolean hurts(int phase, WeaponKind kind) {
        if (kind == null) return false;
        switch (phase) {
            case 1: return kind.group() == 0;
            case 2: return kind == WeaponKind.BOW || kind == WeaponKind.STAFF;
            default: return kind == WeaponKind.CANNON;
        }
    }

    // ---------------------------------------------------------------- steps of the rule listeners

    /** Her server turn (a step of LivingTicks, before Divine's onLivingUpdate of the tick): no random immunity, the flight, the explosions. */
    public static void onUpdate(LivingUpdateEvent e) {
        if (!(e.entityLiving instanceof EntityLadyLuna)) return;
        EntityLadyLuna l = (EntityLadyLuna) e.entityLiving;
        if (l.getProtectionType() != 0) l.setProtectionType(0);
        if (l.getProtectionTimer() < HOLD_MIN) l.setProtectionTimer(HOLD);
        if (l.getHealth() <= 0) return;
        NBTTagCompound data = l.getEntityData();
        if (!data.hasKey(HOME)) data.setIntArray(HOME, new int[] { (int) l.posX, (int) l.posY, (int) l.posZ });
        int phase = phase(l);
        if (phase == 2) {
            fly(l, data.getIntArray(HOME));
            pullStaffShots(l);
        } else if (phase == 3) lunarExplosions(l);
    }

    /** Only the weapon kind of the phase hurts her; a player hitting with another kind gets a hint (a step of Combat, before the other hit rules). */
    public static void onAttack(LivingAttackEvent e) {
        if (!(e.entityLiving instanceof EntityLadyLuna) || e.entityLiving.worldObj.isRemote) return;
        EntityLadyLuna l = (EntityLadyLuna) e.entityLiving;
        int phase = phase(l);
        if (hurts(phase, WeaponKind.of(e.source))) return;
        if (e.source.getEntity() instanceof EntityPlayer && l.ticksExisted % 10 == 0) Nightmare.hint((EntityPlayer) e.source.getEntity(), "luna_" + phase);
        e.setCanceled(true);
    }

    /** Lunar Shards to everyone near her (a step of Combat). */
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.entityLiving instanceof EntityLadyLuna) || e.entityLiving.worldObj.isRemote) return;
        Entity l = e.entityLiving;
        for (Object o : l.worldObj.getEntitiesWithinAABB(EntityPlayer.class, l.boundingBox.expand(SHARD_AREA, 32, SHARD_AREA)))
            DreUtil.give((EntityPlayer) o, DreamItem.stack(DreamItem.LUNAR_SHARD, SHARDS));
    }

    // ---------------------------------------------------------------- phase 2: flight, staff shots home in on her

    private static void fly(EntityLadyLuna l, int[] home) {
        NBTTagCompound t = l.getEntityData();
        double wx = t.getDouble(WAY_X), wy = t.getDouble(WAY_Y), wz = t.getDouble(WAY_Z);
        int cool = t.getInteger(WAY_COOL) - 1;
        double dx = wx - l.posX, dy = wy - l.posY, dz = wz - l.posZ, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (cool <= 0 || d < 1.5 || !t.hasKey(WAY_X)) { // a new waypoint often and sharply
            wx = home[0] + (l.getRNG().nextDouble() * 2 - 1) * 12;
            wy = home[1] + 4 + l.getRNG().nextDouble() * 7;
            wz = home[2] + (l.getRNG().nextDouble() * 2 - 1) * 12;
            t.setDouble(WAY_X, wx);
            t.setDouble(WAY_Y, wy);
            t.setDouble(WAY_Z, wz);
            cool = 10 + l.getRNG().nextInt(25);
            dx = wx - l.posX;
            dy = wy - l.posY;
            dz = wz - l.posZ;
            d = Math.max(0.1, Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        t.setInteger(WAY_COOL, cool);
        l.getNavigator().clearPathEntity();
        l.motionX += dx / d * 0.12;
        l.motionY += dy / d * 0.12 + 0.08; // cancels the fall
        l.motionZ += dz / d * 0.12;
        double v = Math.sqrt(l.motionX * l.motionX + l.motionY * l.motionY + l.motionZ * l.motionZ);
        if (v > 0.7) {
            l.motionX *= 0.7 / v;
            l.motionY *= 0.7 / v;
            l.motionZ *= 0.7 / v;
        }
        l.fallDistance = 0;
        l.renderYawOffset = l.rotationYaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90;
        if (l.ticksExisted % 4 == 0) ((WorldServer) l.worldObj).func_147487_a("fireworksSpark", l.posX, l.posY + 1.2, l.posZ, 2, 0.4, 0.2, 0.4, 0.01);
    }

    private static void pullStaffShots(EntityLadyLuna l) {
        for (Object o : l.worldObj.getEntitiesWithinAABBExcludingEntity(l, l.boundingBox.expand(32, 24, 32))) {
            Entity p = (Entity) o;
            if (!(p instanceof EntityBouncingProjectile) && !(p instanceof EntityEvernightProjectile)) continue;
            double v = Math.sqrt(p.motionX * p.motionX + p.motionY * p.motionY + p.motionZ * p.motionZ);
            double dx = l.posX - p.posX, dy = l.posY + l.height / 2 - p.posY, dz = l.posZ - p.posZ, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 0.1 || v < 0.05) continue;
            p.motionX = p.motionX * 0.6 + dx / d * v * 0.4;
            p.motionY = p.motionY * 0.6 + dy / d * v * 0.4;
            p.motionZ = p.motionZ * 0.6 + dz / d * v * 0.4;
            p.velocityChanged = true;
        }
    }

    // ---------------------------------------------------------------- phase 3: lunar explosions under the players

    private static void lunarExplosions(EntityLadyLuna l) {
        NBTTagCompound t = l.getEntityData();
        WorldServer ws = (WorldServer) l.worldObj;
        List<double[]> marks = new ArrayList<double[]>();
        int[] raw = t.getIntArray(MARKS); // x*8, y*8, z*8, explosion tick
        for (int i = 0; i + 3 < raw.length; i += 4) marks.add(new double[] { raw[i] / 8.0, raw[i + 1] / 8.0, raw[i + 2] / 8.0, raw[i + 3] });
        for (Iterator<double[]> it = marks.iterator(); it.hasNext();) {
            double[] m = it.next();
            if (l.ticksExisted >= m[3]) {
                l.worldObj.newExplosion(l, m[0], m[1], m[2], 3.0F, false, false);
                it.remove();
            } else if (l.ticksExisted % 3 == 0) ws.func_147487_a("witchMagic", m[0], m[1] + 0.3, m[2], 6, 0.6, 0.1, 0.6, 0);
        }
        if (l.ticksExisted % 50 == 0) { // a mark under every player nearby, the explosion 1.5 s later
            for (Object o : l.worldObj.getEntitiesWithinAABB(EntityPlayer.class, l.boundingBox.expand(24, 12, 24)))
                marks.add(new double[] { ((EntityPlayer) o).posX, ((EntityPlayer) o).boundingBox.minY, ((EntityPlayer) o).posZ, l.ticksExisted + 30 });
            l.worldObj.playSoundAtEntity(l, "mob.wither.shoot", 1.0F, 1.4F);
        }
        int[] out = new int[marks.size() * 4];
        for (int i = 0; i < marks.size(); i++) {
            double[] m = marks.get(i);
            out[i * 4] = (int) (m[0] * 8);
            out[i * 4 + 1] = (int) (m[1] * 8);
            out[i * 4 + 2] = (int) (m[2] * 8);
            out[i * 4 + 3] = (int) m[3];
        }
        t.setIntArray(MARKS, out);
    }
}
