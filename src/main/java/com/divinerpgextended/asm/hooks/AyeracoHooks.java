package com.divinerpgextended.asm.hooks;

/** Calls from the base Ayeraco class ({@link com.divinerpgextended.asm.AyeracoTransformer}). */
public final class AyeracoHooks {

    private AyeracoHooks() {}

    /** Ayeraco flight: true - this is an aerie horde, flight is already set by the addon (kites), Divine does not compute its own. */
    public static boolean steer(net.minecraft.entity.EntityLiving e) {
        return com.divinerpgextended.boss.AyeracoHorde.steer(e);
    }

    /** Ayeraco teleport upward: for the aerie horde - within the island, not into the abyss. */
    public static boolean blink(net.minecraft.entity.EntityLiving e) {
        return com.divinerpgextended.boss.AyeracoHorde.blink(e);
    }
}
