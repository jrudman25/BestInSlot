# Best In Slot — Forge 1.12.2

This is the legacy Minecraft 1.12.2 Forge implementation. It is built against Forge 14.23.5.2860 because that release publishes the `userdev3` development package required by ForgeGradle 3. The mod declares Minecraft 1.12.2 compatibility but no minimum Forge build, so 14.23.5.2860 is the development target, not the only accepted runtime version. Other Forge builds remain unverified until the release JAR is smoke-tested on them.

It is a separate Gradle build because Minecraft 1.12.2 requires Java 8. The build generates the Java version constant from `mod_version` in `gradle.properties`.

Build it with Java 8. On Windows, `gradlew.bat` prefers `JAVA8_HOME` and falls back to `JAVA_HOME` or the Java installation on `PATH`:

```powershell
cd forge-1.12.2
.\gradlew.bat build
```

The JAR is written to `forge-1.12.2/build/libs/`.
