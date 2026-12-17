package com.divinerpgextended.asm;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.launchwrapper.LaunchClassLoader;

import org.apache.commons.io.IOUtils;
import org.junit.BeforeClass;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;

import com.divinerpgextended.arch.DivineBoundaryTest;

/**
 * Every coremod transformer, in the order of {@link DreCorePlugin}, runs over the real classes of the mods it patches: each target
 * that a scanned jar has must come out changed, the changed methods must pass the ASM bytecode analyzer (and no method may be there
 * twice), and every call the patch adds into the add-on must name a method the add-on has. A new version of a mod that no longer
 * matches a patch fails here instead of silently losing the fix in game.
 * <p>
 * Jars come from the {@code dre.testJars} path list (jars or folders, searched recursively; Gradle sets it from {@code -PtestJars},
 * by default {@code libs}), each checked on its own. Targets in Minecraft and Forge are not checked: the coremod sees them with
 * obfuscated names that only a running game has, and 1.7.10 no longer changes. The Goggles patch, which applies only with Thaumcraft,
 * is expected when a scanned jar has Thaumcraft.
 * <p>
 * DivineRPG: the admin runs his build of 1.4.2.3 (1.4.1.5 until 17.12.2026) and may take some of the redserver-fixes commits, so every
 * scanned jar with net/divinerpg classes (the Magic client's DivineRPG-1.4.2.3.jar, the CurseForge one, the modpack's
 * DivineRPG-1.4.1.5.jar, a fixes build) is a DivineRPG of its own: it must have every Divine target, the arcana
 * patch must take over every reserve constant and the spend there, and every DivineRPG line of the access transformer must name a
 * member it has (FML skips a line whose member is missing without a word; a dev jar with MCP names is not checked for that).
 * <p>
 * The temporary bridges ({@link Bridge}) are checked per DivineRPG jar against a check of the fix of their own ({@link #hasFix}, not
 * the fingerprints): a class that already has the fix is left alone, a class of a known release (1.4.1.5, 1.4.2.3: upstream and the
 * admin's builds) that lacks it is patched, and a patched class has the fix. Other DivineRPG versions are reported, not required.
 */
public class TransformerTargetsTest {

    /** Transformer (simple name) -> classes it must change in every scanned jar that has them. */
    private static final Map<String, List<String>> TARGETS = new LinkedHashMap<String, List<String>>();
    /** Patches its target only when Thaumcraft is installed (it asks the launch class loader). */
    private static final String GOGGLES = "GogglesTransformer";

    static {
        // DivineRPG
        need("ArcanaTransformer", "net.divinerpg.utils.events.ArcanaHelper", "net.divinerpg.utils.events.ClientTicker", "net.divinerpg.client.ArcanaRenderer");
        need(GOGGLES, "net.divinerpg.items.base.ItemDivineArmor");
        // other mods of the modpack
        need("AreaBreakTransformer", "WayofTime.alchemicalWizardry.common.items.BoundPickaxe", "WayofTime.alchemicalWizardry.common.items.BoundAxe",
            "WayofTime.alchemicalWizardry.common.items.BoundShovel", "vazkii.botania.common.item.equipment.tool.ToolCommons",
            "thaumcraft.common.lib.utils.BlockUtils", "bspkrs.treecapitator.Treecapitator");
        need("BaublesTransformer", "baubles.common.event.EventHandlerEntity", "baubles.api.BaublesApi");
        need("BiomeMutationTransformer", "biomesoplenty.common.world.layer.GenLayerMutationBOP");
        need("BiomeRitualTransformer", "WayofTime.alchemicalWizardry.common.rituals.RitualEffectBiomeChanger");
        need("MorphModelTransformer", "morph.client.model.ModelHelper");
        need("MoverTransformer", "WayofTime.alchemicalWizardry.common.tileEntity.TETeleposer",
            "thaumic.tinkerer.common.item.foci.ItemFocusDislocation");
    }

