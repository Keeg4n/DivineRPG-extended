package com.divinerpgextended.asm;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * DivineRPG armor understands built-in Goggles of Revealing ({@link com.divinerpgextended.accessory.Goggles}). Thaumcraft and other mods
 * recognize such a helmet by item interfaces ({@code instanceof IRevealer}, {@code IGoggles}, {@code IVisDiscountGear}); an interface
 * cannot be given to a class by an event, so ItemDivineArmor gets these interfaces and their methods here. Only with Thaumcraft
 * installed: otherwise a class with a missing interface would not load. One class for all armor parts, the answer depends on what is
 * built into the item itself. The Wanderer armor is the add-on's and implements them in its source.
 */
public class GogglesTransformer implements IClassTransformer, Opcodes {

    private static final String DIVINE = "net.divinerpg.items.base.ItemDivineArmor";
    private static final String HOOK = "com/divinerpgextended/accessory/Goggles", STACK = "Lnet/minecraft/item/ItemStack;";
    private static final Logger LOG = LogManager.getLogger("divinerpgextended-core");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !DIVINE.equals(transformedName)) return bytes;
        if (Launch.classLoader == null || Launch.classLoader.getResource("thaumcraft/api/IGoggles.class") == null) return bytes;
        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            node.interfaces.add("thaumcraft/api/nodes/IRevealer");
            node.interfaces.add("thaumcraft/api/IGoggles");
            node.interfaces.add("thaumcraft/api/IVisDiscountGear");
            String living = "(" + STACK + "Lnet/minecraft/entity/EntityLivingBase;)Z";
            node.methods.add(forward("showNodes", living, "reveal", "(" + STACK + ")Z"));
            node.methods.add(forward("showIngamePopups", living, "reveal", "(" + STACK + ")Z"));
            node.methods.add(forward("getVisDiscount", "(" + STACK + "Lnet/minecraft/entity/player/EntityPlayer;Lthaumcraft/api/aspects/Aspect;)I", "discount",
                "(" + STACK + ")I"));
            ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(w);
            LOG.info("Goggles of Revealing: {} understands built-in goggles", transformedName);
            return w.toByteArray();
        } catch (Throwable t) {
            LOG.error("Goggles of Revealing: could not modify " + transformedName + ", class unchanged", t);
            return bytes;
        }
    }

    /** Interface method: the first argument (the item) goes to a static method of {@link com.divinerpgextended.accessory.Goggles}. */
    private static MethodNode forward(String name, String desc, String hook, String hookDesc) {
        MethodNode m = new MethodNode(ACC_PUBLIC, name, desc, null, null);
        m.instructions.add(new VarInsnNode(ALOAD, 1));
        m.instructions.add(new MethodInsnNode(INVOKESTATIC, HOOK, hook, hookDesc, false));
        m.instructions.add(new InsnNode(IRETURN)); // boolean and int alike
        return m;
    }
}
