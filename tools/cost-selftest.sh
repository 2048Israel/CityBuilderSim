#!/bin/sh
# tools/cost.sh against fixture logs: a month within the margin, over it, over it explained with figures and without, over it on an
# untouched model and on one only said to be, the ms up on a loaded box alone, each figure missing, a machine and an edition of the
# yardstick judged only against their own rows, main's figure matched to the run's load (the load alone, a real rise at the same, a
# heavier and a lighter load, CAP1's reading, a row with no ms), the machine the run's measured-on.txt names whoever publishes it
# (both ways), no ledger. Run from the repository's root (cost.sh reads AllChecks' nightly list there). Exit 0 when every case holds.
T=$(mktemp -d) || exit 1
trap 'rm -rf "$T"' EXIT
unset CBS_COST_MACHINE CBS_GATE_ON_BOX CBS_COST_MARGIN
FAILS=0
check() { if [ "$2" = "$3" ]; then echo "ok   $1"; else echo "FAIL $1: got [$2], want [$3]"; FAILS=$((FAILS + 1)); fi; }
mkdir -p "$T/c"
suite() { printf '100.0\tAlphaCheck\t0\n50.0\tBetaCheck\t0\n900.0\tKeptCheck\t0\n' > "$T/c/times.tsv"; echo "2 harnesses run in 60s: 2 passed, 0 failed" > "$T/c/suite.txt"
    printf '%s\n' "${MACH:-box}" > "$T/c/measured-on.txt"; }
log() { { echo "  MONTH COST $1 ms a month (400 months timed, $1 ms of wall a month); at month 2400: 9000 people, 46 sectors, 900 rows of the home market"
          echo "  MONTH IN YARDSTICKS $2 yardsticks a month (${YARD:-the yardstick} 5.00 ms, 20 times in the window)"; } > "$T/c/LongPlaytest.log"; suite; }
