package com.divinerpgextended.world.twilight;

import java.util.ArrayList;
import java.util.List;

import net.divinerpg.utils.blocks.TwilightBlocks;
import net.divinerpg.utils.blocks.VetheaBlocks;
import net.divinerpg.utils.items.TwilightItemsOther;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.gen.core.ColumnStructure;
import com.divinerpgextended.world.gen.core.WhiteStone;

/**
 * Mortum boss arenas: each crystal has its own, the boss can be summoned only on it. In each Mortum square
 * ({@link WorldGenNests#spacing}) there is one arena, the type is from the seed and the square coordinates so that neighboring squares are always different.
 * All are separate structures at height {@link WorldGenNests#MORTUM_TOP} on their own foundation down to the ground, with a cleared
 * space around (the cave vault above the slopes, no cut passages) ({@link Building}).
 * <ul>
 * <li>Mage Tower - Twilight Demon: a tower on a cliff above Lethe, a ritual circle with obelisks on the summit platform ({@link MortumSpire}).</li>
 * <li>Hall of Twins - Densos and Reyvor: a fortress of light and dark halves, a rift with bridges, a brother's dais in each.</li>
 * <li>Hall of Mirrors - Karot: a closed building with buttresses, inside walls of black mirrors.</li>
 * <li>Gallery - Eternal Archer: an arcade under a gabled roof, the archer's throne on a dais, columns as cover.</li>
 * <li>Graveyard - Soul Fiend: a cemetery behind a fence, paths, graves in rows, a mausoleum in the center.</li>
 * <li>Bone Pit - Vamacheron: an amphitheater with a pit, stands and bone pillars under the giant's ribcage.</li>
 * </ul>
 */
public final class MortumArenas {

    public enum Type {
        DEMON(WorldGenNests.CIRCLE_ZONE, WorldGenNests.CIRCLE_R - 2), TWINS(21, 22), KAROT(13, 13), ARCHER(25, 26), FIEND(21, 22), VAMACHERON(23, 23);

        /** Inside (horizontally from the center) the crystal works; the boss does not go farther than leash. */
        public final int zone, leash;

        Type(int zone, int leash) {
            this.zone = zone;
            this.leash = leash;
        }

        public String key() {
            return name().toLowerCase();
        }
    }

    private MortumArenas() {}

    /** Arena type in square (rx, rz): neighboring squares (including diagonal) are always different. */
    public static Type type(long seed, int rx, int rz) {
        int n = Type.values().length;
        int s = (int) ((seed ^ seed >>> 29) & 0x7fffffff) % n;
        return Type.values()[Math.floorMod(rx * 2 + rz * 3 + s, n)];
    }

    /** The nearest arena: {x, floor, z, type}. */
    public static int[] nearest(World w, double x, double z) {
        int[] c = WorldGenNests.nearest(w.getSeed(), w.provider.dimensionId, x, z);
        return c;
    }

    public static Type typeAt(World w, int[] c) {
        int g = WorldGenNests.spacing(w.provider.dimensionId);
        return type(w.getSeed(), Math.floorDiv(c[0], g), Math.floorDiv(c[2], g));
    }

    /** The nearest arena of the needed type (searching squares around, up to radius squares); null - none. */
    public static int[] nearestOf(World w, Type t, double x, double z, int radius) {
        int g = WorldGenNests.spacing(w.provider.dimensionId);
        if (g <= 0) return null;
        int rx = (int) Math.floor(x / g), rz = (int) Math.floor(z / g);
        int[] best = null;
        double bd = Double.MAX_VALUE;
        for (int i = -radius; i <= radius; i++) for (int k = -radius; k <= radius; k++) {
            if (type(w.getSeed(), rx + i, rz + k) != t) continue;
            int[] c = WorldGenNests.center(w.getSeed(), w.provider.dimensionId, rx + i, rz + k);
            double d = (c[0] - x) * (c[0] - x) + (c[2] - z) * (c[2] - z);
            if (d < bd) {
                bd = d;
                best = c;
            }
        }
        return best;
    }

