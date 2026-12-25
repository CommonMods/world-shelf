[English](../README.md) · Español

# World Shelf

Abre World Shelf desde la lista de mundos de un jugador. Busca por nombre, grupo o versión y fija tus mundos favoritos.

![World Shelf](./preview.png)

## Cómo usarlo

Cierra el mundo antes de crear una copia. El archivo ZIP se verifica y se guarda en la carpeta de copias de seguridad.

## Compilación y pruebas

En desarrollo. Todavía no hay archivos publicados. Instálalo en el cliente. Si usas Fabric, añade la versión de Fabric API correspondiente a tu juego.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Informar de un problema](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
