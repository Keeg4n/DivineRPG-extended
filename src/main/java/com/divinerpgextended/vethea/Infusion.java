package com.divinerpgextended.vethea;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.divinerpg.utils.blocks.VetheaBlocks;
import net.divinerpg.utils.items.VetheaItems;
import net.divinerpg.utils.recipes.RecipesInfusionTable;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.core.ItemData;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.station.GuiHandler;
import com.divinerpgextended.trinket.Trinket;

/**
 * Vethea Infusion Altar. In Divine, boulders go into the upper left slot, a template into the lower, and the recipe worked only with
 * the exact number of boulders. Here the altar opens the add-on's window ({@link ContainerInfusion}) over the altar's own two input
 * slots: more boulders can be placed - exactly as many as needed are consumed; plus addon recipes: three tiers of Dream Wings and moon
 * weapons (Arksiane weapon + Lunar Shards from Lady Luna).
 */
public final class Infusion {

    /** Recipe: boulders (slot 0) count pieces + template (slot 1) = result; the template is consumed. */
    public static class Recipe {

        public final ItemStack lump, template, output;
        public final int count;
        /** Wing template: only tempered / only untempered (null - does not matter). */
        final Boolean tempered;

        Recipe(ItemStack lump, int count, ItemStack template, ItemStack output, Boolean tempered) {
            this.lump = lump;
            this.count = count;
            this.template = template;
            this.output = output;
            this.tempered = tempered;
        }

        boolean matches(ItemStack l, ItemStack t) {
            if (l == null || t == null || l.stackSize < count || !same(l, lump) || !same(t, template)) return false;
            return tempered == null || tempered == tempered(t);
        }

        ItemStack result(ItemStack t) {
            return output.copy();
        }
    }

    private static final String TEMPERED = "dre_tempered";
    private static List<Recipe> own;
    private static List<Recipe> all;

    private Infusion() {}

    static boolean same(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem() && (!a.getHasSubtypes() || a.getItemDamage() == b.getItemDamage());
    }

    public static boolean tempered(ItemStack s) {
        return ItemData.getBoolean(s, TEMPERED, false);
    }

    public static ItemStack wings(Trinket t, boolean tempered) {
        ItemStack s = new ItemStack(ModItems.trinket, 1, t.ordinal());
        if (tempered) ItemData.setBoolean(s, TEMPERED, true);
        return s;
    }

    /** Moon weapon: [Arksiane weapon, Luna weapon]. */
    public static Item[][] lunar() {
        return new Item[][] { { VetheaItems.arksianeSword, VetheaItems.everlight }, { VetheaItems.arksianeClaw, VetheaItems.everbright },
            { VetheaItems.arksianeBow, VetheaItems.everfright }, { VetheaItems.arksianeStaff, VetheaItems.evernight },
            { VetheaItems.arksianeCannon, VetheaItems.eversight } };
    }

    public static final int LUNAR_SHARDS = 4;

    public static synchronized List<Recipe> own() {
        if (own != null) return own;
        List<Recipe> l = new ArrayList<Recipe>();
        // wings: templates from the Hunger; I - amthirmis, II - cermile (from the Hive Queen), III - tempering with Karos, then quadrotic
        l.add(new Recipe(new ItemStack(VetheaItems.amthirmisLump), 8, DreamItem.stack(DreamItem.WINGS_TEMPLATE),
            wings(Trinket.DREAM_WINGS_1, false), null));
        l.add(new Recipe(new ItemStack(VetheaItems.cermileLump), 12, DreamItem.stack(DreamItem.QUEEN_TEMPLATE),
            wings(Trinket.DREAM_WINGS_2, false), null));
        l.add(new Recipe(new ItemStack(VetheaItems.karosLump), 16, wings(Trinket.DREAM_WINGS_2, false),
            wings(Trinket.DREAM_WINGS_2, true), false));
        l.add(new Recipe(new ItemStack(VetheaItems.quadroticLump), 16, wings(Trinket.DREAM_WINGS_2, true),
            wings(Trinket.DREAM_WINGS_3, false), true));
        for (Item[] p : lunar()) {
            if (p[0] == null || p[1] == null) continue;
            l.add(new Recipe(DreamItem.stack(DreamItem.LUNAR_SHARD), LUNAR_SHARDS, new ItemStack(p[0]), new ItemStack(p[1]), null));
        }
        return own = Collections.unmodifiableList(l);
    }

