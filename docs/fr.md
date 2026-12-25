[English](../README.md) · Français

# World Shelf

Ouvrez World Shelf dans la liste des mondes en solo. Recherchez un monde par nom, groupe ou version et épinglez vos favoris.

![World Shelf](./preview.png)

## Utilisation

Fermez le monde avant de le sauvegarder. L’archive ZIP est vérifiée puis placée dans le dossier des sauvegardes.

## Compilation et tests

En développement. Aucun fichier n’est encore publié. Installez le mod côté client. Avec Fabric, ajoutez la version de Fabric API qui correspond à votre jeu.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Signaler un problème](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
