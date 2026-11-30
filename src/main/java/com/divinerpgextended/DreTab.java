package com.divinerpgextended;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.divinerpgextended.fishing.Rod;
import com.divinerpgextended.registry.ModItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Creative tabs of the addon. All items and blocks set {@link #TAB} for themselves on creation, and {@link #sort()}
 * after registration distributes them across the tabs by registration name: main, gear, accessories, fishing,
 * arcana and potions, bosses and progress. Items without a tab (burning torch, plantings) stay without one.
 */
public final class DreTab extends CreativeTabs {

    /** Main: blocks, torches, lamps, transport and other things. */
    public static final DreTab TAB = new DreTab("divinerpgextended", "main");
    public static final DreTab GEAR = new DreTab("dre_gear", "gear");
    public static final DreTab TRINKETS = new DreTab("dre_trinkets", "trinkets");
    public static final DreTab FISHING = new DreTab("dre_fishing", "fishing");
    public static final DreTab MAGIC = new DreTab("dre_magic", "magic");
    public static final DreTab BOSSES = new DreTab("dre_bosses", "bosses");

    private final String icon;

    private DreTab(String label, String icon) {
        super(label);
        this.icon = icon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getTabIconItem() {
        Item i = null;
        if ("gear".equals(icon)) i = ModItems.halitePickaxe;
        else if ("trinkets".equals(icon)) i = ModItems.trinket;
        else if ("fishing".equals(icon)) i = ModItems.rods[Rod.HUNGER.ordinal()];
        else if ("magic".equals(icon)) i = ModItems.arcanePotion;
        else if ("bosses".equals(icon)) i = ModItems.bossEgg;
        return i != null ? i : ModItems.wandererClock;
    }

    private static Set<String> set(String... s) {
        return new HashSet<String>(Arrays.asList(s));
    }

    static final Set<String> GEAR_NAMES = set("icePick", "rimePick", "halitePickaxe", "haliteAxe", "haliteShovel", "haliteMultitool", "arcanePick",
        "arcanePickCharged", "mageStaff");
    static final Set<String> TRINKET_NAMES = set("trinket", "deepShell");
    static final Set<String> FISHING_NAMES = set("fish", "crate", "worm", "wormShovel", "fishGuide", "baitBag", "nightmareDrill");
    static final Set<String> MAGIC_NAMES = set("arcanePotion", "arcaneBrewer", "arcaneConcentrate", "lureTorch", "memoryCrystal", "furnaceModule",
        "petCarrier", "scorcherBrand", "ayeracoPrism");
    static final Set<String> BOSS_NAMES = set("carcinusAltar", "glaconAltar", "throneAltar", "tombAltar", "nestAltar", "arenaAltar", "jungleAltar", "ayeracoAltar",
        "windTotem", "lairSpawner", "burrow", "carcinusHeart", "sharkNest", "cadillionCall", "lairMap", "twilightMaterial", "sanctumSeal", "rimeOre",
        "rimeIngot", "watcherEye", "frozenHeart", "throneShard", "bestiary", "jungleOre", "jungleGem", "jungleTotem", "haliteMaterial", "mortumTrophy",
        "spiritSpark", "worldSpirit", "guardianHeart", "dreamItem", "bossEgg", "ayeracoScale");

    /** Tab by registration name (without "divinerpgextended:"). */
    public static DreTab of(String name) {
        if (GEAR_NAMES.contains(name) || name.startsWith("wanderer") && !name.equals("wandererClock") && !name.equals("wandererAnvil")
            && !name.equals("wandererEgg")) return GEAR;
        if (TRINKET_NAMES.contains(name)) return TRINKETS;
        if (FISHING_NAMES.contains(name) || name.startsWith("rod_") || name.startsWith("angler")) return FISHING;
        if (MAGIC_NAMES.contains(name)) return MAGIC;
        if (BOSS_NAMES.contains(name)) return BOSSES;
        return TAB;
    }

    private static boolean ours(CreativeTabs t) {
        return t instanceof DreTab;
    }

    /**
     * The game fills a tab in the order of numeric item IDs, and on a server they come from the world's ID map - in the gear tab the
     * Wanderer armor looked scattered. Here the armor goes first, set by set: helmet, chestplate, leggings, boots of one look (R1 by
     * cores, R2-R7, R8 by Crown), then the next look; the rest of the tab follows in the game's order.
     */
    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void displayAllReleventItems(java.util.List list) {
        super.displayAllReleventItems(list);
        if (this == GEAR) wandererSetsFirst(list);
    }

    /** Wanderer armor in the list - set by set at the start (one look: helmet, chestplate, leggings, boots). */
    public static void wandererSetsFirst(java.util.List<net.minecraft.item.ItemStack> list) {
        java.util.List<java.util.List<net.minecraft.item.ItemStack>> pieces = new java.util.ArrayList<java.util.List<net.minecraft.item.ItemStack>>();
        java.util.Set<Item> armor = new HashSet<Item>();
        for (Item piece : ModItems.wanderer) {
            java.util.List<net.minecraft.item.ItemStack> looks = new java.util.ArrayList<net.minecraft.item.ItemStack>();
            for (net.minecraft.item.ItemStack s : list) if (s != null && s.getItem() == piece) looks.add(s);
            pieces.add(looks);
            armor.add(piece);
        }
        java.util.List<net.minecraft.item.ItemStack> sets = new java.util.ArrayList<net.minecraft.item.ItemStack>();
        for (int look = 0;; look++) {
            boolean any = false;
            for (java.util.List<net.minecraft.item.ItemStack> looks : pieces) if (look < looks.size()) {
                sets.add(looks.get(look));
                any = true;
            }
            if (!any) break;
        }
        for (java.util.Iterator<net.minecraft.item.ItemStack> it = list.iterator(); it.hasNext();) {
            net.minecraft.item.ItemStack s = it.next();
            if (s != null && armor.contains(s.getItem())) it.remove();
        }
        list.addAll(0, sets);
    }

    /** Distribute the registered items and blocks of the addon across the tabs (after registration; client only - tabs exist only there). */
    @SideOnly(Side.CLIENT)
    public static void sort() {
        String prefix = DivineRPGExtended.MODID + ":";
        for (Object k : Item.itemRegistry.getKeys()) {
            String key = (String) k;
            if (!key.startsWith(prefix)) continue;
            Item i = (Item) Item.itemRegistry.getObject(key);
            if (i != null && ours(i.getCreativeTab())) i.setCreativeTab(of(key.substring(prefix.length())));
        }
        for (Object k : Block.blockRegistry.getKeys()) {
            String key = (String) k;
            if (!key.startsWith(prefix)) continue;
            Block b = (Block) Block.blockRegistry.getObject(key);
            if (b != null && ours(b.getCreativeTabToDisplayOn())) b.setCreativeTab(of(key.substring(prefix.length())));
        }
    }
}
