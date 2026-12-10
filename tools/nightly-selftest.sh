#!/bin/sh
# GR1: made-up figures and five merges, no JVM or network.
set -eu
export CBS_BUS="${TMPDIR:-/tmp}/no-bus-here"   # BW1: no case reaches MemWatch's real bus
ROOT=$(cd "$(dirname "$0")/.." && pwd)
. "$ROOT/tools/nightly-timing.sh"
. "$ROOT/tools/check-data.sh"
PAIRAWK=$ROOT/tools/timing-pair.awk
TEST=$(mktemp -d "${TMPDIR:-/tmp}/cbs-night-test-XXXXXXXX")
trap 'rm -rf "$TEST"' EXIT
ok() { if "$@"; then echo "PASS $CASE"; else echo "FAIL $CASE"; exit 1; fi; }
LOG=$TEST/lock.log
CASE='fresh lock records the running process and its start time'; nightly_lock "$TEST/lock"; ok test -d "$LOCK_ENTRY"
printf 'live log\n' >> "$LOG"
CASE='live lock refuses with exit 3'
if (nightly_lock "$TEST/lock"); then exit 1; else ok test "$?" = 3; fi
CASE='refusal preserves the owner and log'; ok grep -q 'live log' "$LOG"; ok test -d "$LOCK_ENTRY"
nightly_unlock
for stale in owner-999999999-gone "owner-$LOCK_PID-wrong-start"; do
    mkdir -p "$TEST/lock/$stale"
    CASE='stale or recycled PID lock is taken over'; nightly_lock "$TEST/lock"
    ok test "$(grep -c '^nightly recovered stale lock ' "$LOG")" = 1
    nightly_unlock
