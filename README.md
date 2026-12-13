# CPvP Macros 3.7 — Deobfuscated Source

Decompiled and fully deobfuscated source for the Fabric client mod **CPvP Macros 3.7**
(`cpvp-macros-3.7-1.21.11.jar`, mod id `legitcrystalmacro`, author `priyme`).

- **Original Modrinth page:** https://modrinth.com/mod/cpvp-macros

**Honestly?** A lot of this client is straight-up AI slop—bloated helper classes, dead/unused macro stubs left in the jar, over-engineered UI boilerplate, and questionable code structure throughout. **That said, it actually has some genuinely good modules** if you dig through it, especially for Crystal PvP and modern 1.21 mace/spear metas.

## Notable Modules & Features

- **Crystal & Anchor PvP:** Crystal Macro, Crystal Tweaks, Anchor Macro, Double Anchor, Safe Anchor (with damage calc & self-damage checks)
- **Mace & Wind Charge:** Auto Mace, Mace Swap (Breach/Density scoring), Breach Swap, Stun Slam, Perfect Wind Charge, Wind Charge Hit
- **Shield & Combat:** Shield Breaker, Shield Popper, TriggerBot, Aim Assist, Sprint Reset, Jump Reset, Lunge / Spear Lunge / Spear Reach
- **Utility & Survival:** Hover Totem, Hover Potion, Auto Pot, Key Pearl, Pearl Catch, Cobweb / Pressure Web, Fast XP, Speed Bridge, No Slow, No Interact, Panic Disconnect, Name Protect, Trajectory Predictor & Renderer
- **Extras:** Modern ClickGUI with profiles, presets, search, and ModMenu integration

## Requirements

- **JDK 21**
- Internet access on the first build (Fabric Loom downloads Minecraft, Yarn mappings,
  and Fabric API)

The Gradle wrapper (`gradlew` / `gradlew.bat`) is included, so no system Gradle
installation is required.

## Build

On Windows:
```powershell
.\gradlew.bat build
```

On Linux / macOS:
```bash
./gradlew build
```

Output:
- `build/libs/cpvp-macros-3.7.jar` — the remapped, runnable mod
- `build/libs/cpvp-macros-3.7-sources.jar` — source jar

## Run the Development Client

```powershell
.\gradlew.bat runClient
```

Fabric API is required at runtime. ModMenu is optional; the integration entrypoint
is compiled against ModMenu `17.1.0-beta.2` and is only loaded when ModMenu is
installed.

## Toolchain

| Component | Version |
| --- | --- |
| Minecraft | 1.21.11 |
| Fabric Loader | 0.18.4 |
| Fabric API | 0.141.7+1.21.11 |
| Yarn mappings | 1.21.11+build.6 |
| Fabric Loom | 1.17.21 |
| Gradle | 9.6.0 |
| Java | 21 |

## How the Source Was Recovered

1. Minecraft 1.21.11 was remapped official → intermediary → Yarn (named).
2. The mod jar was remapped from intermediary to Yarn names for Minecraft
   references, and its obfuscated packages and classes were renamed into meaningful
   packages (`macro`, `feature`, `combat`, `ui`, `gui.modern`, `util`, `config`, `mixin`).
3. All obfuscated fields and methods (1,674+ members) were given semantic names at
   the bytecode level via Tiny mappings and `tiny-remapper`, preserving override
   chains, enum constants, and Java record components/accessors.
4. The remapped jar was decompiled with Vineflower 1.11.1 and repaired for
   decompiler generic/lambda artifacts.
5. Mixin annotation targets and accessors were rewritten from intermediary to Yarn
   names so Loom's static mixin remapping converts them back to intermediary in
   the built jar.

## Layout

```text
src/main/java/dev/priyme/legitcrystalmacro/
  LegitCrystalMacroClient.java   mod initializer, keybind, tick loop
  macro/                         macro implementations and manager
  feature/                       mace / wind charge / breach helpers
  combat/                        combat and placement helpers
  util/                          inventory, rotation, integrity, updates
  ui/                            screen framework and profiles UI
  gui/modern/                    modern click GUI and renderer
  config/                        config model, profiles, persistence
  mixin/                         client mixins
src/main/resources/
  fabric.mod.json
  legitcrystalmacro.mixins.json
  assets/legitcrystalmacro/      textures, fonts, lang, presets
```

## Notes

- `fabric.mod.json` in the original jar declared two nested FastStats jars that
  were not present and are not referenced by the code; the `jars` block was
  removed.
- `MacroConfig` persists JSON in the game config directory and is signed with the
  mod's HMAC integrity check (`util/IntegrityUtil`). Config field names were left
  untouched so existing configs remain loadable.
- The original project was a Stonecutter multi-version build. This project targets
  only `1.21.11`, matching the jar that was decompiled.
- The source is a decompilation of a third-party, all-rights-reserved mod and is
  provided for study, interoperability, and personal use.
