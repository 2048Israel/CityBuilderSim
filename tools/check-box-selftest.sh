#!/bin/sh
# batch-check.sh on a faked gate box (GB7): a throwaway origin, two checkouts of it, a box that is a folder here, stub mvn and
# java whose harnesses are red as their source says. Every way in is compared with --here; then the box's order, its failures
# and what a stopped run leaves. The box's slots and what comes there need its flock and /proc: those cases skip on the laptop.
#   sh tools/check-box-selftest.sh      twenty minutes on the laptop, seven on the box; exit: the failed cases. CBS_BOXTEST_KEEP=1 keeps the area.
# WHY (GB7): every builder's check goes this way, and one that says green when the box says red ships the red.
unset CBS_GATE_RUN CBS_SHIP_COPY CBS_GATE_ON_BOX CBS_CHECK_PART CBS_KNOWN_REDS CBS_REJUDGE CBS_GATE_NIGHTLY JDK_JAVA_OPTIONS CBS_LOCKED CBS_PROC
SRC=$(cd "$(dirname "$0")/.." && pwd) || exit 2
TA=$(mktemp -d "${TEMP:-/tmp}/cbs-check-selftest-XXXXXXXX") || exit 2; TA=$(cd "$TA" && pwd)
FAILS=0; N=0
ok() { N=$((N + 1)); if "$@" > /dev/null 2>&1; then echo "PASS  $LABEL"; else echo "FAIL  $LABEL"; FAILS=$((FAILS + 1)); cp "$TA/out.txt" "$TA/fail-$N.txt" 2> /dev/null; fi; }
upto() { i=0; while [ "$i" -lt 60 ] && ! sh -c "$1"; do sleep 1; i=$((i + 1)); done; }
said() { grep -q -F -- "$1" "$TA/out.txt"; }
REAL_JAVA=$(command -v java); REAL_GIT=$(command -v git); REAL_MKTEMP=$(command -v mktemp); export REAL_JAVA REAL_GIT REAL_MKTEMP TA
mkdir -p "$TA/bin" "$TA/home" "$TA/proc" "$TA/boxhome/cbs"; cd "$TA" || exit 2
# the stubs: a harness is red where its source says so, holds while HOLD stands, and marks each moment it runs; asked as AllChecks asks
cat > bin/mvn <<'STUB'
#!/bin/sh
for a in "$@"; do case $a in -Dmdep.outputFile=*) echo stub.jar > "${a#*=}"; exit 0 ;; esac; done
[ -z "${STUB_BOX_BROKEN:-}" ] || [ -z "${CBS_GATE_ON_BOX:-}" ] || { echo 'the box cannot build it'; exit 1; }
! grep -q -r 'BUILD BROKEN' src || { echo "[ERROR] /x/src/main/java/ham/Aa.java:[1,1] broken"; exit 1; }
mkdir -p target/classes
STUB
cat > bin/java <<'STUB'
#!/bin/sh
case "$*" in
*KnownReds.java*) exec "$REAL_JAVA" "$@" ;;
*tools.Stale*) echo '0 firm findings, 0 soft.'; exit 0 ;;
*ham.citybuildersim.AllChecks*) ;;
*) exit 0 ;;
esac
W=here; [ -z "${CBS_GATE_ON_BOX:-}" ] || W=box
echo "$W $(pwd) $* JDK=${JDK_JAVA_OPTIONS:-}" >> "$TA/runs.log"
ASK=; while [ "$1" != -f ]; do case $1 in -Dcbs.admit=*) ASK=${1#*=} ;; esac; shift; done; shift; F=0; R=0; : > target/checks/times.tsv; A=" $* "
for f in src/main/java/ham/citybuildersim/*Check.java; do
    h=$(basename "$f" .java)
    case $A in *" --gate "*) case $h in NnCheck) case $A in *" NnCheck "*) ;; *) continue ;; esac ;; esac ;;
    *) m=0; for a in "$@"; do ! printf '%s' "$h" | grep -q -i -F -- "$a" || m=1; done; [ "$m" = 1 ] || continue ;; esac
    [ -z "$ASK" ] || until "$ASK" tools/check-box.sh --admit >> "$TA/ask.txt"; do sleep 1; done
    echo "$W ran $h" > "target/checks/$h.log"; R=$((R + 1)); c=0
    ! grep -q HOLDS "$f" || { echo $$ > "$TA/$W.held"; while [ -e "$TA/hold" ]; do date +%s > "$TA/$W.tick"; sleep 1; done; }
    t=$(sed -n 's/.*FAILS: //p' "$f"); [ -z "$t" ] || { c=1; F=$((F + 1)); printf '%s  FAILED - exit 1 (0.1s)\n    %s FAIL\n' "$h" "$t"; }
    printf '%s\t%s\t%s\n' "$(sed -n 's/.*SECONDS: //p' "$f" | grep . || echo 60)" "$h" "$c" >> target/checks/times.tsv
done
echo "$R harnesses run in 1s: $((R - F)) passed, $F failed"; exit "$F"
STUB
printf '#!/bin/sh\ncat "$TA/pct"\n' > bin/powershell.exe
cat > bin/fake-ssh <<'STUB'
#!/bin/sh
while [ "$#" -gt 0 ]; do case "$1" in -o) shift 2 ;; -n) shift; exec < /dev/null ;; *) break ;; esac; done
[ "$1" = box ] && [ ! -e "$TA/boxdown" ] || exit 255
[ "$2" != true ] || exit 0
sh -c 'echo $$ > "$TA/ssh.pid"; exec cat' | env -u CBS_KNOWN_REDS -u CBS_GATE_NIGHTLY -u JDK_JAVA_OPTIONS HOME="$TA/boxhome" sh -c "$2"   # ssh.pid killed is the connection dropped
STUB
printf '#!/bin/sh\nprintf "%%s\\n" "$*" >> "$TA/bus.log"\n' > bin/bus
printf '#!/bin/sh\ncase "$HOME: $* " in */boxhome:*" fetch "*) while [ -e "$TA/hang" ]; do date +%%s > "$TA/fetch.tick"; sleep 1; done ;; *" clone -q --no-hardlinks "*) : > "$TA/clone.tick"; while [ -e "$TA/hang" ]; do sleep 1; done; exit 1 ;; esac\nexec "$REAL_GIT" "$@"\n' > bin/git
printf '#!/bin/sh\ncase $* in *boxhome/cbs/runs/check-*) [ ! -f "$TA/says" ] || { read -r s < "$TA/says"; [ "$s" != fail ] || exit 1; [ "$s" = nothing ] || echo "$s"; exit 0; } ;; esac\nexec "$REAL_MKTEMP" "$@"\n' > bin/mktemp
chmod +x bin/*; echo 50 > pct
# the repository: the files under test and harnesses of one line
export GIT_CONFIG_GLOBAL="$TA/gitconfig"; git config --global user.name selftest; git config --global user.email selftest@example.invalid; git config --global core.autocrlf false
git init -q --bare origin.git; git -C origin.git symbolic-ref HEAD refs/heads/main; git init -q w1; git -C w1 symbolic-ref HEAD refs/heads/main
J=src/main/java/ham/citybuildersim; mkdir -p "w1/$J" w1/tools w1/docs/notes
cp "$SRC/batch-check.sh" w1/; for f in check-box gate-box gate gate-id bus pick known-reds check-data; do cp "$SRC/tools/$f.sh" w1/tools/; done; cp "$SRC/$J/KnownReds.java" "w1/$J/"
for h in Aa Bb Nn; do echo "// ${h}Check" > "w1/$J/${h}Check.java"; done
printf '    static final String[] HARNESSES = { "AaCheck", "BbCheck", "NnCheck", "CcCheck" };\n    static final List<String> NIGHTLY = List.of(\n            "NnCheck");\n' > "w1/$J/AllChecks.java"
printf '## Which harnesses read which class\n\n| [Aa](x) | AaCheck |\n' > w1/docs/harnesses.md; echo '# gate' > w1/docs/notes/gate.txt
echo 'BbCheck | an old fault | FIX | 2026-11-12 | fixture' > w1/docs/notes/known-reds.txt; echo target/ > w1/.gitignore; echo '<project/>' > w1/pom.xml
git -C w1 add -A; git -C w1 commit -q -m main; git -C w1 remote add origin "$TA/origin.git"; git -C w1 push -q origin main; git -C w1 fetch -q origin
git clone -q origin.git boxhome/cbs/main; git -C w1 worktree add -q -b batch/W2 ../w2; git -C w1 checkout -q -b batch/W1
set_() { echo "// $2" > "$TA/w1/$J/$1.java"; }   # what a harness's source says, uncommitted
check() { D=$1; shift; ( cd "$TA/$D" && HOME="$TA/home" PATH="$TA/bin:$PATH" CBS_BUS="$TA/bin/bus" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST="${BOXNAME-box}" \
    CBS_PROC="${CBS_PROC:-$TA/proc}" CBS_CHECK_POLL=1 CBS_ME=builder sh ./batch-check.sh "$@" ) > "$TA/${OUTF:-out.txt}" 2>&1; RC=$?; }
verdict() { grep -E '^(suite|    )' "$TA/out.txt" | grep -v 'docs/\|tools/\|src/\|^    [ M?][ M?] '; }
ran() { : > "$TA/runs.log"; check "$@"; WHERE=$(cut -d ' ' -f1 "$TA/runs.log" | sort -u | tr '\n' ' '); }
left() { [ -z "$(ls -d "$TA"/boxhome/cbs/runs/check-* 2> /dev/null)" ]; }
alone() { left && ! kill -0 "$(cat "$TA/box.held")" 2> /dev/null; }   # no folder, and the stub harness's JVM gone
BOX_() { HOME="$TA/home" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST=box bash "$TA/w1/tools/check-box.sh" "$@"; }

echo '--- each way in, on the box and here: the same verdict and exit code ---'
same() { # LABEL, the exit wanted, the arguments: on the box, then --here
    L=$1; WANT=$2; shift 2; ran w1 "$@"; B=$RC; BW=$WHERE; verdict > "$TA/v.box"; cp "$TA/out.txt" "$TA/out.box"
    ran w1 --here "$@"; verdict > "$TA/v.here"; LABEL="$L: exit $WANT from both, on the box ($B) and here ($RC), one verdict"
    ok sh -c "[ '$B/$RC' = '$WANT/$WANT' ] && [ '$BW/$WHERE' = 'box /here ' ] && cmp -s $TA/v.box $TA/v.here"; }
same 'a named harness, green' 0 AaCheck
check w1 AaCheck; LABEL='...its log home from the box, and nothing left there'; ok grep -q -x 'box ran AaCheck' w1/target/checks/AaCheck.log; ok left
LABEL='...under Monocle, its scratch folder in the run, main'"'"'s data not asked of the laptop'
ok sh -c "tail -1 '$TA/runs.log' | grep -q -- '-Djava.io.tmpdir=$TA/boxhome/cbs/runs/check-W1[^ ]*/tmp -Dcbs.display=monocle'"
LABEL='...with an hour a harness there, two here'; ok sh -c "grep '^box ' '$TA/runs.log' | grep -q -- '-Dcbs.harness.seconds=3600'"
ran w1 --here AaCheck; ok sh -c "grep '^here ' '$TA/runs.log' | grep -q -- '-Dcbs.harness.seconds=7200'"
set_ BbCheck 'FAILS: an old fault'; same 'a known red' 3 BbCheck
set_ AaCheck 'FAILS: a new fault';  same 'a NEW red, an uncommitted edit' 4 AaCheck
echo 'AaCheck | a new fault | FIX | 2026-11-12 | fixture' > reds; export CBS_KNOWN_REDS="$TA/reds"; same 'a record the caller names' 3 AaCheck; unset CBS_KNOWN_REDS
same 'a pick' 4 --pick
LABEL='...the harnesses the edits picked, and no other'; ok sh -c "grep -q -- ' -f AaCheck BbCheck TimingCheck JDK' '$TA/runs.log' || grep -q -- ' -f AaCheck BbCheck' '$TA/runs.log'"
set_ CcCheck 'FAILS: a fault of a file not added'; same 'an untracked harness' 4 CcCheck; rm "w1/$J/CcCheck.java"
same 'the suite' 4
LABEL='...the gate tier, the nightly one picked out'; ok sh -c "grep -q -- ' -f --gate JDK' '$TA/runs.log' && grep -q 'suite.*NEW\|NEW red' '$TA/out.box'"
set_ NnCheck 'FAILS: a night fault'; same 'the suite with a nightly harness that changed' 4
LABEL='...which runs on the box too'; ok grep -q 'NnCheck' out.box
git -C w1 checkout -q -- "$J"; git -C w1 commit -q --allow-empty -m 'a commit not pushed'; same 'a commit not pushed, the tree clean' 0 AaCheck
ran w1 --fast; B=$RC; LABEL='--fast goes nowhere: exit 0, no suite'; ok sh -c "[ '$B' = 0 ] && [ -z '$WHERE' ]"
ran w1 --bogus; LABEL='a usage error is told before the box is asked: exit 2'; ok sh -c "[ $RC = 2 ] && ! grep -q '^box' '$TA/out.txt'"
echo '// BUILD BROKEN' > "w1/$J/Aa.java"; ran w1 AaCheck; LABEL='a build failure here: exit 1, nothing sent'; ok sh -c "[ $RC = 1 ] && [ -z '$WHERE' ] && ! grep -q '^box' '$TA/out.txt'"
rm "w1/$J/Aa.java"; export STUB_BOX_BROKEN=1; ran w1 AaCheck; unset STUB_BOX_BROKEN
LABEL='a build failure on the box alone: exit 1, its compile.txt home'; ok sh -c "[ $RC = 1 ] && [ -z '$WHERE' ] && grep -q 'the box cannot build it' w1/target/checks/compile.txt"; ok left
for v in CBS_GATE_RUN CBS_SHIP_COPY CBS_GATE_ON_BOX; do
    export $v=1; ran w1 AaCheck; unset $v; LABEL="a gate's own run ($v) stays where it is, its limit GF1's"
    ok sh -c "[ $RC = 0 ] && ! grep -q '^box  ' '$TA/out.txt' && { [ $v = CBS_GATE_ON_BOX ] || ! grep -q 'cbs.harness.seconds' '$TA/runs.log'; }"
