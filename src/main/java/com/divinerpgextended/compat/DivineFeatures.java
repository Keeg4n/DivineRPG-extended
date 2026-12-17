package com.divinerpgextended.compat;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import net.divinerpg.entities.base.EntityDivineRPGBoss;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * What the server's DivineRPG build does itself. The add-on runs next to plain DivineRPG 1.4.2.3 (the server's since 17.12.2026) or
 * 1.4.1.5, or a build with any subset of the fixes of Keeg4n/DivineRPG redserver-fixes (FIXES-REDSERVER.md there); where Divine has a
 * capability, the add-on leaves the job to it.
 * Found once in postInit ({@link #detect}), without reflection into Divine's members, and logged as one line:
 * <ul>
 * <li>{@link #bossData()} - EntityDivineRPGBoss implements IBossDisplayData (fix 65ad1955b), a class check. Boss.isBoss accepts both
 * anyway, so it is only reported;</li>
 * <li>{@link #vetheaSwap()} - Divine's setting for its separate Vethea inventory (fix 44d03663a, the same setting as DivineRPG 1.4.2.3)
 * and {@link #lheivaBelt()} - its setting for the Band of Heiva Hunting that L'Heiva needs (fix 7f40c93c4): read from Divine's own
 * config file with Forge's Configuration, read only ({@link #read});</li>
 * <li>{@link #teleportGuard()} - Divine's own protected-region check of the Ender Scepter and the Teleportation Crystal (fix b21f12362,
 * which adds the class net.divinerpg.utils.TeleportGuard together with its two calls). This is a class-presence check: the class file is
 * looked up as a resource of Divine's class loader, nothing is loaded or called;</li>
 * <li>population events cannot be known before chunks generate: {@link #onPopulatePre} notes the worlds whose chunk provider posts
 * PopulateChunkEvent.Pre, and {@link #onGenerate} logs once per Divine world, at its first new chunk, whether its provider does;</li>
 * <li>the coremod's temporary bridges (asm/Bridge: fixes patched into DivineRPG only where its code is still that of a known release) and
 * what each one did, handed in by the proxy as a text. Where DivineRPG has the fix, its bridge is skipped: the Vethea swap and L'Heiva
 * bridges stand down exactly where the build has the setting read above, because that setting changes the very methods the bridge would
 * patch (the admin's 1.4.2.3 reads the Vethea one at the bed only: its portal is bridged and follows the setting).</li>
 * </ul>
 */
public final class DivineFeatures {

    /** Divine's config file in the config folder. Forge writes category names lowercased ("vethea inventory"). */
    public static final String CONFIG = "DivineRPG.cfg";
    public static final String VETHEA_INVENTORY = "Vethea Inventory", VETHEA_SWAP = "Enable Vethea-exclusive inventory system";
    public static final String VETHEA_MOBS = "Vethea Mobs", LHEIVA_BELT = "Require Band of Heiva Hunting to hurt L Heiva";
    static final String TELEPORT_GUARD = "net/divinerpg/utils/TeleportGuard.class";

    private static final Logger LOG = LogManager.getLogger("divinerpgextended");

    private static boolean bossData, teleportGuard;
    /** null - the setting is not in Divine's config (a build without it). */
    private static Boolean vetheaSwap, lheivaBelt;

    /** World provider classes whose chunk provider posted PopulateChunkEvent.Pre; Divine world providers already logged. */
    private static final Set<Class<?>> POSTING = new HashSet<>(), REPORTED = new HashSet<>();

    private DivineFeatures() {}

    /**
     * Once in postInit: Divine has read (and saved) its config in its own preInit by then. {@code bridges} - what the coremod's temporary
     * bridges did (asm/Bridge.summary), for the same line.
     */
    public static void detect(File configDir, String bridges) {
        bossData = IBossDisplayData.class.isAssignableFrom(EntityDivineRPGBoss.class);
        ClassLoader divine = EntityDivineRPGBoss.class.getClassLoader();
        teleportGuard = divine != null && divine.getResource(TELEPORT_GUARD) != null;
        Configuration cfg = read(new File(configDir, CONFIG));
        vetheaSwap = setting(cfg, VETHEA_INVENTORY, VETHEA_SWAP);
        lheivaBelt = setting(cfg, VETHEA_MOBS, LHEIVA_BELT);
        LOG.info(summary(bossData, vetheaSwap, lheivaBelt, teleportGuard, bridges));
    }

    /** Divine's bosses are IBossDisplayData (its own or through the add-on's bridge). */
    public static boolean bossData() {
        return bossData;
    }

    /** Divine's Vethea inventory setting: null - absent (plain 1.4.1.5 always swaps). */
    public static Boolean vetheaSwap() {
        return vetheaSwap;
    }

    /** Divine swaps the inventory at the Nightmare Bed and the Vethea portal: its setting is absent or on. */
    public static boolean vetheaSwapOn() {
        return vetheaSwap == null || vetheaSwap;
    }

    /** Divine's L'Heiva belt setting: null - absent (plain 1.4.1.5 always needs the belt). */
    public static Boolean lheivaBelt() {
        return lheivaBelt;
    }

    /** Divine asks the server's region plugins itself before an Ender Scepter or Teleportation Crystal teleport. */
    public static boolean teleportGuard() {
        return teleportGuard;
    }

    /**
     * Divine's config file, read only: null when it is not there (Forge's Configuration would create a missing file). It is never saved
     * here. Forge's loader renames a file it cannot parse, but Divine has loaded and saved this very file with the same loader in its
     * preInit, so it parses.
     */
    static Configuration read(File f) {
        if (!f.isFile()) return null;
        try {
            return new Configuration(f);
        } catch (Throwable t) { // Forge's loader on another mod's file
            LOG.warn("DivineRPG: could not read {} ({}), its settings count as absent", f, t.toString());
            return null;
        }
    }

    /** A boolean setting of Divine's config: null when the file or the setting is absent. Unreadable values count as Divine's default, true. */
    static Boolean setting(Configuration cfg, String category, String key) {
        String cat = category.toLowerCase(Locale.ENGLISH);
        if (cfg == null || !cfg.hasKey(cat, key)) return null;
        return cfg.getCategory(cat).get(key).getBoolean(true);
    }

    /** A boolean setting of Divine's config as it reads in the file, with the value to set: for a startup note that names it exactly. */
    public static String line(String category, String key, boolean value) {
        return "B:\"" + key + "\"=" + value + " in the \"" + category.toLowerCase(Locale.ENGLISH) + "\" section of config/" + CONFIG;
    }

    /** The startup line. */
    static String summary(boolean bossData, Boolean vetheaSwap, Boolean lheivaBelt, boolean teleportGuard, String bridges) {
        return "DivineRPG: bosses are IBossDisplayData: " + yes(bossData) + ", Vethea inventory swap setting: " + value(vetheaSwap)
            + ", L'Heiva belt setting: " + value(lheivaBelt) + ", own Ender Scepter and Teleportation Crystal teleport guard: "
            + yes(teleportGuard) + ", population events: logged per Divine world at its first new chunk, temporary bridges: " + bridges;
    }

    private static String yes(boolean b) {
        return b ? "yes" : "no";
    }

    private static String value(Boolean b) {
        return b == null ? "absent" : b ? "on" : "off";
    }

    /** Step of WorldRules.populatePre: this world's chunk provider posts Forge's population events. */
    public static void onPopulatePre(PopulateChunkEvent.Pre e) {
        POSTING.add(e.world.provider.getClass());
    }

    /**
     * The first part of the add-on's first world generator (world/Generators), an IWorldGenerator. FML runs world generators right after
     * the chunk provider's populate, so a provider that posts PopulateChunkEvent.Pre has posted it for this chunk by now (Divine 1.4.1.5:
     * only Mortum; Vethea posts Post alone). Logged once per Divine world provider.
     */
    public static void onGenerate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider generator, IChunkProvider provider) {
        if (world.provider == null) return;
        Class<?> p = world.provider.getClass();
        if (!p.getName().startsWith("net.divinerpg.") || !REPORTED.add(p)) return;
        LOG.info("DivineRPG: {}population events from {} (dimension {})", POSTING.contains(p) ? "" : "no ",
            generator == null ? p.getSimpleName() : generator.getClass().getSimpleName(), world.provider.dimensionId);
    }
}
