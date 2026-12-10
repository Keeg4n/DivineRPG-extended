package com.divinerpgextended.asm.hooks;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagList;

import com.divinerpgextended.asm.VetheaSwapTransformer;
import com.divinerpgextended.core.Config;

/**
 * The inventory swap of DivineRPG's Nightmare Bed and Vethea portal while the temporary bridge {@link VetheaSwapTransformer} is on:
 * while the add-on's Vethea nightmare is on ({@link Config#vetheaNightmare}) the inventory is not saved into DivineRPG's copy, not
 * cleared and not loaded from the other copy - the player keeps it. With the nightmare off, DivineRPG swaps as it always did.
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
}
