#!/usr/bin/env python3
"""
Script dong goi tu dong src/index.html va src/WebServer.java (GZip + Base64)
vao install_linux_mac.sh va manager.ps1 de dam bao dong bo 100%.

Cach dung:
  python3 scripts/build_bundle.py          # Cap nhat ma nhung vao .sh va .ps1
  python3 scripts/build_bundle.py --check  # Kiem tra dong bo byte-for-byte
"""

import base64
import gzip
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC_HTML = ROOT / "src" / "index.html"
SRC_JAVA = ROOT / "src" / "WebServer.java"
SH_FILE = ROOT / "install_linux_mac.sh"
PS_FILE = ROOT / "manager.ps1"


def encode_deterministic_gz_b64(path: pathlib.Path) -> str:
    raw = path.read_bytes()
    gz = gzip.compress(raw, compresslevel=9, mtime=0)
    return base64.b64encode(gz).decode("ascii")


def replace_assignment(text: str, pattern: str, replacement_line: str, label: str) -> str:
    new_text, count = re.subn(pattern, lambda _m: replacement_line, text, count=1, flags=re.MULTILINE)
    if count != 1:
        raise RuntimeError(f"Khong tim thay bien {label} de cap nhat!")
    return new_text


def main() -> int:
    check_only = "--check" in sys.argv[1:]

    if not SRC_HTML.is_file() or not SRC_JAVA.is_file():
        print("Loi: Thieu src/index.html hoac src/WebServer.java", file=sys.stderr)
        return 1

    html_b64 = encode_deterministic_gz_b64(SRC_HTML)
    java_b64 = encode_deterministic_gz_b64(SRC_JAVA)

    sh_orig = SH_FILE.read_text(encoding="utf-8")
    sh_next = replace_assignment(
        sh_orig,
        r'^INDEX_HTML_GZ_B64="[^"]*"$',
        f'INDEX_HTML_GZ_B64="{html_b64}"',
        "INDEX_HTML_GZ_B64 (sh)",
    )
    sh_next = replace_assignment(
        sh_next,
        r'^WEBSERVER_JAVA_GZ_B64="[^"]*"$',
        f'WEBSERVER_JAVA_GZ_B64="{java_b64}"',
        "WEBSERVER_JAVA_GZ_B64 (sh)",
    )

    ps_orig = PS_FILE.read_text(encoding="utf-8").replace("\r\n", "\n")
    ps_next = replace_assignment(
        ps_orig,
        r'^\$EmbeddedIndexHtmlB64 = "[^"]*"$',
        f'$EmbeddedIndexHtmlB64 = "{html_b64}"',
        "$EmbeddedIndexHtmlB64 (ps1)",
    )
    ps_next = replace_assignment(
        ps_next,
        r'^\$EmbeddedWebServerJavaB64 = "[^"]*"$',
        f'$EmbeddedWebServerJavaB64 = "{java_b64}"',
        "$EmbeddedWebServerJavaB64 (ps1)",
    )

    if check_only:
        sh_ok = sh_orig == sh_next
        ps_ok = ps_orig == ps_next
        if sh_ok and ps_ok:
            print(f"BUNDLE_SYNC_OK (HTML b64={len(html_b64)} chars, JAVA b64={len(java_b64)} chars)")
            return 0
        print(f"BUNDLE_OUT_OF_SYNC: sh_ok={sh_ok}, ps_ok={ps_ok}", file=sys.stderr)
        return 1

    SH_FILE.write_bytes(sh_next.encode("utf-8"))
    PS_FILE.write_bytes(ps_next.replace("\n", "\r\n").encode("utf-8"))
    print(f"Da cap nhat dong bo ma nhung vao {SH_FILE.name} va {PS_FILE.name}!")
    print(f" - src/index.html     -> {len(html_b64)} ky tu Base64")
    print(f" - src/WebServer.java -> {len(java_b64)} ky tu Base64")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