done
BOXNAME= ran w1 AaCheck; LABEL='CBS_GATE_HOST= runs it here, as no box named does'; ok sh -c "[ $RC = 0 ] && [ '$WHERE' = 'here ' ]"
JDK_JAVA_OPTIONS=-Dcbs.parallel=1; export JDK_JAVA_OPTIONS; ran w1 AaCheck; LABEL='a plain JVM option goes along'; ok sh -c "[ '$WHERE' = 'box ' ] && grep -q 'JDK=.*-Dcbs.parallel=1' '$TA/runs.log'"
JDK_JAVA_OPTIONS=-Dcbs.earth=C:/x/other.bin; ran w1 AaCheck; unset JDK_JAVA_OPTIONS
LABEL="one that names another file keeps the run here, said"; ok sh -c "[ '$WHERE' = 'here ' ] && grep -q 'JDK_JAVA_OPTIONS holds -Dcbs.earth=C:/x/other.bin, which the box does not take' '$TA/out.txt'"

echo '--- a run too short for the trip stays ---'
rm -f home/.cbs-check-times.tsv; set_ AaCheck 'SECONDS: 3'; ran w1 AaCheck; LABEL='a harness the box has not timed goes there'; ok test "$WHERE" = 'box '
ran w1 AaCheck; LABEL='one it ran in 3 s stays here, said'; ok sh -c "[ '$WHERE' = 'here ' ] && grep -q '^box  *3 s on the box, too short for the trip' '$TA/out.txt'"
ran w1 AaCheck BbCheck; LABEL='...but not beside one it has not timed'; ok test "$WHERE" = 'box '
echo 90 > pct; ran w1 AaCheck; LABEL='...nor with the laptop over its commit'; ok test "$WHERE" = 'box '; echo 50 > pct
rm -f home/.cbs-check-times.tsv; printf '// FAILS: a fast end\n// SECONDS: 3\n' > "w1/$J/AaCheck.java"; ran w1 AaCheck; ran w1 AaCheck
LABEL='a harness that ended red has no length'; ok test "$WHERE" = 'box '
git -C w1 checkout -q -- "$J"; rm -f home/.cbs-check-times.tsv

