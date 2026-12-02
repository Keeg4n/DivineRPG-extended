package com.divinerpgextended.asm;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.launchwrapper.IClassTransformer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import com.divinerpgextended.asm.hooks.ArcanaHooks;

/**
 * DivineRPG's arcana bar, the one DivineRPG patch of the add-on's arcana (see docs/asm-patches.md). Divine keeps the bar in ArcanaHelper
 * with 200 written into the code, and every Divine item spends through ArcanaHelper.useBar with its own fixed price:
 * <ul>
 * <li>ArcanaHelper.updateAllBars - the server fills and caps the bar at the player's reserve ({@link ArcanaHooks#max}) instead of 200;</li>
 * <li>ArcanaHelper.useBar - the whole spend goes to the add-on's rules ({@link ArcanaHooks#useBar}: price, cooldown, recovery pause by
 * the item that spends);</li>
 * <li>ClientTicker.tickClient - the client tops the bar up to the reserve the server sent ({@link ArcanaHooks#clientMax});</li>
 * <li>ArcanaRenderer.onTickRender - the bar's scale ({@link ArcanaHooks#clientScale}: a full reserve is the full bar).</li>
 * </ul>
 * There is no event for any of these. Only the constants and the body of useBar are changed; whatever is not found as expected leaves
 * its class as it was (with a warning in the log).
 */
public class ArcanaTransformer implements IClassTransformer, Opcodes {

    private static final String HELPER = "net.divinerpg.utils.events.ArcanaHelper";
    private static final String TICKER = "net.divinerpg.utils.events.ClientTicker";
    private static final String RENDERER = "net.divinerpg.client.ArcanaRenderer";
    private static final String HOOKS = "com/divinerpgextended/asm/hooks/ArcanaHooks";
    private static final Logger LOG = LogManager.getLogger("divinerpgextended-core");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null) return bytes;
        boolean helper = HELPER.equals(transformedName), ticker = TICKER.equals(transformedName), renderer = RENDERER.equals(transformedName);
        if (!helper && !ticker && !renderer) return bytes;
        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            String playerDesc = null;
            if (helper) {
                for (FieldNode f : node.fields) if ("player".equals(f.name)) playerDesc = f.desc;
                if (playerDesc == null) {
                    LOG.warn("Arcana: ArcanaHelper has no player field - the bar stays Divine's");
                    return bytes;
                }
            }
            int constants = 0;
            boolean spend = false;
            String method = helper ? "updateAllBars" : ticker ? "tickClient" : "onTickRender";
            float target = renderer ? 25.0F : 200.0F;
            for (MethodNode m : node.methods) {
                if (helper && "useBar".equals(m.name) && "(F)Z".equals(m.desc)) {
                    // the body is replaced whole: an early return before the old code would leave it without stack frames
                    m.instructions.clear();
                    m.tryCatchBlocks.clear();
                    if (m.localVariables != null) m.localVariables.clear();
                    m.instructions.add(new VarInsnNode(ALOAD, 0));
                    m.instructions.add(new VarInsnNode(FLOAD, 1));
                    m.instructions.add(new MethodInsnNode(INVOKESTATIC, HOOKS, "useBar", "(L" + node.name + ";F)Z", false));
                    m.instructions.add(new InsnNode(IRETURN));
                    spend = true;
                    continue;
                }
                if (!method.equals(m.name)) continue;
                List<AbstractInsnNode> found = new ArrayList<AbstractInsnNode>();
                for (AbstractInsnNode in = m.instructions.getFirst(); in != null; in = in.getNext())
                    if (in instanceof LdcInsnNode && Float.valueOf(target).equals(((LdcInsnNode) in).cst)) found.add(in);
                for (AbstractInsnNode in : found) {
                    InsnList rep = new InsnList();
                    if (helper) {
                        rep.add(new VarInsnNode(ALOAD, 0));
                        rep.add(new FieldInsnNode(GETFIELD, node.name, "player", playerDesc));
                        rep.add(new MethodInsnNode(INVOKESTATIC, HOOKS, "max", "(" + playerDesc + ")F", false));
                    } else {
                        rep.add(new MethodInsnNode(INVOKESTATIC, HOOKS, renderer ? "clientScale" : "clientMax", "()F", false));
                    }
                    m.instructions.insertBefore(in, rep);
                    m.instructions.remove(in);
                    constants++;
                }
            }
            if (constants == 0) LOG.warn("Arcana: no reserve constant found in {} - the bar stays at 200 there", transformedName);
            if (helper && !spend) LOG.warn("Arcana: no ArcanaHelper.useBar(F) found - Divine items spend arcana at Divine's prices");
            if (constants == 0 && !spend) return bytes;
            ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(w);
            if (spend) ArcanaHooks.useBarPatched = true;
            LOG.info("Arcana: {} - {} reserve constants{}", transformedName, constants, spend ? ", spending by the add-on's rules" : "");
            return w.toByteArray();
        } catch (Throwable t) {
            LOG.error("Arcana: could not patch " + transformedName + ", class unchanged", t);
            return bytes;
        }
    }
}
