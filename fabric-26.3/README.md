# Best In Slot — Fabric 26.3

This is the Minecraft 26.3 Fabric implementation. It is a separate Gradle build because Minecraft 26.3 requires Java 25 and current Fabric Loom requires a newer Gradle runtime than the other implementations.

The build targets Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.167.0+26.3, Loom 1.19.6, and Gradle 9.8.2. The mod metadata requires Java 25 or newer, Fabric Loader 0.20.1 or newer, Fabric API, and Fabric's `~26.3` Minecraft version range. Runtime compatibility with other loader or API builds is unverified until the release JAR is smoke-tested on them.

Build it with Java 25. On Windows, `gradlew.bat` prefers `JAVA25_HOME` and falls back to `JAVA_HOME` or the Java installation on `PATH`:

```powershell
cd fabric-26.3
.\gradlew.bat build
```

The JAR is written to `fabric-26.3/build/libs/`.
