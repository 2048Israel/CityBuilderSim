#!/bin/sh
# Throwaway origin and stub suite; the production red judge uses Java. Run after changes to ship.sh or tools/gate.sh.
# Optional checkout argument. CBS_SHIPTEST_DIR names the area, CBS_SHIPTEST_KEEP=1 keeps it,
# CBS_SHIPTEST_SH chooses the shell. Exit status counts failed cases.
# WHY (BP1, GF1): publication defects must be reproduced without publishing the repository. (YS1, 2026-12-11) On the box a red
# run's clones filled its /tmp, a 15 GB RAM disk with a quota, and every case after failed: never a tmpfs, and a gate's red run on
# the box keeps out.txt and its fail-N.txt in the run's directory and removes the area.

KEEP_IN=${CBS_GATE_ON_BOX:+${CBS_GATE_RUN:-}}
unset CBS_SHIP_COPY CBS_SHIP_HOME CBS_SHIP_OWNER CBS_GATE_RUN CBS_GATE_SCRIPT CBS_GATE_DIRECTORY CBS_GATE_NUMBER CBS_KNOWN_REDS CBS_REJUDGE BUS_EXIT CBS_GATE_ON_BOX CBS_GATE_RELAY CBS_BOX_SERVE ENS_PART ENS_YIELD CBS_COST_MARGIN
SRC=$(cd "${1:-.}" && pwd) || exit 2
[ -f "$SRC/ship.sh" ] || { echo "selftest: no ship.sh in $SRC"; exit 2; }
AREA=${TEMP:-/tmp}; [ "$(stat -f -c %T "$AREA" 2>/dev/null)" != tmpfs ] || { AREA=$HOME/cbs/scratch; mkdir -p "$AREA"; }
TA=${CBS_SHIPTEST_DIR:-$(mktemp -d "$AREA/cbs-ship-selftest-XXXXXXXX")}
mkdir -p "$(dirname "$TA")" && TA=$(cd "$(dirname "$TA")" && pwd)/$(basename "$TA")
if [ -e "$TA" ] && [ ! -d "$TA/origin.git" ] && [ -n "$(ls -A "$TA" 2>/dev/null)" ]; then
    echo "selftest: $TA exists and is not a selftest area: name another with CBS_SHIPTEST_DIR"; exit 2
fi
export CBS_SELFTEST=1 CBS_BUS="$TA/no-bus-here" BUS_LOG="$TA/bus.log" CBS_GATE_HOST=   # BW1: no case reaches MemWatch's real bus; GB1: nor the gate box
FAILS=0; N=0
ok() { N=$((N + 1)); if "$@" >/dev/null 2>&1; then echo "PASS  $LABEL"; else echo "FAIL  $LABEL"; FAILS=$((FAILS + 1)); [ ! -f "$TA/out.txt" ] || cp "$TA/out.txt" "$TA/fail-$N.txt"; fi; }
clean() { [ -z "$(git -C "$TA/main" status --porcelain)" ] && [ ! -e "$TA/main/.git/MERGE_HEAD" ]; }
S() { ( cd "$TA/main" && "$@" ) ; }
run() { rm -f "$TA/direct/cancelled"; rm -rf "$TA/direct/stages"; ( cd "$TA/main" && CBS_GATE_RUN="$TA/direct" CBS_SHIP_SHELL=${CBS_SHIPTEST_SH:-sh} $CBS_SHIPTEST_SH ./ship.sh "$@" > "$TA/out.txt" 2>&1 ); RC=$?; }   # ship.sh in main, output in out.txt, status in RC
rc_is() { [ "$RC" = "$1" ]; }
said() { grep -q -F -- "$1" "$TA/out.txt"; }   # the output holds this text
stopped() { [ "$RC" = 1 ] && said STOPPED && said "$1"; }   # a stop, with this text in its line
GVF=src/main/java/ham/citybuildersim/GameVersion.java
rm -rf "$TA"; mkdir -p "$TA"; cd "$TA" || exit 1
# HA1: an unpicked nightly harness keeps its record; a run green harness clears it.
printf '2.0\tMapCheck\t0\n1.0\tGlobeCheck\t0\n' > record-times.txt
printf 'MapCheck | resolved FAIL\nKeptCheck | standing FAIL\nGlobeCheck | unseen FAIL\n' > record-input.txt
awk -v earth=named -f "$SRC/tools/gate-record.awk" record-times.txt record-input.txt > record-kept.txt
LABEL='a default gate retains an unrun nightly red'; ok grep -q '^KeptCheck |' record-kept.txt
LABEL='a green harness clears its old record'; ok sh -c '! grep -q "^MapCheck |\|^GlobeCheck |" record-kept.txt'
awk -v earth=missing -f "$SRC/tools/gate-record.awk" record-times.txt record-input.txt > record-kept.txt
LABEL='unseen full-file Earth/Globe lines remain covered'; ok grep -q '^GlobeCheck |' record-kept.txt
: > record-times.txt
awk -v earth=named -f "$SRC/tools/gate-record.awk" record-times.txt record-input.txt > record-kept.txt
LABEL='an empty run list never loses standing reds'; ok cmp -s record-kept.txt record-input.txt
# SAVE1: transport copies isolate the fixture from live multi-pack-index maintenance.
COMMON=$(cd "$SRC" && cd "$(git rev-parse --git-common-dir)" && pwd); BASE=$(git -C "$SRC" rev-parse HEAD)
git clone --no-local --bare -q "$COMMON" origin.git && git -C origin.git remote remove origin
git -C origin.git update-ref refs/heads/main "$BASE"
for r in $(git -C origin.git for-each-ref refs/heads --format='%(refname)' | grep -v '^refs/heads/main$'); do git -C origin.git update-ref -d "$r"; done
git -C origin.git symbolic-ref HEAD refs/heads/main
V0=$(git -C origin.git show "main:$GVF" | sed -n 's/^ *public static final String VERSION = "\([^"]*\)";.*/\1/p')
for t in $(git -C origin.git tag -l | grep -E '^[0-9]+\.[0-9]+\.[0-9]+$'); do   # no version tag above main's
    [ "$(printf '%s\n%s\n' "$V0" "$t" | sort -t. -k1,1n -k2,2n -k3,3n | tail -1)" = "$t" ] && [ "$t" != "$V0" ] && git -C origin.git tag -d "$t" >/dev/null
done
git clone --no-local -q origin.git main && git clone --no-local -q origin.git work
for d in main work; do git -C $d config user.name selftest; git -C $d config user.email selftest@example.invalid; git -C $d config core.longpaths true; done
P=${V0%.*}; Q=${V0##*.}
V1=$P.$((Q + 1)); V2=$P.$((Q + 2)); V3=$P.$((Q + 3)); V4=$P.$((Q + 4)); V5=$P.$((Q + 5))
VOLD=$P.$((Q + 50))   # a version nobody has tagged, above the last tag: a branch that moves VERSION
# The stub drives suite outcomes and interruptions without a JVM (GF1, GR1).
cat > "$TA/main/batch-check.sh" <<'EOF'
#!/bin/sh
cd "$(dirname "$0")" || exit 1
if [ "$1" = --judge ]; then
    exec java src/main/java/ham/citybuildersim/KnownReds.java "$2" "$CBS_KNOWN_REDS" target/checks rejudge
fi
OUT=target/checks; mkdir -p "$OUT"; : > target/classpath.txt; MODE=suite; NAMED=""
for a in "$@"; do case "$a" in --fast) MODE=fast ;; --timing) MODE=timing ;; -*) ;; *) NAMED="$NAMED $a" ;; esac; done
[ -z "$STUB_LOG" ] || echo "run: mode=$MODE args='$*' cwd=$(basename "$(pwd)") JDK='$JDK_JAVA_OPTIONS' shipcopy='$CBS_SHIP_COPY'" >> "$STUB_LOG"
[ -z "$STUB_REWRITE_SHIP" ] || { awk 'NR == 3 { print "echo \"ZZ-the-branchs-ship.sh-ran\"" } { print }' ship.sh > "$OUT/ship.new" && cat "$OUT/ship.new" > ship.sh; }   # ship.sh rewritten in place under the shell reading it
[ -z "$STUB_RACE" ] || { git -C "$STUB_RACE" pull -q --ff-only origin main && git -C "$STUB_RACE" commit -q --allow-empty -m "shipped meanwhile" && git -C "$STUB_RACE" push -q origin HEAD:main; STUB_RACE=; }
# GF1: faults after a successful suite, with exactly the stale state LM1 reused.
if [ "$MODE" = suite ]; then
    if [ -n "$STUB_MOVE" ]; then
        git -C "$STUB_WORK" fetch -q origin "$STUB_MOVE"
        git -C "$STUB_WORK" checkout -q -B "$STUB_MOVE" FETCH_HEAD
        [ -z "$STUB_WITHDRAW" ] || git -C "$STUB_WORK" rm -q "docs/queue/${STUB_MOVE#batch/}-ship.md"
        git -C "$STUB_WORK" commit -q --allow-empty -am 'moved during gate'
        git -C "$STUB_WORK" push -q origin "$STUB_MOVE"
    fi
    case "$STUB_FAULT" in
        killed) kill -KILL "$PPID"; exit 0 ;;
        stale) echo 'fast 0' > target/ship-tmp/code; kill -KILL "$PPID"; exit 0 ;;
        missing) exit 0 ;;
        hold) echo ready > "$STUB_READY"; for attempt in $(seq 1 120); do sleep 1; done; exit 1 ;;
    esac
fi
case "$MODE" in
  fast) EXIT=${STUB_FAST_EXIT:-0}; REDS="" ;;
  suite) EXIT=${STUB_EXIT:-0}; REDS=${STUB_REDS-} ;;
  timing) echo "unexpected hard timing at the gate"; exit 99 ;;
esac
echo "$MODE" > "$OUT/stage.txt"
if [ "$MODE" != fast ]; then
    printf '%s\n' "$REDS" | tr ';' '\n' | grep . > "$OUT/reds.txt" || : > "$OUT/reds.txt"
    { printf 'MapCheck\n'; cut -d ' ' -f1 "$OUT/reds.txt"; } | sort -u | awk '{print "0.1\t" $0 "\t0"}' > "$OUT/times.tsv"
    rm -f "$OUT/LongPlaytest.log"; [ -n "$STUB_NOBENCH" ] || printf '%s\n' \
        "  MONTH COST 100.0 ms a month (400 months timed, 100.0 ms of wall a month); at month 2405: 9000 people, 25 sectors, 900 rows of the home market" \
        "  MONTH IN YARDSTICKS ${STUB_STICKS:-20.00} yardsticks a month (yardstick 2: 5.00 ms, 400 times in the window)" > "$OUT/LongPlaytest.log"   # SSP1: tools/cost.sh's figures
    printf '%s\n' "${STUB_MACHINE:-laptop}" > "$OUT/measured-on.txt"   # REV-SSP1's re-check: AllChecks' seal of the machine it ran on
    awk -F ' [|] ' '
        { h=$1; text=substr($0,index($0," | ")+3); if (!(h in seen)) order[++n]=h; seen[h]=1
          if (text ~ /^exit /) code[h]=substr(text,6); else lines[h]=lines[h] "    " text "\n" }
        END { for(i=1;i<=n;i++) {h=order[i]; print h "  FAILED - exit " (code[h] ? code[h] : 1) " (0.1s)"; printf "%s",lines[h]}
              print "9 harnesses run in 1s: " 9-n " passed, " n+0 " failed" }' "$OUT/reds.txt" > "$OUT/suite.txt"
    echo "suite     stub (exit $EXIT)"
    [ -z "$STUB_NOEARTH" ] || echo "    note: no earth-2.bin here, so the Earth harnesses' full-file sections did not run"
