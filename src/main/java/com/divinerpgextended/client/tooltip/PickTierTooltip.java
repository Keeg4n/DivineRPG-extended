package com.divinerpgextended.client.tooltip;

import net.minecraft.item.ItemArmor;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.divinerpgextended.mining.MiningTiers;
import com.divinerpgextended.ranged.RangedRoles;
import com.divinerpgextended.world.twilight.TwilightWorld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Chain tooltips: for a pickaxe - which ore and stone it mines; for Twilight armor - the full set perk. */
@SideOnly(Side.CLIENT)
public class PickTierTooltip {

    public static void onTooltip(ItemTooltipEvent e) {
        if (e.itemStack.getItem() instanceof ItemArmor) {
            int slot = ((ItemArmor) e.itemStack.getItem()).armorType;
            for (TwilightWorld w : TwilightWorld.values()) {
                if (slot < 4 && w.armor()[slot] == e.itemStack.getItem())
                    e.toolTip.add(Math.min(1, e.toolTip.size()), EnumChatFormatting.GOLD + StatCollector.translateToLocal("dre.tooltip.set_perk." + w.key()));
            }
        }
        int rk = RangedRoles.kind(e.itemStack);
        if (rk > 0) e.toolTip.add(Math.min(1, e.toolTip.size()), EnumChatFormatting.GOLD + StatCollector.translateToLocal("dre.tooltip.ranged_role." + rk));
        String line = MiningTiers.tooltip(e.itemStack);
        if (line == null) return;
        e.toolTip.add(Math.min(1, e.toolTip.size()), EnumChatFormatting.AQUA + line);
    }
}
