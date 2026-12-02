package com.divinerpgextended.world.twilight;

import java.util.Random;

import net.divinerpg.utils.blocks.TwilightBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;

import com.divinerpgextended.Config;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.ColumnStructure;
import com.divinerpgextended.world.gen.core.GenMath;
import com.divinerpgextended.world.gen.core.WhiteStone;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.Event;

/**
 * Boss lairs of the twilight dimensions - they hang above the islands on their own patch of land, the spot is computed from the seed (one per
 * nestSpacing x nestSpacing square in each world).
 * <ul>
 * <li>Sacred Grove of the Great Cadillion (Eden, Wildwood, Apalachia, Skythern): an island with six giant world
 * trees, and under the vault of their crowns a clearing with a colonnade of an ancient sanctum, a spring and a platform with the altar in the north. The Call of the
 * cadillion works only on this altar; the boss stands in the center of the clearing.</li>
 * <li>Mortum arenas ({@link MortumArenas}): each boss has its own (the Demonic Circle belongs to the Twilight Demon), the crystal
 * works only on its own. In Mortum the squares are half the size - there are six kinds of arenas.</li>
 * </ul>
 */
public class WorldGenNests implements IWorldGenerator {

    /** Top block of the floor (you stand at height TOP + 1). */
    public static final int TOP = 140;
    /** Mortum is a cave world 128 high with a bedrock ceiling (like the Nether): the Demonic Circle stands in a hall inside the cave. */
    public static final int MORTUM_TOP = MortumWorld.LEVEL + 4;

    /** Height of the arena floor in this dimension. */
    public static int top(int dim) {
        return Realm.MORTUM.is(dim) ? MORTUM_TOP : TOP;
    }
    public static final int NEST_R = 34, CIRCLE_R = 22;
    /** The grove crowns extend past the edge of the island. */
    static final int CANOPY_REACH = 12;
    /** The nest altar: ALTAR_DZ to the north of the center, on the platform (TOP + 2). */
    public static final int ALTAR_DZ = 10;
    /** Inside the circle (horizontally) the Mortum crystals work. */
    public static final int CIRCLE_ZONE = 18;

    // ---------------------------------------------------------------- location

    public static int radius(int dim) {
        return Realm.MORTUM.is(dim) ? MORTUM_R : NEST_R + CANOPY_REACH;
    }

    /** Mortum arenas with tunnels take up to MORTUM_R from the center. */
    public static final int MORTUM_R = 52;

    /** Side of the square that gets one lair: in Mortum it is half the size (six kinds of arenas - they are found closer together). */
    public static int spacing(int dim) {
        int g = Config.nestSpacing;
        if (g <= 0) return g;
        return Realm.MORTUM.is(dim) ? Math.max(160, g / 2) : g;
    }

    /** Center of the lair in area (rx, rz) of world dim, or null if lairs are disabled. */
    public static int[] center(long seed, int dim, int rx, int rz) {
        int g = spacing(dim);
        if (g <= 0) return null;
        Random r = new Random(GenMath.seedSum(seed, rx, rz, dim * 0x9E3779B97F4A7C15L ^ 0x4E35L));
        int margin = Math.min(g / 3, NEST_R + 40);
        int x = rx * g + margin + r.nextInt(Math.max(1, g - 2 * margin)), z = rz * g + margin + r.nextInt(Math.max(1, g - 2 * margin));
        if (Realm.MORTUM.is(dim)) {
            int ext = MortumArenas.extent(MortumArenas.type(seed, rx, rz)), m2 = ext + 6; // it can be shifted toward the river across almost the whole square
            int[] near = nearRiver(seed, x, z, rx * g + m2, rz * g + m2, rx * g + g - m2, rz * g + g - m2, ext);
            if (near != null) {
                x = near[0];
                z = near[1];
            }
        }
        return new int[] { x, top(dim), z };
    }

    private static final java.util.Map<Long, int[]> RIVER_SPOT = new java.util.concurrent.ConcurrentHashMap<Long, int[]>();

