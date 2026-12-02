package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.WorldGenNests.*;

import com.divinerpgextended.world.gen.core.ColumnStructure;
import com.divinerpgextended.world.gen.core.GenMath;

/**
 * The Eden Sun Sanctuary (1.1.3) - the Great Cadillion arena on the grove island: a round open temple of the sun - a floor mosaic of Eden
 * planks with twelve yellow rays and rings, a ring of twelve quartz columns under an open ring architrave with sun discs, four obelisks on
 * the diagonals, a pool in the south; instead of the vault of crowns six slender trees at the island edge: the sky over the center is open.
 */
class GroveSanctum extends GroveNest {

    static final int COL_R = 22, COLS = 12, OBELISK_R = 28;

    GroveSanctum(int cx, int cz) {
        super(TwilightWorld.EDEN, cx, cz);
    }

    @Override
    protected boolean giantTrees() {
        return false;
    }

    private static Voxels deco;

    @Override
    protected Voxels voxels() {
        return sun();
    }

    private static synchronized Voxels sun() {
        if (deco != null) return deco;
        Voxels v = new Voxels(WorldGenNests::extraMeta);
        for (int k = 0; k < COLS; k++) { // sun discs on the architrave over the columns
            double a = k * Math.PI / 6 + Math.PI / 12, cx = Math.cos(a) * COL_R, cz = Math.sin(a) * COL_R;
            for (int dy = -1; dy <= 1; dy++) for (int dd = -1; dd <= 1; dd++) {
                if (Math.abs(dy) + Math.abs(dd) > 1) continue;
                v.put((int) Math.round(cx - Math.sin(a) * dd), TOP + 18 + dy, (int) Math.round(cz + Math.cos(a) * dd), dy != 0 || dd != 0 ? YELLOW : GLOW);
            }
            v.put((int) Math.round(cx), TOP + 17, (int) Math.round(cz), QZ_PILLAR);
        }
        for (int i = 0; i < 6; i++) { // slender trees at the edge between the obelisks
            double a = Math.PI * 2 * i / 6 + 0.5;
            tree(v, (int) Math.round(Math.cos(a) * 30), (int) Math.round(Math.sin(a) * 30), 22 + ColumnStructure.hash(i, 9) % 6, 1.4,
                new double[][] { { 0, 0, 0, 6, 3.5, 6 }, { 0, 4, 0, 3.5, 2.5, 3.5 } }, 0, 0, i + 7, true, 1);
        }
        return deco = v;
    }

    @Override
    protected void glade(int dx, int dz, double r, int[] col) {
        // floor: a mosaic of Eden planks, twelve yellow rays with lamps near the ends, two rings, a quartz rim with a step
        if (r <= 23.5) {
            double a = (Math.toDegrees(Math.atan2(dz, dx)) + 360) % 30;
            boolean ray = (a < 3.5 || a > 26.5) && r > 3 && r < 19;
            int v = PLANKS;
            if (ray) v = YELLOW;
            if (Math.abs(r - 10) < 0.6 || Math.abs(r - 19.5) < 0.6) v = ORANGE;
            if (r > 21.5) v = QZ;
            if (r < 2.5) v = YELLOW;
            if (ray && Math.abs(r - 18.4) < 0.5) v = GLOW;
            setX(col, TOP, v);
            if (r > 22.5) setX(col, TOP + 1, QSLAB);
        }
        if (r < 0.5) put(col, TOP, GLOW, 0); // light in the center: the sky above it stays open
        // twelve columns of pillar quartz with yellow capitals under a ring architrave, open above
        if (GenMath.ringDist(dx, dz, COL_R, COLS, Math.PI / COLS) < 1.6) {
            setX(col, TOP + 1, QZ_CHISEL);
            for (int y = TOP + 2; y <= TOP + 12; y++) setX(col, y, QZ_PILLAR);
            setX(col, TOP + 13, YELLOW);
        }
        if (Math.abs(r - COL_R) < 1.6) {
            setX(col, TOP + 14, QZ);
            setX(col, TOP + 15, hash((int) Math.floor(Math.toDegrees(Math.atan2(dz, dx)) / 6), 1) % 2 == 0 ? QZ : QZ_CHISEL);
        }
        if (Math.abs(r - COL_R) < 2.1) setX(col, TOP + 16, QSLAB);
        // four obelisks on the diagonals, a lamp on top
        for (int k = 0; k < 4; k++) {
            double a = Math.PI / 4 + k * Math.PI / 2;
            int ox = (int) Math.round(Math.cos(a) * OBELISK_R), oz = (int) Math.round(Math.sin(a) * OBELISK_R);
            double d = Math.hypot(dx - ox, dz - oz);
            for (int y = 1; y < 20; y++) if (d <= (y < 3 ? 1.5 : y < 17 ? 1.0 : 0.5) + 0.01) setX(col, TOP + y, y < 17 ? QZ : YELLOW);
            if (dx == ox && dz == oz) put(col, TOP + 20, GLOW, 0);
        }
        // a pool in the south in a quartz rim
        double pd = Math.hypot(dx, dz - 27);
        if (pd < 3.2) {
            put(col, TOP, WATER, 0);
            setX(col, TOP - 1, QZ);
        } else if (pd < 4.2) {
            setX(col, TOP, QZ);
            setX(col, TOP + 1, QSLAB);
        }
        altarPlatform(dx, dz, ALTAR_DZ, YELLOW, QSLAB, col);
        flowers(dx, dz, r, 25, 34, 5, salt, col);
    }
}
