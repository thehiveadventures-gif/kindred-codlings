"""Publishes only the already-tested public-repository prerelease; never overwrites a release."""
import hashlib
import json
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

root = pathlib.Path(sys.argv[1])
record_path = next(root.rglob("release-record.json"))
record = json.loads(record_path.read_text())
apk = next(p for p in root.rglob("app-debug.apk"))
if hashlib.sha256(apk.read_bytes()).hexdigest() != record["apk_sha256"]:
    raise SystemExit("APK digest does not match its verification record")
if record["commit"] != os.environ["GITHUB_SHA"]:
    raise SystemExit("Release record belongs to a different commit")
record["emulator_acceptance"] = "Passed in the prerequisite Android emulator job on this workflow run"
record["physical_device_acceptance"] = "Pending Samsung Galaxy S26 / Android 17 testing"
repo = os.environ["GITHUB_REPOSITORY"]
with tempfile.TemporaryDirectory() as directory:
    out = pathlib.Path(directory)
    deliver = out / "Kindred-0.3.0-Living-World-Alpha.apk"
    shutil.copyfile(apk, deliver)
    evidence = out / "Kindred-0.3.0-Verification.json"
    evidence.write_text(json.dumps(record, indent=2) + "\n")
    notes = out / "release-notes.md"
    notes.write_text(pathlib.Path("docs/RELEASE_CANDIDATE.md").read_text() +
                     f"\n\nCommit: `{record['commit']}`\nActions run: `{record['run_id']}`\n" +
                     f"APK SHA-256: `{record['apk_sha256']}`\n")
    subprocess.run(["gh", "release", "create", "v0.3.0-alpha", str(deliver), str(evidence),
                    "--repo", repo, "--target", record["commit"], "--prerelease",
                    "--title", "Kindred 0.3.0 — Living World Alpha", "--notes-file", str(notes)], check=True)
