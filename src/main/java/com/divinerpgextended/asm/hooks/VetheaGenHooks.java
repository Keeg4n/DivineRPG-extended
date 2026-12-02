package com.divinerpgextended.asm.hooks;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.divinerpgextended.asm.VetheaGenTransformer;

/**
 * World block calls of Vethea's decorations while the temporary bridge {@link VetheaGenTransformer} is on: a block in a chunk that does
 * not exist yet is not placed and reads as air (otherwise the chunk is created and populated, and so on in a chain), blocks are placed
 * without notifying neighbours (flag 2: still sent to the client, light is recomputed). The same as VetheaGen of the fix ace44995b in
 * DivineRPG's redserver-fixes.
 */
public final class VetheaGenHooks {

    private VetheaGenHooks() {}

    private static boolean exists(World w, int x, int z) {
        return w.getChunkProvider().chunkExists(x >> 4, z >> 4);
    }

    public static boolean set(World w, int x, int y, int z, Block b) {
        return set(w, x, y, z, b, 0, 3);
    }

    public static boolean set(World w, int x, int y, int z, Block b, int meta, int flags) {
        return exists(w, x, z) && w.setBlock(x, y, z, b, meta, flags & ~1);
    }

    public static Block get(World w, int x, int y, int z) {
        return exists(w, x, z) ? w.getBlock(x, y, z) : Blocks.air;
    }

    public static boolean air(World w, int x, int y, int z) {
        return !exists(w, x, z) || w.isAirBlock(x, y, z);
    }

    public static int meta(World w, int x, int y, int z) {
        return exists(w, x, z) ? w.getBlockMetadata(x, y, z) : 0;
    }
}
