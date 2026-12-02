package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.world.World;

import com.divinerpgextended.world.gen.core.GenMath;

/**
 * Hall of Twins: a round fortress platform with a crenellated wall. The west is light (quartz, lamps, quartz pillars),
 * the east is dark (obsidian, Mortum stone, obsidian spires). Between the halves is a rift with soul sand at the bottom and
 * three bridges. In each half there is a dais with a spire - the brother's place.
 */
class MortumTwins extends Building {

    static final int R = 24, DAIS_X = 12;

    /** Mortum palette: the light half is stone brick (carved pattern, slabs), the dark one is obsidian and black brick. */
    @Override
    int skin(int code) {
        switch (code) {
            case BONE: case PILLAR: return BRICK;
            case QSLAB: return SLAB;
            case BONE_CHISEL: return CHISEL;
            case OBSIDIAN: return DARK;
            case WorldGenNests.STONE: return DDBRICK;
            case CHISEL: return NETHER;
            default: return code;
        }
    }

    /** Statues of the brothers at the spires: Densos on the light dais, Reyvor on the dark one. */
    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, -DAIS_X, TOP + 2, -2);
        altar(w, cx, cz, x0, z0, DAIS_X, TOP + 2, -2);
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
        return 14;
    }

    private static Voxels deco;

    /**
     * Sun and moon (1.1.3): behind Densos the west wall rises into the ring of the sun - quartz with lamps, rays of carved quartz with lamps
     * at the ends, a stone backing; behind Reyvor - a crescent moon of obsidian with a rim of netherite brick and lamps, stars around.
     */
    @Override
    Voxels voxels() {
        return sunMoon();
    }

    private static synchronized Voxels sunMoon() {
        if (deco != null) return deco;
        Voxels v = new Voxels();
        int xs = -R + 1, cy = TOP + 16;
        for (int y = TOP + 1; y <= cy + 16; y++) {
            for (int z = -16; z <= 16; z++) {
                double d = Math.hypot(z, y - cy), ang = Math.atan2(y - cy, z);
                boolean ray = d > 10.5 && d < 15.5 && Math.abs(Math.IEEEremainder(ang * 8, Math.PI * 2)) < 0.9 * (16 - d) / 5;
                if (d >= 7.0 && d <= 10.5) {
                    v.put(xs, y, z, Math.abs(d - 8.7) < 0.5 && hash(y, z) % 3 == 0 ? WorldGenNests.GLOW : QUARTZ);
                    v.put(xs - 1, y, z, QUARTZ_CHISEL);
                    v.put(xs - 2, y, z, BRICK);
                } else if (ray) {
                    v.put(xs, y, z, d < 14 ? QUARTZ_CHISEL : WorldGenNests.GLOW);
                    v.put(xs - 1, y, z, QUARTZ);
                }
            }
        }
        for (int z = -3; z <= 3; z++) for (int y = TOP + 1; y <= cy - 9; y++) v.put(xs, y, z, BRICK); // the stand of the sun
        int xm = R - 1, my = TOP + 14;
        for (int y = TOP + 1; y <= my + 13; y++) {
            for (int z = -14; z <= 14; z++) {
                double d1 = Math.hypot(z, y - my), d2 = Math.hypot(z + 5, y - my - 2);
                if (d1 > 11 || d2 <= 9.5) continue;
                boolean rim = d1 > 10 || d2 < 10.5;
                v.put(xm, y, z, rim ? NETHERITE : OBSIDIAN);
                v.put(xm + 1, y, z, rim && hash(y, z) % 3 == 0 ? WorldGenNests.GLOW : rim ? NETHERITE : DDBRICK);
                v.put(xm + 2, y, z, rim ? NETHERITE : OBSIDIAN);
                if (d2 > 9.5 && d2 < 10.5 && hash(y, z) % 4 == 0) v.put(xm - 1, y, z, WorldGenNests.GLOW);
            }
        }
        for (int k = 0; k < 14; k++) { // stars around the moon
            double a = k * 2.399, rr = 13 + k % 3 * 2;
            int z = (int) Math.round(Math.cos(a) * rr), y = my + (int) Math.round(Math.sin(a) * rr * 0.8);
            if (y > TOP + 8) v.put(xm, y, z, WorldGenNests.GLOW);
        }
        return deco = v;
    }

    @Override
    void build(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz);
        boolean light = dx < 0;
        int wall = light ? BONE : OBSIDIAN;
        if (r > R - 1.5) { // wall with crenellations; gates from the north and south
            set(col, TOP, light ? BONE : OBSIDIAN);
            boolean gate = Math.abs(dx) <= 1;
            if (!gate) {
                for (int y = TOP + 1; y <= TOP + 4; y++) set(col, y, wall);
                if ((int) Math.round(Math.atan2(dz, dx) * R) % 2 == 0) set(col, TOP + 5, wall);
            } else set(col, TOP + 5, CHISEL); // gate lintel
            return;
        }
        // rift between the halves
        if (Math.abs(dx) <= 1) {
            boolean bridge = Math.abs(dz) <= 1 || Math.abs(Math.abs(dz) - 12) <= 1;
            if (bridge) {
                set(col, TOP, SLAB_TOP);
                if (Math.abs(dz) % 12 == 2 || Math.abs(dz) % 12 == 10) set(col, TOP + 1, FENCE);
            } else {
                put(col, TOP, AIR, 0);
                put(col, TOP - 1, AIR, 0);
                put(col, TOP - 2, AIR, 0);
                set(col, TOP - 3, Math.floorMod(dz, 3) == 0 ? WorldGenNests.GLOW : SOUL); // the rift glows from the bottom
            }
            return;
        }
        // floor: the light half is patterned quartz, the dark one is obsidian and world stone
        int ring = (int) r % 6;
        if (light) set(col, TOP, ring == 0 ? BONE_CHISEL : hash(dx, dz) % 9 == 0 ? CRACKED : BONE); // light - only on the columns
        else set(col, TOP, ring == 0 ? WorldGenNests.GEM : hash(dx, dz) % 3 == 0 ? OBSIDIAN : WorldGenNests.STONE);
        // ring of columns
        double cd = GenMath.ringDist(dx, dz, 18, 10, Math.PI / 10);
        if (cd < 0.8) {
            for (int y = TOP + 1; y <= TOP + 7; y++) set(col, y, light ? PILLAR : OBSIDIAN);
            set(col, TOP + 8, light ? WorldGenNests.GLOW : WorldGenNests.GEM);
        }
        // the brother's dais with a spire
        double d = Math.sqrt((Math.abs(dx) - DAIS_X) * (Math.abs(dx) - DAIS_X) + dz * dz);
        if (d < 4.5) set(col, TOP + 1, light ? QSLAB : SLAB);
        if (d < 3.5) set(col, TOP + 1, light ? BONE : OBSIDIAN);
        if (d < 0.8) for (int y = TOP + 2; y <= TOP + (light ? 5 : 10); y++) set(col, y, light ? PILLAR : OBSIDIAN);
        if (d < 0.8) set(col, TOP + (light ? 6 : 11), light ? WorldGenNests.GLOW : WorldGenNests.GEM);
    }
}
