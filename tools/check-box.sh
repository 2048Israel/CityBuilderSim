#!/bin/bash
# A builder's check on the gate box (GB7). batch-check.sh hands its suite, pick or names here: the working tree as it stands,
# committed or not, goes to the box as a commit of its own; there it compiles and runs in a clone, batch-check.sh's output
# streams back and its logs land in target/checks. Exit 0, 3, 4 or 1 as batch-check.sh's there; 9: run it here, said why.
#   bash tools/check-box.sh --reserve ID [MINUTES] [now]   keeps new checks off the box, but batch ID's own, for what is due there
#                                          (10 minutes unless said); with now, for a quiet slot, it stops the ones that run too
#   bash tools/check-box.sh --release ID   ends that sooner; a reservation ends by itself
#   bash tools/check-box.sh --status       what runs on the box (gate, dry run, night, ensemble, checks), since when, what is reserved,
#                                          in eight lines at most; read-only: nothing is opened, reserved or started there (GB8)
# WHY (GB7, Jerus 2026-11-29): the laptop's memory capped the lanes while the box idled. "preserving for gates and ensembles
# aka when its free its available or if something going in next 5-10 minutes then no". So a check starts there only while no
# gate, dry run, night or ensemble runs, waits or is reserved; one that comes stops it within seconds, and it runs again here,
# or there once the box is free. A gate never waits on it: it holds none of their locks, and an ensemble does not count it.
set -u
HERE=$(cd "$(dirname "$0")" && pwd)
# Checks at once on the box (docs/queue/GB7-notes.md: measured).
SLOTS=3
# A run whose harnesses take less than this many of the box's seconds stays here: the trip takes 15 s, and the laptop takes
# three to four times the box's seconds, which meets it at 5 (measured there too).
SHORT=5
# The laptop takes a check the box does not while less than this percentage of its commit is taken (Jerus's 85% rule).
ROOM=85
# A caller the box has not heard for this many seconds is gone, and its run with it.
SILENT=60
# A main commit the box has not yet is asked of GitHub for at most this many seconds, into the run's own clone.
FETCH=120
list() { paste -s -d, - | sed 's/, */, /g'; }

