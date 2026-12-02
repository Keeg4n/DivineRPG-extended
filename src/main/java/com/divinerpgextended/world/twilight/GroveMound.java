package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.WorldGenNests.*;

import net.divinerpg.utils.blocks.TwilightBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.ColumnStructure;

/**
 * The Sacred Mountain of Apalachia - the Warrior King arena (inspired by the mounds of the Appalachian natives): a large summit island
 * torn out of the land, with a deep rocky underside; in the center a stepped earthen mound with a flat top and
 * log stairs on all sides (each new encounter the King starts one tier higher), around it totem poles,
 * fire pits, wigwam huts and a log palisade with gates and four watchtowers.
 */
class GroveMound extends ColumnStructure {

    static final int STAIRS = 40, FENCE = 41, WOOL = 42, LAMP = 43, BRICK = 44;
    static final int R_ISLAND = 44, PALISADE = 37, TOTEM_R = 21, TOTEMS = 8, HUT_R = 30, HUTS = 6;
    private final TwilightWorld w = TwilightWorld.APALACHIA;
    private final int salt;
    private final double torn;

    GroveMound(int cx, int cz) {
        salt = hash(cx, cz) % 1000;
        torn = salt / 1000.0 * Math.PI * 2;
    }

    @Override
    protected Block block(int code, int meta) {
        switch (code) {
            case STAIRS: return TwilightBlocks.apalachiaStairs;
            case FENCE: return Blocks.fence;
            case WOOL: return Blocks.wool;
            case LAMP: return w.lamp();
            case BRICK: return Blocks.stonebrick;
            default: return palette(w, code);
        }
    }

    @Override
    protected int metaOf(int code, int meta) {
        return code == LAMP || code == GLOW ? w.lampMeta() : meta;
    }

    @Override
    protected boolean lit(Block b) {
        return isLamp(b) || b == ModBlocks.nestAltar || b.getLightValue() > 0;
    }