    /** DivineRPG's recipes (its table: boulders, template, how many boulders). */
    static List<Recipe> divine() {
        // Divine fills its table when its altar ticks: the add-on may look before any altar did
        if (RecipesInfusionTable.recipes.isEmpty()) RecipesInfusionTable.addRecipes();
        List<Recipe> l = new ArrayList<Recipe>();
        for (Map.Entry<RecipesInfusionTable.InfusionRecipe, Item> e : RecipesInfusionTable.recipes.entrySet()) {
            RecipesInfusionTable.InfusionRecipe r = e.getKey();
            if (r.lump == null || r.template == null || e.getValue() == null) continue;
            l.add(new Recipe(new ItemStack(r.lump), r.lumpCount, new ItemStack(r.template), new ItemStack(e.getValue()), null));
        }
        return l;
    }

    /** All altar recipes (Divine and the addon) - for the altar window, tooltips and NEI. */
    public static synchronized List<Recipe> all() {
        if (all != null) return all;
        List<Recipe> l = new ArrayList<Recipe>(own());
        List<Recipe> d = divine();
        l.addAll(d);
        if (d.isEmpty()) return l; // Divine is not ready yet - do not remember
        return all = l;
    }

    public static Recipe match(ItemStack lump, ItemStack template) {
        if (lump == null || template == null) return null;
        for (Recipe r : all()) if (r.matches(lump, template)) return r;
        return null;
    }

    /** What the altar's inputs (slot 0 boulders, slot 1 template) give right now: a new stack, or null. */
    public static ItemStack result(IInventory altar) {
        ItemStack t = altar.getStackInSlot(1);
        Recipe r = match(altar.getStackInSlot(0), t);
        return r == null ? null : r.result(t);
    }

    /**
     * The result is taken out (a click, a number key, a drop, a shift-click): only here the cost is charged - boulders exactly as many as
     * needed, the template - one - and the result follows the inputs of this very moment, so a click that took the template first gets
     * nothing. Null when the inputs give nothing.
     */
    public static ItemStack take(IInventory altar) {
        ItemStack t = altar.getStackInSlot(1);
        Recipe r = match(altar.getStackInSlot(0), t);
        if (r == null) return null;
        ItemStack out = r.result(t);
        altar.decrStackSize(0, r.count);
        altar.decrStackSize(1, 1);
        altar.markDirty();
        return out;
    }

    /** The boulders of some recipe (a shift-click puts them into the upper slot). */
    static boolean lump(ItemStack s) {
        for (Recipe r : all()) if (same(s, r.lump)) return true;
        return false;
    }

    /** The template of some recipe (a shift-click puts it into the lower slot). */
    static boolean template(ItemStack s) {
        for (Recipe r : all()) if (same(s, r.template)) return true;
        return false;
    }

    /** Recipes where the item is a template (for the tooltip on templates). */
    public static List<Recipe> byTemplate(ItemStack t) {
        List<Recipe> l = new ArrayList<Recipe>();
        for (Recipe r : all()) if (same(t, r.template) && (r.tempered == null || r.tempered == tempered(t))) l.add(r);
        return l;
    }

    /**
     * Right-click on DivineRPG's infusion altar opens the add-on's window instead of Divine's (which knows only the exact-count Divine
     * recipes and charges nothing for what a pipe takes). The server cancels the click and opens the window; the client still runs
     * Divine's own click, which shows Divine's window until the server's window replaces it a moment later. Sneaking: Divine opens
     * nothing either, the held item is used as on any block.
     */
    public static final class Open {

        private Open() {}

        public static void onInteract(PlayerInteractEvent e) {
            if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || e.world.isRemote || e.entityPlayer.isSneaking()) return;
            if (e.world.getBlock(e.x, e.y, e.z) != VetheaBlocks.infusionTable || !(e.world.getTileEntity(e.x, e.y, e.z) instanceof TileEntityInfusionTable)) return;
            e.setCanceled(true);
            e.entityPlayer.openGui(DivineRPGExtended.instance, GuiHandler.INFUSION, e.world, e.x, e.y, e.z);
        }
    }
}
