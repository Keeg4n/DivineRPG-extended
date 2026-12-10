package com.divinerpgextended.world.twilight;

import static com.divinerpgextended.world.twilight.MortumArenas.*;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

import com.divinerpgextended.core.Config;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.GenMath;

/**
 * The Twilight Mage tower on a cliff above Lethe - both a dungeon and the Demon's source of power.
 * <ul>
 * <li>The cliff from the terrain: ragged precipices, stone peaks, dark cracks. From the south a path winds up to the platform, and at the foot it is
 * carried by an arched bridge over the Lethe moat.</li>
 * <li>The fight platform at the summit: a ritual circle, obelisks, a crenellated parapet, skulls on spikes.</li>
 * <li>The main tower from the north: from the foot of the cliff to the crown, buttresses, a balcony in the middle, an overhanging crenellated belt with spikes and
 * chains, a conical spire. Inside, a spiral staircase along the wall and floors: dungeon, storeroom, a hall with an exit to the platform,
 * library, laboratory, chambers, the crown hall with the main power focus.</li>
 * <li>Three turrets with lantern foci on top (extinguished with a phaser from the platform) and skull cages under the corbels,
 * a round bastion on the side.</li>
 * </ul>
 */
class MortumSpire extends Building {

    /** The platform is LIFT higher than the floor of other arenas: the cliff is almost 30 blocks above the bottom of the world. */
    static final int LIFT = 12, TOP = WorldGenNests.MORTUM_TOP + LIFT;
    static final int COURT = 15, CRAG = 44, TX = 0, TZ = -21, TR = 9, TH = 44, STEP = 14, BASE = -28;
    /** Tower floors (from the platform floor): dungeon, storeroom, hall, library, laboratory, chambers, crown hall. */
    static final int[] FLOORS = { -21, -14, -7, 0, 7, 14, 21, 28, 35 };
    static final int CROWN = 35, BALCONY = 21;
    /**
     * Mage spire (1.1.4): six gothic fins (the south one rises over the door), lamp windows in the six columns between them, a crown
     * terrace, a lantern tier (radius LR, height LH), a needle of purple brick (height NEEDLE); over the crown a floating halo, around the
     * tower three floating crystals. The needle tip (SPIRE_H above the platform, y 121) stays below the Mortum bedrock ceiling (~123).
     */
    static final double[] FINS = new double[6], WINS = new double[6];
    static {
        for (int k = 0; k < 6; k++) {
            FINS[k] = Math.PI / 2 + k * Math.PI / 3;
            WINS[k] = FINS[k] + Math.PI / 6;
        }
    }
    static final double LR = 5.5, NEEDLE_R = LR + 0.5;
    static final int LH = 8, NEEDLE = 16, NEEDLE_Y = TH + 2 + LH, APEX = NEEDLE_Y + (int) Math.round((NEEDLE_R + 0.3) * NEEDLE / NEEDLE_R), SPIRE_H = APEX + 2;
    /** Floating crystals: angle around the tower and height of the center above the platform (at TR + 5 from the tower axis). */
    static final double[][] CRYSTALS = { { 0.35, 24 }, { Math.PI - 0.35, 31 }, { -Math.PI / 2 + 0.2, 38 } };
    /** The Lethe moat at the foot (from the south and sides), a bridge on the path. */
    static final int MOAT_IN = 39, MOAT_OUT = 44;
    static final int FOCUS = 90, BOOKS = 91;
    private static Voxels deco;

    @Override
    int skin(int code) {
        switch (code) {
            case NETHER: return DDBRICK;
            case CHISEL: return NETHER;
            case OBSIDIAN: return DARK;
            default: return code;
        }
    }

    @Override
    protected Block block(int code, int meta) {
        if (code == FOCUS) return Blocks.glowstone;
        if (code == BOOKS) return Blocks.bookshelf;
        if (code == WorldGenNests.WATER) return ModBlocks.lethe;
        return super.block(code, meta);
    }

    @Override
    boolean slopes() {
        return false;
    }

    @Override
    boolean floorLayer() {
        return false; // platform LIFT higher, solid rock under it; at the height of other arenas - a slope
    }