echo '--- a box that does not answer, and the 85% rule ---'
: > boxdown; rm -f bus.log; ran w1 AaCheck; LABEL='no box answers: here, said, and jerus mailed'
ok sh -c "[ $RC = 0 ] && [ '$WHERE' = 'here ' ] && grep -q '^box  *no gate box answers (box); this check runs on the laptop (50% committed)' '$TA/out.txt'"
ok grep -q -x -F "send jerus --kind info --urgent --body The gate box cannot be reached (box): builders' checks run on the laptop until it can." bus.log
check w1 AaCheck; LABEL='...once an outage, not once a check'; ok test "$(wc -l < bus.log | tr -d ' ')" = 1
echo 90 > pct; : > runs.log; OUTF=wait.txt check w1 AaCheck & WP=$!; upto "grep -q 'waits for either' '$TA/wait.txt'"
LABEL='...and over 85% it waits, said'; ok sh -c "grep -q 'the laptop is at 90% committed (it takes one under 85%), so this check waits for either' '$TA/wait.txt' && [ ! -s '$TA/runs.log' ]"
rm -f boxdown; wait "$WP"; LABEL='...and takes the box when it answers again'; ok grep -q '^box ' runs.log; ok test ! -e home/.cbs-gate-box-down
echo 50 > pct; gate() { rm -rf proc/.7; mkdir -p proc/.7; printf "${1:-sh\\0/tmp/cbs-gate-XX-12345678/ship.sh\\0batch/XX\\0}" > proc/.7/cmdline; rm -rf proc/7; mv proc/.7 proc/7; }   # a gate on the laptop, as its /proc shows it: whole when it appears (GB8: an ask between mkdir and printf saw none)
admit() { CBS_PROC="$TA/proc" PATH="$TA/bin:$PATH" bash w1/tools/check-box.sh --admit > out.txt; R1=$?; }
for c in 'sh\0tools/gate.sh\0XX\0--dry-run\0' '/usr/bin/sh\0/c/a b/tools/gate.sh\0XX\0' 'sh\0/tmp/cbs-gate-XX-12345678/ship.sh\0batch/XX\0'; do
    gate "$c"; admit; LABEL="a gate on the laptop is seen: $(printf "$c" | tr "\000" " ")"; ok sh -c "[ $R1 = 1 ] && grep -q -x 'a gate or dry run is on the laptop' '$TA/out.txt'"; done
