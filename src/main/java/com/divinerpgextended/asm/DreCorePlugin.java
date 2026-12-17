package com.divinerpgextended.asm;

import java.util.Map;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/**
 * Coremod of DivineRPG Extended. DivineRPG is a separate jar the add-on works with through events and the access transformer; the coremod
 * patches only what no event can reach:
 * <ul>
 * <li>Minecraft and Forge: the camera roll in the Apalachia cart ({@link CameraTransformer}), Eden's golden water
 * ({@link WaterTransformer}), spawning by progression rank ({@link SpawnTransformer}), ammo loaded into the vanilla bow
 * ({@link AmmoTransformer}) and its count on item icons ({@link AmmoCountTransformer}), armor models on stands and mobs
 * ({@link EasterArmorTransformer}), the real hardness of guarded blocks ({@link MiningGuardTransformer}), no armor tick in the Vethea
 * dream ({@link ArmorTickTransformer});</li>
 * <li>other mods of the modpack: area breaking through the break event ({@link AreaBreakTransformer}), silent Baubles accessories in the
 * dream ({@link BaublesTransformer}), Twilight Forest biomes kept out of Overworld mutations ({@link BiomeMutationTransformer}), the
 * Blood Magic Gaia ritual ({@link BiomeRitualTransformer}), Morph models of Divine mobs ({@link MorphModelTransformer}), spawners that
 * may be moved but not mined ({@link MoverTransformer});</li>
 * <li>DivineRPG, two patches approved by the server admin: the arcana reserve above 200 and spending by the add-on's rules
 * ({@link ArcanaTransformer}: ArcanaHelper and its client bar), Thaumcraft interfaces of built-in goggles on its armor
 * ({@link GogglesTransformer}).</li>
 * <li>DivineRPG, temporary bridges ({@link Bridge}): fixes of DivineRPG bugs from the redserver-fixes branch of DivineRPG, patched in
 * only while the server's DivineRPG is still a known release (1.4.1.5, 1.4.2.3) at that place, each switching itself off when DivineRPG has
 * the fix - infinite furnaces for hoppers and pipes ({@link FurnaceTransformer}), bosses as IBossDisplayData
 * ({@link BossStatusTransformer}), twilight trees with the +8 shift ({@link TreeShiftTransformer}), Vethea decoration only in existing
 * chunks ({@link VetheaGenTransformer}), no Vethea inventory swap while the add-on's nightmare is on ({@link VetheaSwapTransformer}),
 * L'Heiva without the Band of Heiva Hunting ({@link LheivaTransformer}).</li>
 * </ul>
 * TransformerTargetsTest checks every patch against the real jars, DivineBoundaryTest pins the list; see docs/asm-patches.md.
 */
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.Name("DivineRPG Extended Core")
@IFMLLoadingPlugin.TransformerExclusions({ "com.divinerpgextended.asm" })
public class DreCorePlugin implements IFMLLoadingPlugin {

    @Override
    public String[] getASMTransformerClass() {
        // Dump.Before / Dump.After stand around the add-on's transformers (-Ddre.asm.dump: dumps of the changed classes)
        return new String[] { Dump.Before.class.getName(),
            // Minecraft and Forge
            CameraTransformer.class.getName(), WaterTransformer.class.getName(), SpawnTransformer.class.getName(), AmmoTransformer.class.getName(),
            AmmoCountTransformer.class.getName(), EasterArmorTransformer.class.getName(), MiningGuardTransformer.class.getName(),
            ArmorTickTransformer.class.getName(),
            // other mods of the modpack
            AreaBreakTransformer.class.getName(), BaublesTransformer.class.getName(), BiomeMutationTransformer.class.getName(),
            BiomeRitualTransformer.class.getName(), MorphModelTransformer.class.getName(), MoverTransformer.class.getName(),
            // DivineRPG
            ArcanaTransformer.class.getName(), GogglesTransformer.class.getName(),
            // DivineRPG, temporary bridges: each one only where DivineRPG lacks its fix
            FurnaceTransformer.class.getName(), BossStatusTransformer.class.getName(), TreeShiftTransformer.class.getName(),
            VetheaGenTransformer.class.getName(), VetheaSwapTransformer.class.getName(), LheivaTransformer.class.getName(),
            Dump.After.class.getName() };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
