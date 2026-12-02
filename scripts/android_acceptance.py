"""A real, free emulator pass. No billing, no physical-device claim, no synthetic GPU result."""
import pathlib
import subprocess
import sys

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
    adb("install", "-r", app)
    adb("install", "-r", tests)
    adb("shell", "appops", "set", "com.kindred.codlings", "SYSTEM_ALERT_WINDOW", "allow")
    run_phases()

def run_phases():
    for phase in ("exercise", "verify-restart", "keyboard", "media", "external-features", "graphics"):
      if phase == "verify-restart":
          adb("shell", "am", "force-stop", "com.kindred.codlings")
      output = adb("shell", "am", "instrument", "-w", "-r", "-e", "phase", phase,
                   "com.kindred.codlings.test/com.kindred.codlings.DeviceAcceptance")
      pathlib.Path(f"android-acceptance-{phase}.txt").write_text(output)
      print(output)
      if phase == "keyboard":
          try:
              adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/conversation-keyboard.png", "android-acceptance-keyboard.png")
          except RuntimeError:
              pass  # The instrumentation result reports a missing screenshot as a failure.
      if "INSTRUMENTATION_CODE: -1" not in output or "FAIL" in output:
          raise SystemExit(f"Android acceptance failed: {phase}")

      if phase == "exercise":
          adb("pull", "/sdcard/Android/data/com.kindred.codlings/files/biome-acceptance.png", "android-acceptance-biome.png")
      if phase == "graphics":
          for genre in ("demonic", "fantasy", "robotic", "angelic"):
              adb("pull", f"/sdcard/Android/data/com.kindred.codlings/files/graphics-{genre}.png", f"android-acceptance-graphics-{genre}.png")

try:
    accept()
finally:
    # A failed first frame still needs the shader/GL exception and the visible result.
    # Keep these even when instrumentation exits before its normal screenshot path.
    try:
        pathlib.Path("android-acceptance-logcat.txt").write_text(adb("logcat", "-d", "-v", "threadtime"))
        screenshot = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=30, check=True)
        pathlib.Path("android-acceptance-final.png").write_bytes(screenshot.stdout)
    except (RuntimeError, subprocess.SubprocessError) as error:
        pathlib.Path("android-acceptance-diagnostics.txt").write_text(str(error))
