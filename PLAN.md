# Project Plan: Wind of the Forest & Netherwart Thrusters (`gear_expansion`)

Tracks the architecture, completed milestones, and upcoming releases for the **Wind of the Forest & Netherwart Thrusters** Fabric mod (`gear_expansion`), targeting **Minecraft `26.4.1` (unobfuscated, Mojang names)**, **Fabric Loader `0.20.1`**, **Fabric API `0.170.0+26.4.1`**, **Fabric Loom `1.20.2`**, and **Java 25**.

- **Modrinth:** [modrinth.com/mod/gear-expansion](https://modrinth.com/mod/gear-expansion) (`projectId = "gear-expansion"`)
- **Current Version:** `0.2.0` (published on Modrinth as `iWxit1Uq`)
- **AI Instructions:** See [AGENTS.md](AGENTS.md) for codebase patterns, build commands, and conventions.

> Keep this file up to date whenever items, recipes, architecture, versions, or release status change.

---

## 1. Technical Architecture

### Side Split & Stack
* **Mod ID / Namespace:** `gear_expansion`
* **Java / Build:** Java 25 (Gradle `9.9.4` wrapper, `fabric-loom` `1.20.2`, `splitEnvironmentSourceSets()`, configuration cache enabled)
* **Unobfuscated 26.4.1 Build:** No `mappings` block and no `remapJar` task; the publishable artifact is produced directly by the standard `jar` task (`build/libs/gear_expansion-<version>.jar`).
* **Common / Server (`src/main`):** Item, data component, and recipe serializer registration; `WindOfTheForestItem` combat knockback & feedback; `LeafStormItem` two-handed battle axe with 360° spin attack; `LeafBiomeBonus` / `LeafBasedItem` forest-biome double damage; `Mask of the Forest` helmet attributes/equipment; `ThrusterBootRecipe` dynamic crafting; `ThrusterJumpPayload` C2S networking; server-authoritative `ThrusterJumpManager` double jump (1.5× in the Nether), cooldown, and fall-distance reset; off-hand interaction blocking when holding `Leaf Storm`.
* **Client (`src/client`):** `JumpInputTracker` airborne jump-edge detection and local velocity prediction; thruster boot tooltip callback (`ItemTooltipCallback`); client mixins (`gear_expansion.client.mixins.json`) hiding the off-hand item in first- and third-person while holding `Leaf Storm` and animating its first-person 360° spin sweep.

### Key Design Decisions
1. **Wind of the Forest Combat (`4.0` damage + Knockback 10)**
   * Sets `ATTACK_DAMAGE` bonus `+3.0` (with player base `1.0` = `4.0` total) and `ATTACK_KNOCKBACK` `+10.0`.
   * Vanilla clamps `Attributes.ATTACK_KNOCKBACK` to `[0.0, 5.0]`, so `WindOfTheForestItem.hurtEnemy` applies the full Knockback 10 impulse directly on the server along the attacker's horizontal look vector with a slight upward lift (`0.45` grounded, `0.315` airborne) and a minimum `0.25x` factor against high-knockback-resistance mobs (e.g., Iron Golems, Ravagers).
   * Spawns `GUST` + tinted leaf (`0xFF5E8A2E`) particles and plays wind charge burst + attack sweep sounds.
2. **Dynamic Boot Crafting (`ThrusterBootRecipe`)**
   * Custom `RecipeSerializer` / `CustomRecipe` (`gear_expansion:crafting_special_thruster_boots`) matching any `#minecraft:foot_armor` item or item with an `EQUIPPABLE` component for `EquipmentSlot.FEET` + `1x gear_expansion:netherwart_thrusters`.
   * Uses `copyWithCount(1)` to preserve enchantments, durability, trims, dye colors, custom names, and all other components.
   * Sets `gear_expansion:has_netherwart_thrusters` (`Codec.BOOL`, network-synced) and appends `" with Netherwart Thrusters"` (non-italic for default names; preserves style on anvil-renamed boots).
   * Blocks re-crafting boots that already have thrusters to prevent duplicate suffixes.
3. **Netherwart Thrusters Double Jump**
   * Transient per-player state tracked in `ThrusterJumpManager` (not persisted to disk).
   * Client (`JumpInputTracker`) tracks `hasReleasedSinceAirborne`, `wasJumpDown`, `ticksAirborne` (min `2`), and `airJumpsRemaining` (`1`), preventing holding Space off a ledge or closing a screen from consuming the jump.
   * Uses purely yaw-based thrust (`FORWARD_BOOST = 0.68`, `VERTICAL_BOOST = 0.56`), multiplied by `1.5×` in the Nether (`Level.NETHER`), so client prediction and server-authoritative motion match.
   * Server validates equipped boots, non-spectator state, charge, and 4-tick cooldown; sends `ClientboundSetEntityMotionPacket`; resets fall distance at ignition; spawns flame, crimson spore, and smoke particles with fire-charge + blaze-shoot sounds.
   * Recharges on ground, water, lava, climbables, flying, elytra gliding, or riding.
4. **Mask of the Forest (1-Block-Tall Headgear)**
   * Registered via `DataComponents.EQUIPPABLE` (`EquipmentSlot.HEAD`, custom `EquipmentAsset` `gear_expansion:mask_of_the_forest`, leather equip sound, damage on hurt enabled), `durability(121)` (copper helmet), `enchantable(8)` (copper helmet), and `repairable(LEAF)`.
   * No `Attributes.ARMOR` or `ARMOR_TOUGHNESS` modifier (zero protection).
   * Applies `Attributes.SCALE` `ADD_MULTIPLIED_TOTAL` `(1.0 / 1.8) - 1.0` (`-4/9`) on `EquipmentSlotGroup.HEAD`, yielding an exact `1.0F` standing height (refreshed natively by `LivingEntity.onAttributeUpdated`).
   * Appended to `#minecraft:head_armor` (`replace: false`) so it accepts all vanilla helmet/armor/durability/equippable/vanishing enchantments.
5. **Leaf Storm Two-Handed Battle Axe (`LeafStormItem`)**
   * Crafted from 5 `Leaf` + 2 `Stick` (`"LLL"` / `"LSL"` / `" S "`).
   * Uses `ToolMaterial.IRON` durability (`250`), mining speed (`6.0F`), enchantability (`14`), shield-disable (`5.0F`), `Leaf` repair item, iron axe damage (`9.0` total), and slightly slower attack speed (`-3.3F` = `0.7` attacks/s vs. iron axe's `-3.1F` = `0.9` attacks/s).
   * Left-click adds a gentle nudge (`0.22` power, ~0.5 blocks). Right-click executes a 360° spin sweep (`3.5` radius) dealing `2×` damage (stacking with enchantments and forest-biome `2×` bonus) and radial Knockback 5 (`power = 2.5`, `MIN_RESISTANCE_FACTOR = 0.25`) on a `100`-tick cooldown.
   * Added to `#minecraft:axes` (`replace: false`), which enables axe/damage/durability/vanishing enchantments while excluding Knockback (`#minecraft:enchantable/melee_weapon`).
   * Two-handed: `UseItemCallback`, `UseBlockCallback`, and `UseEntityCallback` block `OFF_HAND` actions when holding `Leaf Storm` in `MAIN_HAND`; client mixins hide the off-hand item in first-person (`FirstPersonHandsAndItemsMixin`) and third-person (`ItemInHandLayerMixin`), and `FirstPersonHandsAndItemsRendererMixin` animates a 360° spin sweep during the first 10 ticks of cooldown.
6. **Leaf Biome Bonus (`LeafBiomeBonus` / `LeafBasedItem`)**
   * All leaf-based items (`Leaf`, `Wind of the Forest`, `Leaf Storm`, and `Mask of the Forest`) deal `2×` melee damage in any `#minecraft:is_forest` biome via `getAttackDamageBonus` (and `Leaf Storm`'s spin attack applies the same `2×` multiplier).
7. **Modrinth Publishing (`com.modrinth.minotaur` `2.10.0`)**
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
    │       │   ├── equipment/mask_of_the_forest.json
    │       │   ├── items/{leaf,leaf_storm,mask_of_the_forest,netherwart_thrusters,wind_of_the_forest}.json
    │       │   ├── lang/en_us.json
    │       │   ├── models/item/{leaf,leaf_storm,mask_of_the_forest,netherwart_thrusters,wind_of_the_forest}.json
    │       │   └── textures/
    │       │       ├── entity/equipment/humanoid/mask_of_the_forest.png
    │       │       └── item/{leaf,leaf_storm,mask_of_the_forest,netherwart_thrusters,wind_of_the_forest}.png
    │       └── data/
    │           ├── gear_expansion/recipe/
    │           │   ├── boot_thrusters.json
    │           │   ├── leaf.json
    │           │   ├── leaf_storm.json
    │           │   ├── mask_of_the_forest.json
    │           │   ├── netherwart_thrusters.json
    │           │   └── wind_of_the_forest.json
    │           └── minecraft/tags/item/
    │               ├── axes.json
    │               └── head_armor.json
    └── client/
        ├── java/com/example/gearexpansion/client/
        │   ├── GearExpansionClient.java
        │   ├── input/JumpInputTracker.java
        │   └── mixin/
        │       ├── FirstPersonHandsAndItemsMixin.java
        │       ├── FirstPersonHandsAndItemsRendererMixin.java
        │       └── ItemInHandLayerMixin.java
        └── resources/
            └── gear_expansion.client.mixins.json
```

---

## 3. Release History & Milestones

### `0.1.0` — Initial Release (Committed, Under Modrinth Review)

* **Phase 1: Skeleton, Toolchain & Item Registration** ✅ (`7589ee1`)
  * Configured Gradle/Loom `1.20.2` for unobfuscated Minecraft `26.4.1` and Fabric API `0.170.0+26.4.1` on Java 25.
  * Registered the Wind of the Forest item and `netherwart_thrusters`, Creative tab, `en_us.json`, item definitions, models, and `32×32` PNG textures.
* **Phase 2: Wind of the Forest Combat Tuning** ✅ (`7589ee1`)
  * Configured `+3.0` attack damage bonus (`4.0` total) and direct server-side Knockback 10 impulse with upward lift and high-resistance floor (`0.25x`).
  * Added gust + tinted leaf particles and wind charge burst / sweep sounds.
* **Phase 3: Netherwart Thrusters Crafting & Boot Naming** ✅ (`7589ee1`)
  * Added `netherwart_thrusters.json` (`NN` of `minecraft:nether_wart` → `1x netherwart_thrusters`).
  * Added `ModComponents.HAS_NETHERWART_THRUSTERS`, `ThrusterBootRecipe`, `ModRecipes`, `boot_thrusters.json`, and client tooltip callback.
* **Phase 4: Mid-Air Double Jump & Forward Thrust** ✅ (`ecb2b70`)
  * Added `JumpInputTracker`, `ThrusterJumpPayload`, and `ThrusterJumpManager` with client prediction, server validation, fall-distance reset, particles, and sounds.
* **Git Hygiene & Modrinth Publishing** ✅ (`5bebbe6` + user commit/push)
  * Added `.gitignore` and untracked `.gradle/`, `run/`, and `.DS_Store` files.
  * Configured `com.modrinth.minotaur` `2.10.0` in `build.gradle` with `projectId = "gear-expansion"` and `uploadFile = tasks.named("jar").flatMap { it.archiveFile }`.
  * Added `README.md` with mod overview, CLI build/run commands, and Modrinth publishing instructions.
  * Submitted `0.1.0` to Modrinth (currently under review).

### `0.2.0` — Leaf, Mask of the Forest, Leaf Storm & Biome/Dimension Bonuses (Published)

* **New `Leaf` item (`gear_expansion:leaf`):** ✅
  * Registered in `ModItems`, added to the **Forest Wind and Thrusters** creative tab, translated as `"Leaf"` in `en_us.json`.
  * Added `items/leaf.json`, `models/item/leaf.json` (`minecraft:item/generated`), and `32×32` RGBA texture `textures/item/leaf.png`.
* **Crafting recipes:** ✅
  * `recipe/leaf.json`: 2×2 `minecraft:leaf_litter` → `1x gear_expansion:leaf` (works in inventory or crafting table).
  * `recipe/wind_of_the_forest.json`: pattern `" LL"` / `" LL"` / `"S  "` (4 `gear_expansion:leaf` in upper-right 2×2 + 1 `minecraft:stick` in bottom-left → `1x gear_expansion:wind_of_the_forest`).
* **Full naming cleanup & rename:** ✅
  * Renamed mod ID / namespace / archive base name / Gradle root project to `gear_expansion` and package to `com.example.gearexpansion`.
  * Renamed mod classes to `GearExpansionMod`, `GearExpansionClient`, and `WindOfTheForestItem`.
  * Renamed weapon display name & ID to `"Wind of the Forest"` (`wind_of_the_forest`) and creative tab display name to `"Forest Wind and Thrusters"` (`gear_expansion`).
  * Renamed all resource directories, asset/recipe filenames, identifiers, and docs. *(Note: breaks item compatibility with `0.1.0` saves.)*
* **New `Mask of the Forest` headgear (`gear_expansion:mask_of_the_forest`):** ✅
  * Registered in `ModItems` with copper helmet durability (`121`), copper helmet enchantability (`8`), `Leaf` anvil repair, zero protection, `Attributes.SCALE` modifier to `1.0` block tall, and custom `256×128` humanoid equipment layer texture (updated from the original `64×32` sprite to match the new `32×32` leaf-mask inventory icon).
  * Added `recipe/mask_of_the_forest.json` (`"LLL"` / `"L L"` of `gear_expansion:leaf`), `#minecraft:head_armor` tag addition (`replace: false`), item def/model, `32×32` icon, translation `"Mask of the Forest"`, and Creative tab entry.
* **New `Leaf Storm` two-handed battle axe (`gear_expansion:leaf_storm`):** ✅
  * Added `LeafStormItem`, `assets/gear_expansion/{items,models/item}/leaf_storm.json`, `en_us.json` translation, Creative tab entry, and `recipe/leaf_storm.json` (`"LLL"` / `"LSL"` / `" S "`).
  * Iron axe durability (`250`) and damage (`9.0` total), slightly slower attack speed (`-3.3F` / `0.7` attacks/s), `Leaf` repair item, small left-click knockback (`0.22` power, ~0.5 blocks), and no Knockback enchantment (added to `#minecraft:axes`, not `#minecraft:enchantable/melee_weapon`).
  * Right-click 360° spin attack (`3.5` radius, `2×` damage, radial Knockback 5, `100`-tick cooldown) with sweep/gust/leaf particles, sounds, and first-person spin animation.
  * Two-handed off-hand hiding (first- and third-person client mixins in `gear_expansion.client.mixins.json`) and `OFF_HAND` interaction blocking (`UseItemCallback`, `UseBlockCallback`, `UseEntityCallback`) even while on cooldown.
* **Forest-biome double damage & Nether thruster boost:** ✅
  * Added `LeafBiomeBonus` and `LeafBasedItem` so `Leaf`, `Mask of the Forest`, `Wind of the Forest`, and `Leaf Storm` (including spin attacks) deal `2×` damage in any `#minecraft:is_forest` biome.
  * Updated `ThrusterJumpManager` to apply a `1.5×` thrust multiplier in the Nether (`Level.NETHER`).
* **Version bump, verification & docs:** ✅
  * Bumped `mod_version=0.2.0` in `gradle.properties`.
  * Updated `README.md`, `PLAN.md`, and `AGENTS.md`.
  * Verified functionality in-game and rebuilt `build/libs/gear_expansion-0.2.0.jar`.

---

## 4. Next Steps & Backlog

- [ ] Bump `mod_version` before the next Modrinth publish (minor bump for new features/fixes, major bump for breaking changes).
- [ ] Optional polish ideas:
  * Consider crisp pixel-art cleanup for `wind_of_the_forest.png` and `leaf_storm.png` if desired.
  * Verify high-knockback-resistance mobs (Iron Golems / Ravagers), anvil-renamed/enchanted/trimmed boots, and multiplayer double-jump sync.
  * Add automated tests if logic grows more complex.
