#!/bin/sh
# tools/pick.sh against a throwaway git repository, with an optional source checkout.
# Exit status counts failed cases. No JVM.
# WHY (TM3, GR2) ET6 missed TimingCheck, and shared classes and fixture borrowers
# escaped the builder's selected checks. These fixtures hold all three picks.

SRC=$(cd "${1:-.}" && pwd) || exit 2
[ -f "$SRC/tools/pick.sh" ] || { echo "pick-selftest: no tools/pick.sh in $SRC"; exit 2; }
TA=$(mktemp -d 2>/dev/null) || { TA="${TMPDIR:-/tmp}/cbs-pick-selftest.$$"; mkdir -p "$TA" || exit 2; }
trap 'rm -rf "$TA"' EXIT
FAILS=0; N=0
ok() { N=$((N + 1)); if "$@" >/dev/null 2>&1; then echo "PASS  $LABEL"; else echo "FAIL  $LABEL (picked: $PICKED; $PERR)"; FAILS=$((FAILS + 1)); fi; }
J=src/main/java/ham/citybuildersim

cd "$TA" || exit 2
git init -q . && git config user.name selftest && git config user.email selftest@example.invalid
mkdir -p tools docs "$J"
cp "$SRC/tools/pick.sh" tools/
for h in AllChecks FooCheck BarCheck TimingCheck; do printf 'class %s { }\n' "$h" > "$J/$h.java"; done
printf 'class Widget { }\n' > "$J/Widget.java"
printf 'class Gadget { }\n' > "$J/Gadget.java"
printf '// FooCheck names Widget\nclass FooCheck { Widget w; }\n' > "$J/FooCheck.java"
printf 'class AllChecks { String[] H = { "FooCheck", "BarCheck", "TimingCheck", "NewCheck" }; }\n' > "$J/AllChecks.java"
cat > docs/harnesses.md <<'EOF'
# Harnesses

## Which harnesses read which class

| class | harnesses |
|---|---|
| [Widget](x) | FooCheck |
| [Gadget](x) | none |

## Next
EOF
git add -A && git commit -q -m base && git branch -q -M main
git update-ref refs/remotes/origin/main HEAD

pick() { PICKED=$(sh tools/pick.sh origin/main 2>"$TA/err"); PERR=$(head -2 "$TA/err" | tr '\n' '/'); }
reset() { git reset -q --hard origin/main && git clean -fdq; }

reset; echo "// changed" >> "$J/FooCheck.java"; pick
LABEL="a changed harness picks itself and TimingCheck"; ok test "$PICKED" = "FooCheck TimingCheck"

reset; printf 'class NewCheck { }\n' > "$J/NewCheck.java"; pick
LABEL="an added harness picks itself and TimingCheck"; ok test "$PICKED" = "NewCheck TimingCheck"

reset; echo "// changed" >> "$J/TimingCheck.java"; pick
LABEL="TimingCheck changed picks only itself"; ok test "$PICKED" = "TimingCheck"

reset; echo "// changed" >> "$J/FooCheck.java"; echo "// changed" >> "$J/BarCheck.java"; pick
LABEL="two changed harnesses pick both and TimingCheck once"; ok test "$PICKED" = "BarCheck FooCheck TimingCheck"

reset; git rm -q "$J/FooCheck.java"; printf 'class AllChecks { String[] H = { "BarCheck", "TimingCheck", "NewCheck" }; }\n' > "$J/AllChecks.java"; pick
LABEL="a deleted harness plus runner edit picks ALL"; ok test "$PICKED" = "ALL"

reset; echo "// changed" >> "$J/Widget.java"; pick
LABEL="a class a harness reads picks its readers, not TimingCheck"; ok test "$PICKED" = "FooCheck"

reset; echo "// changed" >> "$J/Gadget.java"; pick
LABEL="a class no harness reads picks nothing"; ok test "$PICKED" = "NONE"

reset; echo "# note" >> docs/harnesses.md; pick
LABEL="a document picks nothing"; ok test "$PICKED" = "NONE"

reset; echo "// changed" >> "$J/AllChecks.java"; pick
LABEL="AllChecks changed alone picks ALL"; ok test "$PICKED" = "ALL"

reset; echo "// changed" >> "$J/FooCheck.java"; git add -A; git commit -q -m "a harness"; PICKED=$(sh tools/pick.sh origin/main HEAD 2>"$TA/err"); PERR=$(head -2 "$TA/err" | tr '\n' '/')
LABEL="the same through a committed range (A B) picks itself and TimingCheck"; ok test "$PICKED" = "FooCheck TimingCheck"

