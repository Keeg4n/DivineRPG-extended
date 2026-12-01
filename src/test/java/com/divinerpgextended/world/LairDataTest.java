package com.divinerpgextended.world;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class LairDataTest {

    @Test
    public void nearCountsOnlyItsTypeAndDoesNotOverflowFarAway() {
        LairData d = new LairData(LairData.NAME);
        d.add(LairData.THRONE, 1000, 70, -2000);
        assertTrue(d.near(LairData.THRONE, 1000 + 30, -2000 - 40, 50)); // exactly 50 away
        assertFalse(d.near(LairData.THRONE, 1000 + 30, -2000 - 41, 50));
        assertFalse(d.near(LairData.TOMB, 1000, -2000, 50));
        // squares of distances beyond the int range
        assertFalse(d.near(LairData.THRONE, -29000000, 29000000, 1000));
        assertTrue(d.near(LairData.THRONE, -29000000, 29000000, 45000000));
    }

    @Test
    public void failedSitesAreKeptApartFromBuiltOnes() {
        LairData d = new LairData(LairData.NAME);
        d.fail(LairData.TOMB, 10, 10);
        assertFalse(d.near(LairData.TOMB, 10, 10, 5));
        assertTrue(d.near(LairData.TOMB + LairData.FAILED, 10, 10, 5));
        assertNull(d.nearest(LairData.TOMB, 0, 0));
    }

    @Test
    public void nearestOfTheType() {
        LairData d = new LairData(LairData.NAME);
        d.add(LairData.SNOW, 500, 60, 500);
        d.add(LairData.SNOW, -100, 61, 50);
        d.add(LairData.CARCINUS, 0, 40, 0);
        assertArrayEquals(new int[] { LairData.SNOW, -100, 61, 50 }, d.nearest(LairData.SNOW, 0, 0));
        assertEquals(2, d.all(LairData.SNOW).size());
    }

    @Test
    public void savedLairsReadBack() {
        LairData d = new LairData(LairData.NAME);
        d.add(LairData.CARCINUS, -5, 30, 7);
        d.fail(LairData.THRONE, 900, -900);
        NBTTagCompound tag = new NBTTagCompound();
        d.writeToNBT(tag);
        LairData back = new LairData(LairData.NAME);
        back.readFromNBT(tag);
        assertArrayEquals(new int[] { LairData.CARCINUS, -5, 30, 7 }, back.nearest(LairData.CARCINUS, 0, 0));
        assertArrayEquals(new int[] { LairData.THRONE + LairData.FAILED, 900, 0, -900 }, back.nearest(LairData.THRONE + LairData.FAILED, 0, 0));
    }
}
