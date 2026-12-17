package com.divinerpgextended.asm;

import java.util.ArrayList;
import java.util.List;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import com.divinerpgextended.asm.hooks.VetheaGenHooks;

/**
 * Temporary bridge ({@link Bridge#VETHEA_DECORATION}, the fix ace44995b of redserver-fixes). Vethea's decorations (ceiling patterns,
 * cones, flowers, forests, trees, village spikes, the population itself) place blocks with neighbour notification and read blocks of
 * neighbour chunks that do not exist yet: those are created and populated in turn, and so on in a chain - fast flight over Vethea froze
 * the server (88% of generation time in the ceiling patterns, single steps up to 9 s). Every World block call of these methods goes
 * through {@link VetheaGenHooks}: a block in a chunk that does not exist yet is not placed and reads as air (the decoration is clipped
 * at the edge), blocks are placed without notifying neighbours. Exactly the methods and calls the fix changes; structures (boss arenas,
 * crypts, houses) are built whole, as before.
 */
public class VetheaGenTransformer extends BridgeTransformer {

    private static final String WORLD = "net/minecraft/world/World", HOOKS = "com/divinerpgextended/asm/hooks/VetheaGenHooks";
    private static final String GENERATE = "func_76484_a(Lnet/minecraft/world/World;Ljava/util/Random;III)Z";
    private static final String POPULATE = "func_73153_a(Lnet/minecraft/world/chunk/IChunkProvider;II)V";
    private static final String BIG_LAYER = "genTreeLayer(IIIFBLnet/minecraft/block/Block;)V", BIG_LINE = "placeBlockLine([I[ILnet/minecraft/block/Block;)V";
    private static final String BIG_CHECK = "checkBlockLine([I[I)I", BIG_VALID = "validTreeLocation()Z";

    /**
     * Target class, then its methods with their fingerprints ("name+desc fingerprint [fingerprint...]"): in the upstream DivineRPG
     * 1.4.1.5 release, then in the admin's own build where his code differs (the three forests and inverse trees: redundant re-checks of
     * a copied local dropped, the same World calls), then in DivineRPG 1.4.2.3 where it differs (the population: switches for the hunger
     * houses, crypts, pyramids and the new hive, which checks its spot for air as the pyramids do; the upstream release and the admin's
     * build alike). The other decorations of 1.4.2.3 are 1.4.1.5's.
     */
    private static final String[][] PRINTS = {
        { "net.divinerpg.dimensions.vethea.ChunkProviderVethea", POPULATE + " deb2e037e0ad998e 60db599c43d4e756" },
        { "net.divinerpg.dimensions.vethea.WorldGenVetheanFlower", GENERATE + " e23dcbd6c3e05955" },
        { "net.divinerpg.dimensions.vethea.all.CeilingTexture", "placeBlockCircle(Lnet/minecraft/world/World;Ljava/util/Random;IIII)V 1e48fab9e586c895" },
        { "net.divinerpg.dimensions.vethea.all.WorldGenConeDown", "placeBlockCircle(Lnet/minecraft/world/World;IIII)V adb85390bfa034c5" },
        { "net.divinerpg.dimensions.vethea.all.WorldGenConeUp", "placeBlockCircle(Lnet/minecraft/world/World;Ljava/util/Random;IIII)V 234a0625d99877fa" },
        { "net.divinerpg.dimensions.vethea.all.WorldGenInverseTree", GENERATE + " 3aba229080cbe2b7 2e80997f28fc795e" },
        { "net.divinerpg.dimensions.vethea.layer1.WorldGenLayer1BigTree", BIG_LAYER + " b2735322497b4ee8", BIG_LINE + " ea6c5148abe08baa",
            BIG_CHECK + " c3a08c37463ec4db", BIG_VALID + " e8b4d2bea2e3a633" },
        { "net.divinerpg.dimensions.vethea.layer1.WorldGenLayer1Forest", GENERATE + " 1f5d6386d5c8da4b efd175902ef3e555" },
        { "net.divinerpg.dimensions.vethea.layer2.WorldGenLayer2Forest", GENERATE + " b62778f656185c7f 6dc0500c9eb96e18" },
        { "net.divinerpg.dimensions.vethea.layer3.Tree7", GENERATE + " 6ad62d03dcc421b8" },
        { "net.divinerpg.dimensions.vethea.layer3.Tree8", GENERATE + " 64b0e8bcafd80006" },
        { "net.divinerpg.dimensions.vethea.layer3.WorldGenLayer3SmallTree", BIG_LAYER + " d8743813111edde9", BIG_LINE + " 2330aa70a43bd711",
            BIG_CHECK + " 673eaade0ac3264c", BIG_VALID + " 1c0722c80d4a22fa" },
        { "net.divinerpg.dimensions.vethea.layer4.Layer4Tree1", GENERATE + " 3cb1aac8bf28a25b" },
        { "net.divinerpg.dimensions.vethea.layer4.Layer4Tree2", GENERATE + " 084690c71ef21c76" },
        { "net.divinerpg.dimensions.vethea.village.WorldGenVillageIsland", "placeSpikeIteration(Lnet/minecraft/world/World;Ljava/util/Random;IIII)V fa49815d784287cd" } };

    public VetheaGenTransformer() {
        super(Bridge.VETHEA_DECORATION, column(PRINTS, 0));
    }

    @Override
    boolean original(String cls, ClassNode node) {
        String[] row = row(cls);
        return row != null && Bridge.original(node, methods(row));
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        int n = 0;
        for (String entry : methods(row(cls))) {
            MethodNode m = Bridge.method(node, entry.substring(0, entry.indexOf(' ')));
            for (MethodInsnNode c : worldCalls(m)) {
                c.name = hook(c.name + c.desc);
                c.setOpcode(INVOKESTATIC);
                c.owner = HOOKS;
                c.desc = "(L" + WORLD + ";" + c.desc.substring(1);
                n++;
            }
        }
        return n > 0;
    }

    /** The World block calls of a method the bridge sends to the hooks: none left in a DivineRPG with the fix (the test checks that). */
    static List<MethodInsnNode> worldCalls(MethodNode m) {
        List<MethodInsnNode> out = new ArrayList<>();
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() != INVOKEVIRTUAL) continue;
            MethodInsnNode c = (MethodInsnNode) i;
            if (WORLD.equals(c.owner) && hook(c.name + c.desc) != null) out.add(c);
        }
        return out;
    }

    /** The hook of a World call by its SRG name and descriptor (setBlock, both forms; getBlock; isAirBlock; getBlockMetadata), or null. */
    private static String hook(String call) {
        if (call.equals("func_147449_b(IIILnet/minecraft/block/Block;)Z") || call.equals("func_147465_d(IIILnet/minecraft/block/Block;II)Z")) return "set";
        if (call.equals("func_147439_a(III)Lnet/minecraft/block/Block;")) return "get";
        if (call.equals("func_147437_c(III)Z")) return "air";
        if (call.equals("func_72805_g(III)I")) return "meta";
        return null;
    }

    /** The table row of a class: methods and fingerprints from the second column on. */
    static String[] methods(String[] row) {
        String[] out = new String[row.length - 1];
        System.arraycopy(row, 1, out, 0, out.length);
        return out;
    }

    static String[] row(String cls) {
        for (String[] r : PRINTS) if (r[0].equals(cls)) return r;
        return null;
    }
}
