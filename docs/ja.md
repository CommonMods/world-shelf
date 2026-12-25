[English](../README.md) · 日本語

# World Shelf

シングルプレイのワールド選択画面から World Shelf を開きます。ワールド名、グループ、バージョンで検索し、よく遊ぶワールドを固定できます。

![World Shelf](./preview.png)

## 使い方

ワールドを閉じてからバックアップを作成してください。検証済みの ZIP はバックアップフォルダーに保存されます。

## ビルドと動作確認

開発版です。公開用ファイルはまだ配布していません。 クライアント側に導入します。Fabric では対象バージョンの Fabric API も必要です。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[不具合を報告](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
