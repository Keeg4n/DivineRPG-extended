package com.divinerpgextended.asm;

import java.util.Map;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/**
 * Coremod of the DivineRPG Extended part. DivineRPG itself is changed in its source (this tree); the coremod only touches code there is
 * no source for:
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
 * <li>DivineRPG, where no event can do it: the arcana reserve above 200 and spending by the add-on's rules ({@link ArcanaTransformer}:
 * ArcanaHelper and its client bar), Thaumcraft interfaces of built-in goggles on its armor ({@link GogglesTransformer}).</li>
 * </ul>
 * TransformerTargetsTest checks every patch against the real jars; see extended/docs/asm-patches.md.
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
