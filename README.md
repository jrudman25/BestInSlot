# Best In Slot

Best In Slot is a client-side item comparison mod for Minecraft **1.12.2 Forge** and **1.21.1 NeoForge**. Press **B** to browse registered melee weapons, armor, tools, and ranged weapons, then sort them by the relevant stats.

## Download and install

Download **one** JAR for the Minecraft installation you use. Do not install both files together.

| Minecraft and loader | Download file | Install location |
| --- | --- | --- |
| 1.21.1 with NeoForge 21.1.219 or newer | `bestinslot-neoforge-1.21.1-<version>.jar` | `.minecraft/mods` |
| 1.12.2 with Forge 14.23.5.2860 | `bestinslot-forge-1.12.2-<version>.jar` | `.minecraft/mods` |

The mod is client-side only. It does not need to be installed on a server.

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
