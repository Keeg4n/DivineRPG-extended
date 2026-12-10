package com.divinerpgextended.claims;

import java.util.function.Predicate;

import net.divinerpg.items.arcana.ItemEnderScepter;
import net.divinerpg.items.vanilla.ItemTeleportationCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import org.apache.logging.log4j.LogManager;

import com.divinerpgextended.compat.Bukkit;
import com.divinerpgextended.compat.DivineFeatures;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * Fast player teleports (the Ender armor's void step and rescue, the Ender scepter, the teleportation crystal) ask the server for permission:
 * on a hybrid core (Cauldron, Thermos, KCauldron) - with the regular Bukkit teleport event with cause ENDER_PEARL. It is
 * checked by region plugins (WorldGuard and others): a teleport ban in a region cancels the event - no teleport. On pure
 * Forge (without Bukkit) - always allowed. If the check fails on a hybrid core (a library or reflection error, an exception on the Bukkit
 * side), that teleport is refused and the error goes to the log once; the next teleport is checked again - the check is never switched
 * off. The Bukkit event itself is sent by {@link Bukkit#teleport} (through BukkitEventsLib when the server has it).
 */
public final class TeleportGuard {

    /** An ender weapon pinned the player (weapon/EnderGear.pinned, set by setup/Bindings). */
    public static Predicate<EntityPlayer> enderPinned = p -> false;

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
        if (!(p instanceof EntityPlayerMP) || p instanceof FakePlayer) return true;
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
        if (pinned(p)) return false;
        return check(p, x, y, z);
    }

    /** An ender weapon pinned the player: no item teleport, with a message. */
    private static boolean pinned(EntityPlayer p) {
        if (!enderPinned.test(p)) return false;
        p.addChatMessage(new ChatComponentTranslation("dre.chat.teleport_pinned"));
        return true;
    }

    /**
     * Right click into the air with the Ender Scepter or the Teleportation Crystal (server): their destination, found as Divine finds it,
     * is checked by {@link #itemTeleport}; a refusal denies Divine's use - no teleport, no arcana spent, no charge used. A DivineRPG build
     * with its own guard ({@link DivineFeatures#teleportGuard}) asks the region plugins itself, so the add-on checks only the ender pin
     * and the plugins get the Bukkit teleport event once.
     */
    public static void onItemUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.world.isRemote || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        Item i = s == null ? null : s.getItem();
        double[] to = i instanceof ItemEnderScepter ? scepterTarget(p) : i instanceof ItemTeleportationCrystal ? crystalTarget(p) : null;
        if (to == null) return; // Divine does nothing either
        boolean ok = DivineFeatures.teleportGuard() ? !pinned(p) : itemTeleport(p, to[0], to[1], to[2]);
        if (!ok) e.useItem = Event.Result.DENY;
    }

    /** Where ItemEnderScepter.onItemRightClick puts the player: the block face looked at within 50 blocks (null - none). */
    static double[] scepterTarget(EntityPlayer p) {
        Vec3 from = Vec3.createVectorHelper(p.posX, p.posY + 1.62D - (double) p.yOffset, p.posZ);
        float cy = MathHelper.cos(-p.rotationYaw * 0.01745329F - (float) Math.PI), sy = MathHelper.sin(-p.rotationYaw * 0.01745329F - (float) Math.PI);
        float cp = -MathHelper.cos(-p.rotationPitch * 0.01745329F), sp = MathHelper.sin(-p.rotationPitch * 0.01745329F);
        double reach = 50.0D;
        MovingObjectPosition hit = p.worldObj.rayTraceBlocks(from, from.addVector((double) (sy * cp) * reach, (double) sp * reach, (double) (cy * cp) * reach));
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return null;
        int x = hit.blockX, y = hit.blockY, z = hit.blockZ;
        switch (hit.sideHit) {
            case 0: y--; break;
            case 1: y++; break;
            case 2: z--; break;
            case 3: z++; break;
            case 4: x--; break;
            case 5: x++; break;
            default:
        }
        return new double[] { x + 0.5D, y, z + 0.5D };
    }

    /** Where ItemTeleportationCrystal takes the player: the bed, otherwise the Overworld spawn (null - Divine does nothing). */
    static double[] crystalTarget(EntityPlayer p) {
        if (!(p instanceof EntityPlayerMP) || p.isRiding()) return null;
        ChunkCoordinates to = p.getBedLocation(0);
        if (to == null) to = ((EntityPlayerMP) p).mcServer.worldServerForDimension(0).getSpawnPoint();
        return new double[] { to.posX + 0.5D, to.posY, to.posZ + 0.5D };
    }
}
