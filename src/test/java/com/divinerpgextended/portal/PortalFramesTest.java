package com.divinerpgextended.portal;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class PortalFramesTest {

    private static final int[][] SPOTS = { { 0, 1, 0 }, { -1, 64, -1 }, { 29999999, 255, -29999999 }, { -30000000, 4, 12 }, { 5, 255, -3 } };

    @Test
    public void keysOfNeighborsAndNegativeCoordinatesDiffer() {
        Set<Long> keys = new HashSet<Long>();
        for (int x = -2; x <= 2; x++) for (int y = 0; y <= 2; y++) for (int z = -2; z <= 2; z++) keys.add(PortalFrames.key(x, y, z));
        assertEquals(5 * 3 * 5, keys.size());
    }

    /** Frames are saved as two int arrays (high and low halves of the keys): negative halves must come back whole. */
    @Test
    public void savedFramesReadBack() {
        int[] hi = new int[SPOTS.length], lo = new int[SPOTS.length];
        for (int i = 0; i < SPOTS.length; i++) {
            long k = PortalFrames.key(SPOTS[i][0], SPOTS[i][1], SPOTS[i][2]);
            hi[i] = (int) (k >>> 32);
            lo[i] = (int) k;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setIntArray("hi", hi);
        tag.setIntArray("lo", lo);
        PortalFrames f = new PortalFrames(PortalFrames.NAME);
        f.readFromNBT(tag);
        for (int[] s : SPOTS) {
            assertTrue(s[0] + "," + s[1] + "," + s[2], f.has(s[0], s[1], s[2]));
            assertFalse(f.has(s[0] + 1, s[1], s[2]));
            assertFalse(f.has(s[0], s[1], s[2] - 1));
        }
        NBTTagCompound again = new NBTTagCompound();
        f.writeToNBT(again);
        PortalFrames back = new PortalFrames(PortalFrames.NAME);
        back.readFromNBT(again);
        for (int[] s : SPOTS) assertTrue(back.has(s[0], s[1], s[2]));
        assertEquals(SPOTS.length, again.getIntArray("hi").length);
        assertArrayEquals(new int[0], new NBTTagCompound().getIntArray("hi"));
    }
}
