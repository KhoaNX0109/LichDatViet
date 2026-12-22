"""Measure month navigation on one adb target after installing the debug APK."""
import datetime
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import time
from xml.etree import ElementTree

PACKAGE = "vn.lichdatviet"
OUT = Path("build/performance") / datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
OUT.mkdir(parents=True, exist_ok=True)
ADB = ["adb"] + (["-s", os.environ["ANDROID_SERIAL"]] if os.environ.get("ANDROID_SERIAL") else [])


def adb(*args):
    return subprocess.check_output(ADB + list(args), timeout=35).decode("utf-8", "replace")


def tree(step):
    for _ in range(3):
        raw = adb("exec-out", "uiautomator", "dump", "/dev/tty")
        if "<hierarchy" in raw and "</hierarchy>" in raw:
            root = ElementTree.fromstring(raw[raw.index("<hierarchy"):raw.index("</hierarchy>")+12])
            if any(n.get("package") == PACKAGE for n in root.iter("node")):
                (OUT / (step + ".xml")).write_bytes(ElementTree.tostring(root, encoding="utf-8"))
                return root
        time.sleep(1)
    raise RuntimeError("Calendar not visible")


def tap(root, desc):
    node = next(n for n in root.iter("node") if n.get("content-desc") == desc and n.get("enabled") == "true")
    x1,y1,x2,y2 = map(int,re.findall(r"\d+",node.get("bounds")))
    adb("shell","input","tap",str((x1+x2)//2),str((y1+y2)//2))
    time.sleep(.4)


def bounds(node):
    return tuple(map(int, re.findall(r"\d+",node.get("bounds"))))


def choose_setting(text):
    for attempt in range(12):
        root=tree(f"settings-{text}-{attempt}")
        scroll=next(n for n in root.iter("node") if n.get("class")=="android.widget.ScrollView")
        x1,y1,x2,y2=bounds(scroll)
        for n in root.iter("node"):
            if n.get("text")==text and n.get("clickable")=="true":
                left,top,right,bottom=bounds(n)
                if bottom-top>40:
                    adb("shell","input","tap",str((left+right)//2),str((top+bottom)//2))
                    time.sleep(.6)
                    return
        mid=str((x1+x2)//2)
        adb("shell","input","swipe",mid,str(y1+3*(y2-y1)//4),mid,str(y1+(y2-y1)//4),"350")
    raise RuntimeError("Missing setting: "+text)


def large_font_emulator():
    # Use only on the disposable emulator provisioned by the CI workflow.
    if adb("shell","getprop","ro.kernel.qemu").strip()!="1" or os.getenv("GITHUB_ACTIONS")!="true":
        raise RuntimeError("Large-font scenario needs an ephemeral CI emulator")
    adb("shell","wm","size","720x1600")
    adb("shell","wm","density","360")
    adb("shell","settings","put","system","font_scale","2.0")
    time.sleep(2)
    adb("shell","am","force-stop",PACKAGE)
    adb("shell","am","start","-W","-n",PACKAGE+"/.MainActivity")
    choose_setting("Cài đặt")
    choose_setting("Rất lớn")
    choose_setting("Có chân")
    adb("shell","input","keyevent","KEYCODE_BACK")
    time.sleep(1)
    adb("shell","am","force-stop",PACKAGE)
    adb("shell","am","start","-W","-n",PACKAGE+"/.MainActivity")
    tap(tree("large-day"),"Tháng")
    root=tree("large-month")
    (OUT/"large-month.png").write_bytes(subprocess.check_output(ADB+["exec-out","screencap","-p"]))
    items={n.get("text"):bounds(n) for n in root.iter("node") if n.get("bounds")}
    headers=["T2","T3","T4","T5","T6","T7","CN"]
    if not all(h in items for h in headers) or len({items[h][0] for h in headers})!=7:
        raise RuntimeError("Missing seven-column month grid")
    tabs=[items[h] for h in ("Ngày","Tháng","Năm")]
    if len({(t[1],t[3]) for t in tabs})!=1:
        raise RuntimeError("Tab heights differ under enlarged font")


def main():
    info = adb("shell","getprop","ro.product.model") + adb("shell","getprop","ro.build.version.release")
    (OUT/"target.txt").write_text(info+"Debug, month view, 4 next and 4 previous taps",encoding="utf-8")
    adb("shell","am","force-stop",PACKAGE)
    launch = adb("shell","am","start","-W","-n",PACKAGE+"/.MainActivity")
    (OUT/"launch.txt").write_text(launch,encoding="utf-8")
    tap(tree("day"),"Tháng")
    root=tree("month")
    adb("shell","dumpsys","gfxinfo",PACKAGE,"reset")
    for i,desc in enumerate(["Tháng sau"]*4+["Tháng trước"]*4):
        tap(root,desc)
        changed=tree("step-"+str(i))
        month=lambda ui: next(n.get("text") for n in ui.iter("node") if (n.get("text") or "").startswith("Tháng ") and " · " in n.get("text"))
        if month(root)==month(changed):
            raise RuntimeError("Month did not change")
        root=changed
    for name,cmd in [("gfxinfo",["gfxinfo",PACKAGE]),("frames",["gfxinfo",PACKAGE,"framestats"]),("memory",["meminfo",PACKAGE])]:
        data=adb("shell","dumpsys",*cmd)
        (OUT/(name+".txt")).write_text(data,encoding="utf-8")
        if name=="gfxinfo":
            print(data[:1200])
            if not re.search(r"Total frames rendered:\s*[1-9]",data):
                raise RuntimeError("No frame evidence from device")
    (OUT/"month.png").write_bytes(subprocess.check_output(ADB+["exec-out","screencap","-p"]))


if __name__=="__main__":
    if not shutil.which("adb"):
        raise SystemExit("Android platform-tools missing: adb is unavailable")
    if "--large-font-emulator" in sys.argv:
        large_font_emulator()
    else:
        main()
