# Starry Sprite — 星辰精灵

**Development version:** `1.7.0-alpha.1`  
**Minecraft:** Java Edition 1.21.10 · **Fabric** · **Java 21**

A pastel-fantasy mod built around Stardust, a tiny flying companion, and a multi-biome Blossom Realm.

## Joint development / 共同开发

This integration branch combines the original Stardust Tale 1.5.3 foundation with the Blossom Realm extensions. It is an additive development line, not a replacement of the original project.

- **[127893ws](https://github.com/127893ws)** — original Stardust and Core items, Wisp entity/AI, rendering, models, textures, particle effects, recipes, loot, localization and the 1.5.3 build. Original history is retained, including [Wisp particle refinement](https://github.com/lord-navy-crypto/Starry-Sprite/commit/3c6790c142e7550d94e87fb7916e48a722b014ac) and [1.5.3 build synchronization](https://github.com/lord-navy-crypto/Starry-Sprite/commit/85f788e4d500e54d09fe3ec7fdb63ce7d1c0cf9d).
- **[lord-navy-crypto](https://github.com/lord-navy-crypto)** — Blossom Realm, companion extensions, world generation, ecology, Moonpetal resources, portal safety, compatibility improvements and automated validation across PRs #1–#7.

The original mod author credit (LinYu) remains in the Fabric metadata; both GitHub handles are recorded as contributors. Existing item and entity registry IDs and original textures are retained. The original Stardust Core healing and Regeneration behavior and Wisp particle identity coexist with the new survival safeguards, tameable companion AI and realm mechanics. Vanilla loot-table replacement and temporary world light placement are deliberately replaced by safer implementations.

**Integration scope:** `feature/starry-runtime-surface-1.6.4-alpha.1` ([PR #7](https://github.com/lord-navy-crypto/Starry-Sprite/pull/7)). The original 1.5.3 commit is an ancestor of this branch, so no duplicate cherry-pick or history rewrite is needed. Other branches are not modified by this integration. No separately maintained, inaccessible fork or private branch is claimed to have been imported.

**共同开发说明：** 保留同学 127893ws 的 1.5.3 原始代码历史、星尘精灵与道具及美术资源；在 lord-navy-crypto 的最新整合分支上扩展异世界、宠物 AI、生态地形和运行安全。原有物品与实体注册 ID 不变，保留星核治疗和生命恢复能力，并增加向后兼容的回归测试。本次整合不覆盖其他开发分支。

## 1.7.0-alpha.1 acceptance

Automated acceptance evidence, verified scope, known limitations and the user-side test checklist are recorded in [FINAL_ACCEPTANCE_1.7.0.md](docs/FINAL_ACCEPTANCE_1.7.0.md). This remains an experimental alpha; client visuals, multi-seed biome distribution and multiplayer gameplay still require user testing.

## Features

- **Stardust** — a bonus drop from player-mined stone and deepslate (1/8 chance). The drop is injected through Fabric's block-break event; vanilla loot tables are not replaced.
- **Stardust Core** — craft one from 9 Stardust. When used below full health, it restores 4 health points and grants 5 seconds of Regeneration. It has a short cooldown and is not consumed in Creative mode.
- **Stardust Wisp** — a flying companion with a 6-heart health pool, soft particle trail, and gentle hover/tail animation.
  - Feed Stardust to a wild Wisp for a 1-in-3 chance to tame it.
  - Right-click a tamed Wisp with an empty hand to toggle sitting.
  - Its owner can feed Stardust to restore health.
  - Tamed Wisps follow their owner; wild Wisps wander independently.
  - Wild Wisps can rarely spawn in Blossom Grove and Starlit Meadow (single-entity groups, low spawn weight); they are not added to Moonpetal Lake.
  - Natural spawns require a clear, dry surface position above safe ground; magma, campfires, cactus, and blocked headroom are rejected.
  - Wild Wisps are allowed to despawn naturally. Tamed companions are marked persistent so they remain with their owners.
  - The Wisp no longer places temporary Light blocks in the world, avoiding orphaned world edits after unload or death.
- **Blossom Portal Stone** — craft it from Stardust, Cherry Planks, and an Amethyst Shard. Place it and right-click to travel between the Overworld and Blossom Realm. It searches for a safe landing surface near the destination and uses cherry-petal particles during travel.
- **Moonpetal Crystal Ore** — a rare underground ore placed between Y=-48 and Y=24 in all five Blossom Realm biomes. It replaces stone and deepslate ore-replaceable blocks and drops Moonpetal Shards.
- **Portal safety** — portal stones and administrative travel share one landing validator. The search rejects fluids, blocked headroom, magma, campfires, cactus, and fire; if no safe landing exists, travel is cancelled instead of using an unchecked fallback. Portal stones now only connect the Overworld and Blossom Realm.
- **Runtime GameTests** — the Gradle build launches a headless Minecraft 1.21.10 server, loads the real registries/data pack, and runs server-side tests covering Wisp spawn restrictions, wild-to-tamed persistence, safe landing validation, Moonpetal resource registration, original Stardust IDs and the Core healing contract.
- **Blossom Realm terrain** — uses its own `linyu-greeter:blossom_realm` noise-settings profile rather than directly referencing the Overworld. The profile is derived from the 1.21.10 vanilla amplified terrain router, with a moderated density amplitude, lower mountain fade ceiling, and a slightly raised sea level. It preserves the vanilla cave/aquifer router while applying biome-specific surface caps: moss in Blossom Grove, grass in Starlit Meadow, and sand in Moonpetal Lake; steep slopes expose stone.
- **Blossom Realm** — a separate dimension with climate-driven biome distribution:
  - **Blossom Grove** — warm, humid cherry-blossom woodland.
  - **Starlit Meadow** — open flowered grassland with bees and small grazing animals.
  - **Moonpetal Lake** — cool, water-rich region with aquatic plants, fish, frogs, turtles, and axolotls.
  - The separate dimension uses its own `linyu-greeter:blossom_realm` dimension key and does not replace the Overworld.
- **Bilingual names and feedback** — Simplified Chinese and English.

## Realm expansion — 1.6.5-alpha.1 / 晶辉与暮色

- **Crystal Highlands / 晶辉高地:** low-erosion inland climate, calcite caps and tuff subsoil, amethyst-rich underground veins and small surface crystal clusters.
- **Twilight Wetlands / 暮色湿地:** humid transitional coastal climate, mud/clay surfaces, frogs and firefly bush patches.
- **Starfall bloom / 星落花毯:** seeded, biome-scoped pink-petal and wildflower patches in the original grove and meadow.
- **Terrain shaping:** a realm-owned 2D multi-octave noise adds a bounded ±0.12 density variation to the amplified relief, with a corresponding preliminary-surface offset. The previous cave router, ore vein wiring, sea level and vertical envelope remain.
- **Dimension atmosphere:** a separate dimension type retains normal day/night, beds and skylight, and sets subtle ambient lighting and a cloud level of 224; raids are disabled in this realm only.
- The original dimension key, the three existing biome IDs, all items, Wisp IDs and contribution credits are retained. New terrain applies to newly generated chunks; back up old saves before upgrading.

Reference: [Minecraft 1.21.10 generated data](https://github.com/misode/mcmeta/tree/1.21.10-data/data/minecraft), [density functions](https://minecraft.wiki/w/Density_function), [placed features](https://minecraft.wiki/w/Placed_feature). The new resources are original combinations and adjustments; the server registry and actual chunk appearance are different validation stages.

## Astral Archipelago / 星穹群岛 — 1.7.0-alpha.1

An original aerial realm within Starry Sprite. It builds on the gently lit Blossom Realm and uses a separate dimension ID to protect existing saves. Inspired by the broad design principles of sky exploration, progression, and biome-specific identity in adventure dimension mods; no external mod assets, structures, creatures or source code are imported.

- Floating islands have a seed-dependent horizontal density field, a bounded 3D detail field, a vertical envelope and a central island term. Terrain is constrained above void space, without a bedrock floor or ocean.
- Three sky biomes: Zephyr Gardens (grassland), Nimbus Canopy (moss and cherry canopy), Prism Crown (calcite and crystal spires). Windglass is distributed inside the island stone.
- Obtain Moonpetal Shards in Blossom Realm and craft a reusable **Skyward Sigil** (two Moonpetal Shards, two Amethyst Shards, one Stardust Core). Right-click in Blossom Realm to enter the sky; right-click again in Astral Archipelago to return. Failed landings never consume the item. Operators may use `/blossom sky`.
- Craft two **Drift Charms** from one Windglass Shard, feather and Stardust. Each grants 12 seconds of Slow Falling, prevents wasting extra charms while the effect is active, and is consumed in survival. It does not confer flight or immunity to the void.
- Two advancements track entering the sky and finding Windglass.
- Saved Blossom Realm worlds retain their existing dimension key and generation settings. The sky is a separate dimension; back up worlds before updating.

## Entering the Blossom Realm

Use these operator commands in a world with the mod installed:

```text
/blossom
/blossom return
```

The first command sends you to the Blossom Realm near its origin. The return command sends you to the Overworld spawn. Both commands require permission level 2 (operator / cheats enabled).

The realm is generated as a separate dimension; it does not replace the Overworld. The Portal Stone is a bidirectional travel anchor and does not require a portal frame. The operator commands remain available for testing. Back up important worlds before testing any development build.

## Build

Requirements: JDK 21 and Gradle 8.14.

```bash
gradle build --no-daemon
```

The distributable JAR is written to `build/libs/`.

## Development validation

GitHub Actions:
- Parses every JSON resource.
- Checks that all biome IDs referenced by the Blossom Realm exist.
- Validates the multi-noise climate parameter structure and biome decoration-step count.
- Checks mob-spawn entry structure and spawn ranges.
- Checks Portal Stone blockstate/model links, crafting recipe, and self-drop loot table.
- Rejects accidental vanilla block-loot-table overrides.
- Validates the five biome-specific surface caps and steep-slope rules.
- Launches a headless 1.21.10 Fabric server and runs GameTests for Wisp spawning/taming, portal landing safety, Moonpetal registry entries, original item/entity IDs and Stardust Core behavior.
- Builds the mod with Java 21 and uploads the JAR as a workflow artifact.

These checks validate resource structure, load the actual server registries, and exercise runtime and original-content regression contracts. They do not replace visual client-side terrain sampling, multiplayer smoke tests, or long-duration survival testing.

## Compatibility

- Minecraft 1.21.10
- Fabric Loader 0.20.1+
- Fabric API 0.138.4+1.21.10
- Java 21+

## Version history

- **1.7.0-alpha.1** — Astral Archipelago, three sky biomes, original island generator, windglass resources, reusable Skyward Sigil, Drift Charms, advancements, and dedicated-server sky generation verification.

- **1.6.5-alpha.1** — five-biome realm, custom dimension type, bounded relief noise, four biome-specific feature families and expanded resource-graph validation.

- **1.6.4-alpha.1** — add distinct biome surface caps and steep-slope stone exposure; register safe natural Wisp spawn restrictions; share validated portal/command landing logic; restrict portal travel to supported dimensions; fix the invalid Moonpetal Lake seagrass feature ID; and add five server GameTests including real natural spawning and wild-to-tamed persistence.
- **1.6.3-alpha.1** — independent Blossom Realm noise-settings profile with a moderated amplified highland shape, lower mountain fade ceiling, and raised sea level.
- **1.6.2-alpha.1** — rare natural Wisp spawns, correct wild/tamed despawn persistence, Moonpetal Crystal Ore and shard, underground ore generation across the three realm biomes, and expanded CI resource-graph validation.
- **1.6.1-alpha.1** — tameable Wisp companion AI, owner follow/sit/feed interactions, hover and tail animation, five climate-driven Blossom Realm biomes, aquatic flora/fauna, craftable bidirectional Portal Stone, safe landing search, stronger resource validation.
- **1.6.0-alpha.1** — Blossom Realm foundation, safe Stardust drop event, Wisp movement/light cleanup, Core use fixes, localized commands, CI resource checks.
- **1.5.3** — Stardust Wisp, Stardust Core recipe, spawn egg, and initial item/entity resources.