for c in 'bash\0-c\0sh tools/gate.sh XX > o; sh tools/wait.sh\0' 'sh\0/c/x/tools/gate-box.sh\0XX\0--dry-run\0' 'sh\0/tmp/cbs-gate-selftest/r/tools/nightly.sh\0'; do
    gate "$c"; admit; LABEL="no gate on the laptop: $(printf "$c" | tr "\000" " ")"; ok test "$R1" = 0; done
rm -r proc/7
: > boxdown; gate; : > runs.log; OUTF=wait.txt check w1 AaCheck & WP=$!; upto "grep -q 'waits for either' '$TA/wait.txt'"
LABEL='beside a gate on the laptop it waits, said'; ok sh -c "grep -q 'a gate or dry run is on the laptop, so this check waits for either' '$TA/wait.txt' && [ ! -s '$TA/runs.log' ]"
rm -r proc/7; wait "$WP"; LABEL='...until that ends'; ok grep -q '^here ' runs.log
LABEL='a run that falls back is one harness at a time, each asked for'; ok grep -q '^here .* -Dcbs.parallel=1 -Dcbs.admit=.*bash' runs.log
ran w1 --here AaCheck; LABEL='...one that was sent with --here is not'; ok sh -c "[ '$WHERE' = 'here ' ] && ! grep -q 'cbs.admit' '$TA/runs.log'"
set_ AaCheck HOLDS; : > hold; rm -f here.held ask.txt w1/target/checks/BbCheck.log; OUTF=wait.txt check w1 AaCheck BbCheck & WP=$!; upto "test -e '$TA/here.held'"
echo 88 > pct; rm -f hold; upto "grep -q 88 '$TA/ask.txt'"; LABEL='...and its next one waits while the laptop is over its commit'; ok sh -c "grep -q -x 'the laptop is at 88% committed (it takes one under 85%)' '$TA/ask.txt' && [ ! -e w1/target/checks/BbCheck.log ]"
gate; upto "grep -q gate '$TA/ask.txt'"; echo 50 > pct; : > ask.txt; upto "grep -q gate '$TA/ask.txt'"   # 88 stands until an ask has seen the gate (admits() reads /proc, then the percentage), and one more is made at 50
LABEL='...and while a gate is there'; ok sh -c "grep -q -x 'a gate or dry run is on the laptop' '$TA/ask.txt' && [ ! -e w1/target/checks/BbCheck.log ]"
rm -r proc/7; wait "$WP"; LABEL='...and then runs'; ok grep -q -x 'here ran BbCheck' w1/target/checks/BbCheck.log; git -C w1 checkout -q -- "$J"; rm -f boxdown
git -C origin.git update-ref refs/heads/batch/XX "$(git -C origin.git rev-parse refs/heads/main)"   # GB8: gate.sh takes a word for a batch only when its branch is on origin
: > hang; rm -f clone.tick; ( cd w1 && CBS_GATE_HOST= TMP="$TA" PATH="$TA/bin:$PATH" exec sh tools/gate.sh XX --dry-run ) > gate.txt 2>&1 & GP=$!; upto "test -e '$TA/clone.tick'"
LABEL='gate.sh itself, at its clone, is seen in the real /proc'; PATH="$TA/bin:$PATH" bash w1/tools/check-box.sh --admit > out.txt; R1=$?; ok sh -c "[ $R1 = 1 ] && grep -q -x 'a gate or dry run is on the laptop' '$TA/out.txt'"
: > boxdown; : > runs.log; OUTF=wait.txt CBS_PROC=/proc check w1 AaCheck & WP=$!; upto "grep -q 'waits for either' '$TA/wait.txt'"; LABEL='...and no harness starts beside it'
ok sh -c "grep -q 'a gate or dry run is on the laptop, so this check waits for either' '$TA/wait.txt' && [ ! -s '$TA/runs.log' ]"; rm -f hang; wait "$GP"; rm -f boxdown; wait "$WP"; rm -rf cbs-gate-XX-*
mkdir cbs-gate-XX-87654321; printf 'while [ ! -e "$TA/gate.done" ]; do sleep 1; done\n' > cbs-gate-XX-87654321/ship.sh; sh "$TA/cbs-gate-XX-87654321/ship.sh" batch/XX & GP=$!; sleep 1
LABEL='a gate that runs is seen in the real /proc'; PATH="$TA/bin:$PATH" bash w1/tools/check-box.sh --admit > out.txt; R1=$?; ok sh -c "[ $R1 = 1 ] && grep -q -x 'a gate or dry run is on the laptop' '$TA/out.txt'"; : > gate.done; wait "$GP"
if [ -f "$SRC/target/classpath.txt" ]; then   # the real AllChecks, asking the real question of a faked laptop
    win() { cygpath -m "$1" 2> /dev/null || echo "$1"; }; SEP=:; ! command -v cygpath > /dev/null || SEP=';'
    echo 88 > pct; : > real.txt; ( cd w1 && CBS_PROC="$TA/proc" PATH="$TA/bin:$PATH" "$REAL_JAVA" -Dcbs.timing=soft -Dcbs.parallel=1 -Dcbs.admit="$(win "$(command -v bash)")" \
        -cp "$(win "$SRC")/target/classes$SEP$(cat "$SRC/target/classpath.txt")" ham.citybuildersim.AllChecks -f BuildingDataCheck > "$TA/real.txt" 2>&1; echo "exit $?" >> "$TA/real.txt" ) & RP=$!
    upto "grep -q 'start held' '$TA/real.txt'"; LABEL='AllChecks itself starts no harness while the laptop takes none, said'
    ok sh -c "grep -q -x 'memory: BuildingDataCheck start held, the laptop is at 88% committed (it takes one under 85%)' '$TA/real.txt' && [ ! -e w1/target/checks/BuildingDataCheck.log ]"
    echo 50 > pct; wait "$RP"; LABEL='...and starts it when it does'; ok grep -q '^1 harness run in .* 1 passed' real.txt; ok grep -q -x 'exit 0' real.txt