    /** A point on an arena of this type (its crystal works there). */
    public static boolean inArena(World w, Type t, double x, double y, double z) {
        if (!Realm.MORTUM.is(w)) return false;
        int[] c = nearest(w, x, z);
        if (c == null || typeAt(w, c) != t) return false;
        double dx = x - c[0] - 0.5, dz = z - c[2] - 0.5;
        boolean in = t == Type.KAROT || t == Type.ARCHER ? Math.abs(dx) <= halfX(t) && Math.abs(dz) <= halfZ(t) : dx * dx + dz * dz <= t.zone * t.zone;
        return in && Math.abs(y - floorY(t) - 1) <= 8;
    }

    /** Hall of Twins: the brothers' daises at DAIS_X from the center; Karot's Hall of Mirrors: mirrors at MIRROR_H from the center. */
    public static final int TWINS_DAIS = MortumTwins.DAIS_X, MIRROR_H = MortumMirror.H;

    /** Archer gallery: halves along X and Z inside the walls (what a volley can break through - only inside). */
    public static final int GALLERY_HX = MortumGallery.HX, GALLERY_HZ = MortumGallery.HZ;

    static int halfX(Type t) {
        return t == Type.ARCHER ? MortumGallery.HX - 1 : MortumMirror.H - 1;
    }

    static int halfZ(Type t) {
        return t == Type.ARCHER ? MortumGallery.HZ - 1 : MortumMirror.H - 1;
    }

    /** Arena floor (at the Vamacheron pit - lower). */
    public static int floorY(Type t) {
        if (t == Type.DEMON) return MortumSpire.TOP; // platform on top of the cliff
        return t == Type.VAMACHERON ? WorldGenNests.MORTUM_TOP - MortumPit.SINK : WorldGenNests.MORTUM_TOP;
    }

    /** Whose crystal (null - not a Mortum boss crystal). */
    public static Type ofCrystal(Item i) {
        if (i == TwilightItemsOther.twilightDemonCrystal) return Type.DEMON;
        if (i == TwilightItemsOther.densosCrystal || i == TwilightItemsOther.reyvorCrystal) return Type.TWINS;
        if (i == TwilightItemsOther.karotCrystal) return Type.KAROT;
        if (i == TwilightItemsOther.eternalArcherCrystal) return Type.ARCHER;
        if (i == TwilightItemsOther.soulFiendCrystal) return Type.FIEND;
        if (i == TwilightItemsOther.vamacheronCrystal) return Type.VAMACHERON;
        return null;
    }

    /** Arenas already checked for voids under the floor in this server run: "world:x:z". */
    private static final java.util.Set<String> HEALED = new java.util.HashSet<String>();

    /**
     * Arenas built before 0.99.96 in places hang over a cave: the floor layer under the walls and stands was not filled. When a player is
     * nearby, only such places are filled according to the blueprint of the same arena - once per server run. How many blocks were filled.
     */
    public static int heal(EntityPlayer p) {
        World w = p.worldObj;
        if (!Realm.MORTUM.is(w)) return 0;
        int[] c = nearest(w, p.posX, p.posZ);
        if (c == null) return 0;
        Type t = typeAt(w, c);
        int reach = extent(t);
        double dx = p.posX - c[0], dz = p.posZ - c[2];
        if (dx * dx + dz * dz > (reach + 48) * (reach + 48) || !w.checkChunksExist(c[0] - reach, 0, c[2] - reach, c[0] + reach, 0, c[2] + reach)) return 0;
        if (!HEALED.add(w.provider.dimensionId + ":" + c[0] + ":" + c[2])) return 0;
        return healFloor(w, c);
    }

