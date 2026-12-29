"""Run on a disposable, clean Android emulator with the preview APK installed."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

def adb(*args):
    return subprocess.check_output(["adb", "shell", *args], text=True)

def find(label):
    for attempt in range(3):
        time.sleep(.5)
        adb("uiautomator", "dump", "/sdcard/tree.xml")
        nodes = list(ET.fromstring(adb("cat", "/sdcard/tree.xml")).iter("node"))
        for node in nodes:
            if label.casefold() == node.get("text","").casefold() or label == node.get("content-desc") or node.get("content-desc", "").startswith(label+","):
                return node
    raise AssertionError((label, [(n.get("text"),n.get("content-desc")) for n in nodes][:20]))

def tap(label):
    node=find(label)
    x,y,r,b=map(int,re.findall(r"\d+",node.get("bounds")))
    adb("input","tap",str((x+r)//2),str((y+b)//2))
    print("Tapped",label,flush=True)

adb("am","start","-W","-n","app.mission.grid416.preview/app.mission.grid416.WidgetCheck")
find("0 / 86,736")
tap("157")
find("157 / 86,736")
tap("157")
find("0 / 86,736")
print(adb("logcat","-d","-s","MissionCheck:I"))
adb("input","keyevent","4")
time.sleep(1)
adb("am","start","-W","-n","app.mission.grid416.preview/app.mission.grid416.Main")
find("0 / 86,736")
tap("157")
find("157 / 86,736")
tap("Mission 416  ⋮")
tap("Statistics")
find("History")
adb("input","keyevent","4")
tap("Mission 416  ⋮")
tap("More")
tap("Undo last change")
find("0 / 86,736")
tap("Mission 416  ⋮")
tap("Smart Sum")
time.sleep(1)
adb("input","text","500")
tap("OK")
tap("Fewest cells")
tap("Mark cells")
find("500 / 86,736")
tap("Mission 416  ⋮")
tap("Settings")
tap("Colour")
tap("Blue")
find("500 / 86,736")
print("Device checks passed")
