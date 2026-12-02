package com.divinerpgextended;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.divinerpgextended.arcana.ArcanaMerchant;
import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.boss.Boss;

/**
 * Enums whose number is saved: item metadata (accessories, boss eggs, halite items, twilight materials) or bits of a mask in the
 * player's persisted NBT (accessories received, bestiary chapters claimed, Arcana merchants met, Vethea gifts done). A value moved,
 * removed or inserted in the middle would hand every player other items and other progress: new values go only to the end.
 * <p>
 * The names are read without initializing the enums (several hold Divine items, which need the game): enum constants are the first
 * fields of the class, in declaration order, checked against values() where the enum can be loaded.
 */
public class SavedEnumsTest {

    static List<String> constants(String className) throws Exception {
        Class<?> c = Class.forName(className, false, SavedEnumsTest.class.getClassLoader());
        List<String> out = new ArrayList<String>();
        for (Field f : c.getDeclaredFields()) if (f.isEnumConstant()) out.add(f.getName());
        return out;
    }

    private static void savedOrder(String className, int maxCount, String... saved) throws Exception {
        List<String> now = constants(className);
        assertTrue(className + ": values go only to the end: " + now, now.size() >= saved.length);
        assertEquals(className, Arrays.asList(saved), now.subList(0, saved.length));
        assertTrue(className + ": the mask holds at most " + maxCount, now.size() <= maxCount);
    }

    /** The reading of names matches the real order where the enum loads without the game. */
    @Test
    public void namesAreReadInOrdinalOrder() throws Exception {
        for (Class<? extends Enum<?>> e : Arrays.<Class<? extends Enum<?>>> asList(Bestiary.Chapter.class,
            ArcanaMerchant.class, Boss.class)) {
            List<String> real = new ArrayList<String>();
            for (Enum<?> v : e.getEnumConstants()) real.add(v.name());
            assertEquals(e.getName(), real, constants(e.getName()));
        }
    }

    /** Item metadata of accessories and the bits of the received mask (a long). */
    @Test
    public void trinkets() throws Exception {
        savedOrder("com.divinerpgextended.trinket.Trinket", 64, "BONE_RING", "DEAD_AMULET", "BLAST_BELT", "WITHER_RING", "JACK_AMULET",
            "CARCINUS_SHELL", "ICE_BROOCH", "COLOSSUS_PAULDRON", "LICH_CROWN", "ANCIENT_CHARM", "WATCHER_EYE", "BLUE_FLAME", "DRAMIX_SEAL",
            "PARASECTA_STING", "TACKLE_BOX", "MASTER_SCABBARD", "VALOR_MEDAL", "POCKET_MAGNET", "WARM_SCARF", "DEEP_SHELL", "PHARAOH_ANKH",
            "ETERNAL_ICE_RING", "DUNGEON_LAMP", "STEADFAST_BELT", "HEART_OF_WINTER", "TIDE_ARMOR", "AYERACO_WING", "MAGIC_CARPET",
            "DREAM_WINGS_1", "DREAM_WINGS_2", "DREAM_WINGS_3", "ENDLESS_QUIVER", "DUST_POUCH", "SLICER_SLING", "HUNTER_OVERWORLD",
            "HUNTER_NETHER", "HUNTER_END", "HUNTER_ICEIKA", "HUNTER_EDEN", "HUNTER_WILDWOOD", "HUNTER_APALACHIA", "HUNTER_SKYTHERN",
            "HUNTER_MORTUM", "HUNTER_ARCANA", "HUNTER_VETHEA", "ARCANE_WARD", "CLARITY_CRYSTAL", "SUN_HALO", "LIO_FINS");
    }

    /** Bits of the claimed chapters (an int); each chapter's hunter's mark is the accessory HUNTER_ + its name. */
    @Test
    public void bestiaryChapters() throws Exception {
        savedOrder("com.divinerpgextended.bestiary.Bestiary$Chapter", 31, "OVERWORLD", "NETHER", "END", "ICEIKA", "EDEN", "WILDWOOD", "APALACHIA",
            "SKYTHERN", "MORTUM", "ARCANA", "VETHEA");
        List<String> trinkets = constants("com.divinerpgextended.trinket.Trinket");
        for (String c : constants("com.divinerpgextended.bestiary.Bestiary$Chapter")) assertTrue(c, trinkets.contains("HUNTER_" + c));
    }

    /** Bits of the merchants met (an int). */
    @Test
    public void arcanaMerchants() throws Exception {
        savedOrder("com.divinerpgextended.arcana.ArcanaMerchant", 31, "LEORNA", "VATTICUS", "DATTICON", "MERIK", "ZELUS", "GENERAL");
    }

    /** Bits of the gifts done and pending (an int); the floor gifts are also found by number (floor - 2). */
    @Test
    public void vetheaGifts() throws Exception {
        savedOrder("com.divinerpgextended.vethea.VetheaFloors$Gift", 31, "FLOOR_2", "FLOOR_3", "FLOOR_4", "HIVE_QUEEN", "QUADRO", "KAROS", "RAGLOK",
            "WRECK", "LADY_LUNA");
    }

    /** Item metadata of boss eggs, halite items and twilight materials. */
    @Test
    public void itemMetadata() throws Exception {
        savedOrder("com.divinerpgextended.item.ItemBossEgg$Boss", Short.MAX_VALUE, "CARCINUS", "SNOW_GLACON", "FROST_COLOSSUS", "LICH_KING",
            "CADILLION_EDEN", "CADILLION_WILDWOOD", "CADILLION_APALACHIA", "CADILLION_SKYTHERN", "ANCIENT_GOLEM", "WARRIOR_KING", "WIND_LORD",
            "ANCIENT_DRAMCRYX", "LIOPLEURODON");
        savedOrder("com.divinerpgextended.halite.Halite$Part", Short.MAX_VALUE, "SHARD", "INGOT", "HANDLE");
        savedOrder("com.divinerpgextended.halite.Halite$Trophy", Short.MAX_VALUE, "DEMON", "ARCHER", "TWINS", "FIEND", "VAMACHERON", "KAROT");
        savedOrder("com.divinerpgextended.halite.Halite$Spark", Short.MAX_VALUE, "DEMON", "ARCHER", "TWINS", "FIEND", "VAMACHERON", "KAROT", "DRAMIX",
            "PARASECTA", "ANCIENT_ENTITY", "JUNGLE", "SCORCHERS", "AYERACO");
        savedOrder("com.divinerpgextended.halite.Halite$Spirit", Short.MAX_VALUE, "TWILIGHT", "ARCANA", "WORLD", "NETHER", "END", "UNIVERSE");
        savedOrder("com.divinerpgextended.world.twilight.TwilightMaterial", Short.MAX_VALUE, "SUN_FEATHER", "HORN_SHARD", "GREENFEET_ROOT",
            "VEREK_FANG", "MOON_HORN", "MOSS_CORE", "GOLEM_HEART", "DUSK_HORN", "WARRIOR_SIGIL", "SKY_ESSENCE", "SKY_STRING", "CLOUD_CORE",
            "DARK_HORN", "DEMON_HEART", "SOUL_SILK");
    }
}
