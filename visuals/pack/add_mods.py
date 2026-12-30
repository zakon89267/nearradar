"""Дописывает в modrinth.index.json моды для FPS: лаунчер сам скачает их с Modrinth."""
import json
import sys
import urllib.parse
import urllib.request

MODS = ["sodium", "lithium", "ferrite-core", "immediatelyfast", "entityculling"]
QUERY = urllib.parse.urlencode({"game_versions": '["1.21.11"]', "loaders": '["fabric"]'})

path = sys.argv[1]
with open(path, encoding="utf-8") as f:
    index = json.load(f)

for mod in MODS:
    request = urllib.request.Request(
        f"https://api.modrinth.com/v2/project/{mod}/version?{QUERY}",
        headers={"User-Agent": "zakon89267/nearradar"})
    with urllib.request.urlopen(request, timeout=30) as response:
        versions = json.load(response)
    if not versions:
        sys.exit(f"нет версии {mod} для 1.21.11")
    releases = [v for v in versions if v["version_type"] == "release"]
    version = (releases or versions)[0]
    file = next((x for x in version["files"] if x["primary"]), version["files"][0])
    index["files"].append({
        "path": "mods/" + file["filename"],
        "hashes": {"sha1": file["hashes"]["sha1"], "sha512": file["hashes"]["sha512"]},
        "downloads": [file["url"]],
        "fileSize": file["size"],
    })
    print(mod, version["version_number"])

with open(path, "w", encoding="utf-8") as f:
    json.dump(index, f, ensure_ascii=False, indent=2)