    private static void need(String transformer, String... classes) {
        TARGETS.put(transformer, Arrays.asList(classes));
    }

    /**
     * The arcana patch on each DivineRPG: {class, method, the ArcanaHooks method it must call there, the reserve constant that must be
     * gone from the whole class (null - none)}. A constant left anywhere in the class means this Divine caps the bar where the patch
     * does not reach (a build that moved the cap into a method of its own, for one).
     */
    private static final String[][] ARCANA = {
        { "net.divinerpg.utils.events.ArcanaHelper", "updateAllBars", "max", "200.0" },
        { "net.divinerpg.utils.events.ArcanaHelper", "useBar", "useBar", null },
        { "net.divinerpg.utils.events.ClientTicker", "tickClient", "clientMax", "200.0" },
        { "net.divinerpg.client.ArcanaRenderer", "onTickRender", "clientScale", "25.0" } };
    private static final String ARCANA_HOOKS = "com/divinerpgextended/asm/hooks/ArcanaHooks";

    private static final List<IClassTransformer> CHAIN = new ArrayList<IClassTransformer>();
    private static final List<File> JARS = new ArrayList<File>();
    /** Jar -> transformer -> classes it changed there. */
    private static final Map<File, Map<String, Set<String>>> CHANGED = new LinkedHashMap<File, Map<String, Set<String>>>();
    /** Jar -> classes of the targets it has. */
    private static final Map<File, Set<String>> PRESENT = new LinkedHashMap<File, Set<String>>();
    /** Jar -> class -> its bytes after the whole chain, for the classes the chain changed. */
    private static final Map<File, Map<String, byte[]>> PATCHED = new LinkedHashMap<File, Map<String, byte[]>>();
    /** The bridges of the chain; jar -> class -> its bytes as the jar has them, for the bridges' target classes. */
    private static final List<BridgeTransformer> BRIDGES = new ArrayList<BridgeTransformer>();
    private static final Map<File, Map<String, byte[]>> RAW = new LinkedHashMap<File, Map<String, byte[]>>();
    /** DivineRPG jars (with net/divinerpg classes) -> DivineRPG's version in them. */
    private static final Map<File, String> DIVINE = new LinkedHashMap<File, String>();
    /**
     * DivineRPG versions whose release jars the bridges know (Reference.MOD_VERSION): 1.4.1.5, the CurseForge 1.4.2.3 (it says 1.4.2)
     * and the admin's build of 1.4.2.3.
     */
    private static final Set<String> RELEASES = new HashSet<String>(Arrays.asList("1.4.1.5", "1.4.2", "1.4.2.3"));
    /** DivineRPG jars with MCP names, not reobfuscated (the dev jar the add-on compiles against): the game never sees them. */
    private static final Set<File> DEOBF = new LinkedHashSet<File>();
    private static final List<String> BROKEN = new ArrayList<String>();

    @BeforeClass
    public static void runChain() throws Exception {
        for (String p : System.getProperty("dre.testJars", "libs").split(File.pathSeparator)) collect(new File(p));
        // the Goggles patch asks the launch class loader whether Thaumcraft is installed: here it sees the scanned jars
        List<URL> urls = new ArrayList<URL>();
        for (File j : JARS) urls.add(j.toURI().toURL());
        Launch.classLoader = new LaunchClassLoader(urls.toArray(new URL[0]));
        for (String name : new DreCorePlugin().getASMTransformerClass()) {
            if (name.startsWith(Dump.class.getName())) continue;
            IClassTransformer t = (IClassTransformer) Class.forName(name).newInstance();
            CHAIN.add(t);
            if (t instanceof BridgeTransformer) BRIDGES.add((BridgeTransformer) t);
        }
        Set<String> wanted = new LinkedHashSet<String>(), bridged = new LinkedHashSet<String>();
        for (List<String> l : TARGETS.values()) wanted.addAll(l);
        for (BridgeTransformer b : BRIDGES) bridged.addAll(b.targets());
        wanted.addAll(bridged);
        for (File jar : JARS) {
            String divine = divineVersion(jar);
            if (divine != null) DIVINE.put(jar, divine);
            if (divine != null && !reobfuscated(jar)) DEOBF.add(jar);
            Map<String, Set<String>> changed = new LinkedHashMap<String, Set<String>>();
            Map<String, byte[]> patched = new LinkedHashMap<String, byte[]>(), raw = new LinkedHashMap<String, byte[]>();
            Set<String> present = new TreeSet<String>();
            for (Map.Entry<String, byte[]> e : classes(jar, wanted).entrySet()) {
                if (bridged.contains(e.getKey())) raw.put(e.getKey(), e.getValue());
                else present.add(e.getKey());
                run(jar, e.getKey(), e.getValue(), changed, patched);
            }
            if (present.isEmpty() && divine == null) continue;
            CHANGED.put(jar, changed);
            PRESENT.put(jar, present);
            PATCHED.put(jar, patched);
            RAW.put(jar, raw);
        }
    }

