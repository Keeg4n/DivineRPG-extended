package com.divinerpgextended.world.twilight;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.divinerpg.items.arcana.ItemAttractor;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.events.ArcanaHelper;
import net.divinerpg.utils.items.VanillaItemsWeapons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.claims.Protection;
import com.divinerpgextended.entity.EntityAttractorPull;
import com.divinerpgextended.entity.mini.EntityMiniBoss;
import com.divinerpgextended.wanderer.PerkEffects;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Sea weapons.
 * <ul>
 * <li>Wetness: in water and in rain sea weapons hit {@link #WET_BONUS} harder, in the Wildwood downpour Aquastrive armor does too.</li>
 * <li>Harpoon: a thrown anchor pulls the target to the player, no more than once per {@link #HARPOON_EVERY} ticks; a hit with this anchor in hand in the
 * next {@link #HARPOON_WINDOW} ticks is stronger by a factor of {@link #HARPOON_HIT}. It does not pull a boss, but pulls the player toward it. Range: Crab 8,
 * Shark 12, Bowhead 12 with a one-second stun, Liopleurodon 16 and up to three targets; from the water one and a half times farther.</li>
 * </ul>
 * The harpoon pulls players only with melee.pvp and not in a protected region.
 */
public class SeaWeapons {

    public static final float WET_BONUS = 1.25F, HARPOON_HIT = 1.5F;
    public static final int HARPOON_EVERY = 60, HARPOON_WINDOW = 40;
    public static final String PULL_AT = "dreHarpoonAt";
    private static final String SEA = "dreSeaShot", ANCHOR = "dreAnchor", HIT_UNTIL = "dreHarpoonHit";
    private static final double[] RANGE = { 8, 12, 12, 16 };
    private static final double SWARM = 4, WATER_RANGE = 1.5;
    private static Set<Item> sea;
    /** The dash waits for the end of the tick: right after damage the game itself knocks the target away. */
    private static final List<Object[]> PULLS = new ArrayList<Object[]>();

    private static Set<Item> sea() {
        if (sea == null) {
            Set<Item> s = new HashSet<Item>();
            java.util.Collections.addAll(s, VanillaItemsWeapons.oceanKnife, VanillaItemsWeapons.aquaticMaul, VanillaItemsWeapons.aquaticTrident, VanillaItemsWeapons.aquaticDagger, VanillaItemsWeapons.aquaton,
                VanillaItemsWeapons.sharkSword, VanillaItemsWeapons.crabclawMaul, VanillaItemsWeapons.dualClaw, VanillaItemsWeapons.aquatoothSword, VanillaItemsWeapons.aquatoothMaul,
                VanillaItemsWeapons.crabclawCannon, VanillaItemsWeapons.bowheadCannon, VanillaItemsWeapons.crabAnchor, VanillaItemsWeapons.sharkAnchor, VanillaItemsWeapons.bowheadAnchor,
                VanillaItemsWeapons.liopleurodonAnchor);
            sea = s;
        }
        return sea;
    }

    public static boolean seaWeapon(Item i) {
        return i != null && sea().contains(i);
    }

    /** Anchor number (-1 - not an anchor). */
    public static int anchor(Item i) {
        // the Crab anchor and the Liopleurodon anchor since 0.99.113 are summons ({@link com.divinerpgextended.magic.AnchorSummons}), not harpoons
        return i == null ? -1 : i == VanillaItemsWeapons.sharkAnchor ? 1 : i == VanillaItemsWeapons.bowheadAnchor ? 2 : -1;
    }

    /** Harpoon range of this anchor without the water adjustment (for the tooltip). */
    public static int range(int anchor) {
        return (int) RANGE[anchor];
    }

    /** The player is wet: in water or in rain. In twilight dimensions the sky is its own: only the downpour counts there. */
    public static boolean wet(EntityPlayer p) {
        if (p.isInWater()) return true;
        if (TwilightWorld.of(p.dimension) == null) return p.isWet();
        return WorldWeather.rain(p.worldObj) && WorldWeather.open(p);
    }

    /** A projectile fired by a sea weapon remembers this: while it flies, the player could have changed the held item. */
    public static void tagShot(Entity shot) {
        if (!(shot instanceof EntityThrowable) || !(((EntityThrowable) shot).getThrower() instanceof EntityPlayer)) return;
        ItemStack held = ((EntityThrowable) shot).getThrower().getHeldItem();
        if (held == null || !seaWeapon(held.getItem())) return;
        shot.getEntityData().setBoolean(SEA, true);
        if (anchor(held.getItem()) >= 0) shot.getEntityData().setInteger(ANCHOR, anchor(held.getItem()));
    }

    public static void onJoin(EntityJoinWorldEvent e) {
        if (!e.world.isRemote) tagShot(e.entity);
    }

    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote || !(e.source.getEntity() instanceof EntityPlayer)) return;
        EntityPlayer p = (EntityPlayer) e.source.getEntity();
        Entity via = e.source.getSourceOfDamage();
        boolean melee = via == p, shot = via != null && via.getEntityData().getBoolean(SEA);
        ItemStack held = p.getHeldItem();
        boolean seaHit = shot || melee && held != null && seaWeapon(held.getItem());
        if (seaHit && wet(p) || WorldWeather.rain(p.worldObj) && WorldWeather.open(p) && PerkEffects.wearsWaterArmor(p)) e.ammount *= WET_BONUS;
        long now = p.worldObj.getTotalWorldTime();
        if (melee && held != null && anchor(held.getItem()) >= 0 && p.getEntityData().getLong(HIT_UNTIL) > now) {
            e.ammount *= HARPOON_HIT;
            p.getEntityData().removeTag(HIT_UNTIL);
        }
        if (shot && via.getEntityData().hasKey(ANCHOR)) harpoon(p, e.entityLiving, via.getEntityData().getInteger(ANCHOR), now);
    }

    private static boolean tall(EntityLivingBase t) {
        return Boss.isBoss(t) || t instanceof EntityMiniBoss || Boss.of(t) != null;
    }

    private static boolean pullable(EntityPlayer p, EntityLivingBase t) {
        // a player - only where PvP is allowed, a villager or an animal - not out of someone else's region
        if (Protection.spare(p, t)) return false;
        return t.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue() < 1.0;
    }

    private static void harpoon(EntityPlayer p, EntityLivingBase t, int kind, long now) {
        if (p.getEntityData().hasKey(PULL_AT) && now - p.getEntityData().getLong(PULL_AT) < HARPOON_EVERY) return;
        double range = RANGE[kind] * (p.isInWater() ? WATER_RANGE : 1);
        if (p.getDistanceToEntity(t) > range) return;
        if (tall(t)) {
            PULLS.add(new Object[] { p, t });
        } else {
            if (!pullable(p, t)) return;
            PULLS.add(new Object[] { t, p });
            if (kind == 2) t.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 9));
            if (kind == 3) {
                int more = 2;
                for (Object o : t.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, t.boundingBox.expand(SWARM, SWARM, SWARM))) {
                    EntityLivingBase x = (EntityLivingBase) o;
                    if (more == 0) break;
                    if (x == t || x == p || !(x instanceof IMob) || tall(x) || !pullable(p, x)) continue;
                    PULLS.add(new Object[] { x, p });
                    more--;
                }
            }
        }
        p.getEntityData().setLong(PULL_AT, now);
        p.getEntityData().setLong(HIT_UNTIL, now + HARPOON_WINDOW);
        p.worldObj.playSoundAtEntity(p, "random.bowhit", 1.0F, 0.6F);
    }

    /**
     * Right click into the air with the Arcanium Attractor (server): Divine's ItemAttractor shot (arcana, sound, projectile), the projectile
     * being the add-on's {@link EntityAttractorPull}, whose pull is {@link #attract}. Divine's shot is server-only, the client has nothing to
     * predict.
     */
    public static void onAttractorUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.world.isRemote || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        if (s == null || !(s.getItem() instanceof ItemAttractor)) return;
        e.useItem = Event.Result.DENY;
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h == null || !h.useBar(ATTRACTOR_ARCANA)) return; // the price follows ArcanaRules
        e.world.playSoundAtEntity(p, Sounds.reflector.getPrefixedName(), 1.0F, 1.0F);
        e.world.spawnEntityInWorld(new EntityAttractorPull(e.world, p));
    }

    /** Divine's arcana price of the attractor (ItemAttractor). */
    static final float ATTRACTOR_ARCANA = 20;

    /**
     * Divine attractor ({@link EntityAttractorPull}): pulls toward the thrower as in Divine, but a player - only where
     * PvP is allowed, and the push reaches the player's client (in Divine players were not pulled).
     */
    public static void attract(Entity t, double x, double y, double z, EntityThrowable a) {
        EntityLivingBase by = a.getThrower();
        if (by == t) return;
        if (t instanceof EntityLivingBase) {
            // players - only where PvP is allowed; villagers, animals and pets - not out of someone else's region
            if (Protection.shielded(t) && (by == null || Protection.spare(by, t))) return;
        } else if (by instanceof EntityPlayer && !Protection.canBuild((EntityPlayer) by, MathHelper.floor_double(t.posX),
            MathHelper.floor_double(t.posY), MathHelper.floor_double(t.posZ))) {
            return; // carts, boats and other things - not out of someone else's region
        }
        t.addVelocity(x, y, z);
        if (t instanceof EntityPlayer) t.velocityChanged = true;
    }

    /** Yank everyone who was hooked: the speed is calculated to stop next to the one it pulls toward. */
    public static void flushPulls() {
        for (Object[] pull : PULLS) {
            Entity who = (Entity) pull[0], to = (Entity) pull[1];
            if (who.isDead || to.isDead) continue;
            double dx = to.posX - who.posX, dz = to.posZ - who.posZ, far = Math.sqrt(dx * dx + dz * dz), d = Math.max(0.5, far);
            double push = Math.min(2.0, far * 0.18);
            who.motionX = dx / d * push;
            who.motionZ = dz / d * push;
            who.motionY = 0.35;
            who.isAirBorne = true;
            who.velocityChanged = true;
        }
        PULLS.clear();
    }

    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && !PULLS.isEmpty()) flushPulls();
    }
}
