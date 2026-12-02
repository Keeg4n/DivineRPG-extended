package com.divinerpgextended.boss;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.entities.twilight.EntityDensos;
import net.divinerpg.entities.twilight.EntityEternalArcher;
import net.divinerpg.entities.twilight.EntityReyvor;
import net.divinerpg.entities.twilight.EntitySoulFiend;
import net.divinerpg.entities.twilight.EntitySoulSpider;
import net.divinerpg.entities.twilight.EntityVamacheron;
import net.divinerpg.entities.twilight.projectile.EntitySoulFiendProjectile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.world.twilight.MortumArenas;


/**
 * Boss mechanics in the Mortum arenas ({@link MortumArenas}); they work only for bosses summoned in their own arena
 * (they have a lair home - {@link LairSummons#home}).
 * <ul>
 * <li>Densos and Reyvor are twins, fighting in turns ({@link #DUEL} ticks): the duelist pulls the target to his half
 * (Densos - the light one, Reyvor - the dark one) and steps through the shadow behind the back ({@link #STEP_DMG}; Densos blinds, Reyvor
 * slows); the other is invulnerable, stands at his platform and harasses across the rift. If one is killed, the living one gets enraged and is immediately
 * the duelist; if you don't finish him within {@link #REVIVE} ticks, the brother rises with half health (once, without trophies).</li>
 * <li>Eternal Archer - every {@link #VOLLEY} ticks a fan volley ({@link #VOLLEY_ARROWS} arrows) with a 1.5 second windup;
 * you hide from the volley behind the gallery columns, but each volley brings down the top of the column near the target - fewer and fewer covers.</li>
 * <li>Soul Fiend - every {@link #RAISE} ticks raises souls from the intact graves of the graveyard near himself ({@link #GRAVE_R}):
 * one soul per grave, and the grave crumbles. While at least one of his souls is alive ({@link #SOUL_R}), he is invulnerable: lead him
 * to where no graves are left. His own Divine spiders do not appear in his arena. A headstone can be broken, but at a price:
 * he heals ({@link #DESECRATE_HEAL}), a soul rises at once from the broken grave, and the one who broke it gets Wither.</li>
 * <li>Vamacheron - a charge: windup {@link #WINDUP} ticks, then he rushes in a straight line. Knocks you down; if he hits a pillar or a wall he is
 * stunned for {@link #STUN} ticks and takes double damage.</li>
 * </ul>
 */
public class MortumArenaBosses {

    /**
     * Twin duel: for DUEL ticks in turns Densos (light half, west) and Reyvor (dark, east) - the duelist
     * pulls the target to his half, the other is invulnerable, stands at his platform and harasses across the rift every HARASS ticks.
     */
    public static final int DUEL = 400, HARASS = 60;
    public static final float PULL = 0.8F;
    public static final int REVIVE = 200;
    public static final String REVIVED = "dreRevived", REVIVE_AT = "dreReviveAt", SOUL = "dreFiendSoul", DASH = "dreDash", WIND = "dreWind", STUNNED = "dreStun";
    public static final int VOLLEY = 160, VOLLEY_WARN = 30, VOLLEY_ARROWS = 9, RAISE = 400, SOULS = 3, CHARGE = 160, WINDUP = 20, DASH_TICKS = 40, STUN = 60;
    public static final int STEP = 160, STEP_WARN = 20, GRAVE_R = 14, SOUL_R = 40;
    /** Broke a headstone while the Soul Fiend is alive: he heals by this fraction, a soul rises at the one who broke it, who gets Wither. */
    public static final float DESECRATE_HEAL = 0.08F;
    public static final float VOLLEY_DMG = 6, DASH_DMG = 10, STEP_DMG = 8;
    /** Archer: runners along the gallery (no more than RUNNERS, reinforcements every RUNNER_EVERY), arrow rain every RAIN ticks. */
    public static final int RUNNERS = 3, RUNNER_EVERY = 300, RAIN = 240, RAIN_WARN = 25, RAIN_ARROWS = 12, PIERCE_BLOCKS = 4;
    public static final String ARCHER_ADD = "dreArcherAdd", DESECRATED = "dreDesecrated";
    /** An arrow of the archer's piercing volley: how many blocks it has broken (int; NetherArsenal's Maelstrom shots count pierced targets in "drePierced"). */
    public static final String PIERCED_BLOCKS = "drePiercedBlocks";

    /** Summoned in his own arena (has a lair home): only then these mechanics work. */
    public static boolean arena(Entity e) {
        return LairSummons.home(e) != null;
    }

    // ---------------------------------------------------------------- twins

    static boolean twin(Entity e) {
        return e instanceof EntityDensos || e instanceof EntityReyvor;
    }

    /** Whether this twin's brother is alive (then there is no victory over the twins yet). */
    public static boolean brotherAlive(EntityLivingBase t) {
        return brother(t, 64) != null;
    }

