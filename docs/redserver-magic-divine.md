# DivineRPG of the RedServer Magic pack vs. our fixes

## DivineRPG 1.4.2.3 (the Magic pack since 2026-12-17)

Compared on 2026-12-17: `DivineRPG-1.4.2.3.jar` of the Magic client (sha1 33898c51, `Reference.MOD_VERSION` 1.4.2.3) against
DivineRPG 1.4.2.3 of CurseForge (sha1 b5934ae7, it says 1.4.2), classes as `javap -c -p` with constant pool indexes, offsets and
branch targets removed. 468 of the 958 classes differ, mostly by recompiling. The textures are the same (all 1719).

- Only in the admin's build: `net.divinerpg.Protection` (the client jar refuses a dedicated server, as his 1.4.1.5 did) and
  `items.base.WorldGenSantaHouse`. Only in the release: `UpdateChecker`, `DevHatEvent`, `EventClientLogin`, `EventHarvest`,
  `EventOverlay`, `BlockModPlank`.
- His fixes of 1.4.1.5 are carried over: the Ayeraco summon messages (`TileEntityAyeracoSpawn` has no `sendMessageToAll`, the release
  has 6) and the Ayeraco sibling save (null checks in `EntityAyeraco*.writeEntityToNBT`, none in the release).
- The Vethea inventory swap: 1.4.2.3 has the setting `Enable Vethea-exclusive inventory system`; the release reads it at the Nightmare
  Bed and the Vethea portal, the admin's build at the bed only: his portal is his 1.4.1.5 portal behind the portal cooldown check of
  1.4.2.3 and swaps always. With the setting off, entering by the bed does not swap and leaving by the portal does, and the next swap
  overwrites the stored inventory. The add-on's swap bridge makes his portal follow the setting (`docs/asm-patches.md`).
- Five of the six bugs of the add-on's temporary bridges are in both 1.4.2.3 jars with the code of 1.4.1.5 (the Vethea population with
  new switches): the bridges apply there.
- The `redserver-fixes` branch is based on 1.4.1.5: 16 of its 31 commits apply to 1.4.2.3 as they are, 15 need porting.

## DivineRPG 1.4.1.5 (the Magic pack until 2026-12-17)

Compared on 2026-12-01: `DivineRPG-1.4.1.5.jar` of the Magic client (`.redserver/clients/Magic/mods`, 19 589 817 bytes, has the
RedServer `net.divinerpg.Protection` class) against the original DivineRPG 1.4.1.5 (21 827 315 bytes). Every class is recompiled, so
classes were compared as `javap -c -p` with constant pool indexes, offsets and branch targets removed.

The admin's build also drops `UpdateChecker`, `DevHatEvent`, `EventClientLogin`, `EventOverlay` and `BlockModPlank`.

The first column names the load-time patch the add-on had for the bug up to release 1.1.21; the add-on patches no DivineRPG bug
now (`docs/asm-patches.md`). The last column says where the fix is: in the Magic build already, or a commit of the
`redserver-fixes` branch of https://github.com/Keeg4n/DivineRPG (`FIXES-REDSERVER.md` there).

| Bug (the add-on's old patch) | In the Magic build | Fix |
|---|---|---|
| Ayeraco: saving without pack siblings crashes the chunk save (AyeracoTransformer) | fixed: in all five `EntityAyeraco*` the 20 sibling UUID writes are under null checks | in the Magic build |
| Biome IDs 100-107 collide with Biomes O' Plenty (BiomeIdGuard) | config `DivineRPG.cfg` has 170-177 | in the Magic build |
| Ayeraco summon messages to the whole server (NearChatTransformer) | `TileEntityAyeracoSpawn` has no `sendMessageToAll` left (6 in the original) | in the Magic build |
| 1.4.1.5 swaps the inventory into NBT on entering Vethea (VetheaSwapTransformer) | the swap is still there: `BlockNightmareBed` and `BlockVetheaPortal` still write `OverworldInv`/`VetheaInv` and clear the inventory; only the shared `persistantData` field of the bed became a local variable, and the bed got a light check message | 44d03663a (a setting, as in 1.4.2.3) |
| Bosses lack `IBossDisplayData` (BossStatusTransformer) | not fixed | 65ad1955b |
| Infinite furnaces and hoppers (FurnaceTransformer) | `TileEntityInfiniteFurnace` identical to the original | f853450ea |
| Armor set bonuses in shared static fields (ArmorSetTransformer) | `EventArmorFullSet` identical | a1c6e50ac; not needed with the add-on: it takes `EventArmorFullSet` off the event bus and applies the set bonuses itself (`gear/ArmorSets`) |
| Storm Sword / Serenade lightning (LightningTransformer) | identical | a05d1a5d0; the add-on strikes with its own safe lightning anyway (`weapon/WeaponLightning`) |
| Ender Scepter, Teleportation Crystal through claims (TeleportTransformer) | identical | b21f12362; the add-on denies them at a pinned destination, and at a protected one when DivineRPG does not check itself (`claims/TeleportGuard`) |
| Mob and boss sounds in the master category | `sounds.json` identical (190 master) | 89e40c56a |
| Paired portal search (PortalTransformer) | `BlockModPortal` identical; `DivineTeleporter` and `TeleporterVethea` only route `setBlock` through private wrappers of the same call (`makePortalAt` lost an unused argument), the search is the same | 41cf596cc, 2f06744ca |
| Twilight trees placed without the +8 shift (TreeShiftTransformer) | twilight chunk providers identical (`ChunkProviderEden` and others) | 05cfd9e4d (90c2dacf7 for the Overworld and the Nether) |
| Vethea decoration generates neighbor chunks (VetheaGenTransformer) | `VetheanChunkBuilder` differs only by compiler noise (`aload_0; pop` before static calls) | ace44995b |

The fixes not in the Magic build belong in the admin's DivineRPG build: he may take any of the `redserver-fixes` commits.
