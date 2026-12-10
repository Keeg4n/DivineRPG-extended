package com.divinerpgextended.core;

import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

/** MerchantRecipeList is a raw ArrayList in Minecraft 1.7.10: the one unchecked add and set of a trade. */
public final class Trades {

    private Trades() {}

    @SuppressWarnings("unchecked")
    public static void add(MerchantRecipeList list, MerchantRecipe trade) {
        list.add(trade);
    }

    @SuppressWarnings("unchecked")
    public static void set(MerchantRecipeList list, int index, MerchantRecipe trade) {
        list.set(index, trade);
    }
}
