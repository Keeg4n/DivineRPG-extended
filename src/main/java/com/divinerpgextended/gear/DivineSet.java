package com.divinerpgextended.gear;

import java.util.function.Supplier;

import net.divinerpg.utils.items.ArcanaItems;
import net.divinerpg.utils.items.IceikaItems;
import net.divinerpg.utils.items.TwilightItemsArmor;
import net.divinerpg.utils.items.VanillaItemsArmor;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.item.Item;

/**
 * Divine armor sets: the pieces of each set in one place. Pieces go helmet, chestplate, leggings, boots (player armor slots go the
 * other way - see {@link Gear}). A set with colors (End, rupee) has variants whose pieces may be mixed when worn; a Vethea set has
 * three heads (helmet, mask, hood) besides its main pieces. Divine's item fields are read on first use, not when this enum loads.
 */
public enum DivineSet {

    ANGELIC(() -> one(VanillaItemsArmor.angelicHelmet, VanillaItemsArmor.angelicBody, VanillaItemsArmor.angelicLegs, VanillaItemsArmor.angelicBoots)),
    DIVINE(() -> one(VanillaItemsArmor.divineHelmet, VanillaItemsArmor.divineBody, VanillaItemsArmor.divineLegs, VanillaItemsArmor.divineBoots)),
    SHADOW(() -> one(VanillaItemsArmor.shadowHelmet, VanillaItemsArmor.shadowBody, VanillaItemsArmor.shadowLegs, VanillaItemsArmor.shadowBoots)),
    BEDROCK(() -> one(VanillaItemsArmor.bedrockHelmet, VanillaItemsArmor.bedrockBody, VanillaItemsArmor.bedrockLegs, VanillaItemsArmor.bedrockBoots)),
    /** End armor: black, red, blue, green, yellow, gray. */
    ENDER(() -> new Item[][] {
        { VanillaItemsArmor.enderHelmet, VanillaItemsArmor.enderBody, VanillaItemsArmor.enderLegs, VanillaItemsArmor.enderBoots },
        { VanillaItemsArmor.redEnderHelmet, VanillaItemsArmor.redEnderBody, VanillaItemsArmor.redEnderLegs, VanillaItemsArmor.redEnderBoots },
        { VanillaItemsArmor.blueEnderHelmet, VanillaItemsArmor.blueEnderBody, VanillaItemsArmor.blueEnderLegs, VanillaItemsArmor.blueEnderBoots },
        { VanillaItemsArmor.greenEnderHelmet, VanillaItemsArmor.greenEnderBody, VanillaItemsArmor.greenEnderLegs, VanillaItemsArmor.greenEnderBoots },
        { VanillaItemsArmor.yellowEnderHelmet, VanillaItemsArmor.yellowEnderBody, VanillaItemsArmor.yellowEnderLegs, VanillaItemsArmor.yellowEnderBoots },
        { VanillaItemsArmor.grayEnderHelmet, VanillaItemsArmor.grayEnderBody, VanillaItemsArmor.grayEnderLegs, VanillaItemsArmor.grayEnderBoots } }),
    CORRUPTED(() -> one(VanillaItemsArmor.corruptedHelmet, VanillaItemsArmor.corruptedBody, VanillaItemsArmor.corruptedLegs, VanillaItemsArmor.corruptedBoots)),
    ARLEMITE(() -> one(VanillaItemsArmor.arlemiteHelmet, VanillaItemsArmor.arlemiteBody, VanillaItemsArmor.arlemiteLegs, VanillaItemsArmor.arlemiteBoots)),
    /** Rupee armor: plain, red, blue, green, yellow, gray. */
    RUPEE(() -> new Item[][] {
        { VanillaItemsArmor.rupeeHelmet, VanillaItemsArmor.rupeeBody, VanillaItemsArmor.rupeeLegs, VanillaItemsArmor.rupeeBoots },
        { VanillaItemsArmor.redRupeeHelmet, VanillaItemsArmor.redRupeeBody, VanillaItemsArmor.redRupeeLegs, VanillaItemsArmor.redRupeeBoots },
        { VanillaItemsArmor.blueRupeeHelmet, VanillaItemsArmor.blueRupeeBody, VanillaItemsArmor.blueRupeeLegs, VanillaItemsArmor.blueRupeeBoots },
        { VanillaItemsArmor.greenRupeeHelmet, VanillaItemsArmor.greenRupeeBody, VanillaItemsArmor.greenRupeeLegs, VanillaItemsArmor.greenRupeeBoots },
        { VanillaItemsArmor.yellowRupeeHelmet, VanillaItemsArmor.yellowRupeeBody, VanillaItemsArmor.yellowRupeeLegs, VanillaItemsArmor.yellowRupeeBoots },
        { VanillaItemsArmor.grayRupeeHelmet, VanillaItemsArmor.grayRupeeBody, VanillaItemsArmor.grayRupeeLegs, VanillaItemsArmor.grayRupeeBoots } }),
    ELITE_REALMITE(() -> one(VanillaItemsArmor.eliteRealmiteHelmet, VanillaItemsArmor.eliteRealmiteBody, VanillaItemsArmor.eliteRealmiteLegs,
        VanillaItemsArmor.eliteRealmiteBoots)),
    INFERNO(() -> one(VanillaItemsArmor.infernoHelmet, VanillaItemsArmor.infernoBody, VanillaItemsArmor.infernoLegs, VanillaItemsArmor.infernoBoots)),
    NETHERITE(() -> one(VanillaItemsArmor.netheriteHelmet, VanillaItemsArmor.netheriteBody, VanillaItemsArmor.netheriteLegs, VanillaItemsArmor.netheriteBoots)),
    KRAKEN(() -> one(VanillaItemsArmor.krakenHelmet, VanillaItemsArmor.krakenBody, VanillaItemsArmor.krakenLegs, VanillaItemsArmor.krakenBoots)),
    AQUASTRIVE(() -> one(VanillaItemsArmor.aquastriveHelmet, VanillaItemsArmor.aquastriveBody, VanillaItemsArmor.aquastriveLegs, VanillaItemsArmor.aquastriveBoots)),
    JUNGLE(() -> one(VanillaItemsArmor.jungleHelmet, VanillaItemsArmor.jungleBody, VanillaItemsArmor.jungleLegs, VanillaItemsArmor.jungleBoots)),
    WITHER_REAPER(() -> one(VanillaItemsArmor.witherReaperHelmet, VanillaItemsArmor.witherReaperBody, VanillaItemsArmor.witherReaperLegs,
        VanillaItemsArmor.witherReaperBoots)),
    FROZEN(() -> one(VanillaItemsArmor.frozenHelmet, VanillaItemsArmor.frozenBody, VanillaItemsArmor.frozenLegs, VanillaItemsArmor.frozenBoots)),
    TERRAN(() -> one(VanillaItemsArmor.terranHelmet, VanillaItemsArmor.terranBody, VanillaItemsArmor.terranLegs, VanillaItemsArmor.terranBoots)),
    SKELEMAN(() -> one(VanillaItemsArmor.skelemanHelmet, VanillaItemsArmor.skelemanBody, VanillaItemsArmor.skelemanLegs, VanillaItemsArmor.skelemanBoots)),
    JACK_O_MAN(() -> one(VanillaItemsArmor.jackOManHelmet, VanillaItemsArmor.jackOManBody, VanillaItemsArmor.jackOManLegs, VanillaItemsArmor.jackOManBoots)),
    SANTA(() -> one(IceikaItems.santaCap, IceikaItems.santaTunic, IceikaItems.santaPants, IceikaItems.santaBoots)),
    EDEN(() -> one(TwilightItemsArmor.edenHelmet, TwilightItemsArmor.edenChestplate, TwilightItemsArmor.edenLeggings, TwilightItemsArmor.edenBoots)),
    WILDWOOD(() -> one(TwilightItemsArmor.wildwoodHelmet, TwilightItemsArmor.wildwoodChestplate, TwilightItemsArmor.wildwoodLeggings,
        TwilightItemsArmor.wildwoodBoots)),
    APALACHIA(() -> one(TwilightItemsArmor.apalachiaHelmet, TwilightItemsArmor.apalachiaChestplate, TwilightItemsArmor.apalachiaLeggings,
        TwilightItemsArmor.apalachiaBoots)),
    SKYTHERN(() -> one(TwilightItemsArmor.skythernHelmet, TwilightItemsArmor.skythernChestplate, TwilightItemsArmor.skythernLeggings,
        TwilightItemsArmor.skythernBoots)),
    MORTUM(() -> one(TwilightItemsArmor.mortumHelmet, TwilightItemsArmor.mortumChestplate, TwilightItemsArmor.mortumLeggings, TwilightItemsArmor.mortumBoots)),
    HALITE(() -> one(TwilightItemsArmor.haliteHelmet, TwilightItemsArmor.haliteChestplate, TwilightItemsArmor.haliteLeggings, TwilightItemsArmor.haliteBoots)),
    KORMA(() -> one(ArcanaItems.kormaHelmet, ArcanaItems.kormaBody, ArcanaItems.kormaLegs, ArcanaItems.kormaBoots)),
    VEMOS(() -> one(ArcanaItems.vemosHelmet, ArcanaItems.vemosBody, ArcanaItems.vemosLegs, ArcanaItems.vemosBoots)),
    // Vethea: the main pieces with the helmet, and the heads helmet, mask, hood
    DEGRADED(() -> one(VetheaItems.degradedHelmet, VetheaItems.degradedBody, VetheaItems.degradedLegs, VetheaItems.degradedBoots),
        () -> new Item[] { VetheaItems.degradedHelmet, VetheaItems.degradedMask, VetheaItems.degradedHood }),
    FINISHED(() -> one(VetheaItems.finishedHelmet, VetheaItems.finishedBody, VetheaItems.finishedLegs, VetheaItems.finishedBoots),
        () -> new Item[] { VetheaItems.finishedHelmet, VetheaItems.finishedMask, VetheaItems.finishedHood }),
    GLISTENING(() -> one(VetheaItems.glisteningHelmet, VetheaItems.glisteningBody, VetheaItems.glisteningLegs, VetheaItems.glisteningBoots),
        () -> new Item[] { VetheaItems.glisteningHelmet, VetheaItems.glisteningMask, VetheaItems.glisteningHood }),
    DEMONIZED(() -> one(VetheaItems.demonizedHelmet, VetheaItems.demonizedBody, VetheaItems.demonizedLegs, VetheaItems.demonizedBoots),
        () -> new Item[] { VetheaItems.demonizedHelmet, VetheaItems.demonizedMask, VetheaItems.demonizedHood }),
    TORMENTED(() -> one(VetheaItems.tormentedHelmet, VetheaItems.tormentedBody, VetheaItems.tormentedLegs, VetheaItems.tormentedBoots),
        () -> new Item[] { VetheaItems.tormentedHelmet, VetheaItems.tormentedMask, VetheaItems.tormentedHood });

