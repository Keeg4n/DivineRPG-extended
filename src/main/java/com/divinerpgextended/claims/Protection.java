package com.divinerpgextended.claims;

import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

import com.divinerpgextended.compat.Bukkit;
import com.divinerpgextended.core.Dre;

/**
 * Protected regions with PvP disabled: addon weapon and armor effects (ignite, poison, slowness, wave, damage reflection) do not affect
 * players or peaceful or neutral creatures there (zombie pigmen and spiders do not count, they can be hit).
 * <p>
 * Effects are applied in LivingHurtEvent, while a region (WorldGuard on a hybrid server) cancels the damage later - so
 * we ask ourselves: PvP is off on the whole server, the WorldGuard pvp flag at the target's position, or a plugin cancelled a trial hit
 * from player to player. Without Bukkit and WorldGuard only the server setting remains. The Bukkit side of the checks is in
 * {@link Bukkit}; here - what a check that cannot be made means (refused) and the Forge checks.
 */
public final class Protection {

    /** Whose a boss loot share is (the player's UUID; null - anyone's): halite/Halite.owner, set by setup/Bindings. */
    public static Function<ItemStack, String> shareOwner = s -> null;
    /** The player a pet or summon belongs to (null - none): item/ItemPetWhistle.owner, set by setup/Bindings. */
    public static Function<Entity, EntityPlayer> petOwner = e -> null;
    /** Who threw one of the add-on's thrown weapons (null - not one): entity/EntityTomahawk.owner, set by setup/Bindings. */
    public static Function<Entity, Entity> thrownBy = e -> null;

    /** Our own trial block events are being posted: addon listeners with side effects (furnace modules dropping) ignore them. */
    public static boolean probing;
    private static boolean warnedBuild, warnedBreak, warnedHit;

    private static void warn(String what, Throwable t) {
        Dre.LOG.warn("Claims: " + what + " cannot be checked - it is refused everywhere (" + t + ")");
    }

    /** Spawn protection and adventure mode. */
    private static boolean vanillaEdit(EntityPlayer p, int x, int y, int z) {
        return p.canPlayerEdit(x, y, z, 1, p.getHeldItem()) && p.worldObj.canMineBlock(p, x, y, z);
    }

    /**
     * Whether the player may place a block at the point, when an item places it itself, bypassing normal placement: spawn protection and adventure
     * mode, and on a hybrid server - a trial Bukkit block place event, which region plugins (WorldGuard, GriefPrevention...) cancel; on plain
     * Forge - a trial Forge place event for claim mods. The block itself is not placed. If the check breaks (another core), placing is refused.
     */
    public static boolean canBuild(EntityPlayer p, int x, int y, int z) {
        if (p == null || !vanillaEdit(p, x, y, z)) return false;
        if (p.worldObj.isRemote) return true;
        if (!Bukkit.claims()) {
            BlockEvent.PlaceEvent ev = new BlockEvent.PlaceEvent(
                BlockSnapshot.getBlockSnapshot(p.worldObj, x, y, z), p.worldObj.getBlock(x, y - 1, z), p);
            return !post(ev);
        }
        try {
            return Bukkit.place(p, x, y, z); // by reflection: once it fails, placing is refused from then on
        } catch (Throwable t) {
            if (!warnedBuild) warn("placing blocks by addon items", t);
            warnedBuild = true;
            return false;
        }
    }

    /**
     * Whether the player may remove or replace the block at the point, when the addon does it itself (not by mining): spawn protection and adventure
     * mode, and on a hybrid server - a trial Bukkit block break event, on plain Forge - a trial Forge break event. Air - as placing.
     */
    public static boolean canBreak(EntityPlayer p, int x, int y, int z) {
        if (p == null || !vanillaEdit(p, x, y, z)) return false;
        if (p.worldObj.isRemote) return true;
        if (p.worldObj.isAirBlock(x, y, z)) return canBuild(p, x, y, z);
        if (!Bukkit.claims()) {
            BlockEvent.BreakEvent ev = new BlockEvent.BreakEvent(x, y, z, p.worldObj,
                p.worldObj.getBlock(x, y, z), p.worldObj.getBlockMetadata(x, y, z), p);
            return !post(ev);
        }
        try {
            return Bukkit.breakBlock(p, x, y, z);
        } catch (Throwable t) {
            if (!warnedBreak) warn("removing blocks by addon items", t);
            warnedBreak = true;
            return false;
        }
    }

    private static final java.util.Map<String, long[]> BUILD = new java.util.HashMap<>();

    /** {@link #canBuild} remembered for 2 seconds: for checks every tick (a magnet, a pet collecting items). */
    public static boolean canBuildCached(EntityPlayer p, int x, int y, int z) {
        MinecraftServer s = MinecraftServer.getServer();
        int now = s == null ? 0 : s.getTickCounter();
        String key = p.getEntityId() + ":" + p.dimension + ":" + x + "," + y + "," + z;
        long[] c = BUILD.get(key);
        if (c != null && now - c[0] >= 0 && now - c[0] < 40) return c[1] != 0;
        boolean r = canBuild(p, x, y, z);
        if (BUILD.size() > 4096) BUILD.clear();
        BUILD.put(key, new long[] { now, r ? 1 : 0 });
        return r;
    }

