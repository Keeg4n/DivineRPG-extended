package com.divinerpgextended.client.tooltip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Descriptions of Divine and addon items are under Shift. Without Shift you see the name, vanilla lines (enchantments, attributes), the mod name
 * (Waila etc.) and lines with the {@link #KEEP} mark; the rest - descriptions from the items themselves (together with Divine numbers: damage,
 * uses, armor effects) and tooltips appended by events - is hidden, replaced by the line "Shift - description".
 */
@SideOnly(Side.CLIENT)
public class TooltipShift {

    /** The mark of a line that is visible even without Shift (invisible color reset codes). */
    public static final String KEEP = "§r§r";
    /** The start of the line with the mod name (Waila, NEI). */
    private static final String MOD_NAME = "§9§o";
    private static ItemTooltipEvent seen;
    private static List<String> base;

    /** The vanilla part of the tooltip - before all the other steps and other mods (HIGHEST). */
    public static void first(ItemTooltipEvent e) {
        seen = e;
        base = new ArrayList<String>(e.toolTip);
    }

    /** The item's own lines asked for one tooltip event (failed - addInformation threw; lines holds what it wrote before that). */
    static final class Info {

        final ItemTooltipEvent event;
        @SuppressWarnings("rawtypes")
        final List lines;
        final boolean failed;

        @SuppressWarnings("rawtypes")
        Info(ItemTooltipEvent event, List lines, boolean failed) {
            this.event = event;
            this.lines = lines;
            this.failed = failed;
        }
    }

    /** The last {@link #info} answer: one object, so a thread never pairs one event with another event's lines. */
    private static volatile Info info;

    /**
     * addInformation of the event's item into a fresh list, asked once per event: {@link EarlyWeaponsTooltip} (the Cyclopsian Staff and the
     * Serenade of Death) and {@link #apply} both need it with the same stack, player and flag within the same event.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    static Info info(ItemTooltipEvent e) {
        Info i = info;
        if (i != null && i.event == e) return i;
        List lines = new ArrayList();
        boolean failed = false;
        try {
            e.itemStack.getItem().addInformation(e.itemStack, e.entityPlayer, lines, e.showAdvancedItemTooltips);
        } catch (Throwable t) {
            failed = true;
        }
        info = i = new Info(e, lines, failed);
        return i;
    }

    public static boolean divine(Item i) {
        String id = Item.itemRegistry.getNameForObject(i);
        return id != null && (id.startsWith("divinerpg:") || id.startsWith("divinerpgextended:"));
    }

    /** Hide descriptions (from {@link TooltipWrap}, after all the other steps). */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    static void apply(ItemTooltipEvent e) {
        if (e.itemStack == null || e.toolTip.size() < 2 || GuiScreen.isShiftKeyDown()) return;
        Item item = e.itemStack.getItem();
        boolean own = divine(item);
        Map<String, Integer> hide = new HashMap<String, Integer>();
        if (own) { // lines of the item itself
            for (Object o : info(e).lines) bump(hide, String.valueOf(o), 1);
        }
        if (seen == e) { // appended by events (without vanilla lines)
            Map<String, Integer> was = new HashMap<String, Integer>();
            for (String l : base) bump(was, l, 1);
            for (String l : e.toolTip) {
                Integer n = was.get(l);
                if (n != null && n > 0) was.put(l, n - 1);
                else bump(hide, l, 1);
            }
        }
        boolean hidden = false;
        List<String> out = new ArrayList<String>(), origin = new ArrayList<String>();
        String vethean = StatCollector.translateToLocal("tooltip.vethean");
        for (int i = 0; i < e.toolTip.size(); i++) {
            String l = e.toolTip.get(i);
            Integer n = hide.get(l);
            if (i > 0 && vethean.equals(EnumChatFormatting.getTextWithoutFormattingCodes(l).trim())) { // "From Vethea" is always visible - above "Shift - description"
                origin.add(l);
                continue;
            }
            if (i > 0 && n != null && n > 0 && !l.startsWith(KEEP) && !l.startsWith(MOD_NAME)) {
                hide.put(l, n - 1);
                if (EnumChatFormatting.getTextWithoutFormattingCodes(l).trim().length() > 0) hidden = true;
                continue;
            }
            out.add(l);
        }
        if (!hidden) return;
        while (out.size() > 1 && EnumChatFormatting.getTextWithoutFormattingCodes(out.get(out.size() - 1)).trim().isEmpty()) out.remove(out.size() - 1);
        int at = out.size(); // above the mod name if it is at the end
        while (at > 1 && out.get(at - 1).startsWith(MOD_NAME)) at--;
        out.add(at, EnumChatFormatting.DARK_PURPLE + StatCollector.translateToLocal("dre.tooltip.shift"));
        out.addAll(at, origin);
        e.toolTip.clear();
        e.toolTip.addAll(out);
    }

    private static void bump(Map<String, Integer> m, String k, int d) {
        Integer n = m.get(k);
        m.put(k, (n == null ? 0 : n) + d);
    }
}
