package com.divinerpgextended.client;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Freezes while exploring Eden and Wildwood. After receiving a chunk over the network, the client re-checks light in it
 * for any world except the Overworld (air next to blocks) - the server does not fully finish the light at the edges during generation, the client corrects it.
 * Minecraft does this in steps of 128 light recalculations in a row; for floating islands and huge canopies one such step
 * takes half a second, and it can't be interrupted.
 * <p>
 * So we do the re-check ourselves, with the same Minecraft logic, but one block at a time: after each recalculation we look at the
 * clock and spend no more than {@link #BUDGET_NS} per tick, nearby chunks first. We hide chunks from Minecraft (the "checked"
 * counter), and the finishing pass by height differences (recheckGaps, also in whole columns) is handed over here too. The light comes out the same.
 * <p>
 * Both squares are still looked at every tick: a chunk left for a later tick would go to Minecraft's own check in this tick's world update,
 * which is the freeze this class is here to avoid.
 */
@SideOnly(Side.CLIENT)
public class TwilightRelight {

    private static final int DONE = 4096;
    /** Minecraft's re-check runs only in active chunks around the player (radius 7) - we take with a margin. */
    private static final int RADIUS = 8;
    /** Per tick: 1 ms (was 2 ms) - a smaller spike each tick, the same checks spread over more ticks. */
    private static final long BUDGET_NS = 1000000L;

    /** Chunk -> re-check position: Minecraft's step (0..4095) * 16 + the block in the step's column (0..15). */
    private static final java.util.Map<Chunk, Integer> pending = new java.util.WeakHashMap<Chunk, Integer>();
    /**
     * The keys of {@link #pending}, nearest to (sortX, sortZ) first, held weakly like the map holds them. A new chunk is put in its place, the
     * whole list is sorted again only when the player enters another chunk, and finished chunks leave from the front - no sort every tick.
     */
    private static final List<Entry> order = new ArrayList<Entry>();
    private static int sortX, sortZ;
    /** The world the pending chunks belong to: another world (respawn, reconnect) starts over. */
    private static WeakReference<World> world = new WeakReference<World>(null);

    /** A pending chunk and its distance to (sortX, sortZ), kept so the order holds even after the chunk is collected. */
    private static final class Entry extends WeakReference<Chunk> {

        int dist;

        Entry(Chunk c) {
            super(c);
            dist = dist(c, sortX, sortZ);
        }
    }

    private static final Comparator<Entry> NEAREST = new Comparator<Entry>() {

        @Override
        public int compare(Entry a, Entry b) {
            return a.dist < b.dist ? -1 : a.dist == b.dist ? 0 : 1;
        }
    };

    private static void forget() {
        pending.clear();
        order.clear();
    }

