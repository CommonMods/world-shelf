[English](../README.md) · 한국어

# World Shelf

싱글플레이 세계 목록에서 World Shelf를 여세요. 이름, 그룹, 버전으로 검색하고 자주 쓰는 세계를 고정할 수 있습니다.

![World Shelf](./preview.png)

## 사용 방법

세계를 닫은 뒤 백업하세요. 검증이 끝난 ZIP 파일은 백업 폴더에 저장됩니다.

## 빌드 및 테스트

개발 중이며 아직 배포 파일이 없습니다. 클라이언트에 설치하세요. Fabric을 사용한다면 게임 버전에 맞는 Fabric API도 설치하세요.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[문제 신고](https://github.com/CommonMods/world-shelf/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
