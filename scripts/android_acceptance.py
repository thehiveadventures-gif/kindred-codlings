"""A real, free emulator pass. No billing, no physical-device claim, no synthetic GPU result."""
import pathlib
import subprocess
import sys
import hashlib
import urllib.request

root = pathlib.Path(sys.argv[1])
apks = list(root.rglob("*.apk"))
app = next(p for p in apks if p.name == "app-release.apk")
tests = next(p for p in apks if "androidTest" in p.name)

def adb(*args):
    result = subprocess.run(["adb", *map(str,args)], capture_output=True, text=True, timeout=180)
    if result.returncode:
        raise RuntimeError(result.stdout + result.stderr)
    return result.stdout + result.stderr

def accept():
    adb("logcat", "-c")
    previous = pathlib.Path("kindred-upgrade-baseline.apk")
    url = "https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.3.1-alpha/Kindred-0.3.1-Living-World-Alpha.apk"
    with urllib.request.urlopen(url, timeout=60) as response:
        previous.write_bytes(response.read())
    if hashlib.sha256(previous.read_bytes()).hexdigest() != "2ab4b4dd97002e36fc871e5fc0c05488b238b1ce4bf8e665e306d0eea0e82d6f":
        raise SystemExit("Upgrade baseline digest mismatch")
    adb("install", "-r", previous)
    adb("install", "-r", tests)
    phase_result("prepare-upgrade")
    adb("shell", "am", "force-stop", "com.kindred.codlings")
    adb("install", "-r", app)
    phase_result("verify-upgrade")
    adb("shell", "appops", "set", "com.kindred.codlings", "SYSTEM_ALERT_WINDOW", "allow")
    run_phases()

def phase_result(phase):
    output = adb("shell", "am", "instrument", "-w", "-r", "-e", "phase", phase,
                 "com.kindred.codlings.test/com.kindred.codlings.DeviceAcceptance")
    pathlib.Path(f"android-acceptance-{phase}.txt").write_text(output)
    print(output)
    if "INSTRUMENTATION_CODE: -1" not in output or "FAIL" in output:
        raise SystemExit(f"Android acceptance failed: {phase}")
    return output

def run_phases():
    for phase in ("exercise", "verify-restart", "keyboard", "media", "external-features", "graphics", "game-ui"):
        if phase in ("verify-restart", "graphics", "game-ui"):
            adb("shell", "am", "force-stop", "com.kindred.codlings")
        phase_result(phase)
        if phase == "keyboard":
            adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/conversation-keyboard.png", "android-acceptance-keyboard.png")
        if phase == "exercise":
            adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/biome-acceptance.png", "android-acceptance-biome.png")
        if phase == "graphics":
            for genre in ("demonic", "fantasy", "robotic", "angelic"):
                adb("pull", f"/sdcard/Android/data/com.kindred.codlings/files/graphics-{genre}.png", f"android-acceptance-graphics-{genre}.png")
        if phase == "game-ui":
            for screen in ("village", "portrait", "home", "nursery"):
                adb("pull", f"/sdcard/Android/data/com.kindred.codlings/files/game-{screen}.png", f"android-acceptance-game-{screen}.png")

try:
    accept()
finally:
    # A failed first frame still needs the shader/GL exception and the visible result.
    # Keep these even when instrumentation exits before its normal screenshot path.
    try:
        pathlib.Path("android-acceptance-logcat.txt").write_text(adb("logcat", "-d", "-v", "threadtime"))
        screenshot = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=30, check=True)
        pathlib.Path("android-acceptance-final.png").write_bytes(screenshot.stdout)
        subprocess.run(["adb", "pull", "/sdcard/Android/data/com.kindred.codlings/files/acceptance-failure.png", "android-acceptance-failure.png"], capture_output=True, timeout=30)
        for screen in ("village", "portrait", "home", "nursery"):
            subprocess.run(["adb", "pull", f"/sdcard/Android/data/com.kindred.codlings/files/game-{screen}.png", f"android-acceptance-game-{screen}.png"], capture_output=True, timeout=30)
    except (RuntimeError, subprocess.SubprocessError) as error:
        pathlib.Path("android-acceptance-diagnostics.txt").write_text(str(error))
