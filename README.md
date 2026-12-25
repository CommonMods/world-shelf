<img src="common/src/main/resources/assets/world_shelf/icon.png" width="72" align="right" alt="">

# World Shelf

Find Minecraft worlds by name, group or game version. Pin a survival world, check how much disk space it uses and make a verified local ZIP backup.

[日本語](docs/ja.md) · [Português do Brasil](docs/pt-BR.md) · [Deutsch](docs/de.md) · [Español](docs/es.md) · [Français](docs/fr.md) · [简体中文](docs/zh-CN.md) · [한국어](docs/ko.md) · [Русский](docs/ru.md) · [Tiếng Việt](docs/vi.md)

![Finding, pinning and backing up a Minecraft world](docs/demo.gif)

[View a still screenshot](docs/preview.png)

## Organize a save

1. Open **Singleplayer → World Shelf**. Sort by name or last played.
2. Choose a world. Type a group name and select **Save group**, or choose **Pin**.
3. Use **Open folder** to inspect the save. Group names and pins are stored separately in `config/world-shelf.properties`.

## Back up a world

Close the world first. Choose **Back up** and wait for verification. The archive includes mod files and dimensions, leaves out the session lock and is checked before it appears as a ZIP in **Backups**. The date shown is the last successful backup recorded by World Shelf.

Backups need free disk space. Locked worlds, missing lock files and symbolic links prevent copying. For an imported world, open and close it in its original version first. Always keep a separate copy before upgrading a save. This screen does not restore or overwrite worlds.

## Installation and development status

| Minecraft Java Edition | Build targets |
| --- | --- |
| 1.20.1 | Fabric, Forge |
| 1.21.1, 1.21.11 | Fabric, NeoForge |
| 26.1.2, 26.2, 26.3 | Fabric, NeoForge |
| 26.4, 26.4.1 | Fabric, NeoForge (beta loader) |

These are development builds. No public release is available yet. A green build confirms compilation and packaging. Check [the test notes](docs/testing.md) before trying a development JAR.

Use an isolated game instance with the matching loader. Place the matching JAR in its `mods` folder. Fabric also requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for the same game version. This client mod does not require a server installation. See [Quilt compatibility notes for 1.20.1](docs/testing.md#tested-combinations).

Run `./gradlew check` for unit tests. To build the 1.20.1 Fabric client, run `./gradlew -p loaders/fabric -Pmc=1.20.1 build` with Gradle running on JDK 25 and a JDK 17 toolchain available. On Windows use `gradlew.bat` in place of `./gradlew`. The JAR appears in `loaders/fabric/build/libs`.

## Feedback and license

[Report a problem](https://github.com/CommonMods/world-shelf/issues) with the game version and steps to reproduce it. [Contributions](https://github.com/CommonMods/.github/blob/main/CONTRIBUTING.md) are welcome.

[MIT](LICENSE) · [CommonMods](https://github.com/CommonMods) · Modpacks may include this mod with its license notice.

*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