reset; echo "// changed" >> "$J/Widget.java"; PICKED=$(CBS_PICK_FANOUT=0 sh tools/pick.sh origin/main 2>"$TA/err")
LABEL="a class over the fanout picks ALL"; ok test "$PICKED" = ALL
reset; echo "// BarCheck borrows FooCheck" >> "$J/BarCheck.java"; git add -A; git commit -q -m borrowers; git update-ref refs/remotes/origin/main HEAD
reset; echo "// changed" >> "$J/FooCheck.java"; pick
LABEL="a changed harness picks its fixture borrowers"; ok test "$PICKED" = "BarCheck FooCheck TimingCheck"
reset; echo "// changed" >> "$J/KnownReds.java"; pick
LABEL="the common verdict runner changed picks ALL"; ok test "$PICKED" = ALL
reset; echo "// changed" >> "$J/Timing.java"; pick
LABEL="Timing runner changed picks ALL"; ok test "$PICKED" = ALL
reset; git reset -q --hard HEAD~1; git update-ref refs/remotes/origin/main HEAD

reset
# HA1: this class is named only by a nightly harness; ALL cannot widen the tier.
printf 'class GlobeCheck { PlanetOnly p; }\n' > "$J/GlobeCheck.java"
printf 'class PlanetOnly { }\n' > "$J/PlanetOnly.java"
printf 'class AllChecks { String[] H = { "FooCheck", "BarCheck", "TimingCheck", "GlobeCheck" };\nstatic final List<String> NIGHTLY = List.of("GlobeCheck");\n}\n' > "$J/AllChecks.java"
sed '/## Next/i | [PlanetOnly](x) | GlobeCheck |' docs/harnesses.md > "$TA/index"; mv "$TA/index" docs/harnesses.md
git add -A; git commit -qm 'nightly fixture'; git update-ref refs/remotes/origin/main HEAD
echo '// changed' >> "$J/PlanetOnly.java"; pick
LABEL='a class only GlobeCheck names picks the nightly harness'; ok test "$PICKED" = GlobeCheck
PICKED=$(sh tools/pick.sh --nightly origin/main 2>"$TA/err")
LABEL='the direct nightly selection names GlobeCheck'; ok test "$PICKED" = GlobeCheck
PICKED=$(CBS_PICK_FANOUT=0 sh tools/pick.sh --nightly origin/main 2>"$TA/err")
LABEL='ALL from fanout never names a nightly harness'; ok test -z "$PICKED"
reset; echo '// changed' >> "$J/AllChecks.java"
PICKED=$(sh tools/pick.sh --nightly origin/main 2>"$TA/err")
LABEL='ALL from the runner never names a nightly harness'; ok test -z "$PICKED"
echo '// directly changed' >> "$J/PlanetOnly.java"
PICKED=$(sh tools/pick.sh --nightly origin/main 2>"$TA/err")
LABEL='a runner change cannot hide a direct nightly pick'; ok test "$PICKED" = GlobeCheck

