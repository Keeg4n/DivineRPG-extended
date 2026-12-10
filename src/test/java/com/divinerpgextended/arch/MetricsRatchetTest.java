package com.divinerpgextended.arch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

import com.divinerpgextended.arch.SourceTree.Source;

/**
 * A ratchet over habits the add-on is moving away from (see CLAUDE.md and docs/ARCHITECTURE.md). Each value is measured over the main
 * sources and compared with its threshold in {@value #FILE}, which holds the values measured when the thresholds were set. A value
 * above its threshold fails with the places that make it up; a value below it prints "lower &lt;key&gt; to &lt;n&gt;" - write the new
 * value into the file then, thresholds only go down. Raising one is a conscious edit of the file with the reason in the commit (a new
 * listener, for one).
 */
public class MetricsRatchetTest {

    static final String FILE = "src/test/resources/arch/ratchet.properties";

    /** A measured value and the places that make it up. */
    static final class Measure {

        final double value;
        final List<String> where;

        Measure(double value, List<String> where) {
            this.value = value;
            this.where = where;
        }

        Measure(List<String> where) {
            this(where.size(), where);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // the checks

    @Test
    public void fullyQualifiedNames() throws IOException {
        check("fqn_names", fqnNames());
    }

    @Test
    public void emptyCatchBlocks() throws IOException {
        check("empty_catch", emptyCatches());
    }

    @Test
    public void nbtKeysWrittenAsLiterals() throws IOException {
        check("dre_nbt_key_literals", nbtKeyLiterals());
    }

    @Test
    public void unsweptWorldAndEntityCollections() throws IOException {
        check("unswept_world_entity_collections", unswept());
    }

    @Test
    public void listenersOutsideDebug() throws IOException {
        check("subscribe_event_outside_debug", listeners());
    }

    @Test
    public void instanceofPerThousandLines() throws IOException {
        check("instanceof_per_1000_lines", instanceofDensity());
    }

    @Test
    public void largestPackageCycle() throws IOException {
        check("package_cycle_max", packageCycle());
    }

    /** The file holds exactly the measured keys. */
    @Test
    public void everyThresholdIsMeasured() throws IOException {
        assertEquals(FILE, new TreeSet<String>(Arrays.asList("fqn_names", "empty_catch", "dre_nbt_key_literals",
            "unswept_world_entity_collections", "subscribe_event_outside_debug", "instanceof_per_1000_lines", "package_cycle_max")),
            limits().stringPropertyNames());
    }

    private static Properties limits() throws IOException {
        Properties p = new Properties();
        InputStream in = MetricsRatchetTest.class.getResourceAsStream("/arch/ratchet.properties");
        assertNotNull(FILE + " is not on the test classpath", in);
        try {
            p.load(in);
        } finally {
            in.close();
        }
        return p;
    }

    private static void check(String key, Measure m) throws IOException {
        String v = limits().getProperty(key);
        assertNotNull("no threshold for " + key + " in " + FILE + ": add " + key + "=" + fmt(m.value), v);
        double limit = Double.parseDouble(v.trim());
        if (m.value > limit + 1e-9) {
            fail(key + " went up: " + fmt(m.value) + " > " + v.trim() + " (" + FILE + "). Use the add-on's way instead (CLAUDE.md); "
                + "raise the threshold only on purpose, with the reason in the commit.\n" + report(m.where));
        }
        if (m.value < limit - 1e-9) System.out.println("lower " + key + " to " + fmt(m.value) + " in " + FILE);
    }

    static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.2f", v);
    }

