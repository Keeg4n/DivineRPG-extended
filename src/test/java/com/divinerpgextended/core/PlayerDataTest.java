package com.divinerpgextended.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

/** PlayerData works on the entity data the way the add-on did by hand: same tag name, created only by get. */
public class PlayerDataTest {

    /** The name is in every player file: Forge's, never ours to change. */
    @Test
    public void tagNames() {
        assertEquals("PlayerPersisted", EntityPlayer.PERSISTED_NBT_TAG);
        assertEquals("ForgeData", PlayerData.FORGE_DATA);
    }

    @Test
    public void getCreatesOnceAndKeeps() {
        NBTTagCompound data = new NBTTagCompound();
        NBTTagCompound ps = PlayerData.get(data);
        assertTrue(data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10));
        ps.setInteger("k", 7);
        assertSame(ps, PlayerData.get(data));
        assertEquals(7, data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getInteger("k"));
    }

    @Test
    public void getKeepsExisting() {
        NBTTagCompound data = new NBTTagCompound(), ps = new NBTTagCompound();
        ps.setLong("k", 5L);
        data.setTag(EntityPlayer.PERSISTED_NBT_TAG, ps);
        assertSame(ps, PlayerData.get(data));
        assertSame(ps, PlayerData.peek(data));
    }

    @Test
    public void peekNeverAdds() {
        NBTTagCompound data = new NBTTagCompound();
        NBTTagCompound ps = PlayerData.peek(data);
        assertTrue(ps.hasNoTags());
        ps.setInteger("k", 1); // detached: lost
        assertFalse(data.hasKey(EntityPlayer.PERSISTED_NBT_TAG));
        assertTrue(data.hasNoTags());
    }

    @Test
    public void ofSaveReadsForgeData() {
        NBTTagCompound root = new NBTTagCompound(), forge = new NBTTagCompound(), ps = new NBTTagCompound();
        ps.setInteger("divinerpgextended_bosses", 3);
        forge.setTag(EntityPlayer.PERSISTED_NBT_TAG, ps);
        root.setTag("ForgeData", forge);
        assertEquals(3, PlayerData.ofSave(root).getInteger("divinerpgextended_bosses"));
        NBTTagCompound empty = new NBTTagCompound();
        assertTrue(PlayerData.ofSave(empty).hasNoTags());
        assertTrue(empty.hasNoTags());
    }
}