fi
if [ "$MODE" != timing ] && [ -n "$STUB_TOUCHMAPS" ]; then echo "// regenerated" >> docs/dials.md; echo "# stub" > docs/map/ZzStub.md; fi
exit "$EXIT"
EOF
cp "$SRC/ship.sh" "$TA/main/ship.sh"; chmod +x "$TA/main/ship.sh" "$TA/main/batch-check.sh"
mkdir -p "$TA/main/tools"; cp "$SRC/tools/gate-report.sh" "$SRC/tools/pick.sh" "$SRC/tools/gate-reuse.sh" "$SRC/tools/gate.sh" "$SRC/tools/gate-id.sh" "$SRC/tools/gate-process.ps1" "$SRC/tools/bus.sh" "$TA/main/tools/"   # the gate's arithmetic (TM3): files under test
cp "$SRC/tools/gate-record.awk" "$TA/main/tools/"
for helper in known-reds batch-id cost save-fixtures; do [ ! -f "$SRC/tools/$helper.sh" ] || cp "$SRC/tools/$helper.sh" "$TA/main/tools/"; done
# SAVE1: exercise the real publisher helper with a native-capture stand-in, never a game.
grep -q 'public static final int LAUNCH_SAVE_FORMAT =' "$TA/main/$GVF" || sed -i '/public static final int SAVE_FORMAT =/a\    public static final int LAUNCH_SAVE_FORMAT = 0;' "$TA/main/$GVF"
SF=src/main/resources/save-fixtures
FORMAT=$(sed -n 's/^ *public static final int SAVE_FORMAT = \([0-9]*\);.*/\1/p' "$TA/main/$GVF")
while [ -d "$TA/main/$SF/$FORMAT" ]; do FORMAT=$((FORMAT + 1)); done
sed -i "s/\(^ *public static final int \(SAVE_FORMAT\|OLDEST_LOADABLE_FORMAT\) = \)[0-9]*;/\1$FORMAT;/; s/\(^ *public static final int LAUNCH_SAVE_FORMAT = \)[0-9]*;/\10;/" "$TA/main/$GVF"
rm -f "$TA/main/$SF/demo-format"
JAVA_REAL=$(command -v java); export JAVA_REAL STUB_SAVE_LOG="$TA/save-captures"
mkdir -p "$TA/java-bin"; cat > "$TA/java-bin/java" <<'EOF'
#!/bin/sh
case " $* " in *' ham.citybuildersim.SaveCompatibilityCheck --capture '*)
    for root do :; done
    if [ "${STUB_SAVE_FAIL:-0}" != 0 ]; then mkdir -p "$root"; echo partial > "$root/manifest.json"; exit 1; fi
    format=$(sed -n 's/^ *public static final int SAVE_FORMAT = \([0-9]*\);.*/\1/p' src/main/java/ham/citybuildersim/GameVersion.java)
    mkdir -p "$root"
    for file in manifest.json young-save.json.gz young-history.json.gz grown-save.json.gz grown-history.json.gz; do printf 'native fixture\n' > "$root/$file"; done
    echo "$format" >> "$STUB_SAVE_LOG"; exit 0 ;;
esac
exec "$JAVA_REAL" "$@"
EOF
chmod +x "$TA/java-bin/java"; export PATH="$TA/java-bin:$PATH"
cp "$SRC/src/main/java/ham/citybuildersim/KnownReds.java" "$TA/main/src/main/java/ham/citybuildersim/"
printf '\nMapCheck | stub known | FIX | 2026-11-12 | fixture\n' >> "$TA/main/docs/notes/known-reds.txt"
# YS1: the ledger a gate here is judged against, never main's live one (HL2's real box row stopped the cases on "box" at a dry run).
{ head -1 "$TA/main/docs/notes/cost.tsv"; printf '2026-12-11\t0.9.1\tAA%s\t%s\t100.0\t20.00\t9000\t25\t900\t9\t1\t1\t2\n' 0 box 1 bench; } > "$TA/cost.tsv"
cat "$TA/cost.tsv" > "$TA/main/docs/notes/cost.tsv"
IDS="TST TS2 NS GV GG GN GX GH GQ GC GE GB DOC TM ER NC NC2 OS SH"; FAKE=""
for i in $IDS; do FAKE="$FAKE| $i | A fake queued batch $i | [x](y) |
"; done
printf '%s' "$FAKE" > "$TA/fake-rows.txt"
( cd "$TA/main" && awk -v f="$TA/fake-rows.txt" '{ print } /^\|---\|---\|---\|$/ && !d { while ((getline l < f) > 0) print l; d = 1 }' QUEUE.md > "$TA/q.new" && cat "$TA/q.new" > QUEUE.md \
    && git add -A && git commit -q -m "selftest: ship.sh, stub, fake rows" && git push -q origin main )
# Direct publisher cases use a live fixture guardian. Launcher cases exercise the real guardian.
mkdir -p "$TA/direct"; touch "$TA/direct/guardian.ready"
( while :; do sleep 1; done ) &
FIXTURE_GUARD=$!; echo "$FIXTURE_GUARD" > "$TA/direct/guardian"
# BW1: a stub cbs-bus, named by CBS_BUS in a case, writes each call as a line and a message's body as "| " lines.
cat > "$TA/bus-stub" <<'STUB'
#!/bin/sh
printf '%s\n' "$*" >> "$BUS_LOG"
[ "$1" != send ] || for a in "$@"; do [ "$a" != - ] || sed 's/^/| /' >> "$BUS_LOG"; done
exit "${BUS_EXIT:-0}"
STUB
chmod +x "$TA/bus-stub"
last_gate() { grep "^gate $1 " "$BUS_LOG" | tail -1 | grep -q -- "$2"; }   # the batch's last gate call holds this
one_send() { [ "$(grep -c '^send ' "$BUS_LOG")" = 1 ] && grep -q -x -F -- "$1" "$BUS_LOG"; }   # one message, and it was sent so
W() { git -C "$TA/work" "$@"; }
mk() { W fetch -q origin; W checkout -q -B "$1" origin/main; }
fin() { W add -A && W commit -q -m "$1" && W push -q -f origin "$2"; }
shipf() { cat > "$TA/work/docs/queue/$1-ship.md" <<EOF
## changelog
### {next} — $1, the throwaway $1 — 2026-10-25, ready, see docs/queue/$1-notes.md

$1's paragraph; its number is {next}.

## pending
| $1-C | $1 ({next}) leaves a call | Test row | [notes](docs/queue/$1-notes.md) |
## queued
| $1-N | A follow-up $1 decided, {next} | [$1](docs/queue/$1-notes.md) |
EOF
}
notes() { printf '# %s notes ({next})\n' "$1" > "$TA/work/docs/queue/$1-notes.md"; }
jv() { echo "// $1" >> "$TA/work/src/main/java/ham/citybuildersim/$2.java"; }
setv() { sed -i "s/^\( *public static final String VERSION = \"\)[^\"]*\";/\1$1\";/" "$TA/work/$GVF"; }   # the branch's own VERSION
mk batch/TST; shipf TST; notes TST; echo "stray {next}" > "$TA/work/docs/queue/TSTX.md"; jv TST SimulationEngine
printf '# Ensemble baseline: %s\n\non the model of **{next}**\n' "$V0" > "$TA/work/docs/ensemble/TST.md"; echo "TST dials" >> "$TA/work/docs/dials.md"; fin TST batch/TST
mk batch/TS2; shipf TS2; notes TS2; jv TS2 Sector; echo "TS2 dials" >> "$TA/work/docs/dials.md"; echo "# TS2's" > "$TA/work/docs/map/ZzStub.md"; fin TS2 batch/TS2
mk batch/NS; jv NS Land; fin NS batch/NS                                 # a batch with no ship file
mk batch/GV; shipf GV; setv 0.7.77; fin GV batch/GV
mk batch/GG; shipf GG; mkdir -p "$TA/work/docs/notes"; echo "# mine" > "$TA/work/docs/notes/gate.txt"; fin GG batch/GG
mk batch/GN; shipf GN; jv GN Markets; fin GN batch/GN
mk batch/GX; printf '## changelog\n### 9.9.9 — GX\n\np.\n' > "$TA/work/docs/queue/GX-ship.md"; jv GX Markets; fin GX batch/GX
mk batch/GH; shipf GH; sed -i 's/^## pending/## Pending/' "$TA/work/docs/queue/GH-ship.md"; fin GH batch/GH
mk batch/GQ; shipf GQ; echo "<!-- GQ -->" >> "$TA/work/QUEUE.md"; fin GQ batch/GQ
mk batch/GC; shipf GC; echo "<!-- GC -->" >> "$TA/work/docs/notes/changelog.md"; fin GC batch/GC
mk batch/GE; shipf GE; echo "# x" > "$TA/work/docs/ensemble/9.9.9.md"; fin GE batch/GE
mk batch/GB; printf '## changelog\n### 9.9.9 — GB\n\np.\n' > "$TA/work/docs/queue/GB-ship.md"; echo "# x" > "$TA/work/docs/ensemble/GB.md"; jv GB Markets; fin GB batch/GB
mk batch/DOC; shipf DOC; notes DOC; fin DOC batch/DOC
for pair in RED:Zoning RC:Rollover FM:Zoning FW:Zoning; do b=${pair%%:*}; mk batch/$b; shipf $b; notes $b; jv $b ${pair##*:}; fin $b batch/$b; done
mk batch/CQ; shipf CQ; jv CQ SimulationEngine; fin CQ batch/CQ
# TM: a ship file as a person copies a table, header and separator rows included
mk batch/TM; notes TM; jv TM Bank
cat > "$TA/work/docs/queue/TM-ship.md" <<'EOF'
## changelog
### {next} — TM, the throwaway TM — 2026-10-25, ready, see docs/queue/TM-notes.md

TM's paragraph; its number is {next}.

## pending
| item | what is left | why it waits | brief |
|---|---|---|---|
| TM-C | TM ({next}) leaves a call | Test row | [notes](docs/queue/TM-notes.md) |

## queued
| batch | what | brief |
|---|---|---|
| TM-N | A follow-up TM decided, {next} | [TM](docs/queue/TM-notes.md) |
EOF
fin TM batch/TM
mk batch/ER; notes ER; jv ER Markets   # a pending row with no id
printf '## changelog\n### {next} — ER\n\np.\n\n## pending\n| | a row with an empty first cell ({next}) | w | b |\n' > "$TA/work/docs/queue/ER-ship.md"; fin ER batch/ER
mk batch/NC; notes NC; jv NC Markets   # {next} in a pending row only, the changelog heading mistyped
printf '## pending\n| NC-C | NC leaves a call ({next}) | w | b |\n\n##changelog\n### {next} — NC\n\np.\n' > "$TA/work/docs/queue/NC-ship.md"; fin NC batch/NC
mk batch/NC2; notes NC2; jv NC2 Markets   # {next} in a pending row only, the changelog block headed with a number
printf '## changelog\n### 9.9.9 — NC2\n\np.\n\n## pending\n| NC2-C | NC2 leaves a call ({next}) | w | b |\n' > "$TA/work/docs/queue/NC2-ship.md"; fin NC2 batch/NC2
mk batch/SH; shipf SH; notes SH; sed -i '3i echo "ZZ-the-branchs-ship.sh-ran"' "$TA/work/ship.sh"; fin SH batch/SH   # a branch that changes ship.sh itself (TM3 did)
mk batch/OS; shipf OS; notes OS; jv OS Markets; printf '## changelog\n### {next} — ZZ\n\np.\n' > "$TA/work/docs/queue/ZZ-ship.md"; fin OS batch/OS   # another id's ship file
mk docs/pass-t; printf '## changelog\n### docs pass — a pass — 2026-11-13\n\np.\n' > "$TA/work/docs/queue/docs-pass-ship.md"; fin DPT docs/pass-t   # a docs pass's, misnamed
mk docs/pass-ok; printf '## changelog\n### docs pass — a pass — 2026-11-13\n\np.\n' > "$TA/work/docs/queue/docs-pass-ok-ship.md"; fin DPO docs/pass-ok   # and named by its branch
mk chatgpt/vt; jv CGV Land; setv "$VOLD"; fin CGV chatgpt/vt           # a branch that moves VERSION
mk chatgpt/ok; jv CGO Land; fin CGO chatgpt/ok                         # one that leaves it
W checkout -q -B scratch origin/main
export STUB_LOG="$TA/stub.log"; : > "$STUB_LOG"
LABEL="usage: no branch exits 2";               run;                              ok rc_is 2
LABEL="usage: unknown option exits 2";          run --bogus batch/TST;            ok rc_is 2
for g in "GV:changes GameVersion's VERSION" "GG:changes docs/notes/gate.txt" "GH:heading ship.sh does not know" "GQ:edits QUEUE.md" "GC:edits docs/notes/changelog.md" \
         "GE:adds docs/ensemble/9.9.9.md" "GX:no {next}" "GB:no {next} to name it by"; do
    b=${g%%:*}; m=${g#*:}; LABEL="guard $b stops, '$m', tree clean"; run --dry-run batch/$b; ok sh -c "[ $RC = 1 ] && grep -q -F -- \"$m\" \"$TA/out.txt\" && grep -q STOPPED \"$TA/out.txt\""
    LABEL="guard $b leaves the tree clean"; ok clean
done
LABEL="guard: {next} with --no-tag";            run --dry-run --no-tag batch/GN;  ok sh -c "[ $RC = 1 ] && grep -q -F 'and --no-tag was given' $TA/out.txt"
LABEL="guard: -- names without --dry-run";      run batch/TST -- StaleCheck;      ok sh -c "[ $RC = 1 ] && grep -q -F 'partial suite never ships' $TA/out.txt"
for v in 0.0.1 $V0 notaversion; do LABEL="guard: --version $v"; run --dry-run --version $v batch/TST; ok rc_is 1; done
LABEL="guard: main's VERSION not the last tag"; S git tag 9.9.9; run --dry-run batch/TST; ok sh -c "[ $RC = 1 ] && grep -q -F 'last version tag 9.9.9' $TA/out.txt"; S git tag -d 9.9.9 >/dev/null
LABEL="ship file: a pending row with no first cell stops";                  run --dry-run batch/ER;  ok stopped "row with no first cell"
LABEL="ship file: {next} and no ## changelog block (heading mistyped) stops"; run --dry-run batch/NC;  ok stopped "has no '## changelog' block headed '### {next} ...'"
LABEL="ship file: {next} and a changelog block with no {next} heading stops"; run --dry-run batch/NC2; ok stopped "has no '## changelog' block headed '### {next} ...'"
LABEL="ship file: ...and the tree is clean";                                ok clean
LABEL="another id's ship file on a batch stops";                            run --dry-run batch/OS;  ok stopped "adds a ship file for another id: docs/queue/ZZ-ship.md; this branch's is docs/queue/OS-ship.md"
LABEL="a docs pass's misnamed ship file stops";                             run --dry-run --no-tag docs/pass-t;  ok stopped "adds a ship file for another id: docs/queue/docs-pass-ship.md; this branch's is docs/queue/docs-pass-t-ship.md"
LABEL="a docs pass's ship file named by its branch records, no tag";        run --dry-run --no-tag docs/pass-ok; ok sh -c "[ $RC = 0 ] && grep -q -F \"docs-pass-ok's block on top\" $TA/out.txt"
LABEL="a batch with no ship file stops, said";                              run --dry-run batch/NS;  ok stopped "batch/NS has no docs/queue/NS-ship.md"
LABEL="...an assistant's branch too, unless --no-tag";                      run --dry-run chatgpt/ok;  ok stopped "chatgpt/ok has no docs/queue/chatgpt-ok-ship.md"
LABEL="a batch with no ship file ships --no-tag";                           run --dry-run --no-tag batch/NS; ok sh -c "[ $RC = 0 ] && grep -q -F 'not tag it' $TA/out.txt"
LABEL="--no-tag with a branch that changes VERSION stops (chatgpt/)";       run --dry-run --no-tag chatgpt/vt; ok stopped "changes GameVersion's VERSION line and --no-tag was given"
LABEL="--no-tag with a branch that leaves VERSION ships (chatgpt/)";        run --dry-run --no-tag chatgpt/ok; ok sh -c "[ $RC = 0 ] && grep -q -F 'not tag it' $TA/out.txt"
LABEL="...and the tree is clean";                                           ok clean
HEAD0=$(git -C "$TA/main" rev-parse HEAD)
LABEL='native capture failure prevents publication'; STUB_SAVE_FAIL=1 run batch/TST
ok stopped 'native save fixtures failed'; ok clean
ok sh -c "[ \"\$(git -C $TA/main rev-parse HEAD)\" = $HEAD0 ] && ! git -C $TA/origin.git rev-parse -q --verify refs/tags/$V1"
LABEL="dry run TST: would commit $V1, tag $V1, records"; STUB_TOUCHMAPS=1 run --dry-run batch/TST
ok sh -c "[ $RC = 0 ] && grep -q -F 'would commit \"Merge batch/TST: a fake queued batch TST, $V1\", tag $V1' $TA/out.txt && grep -q -F '1 Pending row(s)' $TA/out.txt && grep -q -F 'its Queued row out' $TA/out.txt"
LABEL="dry run leaves the tree and HEAD as they were"; ok sh -c "[ \"\$(git -C $TA/main rev-parse HEAD)\" = $HEAD0 ]"; ok clean
LABEL='dry run made a native capture and rolled it back'; ok sh -c "[ -s $STUB_SAVE_LOG ] && [ ! -e $TA/main/src/main/resources/save-fixtures/demo-format ]"
LABEL="ship TST ($V1) and the generated docs it regenerates"; STUB_TOUCHMAPS=1 STUB_NOEARTH=1 run batch/TST
ok sh -c "[ $RC = 0 ] && grep -q -F \"pushed main and $V1\" $TA/out.txt"
LABEL="TST: VERSION set to $V1"; ok sh -c "grep -q 'VERSION = \"$V1\"' $TA/main/$GVF"
LABEL="TST: tag $V1 on origin"; ok sh -c "git -C $TA/origin.git rev-parse -q --verify refs/tags/$V1"
SF=src/main/resources/save-fixtures; FORMAT=$(cat "$TA/main/$SF/demo-format")
LABEL='release committed native cities'; ok sh -c "git -C $TA/origin.git cat-file -e main:$SF/$FORMAT/young-save.json.gz && git -C $TA/origin.git cat-file -e main:$SF/$FORMAT/grown-save.json.gz"
CAPTURES=$(wc -l < "$STUB_SAVE_LOG"); YOUNG=$(git -C "$TA/main" hash-object "$SF/$FORMAT/young-save.json.gz")
LABEL="TST: block on top of the changelog, one blank line each side"; ok sh -c "awk '/^---\$/ { d=1; next } d && NF { print; exit }' $TA/main/docs/notes/changelog.md | grep -q -F '### $V1 — TST'"
LABEL="TST: Pending row at the top of the table"; ok sh -c "awk '/^## Pending/ {p=1} p && /^\\|---/ { getline; print; exit }' $TA/main/QUEUE.md | grep -q -F '| TST-C |'"
LABEL="TST: Queued row out, its follow-up row in"; ok sh -c "! grep -q '^| TST |' $TA/main/QUEUE.md && grep -q '^| TST-N |' $TA/main/QUEUE.md"
LABEL="TST: baseline renamed to $V1.md, first line set, ship file gone"; ok sh -c "head -1 $TA/main/docs/ensemble/$V1.md | grep -q -F '# Ensemble baseline: $V1' && [ ! -e $TA/main/docs/ensemble/TST.md ] && [ ! -e $TA/main/docs/queue/TST-ship.md ]"
LABEL="TST: an unrelated document keeps its literal {next}"; ok grep -q -F '{next}' "$TA/main/docs/queue/TSTX.md"
LABEL="TST: gate.txt written, earth-2.bin not named"; ok sh -c "grep -q '^# earth-2.bin: not named' $TA/main/docs/notes/gate.txt"
LABEL="TST: gate.txt says why the whole suite ran (PKR1)"; ok grep -q '^# selection: the whole suite - ' "$TA/main/docs/notes/gate.txt"
LABEL="ship TS2 ($V2): generated docs in conflict, the branch's side"; STUB_TOUCHMAPS=1 run batch/TS2
ok sh -c "[ $RC = 0 ] && grep -q -F 'generated docs in conflict' $TA/out.txt && grep -q -F \"pushed main and $V2\" $TA/out.txt"
LABEL='same-format release retains the historical pair'; ok sh -c "[ \$(wc -l < $STUB_SAVE_LOG) = $CAPTURES ] && [ \$(git -C $TA/main hash-object $SF/$FORMAT/young-save.json.gz) = $YOUNG ]"
# SAVE1: policy checks share tiny native fixtures; no extra publisher or JVM runs.
mkdir -p "$TA/policy/$(dirname "$GVF")" "$TA/policy/$SF"
sed -n '/^ *public static final int \(SAVE_FORMAT\|OLDEST_LOADABLE_FORMAT\|LAUNCH_SAVE_FORMAT\) =/p' "$TA/main/$GVF" > "$TA/policy/$GVF"
cp -R "$TA/main/$SF/." "$TA/policy/$SF/"
git -C "$TA/policy" init -q; git -C "$TA/policy" config user.name selftest; git -C "$TA/policy" config user.email selftest@example.invalid
policy_commit() { git -C "$TA/policy" add -A && git -C "$TA/policy" commit -q -m policy; }
policy_set() { sed -i "s/\(^ *public static final int $1 = \)[0-9]*;/\1$2;/" "$TA/policy/$GVF"; }
policy_run() { ( cd "$TA/policy" && sh "$TA/main/tools/save-fixtures.sh" "$@" HEAD ) > "$TA/policy.out" 2>&1; PRC=$?; }
policy_stop() { [ "$PRC" = 1 ] && grep -q -F "$1" "$TA/policy.out"; }
policy_commit
policy_set SAVE_FORMAT "$((FORMAT + 1))"; policy_run --policy
LABEL='untagged policy check does not capture a new format'; ok sh -c "[ $PRC = 0 ] && [ ! -e '$TA/policy/$SF/$((FORMAT + 1))' ]"
git -C "$TA/policy" reset -q --hard HEAD
policy_set LAUNCH_SAVE_FORMAT "$((FORMAT + 1))"; policy_run
LABEL='launch floor must carry the last free demo format'; ok policy_stop 'launch must carry the last free demo format'
policy_set LAUNCH_SAVE_FORMAT "$FORMAT"; policy_run
LABEL='launch accepts the last free demo format'; ok test "$PRC" = 0
policy_commit
policy_set LAUNCH_SAVE_FORMAT "$((FORMAT + 1))"; policy_run --policy
LABEL='a pinned launch floor never moves'; ok policy_stop 'the launch floor cannot change'
git -C "$TA/policy" reset -q --hard HEAD
policy_set OLDEST_LOADABLE_FORMAT "$((FORMAT + 1))"; policy_run
LABEL='oldest loadable stays at the pinned launch floor'; ok policy_stop 'oldest loadable must equal the pinned launch floor'
git -C "$TA/policy" reset -q --hard HEAD
for change in modify delete rename; do
    file="$TA/policy/$SF/$FORMAT/young-save.json.gz"
    case "$change" in modify) echo changed >> "$file" ;; delete) rm "$file" ;; rename) mv "$file" "$file.moved" ;; esac
    policy_run; LABEL="historical fixtures reject $change"; ok policy_stop 'historical fixtures cannot change'
    git -C "$TA/policy" reset -q --hard HEAD; rm -f "$file.moved"