done
mkdir "$TEST/lock"
CASE='legacy empty lock is taken over'; nightly_lock "$TEST/lock"; ok grep -q 'recovered stale lock' "$LOG"; nightly_unlock
(
    MAIN="$TEST/assets with spaces"; mkdir -p "$MAIN/data" "$TEST/local/data" "$TEST/local/bin"; cd "$TEST/local"; unset JDK_JAVA_OPTIONS
    printf '#!/bin/sh\nexit 22\n' > bin/curl; chmod +x bin/curl; PATH="$(pwd)/bin:$PATH"; export PATH
    CASE='missing WorldData source fails loudly'
    if cbs_check_data "$MAIN" > "$TEST/data-report" 2>&1; then exit 1; else ok grep -q 'cannot read DATA_FILE' "$TEST/data-report"; fi
    mkdir -p src/main/java/ham/citybuildersim tools/world
    printf 'public static final String DATA_FILE = "data/world-2.bin";\n' > src/main/java/ham/citybuildersim/WorldData.java
    printf 'WD1 fixture' > "$MAIN/data/world-2.bin"; sha256sum "$MAIN/data/world-2.bin" > tools/world/world-2.sha256
    mv "$MAIN/data/world-2.bin" "$TEST/world-2.bin"
    CASE='missing current world fails instead of selecting an older world'
    if cbs_check_data "$MAIN" > "$TEST/data-report" 2>&1; then exit 1; else ok grep -q 'cannot fetch verified world-2' "$TEST/data-report"; fi
    mv "$TEST/world-2.bin" "$MAIN/data/world-2.bin"
    touch "$MAIN/data/earth-2.bin"; cbs_check_data "$MAIN"
    command -v cygpath >/dev/null 2>&1 && MAIN=$(cygpath -m "$MAIN")
    CASE='both current files are named'; ok test "$JDK_JAVA_OPTIONS" = "-Dcbs.earth=\"$MAIN/data/earth-2.bin\" -Dcbs.world=\"$MAIN/data/world-2.bin\""
    touch data/earth-2.bin; unset JDK_JAVA_OPTIONS; cbs_check_data "$MAIN"
    LOCAL=$(pwd); command -v cygpath >/dev/null 2>&1 && LOCAL=$(cygpath -m "$LOCAL")
    CASE='checkout Earth wins while missing world falls back to main'; ok test "$JDK_JAVA_OPTIONS" = "-Dcbs.earth=\"$LOCAL/data/earth-2.bin\" -Dcbs.world=\"$MAIN/data/world-2.bin\""
    JDK_JAVA_OPTIONS='-Xmx64m'; cbs_check_data "$MAIN"
    CASE='unrelated caller flags keep both data defaults'; ok test "$JDK_JAVA_OPTIONS" = "-Xmx64m -Dcbs.earth=\"$LOCAL/data/earth-2.bin\" -Dcbs.world=\"$MAIN/data/world-2.bin\""
    CALLER='-Xmx64m -Dcbs.earth="manual Earth.bin"'; JDK_JAVA_OPTIONS=$CALLER; cbs_check_data "$MAIN" > "$TEST/data-report"
    CASE='hand-set Earth stays while world is added'; ok test "$JDK_JAVA_OPTIONS" = "$CALLER -Dcbs.world=\"$MAIN/data/world-2.bin\""
    CASE='the report separates caller and named properties'; ok grep -q 'cbs.earth already set;.*cbs.world=.* named;' "$TEST/data-report"
    CALLER="$CALLER -Dcbs.world=\"manual world.bin\""; JDK_JAVA_OPTIONS=$CALLER; cbs_check_data "$MAIN"
    CASE='both hand-set data paths stay unchanged'; ok test "$JDK_JAVA_OPTIONS" = "$CALLER"
)
row() { printf 'PlanCheck\tplan 42 ms\t%s\t100\tms\tFAIL\t1\n' "$1"; }
judge() { awk -v mode=night -f "$PAIRAWK" "$TEST/old" "$TEST/new"; }
row 120 > "$TEST/old"; row 125 > "$TEST/new"
CASE='standing miss is named'; ok test "$(judge | cut -f1)" = STANDING
row 90 > "$TEST/old"
CASE='new miss is a candidate'; ok test "$(judge | cut -f1)" = SLOWER
row 120 | sed 's/100/130/' > "$TEST/old"
CASE='previous night uses its own budget'; ok test "$(judge | cut -f1)" = SLOWER
row 50 > "$TEST/old"; row 90 > "$TEST/new"
CASE='rise inside budget stays OK'; ok test "$(judge | cut -f1)" = OK
: > "$TEST/old"; row 125 > "$TEST/new"
CASE='first night judges budgets alone'; ok test "$(judge | cut -f1)" = FIRST
row 120 > "$TEST/old"; row 139 > "$TEST/new"
CASE='standing miss beyond margin is a candidate'; ok test "$(judge | cut -f1)" = SLOWER
row 138 > "$TEST/new"
CASE='exact margin stays standing'; ok test "$(judge | cut -f1)" = STANDING
CASE='paired medians reject noise and confirm standing deterioration'
for r in 1 2 3; do
    value=120; [ "$r" != 3 ] || value=900
    row "$value" | awk -v r="$r" 'BEGIN {OFS="\t"} {print "main",r,$0}'
    row 160 | awk -v r="$r" 'BEGIN {OFS="\t"} {print "batch",r,$0}'
done > "$TEST/pairs"
MARGIN=15; H=PlanCheck; L='plan 42 ms'; P=1; O=1
ok test "$(timing_judge "$TEST/pairs" | cut -f1)" = SLOWER
sed 's/160/125/g' "$TEST/pairs" > "$TEST/steady"; mv "$TEST/steady" "$TEST/pairs"
CASE='paired standing miss inside margin is steady'; ok test "$(timing_judge "$TEST/pairs" | cut -f1)" = STEADY
: > "$TEST/pairs"
CASE='missing pairs are inconclusive'; if timing_judge "$TEST/pairs" >/dev/null; then exit 1; else echo "PASS $CASE"; fi
(
    NIGHT=$TEST; PREV=old; ROUNDS=3
    timing_run() { mkdir -p "$2"; value=90; [ "$1" = old ] || value=130; row "$value" > "$2/timing.tsv"; echo "$1" >> "$TEST/order"; }
    CASE='production pairs alternate sides and judge the medians'
    ok test "$(timing_pair new | cut -f1)" = SLOWER
    ok test "$(tr '\n' ' ' < "$TEST/order")" = 'old new new old old new '
    # KTO1: a harness dies after its figure (the shape of 2026-11-30), which even the last run must not judge; then a side without the line.
    timing_run() { mkdir -p "$2"; row 130 > "$2/timing.tsv"; echo "$1" >> "$TEST/order"
        [ "$(wc -l < "$TEST/order")" -ne "$DIES" ] || { echo 'PlanCheck: FAIL: timed out after 1740 s' > "$2/unfinished"; return 2; }; }
    for DIES in 2 3 6; do
        : > "$TEST/order"
        CASE="a pair stops at its unfinished run $DIES, incomplete and never judged"
        if timing_pair new > "$TEST/incomplete"; then exit 1; else ok test "$?" = 2; fi
        ok test "$(wc -l < "$TEST/order")" -eq "$DIES"
        ok test "$(cat "$TEST/incomplete")" = "INCOMPLETE: round $(( (DIES + 1) / 2 )), batch side, PlanCheck at new: PlanCheck: FAIL: timed out after 1740 s"
    done
    timing_run() { mkdir -p "$2"; row 130 | sed 's/plan 42/another/' > "$2/timing.tsv"; }
    CASE='a side without the line stops the pair at the main side of round 1'
    if timing_pair new > "$TEST/incomplete"; then exit 1; else ok test "$?" = 2; fi
    ok grep -q '^INCOMPLETE: round 1, main side, PlanCheck at old: INCONCLUSIVE' "$TEST/incomplete"
    timing_run() { return 1; }
    CASE='a side that never ran stops it too'
    if timing_pair new > "$TEST/incomplete"; then exit 1; else ok grep -q 'at old: no whole run$' "$TEST/incomplete"; fi
)