if [ "${1:-}" = --serve ]; then   # on the box, in the run's folder; the caller's beat on stdin, its end the run's
    RUN=$(pwd -P); RUNS=$(cd "$HOME/cbs/runs" 2> /dev/null && pwd -P); P=; LABEL=${2:-check}
    ours() {   # a check's own folder: no other path is served from or removed
        case ${RUNS:-/}:${1#"$RUNS"/} in /:*) return 1 ;; esac
        case ${1#"$RUNS"/} in *[!A-Za-z0-9_.-]*) return 1 ;; check-*.[!.][!.][!.][!.][!.][!.]) ;; *) return 1 ;; esac
        [ -d "$1" ] && [ ! -L "$1" ] && [ -O "$1" ]
    }
    ours "$RUN" && [ "$(cat pid 2> /dev/null)" = $$ ] || { echo "box       $RUN is no folder this check made there"; exit 1; }
    mkdir -p tmp
    running() { kill -0 -- "-$P" 2> /dev/null; }
    stop() {
        [ -n "$P" ] || return 0
        kill -TERM -- "-$P" 2> /dev/null; for _ in 1 2 3; do ! running || sleep 1; done
        ! running || kill -KILL -- "-$P" 2> /dev/null; P=
    }
    trap 'stop; cd /; ! ours "$RUN" || rm -rf "$RUN"' EXIT; trap 'exit 143' HUP INT TERM; trap : PIPE   # not '', which the run's own pipes would inherit
    for d in "$RUNS"/check-*; do   # what a killed serve left
        ours "$d" && [ -f "$d/pid" ] && [ -n "$(find "$d" -maxdepth 0 -mmin +2)" ] && ! kill -0 "$(cat "$d/pid" 2> /dev/null)" 2> /dev/null && rm -rf "$d"
    done
    taken() {   # what the box is for before a check; with "now", of the reservations those that stop one that runs
        for f in "$HOME"/cbs/reserved/*; do
            [ -f "$f" ] && read -r E NOW < "$f" && [ "$E" -gt 0 ] 2> /dev/null || continue
            M=$(( (E - $(date +%s) + 59) / 60 ))
            if [ "$M" -le 0 ]; then rm -f "$f"
            elif [ "${f##*/}" != "$LABEL" ] && [ "${1:-$NOW}" = "$NOW" ]; then echo "${f##*/} (reserved, $M min more)"; fi
        done
        sh "$RUN/tools/gate-box.sh" --heavy
    }
    WHY=$(taken | grep . | list)
    [ -z "$WHY" ] || { echo "@@cbs-full the gate box has $WHY"; exit 0; }
    if command -v flock > /dev/null; then   # a slot, which dies with its holder
        for n in $(seq "$SLOTS") 0; do
            [ "$n" != 0 ] || { echo "@@cbs-full the gate box has $SLOTS checks"; exit 0; }
            exec 6>> "$HOME/cbs/check.$n.lock"; ! flock -n 6 || break
        done
    fi
    [ ! -f "$HOME/cbs/gate.env" ] || . "$HOME/cbs/gate.env"
    read -r COMMIT BASE BRANCH < commit; mapfile -t NAMES < names; M=$HOME/cbs/main; JDK=
    for d in earth-2:earth world-1:world; do
        [ ! -f "$M/data/${d%:*}.bin" ] || JDK="$JDK-Dcbs.${d#*:}=$M/data/${d%:*}.bin "
    done
    # GB5's display, and a scratch folder that goes with the run
    JDK_JAVA_OPTIONS="$JDK-Djava.io.tmpdir=$RUN/tmp -Dcbs.display=monocle -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw $(cat java)"
    CBS_GATE_NIGHTLY=$(cat nightly)
    export CBS_GATE_NIGHTLY JDK_JAVA_OPTIONS CBS_GATE_ON_BOX=1 CBS_CHECK_PART=suite CBS_KNOWN_REDS="$RUN/known"
    echo "box       $(cat label) runs on $(uname -n)"
    set -m   # the run is a process group of its own: it ends as one, and by itself when this shell is killed
    # The clone is made in it too: a check holds no lock a gate waits for, and what comes stops it here as it does the harnesses.
    ( { while kill -0 $$; do sleep 2; done 2> /dev/null; kill -KILL 0; } &
      git clone -q -s -n "$M" clone && { git -C clone cat-file -e "$BASE^{commit}" 2> /dev/null ||
          timeout --foreground -k 5 "$FETCH" git -C clone fetch -q "$(git -C "$M" remote get-url origin)" main; } &&
          git -C clone index-pack --fix-thin --stdin < pack > /dev/null && git -C clone checkout -q -B "$BRANCH" "$COMMIT" && : > made ||
          { echo "box       the box cannot make a clone of $COMMIT"; exit 1; }
      cd clone && exec sh ./batch-check.sh "${NAMES[@]}" ) < /dev/null 2>&1 6>&- &
    P=$!; set +m; RUNNER=$P; LAST=$SECONDS
    while kill -0 "$RUNNER" 2> /dev/null; do
        IFS= read -t 2 -r _; R=$?   # a beat each two seconds; above 128 none came in time, else it is the caller's end
        if [ "$R" = 0 ]; then LAST=$SECONDS; elif [ "$R" -le 128 ] || [ $((SECONDS - LAST)) -gt "$SILENT" ]; then exit 1; fi
        WHY=$(taken now | grep . | list); [ -z "$WHY" ] || { stop; echo "@@cbs-full $WHY came to the gate box, which stopped the check"; exit 0; }
    done
    wait "$RUNNER"; CODE=$?; [ -e made ] || exit 0
    mkdir -p clone/target/checks; echo "@@cbs-exit $CODE"; echo @@cbs-tar; tar -C clone/target/checks -czf - .
    exit 0
fi

usage() {
    echo 'usage: bash tools/check-box.sh --status                       what runs on the gate box, since when, what is reserved (opens nothing)'
    echo '       bash tools/check-box.sh --reserve ID [MINUTES] [now] | --release ID      keeps new checks off the box for a job that is due'
    echo '       batch-check.sh calls it with harness names; --admit and --serve are its own. Any other option is refused.'
}
case ${1:-} in -h|--help) usage; exit 0 ;; esac
SSH=${CBS_GATE_SSH:-ssh}; OPTS='-o BatchMode=yes -o ConnectTimeout=8 -o ServerAliveInterval=30 -o ServerAliveCountMax=6'
BOXES=$(echo ${CBS_GATE_HOST-$(cat "$HOME/.cbs-gate-box" 2> /dev/null)})
answers() { for HOST in $BOXES; do ! $SSH $OPTS -n "$HOST" true > /dev/null 2>&1 || return 0; done; return 1; }
case ${1:-} in --reserve|--release)
    ID=$(printf '%s' "${2:-}" | tr -cd 'A-Za-z0-9_-'); MIN=${3:-10}; NOW=${4:-}
    case $NOW in ''|now) ;; *) ID= ;; esac
    case $ID:$MIN in :*|*:|*:*[!0-9]*) echo "usage: bash tools/check-box.sh --reserve ID [MINUTES] [now] | --release ID" >&2; exit 2 ;; esac
    answers || { echo "box       no gate box answers ($BOXES): nothing to reserve"; exit 1; }
    if [ "$1" = --release ]; then $SSH $OPTS -n "$HOST" "cd && rm -f cbs/reserved/$ID" && echo "box       $ID's reservation is gone"; exit; fi
    $SSH $OPTS -n "$HOST" "cd && mkdir -p cbs/reserved && echo \$((\$(date +%s) + $MIN * 60)) $NOW > cbs/.$ID && mv cbs/.$ID cbs/reserved/$ID" &&
        echo "box       reserved for $ID: no new check but its own starts there for $MIN minutes, or until --release $ID${NOW:+, and those that run stop}"
    exit ;;
