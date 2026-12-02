# Bytecode patches (coremod)

The add-on part ships a coremod (`com.divinerpgextended.asm.DreCorePlugin`) with 14 class transformers, all on code there is no
source for: Minecraft and Forge, and other mods of the modpack. DivineRPG is changed in its own source in this tree, so no
transformer touches it. Transformers live in `com.divinerpgextended.asm`, the static methods the patched code calls live in
`com.divinerpgextended.asm.hooks`.

Every transformer finds its target by class name and its methods by name and descriptor (SRG names where Minecraft is
obfuscated). If the target is not found or does not look as expected, the class is left untouched and the fix is silently
off: the game does not crash, but the patch does not work either. A rebuilt or renamed copy of a target mod therefore needs
the patch checked again: `TransformerTargetsTest` (unit test) runs every transformer over the jars given with
`-PtestJars` and fails on a target that is not patched, on patched bytecode that does not verify and on a call to a
missing hook.

To see what the coremod did to a class, start the game with `-Ddre.asm.dump=true`: every class the add-on's transformers
changed is written to `asm-dump/` of the game directory as `<class>.orig.class` (as it came) and `<class>.class` (after the
patches); `javap -c` or any decompiler shows the difference. `-Ddre.asm.dump=<directory>` writes elsewhere.

## DivineRPG patches (unmodified DivineRPG 1.4.1.5)

| Transformer | Target | Why no event can do it |
|---|---|---|
| ArcanaTransformer | `ArcanaHelper.updateAllBars`, `ArcanaHelper.useBar`, client `ClientTicker.tickClient`, `ArcanaRenderer.onTickRender` | the bar is capped at a 200 written into the code (reserve above 200: `ArcanaReserve`), and every Divine item spends through `useBar` at its fixed price (prices, cooldowns, recovery pause: `ArcanaRules`, owner = the item in hand, the Angelic flight by its price) |
| GogglesTransformer | `ItemDivineArmor` (only with Thaumcraft) | Thaumcraft finds goggles by item interfaces (`IRevealer`, `IGoggles`, `IVisDiscountGear`), an interface cannot be added by an event |

Divine items the add-on changes otherwise go through events (`world/PlayerActions`): on the server the add-on denies the
Divine use (`useItem = DENY`) and performs it itself with Divine's logic where its rules differ - loaded ammo of shooters,
bows, the Corrupted Cannon and La Vekor (`perk/AmmoShots`), music weapons and their notes (`boss/NetherArsenal`), throws
from gathered stacks (`perk/ThrowStack`), Vethea disks (`vethea/DiskThrow`), the Strike Serenade's lightning
(`perk/WeaponLightning`), the attractor (`world/twilight/SeaWeapons`); the Ender Scepter and the Teleportation Crystal are
denied when their destination is pinned or protected (`portal/TeleportGuard`); the Storm Sword's ring is struck by the
add-on and Divine's own spend for it refused (through the arcana patch); the arcana potion is drinkable at a full bar and
gives an effect (`magic/ArcanaRules`).

DivineRPG's armor set handler (`EventArmorFullSet`) is taken off the Forge bus in postInit instead of being patched
(`perk/ArmorSets.replaceDivine`, through the access transformer line on `EventBus.listeners`): `perk/ArmorSets` applies every
full-set bonus (hurt, attack, jump, Eden ore drops), so Divine's shared-fields bug in that class no longer runs.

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
| Trees of the twilight worlds placed without the +8 shift | the shift of TreeShiftHooks |
| Mob and boss sounds in the master category | (resources) |

## Add-on rules on DivineRPG classes

Calls in the DivineRPG source, where a coremod patch used to be: weapon lightning (`EntitySafeLightning`), item teleports
(`TeleportGuard.itemTeleport`), the attractor pull (`SeaWeapons.attract`), Vethea disks (`DiskThrow`), throwing stacks
(`ThrowStack`), the Frozen Throne shield of Iceika population (`WorldGenThrone.generateOutside`), the Vethea inventory swap only
while the nightmare is off (`VetheaStash.divineSwap`), the Watcher lair fight (`WatcherHunt`), the aerie horde (`AyeracoHorde`),
the arcana reserve (`ArcanaReserve`) and spending rules (`ArcanaHelper.useBar(cost, owner)` -> `ArcanaRules`), loaded ammo of
shooters (`Ammo.canShoot`, `Ammo.spendShot`), the infusion altar (`Infusion`), L'Heiva and the Miner's Amulet, built-in goggles
(Thaumcraft interfaces with `@Optional`), new portal placement (`TwilightTeleporter`), population marks for `PopulationResend`
and the Skythern temple island without trees.

## Fixes in other mods of the modpack

| Transformer | Target | What it fixes |
|---|---|---|
| AreaBreakTransformer | Blood Magic bound tools, Botania `ToolCommons`, Thaumcraft `BlockUtils` | area breaking without a break event ignores protected regions |
| BiomeRitualTransformer | Blood Magic `RitualEffectBiomeChanger` | writes the array index instead of the biome ID after the first gap |
| MorphModelTransformer | Morph `ModelHelper` | display list deleted twice for models sharing a part, the player is kicked |
| MoverTransformer | Blood Magic Teleposer, Thaumic Tinkerer dislocation focus | Arcana spawners may be moved but not mined |
| BaublesTransformer | Baubles | other mods' accessories are silent in the Vethea dream |
| BiomeMutationTransformer | vanilla `GenLayerHills`, BoP `GenLayerMutationBOP` | Twilight Forest biomes registered at ID+128 grow in the Overworld as "mutations" |

## Minecraft and Forge hooks (no Forge event exists)

| Transformer | Target | Why |
|---|---|---|
| AmmoCountTransformer | `RenderItem` | ammo count on the item icon |
| AmmoTransformer | `ItemBow` | the vanilla bow shoots the ammo loaded into it first |
| ArmorTickTransformer | `InventoryPlayer` | armor tick suppressed in the Vethea dream |
| CameraTransformer | `EntityRenderer` | camera roll in the Apalachia cart |
| EasterArmorTransformer | `Item`, `ForgeHooksClient` | armor model for stands and mobs |
| MiningGuardTransformer | `ForgeHooks` | real hardness of guarded blocks for players |
| SpawnTransformer | `WorldServer`, `SpawnerAnimals` | spawn by progression rank |
| WaterTransformer | `BlockLiquid` | Eden water texture and flow |
