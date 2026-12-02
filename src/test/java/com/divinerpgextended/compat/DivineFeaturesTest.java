package com.divinerpgextended.compat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

import net.minecraftforge.common.config.Configuration;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import cpw.mods.fml.relauncher.FMLInjectionData;

/** Divine's settings are read from its config file as Forge writes it, without touching the file; the startup line. */
public class DivineFeaturesTest {

    @Rule
    public TemporaryFolder dir = new TemporaryFolder();

    private static Field home;
    private static Object homeWas;

    /** Forge's Configuration asks FML for the game folder, which only a running game has: the tests give it one. */
    @BeforeClass
    public static void gameFolder() throws Exception {
        home = FMLInjectionData.class.getDeclaredField("minecraftHome");
        home.setAccessible(true);
        homeWas = home.get(null);
        if (homeWas == null) home.set(null, new File(System.getProperty("java.io.tmpdir")));
    }

    @AfterClass
    public static void restore() throws Exception {
        home.set(null, homeWas);
    }

    /** A DivineRPG.cfg as a build with both settings saves it (categories lowercased, as Forge writes them). */
    private static final String WITH_SETTINGS = String.join("\n",
        "# Configuration file",
        "",
        "dimension {",
        "    I:\"Vethea dimension ID\"=55",
        "}",
        "",
        "",
        "\"vethea inventory\" {",
        "    B:\"Enable Vethea-exclusive inventory system\"=false",
        "}",
        "",
        "",
        "\"vethea mobs\" {",
        "    # true (as in DivineRPG 1.4.1.5): a player can hurt L Heiva only while carrying a Band of Heiva Hunting.",
        "    B:\"Require Band of Heiva Hunting to hurt L Heiva\"=true",
        "}",
        "");

    /** The same file of plain 1.4.1.5: no such settings. */
    private static final String PLAIN = String.join("\n",
        "# Configuration file",
        "",
        "dimension {",
        "    B:\"Keep loading Vethea\"=false",
        "    I:\"Vethea dimension ID\"=55",
        "}",
        "");

    private File write(String text) throws IOException {
        File f = new File(dir.getRoot(), DivineFeatures.CONFIG);
        Files.write(f.toPath(), text.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    @Test
    public void settingsOfABuildThatHasThem() throws IOException {
        File f = write(WITH_SETTINGS);
        byte[] before = Files.readAllBytes(f.toPath());
        long when = f.lastModified();
        Configuration cfg = DivineFeatures.read(f);
        assertNotNull(cfg);
        assertEquals(Boolean.FALSE, DivineFeatures.setting(cfg, DivineFeatures.VETHEA_INVENTORY, DivineFeatures.VETHEA_SWAP));
        assertEquals(Boolean.TRUE, DivineFeatures.setting(cfg, DivineFeatures.VETHEA_MOBS, DivineFeatures.LHEIVA_BELT));
        assertArrayEquals("the file is only read", before, Files.readAllBytes(f.toPath()));
        assertEquals(when, f.lastModified());
        assertEquals("nothing else is written next to it", Arrays.asList(DivineFeatures.CONFIG), Arrays.asList(dir.getRoot().list()));
    }

    @Test
    public void plainDivineHasNoSettings() throws IOException {
        Configuration cfg = DivineFeatures.read(write(PLAIN));
        assertNull(DivineFeatures.setting(cfg, DivineFeatures.VETHEA_INVENTORY, DivineFeatures.VETHEA_SWAP));
        assertNull(DivineFeatures.setting(cfg, DivineFeatures.VETHEA_MOBS, DivineFeatures.LHEIVA_BELT));
    }

    @Test
    public void aMissingFileIsNotCreated() {
        File f = new File(dir.getRoot(), DivineFeatures.CONFIG);
        assertNull(DivineFeatures.read(f));
        assertNull(DivineFeatures.setting(null, DivineFeatures.VETHEA_INVENTORY, DivineFeatures.VETHEA_SWAP));
        assertFalse(f.exists());
    }

    @Test
    public void theLineNamesTheSettingAsTheFileHasIt() {
        assertEquals("B:\"Require Band of Heiva Hunting to hurt L Heiva\"=false in the \"vethea mobs\" section of config/DivineRPG.cfg",
            DivineFeatures.line(DivineFeatures.VETHEA_MOBS, DivineFeatures.LHEIVA_BELT, false));
        assertEquals("B:\"Enable Vethea-exclusive inventory system\"=false in the \"vethea inventory\" section of config/DivineRPG.cfg",
            DivineFeatures.line(DivineFeatures.VETHEA_INVENTORY, DivineFeatures.VETHEA_SWAP, false));
    }

    @Test
    public void summaryLine() {
        assertEquals("DivineRPG: bosses are IBossDisplayData: no, Vethea inventory swap setting: absent, L'Heiva belt setting: absent, "
            + "own Ender Scepter and Teleportation Crystal teleport guard: no, population events: logged per Divine world at its first "
            + "new chunk, temporary bridges: furnace sides bridged", DivineFeatures.summary(false, null, null, false, "furnace sides bridged"));
        assertEquals("DivineRPG: bosses are IBossDisplayData: yes, Vethea inventory swap setting: off, L'Heiva belt setting: on, "
            + "own Ender Scepter and Teleportation Crystal teleport guard: yes, population events: logged per Divine world at its first "
            + "new chunk, temporary bridges: furnace sides skipped", DivineFeatures.summary(true, Boolean.FALSE, Boolean.TRUE, true,
                "furnace sides skipped"));
    }
}
