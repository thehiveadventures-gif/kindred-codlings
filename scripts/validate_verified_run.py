"""Promote only a completed Android verification at the exact checked-out commit."""
import json
import os
import re
import urllib.request

run_id = os.environ["KINDRED_VERIFIED_RUN"]
if not re.fullmatch(r"[1-9][0-9]*", run_id):
    raise SystemExit("Expected a numeric reviewed workflow run ID")
repo = os.environ["GITHUB_REPOSITORY"]


def get(path):
    request = urllib.request.Request(
        f"https://api.github.com/repos/{repo}/{path}",
        headers={"Authorization": f"Bearer {os.environ['GH_TOKEN']}", "Accept": "application/vnd.github+json"},
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


run = get(f"actions/runs/{run_id}")
if (run["status"] != "completed" or run["conclusion"] != "success"
        or run["head_sha"] != os.environ["GITHUB_SHA"]
        or run["path"] != ".github/workflows/android.yml"
        or run["head_repository"]["full_name"] != repo):
    raise SystemExit("Reviewed run is not a successful verification of this exact source")
jobs = get(f"actions/runs/{run_id}/jobs?per_page=100")["jobs"]
for name in ("assemble", "emulator"):
    if not any(job["name"] == name and job["conclusion"] == "success" for job in jobs):
        raise SystemExit(f"Reviewed run lacks a successful {name} job")
print(f"PASS reviewed verification run {run_id} at {run['head_sha']}")
