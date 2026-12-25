#!/usr/bin/env python3
"""
LAN Movie Server — streams movies from a local folder to Android TV devices on the same LAN.

Pure standard library (no pip installs required). Provides:
  * UDP discovery on :39391 — replies to b"DISCOVER" with a JSON endpoint descriptor.
  * HTTP API on :8765
      GET /                      -> tiny HTML index
      GET /api/ping              -> JSON {"ok": true, "name": ..., "root": ...}
      GET /api/browse?path=<rel> -> JSON folder listing (relative paths, "/" = root)
      GET /media/<rel path>      -> file content with full HTTP Range support (206)

Usage:
  python server.py --dir "C:\\Users\\wnwnn\\Videos" --port 8765
  python server.py --dir D:\\Movies --name "Living Room PC"
"""

from __future__ import annotations

import argparse
import json
import os
import socket
import sys
import threading
import time
import urllib.parse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

DISCOVERY_PORT = 39391
MAGIC = b"DISCOVER"

VIDEO_EXTS = {".mkv", ".mp4", ".m4v", ".avi", ".mov", ".wmv", ".flv", ".webm",
              ".ts", ".m2ts", ".mpg", ".mpeg", ".vob", ".ogv", ".3gp"}
AUDIO_EXTS = {".mp3", ".flac", ".m4a", ".aac", ".ogg", ".opus", ".wav", ".wma"}

CONTENT_TYPES = {
    ".mkv": "video/x-matroska", ".mp4": "video/mp4", ".m4v": "video/mp4",
    ".avi": "video/x-msvideo", ".mov": "video/quicktime", ".wmv": "video/x-ms-wmv",
    ".flv": "video/x-flv", ".webm": "video/webm", ".ts": "video/mp2t",
    ".m2ts": "video/mp2t", ".mpg": "video/mpeg", ".mpeg": "video/mpeg",
    ".vob": "video/mpeg", ".ogv": "video/ogg", ".3gp": "video/3gpp",
    ".mp3": "audio/mpeg", ".flac": "audio/flac", ".m4a": "audio/mp4",
    ".aac": "audio/aac", ".ogg": "audio/ogg", ".opus": "audio/opus", ".wav": "audio/wav",
    ".srt": "application/x-subrip", ".ass": "text/x-ssa", ".ssa": "text/x-ssa", ".vtt": "text/vtt",
}


def lan_ip() -> str:
    """Best-effort detection of this machine's LAN IPv4 address."""
    s = None
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))  # no packets are actually sent
        return s.getsockname()[0]
    except OSError:
        try:
            return socket.gethostbyname(socket.gethostname())
        except OSError:
            return "127.0.0.1"
    finally:
        if s is not None:
            s.close()


def _join(rel: str, name: str) -> str:
    rel = rel.strip("/")
    return f"{rel}/{name}" if rel else name


class Library:
    """Resolves client-supplied relative paths to real files under ROOT, rejecting traversal."""

    def __init__(self, root: Path):
        self.root = root.resolve()

    def resolve(self, rel: str):
        rel = urllib.parse.unquote(rel).strip().lstrip("/").replace("\\", "/")
        candidate = (self.root / rel) if rel else self.root
        try:
            resolved = candidate.resolve()
            resolved.relative_to(self.root)
        except (ValueError, OSError):
            return None
        if not resolved.exists():
            return None
        return resolved


