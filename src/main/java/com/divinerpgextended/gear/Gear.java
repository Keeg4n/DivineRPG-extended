package com.divinerpgextended.gear;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * What a player wears. Armor slots of the player go boots first (0 boots, 1 leggings, 2 chestplate, 3 helmet), the pieces of a
 * {@link DivineSet} go helmet first: the conversion is only here.
 */
public final class Gear {

    private Gear() {}

    /** The item worn as this piece of a set (0 helmet, 1 chestplate, 2 leggings, 3 boots), null - nothing. */
    public static Item worn(EntityPlayer p, int piece) {
        ItemStack s = p.getCurrentArmor(3 - piece);
        return s == null ? null : s.getItem();
    }

    /** The full set: each piece belongs to the set (colors of a colored set may be mixed; a Vethea set - with its helmet, not mask or hood). */
    public static boolean wears(EntityPlayer p, DivineSet set) {
        for (int piece = 0; piece < 4; piece++) if (!set.fits(piece, worn(p, piece))) return false;
        return true;
    }

    /** The set without its head: chestplate, leggings and boots (Vethea sets, where the head decides what they protect against). */
    public static boolean wearsBody(EntityPlayer p, DivineSet set) {
        for (int piece = 1; piece < 4; piece++) if (!set.fits(piece, worn(p, piece))) return false;
        return true;
    }

    /** Which head of the set is worn ({@link DivineSet#headOf}: Vethea 0 helmet, 1 mask, 2 hood), -1 - none of them. */
    public static int head(EntityPlayer p, DivineSet set) {
        return set.headOf(worn(p, 0));
    }
}
