package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.WorldGenNests.*;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.GenMath;

/**
 * The Wildwood shrine (1.1.3 cromlech) - the Wildwood Ancient Golem arena on a grove island: the forest steps back to the island rim
 * (seven trees, crowns over the edge, the clearing under the sky), in the clearing a stone circle of ten trilithons (two uprights and a
 * lintel of mossy brick, a Wildwood torch on top), inside a horseshoe of five tall trilithons open to the south; six low sheltering stones
 * of mossy cobblestone (the golem's boulders crumble them), four springs ({@link #spring}) as pools with lily pads, a path ring, the
 * altar on a carved stone platform.
 */
class GroveHenge extends GroveNest {

    static final int MOSSY = 30, BRICK = 31, TORCH = 33;
    static final int RING = 18, TRILITHONS = 10, HORSESHOE = 5, COVER_R = 11, COVERS = 6;

    GroveHenge(int cx, int cz) {
        super(TwilightWorld.WILDWOOD, cx, cz);
    }

    @Override
    protected Block block(int code, int meta) {
        switch (code) {
            case MOSSY: return Blocks.mossy_cobblestone;
            case BRICK: return Blocks.stonebrick;
            case TORCH: return ModBlocks.worldTorch[TwilightWorld.WILDWOOD.ordinal()];
            default: return super.block(code, meta);
        }
    }

    @Override
    protected boolean lit(Block b) {
        return b == ModBlocks.worldTorch[TwilightWorld.WILDWOOD.ordinal()] || super.lit(b);
    }

    @Override
    protected boolean giantTrees() {
        return false;
    }

    private static Voxels deco;

    @Override
    protected Voxels voxels() {
        return cromlech();
    }

    /** Stone of the trilithons: mossy, plain and cracked brick, mossy cobblestone. */
    static int stone(int x, int y, int z) {
        int k = hash(x * 7 + y, z * 5 - y) % 4; // no mossy cobblestone: the golem's boulders crumble it, the circle must stand
        return k <= 1 ? SB_MOSSY : k == 2 ? SBRICK : SB_CRACKED;
    }

    private static synchronized Voxels cromlech() {
        if (deco != null) return deco;
        Voxels v = new Voxels(WorldGenNests::extraMeta);
        for (int i = 0; i < 7; i++) { // the forest at the rim
            double a = Math.PI * 2 * i / 7 + hash(i, 40) % 100 / 100.0 * 0.4, ox = Math.cos(a), oz = Math.sin(a);
            tree(v, (int) Math.round(ox * 29), (int) Math.round(oz * 29), 28 + hash(i, 41) % 8, 1.9,
                new double[][] { { ox * 3, -5, oz * 3, 8, 3, 8 }, { ox * 1.5, 1, oz * 1.5, 5.5, 2.5, 5.5 } }, ox * 1.5, oz * 1.5, 40 + i, true, 1);
        }
        Voxels.Mat st = GroveHenge::stone;
        for (int k = 0; k < TRILITHONS; k++) { // the outer circle
            double a0 = Math.PI * 2 * k / TRILITHONS;
            for (int s = -1; s <= 1; s += 2) v.cyl(Math.cos(a0 + s * 0.12) * RING, Math.sin(a0 + s * 0.12) * RING, 0.9, TOP + 1, TOP + 8, st, -1);
            for (int i = 0; i <= 8; i++) {
                double a = a0 - 0.17 + 0.34 * i / 8;
                int x = (int) Math.round(Math.cos(a) * RING), z = (int) Math.round(Math.sin(a) * RING);
                v.put(x, TOP + 9, z, stone(x, TOP + 9, z));
            }
            v.put((int) Math.round(Math.cos(a0) * RING), TOP + 10, (int) Math.round(Math.sin(a0) * RING), TORCH_UP);
        }
        for (int k = 0; k < HORSESHOE; k++) { // the horseshoe behind the altar, open to the south
            double a0 = -Math.PI / 2 + (k - 2) * 0.62, cx = Math.cos(a0) * 14.5, cz = Math.sin(a0) * 14.5, sx = -Math.sin(a0), sz = Math.cos(a0);
            for (int s = -1; s <= 1; s += 2) v.cyl(cx + sx * 1.6 * s, cz + sz * 1.6 * s, 0.9, TOP + 1, TOP + 11, st, -1);
            v.line(new double[] { cx + sx * 2.4, TOP + 12.5, cz + sz * 2.4 }, new double[] { cx - sx * 2.4, TOP + 12.5, cz - sz * 2.4 }, t -> 0.8, SB_MOSSY);
        }
        return deco = v;
    }

    @Override
    protected void glade(int dx, int dz, double r, int[] col) {
        int h = hash(dx + salt, dz);
        // a path ring along the circle and patches of moss
        if (Math.abs(r - RING) < 1.2 && hash(dx, dz) % 3 != 0) setX(col, TOP, hash(dz, dx) % 2 == 0 ? SB_MOSSY : SB_CRACKED);
        else if (r < 21 && GroveNest.noise(dx, dz, 3, 41 + salt) > 0.75) put(col, TOP, MOSSY, 0);
        // sheltering stones (the golem's boulders crumble them)
        double cd = GenMath.ringDist(dx, dz, COVER_R, COVERS, 0);
        if (cd < 1.6) for (int y = TOP + 1; y <= TOP + 3 + hash(dx, dz + salt) % 2; y++) put(col, y, MOSSY, 0);
        else if (cd < 2.2 && h % 2 == 0) put(col, TOP + 1, MOSSY, 0);
        // springs: pools with lily pads in a mossy brick rim (no pad over the center: you stand in the spring there)
        for (int i = 0; i < 4; i++) {
            int[] sp = spring(i);
            double sd = Math.hypot(dx - sp[0], dz - sp[1]);
            if (sd < 1.6) {
                put(col, TOP, WATER, 0);
                put(col, TOP - 1, MOSSY, 0);
                if (sd > 0.5 && hash(dx, dz) % 3 == 0) setX(col, TOP + 1, LILY);
            } else if (sd < 2.6) setX(col, TOP, SB_MOSSY);
        }
        altarPlatform(dx, dz, ALTAR_DZ, SB_CHISEL, SB_MOSSY, col);
        flowers(dx, dz, r, 2, 34, 6, salt, col);
    }
}
