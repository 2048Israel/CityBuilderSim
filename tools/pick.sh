#!/bin/sh
# Picks harnesses against main, a named base or a committed A B range.
# stdout ALL, NONE or sorted names; stderr says whether the diff touches the simulation. Exit 1: an unregistered harness.
# WHY (GR2): shared classes and borrowed harness fixtures escaped the builder; (PKR1) SND1, sound alone, ran the suite.

LC_ALL=C; export LC_ALL

say() { printf '%-9s %s\n' "$1" "$2" >&2; }
files() { if [ "$1" = 1 ]; then echo "1 file"; else echo "$1 files"; fi; }
usage() { say usage "sh tools/pick.sh [--nightly] [A [B]] - working tree against main, A, or committed A B; --nightly: direct nightly picks only"; exit 2; }

NIGHTLY=0; if [ "${1:-}" = --nightly ]; then NIGHTLY=1; shift; fi
case $# in 0|1|2) ;; *) usage ;; esac
case "$1" in -*) usage ;; esac
TOP=$(git rev-parse --show-toplevel 2>/dev/null) || { say pick "not inside a git work tree"; exit 2; }
cd "$TOP" || exit 2

SRC=src/main/java/ham/citybuildersim
FANOUT=${CBS_PICK_FANOUT:-50}
case "$FANOUT" in ''|*[!0-9]*) FANOUT=50 ;; esac

TMP=$(mktemp -d 2>/dev/null) || { TMP="${TMPDIR:-/tmp}/pick.$$"; mkdir -p "$TMP" || exit 2; }
trap 'rm -rf "$TMP"' EXIT
trap 'exit 2' HUP INT TERM

rev() { git rev-parse -q --verify "$1^{commit}" 2>/dev/null; }

