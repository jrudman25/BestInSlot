# Best In Slot — Forge 1.12.2

This is the legacy Forge 14.23.5.2860 implementation. It is a separate Gradle build because Minecraft 1.12.2 requires Java 8. It uses ForgeGradle 3 because Forge 14.23.5.2860 publishes the `userdev3` development package. The build generates the Java version constant from `mod_version` in `gradle.properties`.

Build it with a Java 8 `JAVA_HOME`:

```powershell
cd forge-1.12.2
.\gradlew.bat build
```

The JAR is written to `forge-1.12.2/build/libs/`.
