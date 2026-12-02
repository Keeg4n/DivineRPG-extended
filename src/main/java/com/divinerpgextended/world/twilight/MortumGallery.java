package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.world.World;

/**
 * Gallery: a long arcade along Z with a gabled roof - pillars and arches on the sides (the cave is visible), hanging
 * lamps under the roof, a nether brick carpet path to the archer's throne on a dais at the north end; rows of cover columns
 * of carved brick (volleys destroy them).
 */
class MortumGallery extends Building {

    static final int HX = 11, HZ = 27, DAIS_H = 3, COL_H = 4, EAVE = 8;

    /** Mortum palette: walls are black brick, the roof is nether brick stairs with an obsidian ridge; cover columns are carved stone (volleys destroy them). */
    @Override
    int skin(int code) {
        switch (code) {
            case BRICK: case MOSSY: case CRACKED: return DDBRICK;
            case SLAB_TOP: return MPLANK;
            default: return code;
        }
    }

    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, -3, TOP + DAIS_H + 1, -HZ + 4); // from the throne and the end: the archer (3 blocks) needs space
        altar(w, cx, cz, x0, z0, 3, TOP + DAIS_H + 1, -HZ + 4);
    }

    @Override
    double outside(int dx, int dz) {
        return Math.max(Math.abs(dx) - (HX + 1), Math.abs(dz) - (HZ + 1));
    }

    @Override
    boolean footprint(int dx, int dz) {
        return Math.abs(dx) <= HX + 1 && Math.abs(dz) <= HZ + 1;
    }

    @Override
    int reach() {
        return HZ + 1;
    }

    @Override
    int clear(int dx, int dz) {
        return EAVE + HX + 6;
    }

    /** Roof height above the floor: a steep slope (block per block) from the eave to the ridge. */
    static int roof(int ax) {
        return EAVE + (HX + 1 - ax);
    }

    private static Voxels deco;

    @Override
    Voxels voxels() {
        return basilica();
    }

    /**
     * Basilica (1.1.3): stepped buttresses with pinnacles at every pier outside the arcade, two towers with cones at the south facade and two
     * lower ones at the north, a bell tower behind the throne with a pyramid roof.
     */
    private static synchronized Voxels basilica() {
        if (deco != null) return deco;
        Voxels v = new Voxels();
        for (int dz = -(HZ - 1); dz <= HZ - 1; dz++) {
            if (Math.floorMod(dz, 4) != 0) continue;
            for (int k = 1; k <= 3; k++) {
                int h = k == 1 ? EAVE + 1 : k == 2 ? EAVE - 2 : 4;
                for (int s = -1; s <= 1; s += 2) {
                    int x = s * (HX + 1 + k);
                    for (int y = TOP; y <= TOP + h; y++) v.put(x, y, dz, y == TOP + h ? NETHER : DDBRICK);
                    if (k == 1) {
                        v.put(x, TOP + h + 1, dz, FENCE);
                        v.put(x, TOP + h + 2, dz, WorldGenNests.GLOW);
                    }
                    if (k == 3) v.put(x, TOP + h + 1, dz, NSLAB);
                }
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                double cx = sx * (HX + 2.5), cz = sz * (HZ + 2.5);
                int hgt = sz > 0 ? 20 : 15;
                v.cyl(cx, cz, 2.6, TOP + 1, TOP + hgt, Voxels.mix(DDBRICK, NETHER, 7, 0), 1.1);
                for (int y = TOP + 4; y < TOP + hgt; y += 5) v.put((int) Math.round(cx + sx * 2.3), y, (int) Math.round(cz + sz * 1.0), WorldGenNests.GLOW);
                v.cone(cx, cz, 3.0, TOP + hgt + 1, sz > 0 ? 9 : 6, NETHERITE, OBSIDIAN, 3, OBSIDIAN, FENCE);
            }
        }
        int z0 = -HZ - 8, z1 = -HZ - 2; // the bell tower
        for (int x = -4; x <= 4; x++) {
            for (int z = z0; z <= z1; z++) {
                if (Math.abs(x) != 4 && z != z0 && z != z1) continue;
                boolean corner = Math.abs(x) == 4 && (z == z0 || z == z1);
                for (int y = TOP + 1; y <= TOP + 30; y++) {
                    int b = corner || y % 8 == 0 ? NETHER : DDBRICK;
                    boolean belfry = y >= TOP + 24 && y <= TOP + 28 && !corner;
                    if (belfry && (Math.abs(x) == 4 && z > z1 - 5 && z < z1 - 1 || (z == z0 || z == z1) && Math.abs(x) <= 2)) b = AIR;
                    v.put(x, y, z, b);
                }
            }
        }
        for (int x = -3; x <= 3; x++) for (int z = z0 + 1; z < z1; z++) v.put(x, TOP + 23, z, NETHER);
        v.put(0, TOP + 26, (z0 + z1) / 2, WorldGenNests.GLOW);
        v.pyramid(0, (z0 + z1) / 2, 5, TOP + 31, NETHERITE, 2, OBSIDIAN, 4, OBSIDIAN, FENCE, WorldGenNests.GLOW);
        return deco = v;
    }

    static boolean cover(int dx, int dz) {
        int[] rows = { -14, -7, 0, 7, 14 };
        for (int i = 0; i < rows.length; i++) {
            int sh = i % 2 == 0 ? 0 : 4; // rows staggered
            for (int cx = -8 + sh; cx <= 8; cx += 8) if (dx >= cx && dx <= cx + 1 && dz >= rows[i] && dz <= rows[i] + 1) return true;
        }
        return false;
    }

    @Override
    void build(int dx, int dz, int[] col) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        int roofY = TOP + roof(ax);
        // roof (basilica, 1.1.3): dark red netherite brick with rows of nether brick, a second layer under it; ridge - obsidian with spikes
        // and lamps
        if (ax == 0) {
            set(col, roofY, OBSIDIAN);
            boolean third = Math.floorMod(dz, 3) == 0;
            set(col, roofY + 1, third ? WorldGenNests.GLOW : FENCE);
            if (third) set(col, roofY + 2, FENCE);
        } else {
            set(col, roofY, Math.floorMod(roofY + dz, 4) != 0 ? NETHERITE : NETHER);
            set(col, roofY - 1, NETHER);
        }
        if (ax == HX + 1) { // eave with crenellations
            put(col, roofY - 1, NSTAIR, (dx < 0 ? 0 : 1) | 4);
            if (Math.floorMod(dz, 2) == 0) set(col, roofY + 1, NETHER);
        }
        if (ax <= HX + 1 && az == HZ + 1) { // ends: blank up to the roof, in the south - the entrance
            set(col, TOP, BRICK);
            boolean door = dz > 0 && ax <= 1;
            for (int y = TOP + 1; y < roofY; y++) set(col, y, door && y <= TOP + 4 ? AIR : worn(dx, y * 3 + dz));
            if (door) set(col, TOP + 5, CHISEL);
            if (ax <= 1) for (int y = TOP + 12; y <= TOP + 14; y++) set(col, y, WorldGenNests.GLOW); // lantern window in the gable
            if (ax == 0 && dz < 0) set(col, roofY + 1, OBSIDIAN); // spire above the throne
            if (ax == 0 && dz < 0) set(col, roofY + 2, FENCE);
            if (dz > 0 && ax <= 3) { // rose window over the south door: nether brick tracery, lamps behind
                for (int y = TOP + 9; y <= TOP + 16; y++) {
                    double d = Math.hypot(dx, y - (TOP + 13));
                    if (d > 3.6) continue;
                    double a = Math.atan2(y - (TOP + 13), dx);
                    boolean tracery = d < 1.0 || Math.abs(Math.IEEEremainder(a * 4, Math.PI * 2)) * d < 0.6 || d > 3.0;
                    set(col, y, tracery ? NETHER : WorldGenNests.GLOW);
                }
            }
            return;
        }
        set(col, TOP, ax <= 1 ? NETHER : worn(dx, dz));
        if (ax == HX + 1 || ax == HX) { // arcade: pillars every 4, arches between them
            boolean pier = Math.floorMod(dz, 4) == 0;
            if (ax == HX + 1) {
                for (int y = TOP + 1; y < roofY; y++) {
                    boolean arch = !pier && y <= TOP + 5 - (Math.floorMod(dz, 4) == 2 ? 0 : 1) + 1;
                    set(col, y, pier ? CHISEL : arch ? AIR : BRICK);
                }
                if (pier) set(col, TOP + EAVE - 2, WorldGenNests.GLOW);
            }
            return;
        }
        // hanging lamps along the axis
        if (ax == 0 && Math.floorMod(dz, 6) == 3) {
            for (int y = TOP + EAVE + 3; y < roofY; y++) set(col, y, FENCE);
            set(col, TOP + EAVE + 2, WorldGenNests.GLOW);
        }
        // dais and throne at the north end
        if (dz <= -(HZ - 5)) {
            boolean step = dz == -(HZ - 5);
            for (int y = TOP + 1; y <= TOP + DAIS_H; y++) set(col, y, step && y == TOP + DAIS_H ? SLAB : BRICK);
            if (dz == -HZ && ax <= 2) for (int y = TOP + DAIS_H + 1; y <= TOP + DAIS_H + (ax == 0 ? 5 : 3); y++) set(col, y, ax == 0 ? CHISEL : BRICK);
            if (dz == -HZ + 1 && ax <= 1) set(col, TOP + DAIS_H + 1, ax == 0 ? SLAB : AIR);
        }
        if (cover(dx, dz)) for (int y = TOP + 1; y <= TOP + COL_H; y++) set(col, y, CHISEL);
    }
}
