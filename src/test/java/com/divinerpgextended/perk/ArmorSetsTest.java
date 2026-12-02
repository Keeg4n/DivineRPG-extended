package com.divinerpgextended.perk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import com.divinerpgextended.gear.DivineSet;

public class ArmorSetsTest {

    /** Divine's Vethea numbers belong to the Vethea sets from the weakest, as DivineSet lists them. */
    @Test
    public void vetheanFollowsDivineSetVethea() {
        assertEquals(DivineSet.VETHEA.length, ArmorSets.Vethean.values().length);
        for (int i = 0; i < DivineSet.VETHEA.length; i++) assertSame(DivineSet.VETHEA[i], ArmorSets.Vethean.values()[i].set);
    }
}
