# AI Agent Instructions (`gear_expansion`)

Project guide for coding agents working in this repository.

## Overview

- **Mod:** Wind of the Forest & Netherwart Thrusters (`gear_expansion`, package `com.example.gearexpansion`)
- **Modrinth:** `gear-expansion` (`https://modrinth.com/mod/gear-expansion`)
- **Targets:** Minecraft `26.4.1` (unobfuscated, Mojang names), Fabric Loader `0.20.1`, Fabric API `0.170.0+26.4.1`, Fabric Loom `1.20.2`, Gradle `9.9.4`, Java `25`
- **Source of truth for roadmap & current status:** [PLAN.md](PLAN.md)
- **User-facing docs & CLI guide:** [README.md](README.md)

## Build & Run Commands

**Important:** This project requires **Java 25**. On the maintainer's Mac, the shell default may be Java 21; pass the Minecraft Launcher's bundled Java 25 runtime when needed:

```bash
JAVA25="$HOME/Library/Application Support/minecraft/runtime/java-runtime-epsilon/mac-os-arm64/java-runtime-epsilon/jre.bundle/Contents/Home"

./gradlew "-Dorg.gradle.java.home=$JAVA25" build
./gradlew "-Dorg.gradle.java.home=$JAVA25" runClient
./gradlew "-Dorg.gradle.java.home=$JAVA25" runServer
./gradlew "-Dorg.gradle.java.home=$JAVA25" modrinth --dry-run
```

- Because Minecraft `26.4.1` is **unobfuscated**, there is **no `remapJar` task** and no `mappings` block. The distributable JAR is produced by the standard `jar` task at `build/libs/gear_expansion-<version>.jar`.
- `org.gradle.configuration-cache=true` is enabled in `gradle.properties`. Minotaur `2.10.0`'s `:modrinth` task is not configuration-cache compatible yet; Gradle automatically discards the cache entry for that task, which is harmless.

## Architecture & Conventions

### Side Split
- `src/main/java/...` — Common/server logic, registries, items, data components, dynamic recipes, networking payload, server-side movement validation.
- `src/client/java/...` — Client-only code (`JumpInputTracker`, `ItemTooltipCallback`, client entrypoint `GearExpansionClient`, client mixins under `mixin/`).
- `src/client/resources/gear_expansion.client.mixins.json` — Client-only mixin config (registered with `"environment": "client"` in `fabric.mod.json`).
- Keep `src/main` completely free of client-only imports.

### Registration Patterns (`src/main/java/com/example/gearexpansion/registry/`)
- Use `GearExpansionMod.id("path")` for all identifiers (`Identifier`).
- **Items (`ModItems`):** Register via the `register(name, factory, properties)` helper, which calls `properties.setId(key)` (required in 26.x). Add new player-facing items to `GEAR_EXPANSION_TAB`'s `displayItems`.
- **Data Components (`ModComponents`):** Register with `.persistent(...)` and `.networkSynchronized(...)` on `BuiltInRegistries.DATA_COMPONENT_TYPE`.
- **Recipe Serializers (`ModRecipes`):** Register custom `RecipeSerializer` instances on `BuiltInRegistries.RECIPE_SERIALIZER`.
- Initialize registries statically by calling `initialize()` in `GearExpansionMod.onInitialize()`.

### Assets & Data (`src/main/resources/`)
Every new item needs all five of these files/entries:
1. Item definition: `assets/gear_expansion/items/<name>.json` (`"type": "minecraft:model"`, `"model": "gear_expansion:item/<name>"`)
2. Item model: `assets/gear_expansion/models/item/<name>.json` (`minecraft:item/generated` for materials/items, `minecraft:item/handheld` for tools/weapons)
3. Texture: `assets/gear_expansion/textures/item/<name>.png` (`32×32` RGBA PNG)
4. Translation: `assets/gear_expansion/lang/en_us.json` (`"item.gear_expansion.<name>"`)
5. Creative tab entry in `ModItems.GEAR_EXPANSION_TAB`

