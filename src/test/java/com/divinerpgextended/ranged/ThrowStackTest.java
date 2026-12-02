package com.divinerpgextended.ranged;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.junit.Test;

/** Gathered throwing stacks without DivineRPG's stack limit hook: they never merge, and the client's throw shows what the server's gives. */
public class ThrowStackTest {

    /** A stack of no item: ThrowStack keeps its number in the tag, real items need the game's registries. */
    private static ItemStack stack(int n) {
        ItemStack s = new ItemStack((Item) null, 1, 0);
        ThrowStack.setTotal(s, n);
        return s;
    }

    @Test
    public void twoGatheredStacksOfTheSameNumberNeverHaveEqualData() {
        ItemStack a = stack(100), b = stack(100);
        assertEquals(100, ThrowStack.total(a));
        assertEquals(1, a.stackSize);
        assertFalse(ItemStack.areItemStackTagsEqual(a, b));
    }

    @Test
    public void aStackOfOneIsOrdinaryAgain() {
        ItemStack s = stack(2);
        ThrowStack.consume(s);
        assertEquals(1, s.stackSize);
        assertFalse(s.hasTagCompound() && !s.getTagCompound().hasNoTags());
    }

    /** Client: its prediction, then Divine's client throw (one item off the stack); server: the add-on's throw. */
    @Test
    public void theClientThrowShowsTheServerThrow() {
        for (int n = 2; n <= 6; n++) {
            ItemStack server = stack(n), client = server.copy();
            ThrowStack.consume(server);
            ThrowStack.predict(client);
            client.stackSize--;
            assertEquals(ThrowStack.total(server), ThrowStack.total(client));
            assertEquals(server.stackSize, client.stackSize);
            assertEquals(ThrowStack.count(server), ThrowStack.count(client));
        }
    }
}