CLONE=$TEST/repo; mkdir "$CLONE"; git -C "$CLONE" init -q
git -C "$CLONE" config core.autocrlf false
git -C "$CLONE" config user.name selftest; git -C "$CLONE" config user.email selftest@example.invalid
mkdir -p "$CLONE/src/main/java/ham/citybuildersim"
echo 'public static final String VERSION = "0.0.0";' > "$CLONE/src/main/java/ham/citybuildersim/GameVersion.java"
git -C "$CLONE" add .; git -C "$CLONE" commit -qm baseline
PREV=$(git -C "$CLONE" rev-parse HEAD); primary=$(git -C "$CLONE" branch --show-current)
for n in 1 2 3 4 5; do
    git -C "$CLONE" checkout -qb "batch/ST$n"
    echo "public static final String VERSION = \"0.0.$n\";" > "$CLONE/src/main/java/ham/citybuildersim/GameVersion.java"
    git -C "$CLONE" commit -qam "batch $n"
    git -C "$CLONE" checkout -q "$primary"
    git -C "$CLONE" merge -q --no-ff "batch/ST$n" -m "Merge batch/ST$n: fixture"
    [ "$n" != 3 ] || EXPECT=$(git -C "$CLONE" rev-parse HEAD)
done
FULL=$(git -C "$CLONE" rev-parse HEAD); SHA=$(git -C "$CLONE" rev-parse --short HEAD)
# KTO1: the production run, a stub suite in place of the JVMs: what ended by itself, and what did not.
counts() { awk -v closing="$CLOSING" -v want="$1" '($0 ~ closing) != want {print "misread: " $0; bad = 1} END {exit bad || !NR}'; }
CASE='every shape of a closing count is read, and nothing else'
printf '%s\n' '1 FAILED' '  12 FAILED' '1 FAILED of 20' 'LateCheck: 1 FAILED of 2' 'ReplayCheck: 1 failure(s)' 'StepsCheck: 2 failures' '1 check(s) failed.' '1 check(s) failed' '8 passed, 1 FAILED' | ok counts 1
printf '%s\n' '0 FAILED' 'StepsCheck: 0 failures' '8 passed, 0 FAILED' 'the 2 FAILED' '2 FAILED before it' 'ALL PASS' 'a line FAIL' | ok counts 0
SRC=$ROOT/src/main/java/ham/citybuildersim; harness=
for harness in $(sed -n '/ HARNESSES = List.of(/,/);/p' "$SRC/Timing.java" | grep -oE '"[A-Za-z0-9]+"' | tr -d '"'); do
    CASE="$harness's closing counts are read"
    grep -oE 'fails \+ "[^"]*"|"%n%s: %d [^"]*"' "$SRC/$harness.java" | sed -e 's/^fails + "/3/' -e "s/^\"%n%s: %d/$harness: 3/" -e 's/%n//; s/"$//' | ok counts 1