    /** An item on the ground may be pulled or brought to the player: not someone else's boss loot share, not out of someone else's region. */
    public static boolean mayFetch(EntityPlayer p, EntityItem it) {
        String own = shareOwner.apply(it.getEntityItem());
        if (own != null && !own.equals(p.getUniqueID().toString())) return false;
        String vanillaOwner = it.func_145798_i();
        if (vanillaOwner != null && !vanillaOwner.isEmpty() && !vanillaOwner.equals(p.getCommandSenderName()) && it.lifespan - it.age > 200) return false;
        return canBuildCached(p, MathHelper.floor_double(it.posX), MathHelper.floor_double(it.posY),
            MathHelper.floor_double(it.posZ));
    }

    /** Placing a block in place of another one: both. */
    public static boolean canReplace(EntityPlayer p, int x, int y, int z) {
        return canBreak(p, x, y, z) && (p.worldObj.isAirBlock(x, y, z) || canBuild(p, x, y, z));
    }

    /** A trial Forge event: true - cancelled. Addon listeners know it is a probe ({@link #probing}). */
    private static boolean post(cpw.mods.fml.common.eventhandler.Event ev) {
        boolean was = probing;
        probing = true;
        try {
            return MinecraftForge.EVENT_BUS.post(ev);
        } finally {
            probing = was;
        }
    }

    private Protection() {}

    /** Whom the region protects: players and non-hostile creatures, except zombie pigmen and spiders. */
    public static boolean shielded(Entity victim) {
        if (victim instanceof EntityPlayer) return true;
        if (!(victim instanceof EntityLivingBase) || victim instanceof EntityPigZombie || victim instanceof EntitySpider) return false;
        return !(victim instanceof IMob);
    }

    /** The player responsible for the attacker: the player himself, the owner of a pet or summon, the shooter of a projectile; otherwise null. */
    public static EntityPlayer playerOf(Entity a) {
        for (int i = 0; i < 3 && a != null; i++) {
            if (a instanceof EntityPlayer) return (EntityPlayer) a;
            EntityPlayer pet = petOwner.apply(a); // tamed Divine pets (owner by name), ghosts, arcana summons
            if (pet != null) return pet;
            Entity next = null;
            if (a instanceof IEntityOwnable) {
                Entity o = ((IEntityOwnable) a).getOwner();
                next = o;
            }
            if (next == null && a instanceof EntityThrowable) next = ((EntityThrowable) a).getThrower();
            if (next == null && a instanceof EntityArrow) next = ((EntityArrow) a).shootingEntity;
            if (next == null && a instanceof EntityFireball) next = ((EntityFireball) a).shootingEntity;
            if (next == null) next = thrownBy.apply(a);
            a = next;
        }
        return null;
    }

    /** Trial hits for one attacker - victim pair are remembered for half a second: one hit asks several times, summons ask every tick. */
    private static final java.util.Map<Long, long[]> HITS = new java.util.HashMap<>();

    /**
     * true - the effect from attacker on victim is forbidden by the region (attacker - a player, his pet, summon or projectile, an armor wearer or null).
     * The region plugin itself decides by a trial hit from the responsible player: it knows the pvp flag for players, the build rights and
     * damage-animals for creatures, the claim trust. Before, creatures were checked only by the pvp flag, which is not set in an ordinary region -
     * the bleeding, fire and poison of addon weapons reached villagers and animals in someone else's region. If the check breaks, the effect
     * is refused.
     */
    public static boolean spare(Entity attacker, Entity victim) {
        if (victim == null || victim.worldObj.isRemote || victim == attacker || !shielded(victim)) return false;
        MinecraftServer s = MinecraftServer.getServer();
        if (victim instanceof EntityPlayer && s != null && !s.isPVPEnabled()) return true;
        if (!Bukkit.claims()) return false;
        EntityPlayer p = playerOf(attacker);
        if (p == victim) return false;
        long key = (long) (p != null ? p.getEntityId() : attacker != null ? attacker.getEntityId() : -1) << 32 | victim.getEntityId() & 0xFFFFFFFFL;
        int now = s == null ? 0 : s.getTickCounter();
        long[] c = HITS.get(key);
        if (c != null && now - c[0] >= 0 && now - c[0] < 10) return c[1] != 0;
        boolean r;
        try {
            r = Bukkit.noPvpAt(victim) || p != null && Bukkit.hitCancelled(p, victim);
        } catch (Throwable t) {
            if (!warnedHit) warn("addon weapon effects on players and peaceful creatures", t);
            warnedHit = true;
            r = true;
        }
        if (HITS.size() > 4096) HITS.clear();
        HITS.put(key, new long[] { now, r ? 1 : 0 });
        return r;
    }
}
