package com.divinerpgextended.boss;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.divinerpg.blocks.vanilla.BlockAyeracoBeam;
import net.divinerpg.entities.vanilla.EntityAyeraco;
import net.divinerpg.entities.vanilla.EntityAyeracoRed;
import net.divinerpg.entities.vanilla.EntityEnderTriplets;
import net.divinerpg.entities.vanilla.EntityEnderWatcher;
import net.divinerpg.utils.items.VanillaItemsWeapons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.divinerpgextended.gear.EnderColors;
import com.divinerpgextended.gear.EnderGear;
import com.divinerpgextended.ranged.NetherArsenal;
import com.divinerpgextended.world.WorldGenOuterLairs;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The Ayeraco aerie horde (far End island) - five dragons circle in a wide
 * circle high above the island and swoop at the player in turn. A swooping one stays near for {@link #ENGAGE_TICKS} ticks,
 * circling the target, and attacks:
 * <ul>
 * <li>void flame breath (purple) - a cone that slowly turns to follow the target (you can step aside), burns with
 * void burning; while the dragon breathes, its mouth is open - damage to it x{@link #BREATH_VULN};</li>
 * <li>a lobbed void flame projectile - falls on the target's spot, explodes and leaves burning ground for 5 seconds;</li>
 * <li>a bite if you come up close.</li>
 * </ul>
 * When the pack thins out (three or fewer), they swoop two at a time. The flame is fire damage: a fire resistance potion saves you. Every
 * {@link #ADD_EVERY} ticks the pack calls End reinforcements (triplets and watchers, no more than {@link #MAX_ADDS}); other
 * hostile mobs on the island are absent while the fight lasts: on summon and then once a second they vanish. End Bow: x{@link #BOW_K},
 * through the blue one's shield, and the void anchor - a shot one is pulled down for {@link #ANCHOR_TICKS} ticks toward the shooter's height, and
 * the shooter's void step leads straight to it ({@link EnderGear}). Healing: the pillar and the green one do not heal one the player hit in
 * the last {@link #NO_HEAL} ticks.
 * Auras of the living by color work on the whole pack: green heals the others; blue deflects projectiles; red - rage
 * (damage x1.5); yellow - the pack is faster, hits slow; purple throws a packmate to the player. Nest pillars:
 * five colored pillars on the obsidian towers of the island; while the color's pillar is intact, its Ayeraco regenerates. Heart of the horde:
 * the last survivor takes the auras of the fallen and hits harder. End armor of the same color ({@link EnderColors}) removes this Ayeraco's
 * aura from the wearer and strengthens hits against it. Divine beams (beam blocks from the horn) are removed after the fight.
 */
public class AyeracoHorde {

    public static final String TAG = "dreHorde", CX = "dreHordeX", CY = "dreHordeY", CZ = "dreHordeZ";
    public static final String PH = "dreHordePh", UNTIL = "dreHordeUntil", NEXT = "dreHordeAtk", BREATH = "dreHordeBreath", AIM_YAW = "dreHordeYaw",
        AIM_PITCH = "dreHordePitch";

    /** Pack colors in pillar order. */
    public enum Hue {
        GREEN, BLUE, RED, YELLOW, PURPLE;

        public static Hue of(Entity e) {
            String n = e.getClass().getSimpleName();
            for (Hue h : values()) if (n.toUpperCase().endsWith(h.name())) return h;
            return null;
        }

        /** Pillar block color (stained clay). */
        public int clay() {
            switch (this) {
                case GREEN: return 5;
                case BLUE: return 11;
                case RED: return 14;
                case YELLOW: return 4;
                default: return 10;
            }
        }
    }

    /** Pack circle: radius, height above the floor, angular speed. */
    public static final double ORBIT_R = 36, ORBIT_H = 20, ORBIT_W = 0.012, LEASH = 64;
    /** Swoop: at what distance from the target and above it it holds. */
    public static final double PERCH = 9, PERCH_UP = 5;
    public static final int APPROACH_TICKS = 100, ENGAGE_TICKS = 160, RETREAT_TICKS = 50, STAGGER = 50;
    /** Pillars: ring of towers, tower height above the floor, clay pillar height. */
    public static final int PILLAR_RING = 36, PILLAR_LIFT = 8, PILLAR_H = 5;
    /** Breath: duration (the first BREATH_WIND - a windup without damage), range, half-angle of the cone, damage per 5 ticks. */
    public static final int BREATH_TICKS = 50, BREATH_WIND = 12;
    public static final double BREATH_RANGE = 13, BREATH_CONE = 0.32;
    public static final float BREATH_DMG = 2F, MORTAR_DMG = 5F, FIRE_DMG = 2F, BITE_RANGE = 4.5F, BURN_DMG = 1F;
    /** Healing: fraction of health per second from the pillar, green - health per second; after a player hit it is not healed for this many ticks. */
    public static final float PILLAR_HEAL = 0.004F, GREEN_HEAL = 1F;
    public static final int NO_HEAL = 100;
    /** End of the no-heal window after a player's hit (world time, long). Not EarlyWeapons.NO_HEAL - that is the Poison Saber's mark. */
    static final String NO_HEAL_UNTIL = "dreHordeNoHeal";
    /** Mouth open (breathing) - damage to the dragon xBREATH_VULN; End Bow - xBOW_K and the anchor for ANCHOR_TICKS ticks. */
    public static final float BREATH_VULN = 1.5F, BOW_K = 2F;
    public static final int ANCHOR_TICKS = 60, BURN_TICKS = 60;
    /** Reinforcements: once per this many ticks, no more than this many alive. */
    public static final int ADD_EVERY = 400, MAX_ADDS = 3;
    public static final String ADD = "dreHordeAdd", ANCHOR = "dreHordeAnchor", ANCHOR_Y = "dreHordeAnchorY", ANCHOR_BY = "dreHordeAnchorBy",
        BURN = "dreVoidBurn";
    /** Lobbed projectile: flight time, gravity; burning ground - how many ticks. */
    public static final int MORTAR_FLIGHT = 30, FIRE_TICKS = 100;
    static final double MORTAR_G = 0.04;
    public static final int ORBIT = 0, APPROACH = 1, ENGAGE = 2, RETREAT = 3;

    /** Lobbed projectile in flight. */
    static final class Mortar {
        double x, y, z, vx, vy, vz;
        /** null - its world unloaded while it flew (it burns like one from a fallen Ayeraco). */
        EntityLiving owner;
        int age;

        Mortar(EntityLiving owner) {
            this.owner = owner;
        }
    }

    /** Pack state (by the aerie center). */
    static final class Pack {
        final int x, y, z;
        int turn;
        long nextDive, nextPurple, nextAdd;
        boolean seen;
        final Set<Hue> fallen = EnumSet.noneOf(Hue.class);
        final List<EntityLiving> alive = new ArrayList<EntityLiving>();
        long aliveAt = -1;
        final List<Mortar> mortars = new ArrayList<Mortar>();
        /** Burning ground: {x, y, z, until which tick}; who set it on fire - in fireOwners. */
        final List<double[]> fires = new ArrayList<double[]>();
        final List<EntityLiving> fireOwners = new ArrayList<EntityLiving>();

        Pack(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    static final Map<Long, Pack> PACKS = new HashMap<Long, Pack>();

    static long key(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }

    public static boolean member(Entity e) {
        return e instanceof EntityAyeraco && e.getEntityData().getBoolean(TAG);
    }

    static Pack pack(EntityLiving e) {
        NBTTagCompound d = e.getEntityData();
        int x = d.getInteger(CX), y = d.getInteger(CY), z = d.getInteger(CZ);
        Pack p = PACKS.get(key(x, z));
        if (p == null) PACKS.put(key(x, z), p = new Pack(x, y, z));
        p.seen = true;
        return p;
    }

    /** Living Ayeraco of the pack (once per tick). */
    static List<EntityLiving> alive(Pack p, World w) {
        long now = w.getTotalWorldTime();
        if (p.aliveAt == now) return p.alive;
        p.aliveAt = now;
        p.alive.clear();
        for (Object o : w.getEntitiesWithinAABB(EntityAyeraco.class, AxisAlignedBB.getBoundingBox(p.x - LEASH - 8, p.y - 24, p.z - LEASH - 8, p.x + LEASH + 8,
            p.y + 64, p.z + LEASH + 8))) {
            EntityLiving e = (EntityLiving) o;
            if (member(e) && e.isEntityAlive()) p.alive.add(e);
        }
        return p.alive;
    }

    static boolean heart(Pack p, World w) {
        return alive(p, w).size() == 1 && p.fallen.size() >= 4;
    }

    /** Whether the color's aura is active: such an Ayeraco is alive or it fell and the last one remained (heart of the horde). */
    static boolean aura(Pack p, World w, Hue h) {
        for (EntityLiving e : alive(p, w)) if (Hue.of(e) == h) return true;
        return heart(p, w) && p.fallen.contains(h);
    }

    static EntityPlayer target(Pack p, World w) {
        EntityPlayer best = null;
        double bd = 72 * 72;
        for (Object o : w.playerEntities) {
            EntityPlayer pl = (EntityPlayer) o;
            if (pl.capabilities.isCreativeMode || pl.isDead) continue;
            double d = (pl.posX - p.x) * (pl.posX - p.x) + (pl.posZ - p.z) * (pl.posZ - p.z);
            if (d < bd) {
                bd = d;
                best = pl;
            }
        }
        return best;
    }

    public static int phase(Entity e) {
        return e.getEntityData().getInteger(PH);
    }

    public static void phase(Entity e, int ph, long until) {
        e.getEntityData().setInteger(PH, ph);
        e.getEntityData().setLong(UNTIL, until);
    }

    /** How many swoop at once: one at a time, with three or fewer - two at a time. */
    public static int maxEngaged(int alive) {
        return alive <= 3 ? 2 : 1;
    }

    static int engaged(List<EntityLiving> all) {
        int n = 0;
        for (EntityLiving m : all) if (phase(m) == APPROACH || phase(m) == ENGAGE) n++;
        return n;
    }

    // ---------------- flight

    /**
     * Divine's wait branch of EntityAyeraco.updateAITasks: while its waitTick is above zero the dragon flies at (moveX, DIVINE_CLIMB,
     * moveZ), and the jump up (teleportRandomUp) comes only after it lost its "attacks" mark (a hit by a player at point blank, its own
     * bite).
     */
    static final double DIVINE_CLIMB = 0.3;
    static final int DIVINE_WAIT = 2, RED_HEAL_HOLD = 2;
    /** Divine's half-health pulses on the pack: blue - strength III for one tick, yellow - speed II for one tick. */
    static final int PULSE_STRENGTH = 2, PULSE_SPEED = 1;

    /**
     * A horde dragon's turn (a step of LivingTicks, on the server, before Divine's AI of this tick; as Divine's updateAITasks, not while it
     * dies). {@link #steer} sets its flight and attacks, then Divine's own AI is driven to fly it there: its AI tasks are removed (no
     * pathing, no melee of its own), its wait branch is held open with steer's horizontal velocity, the vertical part beyond the branch's
     * fixed climb is moved here, its "attacks" mark is kept (no jump up into the abyss: as before, a horde dragon never makes Divine's
     * jump), the red one's healing pulse is held and the blue and yellow pulses from last tick are taken off.
     */
    public static void onUpdate(LivingUpdateEvent e) {
        if (!member(e.entityLiving) || e.entityLiving.getHealth() <= 0) return;
        EntityAyeraco a = (EntityAyeraco) e.entityLiving;
        dropTasks(a.tasks);
        dropTasks(a.targetTasks);
        dropPulses(a);
        steer(a);
        a.attacks = true;
        a.waitTick = DIVINE_WAIT;
        a.moveX = a.motionX;
        a.moveZ = a.motionZ;
        if (a.motionY != DIVINE_CLIMB) a.moveEntity(0, a.motionY - DIVINE_CLIMB, 0);
        if (a instanceof EntityAyeracoRed) ((EntityAyeracoRed) a).healTick = RED_HEAL_HOLD;
    }

    /** All AI tasks of the dragon go (running ones are reset): the horde flies by steer alone. */
    static void dropTasks(EntityAITasks tasks) {
        if (tasks.taskEntries.isEmpty()) return;
        for (Object o : new ArrayList<Object>((List<?>) tasks.taskEntries)) tasks.removeTask(((EntityAITasks.EntityAITaskEntry) o).action);
    }

    /** Divine's one-tick ability pulses at half health (blue strength, yellow speed) are taken off: the horde has its own auras. */
    static void dropPulses(EntityLivingBase a) {
        PotionEffect s = a.getActivePotionEffect(Potion.damageBoost);
        if (s != null && s.getDuration() <= 1 && s.getAmplifier() == PULSE_STRENGTH) a.removePotionEffect(Potion.damageBoost.id);
        PotionEffect v = a.getActivePotionEffect(Potion.moveSpeed);
        if (v != null && v.getDuration() <= 1 && v.getAmplifier() == PULSE_SPEED) a.removePotionEffect(Potion.moveSpeed.id);
    }

    public static boolean steer(EntityLiving e) {
        if (!member(e) || e.worldObj.isRemote) return false;
        World w = e.worldObj;
        Pack p = pack(e);
        List<EntityLiving> all = alive(p, w);
        int idx = Math.max(0, all.indexOf(e)), n = Math.max(1, all.size());
        long now = w.getTotalWorldTime();
        EntityPlayer t = target(p, w);
        double speedK = aura(p, w, Hue.YELLOW) ? 1.4 : 1.0;
        NBTTagCompound d = e.getEntityData();
        // swoop queue: the next one around the circle among those circling
        if (t != null && now >= p.nextDive && engaged(all) < maxEngaged(all.size())) {
            for (int k = 1; k <= n; k++) {
                int j = (p.turn + k) % n;
                EntityLiving m = all.get(j);
                if (phase(m) != ORBIT) continue;
                p.turn = j;
                phase(m, APPROACH, now + APPROACH_TICKS);
                p.nextDive = now + (long) (STAGGER / speedK);
                break;
            }
        }
        int ph = phase(e);
        if (t == null && ph != ORBIT) phase(e, ph = ORBIT, now);
        if (d.getLong(ANCHOR) > now) {
            // void anchor: hangs in place, sliding to the shooter's height, does not attack
            double ay = d.getDouble(ANCHOR_Y), dy = ay - e.posY;
            e.motionX *= 0.3;
            e.motionZ *= 0.3;
            e.motionY = MathHelper.clamp_double(dy * 0.2, -0.35, 0.1) + 0.08;
            e.fallDistance = 0;
            if (e.worldObj instanceof WorldServer && now % 3 == 0)
                ((WorldServer) e.worldObj).func_147487_a("portal", e.posX, e.posY + e.height / 2, e.posZ, 8, e.width / 2, e.height / 2, e.width / 2, 0.3);
            return true;
        }
        double ang = now * ORBIT_W + idx * Math.PI * 2 / n;
        double ox = p.x + 0.5 + Math.cos(ang) * ORBIT_R, oz = p.z + 0.5 + Math.sin(ang) * ORBIT_R, oy = p.y + ORBIT_H + (idx % 2) * 5;
        double tx = ox, ty = oy, tz = oz, speed = 0.5 * speedK;
        boolean face = false;
        if (ph == APPROACH) {
            double[] at = perch(e, t, 0);
            tx = at[0];
            ty = at[1];
            tz = at[2];
            speed = 0.8 * speedK;
            double ex = e.posX - tx, ey = e.posY - ty, ez = e.posZ - tz;
            if (ex * ex + ey * ey + ez * ez < 3 * 3 || now > d.getLong(UNTIL)) {
                phase(e, ENGAGE, now + ENGAGE_TICKS);
                d.setLong(NEXT, now + 15);
            }
        } else if (ph == ENGAGE) {
            double[] at = perch(e, t, 0.02);
            tx = at[0];
            ty = at[1];
            tz = at[2];
            speed = 0.25 * speedK;
            face = true;
            boolean breathing = d.getLong(BREATH) > now;
            if (breathing) breathe(e, p, t, now);
            else if (now >= d.getLong(NEXT)) attack(e, p, t, now);
            if (!breathing && now > d.getLong(UNTIL)) phase(e, RETREAT, now + RETREAT_TICKS);
        } else if (ph == RETREAT) {
            speed = 0.6 * speedK;
            if (now > d.getLong(UNTIL)) phase(e, ORBIT, now);
        }
        // leash: far from the aerie or below it - back to the circle
        double hx = e.posX - p.x, hz = e.posZ - p.z;
        if (hx * hx + hz * hz > LEASH * LEASH || e.posY < p.y - 8) {
            tx = ox;
            ty = oy;
            tz = oz;
            speed = 1.0;
            face = false;
        }
        double dx = tx - e.posX, dy = ty - e.posY, dz = tz - e.posZ, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double v = Math.min(speed, len * 0.3);
        if (len > 0.01) {
            e.motionX = dx / len * v;
            e.motionY = dy / len * v + 0.08; // thrust against gravity (the mob's motion will add it)
            e.motionZ = dz / len * v;
        }
        if (face && t != null) {
            e.rotationYaw = e.renderYawOffset = e.rotationYawHead = d.getLong(BREATH) > now ? d.getFloat(AIM_YAW)
                : (float) (Math.atan2(t.posZ - e.posZ, t.posX - e.posX) * 180 / Math.PI) - 90F;
        } else if (len > 0.01) {
            e.rotationYaw = e.renderYawOffset = e.rotationYawHead = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F;
        }
        e.fallDistance = 0;
        return true;
    }

    /** Swoop point: at PERCH from the target on the dragon's side, higher by PERCH_UP; turn - shift along the circle (circling). */
    static double[] perch(EntityLiving e, EntityPlayer t, double turn) {
        if (t == null) return new double[] { e.posX, e.posY, e.posZ };
        double a = Math.atan2(e.posZ - t.posZ, e.posX - t.posX) + turn;
        return new double[] { t.posX + Math.cos(a) * PERCH, t.posY + PERCH_UP, t.posZ + Math.sin(a) * PERCH };
    }

    /** Dragon's mouth: in front of the head. */
    static Vec3 mouth(EntityLiving e) {
        float yaw = e.rotationYawHead * (float) Math.PI / 180F;
        return Vec3.createVectorHelper(e.posX - MathHelper.sin(yaw) * e.width * 0.8, e.posY + e.height * 0.55, e.posZ + MathHelper.cos(yaw) * e.width * 0.8);
    }

    /** Fire damage from the dragon: a fire resistance potion extinguishes it. */
    public static DamageSource fire(Entity e) {
        return new EntityDamageSource("dre.ayeracoFire", e) {

            {
                setFireDamage();
            }
        };
    }

    /** Flame without a dragon (the dragon fell but the ground still burns). */
    public static DamageSource voidFire() {
        return new DamageSource("dre.voidBurn") {

            {
                setFireDamage();
            }
        };
    }

    /** Void burning: purple flame on the player, damage every half second; fire resistance extinguishes it. */
    public static void burn(EntityPlayer p, int ticks) {
        long until = p.worldObj.getTotalWorldTime() + ticks;
        if (p.getEntityData().getLong(BURN) < until) p.getEntityData().setLong(BURN, until);
    }

    public static boolean burning(EntityPlayer p) {
        return p.getEntityData().getLong(BURN) > p.worldObj.getTotalWorldTime();
    }

    /** Void burning tick for the world's players (once per 10 ticks). */
    static void tickBurn(World w) {
        long now = w.getTotalWorldTime();
        for (Object o : w.playerEntities) {
            EntityPlayer pl = (EntityPlayer) o;
            if (!burning(pl)) continue;
            if (w instanceof WorldServer)
                ((WorldServer) w).func_147487_a("witchMagic", pl.posX, pl.boundingBox.minY + pl.height / 2, pl.posZ, 6, 0.3, 0.6, 0.3, 0.01);
            if (pl.isInWater() || pl.capabilities.isCreativeMode) pl.getEntityData().removeTag(BURN);
            else if (now % 10 == 0) pl.attackEntityFrom(voidFire(), BURN_DMG);
        }
    }

    /** Attack choice: up close - bite, within breath range - breath more often, otherwise a lobbed projectile. */
    static void attack(EntityLiving e, Pack p, EntityPlayer t, long now) {
        NBTTagCompound d = e.getEntityData();
        double dist = e.getDistanceToEntity(t);
        d.setLong(NEXT, now + 45 + e.getRNG().nextInt(25));
        if (dist < BITE_RANGE) {
            e.attackEntityAsMob(t);
            if (aura(p, e.worldObj, Hue.YELLOW) && !EnderColors.wears(t, Hue.YELLOW)) t.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
        } else if (dist <= BREATH_RANGE && e.getRNG().nextInt(100) < 60) {
            startBreath(e, t, now);
        } else {
            launch(e, p, t);
        }
    }

    public static void startBreath(EntityLiving e, EntityPlayer t, long now) {
        NBTTagCompound d = e.getEntityData();
        d.setLong(BREATH, now + BREATH_TICKS);
        Vec3 m = mouth(e);
        double dx = t.posX - m.xCoord, dy = t.posY + t.getEyeHeight() * 0.6 - m.yCoord, dz = t.posZ - m.zCoord;
        d.setFloat(AIM_YAW, (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F);
        d.setFloat(AIM_PITCH, (float) -(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI));
        e.worldObj.playSoundAtEntity(e, "mob.ghast.charge", 3F, 0.6F);
    }

    /** Breath direction (unit vector) from the aim angle. */
    static Vec3 aimDir(Entity e) {
        float yaw = e.getEntityData().getFloat(AIM_YAW) * (float) Math.PI / 180F, pitch = e.getEntityData().getFloat(AIM_PITCH) * (float) Math.PI / 180F;
        return Vec3.createVectorHelper(-MathHelper.sin(yaw) * MathHelper.cos(pitch), -MathHelper.sin(pitch), MathHelper.cos(yaw) * MathHelper.cos(pitch));
    }

    /** Breath tick: the aim slowly turns to follow the target; after the windup - flame and damage to everyone in the cone once per 5 ticks. */
    public static void breathe(EntityLiving e, Pack p, EntityPlayer t, long now) {
        NBTTagCompound d = e.getEntityData();
        long end = d.getLong(BREATH);
        Vec3 m = mouth(e);
        if (t != null) {
            double dx = t.posX - m.xCoord, dy = t.posY + t.getEyeHeight() * 0.6 - m.yCoord, dz = t.posZ - m.zCoord;
            float wantYaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F, wantPitch = (float) -(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);
            d.setFloat(AIM_YAW, d.getFloat(AIM_YAW) + MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(wantYaw - d.getFloat(AIM_YAW)), -2.5F, 2.5F));
            d.setFloat(AIM_PITCH, d.getFloat(AIM_PITCH) + MathHelper.clamp_float(wantPitch - d.getFloat(AIM_PITCH), -2F, 2F));
        }
        Vec3 dir = aimDir(e);
        WorldServer ws = e.worldObj instanceof WorldServer ? (WorldServer) e.worldObj : null;
        boolean wind = now < end - BREATH_TICKS + BREATH_WIND;
        if (ws != null) {
            if (wind) ws.func_147487_a("witchMagic", m.xCoord, m.yCoord, m.zCoord, 6, 0.2, 0.2, 0.2, 0.01);
            else if (now % 2 == 0) {
                for (int i = 1; i <= 12; i++) {
                    double k = i * BREATH_RANGE / 12, s = 0.15 + k * BREATH_CONE * 0.5;
                    ws.func_147487_a(i % 2 == 0 ? "witchMagic" : "portal", m.xCoord + dir.xCoord * k, m.yCoord + dir.yCoord * k, m.zCoord + dir.zCoord * k, 3, s, s, s,
                        i % 2 == 0 ? 0.02 : 0.3);
                }
            }
        }
        if (wind || now % 5 != 0) return;
        if (now % 20 == 0) e.worldObj.playSoundAtEntity(e, "mob.ghast.fireball", 2F, 0.7F);
        for (EntityPlayer pl : inCone(e.worldObj, m, dir, BREATH_RANGE, BREATH_CONE)) {
            if (pl.attackEntityFrom(fire(e), BREATH_DMG)) burn(pl, BURN_TICKS);
        }
    }

    /** Players in the cone: from apex m along direction dir for range, half-angle cone (rad). */
    public static List<EntityPlayer> inCone(World w, Vec3 m, Vec3 dir, double range, double cone) {
        List<EntityPlayer> out = new ArrayList<EntityPlayer>();
        for (Object o : w.playerEntities) {
            EntityPlayer pl = (EntityPlayer) o;
            if (pl.capabilities.isCreativeMode || !pl.isEntityAlive()) continue;
            double vx = pl.posX - m.xCoord, vy = pl.posY + pl.height / 2 - m.yCoord, vz = pl.posZ - m.zCoord, len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (len > range + 0.5 || len < 0.01) continue;
            double cos = (vx * dir.xCoord + vy * dir.yCoord + vz * dir.zCoord) / len;
            // the player's body is ~0.6 wide: up close the cone is narrow - we allow a margin of half a body
            if (cos >= Math.cos(cone + Math.atan2(0.6, len))) out.add(pl);
        }
        return out;
    }

    /** Lobbed fire projectile at the target's spot (with lead). */
    static void launch(EntityLiving e, Pack p, EntityPlayer t) {
        Vec3 m = mouth(e);
        Mortar s = new Mortar(e);
        s.x = m.xCoord;
        s.y = m.yCoord;
        s.z = m.zCoord;
        // lead by the shift per tick (the player's velocity on the server is knockback and junk, the client sets it), no further than 4 blocks
        double lx = MathHelper.clamp_double((t.posX - t.prevPosX) * 8, -4, 4), lz = MathHelper.clamp_double((t.posZ - t.prevPosZ) * 8, -4, 4);
        double tx = t.posX + lx, ty = t.boundingBox.minY, tz = t.posZ + lz;
        s.vx = (tx - s.x) / MORTAR_FLIGHT;
        s.vz = (tz - s.z) / MORTAR_FLIGHT;
        s.vy = (ty - s.y) / MORTAR_FLIGHT + 0.5 * MORTAR_G * MORTAR_FLIGHT;
        p.mortars.add(s);
        e.worldObj.playSoundAtEntity(e, "mob.ghast.fireball", 2F, 0.5F);
    }

    /** Projectile flight and burning ground (every tick). */
    static void tickFire(World w, Pack p) {
        long now = w.getTotalWorldTime();
        WorldServer ws = w instanceof WorldServer ? (WorldServer) w : null;
        for (Iterator<Mortar> it = p.mortars.iterator(); it.hasNext();) {
            Mortar s = it.next();
            s.age++;
            s.x += s.vx;
            s.y += s.vy;
            s.z += s.vz;
            s.vy -= MORTAR_G;
            if (ws != null) {
                ws.func_147487_a("witchMagic", s.x, s.y, s.z, 4, 0.15, 0.15, 0.15, 0.01);
                ws.func_147487_a("portal", s.x, s.y, s.z, 3, 0.1, 0.1, 0.1, 0.2);
            }
            int bx = MathHelper.floor_double(s.x), by = MathHelper.floor_double(s.y), bz = MathHelper.floor_double(s.z);
            boolean hitBlock = w.blockExists(bx, by, bz) && w.getBlock(bx, by, bz).getCollisionBoundingBoxFromPool(w, bx, by, bz) != null;
            boolean hitPlayer = false;
            for (Object o : w.playerEntities) {
                EntityPlayer pl = (EntityPlayer) o;
                if (!pl.capabilities.isCreativeMode && pl.boundingBox.expand(0.4, 0.4, 0.4).isVecInside(Vec3.createVectorHelper(s.x, s.y, s.z))) hitPlayer = true;
            }
            if (hitBlock || hitPlayer) {
                explode(w, p, s, hitBlock ? by + 1 : s.y);
                it.remove();
            } else if (s.age > MORTAR_FLIGHT * 3 || s.y < 0) it.remove();
        }
        for (int i = p.fires.size() - 1; i >= 0; i--) {
            double[] f = p.fires.get(i);
            if (now > f[3]) {
                p.fires.remove(i);
                p.fireOwners.remove(i);
                continue;
            }
            if (now % 5 != 0) continue;
            if (ws != null) {
                ws.func_147487_a("witchMagic", f[0], f[1] + 0.1, f[2], 8, 1.0, 0.1, 1.0, 0.01);
                ws.func_147487_a("portal", f[0], f[1] + 0.3, f[2], 6, 0.8, 0.2, 0.8, 0.2);
            }
            if (now % 10 != 0) continue;
            EntityLiving owner = p.fireOwners.get(i);
            for (Object o : w.playerEntities) {
                EntityPlayer pl = (EntityPlayer) o;
                double dx = pl.posX - f[0], dz = pl.posZ - f[2];
                if (pl.capabilities.isCreativeMode || dx * dx + dz * dz > 1.8 * 1.8 || Math.abs(pl.boundingBox.minY - f[1]) > 1.5) continue;
                if (pl.attackEntityFrom(owner != null && owner.isEntityAlive() ? fire(owner) : voidFire(), FIRE_DMG)) burn(pl, BURN_TICKS / 2);
            }
        }
    }

    /** Projectile burst: flame around, damage falling off with distance, burning ground. Does not break blocks. */
    static void explode(World w, Pack p, Mortar s, double groundY) {
        if (w instanceof WorldServer) {
            ((WorldServer) w).func_147487_a("largeexplode", s.x, s.y, s.z, 1, 0, 0, 0, 0);
            ((WorldServer) w).func_147487_a("witchMagic", s.x, s.y, s.z, 40, 1.5, 0.6, 1.5, 0.05);
            ((WorldServer) w).func_147487_a("portal", s.x, s.y, s.z, 60, 1.5, 0.6, 1.5, 0.6);
        }
        w.playSoundEffect(s.x, s.y, s.z, "random.explode", 1.5F, 1.2F);
        for (Object o : w.playerEntities) {
            EntityPlayer pl = (EntityPlayer) o;
            if (pl.capabilities.isCreativeMode) continue;
            double dist = pl.getDistance(s.x, s.y, s.z);
            if (dist > 4) continue;
            float dmg = (float) (MORTAR_DMG * (1 - dist / 5.5));
            if (pl.attackEntityFrom(s.owner != null && s.owner.isEntityAlive() ? fire(s.owner) : voidFire(), dmg)) {
                burn(pl, BURN_TICKS);
                if (aura(p, w, Hue.YELLOW) && !EnderColors.wears(pl, Hue.YELLOW)) pl.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
            }
        }
        p.fires.add(new double[] { s.x, groundY, s.z, w.getTotalWorldTime() + FIRE_TICKS });
        p.fireOwners.add(s.owner);
    }

    /** Horde Ayeraco teleport: to a random point of the circle above the island, not into the abyss. */
    public static boolean blink(EntityLiving e) {
        if (!member(e) || e.worldObj.isRemote) return false;
        Pack p = pack(e);
        double a = e.getRNG().nextDouble() * Math.PI * 2, r = e.getRNG().nextDouble() * ORBIT_R;
        e.setPosition(p.x + 0.5 + Math.cos(a) * r, p.y + ORBIT_H + e.getRNG().nextInt(4), p.z + 0.5 + Math.sin(a) * r);
        e.worldObj.playSoundAtEntity(e, "mob.endermen.portal", 1F, 1F);
        return true;
    }

    // ---------------- pack: mark, auras, pillars

    /** An Ayeraco that appeared in the aerie (horde horn) becomes the horde: mark and aerie center. */
    public static void onJoin(EntityJoinWorldEvent e) {
        if (e.world.isRemote || !(e.entity instanceof EntityAyeraco) || e.entity.getEntityData().getBoolean(TAG)) return;
        if (e.world.provider.dimensionId != WorldGenOuterLairs.dim(WorldGenOuterLairs.AYERACO)) return;
        int[] c = WorldGenOuterLairs.nearest(e.world.getSeed(), WorldGenOuterLairs.AYERACO, e.entity.posX, e.entity.posZ);
        if (c == null) return;
        double dx = e.entity.posX - c[0], dz = e.entity.posZ - c[2];
        if (dx * dx + dz * dz > 80 * 80) return;
        NBTTagCompound d = e.entity.getEntityData();
        d.setBoolean(TAG, true);
        d.setInteger(CX, c[0]);
        d.setInteger(CY, c[1]);
        d.setInteger(CZ, c[2]);
        Pack p = PACKS.get(key(c[0], c[2]));
        if (p != null && alive(p, e.world).isEmpty()) PACKS.remove(key(c[0], c[2])); // a new pack - anew
        calm(e.world, c[0], c[1], c[2]); // summon: outsiders scatter
    }

    /** The color's pillar is intact: its column has at least one block of its clay. */
    static boolean pillar(World w, Pack p, Hue h) {
        int[] at = pillarAt(p.x, p.y, p.z, h);
        if (!w.blockExists(at[0], at[1], at[2])) return false; // the pillar chunk is not loaded - we do not load it for a check
        for (int y = at[1]; y < at[1] + PILLAR_H; y++) if (w.getBlock(at[0], y, at[2]) == Blocks.stained_hardened_clay && w.getBlockMetadata(at[0], y, at[2]) == h.clay()) return true;
        return false;
    }

    /** The color's pillar at the aerie with this center is intact. */
    public static boolean pillar(World w, int cx, int cy, int cz, Hue h) {
        return pillar(w, new Pack(cx, cy, cz), h);
    }

    /** Base of the color's clay pillar (at the top of the tower). */
    public static int[] pillarAt(int cx, int cy, int cz, Hue h) {
        double a = h.ordinal() * Math.PI * 2 / 5 + Math.PI / 10;
        return new int[] { cx + (int) Math.round(Math.cos(a) * PILLAR_RING), cy + PILLAR_LIFT + 1, cz + (int) Math.round(Math.sin(a) * PILLAR_RING) };
    }

    /**
     * A world unloads: the packs forget its Ayeraco (the living list is read again on the next tick; fires and projectiles keep burning and
     * flying, from then on as from a fallen Ayeraco). The pack itself stays: the fight goes on when the world is back. A step of WorldRules.
     */
    public static void onWorldUnload(WorldEvent.Unload e) {
        for (Pack p : PACKS.values()) {
            if (p.alive.removeIf(a -> a.worldObj == e.world)) p.aliveAt = -1;
            for (int i = 0; i < p.fireOwners.size(); i++) if (p.fireOwners.get(i) != null && p.fireOwners.get(i).worldObj == e.world) p.fireOwners.set(i, null);
            for (Mortar m : p.mortars) if (m.owner != null && m.owner.worldObj == e.world) m.owner = null;
        }
    }

    public static void onTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote || PACKS.isEmpty()
            || e.world.provider.dimensionId != WorldGenOuterLairs.dim(WorldGenOuterLairs.AYERACO)) return;
        long now = e.world.getTotalWorldTime();
        if (now % 2 == 0) tickBurn(e.world);
        for (Pack p : new ArrayList<Pack>(PACKS.values())) {
            tickFire(e.world, p);
            if (now % 20 != 0) continue;
            List<EntityLiving> all = alive(p, e.world);
            if (all.isEmpty()) {
                // the fight is over (they fell or left the arena): remove Divine beams and reinforcements while everything around is loaded
                if (p.seen && e.world.blockExists(p.x, p.y, p.z)) {
                    sweepBeams(e.world, p.x, p.y, p.z);
                    for (EntityLiving a : adds(e.world, p)) poof(a);
                    PACKS.remove(key(p.x, p.z));
                }
                continue;
            }
            calm(e.world, p);
            EntityPlayer t = target(p, e.world);
            if (t != null && now >= p.nextAdd) {
                if (p.nextAdd > 0) callAdd(e.world, p, t);
                p.nextAdd = now + ADD_EVERY;
            }
            boolean heart = heart(p, e.world);
            for (EntityLiving a : all) {
                Hue h = Hue.of(a);
                // pillar of its own color - regeneration
                boolean hit = a.getEntityData().getLong(NO_HEAL_UNTIL) >= now; // a player hit it recently - no healing
                if (h != null && !hit && pillar(e.world, p, h) && a.getHealth() < a.getMaxHealth()) {
                    a.heal(a.getMaxHealth() * PILLAR_HEAL);
                    beam(e.world, pillarAt(p.x, p.y, p.z, h), a);
                }
                // green heals the others (the heart - itself)
                if (aura(p, e.world, Hue.GREEN) && (h != Hue.GREEN || heart) && !hit && a.getHealth() < a.getMaxHealth()) a.heal(GREEN_HEAL);
                if (heart && a.getEntityData().getBoolean("dreHeartShown") == false) {
                    a.getEntityData().setBoolean("dreHeartShown", true);
                    a.addPotionEffect(new PotionEffect(Potion.resistance.id, 20 * 600, 0));
                    say(e.world, p, "dre.chat.horde_heart");
                }
            }
            // purple throws a packmate to the player
            if (t != null && aura(p, e.world, Hue.PURPLE) && now >= p.nextPurple && !EnderColors.wears(t, Hue.PURPLE) && all.size() > 1) {
                p.nextPurple = now + 160;
                EntityLiving m = all.get(e.world.rand.nextInt(all.size()));
                if (Hue.of(m) != Hue.PURPLE) {
                    m.setPosition(t.posX + e.world.rand.nextGaussian() * 3, t.posY + 4, t.posZ + e.world.rand.nextGaussian() * 3);
                    e.world.playSoundAtEntity(m, "mob.endermen.portal", 1F, 0.8F);
                }
            }
        }
    }

    /**
     * Remove Divine beam blocks around the aerie. The horn places five beams, each Ayeraco removes its own on death, but Divine does not save
     * the beam's position: after a rejoin, a chunk unload or the horde leaving the arena the beams stayed and piled up.
     */
    public static int sweepBeams(World w, int cx, int cy, int cz) {
        int r = WorldGenOuterLairs.RADIUS[WorldGenOuterLairs.AYERACO] + 20, n = 0;
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                if (!w.blockExists(x, cy, z)) continue;
                for (int y = cy - 4; y <= cy + 40; y++) {
                    if (w.getBlock(x, y, z) instanceof BlockAyeracoBeam) {
                        w.setBlockToAir(x, y, z);
                        n++;
                    }
                }
            }
        }
        return n;
    }

    static void beam(World w, int[] from, Entity to) {
        if (!(w instanceof WorldServer)) return;
        double fx = from[0] + 0.5, fy = from[1] + PILLAR_H, fz = from[2] + 0.5;
        for (int i = 1; i <= 8; i++) {
            double k = i / 9.0;
            ((WorldServer) w).func_147487_a("witchMagic", fx + (to.posX - fx) * k, fy + (to.posY + 1 - fy) * k, fz + (to.posZ - fz) * k, 1, 0, 0, 0, 0);
        }
    }

    static void say(World w, Pack p, String key) {
        for (Object o : w.playerEntities) {
            EntityPlayer pl = (EntityPlayer) o;
            if ((pl.posX - p.x) * (pl.posX - p.x) + (pl.posZ - p.z) * (pl.posZ - p.z) < 128 * 128)
                pl.addChatMessage(new ChatComponentTranslation(key));
        }
    }

    /** Blue deflects projectiles; hits on an Ayeraco with armor of its color are stronger; the green armor color suppresses healing. */
    public static void onAttack(LivingAttackEvent e) {
        if (!member(e.entityLiving) || e.entityLiving.worldObj.isRemote) return;
        Pack p = pack((EntityLiving) e.entityLiving);
        Entity shooter = e.source.getEntity();
        if (e.source.isProjectile() && aura(p, e.entityLiving.worldObj, Hue.BLUE) && !enderBow(shooter) && !NetherArsenal.maelstrom(e.source)
            && !(shooter instanceof EntityPlayer && EnderColors.wears((EntityPlayer) shooter, Hue.BLUE))) {
            e.setCanceled(true);
            e.entityLiving.worldObj.playSoundAtEntity(e.entityLiving, "random.anvil_land", 0.6F, 1.8F);
        }
    }

    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        Entity a = e.source.getEntity();
        // on the player: red's rage (fire too)
        if (e.entityLiving instanceof EntityPlayer && member(a)) {
            Pack p = pack((EntityLiving) a);
            if (aura(p, a.worldObj, Hue.RED) && !EnderColors.wears((EntityPlayer) e.entityLiving, Hue.RED)) e.ammount *= 1.5F;
            if (heart(p, a.worldObj)) e.ammount *= 1.3F;
            return;
        }
        // on the Ayeraco: the color of the player's armor
        if (member(e.entityLiving) && a instanceof EntityPlayer) {
            EntityPlayer pl = (EntityPlayer) a;
            Hue h = Hue.of(e.entityLiving);
            float k = 1F + 0.1F * EnderColors.count(pl, null);
            if (h != null && EnderColors.wears(pl, h)) k += 0.5F;
            long now = a.worldObj.getTotalWorldTime();
            NBTTagCompound d = e.entityLiving.getEntityData();
            // any player hit suppresses healing for a while; green armor - twice as long
            d.setLong(NO_HEAL_UNTIL, Math.max(d.getLong(NO_HEAL_UNTIL), now + (EnderColors.wears(pl, Hue.GREEN) ? NO_HEAL * 2 : NO_HEAL)));
            if (d.getLong(BREATH) > now) k *= BREATH_VULN; // mouth open
            if (e.source.isProjectile() && enderBow(pl)) {
                k *= BOW_K;
                d.setLong(ANCHOR, now + ANCHOR_TICKS);
                d.setDouble(ANCHOR_Y, pl.posY + 3);
                d.setString(ANCHOR_BY, pl.getUniqueID().toString());
                d.setLong(BREATH, 0); // the anchor interrupts the breath
                a.worldObj.playSoundAtEntity(e.entityLiving, "mob.endermen.portal", 1.5F, 0.6F);
            }
            e.ammount *= k;
        }
    }

    /** The shooter holds the End Bow. */
    static boolean enderBow(Entity shooter) {
        if (!(shooter instanceof EntityPlayer)) return false;
        ItemStack s = ((EntityPlayer) shooter).getHeldItem();
        return s != null && s.getItem() == VanillaItemsWeapons.enderBow;
    }

    /** The Ayeraco on this shooter's anchor that he is looking at (within 32 blocks, up to 30 degrees from the view), or null. */
    public static EntityLiving anchoredFor(EntityPlayer p) {
        long now = p.worldObj.getTotalWorldTime();
        Vec3 look = p.getLookVec();
        EntityLiving best = null;
        double bestCos = Math.cos(Math.toRadians(30));
        for (Object o : p.worldObj.getEntitiesWithinAABB(EntityAyeraco.class, p.boundingBox.expand(32, 32, 32))) {
            EntityLiving a = (EntityLiving) o;
            NBTTagCompound d = a.getEntityData();
            if (!a.isEntityAlive() || d.getLong(ANCHOR) <= now || !p.getUniqueID().toString().equals(d.getString(ANCHOR_BY))) continue;
            double vx = a.posX - p.posX, vy = a.posY + a.height / 2 - (p.posY + p.getEyeHeight()), vz = a.posZ - p.posZ, len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (len < 0.1 || len > 32) continue;
            double cos = (vx * look.xCoord + vy * look.yCoord + vz * look.zCoord) / len;
            if (cos > bestCos) {
                bestCos = cos;
                best = a;
            }
        }
        return best;
    }

    /** Horde reinforcements near this center. */
    static List<EntityLiving> adds(World w, Pack p) {
        List<EntityLiving> out = new ArrayList<EntityLiving>();
        int r = WorldGenOuterLairs.RADIUS[WorldGenOuterLairs.AYERACO] + 24;
        for (Object o : w.getEntitiesWithinAABB(EntityLiving.class,
            AxisAlignedBB.getBoundingBox(p.x - r, p.y - 40, p.z - r, p.x + r, p.y + 60, p.z + r))) {
            EntityLiving m = (EntityLiving) o;
            if (m.isEntityAlive() && m.getEntityData().getBoolean(ADD)) out.add(m);
        }
        return out;
    }

    static void poof(EntityLiving m) {
        if (m.worldObj instanceof WorldServer)
            ((WorldServer) m.worldObj).func_147487_a("portal", m.posX, m.posY + m.height / 2, m.posZ, 30, m.width / 2, m.height / 2, m.width / 2, 0.5);
        m.setDead();
    }

    /** Arena calm: while the fight lasts, there are no outside hostile mobs on the island (except reinforcements and the horde itself). @return removed */
    public static int calm(World w, int cx, int cy, int cz) {
        return calm(w, new Pack(cx, cy, cz));
    }

    static int calm(World w, Pack p) {
        int r = WorldGenOuterLairs.RADIUS[WorldGenOuterLairs.AYERACO] + 24, n = 0;
        for (Object o : w.getEntitiesWithinAABB(EntityLiving.class,
            AxisAlignedBB.getBoundingBox(p.x - r, p.y - 40, p.z - r, p.x + r, p.y + 60, p.z + r))) {
            EntityLiving m = (EntityLiving) o;
            if (!(m instanceof IMob) || m instanceof EntityAyeraco || m.getEntityData().getBoolean(ADD) || !m.isEntityAlive()) continue;
            poof(m);
            n++;
        }
        return n;
    }

    /** The pack calls End reinforcements to the target: a triplet or a watcher onto the island ground 5-9 blocks from the player. */
    public static EntityLiving callAdd(World w, Pack p, EntityPlayer t) {
        if (adds(w, p).size() >= MAX_ADDS) return null;
        EntityLiving m = w.rand.nextInt(3) == 0 ? new EntityEnderTriplets(w) : new EntityEnderWatcher(w);
        for (int tries = 0; tries < 12; tries++) {
            double a = w.rand.nextDouble() * Math.PI * 2, d = 5 + w.rand.nextDouble() * 4;
            int x = MathHelper.floor_double(t.posX + Math.cos(a) * d), z = MathHelper.floor_double(t.posZ + Math.sin(a) * d);
            int y = MathHelper.floor_double(t.posY) + 3;
            while (y > t.posY - 6 && !w.getBlock(x, y - 1, z).getMaterial().isSolid()) y--;
            if (!w.getBlock(x, y - 1, z).getMaterial().isSolid()) continue;
            m.setLocationAndAngles(x + 0.5, y, z + 0.5, w.rand.nextFloat() * 360, 0);
            if (!w.getCollidingBoundingBoxes(m, m.boundingBox).isEmpty()) continue;
            m.getEntityData().setBoolean(ADD, true);
            m.setAttackTarget(t);
            w.spawnEntityInWorld(m);
            if (w instanceof WorldServer) ((WorldServer) w).func_147487_a("portal", m.posX, m.posY + 1, m.posZ, 60, 0.6, 1.2, 0.6, 0.8);
            w.playSoundEffect(m.posX, m.posY, m.posZ, "mob.endermen.portal", 1.5F, 0.6F);
            say(w, p, "dre.chat.horde_adds");
            return m;
        }
        return null;
    }

    /** A fallen horde Ayeraco - its color passes to the last one. */
    public static void onDeath(LivingDeathEvent e) {
        if (!member(e.entityLiving) || e.entityLiving.worldObj.isRemote) return;
        Pack p = pack((EntityLiving) e.entityLiving);
        Hue h = Hue.of(e.entityLiving);
        if (h != null) p.fallen.add(h);
        p.aliveAt = -1;
    }

}
