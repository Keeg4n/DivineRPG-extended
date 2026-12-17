# Bytecode patches (coremod)

The add-on's jar carries a coremod (`com.divinerpgextended.asm.DreCorePlugin`, manifest `FMLCorePlugin`) with 22 class
transformers: 8 on Minecraft and Forge, 6 on other mods of the modpack, 2 on DivineRPG and 6 temporary bridges on DivineRPG (fixes of
DivineRPG bugs that switch themselves off where DivineRPG has the fix, see below). DivineRPG itself is a separate jar the add-on never
changes on disk: the server admin's DivineRPG 1.4.2.3 (1.4.1.5 until 17.12.2026), plain or built with any of the fixes of the
`redserver-fixes` branch (see below). Transformers live in `com.divinerpgextended.asm`, the static methods the patched code calls live in
`com.divinerpgextended.asm.hooks`, those called from client-only classes (camera, armor models) in
`com.divinerpgextended.client.hooks`.

Every transformer finds its target by class name and its methods by name and descriptor (SRG names where Minecraft is
obfuscated). If the target is not found or does not look as expected, the class is left untouched and the transformer logs a
warning: the game does not crash, but the patch does not work either. A rebuilt or renamed copy of a target mod therefore needs
the patch checked again: `TransformerTargetsTest` (unit test) runs every transformer over the jars given with `-PtestJars` and
fails on a target that is not patched, on patched bytecode that does not verify and on a call to a missing hook. Each jar with
DivineRPG classes counts as a DivineRPG of its own (the admin's and the CurseForge 1.4.2.3, plain 1.4.1.5, the build with the
redserver fixes): both DivineRPG patches must apply and verify there, every DivineRPG line of the access transformer must name a member
it has, and each temporary bridge must patch a known release that lacks its fix and leave alone one that has it.

To see what the coremod did to a class, start the game with `-Ddre.asm.dump=true`: every class the add-on's transformers
changed is written to `asm-dump/` of the game directory as `<class>.orig.class` (as it came) and `<class>.class` (after the
patches); `javap -c` or any decompiler shows the difference. `-Ddre.asm.dump=<directory>` writes elsewhere.

## DivineRPG patches

Two patches, approved by the server admin, and the temporary bridges below. `DivineBoundaryTest` pins them (the transformer list and
the DivineRPG classes named in the patch code), so another one cannot slip in.

| Transformer | Target | Why no event can do it |
|---|---|---|
| ArcanaTransformer | `ArcanaHelper.updateAllBars`, `ArcanaHelper.useBar`, client `ClientTicker.tickClient`, `ArcanaRenderer.onTickRender` | the bar is capped at a 200 written into the code (reserve above 200: `ArcanaReserve`), and every Divine item spends through `useBar` at its fixed price (prices, cooldowns, recovery pause: `ArcanaRules`, owner = the item in hand, the Angelic flight by its price) |
| GogglesTransformer | `ItemDivineArmor` (only with Thaumcraft) | Thaumcraft finds goggles by item interfaces (`IRevealer`, `IGoggles`, `IVisDiscountGear`), an interface cannot be added by an event |

Everything else the add-on does with DivineRPG goes through Forge events, the access transformer
(`META-INF/divinerpgextended_at.cfg`, its DivineRPG section) and the add-on's own code.

Divine items the add-on changes go through events (`rules/PlayerActions`): on the server the add-on denies the
Divine use (`useItem = DENY`) and performs it itself with Divine's logic where its rules differ - loaded ammo of shooters,
bows, the Corrupted Cannon and La Vekor (`ranged/AmmoShots`), music weapons and their notes (`ranged/NetherArsenal`), throws
from gathered stacks (`ranged/ThrowStack`), Vethea disks (`vethea/DiskThrow`), the Strike Serenade's lightning
(`weapon/WeaponLightning`), the attractor (`world/twilight/SeaWeapons`); the Ender Scepter and the Teleportation Crystal are
denied when their destination is pinned or protected (`claims/TeleportGuard`); the Storm Sword's ring is struck by the
add-on and Divine's own spend for it refused (through the arcana patch); the arcana potion is drinkable at a full bar and
gives an effect (`magic/ArcanaRules`).

