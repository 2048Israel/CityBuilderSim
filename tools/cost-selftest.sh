#!/bin/sh
# tools/cost.sh against fixture logs: a month within the margin, over it, over it explained, the ms up on a loaded box alone,
# no benchmark line, no ledger. Run from the repository's root (cost.sh reads AllChecks' nightly list there). Exit 0 when every
# case holds.
T=$(mktemp -d) || exit 1
trap 'rm -rf "$T"' EXIT
FAILS=0
check() { if [ "$2" = "$3" ]; then echo "ok   $1"; else echo "FAIL $1: got [$2], want [$3]"; FAILS=$((FAILS + 1)); fi; }
mkdir -p "$T/c"
printf '100.0\tAlphaCheck\t0\n50.0\tBetaCheck\t0\n900.0\tKeptCheck\t0\n' > "$T/c/times.tsv"
echo "2 harnesses run in 60s: 2 passed, 0 failed" > "$T/c/suite.txt"
log() { { echo "  MONTH COST $1 ms a month (400 months timed, $1 ms of wall a month); at month 2400: 9000 people, 46 sectors, 900 rows of the home market"
          echo "  MONTH IN YARDSTICKS $2 yardsticks a month (the yardstick 5.00 ms, 20 times in the window)"; } > "$T/c/LongPlaytest.log"; }
ledger() { printf 'date\tversion\tbatch\tmonth_ms\tyardsticks\tpeople\tsectors\thome_market_rows\tharnesses\tsummed_s\twall_s\n2026-12-10\t0.9.1\tAA1\t100.0\t20.00\t9000\t46\t900\t2\t150\t60\n' > "$T/l.tsv"; }
: > "$T/ship.md"
printf '## changelog\n\ntext\n\n## cost\n\nThe new port is a sixth of the month.\n' > "$T/explained.md"

log 104.0 20.80; ledger
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "within the margin: exit 0" "$RC" 0
check "...the line against main's" "$OUT" "month 20.80 yardsticks (main 20.00, +4.0%), 104.0 ms (main 100.0, +4.0%), at 9000 people, 46 sectors, 900 home-market rows; 2 harnesses, 75.0 s a harness (main 75.0, +0.0%), 150 s summed, 60 s wall"
check "...its row added, the nightly set left out" "$(tail -1 "$T/l.tsv" | cut -f2-)" "$(printf '0.9.2\tBB1\t104.0\t20.80\t9000\t46\t900\t2\t150\t60')"

log 106.0 21.20; ledger
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "over the margin, unexplained: exit 5" "$RC" 5
check "...said" "${OUT##*; }" "OVER THE MARGIN (5%)"

log 112.0 20.40; ledger
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "the ms up 12% with the yardstick slower too (a loaded box), the yardsticks within: exit 0" "$RC" 0

log 106.0 21.20; ledger
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/explained.md"); RC=$?
check "over the margin, explained under ## cost: exit 0" "$RC" 0
check "...said" "${OUT##*; }" "over the margin, explained under ## cost"

rm "$T/c/LongPlaytest.log"; ledger
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "no benchmark line: exit 0" "$RC" 0
check "...said, and the row kept with no figure" "${OUT%%;*}|$(tail -1 "$T/l.tsv" | cut -f4,5)" "month not measured (no MONTH COST and MONTH IN YARDSTICKS in LongPlaytest.log)|$(printf -- '-\t-')"
log 300.0 60.00
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "...the next gate is judged against the last row with a figure" "$RC" 5

rm "$T/l.tsv"
OUT=$(sh tools/cost.sh "$T/c" 0.9.2 BB1 "$T/l.tsv" "$T/ship.md"); RC=$?
check "no ledger: exit 0, none recorded, no file made" "$RC|${OUT%%)*}|$([ -f "$T/l.tsv" ] && echo made)" "0|month 60.00 yardsticks (main: none recorded|"

echo "cost-selftest: $FAILS failed"
[ "$FAILS" = 0 ]
