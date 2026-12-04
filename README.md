# Starry Sprite — 星辰精灵

**Development version:** `1.6.4-alpha.1`  
**Minecraft:** Java Edition 1.21.10 · **Fabric** · **Java 21**

A pastel-fantasy mod built around Stardust, a tiny flying companion, and a multi-biome Blossom Realm.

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
- **Moonpetal Crystal Ore** — a rare underground ore placed between Y=-48 and Y=24 in all three Blossom Realm biomes. It replaces stone and deepslate ore-replaceable blocks and drops Moonpetal Shards.
- **Portal safety** — portal stones and administrative travel share one landing validator. The search rejects fluids, blocked headroom, magma, campfires, cactus, and fire; if no safe landing exists, travel is cancelled instead of using an unchecked fallback. Portal stones now only connect the Overworld and Blossom Realm.
- **Runtime GameTests** — the Gradle build launches a headless Minecraft 1.21.10 server, loads the real registries/data pack, and runs five server-side tests covering Wisp spawn restrictions, wild-to-tamed persistence, safe landing validation, and Moonpetal resource registration.
- **Blossom Realm terrain** — uses its own `linyu-greeter:blossom_realm` noise-settings profile rather than directly referencing the Overworld. The profile is derived from the 1.21.10 vanilla amplified terrain router, with a moderated density amplitude, lower mountain fade ceiling, and a slightly raised sea level. It preserves the vanilla cave/aquifer router while applying biome-specific surface caps: moss in Blossom Grove, grass in Starlit Meadow, and sand in Moonpetal Lake; steep slopes expose stone.
- **Blossom Realm** — a separate dimension with climate-driven biome distribution:
  - **Blossom Grove** — warm, humid cherry-blossom woodland.
  - **Starlit Meadow** — open flowered grassland with bees and small grazing animals.
  - **Moonpetal Lake** — cool, water-rich region with aquatic plants, fish, frogs, turtles, and axolotls.
  - The separate dimension uses its own `linyu-greeter:blossom_realm` dimension key and does not replace the Overworld.
- **Bilingual names and feedback** — Simplified Chinese and English.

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
- Validates the three biome-specific surface caps and steep-slope rules.
- Launches a headless 1.21.10 Fabric server and runs five GameTests for Wisp spawning/taming, portal landing safety, and Moonpetal registry entries.
- Builds the mod with Java 21 and uploads the JAR as a workflow artifact.

These checks validate resource structure, load the actual server registries, and exercise five runtime contracts. They do not replace visual client-side terrain sampling, multiplayer smoke tests, or long-duration survival testing.

## Compatibility

- Minecraft 1.21.10
- Fabric Loader 0.20.1+
- Fabric API 0.138.4+1.21.10
- Java 21+

## Version history

- **1.6.4-alpha.1** — add distinct biome surface caps and steep-slope stone exposure; register safe natural Wisp spawn restrictions; share validated portal/command landing logic; restrict portal travel to supported dimensions; fix the invalid Moonpetal Lake seagrass feature ID; and add five server GameTests including real natural spawning and wild-to-tamed persistence.
- **1.6.3-alpha.1** — independent Blossom Realm noise-settings profile with a moderated amplified highland shape, lower mountain fade ceiling, and raised sea level.
- **1.6.2-alpha.1** — rare natural Wisp spawns, correct wild/tamed despawn persistence, Moonpetal Crystal Ore and shard, underground ore generation across the three realm biomes, and expanded CI resource-graph validation.
- **1.6.1-alpha.1** — tameable Wisp companion AI, owner follow/sit/feed interactions, hover and tail animation, three climate-driven Blossom Realm biomes, aquatic flora/fauna, craftable bidirectional Portal Stone, safe landing search, stronger resource validation.
- **1.6.0-alpha.1** — Blossom Realm foundation, safe Stardust drop event, Wisp movement/light cleanup, Core use fixes, localized commands, CI resource checks.
- **1.5.3** — Stardust Wisp, Stardust Core recipe, spawn egg, and initial item/entity resources.
