# Best In Slot

Best In Slot is a client-side item comparison mod for Minecraft **1.12.2 Forge** and **1.21.1 NeoForge**. Press **B** to browse registered melee weapons, armor, tools, and ranged weapons, then sort them by the relevant stats.

## Download and install

Download **one** JAR for the Minecraft installation you use. Do not install both files together.

| Minecraft and loader | Download file | Install location |
| --- | --- | --- |
| 1.21.1 with NeoForge 21.1.219 or later 21.1.x | `bestinslot-neoforge-1.21.1-<version>.jar` | `.minecraft/mods` |
| 1.12.2 with Forge | `bestinslot-forge-1.12.2-<version>.jar` | `.minecraft/mods` |

The mod is client-side only. It does not need to be installed on a server.

### Loader compatibility

The loader version used to compile a mod is not necessarily the only version that can run it. This project distinguishes build targets from runtime compatibility:

- The NeoForge JAR is built against **21.1.219**. Its metadata requires exactly Minecraft **1.21.1** and NeoForge **21.1.219 or newer**. Because NeoForge's first two version components identify the Minecraft version, that means 21.1.219 or later **21.1.x** releases in a valid Minecraft 1.21.1 installation.
- The Forge JAR is built against **14.23.5.2860**, but it declares only Minecraft **1.12.2** and no minimum Forge build. Therefore, 2860 is a build target, not an established exclusive or minimum runtime version.

A successful build checks compatibility with the development APIs, not runtime compatibility across loader releases. The repository does not currently record a smoke-tested loader matrix. Compatibility with a specific Forge build, or with a newer NeoForge 21.1.x build, is confirmed by launching the same release JAR on that loader and exercising the item browser. See the official [Forge 1.12.2 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html) and [NeoForge versioning documentation](https://docs.neoforged.net/docs/1.21.1/gettingstarted/versioning/) for the available releases and version scheme.

In-game, press **B** (configurable in Minecraft's Controls menu) to open the screen. Select a category, click a statistic to sort it, click the same statistic again to reverse the order, and hover an icon for its vanilla tooltip.

### Version notes

- 1.21.1 supports modern ranged items such as bows, crossbows, and tridents.
- 1.12.2 lists bows and compatible modded `ItemBow` subclasses; vanilla crossbows and tridents do not exist in that Minecraft version.

## Build from source

The repository contains two independent builds because the Minecraft versions require incompatible loaders and Java versions.

```text
common/             Java-8-compatible category and sorting definitions
neoforge-1.21.1/    NeoForge 1.21.1-specific source and resources
forge-1.12.2/       Forge 1.12.2-specific source, resources, and Gradle build
```

### NeoForge 1.21.1

Requires Java 21.

```powershell
.\gradlew.bat build
```

Output: `build/libs/bestinslot-neoforge-1.21.1-<version>.jar`

### Forge 1.12.2

Requires Java 8. From a PowerShell session where `JAVA_HOME` points to a JDK 8 installation:

```powershell
cd forge-1.12.2
.\gradlew.bat build
```

Output: `forge-1.12.2/build/libs/bestinslot-forge-1.12.2-<version>.jar`

## License

[MIT](LICENSE)
