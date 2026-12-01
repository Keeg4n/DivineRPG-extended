package com.divinerpgextended.portal;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

import org.apache.logging.log4j.LogManager;

/**
 * Fast player teleports (the Ender armor's void step and rescue, the Ender scepter, the teleportation crystal) ask the server for permission:
 * on a hybrid core (Cauldron, Thermos, KCauldron) - with the regular Bukkit teleport event with cause ENDER_PEARL. It is
 * checked by region plugins (WorldGuard and others): a teleport ban in a region cancels the event - no teleport. On pure
 * Forge (without Bukkit) - always allowed. If the check fails on a hybrid core (a reflection error, an exception on the Bukkit side), that
 * teleport is refused and the error goes to the log once; the next teleport is checked again - the check is never switched off.
 */
public final class TeleportGuard {

    /** null - not looked up yet, FALSE - pure Forge, TRUE - Bukkit is there. */
    private static Boolean hybrid;
    /** The Bukkit methods are found (on a hybrid core); until then the lookup is repeated at each teleport. */
    private static boolean ready, warned;
    private static Method getBukkitEntity, getWorld, getLocation, getPluginManager, callEvent, isCancelled;
    private static Constructor<?> location, event;
    private static Object cause;

    private TeleportGuard() {}

    private static synchronized void init() {
        if (ready || Boolean.FALSE.equals(hybrid)) return;
        try {
            ClassLoader cl = TeleportGuard.class.getClassLoader();
            Class<?> bukkit = Class.forName("org.bukkit.Bukkit", false, cl);
            hybrid = Boolean.TRUE;
            Class<?> world = Class.forName("org.bukkit.World", false, cl);
            Class<?> player = Class.forName("org.bukkit.entity.Player", false, cl);
            Class<?> loc = Class.forName("org.bukkit.Location", false, cl);
            Class<?> causeCls = Class.forName("org.bukkit.event.player.PlayerTeleportEvent$TeleportCause", false, cl);
            Class<?> ev = Class.forName("org.bukkit.event.player.PlayerTeleportEvent", false, cl);
            Class<?> evBase = Class.forName("org.bukkit.event.Event", false, cl);
            getBukkitEntity = net.minecraft.entity.Entity.class.getMethod("getBukkitEntity");
            getWorld = player.getMethod("getWorld");
            getLocation = player.getMethod("getLocation");
            getPluginManager = bukkit.getMethod("getPluginManager");
            callEvent = getPluginManager.getReturnType().getMethod("callEvent", evBase);
            isCancelled = ev.getMethod("isCancelled");
            location = loc.getConstructor(world, double.class, double.class, double.class, float.class, float.class);
            event = ev.getConstructor(player, loc, loc, causeCls);
            for (Object c : causeCls.getEnumConstants()) if ("ENDER_PEARL".equals(c.toString())) cause = c;
            if (cause == null) throw new NoSuchFieldException("PlayerTeleportEvent.TeleportCause.ENDER_PEARL");
            ready = true;
        } catch (ClassNotFoundException e) {
            if (hybrid == null) hybrid = Boolean.FALSE; // pure Forge: no region plugins
            else warn(e);
        } catch (Throwable t) {
            if (hybrid == null) hybrid = Boolean.TRUE;
            warn(t);
        }
    }

    private static synchronized void warn(Throwable t) {
        if (warned) return;
        warned = true;
        LogManager.getLogger("divinerpgextended").warn("Teleport check in claims failed - such a teleport is refused, the next one is checked again: {}",
            t.toString());
    }

    /** Whether the server allows a fast teleport of the player from the current point to (x, y, z). */
    public static boolean allowed(EntityPlayer p, double x, double y, double z) {
        if (!(p instanceof EntityPlayerMP) || p instanceof net.minecraftforge.common.util.FakePlayer) return true;
        init();
        if (Boolean.FALSE.equals(hybrid)) return true;
        if (!ready) return false; // Bukkit is there, but cannot be asked: refused (logged in init)
        try {
            Object bp = getBukkitEntity.invoke(p);
            Object to = location.newInstance(getWorld.invoke(bp), x, y, z, p.rotationYaw, p.rotationPitch);
            Object e = event.newInstance(bp, getLocation.invoke(bp), to, cause);
            callEvent.invoke(getPluginManager.invoke(null), e);
            return !(Boolean) isCancelled.invoke(e);
        } catch (Throwable t) {
            warn(t);
            return false; // only this teleport
        }
    }

    /** The same, with a message to the player on refusal. */
    public static boolean check(EntityPlayer p, double x, double y, double z) {
        if (allowed(p, x, y, z)) return true;
        p.addChatMessage(new ChatComponentTranslation("dre.chat.teleport_denied"));
        return false;
    }

    /**
     * A teleport by an item (the Ender Scepter, the Teleportation Crystal) to (x, y, z): false, with a message to the player, when an
     * ender weapon pinned the player or a protected region forbids it. Always true on the client.
     */
    public static boolean itemTeleport(EntityPlayer p, double x, double y, double z) {
        if (p.worldObj.isRemote) return true;
        if (com.divinerpgextended.perk.EnderGear.pinned(p)) {
            p.addChatMessage(new ChatComponentTranslation("dre.chat.teleport_pinned"));
            return false;
        }
        return check(p, x, y, z);
    }
}
