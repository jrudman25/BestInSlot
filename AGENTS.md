# AGENTS — BestInSlot

## Identity
- **Type**: Client-side Minecraft mod
- **Mod ID**: `bestinslot`
- **Package**: `com.bestinslot`
- **Loader build targets**: Fabric Loader 0.20.1 with Fabric API 0.167.0+26.3 (Minecraft 26.3), NeoForge 21.1.219 (Minecraft 1.21.1), and Forge 14.23.5.2860 (Minecraft 1.12.2)
- **Runtime declarations**: Fabric Loader 0.20.1 or newer, Fabric API, Java 25 or newer, and Fabric's `~26.3` Minecraft range; NeoForge 21.1.219 or later 21.1.x with exactly Minecraft 1.21.1; legacy build declares exactly Minecraft 1.12.2 with no Forge minimum
- **Compatibility evidence**: Build targets are not a runtime-tested loader matrix; verify loader releases by launching the same release JAR and exercising the item browser
- **Java**: 25 (Fabric compilation and Gradle runtime), 21 (NeoForge compilation), 8 (Forge 1.12.2 compilation)
- **Build**: Gradle 9.8.2/Fabric Loom 1.19.6 for 26.3; Gradle 8.14/NeoGradle 7.1.25 for 1.21.1; Gradle 4.10.3/ForgeGradle 3.0.197 for 1.12.2

## Build Commands
- `cd fabric-26.3; .\gradlew.bat build` — builds the 26.3 Fabric JAR at `fabric-26.3/build/libs/bestinslot-fabric-26.3-{version}.jar` (requires Java 25)
- `.\gradlew.bat build` — builds the 1.21.1 NeoForge JAR at `build/libs/bestinslot-neoforge-1.21.1-{version}.jar`
- `cd forge-1.12.2; .\gradlew.bat build` — builds the 1.12.2 Forge JAR (requires Java 8)
- `.\gradlew.bat test`, `cd fabric-26.3; .\gradlew.bat test`, and `cd forge-1.12.2; .\gradlew.bat test` run the NeoForge, Fabric, and Forge JUnit suites; `build` also runs these tests
- `.\gradlew.bat runClient` — launches the 1.21.1 NeoForge development client
- `cd fabric-26.3; .\gradlew.bat runClient` — launches the 26.3 Fabric development client
- On Windows, the Fabric wrapper prefers `JAVA25_HOME`, the root wrapper prefers `JAVA21_HOME`, and the legacy wrapper prefers `JAVA8_HOME`; all fall back to `JAVA_HOME` or `PATH`
- Fabric Loom 1.19.6 itself requires a Java 25 or newer Gradle runtime, so a Java 25 toolchain alone is not sufficient when Gradle is started with Java 21
- Versions are set by `mod_version` in each build's `gradle.properties`; the Forge 1.12.2 build generates its Java version constant from that property
- Changing `gradle.properties` invalidates the configuration cache and can make the next root build take several minutes; Java-only changes are usually much faster

## CI and Release Automation
- `.github/workflows/build.yml` builds NeoForge, Fabric, and Forge artifacts on every branch/tag push, pull request, and manual workflow run. It uses Java 21, 25, and 8 respectively.
- The Fabric artifact upload excludes `*-sources.jar`; the release job recursively collects the three runtime JARs and fails unless exactly three are present.
- The release job runs only for pushed tags matching `refs/tags/v*`. It verifies that the tag version after stripping `v` equals `mod_version` in all three `gradle.properties` files.
- Releases use the preinstalled GitHub CLI with job-scoped `contents: write` permission. The release checkout uses `fetch-depth: 0`; notes are written to `release-notes.md` from non-merge commit subjects since the nearest prior tag reachable from `HEAD^`, falling back to full history when no prior tag exists, plus a full-changelog link.
- Missing releases are created with `--notes-file` and `--verify-tag`; existing releases have assets re-uploaded with `--clobber`, notes refreshed from the same file, and drafts published so reruns can recover from partial release creation.
- Intended release flow: update all three `mod_version` values together, push the target commit, then run `git tag vX.Y.Z` and `git push origin vX.Y.Z`.