done
LABEL="TS2: both blocks, newest on top"; ok sh -c "grep -n '^### $V2 \\|^### $V1 ' $TA/main/docs/notes/changelog.md | head -2 | tr -d '\\n' | grep -q '### $V2.*### $V1'"
LABEL="TS2: Pending rows newest first"; ok sh -c "grep -n '^| TS2-C \\|^| TST-C ' $TA/main/QUEUE.md | head -2 | tr -d '\\n' | grep -q 'TS2-C.*TST-C'"
LABEL="a real (non-generated) conflict stops and names the file"; run --dry-run batch/CQ; ok sh -c "[ $RC = 1 ] && grep -q -F \"conflicts with main in: src/main/java/ham/citybuildersim/SimulationEngine.java\" $TA/out.txt"; LABEL="...and the tree is clean"; ok clean
NR='ZzCheck | exit 1;ZzCheck | a new thing     FAIL;ZzCheck | 1 FAILED'   # a harness with one red line main's record does not have
LABEL="red: exit 4 stops without --red-ok";     STUB_EXIT=4 STUB_REDS="$NR" run --dry-run batch/RED;  ok sh -c "[ $RC = 1 ] && grep -q -F 'red-ok' $TA/out.txt && grep -q -F 'red-line' $TA/out.txt"
LABEL="red: --red-ok without a --red-line is refused at the start (exit 2, the usage)"; run --dry-run --red-ok "his words" batch/RED
ok sh -c "[ $RC = 2 ] && grep -q -F -- '--red-ok needs at least one --red-line' $TA/out.txt && grep -q -F 'usage: ship.sh' $TA/out.txt"
LABEL="red: --red-line without --red-ok is refused (exit 2)"; run --dry-run --red-line "a new thing" batch/RED;  ok sh -c "[ $RC = 2 ] && grep -q -F -- '--red-line is for --red-ok' $TA/out.txt"
LABEL="red: an empty --red-line is refused (exit 2)"; run --dry-run --red-ok "his words" --red-line "" batch/RED;  ok rc_is 2
LABEL="red: exit 4 passes with --red-ok naming the line, the harness's own count with it, the line in the gate"; STUB_EXIT=4 STUB_REDS="$NR" run --dry-run --red-ok "his words" --red-line "a new thing" batch/RED
ok sh -c "[ $RC = 0 ] && grep -q -F \"gate: the whole suite - the simulation: Zoning.java; NEW red on Jerus's word: his words (lines: ZzCheck | exit 1; ZzCheck | a new thing     FAIL; ZzCheck | 1 FAILED)\" $TA/out.txt"
LABEL="red: ...a second red line he did not name still stops, and is named"
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | a new thing     FAIL;ZzCheck | another flaky one     FAIL;ZzCheck | 2 FAILED' run --dry-run --red-ok "his words" --red-line "a new thing" batch/RED
ok sh -c "[ $RC = 1 ] && grep -q -F 'NOT NAMED: ZzCheck | another flaky one' $TA/out.txt && grep -q -F 'no --red-line names' $TA/out.txt"
LABEL="red: ...and the tree is clean";          ok clean
LABEL="red: a crash in another harness is not passed by words naming a line of this one"
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | a new thing     FAIL;YyCheck | exit -1073741819' run --dry-run --red-ok "his words" --red-line "a new thing" batch/RED
ok sh -c "[ $RC = 1 ] && grep -q -F 'NOT NAMED: YyCheck | exit -1073741819' $TA/out.txt"
LABEL="red: ...unless a --red-line names it (repeatable, whole or in part)"
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | a new thing     FAIL;YyCheck | exit -1073741819' run --dry-run --red-ok "his words" --red-line "a new thing" --red-line "YyCheck | exit -10" batch/RED
ok sh -c "[ $RC = 0 ] && grep -q -F '; NEW red on Jerus' $TA/out.txt"
LABEL="red: exit 3 passes";                     STUB_EXIT=3 STUB_REDS='MapCheck | exit 1;MapCheck | stub known FAIL' run --dry-run batch/RED;  ok sh -c "[ $RC = 0 ] && grep -q -F 'gate: the whole suite - the simulation: Zoning.java; known red only' $TA/out.txt"
LABEL="red: exit 1 stops";                      STUB_EXIT=1 run --dry-run batch/RED; ok rc_is 1
LABEL="gate: a passing suite runs once, timing soft"; : > "$STUB_LOG"
run --dry-run batch/RED
ok sh -c "[ $RC = 0 ] && [ \$(wc -l < $STUB_LOG) = 1 ] && grep -q 'mode=suite' $STUB_LOG"
mk batch/SFT; shipf SFT; jv SFT Zoning
printf '#!/bin/sh\ntrue\n' > "$TA/work/tools/dispatch.sh"
printf '#!/bin/sh\necho ran >> "%s/companion.log"\nexit "${STUB_SCRIPT_EXIT:-0}"\n' "$TA" > "$TA/work/tools/dispatch-selftest.sh"
fin SFT batch/SFT
LABEL='a full gate also runs changed scripts companion selftests'; CBS_SELFTEST=0 run --dry-run batch/SFT
ok sh -c "[ $RC = 0 ] && [ \$(wc -l < $TA/companion.log) = 1 ] && grep -q 'mode=suite' $STUB_LOG"
LABEL='a companion selftest failure stops a full gate'; CBS_SELFTEST=0 STUB_SCRIPT_EXIT=1 run --dry-run batch/SFT
ok stopped 'tools/dispatch-selftest.sh failed'; ok clean
W checkout -q -B scratch origin/main
LABEL="docs only: --fast alone, gate.txt untouched"; cp "$TA/main/docs/notes/gate.txt" "$TA/gate.before"; : > "$STUB_LOG"; run batch/DOC
ok sh -c "[ $RC = 0 ] && git -C $TA/main log -1 --format=%B | grep -q -F 'Gate: docs only, --fast'"
LABEL="docs only: tagged $V3"; ok git -C "$TA/origin.git" rev-parse -q --verify "refs/tags/$V3"
LABEL="docs only: gate.txt identical";          ok cmp -s "$TA/main/docs/notes/gate.txt" "$TA/gate.before"
LABEL="docs only: the stub saw --fast only";    ok sh -c "[ \$(wc -l < $STUB_LOG) = 1 ] && grep -q 'mode=fast' $STUB_LOG"
LABEL="push race: the merge and the tag taken back"; STUB_RACE="$TA/work" run batch/RC
ok sh -c "[ $RC = 1 ] && grep -q -F 'main moved on origin' $TA/out.txt && [ -z \"\$(git -C $TA/main tag -l $V4)\" ]"
LABEL="push race: the rerun ships";             run batch/RC; ok sh -c "[ $RC = 0 ] && git -C $TA/origin.git rev-parse -q --verify refs/tags/$V4"
LABEL="ship TM ($V5): suite passes and tags without a timing step"; : > "$STUB_LOG"
STUB_EXIT=3 STUB_REDS='MapCheck | exit 1;MapCheck | stub known FAIL' run batch/TM
ok sh -c "[ $RC = 0 ] && grep -q -F \"pushed main and $V5\" $TA/out.txt && [ \$(wc -l < $STUB_LOG) = 1 ]"
G="$TA/main/docs/notes/gate.txt"
LABEL="TM: gate.txt keeps suite reds and omits timing records"
ok sh -c "grep -q -x -F 'MapCheck | exit 1' $G && ! grep -q -E '^# (timing|figure)' $G"
LABEL="TM: the merge body omits Gate-timing"
ok sh -c "! git -C $TA/main log -1 --format=%B | grep -q '^Gate-timing:'"
LABEL="TM: its header and separator rows did not reach QUEUE.md, its two rows did"
Q="$TA/main/QUEUE.md"
ok sh -c "b() { git -C $TA/main show HEAD^:QUEUE.md | grep -c \"\$1\"; }; [ \$(grep -c '^| item |' $Q) = \$(b '^| item |') ] && [ \$(grep -c '^| batch |' $Q) = \$(b '^| batch |') ] && [ \$(grep -c '^|---|---|---|---|\$' $Q) = \$(b '^|---|---|---|---|\$') ] && [ \$(grep -c '^|---|---|---|\$' $Q) = \$(b '^|---|---|---|\$') ] && [ \$(grep -c '^| TM-C |' $Q) = 1 ] && [ \$(grep -c '^| TM-N |' $Q) = 1 ]"   # as many header and separator rows as main had before TM (QUEUE.md has two | batch | tables since 2026-11-02)
LABEL="TM: the records line counts rows, not headers"; ok sh -c "grep -q -F '1 Pending row(s), 1 Queued row(s) added' $TA/out.txt"
# GF1: each fault is attempted as a real ship against the throwaway origin, and must leave its refs alone.
refs() { git -C "$TA/origin.git" for-each-ref refs/heads/main refs/tags --format='%(refname) %(objectname)'; }
refs > "$TA/refs.before"
local_refs() { git -C "$TA/main" for-each-ref refs/heads/main refs/tags --format='%(refname) %(objectname)'; }
local_refs > "$TA/local.before"
unmoved() {
    refs > "$TA/refs.after"; local_refs > "$TA/local.after"
    cmp -s "$TA/refs.before" "$TA/refs.after" && cmp -s "$TA/local.before" "$TA/local.after" && clean
}
for fault in killed stale missing; do
    LABEL="interrupted $fault suite cannot publish with stale results"
    STUB_FAULT=$fault run batch/RED
    ok sh -c "[ $RC = 1 ] && grep -q 'the check did not finish' $TA/out.txt"
    LABEL="...main, tags and the worktree stayed where they were"; ok unmoved
