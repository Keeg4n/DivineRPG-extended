package com.divinerpgextended.arch;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.Test;

import com.divinerpgextended.arch.SourceTree.Source;

/**
 * The layers of the add-on's packages (docs/ARCHITECTURE.md, "Layers and packages"): a file uses its own top-level package and the
 * packages of the layers below its own, never one above. The feature packages make one layer and also use each other; how tangled they
 * are is the package cycle of MetricsRatchetTest. A use is what PackageRulesTest counts: an import or a fully qualified name in code.
 * The uses that break the rule today are listed in {@link #ALLOWED}; the list only shrinks.
 */
public class LayersTest {

    /** From the bottom; "" is the root package. A top-level package not named here is a feature package (layer {@link #FEATURES}). */
    static final List<List<String>> LAYERS = Arrays.asList(
        Arrays.asList("core"),
        Arrays.asList("compat"),
        Arrays.asList("audit"),
        Arrays.asList("util", "model", "realm"),
        Arrays.asList("registry"),
        Arrays.<String>asList(), // the feature packages
        Arrays.asList("rules", "nei", "debug", "asm"),
        Arrays.asList("client"),
        Arrays.asList("setup"),
        Arrays.asList(""));

    static final int FEATURES = 5;

    /** "file -> used class" that break the layers today. Never add a line. */
    static final List<String> ALLOWED = Arrays.asList(
        // features ask the coremod whether one of its bridges or patches is on
        "vethea/VetheaCombat.java -> asm.Bridge",
        "vethea/VetheaStash.java -> asm.Bridge",
        "weapon/WeaponLightning.java -> asm.hooks.ArcanaHooks");

    private static final Map<String, Integer> LAYER = new HashMap<String, Integer>();

    static {
        for (int i = 0; i < LAYERS.size(); i++) for (String p : LAYERS.get(i)) LAYER.put(p, i);
    }

    static int layer(String top) {
        Integer l = LAYER.get(top);
        return l == null ? FEATURES : l;
    }

    /** Every use of a package above the file's layer, or of another package of its layer outside the features, as "file -> class". */
    static Set<String> violations() throws IOException {
        Set<String> out = new TreeSet<String>();
        for (Source s : SourceTree.all()) {
            int from = layer(s.pkg());
            for (String t : PackageRulesTest.uses(s)) {
                int to = layer(PackageRulesTest.top(t));
                if (to > from || to == from && from != FEATURES) out.add(s.path + " -> " + t);
            }
        }
        return out;
    }

    @Test
    public void packagesUseOnlyLowerLayers() throws IOException {
        List<String> fresh = new ArrayList<String>();
        for (String v : violations()) if (!ALLOWED.contains(v)) fresh.add(v);
        if (!fresh.isEmpty()) {
            fail("a package uses only the layers below its own, feature packages also each other (core, compat, audit, "
                + "util/model/realm, registry, features, rules/nei/debug/asm, client, setup, the entry). Move the code down, or let the "
                + "lower one be called the other way round (an interface in core, a hook set from above). New uses:\n  "
                + String.join("\n  ", fresh));
        }
    }

    /** A listed use that is gone stays gone: its line goes. */
    @Test
    public void allowListOnlyShrinks() throws IOException {
        Set<String> now = violations();
        List<String> gone = new ArrayList<String>();
        for (String a : ALLOWED) if (!now.contains(a)) gone.add(a);
        if (!gone.isEmpty()) fail("fixed - remove from LayersTest.ALLOWED:\n  " + String.join("\n  ", gone));
    }

    /** Every package named in a layer exists, so a renamed one does not silently become a feature package. */
    @Test
    public void namedPackagesExist() throws IOException {
        Set<String> tops = new TreeSet<String>();
        for (Source s : SourceTree.all()) tops.add(s.pkg());
        for (String p : LAYER.keySet()) assertTrue("LayersTest.LAYERS names a package that is not there: " + p, tops.contains(p));
    }
}