## Source Map
```
.github/workflows/build.yml                 — Builds all distributions and creates tag-triggered GitHub releases

common/src/main/java/com/bestinslot/client/query/
├── AttributeCalculator.java                 — Shared Java-8-compatible operation-grouped attribute math
├── ItemCategory.java                        — Shared Java-8-compatible category enum
├── SortCriteria.java                        — Shared Java-8-compatible sort enum
└── StatFormatter.java                       — Shared durability/stat display formatting

common/src/test/java/com/bestinslot/client/query/
└── *Test.java                               — Shared pure-Java arithmetic, category, and formatting tests

common/src/main/resources/assets/bestinslot/
└── icon.png                                 — Shared 512×512 pixel-art mod icon

fabric-26.3/src/main/java/com/bestinslot/
├── BestInSlotClient.java                    — Fabric ClientModInitializer entrypoint
└── client/
    ├── ClientEvents.java                    — Fabric key mapping and client tick handler opens BestInSlotScreen
    ├── gui/
    │   └── BestInSlotScreen.java            — 26.3 Screen subclass using GuiGraphicsExtractor.extractRenderState
    └── query/
        ├── ItemQueryProvider.java           — Interface: query(ItemCategory, SortCriteria, boolean ascending) → List<CategorizedItem>
        ├── AttributeQueryProvider.java      — Scans BuiltInRegistries.ITEM, reads item components and attributes
        └── CategorizedItem.java             — Record: (ItemStack stack, Map<SortCriteria, Double> stats)

fabric-26.3/src/main/resources/
├── fabric.mod.json                          — Fabric metadata, client environment, dependencies, icon reference
└── assets/bestinslot/lang/en_us.json        — Translation keys: screen.bestinslot.title, key.bestinslot.open, key.category.bestinslot.bestinslot

neoforge-1.21.1/src/main/java/com/bestinslot/
├── BestInSlot.java                          — @Mod entrypoint, registers client events via FMLEnvironment dist check
└── client/
    ├── ClientEvents.java                    — Keybind (GLFW_KEY_B), client tick handler opens BestInSlotScreen
    ├── gui/
    │   └── BestInSlotScreen.java            — Screen subclass: category selector, sort buttons, scrollable item list, tooltips
    └── query/
        ├── ItemQueryProvider.java           — Interface: query(ItemCategory, SortCriteria, boolean ascending) → List<CategorizedItem>
        ├── AttributeQueryProvider.java      — Scans BuiltInRegistries.ITEM, classifies by attribute modifiers
        └── CategorizedItem.java             — Record: (ItemStack stack, Map<SortCriteria, Double> stats)

neoforge-1.21.1/src/main/resources/
├── META-INF/neoforge.mods.toml             — Mod metadata, dependencies (CLIENT side only), logoFile/logoBlur
└── assets/bestinslot/lang/en_us.json        — Translation keys: screen.bestinslot.title, key.bestinslot.open, key.categories.bestinslot

forge-1.12.2/src/main/java/com/bestinslot/
├── BestInSlot.java                          — Legacy @Mod entrypoint and sided proxy
├── CommonProxy.java                         — Server-safe proxy
└── client/                                  — Java-8 `GuiScreen`, keybind, and legacy attribute implementation

forge-1.12.2/src/main/resources/
├── mcmod.info                               — Legacy Forge metadata and logoFile reference
└── assets/bestinslot/lang/en_us.lang        — Legacy translation keys
```

## Architecture

### Data Flow
1. User presses keybind → loader-specific client tick handler → opens `BestInSlotScreen`
2. Screen calls `ItemQueryProvider.query(category, sort, ascending)`
3. `AttributeQueryProvider` iterates `BuiltInRegistries.ITEM` in the modern implementations or `ForgeRegistries.ITEMS` in 1.12.2; modern versions use each item's default `ItemStack`, while 1.12.2 enumerates and deduplicates creative subitem metadata/NBT variants
4. Items are classified by category, stats extracted into `CategorizedItem` records, sorted, and returned
5. Screen renders a previous/current/next category selector, sort buttons, scrollable item list with icons/names/stats, and vanilla tooltips on hover

### Shared Mod Icon
- `common/src/main/resources` is added as a resource source in all three builds so the same icon is packaged into every JAR.
- Fabric references `assets/bestinslot/icon.png` with `icon`; NeoForge uses `logoFile` plus `logoBlur=false`; Forge 1.12.2 uses `logoFile`.
- The icon is a 512×512 power-of-two PNG using nearest-neighbor-scaled pixel art; the larger canvas also makes it suitable for external mod-listing pages.

