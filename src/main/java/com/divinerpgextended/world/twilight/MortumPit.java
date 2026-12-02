package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.world.World;

import com.divinerpgextended.world.gen.core.GenMath;

/**
 * Bone Pit - an amphitheater: a pit (floor SINK lower) with bone pillars and scattered bones, a sheer pit wall with
 * descents from the north and south, stepped stands around, an outer wall with arches. Above the pit is the giant's ribcage:
 * a spine across and quartz arc ribs.
 */
class MortumPit extends Building {

    static final int R = 28, PIT = 14, SINK = 4, RING = 9, PILLARS = 6, PILLAR_H = 6;

    /** Divine dark stone and dark degraded brick; bones are quartz. */
    @Override
    int skin(int code) {
        switch (code) {
            case BRICK: case MOSSY: case CRACKED: return DARK;
            case CHISEL: return DDBRICK;
            default: return code;
        }
    }

    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, 0, TOP - SINK + 1, 0);
    }
    static final int[] RIBS = { -12, -8, -4, 0, 4, 8, 12 };

    @Override
    boolean footprint(int dx, int dz) {
        return dx * dx + dz * dz <= (R + 1) * (R + 1);
    }

    @Override
    int reach() {
        return R + 1;
    }

    @Override
    int clear(int dx, int dz) {
        return 18;
    }

    static boolean pillar(int dx, int dz) {
        return GenMath.ringDist(dx + 0.5, dz + 0.5, RING, PILLARS, Math.PI / PILLARS) < 1.1;
    }

    @Override
    void build(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz);
        int ax = Math.abs(dx), floor = TOP - SINK;
        boolean ramp = ax <= 1 && r > PIT - 6; // descents from the north and south
        if (r <= PIT) { // pit
            int f = ramp ? Math.min(TOP, floor + (int) Math.max(0, (r - (PIT - 6)) * SINK / 6)) : floor;
            for (int y = f + 1; y <= TOP; y++) put(col, y, AIR, 0);
            set(col, f, hash(dx, dz) % 6 == 0 ? BONE : hash(dx, dz) % 5 == 0 ? SOUL : WorldGenNests.STONE);
            if (pillar(dx, dz)) for (int y = f + 1; y <= f + PILLAR_H; y++) set(col, y, PILLAR);
        } else if (r <= PIT + 1.5) { // pit wall
            if (ramp) set(col, TOP, BRICK);
            else for (int y = floor; y <= TOP + 1; y++) set(col, y, y == TOP + 1 ? CHISEL : BRICK);
        } else if (r <= R - 1.5) { // stands: steps going up
            int tier = (int) ((r - PIT - 1.5) / 2.2);
            for (int y = TOP + 1; y <= TOP + tier; y++) set(col, y, BRICK);
            set(col, TOP + tier, (int) ((r - PIT - 1.5) * 10) % 22 < 11 ? BRICK : SLAB_TOP);
            if (ramp) for (int y = TOP + 1; y <= TOP + tier; y++) put(col, y, AIR, 0); // passage
        } else { // outer wall with arches
            boolean arch = Math.round(Math.atan2(dz, dx) * R) % 5 == 0 || ramp;
            for (int y = TOP + 1; y <= TOP + 9; y++) set(col, y, arch && y <= TOP + 4 ? AIR : worn(dx, y + dz));
            if (Math.round(Math.atan2(dz, dx) * R) % 10 == 0) set(col, TOP + 10, WorldGenNests.GLOW);
        }
        if (r <= PIT && !ramp && hash(dx, dz) % 31 == 0) set(col, floor, WorldGenNests.GLOW);
        // the giant's ribcage above the pit: the spine along X, ribs are arcs in the YZ plane
        int base = floor, spineY = base + 13;
        if (dz == 0 && ax <= 15) set(col, spineY, PILLAR); // spine along X (milk stone has no lying pillar)
        for (int rib : RIBS) {
            if (Math.abs(dx - rib) > 0) continue;
            for (int y = base; y <= spineY; y++) {
                double d = Math.sqrt(dz * dz + (y - base) * (y - base));
                boolean broken = rib == 8 && dz < 0 && y < base + 6; // one rib is broken off
                if (Math.abs(d - 13) < 0.6 && !broken) set(col, y, BONE);
            }
        }
    }
}
