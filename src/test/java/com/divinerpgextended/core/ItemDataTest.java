package com.divinerpgextended.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.Test;

/** "No tag" and "a tag of defaults" are different stacks: only setters may create a tag. */
public class ItemDataTest {

    /** A stack of no item: ItemData only touches the tag, and real items need the game's registries. */
    private static ItemStack stack() {
        return new ItemStack((Item) null, 1, 0);
    }

    @Test
    public void gettersNeverCreateATag() {
        ItemStack s = stack();
        assertEquals(5, ItemData.getInt(s, "k", 5));
        assertTrue(ItemData.getBoolean(s, "k", true));
        assertEquals(7L, ItemData.getLong(s, "k", 7L));
        assertNull(ItemData.getString(s, "k", null));
        assertNull(ItemData.getCompound(s, "k"));
        assertNull(ItemData.getList(s, "k", 10));
        assertFalse(ItemData.has(s, "k"));
        ItemData.remove(s, "k");
        ItemData.strip(s, "k");
        assertFalse(s.hasTagCompound());
        assertEquals(0, ItemData.getInt(null, "k", 0));
        assertFalse(ItemData.has(null, "k"));
    }

    @Test
    public void missingKeyInATagGivesTheDefault() {
        ItemStack s = stack();
        s.setTagCompound(new NBTTagCompound());
        assertEquals(3, ItemData.getInt(s, "k", 3));
        assertEquals("d", ItemData.getString(s, "k", "d"));
        assertTrue(s.getTagCompound().hasNoTags());
    }

    /** Same NBT types as the hand-written code: int 3, long 4, string 8, compound 10, boolean as a byte 1. */
    @Test
    public void settersCreateTheTagAndKeepTypes() {
        ItemStack s = stack();
        ItemData.setInt(s, "i", 4);
        ItemData.setLong(s, "l", 9L);
        ItemData.setBoolean(s, "b", true);
        ItemData.setString(s, "s", "x");
        NBTTagCompound c = new NBTTagCompound();
        ItemData.setCompound(s, "c", c);
        NBTTagCompound t = s.getTagCompound();
        assertEquals(3, t.getTag("i").getId());
        assertEquals(4, t.getTag("l").getId());
        assertEquals(1, t.getTag("b").getId());
        assertEquals(8, t.getTag("s").getId());
        assertEquals(10, t.getTag("c").getId());
        assertEquals(4, ItemData.getInt(s, "i", 0));
        assertEquals(9L, ItemData.getLong(s, "l", 0L));
        assertTrue(ItemData.getBoolean(s, "b", false));
        assertEquals("x", ItemData.getString(s, "s", null));
        assertSame(c, ItemData.getCompound(s, "c"));
        assertSame(t, ItemData.tag(s));
    }

    @Test
    public void listIsTheStacksOwn() {
        ItemStack s = stack();
        NBTTagList l = new NBTTagList();
        l.appendTag(new NBTTagCompound());
        ItemData.tag(s).setTag("l", l);
        assertSame(l, ItemData.getList(s, "l", 10));
    }

    @Test
    public void stripDropsAnEmptyTagOnly() {
        ItemStack s = stack();
        ItemData.setInt(s, "a", 1);
        ItemData.setInt(s, "b", 2);
        ItemData.strip(s, "a");
        assertTrue(s.hasTagCompound());
        assertFalse(ItemData.has(s, "a"));
        ItemData.strip(s, "b", "c");
        assertFalse(s.hasTagCompound());
        ItemData.setInt(s, "a", 1);
        ItemData.remove(s, "a");
        assertTrue(s.hasTagCompound()); // remove keeps an emptied tag, as the code it replaces did
    }
}
