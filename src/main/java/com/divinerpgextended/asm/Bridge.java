package com.divinerpgextended.asm;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Temporary bridges: DivineRPG bugs that the released add-on (up to 1.1.21) fixed with coremod patches and that are now fixed in
 * DivineRPG itself, in the redserver-fixes branch of Keeg4n/DivineRPG (FIXES-REDSERVER.md there, one commit per fix). Until the
 * server's DivineRPG has a fix, its bridge patches it in at load time; once DivineRPG has it, the bridge switches itself off.
 * <ul>
 * <li>The rule: a bridge changes a class only when every method it changes there is exactly one of the known originals: the upstream
 * releases of DivineRPG 1.4.1.5 (the jar of ~/mc/server-pack) and 1.4.2.3 (CurseForge), or the server admin's own builds of them (the
 * DivineRPG jar of the RedServer Magic client, which his server runs; 1.4.2.3 since 17.12.2026): the {@link #fingerprint} of the method
 * equals one recorded from those jars (the transformer's table). Any other bytecode (a build with the fix, a later DivineRPG, another
 * build) leaves the class untouched. The boss bridge only adds an interface: it checks that the class does not implement it yet.</li>
 * <li>One log line per bridge: "{@code <what>: bridged (temporary, until DivineRPG has the fix)}" or
 * "{@code <what>: DivineRPG differs from the known releases here (fixed build?), bridge skipped}".</li>
 * <li>What each bridge did is kept here: {@link #on} for the add-on's startup notes, {@link #summary} for the startup line of
 * compat/DivineFeatures (a class not loaded yet is judged from its bytes in the jar).</li>
 * </ul>
 * A bridge is removed once the server's DivineRPG has its fix. See docs/asm-patches.md, "Temporary bridges".
 */
public enum Bridge {

    FURNACE_SIDES("furnace sides", "Infinite furnaces for hoppers and pipes", "f853450ea"),
    BOSS_DATA("boss data", "Divine bosses as IBossDisplayData", "65ad1955b"),
    TWILIGHT_TREES("twilight trees", "Twilight trees with the +8 shift", "05cfd9e4d"),
    VETHEA_DECORATION("Vethea decoration", "Vethea decoration only in existing chunks", "ace44995b"),
    VETHEA_SWAP("Vethea swap", "No Vethea inventory swap while the add-on's nightmare is on", "44d03663a"),
    LHEIVA_BELT("L'Heiva belt", "L'Heiva hurt without the Band of Heiva Hunting", "7f40c93c4");

    private static final Logger LOG = LogManager.getLogger("divinerpgextended-core");

    /** Short name for the startup line; what it does, for its log line; the commit of redserver-fixes with the same fix. */
    public final String label, what, fix;
    /** Target classes as each bridge found them (several jars in a test, one game otherwise). */
    private final Set<String> applied = new TreeSet<>(), skipped = new TreeSet<>(), failed = new TreeSet<>();
    /** The bridge's transformer: it registers itself when the coremod makes it ({@link BridgeTransformer}). */
    BridgeTransformer transformer;

    Bridge(String label, String what, String fix) {
        this.label = label;
        this.what = what;
        this.fix = fix;
    }

    /** The bridge patched its classes (each one loaded so far), so the add-on, not DivineRPG, decides there for now. */
    public synchronized boolean on() {
        return !applied.isEmpty() && skipped.isEmpty() && failed.isEmpty();
    }

    synchronized void applied(String cls) {
        if (applied.isEmpty()) LOG.info("{}: bridged (temporary, until DivineRPG has the fix)", what);
        applied.add(cls);
    }

    synchronized void skipped(String cls) {
        if (skipped.isEmpty()) LOG.info("{}: DivineRPG differs from the known releases here (fixed build?), bridge skipped", what);
        skipped.add(cls);
    }

    synchronized void failed(String cls, Throwable t) {
        if (failed.isEmpty()) LOG.error(what + ": could not patch " + cls + ", class unchanged, bridge skipped", t);
        failed.add(cls);
    }

    /** This bridge for the startup line: bridged, skipped, partly bridged, failed, or (classes not loaded yet) what it will do. */
    synchronized String state() {
        if (!failed.isEmpty()) return "failed (see the log)";
        if (!applied.isEmpty() && !skipped.isEmpty()) return "partly bridged (" + applied.size() + " of " + (applied.size() + skipped.size()) + " classes)";
        if (!applied.isEmpty()) return "bridged";
        if (!skipped.isEmpty()) return "skipped";
        Boolean will = transformer == null ? null : transformer.preview();
        return will == null ? "not loaded" : will ? "bridges on load" : "skips on load";
    }

    /** All bridges for the startup line of compat/DivineFeatures: "furnace sides bridged, boss data bridged, ...". */
    public static String summary() {
        StringBuilder b = new StringBuilder();
        for (Bridge g : values()) b.append(b.length() == 0 ? "" : ", ").append(g.label).append(' ').append(g.state());
        return b.toString();
    }

    /**
     * Whether every method of the table is in the class with one of its recorded fingerprints. A table entry is
     * "name+desc fingerprint [fingerprint...]" (SRG names, as in DivineRPG's release jars): the fingerprint of the method in the upstream
     * DivineRPG 1.4.1.5 release, then - only where the code differs - the ones of the admin's build of 1.4.1.5, of the 1.4.2.3 release
     * and of the admin's build of 1.4.2.3 (the transformer's table says which is which).
     */
    static boolean original(ClassNode node, String... table) {
        for (String entry : table) {
            String[] w = entry.split(" ");
            MethodNode m = method(node, w[0]);
            if (m == null) return false;
            String print = fingerprint(m);
            boolean known = false;
            for (int i = 1; i < w.length; i++) known |= w[i].equals(print);
            if (!known) return false;
        }
        return true;
    }

    /** The method "name+desc" of the class, or null. */
    static MethodNode method(ClassNode node, String nameDesc) {
        for (MethodNode m : node.methods) if (nameDesc.equals(m.name + m.desc)) return m;
        return null;
    }

    /** The first 16 hex digits of the SHA-1 of {@link #normalize}. */
    public static String fingerprint(MethodNode m) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(normalize(m).getBytes(StandardCharsets.UTF_8));
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 8; i++) b.append(String.format("%02x", d[i] & 0xff));
            return b.toString();
        } catch (Exception e) { // SHA-1 is in every Java runtime
            throw new IllegalStateException(e);
        }
    }

    /**
     * A method's code as text, one instruction per line: the opcode with its operands (types, fields and methods by owner, name and
     * descriptor; constants with their type). Labels, line numbers and frames are left out; a jump or switch target and a try block
     * edge are the number of the instruction they stand before, so only what the code does counts. Exception handlers follow the
     * instructions.
     */
    public static String normalize(MethodNode m) {
        Map<LabelNode, Integer> at = new IdentityHashMap<>();
        int n = 0;
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getType() == AbstractInsnNode.LABEL) at.put((LabelNode) i, n);
            else if (i.getOpcode() >= 0) n++;
        }
        StringBuilder b = new StringBuilder();
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() < 0) continue; // labels, line numbers, frames
            b.append(i.getOpcode());
            switch (i.getType()) {
                case AbstractInsnNode.INT_INSN:
                    b.append(' ').append(((IntInsnNode) i).operand);
                    break;
                case AbstractInsnNode.VAR_INSN:
                    b.append(' ').append(((VarInsnNode) i).var);
                    break;
                case AbstractInsnNode.TYPE_INSN:
                    b.append(' ').append(((TypeInsnNode) i).desc);
                    break;
                case AbstractInsnNode.FIELD_INSN:
                    FieldInsnNode f = (FieldInsnNode) i;
                    b.append(' ').append(f.owner).append('.').append(f.name).append(' ').append(f.desc);
                    break;
                case AbstractInsnNode.METHOD_INSN:
                    MethodInsnNode c = (MethodInsnNode) i;
                    b.append(' ').append(c.owner).append('.').append(c.name).append(c.desc).append(c.itf ? " itf" : "");
                    break;
                case AbstractInsnNode.INVOKE_DYNAMIC_INSN:
                    InvokeDynamicInsnNode d = (InvokeDynamicInsnNode) i;
                    b.append(' ').append(d.name).append(d.desc).append(' ').append(d.bsm);
                    for (Object a : d.bsmArgs) b.append(' ').append(a);
                    break;
                case AbstractInsnNode.JUMP_INSN:
                    b.append(" @").append(at.get(((JumpInsnNode) i).label));
                    break;
                case AbstractInsnNode.LDC_INSN:
                    Object cst = ((LdcInsnNode) i).cst;
                    b.append(' ').append(cst.getClass() == Type.class ? "Type" : cst.getClass().getSimpleName()).append(' ').append(cst);
                    break;
                case AbstractInsnNode.IINC_INSN:
                    b.append(' ').append(((IincInsnNode) i).var).append(' ').append(((IincInsnNode) i).incr);
                    break;
                case AbstractInsnNode.TABLESWITCH_INSN:
                    TableSwitchInsnNode t = (TableSwitchInsnNode) i;
                    b.append(' ').append(t.min).append(' ').append(t.max).append(" @").append(at.get(t.dflt));
                    for (LabelNode l : t.labels) b.append(" @").append(at.get(l));
                    break;
                case AbstractInsnNode.LOOKUPSWITCH_INSN:
                    LookupSwitchInsnNode s = (LookupSwitchInsnNode) i;
                    b.append(" @").append(at.get(s.dflt));
                    for (int k = 0; k < s.keys.size(); k++) b.append(' ').append(s.keys.get(k)).append(" @").append(at.get(s.labels.get(k)));
                    break;
                case AbstractInsnNode.MULTIANEWARRAY_INSN:
                    b.append(' ').append(((MultiANewArrayInsnNode) i).desc).append(' ').append(((MultiANewArrayInsnNode) i).dims);
                    break;
                default: // plain instructions: the opcode says it all
            }
            b.append('\n');
        }
        for (TryCatchBlockNode t : m.tryCatchBlocks) {
            b.append("try @").append(at.get(t.start)).append(" @").append(at.get(t.end)).append(" @").append(at.get(t.handler))
                .append(' ').append(t.type).append('\n');
        }
        return b.toString();
    }
}
