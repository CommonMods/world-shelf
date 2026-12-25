[English](../README.md) · 简体中文

# World Shelf

在单人游戏的世界列表中打开 World Shelf。按名称、分组或游戏版本搜索，并将常用世界置顶。

![World Shelf](./preview.png)

## 使用方法

备份前请先退出世界。验证通过的 ZIP 文件会保存在备份文件夹中。

## 构建与测试

开发中，暂未发布安装包。 在客户端安装。使用 Fabric 时，还需安装与游戏版本匹配的 Fabric API。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[报告问题](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
