"""Verify the exact packaged assets consumed by Android, not just source-tree fixtures."""
import gzip
import hashlib
import json
import pathlib
import struct
import sys
import zipfile


def verify(apk):
    with zipfile.ZipFile(apk) as package:
        provenance = json.loads(package.read("assets/characters/provenance.json"))
        # AAPT transparently expands/renames .gz assets. The opaque .knd extension
        # must retain the compressed bytes expected by CharacterGeometry.Source.
        anatomy = package.read("assets/characters/anatomy-v1.knd")
        texture = package.read("assets/characters/surface-detail.png")
        assert hashlib.sha256(anatomy).hexdigest() == provenance["asset_sha256"], "Packaged anatomy changed"
        assert hashlib.sha256(texture).hexdigest() == provenance["texture_sha256"], "Packaged material changed"
        assert struct.unpack(">4I", gzip.decompress(anatomy)[:16]) == (0x4B4E4434, 13380, 26756, 23), "Invalid packed anatomy header"
        village = package.read("assets/world/kindred-valley-v1.png")
        art = json.loads(package.read("assets/world/provenance.json"))
        assert hashlib.sha256(village).hexdigest() == art["sha256"], "Packaged village artwork changed"
        assert village.startswith(b"\x89PNG\r\n\x1a\n") and struct.unpack(">2I", village[16:24]) == (1024, 1536), "Invalid village image dimensions"
        portrait = package.read("assets/portraits/nox-b171-study-v1.png")
        portrait_provenance = json.loads(package.read("assets/portraits/provenance.json"))
        assert hashlib.sha256(portrait).hexdigest() == portrait_provenance["sha256"], "Packaged Nox illustration changed"
        assert portrait.startswith(b"\x89PNG\r\n\x1a\n") and struct.unpack(">2I", portrait[16:24]) == (1024, 1536), "Invalid portrait dimensions"
    print(f"PASS {pathlib.Path(apk).name}: exact compressed anatomy, material and original village assets are accessible")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit("Usage: verify_character_assets.py APK [APK...]")
    for apk in sys.argv[1:]:
        verify(apk)
