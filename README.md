# Wind of the Forest & Netherwart Thrusters

A lightweight Fabric mod for **Minecraft 26.4.1** that adds the **Wind of the Forest** (a high-knockback wind weapon) and **Netherwart Thrusters** (upgrade any boots for a mid-air double jump with forward thrust).

- **Modrinth:** [modrinth.com/mod/gear-expansion](https://modrinth.com/mod/gear-expansion)
- **Mod ID:** `gear_expansion`
- **Loader:** Fabric (`>=0.20.1`)
- **Minecraft:** `26.4.1` (unobfuscated)
- **Java:** `>=25`
- **License:** MIT

---

## Features

### Leaf
- Crafted from **4 Leaf Litter** in a 2×2 square (works in inventory or crafting table):
  ```text
  [Leaf Litter][Leaf Litter]
  [Leaf Litter][Leaf Litter]
  ```
- Used to craft the **Wind of the Forest** and listed in the **Forest Wind and Thrusters** creative tab

### Wind of the Forest
- Crafted from **4 Leaves** and **1 Stick**:
  ```text
  [     ][Leaf][Leaf]
  [     ][Leaf][Leaf]
  [Stick][    ][    ]
  ```
- Deals **4.0 total attack damage** (player base `1.0` + `3.0` item bonus)
- Delivers **Knockback 10** feel along the attacker's horizontal look direction with a slight upward lift
  - Applied directly on the server to bypass vanilla's `ATTACK_KNOCKBACK` attribute clamp (`5.0`)
  - Enforces a minimum `0.25x` knockback factor so high-resistance mobs (e.g., Iron Golems, Ravagers) still launch
- Triggers gust and tinted-leaf particles with wind-charge burst and sweep sounds on hit
- Unstackable (`stacksTo(1)`) and listed in the **Forest Wind and Thrusters** creative tab
- Deals **double damage in forest biomes** (`#minecraft:is_forest`), like all leaf-based items

### Leaf Storm
- Two-handed battle axe crafted from **5 Leaves** and **2 Sticks**:
  ```text
  [Leaf ][Leaf ][Leaf ]
  [Leaf ][Stick][Leaf ]
  [     ][Stick][     ]
  ```
- **Iron axe** durability (**250**) and damage (**9.0 total**), slightly slower attack speed (`0.7` attacks/s vs. `0.9`), repairable with **Leaf**, and small left-click knockback (~0.5 blocks)
- **Right-click spin attack** (100-tick cooldown): full-circle sweep (`3.5` block radius) dealing **double damage** (stacking with forest-biome `2×` damage) and radial **Knockback 5**, with a first-person spin animation and sweep/gust/leaf particles
- **Two-handed**: hides any off-hand item from view in first- and third-person (without removing it from the slot) and blocks off-hand right-click actions (shields, maps, etc.)
- Included in `#minecraft:axes` so it accepts Sharpness, Unbreaking, Mending, etc., and **cannot receive Knockback**
- Deals **double damage in forest biomes** (`#minecraft:is_forest`)

### Mask of the Forest
- Crafted from **5 Leaves** arranged like a helmet:
  ```text
  [Leaf][Leaf][Leaf]
  [Leaf][    ][Leaf]
  ```
- Equip in the helmet slot to shrink to **1 block tall** (via `Attributes.SCALE`, `1.8 × 5/9 = 1.0`)
- Durability matches a Copper Helmet (**121**), repairable with **Leaf**
- Grants **no additional armor protection**
- Included in `#minecraft:head_armor` with enchantability **8** (matches Copper Helmet) so it accepts all standard helmet enchantments (Protection, Respiration, Aqua Affinity, Unbreaking, Mending, Thorns, curses)
- Renders on the face/head via a custom humanoid equipment layer and is listed in the **Forest Wind and Thrusters** creative tab

### Netherwart Thrusters
- Crafted from **2 Nether Wart** placed side-by-side horizontally:
  ```text
  [Nether Wart][Nether Wart]
  ```
- Also available in the **Forest Wind and Thrusters** creative tab

### Thruster Boots (Dynamic Crafting)
- Combine **any boot** + **1 Netherwart Thrusters** in a crafting grid (shapeless)
  - Works with all `#minecraft:foot_armor` items and any modded item with an `EQUIPPABLE` `FEET` component
- Preserves enchantments, durability, armor trims, dye colors, custom names, and all other data components
- Attaches the `gear_expansion:has_netherwart_thrusters` data component
- Appends **` with Netherwart Thrusters`** to the item name (keeping default boot names non-italic while preserving styling on anvil-renamed boots)
- Blocks re-crafting boots that already have thrusters
- Adds a gold tooltip: `Netherwart Thrusters — Jump in mid-air`

### Mid-Air Double Jump & Forward Thrust
- While airborne wearing thruster boots, **release and press Jump once** to ignite the thrusters
  - Holding Space off a ledge will not consume the air jump
  - Requires at least 2 airborne ticks and prevents duplicate/infinite jumps
- Combines **vertical lift** (`0.56`) and **forward thrust** (`0.68`) in your facing direction (**1.5× stronger in the Nether**)
- Predicted locally on the client for responsive feel and validated server-side via the `gear_expansion:thruster_jump` C2S payload (with a 4-tick cooldown)
- Resets accumulated fall distance on ignition so mid-air saves work (falling farther afterward accumulates normal fall distance)
- Recharges automatically on ground, water, lava, climbables, creative flight, elytra gliding, or while riding
- Spawns flame, crimson spore, and smoke particles with fire-charge and blaze-shoot sounds

---

## Requirements

- **Java 25** (Minecraft `26.4.1` and Fabric Loom `1.20.2` require JVM 25)
- **Fabric Loader** `0.20.1+`
- **Fabric API** (`0.170.0+26.4.1` configured in `gradle.properties`)

---

## Running from the Command Line

If Java 25 is already your default `JAVA_HOME`:

```bash
# Build the distributable JAR (output: build/libs/gear_expansion-<version>.jar)
./gradlew build

# Launch Minecraft client with the mod loaded
./gradlew runClient

# Launch a dedicated development server
./gradlew runServer
```

### macOS Tip: Using Minecraft Launcher's Bundled Java 25

If your shell defaults to an older Java (e.g., Java 21), point Gradle at the Java 25 runtime downloaded by the Minecraft Launcher:

```bash
./gradlew \
  "-Dorg.gradle.java.home=$HOME/Library/Application Support/minecraft/runtime/java-runtime-epsilon/mac-os-arm64/java-runtime-epsilon/jre.bundle/Contents/Home" \
  build

./gradlew \
  "-Dorg.gradle.java.home=$HOME/Library/Application Support/minecraft/runtime/java-runtime-epsilon/mac-os-arm64/java-runtime-epsilon/jre.bundle/Contents/Home" \
  runClient
```

---

## Publishing to Modrinth

This project uses [Minotaur](https://github.com/modrinth/minotaur) (`com.modrinth.minotaur` `2.10.0`). Because Minecraft `26.4.1` is unobfuscated, `build.gradle` uploads the standard `jar` task output (`build/libs/gear_expansion-<version>.jar`) instead of `remapJar`.

### 1. Set up your Modrinth token (once)

Create a Personal Access Token on Modrinth with the **Create versions** scope. **Never commit the token to git.**

- **Option A — Gradle user properties (recommended for local dev):**
  ```bash
  mkdir -p ~/.gradle
  touch ~/.gradle/gradle.properties
  chmod 600 ~/.gradle/gradle.properties
  # Add this line to ~/.gradle/gradle.properties:
  # modrinthToken=mrp_your_token_here
  ```
- **Option B — Environment variable (CI or shell):**
  ```bash
  export MODRINTH_TOKEN="mrp_your_token_here"
  ```

`build.gradle` checks `MODRINTH_TOKEN` first and falls back to the `modrinthToken` Gradle property.

### 2. Bump version & check release settings

In `gradle.properties`:
```properties
mod_version=0.2.0
minecraft_version=26.4.1
fabric_api_version=0.170.0+26.4.1
```

In `build.gradle` (under `modrinth { ... }`):
- `projectId`: Set to `"gear-expansion"` (slug). If uploading to a draft/private project fails by slug, replace it with the 8-character **Project ID** from your Modrinth project page (**Settings → General** or the **Copy ID** button).
- `versionType`: `"release"`, `"beta"`, or `"alpha"`.

### 3. Dry-run and publish

```bash
# List publishing tasks
./gradlew tasks --group=publishing

# Verify task wiring without uploading
./gradlew modrinth --dry-run

# Build and upload to Modrinth
./gradlew modrinth
```

*(If your shell defaults to an older JDK, prepend the `-Dorg.gradle.java.home=...` flag shown above.)*

> **Note:** Minotaur `2.10.0`'s `:modrinth` task is not yet compatible with Gradle's configuration cache. Gradle automatically discards the cache entry when running `./gradlew modrinth`, so no extra flags are needed.

---

## Project Layout

```text
├── build.gradle
├── gradle.properties
└── src/
    ├── main/
    │   ├── java/com/example/gearexpansion/
    │   │   ├── GearExpansionMod.java
    │   │   ├── item/
    │   │   │   ├── LeafBasedItem.java
    │   │   │   ├── LeafBiomeBonus.java
    │   │   │   ├── LeafStormItem.java
    │   │   │   └── WindOfTheForestItem.java
    │   │   ├── movement/ThrusterJumpManager.java
    │   │   ├── network/ThrusterJumpPayload.java
    │   │   ├── recipe/ThrusterBootRecipe.java
    │   │   └── registry/
    │   │       ├── ModComponents.java
    │   │       ├── ModItems.java
    │   │       └── ModRecipes.java
    │   └── resources/
    │       ├── fabric.mod.json
    │       ├── assets/gear_expansion/
    │       └── data/gear_expansion/recipe/
    └── client/
        ├── java/com/example/gearexpansion/client/
        │   ├── GearExpansionClient.java
        │   ├── input/JumpInputTracker.java
        │   └── mixin/
        └── resources/
            └── gear_expansion.client.mixins.json
```
