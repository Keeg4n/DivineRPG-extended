package com.divinerpgextended.portal;

import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.blocks.base.portal.BlockModPortal;
import net.divinerpg.libs.DivineRPGAchievements;
import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;

import com.divinerpgextended.bestiary.Bestiary.Chapter;
import com.divinerpgextended.progress.WorldGates;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * DivineRPG's portals of Iceika and the twilight worlds (BlockModPortal) send a player through on the first touch once the portal pause
 * (timeUntilPortal, the only thing Divine checks) is over, with Divine's own teleporter. The add-on sends the player itself with
 * {@link TwilightTeleporter} (a new portal on an island in the island worlds, never where the player may not build, its frame marked):
 * when a player whose pause is over comes within a block of such a portal, the add-on holds the pause above zero, so Divine's touch only
 * renews it, and at the player's next tick inside the portal it does what Divine's portal does - the same pause, the same destination,
 * the same achievements, the add-on's teleporter.
 * <p>
 * Best effort: one movement packet that carries a player more than a block into a portal (very fast flight) reaches it before the pause
 * is held, and Divine sends the player with its own teleporter, as without the add-on.
 */
public final class PortalEntry {

    /** The pause Divine sets on a transfer and renews on every touch; the pause the add-on holds. */
    static final int COOLDOWN = 10, HOLD = 2;

    /** Players the add-on holds the pause for (they may go through), with the dimension they were in then. */
    private static final Map<EntityPlayer, Integer> ARMED = new WeakHashMap<EntityPlayer, Integer>();

    private PortalEntry() {}

    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.player.worldObj.isRemote || !(e.player instanceof EntityPlayerMP) || e.player instanceof FakePlayer) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        if (p.ridingEntity != null || p.riddenByEntity != null) { // Divine sends only players on foot
            ARMED.remove(p);
            return;
        }
        Integer dim = ARMED.get(p);
        boolean armed = dim != null && dim == p.dimension;
        if (e.phase == TickEvent.Phase.START) {
            // after the last movement packet, before this tick's countdown: a touch Divine would have answered with a transfer
            BlockModPortal in = enters(true, armed, p.timeUntilPortal) ? portal(p, 0) : null;
            if (in != null) send(p, in);
            return;
        }
        // after this tick's countdown, before the next movement packet: hold the pause while the player may reach a portal with it
        if (!watches(armed, p.timeUntilPortal)) return;
        if (portal(p, 1) == null) {
            ARMED.remove(p);
            return;
        }
        if (!armed) ARMED.put(p, p.dimension);
        p.timeUntilPortal = hold(p.timeUntilPortal);
    }

    /**
     * A player inside a portal goes through: the add-on holds his pause, or it is over - Divine sends at zero, and at the start of the tick
     * a pause of 1 is about to reach zero in this tick's countdown.
     */
    static boolean enters(boolean in, boolean armed, int pause) {
        return in && (armed || pause <= 1);
    }

    /**
     * After the countdown, before the movement packet: Divine sends on a touch only at zero, so a running pause needs no hold yet (it is
     * renewed by a touch, or counted down again before the next check).
     */
    static boolean watches(boolean armed, int pause) {
        return armed || pause == 0;
    }

    /** The pause while held: at least {@link #HOLD}, so after the next countdown Divine still sees it running. */
    static int hold(int pause) {
        return Math.max(pause, HOLD);
    }

    /** What Divine's portal does on a touch with the pause over, with the add-on's teleporter. A world WorldGates keeps closed is skipped. */
    static void send(EntityPlayerMP p, BlockModPortal portal) {
        ARMED.remove(p);
        Chapter ch = WorldGates.portalTo(portal);
        if (ch != null && WorldGates.chapterOf(p.dimension) != ch && !WorldGates.allowed(p, ch)) return; // WorldGates holds the pause and says why
        p.timeUntilPortal = COOLDOWN;
        int to = p.dimension != portal.dimensionID ? portal.dimensionID : 0;
        WorldServer target = p.mcServer.worldServerForDimension(to);
        p.mcServer.getConfigurationManager().transferPlayerToDimension(p, to, new TwilightTeleporter(target, to, portal, portal.blockFrame));
        if (to == 0) return;
        if (p.dimension == ConfigurationHelper.iceika) p.triggerAchievement(DivineRPGAchievements.frozenLand);
        if (p.dimension == ConfigurationHelper.mortum) p.triggerAchievement(DivineRPGAchievements.darkAnotherDay);
        if (p.dimension == ConfigurationHelper.eden) p.triggerAchievement(DivineRPGAchievements.possibilities);
    }

    /**
     * A Divine portal block in the player's box (as the game finds the blocks an entity touches), widened by margin blocks sideways and
     * one up and down; null - none.
     */
    static BlockModPortal portal(EntityPlayer p, int margin) {
        AxisAlignedBB b = p.boundingBox;
        int x0 = MathHelper.floor_double(b.minX + 0.001D) - margin, x1 = MathHelper.floor_double(b.maxX - 0.001D) + margin;
        int y0 = MathHelper.floor_double(b.minY + 0.001D) - (margin > 0 ? 1 : 0), y1 = MathHelper.floor_double(b.maxY - 0.001D) + (margin > 0 ? 1 : 0);
        int z0 = MathHelper.floor_double(b.minZ + 0.001D) - margin, z1 = MathHelper.floor_double(b.maxZ - 0.001D) + margin;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) {
            Block k = p.worldObj.getBlock(x, y, z);
            if (k instanceof BlockModPortal) return (BlockModPortal) k;
        }
        return null;
    }
}
