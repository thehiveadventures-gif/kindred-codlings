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
    # Separate disposable emulator fixtures prove older and current public
    # update paths. Never run fixture cleanup against a handset or an owner's save.
    if adb("shell", "getprop", "ro.kernel.qemu").strip() != "1":
        raise SystemExit("Acceptance fixtures require a disposable Android emulator")
    baselines = (
        ("0.3.1", "Living-World", "2ab4b4dd97002e36fc871e5fc0c05488b238b1ce4bf8e665e306d0eea0e82d6f", ""),
        ("0.5.0", "Living-Habitat", "64a4aeb3467ce8c10f9439e8cf37c383f1d2293820097d72ba89f9552b862089", "habitat-"),
        ("0.6.0", "Illustrated-Valley", "4b05da23624e1685effcb7c7498e2211928edcce4aa56024a3593c73ae7cdda9", "current-"),
    )
    for index, (version, title, digest, label) in enumerate(baselines):
        if index:
            adb("uninstall", "com.kindred.codlings.test")
            adb("uninstall", "com.kindred.codlings")
        previous = pathlib.Path(f"kindred-upgrade-baseline-{version}.apk")
        url = f"https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v{version}-alpha/Kindred-{version}-{title}-Alpha.apk"
        with urllib.request.urlopen(url, timeout=60) as response:
            previous.write_bytes(response.read())
        if hashlib.sha256(previous.read_bytes()).hexdigest() != digest:
            raise SystemExit(f"Upgrade baseline digest mismatch: {version}")
        adb("install", "-r", previous)
        adb("install", "-r", tests)
        phase_result("prepare-upgrade", label + "prepare-upgrade")
        adb("shell", "am", "force-stop", "com.kindred.codlings")
        adb("install", "-r", app)
        phase_result("verify-upgrade", label + "verify-upgrade")
    adb("shell", "appops", "set", "com.kindred.codlings", "SYSTEM_ALERT_WINDOW", "allow")
    run_phases()

def phase_result(phase, report=None):
    output = adb("shell", "am", "instrument", "-w", "-r", "-e", "phase", phase,
                 "com.kindred.codlings.test/com.kindred.codlings.DeviceAcceptance")
    pathlib.Path(f"android-acceptance-{report or phase}.txt").write_text(output)
    print(output)
    if "INSTRUMENTATION_CODE: -1" not in output or "FAIL" in output:
        raise SystemExit(f"Android acceptance failed: {phase}")
    return output

def run_phases():
    for phase in ("exercise", "verify-restart", "keyboard", "media", "external-features", "illustrated-portraits", "game-ui"):
        if phase in ("verify-restart", "illustrated-portraits", "game-ui"):
            adb("shell", "am", "force-stop", "com.kindred.codlings")
        phase_result(phase)
        if phase == "keyboard":
            adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/conversation-keyboard.png", "android-acceptance-keyboard.png")
        if phase == "exercise":
            adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/biome-acceptance.png", "android-acceptance-biome.png")
        if phase == "illustrated-portraits":
            adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/illustrated-chat.png", "android-acceptance-illustrated-chat.png")
        if phase == "game-ui":
            for screen in ("village", "portrait", "home", "nursery"):
                adb("pull", f"/sdcard/Android/data/com.kindred.codlings/files/game-{screen}.png", f"android-acceptance-game-{screen}.png")

try:
    accept()
finally:
    # Capture Android exceptions and the visible result, including failures.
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
