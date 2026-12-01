package com.divinerpgextended.item;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import com.divinerpgextended.perk.Perk;
import com.divinerpgextended.world.ArmorTier;

import net.minecraft.item.Item;

import com.google.common.collect.MapMaker;

/**
 * The tier, perks and core of Wanderer armor are stored in the NBT of each piece. What the worn set gives (tier, core, Crown, perks,
 * whose pieces work) is asked many times per player tick: it is computed once and kept until one of the four armor stacks changes (another
 * stack, item or NBT object) or any armor record is written here.
 */
public final class ArmorData {

    private static final String ROOT = "dre";
    /** Writes of armor records (tier, core, Crown, perks, owner): a memo from before a write is computed again. */
    private static final AtomicInteger WRITES = new AtomicInteger();
    /** Player -> what the worn armor gives. Weak keys by identity: a respawned player is a new entity with the same id. */
    private static final ConcurrentMap<EntityPlayer, Worn> WORN = new MapMaker().weakKeys().makeMap();
    /** UUID -> its string, for the owner check (weak keys by identity, the UUID object of the entity). */
    private static final ConcurrentMap<UUID, String> UUIDS = new MapMaker().weakKeys().makeMap();

    private ArmorData() {}

    private static NBTTagCompound root(ItemStack stack, boolean create) {
        if (stack.getTagCompound() == null) {
            if (!create) return null;
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey(ROOT)) {
            if (!create) return null;
            tag.setTag(ROOT, new NBTTagCompound());
        }
        return tag.getCompoundTag(ROOT);
    }

    public static int tier(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null ? 1 : Math.max(1, r.getInteger("tier"));
    }

    public static void setTier(ItemStack stack, int tier) {
        root(stack, true).setInteger("tier", tier);
        WRITES.incrementAndGet();
    }

    /** The piece's core: old armor without a record is divine. */
    public static ArmorCore core(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null ? ArmorCore.DIVINE : ArmorCore.byName(r.getString("core"));
    }

    public static void setCore(ItemStack stack, ArmorCore core) {
        root(stack, true).setString("core", core.name());
        WRITES.incrementAndGet();
    }

    /** R8 Crown or null (there is no Crown below R8). */
    public static ArmorCrown crown(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null ? null : ArmorCrown.byName(r.getString("crown"));
    }

    public static void setCrown(ItemStack stack, ArmorCrown crown) {
        root(stack, true).setString("crown", crown == null ? "" : crown.name());
        WRITES.incrementAndGet();
    }

    /** Small perks. Crown properties ({@link Perk#crown}) set before 0.99.114 do not count: their slot is free. */
    public static List<Perk> perks(ItemStack stack) {
        List<Perk> out = new ArrayList<Perk>();
        NBTTagCompound r = root(stack, false);
        if (r == null) return out;
        NBTTagList list = r.getTagList("perks", 8);
        for (int i = 0; i < list.tagCount(); i++) {
            Perk p = Perk.byName(list.getStringTagAt(i));
            if (p != null && !p.crown()) out.add(p);
        }
        return out;
    }

    public static void setPerks(ItemStack stack, List<Perk> perks) {
        NBTTagList list = new NBTTagList();
        for (Perk p : perks) list.appendTag(new NBTTagString(p.name()));
        root(stack, true).setTag("perks", list);
        WRITES.incrementAndGet();
    }

    /** Owner of the piece (UUID as a string) or null - nobody has worn it yet. */
    public static String owner(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null || !r.hasKey("owner") ? null : r.getString("owner");
    }

    public static String ownerName(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null ? null : r.getString("ownerName");
    }

    /** Bind the piece to a player: protection, perks, core and sockets then work only on them. */
    public static void bind(ItemStack stack, EntityPlayer p) {
        NBTTagCompound r = root(stack, true);
        r.setString("owner", p.getUniqueID().toString());
        r.setString("ownerName", p.getCommandSenderName());
        WRITES.incrementAndGet();
    }

    public static void unbind(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        if (r == null) return;
        r.removeTag("owner");
        r.removeTag("ownerName");
        WRITES.incrementAndGet();
    }

    /**
     * Whether the piece works on the player: own or nobody's (the first tick on them will bind a nobody's one). On the server the UUID is checked; on the client
     * the name too: a client not logged in to an account may have a UUID that does not match the server's, yet the tooltip and the armor bar need an answer.
     */
    public static boolean owns(ItemStack stack, EntityPlayer p) {
        String o = owner(stack);
        if (o == null) return true;
        if (p == null) return false;
        if (p instanceof com.divinerpgextended.dummy.DummyGhost) return true; // a copy on a training dummy measures protection, the binding does not count
        if (o.equals(uuid(p))) return true;
        return p.worldObj != null && p.worldObj.isRemote && p.getCommandSenderName().equals(ownerName(stack));
    }

    private static String uuid(EntityPlayer p) {
        UUID u = p.getUniqueID();
        String s = UUIDS.get(u);
        if (s == null) UUIDS.put(u, s = u.toString());
        return s;
    }

    /** Dye color 0xRRGGBB or -1 - not dyed. Look only. */
    public static int color(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        return r == null || !r.hasKey("color") ? -1 : r.getInteger("color") & 0xFFFFFF;
    }