done
LABEL="a branch moved during its checks is refused"
STUB_WORK="$TA/work" STUB_MOVE=batch/FM run batch/FM
ok sh -c "[ $RC = 1 ] && grep -q 'batch/FM changed during the gate' $TA/out.txt"
LABEL="...main and tags did not move"; ok unmoved
LABEL="a readiness marker withdrawn during the gate is named"
STUB_WORK="$TA/work" STUB_MOVE=batch/FW STUB_WITHDRAW=1 run batch/FW
ok sh -c "[ $RC = 1 ] && grep -q 'withdrew docs/queue/FW-ship.md' $TA/out.txt"
LABEL="...main and tags did not move"; ok unmoved
LABEL="all unnamed reds survive beyond the twelve shown"
MANY=$(awk 'BEGIN {for (i=1; i<=25; i++) printf "ZzCheck | extra red %d FAIL;", i}')
STUB_EXIT=4 STUB_REDS="$MANY" run --dry-run --red-ok words --red-line unrelated batch/RED
ok sh -c "[ $RC = 1 ] && [ \"\$(wc -l < $TA/direct/unnamed.txt)\" = 26 ] && grep -q '26 unnamed red' $TA/out.txt"
# GF1 review: real publication requires its launcher, and cancellation after commit rolls it back.
LABEL="a direct real ship without a guardian is refused"
( cd "$TA/main" && unset CBS_GATE_RUN; sh ./ship.sh batch/RED > "$TA/out.txt" 2>&1 ); RC=$?
ok sh -c "[ $RC = 1 ] && grep -q 'requires tools/gate.sh with a running guardian' $TA/out.txt"
LABEL="...origin and local HEAD stayed put"; ok unmoved
cat > "$TA/main/.git/hooks/post-commit" <<'HOOK'
#!/bin/sh
echo --stop > "$CBS_GATE_RUN/cancelled"
HOOK
chmod +x "$TA/main/.git/hooks/post-commit"
LABEL="a stop after the commit rolls it back before the tag or push"
run batch/RED
ok sh -c "[ $RC = 1 ] && grep -q 'publication cancelled' $TA/out.txt"
LABEL="...main, tags and the tree stayed put"; ok unmoved
rm -f "$TA/main/.git/hooks/post-commit"
mkdir -p "$TA/bin"; REAL_GIT=$(command -v git); export REAL_GIT
cat > "$TA/bin/git" <<'GIT'
#!/bin/sh
if [ "$1" = push ]; then echo --stop > "$CBS_GATE_RUN/cancelled"; exit 1; fi
exec "$REAL_GIT" "$@"
GIT
chmod +x "$TA/bin/git"
LABEL="a stop between push attempts rolls back the commit and tag"
PATH="$TA/bin:$PATH" run batch/RED
ok sh -c "[ $RC = 1 ] && grep -q 'tagged' $TA/out.txt && grep -q 'publication cancelled' $TA/out.txt"
LABEL="...origin and local tags stayed put"; ok unmoved
LABEL="the branch publisher option requires a dry run"
CBS_GATE_MAIN="$TA/main" sh "$SRC/tools/gate.sh" SH --branch-gate > "$TA/authority.out" 2>&1; RC=$?
ok sh -c "[ $RC = 2 ] && grep -q -- '--branch-gate requires --dry-run' $TA/authority.out"
LABEL="a harness argument cannot grant the branch publisher option"
CBS_GATE_MAIN="$TA/main" sh "$SRC/tools/gate.sh" SH --branch-gate -- --dry-run > "$TA/authority.out" 2>&1; RC=$?
ok sh -c "[ $RC = 2 ] && grep -q -- '--branch-gate requires --dry-run' $TA/authority.out"
LABEL="a changed branch publisher is judged by main's publisher"
CBS_GATE_MAIN="$TA/main" sh "$SRC/tools/gate.sh" SH --dry-run > "$TA/authority.out" 2>&1; RC=$?
ok sh -c "[ $RC = 0 ] && ! grep -q -F 'ZZ-the-branchs-ship.sh-ran' $TA/authority.out"
LABEL="the explicit dry-run option exercises that branch publisher"
CBS_GATE_MAIN="$TA/main" sh "$SRC/tools/gate.sh" SH --branch-gate --dry-run > "$TA/candidate.out" 2>&1; RC=$?
ok sh -c "[ $RC = 0 ] && grep -q -F 'ZZ-the-branchs-ship.sh-ran' $TA/candidate.out"
LABEL="...authority tests left origin's main and tags put"; ok unmoved
# The real launcher, fresh clone, and its public stop command (Windows uses only the recorded native PID tree).
mkdir -p "$TA/runs"
rm -f "$BUS_LOG"; CBS_BUS="$TA/bus-stub" STUB_FAULT=hold STUB_READY="$TA/ready" CBS_GATE_MAIN="$TA/main" TMP="$TA/runs" sh "$SRC/tools/gate.sh" RED --dry-run > "$TA/launcher.out" 2>&1 &
LAUNCH=$!
for attempt in $(seq 1 300); do [ ! -f "$TA/ready" ] || break; kill -0 "$LAUNCH" 2>/dev/null || break; sleep 0.2; done
RUNDIR=$(sed -n 's/^gate: run //p' "$TA/launcher.out" | head -1)
LABEL="launcher reached the held suite stage"; ok test -f "$TA/ready"
if [ -f "$TA/ready" ]; then
    RED_TIP=$(git -C "$TA/origin.git" rev-parse refs/heads/batch/RED)
    git -C "$TA/origin.git" update-ref refs/heads/batch/RED "$(git -C "$TA/origin.git" rev-parse refs/heads/batch/FM)"
    sh "$SRC/tools/gate.sh" --stop "$RUNDIR" > "$TA/stop.out" 2>&1
    STOP_RC=$?
    LABEL="the launcher's stop command succeeds"; ok test "$STOP_RC" = 0
    LABEL="stop reports its --stop cause and the branch ref that moved"
    ok sh -c "grep -q 'stopped by --stop; moved refs' $TA/stop.out && grep -q 'refs/heads/batch/RED' $TA/stop.out"
    git -C "$TA/origin.git" update-ref refs/heads/batch/RED "$RED_TIP"