# --- what is compared with what -----------------------------------------------
REF=""   # the commit whose files are read, empty: the working tree
if [ $# = 2 ]; then
    A=$1; B=$2
    rev "$A" >/dev/null && rev "$B" >/dev/null || { say pick "no such commit: $A or $B"; exit 2; }
    REF=$B; RANGE="$A...$B"; BASE=$A
    MB=$(git merge-base "$A" "$B" 2>/dev/null)
else
    if [ $# = 1 ]; then
        BASE=$1
        rev "$BASE" >/dev/null || { say pick "no such commit: $BASE"; exit 2; }
    else
        BASE=origin/main
        rev "$BASE" >/dev/null || BASE=main
    fi
    MB=$(git merge-base HEAD "$BASE" 2>/dev/null)
    RANGE=$MB
fi
if [ -z "$MB" ]; then
    echo ALL
    say pick "ALL - no common ancestor with $BASE here (a shallow clone, or no such branch): the whole suite"
    exit 0
fi
SHORT=$(git rev-parse --short=8 "$MB")

show()  { if [ -n "$REF" ]; then git show "$REF:$1"; else cat -- "$1"; fi; }
# files_with FLAG NAMEFILE PATHSPEC... : the paths whose text holds a name of NAMEFILE (FLAG -w for a whole word, else -F)
files_with() {
    flag=$1; pf=$2; shift 2
    [ -s "$pf" ] || return 0
    if [ -n "$REF" ]; then
        git grep -l -F $flag -f "$pf" "$REF" -- "$@" 2>/dev/null | awk -v p="$REF:" 'index($0, p) == 1 { print substr($0, length(p) + 1) }'
    else
        git grep -l --untracked -F $flag -f "$pf" -- "$@" 2>/dev/null
    fi
}
# harness_files_with FLAG NAMEFILE : the harness files (the *Check.java and LongPlaytest, not subdirectories) holding a name
harness_files_with() { files_with "$1" "$2" ":(glob)$SRC/*Check.java" "$SRC/LongPlaytest.java"; }

# --- the changed files: "status<TAB>path" ----------------------------------------
CH="$TMP/changes"
git -c core.quotepath=off diff --name-status --no-renames "$RANGE" > "$CH" 2>/dev/null
: > "$TMP/untracked"
if [ -z "$REF" ]; then
    git -c core.quotepath=off ls-files -o --exclude-standard > "$TMP/untracked" 2>/dev/null
    awk '{ printf "A\t%s\n", $0 }' "$TMP/untracked" >> "$CH"
fi

# --- the harness files, and the guard --------------------------------------------
if [ -n "$REF" ]; then git ls-tree --name-only "$REF" -- "$SRC/" 2>/dev/null; else ls -1 "$SRC" 2>/dev/null; fi | sed 's#.*/##' > "$TMP/srcfiles"
grep -E '(Check|^LongPlaytest)\.java$' "$TMP/srcfiles" | sed 's/\.java$//' | sort -u > "$TMP/harn"
HN=$(wc -l < "$TMP/harn" | tr -d ' ')
if show "$SRC/AllChecks.java" > "$TMP/allchecks" 2>/dev/null; then
    grep -o '"[A-Za-z0-9_]*"' "$TMP/allchecks" | tr -d '"' | grep -E 'Check$|^LongPlaytest$' | sort -u > "$TMP/reg"
    awk 'FILENAME == ARGV[1] { r[$0] = 1; next } !($0 in r)' "$TMP/reg" "$TMP/harn" > "$TMP/unreg"
    if [ -s "$TMP/unreg" ]; then
        say pick "GUARD - $(sed 's/$/.java/' "$TMP/unreg" | paste -sd, - | sed 's/,/, /g') not in AllChecks.HARNESSES: no suite would ever run it"
        exit 1
    fi
fi

# --- the index at the fork point: "class<TAB>reader,reader" -------------------------
git show "$MB:docs/harnesses.md" 2>/dev/null | awk '
    /^## Which harnesses read which class/ { on = 1; next }
    on && /^## / { on = 0 }
    !on || $0 !~ /^\| \[/ { next }
    { split($0, c, "|"); n = c[2]; sub(/^ *\[/, "", n); sub(/\].*/, "", n)
      r = c[3]; gsub(/[ *]/, "", r); if (r == "none") r = ""
      printf "%s\t%s\n", n, r }' > "$TMP/index"

# --- what touches the simulation: the one place it is written (docs/contract.md 6) ---------
# Jerus, 2026-12-11 (PKR1): a batch that leaves the simulation alone (sound, screens, text, packaging) runs its pick at
# the gate; one that touches it (the month, money, saves, the sectors, buildings.json, anything that moves the
# playtest) runs the whole suite; "when in doubt, it does". The "scope" line says which. Every changed path touches it
# but: ui/ classes (no model class imports one) save those a MONTH harness reads; tools/ classes and the harnesses;
# the NOSIM classes, unless a model class names one in code; GameVersion's VERSION line (a merge sets it); resources
# under NOSIM_RES; pom.xml adding only dependencies and <file> lines (rule 5); AllChecks.java adding only names
# (rule 4); paths outside src/ and pom.xml but tools/earth and tools/world, which bake the data the month reads.
MONTH="LongPlaytest"
NOSIM="CityBuilderSim Credits GamePrefs LaunchNote Feedback"
NOSIM_RES='^src/main/resources/(audio|fonts|icons)/'
CODE='{ o = ""; n = length($0); i = 1   # a Java line without its comments and literals
    while (i <= n) { c = substr($0, i, 1); d = substr($0, i, 2)
        if (blk) { if (d == "*/") { blk = 0; i += 2 } else i++; continue }
        if (q != "") { if (c == "\\") i++; else if (c == q) q = ""; i++; continue }
        if (d == "/*") { blk = 1; i += 2; continue }
        if (d == "//") break
        if (c == "\"" || c == "'"'"'") { q = c; i++; continue }
        o = o c; i++ }
    q = ""; print o }'
awk -F'\t' -v m=" $MONTH " '{ n = split($2, a, ","); for (i = 1; i <= n; i++) if (index(m, " " a[i] " ")) { print $1; break } }' "$TMP/index" > "$TMP/month"

# rule 5: pom.xml only adds dependency blocks, <file> lines and comments; the classes importing a new artifact join the changes
: > "$TMP/derived"; POMOK=0
if grep -q -x -F "$(printf 'M\tpom.xml')" "$CH"; then
    git diff -U0 --no-renames "$RANGE" -- pom.xml 2>/dev/null | awk '
        /^(\+\+\+|---) |^@@|^diff |^index / { next }
        /^-/ { if ($0 ~ /^-[ \t]*$/) next; bad = 1; exit }
        /^\+/ { l = substr($0, 2); gsub(/^[ \t]+|[ \t]+$/, "", l)
            if (com) { if (index(l, "-->")) com = 0; next }
            if (l == "") next
            if (l ~ /^<!--/) { if (!index(l, "-->")) com = 1; next }
            if (l == "<dependency>") { if (dep) { bad = 1; exit } dep = 1; next }
            if (l == "</dependency>") { if (!dep) { bad = 1; exit } dep = 0; next }
            if (dep && (l ~ /^<\/?exclusions?>$/ || l ~ /^<[A-Za-z]+>[^<>]*<\/[A-Za-z]+>$/)) {
                if (l ~ /^<artifactId>/) { a = l; gsub(/<[^>]*>/, "", a); print a > "/dev/stderr" }
                next
            }
            if (!dep && l ~ /^<file>[^<>]*<\/file>$/) next
            bad = 1; exit }
        END { exit (bad || dep || com) }' 2> "$TMP/artifacts" && POMOK=1
    while IFS= read -r art; do   # its users: a class whose import line holds every part of the artifact id
        if [ -n "$REF" ]; then git grep -n -E '^import ' "$REF" -- src/main/java 2>/dev/null | awk -v p="$REF:" 'index($0, p) == 1 { print substr($0, length(p) + 1) }'
        else git grep -n --untracked -E '^import ' -- src/main/java 2>/dev/null; fi \
            | awk -v art="$art" 'BEGIN { n = split(tolower(art), t, /[-.]/) }
                { p = $0; sub(/:.*/, "", p); l = tolower($0); for (i = 1; i <= n; i++) if (!index(l, t[i])) next; print "X\t" p }'
    done < "$TMP/artifacts" | sort -u >> "$TMP/derived"
fi

# rule 4: the old AllChecks.java is the new with some quoted harness names deleted (a move, a removal: ALL); the added are picked
ACOK=0; : > "$TMP/acadded"
if grep -q -x -F "$(printf 'M\t%s/AllChecks.java' "$SRC")" "$CH"; then
    TOK='function chars(x, i) { gsub(/[ \t\r]/, "", x); for (i = 1; i <= length(x); i++) print "c" substr(x, i, 1) }
        { s = $0; while (match(s, /"[A-Za-z0-9_]*(Check|LongPlaytest)"[ \t]*,?/)) {   # a token a line: a name, or a character
            chars(substr(s, 1, RSTART - 1)); t = substr(s, RSTART + 1); sub(/".*/, "", t); print "n" t; s = substr(s, RSTART + RLENGTH) }
          chars(s) }'
    git show "$MB:$SRC/AllChecks.java" 2>/dev/null | awk "$TOK" > "$TMP/ac.old"; show "$SRC/AllChecks.java" 2>/dev/null | awk "$TOK" > "$TMP/ac.new"
    awk 'NR == FNR { o[++n] = $0; next } i < n && $0 == o[i + 1] { i++; next } /^n/ { print substr($0, 2); next } { bad = 1; exit }
        END { exit (bad || i < n) }' "$TMP/ac.old" "$TMP/ac.new" > "$TMP/acadded" && ACOK=1 || : > "$TMP/acadded"
fi

# --- a resource is read by name: the classes whose text holds it join the changes -----
awk -F'\t' '$2 ~ /^src\/main\/resources\// { n = $2; sub(/^.*\//, "", n); print n }' "$CH" | sort -u > "$TMP/resnames"
files_with "" "$TMP/resnames" src/main/java | grep '\.java$' | grep -v -E '(Check|AllChecks|LongPlaytest)\.java$' \
    | awk '{ printf "X\t%s\n", $0 }' >> "$TMP/derived"

# --- the rules ------------------------------------------------------------------
awk -F'\t' -v src="$SRC" -v fan="$FANOUT" -v pomok="$POMOK" -v acok="$ACOK" -v nosim=" $NOSIM " -v nosimres="$NOSIM_RES" '
FILENAME == ARGV[1] { idx[$1] = $2; nidx++; next }
FILENAME == ARGV[2] { month[$1] = 1; next }
FILENAME == ARGV[3] { print "H\t" $0; next }
{
    s = $1; f = $2
    cls = f; sub(/^.*\//, "", cls); sub(/\.[^.]*$/, "", cls)
    if (s != "X") nfiles++
    if (f == "pom.xml") {
        if (pomok) { print "H\tPackagingCheck"; print "H\tCreditsCheck" }
        else print "ALL\tpom.xml changed beyond dependencies and <file> lines"
        next
    }
    if (f == src "/AllChecks.java") { if (!acok) print "ALL\t" f " changed beyond adding names"; next }
    if (f == src "/Timing.java" || f == src "/KnownReds.java" || f == "batch-check.sh") { print "ALL\t" f " runs the suite"; next }
    if (index(f, src "/") == 1 && f ~ /\.java$/) {
        rel = substr(f, length(src) + 2)
        if (s != "X" && !(rel !~ /\// && (cls ~ /Check$/ || cls == "LongPlaytest"))) {
            if (rel ~ /^ui\//) { if (cls in month) print "S\t" rel " (a month harness reads it)" }
            else if (rel == "GameVersion.java") print "GV\t" f
            else if (rel !~ /^tools\//) { if (rel !~ /\// && index(nosim, " " cls " ")) print "NS\t" f; else print "S\t" rel }
        }
        if (rel !~ /\// && (cls ~ /Check$/ || cls == "LongPlaytest")) {
            if (s != "D") print "H\t" cls
            if (s != "D" && cls ~ /Check$/) print "H\tTimingCheck"   # TM3 item 8: a harness written or changed is read by the source rules of TimingCheck
            print "G\t" cls
            next
        }
        if (cls in idx) {
            if (idx[cls] == "") { print "Z\t" cls ".java"; next }
            n = split(idx[cls], a, ",")
            if (n > fan) { print "ALL\t" cls ".java (" n " readers)"; next }
            for (i = 1; i <= n; i++) print "H\t" a[i]
            next
        }
        if (s != "A") print "G\t" cls
        next
    }
    if (index(f, "src/main/resources/") == 1) {
        b = f; sub(/^.*\//, "", b); print "R\t" b
        if (b ~ /\.json$/) print "H\tLongPlaytest"
        if (s != "X" && f !~ nosimres) print "S\t" f
        next
    }
    if (f == "Build EXE.bat") { print "H\tPackagingCheck"; next }   # BX2: BX1 changed the bat, and no pick ran the check that reads it
    if (f ~ /^(docs|tools)\/ensemble\//) { print "H\tEnsembleCheck"; next }
    if (f ~ /^tools\/(earth|world)\//) print "S\t" f " (bakes data the month reads)"
    print "N\t" f
}
END { print "COUNT\t" nfiles + 0 "\t" nidx + 0 }' "$TMP/index" "$TMP/month" "$TMP/acadded" "$CH" "$TMP/derived" > "$TMP/ev"

# a NOSIM class a model class names in code touches the simulation; so does a GameVersion edit beyond VERSION (a merge sets it)
awk -F'\t' '$1 == "NS" { print $2 }' "$TMP/ev" | while IFS= read -r f; do
    c=${f##*/}; c=${c%.java}; printf '%s\n' "$c" > "$TMP/ns"
    files_with -w "$TMP/ns" "$SRC" | grep -v -E "^$SRC/(ui|tools)/|(Check|AllChecks|LongPlaytest)\.java$|/($(printf '%s' "$NOSIM" | tr ' ' '|'))\.java$" \
        | while IFS= read -r m; do
            show "$m" | awk "$CODE" \
                | grep -q -E "(^|[^A-Za-z0-9_])$c([^A-Za-z0-9_]|$)" && printf 'S\t%s (named by %s)\n' "${f#$SRC/}" "${m#$SRC/}" && break
        done
done >> "$TMP/ev"
if grep -q '^GV' "$TMP/ev" && git diff -U0 "$RANGE" -- "$SRC/GameVersion.java" | grep -E '^[-+]' | grep -v -E '^(\+\+\+|---) ' \
        | grep -q -v 'public static final String VERSION = "'; then printf 'S\tGameVersion.java\n' >> "$TMP/ev"; fi

K=$(awk -F'\t' '$1 == "COUNT" { print $2 }' "$TMP/ev")
NIDX=$(awk -F'\t' '$1 == "COUNT" { print $3 }' "$TMP/ev")
WHY=$(awk -F'\t' '$1 == "ALL" { print $2; exit }' "$TMP/ev")
[ -n "$WHY" ] || [ "$NIDX" != 0 ] || WHY="no harness table in docs/harnesses.md at $SHORT"
SIM=$(awk -F'\t' '$1 == "S" { if (++n <= 3) s = s (n > 1 ? ", " : "") $2 } END { if (n > 3) s = s ", +" (n - 3) " more"; print s }' "$TMP/ev")
if [ "$NIGHTLY" = 1 ]; then :
elif [ -n "$SIM" ]; then say scope "simulation - $SIM: the whole suite at the gate"
else say scope "leaves the simulation alone: the pick at the gate${WHY:+ (but ALL: $WHY)}"; fi

# --- the review line, whatever the pick ---------------------------------------------
review() {
    {
        awk -F'\t' -v src="$SRC" 'index($2, src "/") == 1 && $2 ~ /\.java$/ { print "NAME\t" substr($2, length(src) + 2) }' "$CH"
        git diff -U0 --no-renames --src-prefix=a/ --dst-prefix=b/ "$RANGE" -- '*.java' 2>/dev/null | awk '
            /^\+\+\+ / { f = ($0 == "+++ /dev/null") ? "" : substr($0, 7); next }
            /^\+/      { if (f != "") print "ADD\t" f "\t" substr($0, 2) }'
        while IFS= read -r p; do
            case "$p" in *.java) awk -v f="$p" '{ print "ADD\t" f "\t" $0 }' "$p" ;; esac
        done < "$TMP/untracked"
    } | awk -F'\t' -v src="$SRC" '
    BEGIN { THR = "[A-Za-z_.]*(synchronized|volatile|new Thread|Executor|runLater|Atomic[A-Z]|Concurrent[A-Z]|CompletableFuture)[A-Za-z_]*" }
    function note(kind, item) {
        if (((kind SUBSEP item) in seen)) return
        seen[kind SUBSEP item] = 1; cnt[kind]++; list[kind, cnt[kind]] = item
    }
    function join(kind, max,   i, s) {
        s = ""
        for (i = 1; i <= cnt[kind] && i <= max; i++) s = s (i > 1 ? ", " : "") list[kind, i]
        if (cnt[kind] > max) s = s ", +" (cnt[kind] - max) " more"
        return s
    }
    function harness(rel,   c) { c = rel; sub(/^.*\//, "", c); sub(/\.java$/, "", c); return (c ~ /Check$/ || c == "LongPlaytest" || c == "AllChecks") ? "" : c }
    $1 == "NAME" {
        c = harness($2); if (c == "") next
        if (c ~ /^(Bank|CentralBank|Bond|OrderBook|Rollover|Treasury|Fund|Debt|Expectations)/) note("money", $2)
        if (c ~ /^(DataSave|HistorySave|GameFiles)/) note("saves", $2)
        if ($2 == "ui/UserInterface.java") note("ui", $2 " (UI-wide)")
        next
    }
    $1 == "ADD" {
        if (index($2, src "/") != 1) next
        rel = substr($2, length(src) + 2)
        if (harness(rel) == "") next
        t = $3; for (i = 4; i <= NF; i++) t = t "\t" $i
        u = t; sub(/^[ \t]+/, "", u)
        if (u ~ /^(\/\/|\/\*|\*)/) next
        if (t ~ /OLDEST_LOADABLE_FORMAT/) note("savetok", "+OLDEST_LOADABLE_FORMAT")
        if (t ~ /SAVE_FORMAT/) note("savetok", "+SAVE_FORMAT")
        if (match(t, THR)) note("thrtok", "+" substr(t, RSTART, RLENGTH) " in " rel)
        next
    }
    END {
        out = ""
        if (cnt["money"]) out = "money: " join("money", 6)
        if (cnt["saves"] || cnt["savetok"]) {
            s = ""
            if (cnt["saves"]) s = join("saves", 6)
            if (cnt["savetok"]) s = s (s != "" ? ", " : "") join("savetok", 3)
            out = out (out != "" ? "; " : "") "saves: " s
        }
        if (cnt["thrtok"] || cnt["ui"]) {
            s = ""
            if (cnt["thrtok"]) s = join("thrtok", 4)
            if (cnt["ui"]) s = s (s != "" ? ", " : "") join("ui", 1)
            out = out (out != "" ? "; " : "") "threading: " s
        }
        if (out == "") print "review    not needed - no money, saves or threading in the diff"
        else print "review    needed - " out
    }' >&2
}

# --- the pick ------------------------------------------------------------------------
if [ -n "$WHY" ] && [ "$NIGHTLY" = 0 ]; then
    echo ALL
    say pick "ALL $HN harnesses - $WHY ($(files "$K") changed since $SHORT)"
    review
    exit 0
fi

awk -F'\t' '$1 == "G" { print $2 }' "$TMP/ev" | sort -u > "$TMP/gnames"
awk -F'\t' '$1 == "R" { print $2 }' "$TMP/ev" | sort -u > "$TMP/rnames"
{
    awk -F'\t' '$1 == "H" { print $2 }' "$TMP/ev"
    harness_files_with -w "$TMP/gnames" | sed 's#.*/##; s#\.java$##'
    harness_files_with "" "$TMP/rnames" | sed 's#.*/##; s#\.java$##'
} | sort -u | awk 'FILENAME == ARGV[1] { h[$0] = 1; next } ($0 in h)' "$TMP/harn" - > "$TMP/pick"
if [ "$NIGHTLY" = 1 ]; then
    sed -n '/static final List<String> NIGHTLY =/,/);/p' "$TMP/allchecks" | grep -o '"[A-Za-z0-9_]*"' | tr -d '"' > "$TMP/nightly"
    awk 'NR == FNR { n[$0] = 1; next } $0 in n' "$TMP/nightly" "$TMP/pick"
    exit 0
fi
N=$(wc -l < "$TMP/pick" | tr -d ' ')

if [ "$N" = 0 ]; then
    echo NONE
    say pick "NONE of $HN harnesses read what changed ($(files "$K") changed since $SHORT)"
else
    paste -sd' ' "$TMP/pick"
    say pick "$N of $HN harnesses for $(files "$K") changed since $SHORT"
fi
ZERO=$(awk -F'\t' '$1 == "Z" { print $2 }' "$TMP/ev" | sort -u | paste -sd, - | sed 's/,/, /g')
[ -z "$ZERO" ] || say pick "read by no harness: $ZERO"
NOT=$(awk -F'\t' '$1 == "N"' "$TMP/ev" | wc -l | tr -d ' ')
[ "$NOT" = 0 ] || say pick "not a harness's: $(files "$NOT")"
review
exit 0
