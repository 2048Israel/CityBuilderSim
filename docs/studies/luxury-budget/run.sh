#!/usr/bin/env bash
# The luxury-budget study's runs (docs/studies/luxury-budget.md), LS1's run.sh with LQ1's probe.
#
#   docs/studies/luxury-budget/run.sh OUT NAME [LongPlaytest's arguments...]
#
# Observes advanced primary months just after simulation, as the original study;
# an OUT-only harness copy adds the hook. The tree is untouched.
# Defaults preserve the original study: MONTHS=4000, SEED=0, FOUNDED=today (all fitted).
# CBS_EARTH/CBS_WORLD name the baked data; FOUNDED=1900 selects the later historical-mode diagnostic.
# PATCH optionally prepends compiled prototype sources/resources; JOPTS adds flags.
# After batch-check.sh, run from the root with a fresh OUT for each model.
# Writes OUT/NAME-{city,cells}.csv and OUT/NAME.log; cities use TempDirs only.
set -euo pipefail
OUT=$1; NAME=$2; shift 2
MONTHS=${MONTHS:-4000}; SEED=${SEED:-0}; FOUNDED=${FOUNDED:-today}
SEP=":"; case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";"; mkdir -p "$OUT"; OUT=$(cygpath -m "$OUT");; esac
HERE=docs/studies/luxury-budget
mkdir -p "$OUT/classes" "$OUT/probe" "$OUT/src" "$OUT/tmp/$NAME"
DEPS=$(cat target/classpath.txt)
# A snapshot, so compiling the tree while the runs go cannot reach them.
[ -f "$OUT/classes/ham/citybuildersim/Game.class" ] || cp -r target/classes/. "$OUT/classes/"
CP="$OUT/classes$SEP$DEPS"
if [ -n "${PATCH:-}" ]; then
    if [ ! -d "$OUT/proto" ]; then
        rm -rf "$OUT/proto-src"; mkdir -p "$OUT/proto-src"
        for f in $(sed -n 's|^+++ b/||p' "$PATCH"); do mkdir -p "$OUT/proto-src/$(dirname "$f")"; cp "$f" "$OUT/proto-src/$f"; done
        patch -s -p1 -d "$OUT/proto-src" < "$PATCH"
        mkdir -p "$OUT/proto"
        J=$(find "$OUT/proto-src" -name '*.java'); [ -z "$J" ] || javac -nowarn -d "$OUT/proto" -cp "$CP" $J
        # ...and a patched resource (buildings.json) goes to the class path's root, ahead of the snapshot's.
        [ ! -d "$OUT/proto-src/src/main/resources" ] || cp -r "$OUT/proto-src/src/main/resources/." "$OUT/proto/"
    fi
    CP="$OUT/proto$SEP$CP"
fi
if [ ! -f "$OUT/probe/ham/citybuildersim/LuxuryRun.class" ]; then
    SOURCE=src/main/java/ham/citybuildersim/LongPlaytest.java
    [ "$(grep -c 'int completed = g.simulateMonths(1);' "$SOURCE")" = 1 ] || { echo 'Luxury probe anchor is not unique' >&2; exit 1; }
    sed '/int completed = g.simulateMonths(1);/a\
            if (g.getMonth() > before) LuxuryRun.observe(g);' "$SOURCE" > "$OUT/src/LongPlaytest.java"
    cat > "$OUT/src/LuxuryRun.java" <<'JAVA'
package ham.citybuildersim;
public class LuxuryRun {
    static Game primary; static int last = -1;
    static void observe(Game g) {
        if (g != primary || g.getMonth() <= last) return;
        last = g.getMonth(); LuxuryProbe.month(g);
    }
    public static void main(String[] args) throws Exception {
        LongPlaytest.primaryCreated = g -> { primary = g; if (last < 0) last = g.getMonth(); };
        LongPlaytest.passiveObserver = (g, before) -> { if (!before) observe(g); };
        LongPlaytest.main(args);
    }
}
JAVA
    javac -nowarn -d "$OUT/probe" -cp "$CP" "$OUT/src/LongPlaytest.java" "$OUT/src/LuxuryRun.java" "$HERE/LuxuryProbe.java"
fi
DATA=""
[ -n "${CBS_EARTH:-}" ] && DATA="$DATA -Dcbs.earth=$CBS_EARTH"
[ -n "${CBS_WORLD:-}" ] && DATA="$DATA -Dcbs.world=$CBS_WORLD"
rc=0
java -Xmx3g "-Djava.io.tmpdir=$OUT/tmp/$NAME" -Dplaytest.founded="$FOUNDED" $DATA ${JOPTS:-} -Dplaytest.months="$MONTHS" -Dplaytest.seed="$SEED" \
    -Dluxury.out="$OUT/$NAME" -cp "$OUT/probe$SEP$CP" ham.citybuildersim.LuxuryRun "$@" \
    > "$OUT/$NAME.log" 2>&1 || rc=$?
echo "$NAME exit $rc"
exit "$rc"