else kill "$LAUNCH" 2>/dev/null || :; fi
wait "$LAUNCH"; RC=$?
LABEL="launcher returns nonzero for a stopped gate, retaining its log"
ok sh -c "[ $RC != 0 ] && [ -f '$RUNDIR/ship.log' ] && [ \"\$(cat '$RUNDIR/exit')\" != 0 ]"
LABEL="...main and tags stayed where they were"; ok unmoved
LABEL="BW1 a dry run stopped by hand ends stopped, cancelled and unpublished"; ok last_gate RED 'stopped outcome=cancelled published=no'
LABEL="...with one message, an urgent instruction to the batch"; ok one_send 'send RED --kind instruction --urgent -'
LABEL="...and leaves the batch's own file alone"; ok sh -c "! grep -q '^state ' '$BUS_LOG'"
LABEL="...the stopped clone's HEAD is the main it started from"
ok sh -c "[ \"\$(git -C '$RUNDIR/clone' rev-parse HEAD)\" = \"\$(git -C '$RUNDIR/clone' rev-parse origin/main)\" ]"
LABEL="the stop report says unmoved after comparing unchanged origin refs"
sh "$SRC/tools/gate-report.sh" "$RUNDIR" > "$TA/unmoved.out"
ok grep -q 'stopped by --stop; origin refs unmoved' "$TA/unmoved.out"
# TM3 item 7: a batch that changes ship.sh itself - the merge rewrites the file the shell is reading; the run goes on from its copy
LABEL="ship.sh: a branch that changes it merges and gates from the copy, though ship.sh is rewritten in place meanwhile"; : > "$STUB_LOG"; STUB_REWRITE_SHIP=1 run --dry-run batch/SH
ok sh -c "[ $RC = 0 ] && grep -q -F 'batch/SH changes ship.sh: this run goes on from its copy' $TA/out.txt && grep -q -F 'dry run, nothing kept' $TA/out.txt && ! grep -q -F 'ZZ-the-branchs-ship.sh-ran' $TA/out.txt && ! grep -q -i 'syntax error\|not found' $TA/out.txt && grep -q \"shipcopy='[^']*ship-run\.[^']*'\" $STUB_LOG"
LABEL="ship.sh: ...and the tree is as it was"; ok clean
LABEL="ship.sh: the copy keeps the arguments and the clone it was started in (a branch after options)"; run --dry-run --no-tag chatgpt/ok
ok sh -c "[ $RC = 0 ] && grep -q -F 'not tag it' $TA/out.txt"
# GR2 fixtures exercise filing, removal, partial selection and the launcher's evidence.
mk batch/KR; shipf KR; jv KR KnownRedsCheck
cat >> "$TA/work/docs/queue/KR-ship.md" <<'EOF'
| ZFIX | Mend the unrelated fixture | fixture |
## known-reds
ZzCheck | unrelated fixture | ZFIX | 2026-11-12 | caused by the fixture
EOF
fin KR batch/KR
cp "$TA/main/docs/notes/gate.txt" "$TA/gr2-gate.before"; : > "$STUB_LOG"
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | unrelated fixture FAIL;ZzCheck | 1 FAILED' run batch/KR
LABEL="known-reds section files its entry and queue row"; ok sh -c "[ $RC = 0 ] && grep -q 'ZzCheck | unrelated fixture | ZFIX' $TA/main/docs/notes/known-reds.txt && grep -q '^| ZFIX ' $TA/main/QUEUE.md"
LABEL="used approval parts are recorded completely in the merge body"; ok sh -c "git -C $TA/main log -1 --format=%B | grep -q '^Known-red: ZzCheck | unrelated fixture | ZFIX | 2026-11-12 | caused by the fixture$'"
LABEL="a harness-only merge preserves gate.txt"; ok cmp -s "$TA/gr2-gate.before" "$TA/main/docs/notes/gate.txt"
LABEL="a harness-only gate reports and runs its pick"; ok sh -c "grep -q 'KnownRedsCheck.*TimingCheck' $STUB_LOG && git -C $TA/main log -1 --format=%B | grep -q 'leaves the simulation alone, its pick: 2 harnesses'"
# Exact-record cover must disappear along with the registry exemption.
echo 'ZzCheck | unrelated fixture FAIL' >> "$TA/main/docs/notes/gate.txt"
S git add docs/notes/gate.txt; S git commit -q -m fixture-exact; S git push -q origin main
mk batch/ZFIX; shipf ZFIX; jv ZFIX KnownRedsCheck; fin ZFIX batch/ZFIX
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | unrelated fixture FAIL;ZzCheck | 1 FAILED' run --dry-run batch/ZFIX
LABEL="a mending batch faces its red despite an exact gate record"; ok stopped 'NEW red'
run batch/ZFIX
LABEL="the merge removes its mending entries"; ok sh -c "[ $RC = 0 ] && ! grep -q ' | ZFIX | ' $TA/main/docs/notes/known-reds.txt"
for pair in HF:SimulationEngine AR:AllChecks; do
    b=${pair%%:*}; mk batch/$b; shipf $b; jv "$b" "${pair##*:}"; jv "$b" KnownRedsCheck; fin "$b" batch/$b
    : > "$STUB_LOG"; run --dry-run batch/$b
    LABEL="$b game or runner changes select the full suite"; ok sh -c "[ $RC = 0 ] && grep -q \"args=''\" $STUB_LOG"
done
LABEL="cost: a full gate says its cost"; ok said 'cost: on '
LABEL="cost: a full gate without the month's figures does not publish (REV-SSP1 3)"
STUB_NOBENCH=1 run --dry-run batch/HF; ok sh -c "[ $RC != 0 ] && grep -q -F 'cost not recorded' $TA/out.txt"
LABEL="...a month over the margin on a changed model stops, the change named (YS1)"
STUB_MACHINE=bench STUB_STICKS=22.00 run --dry-run batch/HF; ok sh -c "[ $RC != 0 ] && grep -q -F 'OVER THE MARGIN (5%), the model not untouched (src/main/java/ham/citybuildersim/SimulationEngine.java)' $TA/out.txt"
LABEL="...the same reading where the branch changes nothing a month runs passes (YS1)"
STUB_MACHINE=bench STUB_STICKS=22.00 run --dry-run batch/AR; ok sh -c "[ $RC = 0 ] && grep -q -F 'over the margin, the model untouched' $TA/out.txt"
mk batch/HC; shipf HC; printf '## cost\n\nmodel: untouched\n' >> "$TA/work/docs/queue/HC-ship.md"; jv HC SimulationEngine; fin HC batch/HC
LABEL="...and ## cost's word that the model is untouched does not pass a changed one (YS1)"
STUB_MACHINE=bench STUB_STICKS=22.00 run --dry-run batch/HC; ok sh -c "[ $RC != 0 ] && grep -q -F 'SimulationEngine.java), as ## cost says it is' $TA/out.txt"
mk batch/SC; shipf SC; jv SC ui/Kept; fin SC batch/SC; : > "$STUB_LOG"; run batch/SC
LABEL="PKR1: a screen batch's gate runs its pick, not the whole suite, and its record says so"
ok sh -c "[ $RC = 0 ] && ! grep -q \"args=''\" $STUB_LOG && git -C $TA/main log -1 --format=%B | grep -q '^Gate: leaves the simulation alone, its pick: '"
mk batch/RF; shipf RF; jv RF SimulationEngine; fin RF batch/RF
STUB_MACHINE=box CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/kept" sh "$SRC/tools/gate.sh" RF --dry-run > "$TA/kept.out" 2>&1; LRC=$?
LABEL="a launcher dry run seals checks and both commits"; ok sh -c "[ $LRC = 0 ] && test -f $TA/kept/checks.complete && test -s $TA/kept/branch.commit && test -s $TA/kept/main.commit"
: > "$STUB_LOG"; run --dry-run --reuse "$TA/kept" batch/RF
LABEL="the same two commits reuse the kept run with no checks rerun"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG && grep -q 'reused $TA/kept' $TA/out.txt"
LABEL="...its cost the box's, where the kept run measured it, not this machine's (REV-SSP1's re-check)"; ok sh -c "grep -q -F 'cost: on box:' $TA/out.txt && ! grep -q -F 'cost: on laptop:' $TA/out.txt"
echo 'Markdown-only advancement' > "$TA/main/docs/queue/reuse-fixture.md"; S git add docs/queue/reuse-fixture.md; S git commit -q -m fixture-docs; S git push -q origin main
: > "$STUB_LOG"; run --dry-run --reuse "$TA/kept" batch/RF
LABEL="Markdown-only main advancement keeps evidence reusable"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG"
cp -R "$TA/kept" "$TA/unlaunched"; rm "$TA/unlaunched/launcher"
: > "$STUB_LOG"; run --dry-run --reuse "$TA/unlaunched" batch/RF
LABEL="working-folder evidence is refused and checks run"; ok sh -c "[ $RC = 0 ] && test -s $STUB_LOG && grep -q 'kept run refused' $TA/out.txt"
LABEL="...its cost the laptop's, where they ran"; ok said 'cost: on laptop:'
W fetch -q origin; W checkout -q -B batch/RF origin/batch/RF; printf 'another file\n' > "$TA/work/docs/queue/RF-other.md"; W add docs/queue/RF-other.md; W commit -q -m moved; W push -q origin batch/RF
: > "$STUB_LOG"; run --dry-run --reuse "$TA/kept" batch/RF
LABEL="another branch file changed after the run refuses reuse"; ok sh -c "[ $RC = 0 ] && test -s $STUB_LOG && grep -q 'kept run refused' $TA/out.txt"
CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/kept2" sh "$SRC/tools/gate.sh" RF --dry-run > "$TA/kept2.out" 2>&1
printf '\n// main advanced\n' >> "$TA/main/src/main/java/ham/citybuildersim/Timing.java"; S git add -A; S git commit -q -m fixture-java; S git push -q origin main
: > "$STUB_LOG"; run --dry-run --reuse "$TA/kept2" batch/RF
LABEL="main gaining Java refuses the kept run"; ok sh -c "[ $RC = 0 ] && test -s $STUB_LOG && grep -q 'kept run refused' $TA/out.txt"
GEN_BEFORE=$(grep -c '^// regenerated' "$TA/main/docs/dials.md")
STUB_TOUCHMAPS=1 STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | late unnamed FAIL;ZzCheck | 1 FAILED' CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/red-kept" sh "$SRC/tools/gate.sh" RF --dry-run > "$TA/red-kept.out" 2>&1
: > "$STUB_LOG"; run --dry-run --reuse "$TA/red-kept" batch/RF
LABEL="a completed run with still-unnamed reds cannot ship"; ok stopped 'NEW red'
printf '\nZzCheck | late unnamed | FIX | 2026-11-12 | fixture\n' >> "$TA/main/docs/notes/known-reds.txt"; S git add docs/notes/known-reds.txt; S git commit -q -m fixture-name; S git push -q origin main
: > "$STUB_LOG"; run --reuse "$TA/red-kept" batch/RF
LABEL="naming a stopped run's red permits reuse and publication"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG && git -C $TA/origin.git log -1 --format=%B main | grep -q 'reused $TA/red-kept'"
LABEL="reuse restores the generated indexes produced by the kept checks"; ok test "$(grep -c '^// regenerated' "$TA/main/docs/dials.md")" = "$((GEN_BEFORE + 1))"
for b in FDOC FSC; do
    mk batch/$b
    printf '## changelog\n### %s — fixture — 2026-11-13, no tag (process)\n\nFixture.\n' "$b" > "$TA/work/docs/queue/$b-ship.md"
    [ "$b" != FSC ] || printf '#!/bin/sh\n# fixture\n' > "$TA/work/tools/zz-reuse.sh"
    fin "$b" batch/$b
    CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/kept-$b" sh "$SRC/tools/gate.sh" "$b" --dry-run --no-tag > "$TA/kept-$b.out" 2>&1
    : > "$STUB_LOG"; run --no-tag --reuse "$TA/kept-$b" batch/$b
    LABEL="$b zero-harness gate reuses its completed fast run"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG && git -C $TA/main log -1 --format=%B | grep -q 'reused $TA/kept-$b'"
