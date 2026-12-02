# Bytecode patches (coremod)

The add-on's jar carries a coremod (`com.divinerpgextended.asm.DreCorePlugin`, manifest `FMLCorePlugin`) with 16 class
transformers: 8 on Minecraft and Forge, 6 on other mods of the modpack and 2 on DivineRPG. DivineRPG itself is a separate jar the
add-on never changes on disk: the server admin's DivineRPG 1.4.1.5, plain or built with any of the fixes of the `redserver-fixes`
branch (see below). Transformers live in `com.divinerpgextended.asm`, the static methods the patched code calls live in
`com.divinerpgextended.asm.hooks`.

Every transformer finds its target by class name and its methods by name and descriptor (SRG names where Minecraft is
obfuscated). If the target is not found or does not look as expected, the class is left untouched and the transformer logs a
warning: the game does not crash, but the patch does not work either. A rebuilt or renamed copy of a target mod therefore needs
the patch checked again: `TransformerTargetsTest` (unit test) runs every transformer over the jars given with `-PtestJars` and
fails on a target that is not patched, on patched bytecode that does not verify and on a call to a missing hook. Each jar with
DivineRPG classes counts as a DivineRPG of its own (plain 1.4.1.5, the build with the redserver fixes): both DivineRPG patches must
apply and verify there, and every DivineRPG line of the access transformer must name a member it has.

To see what the coremod did to a class, start the game with `-Ddre.asm.dump=true`: every class the add-on's transformers
changed is written to `asm-dump/` of the game directory as `<class>.orig.class` (as it came) and `<class>.class` (after the
patches); `javap -c` or any decompiler shows the difference. `-Ddre.asm.dump=<directory>` writes elsewhere.

## DivineRPG patches

Two patches, approved by the server admin. `DivineBoundaryTest` pins them (the transformer list and the DivineRPG classes named in
the patch code), so a third one cannot slip in.

| Transformer | Target | Why no event can do it |
|---|---|---|
| ArcanaTransformer | `ArcanaHelper.updateAllBars`, `ArcanaHelper.useBar`, client `ClientTicker.tickClient`, `ArcanaRenderer.onTickRender` | the bar is capped at a 200 written into the code (reserve above 200: `ArcanaReserve`), and every Divine item spends through `useBar` at its fixed price (prices, cooldowns, recovery pause: `ArcanaRules`, owner = the item in hand, the Angelic flight by its price) |
| GogglesTransformer | `ItemDivineArmor` (only with Thaumcraft) | Thaumcraft finds goggles by item interfaces (`IRevealer`, `IGoggles`, `IVisDiscountGear`), an interface cannot be added by an event |

Everything else the add-on does with DivineRPG goes through Forge events, the access transformer
(`META-INF/divinerpgextended_at.cfg`, its DivineRPG section) and the add-on's own code.

Divine items the add-on changes go through events (`world/PlayerActions`): on the server the add-on denies the
Divine use (`useItem = DENY`) and performs it itself with Divine's logic where its rules differ - loaded ammo of shooters,
bows, the Corrupted Cannon and La Vekor (`perk/AmmoShots`), music weapons and their notes (`boss/NetherArsenal`), throws
from gathered stacks (`perk/ThrowStack`), Vethea disks (`vethea/DiskThrow`), the Strike Serenade's lightning
(`perk/WeaponLightning`), the attractor (`world/twilight/SeaWeapons`); the Ender Scepter and the Teleportation Crystal are
denied when their destination is pinned or protected (`portal/TeleportGuard`); the Storm Sword's ring is struck by the
add-on and Divine's own spend for it refused (through the arcana patch); the arcana potion is drinkable at a full bar and
gives an effect (`magic/ArcanaRules`).

DivineRPG's armor set handler (`EventArmorFullSet`) is taken off the Forge bus in postInit instead of being patched
(`perk/ArmorSets.replaceDivine`, through the access transformer line on `EventBus.listeners`): `perk/ArmorSets` applies every
full-set bonus (hurt, attack, jump, Eden ore drops), so Divine's shared-fields bug in that class no longer runs. When the handler
is not found, a warning is logged and the add-on's set steps stand down.

