package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.WorldGenNests.*;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.ColumnStructure;
import com.divinerpgextended.world.gen.core.GenMath;

/**
 * Sacred Grove of the Great Cadillion: an island with six giant world trees in a circle (visible from afar), and under
 * the vault of their crowns a clearing with fragments of the ancient sanctum colonnade, entwined with roots, a spring and a platform with
 * the altar. From below the island is wrapped in tree roots ({@link #underRoots}).
 */
class GroveNest extends ColumnStructure {

    protected final TwilightWorld w;
    protected final int salt;
    /** The side from which the piece is torn away from the land (a sheer cliff). */
    protected final double torn;
    private static final int TREES = 6, TRUNK_RING = 24, CANOPY_R = 13, CANOPY_H = 6;
    private final double[] tx = new double[TREES], tz = new double[TREES];
    private final int[] th = new int[TREES];

    GroveNest(TwilightWorld w, int cx, int cz) {
        this.w = w;
        salt = hash(cx, cz) % 1000;
        torn = salt / 1000.0 * Math.PI * 2;
        for (int i = 0; i < TREES; i++) {
            double a = Math.PI * 2 * i / TREES + (hash(i, salt) % 100) / 100.0 * 0.5;
            double rr = TRUNK_RING + hash(salt, i) % 4 - 1;
            tx[i] = Math.cos(a) * rr;
            tz[i] = Math.sin(a) * rr;
            th[i] = 36 + hash(i * 7, salt) % 15;
        }
    }

    @Override
    protected int metaOf(int code, int meta) {
        return code == GLOW ? w.lampMeta() : meta;
    }

    @Override
    protected Block block(int code, int meta) {
        if (code == WATER) return Blocks.water;
        return palette(w, code);
    }

    @Override
    protected boolean lit(Block b) {
        return isLamp(b) || b == ModBlocks.nestAltar || b.getLightValue() > 0;
    }

    /** The six giant trees with a vault of crowns over the clearing (the arenas redesigned in 1.1.3 have their own trees in {@link #voxels}). */
    protected boolean giantTrees() {
        return true;
    }

    /** Volume decoration of the arena (trees, trilithons, sun discs) or null. */
    protected Voxels voxels() {
        return null;
    }

    /** Smooth noise 0..1 over cells cell (bilinear over the corner hashes). */
    static double noise(int x, int z, int cell, int salt) {
        int gx = Math.floorDiv(x, cell), gz = Math.floorDiv(z, cell);
        double fx = (x - gx * cell) / (double) cell, fz = (z - gz * cell) / (double) cell;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        double a = hash(gx + salt, gz) % 1000 / 1000.0, b = hash(gx + 1 + salt, gz) % 1000 / 1000.0;
        double c = hash(gx + salt, gz + 1) % 1000 / 1000.0, d = hash(gx + 1 + salt, gz + 1) % 1000 / 1000.0;
        return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
    }

    static final int ROOTS = 5;

    /**
     * Tree roots under the island: from the base of each tree five roots creep along the underside of the island toward the center, winding and
     * tapering, - they wrap the island from below; at the ends there are short hanging tips.
     */
    boolean underRoots(int dx, int dz, int bottom, int[] col) {
        boolean any = false;
        for (int i = 0; i < TREES; i++) for (int k = 0; k < ROOTS; k++) {
            double base = Math.atan2(-tz[i], -tx[i]); // toward the center of the island
            double a = base + (k - (ROOTS - 1) / 2.0) * 0.55 + (hash(i * 11 + k, salt) % 100 / 100.0 - 0.5) * 0.3;
            double len = 10 + hash(i * 5 + k, salt + 3) % 9, wig = (hash(k * 3 + i, salt) % 100 / 100.0 - 0.5) * 3;
            double best = 99, bt = 0;
            for (int n = 0; n <= 24; n++) {
                double t = n / 24.0, along = t * len, side = Math.sin(t * Math.PI * 1.5) * wig;
                double px = tx[i] + Math.cos(a) * along - Math.sin(a) * side, pz = tz[i] + Math.sin(a) * along + Math.cos(a) * side;
                double dd = Math.hypot(dx + 0.5 - px, dz + 0.5 - pz);
                if (dd < best) {
                    best = dd;
                    bt = t;
                }
            }
            double thick = 1.4 * (1 - bt) + 0.5;
            if (best > thick) continue;
            put(col, bottom - 1, LOG, 0);
            if (bt < 0.35 && best < thick * 0.6) put(col, bottom - 2, LOG, 0); // the root is thicker near the trunk
            if (bt > 0.92 && best < 0.7) for (int y = bottom - 4 - hash(i, k) % 3; y < bottom - 1; y++) put(col, y, LOG, 0); // tip
            any = true;
        }
        return any;
    }