    /** DivineRPG's version in a jar (Reference.MOD_VERSION: the mcmod.info of 1.4.1.5 says 1.4.1.4); null - no DivineRPG classes. */
    private static String divineVersion(File jar) throws IOException {
        ZipFile zip = new ZipFile(jar);
        try {
            boolean divine = false;
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements() && !divine;)
                divine = en.nextElement().getName().startsWith("net/divinerpg/");
            if (!divine) return null;
            ClassNode ref = read(zip, "net/divinerpg/libs/Reference.class");
            if (ref != null) for (FieldNode f : ref.fields) if ("MOD_VERSION".equals(f.name) && f.value != null) return f.value.toString();
            return "unknown";
        } finally {
            zip.close();
        }
    }

    /**
     * A release build: its entities override Entity.onUpdate under the SRG name func_70071_h_; a dev jar has the MCP name onUpdate
     * there (MCP leaves other methods func_..., so any func_ name does not tell).
     */
    private static boolean reobfuscated(File jar) throws IOException {
        ZipFile zip = new ZipFile(jar);
        try {
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements();) {
                String name = en.nextElement().getName();
                if (!name.startsWith("net/divinerpg/") || !name.endsWith(".class")) continue;
                for (MethodNode m : read(zip, name).methods) if ("func_70071_h_".equals(m.name) && "()V".equals(m.desc)) return true;
            }
            return false;
        } finally {
            zip.close();
        }
    }

    /** A class of a jar without its code (null - the jar has no such class). */
    private static ClassNode read(ZipFile zip, String entry) throws IOException {
        ZipEntry e = zip.getEntry(entry);
        if (e == null) return null;
        ClassNode n = new ClassNode();
        InputStream in = zip.getInputStream(e);
        try {
            new ClassReader(in).accept(n, ClassReader.SKIP_CODE);
        } finally {
            in.close();
        }
        return n;
    }

    /** The target classes a jar has. */
    private static Map<String, byte[]> classes(File jar, Set<String> wanted) throws IOException {
        Map<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        ZipFile zip = new ZipFile(jar);
        try {
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements();) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                String cls = e.getName().substring(0, e.getName().length() - 6).replace('/', '.');
                if (!wanted.contains(cls)) continue;
                InputStream in = zip.getInputStream(e);
                out.put(cls, IOUtils.toByteArray(in));
                in.close();
            }
        } finally {
            zip.close();
        }
        return out;
    }

    private static boolean has(File jar, String cls) {
        return PRESENT.get(jar).contains(cls);
    }

    private static void collect(File f) {
        if (f.isDirectory()) {
            File[] list = f.listFiles();
            if (list == null) return;
            Arrays.sort(list);
            for (File c : list) collect(c);
        } else if (f.getName().endsWith(".jar")) JARS.add(f);
    }

    /** The class through the whole chain, as the launcher does: who changed it, and whether the result is sound. */
    private static void run(File jar, String cls, byte[] bytes, Map<String, Set<String>> changed, Map<String, byte[]> patched) {
        byte[] cur = bytes;
        boolean any = false;
        for (IClassTransformer t : CHAIN) {
            byte[] out = t.transform(cls, cls, cur);
            if (out == cur) continue;
            any = true;
            String key = t.getClass().getSimpleName();
            if (!changed.containsKey(key)) changed.put(key, new TreeSet<String>());
            changed.get(key).add(cls);
            cur = out;
        }
        if (!any) return;
        patched.put(cls, cur);
        check(jar, cls, cur);
    }

    /** Patched methods pass the analyzer and are there once (a method Divine already had would not load); calls into the add-on name existing methods. */
    private static void check(File jar, String cls, byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        Set<String> declared = new TreeSet<String>();
        for (MethodNode m : node.methods) {
            if (!declared.add(m.name + m.desc)) BROKEN.add(jar.getName() + ": " + cls + "." + m.name + m.desc + " is there twice");
            if (m.instructions.size() == 0) continue;
            try {
                new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, m);
            } catch (AnalyzerException e) {
                BROKEN.add(jar.getName() + ": " + cls + "." + m.name + m.desc + " does not verify: " + e.getMessage());
            }
            for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
                if (!(i instanceof MethodInsnNode)) continue;
                MethodInsnNode c = (MethodInsnNode) i;
                if (!c.owner.startsWith("com/divinerpgextended/")) continue;
                if (!declares(c.owner, c.name, c.desc))
                    BROKEN.add(jar.getName() + ": " + cls + "." + m.name + " calls " + c.owner + "." + c.name + c.desc + ", the add-on has no such method");
            }
        }
    }

    private static final Map<String, ClassNode> OWN = new LinkedHashMap<String, ClassNode>();

    /** The add-on class (read as bytes, not loaded: no static initializers of game classes) or one of its superclasses declares the method. */
    private static boolean declares(String owner, String name, String desc) {
        String o = owner;
        while (o.startsWith("com/divinerpgextended/")) {
            ClassNode n = own(o);
            if (n == null) return false;
            for (MethodNode m : n.methods) if (m.name.equals(name) && m.desc.equals(desc)) return true;
            if ("<init>".equals(name)) return false; // constructors are not inherited
            o = n.superName;
        }
        // inherited from a class outside the add-on (TwilightTeleporter extends DivineTeleporter): taken on trust
        return !"java/lang/Object".equals(o);
    }

    private static ClassNode own(String name) {
        if (OWN.containsKey(name)) return OWN.get(name);
        ClassNode n = null;
        InputStream in = TransformerTargetsTest.class.getResourceAsStream("/" + name + ".class");
        if (in != null) {
            try {
                n = new ClassNode();
                new ClassReader(in).accept(n, ClassReader.SKIP_CODE);
                in.close();
            } catch (IOException e) {
                n = null;
            }
        }
        OWN.put(name, n);
        return n;
    }

    @Test
    public void everyTargetInEveryJarIsPatched() {
        assertTrue("no jar with patch targets among " + JARS + " (dre.testJars)", !PRESENT.isEmpty());
        List<String> missed = new ArrayList<String>();
        StringBuilder report = new StringBuilder();
        Set<String> seen = new TreeSet<String>();
        boolean thaumcraft = Launch.classLoader.getResource("thaumcraft/api/IGoggles.class") != null;
        for (File jar : PRESENT.keySet()) {
            Map<String, Set<String>> changed = CHANGED.get(jar);
            int n = 0;
            for (Map.Entry<String, List<String>> t : TARGETS.entrySet()) {
                if (GOGGLES.equals(t.getKey()) && !thaumcraft) continue; // built-in goggles exist only with Thaumcraft
                for (String cls : t.getValue()) {
                    if (!has(jar, cls)) {
                        if (DIVINE.containsKey(jar) && cls.startsWith("net.divinerpg."))
                            missed.add(jar.getName() + ": this DivineRPG has no " + cls + " - " + t.getKey() + " cannot patch it");
                        continue;
                    }
                    seen.add(t.getKey() + " " + cls);
                    Set<String> done = changed.get(t.getKey());
                    if (done != null && done.contains(cls)) n++;
                    else missed.add(jar.getName() + ": " + t.getKey() + " did not patch " + cls);
                }
            }
            report.append(jar.getName()).append(": ").append(n).append(" targets patched; ");
        }
        System.out.println("Transformer targets: " + report);
        for (Map.Entry<String, List<String>> t : TARGETS.entrySet())
            for (String cls : t.getValue())
                if (!seen.contains(t.getKey() + " " + cls)) System.out.println("Transformer targets: not checked, no jar has " + cls + " (" + t.getKey() + ")");
        if (!missed.isEmpty()) fail(missed.size() + " targets not patched:\n" + join(missed));
    }

    @Test
    public void patchedClassesVerifyAndCallExistingHooks() {
        if (!BROKEN.isEmpty()) fail(BROKEN.size() + " problems:\n" + join(BROKEN));
    }

    /** On every DivineRPG the arcana patch calls its hooks where it should and leaves none of Divine's reserve constants behind. */
    @Test
    public void arcanaPatchTakesTheWholeBarOnEveryDivineJar() {
        List<String> problems = new ArrayList<String>();
        for (File jar : DIVINE.keySet()) {
            for (String[] a : ARCANA) {
                byte[] bytes = PATCHED.get(jar).get(a[0]);
                if (bytes == null) continue; // not changed at all: everyTargetInEveryJarIsPatched names it
                ClassNode node = new ClassNode();
                new ClassReader(bytes).accept(node, 0);
                boolean calls = false;
                for (MethodNode m : node.methods) {
                    for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
                        if (m.name.equals(a[1]) && i instanceof MethodInsnNode && ARCANA_HOOKS.equals(((MethodInsnNode) i).owner)
                            && a[2].equals(((MethodInsnNode) i).name)) calls = true;
                        if (a[3] != null && i instanceof LdcInsnNode && ((LdcInsnNode) i).cst instanceof Float && a[3].equals(((LdcInsnNode) i).cst.toString()))
                            problems.add(jar.getName() + ": " + a[0] + "." + m.name + " still has Divine's " + a[3] + " - the patch does not reach it");
                    }
                }
                if (!calls) problems.add(jar.getName() + ": " + a[0] + "." + a[1] + " does not call ArcanaHooks." + a[2]);
            }
        }
        if (!problems.isEmpty()) fail(problems.size() + " problems of the arcana patch:\n" + join(problems));
    }

    /**
     * The temporary bridges on every DivineRPG jar. Whether a class has the fix is found by {@link #hasFix}, not by the fingerprints the
     * bridges decide by: where DivineRPG has the fix the bridge must leave the class alone (nothing applied twice), on a release
     * DivineRPG release ({@link #RELEASES}) without the fix it must patch it, and a class it patched must have the fix. The jars
     * ~/mc/tools/build_mod.sh scans are the known originals (1.4.1.5: the upstream release of the modpack's server folder and the admin's
     * own build; 1.4.2.3: the CurseForge release and the admin's build of the Magic client) and the build of the redserver fixes: bridged
     * where the class lacks the fix, none on the fixes build. A release of any other build fails here until its fingerprints are recorded.
     * Other jars (a dev jar with MCP names, other versions) are reported only.
     */
    @Test
    public void bridgesApplyExactlyWhereDivineLacksTheFix() {
        assertTrue("no DivineRPG jar among " + JARS + " (dre.testJars)", !DIVINE.isEmpty());
        List<String> problems = new ArrayList<String>();
        StringBuilder report = new StringBuilder();
        for (Map.Entry<File, String> d : DIVINE.entrySet()) {
            File jar = d.getKey();
            String where = label(jar);
            boolean strict = RELEASES.contains(d.getValue());
            report.append(where).append(" (DivineRPG ").append(d.getValue()).append("):");
            if (DEOBF.contains(jar)) { // MCP names: no 1.4.1.5 fingerprint matches, every bridge stands down, the fix checks cannot read it
                report.append(" MCP names, not checked; ");
                continue;
            }
            for (BridgeTransformer b : BRIDGES) {
                String name = b.getClass().getSimpleName();
                Set<String> done = CHANGED.get(jar).get(name);
                int patched = 0, had = 0, lacks = 0, found = 0;
                List<String> unbridged = new ArrayList<String>();
                for (String cls : b.targets()) {
                    byte[] raw = RAW.get(jar).get(cls);
                    if (raw == null) {
                        if (strict) problems.add(where + ": this DivineRPG has no " + cls + " - " + name + " cannot bridge it");
                        continue;
                    }
                    found++;
                    byte[] after = PATCHED.get(jar).get(cls);
                    boolean before = hasFix(name, cls, node(raw)), changed = done != null && done.contains(cls);
                    if (before && changed) problems.add(where + ": " + name + " patched " + cls + ", which already has the fix");
                    if (!before && !changed && strict) problems.add(where + ": " + name + " left " + cls + " without the fix");
                    if (changed && !hasFix(name, cls, node(after))) problems.add(where + ": " + name + " patched " + cls + ", the fix is not there");
                    if (changed) patched++;
                    else if (before) had++;
                    else { lacks++; unbridged.add(cls.substring(cls.lastIndexOf('.') + 1)); }
                }
                report.append(' ').append(name).append(' ').append(found == 0 ? "no targets" : patched == found ? "bridged"
                    : had == found ? "skipped (has the fix)"
                    : "bridged " + patched + ", has the fix " + had + ", lacks it unbridged " + lacks + " " + unbridged)
                    .append(found > 1 ? " [" + found + " classes]" : "").append(';');
            }
            report.append(' ');
        }
        System.out.println("Bridges: " + report);
        if (!problems.isEmpty()) fail(problems.size() + " problems of the temporary bridges:\n" + join(problems));
    }

    /** A jar as "folder/subfolder/name": the modpack's and the Magic client's DivineRPG jars have the same name. */
    private static String label(File jar) {
        File p = jar.getParentFile(), pp = p == null ? null : p.getParentFile();
        return (pp == null ? "" : pp.getName() + "/") + (p == null ? "" : p.getName() + "/") + jar.getName();
    }

    /**
     * Whether a bridge's target class has its fix, by what the fix does (not by fingerprints): no bucket in the furnace's extract rule,
     * the boss interface, no tree placed from the chunk corner, no direct World block call left in the Vethea decoration methods, the
     * swap and the belt check either gone from the method or behind a boolean setting of DivineRPG's ConfigurationHelper.
     */
    static boolean hasFix(String bridge, String cls, ClassNode n) {
        if ("FurnaceTransformer".equals(bridge)) {
            MethodNode m = Bridge.method(n, FurnaceTransformer.EXTRACT);
            for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext())
                if (i instanceof FieldInsnNode && "field_151133_ar".equals(((FieldInsnNode) i).name)) return false; // Items.bucket
            return true;
        }
        if ("BossStatusTransformer".equals(bridge)) return n.interfaces.contains(BossStatusTransformer.BOSS);
        if ("TreeShiftTransformer".equals(bridge)) return TreeShiftTransformer.unshifted(Bridge.method(n, TreeShiftTransformer.POPULATE)).isEmpty();
        if ("VetheaGenTransformer".equals(bridge)) {
            for (String entry : VetheaGenTransformer.methods(VetheaGenTransformer.row(cls))) {
                MethodNode m = Bridge.method(n, entry.substring(0, entry.indexOf(' ')));
                if (m != null && !VetheaGenTransformer.worldCalls(m).isEmpty()) return false;
            }
            return true;
        }
        if ("VetheaSwapTransformer".equals(bridge)) {
            String entry = VetheaSwapTransformer.entry(cls);
            MethodNode m = Bridge.method(n, entry.substring(0, entry.indexOf(' ')));
            return VetheaSwapTransformer.swapCalls(m).isEmpty() || readsSetting(m);
        }
        if ("LheivaTransformer".equals(bridge)) {
            MethodNode m = Bridge.method(n, LheivaTransformer.HURT);
            return LheivaTransformer.beltChecks(m).isEmpty() || readsSetting(m);
        }
        throw new IllegalArgumentException("no fix check for the bridge " + bridge);
    }

    /** The method reads a boolean setting of DivineRPG's config (ConfigurationHelper). */
    private static boolean readsSetting(MethodNode m) {
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() != Opcodes.GETSTATIC) continue;
            FieldInsnNode f = (FieldInsnNode) i;
            if ("net/divinerpg/utils/config/ConfigurationHelper".equals(f.owner) && "Z".equals(f.desc)) return true;
        }
        return false;
    }

    private static ClassNode node(byte[] bytes) {
        ClassNode n = new ClassNode();
        new ClassReader(bytes).accept(n, 0);
        return n;
    }

    /**
     * Every DivineRPG line of the access transformer names a class and member that every DivineRPG release jar has. FML skips a line
     * whose member is missing without a word, and the add-on's code that uses the member fails only when it runs (IllegalAccessError).
     * A Divine field that shadows a Minecraft field has its SRG name there. A dev jar (MCP names) is not checked: the add-on compiles
     * against it, with the lines applied by tools/divine_dev_jar.sh.
     */
    @Test
    public void accessTransformerNamesMembersOfEveryDivineJar() throws IOException {
        assertTrue("no DivineRPG jar among " + JARS + " (dre.testJars)", !DIVINE.isEmpty());
        List<String> lines = DivineBoundaryTest.divineAtLines();
        List<String> missing = new ArrayList<String>();
        StringBuilder report = new StringBuilder();
        for (Map.Entry<File, String> d : DIVINE.entrySet()) {
            File jar = d.getKey();
            if (DEOBF.contains(jar)) {
                report.append(jar.getName()).append(" (DivineRPG ").append(d.getValue()).append(", MCP names): ")
                    .append(PRESENT.get(jar).size()).append(" patch targets, AT not checked; ");
                continue;
            }
            int found = 0;
            ZipFile zip = new ZipFile(jar);
            try {
                for (String l : lines) {
                    String why = atMissing(zip, l);
                    if (why == null) found++;
                    else missing.add(jar.getName() + ": " + l + " - " + why);
                }
            } finally {
                zip.close();
            }
            report.append(jar.getName()).append(" (DivineRPG ").append(d.getValue()).append("): ").append(PRESENT.get(jar).size())
                .append(" patch targets, ").append(found).append(" of ").append(lines.size()).append(" AT lines found; ");
        }
        System.out.println("Divine jars: " + report);
        if (!missing.isEmpty()) fail(missing.size() + " access transformer lines name nothing:\n" + join(missing));
    }

    /** Why an AT line ("access class [field | method(desc) | * | *()]") names nothing in the jar; null - it names a class and member there. */
    private static String atMissing(ZipFile zip, String line) throws IOException {
        String[] w = line.split(" ");
        ClassNode n = read(zip, w[1].replace('.', '/') + ".class");
        if (n == null) return "no class " + w[1];
        if (w.length < 3) return null;
        String member = w[2];
        int p = member.indexOf('(');
        if (p < 0) {
            for (FieldNode f : n.fields) if ("*".equals(member) || f.name.equals(member)) return null;
            return "no field " + member;
        }
        String name = member.substring(0, p), desc = member.substring(p);
        for (MethodNode m : n.methods) if ("*".equals(name) || m.name.equals(name) && m.desc.equals(desc)) return null;
        return "no method " + member;
    }

    private static String join(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (String s : l) b.append("  ").append(s).append('\n');
        return b.toString();
    }
}
