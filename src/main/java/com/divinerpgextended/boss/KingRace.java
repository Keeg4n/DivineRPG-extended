package com.divinerpgextended.boss;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.entities.iceika.projectile.EntityMusic;
import net.divinerpg.entities.vanilla.EntityKingOfScorchers;
import net.divinerpg.entities.vanilla.EntityScorcher;
import net.divinerpg.entities.vanilla.projectile.EntityKingOfScorchersMeteor;
import net.divinerpg.entities.vanilla.projectile.EntityKingOfScorchersShot;
import net.divinerpg.utils.items.VanillaItemsWeapons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.entity.ThroneCombat;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.ranged.NetherArsenal;
import com.divinerpgextended.world.ScorcherPit;
import com.divinerpgextended.world.WatcherVault;
import com.divinerpgextended.world.WorldGenOuterLairs;


/**
 * The King of Scorchers' race in his chamber ({@link ScorcherPit}); each king owns one ({@link #of}) and runs {@link #turn} instead of
 * Divine's attacks while he is in such a chamber ({@link #onUpdate}): Divine's meteor volley is held back through its counter, Divine's
 * shot every 15 ticks does not join the world ({@link #onJoin}). Elsewhere he fights as in Divine.
 * <ul>
 * <li>Laps along the markings (radius {@link #LAP_R}) at high speed. A fire trail ({@link #TRAIL_LIFE} ticks) follows him:
 * standing in it means fire. If he hits a fighter - a ram with knockback and ignition. While running he shoots fire and every {@link #METEORS_EVERY}
 * ticks summons meteors; from time to time he releases scorchers onto the track (up to {@link #SCORCHERS_MAX}).</li>
 * <li>After {@link #LAPS_TO_PIT} laps - a pit stop on the checkered finish strip ({@link #PIT} ticks): he stands still and does not attack,
 * the flame shield is down - point-blank hits go through in full. This is the window for melee.</li>
 * <li>Below {@link #LOW} health he sometimes cuts across the axes over the catwalks and the platform - you can no longer sit it out in the center.</li>
 * </ul>
 * Damage to him ({@link #onHurt}): the flame shield halves point-blank hits, but water weapons (the water dagger, maul and trident -
 * water puts out flame) deal 1.5 times, during the pit stop 2.5 times; Maelstrom and Sound of Music 1.5 times. Damage from
 * him: fire, heat and ignition - you can't survive without fire resistance; in a full Inferno or Netherite set (fire resistance) the ram,
 * shots and meteors are half as strong.
 */
public class KingRace {

    public static final double LAP_R = 16, SPEED = 0.6, CUT_SPEED = 0.75, PIT_DX = -14;
    public static final int LAPS_TO_PIT = 3, PIT = 80, TRAIL_LIFE = 80, FIREBALL_EVERY = 30, METEORS_EVERY = 250, SCORCHERS_EVERY = 400,
        SCORCHERS_MAX = 4, RAM_EVERY = 20;
    public static final float RAM = 8F, TRAIL_DMG = 3F, LOW = 0.35F, SHIELD = 0.5F, AQUA = 1.5F, PIT_AQUA = 2.5F, RANGED = 1.5F, HEAT_ARMOR = 0.5F;

    private static final int RACE = 0, TO_PIT = 1, STOP = 2, CUT = 3;

    private final EntityKingOfScorchers king;
    private int mode = RACE, timer, fireball, meteors = 120, scorchers = 200;
    private double angle, travelled, cutX, cutZ;
    private boolean init;
    /** He raced on his last turn: he is in a chamber of the new kind. */
    private boolean racing;
    /** The race's own shot is being fired (Divine's shot of a racing King is dropped, this one is not). */
    private static boolean ownShot;
    private final List<double[]> trail = new ArrayList<double[]>(); // x, z, fade tick
    private final Map<Entity, Long> rammed = new WeakHashMap<Entity, Long>();
    private final List<Entity> minions = new ArrayList<Entity>();

    /** Each King's race (weak keys: a King gone from the world takes it along). */
    private static final Map<EntityKingOfScorchers, KingRace> RACES = new WeakHashMap<EntityKingOfScorchers, KingRace>();

    public static KingRace of(EntityKingOfScorchers k) {
        KingRace r = RACES.get(k);
        if (r == null) RACES.put(k, r = new KingRace(k));
        return r;
    }

