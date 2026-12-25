"""Report release coverage. Unreadable sources and invalid metadata fail the check."""
import json
import os
from pathlib import Path
from time import sleep
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
import xml.etree.ElementTree as xml


def fetch(url):
    request = Request(url, headers={
        "User-Agent": "CommonMods-VersionCheck/1.0 (+https://github.com/CommonMods)"
    })
    for attempt in range(3):
        try:
            with urlopen(request, timeout=15) as response:
                return response.read()
        except (URLError, TimeoutError, ConnectionError) as exc:
            if isinstance(exc, HTTPError) and exc.code not in (408, 429, 500, 502, 503, 504):
                raise
            if attempt == 2:
                raise
            sleep(3 * 2**attempt)


def main():
    targets = json.loads(Path("versions/targets.json").read_text(encoding="utf-8"))
    if not isinstance(targets, dict) or not targets:
        raise ValueError("Expected a non-empty Minecraft build matrix")
    latest = json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["latest"]["release"]
    fabric = json.loads(fetch("https://meta.fabricmc.net/v2/versions/loader"))
    forge = json.loads(fetch("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json"))
    neo = xml.fromstring(fetch("https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml"))
    loader = next(x["version"] for x in fabric if x["stable"])
    recommended = forge["promos"]["1.20.1-recommended"]
    neo_version = neo.findtext("versioning/release")
    if not all(isinstance(v, str) and v.strip() for v in (latest, loader, recommended, neo_version)):
        raise ValueError("Missing upstream version")

    print("Minecraft", latest, "Fabric Loader", loader)
    print("Forge 1.20.1", recommended, "NeoForge", neo_version)
    # Discovering a release is expected. Only the client matrix verifies compatibility.
    if latest in targets:
        status = f"Minecraft {latest} is in the build matrix."
    else:
        status = f"Minecraft {latest} needs a new adapter and compatibility tests."
        print(f"::notice title=New Minecraft release::{status}")

    summary = os.getenv("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as report:
            print(f"### Minecraft release check\n\n{status}\n", file=report)
            print(f"- Fabric Loader {loader}\n- Forge 1.20.1 recommendation {recommended}\n- NeoForge {neo_version}", file=report)


if __name__ == "__main__":
    main()