done
# GG1.1: the provisional versioned ship is available to a dry run, but is not ready.
mk batch/RQ; jv RQ SimulationEngine; shipf RQ
printf '\n<!-- readiness: provisional -->\n' >> "$TA/work/docs/queue/RQ-ship.md"; fin RQ-source batch/RQ
( cd "$TA/main" && sh "$SRC/tools/day.sh" ) > "$TA/provisional-day.out" 2>&1
LABEL="GG1.1 day does not advertise provisional records as ready"; ok sh -c "! grep -q '^ready     RQ ' $TA/provisional-day.out"
run batch/RQ
LABEL="GG1.1 provisional records cannot publish"; ok stopped provisional
CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/ready-kept" sh "$SRC/tools/gate.sh" RQ --dry-run > "$TA/ready-kept.out" 2>&1; LRC=$?
SEALED_VERSION=$(sed -n 's/.*version=//p' "$TA/ready-kept/selection")
LABEL="GG1.1 provisional versioned dry run seals the right version"; ok sh -c "[ $LRC = 0 ] && test -n '$SEALED_VERSION' && grep -q 'tag $SEALED_VERSION' $TA/ready-kept/ship.log"
printf '# RQ notes\n' > "$TA/work/docs/queue/RQ-notes.md"; fin RQ-notes batch/RQ
sed -i '/^<!-- readiness: provisional -->$/d' "$TA/work/docs/queue/RQ-ship.md"
printf '\n<!-- gate-run: %s -->\n' "$TA/ready-kept" >> "$TA/work/docs/queue/RQ-ship.md"; fin RQ-ready batch/RQ
: > "$STUB_LOG"; run batch/RQ
LABEL="Ready flow reuses the dry run after notes and ship commits are pushed"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG && git -C $TA/main log -1 --format=%B | grep -q 'reused $TA/ready-kept'"
# GG1.2: actual builder entry point, exact cover and ship-file transfer share the gate verdict.
mk batch/MOVE; shipf MOVE; jv MOVE KnownRedsCheck
printf '\nZzCheck | transfer fixture | MOVE | 2026-11-13 | old cause\n' >> "$TA/work/docs/notes/known-reds.txt"
printf '\nZzCheck | transfer fixture FAIL\n' >> "$TA/work/docs/notes/gate.txt"
cp "$TA/work/docs/notes/gate.txt" "$TA/main/docs/notes/gate.txt"; S git add docs/notes/gate.txt; S git commit -q -m transfer-exact; S git push -q origin main
W checkout -- docs/notes/gate.txt
W fetch -q origin; W merge -q --no-edit origin/main
cp "$SRC/batch-check.sh" "$TA/work/builder-check.sh"
mkdir -p "$TA/builder"
printf 'ZzCheck  FAILED - exit 1 (0.1s)\n    transfer fixture FAIL\n    1 FAILED\n1 harnesses run in 1s: 0 passed, 1 failed\n' > "$TA/builder/suite.txt"
( cd "$TA/work" && sh builder-check.sh --judge "$TA/builder/suite.txt" ) > "$TA/builder.out" 2>&1; BRC=$?
LABEL="GG1.2 builder retires its own red despite exact cover"; ok test "$BRC" = 4
printf '\n## known-reds\nZzCheck | transfer fixture | NEXTFIX | 2026-11-13 | unrelated fixture traced to NEXTFIX\n' >> "$TA/work/docs/queue/MOVE-ship.md"
( cd "$TA/work" && sh builder-check.sh --judge "$TA/builder/suite.txt" ) > "$TA/builder.out" 2>&1; BRC=$?
LABEL="GG1.2 builder accepts its explicit cause-bearing transfer"; ok test "$BRC" = 3
rm "$TA/work/builder-check.sh"; fin MOVE batch/MOVE
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | transfer fixture FAIL;ZzCheck | 1 FAILED' run --dry-run batch/MOVE
LABEL="GG1.2 gate accepts the same transfer"; ok rc_is 0
W checkout -q batch/MOVE; sed -i '/^ZzCheck | transfer fixture | NEXTFIX/d' "$TA/work/docs/queue/MOVE-ship.md"
printf '\nZzCheck | transfer | OTHER | 2026-11-13 | broad cover\n' >> "$TA/work/docs/notes/known-reds.txt"; fin MOVE-veto batch/MOVE
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | transfer fixture FAIL;ZzCheck | 1 FAILED' run --dry-run batch/MOVE
LABEL="GG1.2 an untransferred retirement still vetoes broader cover"; ok stopped 'NEW red'
# GG1.3: branch registry-only advancement rejudges, including rejecting a revoked approval.
mk batch/REG; shipf REG; jv REG KnownRedsCheck; fin REG batch/REG
STUB_EXIT=4 STUB_REDS='ZzCheck | exit 1;ZzCheck | registry fixture FAIL;ZzCheck | 1 FAILED' CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/registry-kept" sh "$SRC/tools/gate.sh" REG --dry-run > "$TA/registry-kept.out" 2>&1
printf '\nZzCheck | registry fixture | REGFIX | 2026-11-13 | traced fixture\n' >> "$TA/work/docs/notes/known-reds.txt"; fin REG-named batch/REG
: > "$STUB_LOG"; run --dry-run --reuse "$TA/registry-kept" batch/REG
LABEL="GG1.3 branch registry advancement reuses and rejudges a stopped run"; ok sh -c "[ $RC = 0 ] && test ! -s $STUB_LOG && grep -q 'reused $TA/registry-kept' $TA/out.txt"
sed -i '/^ZzCheck | registry fixture | REGFIX/d' "$TA/work/docs/notes/known-reds.txt"; fin REG-revoked batch/REG
: > "$STUB_LOG"; run --dry-run --reuse "$TA/registry-kept" batch/REG
LABEL="GG1.3 revoking the new cover stops without rerunning"; ok sh -c "[ $RC = 1 ] && test ! -s $STUB_LOG && grep -q 'NEW red' $TA/out.txt"
mk batch/TITLE; shipf TITLE; fin 'docs: readiness bookkeeping' batch/TITLE
run --dry-run batch/TITLE
LABEL="GG1.4 absent queue row uses the changelog title"; ok sh -c "[ $RC = 0 ] && grep -q 'Merge batch/TITLE: the throwaway TITLE,' $TA/out.txt"
mk batch/TOKEN; shipf TOKEN; jv 'TOKEN {next}' KnownRedsCheck; fin TOKEN batch/TOKEN
run --dry-run batch/TOKEN
LABEL="GG1.5 source tokens stop the gate"; ok stopped '{next} remains in added source'
mk batch/BYTES; shipf BYTES; sed -i 's/ — / ? /g' "$TA/work/docs/queue/BYTES-ship.md"; fin BYTES batch/BYTES
run --dry-run batch/BYTES
LABEL="GG1.6 lost record encoding stops the gate"; ok stopped 'UTF-8 em-dash'
# GG1.7: independent changelog and merged-branch evidence, with exact ID boundaries.
mk batch/USED; shipf USED; fin USED batch/USED
printf '\n### USED — fixture — 2026-11-13, no tag (process)\n' >> "$TA/main/docs/notes/changelog.md"
S git add docs/notes/changelog.md; S git commit -q -m used-id; S git push -q origin main
run --dry-run batch/USED
LABEL="GG1.7 changelog alone refuses a reused ID"; ok stopped 'already used'
mk batch/MERGED; jv MERGED KnownRedsCheck; fin MERGED batch/MERGED
S git fetch -q origin; S git merge -q --no-ff -m 'Merge batch/MERGED: fixture with no changelog' origin/batch/MERGED; S git push -q origin main
mk batch/MERGED; shipf MERGED; fin MERGED-again batch/MERGED
run --dry-run batch/MERGED
LABEL="GG1.7 merged history refuses an advanced reused branch"; ok stopped 'already used'
( cd "$TA/main" && sh tools/batch-id.sh USED2 main ) > "$TA/id.out" 2>&1; IRC=$?
LABEL="GG1.7 a longer unused ID remains available"; ok test "$IRC" = 0
# BW1: the gate says where it is through tools/bus.sh, and nothing depends on the bus.
launch() { rm -f "$BUS_LOG"; mk "batch/$1"; shipf "$1"; jv "$1" KnownRedsCheck; fin "$1" "batch/$1"; RUNDIR=$TA/bus-$1
    TIP=$(git -C "$TA/origin.git" rev-parse "batch/$1"); BASE0=$(git -C "$TA/origin.git" rev-parse main)
    CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$RUNDIR" sh "$SRC/tools/gate.sh" "$@" > "$RUNDIR.out" 2>&1; RC=$?; TAGV=$(cat "$RUNDIR/tag" 2>/dev/null); }
shipped() { [ "$RC" = 0 ] && [ -n "$TAGV" ] && git -C "$TA/origin.git" rev-parse -q --verify "refs/tags/$TAGV" && git -C "$TA/origin.git" log -1 --format=%s main | grep -q "^Merge batch/$1:"; }
every_line() { [ "$(grep -c 'bus line' "$RUNDIR/unnamed.txt")" = 14 ] && tr -d '\r' < "$RUNDIR/unnamed.txt" | while IFS= read -r l; do grep -q -x -F "| $l" "$BUS_LOG" || exit 1; done; }
CBS_BUS="$TA/bus-stub" launch BT1
LABEL="BW1 a gate posts each step as it begins: merge, suite, maps, tag, push, then done"
ok test "$(sed -n 's/^gate BT1 \([a-z]*\) .*/\1/p' "$BUS_LOG" | uniq | tr '\n' ' ')" = "merge suite maps tag push done "
LABEL="...every one before the end with the two commits"
ok sh -c "! grep '^gate BT1 ' '$BUS_LOG' | grep -v '^gate BT1 done ' | grep -q -v -F 'commit=$TIP base=$BASE0'"
LABEL="...the first with main's version, the machine, the log, the gate's pid and its start"
ok grep -q "^gate BT1 merge --run [0-9]* commit=$TIP base=$BASE0 version=[0-9][^ ]* machine=[^ ][^ ]* log=[^ ]*/ship.log dry_run=no pid=[0-9][0-9]* started=20" "$BUS_LOG"
LABEL="...a tag ships"; ok shipped BT1
LABEL="...and ends in done, tagged and published"; ok last_gate BT1 "^gate BT1 done version=$TAGV outcome=tagged published=yes"
LABEL="...the batch's own file gating, then shipped with its version"
ok sh -c "grep '^state BT1 ' '$BUS_LOG' | tr '\n' ';' | grep -q -x 'state BT1 gating;state BT1 shipped version=$TAGV;'"
LABEL="GB8 ...and no message to the batch: its state says shipped, with the version, and a shipped builder is not woken"; ok sh -c "! grep -q '^send ' '$BUS_LOG'"
REDS='ZzCheck | exit 1'; for n in $(seq 1 14); do REDS="$REDS;ZzCheck | bus line $n FAIL"; done
STUB_EXIT=4 STUB_REDS="$REDS;ZzCheck | 14 FAILED" CBS_BUS="$TA/bus-stub" launch BT2
LABEL="BW1 a stopped gate ends stopped, a new red, published=no"; ok last_gate BT2 '^gate BT2 stopped outcome=new red published=no'
LABEL="...with one message, an urgent instruction to the batch"; ok one_send 'send BT2 --kind instruction --urgent -'
LABEL="...holding every unnamed line, beyond the twelve the screen shows"; ok every_line
LABEL="...and the batch sent back"; ok grep -q '^state BT2 sent-back --note new red: NEW red' "$BUS_LOG"
CBS_BUS="$TA/no-bus-here" launch BT3
LABEL="BW1 with no cbs-bus at all the gate ships the same"; ok shipped BT3
LABEL="...and tells nothing"; ok test ! -e "$BUS_LOG"
BUS_EXIT=2 CBS_BUS="$TA/bus-stub" launch BT4
LABEL="BW1 a cbs-bus that exits 2 changes nothing: the gate ships"; ok shipped BT4
LABEL="...each call still made, its failure in the log"
ok sh -c "grep -q '^gate BT4 done ' '$BUS_LOG' && grep -q 'cbs-bus gate failed (exit 2)' '$RUNDIR/ship.log'"
# BW2: main moved by another's push while a run checks; the run publishes nothing, so nothing says it shipped.
git clone --no-local -q -b main "$TA/origin.git" "$TA/stranger" && git -C "$TA/stranger" config user.name stranger && git -C "$TA/stranger" config user.email stranger@example.invalid
STUB_RACE="$TA/stranger" CBS_BUS="$TA/bus-stub" launch BV1 --dry-run
LABEL="BW2 a dry run while another's commit lands on main ends done, passed and published=no"
ok sh -c "test $RC = 0 && git -C '$TA/origin.git' log -1 --format=%s main | grep -q -x 'shipped meanwhile' && grep '^gate BV1 done ' '$BUS_LOG' | tail -1 | grep -q 'outcome=passed published=no'"
LABEL="...and mails nothing, its state never shipped"; ok sh -c "! grep -q -e '^send ' -e '^state BV1 shipped' '$BUS_LOG'"
STUB_RACE="$TA/stranger" CBS_BUS="$TA/bus-stub" launch BV2
LABEL="BW2 a gate whose push another's commit refused ends stopped, push refused, published=no"
ok last_gate BV2 '^gate BV2 stopped outcome=push refused published=no'
LABEL="...its one message the stop, nothing of the batch's to mend, and never shipped"
ok sh -c "grep -c '^send ' '$BUS_LOG' | grep -q -x 1 && grep -q -x -F 'send BV2 --kind instruction --urgent -' '$BUS_LOG' && grep -q -x -F \"| Nothing of the batch's to mend.\" '$BUS_LOG' && ! grep -q -e 'BV2 shipped' -e '^state BV2 shipped' '$BUS_LOG'"
# GB1: the gate on a gate box, faked: "nobox" never answers; "box" runs gate-box.sh's serving half here, as the box would.
cat > "$TA/fake-ssh" <<'STUB'
#!/bin/sh
while [ "$#" -gt 0 ]; do case "$1" in -o) shift 2 ;; -n) shift ;; *) break ;; esac; done
[ "$1" = box ] || exit 255
case "${2:-}" in true) exit 0 ;; "tar -C "*) exec sh -c "$2" ;; "cd && "*) exec env HOME="$GBOX_HOME" sh -c "$2" ;; esac
S=${2##*--serve}; exec env HOME="$GBOX_HOME" TZ=UTC sh "$GBOX_SERVE" --serve $S   # GB3: the job named, as the box's ps shows it
STUB
chmod +x "$TA/fake-ssh"; GBOX_HOME=$TA/boxhome; GBOX_SERVE=$SRC/tools/gate-box.sh; export GBOX_HOME GBOX_SERVE
mkdir -p "$GBOX_HOME"; git config --file "$GBOX_HOME/.gitconfig" user.name selftest; git config --file "$GBOX_HOME/.gitconfig" user.email selftest@example.invalid   # the box's own git name
boxlaunch() { HOSTS=$1; shift; rm -f "$BUS_LOG"; mk "batch/$1"; shipf "$1"; jv "$1" KnownRedsCheck; fin "$1" "batch/$1"
    CBS_GATE_SSH="$TA/fake-ssh" CBS_GATE_HOST="$HOSTS" TMP="$TA/laptop" CBS_GATE_MAIN="$TA/main" CBS_GATE_DIRECTORY="$TA/bus-$1" \
        sh "$SRC/tools/gate.sh" "$@" > "$TA/box-$1.out" 2>&1; RC=$?
    RUNDIR=$TA/laptop/bus-$1; [ -d "$RUNDIR" ] || RUNDIR=$TA/bus-$1; TAGV=$(cat "$RUNDIR/tag" 2>/dev/null); }
boxsaid() { grep -q -F -- "$2" "$TA/box-$1.out"; }
merged() { git -C "$TA/origin.git" log -1 --format="$1" main | grep -q -F -- "$2"; }
printf 'The body line.\nSecond: it'"'"'s kept.\n' > "$TA/box-body.txt"
# GB5: the box's ldconfig, stubbed: one that lists libpangoft2, one that lists nothing
for l in pango nopango; do mkdir -p "$TA/$l"; printf '#!/bin/sh\n' > "$TA/$l/ldconfig"; chmod +x "$TA/$l/ldconfig"; done
printf 'echo "\tlibpangoft2-1.0.so.0 (libc6,x86-64) => /usr/lib/libpangoft2-1.0.so.0"\n' >> "$TA/pango/ldconfig"
PATH="$TA/pango:$PATH" CBS_BUS="$TA/bus-stub" boxlaunch "nobox box" BXTEST1 -m "the box's \"title\"  kept" -F "$TA/box-body.txt"
LABEL="GB1 a gate tries each gate box in order and runs on the first that answers"; ok boxsaid BXTEST1 'gate: on the gate box box, tools at'
LABEL="...ships as it does here"; ok shipped BXTEST1
LABEL="...with its title and its body file whole"; ok merged %s "Merge batch/BXTEST1: the box's \"title\"  kept, "
ok merged %B "Second: it's kept."
LABEL="...its steps posted here in order, from the box's run"
ok test "$(sed -n 's/^gate BXTEST1 \([a-z]*\) .*/\1/p' "$BUS_LOG" | uniq | tr '\n' ' ')" = "merge suite maps tag push done "
ok grep -q "^gate BXTEST1 merge .* log=[^ ]*boxhome/cbs/runs/bus-BXTEST1/ship.log " "$BUS_LOG"
LABEL="...and the run's files copied home"; ok sh -c "test -f '$RUNDIR/ship.log' && grep -q -F 'is copied to $TA/laptop/bus-BXTEST1' '$TA/box-BXTEST1.out'"
LABEL="GB5 a box with Pango says nothing of it"; ok sh -c "! grep -q -F 'display:' '$TA/box-BXTEST1.out'"
STUB_EXIT=4 STUB_REDS="$REDS;ZzCheck | 14 FAILED" CBS_BUS="$TA/bus-stub" boxlaunch box BXTEST2
LABEL="GB1 a box gate's stop exits as there, one urgent mail to the batch here"; ok test "$RC" = 1
ok one_send 'send BXTEST2 --kind instruction --urgent -'
LABEL="...holding every unnamed line through the relay"; ok every_line
LABEL="...its clone kept on the box and not copied"; ok sh -c "test -d '$TA/boxhome/cbs/runs/bus-BXTEST2/clone' && test ! -e '$RUNDIR/clone'"
CBS_BUS="$TA/bus-stub" boxlaunch nobox BXTEST3
LABEL="GB1 with no gate box answering, the gate mails jerus and runs here"
ok grep -q -x -F "send jerus --kind info --urgent --body The gate box cannot be reached (nobox): BXTEST3's gate runs on the laptop." "$BUS_LOG"
LABEL="...and ships"; ok shipped BXTEST3
# GB8: a first word that is no batch opens nothing, here or on the box: no ssh, no run folder either side, no lock, no bus line.
printf '#!/bin/sh\necho "$*" >> "$TA/ssh.calls"\nexit 255\n' > "$TA/count-ssh"; chmod +x "$TA/count-ssh"
snapbox() { { ls -A "$TA/boxhome" "$TA/boxhome/cbs" "$TA/boxhome/cbs/runs" "$TA/laptop" 2>&1; } | sort | cksum; }   # what either side holds, names only
calls() {   # the call's words, run where the detectors write what this script reads (TA exported to the ssh stub, the bus stub for BUS_LOG)
    : > "$TA/ssh.calls"; rm -f "$BUS_LOG"
    TA="$TA" CBS_BUS="$TA/bus-stub" CBS_GATE_SSH="$TA/count-ssh" CBS_GATE_HOST="box nobox" TMP="$TA/laptop" CBS_GATE_MAIN="$TA/main" CBS_ME=builder sh "$@" > "$TA/refuse.out" 2>&1; RC=$?
}
refuse() {   # the exit wanted, then the call: that exit, and nothing asked of the box, made, locked or posted
    W=$1; shift; B=$(snapbox); calls "$@"
    [ "$RC" = "$W" ] && [ ! -s "$TA/ssh.calls" ] && [ "$(snapbox)" = "$B" ] && [ ! -s "$BUS_LOG" ]
}
mkdir -p "$TA/ctl/tools"; cp "$SRC/tools/gate-box.sh" "$SRC/tools/gate-id.sh" "$SRC/tools/bus.sh" "$TA/ctl/tools/"; printf '#!/bin/sh\necho "$*" > "$TA/ctl.ran"\n' > "$TA/ctl/tools/gate.sh"
control() {   # a real id, through the same detectors, with a stub gate.sh: it asks the box (twice), mails jerus urgent and reaches gate.sh
    rm -f "$TA/ctl.ran"; calls "$TA/ctl/tools/gate-box.sh" "$1"
    [ "$(wc -l < "$TA/ssh.calls" | tr -d ' ')" = 2 ] && grep -q -x -F "send jerus --kind info --urgent --body The gate box cannot be reached (box nobox): $1's gate runs on the laptop." "$BUS_LOG" && [ "$(cat "$TA/ctl.ran")" = "$1" ]
}
LABEL="GB8 the detectors see what a real id does: BXTEST1 asks the box (two ssh calls), mails jerus urgent and reaches gate.sh"; ok control BXTEST1
saw() { grep -q -F -- "$1" "$TA/refuse.out"; }
nobatch() {   # SCRIPT WORD...: exit 2, the word named as no batch, the usage and the look under it
    S=$1; shift; refuse 2 "$SRC/tools/$S.sh" "$@" && saw "'$1' is no batch" && saw "usage: sh tools/$S.sh ID" && saw 'bash tools/check-box.sh --status'
}
helped() { S=$1; shift; refuse 0 "$SRC/tools/$S.sh" "$@" && saw "usage: sh tools/$S.sh ID" && saw 'bash tools/check-box.sh --status' && ! saw 'no batch'; }
noword() { refuse 2 "$SRC/tools/$1.sh" && saw "usage: sh tools/$1.sh ID"; }
nothing() { refuse 2 "$SRC/tools/gate-box.sh" "$@" && saw 'nothing was opened'; }   # a word of --nightly or --ensemble that is none
for s in gate gate-box; do
    for w in status --status nosuchbatch BXTEST1x --; do
        LABEL="GB8 $s.sh $w: refused, exit 2, the usage under it, nothing asked of the box, made there or here, locked or mailed"; ok nobatch $s $w
    done
    LABEL="GB8 $s.sh status --dry-run: the words after it change nothing"; ok nobatch $s status --dry-run
    for w in --help -h; do LABEL="GB8 $s.sh $w: the usage and the look, exit 0, nothing opened"; ok helped $s $w; done
    LABEL="GB8 $s.sh with no word: the usage, exit 2, nothing opened"; ok noword $s
done
for w in '--nightly x' '--ensemble' '--ensemble --help' '--ensemble a/b' '--ensemble -x'; do LABEL="GB8 gate-box.sh $w: refused, exit 2, nothing opened"; ok nothing $w; done
LABEL="GB8 gate-box.sh --ensemble 'a b': a label is a plain name, as ensemble.sh has it"; ok nothing --ensemble 'a b'
known() { ( HERE=${2:-$SRC/tools}; CBS_GATE_MAIN=${3:-$TA/main}; . "$SRC/tools/gate-id.sh"; gate_known "$1" ); }
git -C "$TA/origin.git" update-ref refs/heads/batch/RN1-H-M "$(git -C "$TA/origin.git" rev-parse refs/heads/main)"
LABEL="GB8 a batch is a word whose branch is on origin: BXTEST1, pushed"; ok known BXTEST1
LABEL="...fetched here or not, and a suffixed id: RN1-H-M, made there just now"; ok known RN1-H-M
mkdir -p "$TA/idroot/docs/queue" "$TA/idroot/tools"; : > "$TA/idroot/docs/queue/FILEONLY-ship.md"
LABEL="...or whose ship file is here, branch or none"; ok known FILEONLY "$TA/idroot/tools"
unknown() { ! known "$@"; }
for w in status --status --help -x -BXTEST1 nosuchbatch BXTEST1x a.b ''; do
    LABEL="...and no other word is one: '$w'"; ok unknown "$w"
done
LABEL="...and not by another case: bxtest1 and fileonly are none where a loose ref or a file would match them in any case (NTFS)"; ok unknown bxtest1; ok unknown fileonly "$TA/idroot/tools"
git init -q "$TA/lonely"; git -C "$TA/lonely" remote add origin "$TA/nowhere.git"; git -C "$TA/lonely" -c user.name=t -c user.email=t@example.invalid commit -q --allow-empty -m a; git -C "$TA/lonely" branch batch/LOCALONE; git -C "$TA/lonely" branch batch/-dash
LABEL="...nor one GitHub cannot be asked of, with no ref of it here: NOPE and --status"; ok unknown NOPE "$SRC/tools" "$TA/lonely"; ok unknown --status "$SRC/tools" "$TA/lonely"
LABEL="...nor a word that starts with a dash, though a branch of that name is here: -dash"; ok unknown -dash "$SRC/tools" "$TA/lonely"
LABEL="...but a batch built here is one with no network: its local ref (worktrees share them), in its own case alone"; ok known LOCALONE "$SRC/tools" "$TA/lonely"; ok unknown localone "$SRC/tools" "$TA/lonely"
# GB2: the nightly through the box, faked: tools/nightly.sh here, and on the box gate-box.sh and bus.sh beside a stub night.
NB=$TA/nbox/tools; mkdir -p "$NB" "$TA/nhome"; cp "$SRC/tools/gate-box.sh" "$SRC/tools/bus.sh" "$NB/"
cat > "$NB/nightly.sh" <<'STUB'
#!/bin/sh
[ -n "${CBS_GATE_ON_BOX:-}" ] || { echo here > "$TA/night-here"; exit 0; }
printf '%s\n' "${JDK_JAVA_OPTIONS:-}" > "$TA/night-jdk"
[ "$(pwd)" = "$(cd "$(dirname "$0")/.." && pwd)" ] || exit 9
date +%z > "$TA/night-zone"; mkdir -p "$HOME/.cbs-observations"; echo held > "$HOME/.cbs-observations/held.tsv"; echo green > "$HOME/.cbs-nightly-tier-green"
echo 'the night in full' > "$HOME/.cbs-nightly.log"
echo "2026-11-21 02:00 0.0.0 abc1234 4,000 months: RED; $HOME/.cbs-observations/misses.tsv; timing: loaded=0; $HOME/.cbs-timing/box/n1" | tee "$HOME/.cbs-nightly.txt"
printf 'nightly RED: the playtest\n' | sh "$(dirname "$0")/bus.sh" send jerus --kind info -
[ -z "${NIGHT_HOLD:-}" ] || { : > "$NIGHT_HOLD.held"; while [ ! -f "$NIGHT_HOLD" ]; do sleep 1; done; }
exit 1
STUB
nightrun() { NT=$1; shift; ( cd "$SRC" && HOME=$TA/nhome CBS_ME= GBOX_SERVE=$NB/gate-box.sh CBS_GATE_SSH="$TA/fake-ssh" CBS_GATE_HOST="$1" \
    CBS_BUS="$TA/bus-stub" TA=$TA sh "${2:-tools/nightly.sh}" ${3:-} ) > "$TA/night-$NT.out" 2>&1; }
rm -f "$BUS_LOG"; ( TZ=UTC-09:00; PATH="$TA/nopango:$PATH"; export TZ PATH; nightrun n1 box ); RC=$?
LABEL="GB2 tools/nightly.sh hands its night to the gate box, its checkout the night's, and keeps the night's exit"; ok test "$RC" = 1
LABEL="...its dates in the caller's zone, not the box's UTC"; ok grep -q -x -F '+0900' "$TA/night-zone"
LABEL="...the verdict, log and records copied home, paths named from here"
ok grep -q -x -F "2026-11-21 02:00 0.0.0 abc1234 4,000 months: RED; $TA/nhome/.cbs-observations/misses.tsv; timing: loaded=0; box:.cbs-timing/box/n1" "$TA/nhome/.cbs-nightly.txt"
ok sh -c "grep -q -x 'the night in full' '$TA/nhome/.cbs-nightly.log' && test -s '$TA/nhome/.cbs-nightly-tier-green' && test -s '$TA/nhome/.cbs-observations/held.tsv'"
LABEL="...and its red mail posted here through the relay"; ok one_send 'send jerus --kind info -'; ok grep -q -x -F '| nightly RED: the playtest' "$BUS_LOG"
LABEL="GB5 the box's night names its display, Monocle, to every JVM it starts"
ok grep -q -F -- '-Dcbs.display=monocle -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw' "$TA/night-jdk"
LABEL="...and a box without Pango says so in one line"
ok grep -q -x -F 'display: the box lacks libpangoft2: sudo apt install libpangoft2-1.0-0 (GB5: every display harness fails without it)' "$TA/night-n1.out"
rm -f "$BUS_LOG"; nightrun n2 nobox "$NB/gate-box.sh" --nightly
LABEL="GB2 with no gate box answering, the nightly mails jerus and runs here"; ok test -f "$TA/night-here"
ok one_send "send jerus --kind info --urgent --body The gate box cannot be reached (nobox): the nightly runs on the laptop."
if command -v flock > /dev/null; then   # the box's lock: flock is the box's, not Git Bash's
    upto() { i=0; while [ "$i" -lt 60 ] && ! sh -c "$1"; do sleep 1; i=$((i + 1)); done; }
    ( export NIGHT_HOLD=$TA/night-go; nightrun n3 box ) & NP=$!; upto "test -f '$TA/night-go.held'"
    nightrun n4 box; RC=$?
    LABEL="GB2 a second nightly while one runs is refused"; ok sh -c "test '$RC' = 3 && grep -q 'nightly: already running on the gate box' '$TA/night-n4.out'"
    ( export CBS_BUS="$TA/bus-stub"; boxlaunch box BXTEST4; exit "$RC" ) & GP=$!; upto "grep -q 'this gate waits for it' '$TA/box-BXTEST4.out' 2> /dev/null"
    LABEL="GB2 a gate waits while the nightly holds the gate box"; ok sh -c "test ! -f '$TA/boxhome/cbs/runs/bus-BXTEST4/ship.log'"
    : > "$TA/night-go"; wait "$NP"; wait "$GP"; RC=$?; RUNDIR=$TA/laptop/bus-BXTEST4; TAGV=$(cat "$RUNDIR/tag" 2>/dev/null)
    LABEL="...and ships once the night is done"; ok shipped BXTEST4; ok boxsaid BXTEST4 'gate: the gate box is held (nightly); this gate waits for it'
else echo "SKIP  GB2 the gate box's lock: no flock on this machine"; fi
# GB3: an ensemble through the gate box, faked: a checkout pushed to its own origin, the box its clone, a stub runner
# (on the box it plays the runs, ENS_PART=runs; here it hands them over, plays them here, or scores the box's) and mvn.
EO=$TA/ens-origin.git; EC=$TA/ens; GIT_ID='-c user.name=selftest -c user.email=selftest@example.invalid'
git init -q --bare "$EO"; git init -q "$EC"; git -C "$EC" config core.autocrlf false; mkdir -p "$EC/tools/ensemble" "$EC/src" "$TA/ebin" "$TA/ehome"
cp "$SRC/tools/gate-box.sh" "$SRC/tools/bus.sh" "$EC/tools/"; echo 'class A {}' > "$EC/src/A.java"
cat > "$EC/tools/ensemble/ensemble.sh" <<'STUB'
#!/bin/bash
cd "$(dirname "$0")/../.." || exit 1
O=${ENSEMBLE_OUT:-target/ensemble}/$1; mkdir -p "$O"
case ${ENS_PART:-} in
runs) echo "${RESUME:-} $JOBS ${SEEDS:-} ${JAVA_OPTS:-}" >> "$O/passes"; mkdir -p "$O/classes"; : > "$O/started"
    [ -z "${ENS_HOLD:-}" ] || until [ -f "$ENS_HOLD" ]; do sleep 1; done   # a run that started, playing
    [ ! -e "${ENS_YIELD:-}" ] || [ "$(wc -l < "$O/passes")" != 1 ] || exit 5
    echo box > "$O/AUTO2-0.csv"; exit 0 ;;