class Handler(BaseHTTPRequestHandler):
    server_version = "LANMovieServer/1.0"
    protocol_version = "HTTP/1.1"

    # Class attributes injected by main()
    library: Library
    server_name: str

    def log_message(self, fmt, *args):
        sys.stderr.write("[http] %s - %s\n" % (self.address_string(), fmt % args))

    def _cors(self):
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, HEAD, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Range, Content-Type")

    def _send_json(self, obj, code=200):
        body = json.dumps(obj).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self._cors()
        self.end_headers()
        if self.command != "HEAD":
            self.wfile.write(body)

    def _send_error_json(self, code, message):
        self._send_json({"error": message}, code=code)

    def do_OPTIONS(self):
        self.send_response(204)
        self._cors()
        self.send_header("Content-Length", "0")
        self.end_headers()

    def do_GET(self):
        self._route()

    def do_HEAD(self):
        self._route()

    def _route(self):
        parsed = urllib.parse.urlparse(self.path)
        route = parsed.path
        if route in ("/", "/index.html"):
            self._send_index()
        elif route == "/api/ping":
            self._send_json({"ok": True, "name": self.server_name, "root": str(self.library.root)})
        elif route == "/api/browse":
            qs = urllib.parse.parse_qs(parsed.query)
            self._send_browse(qs.get("path", [""])[0])
        elif route.startswith("/media/"):
            self._send_media(route[len("/media/"):])
        else:
            self._send_error_json(404, "Not found")

    def _send_index(self):
        html = (
            "<!doctype html><html><head><meta charset='utf-8'><title>LAN Movie Server</title></head>"
            "<body style='font-family:sans-serif;background:#111;color:#eee'>"
            "<h1>LAN Movie Server</h1>"
            "<p>Serving <b>%s</b> from <code>%s</code></p>"
            "<ul>%s</ul>"
            "</body></html>"
        ) % (self.server_name, self.library.root, self._index_items())
        body = html.encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "text/html; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self._cors()
        self.end_headers()
        if self.command != "HEAD":
            self.wfile.write(body)

    def _index_items(self):
        try:
            entries = sorted(self.library.root.iterdir(), key=lambda p: (p.is_file(), p.name.lower()))
        except OSError:
            return "<li>(cannot list root)</li>"
        out = []
        for e in entries:
            href = "/media/%s" % urllib.parse.quote(e.name)
            size = "" if e.is_dir() else " <small>(%d bytes)</small>" % e.stat().st_size
            out.append("<li><a style='color:#7EC8FF' href='%s'>%s</a>%s</li>" % (href, e.name, size))
        return "".join(out) or "<li>(empty)</li>"
    def _send_browse(self, rel: str):
        target = self.library.resolve(rel)
        if target is None or not target.is_dir():
            self._send_error_json(404, "Directory not found")
            return
        try:
            children = sorted(target.iterdir(), key=lambda p: (p.is_file(), p.name.lower()))
        except OSError as e:
            self._send_error_json(500, str(e))
            return
        entries = []
        for c in children:
            try:
                st = c.stat()
            except OSError:
                continue
            is_dir = c.is_dir()
            ext = c.suffix.lower()
            entries.append({
                "path": _join(rel, c.name),
                "name": c.name,
                "isDir": is_dir,
                "size": st.st_size,
                "mtime": st.st_mtime,
                "isMedia": (not is_dir) and (ext in VIDEO_EXTS or ext in AUDIO_EXTS),
            })
        self._send_json({"path": rel, "root": str(self.library.root), "entries": entries})

    def _send_media(self, rel: str):
        target = self.library.resolve(rel)
        if target is None or not target.is_file():
            self._send_error_json(404, "File not found")
            return
        size = target.stat().st_size
        ctype = CONTENT_TYPES.get(target.suffix.lower(), "application/octet-stream")
        start, end, status = 0, size - 1, 200
        range_header = self.headers.get("Range")
        if range_header:
            try:
                unit, _, spec = range_header.partition("=")
                if unit.strip().lower() != "bytes" or not spec.strip():
                    raise ValueError("unsupported Range")
                spec = spec.split(",")[0]  # single range only
                a, _, b = spec.partition("-")
                if not a.strip():
                    length = int(b) if b.strip() else 0
                    if length <= 0:
                        raise ValueError("bad suffix length")
                    start, end = max(0, size - length), size - 1
                else:
                    start = int(a)
                    end = int(b) if b.strip() else size - 1
                if start >= size or end >= size or start > end:
                    raise ValueError("range out of bounds")
                status = 206
            except ValueError:
                self.send_response(416)
                self.send_header("Content-Range", "bytes */%d" % size)
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
        length = end - start + 1 if size else 0
        self.send_response(status)
        self.send_header("Content-Type", ctype)
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("Content-Length", str(length))
        if status == 206:
            self.send_header("Content-Range", "bytes %d-%d/%d" % (start, end, size))
        self._cors()
        self.end_headers()
        if self.command == "HEAD" or length == 0:
            return
        try:
            with open(target, "rb") as f:
                f.seek(start)
                remaining = length
                while remaining > 0:
                    chunk = f.read(min(256 * 1024, remaining))
                    if not chunk:
                        break
                    self.wfile.write(chunk)
                    remaining -= len(chunk)
        except (BrokenPipeError, ConnectionResetError):
            pass  # client seeked away or cancelled

class DiscoveryThread(threading.Thread):
    """Listens for UDP "DISCOVER" broadcasts and replies with a JSON descriptor."""

    def __init__(self, server_name: str, http_port: int, root: Path, discovery_port: int = DISCOVERY_PORT):
        super().__init__(daemon=True)
        self.server_name = server_name
        self.http_port = http_port
        self.root = str(root)
        self.discovery_port = discovery_port

    def run(self):
        sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        sock.setsockopt(socket.SOL_SOCKET, socket.SO_BROADCAST, 1)
        try:
            sock.bind(("", self.discovery_port))
        except OSError as e:
            sys.stderr.write("[discovery] bind failed on udp/%d: %s\n" % (self.discovery_port, e))
            sock.close()
            return
        sys.stderr.write("[discovery] listening on udp/:%d\n" % self.discovery_port)
        while True:
            try:
                data, addr = sock.recvfrom(2048)
            except OSError:
                continue
            if data != MAGIC:
                continue
            payload = json.dumps({
                "type": "lan-movie-server",
                "name": self.server_name,
                "host": lan_ip(),
                "port": self.http_port,
                "root": self.root,
            })
            try:
                sock.sendto(payload.encode("utf-8"), addr)
            except OSError:
                pass


def main():
    ap = argparse.ArgumentParser(description="Stream movies from this PC to Android TV on the LAN")
    ap.add_argument("--dir", default=str(Path.home() / "Videos"), help="folder to serve (default: ~/Videos)")
    ap.add_argument("--port", type=int, default=8765, help="HTTP port (default 8765)")
    ap.add_argument("--name", default=socket.gethostname(), help="server name shown on the TV")
    ap.add_argument("--discovery-port", type=int, default=DISCOVERY_PORT,
                    help="UDP discovery port (default %d)" % DISCOVERY_PORT)
    args = ap.parse_args()

    root = Path(args.dir).expanduser()
    if not root.is_dir():
        sys.exit("Not a directory: %s" % root)

    Handler.library = Library(root)
    Handler.server_name = args.name

    ThreadingHTTPServer.allow_reuse_address = True
    httpd = ThreadingHTTPServer(("0.0.0.0", args.port), Handler)
    DiscoveryThread(args.name, args.port, root, args.discovery_port).start()

    print("=" * 62)
    print(" LAN Movie Server")
    print(" Serving   : %s" % root)
    print(" HTTP      : http://%s:%d" % (lan_ip(), args.port))
    print(" Discovery : udp/:%d" % args.discovery_port)
    print(" Stop with Ctrl+C")
    print("=" * 62)
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        print("\n Shutting down.")
    finally:
        httpd.server_close()


if __name__ == "__main__":
    main()