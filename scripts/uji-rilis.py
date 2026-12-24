#!/usr/bin/env python3
"""Mencoba APK rilis di emulator Android TV yang menyala, tanpa internet.

Build rilis dikecilkan oleh R8, jadi bisa rusak walaupun build debug lulus. Skrip ini memasang APK,
lalu memakai aplikasi lewat tombol remote: membuat profil, belajar, menonton, dan membuka area orang tua.
"""
import os
import re
import statistics
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PKG = "com.whatskids.tv"
ACTIVITY = f"{PKG}/.MainActivity"
SDK = Path(os.environ.get("ANDROID_HOME", "/usr/local/lib/android/sdk"))
SHOTS = Path("rilis")
problems = []


def adb(*args, check=True):
    result = subprocess.run(["adb", *args], capture_output=True, text=True, errors="replace")
    if check and result.returncode != 0:
        raise SystemExit(f"adb {' '.join(args)} gagal:\n{result.stdout}{result.stderr}")
    return result.stdout


def tool(name):
    return str(sorted((SDK / "build-tools").glob(f"*/{name}"))[-1])


def note(name, ok, detail=""):
    print(f"{'LULUS' if ok else 'GAGAL'}  {name}  {detail}".rstrip(), flush=True)
    if not ok:
        problems.append(name)


def nodes():
    """uiautomator bisa gagal saat ada animasi, jadi hasil kosong berarti coba lagi."""
    adb("shell", "rm", "-f", "/sdcard/layar.xml")
    adb("shell", "uiautomator", "dump", "/sdcard/layar.xml", check=False)
    raw = adb("shell", "cat", "/sdcard/layar.xml", check=False)
    try:
        return [n.attrib for n in ET.fromstring(raw).iter("node")]
    except ET.ParseError:
        return []


def wait(condition, seconds=20):
    deadline = time.time() + seconds
    while time.time() < deadline:
        found = next((n for n in nodes() if condition(n)), None)
        if found is not None:
            return found
    return None


def focused(tag):
    return lambda n: n.get("resource-id") == tag and n.get("focused") == "true"


def shows(text):
    return lambda n: text in (n.get("text") or "")


def press(*keys):
    for key in keys:
        adb("shell", "input", "keyevent", f"KEYCODE_{key}")
        time.sleep(0.4)


def expect(name, condition):
    found = wait(condition)
    note(name, found is not None)
    SHOTS.mkdir(exist_ok=True)
    picture = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    (SHOTS / f"{len(list(SHOTS.iterdir())) + 1:02d}.png").write_bytes(picture)
    if found is None:
        print("        di layar:", [n.get("text") or n.get("resource-id") for n in nodes()][:20])
        finish()
    return found


def finish():
    crash = adb("logcat", "-d", "-b", "crash")
    note("tidak ada crash", PKG not in crash, crash[-1500:] if PKG in crash else "")
    adb("shell", "cmd", "connectivity", "airplane-mode", "disable", check=False)
    print(f"\n{len(problems)} gagal: {problems}" if problems else "\nBuild rilis berfungsi")
    sys.exit(1 if problems else 0)


def package(apk):
    print(f"Ukuran APK: {Path(apk).stat().st_size / 1e6:.1f} MB")
    permissions = re.findall(r"uses-permission: name='([^']+)'", subprocess.run(
        [tool("aapt2"), "dump", "permissions", apk], capture_output=True, text=True).stdout)
    print("Izin:", permissions)
    allowed = {
        "android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE",
        f"{PKG}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",  # dibawa Firebase
        "android.permission.WAKE_LOCK",  # dibawa Media3 sejak 1.9 supaya video tidak tersendat
    }
    note("hanya izin yang dibutuhkan", set(permissions) <= allowed, str(sorted(set(permissions) - allowed) or ""))
    aligned = subprocess.run([tool("zipalign"), "-c", "-P", "16", "4", apk], capture_output=True, text=True)
    note("siap untuk halaman memori 16 KB", aligned.returncode == 0, aligned.stdout[-300:])
    manifest = subprocess.run(
        [tool("aapt2"), "dump", "xmltree", "--file", "AndroidManifest.xml", apk], capture_output=True, text=True).stdout
    note("bukan build yang bisa di-debug", "debuggable" not in manifest or "debuggable(0x0101000f)=false" in manifest)
    note("tidak ada halaman browser milik Firebase", "RecaptchaActivity" not in manifest)