--status)   # GB8: one read-only ssh, the jobs as gate-box.sh's heavy() counts them (a serve of this HOME, none the child of another, and
    # the shell that is opening one); "since" is the serve's own start, so a gate or night waiting for the box's lock counts from then
    answers || { echo "box       no gate box answers ($BOXES): nothing to look at"; exit 1; }
    read -r -d '' THERE <<'EOS'
cd; W=serve; NOW=$(date +%s); echo "now $NOW $(date +%H:%M)"   # W: so that this look's own command line holds no serve's words
ps -eww -o pid=,ppid=,etimes=,args= 2> /dev/null | while read -r p q t a; do
    set -f; set -- $a   # (no globbing here) a serve is: the shell, the script, --serve, its job; or the shell that fetches and then execs one
    case "${2:-}:${3:-}" in *gate-box.sh:--$W) K=gate; shift 3 ;; *check-box.sh:--$W) K=check; shift 3 ;;
        *) case $a in *"exec sh \$T/tools/gate-box.sh --$W "*) K=open; set -- ${a#*"--$W "} ;; *) continue ;; esac ;; esac
    tr '\0' '\n' < "${CBS_PROC:-/proc}/$p/environ" 2> /dev/null | grep -q -x -F "HOME=$HOME" || continue
    echo "serve $K $p $q $t $(date -d "@$((NOW - t))" +%H:%M) $*"
done
for f in cbs/reserved/*; do [ -f "$f" ] && read -r E _ < "$f" && echo "reserved ${f##*/} $E"; done
true
EOS
    $SSH $OPTS -n "$HOST" "$THERE" 2> /dev/null | awk -v host="$HOST" -v slots="$SLOTS" '
        function sorted(a, n,  i, j, v) { for (i = 2; i <= n; i++) { v = a[i]; for (j = i - 1; j > 0 && a[j] > v; j--) a[j + 1] = a[j]; a[j + 1] = v } }
        function span(t,  m) { m = int(t / 60); return m >= 120 ? sprintf("%d h %d min", m / 60, m % 60) : m " min" }
        $1 == "now" { now = $2; at = $3 }
        $1 == "serve" { up[$3] = $4; kind[$3] = $2; job[$3] = $2 == "check" ? $7 : ($7 == "" ? "gate" : $7); who[$3] = $8; since[$3] = $6 " (" span($5) ")" }
        $1 == "reserved" && ($3 - now + 59) / 60 >= 1 { r = r (r == "" ? "" : ", ") $2 " (" int(($3 - now + 59) / 60) " min more)"; rn++ }
        END {
            if (now == "") { print "box       " host " gave no answer to the look"; exit 1 }
            print "box       " host " answers, " at " there"
            for (i in up) if (!(up[i] in up) && job[i] != "stop") {   # not a fork of a serve; a serve of this home alone is listed
                if (kind[i] == "check") { cw[++cn] = job[i]; cs[job[i]] = since[i]; continue }
                w = job[i] == "nightly" ? "night" : job[i] == "dry-run" ? "dry run" : job[i]
                if (who[i] != "") w = w " " who[i]
                if (kind[i] == "open") w = w " (opening)"   # the shell that fetches, before it execs the serve: heavy() counts it too
                hw[++hn] = w; hs[w] = since[i]
            }
            sorted(cw, cn); sorted(hw, hn)   # a fixed order, whatever awk walks in
            for (i = 1; i <= cn; i++) c = c (i > 1 ? ", " : "") cw[i] " since " cs[cw[i]]
            for (i = 1; i <= hn; i++) held = held (i > 1 ? ", " : "") hw[i]
            L = hn > 4 ? 3 : hn   # eight lines at most: the fourth place goes to "and N more" when there are five or more
            for (i = 1; i <= L; i++) print "box       " hw[i] " since " hs[hw[i]]
            if (hn > 4) print "box       and " hn - 3 " more there"
            if (hn == 0) print "box       no gate, dry run, night or ensemble runs or waits there"
            print "box       checks: " (cn == 0 ? "none" : cn " of " slots ": " c)
            print "box       reserved: " (rn == 0 ? "none" : r)
            why = held; if (rn > 0) why = why (why == "" ? "" : "; ") "reserved " r
            print "box       a new check starts there: " (why == "" && cn < slots ? "yes" : why == "" ? "no, " slots " checks run" : "no, " why)
        }'
    exit ;;