    /** The living twin brother nearby (the other class). */
    static EntityLivingBase brother(EntityLivingBase t, double r) {
        Class<?> other = t instanceof EntityDensos ? EntityReyvor.class : EntityDensos.class;
        EntityLivingBase best = null;
        double bd = r * r;
        for (Object o : t.worldObj.getEntitiesWithinAABB(other, t.boundingBox.expand(r, r / 2, r))) {
            EntityLivingBase b = (EntityLivingBase) o;
            double d = b.getDistanceSqToEntity(t);
            if (b.isEntityAlive() && d < bd) {
                bd = d;
                best = b;
            }
        }
        return best;
    }

    /** Whose duel it is now; if the brother is dead, the survivor is always the duelist. */
    /** Whether the brother is alive (cached for a second: a search over 129 blocks every tick for every twin is expensive). */
    private static final java.util.Map<EntityLivingBase, long[]> HAS_BROTHER = new java.util.WeakHashMap<EntityLivingBase, long[]>();

    static boolean hasBrother(EntityLivingBase t) {
        long now = t.worldObj.getTotalWorldTime();
        long[] c = HAS_BROTHER.get(t);
        if (c == null || now - c[0] >= 20 || now < c[0]) HAS_BROTHER.put(t, c = new long[] { now, brother(t, 64) != null ? 1 : 0 });
        return c[1] == 1;
    }

    public static boolean duelist(EntityLivingBase t) {
        if (!hasBrother(t)) return true;
        boolean densosTurn = t.worldObj.getTotalWorldTime() / DUEL % 2 == 0;
        return t instanceof EntityDensos == densosTurn;
    }

    /** The brother's side: Densos - west (-1), Reyvor - east (+1). */
    public static int side(EntityLivingBase t) {
        return t instanceof EntityDensos ? -1 : 1;
    }

    public static void onHurt(LivingHurtEvent e) {
        EntityLivingBase v = e.entityLiving;
        if (v.worldObj.isRemote || !arena(v)) return;
        if (v instanceof EntityVamacheron && v.getEntityData().getInteger(STUNNED) > 0) e.ammount *= 2;
    }

    /**
     * The arena bosses' turns (a step of LivingTicks, on the server; it runs before Divine's own onLivingUpdate of the boss, as the turns
     * did from inside it): the twins' duel, the archer's volleys and rains, the Soul Fiend's graves, Vamacheron's charge.
     */
    public static void onUpdate(LivingUpdateEvent e) {
        EntityLivingBase m = e.entityLiving;
        if (twin(m)) twinTurn((EntityLiving) m);
        else if (m instanceof EntityEternalArcher) archerTurn((EntityEternalArcher) m);
        else if (m instanceof EntitySoulFiend) fiendTurn((EntityLiving) m);
        else if (m instanceof EntityVamacheron) vamacheronTurn((EntityLiving) m);
    }

    /** A twin outside his duel and the Soul Fiend with living souls are not hurt (a step of Combat, before the other hit rules). */
    public static void onAttack(LivingAttackEvent e) {
        EntityLivingBase v = e.entityLiving;
        if ((twin(v) || v instanceof EntitySoulFiend) && !v.worldObj.isRemote && shielded((EntityLiving) v, e.source)) e.setCanceled(true);
    }

    /** A twin fell (a step of Combat): his brother is enraged and raises him. */
    public static void onDeath(LivingDeathEvent e) {
        if (twin(e.entityLiving) && !e.entityLiving.worldObj.isRemote) twinDied(e.entityLiving);
    }

    /**
     * In his own arena the Soul Fiend raises souls from the graves, so the soul spiders his Divine projectile drops on landing do not
     * appear there (a step of EntityRules). They are told by the projectile that spawns them in its impact: it is still in the world, at
     * the very spot of the spider, and its thrower is the Fiend.
     */
    public static void onJoin(EntityJoinWorldEvent e) {
        if (e.world.isRemote || !(e.entity instanceof EntitySoulSpider) || e.entity.getEntityData().hasKey(SOUL)) return;
        Entity s = e.entity;
        for (Object o : e.world.getEntitiesWithinAABB(EntitySoulFiendProjectile.class, s.boundingBox.expand(1, 1, 1))) {
            EntitySoulFiendProjectile p = (EntitySoulFiendProjectile) o;
            if (Math.abs(p.posX - s.posX) + Math.abs(p.posY - s.posY) + Math.abs(p.posZ - s.posZ) > 1.0E-3) continue;
            if (p.getThrower() != null && arena(p.getThrower())) e.setCanceled(true);
            return;
        }
    }

