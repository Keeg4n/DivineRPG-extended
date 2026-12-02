package com.divinerpgextended.asm;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import com.divinerpgextended.asm.hooks.FurnaceHooks;

/**
 * Temporary bridge ({@link Bridge#FURNACE_SIDES}, the fix f853450ea of redserver-fixes). DivineRPG's "infinite" furnaces
 * (TileEntityInfiniteFurnace: the Iceika coal furnace, Molten, Oceanfire, Whitefire, Demon) have two slots, input (0) and result (1),
 * but kept the side rules of the vanilla three-slot furnace: the sides reach no slot at all, and slot 1 comes out from below only as a
 * bucket. So hoppers and pipes cannot feed them from the side or take the result. The bodies of the two side methods become calls of
 * {@link FurnaceHooks}: inputs go in from the top and the sides, the result comes out below.
 */
public class FurnaceTransformer extends BridgeTransformer {

    static final String SLOTS = "func_94128_d(I)[I", EXTRACT = "func_102008_b(ILnet/minecraft/item/ItemStack;I)Z";
    private static final String HOOKS = "com/divinerpgextended/asm/hooks/FurnaceHooks";

    public FurnaceTransformer() {
        super(Bridge.FURNACE_SIDES, "net.divinerpg.blocks.base.tileentity.TileEntityInfiniteFurnace");
    }

    @Override
    boolean original(String cls, ClassNode node) {
        return Bridge.original(node, SLOTS + " cc9b8a59883e78af", EXTRACT + " 7c367e07d16ce916");
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        body(Bridge.method(node, SLOTS), "slots", "(I)[I", ARETURN);
        body(Bridge.method(node, EXTRACT), "canExtract", "(I)Z", IRETURN);
        return true;
    }

    /** The whole body becomes "return FurnaceHooks.hook(argument 1)". */
    private static void body(MethodNode m, String hook, String desc, int ret) {
        m.instructions.clear();
        m.tryCatchBlocks.clear();
        if (m.localVariables != null) m.localVariables.clear();
        m.instructions.add(new VarInsnNode(ILOAD, 1)); // the side, or the slot
        m.instructions.add(new MethodInsnNode(INVOKESTATIC, HOOKS, hook, desc, false));
        m.instructions.add(new InsnNode(ret));
    }
}