esac

room() {   # PCT, the laptop's committed share; true while it may take the run (a machine without PowerShell has no such rule)
    PCT=0; ! command -v powershell.exe > /dev/null || PCT=$(powershell.exe -NoProfile -NonInteractive -Command \
        'Get-CimInstance Win32_OperatingSystem | % { [int](100 * (1 - $_.FreeVirtualMemory / $_.TotalVirtualMemorySize)) }' 2> /dev/null | tr -cd 0-9)
    [ "${PCT:-100}" -lt "$ROOM" ]
}
admits() {   # true while the laptop takes a harness; else NO, why not (FB8's gate there timed out under builders' long runs)
    # gate.sh, from its first line, and the wrapper it starts: an argument of a process, so no shell whose words name one
    if LC_ALL=C grep -a -z -q -x -E '(.*/)?gate\.sh|.*/cbs-gate-[^/]*/ship\.sh' "${CBS_PROC:-/proc}"/[0-9]*/cmdline 2> /dev/null; then NO='a gate or dry run is on the laptop'
    elif room; then NO=
    else NO="the laptop is at ${PCT:-an unread }% committed (it takes one under $ROOM%)"; fi
    [ -z "$NO" ]
}
if [ "${1:-}" = --admit ]; then admits || { echo "$NO"; exit 1; }; exit 0; fi   # AllChecks asks before each harness it starts
case ${1:-} in -*) echo "check-box.sh: '$1' is no option of it (batch-check.sh passes harness names, never one): nothing was started"; usage; exit 2 ;; esac   # GB8

# --- the caller's half: batch-check.sh's, from the repository's root --------------------------------------------------
OUT=target/checks; T=$(mktemp -d) && [ -d "$T" ] || exit 1; PCT=
trap 'rm -rf "$T"' EXIT; trap 'exit 143' HUP INT TERM
TIMES=$HOME/.cbs-check-times.tsv   # the box's seconds of each harness, the last time it passed in a check there
here() { echo "box       $1; this check runs on the laptop${PCT:+ ($PCT% committed)}, one harness at a time"; exit 9; }
JAVA=   # what the caller's JVM options say beyond main's data files, which the box has its own copies of
for o in ${JDK_JAVA_OPTIONS:-}; do
    o=$(printf '%s' "$o" | tr -d "\"'")
    case $o in
        -Dcbs.earth=*/earth-2.bin|-Dcbs.world=*/world-[12].bin) ;;
        -D*[!A-Za-z0-9._,=-]*|[!-]*|-[!D]*) here "JDK_JAVA_OPTIONS holds $o, which the box does not take" ;;
        *) JAVA="$JAVA$o " ;;
    esac
done
# A run too short for the trip: every harness its names match has run there, and all of them take under SHORT.
matched() { ls src/main/java/ham/citybuildersim | sed -n 's/\.java$//; /Check$/p; /^LongPlaytest$/p' | grep -i -F "$(printf '%s\n' "$@")"; }
SECS=; [ "$#" = 0 ] || [ ! -f "$TIMES" ] || SECS=$(matched "$@" |
    awk 'FILENAME == ARGV[1] { s[$2] = $1; next } !($1 in s) { new = 1 } { t += s[$1] } END { if (!new) printf "%.0f", t }' "$TIMES" -)
if [ -n "$SECS" ] && [ "$SECS" -lt "$SHORT" ] && admits; then here "$SECS s on the box, too short for the trip (under $SHORT)"; fi
# The tree as it stands, as a commit on nobody's branch, and the objects of it that main has not.
BASE=$(git merge-base HEAD origin/main 2> /dev/null) || here "this checkout has no origin/main for the box to start from"
cp "$(git rev-parse --git-path index)" "$T/index"; GIT_INDEX_FILE=$T/index git add -A 2> /dev/null && TREE=$(GIT_INDEX_FILE=$T/index git write-tree) &&
    COMMIT=$(git -c user.name=check -c user.email=check@localhost commit-tree "$TREE" -p HEAD -m 'a check of the working tree') &&
    printf '%s\n^%s\n' "$COMMIT" "$BASE" | git pack-objects --revs --thin --stdout -q > "$T/pack" || exit 1
