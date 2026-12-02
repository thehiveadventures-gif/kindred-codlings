"""Public release evidence. Contains no signing material or user data."""
import hashlib
import json
import os
import pathlib
import xml.etree.ElementTree as ET

apk = pathlib.Path("app/build/outputs/apk/debug/app-debug.apk")
reports = []
for path in sorted(pathlib.Path("app/build/test-results").rglob("TEST-*.xml")):
    suite = ET.parse(path).getroot()
    reports.append({k: suite.get(k) for k in ("name", "tests", "failures", "errors", "skipped")})
record = {"commit": os.getenv("GITHUB_SHA"), "run_id": os.getenv("GITHUB_RUN_ID"),
          "apk": apk.name, "apk_sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
          "package": pathlib.Path("apk-package.txt").read_text().splitlines()[0],
          "signing": pathlib.Path("apk-signing.txt").read_text(), "jvm_tests": reports,
          "device_acceptance": "Pending physical Galaxy S26 / Android 17 testing"}
pathlib.Path("release-record.json").write_text(json.dumps(record, indent=2) + "\n")
