package com.divinerpgextended.asm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class BiomeIdGuardTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File config, mods;

    private void setUp() throws Exception {
        config = tmp.newFolder("config");
        mods = tmp.newFolder("mods");
    }

    private void write(String path, String... lines) throws Exception {
        File f = new File(config, path);
        f.getParentFile().mkdirs();
        Files.write(f.toPath(), Arrays.asList(lines), StandardCharsets.UTF_8);
    }

    private List<String> divineConfig() throws Exception {
        return Files.readAllLines(new File(config, "DivineRPG.cfg").toPath(), StandardCharsets.UTF_8);
    }

    @Test
    public void noOtherModsNoChange() throws Exception {
        setUp();
        assertTrue(BiomeIdGuard.resolve(config, mods).isEmpty());
        assertFalse(new File(config, "DivineRPG.cfg").exists());
    }

    @Test
    public void takenDefaultIdsMoveFrom170() throws Exception {
        setUp();
        write("biomesoplenty/ids.cfg", "\"biome ids\" {", "    I:tropics=100", "    I:volcano=101", "}");
        Map<String, Integer> moved = BiomeIdGuard.resolve(config, mods);
        assertEquals(8, moved.size());
        assertEquals(Integer.valueOf(170), moved.get("Apalachia")); // in KEYS order
        assertEquals(Integer.valueOf(177), moved.get("Wildwood"));
        assertTrue(divineConfig().contains("    I:\"Eden biome ID\"=172"));
    }

    @Test
    public void weightsAreNotIds() throws Exception {
        setUp();
        write("biomesoplenty/weights.cfg", "\"biome weights\" {", "    I:tropics=100", "}");
        assertTrue(BiomeIdGuard.takenByOthers(config).isEmpty());
    }

    @Test
    public void bopWithoutItsConfigTakesItsDefaultRange() throws Exception {
        setUp();
        assertTrue(new File(mods, "BiomesOPlenty-1.7.10-2.1.0.jar").createNewFile());
        Map<String, Integer> moved = BiomeIdGuard.resolve(config, mods);
        assertEquals(8, moved.size());
        for (int id : moved.values()) assertTrue(id >= 170 && id <= 255);
    }

    @Test
    public void duplicatesInsideDivineAreResolved() throws Exception {
        setUp();
        write("DivineRPG.cfg", "dimension {", "    I:\"Eden biome ID\"=180", "    I:\"Wildwood biome ID\"=180", "    I:\"Eden dimension ID\"=50", "}");
        Map<String, Integer> moved = BiomeIdGuard.resolve(config, mods);
        assertFalse(moved.isEmpty());
        List<String> out = divineConfig();
        assertTrue("other keys stay", out.contains("    I:\"Eden dimension ID\"=50"));
        Set<Integer> ids = new java.util.HashSet<Integer>(moved.values());
        assertEquals("all distinct", 8, ids.size());
    }

    private void jar(String name, String entry) throws Exception {
        java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(new File(mods, name)));
        z.putNextEntry(new java.util.zip.ZipEntry(entry));
        z.write(1);
        z.closeEntry();
        z.close();
    }

    @Test
    public void fixedDivineIsRecognizedByItsMarker() throws Exception {
        setUp();
        jar("DivineRPG-1.4.2.3.jar", "net/divinerpg/DivineRPG.class");
        assertFalse(BiomeIdGuard.fixedDivine(mods));
        jar("DivineRPG-Extended-1.1.21.jar", "net/divinerpg/libs/Fixes.class"); // not DivineRPG itself
        assertFalse(BiomeIdGuard.fixedDivine(mods));
        jar("divinerpg-1.4.2-fixes.jar", "net/divinerpg/libs/Fixes.class");
        assertTrue(BiomeIdGuard.fixedDivine(mods));
    }

    @Test
    public void vanillaRangesAreNeverUsed() {
        assertTrue(BiomeIdGuard.vanilla(0));
        assertTrue(BiomeIdGuard.vanilla(39));
        assertFalse(BiomeIdGuard.vanilla(40));
        assertTrue(BiomeIdGuard.vanilla(128));
        assertTrue(BiomeIdGuard.vanilla(167));
        assertFalse(BiomeIdGuard.vanilla(170));
    }
}