BRANCH=$(git branch --show-current); LABEL=$(printf '%s' "${BRANCH#batch/}" | tr -c 'A-Za-z0-9_-' -); LABEL=${LABEL:-check}
echo "$COMMIT $BASE ${BRANCH:-check}" > "$T/commit"; printf '%s\n' "$@" | sed '/^$/d' > "$T/names"; printf '%s\n' "$JAVA" > "$T/java"
printf '%s\n' "${CBS_GATE_NIGHTLY:-}" > "$T/nightly"; echo "$LABEL's check" > "$T/label"; cp "$OUT/known-reds.txt" "$T/known" || exit 1
mkdir "$T/tools" && cp "$HERE/check-box.sh" "$HERE/gate-box.sh" "$T/tools/" &&
    tar -C "$T" -czf "$T/run.tgz" commit names java nightly label known pack tools || exit 1
# There: a new folder of its own under cbs/runs, its pid this shell's, or nothing is unpacked.
R="cd ~/cbs && mkdir -p runs && P=\"\$PWD/runs/check-$LABEL.\" && D=\$(mktemp -d \"\${P}XXXXXX\") && case \${D#\"\$P\"} in ''|*[!A-Za-z0-9]*) false ;; esac &&
    [ -d \"\$D\" ] && [ ! -L \"\$D\" ] && [ -O \"\$D\" ] && [ -z \"\$(ls -A \"\$D\")\" ] && cd \"\$D\" && echo \$\$ > pid &&
    read -r N && head -c \$N | tar -xzf - && exec bash tools/check-box.sh --serve $LABEL; echo 'box       no folder for this check could be made there'"
beats() { while kill -0 $$ && { [ "$PPID" = 1 ] || kill -0 "$PPID"; }; do sleep 2; echo; done; }   # while this shell and batch-check.sh live
try() {   # one go: CODE when it ran there, its logs home; else WHY
    rm -f "$T/exit" "$T/full" "$OUT/times.tsv"; STARTED=$SECONDS
    { wc -c < "$T/run.tgz" | tr -d ' '; cat "$T/run.tgz"; beats; } 2> /dev/null | $SSH $OPTS "$HOST" "$R" 2>&1 | while IFS= read -r line; do
        case $line in
            "@@cbs-full "*) printf '%s\n' "${line#@@cbs-full }" > "$T/full" ;;
            "@@cbs-exit "*) CODE=${line#@@cbs-exit } ;;
            @@cbs-tar) ! tar -xzmf - -C "$OUT" || echo "$CODE" > "$T/exit" ;;
            *) printf '%s\n' "$line" ;;
        esac
    done
    CODE=$(cat "$T/exit" 2> /dev/null); WHY=$(cat "$T/full" 2> /dev/null)
    [ -z "$CODE" ] || return 0
    [ -n "$WHY" ] || { WHY="$HOST gave no verdict (a dropped connection stops the run there)"; LOST=$((LOST + 1)); }
    return 1
}
LOST=0; N=0
while :; do
    if ! answers; then
        WHY="no gate box answers ($BOXES)"   # Jerus, 2026-11-20: "notify me then run on laptop"; one mail an outage, not one a check
        ( set -C; : > "$HOME/.cbs-gate-box-down" ) 2> /dev/null && sh "$HERE/bus.sh" send jerus --kind info --urgent \
            --body "The gate box cannot be reached ($BOXES): builders' checks run on the laptop until it can." < /dev/null > /dev/null 2>&1
    elif rm -f "$HOME/.cbs-gate-box-down"; try; then
        [ ! -s "$OUT/times.tsv" ] || { touch "$TIMES"; awk -F '\t' '$3 == 0 && !($2 in k) { print; k[$2] = 1 }' "$OUT/times.tsv" "$TIMES" > "$TIMES.$$" && mv "$TIMES.$$" "$TIMES"; }
        echo "box       back in $((SECONDS - STARTED)) s; logs in $OUT"; exit "$CODE"
    fi
    if admits; then here "$WHY"; fi
    [ "$LOST" -lt 3 ] || { echo "box       $WHY, three times"; exit 1; }
    [ $((N % 20)) != 0 ] || echo "box       $WHY; $NO, so this check waits for either"
    N=$((N + 1)); sleep "${CBS_CHECK_POLL:-30}"
done
