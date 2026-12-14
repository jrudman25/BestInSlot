# Best In Slot

Best In Slot is a client-side item comparison mod for Minecraft **26.3 Fabric**, **1.21.1 NeoForge**, and **1.12.2 Forge**. Press **B** to browse registered melee weapons, armor, tools, and ranged weapons, then sort them by the relevant stats.

<img width="700" alt="BestInSlot mod screenshot" src="https://github.com/user-attachments/assets/72feeb3f-a688-47e3-8f0f-2ca595d9a7c6" />

## Download and install

Download **one** JAR for the Minecraft installation you use. Do not install multiple files together.

| Minecraft and loader | Download file | Install location |
| --- | --- | --- |
| 26.3 with Fabric Loader and Fabric API | `bestinslot-fabric-26.3-<version>.jar` | `.minecraft/mods` |
| 1.21.1 with NeoForge 21.1.219 or later 21.1.x | `bestinslot-neoforge-1.21.1-<version>.jar` | `.minecraft/mods` |
| 1.12.2 with Forge | `bestinslot-forge-1.12.2-<version>.jar` | `.minecraft/mods` |

The mod is client-side only. It does not need to be installed on a server.

### Loader compatibility

The loader version used to compile a mod is not necessarily the only version that can run it. This project distinguishes build targets from runtime compatibility:

- The Fabric JAR is built against Minecraft **26.3**, Fabric Loader **0.20.1**, and Fabric API **0.167.0+26.3**. Its metadata requires Java **25 or newer**, Fabric Loader **0.20.1 or newer**, Fabric API, and Fabric's `~26.3` Minecraft version range.
- The NeoForge JAR is built against **21.1.219**. Its metadata requires exactly Minecraft **1.21.1** and NeoForge **21.1.219 or newer**. Because NeoForge's first two version components identify the Minecraft version, that means 21.1.219 or later **21.1.x** releases in a valid Minecraft 1.21.1 installation.
- The Forge JAR is built against **14.23.5.2860**, but it declares only Minecraft **1.12.2** and no minimum Forge build. Therefore, 2860 is a build target, not an established exclusive or minimum runtime version.

A successful build checks compatibility with the development APIs, not runtime compatibility across loader releases. The repository does not currently record a smoke-tested loader matrix. Compatibility with a specific loader build is confirmed by launching the same release JAR on that loader and exercising the item browser. See the official [Fabric development versions](https://fabricmc.net/develop/), [Forge 1.12.2 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html), and [NeoForge versioning documentation](https://docs.neoforged.net/docs/1.21.1/gettingstarted/versioning/) for available releases and version schemes.

In-game, press **B** (configurable in Minecraft's Controls menu) to open the screen. Use the left and right category buttons, click a statistic to sort it, click the same statistic again to reverse the order, and hover an icon for its vanilla tooltip.

### Version notes

- 26.3 uses the unobfuscated Minecraft codebase and item components. Armor is detected through equippable components or armor attributes, tools through representative mining speed, and ranged weapons through ranged item classes or use animations.
- 1.21.1 supports modern ranged items such as bows, crossbows, and tridents, including modded items that expose the matching use animation.
- 1.12.2 lists bows and modded items that expose the bow use action; vanilla crossbows and tridents do not exist in that Minecraft version. It also enumerates distinct metadata and NBT-sensitive item variants instead of only each registry item's default metadata.
- All versions use attribute or behavior fallbacks for modded armor, weapons, and tools that do not extend the vanilla item classes available in their Minecraft version. Effective attribute values use vanilla operation grouping when additive and multiplicative modifiers are mixed.
- 1.12.2 does not offer knockback resistance as an armor sort because vanilla armor in that version does not provide the attribute.

## Build from source

The repository contains independent builds because the Minecraft versions require incompatible loaders, Gradle versions, and Java versions. Each `build` task also runs that distribution's JUnit regression tests.

```text
common/             Java-8-compatible category/sorting definitions, shared stat math, tests, and the shared mod icon
fabric-26.3/        Fabric 26.3-specific source, resources, and Gradle build
neoforge-1.21.1/    NeoForge 1.21.1-specific source and resources
forge-1.12.2/       Forge 1.12.2-specific source, resources, and Gradle build
```

### Fabric 26.3

Requires Java 25. Fabric Loom 1.19.6 runs on Java 25 or newer, so Java 25 is needed both to run Gradle and to compile the mod. On Windows, the wrapper prefers `JAVA25_HOME` and falls back to `JAVA_HOME` or the Java installation on `PATH`.

```powershell
cd fabric-26.3
.\gradlew.bat build
```

Output: `fabric-26.3/build/libs/bestinslot-fabric-26.3-<version>.jar`

### NeoForge 1.21.1

Requires Java 21. On Windows, the wrapper prefers `JAVA21_HOME` and falls back to `JAVA_HOME` or the Java installation on `PATH`.

```powershell
.\gradlew.bat build
```

Output: `build/libs/bestinslot-neoforge-1.21.1-<version>.jar`

### Forge 1.12.2

Requires Java 8. On Windows, the legacy wrapper prefers `JAVA8_HOME` and falls back to `JAVA_HOME` or the Java installation on `PATH`. Setting `JAVA25_HOME`, `JAVA21_HOME`, and `JAVA8_HOME` once lets all builds run without manually switching Java versions.

```powershell
cd forge-1.12.2
.\gradlew.bat build
```

Output: `forge-1.12.2/build/libs/bestinslot-forge-1.12.2-<version>.jar`

## Release process

GitHub Actions builds all three JARs on pushes, pull requests, and manual workflow runs. To publish a release, first make sure `mod_version` is the same in all three `gradle.properties` files and that the intended changes are pushed. Then create and push a matching tag:

```powershell
git tag vX.Y.Z
git push origin vX.Y.Z
```

The tagged commit must contain this workflow for release automation to run. For a tag such as `v0.3.0`, the workflow verifies that every `mod_version` is `0.3.0`, builds the NeoForge, Fabric, and Forge JARs, and creates or updates the corresponding GitHub release with those three files attached. Release notes list commit subjects since the previous tag, link to the full changelog, and are refreshed when an existing release is updated.

## License

[MIT](LICENSE)
