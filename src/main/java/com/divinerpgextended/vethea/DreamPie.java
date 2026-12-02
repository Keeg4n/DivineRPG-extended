package com.divinerpgextended.vethea;

import net.divinerpg.items.vethea.ItemVetheanFood;
import net.divinerpg.utils.blocks.VetheaBlocks;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.divinerpgextended.DivineRPGExtended;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Dream Pie (1.1.19, the tester's proposal). In Divine it is only sold by the Hunger and fills 4; here it is crafted from a dream carrot, a
 * dream melon slice and Dazing Dust and fills {@link #FOOD}. Dazing Dust - one from any plant the Vethea generator places (ChunkProviderVethea:
 * nine plants, the purple dulah is not among them).
 */
public final class DreamPie {

    public static final int FOOD = 8;

    private DreamPie() {}

    /** The plants that grow in Vethea by themselves. */
    public static Block[] plants() {
        return new Block[] { VetheaBlocks.dreamglow, VetheaBlocks.shimmer, VetheaBlocks.shineGrass, VetheaBlocks.fernite, VetheaBlocks.cracklespike,
            VetheaBlocks.greenDulah, VetheaBlocks.yellowDulah, VetheaBlocks.gemtopGreen, VetheaBlocks.gemtopPurple };
    }

    /** postInit: the dust and pie recipes, the pie fills more. */
    public static void register() {
        for (Block b : plants()) if (b != null) GameRegistry.addShapelessRecipe(DreamItem.stack(DreamItem.DUST), new ItemStack(b));
        GameRegistry.addShapelessRecipe(new ItemStack(VetheaItems.dreamPie), VetheaItems.dreamCarrot, VetheaItems.dreamMelon, DreamItem.stack(DreamItem.DUST));
        setFood(VetheaItems.dreamPie, FOOD);
    }

    /**
     * Hunger restored by Divine's Vethea food: the vanilla field (what is actually restored) and Divine's own copy (its tooltip
     * "Replenishes ...", ItemVetheanFood.food, public by the access transformer). Both are set once at load, the item is the same for everyone.
     */
    static void setFood(Item item, int food) {
        if (!(item instanceof ItemVetheanFood)) {
            DivineRPGExtended.LOG.warn("Dream Pie: could not change how much it fills (not Divine's Vethea food: {})", item);
            return;
        }
        ItemVetheanFood f = (ItemVetheanFood) item;
        f.healAmount = food;
        f.food = food;
    }
}
