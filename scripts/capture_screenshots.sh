#!/usr/bin/env bash
# Captures the README screenshots from an Android TV emulator (1080p) through adb.
# Needs adb and ImageMagick.
#
#   WAIT=20 scripts/capture_screenshots.sh   # slow emulator: more time for pages to load
#   QUERY=matrix scripts/capture_screenshots.sh
set -euo pipefail

DEVICE="${ADB_DEVICE:-emulator-5554}"
WAIT="${WAIT:-6}"
QUERY="${QUERY:-batman}"
PKG="com.halil.ozel.movieparadise"
OUT_DIR="${OUT_DIR:-$(cd "$(dirname "$0")/.." && pwd)/screenshots}"

UP=19; DOWN=20; LEFT=21; RIGHT=22; OK=66; BACK=4

adb_cmd() { adb -s "$DEVICE" "$@"; }
keys() { for key in "$@"; do adb_cmd shell input keyevent "$key"; sleep 0.5; done; }
# Waits for images and animations, then saves the screen.
shot() {
  sleep "$WAIT"
  adb_cmd exec-out screencap -p | convert png:- -resize 1600x -quality 86 "$OUT_DIR/$1.jpg"
  echo "$1.jpg"
}

launch() {
  adb_cmd shell am force-stop "$PKG"
  adb_cmd shell am start -n "$PKG/.ui.main.MainActivity" > /dev/null
  sleep "$WAIT"
}

mkdir -p "$OUT_DIR"

launch
shot navigation
keys $RIGHT
shot home

keys $OK
shot detail
keys $DOWN $OK
shot genre
keys $BACK
sleep "$WAIT"
keys $DOWN   # titles with a "Where to Watch" row need one more
shot detail_cast
keys $OK
shot person

launch
keys $LEFT $UP $OK
sleep "$WAIT"
adb_cmd shell input text "$QUERY"
sleep "$WAIT"
keys $OK
shot search
