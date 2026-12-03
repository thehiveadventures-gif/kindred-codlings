"""Publishes only the already-tested public-repository prerelease; never overwrites a release."""
import hashlib
import json
import os
import re
import pathlib
import shutil
import subprocess
import sys
import tempfile

root = pathlib.Path(sys.argv[1])
acceptance = pathlib.Path(sys.argv[2])
record_path = next(root.rglob("release-record.json"))
record = json.loads(record_path.read_text())
apk = next(p for p in root.rglob("app-release.apk"))
if hashlib.sha256(apk.read_bytes()).hexdigest() != record["apk_sha256"]:
    raise SystemExit("APK digest does not match its verification record")
if record["commit"] != os.environ["GITHUB_SHA"]:
    raise SystemExit("Release record belongs to a different commit")
record["emulator_acceptance"] = "Passed in the prerequisite Android emulator job on this workflow run"
record["physical_device_acceptance"] = "Pending Samsung Galaxy S26 / Android 17 testing"
record["publication_run_id"] = os.environ.get("GITHUB_RUN_ID")
phases = ("prepare-upgrade", "verify-upgrade", "habitat-prepare-upgrade", "habitat-verify-upgrade", "current-prepare-upgrade", "current-verify-upgrade", "exercise", "verify-restart", "keyboard", "media", "external-features", "illustrated-portraits", "game-ui")
for phase in phases:
    report = (acceptance / f"android-acceptance-{phase}.txt").read_text()
    if "INSTRUMENTATION_CODE: -1" not in report or "FAIL" in report:
        raise SystemExit(f"Android acceptance evidence did not pass: {phase}")
game_report = (acceptance / "android-acceptance-game-ui.txt").read_text()
for gate in ("Composited illustrated village and building controls are visible in game-village.png", "Original Nox illustration reaches the Android display in game-portrait.png", "Composited habitat pixels are visible in game-home.png", "Composited habitat pixels are visible in game-nursery.png", "Drag and pinch gestures never trigger accidental care"):
    if gate not in game_report:
        raise SystemExit(f"Required game acceptance evidence missing: {gate}")
portrait_report = (acceptance / "android-acceptance-illustrated-portraits.txt").read_text()
for gate in ("Authenticated local portrait protocol matches the saved genome (HTTP fixture only)", "Failed portrait replacement retains the previous painting", "Portrait success, failure and cancellation preserve the entire saved world", "Conversation presents an illustrated companion without OpenGL"):
    if gate not in portrait_report:
        raise SystemExit(f"Required portrait acceptance evidence missing: {gate}")
record["portrait_inference"] = "HTTP protocol fixture verified; actual Nightmare Mobile model inference and art quality pending physical device setup"
record["android_acceptance_phases"] = list(phases)
record["signed_upgrade_baselines"] = ["0.3.1", "0.5.0", "0.6.0"]
repo = os.environ["GITHUB_REPOSITORY"]
version=record["version_name"].split("-")[0]
if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+",version):
    raise SystemExit("Release version must begin with major.minor.patch")
tag=f"v{version}-alpha"
with tempfile.TemporaryDirectory() as directory:
    out = pathlib.Path(directory)
    deliver = out / f"Kindred-{version}-Illustrated-Companions-Alpha.apk"
    shutil.copyfile(apk, deliver)
    captures = []
    for slug in ("game-village", "game-portrait", "game-home", "game-nursery", "illustrated-chat"):
        source = acceptance / f"android-acceptance-{slug}.png"
        data = source.read_bytes()
        if not data.startswith(b"\x89PNG\r\n\x1a\n"):
            raise SystemExit(f"Missing valid screenshot: {slug}")
        capture = out / f"Kindred-{version}-{slug}.png"
        capture.write_bytes(data)
        captures.append(capture)
    record["screenshots"] = [{"name":p.name,"sha256":hashlib.sha256(p.read_bytes()).hexdigest()} for p in captures]
    evidence = out / f"Kindred-{version}-Verification.json"
    evidence.write_text(json.dumps(record, indent=2) + "\n")
    notes = out / "release-notes.md"
    notes.write_text(pathlib.Path("docs/RELEASE_CANDIDATE.md").read_text() +
                     f"\n\nCommit: `{record['commit']}`\nActions verification: https://github.com/{repo}/actions/runs/{record['run_id']}\n" +
                     f"Publication: https://github.com/{repo}/actions/runs/{record['publication_run_id']}\n" +
                     f"APK SHA-256: `{record['apk_sha256']}`\n")
    subprocess.run(["gh", "release", "create", tag, str(deliver), str(evidence), *map(str,captures),
                    "--repo", repo, "--target", record["commit"], "--prerelease",
                    "--title", f"Kindred {version} — Illustrated Companions Alpha", "--notes-file", str(notes)], check=True)
