package com.divinerpgextended.arch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

import com.divinerpgextended.arch.SourceTree.Source;
import com.divinerpgextended.asm.DreCorePlugin;
import com.divinerpgextended.asm.Dump;

/**
 * Where the add-on reaches into DivineRPG, pinned. DivineRPG runs unmodified next to the add-on and has no hooks into it: a private
 * Divine member the add-on needs is a line in the DivineRPG section of the access transformer (then tools/divine_dev_jar.sh rebuilds
 * the dev jar), and a coremod patch on a Divine class needs the owner's approval and a section in docs/asm-patches.md. Every such
 * entry is listed here, so a new one is a conscious edit of this test, made in the same commit.
 */
public class DivineBoundaryTest {

    static final File AT = new File("src/main/resources/META-INF/divinerpgextended_at.cfg");

    /** The DivineRPG lines of the access transformer (comments and extra spaces removed). */
    static final List<String> DIVINE_AT = Arrays.asList(
        "public net.divinerpg.items.base.ItemProjectileShooter ammo",
        "public net.divinerpg.items.base.ItemProjectileShooter uses",
        "public net.divinerpg.items.base.ItemProjectileShooter delay",
        "public net.divinerpg.items.base.ItemProjectileShooter soundName",
        "public net.divinerpg.entities.base.EntityDivineArrow field_70254_i",
        "public net.divinerpg.entities.base.EntityDivineArrow field_70252_j",
        "public net.divinerpg.entities.base.EntityHeatSeekingProjectile target",
        "public net.divinerpg.entities.vanilla.projectile.EntityShooterBullet damage",
        "public net.divinerpg.utils.events.ArcanaHelper player",
        "public net.divinerpg.items.base.ItemDivineArmor unbreakable",
        "public net.divinerpg.items.base.ItemDivineArmor fullReduction",
        "public net.divinerpg.items.base.ItemDivineArmor damageReduction",
        "public net.divinerpg.utils.recipes.RecipesInfusionTable$InfusionRecipe",
        "public net.divinerpg.utils.recipes.RecipesInfusionTable$InfusionRecipe lumpCount",
        "public net.divinerpg.entities.vanilla.EntityKingOfScorchers special",
        "public net.divinerpg.entities.vethea.EntityHiveQueen spawnTick",
        "public net.divinerpg.entities.vanilla.EntityAyeraco waitTick",
        "public net.divinerpg.entities.vanilla.EntityAyeraco attacks",
        "public net.divinerpg.entities.vanilla.EntityAyeraco moveX",
        "public net.divinerpg.entities.vanilla.EntityAyeraco moveZ",
        "public net.divinerpg.entities.vanilla.EntityAyeracoRed healTick",
        "public net.divinerpg.items.base.ItemProjectileShooter damage",
        "public net.divinerpg.items.base.ItemProjectileShooter projectileTex",
        "public net.divinerpg.items.base.ItemProjectileShooter hasParticle",
        "public net.divinerpg.items.base.ItemProjectileShooter fx",
        "public net.divinerpg.items.base.ItemModBow arrow",
        "public net.divinerpg.items.base.ItemModBow arrowTex",
        "public net.divinerpg.items.base.ItemModBow damageMin",
        "public net.divinerpg.items.base.ItemModBow damageMax",
        "public net.divinerpg.items.base.ItemModBow unbreakable",
        "public net.divinerpg.items.base.ItemModBow needArrow",
        "public net.divinerpg.items.base.ItemModBow sound",
        "public net.divinerpg.items.arcana.ItemLaVekor arcana",
        "public net.divinerpg.items.base.ItemThrowable damage",
        "public net.divinerpg.items.arcana.ItemArcanaPotion amountToAdd",
        "public net.divinerpg.blocks.base.portal.BlockModPortal dimensionID",
        "public net.divinerpg.blocks.base.portal.BlockModPortal blockFrame",
        "public net.divinerpg.entities.arcana.EntityWraith age",
        "public net.divinerpg.items.vethea.ItemVetheanFood food",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem rightShoulder",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem rightArm",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem rightHand",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem leftShoulder",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem leftArm",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem leftHand",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem rightLeg",
        "public net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem leftLeg",
        "public net.divinerpg.client.render.entity.vanilla.model.ModelLiopleurodon head",
        "public net.divinerpg.client.render.entity.vanilla.model.ModelCrab RearEnd",
        "public net.divinerpg.client.render.entity.vanilla.model.ModelGlacon head",
        "public net.divinerpg.client.render.entity.vanilla.model.ModelDramcryx WolfHead");

