package com.divinerpgextended.asm;

import net.minecraft.launchwrapper.IClassTransformer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Base Ayeraco class: flight (updateAITasks) and the jump-teleport upward (teleportRandomUp) of the aerie horde are driven by the addon
 * ({@link com.divinerpgextended.asm.hooks.AyeracoHooks#steer}, {@link com.divinerpgextended.asm.hooks.AyeracoHooks#blink}): at the start
 * of the methods - "if this is an aerie horde - do our own and exit". Saving an Ayeraco without siblings is fixed in DivineRPG itself
 * (the RedServer Magic build and the fixes branch).
 */
public class AyeracoTransformer implements IClassTransformer, Opcodes {

    private static final String TARGET = "net.divinerpg.entities.vanilla.EntityAyeraco";
    private static final String HOOKS = "com/divinerpgextended/asm/hooks/AyeracoHooks";
    private static final Logger LOG = LogManager.getLogger("divinerpgextended-core");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !TARGET.equals(transformedName)) return bytes;
        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            int patched = 0;
            for (MethodNode m : node.methods) {
                String hook = null;
                if (("func_70619_bc".equals(m.name) || "updateAITasks".equals(m.name)) && "()V".equals(m.desc)) hook = "steer";
                else if ("teleportRandomUp".equals(m.name) && "(Lnet/minecraft/world/World;)V".equals(m.desc)) hook = "blink";
                if (hook == null) continue;
                InsnList in = new InsnList();
                LabelNode go = new LabelNode();
                in.add(new VarInsnNode(ALOAD, 0));
                in.add(new MethodInsnNode(INVOKESTATIC, HOOKS, hook, "(Lnet/minecraft/entity/EntityLiving;)Z", false));
                in.add(new JumpInsnNode(IFEQ, go));
                in.add(new InsnNode(RETURN));
                in.add(go);
                // stack frame at the jump label (Java 7+ classes do not pass verification without it): locals - as on entry
                if ((node.version & 0xFFFF) >= 50) in.add(new FrameNode(F_SAME, 0, null, 0, null));
                m.instructions.insert(in);
                patched++;
            }
            if (patched == 0) return bytes;
            ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(w);
            LOG.info("Ayeraco: flight and teleport of the aerie horde are handled by the addon ({} methods)", patched);
            return w.toByteArray();
        } catch (Throwable t) {
            LOG.error("Ayeraco: horde flight not hooked, class unchanged", t);
            return bytes;
        }
    }
}