else echo 'SKIP  AllChecks asking: nothing built here (./batch-check.sh --fast)'; fi

echo '--- a check there has its own folder, and touches no other ---'
mkdir -p boxhome/keep boxhome/empty boxhome/cbs/runs/check-W1.abcdef; for d in . keep cbs/runs/check-W1.abcdef; do echo kept > "boxhome/$d/f"; done
snap() { ( cd "$TA/boxhome" && find . -path ./cbs/main/.git -prune -o -type f -not -name '*.lock' -print | sort | while read -r f; do echo "$f $(cksum < "$f")"; done ); }
snap > snap.before; kept() { snap | cmp -s - "$TA/snap.before"; }
for m in fail nothing "$TA/boxhome/empty" "$TA/boxhome/keep" "$TA/boxhome" "$TA/boxhome/cbs/runs/check-W1./../.." "$TA/boxhome/cbs/runs/check-W1.abcdef"; do
    echo "$m" > says; ran w1 AaCheck; rm says; LABEL="mktemp there says ${m#"$TA/"}: nothing is unpacked, served or removed, and the check runs here"
    ok sh -c "[ '$WHERE' = 'here ' ] && grep -q '^box  *no folder for this check could be made there' '$TA/out.txt'"; ok kept
done
for d in . keep cbs cbs/runs cbs/runs/check-W1.abcdef; do
    ( cd "boxhome/$d" && HOME="$TA/boxhome" bash "$TA/w1/tools/check-box.sh" --serve W1 < /dev/null ) > out.txt 2>&1; R1=$?
    LABEL="a serve in $d refuses, and removes nothing"; ok sh -c "[ $R1 = 1 ] && grep -q 'is no folder this check made there' '$TA/out.txt'"; ok kept
done
for d in . keep cbs/runs; do
    ( cd "boxhome/$d" && HOME="$TA/boxhome" sh -c 'echo $$ > pid; exec bash "$0" --serve W1' "$TA/w1/tools/check-box.sh" < /dev/null ) > out.txt 2>&1; R1=$?
    LABEL="...nor with its own pid put in $d"; ok sh -c "[ $R1 = 1 ] && grep -q 'is no folder this check made there' '$TA/out.txt'"; rm "boxhome/$d/pid"; ok kept
done
echo 1 > boxhome/cbs/runs/check-W1.abcdef/pid; ( cd boxhome/cbs/runs/check-W1.abcdef && HOME="$TA/boxhome" bash "$TA/w1/tools/check-box.sh" --serve W1 < /dev/null ) > out.txt 2>&1; R1=$?
LABEL="...nor in a check's folder that another made"; ok sh -c "[ $R1 = 1 ] && [ -e boxhome/cbs/runs/check-W1.abcdef/f ]"; rm boxhome/cbs/runs/check-W1.abcdef/pid
touch -d '5 minutes ago' boxhome/cbs/runs/check-W1.abcdef boxhome/keep; ran w1 AaCheck; LABEL='the sweep leaves a folder no check put its pid in'; ok sh -c "[ '$WHERE' = 'box ' ] && [ -e boxhome/cbs/runs/check-W1.abcdef/f ]"; rm -r boxhome/cbs/runs/check-W1.abcdef

echo '--- a main commit the box has not ---'
git -C w1 checkout -q -b next origin/main; git -C w1 commit -q --allow-empty -m 'main moved'; git -C w1 push -q origin next:main; git -C w1 fetch -q origin; git -C w1 checkout -q batch/W1; git -C w1 merge -q --no-edit origin/main
B=$(git -C boxhome/cbs/main rev-parse origin/main); rm -f boxhome/cbs/tools.lock; ran w1 AaCheck
LABEL="the run's own clone gets it, the gates' clone and its lock untouched"; ok sh -c "[ $RC = 0 ] && [ '$WHERE' = 'box ' ] && [ '$B' = \"\$(git -C boxhome/cbs/main rev-parse origin/main)\" ] && [ ! -e boxhome/cbs/tools.lock ]"
: > hang; rm -f fetch.tick; : > runs.log; OUTF=fetch.txt check w1 AaCheck & CP=$!; upto "test -e '$TA/fetch.tick'"
! command -v flock > /dev/null || { LABEL='while that hangs, the lock a gate needs is free'; ok flock -n "$TA/boxhome/cbs/tools.lock" true; }
AT=$(date +%s); BOX_ --reserve KT 10 now > out.txt; wait "$CP"; LABEL='...and what comes stops it within seconds, nothing left'
ok test "$(($(cat fetch.tick) - AT))" -le 5; ok left; ok sh -c "grep -q 'KT (reserved, 10 min more) came to the gate box' '$TA/fetch.txt' && grep -q '^here ' '$TA/runs.log'"; BOX_ --release KT > out.txt
rm -f fetch.tick; ( cd w1 && HOME="$TA/home" PATH="$TA/bin:$PATH" CBS_BUS="$TA/bin/bus" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST=box exec sh ./batch-check.sh AaCheck ) > stop.txt 2>&1 & CP=$!
upto "test -e '$TA/fetch.tick'"; kill -KILL "$CP"; upto '[ -z "$(ls -d "$TA"/boxhome/cbs/runs/check-* 2> /dev/null)" ]'; LABEL='...and a killed caller leaves nothing'; ok left; ok test "$i" -lt 20; wait "$CP" 2> /dev/null
sed -i 's/^FETCH=.*/FETCH=3/' w1/tools/check-box.sh; AT=$(date +%s); ran w1 AaCheck; LABEL='...and it has a limit, after which the check runs here'
ok sh -c "[ '$WHERE' = 'here ' ] && [ $(($(cat fetch.tick) - AT)) -lt 20 ] && grep -q '^box  *the box cannot make a clone of' '$TA/out.txt'"; ok left
rm -f hang; git -C w1 checkout -q -- tools/check-box.sh; git -C w2 merge -q --no-edit origin/main