    /**
     * A Mortum arena sits by Lethe: the river point nearest to (x, z) in the square, from it ext + 3 blocks sideways to where there is no river
     * within the circle ext (arena with slopes) - the riverbed runs right at the edge of the arena. {x, z, river point x, z}; null - no river nearby
     * (the arena stays where it was).
     */
    static int[] nearRiver(long seed, int x, int z, int x0, int z0, int x1, int z1, int ext) {
        long key = seed ^ (long) x * 0x9E3779B1L ^ (long) z * 0x85EBCA6BL ^ (long) ext * 0x632BE5ABL;
        int[] cached = RIVER_SPOT.get(key);
        if (cached != null) return cached.length == 0 ? null : cached;
        // the middle of the riverbed around, nearest points first; from each we try 16 directions until the circle ext around the arena turns out dry
        java.util.List<int[]> pts = new java.util.ArrayList<int[]>();
        for (int i = -100; i <= 100; i += 4) for (int k = -100; k <= 100; k += 4)
            if (Math.abs(MortumWorld.riverNoise(seed, x + i, z + k)) < MortumWorld.WIDTH * 0.3) pts.add(new int[] { x + i, z + k, i * i + k * k });
        java.util.Collections.sort(pts, new java.util.Comparator<int[]>() {
            @Override
            public int compare(int[] a, int[] b) {
                return a[2] < b[2] ? -1 : a[2] > b[2] ? 1 : 0;
            }
        });
        int[] spot = null;
        int d = ext + 8; // from the middle of the riverbed: the water's edge is a couple of blocks from the edge of the arena
        for (int p = 0; p < pts.size() && p < 120 && spot == null; p++) {
            int[] best = pts.get(p);
            for (int a = 0; a < 16 && spot == null; a++) {
                double ang = a * Math.PI / 8;
                int cx = best[0] + (int) Math.round(Math.cos(ang) * d), cz = best[1] + (int) Math.round(Math.sin(ang) * d);
                if (cx < x0 || cz < z0 || cx > x1 || cz > z1) continue;
                boolean dry = !MortumWorld.river(seed, cx, cz);
                for (int r = 2; r <= ext + 2 && dry; r += 2) for (int b = 0; b < 96 && dry; b++) {
                    double bb = b * Math.PI / 48;
                    if (MortumWorld.river(seed, cx + (int) (Math.cos(bb) * r), cz + (int) (Math.sin(bb) * r))) dry = false;
                }
                if (dry) spot = new int[] { cx, cz, best[0], best[1] };
            }
        }
        RIVER_SPOT.put(key, spot == null ? new int[0] : spot);
        return spot;
    }

    /** The Lethe point by which the Mortum arena of square (rx, rz) stands: {x, z}; null - the arena is not by the river. */
    public static int[] riverPoint(long seed, int dim, int rx, int rz) {
        int g = spacing(dim);
        if (g <= 0) return null;
        Random r = new Random(GenMath.seedSum(seed, rx, rz, dim * 0x9E3779B97F4A7C15L ^ 0x4E35L));
        int margin = Math.min(g / 3, NEST_R + 40);
        int x = rx * g + margin + r.nextInt(Math.max(1, g - 2 * margin)), z = rz * g + margin + r.nextInt(Math.max(1, g - 2 * margin));
        int ext = MortumArenas.extent(MortumArenas.type(seed, rx, rz)), m2 = ext + 6;
        int[] near = nearRiver(seed, x, z, rx * g + m2, rz * g + m2, rx * g + g - m2, rz * g + g - m2, ext);
        return near == null ? null : new int[] { near[2], near[3] };
    }

