#!/bin/sh
# The first word of a call to tools/gate.sh or tools/gate-box.sh, checked before anything is opened here or on the gate box
# (GB8). Sourced by both, HERE set: gate_first NAME WORDS... returns for a word they take and ends the call for any other.
#   a batch id   the form of tools/batch-id.sh, and a branch batch/ID on origin or a docs/queue/ID-ship.md of that name
#   --stop       a run's end, which each of them checks for itself;  --help, -h  the usage
# WHY (GB8, 2026-11-30): gate-box.sh took any word it did not know for a batch's id, so `--help`, `status` and `--status`
# each opened a run on the box (cbs-gate---help-..., cbs-gate-status-...: four in one day, by four sessions looking at the
# box). The run dies at once, but while it opens it is a "gate" that stops a check and pauses an ensemble (--heavy).
gate_usage() {   # NAME: the usage, three lines
    case $1 in
        gate-box.sh) echo 'usage: sh tools/gate-box.sh ID [ship.sh options] | --stop RUN | --nightly | --ensemble LABEL   (as gate.sh, on the gate box)' ;;
        *)           echo 'usage: sh tools/gate.sh ID [ship.sh options] | --stop RUN_DIRECTORY' ;;
    esac
    echo '       ID is a batch: its branch batch/ID is on origin, or docs/queue/ID-ship.md is here; any other first word is refused'
    echo 'a look at the box that opens nothing: bash tools/check-box.sh --status   (what runs there, since when, what is reserved)'
}
gate_known() {   # ID: true when it names a batch. A word is judged by names, exactly: a loose ref or a file matches in any case on NTFS
    case $1 in ''|-*|*[!A-Za-z0-9_-]*) return 1 ;; esac   # no id starts with a dash (--status, -x)
    GI_M=${CBS_GATE_MAIN:-$(dirname "$(cd "$HERE/.." && git rev-parse --path-format=absolute --git-common-dir 2> /dev/null)")}
    for GI_D in "$HERE/.." "$GI_M"; do ls -A "$GI_D/docs/queue" 2> /dev/null | grep -q -x -F -- "$1-ship.md" && return 0; done
    git -C "$GI_M" for-each-ref --format='%(refname)' "refs/remotes/origin/batch/$1" "refs/heads/batch/$1" 2> /dev/null |
        grep -q -x -F -e "refs/remotes/origin/batch/$1" -e "refs/heads/batch/$1" && return 0   # worktrees share these: a batch built here has its own
    git -C "$GI_M" ls-remote --exit-code origin "refs/heads/batch/$1" > /dev/null 2>&1   # one pushed elsewhere, not fetched; no answer is no
}
gate_first() {   # NAME WORDS...
    GI_N=$1; shift
    case ${1:-} in
        -h|--help) gate_usage "$GI_N"; exit 0 ;;
        --stop) return 0 ;;
        '') gate_usage "$GI_N"; exit 2 ;;
    esac
    gate_known "$1" && return 0
    echo "$GI_N: '$1' is no batch (no branch batch/$1 here, no docs/queue/$1-ship.md, and origin has none or GitHub does not answer: git fetch first): nothing was opened"
    gate_usage "$GI_N"; exit 2
}
