package com.divinerpgextended.portal;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

import org.apache.logging.log4j.LogManager;

import com.divinerpgextended.compat.Bukkit;

/**
 * Fast player teleports (the Ender armor's void step and rescue, the Ender scepter, the teleportation crystal) ask the server for permission:
 * on a hybrid core (Cauldron, Thermos, KCauldron) - with the regular Bukkit teleport event with cause ENDER_PEARL. It is
 * checked by region plugins (WorldGuard and others): a teleport ban in a region cancels the event - no teleport. On pure
 * Forge (without Bukkit) - always allowed. If the check fails on a hybrid core (a reflection error, an exception on the Bukkit side), that
 * teleport is refused and the error goes to the log once; the next teleport is checked again - the check is never switched off. The
 * Bukkit event itself is sent by {@link Bukkit#teleport}.
 */
public final class TeleportGuard {

    private static boolean warned;

    private TeleportGuard() {}

    private static synchronized void warn(Throwable t) {
        if (warned) return;
        warned = true;
        LogManager.getLogger("divinerpgextended").warn("Teleport check in claims failed - such a teleport is refused, the next one is checked again: {}",
            t.toString());
    }

    /** Whether the server allows a fast teleport of the player from the current point to (x, y, z). */
    public static boolean allowed(EntityPlayer p, double x, double y, double z) {
        if (!(p instanceof EntityPlayerMP) || p instanceof net.minecraftforge.common.util.FakePlayer) return true;
        if (!Bukkit.present()) return true; // pure Forge: no region plugins
        try {
            return Bukkit.teleport((EntityPlayerMP) p, x, y, z);
        } catch (Throwable t) { // Bukkit is there, but cannot be asked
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
