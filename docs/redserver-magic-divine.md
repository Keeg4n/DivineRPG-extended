# DivineRPG of the RedServer Magic pack vs. our fixes

Compared on 2026-12-01: `DivineRPG-1.4.1.5.jar` of the Magic client (`.redserver/clients/Magic/mods`, 19 589 817 bytes, has the
RedServer `net.divinerpg.Protection` class) against the original DivineRPG 1.4.1.5 (21 827 315 bytes). Every class is recompiled, so
classes were compared as `javap -c -p` with constant pool indexes, offsets and branch targets removed.

The admin's build also drops `UpdateChecker`, `DevHatEvent`, `EventClientLogin`, `EventOverlay` and `BlockModPlank`.

| Our fix (asm-patches.md) | In the Magic build | Our side |
|---|---|---|
| Ayeraco: saving without pack siblings crashes the chunk save | fixed: in all five `EntityAyeraco*` the 20 sibling UUID writes are under null checks | removed from AyeracoTransformer |
| Biome IDs 100-107 collide with Biomes O' Plenty (BiomeIdGuard) | config `DivineRPG.cfg` has 170-177 | removed |
| Ayeraco summon messages to the whole server (NearChatTransformer) | `TileEntityAyeracoSpawn` has no `sendMessageToAll` left (6 in the original) | removed |
| 1.4.1.5 swaps the inventory into NBT on entering Vethea (VetheaSwapTransformer) | the swap is still there: `BlockNightmareBed` and `BlockVetheaPortal` still write `OverworldInv`/`VetheaInv` and clear the inventory; only the shared `persistantData` field of the bed became a local variable, and the bed got a light check message | still needed |
| Bosses lack `IBossDisplayData` (BossStatusTransformer) | not fixed | still needed |
| Infinite furnaces and hoppers (FurnaceTransformer) | `TileEntityInfiniteFurnace` identical to the original | still needed |
| Armor set bonuses in shared static fields (ArmorSetTransformer) | `EventArmorFullSet` identical | not needed with the add-on: it takes `EventArmorFullSet` off the event bus and applies the set bonuses itself (`perk/ArmorSets`); still a bug of a build without it |
| Storm Sword / Serenade lightning (LightningTransformer) | identical | still needed |
| Ender Scepter, Teleportation Crystal through claims (TeleportTransformer) | identical | still needed |
| Mob and boss sounds in the master category | `sounds.json` identical (190 master) | still needed |
| Paired portal search (PortalTransformer) | `BlockModPortal` identical; `DivineTeleporter` and `TeleporterVethea` only route `setBlock` through private wrappers of the same call (`makePortalAt` lost an unused argument), the search is the same | still needed |
| Twilight trees placed without the +8 shift (TreeShiftTransformer) | twilight chunk providers identical (`ChunkProviderEden` and others) | still needed |
| Vethea decoration generates neighbor chunks (VetheaGenTransformer) | `VetheanChunkBuilder` differs only by compiler noise (`aload_0; pop` before static calls) | still needed |

The fixes still needed belong in the admin's DivineRPG build; the commits are in the `fixes` branch of https://github.com/Keeg4n/DivineRPG.
