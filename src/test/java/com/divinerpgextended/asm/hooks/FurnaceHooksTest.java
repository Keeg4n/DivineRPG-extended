package com.divinerpgextended.asm.hooks;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FurnaceHooksTest {

    @Test
    public void bottomExtractsResultOtherSidesFeedInput() {
        assertArrayEquals(new int[] { 1 }, FurnaceHooks.slots(0));
        for (int side = 1; side <= 5; side++) assertArrayEquals("side " + side, new int[] { 0 }, FurnaceHooks.slots(side));
    }

    @Test
    public void onlyTheResultCanBeTakenOut() {
        assertTrue(FurnaceHooks.canExtract(1));
        assertFalse(FurnaceHooks.canExtract(0));
    }
}
