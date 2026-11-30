#!/bin/sh
# batch-check.sh on a faked gate box (GB7): a throwaway origin, two checkouts of it, a box that is a folder here, stub mvn and
# java whose harnesses are red as their source says. Every way in is compared with --here; then the box's order, its failures
# and what a stopped run leaves. The box's slots and what comes there need its flock and /proc: those cases skip on the laptop.
#   sh tools/check-box-selftest.sh      ten minutes on the laptop, five on the box; exit: the failed cases. CBS_BOXTEST_KEEP=1 keeps the area.
# WHY (GB7): every builder's check goes this way, and one that says green when the box says red ships the red.
unset CBS_GATE_RUN CBS_SHIP_COPY CBS_GATE_ON_BOX CBS_CHECK_PART CBS_KNOWN_REDS CBS_REJUDGE CBS_GATE_NIGHTLY JDK_JAVA_OPTIONS CBS_LOCKED
SRC=$(cd "$(dirname "$0")/.." && pwd) || exit 2
TA=$(mktemp -d "${TEMP:-/tmp}/cbs-check-selftest-XXXXXXXX") || exit 2; TA=$(cd "$TA" && pwd)
FAILS=0; N=0
ok() { N=$((N + 1)); if "$@" > /dev/null 2>&1; then echo "PASS  $LABEL"; else echo "FAIL  $LABEL"; FAILS=$((FAILS + 1)); cp "$TA/out.txt" "$TA/fail-$N.txt" 2> /dev/null; fi; }
upto() { i=0; while [ "$i" -lt 60 ] && ! sh -c "$1"; do sleep 1; i=$((i + 1)); done; }
said() { grep -q -F -- "$1" "$TA/out.txt"; }
REAL_JAVA=$(command -v java); export REAL_JAVA TA
mkdir -p "$TA/bin" "$TA/home" "$TA/boxhome/cbs"; cd "$TA" || exit 2
# the stubs: a harness is red where its source says so, holds while HOLD stands, and marks each moment it runs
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
while [ "$1" != -f ]; do shift; done; shift; F=0; R=0; : > target/checks/times.tsv; A=" $* "
for f in src/main/java/ham/citybuildersim/*Check.java; do
    h=$(basename "$f" .java)
    case $A in *" --gate "*) case $h in NnCheck) case $A in *" NnCheck "*) ;; *) continue ;; esac ;; esac ;;
    *) m=0; for a in "$@"; do ! printf '%s' "$h" | grep -q -i -F -- "$a" || m=1; done; [ "$m" = 1 ] || continue ;; esac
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
chmod +x bin/*; echo 50 > pct
# the repository: the files under test and harnesses of one line
export GIT_CONFIG_GLOBAL="$TA/gitconfig"; git config --global user.name selftest; git config --global user.email selftest@example.invalid; git config --global core.autocrlf false
git init -q --bare origin.git; git -C origin.git symbolic-ref HEAD refs/heads/main; git init -q w1; git -C w1 symbolic-ref HEAD refs/heads/main
J=src/main/java/ham/citybuildersim; mkdir -p "w1/$J" w1/tools w1/docs/notes
cp "$SRC/batch-check.sh" w1/; for f in check-box gate-box bus pick known-reds check-data; do cp "$SRC/tools/$f.sh" w1/tools/; done; cp "$SRC/$J/KnownReds.java" "w1/$J/"
for h in Aa Bb Nn; do echo "// ${h}Check" > "w1/$J/${h}Check.java"; done
printf '    static final String[] HARNESSES = { "AaCheck", "BbCheck", "NnCheck", "CcCheck" };\n    static final List<String> NIGHTLY = List.of(\n            "NnCheck");\n' > "w1/$J/AllChecks.java"
printf '## Which harnesses read which class\n\n| [Aa](x) | AaCheck |\n' > w1/docs/harnesses.md; echo '# gate' > w1/docs/notes/gate.txt
echo 'BbCheck | an old fault | FIX | 2026-11-12 | fixture' > w1/docs/notes/known-reds.txt; echo target/ > w1/.gitignore; echo '<project/>' > w1/pom.xml
git -C w1 add -A; git -C w1 commit -q -m main; git -C w1 remote add origin "$TA/origin.git"; git -C w1 push -q origin main; git -C w1 fetch -q origin
git clone -q origin.git boxhome/cbs/main; git -C w1 worktree add -q -b batch/W2 ../w2; git -C w1 checkout -q -b batch/W1
set_() { echo "// $2" > "$TA/w1/$J/$1.java"; }   # what a harness's source says, uncommitted
check() { D=$1; shift; ( cd "$TA/$D" && HOME="$TA/home" PATH="$TA/bin:$PATH" CBS_BUS="$TA/bin/bus" CBS_GATE_SSH="$TA/bin/fake-ssh" CBS_GATE_HOST="${BOXNAME-box}" \
    CBS_CHECK_POLL=1 CBS_ME=builder sh ./batch-check.sh "$@" ) > "$TA/${OUTF:-out.txt}" 2>&1; RC=$?; }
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
echo 50 > pct

echo '--- the box is reserved for what is due ---'
BOX_ --reserve GA 10 > out.txt; LABEL='--reserve says what it did'; ok said 'reserved for GA: no new check but its own starts there for 10 minutes, or until --release GA'
ran w1 AaCheck; LABEL='a set reservation sends a check here'; ok sh -c "[ $RC = 0 ] && [ '$WHERE' = 'here ' ] && grep -q '^box  *the gate box has GA (reserved, 10 min more); this check runs on the laptop' '$TA/out.txt'"
BOX_ --reserve W1 10 > out.txt; ran w1 AaCheck; LABEL="...the batch's own one too, while another's stands"; ok test "$WHERE" = 'here '
BOX_ --release GA > out.txt; ran w1 AaCheck; LABEL='a reservation lets its own batch in'; ok test "$WHERE" = 'box '
ran w2 AaCheck; LABEL='...and no other'; ok test "$WHERE" = 'here '
BOX_ --release W1 > out.txt; ran w2 AaCheck; LABEL='--release opens it'; ok test "$WHERE" = 'box '
BOX_ --reserve GA 0 > out.txt; sleep 1; ran w1 AaCheck; LABEL='an expired reservation does not keep one off, and goes'; ok sh -c "[ '$WHERE' = 'box ' ] && [ ! -e '$TA/boxhome/cbs/reserved/GA' ]"
BOX_ --reserve > out.txt 2>&1; R1=$?; BOX_ --reserve GA soon > out.txt 2>&1; R2=$?; BOX_ --reserve GA 5 then > out.txt 2>&1; R3=$?; LABEL='--reserve asks for an id, whole minutes and now or nothing'; ok test "$R1$R2$R3" = 222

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
    start kill.txt w1; kill -KILL "$(cat boxhome/cbs/runs/check-W1.*/pid)"; upto "! kill -0 $(cat box.held) 2> /dev/null"; LABEL='a serve killed outright takes its run with it'
    ok test "$i" -lt 10; rm -f hold; wait "$CP"; for d in boxhome/cbs/runs/check-W1.*; do touch -d '5 minutes ago' "$d"; done; git -C w1 checkout -q -- "$J"; check w1 AaCheck
    LABEL='...its folder swept by the next check'; ok left
else echo "SKIP  what comes to the box, its slots, a killed serve: no flock or /proc on this machine"; fi
echo "selftest: $((N - FAILS)) of $N passed"
if [ "$FAILS" != 0 ] || [ -n "${CBS_BOXTEST_KEEP:-}" ]; then echo "selftest area: $TA"; else cd /; rm -rf "$TA"; fi
exit "$FAILS"
