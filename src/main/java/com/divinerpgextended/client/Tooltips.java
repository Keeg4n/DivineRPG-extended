package com.divinerpgextended.client;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.divinerpgextended.arcana.MerikForge;
import com.divinerpgextended.client.render.FrostRender;
import com.divinerpgextended.client.tooltip.ColorTooltip;
import com.divinerpgextended.client.tooltip.EarlyWeaponsTooltip;
import com.divinerpgextended.client.tooltip.EnchantTooltip;
import com.divinerpgextended.client.tooltip.InfusionTooltip;
import com.divinerpgextended.client.tooltip.PickTierTooltip;
import com.divinerpgextended.client.tooltip.SocketTooltip;
import com.divinerpgextended.client.tooltip.TemperTooltip;
import com.divinerpgextended.client.tooltip.TooltipRu;
import com.divinerpgextended.client.tooltip.TooltipShift;
import com.divinerpgextended.client.tooltip.TooltipWrap;
import com.divinerpgextended.easter.Easter;
import com.divinerpgextended.fishing.FishingEvents;
import com.divinerpgextended.halite.HaliteDrops;
import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.magic.AnchorSummons;
import com.divinerpgextended.magic.ArcanaTooltips;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Every tooltip line the add-on adds or changes, in one place and in the order it is applied. Forge calls the event by priority; within
 * one priority the steps go top to bottom. The order matters: {@link TooltipShift} remembers the vanilla lines before anyone (HIGHEST),
 * the rules add their lines (NORMAL), then Divine's English lines are translated and Divine's arcana lines replaced (LOW), and last of
 * all the descriptions go under Shift and long lines are wrapped ({@link TooltipWrap}, LOWEST). The lines themselves live with their
 * subjects (items, weapons, armor, fishing, summons).
 */
@SideOnly(Side.CLIENT)
public class Tooltips {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void tooltipHighest(ItemTooltipEvent e) {
        TooltipShift.first(e);
    }

    @SubscribeEvent
    public void tooltip(ItemTooltipEvent e) {
        AnchorSummons.onTooltip(e);
        ItemPetWhistle.Events.onTooltip(e);
        Easter.Events.onTooltip(e);
        HaliteDrops.onTooltip(e);
        FishingEvents.onTooltip(e);
        MerikForge.onTooltip(e);
        TemperTooltip.onTooltip(e);
        ColorTooltip.onTooltip(e);
        PickTierTooltip.onTooltip(e);
        EnchantTooltip.onTooltip(e);
        InfusionTooltip.onTooltip(e);
        SocketTooltip.onTooltip(e);
        EarlyWeaponsTooltip.onTooltip(e);
        FrostRender.onTooltip(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void tooltipLow(ItemTooltipEvent e) {
        TooltipRu.onTooltip(e);
        ArcanaTooltips.onTooltip(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void tooltipLowest(ItemTooltipEvent e) {
        TooltipWrap.onTooltip(e);
    }
}
