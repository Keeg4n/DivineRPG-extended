package com.divinerpgextended.asm;

import java.util.ArrayList;
import java.util.List;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import com.divinerpgextended.asm.hooks.LheivaHooks;

/**
 * Temporary bridge ({@link Bridge#LHEIVA_BELT}; the fix 7f40c93c4 of redserver-fixes gives DivineRPG a setting for it). In DivineRPG
 * 1.4.1.5 L'Heiva can be hurt only by a player who carries a Band of Heiva Hunting, with no way to turn that off; the add-on's Vethea
 * rules (the mob weaknesses of vethea/VetheaCombat) expect her to be beaten without it. The one belt check of her attackEntityFrom goes
 * through {@link LheivaHooks}, which lets any player hurt her, as in the released add-on; damage without a player stays as DivineRPG has
 * it. A DivineRPG with the setting is left to it (vethea/VetheaCombat names the line to set).
 */
public class LheivaTransformer extends BridgeTransformer {

    static final String HURT = "func_70097_a(Lnet/minecraft/util/DamageSource;F)Z";
    private static final String HAS_ITEM = "func_146028_b(Lnet/minecraft/item/Item;)Z", INV = "net/minecraft/entity/player/InventoryPlayer";
    private static final String HOOKS = "com/divinerpgextended/asm/hooks/LheivaHooks";

    public LheivaTransformer() {
        super(Bridge.LHEIVA_BELT, "net.divinerpg.entities.vethea.EntityLheiva");
    }

    @Override
    boolean original(String cls, ClassNode node) {
        return Bridge.original(node, HURT + " 0428ff9dc4e9e51a");
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        List<MethodInsnNode> checks = beltChecks(Bridge.method(node, HURT));
        for (MethodInsnNode c : checks) {
            c.setOpcode(INVOKESTATIC);
            c.owner = HOOKS;
            c.name = "carriesBelt";
            c.desc = "(L" + INV + ";Lnet/minecraft/item/Item;)Z";
        }
        return checks.size() == 1;
    }

    /** The "inventory.hasItem(item)" calls of the method: her belt check. */
    static List<MethodInsnNode> beltChecks(MethodNode m) {
        List<MethodInsnNode> out = new ArrayList<MethodInsnNode>();
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() != INVOKEVIRTUAL) continue;
            MethodInsnNode c = (MethodInsnNode) i;
            if (INV.equals(c.owner) && HAS_ITEM.equals(c.name + c.desc)) out.add(c);
        }
        return out;
    }
}
