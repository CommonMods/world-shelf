[English](../README.md) · Português do Brasil

# World Shelf

Abra World Shelf na lista de mundos do modo Um jogador. Busque por nome, grupo ou versão e fixe os mundos que mais usa.

![World Shelf](./preview.png)

## Como usar

Feche o mundo antes de fazer o backup. O arquivo ZIP é verificado e guardado na pasta de backups.

## Compilar e testar

Em desenvolvimento. Ainda não há arquivos publicados. Instale no cliente. No Fabric, use também a Fabric API da mesma versão do jogo.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Relatar um problema](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
