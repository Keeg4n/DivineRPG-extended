package com.divinerpgextended.client.tooltip;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.junit.Test;

public class TooltipRuTest {

    @Test
    public void everyRuleHasARussianLine() throws Exception {
        InputStream in = TooltipRuTest.class.getResourceAsStream("/assets/divinerpgextended/lang/ru_RU.lang");
        Set<String> keys = new HashSet<String>();
        for (String l : IOUtils.readLines(in, "UTF-8")) if (l.contains("=") && !l.startsWith("#")) keys.add(l.substring(0, l.indexOf('=')).trim());
        in.close();
        List<String> missing = new ArrayList<String>();
        for (String k : TooltipRu.keys()) if (!keys.contains(k)) missing.add(k);
        assertTrue("no translation for " + missing, missing.isEmpty());
    }

    @Test
    public void numbersGoIntoTheTranslation() {
        assertArrayEquals(new String[] { "dre.tip.fills", "3.0" }, TooltipRu.rule("Fills 3.0 Hunger Bars"));
        assertArrayEquals(new String[] { "dre.tip.faster", "2.5" }, TooltipRu.rule("2.5 Times Faster"));
    }

    @Test
    public void namedPetsComeBeforeThePlainPetLine() {
        assertEquals("dre.tip.pet_named", TooltipRu.rule("Spawns a pet Paratiku")[0]);
        assertEquals("dre.tip.pet_grizzle_white", TooltipRu.rule("Spawns a pet White Grizzle")[0]);
        assertEquals("dre.tip.pet", TooltipRu.rule("Spawns a pet")[0]);
    }

    @Test
    public void otherLinesStayAsTheyAre() {
        assertNull(TooltipRu.rule("Ranged Damage: 12"));
        assertNull(TooltipRu.rule(""));
    }
}
