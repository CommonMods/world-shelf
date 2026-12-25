[English](../README.md) · Русский

# World Shelf

Откройте World Shelf в списке миров одиночной игры. Ищите миры по названию, группе или версии и закрепляйте избранные.

![World Shelf](./preview.png)

## Как пользоваться

Перед созданием копии выйдите из мира. Проверенный ZIP-архив появится в папке резервных копий.

## Сборка и проверка

В разработке. Файлов для установки пока нет. Установите мод на клиент. Для Fabric также понадобится Fabric API для вашей версии игры.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Сообщить об ошибке](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