    /** All places when there are few, otherwise the count per file (most first): the new ones are in the files you changed. */
    private static String report(List<String> where) {
        StringBuilder b = new StringBuilder();
        if (where.size() <= 60) {
            for (String w : where) b.append("  ").append(w).append('\n');
            return b.toString();
        }
        Map<String, Integer> per = new LinkedHashMap<String, Integer>();
        for (String w : where) {
            String f = w.substring(0, w.indexOf(':'));
            Integer n = per.get(f);
            per.put(f, n == null ? 1 : n + 1);
        }
        List<Map.Entry<String, Integer>> l = new ArrayList<Map.Entry<String, Integer>>(per.entrySet());
        Collections.sort(l, (a, c) -> c.getValue() - a.getValue());
        for (Map.Entry<String, Integer> e : l.subList(0, Math.min(40, l.size()))) {
            b.append("  ").append(e.getValue()).append("  ").append(e.getKey()).append('\n');
        }
        if (l.size() > 40) b.append("  ... and ").append(l.size() - 40).append(" more files\n");
        return b.toString();
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (a) fully qualified names in code

    /** A class named with its package: the add-on's, DivineRPG's, Minecraft's or Forge's (net.minecraftforge). */
    private static final Pattern FQN = Pattern.compile(
        "\\b(?:com\\.divinerpgextended|net\\.divinerpg|net\\.minecraft(?:forge)?)(?:\\s*\\.\\s*[a-z_]\\w*)*\\s*\\.\\s*[A-Z]\\w*");

    /** Fully qualified names outside import and package lines (comments and literals do not count). */
    static Measure fqnNames() throws IOException {
        List<String> where = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            int start = 0;
            for (String line : s.bare.split("\n", -1)) {
                String t = line.trim();
                if (!t.startsWith("import ") && !t.startsWith("package ")) {
                    Matcher m = FQN.matcher(line);
                    while (m.find()) where.add(s.at(start + m.start()) + " " + m.group().replaceAll("\\s", ""));
                }
                start += line.length() + 1;
            }
        }
        return new Measure(where);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (b) empty catch blocks

    private static final Pattern CATCH = Pattern.compile("\\bcatch\\s*\\([^)]*\\)\\s*\\{");

    /** Catch blocks with nothing in them (a comment does not count). */
    static Measure emptyCatches() throws IOException {
        List<String> where = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            Matcher m = CATCH.matcher(s.bare);
            while (m.find()) {
                int end = SourceTree.blockEnd(s.bare, m.end());
                if (s.bare.substring(m.end(), end - 1).trim().isEmpty()) where.add(s.at(m.start()));
            }
        }
        return new Measure(where);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (c) NBT keys written as literals

    /** The NBTTagCompound methods that take the key first. */
    private static final Set<String> NBT_METHODS = new HashSet<String>(Arrays.asList("getInteger", "getLong", "getBoolean", "getString",
        "getDouble", "getFloat", "getByte", "getShort", "getCompoundTag", "getTagList", "getIntArray", "getByteArray", "getTag",
        "setInteger", "setLong", "setBoolean", "setString", "setDouble", "setFloat", "setByte", "setShort", "setTag", "setIntArray",
        "setByteArray", "hasKey", "removeTag"));
    /** An add-on key by its shape: "dre" and a capital (dreHome). Registry names ("DreHook") start with a capital and do not count. */
    private static final Pattern KEY_SHAPE = Pattern.compile("\"dre[A-Z]\\w*\"");
    private static final Pattern MODIFIERS = Pattern.compile("^\\s*(?:@\\w+(?:\\s*\\([^)]*\\))?\\s*)*((?:(?:public|protected|private|static|final"
        + "|transient|volatile)\\s+)*)");
    private static final Pattern ENUM_HEAD = Pattern.compile("\\benum\\s+\\w+(?:\\s+implements\\s+[\\w.,<>\\s]+)?\\s*$");
    private static final Pattern ITEM_DATA_CALL = Pattern.compile("\\bItemData\\s*\\.\\s*\\w+\\s*$");
    private static final Pattern IDENT_END = Pattern.compile("(\\w+)\\s*$");

    /**
     * "dre..." literals used as NBT keys outside a constant declaration: the key of an NBTTagCompound or ItemData call ("dre..." or
     * "Dre..."), or any literal of the key shape ("dre" + capital) that is not in a static final field or an enum constant (the tile
     * entity ids of ModBlocks have that shape too: they are saved names as well).
     */
    static Measure nbtKeyLiterals() throws IOException {
        List<String> where = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            for (int[] lit : literals(s)) {
                String text = s.code.substring(lit[0], lit[1] + 1);
                boolean dre = text.regionMatches(true, 1, "dre", 0, 3);
                if (dre && (nbtKey(s.bare, lit[0]) || KEY_SHAPE.matcher(text).matches() && !inConstant(s.bare, lit[0]))) {
                    where.add(s.at(lit[0]) + " " + text);
                }
            }
        }
        return new Measure(where);
    }