    public static void setColor(ItemStack stack, int color) {
        root(stack, true).setInteger("color", color & 0xFFFFFF);
    }

    public static void clearColor(ItemStack stack) {
        NBTTagCompound r = root(stack, false);
        if (r != null) r.removeTag("color");
    }

    /**
     * A full Wanderer set on the player.
     *
     * @return the minimum tier of the set or 0 if the set is not full or is someone else's ({@link #owns})
     */
    public static int equippedTier(EntityPlayer player) {
        return worn(player).tier;
    }

    /** The Crown of the worn R8 set (the same on all pieces) or null. */
    public static ArmorCrown equippedCrown(EntityPlayer player) {
        return worn(player).crown;
    }

    /** {@link ArmorCore#worn}. */
    static ArmorCore wornCore(EntityPlayer player) {
        return worn(player).core;
    }

    /** Whether the piece in armor slot i (0 boots ... 3 helmet) works on the player: {@link #owns} of the worn piece. */
    public static boolean ownsWorn(EntityPlayer player, int slot) {
        return (worn(player).owned & 1 << slot) != 0;
    }

    private static Worn worn(EntityPlayer p) {
        int writes = WRITES.get(); // read before computing: a write during the computation makes the memo stale at once
        Worn m = WORN.get(p);
        if (m == null || !m.current(p, writes)) WORN.put(p, m = new Worn(p, writes));
        return m;
    }

    /** What the worn armor gives, computed once for these four stacks; the rules are those of the methods that read it. */
    private static final class Worn {

        final int writes;
        final ItemStack[] stacks = new ItemStack[4];
        final Item[] items = new Item[4];
        final NBTTagCompound[] tags = new NBTTagCompound[4];
        /** Slots whose piece works on the player. */
        int owned;
        /** A full own Wanderer set: its minimum tier, otherwise 0. */
        int tier;
        /** The core of all pieces of a full own set (null - not a full set or different cores). */
        ArmorCore core;
        /** The Crown of an R8 set, the same on all pieces, or null. */
        ArmorCrown crown;
        /** Perks on all four pieces (bits by ordinal), only with a full own set. */
        long perks;

        Worn(EntityPlayer p, int writes) {
            this.writes = writes;
            boolean full = true;
            for (int i = 0; i < 4; i++) {
                ItemStack s = p.getCurrentArmor(i);
                stacks[i] = s;
                if (s == null) {
                    full = false;
                    continue;
                }
                items[i] = s.getItem();
                tags[i] = s.getTagCompound();
                if (owns(s, p)) owned |= 1 << i;
                if (!(items[i] instanceof ItemWandererArmor) || (owned & 1 << i) == 0) full = false;
            }
            if (!full) return; // tier 0, no core, Crown or perks
            tier = Integer.MAX_VALUE;
            for (int i = 0; i < 4; i++) tier = Math.min(tier, tier(stacks[i]));
            for (int i = 0; i < 4; i++) {
                ArmorCore c = core(stacks[i]);
                if (core != null && core != c) {
                    core = null;
                    break;
                }
                core = c;
            }
            if (tier >= 8) {
                crown = crown(stacks[0]);
                for (int i = 1; i < 4; i++) if (crown(stacks[i]) != crown) {
                    crown = null;
                    break;
                }
            }
            perks = -1L;
            for (int i = 0; i < 4; i++) {
                long has = 0;
                for (Perk k : perks(stacks[i])) has |= 1L << k.ordinal();
                perks &= has;
            }
        }

        boolean current(EntityPlayer p, int writes) {
            if (writes != this.writes) return false;
            for (int i = 0; i < 4; i++) {
                ItemStack s = p.getCurrentArmor(i);
                if (s != stacks[i] || s != null && (s.getItem() != items[i] || s.getTagCompound() != tags[i])) return false;
            }
            return true;
        }
    }

    /**
     * The player's armor tier for bosses: Wanderer set - its own tier; full Divine sets count as an equivalent
     * (realmite and elite realmite R0, final Overworld sets R1, Eden R2 ... Halite R7); everything else - R0.
     */
    public static int effectiveTier(EntityPlayer player) {
        int wanderer = equippedTier(player);
        if (wanderer > 0) return wanderer;
        // R1 - the final sets ({@link ArmorCore}), the Wanderer is forged from them; elite realmite is just an improved R0
        if (ArmorCore.wornSet(player) != null) return 1;
        int best = 0;
        for (ArmorTier t : ArmorTier.values()) if (wearsSet(player, t.donorSet())) best = Math.max(best, t.tier);
        return best;
    }

    /** set = [helmet, chestplate, leggings, boots]; player slots: 0 boots, 1 leggings, 2 chestplate, 3 helmet. */
    private static boolean wearsSet(EntityPlayer player, Item[] set) {
        for (int i = 0; i < 4; i++) {
            ItemStack s = player.getCurrentArmor(i);
            if (s == null || s.getItem() != set[3 - i]) return false;
        }
        return true;
    }

    /** A perk works only if it is on all four pieces of the worn set; the Crown property - if the Crown is the same on all R8 pieces. */
    public static boolean hasEquippedPerk(EntityPlayer player, Perk perk) {
        if (perk.crown()) return equippedCrown(player) == ArmorCrown.of(perk);
        return (worn(player).perks & 1L << perk.ordinal()) != 0;
    }
}