    public KingRace(EntityKingOfScorchers king) {
        this.king = king;
    }

    /** Center of the new chamber at this point (or null - outside it or the chamber is of the old kind). */
    public static int[] pit(World w, double x, double y, double z) {
        if (w.provider.dimensionId != WorldGenOuterLairs.dim(WorldGenOuterLairs.SCORCHERS)) return null;
        int[] c = WorldGenOuterLairs.nearest(w.getSeed(), WorldGenOuterLairs.SCORCHERS, x, z); // once: inside() would look it up again
        if (c == null || !WorldGenOuterLairs.inside(w, WorldGenOuterLairs.SCORCHERS, c, x, y, z)) return null;
        return ScorcherPit.isNew(w, c[0], c[2]) ? c : null;
    }

    /** He stands in the pits: the flame shield is down. */
    public boolean pitStop() {
        return mode == STOP;
    }

    // ---------------------------------------------------------------- turn

    /** A server tick of his AI: true - he is in a chamber of the new kind and races; false - Divine's attacks. */
    public boolean turn() {
        int[] c = pit(king.worldObj, king.posX, king.posY + 1, king.posZ);
        racing = c != null;
        if (c == null) return false;
        race(c[0] + 0.5, c[2] + 0.5);
        return true;
    }

    private void race(double cx, double cz) {
        WorldServer ws = (WorldServer) king.worldObj;
        if (!init) { // our own turn instead of Divine's tasks (otherwise he charges straight at the player)
            king.tasks.taskEntries.clear();
            king.targetTasks.taskEntries.clear();
            king.getNavigator().clearPathEntity();
            angle = Math.atan2(king.posZ - cz, king.posX - cx);
            init = true;
        }
        long now = ws.getTotalWorldTime();
        burnTrail(ws, now);
        EntityPlayer t = fighter(ws);
        if (t == null) { // nobody around - he stands at the finish
            king.motionX = king.motionZ = 0;
            return;
        }
        boolean low = king.getHealth() <= king.getMaxHealth() * LOW;
        if (mode == STOP) {
            double px = cx + PIT_DX, pz = cz;
            drive(px, pz, Math.min(0.3, Math.hypot(px - king.posX, pz - king.posZ) * 0.3));
            if (timer % 4 == 0) ws.func_147487_a("largesmoke", king.posX, king.posY + 2.5, king.posZ, 4, 0.5, 0.5, 0.5, 0.02);
            if (timer % 20 == 0) ws.playSoundAtEntity(king, "random.fizz", 1.0F, 0.6F);
            if (--timer <= 0) {
                mode = RACE;
                travelled = 0;
                angle = Math.atan2(king.posZ - cz, king.posX - cx);
                ws.playSoundAtEntity(king, "mob.blaze.breathe", 3.0F, 0.6F);
            }
            return;
        }
        if (mode == CUT) { // straight across the catwalks and the platform
            drive(cutX, cutZ, CUT_SPEED);
            if (Math.hypot(cutX - king.posX, cutZ - king.posZ) < 1.5) {
                mode = RACE;
                angle = Math.atan2(king.posZ - cz, king.posX - cx);
            }
        } else {
            double prev = angle;
            angle += SPEED / LAP_R;
            travelled += SPEED / LAP_R;
            double a = angle + 0.3;
            drive(cx + Math.cos(a) * LAP_R, cz + Math.sin(a) * LAP_R, SPEED);
            if (travelled >= LAPS_TO_PIT * Math.PI * 2) mode = TO_PIT;
            if (mode == TO_PIT && Math.abs(wrap(angle - Math.PI)) < 0.25) { // on the finish straight - into the pits
                mode = STOP;
                timer = PIT;
                ws.playSoundAtEntity(king, "random.anvil_land", 1.5F, 0.5F);
                return;
            }
            double q = Math.PI / 2;
            if (low && mode == RACE && Math.floor(prev / q) != Math.floor(angle / q) && king.getRNG().nextBoolean()) { // cut across the axis
                double ax = Math.round(angle / q) * q + Math.PI;
                cutX = cx + Math.cos(ax) * LAP_R;
                cutZ = cz + Math.sin(ax) * LAP_R;
                mode = CUT;
                ws.playSoundAtEntity(king, "mob.ghast.scream", 3.0F, 0.5F);
            }
        }
        if (king.ticksExisted % 2 == 0) trail.add(new double[] { king.posX, king.posZ, now + TRAIL_LIFE });
        ram(now);
        if (--fireball <= 0) {
            fireball = low ? FIREBALL_EVERY * 2 / 3 : FIREBALL_EVERY;
            ownShot = true;
            try {
                king.attackEntityWithRangedAttack(t);
            } finally {
                ownShot = false;
            }
        }
        if (--meteors <= 0) {
            meteors = METEORS_EVERY;
            meteors(t);
        }
        if (--scorchers <= 0) {
            scorchers = SCORCHERS_EVERY;
            spawnScorchers(2);
        }
    }

