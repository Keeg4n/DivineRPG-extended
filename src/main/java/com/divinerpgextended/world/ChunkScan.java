package com.divinerpgextended.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkEvent;

import com.divinerpgextended.block.BlockDreamWater;
import com.divinerpgextended.block.BlockSkyRail;
import com.divinerpgextended.block.DreamWaterWorlds;
import com.divinerpgextended.boss.TorchWards;

/**
 * What the add-on looks for in a chunk when it loads, in one pass over its blocks: torches ({@link TorchWards} keeps them per chunk),
 * Apalachia rails ({@link BlockSkyRail.Adopt} gives the ones from before 0.99.13 a shape) and Dream Water ({@link DreamWaterWorlds}). The
 * pass reads the block id arrays of each section against a table of the ids it looks for, instead of asking the registry for every block.
 * <p>
 * A chunk with nothing left to find is saved with the {@link #SETTLED} mark. In a world where no torch works (the End, other mods'
 * worlds) a chunk with the mark is not scanned again. A chunk saved without it - by an older version, one that still holds a rail
 * without a tile entity, or one with Dream Water outside Vethea - is scanned on its next load, so old worlds are still migrated and
 * every world with Dream Water is known again after a restart.
 */
public final class ChunkScan {

    /** Chunk NBT (in Level): nothing to migrate in this chunk. */
    public static final String SETTLED = "dreSettled";
    static final byte TORCH = 1, RAIL = 2, DREAM = 3;

    /** Chunks loaded without the mark, or with something still to migrate: saved without the mark. Server thread. */
    private static final Set<Chunk> UNSETTLED = Collections.newSetFromMap(new WeakHashMap<Chunk, Boolean>());

    private static Table table;

    private ChunkScan() {}

    static byte kindOf(Block b) {
        if (TorchWards.isTorch(b)) return TORCH;
        if (b instanceof BlockSkyRail) return RAIL;
        if (b instanceof BlockDreamWater) return DREAM;
        return 0;
    }

    /** Kind by block id (0 - not looked for); rebuilt if the ids of the blocks it was built for change (another world's id map). */
    private static final class Table {

        final byte[] kind = new byte[4096];
        final Block[] blocks;
        final int[] ids;
        /** Some id is below 256: sections without the high id nibbles have to be read too. */
        final boolean low;

        Table() {
            List<Block> found = new ArrayList<Block>();
            for (Object o : Block.blockRegistry) {
                if (!(o instanceof Block)) continue;
                byte k = kindOf((Block) o);
                int id = Block.getIdFromBlock((Block) o);
                if (k == 0 || id < 0 || id >= kind.length) continue;
                kind[id] = k;
                found.add((Block) o);
            }
            blocks = found.toArray(new Block[found.size()]);
            ids = new int[blocks.length];
            boolean lo = false;
            for (int i = 0; i < blocks.length; i++) {
                ids[i] = Block.getIdFromBlock(blocks[i]);
                lo |= ids[i] < 256;
            }
            low = lo;
        }

        boolean valid() {
            for (int i = 0; i < blocks.length; i++) if (Block.getIdFromBlock(blocks[i]) != ids[i]) return false;
            return true;
        }
    }

    private static Table table() {
        Table t = table;
        if (t == null || !t.valid()) table = t = new Table();
        return t;
    }

    /** The chunk is read from disk: without the mark it may hold something to migrate. */
    public static void onData(ChunkDataEvent.Load e) {
        if (e.world.isRemote) return;
        if (!e.getData().getCompoundTag("Level").getBoolean(SETTLED)) UNSETTLED.add(e.getChunk());
    }

    /** Something to find again appeared in a loaded chunk (Dream Water outside Vethea): it is saved without the mark. */
    public static void unsettle(Chunk c) {
        UNSETTLED.add(c);
    }

    public static void onSave(ChunkDataEvent.Save e) {
        if (e.world.isRemote || UNSETTLED.contains(e.getChunk())) return;
        e.getData().getCompoundTag("Level").setBoolean(SETTLED, true);
    }

    public static void onLoad(ChunkEvent.Load e) {
        World w = e.world;
        if (w.isRemote) return;
        Chunk c = e.getChunk();
        boolean torches = TorchWards.works(w);
        if (!torches && !UNSETTLED.contains(c)) {
            TorchWards.loaded(w, c.xPosition, c.zPosition, null);
            BlockSkyRail.Adopt.shapeless(w, c);
            return;
        }
        Table t = table();
        Set<Long> found = null;
        boolean again = false, dream = false;
        int bx = c.xPosition << 4, bz = c.zPosition << 4;
        for (ExtendedBlockStorage s : c.getBlockStorageArray()) {
            if (s == null || s.isEmpty()) continue;
            NibbleArray msb = s.getBlockMSBArray();
            if (msb == null && !t.low) continue; // all the ids looked for are above 255, and this section has none of those
            byte[] lo = s.getBlockLSBArray(), hi = msb == null ? null : msb.data;
            int y0 = s.getYLocation();
            for (int ly = 0; ly < 16; ly++) for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
                int i = ly << 8 | lz << 4 | lx, id = lo[i] & 255;
                if (hi != null) id |= (hi[i >> 1] >> ((i & 1) << 2) & 15) << 8; // the same nibble as NibbleArray.get(lx, ly, lz)
                byte k = t.kind[id];
                if (k == TORCH) {
                    if (!torches) continue;
                    if (found == null) found = new HashSet<Long>();
                    found.add(TorchWards.key(bx + lx, y0 + ly, bz + lz));
                } else if (k == RAIL) {
                    again |= BlockSkyRail.Adopt.found(w, c, lx, y0 + ly, lz);
                } else if (k == DREAM) {
                    dream = true;
                }
            }
        }
        TorchWards.loaded(w, c.xPosition, c.zPosition, found);
        if (dream && w.provider.dimensionId != net.divinerpg.utils.config.ConfigurationHelper.vethea) {
            DreamWaterWorlds.mark(w);
            again = true;
        }
        if (again) UNSETTLED.add(c);
        else UNSETTLED.remove(c);
    }
}
