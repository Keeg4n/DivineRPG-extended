# Bytecode patches (coremod)

The add-on ships a coremod (`com.divinerpgextended.asm.DreCorePlugin`) with 33 class transformers. Transformers live in
`com.divinerpgextended.asm`, the static methods the patched code calls live in `com.divinerpgextended.asm.hooks`.

Every transformer finds its target by class name and its methods by name and descriptor (SRG names where Minecraft is
obfuscated). If the target is not found or does not look as expected, the class is left untouched and the fix is silently
off: the game does not crash, but the patch does not work either. A rebuilt or renamed copy of a target mod therefore needs
the patch checked again: `TransformerTargetsTest` (unit test) runs every transformer over the jars given with
`-PtestJars` and fails on a target that is not patched, on patched bytecode that does not verify and on a call to a
missing hook.

To see what the coremod did to a class, start the game with `-Ddre.asm.dump=true`: every class the add-on's transformers
changed is written to `asm-dump/` of the game directory as `<class>.orig.class` (as it came) and `<class>.class` (after the
patches); `javap -c` or any decompiler shows the difference. `-Ddre.asm.dump=<directory>` writes elsewhere.

The table says where each patch belongs if the target mod is maintained as a fork (rebuilt from sources). In that case
the change is better made directly in the fork's source and the transformer removed.

## DivineRPG bug fixes - belong in a DivineRPG fork

These fixes are made in the source of DivineRPG in the `fixes` branch of https://github.com/Keeg4n/DivineRPG (based on the
upstream `1.7.10` branch, one commit per fix, see FIXES.md there). A build of that branch carries the class
`net.divinerpg.libs.Fixes` (`asm/DivineFixes`); with it the add-on does not apply FurnaceTransformer and BossStatusTransformer, and TreeShiftHooks does not shift trees a second time.
LightningTransformer also replaces the fork's `EntityWeaponLightning` with the add-on's lightning. The other transformers of this
table do nothing on the fork (the code they look for is gone) or only add the add-on's own rules on top.

| Transformer | Target | What it fixes |
|---|---|---|
| ArmorSetTransformer | `EventArmorFullSet` | set bonuses kept in shared static fields: client and server overwrite each other in singleplayer, in PvP the attacker's bonus is computed from the victim's armor |
| BossStatusTransformer | `EntityDivineRPGBoss` | bosses lack `IBossDisplayData`, so other mods treat them as plain mobs (Blood Magic sacrificial dagger kills them in one hit) |
| FurnaceTransformer | `TileEntityInfiniteFurnace` | side logic copied from the vanilla furnace: hoppers and pipes cannot insert or extract |
| PortalTransformer | `BlockModPortal` | every portal entry searches the paired portal by slow brute force |
| TreeShiftTransformer | `net.divinerpg.dimensions.twilight.*` | trees placed from the chunk corner without the +8 shift spill into loaded neighbors; light recalculation stutters |
| VetheaGenTransformer | `net.divinerpg.dimensions.vethea.*` | decoration reads and notifies neighbor chunks, generating them in a chain (steps up to 9 s) |
| VetheaSwapTransformer | `BlockNightmareBed`, `BlockVetheaPortal` | 1.4.1.5 always swaps the inventory into NBT on entering Vethea (no setting as in 1.4.2.3) |
| LightningTransformer | `ItemStormSword`, `ItemSerenadeStriker` | plain lightning bolts; replaced with the add-on's safe lightning |
| TeleportTransformer | `ItemEnderScepter`, `ItemTeleportationCrystal` | teleports ignore protected regions |
| (resources) | Divine `sounds.json` | mob and boss sounds in the master category; see `client/DivineSoundCategories` |

No longer in the add-on: the DivineRPG of the RedServer Magic pack already fixes them, and so does the fixes branch
(see `docs/redserver-magic-divine.md`). On a plain DivineRPG 1.4.1.5 these bugs are back.

| Removed | What it fixed |
|---|---|
| AyeracoTransformer, sibling save part | saving an Ayeraco without linked siblings crashes the chunk save (chunk loss); with Morph the kill crashes too |
| NearChatTransformer | the Ayeraco summon messages go to the whole server instead of players nearby |
| BiomeIdGuard (config) | default biome IDs 100-107 collide with Biomes O' Plenty |

## Add-on gameplay on DivineRPG classes - simpler in a fork, but these are features, not fixes

| Transformer | Target | What it does |
|---|---|---|
| AmmoTransformer | Divine bows and shooters, `ItemBow` | loaded ammo inside the weapon is used before the inventory |
| ArcanaTransformer | `ArcanaHelper`, `ClientTicker`, `ArcanaRenderer`, `ItemArcanaPotion` | per-player arcana maximum instead of hardcoded 200; potion drinkable at a full bar |
| ArcanaUseTransformer | all `net.divinerpg.*` callers of `ArcanaHelper.useBar/forceRegen` | arcana prices and cooldowns by the add-on rules |
| AttractorTransformer | `EntityAttractor` | the pull respects the PvP flag of protected regions |
| AyeracoTransformer | `EntityAyeraco` | flight and upward teleport of the aerie horde |
| DiskTransformer | `ItemVetheanDisk` | the add-on's disk throw |
| GogglesTransformer | `ItemDivineArmor` | built-in Goggles of Revealing (Thaumcraft interfaces) |
| IceikaThroneTransformer | `ChunkProviderIceika` | population skips the Frozen Throne arena |
| ThrowableTransformer | `ItemThrowable`, `ItemVileStorm` | assembled stacks of throwing weapons |
| VetheaTransformer | infusion table, `EntityLheiva`, `EventArmorTick` | infusion recipes, L'Heiva without the belt, Vethea armor rules |
| WatcherTransformer | `EntityTheWatcher` | the lair fight |

## Fixes in other mods of the modpack - belong in those mods' forks

| Transformer | Target | What it fixes |
|---|---|---|
| AreaBreakTransformer | Blood Magic bound tools, Botania `ToolCommons`, Thaumcraft `BlockUtils` | area breaking without a break event ignores protected regions |
| BiomeRitualTransformer | Blood Magic `RitualEffectBiomeChanger` | writes the array index instead of the biome ID after the first gap |
| MorphModelTransformer | Morph `ModelHelper` | display list deleted twice for models sharing a part, the player is kicked |
| MoverTransformer | Blood Magic Teleposer, Thaumic Tinkerer dislocation focus | Arcana spawners may be moved but not mined |
| BaublesTransformer | Baubles | other mods' accessories are silent in the Vethea dream |
| BiomeMutationTransformer | vanilla `GenLayerHills`, BoP `GenLayerMutationBOP` | Twilight Forest biomes registered at ID+128 grow in the Overworld as "mutations" |

## Minecraft and Forge hooks - no fork possible, no Forge event exists

| Transformer | Target | Why |
|---|---|---|
| AmmoCountTransformer | `RenderItem` | ammo count on the item icon |
| ArmorTickTransformer | `InventoryPlayer` | armor tick suppressed in the Vethea dream |
| CameraTransformer | `EntityRenderer` | camera roll in the Apalachia cart |
| EasterArmorTransformer | `Item`, `ForgeHooksClient` | armor model for stands and mobs |
| MiningGuardTransformer | `ForgeHooks` | real hardness of guarded blocks for players |
| SpawnTransformer | `WorldServer`, `SpawnerAnimals` | spawn by progression rank |
| WaterTransformer | `BlockLiquid` | Eden water texture and flow |