    /** The clearing under the crowns: a stone ring path, a colonnade, a spring, a platform with the altar, light. */
    protected void glade(int dx, int dz, double r, int[] col) {
        // clearing: a stone ring path, a colonnade, a spring, a platform with the altar
        if (r > 11.5 && r < 13.5 && hash(dz, dx) % 4 != 0) put(col, TOP, STONE, 0);
        double colDist = GenMath.ringDist(dx, dz, 15, 8, Math.PI / 8 + salt % 7 * 0.1);
        if (colDist < 1.0) {
            int k = (int) Math.round((Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2 / 8)) % 8;
            int ch = 3 + hash(k, salt) % 8; // broken off differently
            for (int y = TOP + 1; y <= TOP + ch; y++) put(col, y, STONE, 0);
            if (ch >= 8) put(col, TOP + ch + 1, GEM, 0);
        } else if (colDist < 1.9) {
            int k = (int) Math.round((Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2 / 8)) % 8;
            // roots wrap the column on one side
            if (hash(dx, dz + salt) % 3 == 0) for (int y = TOP + 1; y <= TOP + 2 + hash(k, 3) % 4; y++) put(col, y, LOG, 0);
            else if (hash(dz, dx + salt) % 5 == 0) put(col, TOP + 1, STONE, 0); // fragment
        }
        double sp = Math.sqrt(dx * dx + (dz - 7) * (dz - 7));
        if (sp < 2.3) put(col, TOP, WATER, 0);
        else if (sp < 3.3) put(col, TOP, STONE, 0);
        if (sp < 3.3) put(col, TOP - 1, STONE, 0);
        double ad = Math.sqrt(dx * dx + (dz + ALTAR_DZ) * (dz + ALTAR_DZ));
        if (ad <= 2.5) put(col, TOP + 1, GEM, 0);
        if (dx == 0 && dz == -ALTAR_DZ) put(col, TOP + 2, ALTAR, 0);
        if (r < 1.2) put(col, TOP, GLOW, 0);
        if (r > 6 && r < 30 && hash(dx * 3, dz * 5 + salt) % 97 == 0) put(col, TOP, GLOW, 0);
    }

    @Override
    protected boolean column(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz);
        double rOut = NEST_R - 1 + noise(dx, dz, 7, 11 + salt) * 3;
        boolean any = false;
        int bottom = TOP; // the underside of the island in this column
        if (r <= rOut) {
            any = true;
            tornBase(dx, dz, r, rOut, torn, salt, col, 1.0);
            for (int y = Math.max(1, TOP - 80); y < TOP; y++) if (col[y * 2] != KEEP && col[y * 2] != AIR) {
                bottom = y;
                break;
            }
            put(col, TOP, GRASS, 0);
            for (int y = TOP + 1; y <= TOP + 60; y++) put(col, y, AIR, 0);
            glade(dx, dz, r, col);
            any |= underRoots(dx, dz, bottom, col);
        }
        Voxels vx = voxels();
        if (vx != null && vx.has(dx, dz)) {
            vx.apply(dx, dz, col);
            any = true;
        }
        if (!giantTrees()) return any;
        // trees: trunks lean toward the clearing, buttress roots at the base, roots going down under the island;
        // crowns are wide and flat, shifted toward the center - they join into a ragged vault over the clearing
        for (int i = 0; i < TREES; i++) {
            int top = TOP + th[i];
            double len = Math.sqrt(tx[i] * tx[i] + tz[i] * tz[i]), ix = -tx[i] / len, iz = -tz[i] / len;
            double baseD = Math.sqrt((dx - tx[i]) * (dx - tx[i]) + (dz - tz[i]) * (dz - tz[i]));
            if (baseD > CANOPY_R + 10) continue;
            for (int y = TOP - 30 - 18; y <= top + CANOPY_H + 4; y++) {
                double lean = Math.max(0, y - TOP) / (double) th[i] * 5; // toward the top the trunk shifts 5 blocks toward the center
                double cx = tx[i] + ix * lean, cz = tz[i] + iz * lean;
                double ddx = dx - cx, ddz = dz - cz, d = Math.sqrt(ddx * ddx + ddz * ddz);
                if (y <= top + 2) {
                    double rad = 2.8;
                    if (y > TOP && y <= TOP + 5) {
                        // buttress roots along the diagonals, wider lower down
                        double ang = Math.atan2(ddz, ddx);
                        double ridge = Math.abs(Math.cos(2 * (ang - salt % 10 * 0.1)));
                        rad += (TOP + 6 - y) * 0.9 * ridge * ridge;
                    }
                    // the trunk goes into the island, but not below its underside (it used to stick out from below like a column, like a stalactite)
                    if (y <= TOP && d <= 2.8) {
                        if (y >= bottom) { put(col, y, LOG, 0); any = true; }
                        continue;
                    }
                    if (y > TOP && d <= rad) { put(col, y, LOG, 0); any = true; continue; }
                }
                // branches on two levels, tilted upward, on all four sides
                for (int lvl = 0; lvl < 2; lvl++) {
                    int by = top - 6 + lvl * 4;
                    for (int k = 0; k < 4; k++) {
                        double ba = Math.PI / 2 * k + lvl * Math.PI / 4 + salt % 10 * 0.2;
                        double bx = Math.cos(ba), bz = Math.sin(ba);
                        double along = ddx * bx + ddz * bz, across = Math.abs(-ddx * bz + ddz * bx);
                        if (along >= 2 && along <= 8 && across < 0.7 && y == by + (int) (along * 0.4)) {
                            put(col, y, LOG, Math.abs(bx) > Math.abs(bz) ? 4 : 8);
                            any = true;
                        }
                    }
                }
                if (y < top - CANOPY_H + 2 || col[y * 2] == LOG) continue;
                // crown: a main flat tier shifted toward the center of the grove, and a small upper one
                double mx = dx - (cx + ix * 4), mz = dz - (cz + iz * 4);
                double e1 = (mx * mx + mz * mz) / (double) (CANOPY_R * CANOPY_R) + ((y - top) / 5.0) * ((y - top) / 5.0);
                double e2 = (ddx * ddx + ddz * ddz) / 36.0 + ((y - top - 6) / 4.0) * ((y - top - 6) / 4.0);
                double e = Math.min(e1, e2);
                if (e > 1) continue;
                if (e > 0.7 && hash(dx * 7 + y, dz * 3 - y + salt) % 4 == 0) continue; // ragged edge
                put(col, y, hash(dx + y * 13, dz + salt) % 71 == 0 ? GLOW : LEAVES, 0);
                any = true;
            }
        }
        return any;
    }
}