echo '--- the box is reserved for what is due ---'
BOX_ --reserve GA 10 > out.txt; LABEL='--reserve says what it did'; ok said 'reserved for GA: no new check but its own starts there for 10 minutes, or until --release GA'
ran w1 AaCheck; LABEL='a set reservation sends a check here'; ok sh -c "[ $RC = 0 ] && [ '$WHERE' = 'here ' ] && grep -q '^box  *the gate box has GA (reserved, 10 min more); this check runs on the laptop' '$TA/out.txt'"
BOX_ --reserve W1 10 > out.txt; ran w1 AaCheck; LABEL="...the batch's own one too, while another's stands"; ok test "$WHERE" = 'here '
BOX_ --release GA > out.txt; ran w1 AaCheck; LABEL='a reservation lets its own batch in'; ok test "$WHERE" = 'box '
ran w2 AaCheck; LABEL='...and no other'; ok test "$WHERE" = 'here '
BOX_ --release W1 > out.txt; ran w2 AaCheck; LABEL='--release opens it'; ok test "$WHERE" = 'box '
BOX_ --reserve GA 0 > out.txt; sleep 1; ran w1 AaCheck; LABEL='an expired reservation does not keep one off, and goes'; ok sh -c "[ '$WHERE' = 'box ' ] && [ ! -e '$TA/boxhome/cbs/reserved/GA' ]"
BOX_ --reserve > out.txt 2>&1; R1=$?; BOX_ --reserve GA soon > out.txt 2>&1; R2=$?; BOX_ --reserve GA 5 then > out.txt 2>&1; R3=$?; LABEL='--reserve asks for an id, whole minutes and now or nothing'; ok test "$R1$R2$R3" = 222

