package com.divinerpgextended.asm.hooks;

import net.divinerpg.utils.events.ArcanaHelper;
import net.minecraft.entity.player.EntityPlayer;

import com.divinerpgextended.magic.ArcanaReserve;
import com.divinerpgextended.magic.ArcanaRules;

/** Calls from DivineRPG's arcana classes patched by {@link com.divinerpgextended.asm.ArcanaTransformer}. */
public final class ArcanaHooks {

    /** Set by the transformer once ArcanaHelper.useBar goes through {@link #useBar}: add-on rules that refuse a Divine spend rely on it. */
    public static volatile boolean useBarPatched;

    private ArcanaHooks() {}

    /** ArcanaHelper.updateAllBars: the bar fills up to the player's reserve instead of 200. */
    public static float max(EntityPlayer p) {
        return ArcanaReserve.max(p);
    }

    /** ClientTicker.tickClient: the client tops the bar up to the reserve the server sent. */
    public static float clientMax() {
        return ArcanaReserve.clientMax();
    }

    /** ArcanaRenderer.onTickRender: the divisor of the bar width (25 for a reserve of 200). */
    public static float clientScale() {
        return ArcanaReserve.clientScale();
    }

    /** The whole of ArcanaHelper.useBar: the spend follows the add-on's rules for its owner. */
    public static boolean useBar(ArcanaHelper h, float amount) {
        return ArcanaRules.divineSpend(h, amount);
    }
}
