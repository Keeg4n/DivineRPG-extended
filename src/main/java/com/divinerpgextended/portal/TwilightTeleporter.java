package com.divinerpgextended.portal;

import net.divinerpg.dimensions.base.DivineTeleporter;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;

/**
 * The teleporter of DivineRPG's portals (twilight worlds and the way back), used by {@link PortalEntry}. DivineRPG finds the paired portal
 * itself (DivineTeleporter.findPortal); this class decides where a new portal goes: in island worlds onto the nearest flat ground of an
 * island instead of a platform in the sky, never into a region where the player may not build, and its frame is marked so that mining it
 * drops nothing ({@link PortalFrames}).
 */
public class TwilightTeleporter extends DivineTeleporter {

    public TwilightTeleporter(WorldServer world, int dimensionID, Block portal, Block frameBlock) {
        super(world, dimensionID, portal, frameBlock);
    }

    /** How far to look for an island for a new portal in island worlds. */
    static final int ISLAND_SEARCH = 112;
    /**
     * Chunks the island search may generate: the target chunk and its neighbors within this many chunks (the arriving player loads them
     * anyway). Farther it reads only chunks that already exist: over the void of Skythern it used to generate up to 15 x 15 chunks.
     */
    static final int ISLAND_GENERATE = 1;

    /**
     * A new portal on this side: its frame (and platform) is marked - when mined, it drops nothing ({@link PortalFrames}).
     * In island worlds Divine looks for ground only within 16 blocks and over the void builds the portal with a platform in the sky - first
     * we move the point to the nearest flat area of an island.
     */
    @Override
    public boolean makePortal(Entity entity) {
        net.minecraft.entity.player.EntityPlayer pl = entity instanceof net.minecraft.entity.player.EntityPlayer ? (net.minecraft.entity.player.EntityPlayer) entity : null;
        com.divinerpgextended.world.twilight.TwilightWorld tw = com.divinerpgextended.world.twilight.TwilightWorld.of(worldServerInstance.provider.dimensionId);
        if (tw != null && tw != com.divinerpgextended.world.twilight.TwilightWorld.MORTUM) {
            int[] land = island(tw, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posZ), pl);
            if (land != null) entity.setLocationAndAngles(land[0] + 0.5, land[1] + 1, land[2] + 0.5, entity.rotationYaw, entity.rotationPitch);
        }
        // Divine builds the frame, the platform and clears space within 16 blocks of the point without asking anyone: on the other side the
        // point may fall into someone's base (the way back to the Overworld lands by the same coordinates) - we move it to where the player may build
        if (pl != null && !free(pl, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ))) {
            int[] spot = freeSpot(pl, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
            if (spot != null) entity.setLocationAndAngles(spot[0] + 0.5, spot[1], spot[2] + 0.5, entity.rotationYaw, entity.rotationPitch);
        }
        int ex = MathHelper.floor_double(entity.posX), ez = MathHelper.floor_double(entity.posZ), r = 20;
        java.util.Set<Long> before = PortalFrames.snapshot(worldServerInstance, frameBlock, ex, ez, r);
        boolean made = super.makePortal(entity);
        PortalFrames.mark(worldServerInstance, frameBlock, before, ex, ez, r);
        return made;
    }

    /**
     * The nearest flat area of an island (5 x 5, height difference no more than 1, at least 3 blocks of ground under it) within the radius
     * {@link #ISLAND_SEARCH}: {x, ground y, z}; null - none (then as in Divine). Under the entry point itself there is an island - that is it.
     * Only areas in chunks that may be read ({@link #readable}): islands within 12 blocks are always seen, farther ones in the target chunk
     * and its neighbors or in chunks generated before.
     */
    int[] island(com.divinerpgextended.world.twilight.TwilightWorld tw, int x0, int z0) {
        return island(tw, x0, z0, null);
    }

    /** The same, only where the player may build (null - anywhere). */
    int[] island(com.divinerpgextended.world.twilight.TwilightWorld tw, int x0, int z0, net.minecraft.entity.player.EntityPlayer pl) {
        int cx0 = (x0 - ISLAND_SEARCH - 2) >> 4, cz0 = (z0 - ISLAND_SEARCH - 2) >> 4;
        boolean[][] ok = readable(x0, z0, cx0, cz0);
        for (int r = 0; r <= ISLAND_SEARCH; r += 4) {
            java.util.List<int[]> flats = new java.util.ArrayList<int[]>();
            for (int dx = -r; dx <= r; dx += 4) for (int dz = -r; dz <= r; dz += 4) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue; // only the ring of radius r
                int x = x0 + dx, z = z0 + dz;
                if (!ok[((x - 2) >> 4) - cx0][((z - 2) >> 4) - cz0] || !ok[((x + 2) >> 4) - cx0][((z - 2) >> 4) - cz0]
                    || !ok[((x - 2) >> 4) - cx0][((z + 2) >> 4) - cz0] || !ok[((x + 2) >> 4) - cx0][((z + 2) >> 4) - cz0]) continue;
                int y = flat(tw, x, z);
                if (y >= 0) flats.add(new int[] { x, y, z, dx * dx + dz * dz });
            }
            // the nearest first, equal ones in scan order (a stable sort) - as before; the build check reads 16 blocks around a point, so it
            // is made in that order only until the first point that passes
            flats.sort((a, b) -> Integer.compare(a[3], b[3]));
            for (int[] f : flats) if (pl == null || free(pl, f[0], f[1] + 1, f[2])) return new int[] { f[0], f[1], f[2] };
        }
        return null;
    }

    /**
     * Which chunks the island search may read, [cx - cx0][cz - cz0]: those that already exist (loaded or saved - Divine's portal search has
     * just loaded them) and the target chunk with its neighbors within {@link #ISLAND_GENERATE}. Reading any other would generate it.
     */
    private boolean[][] readable(int x0, int z0, int cx0, int cz0) {
        ChunkProviderServer cps = worldServerInstance.theChunkProviderServer;
        IChunkLoader loader = cps.currentChunkLoader;
        int n = ((x0 + ISLAND_SEARCH + 2) >> 4) - cx0 + 1, m = ((z0 + ISLAND_SEARCH + 2) >> 4) - cz0 + 1;
        boolean[][] ok = new boolean[n][m];
        for (int i = 0; i < n; i++) for (int k = 0; k < m; k++) {
            int cx = cx0 + i, cz = cz0 + k;
            ok[i][k] = Math.abs(cx - (x0 >> 4)) <= ISLAND_GENERATE && Math.abs(cz - (z0 >> 4)) <= ISLAND_GENERATE || cps.chunkExists(cx, cz)
                || loader instanceof AnvilChunkLoader && ((AnvilChunkLoader) loader).chunkExists(worldServerInstance, cx, cz);
        }
        return ok;
    }

    /** Divine builds within 16 blocks of the point: the player may build at the point and 16 blocks around it (spawn protection, regions). */
    static boolean free(net.minecraft.entity.player.EntityPlayer p, int x, int y, int z) {
        int yy = Math.max(1, Math.min(250, y));
        for (int dx = -16; dx <= 16; dx += 16) for (int dz = -16; dz <= 16; dz += 16)
            if (!com.divinerpgextended.perk.Protection.canBuild(p, x + dx, yy, z + dz)) return false;
        return true;
    }

    /** The nearest point in rings of 8 blocks up to 96 where {@link #free} holds: {x, y, z} (y - above the top solid block if there is one); null - none. */
    int[] freeSpot(net.minecraft.entity.player.EntityPlayer p, int x0, int y0, int z0) {
        for (int r = 8; r <= 96; r += 8) {
            for (int dx = -r; dx <= r; dx += 8) for (int dz = -r; dz <= r; dz += 8) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                int x = x0 + dx, z = z0 + dz, top = worldServerInstance.getTopSolidOrLiquidBlock(x, z);
                int y = top > 0 ? top : y0;
                if (free(p, x, y, z)) return new int[] { x, y, z };
            }
        }
        return null;
    }

    /** Height of flat 5 x 5 ground around (x, z) or -1. */
    private int flat(com.divinerpgextended.world.twilight.TwilightWorld tw, int x, int z) {
        int lo = 999, hi = -1;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            int y = com.divinerpgextended.world.twilight.WorldGenTwilightFeatures.surface(worldServerInstance, tw, x + dx, z + dz);
            if (y < 0) return -1;
            lo = Math.min(lo, y);
            hi = Math.max(hi, y);
        }
        if (hi - lo > 1) return -1;
        for (int y = hi - 3; y < hi; y++) if (worldServerInstance.isAirBlock(x, y, z)) return -1;
        for (int y = hi + 1; y <= hi + 5; y++) if (!worldServerInstance.isAirBlock(x, y, z) && !worldServerInstance.getBlock(x, y, z).isReplaceable(worldServerInstance, x, y, z)) return -1;
        return hi;
    }

}
