# Bytecode patches (coremod)

The add-on ships a coremod (`com.divinerpgextended.asm.DreCorePlugin`) with 29 class transformers. Transformers live in
`com.divinerpgextended.asm`, the static methods the patched code calls live in `com.divinerpgextended.asm.hooks`.

Every transformer finds its target by class name and its methods by name and descriptor (SRG names where Minecraft is
obfuscated). If the target is not found or does not look as expected, the class is left untouched and the fix is silently
off: the game does not crash, but the patch does not work either. A rebuilt or renamed copy of a target mod therefore needs
the patch checked again: `TransformerTargetsTest` (unit test) runs every transformer over the DivineRPG classes of this build and the jars given with
`-PtestJars` and fails on a target that is not patched, on patched bytecode that does not verify and on a call to a
missing hook.

To see what the coremod did to a class, start the game with `-Ddre.asm.dump=true`: every class the add-on's transformers
changed is written to `asm-dump/` of the game directory as `<class>.orig.class` (as it came) and `<class>.class` (after the
patches); `javap -c` or any decompiler shows the difference. `-Ddre.asm.dump=<directory>` writes elsewhere.

The table says where each patch belongs if the target mod is maintained as a fork (rebuilt from sources). In that case
the change is better made directly in the fork's source and the transformer removed.

## DivineRPG bug fixes

In this tree (branch `extended-for-rs` of https://github.com/Keeg4n/DivineRPG) DivineRPG 1.4.1.5 and the add-on are built into
one jar, and the DivineRPG bugs are fixed in the DivineRPG source itself (`java/net/divinerpg`), one commit per fix. The add-on
no longer patches them at load time.

| Fixed in the DivineRPG source | Was the add-on patch |
|---|---|
| Ayeraco without pack siblings crashes the chunk save | AyeracoTransformer, sibling save part |
| Ayeraco summon messages go to the whole server (now within 64 blocks) | NearChatTransformer |
| Biome IDs 100-107 collide with Biomes O' Plenty (defaults 170-177, a taken ID moves to a free one) | BiomeIdGuard |
| Set bonuses in shared fields; the hurt and attack set handlers are removed, the add-on computes them (`perk/ArmorSets`) | ArmorSetTransformer |
| Bosses lack `IBossDisplayData` | BossStatusTransformer |
| Infinite furnaces do not work with hoppers and pipes | FurnaceTransformer |
| Vethea decoration generates neighbor chunks in a chain | VetheaGenTransformer |
| Trees of the twilight worlds placed without the +8 shift | the shift of TreeShiftHooks (now 0) |
| Mob and boss sounds in the master category | (resources) |

Patches on DivineRPG classes that remain (to be moved into the source the same way):

| Transformer | Target | What it does |
|---|---|---|
| PortalTransformer | `BlockModPortal` | swaps in `portal/FastTeleporter` (islands under new portals, frame marks) |
| TreeShiftTransformer | `net.divinerpg.dimensions.twilight.*` | marks the time of population (chunks are resent whole) |
| VetheaSwapTransformer | `BlockNightmareBed`, `BlockVetheaPortal` | 1.4.1.5 always swaps the inventory into NBT on entering Vethea |
| LightningTransformer | `ItemStormSword`, `ItemSerenadeStriker` | the add-on's safe lightning |
| TeleportTransformer | `ItemEnderScepter`, `ItemTeleportationCrystal` | teleports ask protected regions |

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
