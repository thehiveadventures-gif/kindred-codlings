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
    print(f"PASS {pathlib.Path(apk).name}: exact compressed anatomy and material assets are accessible")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit("Usage: verify_character_assets.py APK [APK...]")
    for apk in sys.argv[1:]:
        verify(apk)