    /** The lair of this world nearest to the point (its own and neighboring areas). */
    public static int[] nearest(long seed, int dim, double x, double z) {
        int g = spacing(dim);
        if (g <= 0) return null;
        int rx = (int) Math.floor(x / g), rz = (int) Math.floor(z / g);
        int[] best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int[] c = center(seed, dim, rx + i, rz + k);
            double d = (c[0] - x) * (c[0] - x) + (c[2] - z) * (c[2] - z);
            if (d < bestD) {
                bestD = d;
                best = c;
            }
        }
        return best;
    }

    /** A point inside the Mortum Demonic Circle (the Twilight Demon crystal works there). */
    public static boolean inCircle(World w, double x, double y, double z) {
        return MortumArenas.inArena(w, MortumArenas.Type.DEMON, x, y, z);
    }

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider gen, IChunkProvider prov) {
        TwilightWorld tw = TwilightWorld.of(world.provider.dimensionId);
        if (tw == null || Config.nestSpacing <= 0) return;
        int x0 = chunkX * 16 + 8, z0 = chunkZ * 16 + 8; // the population area of this chunk
        int[] c = nearest(world.getSeed(), world.provider.dimensionId, x0 + 8, z0 + 8);
        int r = radius(world.provider.dimensionId);
        if (c == null || Math.abs(c[0] - (x0 + 8)) > r + 16 || Math.abs(c[2] - (z0 + 8)) > r + 16) return;
        ColumnStructure s = tw == TwilightWorld.MORTUM ? MortumArenas.shape(MortumArenas.typeAt(world, c)) : shape(tw, c);
        s.buildSlice(world, c[0], c[2], x0, z0);
        int top = top(world.provider.dimensionId);
        s.clean(world, c[0], c[2], x0 - 16, z0 - 16, 48, top + 1, tw == TwilightWorld.SKYTHERN ? 255 : Math.min(250, top + 100));
    }

    /**
     * Above the Skythern temple island the sky is open, and the surface there is the temple itself: Skythern trees (they are planted at the height of
     * the surface) would grow on the colonnade and the cornice. They don't belong here - within {@link GroveTemple#R_ISLAND} + 10 of the center.
     * Through Forge's DecorateBiomeEvent.Decorate TREE (block coordinates of the chunk corner, as vanilla's BiomeDecorator), for a DivineRPG
     * build whose Skythern provider posts it; DivineRPG 1.4.1.5 posts none, then the trees grow and the temple's own build and
     * {@link ColumnStructure#clean} clear what stands in its open sky. The event names only the chunk: its trees stand up to 23 blocks from
     * the middle of its population area (chunk * 16 + rand(16), 8 further in a build that shifts them), so that much more counts.
     */
    public static final class TempleGuard {

        static final int ISLAND = GroveTemple.R_ISLAND + 10, SPAN = 23;

        private TempleGuard() {}

        public static void onDecorate(DecorateBiomeEvent.Decorate e) {
            if (e.type != DecorateBiomeEvent.Decorate.EventType.TREE || !Realm.SKYTHERN.is(e.world)) return;
            int x = e.chunkX + 16, z = e.chunkZ + 16;
            int[] c = nearest(e.world.getSeed(), e.world.provider.dimensionId, x, z);
            if (c != null && (x - c[0]) * (x - c[0]) + (z - c[2]) * (z - c[2]) <= (ISLAND + SPAN) * (ISLAND + SPAN))
                e.setResult(Event.Result.DENY);
        }
    }

    public static ColumnStructure shape(TwilightWorld tw, int[] c) {
        if (tw == TwilightWorld.SKYTHERN) return new GroveTemple(c[0], c[2]);
        if (tw == TwilightWorld.WILDWOOD) return new GroveHenge(c[0], c[2]);
        if (tw == TwilightWorld.APALACHIA) return new GroveMound(c[0], c[2]);
        return tw == TwilightWorld.EDEN ? new GroveSanctum(c[0], c[2]) : new GroveNest(tw, c[0], c[2]); // Mortum: MortumArenas.shape
    }

    // ---------------------------------------------------------------- common

    static final int STONE = 1, DIRT = 2, GRASS = 3, LOG = 4, LEAVES = 5, PLANKS = 6, GEM = 7, GLOW = 8, ALTAR = 9, WATER = 10, ORE = 11;

    static Block palette(TwilightWorld w, int code) {
        switch (code) {
            case STONE: return TwilightBlocks.twilightStone;
            case DIRT: return w.dirt();
            case GRASS: return w.grass();
            case LOG: return w.log();
            case LEAVES: return w.leaves();
            case PLANKS: return w.planks();
            case GEM: return w.gemBlock();
            case GLOW: return w.lamp();
            case ALTAR: return ModBlocks.nestAltar;
            case ORE: return w.ore();
            default: {
                Block e = extra(w, code);
                return e != null ? e : Blocks.air;
            }
        }
    }

    /**
     * Decoration codes shared by the guardian arenas (1.1.3 redesign): quartz, slabs, clay instead of gold (no ore and metal blocks in the
     * decoration - nothing to mine for profit), oriented logs, stone bricks, a world torch, a cloud, flowers of the world, wool of any color.
     */
    static final int QZ = 60, QZ_CHISEL = 61, QZ_PILLAR = 62, QSLAB = 63, QSLAB_TOP = 64, YELLOW = 65, ORANGE = 66, SKYBLUE = 67, LOG_X = 68, LOG_Z = 69,
        SBRICK = 70, SB_MOSSY = 71, SB_CRACKED = 72, SB_CHISEL = 73, MOSSY_COBBLE = 74, OAK_FENCE = 75, LILY = 76, TORCH_UP = 77, CLOUD_B = 78,
        FLOWER = 80, FLOWERS = 3, WOOL = 100;

    /** Block of a shared decoration code (null - not one of them). */
    static Block extra(TwilightWorld w, int code) {
        if (code >= WOOL && code < WOOL + 16) return Blocks.wool;
        if (code >= FLOWER && code < FLOWER + FLOWERS) return flower(w, code - FLOWER);
        switch (code) {
            case QZ: case QZ_CHISEL: case QZ_PILLAR: return WhiteStone.block(); // milk stone, not quartz (1.1.5)
            case QSLAB: case QSLAB_TOP: return Blocks.stone_slab;
            case YELLOW: case ORANGE: case SKYBLUE: return Blocks.stained_hardened_clay;
            case LOG_X: case LOG_Z: return w.log();
            case SBRICK: case SB_MOSSY: case SB_CRACKED: case SB_CHISEL: return Blocks.stonebrick;
            case MOSSY_COBBLE: return Blocks.mossy_cobblestone;
            case OAK_FENCE: return Blocks.fence;
            case LILY: return Blocks.waterlily;
            case TORCH_UP: return ModBlocks.worldTorch[w.ordinal()];
            case CLOUD_B: return ModBlocks.cloud;
            default: return null;
        }
    }

    /** Meta of a shared decoration code (0 for the palette codes). */
    static int extraMeta(int code) {
        if (code >= WOOL && code < WOOL + 16) return code - WOOL;
        switch (code) {
            case QZ_CHISEL: case QZ_PILLAR: return 0;
            case QSLAB: return WhiteStone.SLAB; // smooth stone slabs instead of quartz
            case QSLAB_TOP: return WhiteStone.SLAB_TOP;
            case YELLOW: return 4;
            case ORANGE: return 1;
            case SKYBLUE: return 3;
            case LOG_X: return 4;
            case LOG_Z: return 8;
            case SB_MOSSY: return 1;
            case SB_CRACKED: return 2;
            case SB_CHISEL: return 3;
            case TORCH_UP: return 5;
            default: return 0;
        }
    }

    /** Flowers and grasses of the world (variant 0..FLOWERS-1). */
    static Block flower(TwilightWorld w, int k) {
        switch (w) {
            case EDEN: return k == 0 ? TwilightBlocks.sunbloom : k == 1 ? TwilightBlocks.edenBrush : TwilightBlocks.sunBlossom;
            case WILDWOOD: return k == 2 ? TwilightBlocks.moonlightFern : TwilightBlocks.wildwoodTallgrass;
            case APALACHIA: return k == 0 ? TwilightBlocks.duskBloom : k == 1 ? TwilightBlocks.apalachiaTallgrass : TwilightBlocks.duskFlower;
            case SKYTHERN: return k == 0 ? TwilightBlocks.skythernBrush : TwilightBlocks.dustLily;
            default: return Blocks.air;
        }
    }

    /** Put a code with its decoration meta. */
    static void setX(int[] col, int y, int code) {
        ColumnStructure.put(col, y, code, extraMeta(code));
    }

    /** Flowers on the grass of the column: radius from rmin to rmax, about one column in density. */
    static void flowers(int dx, int dz, double r, double rmin, double rmax, int density, int salt, int[] col) {
        if (r < rmin || r > rmax || ColumnStructure.hash(dx * 13 + salt, dz) % density != 0) return;
        if (col[TOP * 2] != GRASS || col[(TOP + 1) * 2] != ColumnStructure.AIR) return;
        setX(col, TOP + 1, FLOWER + ColumnStructure.hash(dz, dx + salt) % FLOWERS);
    }

    /** A filled ellipsoid with a ragged surface (crowns, clouds); blocks above yMax are not placed. */
    static void ellipsoid(Voxels v, double cx, double cy, double cz, double rx, double ry, double rz, Voxels.Mat mat, double rag, int salt, int yMax) {
        for (int x = (int) (cx - rx) - 1; x <= (int) (cx + rx) + 1; x++) {
            for (int z = (int) (cz - rz) - 1; z <= (int) (cz + rz) + 1; z++) {
                for (int y = (int) (cy - ry) - 1; y <= Math.min(yMax, (int) (cy + ry) + 1); y++) {
                    double ex = (x - cx) / rx, ey = (y - cy) / ry, ez = (z - cz) / rz, e = ex * ex + ey * ey + ez * ez;
                    if (e > 1) continue;
                    if (rag > 0 && e > 1 - rag && ColumnStructure.hash(x * 7 + y, z * 3 - y + salt) % 3 == 0) continue;
                    v.put(x, y, z, mat.at(x, y, z));
                }
            }
        }
    }

    /**
     * A tall world tree into the decoration: a leaning trunk with buttress roots at the base (from TOP + base to TOP + height), branches to
     * the crowns, crowns - ellipsoids {dx, dy, dz, rx, ry, rz} relative to the trunk top, lamps here and there in the leaves.
     */
    static void tree(Voxels v, int x0, int z0, int height, double trunk, double[][] crowns, double leanX, double leanZ, int salt, boolean buttress, int base) {
        for (int yy = base; yy <= height; yy++) {
            double t = (yy - base) / (double) Math.max(1, height - base), cx = x0 + leanX * t, cz = z0 + leanZ * t, rad = trunk * (1.0 - 0.25 * t);
            int y = TOP + yy;
            if (buttress && yy <= base + 4) {
                double radB = rad + (base + 5 - yy) * 0.7;
                for (int x = (int) (cx - radB) - 1; x <= (int) (cx + radB) + 1; x++) {
                    for (int z = (int) (cz - radB) - 1; z <= (int) (cz + radB) + 1; z++) {
                        double d = Math.hypot(x - cx, z - cz), ridge = Math.pow(Math.abs(Math.cos(2 * (Math.atan2(z - cz, x - cx) - salt * 0.3))), 2);
                        if (d <= rad + (radB - rad) * ridge) v.put(x, y, z, LOG);
                    }
                }
            } else v.cyl(cx, cz, Math.max(0.6, rad), y, y, Voxels.of(LOG), -1);
        }
        double tx = x0 + leanX, tz = z0 + leanZ;
        for (double[] c : crowns) {
            double cx = tx + c[0], cy = TOP + height + c[1], cz = tz + c[2];
            if (Math.abs(c[0]) + Math.abs(c[2]) > 2)
                v.line(new double[] { tx, TOP + height - 3, tz }, new double[] { cx, cy - c[4] * 0.5, cz }, t -> 0.9, Math.abs(c[0]) > Math.abs(c[2]) ? LOG_X : LOG_Z);
            ellipsoid(v, cx, cy, cz, c[3], c[4], c[5], (x, y, z) -> ColumnStructure.hash(x + y * 13, z + salt) % 83 == 0 ? GLOW : LEAVES, 0.3, salt, 255);
        }
    }

    /** Altar platform in the column: a disc of radius 2.5 at TOP + 1, steps of `steps` up to radius 3.5, the altar at (0, TOP + 2, -altarDz). */
    static void altarPlatform(int dx, int dz, int altarDz, int disc, int steps, int[] col) {
        double ad = Math.hypot(dx, dz + altarDz);
        if (ad <= 2.5) setX(col, TOP + 1, disc);
        else if (steps != 0 && ad <= 3.5) setX(col, TOP + 1, steps);
        if (dx == 0 && dz == -altarDz) ColumnStructure.put(col, TOP + 2, ALTAR, 0);
    }

    /** A lamp of any twilight dimension (for recalculating the light around). */
    static boolean isLamp(Block b) {
        for (TwilightWorld w : TwilightWorld.values()) if (w.isLamp(b)) return true;
        return false;
    }

    /** The bowl under the floor: world dirt on top, stone below, deeper toward the center; a few hanging roots. */
    static void bowl(int dx, int dz, double r, double R, int[] col, boolean roots) {
        bowl(dx, dz, r, R, col, roots, TOP);
    }

    static void bowl(int dx, int dz, double r, double R, int[] col, boolean roots, int TOP) {
        int bottom = TOP - 2 - (int) (13 * Math.sqrt(Math.max(0, 1 - (r / R) * (r / R))));
        for (int y = bottom; y <= TOP - 3; y++) ColumnStructure.put(col, y, STONE, 0);
        ColumnStructure.put(col, TOP - 2, DIRT, 0);
        ColumnStructure.put(col, TOP - 1, DIRT, 0);
        if (roots && r < R - 4 && ColumnStructure.hash(dx, dz) % 17 == 0) {
            int len = 2 + ColumnStructure.hash(dz, dx) % 7;
            for (int y = bottom - len; y < bottom; y++) ColumnStructure.put(col, y, LOG, 0);
        }
    }

    /** The structure of the world's sacred grove (for checks and rendering). */
    public static ColumnStructure grove(TwilightWorld w, int cx, int cz) {
        return w == TwilightWorld.EDEN ? new GroveSanctum(cx, cz) : new GroveNest(w, cx, cz);
    }

    /** Passage in the side: the four cardinal directions, about 14 degrees each. */
    static boolean gate(int dx, int dz) {
        double ang = (Math.toDegrees(Math.atan2(dz, dx)) + 360) % 90;
        return ang < 7 || ang > 83;
    }

    // ---------------------------------------------------------------- common to the arenas

    /**
     * The underside of the island - a piece of land torn out of the world (as with the Eden grove): deep ragged stone with veins of dirt and
     * scattered ore; one side (torn) is a sheer cliff, on the other sides it narrows; long icicles and drips. Places
     * up to and including TOP - 1; scale - depth (1 - as in the grove).
     */
    static void tornBase(int dx, int dz, double r, double rOut, double torn, int salt, int[] col, double scale) {
        double t = Math.min(1, r / rOut), ang = Math.atan2(dz, dx);
        double side = Math.max(0, Math.cos(ang - torn));
        side = side * side;
        double base = 30 * (1 - Math.pow(t, 1.5)), cliff = 27 * (1 - Math.pow(t, 5));
        double depth = (base + (cliff - base) * side + GroveNest.noise(dx, dz, 6, 23 + salt) * 9 * Math.sqrt(1 - t)
            + GroveNest.noise(dx, dz, 2, 37 + salt) * 3) * scale;
        int bottom = TOP - 1 - (int) depth;
        for (int y = bottom; y < TOP; y++) {
            int k = ColumnStructure.hash(dx * 31 + y, dz - y * 7 + salt) % 100;
            ColumnStructure.put(col, y, y >= TOP - 3 ? DIRT : k < 18 ? DIRT : k < 21 ? ORE : STONE, 0);
        }
        int h = ColumnStructure.hash(dx + salt, dz);
        double drip = GroveNest.noise(dx, dz, 3, 99 + salt);
        if (drip > 0.74 && t < 0.9) {
            int len = (int) (((drip - 0.74) * 50 + 2) * scale); // wide drips
            for (int y = bottom - len; y < bottom; y++) ColumnStructure.put(col, y, STONE, 0);
        } else if (t < 0.92 && h % 11 == 0) {
            int len = (int) ((2 + h / 11 % 9) * scale); // icicles
            for (int y = bottom - len; y < bottom; y++) ColumnStructure.put(col, y, STONE, 0);
        }
    }

    /** Outline of the arena island: large lobes and fine raggedness so that the edge is not an even circle. */
    static double outline(int dx, int dz, double R, int salt) {
        return R + (GroveNest.noise(dx, dz, 11, 19 + salt) - 0.5) * 12 + GroveNest.noise(dx, dz, 4, 53 + salt) * 4;
    }

    /**
     * Island edge: from rIn to the drop-off the land slopes gently down in uneven ledges, along the edge there are stone outcrops and
     * scree. Rewrites the top of the column (up to TOP) over tornBase; true - the column is in the edge zone (structures don't belong there).
     */
    static boolean slope(int dx, int dz, double r, double rIn, double rOut, int salt, int[] col, int grass) {
        if (r <= rIn) return false;
        double e = Math.min(1, (r - rIn) / Math.max(1, rOut - rIn));
        // ledges: the descent goes in steps of 1-2 blocks, the step height varies with noise
        double drop = Math.pow(e, 1.4) * 7 + GroveNest.noise(dx, dz, 5, 61 + salt) * 3 * e;
        int top = TOP - (int) Math.round(drop);
        for (int y = top + 1; y <= TOP; y++) ColumnStructure.put(col, y, ColumnStructure.AIR, 0);
        ColumnStructure.put(col, top, grass, 0);
        // stone outcrops and scree on the slope
        double rock = GroveNest.noise(dx, dz, 3, 71 + salt);
        if (rock > 0.74) {
            int hgt = 1 + (int) ((rock - 0.74) * 14);
            for (int y = top; y <= top + hgt; y++) ColumnStructure.put(col, y, STONE, 0);
        } else if (e > 0.75 && ColumnStructure.hash(dx * 5 + salt, dz) % 6 == 0) {
            ColumnStructure.put(col, top, STONE, 0); // scree at the drop-off
        }
        return true;
    }

    /** Springs of the Ancient Golem shrine: 4 of them at radius SPRING_R along the diagonals. */
    public static final int SPRING_R = 7;

    public static int[] spring(int i) {
        double a = Math.PI / 4 + Math.PI / 2 * i;
        return new int[] { (int) Math.round(Math.cos(a) * SPRING_R), (int) Math.round(Math.sin(a) * SPRING_R) };
    }

    /** Leash radius of the grove guardian: on the Apalachia mound the arena is wider (the palisade is farther out). */
    public static int leashRadius(TwilightWorld w) {
        return w == TwilightWorld.APALACHIA ? 28 : 20;
    }

    /** Altar offset from the center to the north: farther on the mound (the center is taken by the mound). */
    public static int altarDz(TwilightWorld w) {
        return w == TwilightWorld.APALACHIA ? MOUND_ALTAR : ALTAR_DZ;
    }

    // ---------------------------------------------------------------- sacred mountain (Apalachia)

    /** The mound: tiers (half-width of the square and height of the top above the floor); 0 - the arena floor. */
    public static final int[] TIER_R = { 0, 13, 8 }, TIER_H = { 0, 5, 10 };
    public static final int MOUND_ALTAR = 20;
}