    /**
     * The coremod's transformers in the order of DreCorePlugin (without the dump wrappers): 8 on Minecraft and Forge, 6 on other mods,
     * 2 on DivineRPG (Arcana, Goggles) and the temporary bridges on DivineRPG (asm/Bridge: fixes of the redserver-fixes branch, each one
     * only where DivineRPG is still 1.4.1.5 there; the owner's decision, to be removed once the admin's DivineRPG has the fixes).
     */
    static final List<String> TRANSFORMERS = Arrays.asList(
        "CameraTransformer", "WaterTransformer", "SpawnTransformer", "AmmoTransformer",
        "AmmoCountTransformer", "EasterArmorTransformer", "MiningGuardTransformer", "ArmorTickTransformer",
        "AreaBreakTransformer", "BaublesTransformer", "BiomeMutationTransformer", "BiomeRitualTransformer",
        "MorphModelTransformer", "MoverTransformer", "ArcanaTransformer", "GogglesTransformer",
        "FurnaceTransformer", "BossStatusTransformer", "TreeShiftTransformer", "VetheaGenTransformer", "VetheaSwapTransformer",
        "LheivaTransformer");

    /**
     * "File: DivineRPG name" of every DivineRPG class named in the coremod's patch code (asm/, not its hooks). Two patches with the owner's
     * approval: the arcana maximum and prices, the Goggles of Revealing interfaces; and the temporary bridges, with his decision.
     */
    static final List<String> DIVINE_PATCH_TARGETS = Arrays.asList(
        "ArcanaTransformer: net.divinerpg.utils.events.ArcanaHelper", "ArcanaTransformer: net.divinerpg.utils.events.ClientTicker",
        "ArcanaTransformer: net.divinerpg.client.ArcanaRenderer",
        "BossStatusTransformer: net.divinerpg.entities.base.EntityDivineRPGBoss",
        "FurnaceTransformer: net.divinerpg.blocks.base.tileentity.TileEntityInfiniteFurnace",
        "GogglesTransformer: net.divinerpg.items.base.ItemDivineArmor",
        "LheivaTransformer: net.divinerpg.entities.vethea.EntityLheiva",
        "TreeShiftTransformer: net.divinerpg.dimensions.twilight.eden.ChunkProviderEden",
        "TreeShiftTransformer: net.divinerpg.dimensions.twilight.wildwood.ChunkProviderWildwood",
        "TreeShiftTransformer: net.divinerpg.dimensions.twilight.apalachia.ChunkProviderApalachia",
        "TreeShiftTransformer: net.divinerpg.dimensions.twilight.skythern.ChunkProviderSkythern",
        "TreeShiftTransformer: net.divinerpg.dimensions.twilight.mortum.ChunkProviderMortum",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.ChunkProviderVethea",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.WorldGenVetheanFlower",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.all.CeilingTexture",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.all.WorldGenConeDown",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.all.WorldGenConeUp",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.all.WorldGenInverseTree",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer1.WorldGenLayer1BigTree",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer1.WorldGenLayer1Forest",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer2.WorldGenLayer2Forest",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer3.Tree7",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer3.Tree8",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer3.WorldGenLayer3SmallTree",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer4.Layer4Tree1",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.layer4.Layer4Tree2",
        "VetheaGenTransformer: net.divinerpg.dimensions.vethea.village.WorldGenVillageIsland",
        "VetheaSwapTransformer: net.divinerpg.blocks.vethea.BlockNightmareBed",
        "VetheaSwapTransformer: net.divinerpg.blocks.vethea.BlockVetheaPortal");

