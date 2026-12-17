package com.divinerpgextended.asm;

import java.util.Arrays;
import java.util.List;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

/**
 * The transformer of a temporary {@link Bridge}: it patches its target classes only where they are still those of a known DivineRPG release
 * - 1.4.1.5 or 1.4.2.3, upstream or the admin's build ({@link #original}) -, otherwise it leaves them untouched. Either way the decision
 * goes to the bridge, which logs it once.
 */
abstract class BridgeTransformer implements IClassTransformer, Opcodes {

    private final Bridge bridge;
    private final List<String> targets;

    BridgeTransformer(Bridge bridge, String... targets) {
        this.bridge = bridge;
        this.targets = Arrays.asList(targets);
        bridge.transformer = this;
    }

    /** The classes this bridge may patch. */
    final List<String> targets() {
        return targets;
    }

    /** Whether the class is exactly a known DivineRPG release's where this bridge changes it (fingerprints, {@link Bridge#original}). */
    abstract boolean original(String cls, ClassNode node);

    /** Patches an original class; false - it does not look as expected after all, and the class stays as it was. */
    abstract boolean patch(String cls, ClassNode node);

    @Override
    public final byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !targets.contains(transformedName)) return bytes;
        try {
            ClassNode node = read(bytes);
            if (!original(transformedName, node)) {
                bridge.skipped(transformedName);
                return bytes;
            }
            if (!patch(transformedName, node)) throw new IllegalStateException("the known code is not where the bridge expects it");
            ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(w);
            byte[] out = w.toByteArray();
            bridge.applied(transformedName);
            return out;
        } catch (Throwable t) { // a foreign class: never break its loading
            bridge.failed(transformedName, t);
            return bytes;
        }
    }

    /**
     * What the bridge will do with classes not loaded yet, judged from their bytes in the jars (the launch class loader reads them,
     * nothing is loaded): true - all original, false - some differ, null - none found.
     */
    final Boolean preview() {
        if (Launch.classLoader == null) return null;
        Boolean all = null;
        for (String cls : targets) {
            try {
                byte[] bytes = Launch.classLoader.getClassBytes(cls);
                if (bytes == null) continue;
                all = (all == null || all) && original(cls, read(bytes));
            } catch (Throwable t) { // reading a foreign class file
                return null;
            }
        }
        return all;
    }

    /** Column k of a table of strings: the target classes of a fingerprint table. */
    static String[] column(String[][] table, int k) {
        String[] out = new String[table.length];
        for (int i = 0; i < table.length; i++) out[i] = table[i][k];
        return out;
    }

    private static ClassNode read(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }
}
