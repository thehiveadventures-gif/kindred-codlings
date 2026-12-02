"""Build with the existing private signing identity; never generate an ephemeral CI key."""
import base64
import json
import os
import pathlib
import subprocess
import tempfile

bundle = os.environ.get("KINDRED_SIGNING_BUNDLE", "")
if not bundle:
    raise SystemExit("Stable Kindred signing secret missing; refusing an incompatible APK")
signing = json.loads(bundle)
with tempfile.TemporaryDirectory(prefix="kindred-signing-") as directory:
    key = pathlib.Path(directory) / "kindred.p12"
    key.write_bytes(base64.b64decode(signing["keystore"], validate=True))
    key.chmod(0o600)
    env = os.environ.copy()
    env.pop("KINDRED_SIGNING_BUNDLE", None)
    env["KINDRED_KEYSTORE"] = str(key)
    env["KINDRED_KEY_PASSWORD"] = signing["password"]
    subprocess.run(["gradle", "--no-daemon", ":app:testDebugUnitTest", ":app:testReleaseUnitTest", ":app:assembleDebug", ":app:assembleRelease", ":app:assembleDebugAndroidTest", ":app:lintRelease"], env=env, check=True)
