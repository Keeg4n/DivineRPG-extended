package com.divinerpgextended.world;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class CrabPendingTest {

    @Test
    public void waitingSitesReadBack() {
        WorldGenLairs.Pending p = new WorldGenLairs.Pending("test");
        p.list.add(new int[] { 8, -24 });
        p.list.add(new int[] { -29999992, 29999992 });
        NBTTagCompound tag = new NBTTagCompound();
        p.writeToNBT(tag);
        WorldGenLairs.Pending back = new WorldGenLairs.Pending("test");
        back.readFromNBT(tag);
        assertEquals(2, back.list.size());
        assertArrayEquals(new int[] { 8, -24 }, back.list.get(0));
        assertArrayEquals(new int[] { -29999992, 29999992 }, back.list.get(1));
    }

    /**
     * Site (8, 8) - the center of chunk (0, 0). The lair reads x -27 .. 154 (entrances 8 - 24 .. 8 + 23, the seabed up to 123 east of one,
     * the burrow walls 11 west of one) and z -60 .. 77; the chunks whose population reaches x -27 and z -60 start 8 blocks further.
     */
    @Test
    public void areaHoldsWhatTheLairTouchesAndItsPopulators() {
        assertArrayEquals(new int[] { -3, 9, -5, 4 }, WorldGenLairs.area(8, 8));
        assertArrayEquals(new int[] { -3 + 100, 9 + 100, -5 - 40, 4 - 40 }, WorldGenLairs.area(8 + 1600, 8 - 640));
    }
}