### Classification Logic
| Category | Detection | Stats Extracted |
|---|---|---|
| MELEE_WEAPONS | Has ATTACK_DAMAGE attribute modifier in MAINHAND slot | DPS=effective damage × effective speed, ATTACK_DAMAGE, ATTACK_SPEED, DURABILITY |
| HELMET/CHESTPLATE/LEGGINGS/BOOTS | 26.3: EQUIPPABLE component slot; 1.21.1/1.12.2: vanilla armor class; all versions also use armor attribute fallback | ARMOR, ARMOR_TOUGHNESS, DURABILITY; modern GUIs also offer KNOCKBACK_RESISTANCE |
| PICKAXE/AXE/SHOVEL/HOE | 26.3: `getDestroySpeed` on representative block because specialized tool classes were removed; 1.21.1/1.12.2: vanilla tool subclass plus the same fallback | MINING_SPEED, ATTACK_DAMAGE, DURABILITY |
| RANGED_WEAPONS | 26.3/1.21.1: vanilla ranged class or bow/crossbow/trident use animation; 1.12.2: `ItemBow` or bow use action | DURABILITY |

Representative blocks are stone for pickaxes, oak logs for axes, dirt for shovels, and hay bales for hoes. In modern versions these belong to distinct vanilla `mineable` tags.

### Key Constants
- `BASE_ATTACK_DAMAGE = 1.0` (player base)
- `BASE_ATTACK_SPEED = 4.0` (player base)
- Items with `getMaxDamage() == 0` are treated as non-damageable → durability stored as `Double.MAX_VALUE`, displayed as `∞`

### Fabric 26.3 Notes
- Minecraft 26.1 and newer ship unobfuscated; there is no Yarn mappings dependency. Fabric projects use plugin id `net.fabricmc.fabric-loom` rather than the remapping plugin used for older versions.
- `ResourceLocation` is named `Identifier` in 26.3.
- `GuiGraphics` rendering was replaced by `GuiGraphicsExtractor` and `Screen.extractRenderState`; tooltips are queued with `setTooltipForNextFrame`.
- Text colors passed to `GuiGraphicsExtractor.text` must include a nonzero alpha byte (for example `0xFFFFFFFF`, not `0xFFFFFF`); zero-alpha colors are skipped.
- Key categories are `KeyMapping.Category` objects. The mod registers `bestinslot:bestinslot`; the translation key is `key.category.bestinslot.bestinslot`.
- Fabric API's key mapping package is `net.fabricmc.fabric.api.client.keymapping.v1` in this version.
- Item attributes are read with `stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)`; armor uses `DataComponents.EQUIPPABLE`.
- Do not use `ItemAttributeModifiers.compute` for displayed effective stats in 26.3; it applies component entries in list order rather than vanilla operation groups. Adapt entries into `AttributeCalculator` and then sanitize with the target attribute.
- Vanilla spears are melee/kinetic weapons in 26.3, so `ItemUseAnimation.SPEAR` is intentionally not a ranged fallback. `TRIDENT` is the trident/ranged animation.

### Testing
- All three builds compile `common/src/test/java` plus loader-specific tests and use JUnit 4. Full builds run the tests.
- NeoForge tests use NeoGradle's `junit` run support plus `neogradle.subsystems.conventions.runs.reuse-default-test-task=true` so the standard `test` task has the Minecraft runtime classpath.
- Modern bare bootstraps do not load datapack block tags. NeoForge tests bind the representative `mineable` tags needed for tool-speed behavior before querying.
- In Minecraft 26.3, ordinary plain unit tests cannot construct normal `ItemStack` instances without reproducing datapack/server-resource initialization because registry entry components are bound during that reload. Fabric unit tests should use component-free seams such as direct `ItemAttributeModifiers`; use a game test or runtime smoke test for stack-dependent behavior.
- Forge 1.12.2 registry tests use `net.minecraft.init.Bootstrap.register()`; modern registry tests use `net.minecraft.server.Bootstrap.bootStrap()`. Fabric 26.3 also needs `SharedConstants.tryDetectVersion()` before bootstrap.
- Test or client logging can create `logs/` directories in build roots; they are generated runtime output and ignored by git.

### Extensibility
`ItemQueryProvider` is an interface designed for future alternative backends. Planned: `AiQueryProvider` for natural-language item queries via external LLM API. The interface accepts category+sort, returns `List<CategorizedItem>` — no GUI coupling.

## Constraints
- Pure client-side: no custom items, no packets, no server dependency
- GUI is a raw `Screen` subclass, not a container — no inventory interaction
- `buildWidgets()` is a private method (not an override of `Screen.rebuildWidgets`) so the framework's resize flow (`rebuildWidgets` → `init`) works correctly
- `@EventBusSubscriber` on the NeoForge `ClientEvents` handles NeoForge game bus events; mod bus events registered via `IEventBus.addListener` in constructor to avoid deprecated `bus=MOD` annotation
- Do not add CI jobs or change CI configuration without explicit user instruction