    /** The Vethea sets from the weakest: tier 1..5 in {@link #vetheaTier}. */
    public static final DivineSet[] VETHEA = { DEGRADED, FINISHED, GLISTENING, DEMONIZED, TORMENTED };

    private final Supplier<Item[][]> source;
    private final Supplier<Item[]> headSource;
    private volatile Item[][] variants;
    private volatile Item[] heads;

    DivineSet(Supplier<Item[][]> source) {
        this(source, null);
    }

    DivineSet(Supplier<Item[][]> source, Supplier<Item[]> heads) {
        this.source = source;
        this.headSource = heads;
    }

    private static Item[][] one(Item helmet, Item chestplate, Item leggings, Item boots) {
        return new Item[][] { { helmet, chestplate, leggings, boots } };
    }

    private Item[][] all() {
        Item[][] v = variants;
        if (v == null) variants = v = source.get();
        return v;
    }

    /** The pieces [helmet, chestplate, leggings, boots] (of a colored set - the first color); a new array. */
    public Item[] pieces() {
        return all()[0].clone();
    }

    /** All colors: [variant][helmet, chestplate, leggings, boots]; new arrays. */
    public Item[][] variants() {
        Item[][] v = all(), out = new Item[v.length][];
        for (int i = 0; i < v.length; i++) out[i] = v[i].clone();
        return out;
    }

    /**
     * Which head of the set the item is: for a Vethea set 0 helmet, 1 mask, 2 hood; for other sets 0 - the helmet. -1 - not a head of
     * this set.
     */
    public int headOf(Item item) {
        Item[] h = heads;
        if (h == null) heads = h = headSource != null ? headSource.get() : new Item[] { all()[0][0] };
        if (item == null) return -1;
        for (int i = 0; i < h.length; i++) if (h[i] == item) return i;
        return -1;
    }

    /** Whether the item is this piece (0 helmet, 1 chestplate, 2 leggings, 3 boots) of the set, of any color. */
    public boolean fits(int piece, Item item) {
        if (item == null) return false;
        for (Item[] v : all()) if (v[piece] == item) return true;
        return false;
    }

    /** Vethea tier of the set (1 degraded ... 5 tormented), 0 - not a Vethea set. */
    public int vetheaTier() {
        for (int t = 0; t < VETHEA.length; t++) if (VETHEA[t] == this) return t + 1;
        return 0;
    }
}