    /** [open, close] offsets of every string literal: in the bare view the quotes of string literals are the only ones left, in pairs. */
    static List<int[]> literals(Source s) {
        List<int[]> out = new ArrayList<int[]>();
        int open = -1;
        for (int i = 0; i < s.bare.length(); i++) {
            if (s.bare.charAt(i) != '"' || s.code.charAt(i) != '"') continue;
            if (open < 0) open = i;
            else {
                out.add(new int[] { open, i });
                open = -1;
            }
        }
        return out;
    }

    /** The literal at {@code at} is the key argument of an NBTTagCompound call (first) or of an ItemData call (after the stack). */
    private static boolean nbtKey(String bare, int at) {
        int i = at - 1;
        while (i >= 0 && Character.isWhitespace(bare.charAt(i))) i--;
        if (i < 0) return false;
        if (bare.charAt(i) == '(') {
            Matcher m = IDENT_END.matcher(bare.substring(Math.max(0, i - 80), i));
            return m.find() && NBT_METHODS.contains(m.group(1));
        }
        if (bare.charAt(i) != ',') return false;
        int depth = 0;
        for (; i >= 0; i--) {
            char c = bare.charAt(i);
            if (c == ')' || c == ']' || c == '}') depth++;
            else if (c == '[' || c == '{') {
                if (depth == 0) return false; // inside an initializer or a block, not in the arguments of a call
                depth--;
            } else if (c == '(') {
                if (depth == 0) return ITEM_DATA_CALL.matcher(bare.substring(Math.max(0, i - 80), i)).find();
                depth--;
            } else if (c == ';' && depth == 0) return false;
        }
        return false;
    }

    /** The literal at {@code at} is part of a static final field declaration or of the constants of an enum. */
    private static boolean inConstant(String bare, int at) {
        int paren = 0, brace = 0;
        for (int i = at - 1; i >= 0; i--) {
            char c = bare.charAt(i);
            if (c == ')') paren++;
            else if (c == '(') {
                if (paren > 0) paren--;
            } else if (c == '}') {
                if (brace > 0 || nextNonSpace(bare, i + 1) == ',') brace++; // the end of an inner array initializer
                else return declaration(bare, i + 1, at);
            } else if (c == '{') {
                if (brace > 0) brace--;
                else if (arrayInitializer(bare, i)) continue;
                else return ENUM_HEAD.matcher(bare.substring(Math.max(0, i - 200), i)).find() || declaration(bare, i + 1, at);
            } else if (c == ';' && paren == 0 && brace == 0) return declaration(bare, i + 1, at);
        }
        return false;
    }

    private static char nextNonSpace(String s, int from) {
        for (int i = from; i < s.length(); i++) if (!Character.isWhitespace(s.charAt(i))) return s.charAt(i);
        return 0;
    }

    /** The brace at {@code i} opens an array initializer: after "=", "]", "," or another "{". */
    private static boolean arrayInitializer(String s, int i) {
        for (int j = i - 1; j >= 0; j--) {
            char c = s.charAt(j);
            if (Character.isWhitespace(c)) continue;
            return c == '=' || c == ']' || c == ',' || c == '{';
        }
        return false;
    }

