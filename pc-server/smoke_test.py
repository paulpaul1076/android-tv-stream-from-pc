#!/usr/bin/env python3
"""Smoke test for server.py — exercises ping/browse/range/traversal/HEAD/UDP discovery."""
import json
import os
import socket
import subprocess
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
PORT = 8799
DPORT = 39399
BASE = "http://127.0.0.1:%d" % PORT
ROOT = HERE / "_smoke_root"

passed = 0
failed = 0


def check(name, cond):
    global passed, failed
    if cond:
        passed += 1
        print("PASS  %s" % name)
    else:
        failed += 1
        print("FAIL  %s" % name)


def setup():
    ROOT.mkdir(exist_ok=True)
    (ROOT / "movies").mkdir(exist_ok=True)
    payload = bytes(range(256)) * 64  # 16 KiB
    (ROOT / "movies" / "clip.mp4").write_bytes(payload)
    (ROOT / "notes.txt").write_text("hello", encoding="utf-8")


def http(method, path, headers=None):
    req = urllib.request.Request(BASE + path, method=method, headers=headers or {})
    try:
        with urllib.request.urlopen(req, timeout=5) as r:
            return r.status, dict(r.headers), r.read()
    except urllib.error.HTTPError as e:
        return e.code, dict(e.headers or {}), e.read()


def udp_discover():
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    s.settimeout(5)
    s.sendto(b"DISCOVER", ("127.0.0.1", DPORT))
    data, _ = s.recvfrom(4096)
    s.close()
    return json.loads(data.decode("utf-8"))


def main():
    setup()
    env = dict(os.environ, PYTHONIOENCODING="utf-8")
    proc = subprocess.Popen(
        [sys.executable, str(HERE / "server.py"), "--dir", str(ROOT),
         "--port", str(PORT), "--name", "smoke-test", "--discovery-port", str(DPORT)],
        env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    time.sleep(1.5)
    try:
        code, _, body = http("GET", "/api/ping")
        check("ping 200", code == 200)
        check("ping payload", json.loads(body).get("ok") is True)

        code, _, body = http("GET", "/api/browse?path=")
        check("browse root 200", code == 200)
        entries = json.loads(body).get("entries", [])
        names = {e["name"]: e for e in entries}
        check("root lists movies dir", names.get("movies", {}).get("isDir") is True)
        check("root has camelCase isMedia on file", names.get("notes.txt") is not None
              and names["notes.txt"].get("isMedia") is False)

        code, _, body = http("GET", "/api/browse?path=movies")
        entries = json.loads(body).get("entries", [])
        names = {e["name"]: e for e in entries}
        check("subfolder clip.mp4 is media", names.get("clip.mp4", {}).get("isMedia") is True)
        check("subfolder clip.mp4 size", names.get("clip.mp4", {}).get("size") == 256 * 64)

        code, _, body = http("GET", "/media/movies/clip.mp4", {"Range": "bytes=0-1023"})
        check("range 206", code == 206)
        check("range length", len(body) == 1024)

        code, _, _ = http("GET", "/media/movies/clip.mp4", {"Range": "bytes=999999999-"})
        check("bad range 416", code == 416)

        code, _, body = http("HEAD", "/media/movies/clip.mp4")
        check("HEAD ok", code == 200 and body == b"")

        code, _, _ = http("GET", "/media/../../windows/win.ini")
        check("traversal rejected", code in (400, 404))

        code, _, body = http("GET", "/")
        check("index html 200", code == 200 and b"LAN Movie Server" in body)

        try:
            info = udp_discover()
            check("udp discovery type", info.get("type") == "lan-movie-server")
            check("udp discovery port", info.get("port") == PORT)
        except socket.timeout:
            check("udp discovery reply", False)
    finally:
        proc.terminate()
        try:
            proc.wait(timeout=5)
        except subprocess.TimeoutExpired:
            proc.kill()

    print("\n%d passed, %d failed" % (passed, failed))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())