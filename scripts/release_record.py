"""Public release evidence. Contains no signing material or user data."""
import hashlib
import json
import os
import re
import pathlib
import xml.etree.ElementTree as ET
import zipfile

apk = pathlib.Path("app/build/outputs/apk/release/app-release.apk")
reports = []
for path in sorted(pathlib.Path("app/build/test-results").rglob("TEST-*.xml")):
    suite = ET.parse(path).getroot()
    reports.append({"variant":path.parent.name, **{k: suite.get(k) for k in ("name", "tests", "failures", "errors", "skipped")}})
package_text=pathlib.Path("apk-package.txt").read_text()
signing_text=pathlib.Path("apk-signing.txt").read_text()
if "application-debuggable" in package_text:
    raise SystemExit("Refusing a debuggable release candidate")
if "8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5" not in signing_text:
    raise SystemExit("Unexpected signing identity; refusing incompatible APK")
lint_path=pathlib.Path("app/build/reports/lint-results-release.xml")
lint_issues=ET.parse(lint_path).getroot().findall("issue")
if any(i.get("severity") in ("Error","Fatal") for i in lint_issues):
    raise SystemExit("Fatal lint issues remain")
package_line=package_text.splitlines()[0]
package_id=re.search(r"name='([^']+)'",package_line).group(1)
version_code=int(re.search(r"versionCode='(\d+)'",package_line).group(1))
version_name=re.search(r"versionName='([^']+)'",package_line).group(1)
record = {"commit": os.getenv("GITHUB_SHA"), "run_id": os.getenv("GITHUB_RUN_ID"),
          "package_id":package_id,"version_code":version_code,"version_name":version_name, "apk": apk.name, "apk_sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
          "package": pathlib.Path("apk-package.txt").read_text().splitlines()[0],
          "signing": pathlib.Path("apk-signing.txt").read_text(), "jvm_tests": reports,
          "debuggable":False, "lint": {"errors":0,"warnings":sum(i.get("severity")=="Warning" for i in lint_issues)}, "device_acceptance": "Pending physical Galaxy S26 / Android 17 testing"}
with zipfile.ZipFile(apk) as package:
    art = json.loads(package.read("assets/world/provenance.json"))
    record["village_artwork"] = {key: art[key] for key in ("asset", "sha256", "width", "height", "production_method")}
pathlib.Path("release-record.json").write_text(json.dumps(record, indent=2) + "\n")
