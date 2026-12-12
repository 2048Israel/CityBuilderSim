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
CHANGED=$(git diff --no-renames --name-only --diff-filter=MDT "$OLD" -- "$ROOT" src/main/resources/save-regressions)
[ -z "$CHANGED" ] || { echo "save fixtures: historical fixtures cannot change: $CHANGED"; exit 1; }
[ -n "$FORMAT" ] && [ -n "$FLOOR" ] && [ -n "$LAUNCH" ] || { echo 'save fixtures: missing format policy'; exit 1; }
if [ "${OLD_LAUNCH:-0}" != 0 ]; then
    [ "$LAUNCH" = "$OLD_LAUNCH" ] || { echo 'save fixtures: the launch floor cannot change'; exit 1; }
elif [ "$LAUNCH" != 0 ]; then
    RECORD=docs/steam/distributed-demo.tsv
    entry() { awk -F '\t' -v key="$1" '$1 == key { if (found++) exit 1; value=$2 } END { if (found != 1) exit 1; print value }' "$RECORD" 2>/dev/null || :; }
    DEMO=$(entry format); BUILD=$(entry build); ARTIFACT=$(entry artifact-sha256)
    BUILD_TYPE=$(git cat-file -t "$BUILD" 2>/dev/null || :)
    PRODUCED=$(git show "$BUILD:$GV" 2>/dev/null | sed -n 's/^ *public static final int SAVE_FORMAT = \([0-9]*\);.*/\1/p')
    if ! printf '%s\n' "$DEMO" | grep -Eq '^[1-9][0-9]*$' || ! printf '%s\n' "$BUILD" | grep -Eq '^[0-9a-f]{40}$' \
        || [ "$BUILD_TYPE" != commit ] || ! printf '%s\n' "$ARTIFACT" | grep -Eq '^[0-9a-fA-F]{64}$' || [ "$PRODUCED" != "$DEMO" ]; then
        echo "save fixtures: distributed demo record missing or inconsistent: $RECORD (format, producing build, artifact-sha256)"; exit 1
    fi
    [ "$LAUNCH" = "$DEMO" ] || { echo 'save fixtures: launch must carry the distributed free demo format'; exit 1; }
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
git add -- "$ROOT"
echo "save fixtures: native format $FORMAT retained"
