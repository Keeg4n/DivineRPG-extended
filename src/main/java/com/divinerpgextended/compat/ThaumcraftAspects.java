package com.divinerpgextended.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.divinerpgextended.core.Dre;

import cpw.mods.fml.common.registry.GameRegistry;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

/**
 * The aspect table handed to Thaumcraft: an item gets exactly the table's aspects (Thaumcraft still adds its own weapon, armor and
 * tool aspects on top), a mob gets them for the Thaumometer. It names Thaumcraft's API, so it is loaded only through
 * {@link Thaumcraft#registerAspects}, when Thaumcraft is installed.
 */
final class ThaumcraftAspects {

    /** How many missing objects the warning names. */
    private static final int NAMED = 10;

    private ThaumcraftAspects() {}

    static void register(List<AspectTable.Entry> table) {
        Set<String> severalMetas = AspectTable.severalMetas(table);
        int items = 0, mobs = 0;
        List<String> missing = new ArrayList<>();
        Map<String, Integer> absent = new TreeMap<>();
        for (AspectTable.Entry e : table) {
            AspectList list = new AspectList();
            for (Map.Entry<String, Integer> a : e.aspects.entrySet()) {
                Aspect aspect = Aspect.getAspect(a.getKey());
                if (aspect != null) list.add(aspect, a.getValue());
                else absent.merge(a.getKey(), 1, Integer::sum); // an aspect of an addon that is not installed (Forbidden Magic's sins)
            }
            if (list.size() == 0) continue;
            if (e.mob) {
                if (!EntityList.stringToClassMapping.containsKey(e.id)) {
                    missing.add(e.id);
                    continue;
                }
                ThaumcraftApi.registerEntityTag(e.id, list);
                mobs++;
                continue;
            }
            Item item = item(e.id);
            if (item == null) {
                missing.add(e.id + "@" + e.meta);
                continue;
            }
            ThaumcraftApi.registerObjectTag(new ItemStack(item, 1, meta(item, e, severalMetas)), list);
            items++;
        }
        Dre.LOG.info("Thaumcraft: aspects of the add-on's table for {} items and blocks and {} mobs{}", items, mobs,
            absent.isEmpty() ? "" : "; aspects of mods that are not installed are left out (lines): " + absent);
        if (!missing.isEmpty()) Dre.LOG.warn("Thaumcraft: {} objects of the aspect table are not in this game: {}", missing.size(),
            missing.subList(0, Math.min(NAMED, missing.size())));
    }

    /**
     * The metadata to register under. Thaumcraft looks up the exact metadata, then the wildcard, and keeps its own guess from recipes for
     * a damageable item or one without subtypes under the wildcard: there the table's aspects replace it, and a worn sword keeps them.
     * An item the table lists with several metadata values keeps each one.
     */
    private static int meta(Item item, AspectTable.Entry e, Set<String> severalMetas) {
        if (severalMetas.contains(e.id)) return e.meta;
        return item.isDamageable() || !item.getHasSubtypes() ? OreDictionary.WILDCARD_VALUE : e.meta;
    }

    /** An item by registry name, or the item of a block (null - not in this game). */
    private static Item item(String id) {
        int colon = id.indexOf(':');
        String mod = id.substring(0, colon), name = id.substring(colon + 1);
        Item item = GameRegistry.findItem(mod, name);
        if (item != null) return item;
        Block block = GameRegistry.findBlock(mod, name);
        return block == null ? null : Item.getItemFromBlock(block);
    }
}
