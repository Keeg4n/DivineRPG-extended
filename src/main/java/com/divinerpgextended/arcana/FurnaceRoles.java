package com.divinerpgextended.arcana;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.divinerpg.blocks.base.tileentity.TileEntityInfiniteFurnace;
import net.divinerpg.blocks.base.tileentity.TileEntityModFurnace;
import net.divinerpg.entities.base.InfiniteTrade;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.ArcanaItems;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.oredict.OreDictionary;

import com.divinerpgextended.DreAchievements;
import com.divinerpgextended.DreUtil;
import com.divinerpgextended.claims.Protection;
import com.divinerpgextended.core.Trades;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.Trinket;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Roles of Divine furnaces (Datticon). Each furnace has its own chance to double ore (the faster the furnace, the higher), some have their own
 * signature material that is always doubled. Datticon modules are installed into a furnace (sneak + right click the furnace with a module):
 * doubling +15% per module, speed - an extra cooking step per module; 2 of each. If the furnace is broken, the modules drop.
 */
public class FurnaceRoles {

    public static final int MAX_MODULES = 2;
    public static final float MODULE_CHANCE = 0.15F;

    /** Furnace role by its class. */
    public enum Role {
        COALSTONE("TileEntityCoalstoneFurnace", 0.10F),
        MOLTEN("TileEntityMoltenFurnace", 0.15F),
        OCEANFIRE("TileEntityOceanfireFurnace", 0.20F),
        WHITEFIRE("TileEntityWhitefireFurnace", 0.25F),
        DEMON("TileEntityDemonFurnace", 0.30F),
        GREENLIGHT("TileEntityGreenlightFurnace", 0.35F),
        MOONLIGHT("TileEntityMoonlightFurnace", 0.45F);

        final String cls;
        public final float chance;

        Role(String cls, float chance) {
            this.cls = cls;
            this.chance = chance;
        }

        public String key() {
            return name().toLowerCase();
        }

        /** Signature: this input is always doubled. */
        boolean signature(ItemStack in, ItemStack out) {
            Item i = in.getItem();
            switch (this) {
                case COALSTONE:
                    return i == Item.getItemFromBlock(ModBlocks.rimeOre);
                case MOLTEN:
                    return i == Item.getItemFromBlock(VanillaBlocks.bloodgemOre) || i == Item.getItemFromBlock(VanillaBlocks.netheriteOre)
                        || i == Item.getItemFromBlock(Blocks.quartz_ore);
                case OCEANFIRE:
                    return out.getItem() instanceof ItemFood;
                case WHITEFIRE:
                    return i == Item.getItemFromBlock(VanillaBlocks.realmiteOre) || i == Item.getItemFromBlock(VanillaBlocks.arlemiteOre)
                        || i == Item.getItemFromBlock(VanillaBlocks.rupeeOre);
                case DEMON:
                    return i == Item.getItemFromBlock(Blocks.gold_ore) || i == Item.getItemFromBlock(Blocks.diamond_ore)
                        || i == Item.getItemFromBlock(Blocks.emerald_ore);
                default:
                    return false;
            }
        }

        static Role of(TileEntity te) {
            String n = te.getClass().getSimpleName();
            for (Role r : values()) if (r.cls.equals(n)) return r;
            return null;
        }
    }

    // ---------------- Modules in furnaces (stored in the world) ----------------

    public static class Modules extends WorldSavedData {

        static final String NAME = "dre_furnace_modules";
        final NBTTagCompound data = new NBTTagCompound();

        public Modules(String name) {
            super(name);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            for (Object k : tag.func_150296_c()) data.setIntArray((String) k, tag.getIntArray((String) k));
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            for (Object k : data.func_150296_c()) tag.setIntArray((String) k, data.getIntArray((String) k));
        }

        static Modules get(World w) {
            Modules m = (Modules) w.perWorldStorage.loadData(Modules.class, NAME);
            if (m == null) {
                m = new Modules(NAME);
                w.perWorldStorage.setData(NAME, m);
            }
            return m;
        }

        static String key(int x, int y, int z) {
            return x + "," + y + "," + z;
        }

