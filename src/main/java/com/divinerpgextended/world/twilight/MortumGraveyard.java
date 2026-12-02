package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.world.World;

/**
 * Graveyard: a cemetery behind a nether brick fence on a brick plinth (lanterns on the posts), a gate from the south, paths of
 * gravel in a cross and in a circle, graves in rows (a mound + a carved stone headstone with a slab), dry trees with branches,
 * patches of soul sand, in the center a mausoleum with a pyramidal roof.
 */
class MortumGraveyard extends Building {

    static final int R = 24, MAUS = 4;

    /** Fence and mausoleum are dark degraded brick, the roof is dark stone; headstones are carved stone (mechanics). */
    @Override
    int skin(int code) {
        switch (code) {
            case BRICK: case MOSSY: case CRACKED: return DDBRICK;
            case SLAB_TOP: return DARK;
            default: return code;
        }
    }

    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, 0, TOP + 1, -1);
    }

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
        return 10;
    }

    static boolean path(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        return Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || Math.abs(r - 13) < 0.8;
    }

    /** Grave mound (the raised soul stands here); the headstone is one block south. */
    static boolean grave(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        return r > 6.5 && r < 20 && Math.floorMod(dx, 4) == 2 && Math.floorMod(dz, 4) == 0 && !path(dx, dz) && !path(dx, dz + 1);
    }

    @Override
    void build(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz);
        int ax = Math.abs(dx), az = Math.abs(dz);
        if (r > R - 0.5) { // fence
            set(col, TOP, BRICK);
            boolean gate = dz > 0 && ax <= 1;
            set(col, TOP + 1, gate ? AIR : BRICK);
            boolean post = Math.round(Math.atan2(dz, dx) * R) % 6 == 0;
            if (!gate) {
                set(col, TOP + 2, post ? BRICK : FENCE);
                set(col, TOP + 3, post ? WorldGenNests.GLOW : FENCE);
            }
            if (gate) set(col, TOP + 5, CHISEL);
            if (dz > 0 && ax == 2 && r > R - 0.5) for (int y = TOP + 1; y <= TOP + 5; y++) set(col, y, CHISEL); // gate posts
            return;
        }
        // the tree of souls stands here (1.1.3, instead of the mausoleum): ground over its roots, soul sand in the hollow
        if (ax <= MAUS && az <= MAUS) {
            set(col, TOP - 1, WorldGenNests.DIRT);
            set(col, TOP, r < 2.5 ? SOUL : WorldGenNests.GRASS);
            return;
        }
        // ground, paths, patches of soul sand
        set(col, TOP - 1, WorldGenNests.DIRT);
        if (path(dx, dz)) set(col, TOP, GRAVEL);
        else set(col, TOP, hash(dx, dz) % 23 == 0 ? SOUL : WorldGenNests.GRASS);
        if (grave(dx, dz)) set(col, TOP, WorldGenNests.DIRT);
        else if (!path(dx, dz) && !grave(dx, dz - 1) && hash(dz, dx) % 13 == 0) set(col, TOP + 1, hash(dx, dz) % 3 == 0 ? EYEPLANT : BRAMBLE); // thickets
        if (grave(dx, dz - 1)) { // headstone
            set(col, TOP + 1, CHISEL);
            set(col, TOP + 2, SLAB);
        }
        // glowing bone sprouts between the graves (the dry trees around are gone: the tree of souls is in the center)
        if (col[TOP * 2] == WorldGenNests.GRASS && col[(TOP + 1) * 2] == AIR && !path(dx, dz) && hash(dx * 5, dz) % 19 == 0) set(col, TOP + 1, GLOWBONE);
    }

    private static Voxels deco;

    @Override
    Voxels voxels() {
        return tree();
    }

    /**
     * The tree of souls (1.1.3): a huge dead tree in the center, hollow at the bottom with the altar inside (the opening to the south),
     * roots between the graves (not on paths and graves), seven branches with souls - lamps on chains.
     */
    private static synchronized Voxels tree() {
        if (deco != null) return deco;
        Voxels v = new Voxels();
        for (int y = TOP + 1; y <= TOP + 21; y++) { // trunk: a ring narrowing up, hollow at the bottom (the Fiend appears on the altar inside)
            double t = (y - TOP) / 21.0, ro = 4.2 - t * 2.4, ri = y < TOP + 7 ? 3.0 - t * 3.0 : -1;
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    double d = Math.hypot(x, z);
                    boolean door = z > 0 && Math.abs(x) <= 1 && y <= TOP + 4;
                    if (d > ri && d <= ro && !door) v.put(x, y, z, WorldGenNests.LOG);
                    else if (d <= ri) v.put(x, y, z, AIR);
                }
            }
        }
        v.put(0, TOP + 5, 0, WorldGenNests.GLOW);
        Voxels roots = new Voxels();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            roots.line(new double[] { Math.cos(a) * 4, TOP + 2, Math.sin(a) * 4 }, new double[] { Math.cos(a) * 7.5, TOP + 1, Math.sin(a) * 7.5 }, t -> 1.0 - t * 0.6,
                WorldGenNests.LOG);
        }
        v.addAll(roots, (x, y, z, code) -> y > TOP && (Math.hypot(x, z) <= 4.2 && !(z > 0 && Math.abs(x) <= 1)
            || !path(x, z) && !grave(x, z) && !grave(x, z - 1) && !grave(x, z + 1)));
        for (int i = 0; i < 7; i++) { // branches with souls on chains
            double a = i * 2 * Math.PI / 7 + 0.3;
            int y0 = TOP + 13 + i % 3 * 3;
            double ln = 9 + i % 3 * 2;
            double[] p1 = { Math.cos(a) * ln, y0 + 5 + i % 2 * 3, Math.sin(a) * ln };
            v.line(new double[] { 0, y0, 0 }, p1, t -> 1.1 - t * 0.7, WorldGenNests.LOG);
            v.line(p1, new double[] { p1[0] + Math.cos(a + 1) * 3, p1[1] + 3, p1[2] + Math.sin(a + 1) * 3 }, t -> 0.35, WorldGenNests.LOG);
            for (int k = 0; k < 2; k++) {
                double f = k == 0 ? 0.55 : 0.85, hy = y0 + 5 * f + i % 2 * 3 * f;
                int hx = (int) Math.round(Math.cos(a) * ln * f), hz = (int) Math.round(Math.sin(a) * ln * f), drop = 3 + (i + k) % 3;
                for (int y = (int) hy - drop; y < (int) hy; y++) v.put(hx, y, hz, BARS);
                v.put(hx, (int) hy - drop - 1, hz, WorldGenNests.GLOW);
            }
        }
        return deco = v;
    }
}