score) ls "$O" > "$O/seen.txt"; exit 4 ;;
esac
[ -z "${CBS_GATE_HOST-}" ] || exec sh tools/gate-box.sh --ensemble "$1"
git rev-parse --short HEAD > "$O/here.txt"
STUB
printf '#!/bin/sh\necho "$PWD $*" >> "%s/mvn.log"\n' "$TA" > "$TA/ebin/mvn"; chmod +x "$TA/ebin/mvn"
git -C "$EC" add -A && git -C "$EC" $GIT_ID commit -qm fixture && git -C "$EC" remote add origin "$EO" && git -C "$EC" push -q origin HEAD:refs/heads/batch/EN &&
    git -C "$EC" fetch -q origin && git -c core.autocrlf=false clone --no-local -q -b batch/EN "$EO" "$TA/ens-box"
BJ=$(sed -n 's/^BOX_JOBS=//p' "$SRC/tools/gate-box.sh")
ensrun() { EN=$1; H=$2; shift 2; ( cd "$EC" && env -u JDK_JAVA_OPTIONS -u JAVA_OPTS -u SEEDS -u POLICIES -u RESUME -u JOBS "$@" \
    PATH="$TA/ebin:$PATH" HOME="$TA/ehome" CBS_ME=builder GBOX_SERVE="$TA/ens-box/tools/gate-box.sh" CBS_GATE_SSH="$TA/fake-ssh" \
    CBS_GATE_HOST="$H" CBS_BUS="$TA/bus-stub" ENSEMBLE_OUT="$TA/ens-out" bash tools/ensemble/ensemble.sh "$EN" ) > "$TA/ens-$EN.out" 2>&1; }