H='date\tversion\tbatch\tmachine\tmonth_ms\tyardsticks\tpeople\tsectors\thome_market_rows\tharnesses\tsummed_s\twall_s\n'
ledger() { printf "$H"'2026-12-10\t0.9.1\tAA1\tbox\t100.0\t20.00\t9000\t46\t900\t2\t150\t60\n2026-12-10\t0.9.1\tAA1\tlaptop\t300.0\t50.00\t9000\t46\t900\t2\t400\t200\n' > "$T/l.tsv"; }
: > "$T/ship.md"
printf '## changelog\n\ntext\n\n## cost\n\nrise: 1.20 yardsticks, LongPlaytest on the box, three runs.\ncontent: 1.10 yardsticks, the new port alone (its month by phase).\n\n## pending\n\nx\n' > "$T/explained.md"
printf '## changelog\n\ntext\n\n## cost\n\n## pending\n\nrise: 1.20 yardsticks\ncontent: 1.10 yardsticks\n' > "$T/empty.md"
printf '## changelog\n\ntext\n\n## cost\n\nThe new port is a sixth of the month.\n' > "$T/words.md"
printf '## cost\n\nrise: 1.20 yardsticks\ncontent: 0 yardsticks, nothing new.\n' > "$T/nothing.md"
run() { OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$@"); RC=$?; }

log 104.0 20.80; ledger; run "$T/ship.md"
check "within the margin: exit 0" "$RC" 0
check "...the line against the box's last row" "$OUT" "on box: month 20.80 yardsticks (main 20.00, +4.0%), +4.0% at matched load (main scaled to 20.00, the yardstick 5.00 ms against 5.00), 104.0 ms (main 100.0, +4.0%), at 9000 people, 46 sectors, 900 home-market rows; 2 harnesses, 75.0 s a harness (main 75.0, +0.0%), 150 s summed, 60 s wall"
check "...its row added, the machine named, the nightly set left out" "$(tail -1 "$T/l.tsv" | cut -f2-)" "$(printf '0.9.2\tBB1\tbox\t104.0\t20.80\t9000\t46\t900\t2\t150\t60\t1')"

log 106.0 21.20; ledger; run "$T/ship.md"
check "over the margin, no ## cost: exit 5, no row (a stopped gate's merge is taken back whole: ship-selftest)" "$RC|$(wc -l < "$T/l.tsv" | tr -d ' ')" "5|3"
NOLIST="the model not untouched (no list of what it changes)"
check "...said" "${OUT##*; }" "OVER THE MARGIN (5%), $NOLIST"

log 112.0 20.40; ledger; run "$T/ship.md"
check "the ms up 12% with the yardstick slower too (a loaded box), the yardsticks within: exit 0" "$RC" 0

log 106.0 21.20; ledger; run "$T/explained.md"
check "over the margin, ## cost measured (rise and content in yardsticks): exit 0" "$RC" 0
check "...said, with its figures" "${OUT##*; }" "over the margin, explained under ## cost (rise 1.20 yardsticks, content 1.10 yardsticks)"
ledger; run "$T/empty.md"
check "...an empty ## cost (its figures under the next heading): exit 5" "$RC|${OUT##*; }" "5|OVER THE MARGIN (5%), $NOLIST"
ledger; run "$T/words.md"
check "...a ## cost of words, no figures: exit 5, said" "$RC|${OUT##*; }" "5|OVER THE MARGIN (5%), $NOLIST, and ## cost measures nothing: it needs \"rise: N yardsticks\" and \"content: N yardsticks\""
ledger; run "$T/nothing.md"
check "...a content of 0 yardsticks: exit 5" "$RC" 5

# YS1: an untouched model, proved by the paths the batch changes and by nothing else.
J=src/main/java/ham/citybuildersim
printf '## cost\n\nmodel: untouched, two strings of the launch note.\n' > "$T/claim.md"
printf '%s\n' docs/dials.md tools/pick.sh ship.sh $J/LaunchNote.java $J/LaunchNoteCheck.java $J/ui/Kept.java $J/tools/Where.java > "$T/text"
log 106.0 21.20; ledger; run "$T/ship.md" "$T/text"
check "over the margin, nothing changed that a month runs: exit 0, with no ## cost" "$RC|${OUT##*; }" "0|over the margin, the model untouched (nothing the month runs is changed): noise, no baseline"
check "...its row marked" "$(tail -1 "$T/l.tsv" | cut -f3,6,13-)" "$(printf 'BB1\t21.20\t1\tnoise')"
log 106.0 21.40; run "$T/ship.md"
check "...and the next batch judged against the row before it, so no rise hides in the noise" "$RC|${OUT%%)*}" "5|on box: month 21.40 yardsticks (main 20.00, +7.0%"
log 106.0 21.20; ledger; run "$T/claim.md" "$T/text"
check "...the same said under ## cost: exit 0" "$RC" 0
for f in $J/Game.java $J/sectors/Mining.java $J/LongPlaytest.java $J/HousingView.java $J/sectors/LaunchNote.java src/main/resources/buildings.json pom.xml; do
    { cat "$T/text"; echo "$f"; } > "$T/moved"; ledger; run "$T/ship.md" "$T/moved"
    check "the same reading with $f changed: exit 5, named" "$RC|${OUT##*; }" "5|OVER THE MARGIN (5%), the model not untouched ($f)"
done
echo $J/Game.java > "$T/moved"; ledger; run "$T/claim.md" "$T/moved"
check "a model said to be untouched over a changed one: exit 5, said" "$RC|${OUT##*; }" "5|OVER THE MARGIN (5%), the model not untouched ($J/Game.java), as ## cost says it is"
ledger; run "$T/claim.md"; check "...and with no list to prove it by: exit 5" "$RC|${OUT##*; }" "5|OVER THE MARGIN (5%), $NOLIST, as ## cost says it is"
log 104.0 20.80; ledger; run "$T/claim.md" "$T/moved"
check "...within the margin it passes, the false word said" "$RC|${OUT##*; }" "0|## cost says the model is untouched, and it is not ($J/Game.java)"
SHOWN=$(sed -n "s/^SHOWN='\(.*\)'$/\1/p" tools/cost.sh)
check "no class a month can run calls one that only shows or starts the game (cost.sh's SHOWN, in this tree)" "$SHOWN|$(ls $J/*.java $J/sectors/*.java \
    | grep -v -E "/([A-Za-z0-9_]*Check|$SHOWN)\.java$" | xargs grep -n -E "(^|[^A-Za-z0-9_.])($SHOWN)\.[A-Za-z_]+ *[(;,)+]" | grep -v -E ':[0-9]+: *(\*|//|/\*)' | head -3)" "LaunchNote|Feedback|CityBuilderSim|AllChecks|"

# YS1: the yardstick's editions: a line or a row that names none is the first.
YARD='yardstick 2:'; log 106.0 50.00; ledger; run "$T/ship.md"
check "a yardstick of a new edition: recorded, not judged, said" "$RC|${OUT##*; }|$(tail -1 "$T/l.tsv" | cut -f6,13)" "0|the first row of box in yardstick 2: recorded, not judged|$(printf '50.00\t2')"
YARD=; log 100.0 20.10; run "$T/ship.md"; YARD='yardstick 2:'; log 106.0 53.00; run "$T/ship.md"
check "...and the next judged against it, past a later row of the first edition" "$RC|${OUT%%)*}" "5|on box: month 53.00 yardsticks (main 50.00, +6.0%"
YARD=

# SCT1-C: main's yardsticks matched to the run's load, by (this yardstick's ms / main's) ^ LOAD_EXPONENT; main's here 20.00 at 5.00 ms.
check "the cases below are cast for a LOAD_EXPONENT of 0.32 (another re-casts them)" "$(sed -n 's/^LOAD_EXPONENT=//p' tools/cost.sh)" 0.32
log 141.7 21.80; ledger; run "$T/ship.md"
check "the load alone up 30% (a yardstick of 6.50 ms), the raw +9.0%: judged at matched load, exit 0" "$RC|${OUT%%, 141.7 ms*}" "0|on box: month 21.80 yardsticks (main 20.00, +9.0%), +0.2% at matched load (main scaled to 21.75, the yardstick 6.50 ms against 5.00)"
log 106.0 21.20; ledger; run "$T/ship.md"
check "a real rise of 6% at the same load: exit 5" "$RC|${OUT%%, 106.0 ms*}" "5|on box: month 21.20 yardsticks (main 20.00, +6.0%), +6.0% at matched load (main scaled to 20.00, the yardstick 5.00 ms against 5.00)"
log 149.9 23.06; ledger; run "$T/ship.md"
check "...under the heavier load: exit 5" "$RC|${OUT%%, 149.9 ms*}" "5|on box: month 23.06 yardsticks (main 20.00, +15.3%), +6.0% at matched load (main scaled to 21.75, the yardstick 6.50 ms against 5.00)"
log 92.24 20.50; ledger; run "$T/ship.md"
check "...hidden under a lighter load (4.50 ms), the raw +2.5%: judged more strictly, exit 5" "$RC|${OUT%%, 92.2 ms*}|${OUT##*; }" "5|on box: month 20.50 yardsticks (main 20.00, +2.5%), +6.0% at matched load (main scaled to 19.34, the yardstick 4.50 ms against 5.00)|OVER THE MARGIN (5%), $NOLIST"
printf "$H"'2026-12-12\t0.9.320\tWRS1\tbox\t96.5\t14.95\t3221519\t25\t888\t308\t9412\t2078\t2\n' > "$T/l.tsv"; YARD='yardstick 2:'; log 116.4 15.85; run "$T/ship.md"
check "CAP1's reading stopped twice (+6.0% raw, 7.34 ms against WRS1's 6.45): exit 0" "$RC|${OUT%%, 116.4 ms*}" "0|on box: month 15.85 yardsticks (main 14.95, +6.0%), +1.7% at matched load (main scaled to 15.58, the yardstick 7.34 ms against 6.45)"
YARD=; printf "$H"'2026-12-10\t0.9.1\tAA1\tbox\t-\t20.00\t9000\t46\t900\t2\t150\t60\n' > "$T/l.tsv"; log 104.0 20.80; run "$T/ship.md"
check "a row of main with no ms: judged raw, said" "$RC|${OUT%%, 104.0 ms*}" "0|on box: month 20.80 yardsticks (main 20.00, +4.0%), not matched to the load (no ms in the row of main)"

for gone in 'MONTH COST:LongPlaytest.log'"'"'s MONTH COST line' 'MONTH IN YARDSTICKS:LongPlaytest.log'"'"'s MONTH IN YARDSTICKS line'; do
    log 104.0 20.80; ledger; grep -v "${gone%%:*}" "$T/c/LongPlaytest.log" > "$T/c/x"; mv "$T/c/x" "$T/c/LongPlaytest.log"; run "$T/ship.md"
    check "no ${gone%%:*} line: exit 4, said, no row" "$RC|$OUT|$(wc -l < "$T/l.tsv" | tr -d ' ')" "4|cost not recorded: no ${gone#*:} in $T/c|3"
done
log 104.0 20.80; ledger; rm "$T/c/LongPlaytest.log"; run "$T/ship.md"
check "no LongPlaytest.log: exit 4" "$RC|${OUT%% in *}" "4|cost not recorded: no LongPlaytest.log's MONTH COST line, LongPlaytest.log's MONTH IN YARDSTICKS line"
log 0.0 0.00; ledger; run "$T/ship.md"
check "a month of 0: exit 4" "$RC" 4
log nan 20.80; ledger; run "$T/ship.md"
check "a month not a number: exit 4" "$RC" 4
log 104.0 20.80; ledger; rm "$T/c/times.tsv"; run "$T/ship.md"
check "no times.tsv: exit 4" "$RC|${OUT%% in *}" "4|cost not recorded: no times.tsv's seconds"
log 104.0 20.80; ledger; rm "$T/c/suite.txt"; run "$T/ship.md"
check "no suite.txt: exit 4" "$RC|${OUT%% in *}" "4|cost not recorded: no suite.txt's wall"

MACH=laptop; log 104.0 20.80; ledger; run "$T/ship.md"
check "measured on the laptop: judged against the laptop's row, not the box's" "$RC|${OUT%%)*}" "0|on laptop: month 20.80 yardsticks (main 50.00, -58.4%"
printf "$H"'2026-12-10\t0.9.1\tAA1\tbox\t100.0\t20.00\t9000\t46\t900\t2\t150\t60\n' > "$T/l.tsv"; log 300.0 60.00; run "$T/ship.md"
check "a machine with no row: recorded, not judged, said" "$RC|${OUT##*; }|$(tail -1 "$T/l.tsv" | cut -f4,6)" "0|the first row of laptop: recorded, not judged|$(printf 'laptop\t60.00')"
MACH=cloud; log 300.0 60.00; run "$T/ship.md"
check "...the machine the run's measured-on.txt names (CBS_COST_MACHINE where it ran)" "${OUT%%:*}" "on cloud"
MACH=laptop; log 300.6 60.10; run "$T/ship.md"   # SCT1-C: the yardstick's ms as its first row's, 5.00
check "...and the machine's next gate is judged against its first" "$RC|${OUT%%)*}" "0|on laptop: month 60.10 yardsticks (main 60.00, +0.2%"

MACH=box; log 104.0 20.80; ledger; OUT=$(CBS_COST_MACHINE=laptop sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "a box run reused on the laptop (measured-on.txt box, published off the box): the box's, against the box's row" "$RC|${OUT%%)*}|$(tail -1 "$T/l.tsv" | cut -f4)" "0|on box: month 20.80 yardsticks (main 20.00, +4.0%|box"
MACH=laptop; log 104.0 20.80; ledger; OUT=$(CBS_GATE_ON_BOX=1 CBS_COST_MACHINE=box sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "a laptop run published on the box (measured-on.txt laptop): the laptop's, against the laptop's row" "$RC|${OUT%%)*}|$(tail -1 "$T/l.tsv" | cut -f4)" "0|on laptop: month 20.80 yardsticks (main 50.00, -58.4%|laptop"
MACH=box; log 104.0 20.80; ledger; rm "$T/c/measured-on.txt"; run "$T/ship.md"
check "no measured-on.txt (a run kept before the seal): exit 4, said, no row" "$RC|${OUT%% in *}|$(wc -l < "$T/l.tsv" | tr -d ' ')" "4|cost not recorded: no measured-on.txt's machine|3"
log 104.0 20.80; ledger; echo 'box laptop' > "$T/c/measured-on.txt"; run "$T/ship.md"
check "a measured-on.txt not one name: exit 4" "$RC" 4

MACH=box; rm "$T/l.tsv"; log 104.0 20.80; run "$T/ship.md"
check "no ledger: exit 0, not judged, no file made" "$RC|${OUT##*; }|$([ -f "$T/l.tsv" ] && echo made)" "0|the first row of box: recorded, not judged|"

echo "cost-selftest: $FAILS failed"
[ "$FAILS" = 0 ]
