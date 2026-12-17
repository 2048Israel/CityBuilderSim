#!/bin/sh
# Native capture is stubbed by complete tiny pairs; policy tests start no JVM.
set -u
HELPER=$(cd "$(dirname "$0")" && pwd)/save-fixtures.sh
BASE=$(cd "${TEMP:-/tmp}" && pwd -P)
TEST=$(mktemp -d "$BASE/cbs-save-policy-XXXXXXXX") || exit 1
TEST=$(cd "$TEST" && pwd -P)
cleanup() { case "$TEST" in "$BASE"/cbs-save-policy-*) rm -rf -- "$TEST" ;; *) exit 1 ;; esac; }
trap cleanup EXIT HUP INT TERM
GV=src/main/java/ham/citybuildersim/GameVersion.java
ROOT=src/main/resources/save-fixtures
RECORD=docs/steam/distributed-demo.tsv
mkdir -p "$TEST/$(dirname "$GV")"
printf 'public static final int SAVE_FORMAT = 68;\npublic static final int OLDEST_LOADABLE_FORMAT = 68;\npublic static final int LAUNCH_SAVE_FORMAT = 0;\n' > "$TEST/$GV"
git -C "$TEST" init -q
git -C "$TEST" config user.name selftest
git -C "$TEST" config user.email selftest@example.invalid
git -C "$TEST" config core.autocrlf false
commit() { git -C "$TEST" add -A; git -C "$TEST" diff --cached --quiet || git -C "$TEST" commit -q -m fixture; }
setfield() { sed -i "s/\(int $1 = \)[0-9]*;/\1$2;/" "$TEST/$GV"; }
pair() { mkdir -p "$TEST/$ROOT/$1"; for name in manifest.json young-save.json.gz young-history.json.gz grown-save.json.gz grown-history.json.gz; do echo native > "$TEST/$ROOT/$1/$name"; done; }
run() { (cd "$TEST" && sh "$HELPER" "$@" HEAD) > "$TEST/result" 2>&1; RC=$?; }
stop() { [ "$RC" = 1 ] && grep -q -F "$1" "$TEST/result"; }
PASS=0; FAIL=0
check() { label=$1; shift; if "$@"; then PASS=$((PASS + 1)); echo "save policy: $label OK"; else FAIL=$((FAIL + 1)); echo "save policy: $label FAIL"; fi; }
pair 68; commit
DEMO_BUILD=$(git -C "$TEST" rev-parse HEAD)
run
check 'ordinary publication retains native cities without declaring a distributed demo' sh -c "[ $RC = 0 ] && [ ! -e '$TEST/$ROOT/demo-format' ] && [ ! -e '$TEST/$RECORD' ]"
commit
setfield LAUNCH_SAVE_FORMAT 68; run --policy
check 'launch requires explicit distribution evidence' stop 'distributed demo record'
git -C "$TEST" reset -q --hard HEAD
mkdir -p "$TEST/$(dirname "$RECORD")"
printf 'format\t68\nbuild\t%s\nartifact-sha256\t%s\n' "$DEMO_BUILD" aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa > "$TEST/$RECORD"
commit
RECORDED=$(git -C "$TEST" hash-object "$RECORD")
setfield SAVE_FORMAT 69; run --policy
check 'untagged policy does not capture a new format' sh -c "[ $RC = 0 ] && [ ! -e '$TEST/$ROOT/69' ]"
setfield OLDEST_LOADABLE_FORMAT 69; pair 69; run
check 'a later default release leaves actual distribution evidence unchanged' sh -c "[ $RC = 0 ] && [ \"\$(git -C '$TEST' hash-object '$RECORD')\" = '$RECORDED' ]"
commit
DEFAULT=$(git -C "$TEST" rev-parse HEAD)
setfield LAUNCH_SAVE_FORMAT 69; run --policy
check 'launch cannot substitute the newer default for the distributed demo' stop 'launch must carry the distributed free demo format'
setfield LAUNCH_SAVE_FORMAT 68; setfield OLDEST_LOADABLE_FORMAT 68; run --policy
check 'launch carries the actual older demo despite a newer default' test "$RC" = 0
commit
PINNED=$(git -C "$TEST" rev-parse HEAD)
setfield LAUNCH_SAVE_FORMAT 69; run --policy
check 'a pinned launch floor never moves' stop 'the launch floor cannot change'
git -C "$TEST" reset -q --hard "$PINNED"
setfield OLDEST_LOADABLE_FORMAT 69; run --policy
check 'oldest loadable stays at the pinned floor' stop 'oldest loadable must equal the pinned launch floor'
git -C "$TEST" reset -q --hard "$DEFAULT"
sed -i 's/^artifact-sha256.*/artifact-sha256\tbroken/' "$TEST/$RECORD"; commit
setfield LAUNCH_SAVE_FORMAT 68; setfield OLDEST_LOADABLE_FORMAT 68; run --policy
check 'distribution evidence needs a complete artifact checksum' stop 'distributed demo record'
git -C "$TEST" reset -q --hard "$DEFAULT"
sed -i 's/^format.*/format\t69/' "$TEST/$RECORD"; commit
setfield LAUNCH_SAVE_FORMAT 69; run --policy
check 'distribution format agrees with its exact producing build' stop 'distributed demo record'
git -C "$TEST" reset -q --hard "$DEFAULT"
TREE=$(git -C "$TEST" rev-parse "$DEMO_BUILD^{tree}")
sed -i "s/^build.*/build\t$TREE/" "$TEST/$RECORD"; commit
setfield LAUNCH_SAVE_FORMAT 68; setfield OLDEST_LOADABLE_FORMAT 68; run --policy
check 'the producing build is a commit rather than a resolvable tree' stop 'distributed demo record'
git -C "$TEST" reset -q --hard "$DEFAULT"
for change in modify delete rename; do
    file="$TEST/$ROOT/68/young-save.json.gz"
    case "$change" in modify) echo changed >> "$file" ;; delete) rm "$file" ;; rename) mv "$file" "$file.moved" ;; esac
    run --policy
    check "historical fixtures reject $change" stop 'historical fixtures cannot change'
    git -C "$TEST" reset -q --hard "$DEFAULT"; rm -f "$file.moved"
done
echo "save policy: $PASS/$((PASS + FAIL)) passed"
[ "$FAIL" = 0 ]
