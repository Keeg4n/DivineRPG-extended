package com.divinerpgextended.compat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The add-on's Thaumcraft aspects of DivineRPG and own items, blocks and mobs: assets/divinerpgextended/thaumcraft/aspects.txt, made by
 * tools/thaum_aspects.py from the aspect sheet. Plain Java without Thaumcraft; ThaumcraftAspects hands the table over to it.
 * A line is "item <registry name> <metadata> <aspect>=<amount>..." or "mob <entity name> <aspect>=<amount>..."; "#" starts a comment.
 */
public final class AspectTable {

    static final String RESOURCE = "/assets/divinerpgextended/thaumcraft/aspects.txt";
    /** Thaumcraft keeps at most this much of one aspect on an object. */
    static final int MAX_AMOUNT = 64;
    /** The largest item metadata (the ore dictionary wildcard). */
    static final int MAX_META = 32767;

    private static final Pattern WORD = Pattern.compile("[a-z]+");
    private static final Pattern NUMBER = Pattern.compile("\\d{1,5}");

    /** One object of the table: an item (registry name and metadata) or a mob (entity name), with its aspects in the sheet's order. */
    public static final class Entry {
        public final boolean mob;
        public final String id;
        /** Metadata of an item; -1 for a mob. */
        public final int meta;
        public final Map<String, Integer> aspects;

        Entry(boolean mob, String id, int meta, Map<String, Integer> aspects) {
            this.mob = mob;
            this.id = id;
            this.meta = meta;
            this.aspects = Collections.unmodifiableMap(aspects);
        }
    }

    private AspectTable() {}

    /** The table shipped in the jar. */
    public static List<Entry> load() throws IOException {
        InputStream in = AspectTable.class.getResourceAsStream(RESOURCE);
        if (in == null) throw new IOException(RESOURCE + " is not in the jar");
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return parse(r);
        }
    }

    /** All lines of a table; a malformed line, an aspect named twice or an object listed twice is an IllegalArgumentException. */
    static List<Entry> parse(BufferedReader in) throws IOException {
        List<Entry> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String raw;
        for (int n = 1; (raw = in.readLine()) != null; n++) {
            int hash = raw.indexOf('#');
            String line = (hash < 0 ? raw : raw.substring(0, hash)).trim();
            if (line.isEmpty()) continue;
            Entry e = entry(line.split("\\s+"), n, raw);
            if (!seen.add((e.mob ? "mob " : "item ") + e.id + " " + e.meta)) throw bad(n, raw, "listed twice");
            out.add(e);
        }
        return out;
    }

    private static Entry entry(String[] t, int n, String raw) {
        boolean mob = t[0].equals("mob");
        if (!mob && !t[0].equals("item")) throw bad(n, raw, "a line starts with item or mob");
        int first = mob ? 2 : 3;
        if (t.length <= first) throw bad(n, raw, "no aspects");
        if (!mob && t[1].indexOf(':') <= 0) throw bad(n, raw, "an item is named modid:name");
        int meta = mob ? -1 : number(t[2], 0, MAX_META, n, raw);
        Map<String, Integer> aspects = new LinkedHashMap<>();
        for (int i = first; i < t.length; i++) {
            int eq = t[i].indexOf('=');
            String name = eq < 0 ? "" : t[i].substring(0, eq);
            if (!WORD.matcher(name).matches()) throw bad(n, raw, "an aspect is name=amount");
            if (aspects.put(name, number(t[i].substring(eq + 1), 1, MAX_AMOUNT, n, raw)) != null) throw bad(n, raw, name + " twice");
        }
        return new Entry(mob, t[1], meta, aspects);
    }

    private static int number(String s, int min, int max, int n, String raw) {
        int v = NUMBER.matcher(s).matches() ? Integer.parseInt(s) : -1;
        if (v < min || v > max) throw bad(n, raw, "a number from " + min + " to " + max + " expected, not " + s);
        return v;
    }

    private static IllegalArgumentException bad(int n, String raw, String why) {
        return new IllegalArgumentException("aspects.txt line " + n + ": " + why + ": " + raw);
    }

    /** Registry names of the items the table lists with more than one metadata value (each keeps its own aspects). */
    static Set<String> severalMetas(List<Entry> table) {
        Map<String, Integer> metas = new HashMap<>();
        for (Entry e : table) if (!e.mob) metas.merge(e.id, 1, Integer::sum);
        Set<String> out = new HashSet<>();
        for (Map.Entry<String, Integer> m : metas.entrySet()) if (m.getValue() > 1) out.add(m.getKey());
        return out;
    }
}
