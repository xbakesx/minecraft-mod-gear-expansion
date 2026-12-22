# Playbook: Korok Leaf & Netherwart Thrusters (Fabric `0.170.0+26.4.1`)

This playbook is structured for **Antigravity (`agy`)** to implement a playable Minecraft Java Edition Fabric mod targeting **Fabric API `0.170.0+26.4.1`** with **OpenJDK 21.0.2**. Every phase produces a buildable, launchable mod so you can verify behavior early and iterate safely.

> **Important API & Runtime Note (Verify in Loom First):** Minecraft's `26.x` versioning / Fabric `0.170.0+26.4.1` introduces modern component/item-definition conventions and Mojang/Yarn mapping shifts compared to 1.21.x. Treat the exact class/package names below as *target patterns*—Antigravity should verify exact mappings against the downloaded Loom/Fabric API sources during Phase 1 before writing final imports. Also note: in vanilla Minecraft, combat knockback is non-linear/scaled by resistance and attributes, so "knockback 10" may need a custom knockback impulse or attribute modifier tuning in Phase 2 to feel like a true Korok Leaf launch rather than getting clamped.

---

## 1. Technical Plan

### Architecture Overview
* **Mod ID / Namespace:** `korok_thrusters` (adjust as needed)
* **Java / Toolchain:** OpenJDK `21.0.2`, Gradle wrapper from Fabric MDK (`fabric-loom`).
* **Side Split:**
  * **Common / Server (`main`):** Item/component registration, `DataComponentType` (or custom component) for thruster state, `CraftingRecipe` / custom dynamic recipe serializer for `"<Boot Name> with Netherwart Thrusters"`, server-authoritative double-jump validation, fall-damage mitigation, and custom Korok Leaf knockback handling.
  * **Client (`client`):** Item models/textures (`korok_leaf`, `netherwart_thrusters`), jump-key edge-trigger detection (detecting release-then-press in mid-air), C2S network packet (`ThrusterJumpPayload`), client-side velocity prediction for responsive feel, and particles/sound.

### Key Design Decisions
1. **Dynamic Boot Crafting ("any kind of boot")**
   * **Problem:** Standard static JSON recipes cannot easily preserve arbitrary modded/vanilla boot items *and* dynamically append `" with Netherwart Thrusters"` to their display name across all registries.
   * **Solution:** Implement a **custom `RecipeSerializer` / `CraftingRecipe`** (or Fabric recipe hook) matching `#minecraft:foot_armor` (or `ItemStack` armor slot check for boots) + 1 `netherwart_thrusters`.
   * **Output:** Clones the input boot `ItemStack` (preserving enchantments, durability, trim, and components), attaches a `has_netherwart_thrusters` data component, and sets/appends the custom name (`<Original Name> with Netherwart Thrusters`).
2. **Korok Leaf Combat (4 Damage + Knockback 10)**
   * **Problem:** Base attack damage and vanilla knockback scaling can behave unexpectedly if only set via static JSON/attributes.
   * **Solution:** Set base attack damage to `4.0` via item attributes (or `ToolMaterial`/attribute component) and hook hit/attack events (or override post-hit) to apply a deterministic horizontal + slight upward knockback impulse equivalent to level 10 when vanilla knockback is clamped.
3. **Netherwart Thrusters Double Jump**
   * **Problem:** Holding Space from the ground shouldn't immediately consume the mid-air jump; server must prevent infinite air-jumping.
   * **Solution:** Track per-player transient state (not persisted to disk):
     * `hasReleasedJumpSinceTakeoff`
     * `airJumpsRemaining` (reset to `1` on ground/water/ladder/elytra landing)
   * **Trigger:** On client, when wearing boots with the thruster component and `airJumpsRemaining > 0`, send a C2S packet on fresh mid-air jump press; apply upward lift + forward horizontal impulse along look/movement vector; spawn particles/sound. Server validates equipped boots, cooldown/charge, and applies velocity + resets fall distance (or reduces it) to prevent lethal self-fall damage.

### Asset Plan (Korok Leaf Icon)
* Convert the attached Korok Leaf image into a clean pixel-art / crisp 32x32 or 16x16 PNG (`assets/korok_thrusters/textures/item/korok_leaf.png`) with transparent background, preserving the serrated dark/olive-green leaf silhouette and angled stem.
* Create a placeholder `netherwart_thrusters.png` texture in Phase 1, then refine in Phase 3.

---

## 2. Project Layout (Target)

