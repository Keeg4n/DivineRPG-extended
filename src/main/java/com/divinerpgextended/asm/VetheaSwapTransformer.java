package com.divinerpgextended.asm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import com.divinerpgextended.asm.hooks.VetheaSwapHooks;

/**
 * Temporary bridge ({@link Bridge#VETHEA_SWAP}; the fix 44d03663a of redserver-fixes gives DivineRPG the setting DivineRPG 1.4.2.3 has).
 * The Nightmare Bed and the Vethea portal of DivineRPG 1.4.1.5 always swap the inventory: they save it into the player's persisted data,
 * clear it and load the other copy, with no setting to turn that off. The add-on's Vethea nightmare does not want the swap (foreign items
 * work in reverse there), so the three inventory calls of these two methods go through {@link VetheaSwapHooks}: while the nightmare is
 * on (Config.vetheaNightmare) there is no swap, as in the released add-on; with it off, DivineRPG swaps as before. A DivineRPG with the
 * setting is left to it (compat/DivineFeatures reads the setting and vethea/VetheaStash names the line to set). The admin's build of
 * 1.4.2.3 has the setting, but only its bed reads it: its portal still swaps always, so the bridge patches the portal there with the
 * hooks that follow DivineRPG's setting, as the bed does ({@link #FOLLOWS_SETTING}).
 */
public class VetheaSwapTransformer extends BridgeTransformer {

    private static final String INV = "net/minecraft/entity/player/InventoryPlayer", HOOKS = "com/divinerpgextended/asm/hooks/VetheaSwapHooks";

    /**
     * Target class, its method that swaps and that method's fingerprints: in the upstream DivineRPG 1.4.1.5 release, then in the admin's
     * own build (the bed keeps the player's persisted data in a local instead of a field shared by all players and has a light message;
     * the portal lost a dead load), then the portal of the admin's build of 1.4.2.3 (his 1.4.1.5 portal behind the portal cooldown check
     * of 1.4.2.3). The same three inventory calls in all, so the bridge does the same there.
     */
    private static final String[][] PRINTS = {
        { "net.divinerpg.blocks.vethea.BlockNightmareBed",
            "func_149727_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z f519951d92ac96ae 8fb5ff685f60ae12" },
        { "net.divinerpg.blocks.vethea.BlockVetheaPortal",
            "func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V 2b03fec148853de3 2691bcefd78fddbe"
                + " 87d1b2361789f41c" } };

    /**
     * Fingerprints of methods in a DivineRPG that has the swap setting (the admin's 1.4.2.3 portal): their calls go to the hooks that
     * follow DivineRPG's setting (VetheaSwapHooks.writeIfSet...), the others to those of the add-on's nightmare (VetheaSwapHooks.write...).
     */
    private static final List<String> FOLLOWS_SETTING = Arrays.asList("87d1b2361789f41c");

    public VetheaSwapTransformer() {
        super(Bridge.VETHEA_SWAP, column(PRINTS, 0));
    }

    @Override
    boolean original(String cls, ClassNode node) {
        String entry = entry(cls);
        return entry != null && Bridge.original(node, entry);
    }

    @Override
    boolean patch(String cls, ClassNode node) {
        String entry = entry(cls);
        MethodNode m = Bridge.method(node, entry.substring(0, entry.indexOf(' ')));
        String suffix = FOLLOWS_SETTING.contains(Bridge.fingerprint(m)) ? "IfSet" : "";
        List<MethodInsnNode> calls = swapCalls(m);
        for (MethodInsnNode c : calls) {
            c.name = hook(c.name + c.desc) + suffix;
            c.setOpcode(INVOKESTATIC);
            c.owner = HOOKS;
            c.desc = "(L" + INV + ";" + c.desc.substring(1);
        }
        return !calls.isEmpty();
    }

    /** The inventory calls of the swap in a method: writeToNBT, clearInventory, readFromNBT. */
    static List<MethodInsnNode> swapCalls(MethodNode m) {
        List<MethodInsnNode> out = new ArrayList<>();
        for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
            if (i.getOpcode() != INVOKEVIRTUAL) continue;
            MethodInsnNode c = (MethodInsnNode) i;
            if (INV.equals(c.owner) && hook(c.name + c.desc) != null) out.add(c);
        }
        return out;
    }

    private static String hook(String call) {
        if (call.equals("func_70442_a(Lnet/minecraft/nbt/NBTTagList;)Lnet/minecraft/nbt/NBTTagList;")) return "write";
        if (call.equals("func_70443_b(Lnet/minecraft/nbt/NBTTagList;)V")) return "read";
        if (call.equals("func_146027_a(Lnet/minecraft/item/Item;I)I")) return "clear";
        return null;
    }

    static String entry(String cls) {
        for (String[] r : PRINTS) if (r[0].equals(cls)) return r[1];
        return null;
    }
}