echo '--- a look at the box (--status) opens nothing, and says in eight lines what runs there (GB8) ---'
mkdir -p psbin boxproc; printf '#!/bin/sh\ncat "$TA/ps.txt"\n' > psbin/ps; chmod +x psbin/ps   # the box'"'"'s ps, canned, and its /proc of the environments
look() { ( HOME="$TA/home" PATH="$TA/psbin:$PATH" CBS_PROC="$TA/boxproc" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST="${BOXNAME-box}" bash "$TA/w1/tools/check-box.sh" "$@" ) > out.txt 2>&1; R1=$?; }
procs() { rm -rf boxproc/*; : > ps.txt; for r in "$@"; do pid=${r%% *}; printf '%s\n' "$r" >> ps.txt; mkdir -p "boxproc/$pid"; printf 'HOME=%s\0PATH=x\0' "$TA/boxhome" > "boxproc/$pid/environ"; done; }
OWN="bash -c $(sed -n "/^    read -r -d '' THERE/,/^EOS/{//!p}" "$SRC/tools/check-box.sh" | tr '\n' ' ')"   # the look's own command line, as ps shows it: the script itself
procs '4001 1 1380 sh /home/jerus/cbs/tools/c1/tools/gate-box.sh --serve gate GA' '4002 4001 1380 sh /home/jerus/cbs/tools/c1/tools/gate-box.sh --serve gate GA' \
    '4003 1 300 bash tools/check-box.sh --serve W1' '4004 1 9000 sh /home/jerus/cbs/tools/c1/tools/gate-box.sh --serve ensemble EN1' '4005 1 100 sh /home/jerus/cbs/tools/c1/tools/gate-box.sh --serve stop' \
    '4006 1 60 '"$OWN"     '4008 1 7 bash -c set -e; mkdir -p ~/cbs/tools; cd ~/cbs/main; exec 9> ../tools.lock; flock 9; git fetch -q origin; T=$HOME/cbs/tools/c1; git worktree prune; [ -d $T ] || git worktree add -q --detach $T c1; touch $T; exec 9>&-; exec sh $T/tools/gate-box.sh --serve gate GC'
mkdir -p boxproc/4007; printf 'HOME=/elsewhere\0' > boxproc/4007/environ; echo '4007 1 500 sh /home/other/cbs/tools/c1/tools/gate-box.sh --serve gate OTHER' >> ps.txt
mkdir -p boxhome/cbs/reserved; echo "$(( $(date +%s) + 540 )) " > boxhome/cbs/reserved/KT; echo "$(( $(date +%s) - 5 )) " > boxhome/cbs/reserved/OLD
names() { ( cd "$TA/boxhome" && find . -path ./cbs/main/.git -prune -o -not -name '*.lock' -print | sort ); }; same() { names | cmp -s - "$TA/names.before"; }   # folders too, which snap leaves out
snap > snap.before; names > names.before; look --status; LABEL='--status: a gate (its fork counted once), one that is only opening (its shell fetching), an ensemble, a check, a reservation, and no word of a stop, of another home'"'"'s serve or of its own command line'
ok sh -c "[ $R1 = 0 ] && grep -q '^box  *box answers, [0-9:]* there$' out.txt && grep -q '^box  *ensemble EN1 since [0-9:]* (2 h 30 min)' out.txt && grep -q '^box  *gate GA since [0-9:]* (23 min)' out.txt && grep -q '^box  *gate GC (opening) since [0-9:]* (0 min)' out.txt && ! grep -q 'OTHER\|stop\|K=' out.txt"
LABEL='...the check with its slot count, the reservation with its minutes (an expired one not), and why no new check starts'
ok sh -c "grep -q '^box  *checks: 1 of 3: W1 since [0-9:]* (5 min)' out.txt && grep -q '^box  *reserved: KT (9 min more)$' out.txt && ! grep -q OLD out.txt && grep -q '^box  *a new check starts there: no, ensemble EN1, gate GA, gate GC (opening); reserved KT (9 min more)$' out.txt"
LABEL='...in eight lines at most'; ok test "$(wc -l < out.txt | tr -d ' ')" -le 8
LABEL='...and it touched nothing there: no file or folder made, changed or removed'; ok kept; ok same
LABEL='...the expired reservation stays too, for the box'"'"'s own checks to sweep'; ok test -e boxhome/cbs/reserved/OLD
procs '5001 1 70 sh /x/gate-box.sh --serve gate GA' '5002 1 70 sh /x/gate-box.sh --serve dry-run GB' '5003 1 70 sh /x/gate-box.sh --serve nightly' '5004 1 70 sh /x/gate-box.sh --serve ensemble EN1' '5005 1 70 sh /x/gate-box.sh --serve ensemble EN2' \
    '5006 1 70 bash tools/check-box.sh --serve W1' '5007 1 70 bash tools/check-box.sh --serve W2' '5008 1 70 bash tools/check-box.sh --serve W3'
look --status; LABEL='five jobs, three checks and a reservation: the jobs give way to "and 2 more there", and it is still eight lines'
ok sh -c "grep -q '^box  *dry run GB since' out.txt && grep -q '^box  *ensemble EN2 since' out.txt && grep -q '^box  *and 2 more there$' out.txt && grep -q 'checks: 3 of 3: W1 since .*, W2 since .*, W3 since' out.txt && grep -q 'a new check starts there: no, dry run GB, ensemble EN1, ensemble EN2, gate GA, night; reserved KT (9 min more)$' out.txt && [ \$(wc -l < out.txt) -le 8 ]"
procs '6001 1 60 bash tools/check-box.sh --serve W1' '6002 1 60 bash tools/check-box.sh --serve W2' '6003 1 60 bash tools/check-box.sh --serve W3'; rm -f boxhome/cbs/reserved/*
look --status; LABEL='three checks and nothing of the box'"'"'s own: no new check, said so'; ok sh -c "grep -q 'no gate, dry run, night or ensemble runs or waits there' out.txt && grep -q 'a new check starts there: no, 3 checks run$' out.txt"
procs; look --status; LABEL='an idle box: yes, a new check starts there'; ok sh -c "[ $R1 = 0 ] && grep -q 'checks: none' out.txt && grep -q 'reserved: none' out.txt && grep -q 'a new check starts there: yes$' out.txt"
: > boxdown; BOXNAME=box look --status; LABEL='a box that does not answer: said, exit 1'; ok sh -c "[ $R1 = 1 ] && grep -q '^box  *no gate box answers (box): nothing to look at' out.txt"; rm -f boxdown
snap > snap.before; names > names.before; rm -f ssh.pid; look --help; LABEL='--help: the usage, exit 0, the box not asked'; ok sh -c "[ $R1 = 0 ] && grep -q 'check-box.sh --status' out.txt && [ ! -e ssh.pid ]"
look --bogus; LABEL='an option it has not (batch-check.sh passes names): refused, exit 2, nothing started or asked'; ok sh -c "[ $R1 = 2 ] && grep -q \"'--bogus' is no option of it\" out.txt && grep -q 'usage:' out.txt && [ ! -e ssh.pid ]"
LABEL='...and nothing there changed, no check folder made'; ok kept; ok same; ok left
rm -f boxhome/cbs/reserved/OLD

echo '--- two checks at once; a caller that stops; a connection that drops ---'
set_ AaCheck HOLDS; cp "w1/$J/AaCheck.java" "w2/$J/AaCheck.java"; : > runs.log
start() { : > "$TA/hold"; rm -f "$TA/box.held" "$TA/here.held" "$TA"/*.tick; OUTF=$1 check "$2" AaCheck & CP=$!; upto "test -e '$TA/box.held'"; }
start one.txt w1; P1=$CP; rm -f box.held; OUTF=two.txt check w2 AaCheck & P2=$!; upto "test -e '$TA/box.held'"
LABEL='two checks from two worktrees run on the box together'; ok test "$(ls -d boxhome/cbs/runs/check-W[12].* | wc -l | tr -d ' ')" = 2
rm -f hold; wait "$P1"; R1=$?; wait "$P2"; LABEL='...and both come home'; ok sh -c "grep -q '^suite' '$TA/one.txt' && grep -q '^suite' '$TA/two.txt'"; ok left
git -C w2 checkout -q -- .
start quiet.txt w1; BOX_ --reserve KT 10 > out.txt; sleep 5; LABEL='a reservation leaves a check that runs'; ok test -n "$(ls -d boxhome/cbs/runs/check-W1.*)"
BOX_ --reserve KT 10 now > out.txt; upto "test -e '$TA/here.held'"; LABEL='...with now, a quiet slot stops it, which runs here'; ok alone
rm -f hold; wait "$CP"; ok grep -q -F 'KT (reserved, 10 min more) came to the gate box, which stopped the check; this check runs on the laptop' quiet.txt; BOX_ --release KT > out.txt
: > hold; rm -f box.held; ( cd w1 && HOME="$TA/home" PATH="$TA/bin:$PATH" CBS_BUS="$TA/bin/bus" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST=box exec sh ./batch-check.sh AaCheck ) > stop.txt 2>&1 & CP=$!
upto "test -e '$TA/box.held'"; kill -KILL "$CP"; upto '[ -z "$(ls -d "$TA"/boxhome/cbs/runs/check-* 2> /dev/null)" ]'
LABEL='a batch-check killed outright leaves nothing on the box'; ok alone; ok test "$i" -lt 20; wait "$CP" 2> /dev/null
start drop.txt w1; kill -KILL "$(cat ssh.pid)"; upto "test -e '$TA/here.held'"; LABEL='a dropped connection: nothing left there, and the check runs here, said'
ok alone; rm -f hold; wait "$CP"; ok sh -c "grep -q 'box gave no verdict (a dropped connection stops the run there); this check runs on the laptop' '$TA/drop.txt' && grep -q '^suite  *OK' '$TA/drop.txt'"
sed -i 's/do sleep 2; echo; done; }/do sleep 25; echo; done; }/; s/^SILENT=.*/SILENT=8/' w1/tools/check-box.sh   # a caller that hangs: its connection stands and no beat comes
start mute.txt w1; AT=$(date +%s); upto '[ -z "$(ls -d "$TA"/boxhome/cbs/runs/check-* 2> /dev/null)" ]'; LABEL='a caller the box no longer hears is gone: its run is stopped'
ok alone; ok test "$(($(date +%s) - AT))" -lt 20; rm -f hold; wait "$CP"; git -C w1 checkout -q -- tools/check-box.sh

if command -v flock > /dev/null && [ -d /proc/self ]; then
    echo '--- what comes to the box goes first ---'
    fake() { HOME="$TA/boxhome" sh -c 'while [ ! -f "$0" ]; do sleep 1; done; :' "$TA/fakes.done" /fake/tools/gate-box.sh --serve "$@" & }
    git -C w1 checkout -q -- "$J"
    for k in 'gate GA' 'dry-run GA' nightly 'ensemble GA'; do
        rm -f fakes.done; fake $k; F1=$!; sleep 1; ran w1 AaCheck; : > fakes.done; wait "$F1"
        LABEL="with a $k there, a check runs here and says so"; ok sh -c "[ '$WHERE' = 'here ' ] && grep -q '^box  *the gate box has $k; this check runs on the laptop' '$TA/out.txt'"
    done
    # GB8: --status through the box's real ps and /proc, a serve as ps shows one (the shell, the script, --serve, the job): one job each, as --heavy has it
    mkdir -p fakeserve/tools; printf '#!/bin/sh\nwhile [ ! -f "$TA/fakes.done" ]; do sleep 1; done\n' > fakeserve/tools/gate-box.sh
    for k in 'gate GA|gate GA' 'dry-run GA|dry run GA' 'nightly|night' 'ensemble GA|ensemble GA'; do
        rm -f fakes.done; HOME="$TA/boxhome" sh "$TA/fakeserve/tools/gate-box.sh" --serve ${k%|*} & F1=$!; sleep 1
        ( HOME="$TA/home" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST=box bash "$TA/w1/tools/check-box.sh" --status ) > out.txt 2>&1; R1=$?
        LABEL="--status sees a ${k%|*} that runs, once, as --heavy does, and not the look's own command line"
        ok sh -c "[ $R1 = 0 ] && grep -q '^box  *${k#*|} since' out.txt && [ \"\$(grep -c ' since ' out.txt)\" = 1 ] && [ \"\$(HOME='$TA/boxhome' sh '$SRC/tools/gate-box.sh' --heavy)\" = '${k%|*}' ]"
        : > fakes.done; wait "$F1"
    done
    set_ AaCheck HOLDS
    for k in 'gate GA' nightly 'ensemble GA'; do
        start come.txt w1; rm -f fakes.done; AT=$(date +%s); fake $k; F1=$!; upto "test -e '$TA/here.held'"
        LABEL="a $k that comes stops the check at once, which runs here"; ok alone; ok test "$(($(cat box.tick) - AT))" -le 5
        : > fakes.done; rm -f hold; wait "$CP"; wait "$F1"; ok sh -c "grep -q '$k came to the gate box, which stopped the check; this check runs on the laptop' '$TA/come.txt' && grep -q '^suite  *OK' '$TA/come.txt'"
    done
    mkdir -p gbox/tools; cp "$SRC/tools/gate-box.sh" "$SRC/tools/bus.sh" gbox/tools/; printf '#!/bin/sh\ndate +%%s > "$TA/gate.started"; sleep 8\n' > gbox/tools/gate.sh
    start gate.txt w1; AT=$(date +%s); rm -f gate.started; printf 'mZ2F0ZQ== pZ2F0ZS5zaA== aR0E=\n' | HOME="$TA/boxhome" sh gbox/tools/gate-box.sh --serve gate GA > gate.out 2>&1 & GP=$!
    upto "test -e '$TA/gate.started'"; LABEL='a real serve'"'"'s gate does not wait for the check'; ok test "$(($(cat gate.started) - AT))" -le 3
    upto "test -e '$TA/here.held'"; LABEL='...and has the box to itself within seconds'; ok alone; ok test "$(($(cat box.tick) - $(cat gate.started)))" -le 5; rm -f hold; wait "$CP"; wait "$GP"
    start seen.txt w1; LABEL='a check is no heavy job to a gate, a night or an ensemble'; ok sh -c "[ -z \"\$(HOME='$TA/boxhome' sh '$SRC/tools/gate-box.sh' --heavy)\" ]"
    echo '--- the slots, and a serve killed outright ---'
    S=$(sed -n 's/^SLOTS=//p' "$SRC/tools/check-box.sh"); PS=$CP; n=1
    while [ "$n" -lt "$S" ]; do rm -f box.held; OUTF=slot$n.txt check w2 AaCheck & PS="$PS $!"; cp "w1/$J/AaCheck.java" "w2/$J/"; n=$((n + 1)); sleep 4; done
    OUTF=out.txt; check w1 BbCheck; LABEL="a check beyond the box's $S runs here"; ok said "the gate box has $S checks; this check runs on the laptop"; OUTF=
    rm -f hold; for p in $PS; do wait "$p"; done; git -C w2 checkout -q -- .
    start moved.txt w1; LK=$(ls -d boxhome/cbs/runs/check-W1.*); mv "$LK" boxhome/aside; ln -s "$TA/boxhome/keep" "$LK"; rm -f hold; wait "$CP"
    LABEL="a run whose folder is another's at its end removes nothing"; ok sh -c "[ -L '$LK' ] && [ -e boxhome/keep/f ]"; touch -h -d '5 minutes ago' "$LK"; ran w1 BbCheck; ok sh -c "[ -L '$LK' ] && [ -e boxhome/keep/f ]"; rm -r "$LK" boxhome/aside
    start kill.txt w1; kill -KILL "$(cat boxhome/cbs/runs/check-W1.*/pid)"; upto "! kill -0 $(cat box.held) 2> /dev/null"; LABEL='a serve killed outright takes its run with it'
    ok test "$i" -lt 10; rm -f hold; wait "$CP"; for d in boxhome/cbs/runs/check-W1.*; do touch -d '5 minutes ago' "$d"; done; git -C w1 checkout -q -- "$J"; check w1 AaCheck
    LABEL='...its folder swept by the next check'; ok left
else echo "SKIP  what comes to the box, its slots, a killed serve: no flock or /proc on this machine"; fi
echo "selftest: $((N - FAILS)) of $N passed"
if [ "$FAILS" != 0 ] || [ -n "${CBS_BOXTEST_KEEP:-}" ]; then echo "selftest area: $TA"; else cd /; rm -rf "$TA"; fi
exit "$FAILS"