    /**
     * The King's turn (a step of LivingTicks, on the server, before Divine's AI of this tick; as Divine's updateAITasks, not while he dies).
     * In a chamber of the new kind he races, and Divine's meteor volley stays at rest: its counter (special) is zero at every turn, and Divine
     * arms it only at zero every 250 ticks, then drops the first meteors five ticks later.
     */
    public static void onUpdate(LivingUpdateEvent e) {
        if (!(e.entityLiving instanceof EntityKingOfScorchers) || e.entityLiving.getHealth() <= 0) return;
        EntityKingOfScorchers k = (EntityKingOfScorchers) e.entityLiving;
        if (of(k).turn()) k.special = 0;
    }

    /** Divine's own shot of a racing King (every 15 ticks from its AI) does not join the world: he shoots by the race (a step of EntityRules). */
    public static void onJoin(EntityJoinWorldEvent e) {
        if (e.world.isRemote || ownShot || !(e.entity instanceof EntityKingOfScorchersShot)) return;
        EntityLivingBase k = ((EntityThrowable) e.entity).getThrower();
        KingRace r = k instanceof EntityKingOfScorchers ? RACES.get(k) : null;
        if (r != null && r.racing) e.setCanceled(true);
    }

    private static double wrap(double a) {
        while (a > Math.PI) a -= Math.PI * 2;
        while (a < -Math.PI) a += Math.PI * 2;
        return a;
    }

    /** Drive to a point (horizontally; pulled down as usual). */
    private void drive(double x, double z, double speed) {
        double dx = x - king.posX, dz = z - king.posZ, d = Math.sqrt(dx * dx + dz * dz);
        if (d < 0.05) {
            king.motionX = king.motionZ = 0;
            return;
        }
        king.motionX = dx / d * speed;
        king.motionZ = dz / d * speed;
        king.rotationYaw = king.renderYawOffset = king.rotationYawHead = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F;
    }

    /** Fire trail: sparks, fire for a fighter in it. */
    private void burnTrail(WorldServer ws, long now) {
        for (Iterator<double[]> it = trail.iterator(); it.hasNext();) {
            double[] p = it.next();
            if (now >= p[2]) {
                it.remove();
                continue;
            }
            if (now % 3 == 0) ws.func_147487_a("flame", p[0], WatcherVault.FLOOR + 1.1, p[1], 1, 0.3, 0.05, 0.3, 0.01);
        }
        if (now % 10 != 0) return;
        for (Object o : ws.playerEntities) {
            EntityPlayer p = (EntityPlayer) o;
            if (p.capabilities.disableDamage || p.posY > WatcherVault.FLOOR + 3) continue;
            for (double[] q : trail)
                if (Math.abs(q[0] - p.posX) < 1.0 && Math.abs(q[1] - p.posZ) < 1.0) {
                    p.attackEntityFrom(DamageSource.inFire, TRAIL_DMG);
                    p.setFire(4);
                    break;
                }
        }
    }

    /** Ram: if it hits a fighter - damage, knockback away from itself, ignition (the same one no more than once per RAM_EVERY ticks). */
    private void ram(long now) {
        for (Object o : king.worldObj.getEntitiesWithinAABB(EntityPlayer.class, king.boundingBox.expand(0.5, 0.2, 0.5))) {
            EntityPlayer p = (EntityPlayer) o;
            Long last = rammed.get(p);
            if (p.capabilities.disableDamage || last != null && now - last < RAM_EVERY) continue;
            rammed.put(p, now);
            p.attackEntityFrom(DamageSource.causeMobDamage(king), RAM);
            double dx = p.posX - king.posX, dz = p.posZ - king.posZ, d = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
            p.addVelocity(dx / d * 1.3, 0.45, dz / d * 1.3);
            p.velocityChanged = true;
            p.setFire(5);
        }
    }

