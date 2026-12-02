package com.divinerpgextended.asm.hooks;

import com.divinerpgextended.asm.FurnaceTransformer;

/**
 * Side rules of DivineRPG's "infinite" furnaces (slot 0 - input, slot 1 - result), called from TileEntityInfiniteFurnace while the
 * temporary bridge {@link FurnaceTransformer} is on: from the top and the sides items go into the input, from below the result comes
 * out. The same rules as the fix f853450ea in DivineRPG's redserver-fixes.
 */
public final class FurnaceHooks {

    private static final int[] INPUT = { 0 }, OUTPUT = { 1 };

    private FurnaceHooks() {}

    /** The slots reachable from a side (0 - bottom, 1 - top, 2-5 - the sides). */
    public static int[] slots(int side) {
        return side == 0 ? OUTPUT : INPUT;
    }

    /** Only the result can be taken out. */
    public static boolean canExtract(int slot) {
        return slot == 1;
    }
}
