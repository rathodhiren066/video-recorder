#!/usr/bin/env python3
"""Point the site's front page at a build.

Usage: python3 tools/set-newest.py 8.33

Edits only the marked block in index.html, refuses to run if the APK is not in the
repo folder, and refuses if the marker block is missing or duplicated.
"""
import pathlib
import re
import sys

if len(sys.argv) != 2:
    sys.exit("usage: set-newest.py <version>")

version = sys.argv[1].strip()
root = pathlib.Path(__file__).resolve().parent.parent
apk = root / ("AccessibleVideoRecorder-%s.apk" % version)
page = root / "index.html"

if not apk.is_file():
    sys.exit("refusing: %s is not in the repo folder" % apk.name)

text = page.read_text(encoding="utf-8")
block = (
    "<!-- newest-build -->\n"
    '<p class="newest">Newest build: version %s.</p>\n'
    '<p><a class="download" href="%s">Download Accessible Video Recorder version %s (APK)</a></p>\n'
    "<!-- /newest-build -->" % (version, apk.name, version)
)
new, count = re.subn(r"<!-- newest-build -->.*?<!-- /newest-build -->", block, text, flags=re.S)
if count != 1:
    sys.exit("refusing: the newest-build marker appears %d times, expected once" % count)

page.write_text(new, encoding="utf-8")
print("index.html now names %s and links %s" % (version, apk.name))