# PKR1 (Jerus, 2026-12-11): the scope line; what leaves the simulation alone picks, the rest runs the whole suite.
reset; mkdir -p "$J/ui" src/main/resources/audio
for h in LongPlaytest PackagingCheck CreditsCheck; do printf 'class %s { }\n' "$h" > "$J/$h.java"; done
for c in ui/Panel ui/Statement Ledger; do printf 'class %s { }\n' "${c#ui/}" > "$J/$c.java"; done
printf 'import javafx.scene.media.AudioClip;\nclass Sound { }\n' > "$J/ui/Sound.java"
printf 'class GamePrefs { }\n' > "$J/GamePrefs.java"; printf 'class Ledger { /* GamePrefs */ String s = "GamePrefs"; }\n' > "$J/Ledger.java"
printf 'class GameVersion {\n    public static final String VERSION = "1.0.0";\n    static final int SAVE_FORMAT = 1;\n}\n' > "$J/GameVersion.java"
printf 'RIFF\n' > src/main/resources/audio/click.wav; printf '{}\n' > src/main/resources/buildings.json
printf '<project>\n  <dependencies>\n  </dependencies>\n  <files>\n    <file>a.txt</file>\n  </files>\n</project>\n' > pom.xml
printf 'class AllChecks { String[] H = { "FooCheck", "BarCheck", "TimingCheck", "GlobeCheck", "LongPlaytest", "PackagingCheck", "CreditsCheck" };\nstatic final List<String> NIGHTLY = List.of("GlobeCheck");\n}\n' > "$J/AllChecks.java"
awk '/^## Next/ { print "| [Panel](x) | FooCheck |\n| [Statement](x) | LongPlaytest, BarCheck |\n| [Sound](x) | BarCheck |\n| [GamePrefs](x) | BarCheck |\n| [Ledger](x) | FooCheck |\n| [GameVersion](x) | BarCheck |" } { print }' docs/harnesses.md > "$TA/index"; mv "$TA/index" docs/harnesses.md
git add -A; git commit -qm 'scope fixture'; git update-ref refs/remotes/origin/main HEAD
scoped() { grep -q "^scope  *$1" "$TA/err"; }
reset; echo '// a screen' >> "$J/ui/Panel.java"; pick
LABEL='a screen diff picks its readers and leaves the simulation alone'; ok sh -c "test '$PICKED' = FooCheck && grep -q '^scope  *leaves the simulation alone' '$TA/err'"
reset; echo 'RIFF2' >> src/main/resources/audio/click.wav; pick
LABEL='a sound diff leaves the simulation alone'; ok scoped 'leaves the simulation alone'
reset; echo '// the month' >> "$J/Ledger.java"; pick
LABEL='a model diff touches the simulation'; ok scoped 'simulation - Ledger.java'
reset; echo '{ }' >> src/main/resources/buildings.json; pick
LABEL='buildings.json touches the simulation'; ok scoped 'simulation - src/main/resources/buildings.json'
reset; echo '// a figure' >> "$J/ui/Statement.java"; pick
LABEL='in doubt it does: a ui/ class a month harness reads touches the simulation'; ok scoped 'simulation - ui/Statement.java (a month harness reads it)'
reset; echo '// a setting' >> "$J/GamePrefs.java"; pick
LABEL='a NOSIM class a model class names only in comments and strings leaves it alone'; ok sh -c "test '$PICKED' = BarCheck && grep -q '^scope  *leaves' '$TA/err'"
printf 'class Ledger { GamePrefs p; }\n' > "$J/Ledger.java"; git add -A; git commit -qm 'a model reads GamePrefs'; git update-ref refs/remotes/origin/main HEAD
reset; echo '// a setting' >> "$J/GamePrefs.java"; pick
LABEL='a NOSIM class a model class names in code touches the simulation'; ok scoped 'simulation - GamePrefs.java (named by Ledger.java)'
git reset -q --hard HEAD~1; git update-ref refs/remotes/origin/main HEAD
reset; sed -i 's/1\.0\.0/1.0.1/' "$J/GameVersion.java"; pick
LABEL="GameVersion's VERSION alone (a merge sets it) leaves it alone"; ok scoped 'leaves'
reset; sed -i 's/SAVE_FORMAT = 1/SAVE_FORMAT = 2/' "$J/GameVersion.java"; pick
LABEL='a save format touches the simulation'; ok scoped 'simulation - GameVersion.java'
reset; sed -i 's/List.of("GlobeCheck")/List.of("GlobeCheck", "BarCheck")/' "$J/AllChecks.java"; pick
LABEL='an AllChecks diff that only adds names picks the added'; ok sh -c "test '$PICKED' = BarCheck && grep -q '^scope  *leaves' '$TA/err'"
reset; printf 'class SoundCheck { }\n' > "$J/SoundCheck.java"; sed -i 's/"CreditsCheck" }/"CreditsCheck", "SoundCheck" }/' "$J/AllChecks.java"; pick
LABEL='registering a harness picks it, not ALL'; ok test "$PICKED" = "SoundCheck TimingCheck"
reset; sed -i 's/"BarCheck", //; s/List.of("GlobeCheck")/List.of("GlobeCheck", "BarCheck")/' "$J/AllChecks.java"; pick
LABEL='a harness name moved between the lists picks ALL'; ok test "$PICKED" = ALL
reset; sed -i 's#  </dependencies>#    <dependency>\n      <groupId>org.openjfx</groupId>\n      <artifactId>javafx-media</artifactId>\n    </dependency>\n  </dependencies>#; s#    <file>a.txt</file>#&\n    <file>b.txt</file>#' pom.xml; pick
LABEL='a pom.xml diff that only adds a dependency picks PackagingCheck, CreditsCheck and its users'; ok sh -c "test '$PICKED' = 'BarCheck CreditsCheck PackagingCheck' && grep -q '^scope  *leaves' '$TA/err'"
reset; sed -i 's#<project>#<project>\n  <version>2</version>#' pom.xml; pick
LABEL='any other pom.xml edit picks ALL'; ok test "$PICKED" = ALL

echo "pick-selftest: $((N - FAILS)) of $N passed"
exit "$FAILS"
