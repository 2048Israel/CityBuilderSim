#!/bin/sh
# A full gate's cost, recorded and judged (docs/contract.md 1, "A slower game is not allowed"; ship.sh calls it).
#   sh tools/cost.sh CHECKS VERSION ID LEDGER SHIPFILE [CHANGED]
# Reads CHECKS' LongPlaytest.log (MONTH COST, MONTH IN YARDSTICKS), times.tsv (the nightly set left out), suite.txt and
# measured-on.txt, the machine AllChecks measured them on; prints one line against LEDGER's last row of that machine and that edition
# of the yardstick, raw and with main's matched to this run's load, adds its row. CHANGED lists the paths the batch changes. Exit 0:
# within CBS_COST_MARGIN (5%) of the matched figure in yardsticks, over it with a measured '## cost' ('rise: N yardsticks', 'content:
# N yardsticks', each with how; the proportion is the reviewer's) or with the model untouched by CHANGED, or the first such row
# (said); 5: over, neither; 4: a figure missing or not a number; 2: usage; a row only on 0. Yardsticks, not ms: the box's load moves
# the ms; seconds a harness are recorded, not judged (-7% to +13%) (SSP1).
# WHY (SSP1, 2026-12-09): the played month grew fourfold with its age and no gate said so; (REV-SSP1, 12-10) a gate with no figures
# passed, and the month was judged against any machine's last row; (YS1, 12-11) the first yardstick spread 14% on one model and stopped
# LN1 and LN2, two batches of text, and '## cost' could not say so; (SCT1-C, 12-12) the second still climbed with the load and stopped
# CAP1 twice, one boolean a month, at +6.0% with a yardstick of 7.34 ms against main's 6.45.
# How far the yardsticks still climb with the load: main's are scaled by (this yardstick's ms / main's) to this power, a row's ms
# being month_ms / yardsticks (least squares on logs, fourteen readings of one unchanged month on the box: docs/queue/SCT1-C-notes.md).
LOAD_EXPONENT=0.32
[ "$#" = 5 ] || [ "$#" = 6 ] || { echo "usage: sh tools/cost.sh CHECKS VERSION ID LEDGER SHIPFILE [CHANGED]" >&2; exit 2; }
D=$1; V=$2; ID=$3; L=$4; S=$5; CH=${6:-}; J=src/main/java/ham/citybuildersim
# The root's classes that only show or start the game: nothing a month runs calls them. Any other class of the root or of sectors/
# is the model's, LongPlaytest its city's; ui/, tools/ and the harnesses are not, nor anything outside src/ and pom.xml.
SHOWN='LaunchNote|Feedback|CityBuilderSim|AllChecks'
MOVED="no list of what it changes"
[ ! -s "$CH" ] || MOVED=$(grep -E '^(src/|pom\.xml$)' "$CH" | grep -v -E "^$J/((ui|tools)/[A-Za-z0-9_]*|[A-Za-z0-9_]*Check|$SHOWN)\.java$" | head -1)
M=$(head -1 "$D/measured-on.txt" 2>/dev/null | tr -d '[:cntrl:]')
NIGHTLY=$(sed -n '/static final List<String> NIGHTLY =/,/);/p' "$J/AllChecks.java" 2>/dev/null \
    | grep -o '"[A-Za-z0-9_]*"' | tr -d '"' | tr '\n' ' ')
MONTH=$(grep -h 'MONTH COST ' "$D/LongPlaytest.log" 2>/dev/null | tail -1 \
    | sed -n 's/.*MONTH COST \([0-9.]*\) ms a month.*: \([0-9]*\) people, \([0-9]*\) sectors, \([0-9]*\) rows.*/\1 \2 \3 \4/p')
