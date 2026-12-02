package com.divinerpgextended.asm.hooks;

import net.divinerpg.utils.config.ConfigurationHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IIcon;

/** Calls from BlockLiquid ({@link WaterTransformer}); client only (icons exist only there). */
public final class WaterHooks {

    /** Golden Eden water: still and flowing (registered by {@link com.divinerpgextended.client.render.EdenWater}). */
    public static IIcon still, flow;

    private WaterHooks() {}

    private static boolean eden() {
        Minecraft mc = Minecraft.getMinecraft();
        return still != null && mc != null && mc.theWorld != null && mc.theWorld.provider.dimensionId == ConfigurationHelper.eden;
    }

    public static IIcon icon(Block b, int side) {
        if (b.getMaterial() != Material.water || !eden()) return null;
        return side == 0 || side == 1 ? still : flow;
    }

    public static IIcon liquidIcon(String name) {
        if (name == null || !name.startsWith("water") || !eden()) return null;
        return name.endsWith("flow") ? flow : still;
    }
}
