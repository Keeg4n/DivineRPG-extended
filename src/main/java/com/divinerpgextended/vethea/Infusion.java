package com.divinerpgextended.vethea;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.Trinket;

/**
 * Vethea Infusion Altar. In Divine, boulders go into the upper left slot, a template into the lower, and the recipe worked only with
 * the exact number of boulders. Here (via {@link com.divinerpgextended.asm.VetheaTransformer}): more boulders can be placed -
 * exactly as many as needed are consumed; plus addon recipes: three tiers of Dream Wings and moon weapons (Arksiane weapon +
 * Lunar Shards from Lady Luna).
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
        return s != null && s.hasTagCompound() && s.getTagCompound().getBoolean(TEMPERED);
    }

    public static ItemStack wings(Trinket t, boolean tempered) {
        ItemStack s = new ItemStack(ModItems.trinket, 1, t.ordinal());
        if (tempered) {
            s.setTagCompound(new NBTTagCompound());
            s.getTagCompound().setBoolean(TEMPERED, true);
        }
        return s;
    }

    /** A Vethea item by field name or by the end of the internal name (the fields are named differently in different Divine versions). */
    public static Item vethea(String... names) {
        for (String n : names) {
            try {
                Object o = VetheaItems.class.getField(n).get(null);
                if (o instanceof Item) return (Item) o;
            } catch (Throwable ignored) {}
        }
        for (Field f : VetheaItems.class.getFields()) {
            try {
                Object o = f.get(null);
                if (!(o instanceof Item)) continue;
                String u = ((Item) o).getUnlocalizedName();
                for (String n : names) if (u != null && u.endsWith("." + n)) return (Item) o;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    /** Moon weapon: [Arksiane weapon, Luna weapon]. */
    public static Item[][] lunar() {
        return new Item[][] { { vethea("arksianeSword", "arksianeWrathsword"), vethea("everlight") },
            { vethea("arksianeClaw", "arksianeWrathclaw"), vethea("everbright") },
            { vethea("arksianeBow", "arksianeWrathbow"), vethea("everfright") },
            { vethea("arksianeStaff", "arksianeWrathstaff"), vethea("evernight") },
            { vethea("arksianeCannon", "arksianeWrathcannon"), vethea("eversight") } };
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

    /** Divine recipes (from its table: boulders, template, how many boulders). */
    @SuppressWarnings("unchecked")
    static List<Recipe> divine() {
        List<Recipe> l = new ArrayList<Recipe>();
        try {
            Class<?> rc = Class.forName("net.divinerpg.utils.recipes.RecipesInfusionTable");
            Map<Object, Item> map = (Map<Object, Item>) rc.getField("recipes").get(null);
            // the altar itself filled Divine's table on every tick (and its tick is now ours)
            if (map.isEmpty()) rc.getMethod("addRecipes").invoke(null);
            Class<?> kc = Class.forName("net.divinerpg.utils.recipes.RecipesInfusionTable$InfusionRecipe");
            Field a = kc.getDeclaredField("lump"), b = kc.getDeclaredField("template"), n = kc.getDeclaredField("lumpCount");
            a.setAccessible(true);
            b.setAccessible(true);
            n.setAccessible(true);
            for (Map.Entry<Object, Item> e : map.entrySet()) {
                Item lump = (Item) a.get(e.getKey()), template = (Item) b.get(e.getKey());
                if (lump == null || template == null || e.getValue() == null) continue;
                l.add(new Recipe(new ItemStack(lump), n.getInt(e.getKey()), new ItemStack(template), new ItemStack(e.getValue()), null));
            }
        } catch (Throwable t) {
            com.divinerpgextended.DivineRPGExtended.LOG.warn("Infusion Altar: Divine recipes not read - " + t);
        }
        return l;
    }

    /** All altar recipes (Divine and the addon) - for tooltips and NEI. */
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

    /**
     * What lies in the result slot: computed from the inputs on every altar tick and right after every change of the inputs
     * ({@link com.divinerpgextended.asm.hooks.VetheaHooks}) - so the result never lags behind the inputs even within one tick.
     */
    public static void update(ItemStack[] inv) {
        if (inv == null || inv.length < 3) return;
        Recipe r = match(inv[0], inv[1]);
        inv[2] = r == null ? null : r.result(inv[1]);
    }

    /**
     * The result is taken out of its slot (a click, a number key, a drop, a pipe): only here the cost is charged - boulders exactly as many
     * as needed, the template - one. Before, the cost was taken after the pickup by the inputs of that moment, and the result was refreshed
     * only on the tick: two clicks in one tick (take the template, then the result) or a pipe pulling the result slot gave the result for free.
     */
    public static ItemStack takeResult(ItemStack[] inv) {
        if (inv == null || inv.length < 3 || inv[2] == null) return null;
        Recipe r = match(inv[0], inv[1]);
        if (r == null) {
            update(inv);
            return null;
        }
        ItemStack out = r.result(inv[1]);
        inv[0].stackSize -= r.count;
        if (inv[0].stackSize <= 0) inv[0] = null;
        inv[1].stackSize--;
        if (inv[1].stackSize <= 0) inv[1] = null;
        update(inv);
        return out;
    }

    /** After the pickup from the result slot: the cost is already charged in {@link #takeResult}. */
    public static void take(IInventory inv) {
        inv.markDirty();
    }

    /** Recipes where the item is a template (for the tooltip on templates). */
    public static List<Recipe> byTemplate(ItemStack t) {
        List<Recipe> l = new ArrayList<Recipe>();
        for (Recipe r : all()) if (same(t, r.template) && (r.tempered == null || r.tempered == tempered(t))) l.add(r);
        return l;
    }

    /** decrStackSize of the altar: the result slot is taken with its cost, an input as usual, then the result is recomputed. */
    public static ItemStack decr(ItemStack[] inv, int slot, int n) {
        if (inv == null || slot < 0 || slot >= inv.length || inv[slot] == null || n <= 0) return null;
        if (slot == 2) return takeResult(inv);
        ItemStack out;
        if (inv[slot].stackSize <= n) {
            out = inv[slot];
            inv[slot] = null;
        } else {
            out = inv[slot].splitStack(n);
            if (inv[slot].stackSize <= 0) inv[slot] = null;
        }
        update(inv);
        return out;
    }

    /** setInventorySlotContents of the altar: nothing is put into the result slot (it is only computed), an input as usual. */
    public static void set(net.minecraft.inventory.IInventory altar, ItemStack[] inv, int slot, ItemStack s) {
        if (inv == null || slot < 0 || slot >= inv.length) return;
        if (slot != 2) {
            inv[slot] = s;
            if (s != null && s.stackSize > altar.getInventoryStackLimit()) s.stackSize = altar.getInventoryStackLimit();
        }
        update(inv);
    }
}