STICK=$(grep -h 'MONTH IN YARDSTICKS ' "$D/LongPlaytest.log" 2>/dev/null | tail -1)
STICKS=$(printf '%s\n' "$STICK" | sed -n 's/.*MONTH IN YARDSTICKS \([0-9.]*\) yardsticks.*/\1/p')
EDITION=$(printf '%s\n' "$STICK" | sed -n 's/.*(yardstick \([0-9][0-9]*\): .*/\1/p')   # LongPlaytest.YARDSTICK; a line without one is the first
SUITE=$(awk -F'\t' -v skip=" $NIGHTLY" 'NF == 3 && index(skip, " " $2 " ") == 0 { n++; s += $1 } END { if (n) printf "%d %.0f", n, s }' "$D/times.tsv" 2>/dev/null)
WALL=$(grep -h -o 'run in [0-9]*s' "$D/suite.txt" 2>/dev/null | tail -1 | tr -dc 0-9)
# Every figure there and a number, all but the summed seconds over 0 (harnesses under half a second sum to 0), or none recorded.
num() { printf '%s\n' "$1" | grep -q -x -E '[0-9]+(\.[0-9]+)?'; }
pos() { num "$1" && awk -v x="$1" 'BEGIN { exit !(x > 0) }'; }
set -- $MONTH; MS=${1:-}; PEOPLE=${2:-}; SECTORS=${3:-}; ROWS=${4:-}
set -- $SUITE; HN=${1:-}; SUMMED=${2:-}
NO=
pos "$MS" && pos "$PEOPLE" && pos "$SECTORS" && printf '%s\n' "$ROWS" | grep -q -x '[0-9][0-9]*' || NO="$NO, LongPlaytest.log's MONTH COST line"
pos "$STICKS" || NO="$NO, LongPlaytest.log's MONTH IN YARDSTICKS line"
pos "$HN" && num "$SUMMED" || NO="$NO, times.tsv's seconds"
pos "$WALL" || NO="$NO, suite.txt's wall"
echo "$M" | grep -q -x '[A-Za-z0-9_-][A-Za-z0-9_-]*' || NO="$NO, measured-on.txt's machine"
if [ -n "$NO" ]; then echo "cost not recorded: no ${NO#, } in $D"; exit 4; fi
ROW=$(printf '%s\t' "$(date +%Y-%m-%d)" "$V" "$ID" "$M" "$MS" "$STICKS" "$PEOPLE" "$SECTORS" "$ROWS" "$HN" "$SUMMED" "$WALL"; printf '%s' "${EDITION:-1}")
# A row past the margin on an untouched model (its last cell 'noise') is never what the next batch is judged against.
LAST=$([ -f "$L" ] && awk -F'\t' -v m="$M" -v e="${EDITION:-1}" '$4 == m && $6 ~ /^[0-9.]+$/ && ($13 == "" ? 1 : $13) == e && $14 == "" { r = $0 } END { print r }' "$L")
# The ship file's '## cost' (the lines up to the next heading): its measured rise and content, or the model said to be untouched.
WHY=$(awk '/^## / { on = ($0 ~ /^## cost[ \t]*$/); next } on' "$S" 2>/dev/null)
RISE=$(printf '%s\n' "$WHY" | sed -n 's/^[-*]* *rise: *+\{0,1\}\([0-9][0-9.]*\) yardsticks.*/\1/p' | head -1)
CONTENT=$(printf '%s\n' "$WHY" | sed -n 's/^[-*]* *content: *+\{0,1\}\([0-9][0-9.]*\) yardsticks.*/\1/p' | head -1)
SAID=; [ -z "$WHY" ] || SAID=", and ## cost measures nothing: it needs \"rise: N yardsticks\" and \"content: N yardsticks\""
CLAIM=$(printf '%s\n' "$WHY" | grep -c -E '^[-*]* *model: *untouched'); [ "$CLAIM" = 0 ] || SAID=", as ## cost says it is"
EXPLAINED=0; pos "$RISE" && pos "$CONTENT" && EXPLAINED=1
printf '%s\n%s\n' "$LAST" "$ROW" | awk -F'\t' -v margin="${CBS_COST_MARGIN:-5}" -v explained="$EXPLAINED" -v rise="$RISE" -v content="$CONTENT" \
        -v said="$SAID" -v claim="$CLAIM" -v moved="$MOVED" -v e="$LOAD_EXPONENT" '
    function was(now, then, f) { return then > 0 ? sprintf(" (main " f ", %+.1f%%)", then, 100 * (now - then) / then) : "" }
    NR == 1 { pm = $5 + 0; py = $6 + 0; ph = $10 > 0 ? $11 / $10 : 0; ps = py > 0 ? pm / py : 0; next }
    {
        s = $5 / $6; my = ps > 0 ? py * (s / ps) ^ e : py   # main at this load; a row with no ms is not matched (said)
        line = sprintf("on %s: month %.2f yardsticks%s", $4, $6, was($6, py, "%.2f"))
        if (ps > 0) line = line sprintf(", %+.1f%% at matched load (main scaled to %.2f, the yardstick %.2f ms against %.2f)", 100 * ($6 - my) / my, my, s, ps)
        else if (py > 0) line = line ", not matched to the load (no ms in the row of main)"
        line = line sprintf(", %.1f ms%s, at %s people, %s sectors, %s home-market rows", $5, was($5, pm, "%.1f"), $7, $8, $9)
        line = line sprintf("; %d harnesses, %.1f s a harness%s, %d s summed, %s s wall", $10, $11 / $10, was($11 / $10, ph, "%.1f"), $11, $12)
        if (!(py > 0)) line = line "; the first row of " $4 ($13 > 1 ? " in yardstick " $13 : "") ": recorded, not judged"
        over = py > 0 && $6 > my * (1 + margin / 100); rc = 0
        if (over && moved == "") { line = line "; over the margin, the model untouched (nothing the month runs is changed): noise, no baseline"; rc = 6 }
        else if (over && explained) line = line sprintf("; over the margin, explained under ## cost (rise %s yardsticks, content %s yardsticks)", rise, content)
        else if (over) { line = line "; OVER THE MARGIN (" margin "%), the model not untouched (" moved ")" said; rc = 5 }
        else if (claim && moved != "") line = line "; ## cost says the model is untouched, and it is not (" moved ")"
        print line
        exit rc
    }'
RC=$?
[ "$RC" != 6 ] || { RC=0; ROW=$(printf '%s\tnoise' "$ROW"); }
[ "$RC" != 0 ] || [ ! -f "$L" ] || printf '%s\n' "$ROW" >> "$L"
exit $RC
