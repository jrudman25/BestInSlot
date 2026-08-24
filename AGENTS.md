# AGENTS — BestInSlot

## Identity
- **Type**: Client-side Minecraft mod
- **Mod ID**: `bestinslot`
- **Package**: `com.bestinslot`
- **Loader build targets**: NeoForge 21.1.219 (Minecraft 1.21.1) and Forge 14.23.5.2860 (Minecraft 1.12.2)
- **Runtime declarations**: NeoForge 21.1.219 or later 21.1.x with exactly Minecraft 1.21.1; legacy build declares exactly Minecraft 1.12.2 with no Forge minimum
- **Compatibility evidence**: Build targets are not a runtime-tested loader matrix; verify other loader releases by launching the same release JAR and exercising the item browser
- **Java**: 21 (NeoForge compilation), 8 (Forge 1.12.2 compilation)
- **Build**: Gradle 8.14/NeoGradle 7.1.25 for 1.21.1; Gradle 4.10.3/ForgeGradle 3.0.197 for 1.12.2

## Build Commands
- `.\gradlew.bat build` — builds the 1.21.1 NeoForge JAR at `build/libs/bestinslot-neoforge-1.21.1-{version}.jar`
- `cd forge-1.12.2; .\gradlew.bat build` — builds the 1.12.2 Forge JAR (run with Java 8)
- `.\gradlew.bat runClient` — launches the 1.21.1 NeoForge development client
- On Windows, the root wrapper prefers `JAVA21_HOME` and the legacy wrapper prefers `JAVA8_HOME`; both fall back to `JAVA_HOME` or `PATH`
- Versions are set by `mod_version` in each build's `gradle.properties`; the Forge 1.12.2 build generates its Java version constant from that property
- Changing `gradle.properties` invalidates config cache (~9min rebuild); Java-only changes rebuild in ~5-15s

## Source Map
```
common/src/main/java/com/bestinslot/client/query/
├── ItemCategory.java                        — Shared Java-8-compatible category enum
└── SortCriteria.java                        — Shared Java-8-compatible sort enum

neoforge-1.21.1/src/main/java/com/bestinslot/
├── BestInSlot.java                          — @Mod entrypoint, registers client events via FMLEnvironment dist check
└── client/
    ├── ClientEvents.java                    — Keybind (GLFW_KEY_B), client tick handler opens BestInSlotScreen
    ├── gui/
    │   └── BestInSlotScreen.java            — Screen subclass: category selector, sort buttons, scrollable item list, tooltips
    └── query/
        ├── ItemQueryProvider.java           — Interface: query(ItemCategory, SortCriteria, boolean ascending) → List<CategorizedItem>
        ├── AttributeQueryProvider.java      — Scans BuiltInRegistries.ITEM, classifies by attribute modifiers
        ├── ItemCategory.java                — Enum: MELEE_WEAPONS, HELMET, CHESTPLATE, LEGGINGS, BOOTS, PICKAXE, SHOVEL, HOE, RANGED_WEAPONS
        ├── SortCriteria.java                — Enum: DPS, ATTACK_DAMAGE, ATTACK_SPEED, ARMOR, ARMOR_TOUGHNESS, KNOCKBACK_RESISTANCE, DURABILITY, MINING_SPEED
        └── CategorizedItem.java             — Record: (ItemStack stack, Map<SortCriteria, Double> stats)

neoforge-1.21.1/src/main/resources/
├── META-INF/neoforge.mods.toml             — Mod metadata, dependencies (CLIENT side only)
└── assets/bestinslot/lang/en_us.json        — Translation keys: screen.bestinslot.title, key.bestinslot.open, key.categories.bestinslot

forge-1.12.2/src/main/java/com/bestinslot/
├── BestInSlot.java                          — Legacy @Mod entrypoint and sided proxy
├── CommonProxy.java                         — Server-safe proxy
└── client/                                  — Java-8 `GuiScreen`, keybind, and legacy attribute implementation

forge-1.12.2/src/main/resources/
├── mcmod.info                               — Legacy Forge metadata
└── assets/bestinslot/lang/en_us.lang        — Legacy translation keys
```

## Architecture

### Data Flow
1. User presses keybind → `ClientEvents.onClientTick` → opens `BestInSlotScreen`
2. Screen calls `ItemQueryProvider.query(category, sort, ascending)`
3. `AttributeQueryProvider` iterates `BuiltInRegistries.ITEM`, creates default `ItemStack` per item, reads `ItemAttributeModifiers`
4. Items classified by category, stats extracted into `CategorizedItem` records, sorted, returned
5. Screen renders: previous/current/next category selector, sort buttons, scrollable item list with icons/names/stats, vanilla tooltips on hover

### Classification Logic
| Category | Detection | Stats Extracted |
|---|---|---|
| MELEE_WEAPONS | Has ATTACK_DAMAGE attribute modifier in MAINHAND slot | DPS=(baseDmg+1)*speed, ATTACK_DAMAGE, ATTACK_SPEED, DURABILITY |
| HELMET/CHESTPLATE/LEGGINGS/BOOTS | Vanilla armor class + matching slot, fallback: armor attribute modifiers for the slot | ARMOR, ARMOR_TOUGHNESS, DURABILITY; NeoForge also offers KNOCKBACK_RESISTANCE |
| PICKAXE/SHOVEL/HOE | Vanilla tool subclass, fallback: getDestroySpeed on representative block | MINING_SPEED, ATTACK_DAMAGE, DURABILITY |
| RANGED_WEAPONS | Vanilla ranged class, fallback: bow/ranged use action or animation | DURABILITY |

### Key Constants
- `BASE_ATTACK_DAMAGE = 1.0` (player base)
- `BASE_ATTACK_SPEED = 4.0` (player base)
- Items with `getMaxDamage() == 0` (energy/mana-based) → durability stored as `Double.MAX_VALUE`, displayed as `∞`

### Extensibility
`ItemQueryProvider` is an interface designed for future alternative backends. Planned: `AiQueryProvider` for natural-language item queries via external LLM API. The interface accepts category+sort, returns `List<CategorizedItem>` — no GUI coupling.

## Constraints
- Pure client-side: no custom items, no packets, no server dependency
- GUI is a raw `Screen` subclass, not a container — no inventory interaction
- `buildWidgets()` is a private method (not an override of `Screen.rebuildWidgets`) so the framework's resize flow (`rebuildWidgets` → `init`) works correctly
- `@EventBusSubscriber` on `ClientEvents` handles NeoForge game bus events; mod bus events registered via `IEventBus.addListener` in constructor to avoid deprecated `bus=MOD` annotation
