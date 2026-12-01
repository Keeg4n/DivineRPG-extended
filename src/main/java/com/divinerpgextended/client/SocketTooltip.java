package com.divinerpgextended.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.divinerpgextended.accessory.Sockets;
import com.divinerpgextended.perk.Ammo;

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
        if (s.getItem() == net.divinerpg.utils.items.VanillaItemsArmor.jungleHelmet || s.getItem() == net.divinerpg.utils.items.VanillaItemsArmor.jungleBody
            || s.getItem() == net.divinerpg.utils.items.VanillaItemsArmor.jungleLegs || s.getItem() == net.divinerpg.utils.items.VanillaItemsArmor.jungleBoots)
            e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.jungle_set", ColorTooltip.decimal("0.#", com.divinerpgextended.ServerBalance.jungleDebuffSpeed)));
        if (s.getItem() == net.divinerpg.utils.items.ArcanaItems.kormaHelmet || s.getItem() == net.divinerpg.utils.items.ArcanaItems.kormaBody
            || s.getItem() == net.divinerpg.utils.items.ArcanaItems.kormaLegs || s.getItem() == net.divinerpg.utils.items.ArcanaItems.kormaBoots)
            e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.korma_set", (int) com.divinerpgextended.magic.ArcanaRules.KORMA_MAX,
                Math.round((1 - com.divinerpgextended.magic.ArcanaRules.KORMA_DISCOUNT) * 100), com.divinerpgextended.magic.ArcaneSummons.CAP_KORMA));
        if (s.getItem() == net.divinerpg.utils.items.VanillaItemsWeapons.scythe) scythe(e);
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
        net.minecraft.entity.player.EntityPlayer p = e.entityPlayer;
        e.toolTip.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.fear", pct(com.divinerpgextended.perk.Scythe.FEAR_CHANCE),
            pct(com.divinerpgextended.perk.Scythe.FEAR_CHANCE_JACK), com.divinerpgextended.perk.Scythe.FEAR_TICKS / 20, com.divinerpgextended.perk.Scythe.FEAR_IMMUNE / 20));
        boolean sk = p != null && com.divinerpgextended.perk.Scythe.skelemanSet(p), rp = p != null && com.divinerpgextended.perk.Scythe.reaperSet(p);
        e.toolTip.add((sk ? EnumChatFormatting.GREEN : EnumChatFormatting.GRAY) + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.skeleman",
            pct(com.divinerpgextended.perk.Scythe.PROVOKE_CHANCE), (int) com.divinerpgextended.perk.Scythe.PROVOKE_R, com.divinerpgextended.perk.Scythe.PROVOKE_TICKS / 20));
        e.toolTip.add((rp ? EnumChatFormatting.GREEN : EnumChatFormatting.GRAY) + StatCollector.translateToLocalFormatted("dre.tooltip.scythe.reaper",
            pct(com.divinerpgextended.perk.Scythe.CHARM_CHANCE), com.divinerpgextended.perk.Scythe.CHARM_TICKS / 20));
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
