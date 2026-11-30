package com.divinerpgextended.asm;

import org.apache.logging.log4j.LogManager;

/**
 * Whether the installed DivineRPG already carries the bug fixes the coremod would otherwise patch in (a build of the fixes branch,
 * https://github.com/Keeg4n/DivineRPG, marked by the class net.divinerpg.libs.Fixes). Then the fix transformers leave DivineRPG
 * alone: patching fixed code again is at best useless and at worst doubles the fix (tree shift). Read lazily, at the first
 * DivineRPG class load, when the mod jars are on the class path.
 */
public final class DivineFixes {

    private static Boolean present;

    private DivineFixes() {}

    public static boolean present() {
        if (present == null) {
            present = DivineFixes.class.getClassLoader().getResource("net/divinerpg/libs/Fixes.class") != null;
            if (present) LogManager.getLogger("divinerpgextended-core").info("DivineRPG carries the fixes: the coremod does not patch them again");
        }
        return present;
    }
}
