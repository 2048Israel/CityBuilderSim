#!/bin/sh
# WHY (DM1): worktree checks must name the same Earth and world files as the gate.
cbs_check_data() {
    cbs_data_main=${1:-$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)")}
    cbs_data_report=
    cbs_world=$(sed -n 's/.*DATA_FILE = "data\/\(world-[0-9][0-9]*\)\.bin";.*/\1/p' src/main/java/ham/citybuildersim/WorldData.java 2>/dev/null) || cbs_world=
    [ -n "$cbs_world" ] && [ "$(printf '%s\n' "$cbs_world" | wc -l)" = 1 ] || {
        echo 'data      cannot read DATA_FILE from src/main/java/ham/citybuildersim/WorldData.java (run from the checkout root)' >&2; return 1;
    }
    for cbs_data_pair in earth-2:cbs.earth "$cbs_world:cbs.world"; do
        cbs_data_inherited=
        # WD1: a gate inherits main's default before merging; keep custom fixtures, replace only an older default.
        case "$cbs_data_pair" in world-*:*)
            cbs_data_inherited=$(printf '%s' "${JDK_JAVA_OPTIONS:-}" | sed -nE "s@.*-Dcbs.world=[\"']?([^\"']*/data/world-[0-9]+\.bin)[\"']?.*@\1@p")
            JDK_JAVA_OPTIONS=$(printf '%s' "${JDK_JAVA_OPTIONS:-}" | sed -E "s@\"-Dcbs.world=[^\"]*/data/world-[0-9]+\.bin\"|'-Dcbs.world=[^']*/data/world-[0-9]+\.bin'|-Dcbs.world=(\"[^\"]*/data/world-[0-9]+\.bin\"|'[^']*/data/world-[0-9]+\.bin'|[^ \"']*/data/world-[0-9]+\.bin)@@g")
            ;; esac
        case "$(printf ' %s' "${JDK_JAVA_OPTIONS:-}" | tr '\t\r\n' '   ')" in *" -D${cbs_data_pair#*:}="*|*" \"-D${cbs_data_pair#*:}="*|*" '-D${cbs_data_pair#*:}="*) cbs_data_report="$cbs_data_report ${cbs_data_pair#*:} already set;"; continue ;; esac
        cbs_data_file="$(pwd)/data/${cbs_data_pair%%:*}.bin"
        [ -f "$cbs_data_file" ] || cbs_data_file="$cbs_data_main/data/${cbs_data_pair%%:*}.bin"
        # A box clone borrows the persistent cache. Verify it here instead of downloading into the clone again.
        case "$cbs_data_inherited" in */data/"$cbs_world.bin") cbs_data_file=$cbs_data_inherited ;; esac
        cbs_hash="tools/world/$cbs_world.sha256"
        if [ "$cbs_data_pair" = "$cbs_world:cbs.world" ] && { [ ! -f "$cbs_data_file" ] || [ ! -f "$cbs_hash" ] || [ "$(sha256sum "$cbs_data_file" | cut -d' ' -f1)" != "$(cut -d' ' -f1 "$cbs_hash")" ]; }; then
            cbs_part="$cbs_data_file.$$.download"
            mkdir -p "$(dirname "$cbs_data_file")"
            if [ -f "$cbs_hash" ] && curl -fsSL --connect-timeout 15 --max-time 180 --retry 2 "https://github.com/2048Israel/CityBuilderSim/releases/download/$cbs_world/$cbs_world.bin" -o "$cbs_part" &&
                [ "$(sha256sum "$cbs_part" | cut -d' ' -f1)" = "$(cut -d' ' -f1 "$cbs_hash")" ] && mv "$cbs_part" "$cbs_data_file"; then :; else rm -f "$cbs_part"; echo "data      cannot fetch verified $cbs_world" >&2; return 1; fi
        fi
        [ -f "$cbs_data_file" ] || { cbs_data_report="$cbs_data_report ${cbs_data_pair#*:} not found;"; continue; }
        case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) cbs_data_file=$(cygpath -m "$cbs_data_file") ;; esac
        JDK_JAVA_OPTIONS="${JDK_JAVA_OPTIONS:+$JDK_JAVA_OPTIONS }-D${cbs_data_pair#*:}=\"$cbs_data_file\""
        cbs_data_report="$cbs_data_report ${cbs_data_pair#*:}=\"$cbs_data_file\" named;"
    done
    export JDK_JAVA_OPTIONS
    echo "data     $cbs_data_report"
}
