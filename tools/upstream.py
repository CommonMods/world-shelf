"""Report upstream changes without editing the build or publishing a file."""
import json
from pathlib import Path
from urllib.request import Request, urlopen
import xml.etree.ElementTree as xml


def fetch(url):
    request = Request(url, headers={
        "User-Agent": "CommonMods-VersionCheck/1.0 (+https://github.com/CommonMods)"
    })
    with urlopen(request, timeout=30) as response:
        return response.read()


targets = json.loads(Path("versions/targets.json").read_text())
latest = json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["latest"]["release"]
fabric = json.loads(fetch("https://meta.fabricmc.net/v2/versions/loader"))
forge = json.loads(fetch("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json"))
neo = xml.fromstring(fetch("https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml"))
print("Minecraft", latest, "Fabric Loader", next(x["version"] for x in fabric if x["stable"]))
print("Forge 1.20.1", forge["promos"]["1.20.1-recommended"], "NeoForge", neo.findtext("versioning/release"))
if latest not in targets:
    raise SystemExit(f"Minecraft {latest} needs a new adapter and compatibility tests")
