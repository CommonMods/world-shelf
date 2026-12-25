[English](../README.md) · Tiếng Việt

# World Shelf

Mở World Shelf trong danh sách thế giới chơi đơn. Tìm theo tên, nhóm hoặc phiên bản và ghim những thế giới thường chơi.

![World Shelf](./preview.png)

## Cách dùng

Thoát khỏi thế giới trước khi sao lưu. Tệp ZIP được kiểm tra rồi lưu trong thư mục sao lưu.

## Biên dịch và kiểm thử

Đang phát triển. Chưa có bản phát hành. Cài trên máy người chơi. Nếu dùng Fabric, hãy cài thêm Fabric API đúng phiên bản trò chơi.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Báo lỗi](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