    @Override
    protected boolean column(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz);
        double rOut = outline(dx, dz, R_ISLAND + 2, salt);
        if (r > rOut) return false;
        tornBase(dx, dz, r, rOut, torn, salt, col, 1.5);
        put(col, TOP, GRASS, 0);
        for (int y = TOP + 1; y <= TOP + 40; y++) put(col, y, AIR, 0);
        Voxels vx = camp();
        if (slope(dx, dz, r, PALISADE + 2.5, rOut, salt, col, GRASS)) { // behind the palisade - a slope down to the drop-off
            vx.apply(dx, dz, col);
            return true;
        }
        int h = hash(dx + salt, dz);
        // the mound (1.1.3 ceremonial): round earthen tiers with stone retaining bands, grass terraces, a fence around the summit
        int tier = r <= TIER_R[2] + 0.4 ? 2 : r <= TIER_R[1] + 0.4 ? 1 : 0;
        for (int y = TOP + 1; y <= TOP + TIER_H[tier]; y++) {
            boolean band = tier > 0 && r > TIER_R[tier] - 0.6 && (y - TOP) % 2 == 1;
            put(col, y, band ? BRICK : y == TOP + TIER_H[tier] ? GRASS : DIRT, 0);
        }
        if (tier == 2 && r > TIER_R[2] - 0.4 && h % 2 == 0) put(col, TOP + TIER_H[2] + 1, FENCE, 0);
        // wide log stairs on the cardinal directions with earth under them, log posts along the sides
        for (int i = 1; i < TIER_R.length; i++) {
            int rise = TIER_H[i] - TIER_H[i - 1];
            for (int st = 0; st < rise; st++) {
                int dist = TIER_R[i] + 1 + st, y = TOP + TIER_H[i] - st;
                boolean xs = Math.abs(dz) <= 1 && Math.abs(dx) == dist, zs = Math.abs(dx) <= 1 && Math.abs(dz) == dist;
                if (xs || zs) {
                    for (int yy = TOP + 1; yy < y; yy++) put(col, yy, DIRT, 0);
                    put(col, y, STAIRS, xs ? (dx > 0 ? 1 : 0) : (dz > 0 ? 3 : 2));
                    for (int yy = y + 1; yy <= TOP + TIER_H[TIER_H.length - 1]; yy++) put(col, yy, AIR, 0);
                }
                boolean post = Math.abs(dz) == 2 && Math.abs(dx) == dist || Math.abs(dx) == 2 && Math.abs(dz) == dist;
                if (post && dist % 2 == 0) for (int yy = TOP + TIER_H[tier] + 1; yy <= y + 1; yy++) put(col, yy, LOG, 0);
            }
        }
        // the summit: a fire bowl of stone with a lamp, a ring of eight short painted totems
        if (tier == 2 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) put(col, TOP + TIER_H[2], dx == 0 && dz == 0 ? LAMP : STONE, 0);
        for (int k = 0; k < 8; k++) {
            double a = Math.PI / 8 + k * Math.PI / 4;
            if (dx != (int) Math.round(Math.cos(a) * 6.5) || dz != (int) Math.round(Math.sin(a) * 6.5)) continue;
            put(col, TOP + TIER_H[2] + 1, LOG, 0);
            put(col, TOP + TIER_H[2] + 2, LOG, 0);
            put(col, TOP + TIER_H[2] + 3, WOOL, k % 2 == 1 ? 1 : 10);
        }
        // four fire pits at the foot: a stone disc in the floor, a lamp in the middle
        for (int i = 0; i < 4; i++) {
            double fa = Math.PI / 4 + Math.PI / 2 * i;
            int fx = (int) Math.round(Math.cos(fa) * 17), fz = (int) Math.round(Math.sin(fa) * 17);
            double fd = Math.hypot(dx - fx, dz - fz);
            if (fd < 0.5) put(col, TOP, LAMP, 0);
            else if (fd <= 1.61) put(col, TOP, STONE, 0);
        }
        // palisade of logs with pointed tops and a wall walk, gates on the cardinal directions
        if (!gate(dx, dz)) {
            if (Math.abs(r - PALISADE) < 0.8) {
                int ph = 6 + h % 2;
                for (int y = TOP + 1; y <= TOP + ph; y++) put(col, y, LOG, 0);
                put(col, TOP + ph + 1, FENCE, 0);
            }
            if (Math.abs(r - (PALISADE - 1.5)) < 0.8) put(col, TOP + 5, PLANKS, 0);
        }
        altarPlatform(dx, dz, MOUND_ALTAR, SB_CHISEL, SBRICK, col);
        flowers(dx, dz, r, 14, 44, 7, salt, col);
        vx.apply(dx, dz, col);
        return true;
    }

    private static Voxels deco;

    /**
     * Around the mound (1.1.3): eight tall carved totems with plank wings and a lamp in a face, six striped tents, towers with plank
     * roofs at both sides of each palisade gate and a log lintel over the gate with purple and orange banners.
     */
    private static synchronized Voxels camp() {
        if (deco != null) return deco;
        Voxels v = new Voxels(WorldGenNests::extraMeta);
        for (int k = 0; k < TOTEMS; k++) {
            double a = Math.PI / 8 + k * Math.PI / 4;
            int x = (int) Math.round(Math.cos(a) * TOTEM_R), z = (int) Math.round(Math.sin(a) * TOTEM_R), h = 12 + hash(k, 2) % 4;
            int fx = (int) Math.round(Math.cos(a)), fz = (int) Math.round(Math.sin(a));
            for (int y = 1; y <= h; y++) v.put(x, TOP + y, z, y % 4 == 3 ? GEM : y % 4 == 0 && y > 4 ? (y == h - 1 ? LAMP : GEM) : LOG);
            for (int s = -2; s <= 2; s++) if (s != 0) v.put(x + s * fz, TOP + h - 1 - (Math.abs(s) == 2 ? 1 : 0), z + s * fx, PLANKS);
            v.put(x, TOP + h + 1, z, GEM);
        }
        int[] stripes = { 1, 0, 14, 0 };
        for (int k = 0; k < HUTS; k++) {
            double a = Math.PI / 6 + k * Math.PI / 3 + 0.2, cx = Math.cos(a) * HUT_R, cz = Math.sin(a) * HUT_R, r = 3.4;
            int th = 8;
            for (int x = (int) (cx - r) - 1; x <= (int) (cx + r) + 1; x++) {
                for (int z = (int) (cz - r) - 1; z <= (int) (cz + r) + 1; z++) {
                    double d = Math.hypot(x - cx, z - cz);
                    for (int y = 1; y <= th; y++) {
                        double rr = r * (1 - (y - 1) / (double) th);
                        boolean door = y <= 2 && x - cx > 0 && Math.abs(z - cz) < 1;
                        if (d > rr - 1.0 && d <= rr && !door) v.put(x, TOP + y, z, WorldGenNests.WOOL + stripes[y / 2 % 4]);
                    }
                }
            }
            for (int p = 0; p < 4; p++) { // poles over the top
                double b = p * Math.PI / 2 + 0.4;
                v.put((int) Math.round(cx + Math.cos(b) * 0.6), TOP + th + 1, (int) Math.round(cz + Math.sin(b) * 0.6), FENCE);
                v.put((int) Math.round(cx + Math.cos(b) * 1.2), TOP + th + 2, (int) Math.round(cz + Math.sin(b) * 1.2), FENCE);
            }
        }
        for (int k = 0; k < 4; k++) { // gate towers and lintels with banners
            double a = k * Math.PI / 2, ax = Math.cos(a), az = Math.sin(a);
            for (int s = -1; s <= 1; s += 2) {
                double ga = a + s * Math.toRadians(9), cx = Math.cos(ga) * PALISADE, cz = Math.sin(ga) * PALISADE;
                v.cyl(cx, cz, 1.6, TOP + 1, TOP + 10, Voxels.of(LOG), -1);
                v.cyl(cx, cz, 2.3, TOP + 11, TOP + 11, Voxels.of(PLANKS), -1);
                v.cone(cx, cz, 2.6, TOP + 12, 4, PLANKS, LOG, 2);
            }
            for (int s = -4; s <= 4; s++) {
                int x = (int) Math.round(ax * PALISADE - az * s), z = (int) Math.round(az * PALISADE + ax * s);
                v.put(x, TOP + 9, z, LOG);
                if (Math.abs(s) <= 2) for (int y = 6; y <= 8; y++) v.put(x, TOP + y, z, WorldGenNests.WOOL + (Math.abs(s) < 2 ? 10 : 1));
            }
        }
        return deco = v;
    }
}