    /** The statement from {@code from} starts with modifiers that hold static and final. */
    private static boolean declaration(String bare, int from, int to) {
        Matcher m = MODIFIERS.matcher(bare.substring(from, to));
        if (!m.find()) return false;
        List<String> mods = Arrays.asList(m.group(1).trim().split("\\s+"));
        return mods.contains("static") && mods.contains("final");
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (d) static collections keyed by a world or an entity that nothing sweeps

    private static final Pattern STATIC_COLLECTION = Pattern.compile(
        "\\bstatic\\s+(?:(?:final|volatile|transient)\\s+)*(?:\\w+\\s*\\.\\s*)*\\w*(?:Map|Set|List|Collection|Queue|Deque|Multimap|Table)\\s*<");
    /** Key (element) types that hold a world: worlds, entities, tile entities. */
    private static final Pattern WORLD_KEY = Pattern.compile("Entity\\w*|TileEntity\\w*|World|WorldServer|WorldClient");
    private static final Pattern IDENT = Pattern.compile("[A-Za-z_]\\w*");

    /**
     * Static collections keyed by a World, an Entity or a TileEntity (the element type of a list or set) that are neither weak nor
     * touched by the world-unload or logout steps (WorldRules.worldUnload, PlayerSessions logout, the client's world unload in ClientProxy and
     * the steps they call).
     */
    static Measure unswept() throws IOException {
        Sweep sweep = new Sweep();
        List<String> where = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            Matcher m = STATIC_COLLECTION.matcher(s.bare);
            while (m.find()) {
                int lt = m.end() - 1, gt = closeAngle(s.bare, lt);
                if (gt < 0) continue;
                String key = simpleType(firstTypeArgument(s.bare.substring(lt + 1, gt)));
                if (!WORLD_KEY.matcher(key).matches()) continue;
                for (String[] d : declarators(s.bare, gt + 1)) {
                    if (d[1].toLowerCase(Locale.ROOT).contains("weak") || sweep.touches(s, d[0])) continue;
                    where.add(s.at(m.start()) + " " + d[0] + " (" + key + ")");
                }
            }
        }
        return new Measure(where);
    }

    private static int closeAngle(String s, int lt) {
        int depth = 0;
        for (int i = lt; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '<') depth++;
            else if (c == '>' && --depth == 0) return i;
            else if (c == ';' || c == '{' || c == '(') return -1;
        }
        return -1;
    }

    private static String firstTypeArgument(String args) {
        int depth = 0;
        for (int i = 0; i < args.length(); i++) {
            char c = args.charAt(i);
            if (c == '<') depth++;
            else if (c == '>') depth--;
            else if (c == ',' && depth == 0) return args.substring(0, i);
        }
        return args;
    }

    private static String simpleType(String t) {
        t = t.replaceAll("\\?\\s*(?:extends|super)\\s+", "").replaceAll("<.*", "").trim();
        return t.substring(t.lastIndexOf('.') + 1).trim();
    }

    /** {name, initializer} of each field declared from {@code from} on; empty when it is a method, not a field. */
    private static List<String[]> declarators(String s, int from) {
        List<String[]> out = new ArrayList<String[]>();
        int i = from;
        while (true) {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
            Matcher m = IDENT.matcher(s);
            if (!m.find(i) || m.start() != i) return out;
            String name = m.group();
            i = m.end();
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
            if (i >= s.length() || s.charAt(i) == '(') return Collections.emptyList();
            String init = "";
            if (s.charAt(i) == '=') {
                int depth = 0, j = i + 1;
                for (; j < s.length(); j++) {
                    char c = s.charAt(j);
                    if (c == '(' || c == '{' || c == '[' || c == '<') depth++;
                    else if (c == ')' || c == '}' || c == ']' || c == '>') depth--;
                    else if ((c == ',' || c == ';') && depth == 0) break;
                }
                init = s.substring(i + 1, j);
                i = j;
            }
            out.add(new String[] { name, init });
            if (i >= s.length() || s.charAt(i) != ',') return out;
            i++;
        }
    }

    /** What the world-unload and logout steps touch: the names in their bodies, followed into the methods they call (three levels). */
    static final class Sweep {

        private static final Pattern ROOT = Pattern.compile(
            "@SubscribeEvent(?:\\s*\\([^)]*\\))?\\s*public\\s+void\\s+\\w+\\s*\\(([^)]*)\\)\\s*\\{");
        private static final Pattern CALL = Pattern.compile("(?<![\\w.])((?:[A-Za-z_]\\w*\\s*\\.\\s*)+)([a-z]\\w*)\\s*\\(");
        private static final Pattern METHOD_REF = Pattern.compile("(?<![\\w.])((?:[A-Za-z_]\\w*\\s*\\.\\s*)*[A-Za-z_]\\w*)\\s*::\\s*([a-z]\\w*)");
        private static final Pattern LOCAL_CALL = Pattern.compile("(?<![\\w.])([a-z]\\w*)\\s*\\(");
        private static final Pattern MEMBER = Pattern.compile("\\b([A-Z]\\w*)\\s*\\.\\s*([A-Za-z_]\\w*)\\b(?!\\s*\\()");
        private static final Set<String> NOT_CALLS = new HashSet<String>(Arrays.asList("if", "for", "while", "switch", "catch", "synchronized",
            "return", "new", "this", "super", "throw", "assert"));