done
CASE='Timing.HARNESSES was read'; ok test -n "$harness"
(
    mvn() { :; }
    cat > "$CLONE/batch-check.sh" <<'EOF'
#!/bin/sh
C=target/checks; mkdir -p "$C"; printf 'a figure\n' > "$C/timing.tsv"
printf '1.0\t%s\t%s\n' GoodCheck 0 TallyCheck 1 ReplayCheck 1 LateCheck 1 GlobeCheck 1 ${DEAD:+LimitCheck 1 HeapCheck 3 DiedCheck 1 GoneCheck 134} > "$C/times.tsv"
printf 'a line FAIL\n\n1 FAILED\na toolkit word\n' > "$C/TallyCheck.log"; printf 'a line FAIL\r\n\r\nReplayCheck: 1 failure(s)\r\n' > "$C/ReplayCheck.log"
printf 'a line FAIL\n\n1 check(s) failed.\n' > "$C/GlobeCheck.log"
printf 'Exception in thread "x"\n\nLateCheck: 1 FAILED of 2\n' > "$C/LateCheck.log"; printf '1 FAILED\nFAIL: timed out after 1740 s\n' > "$C/LimitCheck.log"
printf -- '--- 1: a ---\nx OK\n--- 68: the Activity ---\na line FAIL\nhalf a lineTerminating due to java.lang.OutOfMemoryError: Java heap space\n' > "$C/HeapCheck.log"
printf 'a line FAIL\nException in thread "main" java.lang.IllegalStateException\n' > "$C/DiedCheck.log"; exit 4
EOF
    chmod +x "$CLONE/batch-check.sh"
    CASE='reds that ended by themselves make a whole run'; DEAD=; export DEAD; ok timing_run "$FULL" "$TEST/whole"; ok test ! -s "$TEST/whole/unfinished"
    CASE='a limit, the heap, a death and a crash are named as unfinished, with the section'; DEAD=1
    if timing_run "$FULL" "$TEST/part"; then exit 1; else ok test "$?" = 2; fi
    ok test "$(cut -d: -f1 "$TEST/part/unfinished" | tr '\n' ' ')" = 'LimitCheck HeapCheck DiedCheck GoneCheck '
    ok grep -q '^HeapCheck: half a lineTerminating due to java.lang.OutOfMemoryError: Java heap space, in --- 68: the Activity ---$' "$TEST/part/unfinished"
    ok test -s "$TEST/part/timing.tsv"
    rm "$CLONE/batch-check.sh"
)
NIGHT=$TEST/search; mkdir "$NIGHT"
timing_pair() {
    if git -C "$CLONE" merge-base --is-ancestor "$EXPECT" "$1"; then printf 'SLOWER\t90\t130\t100\tms\n'
    else printf 'STEADY\t90\t90\t100\tms\n'; fi
}
CASE='halving five merges names the third batch and version'
ok test "$(timing_search)" = "ST3 0.0.3 $EXPECT"

