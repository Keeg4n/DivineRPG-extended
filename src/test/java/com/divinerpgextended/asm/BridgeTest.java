package com.divinerpgextended.asm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** The fingerprint the temporary bridges decide by: what the code does counts, debug information does not. */
public class BridgeTest implements Opcodes {

    /** {@code return arg1 != 0 ? bound(16) : 0}, written with a given bound, jump layout and debug information. */
    private static MethodNode method(int bound, boolean debug) {
        MethodNode m = new MethodNode(ACC_PUBLIC, "f", "(I)I", null, null);
        LabelNode start = new LabelNode(), zero = new LabelNode(), extra = new LabelNode(), end = new LabelNode();
        m.instructions.add(start);
        if (debug) m.instructions.add(new LineNumberNode(10, start));
        m.instructions.add(new VarInsnNode(ILOAD, 1));
        m.instructions.add(new JumpInsnNode(IFEQ, zero));
        m.instructions.add(new VarInsnNode(ALOAD, 0));
        m.instructions.add(new IntInsnNode(BIPUSH, bound));
        m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL, "java/util/Random", "nextInt", "(I)I", false));
        m.instructions.add(new InsnNode(IRETURN));
        m.instructions.add(zero);
        if (debug) {
            m.instructions.add(extra); // a second label at the same place
            m.instructions.add(new LineNumberNode(11, extra));
            m.instructions.add(new FrameNode(F_SAME, 0, null, 0, null));
        }
        m.instructions.add(new InsnNode(ICONST_0));
        m.instructions.add(new InsnNode(IRETURN));
        m.instructions.add(end);
        if (debug) m.localVariables.add(new LocalVariableNode("a", "I", null, start, end, 1));
        return m;
    }

    @Test
    public void labelsLineNumbersFramesAndLocalNamesDoNotCount() {
        assertEquals(Bridge.normalize(method(16, false)), Bridge.normalize(method(16, true)));
        assertEquals(Bridge.fingerprint(method(16, false)), Bridge.fingerprint(method(16, true)));
    }

    @Test
    public void operandsCount() {
        assertNotEquals(Bridge.fingerprint(method(16, false)), Bridge.fingerprint(method(17, false)));
        MethodNode other = method(16, false);
        ((VarInsnNode) other.instructions.get(1)).var = 2; // ILOAD 2
        assertNotEquals(Bridge.fingerprint(method(16, false)), Bridge.fingerprint(other));
        MethodNode call = method(16, false);
        ((MethodInsnNode) call.instructions.get(5)).owner = "java/util/SplittableRandom";
        assertNotEquals(Bridge.fingerprint(method(16, false)), Bridge.fingerprint(call));
    }

    @Test
    public void jumpTargetsCount() {
        MethodNode a = new MethodNode(ACC_PUBLIC, "g", "(I)V", null, null), b = new MethodNode(ACC_PUBLIC, "g", "(I)V", null, null);
        LabelNode la = new LabelNode(), lb = new LabelNode();
        // a: if (x == 0) skip one NOP; b: the same instructions, the jump lands one later
        a.instructions.add(new VarInsnNode(ILOAD, 1));
        a.instructions.add(new JumpInsnNode(IFEQ, la));
        a.instructions.add(new InsnNode(NOP));
        a.instructions.add(la);
        a.instructions.add(new InsnNode(NOP));
        a.instructions.add(new InsnNode(RETURN));
        b.instructions.add(new VarInsnNode(ILOAD, 1));
        b.instructions.add(new JumpInsnNode(IFEQ, lb));
        b.instructions.add(new InsnNode(NOP));
        b.instructions.add(new InsnNode(NOP));
        b.instructions.add(lb);
        b.instructions.add(new InsnNode(RETURN));
        assertNotEquals(Bridge.fingerprint(a), Bridge.fingerprint(b));
    }

    @Test
    public void constantsCountWithTheirType() {
        MethodNode i = new MethodNode(ACC_PUBLIC, "h", "()V", null, null), f = new MethodNode(ACC_PUBLIC, "h", "()V", null, null);
        i.instructions.add(new LdcInsnNode(Integer.valueOf(200)));
        f.instructions.add(new LdcInsnNode(Float.valueOf(200)));
        assertNotEquals(Bridge.fingerprint(i), Bridge.fingerprint(f));
    }

    @Test
    public void aCompiledMethodReadWithAndWithoutDebugInformation() throws IOException {
        ClassNode full = read(0), bare = read(ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        MethodNode a = Bridge.method(full, "labelsLineNumbersFramesAndLocalNamesDoNotCount()V");
        MethodNode b = Bridge.method(bare, "labelsLineNumbersFramesAndLocalNamesDoNotCount()V");
        assertEquals(Bridge.fingerprint(a), Bridge.fingerprint(b));
        assertTrue("16 hex digits", Bridge.fingerprint(a).matches("[0-9a-f]{16}"));
    }

    @Test
    public void originalNeedsEveryMethodOfTheTableWithItsFingerprint() {
        ClassNode c = new ClassNode();
        c.methods.add(method(16, true));
        String print = Bridge.fingerprint(method(16, false));
        assertTrue(Bridge.original(c, "f(I)I " + print));
        assertFalse("another fingerprint", Bridge.original(c, "f(I)I " + Bridge.fingerprint(method(8, false))));
        assertFalse("a method the class does not have", Bridge.original(c, "f(I)I " + print, "g(I)I " + print));
        assertFalse("the same name with another descriptor", Bridge.original(c, "f(J)I " + print));
    }

    /** An entry may list the fingerprints of several known originals (upstream, the admin's build): any of them, and no other. */
    @Test
    public void anyKnownOriginalButNothingElse() {
        ClassNode c = new ClassNode();
        c.methods.add(method(16, true));
        String upstream = Bridge.fingerprint(method(8, false)), admin = Bridge.fingerprint(method(16, false));
        String other = Bridge.fingerprint(method(17, false));
        assertTrue("the second original", Bridge.original(c, "f(I)I " + upstream + " " + admin));
        assertTrue("the first original", Bridge.original(c, "f(I)I " + admin + " " + upstream));
        assertFalse("neither original", Bridge.original(c, "f(I)I " + upstream + " " + other));
    }

    @Test
    public void summaryNamesEveryBridge() {
        String s = Bridge.summary();
        for (Bridge b : Bridge.values()) assertTrue(s, s.contains(b.label + " "));
    }

    private static ClassNode read(int flags) throws IOException {
        InputStream in = BridgeTest.class.getResourceAsStream("BridgeTest.class");
        try {
            ClassNode n = new ClassNode();
            new ClassReader(in).accept(n, flags);
            return n;
        } finally {
            in.close();
        }
    }
}