    /** Fill voids in the floor layer of the arena with center c where the blueprint does not define it. How many blocks were filled. */
    public static int healFloor(World w, int[] c) {
        Type t = typeAt(w, c);
        Building b = (Building) shape(t);
        if (!b.floorLayer()) return 0; // demon cliff: natural slope at this height
        int top = WorldGenNests.MORTUM_TOP, reach = b.reach(), n = 0;
        Block dirt = b.foundation();
        int[] col = new int[256 * 2];
        for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
            if (!b.footprint(dx, dz)) continue;
            for (int i = 0; i < col.length; i += 2) col[i] = ColumnStructure.KEEP;
            if (!b.columnAt(dx, dz, col) || col[top * 2] != ColumnStructure.FOUNDATION) continue;
            for (int y = top; y > top - 6; y--) {
                Block was = w.getBlock(c[0] + dx, y, c[2] + dz);
                if (!(was.isAir(w, c[0] + dx, y, c[2] + dz) || was.getMaterial().isLiquid() || was.getMaterial().isReplaceable())) break;
                w.setBlock(c[0] + dx, y, c[2] + dz, dirt, 0, 2);
                n++;
            }
        }
        return n;
    }

    /** The column (offset from the center) is part of the arena structure itself, without the slopes around. */
    public static boolean footprint(Type t, int dx, int dz) {
        return ((Building) shape(t)).footprint(dx, dz);
    }

    /** The arena boss crystal (for the twins it is Densos's crystal: it summons both). */
    public static Item crystal(Type t) {
        switch (t) {
            case TWINS: return TwilightItemsOther.densosCrystal;
            case KAROT: return TwilightItemsOther.karotCrystal;
            case ARCHER: return TwilightItemsOther.eternalArcherCrystal;
            case FIEND: return TwilightItemsOther.soulFiendCrystal;
            case VAMACHERON: return TwilightItemsOther.vamacheronCrystal;
            default: return TwilightItemsOther.twilightDemonCrystal;
        }
    }

    /** Where the arena boss stands (offset from the center): the archer - on the dais at the end of the gallery; null - where summoned. */
    public static int[] bossSpot(Type t) {
        return t == Type.ARCHER ? new int[] { 0, MortumGallery.DAIS_H, -(MortumGallery.HZ - 4) } : null;
    }

    /**
     * The block on which the crystal places the boss (Divine places it in the corner of the block above and silently refuses if it touches
     * a wall): Karot - the center of the Hall of Mirrors, the archer - his dais; null - the altar itself. Arenas built
     * before the altars were moved work this way too (at the mirrors and right next to the throne).
     */
    public static int[] summonBlock(World w, Type t, int[] c) {
        int top = WorldGenNests.MORTUM_TOP;
        if (t == Type.KAROT) return new int[] { c[0], w.getBlock(c[0], top + 1, c[2]) == ModBlocks.arenaAltar ? top + 1 : top, c[2] };
        if (t == Type.ARCHER) return new int[] { c[0], top + MortumGallery.DAIS_H, c[2] - (MortumGallery.HZ - 4) }; // in front of the throne seat (plate at HZ - 1)
        return null;
    }

    /** The Demon tower for the fight (from the arena center): tower center, radius, platform floor, fight floors, crown hall. */
    public static final int SPIRE_TX = MortumSpire.TX, SPIRE_TZ = MortumSpire.TZ, SPIRE_TR = MortumSpire.TR, SPIRE_TOP = MortumSpire.TOP, SPIRE_CROWN = MortumSpire.CROWN,
        SPIRE_BASE = MortumSpire.BASE, SPIRE_COURT = MortumSpire.COURT, SPIRE_LIFT = MortumSpire.LIFT, SPIRE_MOAT = MortumSpire.MOAT_OUT, SPIRE_H = MortumSpire.SPIRE_H,
        SPIRE_CRYSTALS = MortumSpire.CRYSTALS.length;

    /** The Demon's main power focus: a block on the crown hall pedestal {dx, y, dz} from the arena center. */
    public static int[] crownFocus() {
        return new int[] { MortumSpire.TX, MortumSpire.TOP + MortumSpire.CROWN + 2, MortumSpire.TZ };
    }

    /** What the focus glows with. */
    public static Block focusBlock() {
        return Blocks.glowstone;
    }

    /** Arena altars: {dx, y, dz} (for the twins - one on each brother's dais). */
    public static List<int[]> altars(Type t) {
        List<int[]> l = new ArrayList<int[]>();
        int top = WorldGenNests.MORTUM_TOP;
        switch (t) {
            case TWINS: l.add(new int[] { -MortumTwins.DAIS_X, top + 2, -2 }); l.add(new int[] { MortumTwins.DAIS_X, top + 2, -2 }); break;
            case KAROT: l.add(new int[] { 0, top + 1, 0 }); break;
            case ARCHER: l.add(new int[] { -3, top + MortumGallery.DAIS_H + 1, -MortumGallery.HZ + 4 }); l.add(new int[] { 3, top + MortumGallery.DAIS_H + 1, -MortumGallery.HZ + 4 }); break;
            case FIEND: l.add(new int[] { 0, top + 1, -1 }); break;
            case VAMACHERON: l.add(new int[] { 0, top - MortumPit.SINK + 1, 0 }); break;
            default: l.add(new int[] { 0, MortumSpire.TOP + 1, 0 });
        }
        return l;
    }

    /** Graveyard graves (offsets from the center): the Soul Fiend raises souls from them. */
    public static List<int[]> graves() {
        List<int[]> l = new ArrayList<int[]>();
        for (int dx = -18; dx <= 18; dx++) for (int dz = -18; dz <= 18; dz++) if (MortumGraveyard.grave(dx, dz)) l.add(new int[] { dx, dz });
        return l;
    }

    private static final int[] EXTENT = new int[Type.values().length];

    /**
     * How far from the center the arena touches the ground: the structure and slopes (their fill would bury the riverbed). The river flows right
     * behind this circle, there is none on the arena itself.
     */
    public static int extent(Type t) {
        int e = EXTENT[t.ordinal()];
        if (e > 0) return e;
        Building b = (Building) shape(t);
        e = b.reach() + (b.slopes() ? Building.SLOPE + 2 : 2); // the arena place depends on it (by the river): do not change for existing types
        EXTENT[t.ordinal()] = e;
        return e;
    }

    public static ColumnStructure shape(Type t) {
        switch (t) {
            case TWINS: return new MortumTwins();
            case KAROT: return new MortumMirror();
            case ARCHER: return new MortumGallery();
            case FIEND: return new MortumGraveyard();
            case VAMACHERON: return new MortumPit();
            default: return new MortumSpire();
        }
    }

    // ---------------------------------------------------------------- common to structures

    static final int BRICK = 50, CHISEL = 51, BONE = 52, MIRROR = 53, OBSIDIAN = 54, SLAB = 55, MOSSY = 56, CRACKED = 57, PILLAR = 58, FENCE = 59,
        GRAVEL = 60, SOUL = 61, BONE_CHISEL = 62, SLAB_TOP = 63, NETHER = 64, QSLAB = 65, BARS = 66;
    /** Divine blocks (Arcana and the overworld): bricks, stones, lamps, checkerboard, Mortum plants. */
    static final int DDBRICK = 70, DBRICK = 71, ABRICK = 72, ASTONE = 73, ATILE = 74, SSTONE = 75, DLAMP = 76, MILK = 77, DARK = 78, CHECKER = 79,
        MINI = 80, DIVBRICK = 81, VLAMP = 82, MPLANK = 83, BRAMBLE = 84, EYEPLANT = 85, GLOWBONE = 86;
    /** Nether brick stairs (meta - the side, as with vanilla stairs). */
    static final int NSTAIR = 87;
    /** Arena redesign (1.1.3): Divine netherite bricks, quartz and carved quartz without a skin, purple glass, a nether brick slab. */
    static final int NETHERITE = 88, QUARTZ = 89, QUARTZ_CHISEL = 90, PURPLE_GLASS = 91, NSLAB = 92;
    /** Mage spire (1.1.4): Divine darkstone and purple bricks. */
    static final int DARKSTONE = 93, PURPLE = 94;
    /**
     * Divine colored bricks are one block "divinerpg:Bricks", the color by meta (the same order in Divine 1.4.1.5 and 1.4.2.3): darkstone 2,
     * netherite 9, purple 11. There are no blocks "netheriteBricks" and the like - those are only texture and translation names.
     */
    public static final int BRICKS_DARKSTONE = 2, BRICKS_NETHERITE = 9, BRICKS_PURPLE = 11;

    /** The Divine colored bricks block (the color is the meta); missing - the fallback. */
    public static Block bricks(Block fallback) {
        Block b = divine("Bricks", null);
        return b != null ? b : fallback;
    }

    private static final java.util.Map<String, Block> DIVINE = new java.util.HashMap<String, Block>();

    /** A Divine block by its registry name (some decorative bricks have no field in Divine); not found - the fallback. */
    public static Block divine(String name, Block fallback) {
        Block b = DIVINE.get(name);
        if (b == null) {
            Object o = Block.blockRegistry.getObject("divinerpg:" + name);
            b = o instanceof Block && o != Blocks.air ? (Block) o : fallback;
            DIVINE.put(name, b);
        }
        return b;
    }

    /**
     * The arena structure in the Mortum cave: stands on its own foundation down to the ground ({@link ColumnStructure#FOUNDATION}), the space above it is
     * cleared (no stone dome - Mortum is almost all open caves, a dome would hang like an umbrella), over the slopes around it
     * the cave vault descends from the structure (there are no cut passages).
     */
    abstract static class Building extends ColumnStructure {

        static final int TOP = WorldGenNests.MORTUM_TOP, TUNNEL = 12;

        @Override
        protected int metaOf(int code, int meta) {
            int sk = skin(code);
            if (sk != code) return sk == WorldGenNests.GLOW ? TwilightWorld.MORTUM.lampMeta() : meta(sk); // the replaced block has its own meta
            return code == WorldGenNests.GLOW ? TwilightWorld.MORTUM.lampMeta() : meta;
        }

        /** Skin of the structure: replace the material code with a Divine block (each arena has its own palette). */
        int skin(int code) {
            return code;
        }

        /** Foundation - Mortum dirt: the arena stands on a hill, not on a gray pillar. */
        @Override
        public Block foundation() {
            return WorldGenNests.palette(TwilightWorld.MORTUM, foundationCode());
        }

        /** What to fill under the structure with: dirt (stone for the cliff). */
        int foundationCode() {
            return WorldGenNests.DIRT;
        }

        @Override
        protected Block block(int code, int meta) {
            switch (skin(code)) {
                case DDBRICK: return VetheaBlocks.blackKarosBricks;
                case DBRICK: return Blocks.stonebrick;
                case ABRICK: return Blocks.nether_brick;
                case ASTONE: return Blocks.stonebrick;
                case ATILE: return Blocks.nether_brick;
                case SSTONE: return Blocks.obsidian;
                case DLAMP: return Blocks.glowstone;
                case MILK: return Blocks.stonebrick;
                case DARK: return Blocks.obsidian; // Vethea dark everstone looked like bedrock
                case CHECKER: return Blocks.nether_brick;
                case MINI: return Blocks.stonebrick;
                case DIVBRICK: return Blocks.nether_brick;
                case VLAMP: return Blocks.glowstone;
                case MPLANK: return TwilightBlocks.mortumPlanks;
                case NSTAIR: return Blocks.nether_brick_stairs;
                case BRAMBLE: return TwilightBlocks.demonBrambles;
                case EYEPLANT: return TwilightBlocks.eyePlant;
                case GLOWBONE: return TwilightBlocks.purpleGlowbone;
                case BRICK: case CHISEL: case MOSSY: case CRACKED: return Blocks.stonebrick;
                case BONE: case PILLAR: case BONE_CHISEL: return WhiteStone.block(); // milk stone, not quartz (1.1.5)
                case MIRROR: return Blocks.stained_glass;
                case OBSIDIAN: return Blocks.obsidian;
                case SLAB: case SLAB_TOP: return Blocks.stone_slab;
                case QSLAB: return Blocks.stone_slab;
                case FENCE: return Blocks.nether_brick_fence;
                case GRAVEL: return Blocks.gravel;
                case SOUL: return Blocks.soul_sand;
                case NETHER: return Blocks.nether_brick;
                case BARS: return Blocks.iron_bars;
                case NETHERITE: return bricks(Blocks.nether_brick);
                case QUARTZ: case QUARTZ_CHISEL: return WhiteStone.block();
                case PURPLE_GLASS: return Blocks.stained_glass;
                case NSLAB: return Blocks.stone_slab;
                case DARKSTONE: return bricks(Blocks.nether_brick);
                case PURPLE: return bricks(Blocks.obsidian);
                default: return WorldGenNests.palette(TwilightWorld.MORTUM, code);
            }
        }

        /** Meta by code: carved/mossy/cracked brick, black glass, slabs; the white (milk stone, before 1.1.5 quartz) has no variants. */
        static int meta(int code) {
            switch (code) {
                case DDBRICK: case DBRICK: case ABRICK: case ASTONE: case ATILE: case SSTONE: case DLAMP: case MILK: case DARK: case CHECKER: case MINI:
                case DIVBRICK: case VLAMP: case MPLANK: case BRAMBLE: case EYEPLANT: case GLOWBONE: return 0;
                case CHISEL: return 3;
                case MOSSY: return 1;
                case CRACKED: return 2;
                case PILLAR: case BONE_CHISEL: case QUARTZ_CHISEL: return 0;
                case MIRROR: return 15;
                case SLAB: return 5;
                case SLAB_TOP: return 13;
                case QSLAB: return WhiteStone.SLAB; // smooth stone slab instead of quartz
                case PURPLE_GLASS: return 10;
                case NETHERITE: return BRICKS_NETHERITE;
                case DARKSTONE: return BRICKS_DARKSTONE;
                case PURPLE: return BRICKS_PURPLE;
                case NSLAB: return 6;
                default: return 0;
            }
        }

        /** Place the code with its meta. */
        static void set(int[] col, int y, int code) {
            put(col, y, code, meta(code));
        }

        @Override
        protected boolean lit(Block b) {
            return WorldGenNests.isLamp(b) || b.getLightValue() > 0;
        }

        /** Arena altar: the boss crystal is used here (there are no longer boss statues on arenas). */
        static void altar(World w, int cx, int cz, int x0, int z0, int dx, int y, int dz) {
            place(w, cx, cz, x0, z0, dx, y, dz, ModBlocks.arenaAltar, 0);
        }

        /** Whether the column is part of the structure (without passages). */
        abstract boolean footprint(int dx, int dz);

        /** How much air to clear above the floor (higher - as it was). */
        abstract int clear(int dx, int dz);

        /** The structure itself in the column: floor at TOP, everything above. */
        abstract void build(int dx, int dz, int[] col);

        /** Floor: old brick with moss and cracks. */
        static int worn(int dx, int dz) {
            int h = hash(dx, dz) % 9;
            return h == 0 ? MOSSY : h == 1 ? CRACKED : BRICK;
        }

        /** Whether slopes around are needed (not for the cliff: its edge descends to the ground anyway). */
        boolean slopes() {
            return true;
        }

        /**
         * The structure floor at the common arena height (TOP): then the floor layer that the blueprint did not define is filled. At the demon cliff
         * the platform is higher, and at height TOP there is a natural slope and the clearing dome: filling there is not allowed (it laid stone over the void
         * at the foot and buried Lethe).
         */
        boolean floorLayer() {
            return true;
        }

        /** How far the column is beyond the edge of the structure (by its shape); <= 0 - inside. */
        double outside(int dx, int dz) {
            return Math.sqrt(dx * dx + dz * dz) - reach();
        }

        static final int SLOPE = 10;

        /** Smooth noise 0..1 by the column (two scales): the cleared cave around the structure is uneven, not a box of flat planes (1.1.9). */
        static double rough(int dx, int dz, int salt) {
            return MortumSpire.smooth(dx, dz, 7, salt) * 0.6 + MortumSpire.smooth(dx, dz, 3, salt + 11) * 0.4;
        }

        /** How much higher than the even vault the ceiling goes in this column: 0..5 blocks of lumps (1.1.9). */
        static int lump(int dx, int dz) {
            return (int) Math.round(rough(dx, dz, 5) * 5);
        }

        /**
         * The slope distance with a ragged edge: up to 5 blocks farther than the plain shape, so the cut ends earlier in places and the outer
         * border of the cave is not a straight line. Never nearer - the arena place depends on SLOPE (1.1.9). The noise is stretched in contrast:
         * smooth noise stays near the middle and the edge barely wavered.
         */
        static double ragged(int dx, int dz, double out) {
            double r = Math.max(0, Math.min(1, (rough(dx, dz, 3) - 0.5) * 2.2 + 0.5));
            return out + r * 5 * Math.min(1, out / 4);
        }

        /** The vault over the slope at distance o (ragged): it descends from the structure and meets the rising slope. */
        int slopeVault(int dx, int dz, double o) {
            return TOP + dome() - (int) (o * 1.2) + lump(dx, dz) - 1;
        }

        /** Volume decoration over the blueprint (towers, a crystal roof, a tree), or null. */
        Voxels voxels() {
            return null;
        }

        @Override
        protected boolean column(int dx, int dz, int[] col) {
            boolean in = footprint(dx, dz);
            Voxels vx = voxels();
            boolean vox = vx != null && vx.has(dx, dz);
            int env = vx == null ? Integer.MIN_VALUE : vx.envelope(dx, dz);
            int ax = Math.abs(dx), az = Math.abs(dz), far = Math.max(ax, az);
            boolean tunnel = false; // cut passages to the arena did not join with the terrain - there are none
            double out = outside(dx, dz), o = out > 0 ? ragged(dx, dz, out) : out;
            boolean slope = out > 0 && o <= SLOPE && slopes();
            if (!in && !vox && !tunnel && slope) {
                // slope around: a fill down to the ground; above - a slope up and the cave vault descending from the structure (a dome, not
                // a sheer cut): where there is rock above, it overhangs as a vault and meets the slope. Ragged edge and lumpy vault (1.1.9)
                int surface = TOP - 1 - (int) (o * 1.3);
                put(col, surface, WorldGenNests.GRASS, 0); // the fill on top is Mortum grass, as around (it used to be bare dirt)
                put(col, surface - 1, FOUNDATION, 0);
                int dome = Math.max(slopeVault(dx, dz, o), env);
                for (int y = TOP + 1 + (int) (o * 1.5); y <= dome; y++) put(col, y, AIR, 0);
                return true;
            }
            if (!in && !vox && env > TOP) { // beyond the slopes, near a tall decoration: only the air around it
                for (int y = TOP + 1; y <= env; y++) put(col, y, AIR, 0);
                return true;
            }
            if (vox && !in) { // a part of the decoration beyond the plan: on its own pad of Mortum ground
                put(col, TOP - 5, FOUNDATION, 0);
                for (int y = TOP - 4; y < TOP; y++) put(col, y, WorldGenNests.DIRT, 0);
                put(col, TOP, WorldGenNests.GRASS, 0);
                // on the slopes the vault is cleared above the decoration too: before only up to its top, and over the gallery buttresses
                // the rock stood in ribs from the buttress to the ceiling (1.1.9)
                int top = Math.max(TOP + 4, env);
                if (slope) top = Math.max(top, slopeVault(dx, dz, o));
                for (int y = TOP + 1; y <= top; y++) put(col, y, AIR, 0);
                vx.apply(dx, dz, col);
                return true;
            }
            if (!in && !tunnel) return false;
            if (!in) { // passage to the structure: only carve, the floor is dirt with grass
                put(col, TOP - 1, FOUNDATION, 0);
                put(col, TOP, WorldGenNests.GRASS, 0); // grass, as around: no stone paths
                for (int y = TOP + 1; y <= TOP + 4; y++) put(col, y, AIR, 0);
                return true;
            }
            put(col, TOP - 5, FOUNDATION, 0);
            for (int y = TOP - 4; y < TOP; y++) put(col, y, WorldGenNests.DIRT, 0);
            int c = clear(dx, dz);
            // margin above the roof - the start of the vault; lumps in the ceiling, not a flat lid (1.1.9)
            for (int y = TOP + 1; y <= Math.max(TOP + c + (slopes() ? 4 + lump(dx, dz) : 0), env); y++) put(col, y, AIR, 0);
            build(dx, dz, col);
            if (vox) vx.apply(dx, dz, col);
            // the floor layer that the structure did not define (under walls and stands): there was a cave - fill it, otherwise the brick hangs over
            // the void (Bone Pit); dirt or grass stays as it was
            if (floorLayer() && col[TOP * 2] == KEEP) put(col, TOP, FOUNDATION, 0);
            return true;
        }

        /** Height of the vault above the floor at the edge of the structure (farther along the slope it descends). */
        int dome() {
            return clear(0, 0) + 4;
        }

        /** How far from the center the structure reaches (for passages). */
        abstract int reach();
    }
}