# Exercise retention through the production entry point with stubbed measurements.
TEST_STORE=$TEST/history; ORIG=$ROOT
timing_run() { mkdir -p "$2"; row 125 > "$2/timing.tsv"; }
timing_quiet() { return 0; }
sleep() { :; }
CBS_TIMING_WAIT_SECONDS=60
CASE='quiet first night becomes this machine baseline'; nightly_timing "$TEST_STORE" > "$TEST/quiet.log"
BASELINE=$(cat "$STORE/baseline"); ok test "$(cat "$BASELINE/loaded")" = 0
CBS_TIMING_WAIT_SECONDS=0
CASE='loaded night retains figures and leaves quiet baseline'; nightly_timing "$TEST_STORE" > "$TEST/loaded.log"
ok test "$(cat "$STORE/baseline")" = "$BASELINE"
CASE='loaded metadata and verdict are retained'; ok test "$(cat "$NIGHT/loaded")" = 1
CASE='machine data is isolated'; ok test "$STORE" = "$TEST_STORE/$(hostname | tr -d '\r\n' | tr -c 'A-Za-z0-9_.-' '_')"
# KTO1: the night goes on past an incomplete pair to the next miss, and an unfinished harness of its own run leaves the baseline.
(
    . "$ROOT/tools/nightly-timing.sh"
    two() { row "$1"; row "$1" | sed 's/PlanCheck/GridCheck/'; }
    git -C "$CLONE" rev-list --max-parents=0 "$FULL" > "$BASELINE/commit"; two 90 > "$BASELINE/timing.tsv"
    timing_quiet() { return 0; }
    timing_search() { echo 'ST3 0.0.3 fixture'; }
    timing_run() { mkdir -p "$2"; value=130; [ "$1" = "$FULL" ] || value=90; two "$value" > "$2/timing.tsv"
        [ "${3:-}" != PlanCheck ] || { echo 'PlanCheck: FAIL: timed out after 1740 s' > "$2/unfinished"; return 2; }; }
    CBS_TIMING_WAIT_SECONDS=60
    CASE='the pair after an incomplete one is judged'
    if nightly_timing "$TEST_STORE" > "$TEST/on.log"; then exit 1; else ok grep -q '^confirmation INCOMPLETE: round 1, main side, PlanCheck at ' "$TEST/on.log"; fi
    ok grep -q '^SLOWER GridCheck .* introduced by ST3 0.0.3 fixture$' "$TEST/on.log"; ok grep -q '^timing: 1 SLOWER, .* 1 incomplete; loaded=0' "$TEST/on.log"
    CASE='and the baseline stays'; ok test "$(cat "$STORE/baseline")" = "$BASELINE"
    timing_run() { mkdir -p "$2"; two 90 > "$2/timing.tsv"; echo 'WorldCheck: no closing count' > "$2/unfinished"; return 2; }
    CASE="the night's own unfinished harness is incomplete, its figures judged"
    if nightly_timing "$TEST_STORE" > "$TEST/own.log"; then exit 1; else ok grep -q '^INCOMPLETE: the hard run, WorldCheck: no closing count$' "$TEST/own.log"; fi
    ok grep -q '^OK: GridCheck ' "$TEST/own.log"; ok grep -q ' 1 incomplete; loaded=0' "$TEST/own.log"; ok test "$(cat "$STORE/baseline")" = "$BASELINE"
)
# HA1: the production tier entry point, with a no-JVM runner and the five merges above.
cd "$CLONE"
mkdir -p target; printf 'fixture\n' > target/classpath.txt
SEP=';'; LOG=$TEST/tier-report.log; : > "$LOG"
java() { printf '%s\n' "$*" >> "$TEST/tier-command"; return "${TIER_EXIT:-0}"; }
cat > batch-check.sh <<'EOF'
#!/bin/sh
echo "$*" >> "$TIER_JUDGE_LOG"
[ -z "${CBS_KNOWN_REDS:-}" ] && [ "${CBS_REJUDGE:-}" = rejudge ] || exit 1
exit "${TIER_JUDGE_EXIT:-0}"
EOF
chmod +x batch-check.sh
TIER_JUDGE_LOG=$TEST/tier-judge-command; export TIER_JUDGE_LOG TIER_JUDGE_EXIT
CBS_KNOWN_REDS=wrong-caller-record; CBS_REJUDGE=; export CBS_KNOWN_REDS CBS_REJUDGE
CASE='the nightly runs its tier on the fetched main tip'; nightly_tier "$TEST/tier-green"
ok grep -q 'AllChecks -f --nightly' "$TEST/tier-command"
CASE='observation tier leaves clocks to the serial timing run'
ok grep -q -- '-Dcbs.timing=soft -Dcbs.observations=hard' "$TEST/tier-command"
ok grep -q -- '--judge' "$TIER_JUDGE_LOG"
ok test "$(cat "$TEST/tier-green")" = "$FULL"
TIER_EXIT=5; TIER_JUDGE_EXIT=3
CASE='standing known reds are green under the common judge'; nightly_tier "$TEST/tier-green"
ok test "$(cat "$TEST/tier-green")" = "$FULL"
TIER_BASE=$(git rev-list --max-parents=0 "$FULL")
printf '%s\n' "$TIER_BASE" > "$TEST/tier-green"
TIER_EXIT=1; TIER_JUDGE_EXIT=4
CASE='a red tier reports all merges since its last green'
if nightly_tier "$TEST/tier-green"; then exit 1; else ok test "$?" = 4; fi
ok grep -q "merges since $TIER_BASE..$FULL" "$LOG"
for n in 1 2 3 4 5; do ok grep -q "Merge batch/ST$n:" "$LOG"; done
CASE='a red night cannot advance the green commit'; ok test "$(cat "$TEST/tier-green")" = "$TIER_BASE"
TIER_JUDGE_EXIT=1
CASE='an incomplete judged run also preserves the last green'
if nightly_tier "$TEST/tier-green"; then exit 1; else ok test "$?" = 1; fi
ok test "$(cat "$TEST/tier-green")" = "$TIER_BASE"
# PO1: a reached premise, then five merges that move its path; a miss stays informational.
ORIG=$ROOT
HISTORY=$TEST/observations
printf 'ObservationCheck\tplayed premise\tREACHED\n' > "$CLONE/observations.tsv"
FULL=$TIER_BASE
CASE='a reached observation records its own last-held commit'; nightly_observations "$HISTORY" > "$TEST/observed-held"
ok grep -q "$FULL" "$HISTORY/held.tsv"
FULL=$(git rev-parse HEAD)
printf 'ObservationCheck\tplayed premise\tMISSED\nObservationCheck\tplayed premise\tREACHED\nObservationCheck\tother premise\tREACHED\n' > "$CLONE/observations.tsv"
CASE='a miss returns zero and reports the last-held merge range'; nightly_observations "$HISTORY" > "$TEST/observed-miss"
ok grep -q "merges since last held $TIER_BASE..$FULL" "$TEST/observed-miss"
for n in 1 2 3 4 5; do ok grep -q "Merge batch/ST$n:" "$TEST/observed-miss"; done
CASE='a miss in one sample wins, and another line advances independently'
ok grep -q "played premise.*$TIER_BASE" "$HISTORY/held.tsv"
ok grep -q "other premise.*$FULL" "$HISTORY/held.tsv"
printf 'ObservationCheck\tnew premise\tMISSED\n' > "$CLONE/observations.tsv"
CASE='a first miss says that no last hold exists'; nightly_observations "$HISTORY" > "$TEST/observed-first"
ok grep -q 'no earlier held reading' "$TEST/observed-first"
printf 'ObservationCheck\tplayed premise\tREACHED\n' > "$CLONE/observations.tsv"
CASE='a later hold advances just that line'; nightly_observations "$HISTORY" > "$TEST/observed-again"
ok grep -q "played premise.*$FULL" "$HISTORY/held.tsv"
: > "$CLONE/observations.tsv"
CASE='an absent reading record is incomplete'
if nightly_observations "$HISTORY" > "$TEST/observed-empty"; then exit 1; else ok test "$?" = 1; fi
COLD=$TEST/cold-observations
mkdir "$COLD"; printf 'stale\tpartial\told\n' > "$COLD/held.new"
printf 'ObservationCheck\tcold premise\tMISSED\n' > "$CLONE/observations.tsv"
CASE='a cold all-miss night clears an interrupted state write'
nightly_observations "$COLD" > "$TEST/observed-cold"
ok test ! -s "$COLD/held.tsv"
# BW1: the night's verdict is mail only when the playtest is red or a line slower, to Jerus and the gate's keeper.
BUSLOG=$TEST/bus.log; CBS_BUS=$TEST/bus-stub; export CBS_BUS BUSLOG
printf '#!/bin/sh\necho "$*" >> "$BUSLOG"; cat >> "$BUSLOG"\n' > "$CBS_BUS"; chmod +x "$CBS_BUS"
FULL=$(git -C "$CLONE" rev-parse HEAD); slower=0; SLOWER_BY=
CASE='a green night sends nothing'; nightly_mail 0 'green verdict'; ok test ! -e "$BUSLOG"
CASE='a red playtest mails Jerus and the keeper, naming the batch at the tip'; nightly_mail 1 'red verdict'
ok test "$(grep -c '^send ' "$BUSLOG")" = 2; ok grep -q '^send jerus --kind info -$' "$BUSLOG"; ok grep -q '^send orchestrator ' "$BUSLOG"
ok grep -q "playtest red on ST5's merge" "$BUSLOG"; ok grep -q '^red verdict$' "$BUSLOG"
: > "$BUSLOG"; slower=1; SLOWER_BY=' ST3'
CASE='a slower line names the batch that introduced it'; nightly_mail 0 'slow verdict'; ok grep -q 'slower, introduced by ST3$' "$BUSLOG"
echo 'nightly selftest OK'
