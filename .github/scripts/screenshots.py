"""Smoke test for CI: install every APK on the emulator, use it like a user
would, check the result on screen and save screenshots to screenshots/."""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

APPS = {
    "q1menu": "com.example.q1menu",
    "q2list": "com.example.q2list",
    "q3sharedprefs": "com.example.q3prefs",
    "q4lifecycle": "com.example.q4lifecycle",
    "q5retrofit": "com.example.q5retrofit",
}


def adb(*args, binary=False):
    out = subprocess.run(["adb", *args], check=True, capture_output=True, timeout=180).stdout
    return out if binary else out.decode(errors="replace")


def shell(cmd):
    return adb("shell", cmd)


def screen_nodes():
    """All UI elements currently on screen (from uiautomator)."""
    for _ in range(10):
        shell("rm -f /sdcard/ui.xml; uiautomator dump /sdcard/ui.xml || true")
        try:
            return list(ET.fromstring(adb("exec-out", "cat /sdcard/ui.xml")).iter("node"))
        except ET.ParseError:
            time.sleep(1)
    raise RuntimeError("could not read the screen")


def tap_node(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    shell(f"input tap {(x1 + x2) // 2} {(y1 + y2) // 2}")
    time.sleep(1.5)


def wait_for(match, what, timeout=60):
    end = time.time() + timeout
    while True:
        nodes = screen_nodes()
        for n in nodes:
            if match(n):
                return n
        if time.time() > end:
            texts = [n.get("text") for n in nodes if n.get("text")]
            raise AssertionError(f"{what} not found. Visible text: {texts}")
        time.sleep(1)


def by_text(text):
    return wait_for(lambda n: n.get("text") == text, f"'{text}'")


def by_id(view_id):
    return wait_for(lambda n: n.get("resource-id", "").endswith("/" + view_id), f"id '{view_id}'")


def text_contains(part):
    return wait_for(lambda n: part in n.get("text", ""), f"text containing '{part}'")


def screenshot(name):
    time.sleep(1)
    with open(f"screenshots/{name}.png", "wb") as f:
        f.write(adb("exec-out", "screencap -p", binary=True))
    print("saved", name)


def launch(app):
    shell("am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER "
          f"-n {APPS[app]}/.MainActivity")
    time.sleep(2)


def hide_keyboard():
    if "mInputShown=true" in shell("dumpsys input_method"):
        shell("input keyevent KEYCODE_BACK")
        time.sleep(1)


def q1():
    launch("q1menu")
    by_id("btnMenu")
    screenshot("q1-1-start")
    tap_node(by_id("btnMenu"))
    by_text("Share")
    screenshot("q1-2-popup-menu")
    tap_node(by_text("Share"))
    by_text("WhatsApp")
    screenshot("q1-3-submenu")
    tap_node(by_text("WhatsApp"))
    by_text("Selected: WhatsApp")
    screenshot("q1-4-selected")


def q2():
    launch("q2list")
    for fruit in ("Apple", "Banana", "Mango", "Orange", "Grapes"):
        by_text(fruit)
    screenshot("q2-list")


def q3():
    def type_name(name):
        # A slow CI emulator can drop key presses, so check the field and retry
        for _ in range(3):
            tap_node(by_id("etName"))
            shell("input keyevent KEYCODE_MOVE_END")
            shell("input keyevent " + " ".join(["KEYCODE_DEL"] * 20))
            shell(f"input text {name}")
            time.sleep(1)
            if by_id("etName").get("text") == name:
                break
        hide_keyboard()
        wait_for(lambda n: n.get("resource-id", "").endswith("/etName") and n.get("text") == name,
                 f"'{name}' typed into the name field", timeout=10)

    def press(button, expected, shot):
        tap_node(by_text(button))
        by_text(expected)
        screenshot(shot)

    launch("q3sharedprefs")
    type_name("Ali")
    press("Create", "Created: Ali", "q3-1-create")
    press("Read", "Read: Ali", "q3-2-read")
    type_name("Ahmed")
    press("Update", "Updated: Ahmed", "q3-3-update")
    # Close the app completely and open it again: the data must still be there
    shell(f"am force-stop {APPS['q3sharedprefs']}")
    launch("q3sharedprefs")
    press("Read", "Read: Ahmed", "q3-4-read-after-restart")
    press("Delete", "Deleted", "q3-5-delete")
    press("Read", "Read: No data found", "q3-6-read-after-delete")


def q4():
    launch("q4lifecycle")
    text_contains("onResume called")
    screenshot("q4-1-launch")
    shell("input keyevent KEYCODE_HOME")
    time.sleep(3)
    launch("q4lifecycle")
    text_contains("onRestart called")
    screenshot("q4-2-home-and-return")
    # Rotating the phone destroys and recreates the activity
    shell("settings put system accelerometer_rotation 0")
    shell("settings put system user_rotation 1")
    time.sleep(4)
    shell("settings put system user_rotation 0")
    time.sleep(4)
    text_contains("onDestroy called")
    screenshot("q4-3-after-rotation")
    print(shell("logcat -d -s Lifecycle:D"))


def q5():
    launch("q5retrofit")
    text_contains("Leanne Graham")  # first user returned by the web service
    screenshot("q5-retrofit-users")


def main():
    os.makedirs("screenshots", exist_ok=True)
    # Hide system "... isn't responding" pop-ups from the slow CI emulator.
    # Real app crashes are still detected through logcat below.
    shell("settings put global hide_error_dialogs 1")
    shell("wm dismiss-keyguard")
    for app in APPS:
        adb("install", "-r", f"apks/{app}.apk")
    time.sleep(30)  # let the freshly booted emulator settle

    failed = []
    for app, test in zip(APPS, (q1, q2, q3, q4, q5)):
        for attempt in (1, 2):
            shell("logcat -c")
            try:
                test()
                if "FATAL EXCEPTION" in shell("logcat -d -b crash"):
                    raise AssertionError("app crashed")
                print(f"PASS {test.__name__}")
                break
            except Exception as e:
                crash = shell("logcat -d -b crash")[-3000:]
                message = f"{e}\n{crash}".replace("%", "%25").replace("\r", "").replace("\n", "%0A")
                if attempt == 1:
                    print(f"::warning title={test.__name__} retried::{message}")
                else:
                    failed.append(test.__name__)
                    screenshot(f"{test.__name__}-FAILED")
                    print(f"::error title={test.__name__} failed::{message}")
            finally:
                shell(f"am force-stop {APPS[app]}")

    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