DivineRPG's armor set handler (`EventArmorFullSet`) is taken off the Forge bus in postInit instead of being patched
(`gear/ArmorSets.replaceDivine`, through the access transformer line on `EventBus.listeners`): `gear/ArmorSets` applies every
full-set bonus (hurt, attack, jump, Eden ore drops), so Divine's shared-fields bug in that class no longer runs. When the handler
is not found, a warning is logged and the add-on's set steps stand down.

The other add-on rules over DivineRPG classes:

- boss fights (the Watcher's lair, the Ayeraco horde, the King of Scorchers, Lady Luna, the Hive Queen, the Mortum bosses) - steps of
  `rules/LivingTicks` (the boss's turn, before Divine's own update of the tick) and `rules/Combat` that hold Divine's AI through its
  own counters and fields (made public by the access transformer where Divine has them private or protected);
- merchants (sneak talks, trade lists, endless trades) - `arcana/DivineMerchants`, a step of `PlayerActions` on EntityInteractEvent;
- the infusion altar - the add-on's window over the altar's slots (`vethea/Infusion`);
- portals of Iceika and the twilight worlds - the add-on sends the player with its own teleporter (`portal/PortalEntry`,
  `portal/TwilightTeleporter`);
- world generation (lairs, the Frozen Throne, the Skythern temple island) - IWorldGenerators (`world/Generators`) and Forge's terrain
  events where a Divine chunk provider posts them (plain DivineRPG 1.4.1.5 and 1.4.2.3 post PopulateChunkEvent only in Mortum, and
  Post alone in Vethea);
- the Miner's Amulet - works only when built into worn armor (`accessory/MinersAmulet`, a player tick step);
- the Vethea inventory swap and L'Heiva's belt: on plain 1.4.1.5 the temporary bridges below; 1.4.2.3 has a setting for the swap
  (read at the bed and the portal; the admin's build reads it at the bed only, and the bridge makes his portal follow it) and none
  for the belt (bridged); a build with the redserver fixes has a setting for each, the bridges stand down there, and the add-on names
  the line to set in the server log (`compat/DivineFeatures`, `vethea/VetheaStash`, `vethea/VetheaCombat`).

## Temporary bridges

**What.** Six DivineRPG bug fixes that the released add-on (up to 1.1.21) patched at load time and that now live in DivineRPG itself,
as commits of the `redserver-fixes` branch (next section). The add-on patches them into the server's DivineRPG again, but only
until that DivineRPG has the fix: each bridge switches itself off. `asm/Bridge` is the shared helper (the rule, the fingerprints, the
log lines, what each bridge did), `asm/BridgeTransformer` the common transformer.

| Bridge (transformer) | Target | What it does | Fix in redserver-fixes | Hooks |
|---|---|---|---|---|
| furnace sides (`FurnaceTransformer`) | `TileEntityInfiniteFurnace` `getAccessibleSlotsFromSide`, `canExtractItem` | inputs go in from the top and the sides, the result comes out below: hoppers and pipes work with the infinite furnaces | f853450ea | `FurnaceHooks` |
| boss data (`BossStatusTransformer`) | `EntityDivineRPGBoss` | implements `IBossDisplayData`, so mods that spare bosses spare Divine's (the Blood Magic sacrificial dagger does not one-shot them) | 65ad1955b | - |
| twilight trees (`TreeShiftTransformer`) | `populate` of the Eden, Wildwood, Apalachia, Skythern and Mortum chunk providers | trees get the +8 shift of every other decoration, the height is taken at the shifted place: crowns are not cut at chunk borders and do not spill into chunks the player has (client relight stutter) | 05cfd9e4d | - (an inline `+ 8`) |
| Vethea decoration (`VetheaGenTransformer`) | the 21 methods of 15 decoration classes that the fix changes (population, ceiling patterns, cones, flowers, forests, trees, village spikes) | their World block calls skip chunks that do not exist yet (read as air) and place without notifying neighbours: no chain generation of neighbour chunks; structures are built whole, as before | ace44995b | `VetheaGenHooks` |
| Vethea swap (`VetheaSwapTransformer`) | `BlockNightmareBed.onBlockActivated`, `BlockVetheaPortal.onEntityCollidedWithBlock` | no inventory swap while the add-on's Vethea nightmare is on (`vetheaNightmare`); with it off DivineRPG swaps as before. On the admin's 1.4.2.3 only the portal: it swaps as DivineRPG's own setting says, as his bed does | 44d03663a (a setting, as in 1.4.2.3) | `VetheaSwapHooks` (`write`, `read`, `clear`; the admin's 1.4.2.3 portal `writeIfSet`, `readIfSet`, `clearIfSet`) |
| L'Heiva belt (`LheivaTransformer`) | `EntityLheiva.attackEntityFrom` | any player can hurt L'Heiva, belt or not; damage without a player stays DivineRPG's | 7f40c93c4 (a setting) | `LheivaHooks` |

**Why.** The add-on ships next to the admin's DivineRPG (his own build, which the RedServer Magic server and client run: 1.4.2.3
since 17.12.2026, 1.4.1.5 before),
and the fixes moved into DivineRPG's `redserver-fixes` branch. Until the admin's build has them, dropping the old patches would bring
the bugs back for the players. The owner chose to keep them as temporary bridges rather than as permanent patches on DivineRPG.