    /**
     * Tick of the own player: it goes after packet reception (new chunks are already reset by Minecraft) but before the world tick, where
     * Minecraft would check them in a batch - we intercept exactly between them.
     */
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !e.player.worldObj.isRemote) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (e.player != mc.thePlayer || mc.theWorld == null) return;
        int dim = mc.theWorld.provider.dimensionId;
        if (dim != ConfigurationHelper.eden && dim != ConfigurationHelper.wildwood) {
            forget();
            return;
        }
        if (world.get() != mc.theWorld) { // the old world's chunks are never drawn again
            forget();
            world = new WeakReference<World>(mc.theWorld);
        }
        final int px = (int) Math.floor(mc.thePlayer.posX) >> 4, pz = (int) Math.floor(mc.thePlayer.posZ) >> 4;
        boolean moved = px != sortX || pz != sortZ;
        if (moved) {
            sortX = px;
            sortZ = pz;
        }
        // One pass over both squares, each chunk looked up once (the near square was looked up twice): new chunks (reset by Minecraft) are
        // taken for ourselves within RADIUS, and the finishing pass by height differences gets the same re-check across the render distance.
        // Each step touches only its own chunk, and on one chunk the near step still goes first.
        int far = mc.gameSettings.renderDistanceChunks + 1, span = Math.max(RADIUS, far);
        for (int x = px - span; x <= px + span; x++)
            for (int z = pz - span; z <= pz + span; z++) {
                int ax = Math.abs(x - px), az = Math.abs(z - pz);
                Chunk c = mc.theWorld.getChunkFromChunkCoords(x, z);
                if (ax <= RADIUS && az <= RADIUS) {
                    int q = c.queuedLightChecks;
                    if (q < DONE) {
                        Integer had = pending.get(c);
                        pending.put(c, Math.min(had == null ? q * 16 : had, q * 16));
                        c.queuedLightChecks = DONE;
                        if (had == null) add(c, moved);
                    }
                }
                if (ax <= far && az <= far && c.isGapLightingUpdated) {
                    c.isGapLightingUpdated = false;
                    if (pending.put(c, 0) == null) add(c, moved);
                    c.queuedLightChecks = DONE;
                }
            }
        if (pending.isEmpty()) {
            order.clear();
            return;
        }
        if (moved) {
            for (Entry n : order) {
                Chunk c = n.get();
                n.dist = c == null ? Integer.MAX_VALUE : dist(c, sortX, sortZ); // collected ones go last
            }
            Collections.sort(order, NEAREST); // stable: equal distances keep their order
        }
        long deadline = System.nanoTime() + BUDGET_NS;
        int i = 0;
        for (; i < order.size(); i++) {
            Chunk c = order.get(i).get();
            Integer at = c == null ? null : pending.get(c);
            if (at == null) continue; // collected or already gone
            if (!c.isChunkLoaded) {
                pending.remove(c); // unloaded - will come again, we will check then
                continue;
            }
            int pos = relight(mc.theWorld, c, at, deadline);
            if (pos >= DONE * 16) pending.remove(c);
            else {
                pending.put(c, pos);
                break; // tick time is over
            }
        }
        order.subList(0, i).clear(); // everything before the stop is done or gone
    }

    /** A new pending chunk: after the ones at the same distance (the list is sorted again anyway when the player has moved). */
    private static void add(Chunk c, boolean moved) {
        Entry n = new Entry(c);
        if (moved) {
            order.add(n);
            return;
        }
        int lo = 0, hi = order.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (order.get(mid).dist <= n.dist) lo = mid + 1;
            else hi = mid;
        }
        order.add(lo, n);
    }

    /**
     * Re-check the chunk's light from position pos until deadline - like Chunk.enqueueRelightChecks, but per block.
     * Returns the position where we stopped (DONE * 16 - the chunk is checked).
     */
    static int relight(World w, Chunk c, int pos, long deadline) {
        ExtendedBlockStorage[] arr = c.getBlockStorageArray();
        while (pos < DONE * 16) {
            int step = pos >> 4, k1 = pos & 15;
            int j = step % 16, k = step / 16 % 16, l = step / 256;
            int x = (c.xPosition << 4) + k, z = (c.zPosition << 4) + l, y = (j << 4) + k1;
            ExtendedBlockStorage s = arr[j];
            boolean check = s == null ? (k1 == 0 || k1 == 15 || k == 0 || k == 15 || l == 0 || l == 15)
                : s.getBlockByExtId(k, k1, l).getMaterial() == Material.air;
            pos++;
            if (!check) continue;
            if (w.getBlock(x, y - 1, z).getLightValue() > 0) w.func_147451_t(x, y - 1, z);
            if (w.getBlock(x, y + 1, z).getLightValue() > 0) w.func_147451_t(x, y + 1, z);
            if (w.getBlock(x - 1, y, z).getLightValue() > 0) w.func_147451_t(x - 1, y, z);
            if (w.getBlock(x + 1, y, z).getLightValue() > 0) w.func_147451_t(x + 1, y, z);
            if (w.getBlock(x, y, z - 1).getLightValue() > 0) w.func_147451_t(x, y, z - 1);
            if (w.getBlock(x, y, z + 1).getLightValue() > 0) w.func_147451_t(x, y, z + 1);
            w.func_147451_t(x, y, z);
            if (System.nanoTime() > deadline) break;
        }
        return pos;
    }

    private static int dist(Chunk c, int px, int pz) {
        int dx = c.xPosition - px, dz = c.zPosition - pz;
        return dx * dx + dz * dz;
    }
}
