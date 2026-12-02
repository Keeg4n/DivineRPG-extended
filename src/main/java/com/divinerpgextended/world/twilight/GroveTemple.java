package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.WorldGenNests.*;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.divinerpgextended.entity.EntityWindLord;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.ColumnStructure;
import com.divinerpgextended.world.gen.core.WhiteStone;

/**
 * The Skythern Wind Temple (1.1.3 floating clouds) - the Skythern Wind Lord arena instead of the grove: an island torn out of the land (as
 * with the Eden grove), a marble stylobate with a wind rose (eight light blue rays, rings, lamps), a stepped rim; no colonnade - the four
 * wind totem platforms ({@link com.divinerpgextended.entity.EntityWindLord#HEIGHTS}) are floating cloud islands with lamps underneath,
 * reached by spirals of floating cloud steps; eight twisted marble wind spires on the rim, a broken ring of marble arcs floating high
 * above, wind-bent trees on the terrace. Around the stylobate a grass terrace, so that a gust does not throw you off the island at once.
 * Above the island the upper layers of the world are punched through to the sky.
 */
class GroveTemple extends ColumnStructure {

    static final int MARBLE = 20, LADDER = 21, CLOUD = 22, SLAB = 23;
    static final int R_ISLAND = 40, STYLO = 31, PERI = 26, COLS = 16, COL_H = 32;
    private final int salt;
    private final double torn;

    GroveTemple(int cx, int cz) {
        salt = hash(cx, cz) % 1000;
        torn = salt / 1000.0 * Math.PI * 2;
    }

    @Override
    protected Block block(int code, int meta) {
        switch (code) {
            case MARBLE: return WhiteStone.block();
            case LADDER: return Blocks.ladder;
            case CLOUD: return ModBlocks.cloud;
            case SLAB: return Blocks.stone_slab;
            default: return palette(TwilightWorld.SKYTHERN, code);
        }
    }

    @Override
    protected int metaOf(int code, int meta) {
        return code == GLOW ? TwilightWorld.SKYTHERN.lampMeta() : meta;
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
        tornBase(dx, dz, r, rOut, torn, salt, col, 1.3);
        // above the whole temple island - open sky up to the top of the world: the upper layers of Skythern are punched through, light falls into the temple
        for (int y = TOP + 1; y <= 255; y++) put(col, y, AIR, 0);
        Voxels vx = clouds();
        if (r > STYLO + 1.5) {
            put(col, TOP, GRASS, 0); // terrace, then a slope down to the drop-off
            slope(dx, dz, r, STYLO + 4, rOut, salt, col, GRASS);
            vx.apply(dx, dz, col);
            return true;
        }
        // stylobate: marble with a wind rose - eight light blue rays narrowing outward, two rings, lamps at the ray tips and in the
        // center, a stepped rim
        double a = (Math.toDegrees(Math.atan2(dz, dx)) + 360) % 45, off = Math.min(a, 45 - a);
        boolean ray = off < 4 && r < 20 * (1 - off / 6) + 2;
        setX(col, TOP, ray || Math.abs(r - 10) < 0.5 || Math.abs(r - 21) < 0.5 ? SKYBLUE : QZ);
        if (r > STYLO - 0.5) setX(col, TOP + 1, QSLAB);
        for (int k = 0; k < 8; k++) {
            double b = k * Math.PI / 4;
            if (dx == (int) Math.round(Math.cos(b) * 20) && dz == (int) Math.round(Math.sin(b) * 20)) put(col, TOP, GLOW, 0);
        }
        if (r < 0.5) put(col, TOP, GLOW, 0);
        altarPlatform(dx, dz, ALTAR_DZ, QZ_CHISEL, QSLAB, col);
        vx.apply(dx, dz, col);
        return true;
    }

    private static Voxels deco;

    /**
     * The floating part (1.1.3): cloud islands for the totems (the top layer at the totem height, nothing above - the Wind Lord puts the totems
     * there), lamps under them, spirals of 2x2 cloud steps up to each island; eight twisted wind spires; a broken ring of arcs above;
     * wind-bent trees on the terrace. Everything stays below the open-sky limit (TOP + 37).
     */
    private static synchronized Voxels clouds() {
        if (deco != null) return deco;
        Voxels v = new Voxels(WorldGenNests::extraMeta);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + Math.PI / 2 * i;
            int px = (int) Math.round(Math.cos(a) * EntityWindLord.TOTEM_R);
            int pz = (int) Math.round(Math.sin(a) * EntityWindLord.TOTEM_R);
            int ph = EntityWindLord.HEIGHTS[i];
            ellipsoid(v, px, TOP + ph - 0.6, pz, 4.6, 1.6, 4.6, Voxels.of(CLOUD_B), 0, 0, TOP + ph);
            for (int x = px - 1; x <= px + 1; x++) for (int z = pz - 1; z <= pz + 1; z++) v.put(x, TOP + ph, z, CLOUD_B); // the totem pad
            v.put(px, TOP + ph - 2, pz, GLOW);
            v.put(px, TOP + ph - 3, pz, GLOW);
            for (int s = 1; s < ph; s++) { // the spiral of floating steps, from the arena side around the island
                double b = a + Math.PI + s * 0.55;
                int x = (int) Math.round(px + Math.cos(b) * 6.0), z = (int) Math.round(pz + Math.sin(b) * 6.0);
                for (int ox = 0; ox <= 1; ox++) for (int oz = 0; oz <= 1; oz++) v.put(x + ox, TOP + s, z + oz, CLOUD_B);
            }
        }
        for (int k = 0; k < 8; k++) { // wind spires on the rim
            double a = k * Math.PI / 4 + Math.PI / 8, x0 = Math.cos(a) * 29, z0 = Math.sin(a) * 29;
            int hh = 24 + k % 2 * 6;
            for (int y = 1; y < hh; y++) {
                double b = y * 0.45 + k, rr = 1.4 - y / (double) hh * 0.8;
                v.cyl(x0, z0, Math.max(0.6, rr), TOP + y, TOP + y, Voxels.of(QZ_PILLAR), -1);
                v.put((int) Math.round(x0 + Math.cos(b) * (rr + 0.9)), TOP + y, (int) Math.round(z0 + Math.sin(b) * (rr + 0.9)), SKYBLUE);
            }
            v.put((int) Math.round(x0), TOP + hh, (int) Math.round(z0), GLOW);
        }
        for (int k = 0; k < 6; k++) { // the broken ring floating above
            double a0 = k * Math.PI / 3 + 0.2;
            for (int i = 0; i < 25; i++) {
                double a = a0 + i * 0.03;
                for (int dr = 0; dr <= 2; dr++) for (int dy = 0; dy <= 1; dy++)
                    v.put((int) Math.round(Math.cos(a) * (22 + dr)), TOP + 33 + dy, (int) Math.round(Math.sin(a) * (22 + dr)), dy == 1 ? QZ_CHISEL : QZ);
            }
            v.put((int) Math.round(Math.cos(a0 + 0.36) * 23), TOP + 32, (int) Math.round(Math.sin(a0 + 0.36) * 23), GLOW);
        }
        for (int k = 0; k < 7; k++) { // trees bent by the wind on the terrace
            double a = k * Math.PI * 2 / 7 + 0.3;
            tree(v, (int) Math.round(Math.cos(a) * 35), (int) Math.round(Math.sin(a) * 35), 11 + hash(k, 3) % 4, 0.9,
                new double[][] { { 2, 0, 0, 5, 2, 3.5 } }, 5, 1, k + 30, false, 1);
        }
        return deco = v;
    }
}
