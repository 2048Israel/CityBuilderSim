#!/bin/sh
# SAVE1: default releases keep native cities; historical pairs are immutable.
# Called after the checked merge, including a dry run. No live game files are used.
set -eu
CAPTURE=1; if [ "${1:-}" = --policy ]; then CAPTURE=0; shift; fi
GV=src/main/java/ham/citybuildersim/GameVersion.java
field() { sed -n "s/^ *public static final int $1 = \([0-9]*\);.*/\1/p" "$GV"; }
FORMAT=$(field SAVE_FORMAT); FLOOR=$(field OLDEST_LOADABLE_FORMAT); LAUNCH=$(field LAUNCH_SAVE_FORMAT)
ROOT=src/main/resources/save-fixtures
OLD=${1:-HEAD}; OLD_LAUNCH=$(git show "$OLD:$GV" | sed -n 's/^ *public static final int LAUNCH_SAVE_FORMAT = \([0-9]*\);.*/\1/p')
CHANGED=$(git diff --no-renames --name-only --diff-filter=MDT "$OLD" -- "$ROOT" | sed "\|^$ROOT/demo-format$|d")
[ -z "$CHANGED" ] || { echo "save fixtures: historical fixtures cannot change: $CHANGED"; exit 1; }
[ -n "$FORMAT" ] && [ -n "$FLOOR" ] && [ -n "$LAUNCH" ] || { echo 'save fixtures: missing format policy'; exit 1; }
if [ "${OLD_LAUNCH:-0}" != 0 ]; then
    [ "$LAUNCH" = "$OLD_LAUNCH" ] || { echo 'save fixtures: the launch floor cannot change'; exit 1; }
elif [ "$LAUNCH" != 0 ]; then
    DEMO=$(git show "$OLD:$ROOT/demo-format" 2>/dev/null || :)
    [ "$LAUNCH" = "$DEMO" ] || { echo 'save fixtures: launch must carry the last free demo format'; exit 1; }
fi
[ "$LAUNCH" = 0 ] || [ "$FLOOR" = "$LAUNCH" ] || { echo 'save fixtures: oldest loadable must equal the pinned launch floor'; exit 1; }
[ "$CAPTURE" = 1 ] || exit 0
if [ ! -d "$ROOT/$FORMAT" ]; then
    SCRATCH=$(mktemp -d "${TEMP:-/tmp}/cbs-save-fixtures-XXXXXXXX")
    trap 'rm -rf "$SCRATCH"' EXIT HUP INT TERM
    HOME_ARG=$SCRATCH
    case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*)
        HOME_ARG=$(cygpath -m "$SCRATCH")
        # Wait on the counter stream itself; no probe JVM starts above 85%.
        powershell.exe -NoProfile -NonInteractive -Command 'Get-Counter "\Memory\% Committed Bytes In Use" -Continuous | Where-Object { $_.CounterSamples.CookedValue -le 85 } | Select-Object -First 1 | Out-Null'
        SEP=';' ;; *) SEP=':' ;;
    esac
    CP="target/classes$SEP$(cat target/classpath.txt)"
    APPDATA="$HOME_ARG" java -Duser.home="$HOME_ARG" -cp "$CP" ham.citybuildersim.SaveCompatibilityCheck --capture "$ROOT/$FORMAT" & PID=$!
    echo "save fixtures: capture PID $PID"
    wait "$PID"
fi
# No overwrite is allowed, including a partial pair left by a failed capture.
for FILE in manifest.json young-save.json.gz young-history.json.gz grown-save.json.gz grown-history.json.gz; do
    [ -s "$ROOT/$FORMAT/$FILE" ] || { echo "save fixtures: incomplete native pair ($FILE)"; exit 1; }
done
if [ "$LAUNCH" = 0 ]; then printf '%s\n' "$FORMAT" > "$ROOT/demo-format"; fi
git add -- "$ROOT"
echo "save fixtures: native format $FORMAT retained"