Recipe conventions:
- Directory is singular: `data/gear_expansion/recipe/<name>.json`.
- Shaped recipe keys use plain string item IDs (e.g., `"L": "gear_expansion:leaf"`), matching vanilla `26.4.1` format.
- Verify any new vanilla item IDs or recipe formats against `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-common-*/26.4.1/*.jar` before assuming names from older versions.

### Gameplay Design Invariants
- **`WindOfTheForestItem`:** Vanilla clamps `Attributes.ATTACK_KNOCKBACK` to `[0.0, 5.0]`. Keep the direct server-side velocity impulse in `hurtEnemy` so Knockback 10 works, including the `MIN_RESISTANCE_FACTOR = 0.25` floor for high-resistance mobs.
- **`LeafStormItem` & `LeafBiomeBonus`:** Keep `leaf_storm` in `#minecraft:axes` (not `#minecraft:enchantable/melee_weapon`) so Knockback stays disallowed. Keep the `OFF_HAND` interaction blocking callbacks in `GearExpansionMod` so shields/maps stay blocked even during cooldown, and keep `LeafBiomeBonus` (`#minecraft:is_forest`) applied to all leaf-based items and the spin attack.
- **`ThrusterBootRecipe`:** Always clone with `copyWithCount(1)` to preserve enchantments, durability, trims, dye color, and custom names. Keep the duplicate-thruster guard so `" with Netherwart Thrusters"` is never appended twice.
- **`ThrusterJumpManager` & `JumpInputTracker`:**
  - Keep `computeThrustVelocity` purely yaw-based (with the `1.5×` `Level.NETHER` multiplier) so client prediction matches server-authoritative motion.
  - Preserve the release-before-press guard (`hasReleasedSinceAirborne`) and `MIN_AIRBORNE_TICKS` so holding Space off a ledge or closing a GUI never consumes the mid-air jump.
  - Keep server-side validation (equipped thruster boots, non-spectator, charge remaining, `COOLDOWN_TICKS`) and `resetFallDistance()` on ignition.

## Publishing & Secrets

- **Never** hardcode or commit Modrinth tokens or any secrets.
- `build.gradle` reads `providers.environmentVariable("MODRINTH_TOKEN").orElse(providers.gradleProperty("modrinthToken"))`. Locally, `modrinthToken` lives in `~/.gradle/gradle.properties` (`chmod 600`).
- **Never** run `./gradlew modrinth` unless the user explicitly asks to publish.
- **Versioning rule:** Every new Modrinth publish must use a new `mod_version` in `gradle.properties` (expanded into `fabric.mod.json` during `processResources`). Typically bump the **minor** version (e.g., `0.2.0` → `0.3.0`); bump the **major** version (e.g., `0.x.y` → `1.0.0`) when introducing a breaking change (such as renaming/removing item IDs or incompatible save data).

## Git Commit Hygiene

- Commit separately between each **bug fix** and each **feature addition** (don't bundle unrelated changes into one large commit), keeping a clear diff/history for debugging and bisecting regressions.

## Documentation Sync Rule

Whenever you add, change, or remove items, recipes, gameplay mechanics, versions, or project structure:
1. Update **`PLAN.md`** (architecture, layout, release history/status, next steps).
2. Update **`README.md`** (features, crafting diagrams, version example/instructions).
3. Update **`AGENTS.md`** if conventions, patterns, or build/publish workflows change.
4. **Clean up temporary docs:** Whenever work starts from a temporary planning/notes file (e.g., `NEXT_UP.md`), incorporate its finished changes and decisions into **`PLAN.md`** and delete the temporary file once verified.

## Verification Checklist

- Run `./gradlew build` (with Java 25) and confirm `BUILD SUCCESSFUL`.
- When adding/changing resources, recipes, or bumping `mod_version`, inspect `build/libs/gear_expansion-<version>.jar` (`jar tf` / `unzip -p`) to confirm the files and expanded `fabric.mod.json` version are packaged correctly.
- Clearly note when changes have not yet been playtested in `runClient`.
- Keep `.gitignore` clean: never commit `.gradle/`, `build/`, `run/`, or `.DS_Store`.
