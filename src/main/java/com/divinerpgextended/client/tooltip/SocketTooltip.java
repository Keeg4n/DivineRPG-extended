package com.divinerpgextended.client.tooltip;

import java.util.List;

import net.divinerpg.utils.items.ArcanaItems;
import net.divinerpg.utils.items.VanillaItemsArmor;
import net.divinerpg.utils.items.VanillaItemsWeapons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.divinerpgextended.accessory.Sockets;
import com.divinerpgextended.core.ServerBalance;
import com.divinerpgextended.magic.ArcanaRules;
import com.divinerpgextended.magic.ArcaneSummons;
import com.divinerpgextended.ranged.Ammo;
import com.divinerpgextended.weapon.Scythe;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Tooltips of armor sockets and weapon charge; a charge counter to the right of the hotbar while a weapon is in hand. */
@SideOnly(Side.CLIENT)
public class SocketTooltip {

    public static void onTooltip(ItemTooltipEvent e) {
        ItemStack s = e.itemStack;
        if (s == null) return;
        if (Sockets.socketable(s)) {
            List<ItemStack> in = Sockets.contents(s);
            e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.sockets.tooltip", in.size(), Sockets.maxCapacity(s)));
            for (ItemStack a : in) e.toolTip.add(EnumChatFormatting.LIGHT_PURPLE + " - " + a.getDisplayName());
            if (in.isEmpty()) e.toolTip.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocal("dre.sockets.empty"));
        }
        if (s.getItem() == VanillaItemsArmor.jungleHelmet || s.getItem() == VanillaItemsArmor.jungleBody
            || s.getItem() == VanillaItemsArmor.jungleLegs || s.getItem() == VanillaItemsArmor.jungleBoots)
            e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.jungle_set", ColorTooltip.decimal("0.#", ServerBalance.jungleDebuffSpeed)));
        if (s.getItem() == ArcanaItems.kormaHelmet || s.getItem() == ArcanaItems.kormaBody
            || s.getItem() == ArcanaItems.kormaLegs || s.getItem() == ArcanaItems.kormaBoots)
            e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.korma_set", (int) ArcanaRules.KORMA_MAX,
                Math.round((1 - ArcanaRules.KORMA_DISCOUNT) * 100), ArcaneSummons.CAP_KORMA));
        if (s.getItem() == VanillaItemsWeapons.scythe) scythe(e);
        Item ammo = Ammo.of(s);
        if (ammo != null) {
            int n = Ammo.loaded(s);
            e.toolTip.add((n > 0 ? EnumChatFormatting.YELLOW : EnumChatFormatting.GRAY)
                + StatCollector.translateToLocalFormatted("dre.ammo.loaded", n, Ammo.capacity(s), new ItemStack(ammo).getDisplayName()));
            int per = Ammo.perShot(s, ammo);
            if (per > 1) e.toolTip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.ammo.per_shot", per, new ItemStack(ammo).getDisplayName()));
            e.toolTip.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocal("dre.ammo.how"));
        }
    }

    private static void scythe(ItemTooltipEvent e) {
        EntityPlayer p = e.entityPlayer;
        e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.fear", pct(Scythe.FEAR_CHANCE),
            pct(Scythe.FEAR_CHANCE_JACK), Scythe.FEAR_TICKS / 20, Scythe.FEAR_IMMUNE / 20));
        boolean sk = p != null && Scythe.skelemanSet(p), rp = p != null && Scythe.reaperSet(p);
        e.toolTip.add((sk ? EnumChatFormatting.GREEN : EnumChatFormatting.GRAY) + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.skeleman",
            pct(Scythe.PROVOKE_CHANCE), (int) Scythe.PROVOKE_R, Scythe.PROVOKE_TICKS / 20));
        e.toolTip.add((rp ? EnumChatFormatting.GREEN : EnumChatFormatting.GRAY) + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.reaper",
            pct(Scythe.CHARM_CHANCE), Scythe.CHARM_TICKS / 20));
    }

    private static int pct(float f) {
        return Math.round(f * 100);
    }

    /** The last drawn counter and its numbers. */
    private static String counter;
    private static int counterLoaded, counterCapacity;

    /** To the right of the hotbar: loaded / capacity for the weapon in hand. */
    public static void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.playerController == null || !mc.playerController.shouldDrawHUD()) return;
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || Ammo.of(held) == null) return;
        int n = Ammo.loaded(held), cap = Ammo.capacity(held);
        ScaledResolution r = e.resolution;
        if (counter == null || n != counterLoaded || cap != counterCapacity) { // the same string, built only when a number changes
            counterLoaded = n;
            counterCapacity = cap;
            counter = n + "/" + cap;
        }
        String text = counter;
        mc.fontRenderer.drawStringWithShadow(text, r.getScaledWidth() / 2 + 91 + 6, r.getScaledHeight() - 15, n > 0 ? 0xFFFFE070 : 0xFF909090);
    }
}