    /** A twin died ({@link #onDeath}): the living brother is enraged and raises the fallen one in REVIVE ticks (once). */
    public static void twinDied(EntityLivingBase v) {
        if (!arena(v)) return;
        EntityLivingBase b = brother(v, 64);
        if (b == null) return; // the other is already dead - victory
        v.worldObj.playSoundAtEntity(b, "mob.wither.idle", 1.5F, 0.6F);
        // rage of the living one: he is now the duelist until the end of the fight
        b.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 20 * 600, 1));
        b.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 20 * 600, 0));
        if (v.getEntityData().getBoolean(REVIVED)) return; // the brother is raised once
        b.getEntityData().setLong(REVIVE_AT, v.worldObj.getTotalWorldTime() + REVIVE);
    }

    /** Those raised by the brother give no trophies (otherwise it is a farm); the archer's runners are boss minions ({@link BossMinions}). */
    public static void onDrops(LivingDropsEvent e) {
        if (!e.entityLiving.worldObj.isRemote && e.entityLiving.getEntityData().getBoolean(REVIVED)) e.drops.clear();
    }

    /** A brother raises a brother: near himself, half health, the same arena. */
    public static EntityLivingBase revive(World w, Class<? extends EntityLivingBase> kind, EntityLivingBase b) {
        EntityLivingBase t = com.divinerpgextended.DreUtil.newEntity(kind, w);
        if (t == null) return null;
        t.setLocationAndAngles(b.posX + 1.5, b.posY, b.posZ, b.rotationYaw, 0);
        int[] h = LairSummons.home(b);
        if (h != null) t.getEntityData().setIntArray(LairSummons.HOME, h);
        t.getEntityData().setBoolean(REVIVED, true);
        w.spawnEntityInWorld(t);
        t.setHealth(t.getMaxHealth() / 2);
        ((WorldServer) w).func_147487_a("witchMagic", t.posX, t.posY + 1, t.posZ, 40, 0.8, 1.2, 0.8, 0.1);
        w.playSoundAtEntity(t, "mob.wither.spawn", 1.2F, 1.2F);
        return t;
    }

    // ---------------------------------------------------------------- boss turn (server, from {@link #onUpdate})

    static EntityPlayer target(EntityLiving m, double r) {
        if (m.getAttackTarget() instanceof EntityPlayer) return (EntityPlayer) m.getAttackTarget();
        return m.worldObj.getClosestVulnerablePlayerToEntity(m, r);
    }

    // ---------------- twins: a duel on their own half, a step through the shadow

    /** A twin's turn: the brother's revival, the duel on his own half, a step through the shadow. */
    public static void twinTurn(EntityLiving t) {
        int[] h = LairSummons.home(t);
        if (h == null) return;
        NBTTagCompound tag = t.getEntityData();
        if (tag.hasKey(REVIVE_AT) && t.worldObj.getTotalWorldTime() >= tag.getLong(REVIVE_AT)) {
            tag.removeTag(REVIVE_AT);
            if (t.isEntityAlive()) revive(t.worldObj, t instanceof EntityDensos ? EntityReyvor.class : EntityDensos.class, t);
        }
        double cx = h[0] + 0.5;
        int side = side(t);
        if ((t.posX - cx) * side < 2.5) { // does not cross the rift
            t.motionX = side * 0.4;
            t.velocityChanged = true;
        }
        EntityPlayer p = target(t, 32);
        if (p == null) return;
        if (!duelist(t)) { // the other one - at his platform, harasses across the rift
            double dx = cx + side * MortumArenas.TWINS_DAIS - t.posX, dz = h[2] + 0.5 - t.posZ;
            if (dx * dx + dz * dz > 9) t.getNavigator().tryMoveToXYZ(cx + side * MortumArenas.TWINS_DAIS, h[1], h[2] + 0.5, 1.0);
            if (t.ticksExisted % HARASS == 0) harass(t, p);
            return;
        }
        long now = t.worldObj.getTotalWorldTime();
        if (now % DUEL == 0 && brother(t, 64) != null) tell(t, t instanceof EntityDensos ? "dre.chat.twins_duel_densos" : "dre.chat.twins_duel_reyvor");
        if ((p.posX - cx) * side < 3) pull(t, p, cx, side);
        int k = t.ticksExisted % STEP;
        if (t.ticksExisted < STEP / 2) return;
        if (k == STEP - STEP_WARN) {
            ((WorldServer) t.worldObj).func_147487_a("largesmoke", p.posX, p.posY + 0.1, p.posZ, 20, 0.4, 0.05, 0.4, 0.01);
            t.worldObj.playSoundAtEntity(p, "mob.endermen.stare", 0.8F, t instanceof EntityDensos ? 1.4F : 0.7F);
        }
        if (k == 0) step(t, p);
    }

    /** The duelist pulls the target to his half: a chain of particles, the target flies to him over the rift. */
    public static void pull(EntityLiving t, EntityPlayer p, double cx, int side) {
        double tx = cx + side * 8, dx = tx - p.posX, dz = t.posZ - p.posZ, l = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
        p.motionX = dx / l * PULL;
        p.motionZ = dz / l * PULL * 0.3;
        p.motionY = Math.max(p.motionY, 0.22);
        p.fallDistance = 0;
        p.velocityChanged = true;
        WorldServer ws = (WorldServer) t.worldObj;
        for (int i = 1; i < 6; i++) {
            double k = i / 6.0;
            ws.func_147487_a("portal", p.posX + (t.posX - p.posX) * k, p.posY + 1 + (t.posY + 1 - p.posY - 1) * k, p.posZ + (t.posZ - p.posZ) * k, 2, 0, 0, 0, 0);
        }
        if (t.ticksExisted % 20 == 0) t.worldObj.playSoundAtEntity(p, "mob.endermen.portal", 0.8F, t instanceof EntityDensos ? 1.4F : 0.6F);
    }

    /** The other brother harasses across the rift: a shadow projectile; Densos blinds, Reyvor slows. */
    public static void harass(EntityLiving t, EntityPlayer p) {
        com.divinerpgextended.entity.EntityShadowBolt b = new com.divinerpgextended.entity.EntityShadowBolt(t.worldObj, t);
        b.setThrowableHeading(p.posX - t.posX, p.posY + p.height / 2 - (t.posY + t.getEyeHeight()), p.posZ - t.posZ, 1.2F, 2);
        t.worldObj.spawnEntityInWorld(b);
        if (t instanceof EntityDensos) p.addPotionEffect(new PotionEffect(Potion.blindness.id, 40, 0));
        else p.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
        t.worldObj.playSoundAtEntity(t, "mob.ghast.fireball", 0.8F, t instanceof EntityDensos ? 1.4F : 0.6F);
    }

    static void tell(Entity src, String key) {
        for (Object o : src.worldObj.getEntitiesWithinAABB(EntityPlayer.class, src.boundingBox.expand(40, 16, 40))) {
            net.minecraft.util.ChatComponentTranslation m = new net.minecraft.util.ChatComponentTranslation(key);
            m.getChatStyle().setColor(net.minecraft.util.EnumChatFormatting.DARK_PURPLE).setItalic(true);
            ((EntityPlayer) o).addChatMessage(m);
        }
    }

    /** Step through the shadow: behind the target's back (2 blocks), a hit; Densos blinds, Reyvor slows. false - a wall is behind. */
    public static boolean step(EntityLiving t, EntityLivingBase p) {
        double yaw = Math.toRadians(p.rotationYaw);
        double x = p.posX + Math.sin(yaw) * 2, z = p.posZ - Math.cos(yaw) * 2; // the player's look direction is (-sin, cos)
        double ox = t.posX, oy = t.posY, oz = t.posZ;
        t.setPosition(x, p.posY, z);
        if (!t.worldObj.getCollidingBoundingBoxes(t, t.boundingBox).isEmpty()) {
            t.setPosition(ox, oy, oz);
            return false;
        }
        ((WorldServer) t.worldObj).func_147487_a("portal", ox, oy + 1, oz, 30, 0.5, 1, 0.5, 0.5);
        t.setPositionAndUpdate(x, p.posY, z);
        t.rotationYaw = t.rotationYawHead = (float) Math.toDegrees(Math.atan2(-(p.posX - x), p.posZ - z));
        t.setAttackTarget(p);
        t.worldObj.playSoundAtEntity(t, "mob.endermen.portal", 1.2F, t instanceof EntityDensos ? 1.3F : 0.6F);
        p.attackEntityFrom(DamageSource.causeMobDamage(t), STEP_DMG);
        if (t instanceof EntityDensos) p.addPotionEffect(new PotionEffect(Potion.blindness.id, 50, 0));
        else p.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 70, 1));
        return true;
    }

    // ---------------- Eternal Archer

    /** Each Eternal Archer's armed arrow rains {x, y, z, fall tick} and the volley arrows piercing his gallery (weak keys). */
    private static final Map<EntityEternalArcher, List<double[]>> RAINS = new WeakHashMap<EntityEternalArcher, List<double[]>>();
    private static final Map<EntityEternalArcher, List<EntityArrow>> PIERCING = new WeakHashMap<EntityEternalArcher, List<EntityArrow>>();

    static List<double[]> rains(EntityEternalArcher a) {
        List<double[]> l = RAINS.get(a);
        if (l == null) RAINS.put(a, l = new ArrayList<double[]>());
        return l;
    }

    static List<EntityArrow> piercing(EntityEternalArcher a) {
        List<EntityArrow> l = PIERCING.get(a);
        if (l == null) PIERCING.put(a, l = new ArrayList<EntityArrow>());
        return l;
    }

    /** The Eternal Archer's turn: his armed rains and piercing arrows, a volley, runners, arrow rain. */
    public static void archerTurn(EntityEternalArcher a) {
        if (!arena(a)) return;
        rainTick(a);
        pierceTick(a);
        int t = a.ticksExisted % VOLLEY;
        EntityPlayer p = target(a, 48);
        if (p == null) return;
        if (t == VOLLEY - VOLLEY_WARN) {
            a.worldObj.playSoundAtEntity(a, "random.bow", 2.0F, 0.4F);
            ((WorldServer) a.worldObj).func_147487_a("crit", a.posX, a.posY + a.height, a.posZ, 30, 0.6, 0.4, 0.6, 0.2);
        }
        if (t == 0 && a.ticksExisted > 0) volley(a, p);
        if (a.ticksExisted % RUNNER_EVERY == 40) runners(a, p);
        if (a.ticksExisted % RAIN == RAIN / 2) rain(a, p);
    }

    /** Runners: Mortum baslisks run out of the southern gallery entrance and chase the target - you can't sit it out in one place. */
    @SuppressWarnings("unchecked")
    public static int runners(EntityLiving a, EntityLivingBase p) {
        int[] h = LairSummons.home(a);
        if (h == null) return 0;
        int alive = 0;
        for (Object o : a.worldObj.getEntitiesWithinAABB(EntityLiving.class, a.boundingBox.expand(48, 16, 48)))
            if (((Entity) o).isEntityAlive() && ((Entity) o).getEntityData().getInteger(ARCHER_ADD) == a.getEntityId()) alive++;
        int made = 0;
        for (int i = 0; i < 2 && alive + made < RUNNERS; i++) {
            net.divinerpg.entities.twilight.EntityBaslisk r = new net.divinerpg.entities.twilight.EntityBaslisk(a.worldObj);
            double x = h[0] + 0.5 + (i == 0 ? -3 : 3), z = h[2] + 0.5 + MortumArenas.GALLERY_HZ - 3;
            r.setLocationAndAngles(x, h[1], z, 180, 0);
            if (!a.worldObj.getCollidingBoundingBoxes(r, r.boundingBox).isEmpty()) continue;
            r.getEntityData().setInteger(ARCHER_ADD, a.getEntityId());
            r.getEntityData().setBoolean(ArenaCalm.KEEP, true); // calming the arena does not carry them away
            r.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 20 * 600, 1));
            r.setAttackTarget(p);
            BossMinions.mark(r, a);
            if (a.worldObj.spawnEntityInWorld(r)) {
                made++;
                ((WorldServer) a.worldObj).func_147487_a("largesmoke", x, h[1] + 0.5, z, 15, 0.4, 0.4, 0.4, 0.02);
            }
        }
        if (made > 0) a.worldObj.playSoundAtEntity(a, "mob.wolf.howl", 1.5F, 0.6F);
        return made;
    }

    /** Arrow rain: a circle of sparks for RAIN_WARN ticks under the target's feet, then RAIN_ARROWS arrows fall from above. */
    public static void rain(EntityEternalArcher a, EntityLivingBase p) {
        rains(a).add(new double[] { p.posX, p.posY, p.posZ, a.worldObj.getTotalWorldTime() + RAIN_WARN });
        a.worldObj.playSoundAtEntity(p, "random.bow", 1.0F, 0.3F);
    }

    private static void rainTick(EntityEternalArcher a) {
        if (rains(a).isEmpty()) return;
        World w = a.worldObj;
        long now = w.getTotalWorldTime();
        for (Iterator<double[]> it = rains(a).iterator(); it.hasNext();) {
            double[] r = it.next();
            double x = r[0], y = r[1], z = r[2];
            if (now < r[3]) {
                if (now % 3 == 0) for (int i = 0; i < 12; i++) {
                    double ang = i * Math.PI / 6;
                    ((WorldServer) w).func_147487_a("crit", x + Math.cos(ang) * 3, y + 0.1, z + Math.sin(ang) * 3, 1, 0, 0, 0, 0);
                }
                continue;
            }
            it.remove();
            arrowsFall(w, a, x, y, z);
        }
    }

    /** Arrows fall onto a circle of radius 3 from under the ceiling (no higher than 10 blocks). */
    public static int arrowsFall(World w, EntityLivingBase a, double x, double y, double z) {
        int n = 0;
        java.util.Random rnd = w.rand;
        for (int i = 0; i < RAIN_ARROWS; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, rr = Math.sqrt(rnd.nextDouble()) * 3;
            double ax = x + Math.cos(ang) * rr, az = z + Math.sin(ang) * rr;
            int top = (int) Math.floor(y) + 1;
            while (top < (int) y + 10 && w.isAirBlock((int) Math.floor(ax), top + 1, (int) Math.floor(az))) top++;
            EntityArrow ar = new EntityArrow(w, ax, top, az);
            ar.shootingEntity = a;
            ar.motionX = ar.motionZ = 0;
            ar.motionY = -1.6;
            ar.setDamage(VOLLEY_DMG / 3);
            ar.canBePickedUp = 0;
            if (w.spawnEntityInWorld(ar)) n++;
        }
        w.playSoundEffect(x, y, z, "random.bow", 1.5F, 0.5F);
        return n;
    }

    /** A fan volley at the target; the arrows pierce blocks inside the gallery; then the top of the cover column near the target is brought down. */
    public static int volley(EntityEternalArcher a, EntityLivingBase p) {
        int n = 0;
        for (int i = 0; i < VOLLEY_ARROWS; i++) {
            EntityArrow ar = new EntityArrow(a.worldObj, a, p, 1.8F, 1.0F);
            double ang = Math.toRadians((i - (VOLLEY_ARROWS - 1) / 2.0) * 6);
            double c = Math.cos(ang), s = Math.sin(ang), mx = ar.motionX * c - ar.motionZ * s, mz = ar.motionX * s + ar.motionZ * c;
            ar.motionX = mx;
            ar.motionZ = mz;
            ar.setDamage(VOLLEY_DMG / 1.8);
            ar.canBePickedUp = 0;
            if (a.worldObj.spawnEntityInWorld(ar)) {
                n++;
                int[] h = LairSummons.home(a);
                if (h != null) piercing(a).add(ar);
            }
        }
        a.worldObj.playSoundAtEntity(a, "random.bow", 2.0F, 0.8F);
        int[] home = LairSummons.home(a);
        if (home != null) erode(a.worldObj, p, home[0], home[1], home[2]); // only the gallery columns: no home - no arena, nothing to bring down
        return n;
    }

    /** A block can be pierced by a volley: inside the gallery walls, above the floor, not an altar and not indestructible. */
    static boolean pierceable(World w, int x, int y, int z, int cx, int floor, int cz) {
        if (Math.abs(x - cx) > MortumArenas.GALLERY_HX - 1 || Math.abs(z - cz) > MortumArenas.GALLERY_HZ - 1 || y < floor) return false;
        net.minecraft.block.Block b = w.getBlock(x, y, z);
        if (b.isAir(w, x, y, z) || b == com.divinerpgextended.registry.ModBlocks.arenaAltar || b.getMaterial().isLiquid()) return false;
        return b.getBlockHardness(w, x, y, z) >= 0;
    }

    /** Volley arrows fly through blocks: the block on the arrow's next step is broken (up to PIERCE_BLOCKS per arrow). */
    public static int pierceTick(EntityEternalArcher a) {
        if (piercing(a).isEmpty()) return 0;
        World w = a.worldObj;
        int[] h = LairSummons.home(a);
        int broken = 0;
        for (Iterator<EntityArrow> it = piercing(a).iterator(); it.hasNext();) {
            EntityArrow ar = it.next();
            double sp = ar.motionX * ar.motionX + ar.motionY * ar.motionY + ar.motionZ * ar.motionZ;
            int done = ar.getEntityData().getInteger(PIERCED_BLOCKS);
            int ax = (int) Math.floor(ar.posX), ay = (int) Math.floor(ar.posY), az = (int) Math.floor(ar.posZ);
            if (h == null || ar.worldObj != w || ar.isDead || ar.ticksExisted > 60 || sp < 0.04 || done >= PIERCE_BLOCKS || !w.checkChunksExist(ax - 2, ay - 2, az - 2, ax + 2, ay + 2, az + 2)) {
                it.remove();
                continue;
            }
            net.minecraft.util.Vec3 from = net.minecraft.util.Vec3.createVectorHelper(ar.posX, ar.posY, ar.posZ);
            net.minecraft.util.Vec3 to = net.minecraft.util.Vec3.createVectorHelper(ar.posX + ar.motionX * 1.3, ar.posY + ar.motionY * 1.3, ar.posZ + ar.motionZ * 1.3);
            net.minecraft.util.MovingObjectPosition hit = w.func_147447_a(from, to, false, true, false);
            if (hit == null || hit.typeOfHit != net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) continue;
            if (!pierceable(w, hit.blockX, hit.blockY, hit.blockZ, h[0], h[1], h[2])) continue;
            w.func_147480_a(hit.blockX, hit.blockY, hit.blockZ, false);
            ar.getEntityData().setInteger(PIERCED_BLOCKS, done + 1);
            broken++;
        }
        return broken;
    }

    /**
     * The top block of the cover column nearest to the target (carved stone) is brought down - only inside the gallery of the arena (cx, floor, cz):
     * before, any carved stone within 5 blocks of the target went, a base by the arena included.
     */
    public static boolean erode(World w, EntityLivingBase p, int cx, int floor, int cz) {
        int px = (int) Math.floor(p.posX), py = (int) Math.floor(p.posY), pz = (int) Math.floor(p.posZ);
        int[] best = null;
        double bd = 26;
        for (int x = px - 5; x <= px + 5; x++) for (int z = pz - 5; z <= pz + 5; z++) for (int y = py + 6; y >= py - 1; y--) {
            if (w.getBlock(x, y, z) != Blocks.stonebrick || w.getBlockMetadata(x, y, z) != 3 || w.getBlock(x, y + 1, z) == Blocks.stonebrick) continue;
            if (!pierceable(w, x, y, z, cx, floor, cz)) break; // outside the gallery
            double d = (x - px) * (x - px) + (z - pz) * (z - pz);
            if (d < bd) {
                bd = d;
                best = new int[] { x, y, z };
            }
            break;
        }
        if (best == null) return false;
        w.func_147480_a(best[0], best[1], best[2], false); // breaks with particles, without a drop
        return true;
    }

    // ---------------- Soul Fiend

    /** The Soul Fiend's turn: souls from the graves. */
    public static void fiendTurn(EntityLiving f) {
        if (arena(f) && f.ticksExisted % RAISE == 60) raise(f);
    }

    /** The grave headstone is intact (carved stone in place) - a soul can still be raised from it. */
    public static boolean graveIntact(World w, int[] h, int[] g) {
        int x = h[0] + g[0], y = h[1], z = h[2] + g[1] + 1;
        return w.getBlock(x, y, z) == Blocks.stonebrick && w.getBlockMetadata(x, y, z) == 3;
    }

    /**
     * Raise souls from the intact graves near the boss (no more than SOULS alive): one soul per grave, the headstone crumbles -
     * a second time none will rise from this grave.
     */
    public static int raise(EntityLiving f) {
        int[] h = LairSummons.home(f);
        if (h == null) return 0;
        int alive = souls(f).size(), made = 0;
        List<int[]> graves = new ArrayList<int[]>();
        for (int[] g : MortumArenas.graves()) {
            double dx = h[0] + g[0] + 0.5 - f.posX, dz = h[2] + g[1] + 0.5 - f.posZ;
            if (dx * dx + dz * dz <= GRAVE_R * GRAVE_R && graveIntact(f.worldObj, h, g)) graves.add(g);
        }
        java.util.Collections.shuffle(graves, f.getRNG());
        for (int[] g : graves) {
            if (alive + made >= SOULS) break;
            f.worldObj.func_147480_a(h[0] + g[0], h[1] + 1, h[2] + g[1] + 1, false); // headstone slab
            f.worldObj.func_147480_a(h[0] + g[0], h[1], h[2] + g[1] + 1, false); // headstone stone
            net.divinerpg.entities.twilight.EntitySoulSpider s = new net.divinerpg.entities.twilight.EntitySoulSpider(f.worldObj);
            s.setLocationAndAngles(h[0] + g[0] + 0.5, h[1], h[2] + g[1] + 0.5, f.getRNG().nextFloat() * 360, 0);
            s.getEntityData().setInteger(SOUL, f.getEntityId());
            s.func_110163_bv();
            BossMinions.mark(s, f);
            if (f.worldObj.spawnEntityInWorld(s)) {
                made++;
                ((WorldServer) f.worldObj).func_147487_a("largesmoke", s.posX, s.posY + 0.3, s.posZ, 15, 0.3, 0.2, 0.3, 0.02);
            }
        }
        if (made > 0) f.worldObj.playSoundAtEntity(f, "mob.zombie.unfect", 2.0F, 0.5F);
        return made;
    }

    @SuppressWarnings("unchecked")
    public static List<Entity> souls(EntityLiving f) {
        List<Entity> l = new ArrayList<Entity>();
        for (Object o : f.worldObj.getEntitiesWithinAABB(EntityLiving.class, f.boundingBox.expand(SOUL_R, 12, SOUL_R)))
            if (((Entity) o).isEntityAlive() && ((Entity) o).getEntityData().getInteger(SOUL) == f.getEntityId()) l.add((Entity) o);
        return l;
    }

    /** A living Soul Fiend on the arena nearby (null - none). */
    static EntitySoulFiend fiendNear(World w, double x, double y, double z, double r) {
        for (Object o : w.getEntitiesWithinAABB(EntitySoulFiend.class, net.minecraft.util.AxisAlignedBB.getBoundingBox(x - r, y - r / 2, z - r, x + r, y + r / 2, z + r)))
            if (((Entity) o).isEntityAlive() && arena((Entity) o)) return (EntitySoulFiend) o;
        return null;
    }

    /** A broken headstone in the graveyard while the Soul Fiend is alive: he heals, a soul rises from the grave, the one who broke it gets Wither. */
    public static void onBreak(net.minecraftforge.event.world.BlockEvent.BreakEvent e) {
        if (e.world.isRemote || com.divinerpgextended.perk.Protection.probing || e.block != Blocks.stonebrick || e.blockMetadata != 3 || e.getPlayer() == null) return;
        EntitySoulFiend f = fiendNear(e.world, e.x, e.y, e.z, 40);
        if (f == null || !desecrate(f, e.x, e.y, e.z)) return; // any other chiseled stone brick near him is just a block
        f.heal(f.getMaxHealth() * DESECRATE_HEAL);
        e.getPlayer().addPotionEffect(new PotionEffect(Potion.wither.id, 100, 1));
        if (souls(f).size() >= SOULS) return; // no more of his souls at once than the graves raise
        net.divinerpg.entities.twilight.EntitySoulSpider s = new net.divinerpg.entities.twilight.EntitySoulSpider(e.world);
        s.setLocationAndAngles(e.x + 0.5, e.y, e.z + 0.5, 0, 0);
        s.getEntityData().setInteger(SOUL, f.getEntityId());
        s.func_110163_bv();
        BossMinions.mark(s, f);
        e.world.spawnEntityInWorld(s);
        ((WorldServer) e.world).func_147487_a("witchMagic", e.x + 0.5, e.y + 1, e.z + 0.5, 30, 0.4, 0.6, 0.4, 0.05);
        e.world.playSoundEffect(e.x + 0.5, e.y + 0.5, e.z + 0.5, "mob.wither.hurt", 1.0F, 0.6F);
    }

    /**
     * A headstone of a grave in this Soul Fiend's graveyard, broken for the first time in his life: true (and it is remembered). A headstone placed
     * again and broken again counts no more - otherwise "place, break" bred souls and healed him without end.
     */
    static boolean desecrate(EntitySoulFiend f, int x, int y, int z) {
        int[] h = LairSummons.home(f);
        if (h == null || y != h[1]) return false;
        List<int[]> graves = MortumArenas.graves();
        for (int i = 0; i < graves.size(); i++) {
            int[] g = graves.get(i);
            if (x != h[0] + g[0] || z != h[2] + g[1] + 1) continue;
            NBTTagCompound d = f.getEntityData();
            int[] done = d.getIntArray(DESECRATED);
            for (int k : done) if (k == i) return false;
            int[] more = java.util.Arrays.copyOf(done, done.length + 1);
            more[done.length] = i;
            d.setIntArray(DESECRATED, more);
            return true;
        }
        return false;
    }

    /**
     * For a hit on the twins and the Soul Fiend ({@link #onAttack}): true - the hit does not land. While at least one of his souls is alive, the
     * Soul Fiend is invulnerable. A twin outside his duel can't be hurt.
     */
    public static boolean shielded(EntityLiving v, DamageSource source) {
        if (!arena(v) || source == DamageSource.outOfWorld) return false;
        if (twin(v) && !duelist(v)) {
            ((WorldServer) v.worldObj).func_147487_a("magicCrit", v.posX, v.posY + v.height / 2, v.posZ, 8, 0.6, 0.6, 0.6, 0.1);
            return true;
        }
        if (!(v instanceof EntitySoulFiend) || souls(v).isEmpty()) return false;
        ((WorldServer) v.worldObj).func_147487_a("witchMagic", v.posX, v.posY + v.height / 2, v.posZ, 10, 0.5, 0.8, 0.5, 0.05);
        return true;
    }

    // ---------------- Vamacheron

    /** Vamacheron's turn: stun, windup, charge. */
    public static void vamacheronTurn(EntityLiving v) {
        if (!arena(v)) return;
        NBTTagCompound d = v.getEntityData();
        int stun = d.getInteger(STUNNED), wind = d.getInteger(WIND), dash = d.getInteger(DASH);
        if (stun > 0) {
            d.setInteger(STUNNED, stun - 1);
            v.motionX = v.motionZ = 0;
            v.getNavigator().clearPathEntity();
            if (stun % 10 == 0) ((WorldServer) v.worldObj).func_147487_a("magicCrit", v.posX, v.posY + v.height, v.posZ, 6, 0.4, 0.2, 0.4, 0.05);
            return;
        }
        if (wind > 0) {
            d.setInteger(WIND, wind - 1);
            v.motionX = v.motionZ = 0;
            v.getNavigator().clearPathEntity();
            if (wind % 4 == 0) ((WorldServer) v.worldObj).func_147487_a("largesmoke", v.posX, v.posY + 0.2, v.posZ, 6, 0.6, 0.1, 0.6, 0.02);
            if (wind == 1) {
                d.setInteger(DASH, DASH_TICKS);
                v.worldObj.playSoundAtEntity(v, "mob.enderdragon.growl", 1.5F, 1.4F);
            }
            return;
        }
        if (dash > 0) {
            dashTick(v, dash);
            return;
        }
        EntityPlayer p = target(v, 40);
        if (p != null && v.ticksExisted % CHARGE == 0) startCharge(v, p);
    }

    /** Windup: remember the direction to the target. */
    public static void startCharge(EntityLiving v, EntityLivingBase p) {
        double dx = p.posX - v.posX, dz = p.posZ - v.posZ, l = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
        NBTTagCompound d = v.getEntityData();
        d.setDouble("dreDashX", dx / l);
        d.setDouble("dreDashZ", dz / l);
        d.setInteger(WIND, WINDUP);
        v.rotationYaw = v.renderYawOffset = (float) Math.toDegrees(Math.atan2(-dx, dz));
        v.worldObj.playSoundAtEntity(v, "mob.wolf.growl", 2.0F, 0.5F);
    }

    /** Charge turn: in a straight line; if it hits a player - damage and knockback; if it hits an obstacle - stunned. */
    public static void dashTick(EntityLiving v, int dash) {
        NBTTagCompound d = v.getEntityData();
        double dx = d.getDouble("dreDashX"), dz = d.getDouble("dreDashZ");
        v.getNavigator().clearPathEntity();
        if (dash < DASH_TICKS - 2 && v.isCollidedHorizontally) {
            d.setInteger(DASH, 0);
            d.setInteger(STUNNED, STUN);
            v.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, STUN, 5));
            v.worldObj.playSoundAtEntity(v, "random.anvil_land", 1.5F, 0.5F);
            ((WorldServer) v.worldObj).func_147487_a("explode", v.posX, v.posY + 1, v.posZ, 10, 0.8, 0.8, 0.8, 0.05);
            return;
        }
        d.setInteger(DASH, dash - 1);
        v.motionX = dx * 1.1;
        v.motionZ = dz * 1.1;
        v.velocityChanged = true;
        for (Object o : v.worldObj.getEntitiesWithinAABB(EntityPlayer.class, v.boundingBox.expand(0.6, 0.2, 0.6))) {
            EntityPlayer p = (EntityPlayer) o;
            if (p.hurtResistantTime > 10) continue;
            p.attackEntityFrom(DamageSource.causeMobDamage(v), DASH_DMG);
            p.addVelocity(dx * 1.5, 0.5, dz * 1.5);
            p.velocityChanged = true;
        }
    }
}
