# Project Plan: Korok Leaf & Netherwart Thrusters (`korok_thrusters`)

Tracks the architecture, completed milestones, and upcoming releases for the **Korok Leaf & Netherwart Thrusters** Fabric mod (`korok_thrusters`), targeting **Minecraft `26.4.1` (unobfuscated, Mojang names)**, **Fabric Loader `0.20.1`**, **Fabric API `0.170.0+26.4.1`**, **Fabric Loom `1.20.2`**, and **Java 25**.

- **Modrinth:** [modrinth.com/mod/gear-expansion](https://modrinth.com/mod/gear-expansion) (`projectId = "gear-expansion"`)
- **Current Version:** `0.2.0` (built locally; waiting on `0.1.0` Modrinth review before publishing)
- **AI Instructions:** See [AGENTS.md](AGENTS.md) for codebase patterns, build commands, and conventions.

> Keep this file up to date whenever items, recipes, architecture, versions, or release status change.

---

## 1. Technical Architecture

### Side Split & Stack
* **Mod ID / Namespace:** `korok_thrusters`
* **Java / Build:** Java 25 (Gradle `9.9.4` wrapper, `fabric-loom` `1.20.2`, `splitEnvironmentSourceSets()`, configuration cache enabled)
* **Unobfuscated 26.4.1 Build:** No `mappings` block and no `remapJar` task; the publishable artifact is produced directly by the standard `jar` task (`build/libs/korok_thrusters-<version>.jar`).
* **Common / Server (`src/main`):** Item, data component, and recipe serializer registration; `KorokLeafItem` combat knockback & feedback; `ThrusterBootRecipe` dynamic crafting; `ThrusterJumpPayload` C2S networking; server-authoritative `ThrusterJumpManager` double jump, cooldown, and fall-distance reset.
* **Client (`src/client`):** `JumpInputTracker` airborne jump-edge detection and local velocity prediction; thruster boot tooltip callback (`ItemTooltipCallback`).

### Key Design Decisions
1. **Korok Leaf Combat (`4.0` damage + Knockback 10)**
   * Sets `ATTACK_DAMAGE` bonus `+3.0` (with player base `1.0` = `4.0` total) and `ATTACK_KNOCKBACK` `+10.0`.
   * Vanilla clamps `Attributes.ATTACK_KNOCKBACK` to `[0.0, 5.0]`, so `KorokLeafItem.hurtEnemy` applies the full Knockback 10 impulse directly on the server along the attacker's horizontal look vector with a slight upward lift (`0.45` grounded, `0.315` airborne) and a minimum `0.25x` factor against high-knockback-resistance mobs (e.g., Iron Golems, Ravagers).
   * Spawns `GUST` + tinted leaf (`0xFF5E8A2E`) particles and plays wind charge burst + attack sweep sounds.
2. **Dynamic Boot Crafting (`ThrusterBootRecipe`)**
   * Custom `RecipeSerializer` / `CustomRecipe` (`korok_thrusters:crafting_special_thruster_boots`) matching any `#minecraft:foot_armor` item or item with an `EQUIPPABLE` component for `EquipmentSlot.FEET` + `1x korok_thrusters:netherwart_thrusters`.
   * Uses `copyWithCount(1)` to preserve enchantments, durability, trims, dye colors, custom names, and all other components.
   * Sets `korok_thrusters:has_netherwart_thrusters` (`Codec.BOOL`, network-synced) and appends `" with Netherwart Thrusters"` (non-italic for default names; preserves style on anvil-renamed boots).
   * Blocks re-crafting boots that already have thrusters to prevent duplicate suffixes.
3. **Netherwart Thrusters Double Jump**
   * Transient per-player state tracked in `ThrusterJumpManager` (not persisted to disk).
   * Client (`JumpInputTracker`) tracks `hasReleasedSinceAirborne`, `wasJumpDown`, `ticksAirborne` (min `2`), and `airJumpsRemaining` (`1`), preventing holding Space off a ledge or closing a screen from consuming the jump.
   * Uses purely yaw-based thrust (`FORWARD_BOOST = 0.68`, `VERTICAL_BOOST = 0.56`) so client prediction and server-authoritative motion match.
   * Server validates equipped boots, non-spectator state, charge, and 4-tick cooldown; sends `ClientboundSetEntityMotionPacket`; resets fall distance at ignition; spawns flame, crimson spore, and smoke particles with fire-charge + blaze-shoot sounds.
   * Recharges on ground, water, lava, climbables, flying, elytra gliding, or riding.
4. **Modrinth Publishing (`com.modrinth.minotaur` `2.10.0`)**
   * Uploads `tasks.named("jar").flatMap { it.archiveFile }` (no `remapJar`).
   * `gameVersions = [project.minecraft_version]`, `loaders = ["fabric"]`, required dependency `fabric-api`.
   * Reads token from `MODRINTH_TOKEN` env var first, falling back to Gradle property `modrinthToken` (stored locally in `~/.gradle/gradle.properties` with mode `0600`).

---

## 2. Actual Project Layout

```text
├── AGENTS.md
├── PLAN.md
├── README.md
├── build.gradle
├── gradle.properties
├── settings.gradle
└── src/
    ├── main/
    │   ├── java/com/example/korokthrusters/
    │   │   ├── KorokThrustersMod.java
    │   │   ├── item/KorokLeafItem.java
    │   │   ├── movement/ThrusterJumpManager.java
    │   │   ├── network/ThrusterJumpPayload.java
    │   │   ├── recipe/ThrusterBootRecipe.java
    │   │   └── registry/
    │   │       ├── ModComponents.java
    │   │       ├── ModItems.java
    │   │       └── ModRecipes.java
    │   └── resources/
    │       ├── fabric.mod.json
    │       ├── assets/korok_thrusters/
    │       │   ├── items/{korok_leaf,leaf,netherwart_thrusters}.json
    │       │   ├── lang/en_us.json
    │       │   ├── models/item/{korok_leaf,leaf,netherwart_thrusters}.json
    │       │   └── textures/item/{korok_leaf,leaf,netherwart_thrusters}.png
    │       └── data/korok_thrusters/recipe/
    │           ├── boot_thrusters.json
    │           ├── korok_leaf.json
    │           ├── leaf.json
    │           └── netherwart_thrusters.json
    └── client/
        └── java/com/example/korokthrusters/client/
            ├── KorokThrustersClient.java
            └── input/JumpInputTracker.java
```

---

## 3. Release History & Milestones

### `0.1.0` — Initial Release (Committed, Under Modrinth Review)

* **Phase 1: Skeleton, Toolchain & Item Registration** ✅ (`7589ee1`)
  * Configured Gradle/Loom `1.20.2` for unobfuscated Minecraft `26.4.1` and Fabric API `0.170.0+26.4.1` on Java 25.
  * Registered `korok_leaf` and `netherwart_thrusters`, Creative tab (`Korok & Thrusters`), `en_us.json`, item definitions, models, and `32×32` PNG textures.
* **Phase 2: Korok Leaf Combat Tuning** ✅ (`7589ee1`)
  * Configured `+3.0` attack damage bonus (`4.0` total) and direct server-side Knockback 10 impulse with upward lift and high-resistance floor (`0.25x`).
  * Added gust + tinted leaf particles and wind charge burst / sweep sounds.
* **Phase 3: Netherwart Thrusters Crafting & Boot Naming** ✅ (`7589ee1`)
  * Added `netherwart_thrusters.json` (`NN` of `minecraft:nether_wart` → `1x korok_thrusters:netherwart_thrusters`).
  * Added `ModComponents.HAS_NETHERWART_THRUSTERS`, `ThrusterBootRecipe`, `ModRecipes`, `boot_thrusters.json`, and client tooltip callback.
* **Phase 4: Mid-Air Double Jump & Forward Thrust** ✅ (`ecb2b70`)
  * Added `JumpInputTracker`, `ThrusterJumpPayload`, and `ThrusterJumpManager` with client prediction, server validation, fall-distance reset, particles, and sounds.
* **Git Hygiene & Modrinth Publishing** ✅ (`5bebbe6` + user commit/push)
  * Added `.gitignore` and untracked `.gradle/`, `run/`, and `.DS_Store` files.
  * Configured `com.modrinth.minotaur` `2.10.0` in `build.gradle` with `projectId = "gear-expansion"` and `uploadFile = tasks.named("jar").flatMap { it.archiveFile }`.
  * Added `README.md` with mod overview, CLI build/run commands, and Modrinth publishing instructions.
  * Submitted `0.1.0` to Modrinth (currently under review).

### `0.2.0` — Leaf Item & Korok Leaf Crafting (Built, Pending Publish)

* **New `Leaf` item (`korok_thrusters:leaf`):** ✅
  * Registered in `ModItems`, added to the **Korok & Thrusters** creative tab, translated as `"Leaf"` in `en_us.json`.
  * Added `items/leaf.json`, `models/item/leaf.json` (`minecraft:item/generated`), and `32×32` RGBA texture `textures/item/leaf.png`.
* **Crafting recipes:** ✅
  * `recipe/leaf.json`: 2×2 `minecraft:leaf_litter` → `1x korok_thrusters:leaf` (works in inventory or crafting table).
  * `recipe/korok_leaf.json`: updated pattern `" LL"` / `" LL"` / `"S  "` (4 `korok_thrusters:leaf` in upper-right 2×2 + 1 `minecraft:stick` in bottom-left → `1x korok_thrusters:korok_leaf`).
* **Version bump & docs:** ✅
  * Bumped `mod_version=0.2.0` in `gradle.properties`.
  * Updated `README.md` and `PLAN.md`; created `AGENTS.md`.
  * Built `build/libs/korok_thrusters-0.2.0.jar` (waiting for `0.1.0` review before running `./gradlew modrinth`).

---

## 4. Next Steps & Backlog

- [ ] Wait for Modrinth `0.1.0` review approval.
- [ ] Commit `0.2.0` changes (including `PLAN.md`, `AGENTS.md`, `README.md`, recipes, Leaf item, and version bump) and run `./gradlew modrinth` to publish `0.2.0`.
- [ ] Optional polish ideas:
  * Consider crisp pixel-art cleanup for `korok_leaf.png` if desired.
  * Verify high-knockback-resistance mobs (Iron Golems / Ravagers), anvil-renamed/enchanted/trimmed boots, and multiplayer double-jump sync.
  * Add automated tests if logic grows more complex.