        /** [doubling, speed] */
        int[] at(int x, int y, int z) {
            int[] a = data.getIntArray(key(x, y, z));
            return a.length == 2 ? a : new int[2];
        }

        void set(int x, int y, int z, int[] a) {
            if (a[0] == 0 && a[1] == 0) data.removeTag(key(x, y, z));
            else data.setIntArray(key(x, y, z), a);
            if (byPos != null) {
                if (a[0] == 0 && a[1] == 0) byPos.remove(pos(x, y, z));
                else byPos.put(pos(x, y, z), a.clone());
            }
            markDirty();
        }

        /** The same records by a numeric position, for the furnace tick (built on first use, kept in step by {@link #set}). */
        private Map<Long, int[]> byPos;

        private static long pos(int x, int y, int z) {
            return ((long) x & 0x3FFFFFF) << 38 | ((long) z & 0x3FFFFFF) << 12 | y & 0xFFF;
        }

        /** [doubling, speed] for reading only: the same as {@link #at}, without building a key string. */
        int[] peek(int x, int y, int z) {
            if (byPos == null) {
                byPos = new HashMap<Long, int[]>();
                for (Object k : data.func_150296_c()) {
                    int[] a = data.getIntArray((String) k);
                    if (a.length != 2) continue;
                    String[] xyz = ((String) k).split(",");
                    byPos.put(pos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2])), a.clone());
                }
            }
            if (byPos.isEmpty()) return NONE;
            int[] a = byPos.get(pos(x, y, z));
            return a == null ? NONE : a;
        }

        private static final int[] NONE = new int[2];
    }

    private static boolean isFurnace(TileEntity te) {
        return te instanceof TileEntityInfiniteFurnace || te instanceof TileEntityModFurnace;
    }

    private static int outSlot(TileEntity te) {
        return te instanceof TileEntityModFurnace ? 2 : 1;
    }

    /**
     * Sneak + right click a Divine furnace with a module - install the module. Only on the server: the client sends the click to the
     * server only if its own event is not cancelled (Minecraft.func_147121_ag), so a cancel on the client means nothing is installed.
     */
    public static void onUse(PlayerInteractEvent e) {
        if (e.world.isRemote || e.isCanceled() || e.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || !e.entityPlayer.isSneaking()) return;
        ItemStack held = e.entityPlayer.getCurrentEquippedItem();
        if (held == null || held.getItem() != ModItems.furnaceModule) return;
        TileEntity te = e.world.getTileEntity(e.x, e.y, e.z);
        if (te == null || !isFurnace(te)) return;
        if (!e.entityPlayer.canPlayerEdit(e.x, e.y, e.z, e.face, held)) return; // another player's furnace in a protected region
        e.setCanceled(true);
        Role role = Role.of(te);
        Modules m = Modules.get(e.world);
        int[] a = m.at(e.x, e.y, e.z);
        int type = held.getItemDamage() == 1 ? 1 : 0;
        if (a[type] >= MAX_MODULES) {
            DreUtil.say(e.entityPlayer, EnumChatFormatting.GRAY, "dre.furnace.full");
            return;
        }
        a[type]++;
        m.set(e.x, e.y, e.z, a);
        if (!e.entityPlayer.capabilities.isCreativeMode) held.stackSize--;
        e.world.playSoundEffect(e.x + 0.5, e.y + 0.5, e.z + 0.5, "random.anvil_use", 0.5F, 1.6F);
        int chance = Math.round(((role == null ? 0 : role.chance) + a[0] * MODULE_CHANCE) * 100);
        DreAchievements.give(e.entityPlayer, DreAchievements.furnaceModule);
        DreUtil.say(e.entityPlayer, EnumChatFormatting.GREEN, "dre.furnace.installed", String.valueOf(a[0]), String.valueOf(a[1]),
            String.valueOf(chance), String.valueOf(1 + a[1]));
    }

    /**
     * Breaking a furnace - the modules drop. Last of all and only if the break is not cancelled (protected region etc.): otherwise the furnace
     * would keep the modules and the modules would drop as well - a dupe.
     */
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (e.isCanceled() || Protection.probing) return; // a trial event: the furnace stays
        if (e.world.isRemote) return;
        TileEntity te = e.world.getTileEntity(e.x, e.y, e.z);
        if (te == null || !isFurnace(te)) return;
        Modules m = Modules.get(e.world);
        int[] a = m.at(e.x, e.y, e.z);
        for (int t = 0; t < 2; t++) {
            if (a[t] > 0) e.world.spawnEntityInWorld(new EntityItem(e.world, e.x + 0.5, e.y + 0.5, e.z + 0.5,
                new ItemStack(ModItems.furnaceModule, a[t], t)));
        }
        m.set(e.x, e.y, e.z, new int[2]);
    }

    // ---------------- Doubling and speed ----------------

    /** Snapshot of the furnace from the previous tick: what the input and the output were and how much (the output - after our bonus). */
    private static final Map<TileEntity, ItemStack> LAST_IN = new WeakHashMap<TileEntity, ItemStack>(), LAST_OUT = new WeakHashMap<TileEntity, ItemStack>();

    /**
     * The Divine furnaces (TileEntityModFurnace with the Extractor, TileEntityInfiniteFurnace) loaded in each server world: found in a chunk
     * when it loads, when a player places one, and by a walk over the world's tile entities every {@link #RESCAN} ticks (furnaces put
     * there by a structure, a command or another mod, which no event announces); dropped when their chunk unloads or they turn invalid
     * (broken). Loaded furnaces tick every world tick, so this is the set DivineRPG's furnaces ticked in, without walking the world's
     * whole tile entity list every tick.
     */
    private static final Map<World, Set<TileEntity>> KNOWN = new WeakHashMap<World, Set<TileEntity>>();
    static final int RESCAN = 200;

    private static Set<TileEntity> known(World w) {
        Set<TileEntity> s = KNOWN.get(w);
        if (s == null) KNOWN.put(w, s = new LinkedHashSet<TileEntity>());
        return s;
    }

    public static void onChunkLoad(ChunkEvent.Load e) {
        if (e.world.isRemote) return;
        for (Object o : e.getChunk().chunkTileEntityMap.values()) if (isFurnace((TileEntity) o)) known(e.world).add((TileEntity) o);
    }

    public static void onChunkUnload(ChunkEvent.Unload e) {
        Set<TileEntity> s = e.world.isRemote ? null : KNOWN.get(e.world);
        if (s == null || s.isEmpty()) return;
        for (Object o : e.getChunk().chunkTileEntityMap.values()) s.remove(o);
    }

    /** A player placed a block: a Divine furnace is known from now on (if the placement is undone, the furnace turns invalid and is dropped). */
    public static void onPlace(BlockEvent.PlaceEvent e) {
        if (e.world.isRemote) return;
        TileEntity te = e.world.getTileEntity(e.x, e.y, e.z);
        if (te != null && isFurnace(te)) known(e.world).add(te);
    }

    public static void onWorldUnload(WorldEvent.Unload e) {
        KNOWN.remove(e.world);
    }

    /** The known set becomes exactly the Divine furnaces among the world's loaded tile entities. */
    private static void rescan(World w) {
        Set<TileEntity> s = new LinkedHashSet<TileEntity>();
        for (Object o : w.loadedTileEntityList) if (isFurnace((TileEntity) o) && !((TileEntity) o).isInvalid()) s.add((TileEntity) o);
        if (s.isEmpty()) KNOWN.remove(w);
        else KNOWN.put(w, s);
    }

    /** At the end of the world tick, after the furnaces ticked: speed modules, then the bonus for what each smelted since the last tick. */
    public static void onWorldTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote) return;
        Set<TileEntity> furnaces = KNOWN.get(e.world);
        if (furnaces != null) {
            Modules mods = null;
            for (Iterator<TileEntity> it = furnaces.iterator(); it.hasNext();) {
                TileEntity te = it.next();
                if (te.getWorldObj() != e.world || te.isInvalid()) {
                    it.remove();
                    continue;
                }
                if (mods == null) mods = Modules.get(e.world);
                int[] a = mods.peek(te.xCoord, te.yCoord, te.zCoord);
                if (a[1] > 0) speedUp(te, a[1]);
                IInventory inv = (IInventory) te;
                ItemStack in = inv.getStackInSlot(0);
                ItemStack last = LAST_IN.get(te);
                if (last != null && LAST_OUT.containsKey(te)) {
                    int used = in == null ? last.stackSize : in.isItemEqual(last) ? last.stackSize - in.stackSize : 0;
                    if (used > 0) { // otherwise nothing smelted (made() is never negative): no recipe lookup
                        ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(last);
                        int smelted = Math.min(used, made(result, LAST_OUT.get(te), inv.getStackInSlot(outSlot(te))));
                        for (int i = 0; i < smelted; i++) bonus(te, inv, last, result, a[0]);
                    }
                }
                remember(LAST_IN, te, in);
                remember(LAST_OUT, te, inv.getStackInSlot(outSlot(te)));
            }
        }
        if (e.world.getTotalWorldTime() % RESCAN == 0) {
            cleanup(e.world);
            rescan(e.world);
        }
    }

    /** Snapshot of a slot: a copy, unless the one from the last tick is the same (no new copy every tick of an idle furnace). */
    private static void remember(Map<TileEntity, ItemStack> m, TileEntity te, ItemStack now) {
        ItemStack prev = m.get(te);
        if (prev != null ? ItemStack.areItemStacksEqual(prev, now) : now == null && m.containsKey(te)) return;
        m.put(te, now == null ? null : now.copy());
    }

    /**
     * How many smelts the output shows: it grew by the recipe result. The input alone proves nothing - a hand, a hopper or a pipe taking
     * the ore out also lowers it, and counting that as smelting doubled ore taken back out (64 diamond ore in a Demon furnace - 64 free diamonds).
     * If the output was taken out in the same tick as a smelt, that bonus is lost - better than a dupe. result - the recipe result of the
     * input (looked up once by the caller and passed to {@link #bonus} too).
     */
    static int made(ItemStack result, ItemStack lastOut, ItemStack out) {
        if (result == null || result.stackSize <= 0 || out == null || !out.isItemEqual(result)) return 0;
        int before = lastOut != null && lastOut.isItemEqual(result) ? lastOut.stackSize : 0;
        return Math.max(0, out.stackSize - before) / result.stackSize;
    }

    /**
     * The furnace vanished without being broken (explosion, command, another mod) - its modules vanish with it instead of going to
     * a new furnace in the same place.
     */
    private static void cleanup(World w) {
        Modules m = Modules.get(w);
        for (Object k : new ArrayList<Object>((Set<?>) m.data.func_150296_c())) {
            String[] xyz = ((String) k).split(",");
            int x = Integer.parseInt(xyz[0]), y = Integer.parseInt(xyz[1]), z = Integer.parseInt(xyz[2]);
            if (!w.blockExists(x, y, z)) continue;
            TileEntity te = w.getTileEntity(x, y, z);
            if (te == null || !isFurnace(te)) m.set(x, y, z, new int[2]);
        }
    }

    private static void speedUp(TileEntity te, int n) {
        if (te instanceof TileEntityInfiniteFurnace) {
            TileEntityInfiniteFurnace f = (TileEntityInfiniteFurnace) te;
            if (f.furnaceCookTime > 0) f.furnaceCookTime = Math.min(f.speed - 1, f.furnaceCookTime + n);
        } else {
            TileEntityModFurnace f = (TileEntityModFurnace) te;
            if (f.furnaceCookTime > 0) f.furnaceCookTime = Math.min(f.speed - 1, f.furnaceCookTime + n);
        }
    }

    static boolean ore(ItemStack in) {
        for (int id : OreDictionary.getOreIDs(in)) if (OreDictionary.getOreName(id).startsWith("ore")) return true;
        Block b = Block.getBlockFromItem(in.getItem());
        return b != null && b != Blocks.air && b.getClass().getSimpleName().toLowerCase().contains("ore");
    }

    /** One smelt happened: maybe put one more result (result - the recipe result of the input, as in {@link #made}). */
    private static void bonus(TileEntity te, IInventory inv, ItemStack input, ItemStack result, int modules) {
        Role role = Role.of(te);
        if (result == null || role == null) return;
        boolean sig = role.signature(input, result);
        if (!sig) {
            if (!ore(input)) return;
            if (te.getWorldObj().rand.nextFloat() >= role.chance + modules * MODULE_CHANCE) return;
        }
        int slot = outSlot(te);
        ItemStack out = inv.getStackInSlot(slot);
        if (out == null) {
            inv.setInventorySlotContents(slot, result.copy());
        } else if (out.isItemEqual(result) && out.stackSize + result.stackSize <= out.getMaxStackSize()) {
            out.stackSize += result.stackSize;
        } else {
            return;
        }
        te.markDirty();
    }

    // ---------------- Datticon ----------------

    /** Sneak + right click on Datticon (from DivineMerchants, server): furnace help. */
    public static void datticonHelp(EntityPlayer p) {
        DreUtil.say(p, EnumChatFormatting.GOLD, "dre.furnace.datticon");
        for (Role r : Role.values()) {
            DreUtil.say(p, EnumChatFormatting.YELLOW, "dre.furnace.role", new ChatComponentTranslation("dre.furnace." + r.key()),
                String.valueOf(Math.round(r.chance * 100)), new ChatComponentTranslation("dre.furnace.sig." + r.key()));
        }
        DreUtil.say(p, EnumChatFormatting.GRAY, "dre.furnace.modules_hint");
    }

    /** Datticon's list ends with the two furnace modules and the pocket magnet (infinite trades). */
    static boolean datticonTradesInPlace(MerchantRecipeList list) {
        int n = list.size();
        return n >= 3 && sells(list.get(n - 3), ModItems.furnaceModule, 0, 12) && sells(list.get(n - 2), ModItems.furnaceModule, 1, 10)
            && sells(list.get(n - 1), ModItems.trinket, Trinket.POCKET_MAGNET.ordinal(), 16);
    }

    private static boolean sells(Object o, Item item, int meta, int arcanium) {
        if (!(o instanceof InfiniteTrade)) return false;
        MerchantRecipe r = (MerchantRecipe) o;
        ItemStack sell = r.getItemToSell(), buy = r.getItemToBuy();
        return sell != null && sell.getItem() == item && sell.getItemDamage() == meta && buy != null && buy.getItem() == ArcanaItems.arcanium
            && buy.stackSize == arcanium;
    }

    /**
     * From ArcanaPrices.adjust (both sides: the Divine trading window builds the list on the client): the modules and the pocket magnet at the
     * end of Datticon's list; the old module and accessory trades are replaced.
     */
    public static void datticonTrades(MerchantRecipeList list) {
        if (datticonTradesInPlace(list)) return;
        for (Iterator<?> it = list.iterator(); it.hasNext();) {
            ItemStack sell = ((MerchantRecipe) it.next()).getItemToSell();
            if (sell != null && sell.getItem() == ModItems.furnaceModule) it.remove();
        }
        Trades.add(list, new InfiniteTrade(new ItemStack(ArcanaItems.arcanium, 12), new ItemStack(ArcanaItems.dungeonTokens, 8),
            new ItemStack(ModItems.furnaceModule, 1, 0)));
        Trades.add(list, new InfiniteTrade(new ItemStack(ArcanaItems.arcanium, 10), new ItemStack(ArcanaItems.chargedCollector, 1),
            new ItemStack(ModItems.furnaceModule, 1, 1)));
        for (Iterator<?> it = list.iterator(); it.hasNext();) {
            ItemStack sell = ((MerchantRecipe) it.next()).getItemToSell();
            if (sell != null && sell.getItem() == ModItems.trinket) it.remove();
        }
        Trades.add(list, new InfiniteTrade(new ItemStack(ArcanaItems.arcanium, 16), new ItemStack(ArcanaItems.chargedCollector, 1),
            new ItemStack(ModItems.trinket, 1, Trinket.POCKET_MAGNET.ordinal())));
    }
}
