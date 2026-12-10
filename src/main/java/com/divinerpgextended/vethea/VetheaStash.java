package com.divinerpgextended.vethea;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;

import com.divinerpgextended.core.PlayerData;
import com.divinerpgextended.util.DreUtil;

import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * DivineRPG's separate Vethea inventory (the Nightmare Bed and the Vethea portal swap the inventory into the player's persisted data).
 * The nightmare does not need the swap (foreign items already work in reverse in Vethea). On plain DivineRPG 1.4.1.5, which has no
 * setting for it, the coremod's temporary bridge (asm/VetheaSwapTransformer, asm/Bridge.VETHEA_SWAP) stops the swap while the
 * nightmare is on, as the released add-on did. A DivineRPG with the setting (builds with the fix 44d03663a, DivineRPG 1.4.2.3) keeps the
 * swap its own business and the bridge stands down: a server running the nightmare turns the swap off there; with the swap on, the
 * nightmare still works, only with the Vethea inventory the swap hands out. The add-on never touches the copies DivineRPG keeps.
 * <p>
 * What is left here: items that older versions of the add-on (which returned DivineRPG's locked copies once) left waiting in the
 * player's data under {@link #STASH} are handed out when room frees up.
 */
public class VetheaStash {

    private static final String STASH = "dre_stash";

    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.worldObj.isRemote || e.player.ticksExisted % 40 != 0) return;
        if (e.player.isDead || e.player.getHealth() <= 0) return;
        NBTTagCompound ps = PlayerData.peek(e.player);
        if (ps.hasKey(STASH)) give(e.player, ps);
    }

    /**
     * Hand the stacks out right now: into the inventory, what does not fit - on the ground at the player's feet. Nothing waits in the player's data:
     * items outside an inventory are lost or doubled when a server rolls back the inventory and the rest of the data differently.
     */
    private static int give(EntityPlayer p, NBTTagList list) {
        int n = 0;
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack s = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (s == null) continue;
            n++;
            p.inventory.addItemStackToInventory(s); // reduces stackSize by what fit
            if (s.stackSize > 0) p.dropPlayerItemWithRandomChoice(s, false);
        }
        p.inventoryContainer.detectAndSendChanges();
        return n;
    }

    /** What older versions left waiting in the player's data - hand it out the same way and remove the queue. */
    private static void give(EntityPlayer p, NBTTagCompound ps) {
        NBTTagList stash = ps.getTagList(STASH, 10);
        ps.removeTag(STASH);
        if (give(p, stash) > 0) DreUtil.say(p, EnumChatFormatting.LIGHT_PURPLE, "dre.vethea.stash_done");
    }
}
