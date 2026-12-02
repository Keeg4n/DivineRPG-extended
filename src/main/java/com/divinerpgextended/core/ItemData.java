package com.divinerpgextended.core;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * The one way into an item stack's own NBT, in the spirit of Botania's ItemNBTHelper. To Minecraft a stack without a tag and a stack
 * with a tag of defaults are different (they do not stack, ItemStack.areItemStackTagsEqual), and NEI and tooltips tell them apart too.
 * So getters never create a tag: a missing stack, tag or key gives the default. Setters create the tag when the stack has none;
 * {@link #remove} never does, and {@link #strip} drops a tag it leaves empty.
 */
public final class ItemData {

    private ItemData() {}

    /** The stack's tag, created and attached when it has none: for writes only. */
    public static NBTTagCompound tag(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return s.getTagCompound();
    }

    /** The stack (may be null) has a tag that holds this key. */
    public static boolean has(ItemStack s, String key) {
        return s != null && s.hasTagCompound() && s.getTagCompound().hasKey(key);
    }

    public static int getInt(ItemStack s, String key, int def) {
        return has(s, key) ? s.getTagCompound().getInteger(key) : def;
    }

    public static boolean getBoolean(ItemStack s, String key, boolean def) {
        return has(s, key) ? s.getTagCompound().getBoolean(key) : def;
    }

    public static long getLong(ItemStack s, String key, long def) {
        return has(s, key) ? s.getTagCompound().getLong(key) : def;
    }

    public static String getString(ItemStack s, String key, String def) {
        return has(s, key) ? s.getTagCompound().getString(key) : def;
    }

    /** The stack's own compound under this key (writes to it change the stack), or null. */
    public static NBTTagCompound getCompound(ItemStack s, String key) {
        return has(s, key) ? s.getTagCompound().getCompoundTag(key) : null;
    }

    /** The stack's own list under this key, of elements of this NBT type (10 - compounds), or null. */
    public static NBTTagList getList(ItemStack s, String key, int type) {
        return has(s, key) ? s.getTagCompound().getTagList(key, type) : null;
    }

    public static void setInt(ItemStack s, String key, int v) {
        tag(s).setInteger(key, v);
    }

    public static void setBoolean(ItemStack s, String key, boolean v) {
        tag(s).setBoolean(key, v);
    }

    public static void setLong(ItemStack s, String key, long v) {
        tag(s).setLong(key, v);
    }

    public static void setString(ItemStack s, String key, String v) {
        tag(s).setString(key, v);
    }

    public static void setCompound(ItemStack s, String key, NBTTagCompound v) {
        tag(s).setTag(key, v);
    }

    /** Removes the key; a stack without a tag stays without one. */
    public static void remove(ItemStack s, String key) {
        if (s.hasTagCompound()) s.getTagCompound().removeTag(key);
    }

    /** Removes the keys and drops the tag if nothing is left in it, so the stack stacks with plain ones again. Never creates a tag. */
    public static void strip(ItemStack s, String... keys) {
        if (!s.hasTagCompound()) return;
        for (String k : keys) s.getTagCompound().removeTag(k);
        if (s.getTagCompound().hasNoTags()) s.setTagCompound(null);
    }
}
