package com.divinerpgextended.asm;

import java.util.ArrayList;
import java.util.List;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Temporary bridge ({@link Bridge#TWILIGHT_TREES}, the fix 05cfd9e4d of redserver-fixes). The populate methods of Eden, Wildwood,
 * Apalachia, Skythern and Mortum plant trees from the chunk corner ({@code x = chunkX * 16 + rand.nextInt(16)}) instead of with the
 * +8 shift of every other decoration: a crown reaches into neighbour chunks the player already has, the server sends each such block,
 * and the client recomputes sky light for it - a column about 100 high above the void at an island edge, hence the stutter in Eden and
 * Wildwood, and crowns cut at chunk borders. Each x and z of a tree placement gets "+ 8" right where it is stored, before the height is
 * taken there, exactly as in the fix; ores, lakes, flowers and Wildwood's tree 2 (already shifted) stay as they are. No add-on hooks.
 */
public class TreeShiftTransformer extends BridgeTransformer {

    static final String POPULATE = "func_73153_a(Lnet/minecraft/world/chunk/IChunkProvider;II)V";
    private static final String GENERATE = "func_76484_a", GEN_DESC = "(Lnet/minecraft/world/World;Ljava/util/Random;III)Z";

    /** Target class, the fingerprint of its populate in DivineRPG 1.4.1.5 (the upstream release and the admin's build alike). */
    private static final String[][] PRINTS = {
        { "net.divinerpg.dimensions.twilight.eden.ChunkProviderEden", "57470b895d1ce25a" },
        { "net.divinerpg.dimensions.twilight.wildwood.ChunkProviderWildwood", "b365ca7d12211a5f" },
        { "net.divinerpg.dimensions.twilight.apalachia.ChunkProviderApalachia", "c53112a49a6e7cd9" },
        { "net.divinerpg.dimensions.twilight.skythern.ChunkProviderSkythern", "1fdeb6d1c06d001e" },
        { "net.divinerpg.dimensions.twilight.mortum.ChunkProviderMortum", "8c3310df53a2cba1" } };

    public TreeShiftTransformer() {
        super(Bridge.TWILIGHT_TREES, column(PRINTS, 0));
    }

    @Override
    boolean original(String cls, ClassNode node) {
        for (String[] p : PRINTS) if (p[0].equals(cls)) return Bridge.original(node, POPULATE + " " + p[1]);
        return false;
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        MethodNode m = Bridge.method(node, POPULATE);
        List<VarInsnNode> stores = unshifted(m);
        for (VarInsnNode s : stores) {
            InsnList plus8 = new InsnList();
            plus8.add(new IntInsnNode(BIPUSH, 8));
            plus8.add(new InsnNode(IADD));
            m.instructions.insertBefore(s, plus8);
        }
        return !stores.isEmpty();
    }

    /**
     * The stores of the x and z a tree generator gets in this populate that are not shifted: "base + rand.nextInt(16)" right before
     * the store. Empty in a DivineRPG with the fix. Also the test's check that the fix is there.
     */
    static List<VarInsnNode> unshifted(MethodNode m) {
        List<VarInsnNode> out = new ArrayList<VarInsnNode>();
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() != INVOKEVIRTUAL) continue;
            MethodInsnNode c = (MethodInsnNode) i;
            if (!GENERATE.equals(c.name) || !GEN_DESC.equals(c.desc) || !c.owner.substring(c.owner.lastIndexOf('/') + 1).contains("Tree")) continue;
            AbstractInsnNode z = real(c.getPrevious()), y = z == null ? null : real(z.getPrevious()), x = y == null ? null : real(y.getPrevious());
            for (AbstractInsnNode load : new AbstractInsnNode[] { x, z }) {
                if (load == null || load.getOpcode() != ILOAD) continue;
                VarInsnNode s = lastStore(c, ((VarInsnNode) load).var);
                if (s != null && corner(s) && !out.contains(s)) out.add(s);
            }
        }
        return out;
    }

    /** The store of local var nearest before the instruction. */
    private static VarInsnNode lastStore(AbstractInsnNode from, int var) {
        for (AbstractInsnNode i = from.getPrevious(); i != null; i = i.getPrevious())
            if (i.getOpcode() == ISTORE && ((VarInsnNode) i).var == var) return (VarInsnNode) i;
        return null;
    }

    /** The stored value is "something + rand.nextInt(16)": IADD after Random.nextInt(I)I of BIPUSH 16, nothing added after. */
    private static boolean corner(VarInsnNode store) {
        AbstractInsnNode add = real(store.getPrevious()), call = add == null ? null : real(add.getPrevious());
        AbstractInsnNode bound = call == null ? null : real(call.getPrevious());
        return add != null && add.getOpcode() == IADD && call != null && call.getOpcode() == INVOKEVIRTUAL
            && "java/util/Random".equals(((MethodInsnNode) call).owner) && "nextInt".equals(((MethodInsnNode) call).name)
            && bound != null && bound.getOpcode() == BIPUSH && ((IntInsnNode) bound).operand == 16;
    }

    /** The instruction itself or the nearest real one before it (labels, line numbers and frames have no opcode). */
    private static AbstractInsnNode real(AbstractInsnNode i) {
        while (i != null && i.getOpcode() < 0) i = i.getPrevious();
        return i;
    }
}