    @Override
    int foundationCode() {
        return WorldGenNests.STONE;
    }

    @Override
    boolean footprint(int dx, int dz) {
        return dx * dx + dz * dz <= MOAT_OUT * MOAT_OUT || tower(dx, dz) <= TR + 4;
    }

    @Override
    int reach() {
        return MOAT_OUT + 1;
    }

    /**
     * Cleared high only around the tower (up to the needle tip); above the courtyard - for obelisks and parapet; slopes - with their own dome
     * ({@link #dome}). The halo and the crystals get air around them from the decoration envelope.
     */
    @Override
    int clear(int dx, int dz) {
        // height - from the floor of other arenas (Building.TOP), and the tower platform is LIFT higher
        if (tower(dx, dz) <= TR + 4) return LIFT + SPIRE_H; // narrow: the tower with its fins
        return dx * dx + dz * dz <= (COURT + 1) * (COURT + 1) ? LIFT + 12 : 0;
    }

    @Override
    Voxels voxels() {
        return magic();
    }

    /** Floating parts of the spire: a halo of stones with lamps over the needle base and three crystals (obsidian frame, glowing core). */
    private static synchronized Voxels magic() {
        if (deco != null) return deco;
        Voxels v = new Voxels();
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.2;
            int x = (int) Math.round(TX + Math.cos(a) * 9.5), z = (int) Math.round(TZ + Math.sin(a) * 9.5), y = TOP + TH + 15 + k % 2 * 2;
            v.put(x, y, z, OBSIDIAN);
            v.put(x, y + 1, z, WorldGenNests.GLOW);
            v.put(x, y + 2, z, OBSIDIAN);
        }
        for (int n = 0; n < CRYSTALS.length; n++) {
            int[] c = crystal(n);
            for (int dy = -2; dy <= 2; dy++) {
                int w = 2 - Math.abs(dy);
                for (int i = -w; i <= w; i++) for (int k = -w; k <= w; k++) {
                    boolean edge = Math.abs(i) == w || Math.abs(k) == w;
                    v.put(c[0] + i, c[1] + dy, c[2] + k, !edge ? DLAMP : (Math.abs(i) + Math.abs(k)) % 2 == 0 ? OBSIDIAN : AIR);
                }
            }
        }
        return deco = v;
    }

    /** Center of the floating crystal n {dx, y, dz} (the glowing core). */
    static int[] crystal(int n) {
        double[] c = CRYSTALS[n];
        return new int[] { (int) Math.round(TX + Math.cos(c[0]) * (TR + 5)), TOP + (int) c[1], (int) Math.round(TZ + Math.sin(c[0]) * (TR + 5)) };
    }

    /** The column is within `width` blocks (along the wall) of one of the rays at the given angles from the tower axis. */
    static boolean onRay(double ang, double td, double[] rays, double width) {
        for (double r : rays) if (Math.abs(Math.IEEEremainder(ang - r, Math.PI * 2)) * td < width) return true;
        return false;
    }

    /** Tower wall: black Karos brick with darkstone brick here and there. */
    static int stone(int dx, int y, int dz) {
        return hash(dx * 31 + y, dz * 17 - y) % 6 == 0 ? DARKSTONE : DDBRICK;
    }

    /** Top of the clearing above the cliff slope: a dome above the courtyard, descending outward. The tower passes through the upper layers by itself. */
    static int dome(double r, double td) {
        return TOP + 12 - (int) ((r - COURT - 1) * 1.0);
    }

    static double tower(int dx, int dz) {
        return Math.sqrt((dx - TX) * (dx - TX) + (dz - TZ) * (dz - TZ));
    }

    /** Smooth noise [0, 1) over the cell grid. */
    static double smooth(int x, int z, int cell, int salt) {
        int ix = Math.floorDiv(x, cell), iz = Math.floorDiv(z, cell);
        double tx = (x - ix * cell) / (double) cell, tz = (z - iz * cell) / (double) cell;
        double a = hash(ix * 7 + salt, iz) % 1000 / 1000.0, b = hash(ix * 7 + 7 + salt, iz) % 1000 / 1000.0;
        double c = hash(ix * 7 + salt, iz + 1) % 1000 / 1000.0, d = hash(ix * 7 + 7 + salt, iz + 1) % 1000 / 1000.0;
        return (a + (b - a) * tx) + ((c + (d - c) * tx) - (a + (b - a) * tx)) * tz;
    }

    /**
     * Cliff rock height (0 - level with the platform): a plateau - the platform circle and the circle under the tower, then a precipice - steep at the top,
     * gentler toward the bottom, with ledges; occasionally stone peaks above the slope.
     */
    static int crag(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz), td = tower(dx, dz);
        double edge = Math.min(r - COURT - 1, td - TR - 2) - smooth(dx, dz, 7, 1) * 4;
        if (edge <= 0) return 0;
        double drop = edge * (3.0 - edge * 0.06) + smooth(dx, dz, 3, 5) * 3;
        double ledge = smooth(dx, dz, 5, 9) > 0.62 ? 3 : 0;
        double pin = smooth(dx, dz, 4, 13) > 0.8 && hash(dx, dz) % 3 != 0 ? 4 + smooth(dx, dz, 2, 17) * 8 : 0; // peaks
        return -(int) Math.max(0, drop - ledge - pin);
    }

    /** Cliff rock like the Mortum precipices around: dirt with wavy layers of stone, without foreign flecks. */
    static int rock(int dx, int y, int dz) {
        double band = (y + smooth(dx, dz, 9, 21) * 4) % 9;
        return band < 2 ? WorldGenNests.STONE : WorldGenNests.DIRT;
    }

    /** Height of the spiral staircase step in a ring column (from the platform floor), nearest to h. */
    static int stair(int dx, int dz, int k) {
        double ang = (Math.atan2(dz - TZ, dx - TX) + Math.PI * 2) % (Math.PI * 2);
        return BASE + (int) (ang / (Math.PI * 2) * STEP) + k * STEP;
    }

    @Override
    void build(int dx, int dz, int[] col) {
        double r = Math.sqrt(dx * dx + dz * dz), td = tower(dx, dz);
        int ax = Math.abs(dx), az = Math.abs(dz);
        boolean path = dz > 0 && ax <= 1 && r > COURT - 1; // path from the south
        int ground = TOP - LIFT - 16; // bottom of the world
        int top = TOP + crag(dx, dz);
        if (path) top = Math.max(top, TOP - (int) ((r - COURT) * 1.0));
        top = Math.max(top, ground);
        // Lethe moat at the foot (south and sides), a bridge on the path
        boolean moat = false; // the moat cut the terrain like a canyon; the river flows by the arena anyway
        if (moat) { // the moat is dug only at the bottom; above - as it was (we also remove the common TOP - 5 foundation and fill)
            for (int y = ground + 6; y <= TOP; y++) put(col, y, KEEP, 0);
            for (int y = ground - 4; y <= ground + 5; y++) put(col, y, AIR, 0);
            set(col, ground - 4, WorldGenNests.STONE);
            for (int y = ground - 3; y <= MortumWorld.SEA; y++) put(col, y, WorldGenNests.WATER, 0);
            if (path || (ax <= 2 && dz > 0)) { // bridge: deck, railings, an arch from below
                int deck = MortumWorld.SEA + 4;
                if (ax <= 1) set(col, deck, NETHER);
                if (ax == 2) {
                    set(col, deck, NETHER);
                    set(col, deck + 1, FENCE);
                }
                double mid = (MOAT_IN + MOAT_OUT) / 2.0;
                int arch = deck - 1 - (int) Math.round(2.5 * (1 - Math.abs(r - mid) / ((MOAT_OUT - MOAT_IN) / 2.0 + 0.5)));
                for (int y = arch; y < deck; y++) if (ax <= 2) set(col, y, NETHER);
            }
            return;
        }
        if (r > MOAT_OUT) { // beyond the moat - the ground as it was
            for (int y = TOP - 5; y <= TOP + 10; y++) put(col, y, KEEP, 0);
            return;
        }
        if (r > COURT + 1) { // cliff slope: above the rock - natural terrain, except the clearing dome
            for (int y = top + 1; y <= TOP; y++) put(col, y, KEEP, 0); // remove the structure's common fill above the slope
            int dome = Math.max(dome(r, td), path ? top + 4 : 0);
            for (int y = top + 1; y <= dome; y++) put(col, y, AIR, 0);
            put(col, top - 4, FOUNDATION, 0);
            for (int y = top - 3; y < top; y++) set(col, y, rock(dx, y, dz));
            set(col, top, path ? GRAVEL : top - TOP > -3 || hash(dx, dz) % 3 != 0 ? WorldGenNests.GRASS : rock(dx, top, dz));
            if (path && (int) r % 3 == 0) set(col, top, SLAB_TOP);
        } else { // platform: a ritual circle, solid rock under it (no cavity at the height of other arenas)
            for (int y = TOP - LIFT - 4; y < TOP; y++) set(col, y, rock(dx, y, dz));
            int ri = (int) r;
            set(col, TOP, r < 2.5 ? WorldGenNests.GEM : ri % 4 == 0 ? OBSIDIAN : ri % 4 == 2 ? NETHER : worn(dx, dz));
            if (r < 0.7 || GenMath.ringDist(dx, dz, 6, 12, 0) < 0.5) set(col, TOP, WorldGenNests.GLOW);
            double ob = GenMath.ringDist(dx, dz, 11, 6, Math.PI / 6);
            if (ob < 1.2 && td > TR + 2) {
                for (int y = TOP + 1; y <= TOP + (ob < 0.7 ? 6 : 4); y++) set(col, y, OBSIDIAN);
                if (ob < 0.7) set(col, TOP + 7, WorldGenNests.GLOW);
            }
            if (r > COURT - 0.5 && !(dz > 0 && ax <= 1) && td > TR + 1) { // parapet with crenellations, a gate in the south
                set(col, TOP + 1, NETHER);
                set(col, TOP + 2, NETHER);
                if ((ax + az) % 2 == 0) set(col, TOP + 3, NETHER);
            }
            if (r > COURT - 0.5 && dz > 0 && ax == 2) for (int y = TOP + 1; y <= TOP + 5; y++) set(col, y, CHISEL);
            if (r > COURT - 0.5 && dz > 0 && ax <= 1) set(col, TOP + 5, CHISEL);
        }
        // lower entrance: a passage from the door at the foot of the tower under the courtyard and slope to the end of the path (the door used to face the rock)
        if (dz > TZ && ax <= 2 && td > TR - 1.3) {
            int base = TOP + BASE;
            if (ax <= 1) {
                set(col, base, NETHER);
                for (int y = base + 1; y <= base + 4; y++) put(col, y, AIR, 0);
                if (top > base + 5) set(col, base + 5, ax == 0 && Math.floorMod(dz, 6) == 0 ? WorldGenNests.GLOW : NETHER);
            } else if (top > base + 4) for (int y = base + 1; y <= base + 4; y++) set(col, y, NETHER);
        }
        tower(dx, dz, td, col);
    }

    /**
     * Main tower: walls with lamp windows and purple belts, floors and a spiral staircase inside; below the platform (in the cliff rock)
     * diagonal buttresses, above it six fins into pinnacles; the crown terrace, the lantern tier and the needle.
     */
    private void tower(int dx, int dz, double td, int[] col) {
        int ax = Math.abs(dx);
        double ang = Math.atan2(dz - TZ, dx - TX);
        int base = TOP + BASE;
        // buttresses below the platform: four diagonal ribs from the foot, cut at the platform level (above it - the fins)
        double ribA = Math.abs(((ang % (Math.PI / 2)) + Math.PI / 2) % (Math.PI / 2) - Math.PI / 4); // zero on the diagonals, doors are free
        if (td > TR && td <= TR + 3.5 && ribA * td < 0.8) {
            int h = Math.min(TOP - 1, (int) ((TR + 3.5 - td) / 3.5 * (BALCONY - BASE)) + base);
            put(col, base - 1, FOUNDATION, 0);
            for (int y = base; y <= h; y++) set(col, y, NETHER);
            if (h < TOP - 1) set(col, h + 1, SLAB_TOP);
        }
        // fins: from the platform past the wall top into pinnacles with a lamp; brick with purple belts, obsidian above the wall; the south
        // fin starts over the door
        if (td > TR && td <= TR + 3.3 && onRay(ang, td, FINS, 0.7)) {
            boolean door = dz > TZ && ax <= 1;
            if (col[(TOP - 1) * 2] == KEEP) put(col, TOP - 1, FOUNDATION, 0); // over the cliff edge - on its own foundation
            for (int h = door ? 7 : 0; h < TH + 9; h++) {
                double out = h < TH ? TR + 3.2 - h * 0.05 : TR + 1.0;
                if (td <= out) set(col, TOP + h, h >= TH ? OBSIDIAN : h % 7 == 0 ? PURPLE : DDBRICK);
            }
            if (td <= TR + 1.0) {
                set(col, TOP + TH + 9, FENCE);
                set(col, TOP + TH + 10, WorldGenNests.GLOW);
            }
        }
        if (td <= TR) {
            put(col, base - 1, FOUNDATION, 0);
            boolean wall = td > TR - 1.3;
            for (int y = base; y <= TOP + TH; y++) {
                int h = y - TOP, m7 = Math.floorMod(h, 7);
                if (wall) { // lamp windows three high above every floor, in the columns between the fins
                    boolean window = h > -20 && m7 >= 2 && m7 <= 4 && onRay(ang, td, WINS, 0.6);
                    put(col, y, AIR, 0);
                    set(col, y, window ? WorldGenNests.GLOW : m7 == 0 && h != 0 ? PURPLE : stone(dx, y, dz));
                    continue;
                }
                boolean ring = td > TR - 3.3; // staircase ring along the wall
                boolean floor = false;
                for (int f : FLOORS) if (h == f && (!ring || h == CROWN)) floor = true;
                put(col, y, floor ? (h == CROWN ? OBSIDIAN : NETHER) : AIR, 0);
                if (ring && h < CROWN) for (int k = 0; k < 6; k++) if (h == stair(dx, dz, k)) set(col, y, NETHER);
            }
            // doors: to the platform (south, level with it) and below to the path at the foot (south)
            if (dz > TZ && ax <= 1 && td > TR - 1.3) {
                for (int y = TOP + 1; y <= TOP + 4; y++) put(col, y, AIR, 0);
                for (int y = base + 1; y <= base + 4; y++) put(col, y, AIR, 0);
            }
            // main power focus in the crown hall on a pedestal
            if (td < 0.7) {
                set(col, TOP + CROWN + 1, OBSIDIAN);
                put(col, TOP + CROWN + 2, FOCUS, 0);
            }
        }
        // crown terrace over the crown hall (its ceiling) with a purple parapet
        if (td <= TR) {
            set(col, TOP + TH + 1, td > TR - 1.3 ? PURPLE : CHISEL);
            if (td > TR - 0.8 && Math.floorMod(dx + dz, 2) == 0) set(col, TOP + TH + 2, PURPLE);
        }
        // lantern tier: a narrow drum with tall lamp windows, a purple cap
        if (td <= LR) {
            for (int h = TH + 2; h < NEEDLE_Y; h++) {
                put(col, TOP + h, AIR, 0);
                if (td <= LR - 1.3) continue;
                int i = h - TH - 2;
                boolean win = i >= 2 && i <= LH - 3 && (int) ((ang + Math.PI) * 6 / Math.PI) % 2 == 0;
                if (!win) set(col, TOP + h, DDBRICK);
                else if (td > LR - 0.7) set(col, TOP + h, WorldGenNests.GLOW);
            }
            set(col, TOP + NEEDLE_Y, PURPLE);
        }
        // needle: a solid steep cone of purple brick with obsidian rows, on the tip obsidian and a lamp
        if (td <= NEEDLE_R + 0.25) {
            double k = NEEDLE / NEEDLE_R;
            int y0 = TOP + NEEDLE_Y, top = y0 + (int) Math.round((NEEDLE_R - td + 0.3) * k);
            for (int y = Math.max(y0, top - (int) Math.ceil(k) - 2); y <= top; y++) set(col, y, (y - y0) % 5 == 4 ? OBSIDIAN : PURPLE);
            if (dx == TX && dz == TZ) {
                set(col, TOP + APEX + 1, OBSIDIAN);
                set(col, TOP + SPIRE_H, WorldGenNests.GLOW);
            }
        }
    }

    @Override
    protected void decorate(World w, int cx, int cz, int x0, int z0) {
        altar(w, cx, cz, x0, z0, 0, TOP + 1, 0); // in the center of the ritual circle
        // skulls on spikes around the platform
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5 + 0.3;
            int px = (int) Math.round(Math.cos(a) * (COURT + 2)), pz = (int) Math.round(Math.sin(a) * (COURT + 2));
            if (tower(px, pz) < TR + 3 || (pz > 0 && Math.abs(px) <= 3)) continue;
            int y = TOP + crag(px, pz) + 1;
            place(w, cx, cz, x0, z0, px, y, pz, Blocks.nether_brick_fence, 0);
            place(w, cx, cz, x0, z0, px, y + 1, pz, Blocks.nether_brick_fence, 0);
            skull(w, cx, cz, x0, z0, px, y + 2, pz, i);
        }
        // floor furnishings
        int base = TOP + BASE;
        TwilightWorld tw = TwilightWorld.MORTUM;
        spawner(w, cx, cz, x0, z0, TX, base + 1, TZ, tw); // dungeon
        spawner(w, cx, cz, x0, z0, TX + 2, TOP - 21 + 1, TZ, tw);
        chest(w, cx, cz, x0, z0, TX + 3, TOP - 14 + 1, TZ, 5); // storeroom
        chest(w, cx, cz, x0, z0, TX - 3, TOP + 7 + 1, TZ + 1, 7); // library
        for (int i = -2; i <= 2; i++) {
            place(w, cx, cz, x0, z0, TX + i, TOP + 7 + 1, TZ - 4, Blocks.bookshelf, 0);
            place(w, cx, cz, x0, z0, TX + i, TOP + 7 + 2, TZ - 4, Blocks.bookshelf, 0);
        }
        place(w, cx, cz, x0, z0, TX + 1, TOP + 14 + 1, TZ, Blocks.brewing_stand, 0); // laboratory
        place(w, cx, cz, x0, z0, TX - 1, TOP + 14 + 1, TZ, Blocks.cauldron, 3);
        spawner(w, cx, cz, x0, z0, TX, TOP + 21 + 1, TZ + 2, tw); // chambers - guards
        chest(w, cx, cz, x0, z0, TX + 2, TOP + 28 + 1, TZ - 2, 6);
    }

    static void skull(World w, int cx, int cz, int x0, int z0, int dx, int y, int dz, int rot) {
        if (!place(w, cx, cz, x0, z0, dx, y, dz, Blocks.skull, 1)) return;
        TileEntity te = w.getTileEntity(cx + dx, y, cz + dz);
        if (te instanceof TileEntitySkull) ((TileEntitySkull) te).func_145903_a(rot * 3 % 16);
    }

    static void chest(World w, int cx, int cz, int x0, int z0, int dx, int y, int dz, int count) {
        if (!place(w, cx, cz, x0, z0, dx, y, dz, Blocks.chest, 0)) return;
        TileEntity te = w.getTileEntity(cx + dx, y, cz + dz);
        if (te instanceof TileEntityChest)
            WeightedRandomChestContent.generateChestContents(new java.util.Random(cx * 31L + y * 7L + cz), TwilightLoot.dungeon(TwilightWorld.MORTUM),
                (TileEntityChest) te, count);
    }

    static void spawner(World w, int cx, int cz, int x0, int z0, int dx, int y, int dz, TwilightWorld tw) {
        if (!Config.dungeonSpawners || !place(w, cx, cz, x0, z0, dx, y, dz, Blocks.mob_spawner, 0)) return;
        TileEntity te = w.getTileEntity(cx + dx, y, cz + dz);
        Class<? extends EntityLiving>[] mobs = tw.mobs();
        String name = (String) EntityList.classToStringMapping.get(mobs[Math.abs(dx * 7 + y) % mobs.length]);
        if (te instanceof TileEntityMobSpawner && name != null)
            ((TileEntityMobSpawner) te).func_145881_a().setEntityName(name);
    }
}
