package com.divinerpgextended.magic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.divinerpg.entities.arcana.EntityDatticon;
import net.divinerpg.entities.arcana.EntityVatticus;
import net.divinerpg.entities.base.EntityDivineRPGVillager;
import net.divinerpg.entities.base.InfiniteTrade;
import net.divinerpg.utils.items.ArcanaItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.common.ChestGenHooks;

import com.divinerpgextended.arcana.FurnaceRoles;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.Trinket;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Trade lists of Divine merchants ({@link #adjust}, from DivineMerchants before the window opens). Trades never run out. Prices of arcane
 * weapons at Arcana traders - by usefulness and stage (in Divine from 1 to 30 mixed up). Lord Vatticus no longer sells arcana potions
 * (they now come from chests and are brewed), but sells the Arcane Ward and the Crystal of Clarity. Datticon sells furnace modules.
 */
public class ArcanaPrices {

    /** Item -> {currency: 0 arcanium, 1 dungeon tokens; how many}. */
    static final Map<Item, int[]> PRICE = new HashMap<Item, int[]>();
    public static final int WARD_PRICE = 20, CLARITY_PRICE = 25, BREWER_PRICE = 32;

    public static void init() {
        put(ArcanaItems.attractor, 0, 3);
        put(ArcanaItems.reflector, 0, 3);
        put(ArcanaItems.stormSword, 0, 5);
        put(ArcanaItems.firefly, 0, 5);
        put(ArcanaItems.starlight, 0, 6);
        put(ArcanaItems.divineAccumulator, 0, 6);
        put(ArcanaItems.shadowSword, 0, 8);
        put(ArcanaItems.arcaniumSaber, 0, 8);
        put(ArcanaItems.captainsSparkler, 0, 10);
        put(ArcanaItems.enderScepter, 0, 12);
        put(ArcanaItems.wraithbane, 0, 12);
        put(ArcanaItems.staffStarlight, 1, 15);
        put(ArcanaItems.meriksMissile, 1, 15);
        put(ArcanaItems.meteorMash, 1, 17);
        put(ArcanaItems.arcaniteBlaster, 0, 18);
        put(ArcanaItems.generalsStaff, 0, 18);
        put(ArcanaItems.arcaniteBlade, 0, 30);
        put(ArcanaItems.liviciaSword, 1, 30);
        // Divine's arcana potions (give Clarity) lie in chests; our own potions are brewed on the Arcane Brewing Stand
        for (String c : new String[] { ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR, ChestGenHooks.PYRAMID_DESERT_CHEST,
            ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.STRONGHOLD_CORRIDOR, ChestGenHooks.STRONGHOLD_CROSSING }) {
            ChestGenHooks.addItem(c, new WeightedRandomChestContent(new ItemStack(ArcanaItems.weakArcanaPotion), 1, 2, 8));
            ChestGenHooks.addItem(c, new WeightedRandomChestContent(new ItemStack(ArcanaItems.strongArcanaPotion), 1, 1, 3));
        }
    }

    private static void put(Item i, int currency, int count) {
        if (i != null) PRICE.put(i, new int[] { currency, count });
    }

    static Item currency(int c) {
        return c == 1 ? ArcanaItems.dungeonTokens : ArcanaItems.arcanium;
    }

    /**
     * The merchant's trade list right before the trading window opens - on both sides (the Divine trading window builds the list on the
     * client too), so every change here is idempotent. In Divine a trade closes after 7 purchases and its reset never comes (a condition
     * in Divine code is never met) - here every trade becomes Divine's own InfiniteTrade (in place, the order stays), which never
     * closes, also within one open window.
     */
    @SuppressWarnings("unchecked")
    public static void adjust(EntityDivineRPGVillager v, MerchantRecipeList list) {
        if (list == null) return;
        prices(v, list);
        if (v instanceof EntityDatticon) FurnaceRoles.datticonTrades(list);
        for (int i = 0; i < list.size(); i++) {
            MerchantRecipe r = (MerchantRecipe) list.get(i);
            if (!(r instanceof InfiniteTrade)) list.set(i, new InfiniteTrade(r.writeToTags()));
        }
    }

    /** Price in the trade list: fixes the purchase, at Lord Vatticus replaces potions with arcana accessories. */
    private static void prices(EntityDivineRPGVillager v, MerchantRecipeList list) {
        boolean ward = false, clarity = false, brewer = false;
        Item brewerItem = Item.getItemFromBlock(com.divinerpgextended.registry.ModBlocks.arcaneBrewer);
        for (Iterator<?> it = list.iterator(); it.hasNext();) {
            MerchantRecipe r = (MerchantRecipe) it.next();
            ItemStack out = r.getItemToSell();
            if (out == null) continue;
            if (v instanceof EntityVatticus && (out.getItem() == ArcanaItems.weakArcanaPotion || out.getItem() == ArcanaItems.strongArcanaPotion)) {
                it.remove();
                continue;
            }
            if (out.getItem() == ModItems.trinket && out.getItemDamage() == Trinket.ARCANE_WARD.ordinal()) ward = true;
            if (out.getItem() == ModItems.trinket && out.getItemDamage() == Trinket.CLARITY_CRYSTAL.ordinal()) clarity = true;
            if (out.getItem() == brewerItem) brewer = true;
            int[] pr = PRICE.get(out.getItem());
            ItemStack buy = r.getItemToBuy();
            if (pr == null || buy == null) continue;
            Item cur = currency(pr[0]);
            if (buy.getItem() != cur) buy.func_150996_a(cur);
            buy.stackSize = pr[1];
            buy.setItemDamage(0);
        }
        if (v instanceof EntityVatticus) {
            if (!ward) list.add(new MerchantRecipe(new ItemStack(ArcanaItems.arcanium, WARD_PRICE), new ItemStack(ModItems.trinket, 1, Trinket.ARCANE_WARD.ordinal())));
            if (!clarity) list.add(new MerchantRecipe(new ItemStack(ArcanaItems.arcanium, CLARITY_PRICE), new ItemStack(ModItems.trinket, 1, Trinket.CLARITY_CRYSTAL.ordinal())));
            if (!brewer) list.add(new MerchantRecipe(new ItemStack(ArcanaItems.arcanium, BREWER_PRICE), new ItemStack(brewerItem)));
        }
    }
}
