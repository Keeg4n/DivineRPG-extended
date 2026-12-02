package com.divinerpgextended.core;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * The one way into a player's persisted data: the compound Forge keeps under {@link EntityPlayer#PERSISTED_NBT_TAG} in the entity
 * data (saved as "ForgeData") and copies to the new player entity on respawn (EntityPlayer.clonePlayer), so it survives death. Plain
 * entity data does not. Each key belongs to the feature that owns the data (BossProgress.KEY, Accessories.TAG ...); this class only
 * hands out the compound.
 */
public final class PlayerData {

    /** Where Entity saves getEntityData() in a player file (playerdata/&lt;uuid&gt;.dat). */
    static final String FORGE_DATA = "ForgeData";

    private PlayerData() {}

    /** The persisted compound, created and attached when the player has none yet: for writes and for reads alike. */
    public static NBTTagCompound get(EntityPlayer p) {
        return get(p.getEntityData());
    }

    /**
     * The persisted compound for a read that must not add it: the player's own one, or a detached empty one when there is none (writes
     * to that one are lost). Hooks that run often read through this, so a player without data keeps a save without the tag.
     */
    public static NBTTagCompound peek(EntityPlayer p) {
        return peek(p.getEntityData());
    }

    /** The persisted compound in a saved player file (its root compound), detached and empty when missing. Read only. */
    public static NBTTagCompound ofSave(NBTTagCompound root) {
        return peek(root.getCompoundTag(FORGE_DATA));
    }

    static NBTTagCompound get(NBTTagCompound entityData) {
        if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    static NBTTagCompound peek(NBTTagCompound entityData) {
        return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }
}