```text
├── build.gradle
├── gradle.properties
├── src/
│   ├── main/
│   │   ├── java/com/example/korokthrusters/
│   │   │   ├── KorokThrustersMod.java
│   │   │   ├── registry/ModItems.java
│   │   │   ├── registry/ModComponents.java
│   │   │   ├── recipe/ThrusterBootRecipe.java
│   │   │   ├── combat/KorokLeafEvents.java
│   │   │   ├── movement/ThrusterJumpManager.java
│   │   │   └── network/ThrusterJumpPayload.java
│   │   └── resources/
│   │       ├── fabric.mod.json
│   │       ├── assets/korok_thrusters/
│   │       │   ├── lang/en_us.json
│   │       │   ├── models/item/
│   │       │   └── textures/item/
│   │       └── data/korok_thrusters/
│   │           └── recipe/
│   │               ├── netherwart_thrusters.json
│   │               └── boot_thrusters.json
│   └── client/
│       └── java/com/example/korokthrusters/client/
│           ├── KorokThrustersClient.java
│           └── input/JumpInputTracker.java
```

---

## 3. Phased Release Plan (Playable After Every Phase)

### Phase 1: Skeleton, Toolchain & Item Registration (Playable)
* **Goal:** Configure Gradle/Loom for Fabric `0.170.0+26.4.1` on Java 21, register `korok_leaf` and `netherwart_thrusters`, add them to a Creative tab, and launch the client.
* **Antigravity Tasks:**
  1. Verify `JAVA_HOME` points to OpenJDK `21.0.2` and run `./gradlew --version`.
  2. Configure `gradle.properties` and `build.gradle` for `0.170.0+26.4.1` and inspect Fabric API sources for current `Item` / `DataComponent` / `Networking` signatures.
  3. Register `korok_leaf` (with initial icon from the attached image) and `netherwart_thrusters` (inert item).
  4. Add `en_us.json` translations and item model definitions.
* **Playable Verification:** Launch client via `./gradlew runClient`, open Creative Inventory, confirm both items render with names and icons without missing-texture boxes.

### Phase 2: Korok Leaf Combat Tuning (Playable)
* **Goal:** Make Korok Leaf deal **4 damage** and deliver **knockback 10** feel in survival/testing worlds.
* **Antigravity Tasks:**
  1. Configure attack damage attribute (`4.0`) on `korok_leaf`.
  2. Implement knockback-10 handling (attribute + post-hit velocity impulse fallback so mobs/players visibly launch).
  3. Add optional leaf/wind particle burst on hit.
* **Playable Verification:** Spawn test mobs/dummies in-game; verify 4-damage hits and extreme knockback behavior (and tune impulse multiplier if vanilla clamping softens it).

### Phase 3: Netherwart Thrusters Crafting & Boot Naming (Playable)
* **Goal:** Enable crafting Netherwart Thrusters and fusing them with any boot into `"<Boot Name> with Netherwart Thrusters"`.
* **Antigravity Tasks:**
  1. Add shaped recipe `data/korok_thrusters/recipe/netherwart_thrusters.json`: two `minecraft:nether_wart` side-by-side (`["NN"]` or 2-slot horizontal pattern) -> `1x korok_thrusters:netherwart_thrusters`.
  2. Implement `ThrusterBootRecipe` matching any boot item + `1x netherwart_thrusters`, preserving NBT/components/enchantments, attaching the thruster data component, and setting the display name to `<Original Name> with Netherwart Thrusters`.
  3. Register recipe & serializer in `KorokThrustersMod`.
* **Playable Verification:** Craft Netherwart Thrusters from two nether wart on a crafting table; combine with Leather, Iron, Diamond, Netherite, and at least one modded boot (if testing modpack compatibility); confirm name, enchants, and durability carry over.

### Phase 4: Mid-Air Double Jump & Forward Thrust (Playable + Release Polish)
* **Goal:** Enable mid-air second jump + forward push on thruster-equipped boots, synced cleanly between client and server.
* **Antigravity Tasks:**
  1. Implement `JumpInputTracker` (client) to detect fresh jump press after leaving ground/releasing jump.
  2. Implement `ThrusterJumpPayload` (C2S) and server-side `ThrusterJumpManager` checking equipped boots for the thruster component, charge reset on landing, vertical lift, forward thrust, fall-damage reduction, particles, and sound.
  3. Polish Korok Leaf icon asset (`korok_leaf.png`) and run `./gradlew build` to produce the distributable JAR.
* **Playable Verification:** Equip any thruster boots, jump off a ledge, press jump mid-air once -> confirm second jump + forward boost + recharge on landing + no duplicate/infinite air jumps in multiplayer/integrated server.

---

## 4. Antigravity Execution Checklist & Guardrails
* **No blind copy-paste imports:** Always check Fabric API `0.170.0+26.4.1` decompiled/source classes first (especially `Item.Settings`, `DataComponentType`, `PayloadTypeRegistry`, and recipe codecs).
* **Edge cases to test explicitly:**
  * Crafting thruster boots with **named** or **enchanted** boots (must append `" with Netherwart Thrusters"`, not wipe data).
  * Stacking/re-crafting already-thrusted boots (prevent `"with Netherwart Thrusters with Netherwart Thrusters"`).
  * Holding Space continuously off a cliff vs. releasing and pressing again.
  * Knockback 10 against high-knockback-resistance mobs (e.g., Iron Golems / Ravagers).