    /**
     * DivineRPG handlers the add-on takes off the Forge bus at startup and does the work of itself (EventHub.offForeign calls), full
     * names: the armor set handler (perk/ArmorSets).
     */
    static final List<String> DIVINE_HANDLERS_OFF = Arrays.asList("net.divinerpg.utils.events.EventArmorFullSet");

    private static final Pattern OFF_FOREIGN = Pattern.compile("EventHub\\s*\\.\\s*offForeign\\s*\\(\\s*([\\w.]+?)\\s*\\.\\s*class\\b");

    /** The DivineRPG lines of the access transformer as they are now (TransformerTargetsTest checks them against each DivineRPG jar). */
    public static List<String> divineAtLines() throws IOException {
        List<String> out = new ArrayList<String>();
        for (String line : Files.readAllLines(AT.toPath(), StandardCharsets.UTF_8)) {
            String l = line.replaceAll("#.*", "").trim().replaceAll("\\s+", " ");
            String[] w = l.split(" ");
            if (w.length >= 2 && w[1].startsWith("net.divinerpg.")) out.add(l);
        }
        return out;
    }

    @Test
    public void accessTransformerDivineLines() throws IOException {
        List<String> now = divineAtLines();
        Set<String> added = new LinkedHashSet<String>(now), removed = new LinkedHashSet<String>(DIVINE_AT);
        added.removeAll(DIVINE_AT);
        removed.removeAll(now);
        if (!added.isEmpty() || !removed.isEmpty()) {
            fail("The DivineRPG lines of " + AT + " changed: update DivineBoundaryTest.DIVINE_AT in the same commit (and run "
                + "tools/divine_dev_jar.sh).\n  added: " + added + "\n  removed: " + removed);
        }
    }

    @Test
    public void divineHandlersTakenOff() throws IOException {
        List<String> now = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            Matcher m = OFF_FOREIGN.matcher(s.bare);
            while (m.find()) {
                String name = m.group(1);
                if (name.indexOf('.') < 0) { // a simple name: its import
                    Matcher imp = Pattern.compile("import\\s+([\\w.]+\\." + name + ")\\s*;").matcher(s.code);
                    name = imp.find() ? imp.group(1) : s.className() + ": " + name;
                }
                if (name.startsWith("net.divinerpg.")) now.add(name);
            }
        }
        assertEquals("the add-on takes DivineRPG handlers off the event bus: each one replaces Divine's own rules, a conscious edit of "
            + "DivineBoundaryTest.DIVINE_HANDLERS_OFF", DIVINE_HANDLERS_OFF, now);
    }

    @Test
    public void coremodTransformers() {
        List<String> now = new ArrayList<String>();
        for (String name : new DreCorePlugin().getASMTransformerClass()) {
            if (!name.startsWith(Dump.class.getName())) now.add(name.substring(name.lastIndexOf('.') + 1));
        }
        assertEquals("the coremod's transformers changed: a new patch needs a reason (few patches is an admin's requirement), a section "
            + "in docs/asm-patches.md and its line here", TRANSFORMERS, now);
    }

    @Test
    public void divinePatchTargets() throws IOException {
        List<String> now = new ArrayList<String>();
        for (Source s : SourceTree.all()) {
            if (!s.path.startsWith("asm/") || s.path.startsWith("asm/hooks/")) continue;
            for (int[] lit : MetricsRatchetTest.literals(s)) {
                String text = s.code.substring(lit[0] + 1, lit[1]);
                if (text.contains("net.divinerpg") || text.contains("net/divinerpg")) now.add(s.className() + ": " + text);
            }
        }
        assertEquals("the coremod names DivineRPG classes: a patch on Divine needs the owner's approval, a section in docs/asm-patches.md "
            + "and its line in DivineBoundaryTest.DIVINE_PATCH_TARGETS", DIVINE_PATCH_TARGETS, now);
    }
}