def play():
    adb("uninstall", PKG, check=False)
    adb("install", sys.argv[1])
    adb("shell", "cmd", "connectivity", "airplane-mode", "enable")
    adb("logcat", "-c")
    adb("logcat", "-b", "crash", "-c")

    starts = []
    for _ in range(5):
        adb("shell", "am", "force-stop", PKG)
        output = adb("shell", "am", "start", "-W", "-n", ACTIVITY)
        starts.append(int(re.search(r"TotalTime: (\d+)", output).group(1)))
        time.sleep(2)
    print(f"Buka dari nol: median {statistics.median(starts):.0f} ms, semua {starts}")

    expect("layar sambutan", focused("welcome_start"))
    press("DPAD_CENTER")
    expect("formulir nama", focused("key_A"))
    press("DPAD_CENTER", "DPAD_DOWN", "DPAD_DOWN", "DPAD_DOWN", "DPAD_DOWN")
    expect("tombol lanjut", focused("add_profile_next"))
    press("DPAD_CENTER")
    expect("pilih avatar", focused("option_cat"))
    press("DPAD_CENTER")
    expect("pilih usia", focused("option_2-3"))
    press("DPAD_CENTER")
    expect("pilih bahasa", focused("option_id"))
    press("DPAD_CENTER")
    expect("Home terbuka tanpa internet", focused("home_start"))

    press("DPAD_CENTER")
    expect("daftar pelajaran", focused("card_colors"))
    press("DPAD_CENTER")
    time.sleep(3)
    press("DPAD_RIGHT")
    expect("pelajaran berjalan", shows("2 dari"))
    press("BACK")
    expect("kembali ke daftar", focused("card_colors"))
    press("BACK")
    expect("kembali ke Home", focused("home_start"))

    press("DPAD_DOWN")
    time.sleep(1)
    press("DPAD_LEFT", "DPAD_LEFT", "DPAD_LEFT", "DPAD_RIGHT", "DPAD_RIGHT")
    expect("menu video", focused("card_cinema"))
    press("DPAD_CENTER")
    expect("daftar video", focused("card_video_count"))
    press("DPAD_CENTER")
    time.sleep(9)
    power = adb("shell", "dumpsys", "window")
    note("screensaver ditahan saat video berjalan", "KEEP_SCREEN_ON" in power)
    memory()
    press("BACK")
    expect("posisi video tersimpan", focused("card_video_count"))
    press("BACK")
    expect("Home lagi", focused("card_cinema"))
    parent_area()


def parent_area():
    press("DPAD_UP", "DPAD_UP", "DPAD_RIGHT", "DPAD_RIGHT")
    expect("tombol orang tua", focused("home_parent"))
    press("DPAD_CENTER")
    question = expect("soal untuk orang dewasa", lambda n: n.get("resource-id") == "pin_question")
    a, b = map(int, re.findall(r"\d+", question["text"]))
    press(*str(a * b))
    expect("membuat PIN", shows("Buat PIN"))
    press(*"4827")
    expect("mengulang PIN", shows("sekali lagi"))
    press(*"4827")
    expect("area orang tua terbuka", focused("parent_page_time"))
    press("HOME")
    time.sleep(2)
    adb("shell", "am", "start", "-n", ACTIVITY)
    expect("PIN diminta lagi setelah aplikasi ditinggalkan", shows("Masukkan PIN"))
    stored = adb("shell", "run-as", PKG, "ls", check=False)
    note("data aplikasi tertutup dari luar", "databases" not in stored)


def memory():
    report = adb("shell", "dumpsys", "meminfo", PKG)
    total = re.search(r"TOTAL PSS:\s+(\d+)", report)
    print(f"Memori saat memutar video: {int(total.group(1)) / 1024:.0f} MB" if total else "Memori tidak terbaca")
    frames = adb("shell", "dumpsys", "gfxinfo", PKG)
    janky = re.search(r"Janky frames: (.+)", frames)
    print("Frame lambat:", janky.group(1) if janky else "tidak terbaca")


package(sys.argv[1])
play()
finish()
