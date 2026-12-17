package com.divinerpgextended.setup;

import com.divinerpgextended.asm.Bridge;
import com.divinerpgextended.compat.DivineFeatures;
import com.divinerpgextended.core.Config;
import com.divinerpgextended.core.Dre;

/**
 * Startup notes on what the coremod's temporary bridges and the admin's DivineRPG build do together (CommonProxy.postInit): one log
 * line each, only when there is something to tell. They are here, above the features and the coremod, because they read both.
 */
public final class StartupNotes {

    private StartupNotes() {}

    /**
     * Startup note (postInit, after {@link DivineFeatures#detect}): only while the nightmare is on and the reminder is on. With the bridge
     * on (both the bed and the portal are 1.4.1.5's), the bridge's own log line says it all; a swap setting in DivineRPG's file is then
     * left from another build (this DivineRPG's bed and portal do not read it), which is worth a word. Otherwise (no bridge, or only the
     * portal of the admin's 1.4.2.3 bridged to follow DivineRPG's setting as its bed does) only while DivineRPG still swaps (its setting
     * is absent or on): a build with the setting is told the exact line to change.
     */
    public static void warnVetheaInventory() {
        if (!Config.warnVetheaInventory || !Config.vetheaNightmare) return;
        if (Bridge.VETHEA_SWAP.on()) {
            if (DivineFeatures.vetheaSwap() != null) Dre.LOG.warn("config/{} has a Vethea inventory setting, but this "
                + "DivineRPG's Nightmare Bed and Vethea portal are 1.4.1.5's and do not read it: the add-on's temporary bridge keeps the "
                + "inventory while the nightmare is on", DivineFeatures.CONFIG);
            return;
        }
        if (!DivineFeatures.vetheaSwapOn()) return;
        if (DivineFeatures.vetheaSwap() == null) {
            Dre.LOG.info("The Vethea nightmare is on, and this DivineRPG swaps the inventory at the Nightmare Bed and the "
                + "Vethea portal with no setting to turn it off (DivineRPG 1.4.2.3 and builds with the fix have one); its code there is not "
                + "a known release's, so the add-on's bridge stood down. DivineRPG Extended leaves the swap alone; the nightmare works "
                + "with the Vethea inventory the swap hands out.");
        } else {
            Dre.LOG.warn("The Vethea nightmare is on: set {} - while it is true, DivineRPG swaps the inventory at the "
                + "Nightmare Bed and the Vethea portal. DivineRPG Extended leaves the swap alone.",
                DivineFeatures.line(DivineFeatures.VETHEA_INVENTORY, DivineFeatures.VETHEA_SWAP, false));
        }
    }

    /**
     * Startup note (postInit, after {@link DivineFeatures#detect}): the weaknesses decide what hurts L'Heiva, so she is meant to be beaten
     * without the Band of Heiva Hunting. Divine decides that in its own damage code: on 1.4.1.5 and 1.4.2.3 the coremod's temporary bridge
     * (asm/LheivaTransformer, {@link Bridge#LHEIVA_BELT}) lets the check pass and logs it itself; a build with the setting (fix 7f40c93c4)
     * keeps the check its own business, and the note names the line that turns it off.
     */
    public static void warnLheivaBelt() {
        Boolean belt = DivineFeatures.lheivaBelt();
        if (Bridge.LHEIVA_BELT.on()) {
            if (belt != null) Dre.LOG.warn("config/{} has an L'Heiva belt setting, but this DivineRPG's L'Heiva is that of "
                + "1.4.1.5 and 1.4.2.3 and does not read it: the add-on's temporary bridge lets players hurt her without the belt",
                DivineFeatures.CONFIG);
            return;
        }
        if (belt == null) {
            Dre.LOG.info("This DivineRPG has no setting for L'Heiva's belt check and its L'Heiva is not a known release's, so the "
                + "add-on's bridge stood down: players still need a Band of Heiva Hunting in their inventory to hurt her");
        } else if (belt) {
            Dre.LOG.warn("DivineRPG: set {} - DivineRPG Extended's Vethea rules expect L'Heiva to be beaten without the Band "
                + "of Heiva Hunting", DivineFeatures.line(DivineFeatures.VETHEA_MOBS, DivineFeatures.LHEIVA_BELT, false));
        }
    }
}