    /** Three meteors above the fighter. */
    private void meteors(EntityPlayer t) {
        for (int i = 0; i < 3; i++) {
            EntityKingOfScorchersMeteor m = new EntityKingOfScorchersMeteor(king.worldObj, t.posX + (king.getRNG().nextDouble() - king.getRNG().nextDouble()) * 2.0,
                t.posY + 10.0, t.posZ + (king.getRNG().nextDouble() - king.getRNG().nextDouble()) * 2.0);
            king.worldObj.spawnEntityInWorld(m);
        }
    }

    /** Scorchers on the track (minions: no loot, they die with the king). */
    private void spawnScorchers(int n) {
        for (Iterator<Entity> it = minions.iterator(); it.hasNext();) if (it.next().isDead) it.remove();
        for (int i = 0; i < n && minions.size() < SCORCHERS_MAX; i++) {
            EntityScorcher sc = new EntityScorcher(king.worldObj);
            double a = king.getRNG().nextDouble() * Math.PI * 2;
            int[] c = WorldGenOuterLairs.nearest(king.worldObj.getSeed(), WorldGenOuterLairs.SCORCHERS, king.posX, king.posZ);
            double x = (c == null ? king.posX : c[0] + 0.5) + Math.cos(a) * 18, z = (c == null ? king.posZ : c[2] + 0.5) + Math.sin(a) * 18;
            sc.setLocationAndAngles(x, WatcherVault.FLOOR + 1, z, king.getRNG().nextFloat() * 360, 0);
            BossMinions.mark(sc, king);
            king.worldObj.spawnEntityInWorld(sc);
            minions.add(sc);
            ((WorldServer) king.worldObj).func_147487_a("flame", x, WatcherVault.FLOOR + 1.5, z, 20, 0.4, 0.8, 0.4, 0.05);
        }
    }

    private EntityPlayer fighter(World w) {
        EntityPlayer best = null;
        double bd = 48 * 48;
        for (Object o : w.playerEntities) {
            EntityPlayer p = (EntityPlayer) o;
            if (!p.isEntityAlive() || p.capabilities.disableDamage) continue;
            double d = p.getDistanceSqToEntity(king);
            if (d < bd && pit(w, p.posX, p.posY + 1, p.posZ) != null) { // the chamber check only for the near ones
                bd = d;
                best = p;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------- damage

    /** Water weapon: water puts out the flame shield. */
    public static boolean aquatic(Item i) {
        return i == VanillaItemsWeapons.aquaticDagger || i == VanillaItemsWeapons.aquaticMaul || i == VanillaItemsWeapons.aquaticTrident;
    }

    /** A full Inferno or Netherite set. */
    public static boolean heatproof(EntityPlayer p) {
        return Gear.wears(p, DivineSet.INFERNO)
            || Gear.wears(p, DivineSet.NETHERITE);
    }

    /** The king or his projectiles. */
    static boolean fromKing(DamageSource src) {
        Entity a = src.getEntity(), b = src.getSourceOfDamage();
        return a instanceof EntityKingOfScorchers || b instanceof EntityKingOfScorchers || b instanceof EntityKingOfScorchersMeteor
            || b instanceof EntityKingOfScorchersShot;
    }

    /** Damage to the king (the flame shield, water weapons) and from him (heat armor); a step of Combat. */
    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        if (e.entityLiving instanceof EntityPlayer) {
            if (fromKing(e.source) && heatproof((EntityPlayer) e.entityLiving)) e.ammount *= HEAT_ARMOR;
            return;
        }
        if (!(e.entityLiving instanceof EntityKingOfScorchers)) return;
        Item melee = ThroneCombat.melee(e.source);
        boolean stop = of((EntityKingOfScorchers) e.entityLiving).pitStop();
        if (melee != null) e.ammount *= aquatic(melee) ? (stop ? PIT_AQUA : AQUA) : (stop ? 1F : SHIELD);
        else if (NetherArsenal.maelstrom(e.source) || e.source.getSourceOfDamage() instanceof EntityMusic) e.ammount *= RANGED;
    }

}