echo '// not committed' >> "$EC/src/A.java"; ensrun EN1 box; RC=$?; git -C "$EC" checkout -q -- src
LABEL="GB3 an ensemble with src changes not committed is refused: the box runs the pushed commit"
ok sh -c "test $RC = 1 && grep -q 'holds changes not committed: commit and push them' '$TA/ens-EN1.out'"
echo 'class B {}' > "$EC/src/B.java"; git -C "$EC" add src; git -C "$EC" $GIT_ID commit -qm unpushed; ensrun EN2 box; RC=$?; git -C "$EC" reset -q --hard HEAD~1
LABEL="...as is a commit not on origin"; ok sh -c "test $RC = 1 && grep -q 'is not on origin, and the box runs the pushed commit: push it' '$TA/ens-EN2.out'"
ensrun EN3 box JAVA_OPTS=-Dcbs.earth=other.bin; RC=$?
LABEL="GB3 an ensemble naming its own data files runs here, built first, and says why"
ok sh -c "test $RC = 0 && test -s '$TA/ens-out/EN3/here.txt' && grep -q -F '$EC -q -B compile' '$TA/mvn.log' && grep -q -F \"ensemble: JAVA_OPTS names data files, where the box has its own copies of main's; EN3 runs on this laptop\" '$TA/ens-EN3.out'"
rm -f "$BUS_LOG"; ensrun EN4 nobox; RC=$?
LABEL="GB3 with no gate box answering, an ensemble mails jerus and runs here"
ok one_send "send jerus --kind info --urgent --body The gate box cannot be reached (nobox): the ensemble EN4 runs on the laptop."
ok sh -c "test $RC = 0 && test -s '$TA/ens-out/EN4/here.txt' && grep -q -F 'ensemble: no gate box answers (nobox); EN4 runs on this laptop' '$TA/ens-EN4.out'"
mkdir -p "$TA/ens-out/EN5"; : > "$TA/ens-out/EN5/stale.csv"; ensrun EN5 box SEEDS="0 1" JAVA_OPTS=-Dx=1 RESUME=1; RC=$?
LABEL="GB3 an ensemble goes to the gate box: the pushed commit's runs there, with its settings and the box's runs at once"
ok sh -c "grep -q -F 'ensemble: on the gate box box, tools at' '$TA/ens-EN5.out' && grep -q -x -F '1 $BJ 0 1 -Dx=1' '$TA/ens-box/target/ensemble/EN5/passes'"
LABEL="...its runs come home but their classes, in place of what was there, scored here with the score's exit"
ok sh -c "test $RC = 4 && grep -q -x AUTO2-0.csv '$TA/ens-out/EN5/seen.txt' && ! grep -q -x -e classes -e stale.csv '$TA/ens-out/EN5/seen.txt' && test -d '$TA/ens-box/target/ensemble/EN5/classes'"
if command -v flock > /dev/null && [ -d /proc/self ]; then   # the box's queue: its flock, and its serves read from /proc
    fake() { HOME="$GBOX_HOME" sh -c 'while [ ! -f "$0" ]; do sleep 1; done; :' "$TA/fakes.done" /fake/tools/gate-box.sh --serve "$@" & }
    rm -f "$TA/fakes.done"; fake gate GA; F1=$!; fake nightly; F2=$!; ensrun EN6 box; RC=$?; : > "$TA/fakes.done"; wait "$F1" "$F2"
    LABEL="GB3 with two heavy jobs on the gate box, an ensemble runs here and says why"
    ok sh -c "test $RC = 0 && test -s '$TA/ens-out/EN6/here.txt' && grep -q 'ensemble: the gate box has .* running or waiting (Jerus, 2026-11-20: the laptop is the overflow when two are); EN6 runs on this laptop' '$TA/ens-EN6.out'"
    ok sh -c "grep 'the gate box has' '$TA/ens-EN6.out' | grep 'gate GA' | grep -q nightly"
    rm -f "$TA/ens-go"; ( ensrun EN7 box ENS_HOLD="$TA/ens-go" RESUME=0 ) & EP=$!; upto "test -f '$TA/ens-box/target/ensemble/EN7/started'"
    ( export CBS_BUS="$TA/bus-stub"; boxlaunch box BXTEST5; exit "$RC" ) & GP=$!; upto "grep -q 'this gate waits for it' '$TA/box-BXTEST5.out' 2> /dev/null"
    LABEL="GB3 a gate that comes while an ensemble plays waits for the runs started, never beside them"
    ok sh -c "grep -q -F 'gate: the gate box is held (ensemble EN7); this gate waits for it' '$TA/box-BXTEST5.out' && test ! -f '$TA/boxhome/cbs/runs/bus-BXTEST5/ship.log'"
    upto "grep -q 'gate BXTEST5 came; the runs started finish, then EN7 waits' '$TA/ens-EN7.out'"; : > "$TA/ens-go"
    wait "$GP"; RC=$?; RUNDIR=$TA/laptop/bus-BXTEST5; TAGV=$(cat "$RUNDIR/tag" 2>/dev/null)
    LABEL="...and ships, the ensemble yielding the box to it"; ok shipped BXTEST5; ok grep -q 'ensemble: gate BXTEST5 came; the runs started finish, then EN7 waits' "$TA/ens-EN7.out"
    wait "$EP"; RC=$?
    LABEL="...which then plays the runs left, resumed, and they come home"
    ok sh -c "test $RC = 4 && test \"\$(cut -d' ' -f1 '$TA/ens-box/target/ensemble/EN7/passes' | tr '\n' ' ')\" = '0 1 ' && grep -q -x AUTO2-0.csv '$TA/ens-out/EN7/seen.txt'"
else echo "SKIP  GB3 the gate box's queue: no flock or /proc on this machine"; fi
kill "$FIXTURE_GUARD" 2>/dev/null || :; wait "$FIXTURE_GUARD" 2>/dev/null || :
echo "selftest: $((N - FAILS)) of $N passed"
if [ "${CBS_SHIPTEST_KEEP:-0}" = 1 ] || { [ "$FAILS" != 0 ] && [ -z "$KEEP_IN" ]; }; then echo "selftest area: $TA"
else
    [ "$FAILS" = 0 ] || { mkdir -p "$KEEP_IN/ship-selftest" && cp "$TA"/out.txt "$TA"/fail-*.txt "$KEEP_IN/ship-selftest/" 2>/dev/null
        echo "selftest outputs: $KEEP_IN/ship-selftest"; }
    cd /; rm -rf "$TA"
fi
exit "$FAILS"