**The rule.** A bridge changes a class only when every method it changes there is exactly that of one of the known originals:

- the upstream release of DivineRPG 1.4.1.5 (`DivineRPG-1.4.1.5.jar` of `~/mc/server-pack/mods`, Java 6 class files, with the update
  checker and the dev hats);
- the admin's own build of it (the `DivineRPG-1.4.1.5.jar` the RedServer Magic client had until 17.12.2026, a copy in
  `~/mc/server-pack-bridges-admin-asis/mods`): recompiled (Java 8 class files), with his class `net.divinerpg.Protection`, without
  the update checker and the dev hats, and with his edits;
- the upstream release of DivineRPG 1.4.2.3 (CurseForge, `~/mc/divine-jars/DivineRPG-1.4.2.3.jar`; its mcmod.info and
  `Reference.MOD_VERSION` say 1.4.2);
- the admin's own build of 1.4.2.3 (`DivineRPG-1.4.2.3.jar` of the RedServer Magic client, `.redserver/clients/Magic/mods`, since
  17.12.2026): recompiled, with `Protection` and a `WorldGenSantaHouse`, without the update checker, the dev hats,
  `EventClientLogin`, `EventHarvest`, `EventOverlay` and `BlockModPlank`; its textures are the release's.

Each method is compared by its fingerprint: the first 16 hex digits of the SHA-1 of its instructions written out one per line - the
opcode with its operands (types, fields and methods by owner, name and descriptor; constants with their type; jump and switch targets
and try-block edges as instruction numbers), labels, line numbers, frames and local variable names left out (`Bridge.normalize`).
Each transformer's table holds the upstream fingerprint of every target method and, where the admin's code differs, his too (SRG
names, as in DivineRPG's release jars). The boss bridge only adds an interface; its rule is "the class does not implement
`IBossDisplayData` yet". Any other code - a build with the fix, a later DivineRPG, another build - leaves the class untouched.

**The admin's build.** It has the upstream fingerprint in 5229 of the 5453 methods the two share. Of the 31 bridge target methods,
26 are the same; five differ, and the bridge does the same there:

- `BlockNightmareBed.onBlockActivated`: the player's persisted data is a local instead of a field shared by all players (his fix of
  that bug), and the bed has a translated light message; the swap is the same three inventory calls on each side.
