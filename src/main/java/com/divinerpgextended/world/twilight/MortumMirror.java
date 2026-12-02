package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.world.World;

/**
 * Hall of Mirrors: a closed building - outside, brick walls with buttresses and a crenellated roof, inside, walls of black
 * glass mirrors between carved columns, four columns to the ceiling, a mosaic in the center, light from windows in the ceiling.
 */
class MortumMirror extends Building {

    static final int H = 14, WALL = 8;

    /** Mortum palette: walls are dark degraded brick, columns are nether brick, the floor is a checkerboard of dark stone and a Mortum block. */
    @Override
    int skin(int code) {
        switch (code) {
            case BRICK: case MOSSY: case CRACKED: return DDBRICK;
            case CHISEL: return NETHER;
            case BONE_CHISEL: return WorldGenNests.GEM;
            case PILLAR: return DARK;
            case CHECKER: return DARK;
            default: return code;
        }
    }

    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, 0, TOP + 1, 0); // in the center: Karot (3.25 blocks) does not fit at the mirrors
    }

    @Override
    double outside(int dx, int dz) {
        return Math.max(Math.abs(dx), Math.abs(dz)) - reach();
    }

    @Override
    boolean footprint(int dx, int dz) {
        return Math.abs(dx) <= H + 2 && Math.abs(dz) <= H + 2;
    }

    @Override
    int reach() {
        return H + 2;
    }

    @Override
    int clear(int dx, int dz) {
        return WALL + 4;
    }

    private static Voxels deco;

    @Override
    Voxels voxels() {
        return crystal();
    }

    /**
     * Black crystal (1.1.3): the hall is the base of a huge faceted crystal - a pyramid of obsidian with rows of purple glass and glowing
     * edges on the roof, crystal shards grow from the ground around (none in front of the doors).
     */
    private static synchronized Voxels crystal() {
        if (deco != null) return deco;
        Voxels v = new Voxels();
        int y0 = TOP + WALL + 2, hgt = 22;
        double half = H + 1.0;
        for (int x = -H - 1; x <= H + 1; x++) {
            for (int z = -H - 1; z <= H + 1; z++) {
                int m = Math.max(Math.abs(x), Math.abs(z)), top = y0 + (int) Math.round((half - m) * hgt / half);
                boolean edge = Math.abs(x) == Math.abs(z) && m > 0;
                for (int y = Math.max(y0, top - 2); y <= top; y++)
                    v.put(x, y, z, edge ? (hash(x, y) % 2 == 0 ? WorldGenNests.GLOW : NETHERITE) : (Math.abs(x) + Math.abs(z) + y) % 7 == 0 ? PURPLE_GLASS : OBSIDIAN);
            }
        }
        v.put(0, y0 + hgt + 1, 0, OBSIDIAN);
        v.put(0, y0 + hgt + 2, 0, OBSIDIAN);
        v.put(0, y0 + hgt + 3, 0, WorldGenNests.GLOW);
        int[][] spots = { { -17, -17, 16 }, { -17, 17, 16 }, { 17, -17, 16 }, { 17, 17, 16 }, { 6, -18, 10 }, { 18, 4, 9 }, { -18, -5, 11 } };
        for (int[] s : spots) {
            double out = Math.atan2(s[1], s[0]);
            double[] p0 = { s[0], TOP, s[1] }, tip = { s[0] + Math.cos(out) * s[2] * 0.35, TOP + s[2], s[1] + Math.sin(out) * s[2] * 0.35 };
            v.line(p0, tip, t -> 2.2 * (1 - t) + 0.5, OBSIDIAN);
            double[] mid = { p0[0] + (tip[0] - p0[0]) * 0.55, p0[1] + (tip[1] - p0[1]) * 0.55, p0[2] + (tip[2] - p0[2]) * 0.55 };
            v.line(mid, tip, t -> 1.3 * (1 - t) + 0.5, PURPLE_GLASS);
            v.put((int) Math.round(tip[0]), (int) Math.round(tip[1]) + 1, (int) Math.round(tip[2]), WorldGenNests.GLOW);
        }
        return deco = v;
    }

    @Override
    void build(int dx, int dz, int[] col) {
        int ax = Math.abs(dx), az = Math.abs(dz), m = Math.max(ax, az), lo = Math.min(ax, az);
        boolean door = lo <= 1 && m >= H;
        if (m > H + 1) { // buttresses outside
            set(col, TOP, BRICK);
            if (lo % 5 == 2 && lo < H) for (int y = TOP + 1; y <= TOP + WALL - 2; y++) set(col, y, CHISEL);
            return;
        }
        if (m == H + 1) { // outer wall
            set(col, TOP, BRICK);
            for (int y = TOP + 1; y <= TOP + WALL + 1; y++) set(col, y, door && y <= TOP + 4 ? AIR : worn(dx, y * 7 + dz));
            if (door) set(col, TOP + 5, CHISEL);
            if ((ax + az) % 2 == 0) set(col, TOP + WALL + 2, BRICK); // crenellations
            return;
        }
        if (m == H) { // mirrors between columns
            set(col, TOP, BRICK);
            boolean pillar = lo % 4 == 0;
            for (int y = TOP + 1; y <= TOP + WALL; y++) set(col, y, door && y <= TOP + 4 ? AIR : pillar ? CHISEL : MIRROR);
            if (pillar && !door) set(col, TOP + WALL - 1, WorldGenNests.GLOW);
            set(col, TOP + WALL + 1, BRICK);
            return;
        }
        // checkerboard floor, mosaic in the center
        double r = Math.sqrt(dx * dx + dz * dz);
        set(col, TOP, r < 4 ? (r < 1.5 ? WorldGenNests.GEM : BONE_CHISEL) : ((dx + dz) & 1) == 0 ? WorldGenNests.GEM : CHECKER);
        if (ax == 7 && az == 7) for (int y = TOP + 1; y <= TOP + WALL; y++) set(col, y, PILLAR);
        if (ax == 7 && az == 7) set(col, TOP + 1, BONE_CHISEL);
        // ceiling with window lamps
        set(col, TOP + WALL + 1, ax % 5 == 0 && az % 5 == 0 ? WorldGenNests.GLOW : BRICK);
        if ((ax + az) % 2 == 1 && m == H - 1) set(col, TOP + WALL + 2, BRICK);
    }
}
