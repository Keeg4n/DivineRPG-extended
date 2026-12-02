package com.divinerpgextended.compat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import theandrey.bukkit.event.BukkitEventFactory;
import theandrey.bukkit.event.BukkitEventManager;
import theandrey.bukkit.event.BukkitEventUtils;

/**
 * The trial Bukkit events through RedServer's BukkitEventsLib (github.com/RedServer/BukkitEventsLib, branch mc-1.7.10, mod id
 * {@link Bukkit#EVENTS_LIB}). The library posts each event to the plugins and answers true when it was not cancelled (allowed).
 * <p>
 * This is the only class of the add-on that names the library or the Bukkit API (BukkitBoundaryTest). Only {@link Bukkit} calls it, and
 * only on {@link Bukkit.Route#LIBRARY} - a hybrid server with the library loaded - so the JVM never loads it where they are absent (the
 * Magic client, plain Forge, a hybrid server without the library). Its methods take and return Minecraft types, boolean or Object only.
 * Each one answers or throws; the caller decides what a check that cannot be made means (Protection and TeleportGuard refuse it).
 */
final class BukkitEventsLib {

    /** The top face of the block below: the trial placement is against the block under the point, as the reflection route sends it. */
    private static final int SIDE_UP = 1;

    private BukkitEventsLib() {}

    /**
     * BukkitEventManager.callBlockPlaceEvent: the block now at the point stands for the placed one (Air where it is empty), placed against
     * the block below, with the item in the player's hand (none - null, the library's choice). false - cancelled or canBuild false.
     */
    static boolean place(EntityPlayer p, int x, int y, int z) {
        World w = p.worldObj;
        return BukkitEventManager.callBlockPlaceEvent(p, x, y, z, w.getBlock(x, y, z), w.getBlockMetadata(x, y, z), SIDE_UP, p.getHeldItem());
    }

    /** BukkitEventManager.callBlockBreakEvent: false - cancelled. */
    static boolean breakBlock(EntityPlayer p, int x, int y, int z) {
        return BukkitEventManager.callBlockBreakEvent(p, x, y, z);
    }

    /** BukkitEventManager.callEntityDamageByEntityEvent with cause ENTITY_ATTACK and no damage: true - cancelled. */
    static boolean hitCancelled(Entity attacker, Entity victim) {
        return !BukkitEventManager.callEntityDamageByEntityEvent(attacker, victim, DamageCause.ENTITY_ATTACK, 0.0D);
    }

    /**
     * BukkitEventFactory.newPlayerTeleportEvent from the player's place to (x, y, z) in his world with his look, cause ENDER_PEARL, posted
     * to the plugins as the library posts its own events: false - cancelled.
     */
    static boolean teleport(EntityPlayerMP p, double x, double y, double z) {
        PlayerTeleportEvent e = BukkitEventFactory.newPlayerTeleportEvent(p, p.posX, p.posY, p.posZ, x, y, z, p.rotationPitch, p.rotationYaw,
            TeleportCause.ENDER_PEARL);
        e.getPlayer().getServer().getPluginManager().callEvent(e);
        return !e.isCancelled();
    }

    /** The Bukkit world of a Forge world (BukkitEventUtils.getWorld), for the WorldGuard pvp flag. */
    static Object world(World w) {
        return BukkitEventUtils.getWorld(w);
    }
}