        /** "path#name" of every identifier in a visited body. */
        private final Set<String> names = new HashSet<String>();
        /** "Class.member" of every qualified name in a visited body. */
        private final Set<String> members = new HashSet<String>();
        private final Set<String> visited = new HashSet<String>();

        Sweep() throws IOException {
            Deque<Object[]> todo = new ArrayDeque<Object[]>();
            for (Source s : SourceTree.all()) {
                if (s.pkg().equals("debug")) continue;
                Matcher m = ROOT.matcher(s.bare);
                while (m.find()) {
                    String params = m.group(1);
                    if (params.contains("WorldEvent.Unload") || params.contains("PlayerLoggedOutEvent")) {
                        todo.add(new Object[] { s, m.end(), SourceTree.blockEnd(s.bare, m.end()), 0 });
                    }
                }
            }
            while (!todo.isEmpty()) {
                Object[] b = todo.poll();
                Source s = (Source) b[0];
                int depth = (Integer) b[3];
                String body = s.bare.substring((Integer) b[1], (Integer) b[2]);
                Matcher m = IDENT.matcher(body);
                while (m.find()) names.add(s.path + "#" + m.group());
                m = MEMBER.matcher(body);
                while (m.find()) members.add(m.group(1) + "." + m.group(2));
                if (depth >= 3) continue;
                for (Pattern p : Arrays.asList(CALL, METHOD_REF)) {
                    m = p.matcher(body);
                    while (m.find()) for (Source t : resolve(s, m.group(1))) enqueue(todo, t, m.group(2), depth + 1);
                }
                m = LOCAL_CALL.matcher(body);
                while (m.find()) if (!NOT_CALLS.contains(m.group(1))) enqueue(todo, s, m.group(1), depth + 1);
            }
        }

        private void enqueue(Deque<Object[]> todo, Source s, String method, int depth) {
            if (!visited.add(s.path + "#" + method)) return;
            Matcher m = Pattern.compile("[\\w>\\]]\\s+" + method + "\\s*\\([^()]*\\)\\s*(?:throws\\s+[\\w.,\\s]+)?\\{").matcher(s.bare);
            while (m.find()) todo.add(new Object[] { s, m.end(), SourceTree.blockEnd(s.bare, m.end()), depth });
        }

        /**
         * The add-on files a qualifier names ("ranged.RangedRoles.", "AnvilWork.Events.", "...proxy." - both proxies, "Dre.client." -
         * ClientProxy, which is core/ClientSide on a client).
         */
        private static List<Source> resolve(Source from, String qualifier) throws IOException {
            List<String> seg = new ArrayList<String>();
            for (String p : qualifier.split("\\.")) if (!p.trim().isEmpty()) seg.add(p.trim());
            List<Source> out = new ArrayList<Source>();
            if (!seg.isEmpty() && seg.get(seg.size() - 1).equals("proxy")) {
                out.add(SourceTree.get("ClientProxy.java"));
                out.add(SourceTree.get("CommonProxy.java"));
                return out;
            }
            if (seg.size() >= 2 && seg.get(seg.size() - 1).equals("client") && seg.get(seg.size() - 2).equals("Dre")) {
                out.add(SourceTree.get("ClientProxy.java"));
                return out;
            }
            int k = 0;
            while (k < seg.size() && !Character.isUpperCase(seg.get(k).charAt(0))) k++;
            if (k == seg.size()) return out;
            String name = seg.get(k);
            if (k >= 2 && seg.get(0).equals("com") && seg.get(1).equals("divinerpgextended")) {
                StringBuilder p = new StringBuilder();
                for (int i = 2; i < k; i++) p.append(seg.get(i)).append('/');
                Source s = SourceTree.get(p + name + ".java");
                if (s != null) out.add(s);
                return out;
            }
            for (Source s : SourceTree.all()) if (s.className().equals(name)) out.add(s);
            if (out.size() > 1) {
                for (Source s : out) {
                    String fq = "com.divinerpgextended." + s.path.substring(0, s.path.length() - 5).replace('/', '.');
                    if (from.raw.contains("import " + fq + ";") || s.pkg().equals(from.pkg())) return Collections.singletonList(s);
                }
            }
            return out;
        }