- `BlockVetheaPortal.onEntityCollidedWithBlock`: a dead load is gone; the same three inventory calls.
- `WorldGenInverseTree`, `WorldGenLayer1Forest`, `WorldGenLayer2Forest` `generate`: redundant re-checks of a copied local are gone
  (`Block block = b; if (b == null || block == null ...)`); the same World block calls (4 reads and 3 writes), all of which go to the
  hooks as upstream.

**DivineRPG 1.4.2.3.** In both 1.4.2.3 jars every bridge target method has a 1.4.1.5 fingerprint, except three:

- `ChunkProviderVethea.populate`: switches for the hunger houses, crypts and pyramids and a new hive, which checks its spot for air as
  the pyramids do; the same in both jars, recorded, the bridge sends both reads to the hooks as the fix does.
- `BlockNightmareBed.onBlockActivated`: both read the swap setting (`ConfigurationHelper.vetheaInventory`), the bridge stands down.
- `BlockVetheaPortal.onEntityCollidedWithBlock`: the release reads the setting; the admin's portal is his 1.4.1.5 portal behind the
  portal cooldown check of 1.4.2.3 and swaps always, while his bed reads the setting. A swap at one end only leaves the player with the
  other world's inventory, and the next swap overwrites the stored copy with it, so the bridge patches his portal (recorded) with the
  hooks that follow DivineRPG's setting as read from `config/DivineRPG.cfg` (`DivineFeatures`), not the add-on's nightmare.

His client jars (1.4.1.5 and 1.4.2.3) refuse a dedicated server: `DivineRPG.preInit` starts with `Protection.checkRunningSide()`, which
throws "This mod built for CLIENT" while `Protection.FOR_SERVER` is false. His server runs a server build of the same source, which is not available
here; `FOR_SERVER` and `SERVER_FEATURES` are compile-time constants, so code they switch on is absent from the client jar. Where his
server build differs in a target method, that bridge is skipped there and logs it: the fix is missing, never applied wrongly, and
that build's fingerprints are to be recorded.

**How they switch off.** A DivineRPG with the fix has other code in exactly those methods, so the bridge is skipped there. Measured on
the jars: the build of the redserver fixes (Java 8 class files) and the upstream release (Java 6 class files) have the same fingerprint
in 5469 of their 5563 common methods, and the 94 others are exactly the methods the branch's commits change. So a DivineRPG built from
the upstream source with any subset of the fixes is bridged exactly where it lacks one. A dev jar with MCP names matches nothing: no
bridge applies there. DivineRPG 1.4.2.3 still has five of the six bugs: the bridges for them apply; the Vethea swap bridge stands down
on the release (it has the setting) and patches only the admin's portal.

**What the log says.** One line per bridge when its first class loads: `<what>: bridged (temporary, until DivineRPG has the fix)` or
`<what>: DivineRPG differs from the known releases here (fixed build?), bridge skipped`. The startup line of `compat/DivineFeatures` ends
with all six: `temporary bridges: furnace sides bridged, boss data bridged, twilight trees bridges on load, ...`. The twilight chunk
providers and the Vethea generators load only with their worlds, after that line, so for them it tells what the bridge will do,
judged from the class bytes in the jar ("bridges on load", "skips on load").

**The Vethea swap and L'Heiva.** The bridge and `DivineFeatures` decide alike: the setting of the fixes (44d03663a, 7f40c93c4; the
swap setting of 1.4.2.3) lives in the very methods the bridge patches, so where DivineRPG has the setting the bridge is skipped and the
startup note names the line to set in `config/DivineRPG.cfg`. Where the bridge is on (both the bed and the portal of 1.4.1.5), a
setting found in that file is left from another build (this DivineRPG does not read it), and the note says so. On the admin's 1.4.2.3
the bridge patches only the portal, to follow that setting: the note names the line as for any build with the setting.

