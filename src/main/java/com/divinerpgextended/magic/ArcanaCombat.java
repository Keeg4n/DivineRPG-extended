package com.divinerpgextended.magic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.divinerpg.utils.events.ArcanaHelper;
import net.divinerpg.utils.items.ArcanaItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.divinerpgextended.asm.hooks.ArcanaHooks;
import com.divinerpgextended.cold.ColdHandler;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Arcane damage and combat.
 * <ul>
 * <li>Projectiles of the player's arcane weapons are marked when they appear: damage from {@link #BASE} growing with the player's stage
 * ({@link ArcanaRules#stage}). Such damage goes through armor, projectiles of one volley do not overlap each other (in
 * Divine only one hit), mages of the twilight dimensions withstand it twice as well.</li>
 * <li>Stars and meteors fall from 12 blocks, not 25 (in Divine they took too long to arrive).</li>
 * <li>A player is hit with arcane damage by mages' shots, Vethea projectiles and melee strikes of Arcana mobs: first it is
 * taken by arcana ({@link ArcanaRules#absorb}).</li>
 * <li>Mages of the twilight dimensions shoot once every 1-1.5 s and only when seeing the target (in Divine - twice a second through walls).</li>
 * <li>Arcana swords add arcane damage to the hit, Storm Sword lightning does not hit its own owner.</li>
 * <li>The arcana bar survives a rejoin (Divine zeroed it on login), the potion effect restores without delay.</li>
 * </ul>
 */
public class ArcanaCombat {

    /**
     * Magic weapons of the Overworld, the Nether and the Frost lands (Whirlwind, Corrupted Cannon, Ghast Cannon, Sound of Music and Sound of Carols):
     * their own damage, as in Divine, but arcane - it hits mobs through armor, for a player arcana takes it first.
     */
    static final java.util.Set<Item> OWN_DAMAGE = new java.util.HashSet<Item>();
    /** The projectile's own damage, but arcane: the projectile marker. */
    static final String PIERCE = "dreArcPierce";

    /** Nightlong: 115 damage in Divine - half of that, through armor. */
    static final String EVERNIGHT = "dreEvernight";
    public static final float EVERNIGHT_K = 0.5F;

    /** A bullet of the Arcana Exploder volley: like blitz buckshot, hits the player with every bullet too. */
    static final String VOLLEY = "dreArcVolley";
    public static final String DMG = "dreArcDmg", MOB = "dreArcMob", NEXT_SHOT = "dreNextShot", SAVED = "dreArcSaved";
    /** Base arcane damage of a projectile by the weapon in hand (on entering Arcana). */
    static final Map<Item, Float> BASE = new HashMap<Item, Float>();
    /** Bonus of Arcana swords to the hit (arcane damage). */
    public static final float SWORD_BONUS = 8.0F, MAGE_RESIST = 0.5F;
    /** By how much lower than Divine falling stars and meteors are placed (Divine - 25 blocks above the target). */
    static final double DROP_LOWER = 13.0;

    private static final Set<String> MAGES = new HashSet<String>();
    private static final Set<String> VETHEA_ARCANE = new HashSet<String>();

    static {
        for (String m : new String[] { "EntityMage", "EntityMystic", "EntitySorcerer", "EntitySpellbinder" }) MAGES.add("net.divinerpg.entities.twilight." + m);
        for (String v : new String[] { "net.divinerpg.entities.vethea.projectile.EntityBouncingProjectile",
            "net.divinerpg.entities.vethea.projectile.EntityWreckBouncingProjectile", "net.divinerpg.entities.vethea.EntityLadyLunaSparkler",
            "net.divinerpg.entities.twilight.projectile.EntityTwilightMageShot" }) VETHEA_ARCANE.add(v);
    }

    public static void init() {
        BASE.put(ArcanaItems.staffStarlight, 7F);
        BASE.put(ArcanaItems.starlight, 7F);
        BASE.put(ArcanaItems.meteorMash, 30F);
        BASE.put(ArcanaItems.captainsSparkler, 14F);
        BASE.put(ArcanaItems.firefly, 9F);
        BASE.put(ArcanaItems.meriksMissile, 35F);
        BASE.put(ArcanaItems.arcaniteBlaster, 3F);
        BASE.put(ArcanaItems.generalsStaff, 16F);
        OWN_DAMAGE.add(net.divinerpg.utils.items.VanillaItemsWeapons.maelstrom);
        OWN_DAMAGE.add(net.divinerpg.utils.items.VanillaItemsWeapons.corruptedCannon);
        OWN_DAMAGE.add(net.divinerpg.utils.items.VanillaItemsWeapons.ghastCannon);
        OWN_DAMAGE.add(net.divinerpg.utils.items.IceikaItems.soundOfMusic);
        OWN_DAMAGE.add(net.divinerpg.utils.items.IceikaItems.soundOfCarols);
    }

    public static boolean isMage(Entity e) {
        return e != null && MAGES.contains(e.getClass().getName());
    }

    static boolean arcanaSword(Item i) {
        return i == ArcanaItems.arcaniumSaber || i == ArcanaItems.arcaniteBlade || i == ArcanaItems.shadowSword || i == ArcanaItems.stormSword
            || i == ArcanaItems.liviciaSword;
    }

    /** Base damage of the weapon in hand or null if it is not an arcane weapon. */
    public static Float base(ItemStack held) {
        if (held == null) return null;
        if (held.getItem() instanceof ItemMageStaff) return ItemMageStaff.damage(held);
        return BASE.get(held.getItem());
    }

    /** Arcane damage of this player's projectile with this weapon (with stage growth). */
    public static float damage(EntityPlayer p, ItemStack held) {
        Float b = base(held);
        return b == null ? 0 : b * ArcanaRules.stage(p) * crown(p);
    }

    /** R8 arcana Crown: arcane damage x{@link com.divinerpgextended.Config#crownArcanaDamage}. */
    public static float crown(EntityPlayer p) {
        return p != null && com.divinerpgextended.item.ArmorData.equippedCrown(p) == com.divinerpgextended.item.ArmorCrown.ARCANA
            ? com.divinerpgextended.Config.crownArcanaDamage : 1F;
    }

    // ---------------- projectiles ----------------

    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent e) {
        if (e.world.isRemote || !(e.entity instanceof EntityThrowable) || !e.entity.getClass().getName().startsWith("net.divinerpg.")) return;
        EntityThrowable t = (EntityThrowable) e.entity;
        NBTTagCompound d = t.getEntityData();
        if (d.hasKey(DMG)) return;
        EntityLivingBase thrower = t.getThrower();
        String cls = t.getClass().getSimpleName();
        // Divine creates stars and meteors without a thrower, high above the target: the owner is the nearest player with a staff
        if (thrower == null && ("EntityStar".equals(cls) || "EntityMeteor".equals(cls))) {
            EntityPlayer owner = null;
            double best = 40 * 40;
            for (Object o : e.world.playerEntities) {
                EntityPlayer p = (EntityPlayer) o;
                ItemStack h = p.getHeldItem();
                if (h == null || (h.getItem() != ArcanaItems.staffStarlight && h.getItem() != ArcanaItems.starlight && h.getItem() != ArcanaItems.meteorMash)) continue;
                double dx = p.posX - t.posX, dz = p.posZ - t.posZ, dd = dx * dx + dz * dz;
                if (dd < best) {
                    best = dd;
                    owner = p;
                }
            }
            if (owner != null) {
                d.setFloat(DMG, damage(owner, owner.getHeldItem()));
                t.setPosition(t.posX, t.posY - DROP_LOWER, t.posZ);
                if ("EntityStar".equals(cls)) ArcaneHoming.star(t, owner);
            }
            return;
        }
        if (thrower instanceof EntityPlayer && ("EntityMerikMissile".equals(cls) || "EntityFirefly".equals(cls)))
            ArcaneHoming.seeker(t, (EntityPlayer) thrower, "EntityMerikMissile".equals(cls) ? aimAtArcanaBoss(t) : null);
        if (thrower instanceof EntityPlayer && "EntitySerenadeOfIce".equals(cls)) ArcaneHoming.ice(t, (EntityPlayer) thrower);
        if (thrower instanceof EntityPlayer && "EntityGrenade".equals(cls) && thrower.getHeldItem() != null
            && thrower.getHeldItem().getItem() == ArcanaItems.laVekor) ArcaneHoming.grenade(t, (EntityPlayer) thrower);
        if (thrower instanceof EntityPlayer && "EntityShooterBullet".equals(cls) && thrower.getHeldItem() != null
            && thrower.getHeldItem().getItem() == ArcanaItems.arcaniteBlaster) {
            converge(t, (EntityPlayer) thrower);
            d.setBoolean(VOLLEY, true);
        }
        if ("EntityEvernightProjectile".equals(cls)) {
            d.setBoolean(MOB, true);
            d.setBoolean(EVERNIGHT, true);
            return;
        }
        if (thrower instanceof EntityPlayer) {
            float dmg = damage((EntityPlayer) thrower, thrower.getHeldItem());
            if (dmg > 0) d.setFloat(DMG, dmg);
            else if (VETHEA_ARCANE.contains(t.getClass().getName()) || thrower.getHeldItem() != null && OWN_DAMAGE.contains(thrower.getHeldItem().getItem())) {
                d.setBoolean(MOB, true); // Vethea staffs and Overworld magic: their own damage, but arcane
                d.setBoolean(PIERCE, true);
            }
            return;
        }
        if (VETHEA_ARCANE.contains(t.getClass().getName())) {
            if (isMage(thrower) && !mageMayShoot((EntityLiving) thrower)) {
                e.setCanceled(true);
                return;
            }
            d.setBoolean(MOB, true);
        }
    }

    /** The player's aim point for this tick (the exploder fires 30 bullets at once - the ray is computed once). */
    private static final Map<EntityPlayer, Object[]> AIM = new java.util.WeakHashMap<EntityPlayer, Object[]>();
    static final double AIM_RANGE = 32;

    /** Where the player is looking: the first creature on the ray, otherwise a block, otherwise a point at AIM_RANGE. */
    static net.minecraft.util.Vec3 aimPoint(EntityPlayer p) {
        long now = p.worldObj.getTotalWorldTime();
        Object[] c = AIM.get(p);
        if (c != null && (Long) c[0] == now) return (net.minecraft.util.Vec3) c[1];
        net.minecraft.util.Vec3 eye = net.minecraft.util.Vec3.createVectorHelper(p.posX, p.posY + p.getEyeHeight(), p.posZ);
        net.minecraft.util.Vec3 look = p.getLookVec();
        net.minecraft.util.Vec3 far = eye.addVector(look.xCoord * AIM_RANGE, look.yCoord * AIM_RANGE, look.zCoord * AIM_RANGE);
        net.minecraft.util.MovingObjectPosition blk = p.worldObj.rayTraceBlocks(net.minecraft.util.Vec3.createVectorHelper(eye.xCoord, eye.yCoord, eye.zCoord),
            net.minecraft.util.Vec3.createVectorHelper(far.xCoord, far.yCoord, far.zCoord));
        double reach = blk != null && blk.hitVec != null ? blk.hitVec.distanceTo(eye) : AIM_RANGE;
        net.minecraft.util.Vec3 best = blk != null && blk.hitVec != null ? blk.hitVec : far;
        net.minecraft.util.AxisAlignedBB sweep = p.boundingBox.addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach).expand(1, 1, 1);
        for (Object o : p.worldObj.getEntitiesWithinAABBExcludingEntity(p, sweep)) {
            Entity en = (Entity) o;
            if (!(en instanceof EntityLivingBase) || !en.canBeCollidedWith()) continue;
            net.minecraft.util.MovingObjectPosition hit = en.boundingBox.expand(0.3, 0.3, 0.3).calculateIntercept(eye, far);
            if (hit == null) continue;
            double d = hit.hitVec.distanceTo(eye);
            if (d < reach) {
                reach = d;
                best = net.minecraft.util.Vec3.createVectorHelper(en.posX, en.boundingBox.minY + en.height * 0.55, en.posZ);
            }
        }
        AIM.put(p, new Object[] { now, best });
        return best;
    }

    /**
     * The Arcana exploder's bullets converge at the aim point. Divine scatters them not by direction but by the start point (+-1.5
     * blocks on each axis), and 30 bullets fly as a parallel cloud 3 blocks wide: the target caught only part of it at any
     * distance, and those that started in a nearby wall died at once. The bullet speed is the same; one that started in a block or behind an obstacle flies out from the eyes.
     */
    static void converge(EntityThrowable b, EntityPlayer p) {
        net.minecraft.util.Vec3 aim = aimPoint(p);
        boolean inBlock = b.worldObj.getBlock(net.minecraft.util.MathHelper.floor_double(b.posX), net.minecraft.util.MathHelper.floor_double(b.posY),
            net.minecraft.util.MathHelper.floor_double(b.posZ)).getMaterial().blocksMovement();
        // in a wall or the path to the aim is blocked by a block - flies out from the eyes (from there to the aim it is clear)
        if (inBlock || b.worldObj.rayTraceBlocks(net.minecraft.util.Vec3.createVectorHelper(b.posX, b.posY, b.posZ),
            net.minecraft.util.Vec3.createVectorHelper(aim.xCoord, aim.yCoord, aim.zCoord)) != null) b.setPosition(p.posX, p.posY + p.getEyeHeight() - 0.1, p.posZ);
        double dx = aim.xCoord - b.posX, dy = aim.yCoord - b.posY, dz = aim.zCoord - b.posZ, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double v = Math.sqrt(b.motionX * b.motionX + b.motionY * b.motionY + b.motionZ * b.motionZ);
        if (len < 0.01 || v < 0.01) return;
        b.motionX = dx / len * v;
        b.motionY = dy / len * v;
        b.motionZ = dz / len * v;
    }

    private static java.lang.reflect.Field seekTarget;

    /**
     * Merik's missile near an Arcana boss immediately targets it (Divine takes the nearest living one and does not change the target while it is alive:
     * a minion or a partner nearby led the missile away). Dramix's invisibility does not hinder homing. Public for the autotest.
     */
    public static net.minecraft.entity.Entity aimAtArcanaBoss(EntityThrowable missile) {
        net.minecraft.entity.Entity best = null;
        double bd = 50 * 50;
        for (Object o : missile.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, missile.boundingBox.expand(50, 50, 50))) {
            EntityLivingBase b = (EntityLivingBase) o;
            if (!ArcanePhases.arcanaBoss(b) || !b.isEntityAlive()) continue;
            double d = b.getDistanceSqToEntity(missile);
            if (d < bd) {
                bd = d;
                best = b;
            }
        }
        if (best == null) return null;
        try {
            if (seekTarget == null) seekTarget = cpw.mods.fml.relauncher.ReflectionHelper.findField(net.divinerpg.entities.base.EntityHeatSeekingProjectile.class, "target");
            seekTarget.set(missile, best);
            return best;
        } catch (Throwable ex) {
            return null; // no field - homes in as in Divine
        }
    }

    /** A mage shoots once every 1-1.5 s and only when seeing the target. */
    static boolean mageMayShoot(EntityLiving m) {
        long now = m.worldObj.getTotalWorldTime();
        NBTTagCompound d = m.getEntityData();
        if (now < d.getLong(NEXT_SHOT)) return false;
        Entity target = m instanceof EntityCreature ? ((EntityCreature) m).getEntityToAttack() : m.getAttackTarget();
        if (target != null && !m.canEntityBeSeen(target)) return false;
        d.setLong(NEXT_SHOT, now + 20 + m.getRNG().nextInt(11));
        return true;
    }

    private static NBTTagCompound tagOf(DamageSource s) {
        Entity src = s.getSourceOfDamage();
        return src == null ? null : src.getEntityData();
    }

    /** A volley of arcane weapons: every projectile hits (in Divine after the first the target was invulnerable for half a second). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttack(LivingAttackEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        NBTTagCompound t = tagOf(e.source);
        if (t != null && t.hasKey(DMG) && (!(e.entityLiving instanceof EntityPlayer) || t.getBoolean(VOLLEY))) e.entityLiving.hurtResistantTime = 0;
    }

    private static java.lang.reflect.Field unblockable;

    /** Damage through armor (the source's isUnblockable field; the projectile's source is new every time). */
    static void pierce(DamageSource s) {
        try {
            if (unblockable == null) unblockable = cpw.mods.fml.relauncher.ReflectionHelper.findField(DamageSource.class, "isUnblockable", "field_76374_o");
            unblockable.setBoolean(s, true);
        } catch (Throwable ignored) {}
    }

    /** Attack: arcane damage of Arcana projectiles and swords. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onHurtDealt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        NBTTagCompound t = tagOf(e.source);
        boolean mage = isMage(e.entityLiving);
        if (t != null && t.hasKey(DMG)) {
            e.ammount = t.getFloat(DMG) * (mage ? MAGE_RESIST : 1F);
            if (!(e.entityLiving instanceof EntityPlayer)) pierce(e.source);
            com.divinerpgextended.debug.Debug.note(e.source.getEntity(), "Arcane damage: " + e.ammount + (mage ? " (mage holds x0.5)" : ""));
            return;
        }
        if (t != null && t.getBoolean(EVERNIGHT)) e.ammount *= EVERNIGHT_K;
        if (t != null && t.getBoolean(MOB)) {
            if (t.getBoolean(PIERCE) && !(e.entityLiving instanceof EntityPlayer)) pierce(e.source);
            if (mage) e.ammount *= MAGE_RESIST;
            return;
        }
        if (ARCANE.equals(e.source.damageType)) { // arcane sword strike
            if (mage) e.ammount *= MAGE_RESIST;
            return;
        }
        Entity a = e.source.getEntity();
        if (a instanceof EntityPlayer && e.source.getSourceOfDamage() == a && "player".equals(e.source.damageType)) {
            EntityPlayer p = (EntityPlayer) a;
            ItemStack h = p.getHeldItem();
            if (h != null && arcanaSword(h.getItem()) && !edgeQueued(e.entityLiving) && edgeReady(p) && edgePaid(p, h.getItem())) {
                // as a separate hit on the next tick: on this tick the target is already invulnerable, and a bonus to the regular hit would be cut by armor
                queueEdge(e.entityLiving, p);
            }
        }
    }

    /** Whether the target is already waiting for an arcane hit (two clicks per tick - one hit). */
    static boolean edgeQueued(EntityLivingBase target) {
        for (Object[] o : PENDING) if (o[0] == target) return true;
        return false;
    }

    /**
     * Payment for an arcane hit on an Arcana boss: the regular hit there is cancelled at the attack, there is no impact, and the Shadow Sword (Divine
     * takes its 12 arcana on impact) pays here.
     */
    static boolean edgePaidOnArcanaBoss(EntityPlayer p, Item sword) {
        if (sword != ArcanaItems.shadowSword) return edgePaid(p, sword);
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        return h != null && ArcanaRules.useBar(h, 12F, "ItemShadowSword");
    }

    /**
     * An Arcana sword's arcane hit on the target - as a separate hit on the next tick. The dummy measures the hit on its hidden copy of the player:
     * the arcane hit goes to the dummy itself (before 0.99.120 it went to the copy, and the dummy showed one regular hit).
     */
    static void queueEdge(EntityLivingBase target, EntityPlayer p) {
        if (target instanceof com.divinerpgextended.dummy.DummyGhost && ((com.divinerpgextended.dummy.DummyGhost) target).owner != null)
            target = ((com.divinerpgextended.dummy.DummyGhost) target).owner;
        PENDING.add(new Object[] { target, p, SWORD_BONUS * ArcanaRules.stage(p) * crown(p) });
    }

    /** Arcane sword hit: its own damage type, through armor. */
    public static final String ARCANE = "dre.arcane";
    private static final java.util.List<Object[]> PENDING = new java.util.ArrayList<Object[]>();

    public static DamageSource arcaneSource(EntityPlayer p) {
        return new net.minecraft.util.EntityDamageSource(ARCANE, p).setDamageBypassesArmor();
    }

    /**
     * Arcane hit on this target: on mobs - through armor, on a player - via armor (through armor the arcane hit struck a player in
     * Terra armor 2-3 times harder than a regular one; the arcana shield still takes its share first).
     */
    public static DamageSource arcaneSource(EntityPlayer p, Entity victim) {
        return victim instanceof EntityPlayer ? new net.minecraft.util.EntityDamageSource(ARCANE, p) : arcaneSource(p);
    }

    /** An arcane sword hit - no more often than once per {@link #EDGE_EVERY} ticks (on every click it removed the target's invulnerability and hit again). */
    public static final int EDGE_EVERY = 10;
    static final String EDGE_AT = "dreEdgeAt";

    static boolean edgeReady(EntityPlayer p) {
        long now = p.worldObj.getTotalWorldTime(), last = p.getEntityData().getLong(EDGE_AT);
        if (now >= last && now - last < EDGE_EVERY) return false;
        p.getEntityData().setLong(EDGE_AT, now);
        return true;
    }

    /**
     * Whether the arcane hit is paid: the Arcana Saber and Blade deduct arcana themselves before the hit (otherwise there is no hit), the Shadow Sword - after
     * (so that it has enough), Storm Sword and the Livicia Sword - 6 arcana for the arcane hit itself.
     */
    static boolean edgePaid(EntityPlayer p, Item sword) {
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h == null) return false;
        if (sword == ArcanaItems.arcaniumSaber || sword == ArcanaItems.arcaniteBlade) return true;
        if (sword == ArcanaItems.shadowSword) return h.getBarValue() >= ArcanaRules.cost("ItemShadowSword", 12F);
        return ArcanaRules.useBar(h, 6F, "ArcaneEdge");
    }

    /** Deferred arcane sword hits. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) flushEdges();
    }

    /** Deal the deferred arcane hits (end of the server tick; the selftest calls it itself). */
    public static void flushEdges() {
        if (PENDING.isEmpty()) return;
        java.util.List<Object[]> now = new java.util.ArrayList<Object[]>(PENDING);
        PENDING.clear();
        for (Object[] h : now) {
            EntityLivingBase t = (EntityLivingBase) h[0];
            EntityPlayer p = (EntityPlayer) h[1];
            if (t.isDead || t.getHealth() <= 0) continue;
            t.hurtResistantTime = 0;
            t.attackEntityFrom(arcaneSource(p, t), (Float) h[2]);
            if (t.worldObj instanceof net.minecraft.world.WorldServer) ((net.minecraft.world.WorldServer) t.worldObj).func_147487_a("witchMagic", t.posX,
                t.posY + t.height * 0.6, t.posZ, 12, t.width * 0.4, t.height * 0.3, t.width * 0.4, 0.05);
        }
    }

    /** Whether this hit on a player is arcane. */
    public static boolean incoming(DamageSource s) {
        if ("arcana".equals(s.damageType) || ARCANE.equals(s.damageType)) return true;
        NBTTagCompound t = tagOf(s);
        if (t != null && (t.getBoolean(MOB) || t.hasKey(DMG))) return true;
        Entity a = s.getEntity();
        return a != null && a == s.getSourceOfDamage() && "mob".equals(s.damageType) && a.getClass().getName().startsWith("net.divinerpg.entities.arcana.");
    }

    /** Arcane damage of a player's projectiles and staffs against another player: x{@link #PVP_K} (armor and the arcana shield cut it a lot). */
    public static final float PVP_K = 1.5F;

    /** Defense: arcane damage is first taken by the player's arcana. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurtTaken(LivingHurtEvent e) {
        if (!(e.entityLiving instanceof EntityPlayer) || e.entityLiving.worldObj.isRemote || !incoming(e.source)) return;
        EntityPlayer p = (EntityPlayer) e.entityLiving;
        NBTTagCompound tag = tagOf(e.source);
        if (tag != null && e.source.getEntity() instanceof EntityPlayer && e.source.getEntity() != p && (tag.hasKey(DMG) || tag.getBoolean(PIERCE)))
            e.ammount *= PVP_K;
        // the arcane hit is visible: purple sparks, like Arcana swords
        if (p.worldObj instanceof net.minecraft.world.WorldServer) ((net.minecraft.world.WorldServer) p.worldObj).func_147487_a("witchMagic", p.posX,
            p.posY + p.height * 0.6, p.posZ, 12, p.width * 0.4, p.height * 0.3, p.width * 0.4, 0.05);
        float before = e.ammount;
        e.ammount = ArcanaRules.absorb(p, e.ammount);
        if (e.ammount < before) com.divinerpgextended.debug.Debug.note(p, String.format("Arcana absorbed %.1f of %.1f arcane damage", before - e.ammount, before));
    }

    /** Storm Sword lightning hits around the owner, not the owner himself. */
    @SubscribeEvent
    public void onLightning(EntityStruckByLightningEvent e) {
        if (!(e.entity instanceof EntityPlayer)) return;
        ItemStack h = ((EntityPlayer) e.entity).getHeldItem();
        if (h != null && h.getItem() == ArcanaItems.stormSword) e.setCanceled(true);
    }

    /** From twilight dimension mages - their staff (4%, +1% per looting level). */
    @SubscribeEvent
    public void onDrops(LivingDropsEvent e) {
        if (!isMage(e.entityLiving) || !e.recentlyHit || e.entityLiving.worldObj.isRemote) return;
        int meta = ItemMageStaff.metaOf(e.entityLiving);
        if (meta < 0 || e.entityLiving.worldObj.rand.nextFloat() >= 0.04F + 0.01F * e.lootingLevel) return;
        e.drops.add(new net.minecraft.entity.item.EntityItem(e.entityLiving.worldObj, e.entityLiving.posX, e.entityLiving.posY, e.entityLiving.posZ,
            new ItemStack(com.divinerpgextended.registry.ModItems.mageStaff, 1, meta)));
    }

    // ---------------- bar recovery and saving ----------------

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer p = e.player;
        if (e.phase != TickEvent.Phase.END || p.worldObj.isRemote) return;
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h == null) return;
        NBTTagCompound d = p.getEntityData();
        if (d.hasKey(SAVED) && p.ticksExisted > 2) { // after login: Divine zeroed the bar - restore what it was
            h.setBarValue(Math.min(d.getFloat(SAVED), ArcanaHooks.max(p)));
            d.removeTag(SAVED);
        }
        float max = ArcanaHooks.max(p);
        int mult = ArcanaRules.buffMult(p);
        if (mult > 0) {
            h.regenDelay = 0;
            if (h.getBarValue() < max) h.forceRegen(mult - 1);
        } else if (h.regenDelay == 0 && h.getBarValue() < max && com.divinerpgextended.accessory.Accessories.wears(p, com.divinerpgextended.trinket.Trinket.CLARITY_CRYSTAL)) {
            h.forceRegen(0.5F);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        ArcanaHelper h = ArcanaHelper.getProperties(e.player);
        if (h == null) return;
        NBTTagCompound ps = e.player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        ps.setFloat(SAVED, h.getBarValue());
        e.player.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, ps);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        NBTTagCompound ps = e.player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (ps.hasKey(SAVED)) e.player.getEntityData().setFloat(SAVED, ps.getFloat(SAVED));
    }

    /** Death removes potion effects. */
    @SubscribeEvent
    public void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
        if (e.entityLiving instanceof EntityPlayer && !e.entityLiving.worldObj.isRemote) ArcaneEffects.clear((EntityPlayer) e.entityLiving);
    }
}
