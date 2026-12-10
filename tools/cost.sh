#!/bin/sh
# A full gate's cost, recorded and judged (docs/contract.md 1, "A slower game is not allowed"; ship.sh calls it).
#   sh tools/cost.sh CHECKS VERSION ID LEDGER SHIPFILE
# Reads CHECKS/LongPlaytest.log (its MONTH COST and MONTH IN YARDSTICKS lines), CHECKS/times.tsv and CHECKS/suite.txt, prints one
# line, this gate's cost against the last row of LEDGER, and adds this gate's row to LEDGER when it exists. Exit 0; 5 when the month
# in yardsticks is over the last row's by more than CBS_COST_MARGIN percent (5) and SHIPFILE has no '## cost'; 2 usage.
# The month is judged in yardsticks, not ms: on the gate box the ms moved 7.8% between the month alone and three at once, the
# yardsticks 3.1% (SSP1). Seconds a harness (the nightly set left out, as a gate leaves it) is recorded, never judged here: the
# box's run-to-run spread is -7% to +13% (SSP1).
# WHY (SSP1, 2026-12-09): the month in a played city grew fourfold with its age and the suite with it, and no gate said so.
[ "$#" = 5 ] || { echo "usage: sh tools/cost.sh CHECKS VERSION ID LEDGER SHIPFILE" >&2; exit 2; }
D=$1; V=$2; ID=$3; L=$4; S=$5
NIGHTLY=$(sed -n '/static final List<String> NIGHTLY =/,/);/p' src/main/java/ham/citybuildersim/AllChecks.java 2>/dev/null \
    | grep -o '"[A-Za-z0-9_]*"' | tr -d '"' | tr '\n' ' ')
MONTH=$(grep -h 'MONTH COST ' "$D/LongPlaytest.log" 2>/dev/null | tail -1 \
    | sed -n 's/.*MONTH COST \([0-9.]*\) ms a month.*: \([0-9]*\) people, \([0-9]*\) sectors, \([0-9]*\) rows.*/\1 \2 \3 \4/p')
STICKS=$(grep -h 'MONTH IN YARDSTICKS ' "$D/LongPlaytest.log" 2>/dev/null | tail -1 | sed -n 's/.*MONTH IN YARDSTICKS \([0-9.]*\) yardsticks.*/\1/p')
SUITE=$(awk -F'\t' -v skip=" $NIGHTLY" 'NF == 3 && index(skip, " " $2 " ") == 0 { n++; s += $1 } END { printf "%d %.0f", n, s }' "$D/times.tsv" 2>/dev/null)
WALL=$(grep -h -o 'run in [0-9]*s' "$D/suite.txt" 2>/dev/null | tail -1 | tr -dc 0-9)
[ -n "$MONTH" ] || STICKS=""
set -- ${MONTH:-- - - -} ${SUITE:-0 0}
ROW=$(printf '%s\t' "$(date +%Y-%m-%d)" "$V" "$ID" "$1" "${STICKS:--}" "$2" "$3" "$4" "$5" "$6"; printf '%s' "${WALL:--}")
LAST=$([ -f "$L" ] && awk -F'\t' '$5 ~ /^[0-9.]+$/ { r = $0 } END { print r }' "$L")
printf '%s\n%s\n' "$LAST" "$ROW" | awk -F'\t' -v margin="${CBS_COST_MARGIN:-5}" -v explained="$(grep -c '^## cost' "$S" 2>/dev/null)" '
    function was(now, then, f) { return then > 0 ? sprintf(" (main " f ", %+.1f%%)", then, 100 * (now - then) / then) : " (main: none recorded)" }
    NR == 1 { pm = $4 + 0; py = $5 + 0; ph = $9 > 0 ? $10 / $9 : 0; next }
    {
        if ($5 == "-") line = "month not measured (no MONTH COST and MONTH IN YARDSTICKS in LongPlaytest.log)"
        else line = sprintf("month %.2f yardsticks%s, %.1f ms%s, at %s people, %s sectors, %s home-market rows", $5, was($5, py, "%.2f"), $4, was($4, pm, "%.1f"), $6, $7, $8)
        if ($9 > 0) line = line sprintf("; %d harnesses, %.1f s a harness%s, %d s summed, %s s wall", $9, $10 / $9, was($10 / $9, ph, "%.1f"), $10, $11)
        over = $5 != "-" && py > 0 && $5 > py * (1 + margin / 100)
        if (over) line = line (explained > 0 ? "; over the margin, explained under ## cost" : "; OVER THE MARGIN (" margin "%)")
        print line
        exit (over && explained == 0) ? 5 : 0
    }'
RC=$?
[ ! -f "$L" ] || printf '%s\n' "$ROW" >> "$L"
exit $RC
