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
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;

/**
 * Every coremod transformer, in the order of {@link DreCorePlugin}, runs over the real classes of the mods it patches: each target
 * that a scanned jar has must come out changed, the changed methods must pass the ASM bytecode analyzer, and every call the patch
 * adds into the add-on must name a method the add-on has. A rebuilt mod (the DivineRPG of the RedServer Magic pack is one) that
 * no longer matches a patch fails here instead of silently losing the fix in game.
 * <p>
 * Jars come from the {@code dre.testJars} path list (jars or folders, searched recursively; Gradle sets it from {@code -PtestJars},
 * by default {@code libs}). Each jar is checked on its own, so several DivineRPG builds can be checked at once. Targets in Minecraft
 * and Forge are not checked: the coremod sees them with obfuscated names that only a running game has, and 1.7.10 no longer changes.
 */
public class TransformerTargetsTest {

    private static final String DIVINE = "net.divinerpg.";

    /** Transformer (simple name) -> classes it must change in every scanned jar that has them. */
    private static final Map<String, List<String>> TARGETS = new LinkedHashMap<String, List<String>>();

    static {
        // DivineRPG
        need("AmmoTransformer", "net.divinerpg.items.base.ItemModBow", "net.divinerpg.items.base.ItemProjectileShooter",
            "net.divinerpg.items.arcana.ItemLaVekor", "net.divinerpg.items.vanilla.ItemCorruptedCannon");
        need("ArcanaTransformer", "net.divinerpg.utils.events.ArcanaHelper", "net.divinerpg.utils.events.ClientTicker",
            "net.divinerpg.client.ArcanaRenderer", "net.divinerpg.items.arcana.ItemArcanaPotion");
        need("ArmorSetTransformer", "net.divinerpg.utils.events.EventArmorFullSet");
        need("AttractorTransformer", "net.divinerpg.entities.arcana.projectile.EntityAttractor");
        need("AyeracoTransformer", "net.divinerpg.entities.vanilla.EntityAyeraco");
        need("BossStatusTransformer", "net.divinerpg.entities.base.EntityDivineRPGBoss");
        need("DiskTransformer", "net.divinerpg.items.vethea.ItemVetheanDisk");
        need("FurnaceTransformer", "net.divinerpg.blocks.base.tileentity.TileEntityInfiniteFurnace");
        need("GogglesTransformer", "net.divinerpg.items.base.ItemDivineArmor", "com.divinerpgextended.item.ItemWandererArmor");
        need("IceikaThroneTransformer", "net.divinerpg.dimensions.iceika.ChunkProviderIceika");
        need("LightningTransformer", "net.divinerpg.items.vanilla.ItemSerenadeStriker", "net.divinerpg.items.arcana.ItemStormSword");
        need("PortalTransformer", "net.divinerpg.blocks.base.portal.BlockModPortal");
        need("TeleportTransformer", "net.divinerpg.items.arcana.ItemEnderScepter", "net.divinerpg.items.vanilla.ItemTeleportationCrystal");
        need("ThrowableTransformer", "net.divinerpg.items.base.ItemThrowable", "net.divinerpg.items.vanilla.ItemVileStorm");
        need("TreeShiftTransformer", "net.divinerpg.dimensions.twilight.eden.ChunkProviderEden",
            "net.divinerpg.dimensions.twilight.wildwood.ChunkProviderWildwood", "net.divinerpg.dimensions.twilight.apalachia.ChunkProviderApalachia",
            "net.divinerpg.dimensions.twilight.skythern.ChunkProviderSkythern", "net.divinerpg.dimensions.twilight.mortum.ChunkProviderMortum");
        need("VetheaGenTransformer", "net.divinerpg.dimensions.vethea.ChunkProviderVethea");
        need("VetheaSwapTransformer", "net.divinerpg.blocks.vethea.BlockNightmareBed", "net.divinerpg.blocks.vethea.BlockVetheaPortal");
        need("VetheaTransformer", "net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable",
            "net.divinerpg.blocks.vethea.container.SlotInfusion", "net.divinerpg.entities.vethea.EntityLheiva",
            "net.divinerpg.utils.events.EventArmorTick");
        need("WatcherTransformer", "net.divinerpg.entities.vanilla.EntityTheWatcher");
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

    private static final List<IClassTransformer> CHAIN = new ArrayList<IClassTransformer>();
    private static final List<File> JARS = new ArrayList<File>();
    /** Jar -> transformer -> classes it changed there. */
    private static final Map<File, Map<String, Set<String>>> CHANGED = new LinkedHashMap<File, Map<String, Set<String>>>();
    /** Jar -> classes of the targets it has. */
    private static final Map<File, Set<String>> PRESENT = new LinkedHashMap<File, Set<String>>();
    private static final List<String> BROKEN = new ArrayList<String>();

    @BeforeClass
    public static void runChain() throws Exception {
        for (String p : System.getProperty("dre.testJars", "libs").split(File.pathSeparator)) collect(new File(p));
        List<URL> urls = new ArrayList<URL>();
        for (File j : JARS) urls.add(j.toURI().toURL());
        // the Goggles patch asks the launch class loader whether Thaumcraft is installed
        Launch.classLoader = new LaunchClassLoader(urls.toArray(new URL[0]));
        for (String name : new DreCorePlugin().getASMTransformerClass()) {
            if (name.startsWith(Dump.class.getName())) continue;
            CHAIN.add((IClassTransformer) Class.forName(name).newInstance());
        }
        Set<String> wanted = new LinkedHashSet<String>();
        for (List<String> l : TARGETS.values()) wanted.addAll(l);
        for (File jar : JARS) {
            Map<String, Set<String>> changed = new LinkedHashMap<String, Set<String>>();
            Set<String> present = new TreeSet<String>();
            for (Map.Entry<String, byte[]> e : classes(jar, wanted).entrySet()) {
                if (wanted.contains(e.getKey())) present.add(e.getKey());
                run(jar, e.getKey(), e.getValue(), changed);
            }
            if (present.isEmpty()) continue;
            CHANGED.put(jar, changed);
            PRESENT.put(jar, present);
        }
        // the add-on's own classes patched for other mods (Goggles on the Wanderer armor)
        for (String cls : wanted) {
            if (!cls.startsWith("com.divinerpgextended.")) continue;
            InputStream in = TransformerTargetsTest.class.getResourceAsStream("/" + cls.replace('.', '/') + ".class");
            if (in == null) continue;
            byte[] bytes = IOUtils.toByteArray(in);
            in.close();
            for (File jar : CHANGED.keySet()) {
                if (!has(jar, "thaumcraft.common.lib.utils.BlockUtils")) continue;
                run(jar, cls, bytes, CHANGED.get(jar));
                PRESENT.get(jar).add(cls);
            }
        }
    }

    /**
     * The classes of a jar or of a folder of compiled classes that the chain has to see: the targets and the whole of DivineRPG
     * (some patches, arcana prices and Vethea generation, touch every class that makes a call).
     */
    private static Map<String, byte[]> classes(File src, Set<String> wanted) throws IOException {
        Map<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        if (src.isDirectory()) {
            List<File> todo = new ArrayList<File>(Arrays.asList(src));
            String root = src.getPath() + File.separator;
            while (!todo.isEmpty()) {
                File f = todo.remove(todo.size() - 1);
                File[] list = f.listFiles();
                if (list != null) for (File c : list) {
                    if (c.isDirectory()) todo.add(c);
                    else if (c.getName().endsWith(".class")) {
                        String cls = c.getPath().substring(root.length(), c.getPath().length() - 6).replace(File.separatorChar, '.');
                        if (wanted.contains(cls) || cls.startsWith(DIVINE)) out.put(cls, java.nio.file.Files.readAllBytes(c.toPath()));
                    }
                }
            }
            return out;
        }
        ZipFile zip = new ZipFile(src);
        try {
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements();) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                String cls = e.getName().substring(0, e.getName().length() - 6).replace('/', '.');
                if (!wanted.contains(cls) && !cls.startsWith(DIVINE)) continue;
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
        if (f.isDirectory() && new File(f, "net/divinerpg/DivineRPG.class").isFile()) {
            JARS.add(f); // compiled DivineRPG classes (this build), read like a jar
            return;
        }
        if (f.isDirectory()) {
            File[] list = f.listFiles();
            if (list == null) return;
            Arrays.sort(list);
            for (File c : list) collect(c);
        } else if (f.getName().endsWith(".jar")) JARS.add(f);
    }

    /** The class through the whole chain, as the launcher does: who changed it, and whether the result is sound. */
    private static void run(File jar, String cls, byte[] bytes, Map<String, Set<String>> changed) {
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
        if (any) check(jar, cls, cur);
    }

    /** Patched methods pass the analyzer; calls into the add-on name existing methods. */
    private static void check(File jar, String cls, byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        for (MethodNode m : node.methods) {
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
        // inherited from a class outside the add-on (FastTeleporter extends DivineTeleporter): taken on trust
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
        // built-in goggles are patched in only when Thaumcraft is installed
        boolean thaumcraft = Launch.classLoader.getResource("thaumcraft/api/IGoggles.class") != null;
        for (File jar : PRESENT.keySet()) {
            Map<String, Set<String>> changed = CHANGED.get(jar);
            int n = 0;
            for (Map.Entry<String, List<String>> t : TARGETS.entrySet()) {
                if ("GogglesTransformer".equals(t.getKey()) && !thaumcraft) continue;
                for (String cls : t.getValue()) {
                    if (!has(jar, cls)) continue;
                    seen.add(t.getKey() + " " + cls);
                    Set<String> done = changed.get(t.getKey());
                    if (done != null && done.contains(cls)) n++;
                    else missed.add(jar.getName() + ": " + t.getKey() + " did not patch " + cls);
                }
            }
            report.append(jar.getName()).append(": ").append(n).append(" targets patched; ");
        }
        // DivineRPG jars: every Divine target must be there - a moved or renamed class is a lost fix too
        for (File jar : PRESENT.keySet()) {
            if (!isDivine(jar)) continue;
            for (Map.Entry<String, List<String>> t : TARGETS.entrySet())
                for (String cls : t.getValue())
                    if (cls.startsWith(DIVINE) && !has(jar, cls)) missed.add(jar.getName() + ": no " + cls + " for " + t.getKey());
        }
        System.out.println("Transformer targets: " + report);
        for (Map.Entry<String, List<String>> t : TARGETS.entrySet())
            for (String cls : t.getValue())
                if (!seen.contains(t.getKey() + " " + cls)) System.out.println("Transformer targets: not checked, no jar has " + cls + " (" + t.getKey() + ")");
        if (!missed.isEmpty()) fail(missed.size() + " targets not patched:\n" + join(missed));
    }

    private static boolean isDivine(File jar) {
        if (jar.isDirectory()) return new File(jar, "net/divinerpg/DivineRPG.class").isFile();
        try {
            ZipFile z = new ZipFile(jar);
            try {
                return z.getEntry("net/divinerpg/DivineRPG.class") != null;
            } finally {
                z.close();
            }
        } catch (IOException e) {
            return false;
        }
    }

    @Test
    public void patchedClassesVerifyAndCallExistingHooks() {
        if (!BROKEN.isEmpty()) fail(BROKEN.size() + " problems:\n" + join(BROKEN));
    }

    @Test
    public void wholeDivinePatchesTouchTheCallers() {
        // arcana prices go through the add-on rules in every caller of ArcanaHelper, Vethea generation in its decoration classes
        for (File jar : PRESENT.keySet()) {
            if (!isDivine(jar)) continue;
            Set<String> arcana = CHANGED.get(jar).get("ArcanaUseTransformer"), vethea = CHANGED.get(jar).get("VetheaGenTransformer");
            assertTrue(jar.getName() + ": arcana spending patched in " + arcana, arcana != null && arcana.size() >= 10);
            assertTrue(jar.getName() + ": Vethea generation patched in " + vethea, vethea != null && vethea.size() >= 10);
        }
    }

    private static String join(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (String s : l) b.append("  ").append(s).append('\n');
        return b.toString();
    }
}
