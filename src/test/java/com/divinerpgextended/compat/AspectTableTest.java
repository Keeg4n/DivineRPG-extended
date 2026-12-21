package com.divinerpgextended.compat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

/** The shipped aspect table names only aspects that exist, within Thaumcraft's limits; malformed lines are refused with their number. */
public class AspectTableTest {

    /** Thaumcraft 4.2's aspects (thaumcraft.api.aspects.Aspect) and Forbidden Magic's seven sins. */
    private static final Set<String> KNOWN = new HashSet<>(Arrays.asList("aer", "terra", "ignis", "aqua", "ordo", "perditio", "vacuos",
        "lux", "tempestas", "motus", "gelum", "vitreus", "victus", "venenum", "potentia", "permutatio", "metallum", "mortuus", "volatus",
        "tenebrae", "spiritus", "sano", "iter", "alienis", "praecantatio", "auram", "vitium", "limus", "herba", "arbor", "bestia", "corpus",
        "exanimis", "cognitio", "sensus", "humanus", "messis", "perfodio", "instrumentum", "meto", "telum", "tutamen", "fames", "lucrum",
        "fabrico", "pannus", "machina", "vinculum", "infernus", "ira", "gula", "invidia", "superbia", "desidia", "luxuria"));

    /** Thaumcraft shows at most this many aspects of an object, its own bonuses included. */
    private static final int SHOWN = 6;

    @Test
    public void shippedTable() throws IOException {
        List<AspectTable.Entry> table = AspectTable.load();
        int items = 0, mobs = 0;
        for (AspectTable.Entry e : table) {
            assertTrue(e.id, !e.aspects.isEmpty() && e.aspects.size() < SHOWN);
            for (String a : e.aspects.keySet()) assertTrue(e.id + ": unknown aspect " + a, KNOWN.contains(a));
            if (e.mob) mobs++;
            else {
                assertTrue(e.id, e.id.startsWith("divinerpg:") || e.id.startsWith("divinerpgextended:"));
                items++;
            }
        }
        // the sheet has every DivineRPG and add-on item and mob: a cut export would lose most of them
        assertTrue("items " + items, items > 1000);
        assertTrue("mobs " + mobs, mobs > 150);
    }

    @Test
    public void parsesLines() throws IOException {
        List<AspectTable.Entry> t = parse("# comment\nitem divinerpg:steel 3 metallum=2 ordo=1 # tail\n\nmob DRPGAridWarrior humanus=3\n");
        assertEquals(2, t.size());
        assertEquals("divinerpg:steel", t.get(0).id);
        assertEquals(3, t.get(0).meta);
        assertEquals(Arrays.asList("metallum", "ordo"), Arrays.asList(t.get(0).aspects.keySet().toArray()));
        assertEquals(Integer.valueOf(2), t.get(0).aspects.get("metallum"));
        assertTrue(t.get(1).mob);
        assertEquals(-1, t.get(1).meta);
    }

    @Test
    public void severalMetas() throws IOException {
        List<AspectTable.Entry> t = parse("item a:x 0 aer=1\nitem a:x 1 aer=1\nitem a:y 0 aer=1\nmob a:x aer=1\n");
        assertEquals(new HashSet<>(Arrays.asList("a:x")), AspectTable.severalMetas(t));
    }

    @Test
    public void refusesBadLines() throws IOException {
        refused("thing a:b 0 aer=1", "line 1");
        refused("item a:b 0", "no aspects");
        refused("item ab 0 aer=1", "modid:name");
        refused("item a:b x aer=1", "number");
        refused("item a:b 0 aer=0", "number");
        refused("item a:b 0 aer=65", "number");
        refused("item a:b 0 Aer=1", "name=amount");
        refused("item a:b 0 aer", "name=amount");
        refused("item a:b 0 aer=1 aer=2", "twice");
        refused("item a:b 0 aer=1\nitem a:b 0 ordo=1", "line 2: listed twice");
        refused("mob X", "no aspects");
    }

    private static void refused(String text, String part) throws IOException {
        try {
            parse(text);
            fail("accepted: " + text);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(part));
        }
    }

    private static List<AspectTable.Entry> parse(String text) throws IOException {
        return AspectTable.parse(new BufferedReader(new StringReader(text)));
    }
}