The other add-on rules over DivineRPG classes:

- boss fights (the Watcher's lair, the Ayeraco horde, the King of Scorchers, Lady Luna, the Hive Queen, the Mortum bosses) - steps of
  `tick/LivingTicks` (the boss's turn, before Divine's own update of the tick) and `combat/Combat` that hold Divine's AI through its
  own counters and fields (made public by the access transformer where Divine has them private or protected);
- merchants (sneak talks, trade lists, endless trades) - `arcana/DivineMerchants`, a step of `PlayerActions` on EntityInteractEvent;
- the infusion altar - the add-on's window over the altar's slots (`vethea/Infusion`);
- portals of Iceika and the twilight worlds - the add-on sends the player with its own teleporter (`portal/PortalEntry`,
  `portal/TwilightTeleporter`);
- world generation (lairs, the Frozen Throne, the Skythern temple island) - IWorldGenerators (`world/Generators`) and Forge's terrain
  events where a Divine chunk provider posts them (plain DivineRPG 1.4.1.5 posts PopulateChunkEvent only in Mortum, and Post alone in
  Vethea);
- the Miner's Amulet - works only when built into worn armor (`accessory/MinersAmulet`, a player tick step);
- the Vethea inventory swap and L'Heiva's belt are left to DivineRPG: a build with the redserver fixes has a setting for each, and the
  add-on names the line to set in the server log (`compat/DivineFeatures`, `vethea/VetheaStash`, `vethea/VetheaCombat`).

## DivineRPG bug fixes - in the redserver-fixes branch of DivineRPG

The add-on does not fix DivineRPG's bugs. Up to release 1.1.21 it patched several of them at load time; those fixes,
and more, are now commits of the `redserver-fixes` branch of https://github.com/Keeg4n/DivineRPG (based on the DivineRPG 1.4.1.5
source, one commit per fix). `FIXES-REDSERVER.md` there describes each commit: what was wrong, what changed, how to check it, the
risk and the commits it depends on. The admin may take any subset into his DivineRPG build. The add-on works with plain 1.4.1.5 and
with any such build: `compat/DivineFeatures` finds in postInit what the build does itself and logs it in one line ("DivineRPG:
bosses are IBossDisplayData: ...").

| Bug | Commit in redserver-fixes | Was the add-on patch |
|---|---|---|
| Armor set bonuses kept in shared static fields | a1c6e50ac | ArmorSetTransformer (not needed with the add-on: `EventArmorFullSet` is off the bus) |
| Bosses lack `IBossDisplayData` | 65ad1955b (`DivineFeatures` reports it) | BossStatusTransformer |
| Infinite furnaces do not work with hoppers and pipes | f853450ea | FurnaceTransformer |
| Every portal entry searches the paired portal by brute force | 41cf596cc (twilight portals), 2f06744ca (Nightmare Bed, Vethea portal) | PortalTransformer |
| Trees placed without the +8 shift | 05cfd9e4d (twilight worlds), 90c2dacf7 (Overworld and Nether) | TreeShiftTransformer |
| Vethea decoration generates neighbor chunks in a chain | ace44995b | VetheaGenTransformer |
| The Vethea inventory swap cannot be turned off | 44d03663a (setting, as in 1.4.2.3; `DivineFeatures` reads it) | VetheaSwapTransformer |
| Weapon lightning burns blocks, the caster, drops and experience | a05d1a5d0 | LightningTransformer |
| Ender Scepter and Teleportation Crystal ignore protected regions | b21f12362 (`DivineFeatures` finds it) | TeleportTransformer |
| Mob and boss sounds in the master category | 89e40c56a | (resources) |
| L'Heiva needs the Band of Heiva Hunting, no way to turn it off | 7f40c93c4 (setting; `DivineFeatures` reads it) | VetheaTransformer, L'Heiva part |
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
