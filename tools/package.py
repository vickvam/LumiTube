"""Prepare ABI packages and apply separately generated Android signatures.

Private material never enters CI. Only the public signing blocks and checksums
are in the release record. Reject any input drift before publication.
"""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
from subprocess import run
from zipfile import ZipFile

parser = argparse.ArgumentParser()
parser.add_argument("source", type=Path)
parser.add_argument("record", type=Path)
parser.add_argument("--vault", type=Path, help="local signing directory only")
parser.add_argument("--run", type=int)
parser.add_argument("--commit")
args = parser.parse_args()
tools = Path(os.environ["ANDROID_HOME"]) / "build-tools/35.0.0"
out = Path("dist")
out.mkdir(exist_ok=True)

def digest(data):
    return hashlib.sha256(data).hexdigest()

def execute(*cmd):
    run(cmd, check=True)

unsigned = args.source.read_bytes()
if args.vault:
    assert args.run and args.commit
    record = dict(run=args.run, commit=args.commit, source=digest(unsigned), files={})
else:
    record = json.loads(args.record.read_text())
if record["source"] != digest(unsigned):
    raise ValueError("Unexpected build artifact")

# Copy local records unchanged, then rebuild the central directory with
# adjusted offsets. Android zipalign handles the page layout afterwards.
def filter_abi(abi, path):
    import struct
    with ZipFile(args.source) as z:
        entries = sorted(z.infolist(), key=lambda e:e.header_offset)
        cd = z.start_dir
        by_offset = {}
        for _ in entries:
            if unsigned[cd:cd+4] != b'PK\x01\x02':
                raise ValueError("Unsupported ZIP layout")
            size = 46 + sum(struct.unpack_from('<HHH',unsigned,cd+28))
            by_offset[struct.unpack_from('<I',unsigned,cd+42)[0]] = unsigned[cd:cd+size]
            cd += size
        with path.open("wb") as dest:
            directory = []
            for i,item in enumerate(entries):
                if item.filename.startswith("lib/") and not item.filename.startswith("lib/"+abi+"/"):
                    continue
                end = entries[i+1].header_offset if i+1<len(entries) else z.start_dir
                raw = by_offset[item.header_offset]
                directory.append(raw[:42]+struct.pack("<I",dest.tell())+raw[46:])
                dest.write(unsigned[item.header_offset:end])
            start = dest.tell()
            dest.write(b"".join(directory))
            dest.write(struct.pack("<4sHHHHIIH",b"PK\x05\x06",0,0,len(directory),len(directory),dest.tell()-start,start,0))

checks = []
for abi in ("universal","arm64-v8a","armeabi-v7a","x86_64"):
    name = "LumiTube-v0.1.0-"+abi+".apk"
    apk = out / name
    source = args.source
    if abi!="universal":
        filter_abi(abi,Path("filtered.zip"))
        source = Path("aligned.zip")
        execute(tools/"zipalign","-f","-P","16","4","filtered.zip",source)
    data = source.read_bytes()
    with ZipFile(source) as z:
        offset = z.start_dir
        if z.testzip() is not None: raise ValueError("Broken APK")
    if args.vault:
        execute(tools/"apksigner","sign","--ks",args.vault/"LumiTube.p12",
                "--ks-pass","file:"+str(args.vault/"pass"),"--v1-signing-enabled","false",
                "--alignment-preserved","true","--v4-signing-enabled","false","--out",apk,source)
        signed = apk.read_bytes()
        with ZipFile(apk) as z:
            block = signed[offset:z.start_dir]
        record["files"][abi] = dict(block=base64.b64encode(block).decode(),sha256=digest(signed))
    else:
        block = base64.b64decode(record["files"][abi]["block"])
        import struct
        if data[-22:-18]!=b'PK\x05\x06': raise ValueError("Unsupported archive")
        apk.write_bytes(data[:offset]+block+data[offset:-6]+struct.pack("<I",offset+len(block))+data[-2:])
    checksum = digest(apk.read_bytes())
    if checksum != record["files"][abi]["sha256"]: raise ValueError("Signed APK mismatch")
    execute(tools/"apksigner","verify","--verbose",apk)
    execute(tools/"zipalign","-c","-P","16","4",apk)
    checks.append(checksum+"  "+name)
if args.vault:
    args.record.write_text(json.dumps(record,indent=2)+"\n")
(out/"SHA256SUMS.txt").write_text("\n".join(checks)+"\n")
