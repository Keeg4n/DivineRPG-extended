package com.divinerpgextended.asm.hooks;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagList;

import com.divinerpgextended.asm.VetheaSwapTransformer;
import com.divinerpgextended.compat.DivineFeatures;
import com.divinerpgextended.core.Config;

/**
 * The inventory swap of DivineRPG's Nightmare Bed and Vethea portal where the temporary bridge {@link VetheaSwapTransformer} patched them.
 * <ul>
 * <li>{@link #write}, {@link #read}, {@link #clear} - DivineRPG 1.4.1.5, which has no setting for the swap: the add-on decides. While its
 * Vethea nightmare is on ({@link Config#vetheaNightmare}) the inventory is not saved into DivineRPG's copy, not cleared and not loaded
 * from the other copy - the player keeps it. With the nightmare off, DivineRPG swaps as it always did.</li>
 * <li>{@link #writeIfSet}, {@link #readIfSet}, {@link #clearIfSet} - the portal of the admin's build of 1.4.2.3, which has the setting
 * but reads it only at the bed: DivineRPG's own setting decides, as at the bed (read from its config file, {@link DivineFeatures}). A swap
 * at one end only leaves the player with the other world's inventory, and the next swap overwrites the stored copy with it.</li>
 * </ul>
 */
public final class VetheaSwapHooks {

    private VetheaSwapHooks() {}

    public static NBTTagList write(InventoryPlayer inv, NBTTagList list) {
        return Config.vetheaNightmare ? list : inv.writeToNBT(list);
    }

    public static void read(InventoryPlayer inv, NBTTagList list) {
        if (!Config.vetheaNightmare) inv.readFromNBT(list);
    }

    public static int clear(InventoryPlayer inv, Item item, int meta) {
        return Config.vetheaNightmare ? 0 : inv.clearInventory(item, meta);
    }

    public static NBTTagList writeIfSet(InventoryPlayer inv, NBTTagList list) {
        return DivineFeatures.vetheaSwapOn() ? inv.writeToNBT(list) : list;
    }

    public static void readIfSet(InventoryPlayer inv, NBTTagList list) {
        if (DivineFeatures.vetheaSwapOn()) inv.readFromNBT(list);
    }

    public static int clearIfSet(InventoryPlayer inv, Item item, int meta) {
        return DivineFeatures.vetheaSwapOn() ? inv.clearInventory(item, meta) : 0;
    }
}
