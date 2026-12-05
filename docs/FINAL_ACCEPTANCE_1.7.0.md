# Starry Sprite 1.7.0-alpha.1 — final acceptance record

## Candidate
- Minecraft: 1.21.10
- Loader: Fabric
- Java: 21
- Gradle: 8.14
- Candidate commit inspected: `ad37917f660e341ab1fae3833ff53aff85b727b1`
- Candidate PR: https://github.com/lord-navy-crypto/Starry-Sprite/pull/7

## Verified by GitHub Actions
Run #140: https://github.com/lord-navy-crypto/Starry-Sprite/actions/runs/47485902318

- JSON/resource, dimension, biome-layout and compatibility validation: passed.
- Java 21 / Gradle build: passed.
- Server GameTests: **8/8 required tests passed**.
- Fresh dedicated-server world generation: passed.
- Blossom Realm sample: seed `20261205`, fresh column at `x=136,z=-120`, surface biome `linyu-greeter:starlit_meadow`.
- Astral Archipelago sample: seed `20261205`, central island at `x=8,z=8`, solid terrain at the sampled surface, biome `linyu-greeter:zephyr_gardens`.
- Astral vertical void checks: air at `y=0` and `y=240` at the central sample.
- Open-sky gap check: air at `x=384,y=132,z=0`.
- Build artifact: workflow artifact `linyu-greeter-build`, artifact ID `15918462392`, SHA-256 `2985b56032be23a15c6d642113572d99710be365af49a3180910a55a3c6a9d69`.

## Additional acceptance hardening in this follow-up
- Expanded the portal landing GameTest to reject magma, both campfire types, cactus, fire and soul fire.
- Kept all existing dimension IDs, original Stardust/Wisp IDs and contributor history unchanged.
- No existing world data or main branch was rewritten.

## Follow-up acceptance hardening — 2026-12-05
- Follow-up branch: `feature/starry-final-acceptance-2026-12-05`.
- PR: https://github.com/lord-navy-crypto/Starry-Sprite/pull/8
- Push run #145 and PR run #146: both passed.
- The expanded landing hazard matrix passed for magma, campfire, soul campfire, cactus, fire and soul fire.
- Latest PR run #148 build artifact: `linyu-greeter-build`, artifact ID `15920286420`, SHA-256 `dda9c369b6eda1b70d3351e1e6c7279913cad38c28344b1736ea8b9d9290291e`. GameTest report artifact ID `15920206398`.
- The PR run also completed resource validation, Java 21 / Gradle build, 8/8 required GameTests and the dedicated-server fresh-chunk smoke successfully.

## What CI does not prove
This is an experimental alpha candidate, not a Stable release. The automated server smoke samples one seed and selected coordinates. It does **not** prove:
- all five Blossom Realm biomes occur at healthy rates across many seeds;
- all three Astral biomes have balanced distribution;
- client-side terrain appearance, sky/fog colors, textures, lighting or animations are visually correct;
- portals and the reusable sigil behave correctly in multiplayer under latency;
- survival progression, ore frequency, structure/dungeon depth or long-session balance are complete.

## User-side test checklist
1. Create a **new** world with the candidate JAR; do not upgrade an existing world for this test.
2. Check the Blossom Realm surface, all five biomes, shorelines, slopes, ore and Wisp natural spawning.
3. Enter Astral Archipelago and inspect island spacing, underside shape, vertical boundaries, sky/fog, and all three biomes.
4. Walk and fall between islands; verify Drift Charm slow-falling and confirm there is no unintended void-floor or fall-damage exploit.
5. Test Skyward Sigil travel in both directions, including a blocked/unsafe landing and multiplayer use.
6. Verify existing Stardust, Stardust Core, Wisp taming, saved companions and original item/entity IDs remain intact.
7. Capture screenshots and logs for any visual seams, floating/underground surface caps, empty-biome regions, or portal edge cases.

## Release decision
**Automated server acceptance: passed on the inspected candidate.**
**Client/gameplay acceptance: pending user testing.**
Keep the PR as a draft until the user-side checklist is completed; do not describe the alpha as fully gameplay-validated.