        /** The field of this file is named in a visited body of the same file, or as Class.field anywhere visited. */
        boolean touches(Source s, String field) {
            if (names.contains(s.path + "#" + field)) return true;
            Matcher m = Pattern.compile("\\b(?:class|enum|interface)\\s+(\\w+)").matcher(s.bare);
            while (m.find()) if (members.contains(m.group(1) + "." + field)) return true;
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (e) listeners, (f) instanceof

    private static final Pattern SUBSCRIBE = Pattern.compile("@SubscribeEvent\\b");
    private static final Pattern INSTANCEOF = Pattern.compile("\\binstanceof\\b");

    /** @SubscribeEvent outside debug/ (the debug listeners are on the buses only while someone traces). */
    static Measure listeners() throws IOException {
        List<String> where = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            if (s.pkg().equals("debug")) continue;
            Matcher m = SUBSCRIBE.matcher(s.bare);
            while (m.find()) where.add(s.at(m.start()));
        }
        return new Measure(where);
    }

    /** instanceof per 1000 lines of code (lines with code after comments are blanked). */
    static Measure instanceofDensity() throws IOException {
        List<String> where = new ArrayList<String>();
        long lines = 0;
        for (Source s : SourceTree.all()) {
            for (String l : s.code.split("\n")) if (!l.trim().isEmpty()) lines++;
            Matcher m = INSTANCEOF.matcher(s.bare);
            while (m.find()) where.add(s.at(m.start()));
        }
        return new Measure(Math.round(where.size() * 100000.0 / lines) / 100.0, where);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------
    // (g) the largest cycle of package uses

    /**
     * The top-level packages of the largest cycle of package uses (uses as PackageRulesTest and LayersTest count them): each of them
     * reaches every other one through uses, so none can be read or changed without the others. Today these are feature packages.
     */
    static Measure packageCycle() throws IOException {
        Map<String, Set<String>> g = new TreeMap<String, Set<String>>();
        for (Source s : SourceTree.all()) {
            Set<String> to = g.computeIfAbsent(s.pkg(), k -> new TreeSet<String>());
            for (String t : PackageRulesTest.uses(s)) to.add(PackageRulesTest.top(t));
        }
        List<String> best = new ArrayList<String>();
        for (List<String> c : new Tarjan(g).components) if (c.size() > best.size()) best = c;
        if (best.size() < 2) best = new ArrayList<String>();
        Collections.sort(best);
        return new Measure(best);
    }

    /** Tarjan's strongly connected components of a small graph. */
    private static final class Tarjan {

        final List<List<String>> components = new ArrayList<List<String>>();
        private final Map<String, Set<String>> g;
        private final Map<String, Integer> index = new HashMap<String, Integer>(), low = new HashMap<String, Integer>();
        private final Deque<String> stack = new ArrayDeque<String>();
        private final Set<String> onStack = new HashSet<String>();

        Tarjan(Map<String, Set<String>> g) {
            this.g = g;
            for (String v : g.keySet()) if (!index.containsKey(v)) visit(v);
        }

        private void visit(String v) {
            index.put(v, index.size());
            low.put(v, index.get(v));
            stack.push(v);
            onStack.add(v);
            for (String w : g.getOrDefault(v, Collections.<String>emptySet())) {
                if (!index.containsKey(w)) {
                    visit(w);
                    low.put(v, Math.min(low.get(v), low.get(w)));
                } else if (onStack.contains(w)) {
                    low.put(v, Math.min(low.get(v), index.get(w)));
                }
            }
            if (low.get(v).equals(index.get(v))) {
                List<String> c = new ArrayList<String>();
                String w;
                do {
                    w = stack.pop();
                    onStack.remove(w);
                    c.add(w);
                } while (!w.equals(v));
                components.add(c);
            }
        }
    }
}
