# Testing World Shelf

Use a dedicated instance and disposable data. Pick a target from [the version table](../versions/targets.json). Install the matching Fabric API when using Fabric.

| Command | What it checks |
| --- | --- |
| `./gradlew check` | Java 17 unit tests |
| `./tools/build fabric 1.20.1 build` | Client JAR |
| `./tools/build fabric 1.20.1 runClient` | Interactive development client |
| `python3 tools/check.py fabric 1.20.1` | Metadata, hooks, license and archive integrity |

Use JDK 25 to run the Fabric build and make JDK 17 available for Minecraft 1.20.1.
Use JDK 21 as the game toolchain for 1.21.x and JDK 25 for 26.x. For NeoForge, substitute `neoforge` and the desired game version. For Forge 1.20.1, use JDK 21 to run `./loaders/forge/gradlew -p loaders/forge -Pmc=1.20.1 build` with JDK 17 available.

## Client checks

Use duplicate world names and a modded dimension. Test filters, read-only files, missing locks, low space and interrupted backup. Extract a verified backup into a fresh test instance and compare file hashes.

Check a clean client first, then add compatible releases of Sodium, Iris, ImmediatelyFast and Mod Menu one at a time. Test small windows, keyboard focus, large GUI scales, translated labels and coexistence with the other CommonMods clients. Record the exact versions in bug reports. A successful build alone does not establish compatibility with a modpack.