**Removing a bridge.** Once the admin's DivineRPG has the fix (the log says "skipped"), the bridge's transformer, its hooks, its line in
`DreCorePlugin` and its entries in `DivineBoundaryTest` (`TRANSFORMERS`, `DIVINE_PATCH_TARGETS`) go, and this table loses its row.

## DivineRPG bug fixes - in the redserver-fixes branch of DivineRPG

The add-on does not fix DivineRPG's bugs for good. Up to release 1.1.21 it patched several of them at load time; those fixes,
and more, are now commits of the `redserver-fixes` branch of https://github.com/Keeg4n/DivineRPG (based on the DivineRPG 1.4.1.5
source, one commit per fix). Six of them come back as the temporary bridges above until the server's DivineRPG has them.
`FIXES-REDSERVER.md` there describes each commit: what was wrong, what changed, how to check it, the risk and the commits it depends
on. The admin may take any subset into his DivineRPG build. The add-on works with plain 1.4.1.5 or 1.4.2.3 and with any such build:
`compat/DivineFeatures` finds in postInit what the build does itself and logs it in one line ("DivineRPG: bosses are
IBossDisplayData: ..., temporary bridges: ...").

| Bug | Commit in redserver-fixes | The add-on's patch up to 1.1.21 / now |
|---|---|---|
| Armor set bonuses kept in shared static fields | a1c6e50ac | ArmorSetTransformer (not needed with the add-on: `EventArmorFullSet` is off the bus) |
| Bosses lack `IBossDisplayData` | 65ad1955b (`DivineFeatures` reports it) | BossStatusTransformer / temporary bridge |
| Infinite furnaces do not work with hoppers and pipes | f853450ea | FurnaceTransformer / temporary bridge |
| Every portal entry searches the paired portal by brute force | 41cf596cc (twilight portals), 2f06744ca (Nightmare Bed, Vethea portal) | PortalTransformer |
| Trees placed without the +8 shift | 05cfd9e4d (twilight worlds), 90c2dacf7 (Overworld and Nether) | TreeShiftTransformer / temporary bridge for the twilight worlds |
| Vethea decoration generates neighbor chunks in a chain | ace44995b | VetheaGenTransformer / temporary bridge (decorations only, as the fix) |
| The Vethea inventory swap cannot be turned off | 44d03663a (setting, as in 1.4.2.3; `DivineFeatures` reads it) | VetheaSwapTransformer / temporary bridge while the nightmare is on |
| Weapon lightning burns blocks, the caster, drops and experience | a05d1a5d0 | LightningTransformer |
| Ender Scepter and Teleportation Crystal ignore protected regions | b21f12362 (`DivineFeatures` finds it) | TeleportTransformer |
| Mob and boss sounds in the master category | 89e40c56a | (resources) |
| L'Heiva needs the Band of Heiva Hunting, no way to turn it off | 7f40c93c4 (setting; `DivineFeatures` reads it) | VetheaTransformer, L'Heiva part / temporary bridge |
| Eden, Wildwood, Apalachia, Skythern, Iceika and Arcana populate without Forge's population events | 71c320a9d | - |

The other commits of the branch fix generation, server lag, network traffic and client rendering problems (see
`FIXES-REDSERVER.md`). Three bugs the add-on patched once are
already fixed in the DivineRPG of the RedServer Magic pack and are not in the branch: the Ayeraco sibling save crash, the Ayeraco
summon messages to the whole server and the biome IDs colliding with Biomes O' Plenty (`docs/redserver-magic-divine.md`).

## Fixes in other mods of the modpack

| Transformer | Target | What it fixes |
|---|---|---|
| AreaBreakTransformer | Blood Magic bound tools, Botania `ToolCommons`, Thaumcraft `BlockUtils`, Treecapitator | area breaking without a break event ignores protected regions; Treecapitator does not fell trees in the Vethea dream |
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
