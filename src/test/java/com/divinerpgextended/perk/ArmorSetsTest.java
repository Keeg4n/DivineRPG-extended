package com.divinerpgextended.perk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

import com.divinerpgextended.gear.DivineSet;

public class ArmorSetsTest {

    private static final double EPS = 1e-9;

    /** Divine's Vethea numbers belong to the Vethea sets from the weakest, as DivineSet lists them. */
    @Test
    public void vetheanFollowsDivineSetVethea() {
        assertEquals(DivineSet.VETHEA.length, ArmorSets.Vethean.values().length);
        for (int i = 0; i < DivineSet.VETHEA.length; i++) assertSame(DivineSet.VETHEA[i], ArmorSets.Vethean.values()[i].set);
    }

    /** Divine's EventArmorFullSet.onJump: the hood of Glistening, Demonized and Tormented adds 0.2, 0.3, 0.4; Degraded and Finished none. */
    @Test
    public void hoodJumpsAreDivines() {
        double[] divine = { 0, 0, 0.2, 0.3, 0.4 };
        for (int i = 0; i < divine.length; i++) assertEquals(divine[i], ArmorSets.Vethean.values()[i].hoodJump, EPS);
    }

    /** The Divine set +0.2; the Skythern set +0.5 only where it does not float (the nightmare); a hooded Vethea set its hood jump. */
    @Test
    public void jumpBoosts() {
        assertEquals(0, ArmorSets.jumpBoost(false, false, false, null), EPS);
        assertEquals(0.2, ArmorSets.jumpBoost(true, false, false, null), EPS);
        assertEquals(0, ArmorSets.jumpBoost(false, true, true, null), EPS);
        assertEquals(0.5, ArmorSets.jumpBoost(false, true, false, null), EPS);
        assertEquals(0.4, ArmorSets.jumpBoost(false, false, false, ArmorSets.Vethean.TORMENTED), EPS);
        assertEquals(0, ArmorSets.jumpBoost(false, false, false, ArmorSets.Vethean.FINISHED), EPS);
    }

    /** A stack of no item: real items need the game's registries. */
    private static ItemStack stack(int size, int meta) {
        return new ItemStack((Item) null, size, meta);
    }

    /** The Eden set: three more copies of the first drop, each its own stack; other drops stay as they are. */
    @Test
    public void edenAddsThreeCopiesOfTheFirstDrop() {
        List<ItemStack> drops = new ArrayList<ItemStack>();
        ItemStack first = stack(2, 5), other = stack(1, 7);
        drops.add(first);
        drops.add(other);
        assertTrue(ArmorSets.edenDrops(drops));
        assertEquals(2 + ArmorSets.EDEN_ORE_EXTRA, drops.size());
        assertSame(first, drops.get(0));
        assertSame(other, drops.get(1));
        assertFalse(ItemStack.areItemStacksEqual(first, stack(2, 7))); // the comparison sees the metadata
        for (int i = 2; i < drops.size(); i++) {
            assertNotSame(first, drops.get(i));
            assertTrue(ItemStack.areItemStacksEqual(first, drops.get(i)));
        }
    }

    /** No drop (Divine would fail on it): nothing is added. */
    @Test
    public void edenWithoutDropsAddsNothing() {
        List<ItemStack> drops = new ArrayList<ItemStack>();
        assertFalse(ArmorSets.edenDrops(drops));
        assertTrue(drops.isEmpty());
        drops.add(null);
        assertFalse(ArmorSets.edenDrops(drops));
        assertEquals(1, drops.size());
    }
}
