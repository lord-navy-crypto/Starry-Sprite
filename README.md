# Starry Sprite — 星辰精灵

**Development version:** `1.6.0-alpha.1`  
**Minecraft:** Java Edition 1.21.10 · **Fabric** · **Java 21**

A small pastel-fantasy mod built around Stardust, a tiny glowing companion, and the Blossom Realm.

## Features

- **Stardust** — a bonus drop from player-mined stone and deepslate (1/8 chance). The drop is injected through Fabric's block-break event; vanilla loot tables are not replaced.
- **Stardust Core** — craft one from 9 Stardust. When used below full health, it restores 4 health points and grants 5 seconds of Regeneration. It has a short cooldown and is not consumed in Creative mode.
- **Stardust Wisp** — a persistent, flying companion with sparkles and occasional heart particles. Its movement target now samples the intended X/Z position. It no longer places temporary Light blocks in the world, avoiding orphaned light sources after unload or death.
- **Blossom Realm** — a separate dimension using a fixed custom cherry-grove biome, pastel-pink sky and fog, rose-tinted foliage, lavender water, cherry trees, and peaceful passive wildlife.
- **Bilingual item names** — Simplified Chinese and English.

## Entering the Blossom Realm

Use these operator commands in a world with the mod installed:

```text
/blossom
/blossom return
```

The first command sends you to the Blossom Realm near its origin. The return command sends you to the Overworld spawn. Both commands require permission level 2 (operator / cheats enabled).

The realm is generated as a separate dimension; it does not replace the Overworld. Back up important worlds before testing any new development build.

## Build

Requirements: JDK 21 and Gradle 8.14.

```bash
gradle build --no-daemon
```

The distributable JAR is written to `build/libs/`.

## Development validation

GitHub Actions validates every JSON resource, checks that the Blossom Realm data exists, rejects accidental vanilla block-loot-table overrides, and builds the mod with Java 21.

## Compatibility

- Minecraft 1.21.10
- Fabric Loader 0.20.1+
- Fabric API 0.138.4+1.21.10
- Java 21+

## Version history

- **1.6.0-alpha.1** — Blossom Realm foundation, safe Stardust drop event, Wisp movement/light cleanup, Core use fixes, localized commands, CI resource checks.
- **1.5.3** — Stardust Wisp, Stardust Core recipe, spawn egg, and initial item/entity resources.
