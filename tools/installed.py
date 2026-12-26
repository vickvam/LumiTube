"""Smoke test the actual signed APK, from a clean emulator with no accounts."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

folder=Path("evidence")
folder.mkdir(exist_ok=True)
def adb(*args):
    return subprocess.check_output(["adb",*map(str,args)],timeout=25)
def shell(*args):
    return adb("shell",*args).decode().strip()
def snap(name):
    (folder/(name+".png")).write_bytes(adb("exec-out","screencap","-p"))
def tree():
    shell("uiautomator","dump","/sdcard/lumi.xml")
    data=adb("exec-out","cat","/sdcard/lumi.xml")
    (folder/"last.xml").write_bytes(data)
    return list(ET.fromstring(data).iter("node"))
def find(label,tries=4):
    for _ in range(tries):
        for node in tree():
            if label in (node.get("text"),node.get("content-desc")):
                return node
        time.sleep(1)
    raise RuntimeError(label)
def tap(node):
    a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds")))
    shell("input","tap",(a+c)//2,(b+d)//2)
def launch():
    print(shell("am","start","-W","id.lumitube/.MainActivity"))
    tap(find("Pengaturan",8))
def switch():
    nodes=tree()
    title=next(n for n in nodes if n.get("text")=="Mode Ringan")
    def center(n):
        a,b,c,d=map(int,re.findall(r"\d+",n.get("bounds")))
        return (b+d)//2
    return min((n for n in nodes if n.get("checkable")=="true"),key=lambda n:abs(center(n)-center(title)))
try:
    launch()
    find("Mode Ringan")
    snap("settings")
    assert switch().get("checked")=="false"
    tap(switch())
    assert switch().get("checked")=="true"
    time.sleep(2)
    shell("am","force-stop","id.lumitube")
    launch()
    assert switch().get("checked")=="true"
    print("Mode Ringan persisted on cold restart",flush=True)
    w,h=map(int,re.findall(r"\d+",shell("wm","size"))[-2:])
    for _ in range(2):
        shell("input","swipe",w//2,h*3//4,w//2,h//4,450)
    tap(find("Cek update"))
    time.sleep(4)
    shell("input","swipe",w//2,h*3//4,w//2,h//4,450)
    snap("update")
    find("Tidak ada APK lebih baru.",8)
    print("Release feed verified, installed version current")
finally:
    snap("last")
