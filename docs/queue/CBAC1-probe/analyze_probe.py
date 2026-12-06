"""Read-only analysis of the completed authorized local2 seed0 export; stdlib only.

Usage: python analyze_probe.py RUN_DIRECTORY OUTPUT_JSON
Refuses a growing/unfinished export. Outputs rates as fractions, counts as integers.
All model/fixture/CSV inputs remain unchanged. No population inference is made.
"""
import argparse
import csv
import hashlib
import json
import math
import os
from pathlib import Path
import re
import statistics
import sys

DONE = re.compile(r"^DONE AUTO2 seed\s+0 months\s+2400 of\s+2400\b.*$", re.MULTILINE)
START, END = 240, 2400
DEFAULT_TARGET, CEILING, FLOOR, LABOUR_BAND = .02, .06, .02, .002


def number(value):
    if value is None or value.strip() == "":
        return None
    result = float(value)
    return result if math.isfinite(result) else None


def avg(values):
    values = [v for v in values if v is not None]
    return statistics.mean(values) if values else None


def labour_split(rows):
    tight = sum(r["ugap"] is not None and r["ugap"] > LABOUR_BAND for r in rows)
    inband = sum(r["ugap"] is not None and abs(r["ugap"]) <= LABOUR_BAND for r in rows)
    slack = sum(r["ugap"] is not None and r["ugap"] < -LABOUR_BAND for r in rows)
    missing = len(rows) - tight - inband - slack
    return {"tight": tight, "inband": inband, "slack": slack, "missing": missing}


def longest(rows, predicate):
    best, active, start, last, best_start, best_end = 0, 0, None, None, None, None
    for row in rows:
        month = row["month"]
        if predicate(row):
            if last is None or month != last + 1 or active == 0:
                start, active = month, 0
            active += 1
            if active > best:
                best, best_start, best_end = active, start, month
        else:
            active = 0
        last = month
    return {"months": best, "first": best_start, "last": best_end}


def integrity(rows):
    audit_false = [r["month"] for r in rows if r["audit_ok"] == 0]
    audit_missing = [r["month"] for r in rows if r["audit_ok"] is None]
    invalid_audit = [r["month"] for r in rows if r["audit_ok"] not in (None, 0, 1)]
    return {
        "audit_ok_false_count": len(audit_false), "audit_ok_false_months": audit_false,
        "audit_unread_count": len(audit_missing), "audit_unread_months": audit_missing,
        "audit_invalid_count": len(invalid_audit),
        "findings_new_sum": sum(r["findings_new"] or 0 for r in rows),
        "months_with_new_findings": sum((r["findings_new"] or 0) > 0 for r in rows),
        "findings_distinct_max": max((r["findings_distinct"] or 0 for r in rows), default=0),
        "finding_labels": sorted({r["finding"] for r in rows if r["finding"]}),
    }


def main():
    args = argparse.ArgumentParser()
    args.add_argument("run", type=Path)
    args.add_argument("output", type=Path)
    parsed = args.parse_args()
    run = parsed.run.resolve()
    if run.name != "cbac1-final53af-local2":
        raise ValueError("Only the authorized fresh local2 export is in scope")
    markers = []
    for relative in ("progress.txt", "logs/AUTO2-0.log"):
        path = run / relative
        if path.exists():
            found = DONE.search(path.read_text(encoding="utf-8-sig", errors="replace"))
            if found:
                markers.append({"path": str(path), "line": found.group()})
    if not markers:
        print("PENDING: no DONE AUTO2 seed 0 months 2400 of 2400 marker; no final CSV metrics read")
        return 3
    csv_path = run / "AUTO2-0.csv"
    stat_before = csv_path.stat()
    raw = csv_path.read_bytes()
    numeric = ["neutral", "ugap", "utrend", "core", "infl_yoy", "index", "target", "policy_rate",
               "audit_ok", "audit_residual", "findings_new", "findings_distinct"]
    with csv_path.open(newline="", encoding="utf-8-sig") as stream:
        reader = csv.DictReader(stream)
        columns = reader.fieldnames
        required = set(numeric + ["month", "finding"])
        if not required.issubset(columns or []):
            raise ValueError("Missing CSV columns: " + repr(required - set(columns or [])))
        rows = []
        for row in reader:
            month = number(row["month"])
            if month is None or month != int(month):
                raise ValueError("Malformed month row: " + repr(row))
            prepared = {key: number(row[key]) for key in numeric}
            prepared.update(month=int(month), finding=row["finding"].strip())
            rows.append(prepared)
    stat_after = csv_path.stat()
    if (stat_before.st_size, stat_before.st_mtime_ns) != (stat_after.st_size, stat_after.st_mtime_ns):
        raise ValueError("Completed CSV changed while reading")
    months = [r["month"] for r in rows]
    if months != sorted(set(months)):
        raise ValueError("Duplicate or out-of-order months; never silently deduplicate")
    window = [r for r in rows if START <= r["month"] <= END]
    if [r["month"] for r in window] != list(range(START, END + 1)):
        raise ValueError("Requested inclusive2161-row window is incomplete")
    for column in ("neutral", "ugap", "infl_yoy", "index", "target", "policy_rate"):
        if any(r[column] is None for r in window):
            raise ValueError("Unread value in final analysis window: " + column)
    ceilings = [r for r in window if r["neutral"] == CEILING]
    nonfloor = [r for r in window if r["policy_rate"] > 0]
    moves = {"up": 0, "down": 0, "hold": 0}
    first_delta = None
    for i, row in enumerate(rows):
        if START <= row["month"] <= END:
            if i == 0 or rows[i-1]["month"] != row["month"] - 1:
                raise ValueError("Missing preceding full-data row for recorded neutral delta")
            previous = rows[i-1]
            if previous["neutral"] is None or row["neutral"] is None:
                raise ValueError("Unread recorded neutral for delta")
            verdict = "up" if row["neutral"] > previous["neutral"] else "down" if row["neutral"] < previous["neutral"] else "hold"
            moves[verdict] += 1
            if first_delta is None:
                first_delta = {"previous_month": previous["month"], "previous_neutral": previous["neutral"],
                               "month": row["month"], "neutral": row["neutral"], "recorded_change": verdict}
    if sum(moves.values()) != len(window):
        raise ValueError("Recorded neutral-change counts do not reconcile with window")
    endpoint_a, endpoint_b = window[0]["index"], window[-1]["index"]
    if min(endpoint_a, endpoint_b) <= 0:
        raise ValueError("Non-positive index for A1 CAGR")
    cagr = (endpoint_b / endpoint_a) ** (12.0 / (END - START)) - 1
    eras = []
    for first, last in ((240,719),(720,1199),(1200,1679),(1680,2159),(2160,2400)):
        era = [r for r in window if first <= r["month"] <= last]
        era_ceilings = [r for r in era if r["neutral"] == CEILING]
        eras.append({
            "first": first, "last": last, "n": len(era),
            "mean_real_neutral_default_target": avg(r["neutral"] - DEFAULT_TARGET for r in era),
            "ceiling_count": len(era_ceilings), "headline_yoy_mean": avg(r["infl_yoy"] for r in era),
            "labour_split_all_era_rows": labour_split(era),
            "ceiling_labour_split": labour_split(era_ceilings),
        })
    score_path = run / "summary.json"
    actual_score = None
    if score_path.exists():
        score = json.loads(score_path.read_text(encoding="utf-8-sig"))
        actual_score = {"path": str(score_path),
                        "hard": {key: score.get("criteria", {}).get(key) for key in ("AUTO2/M1", "AUTO2/F1")},
                        "A1": score.get("criteria", {}).get("AUTO2/A1")}
    baseline_path = run.parents[3] / "docs/ensemble/0.9.284.md"
    baseline = None
    if baseline_path.exists():
        baseline_lines = baseline_path.read_text(encoding="utf-8-sig").splitlines()
        baseline = {"path": str(baseline_path),
                    "A1_row": next((line for line in baseline_lines if line.startswith("| AUTO2 | A1 |")), None),
                    "mean_yoy_row": next((line for line in baseline_lines if line.startswith("| AUTO2 | info |") and "mean yoy reading" in line), None)}
    result = {
        "schema": "CBAC1 seed0 final probe read-only analysis v1", "analysis_pid": os.getpid(),
        "run": str(run), "csv": str(csv_path), "csv_sha256": hashlib.sha256(raw).hexdigest(),
        "csv_bytes": len(raw), "done_markers": markers,
        "run_snapshot": (run / "snapshot.txt").read_text(encoding="utf-8-sig") if (run / "snapshot.txt").exists() else None,
        "published_main_baseline": baseline,
        "full_rows": len(rows), "first_month": min(months), "last_month": max(months),
        "unique_months": len(set(months)), "missing_between_first_last": sorted(set(range(min(months),max(months)+1))-set(months)),
        "full_integrity": integrity(rows),
        "window": {"first": START, "last": END, "n": len(window), "elapsed_months_for_cagr": END-START,
                   "integrity": integrity(window),
                   "neutral_median_nominal": statistics.median(r["neutral"] for r in window),
                   "recorded_neutral_estimate_changes": {**moves, "first_delta": first_delta,
                       "basis": "Exact comparisons of consecutive full-data exported values; holds include binding bounds; not reconstructed gate eligibility."},
                   "neutral_median_real_default_target": statistics.median(r["neutral"] - DEFAULT_TARGET for r in window),
                   "neutral_ceiling_count": len(ceilings), "ceiling_labour_split": labour_split(ceilings),
                   "neutral_floor_count": sum(r["neutral"] == FLOOR for r in window),
                   "longest_ceiling_streak": longest(window, lambda r: r["neutral"] == CEILING),
                   "index_at_240": endpoint_a, "index_at_2400": endpoint_b,
                   "a1_endpoint_index_cagr": cagr,
                   "single_seed_cagr_within_A1_band": abs(cagr - .02) <= .01,
                   "headline_yoy_arithmetic_mean": avg(r["infl_yoy"] for r in window),
                   "headline_yoy_mean_outside_policy_zero_floor": avg(r["infl_yoy"] for r in nonfloor),
                   "outside_policy_zero_n": len(nonfloor), "policy_zero_count": len(window)-len(nonfloor),
                   "headline_gt_target_plus_one_point_strict_count": sum(r["infl_yoy"] > r["target"] + .01 for r in window),
                   "longest_headline_gt_ten_percent": longest(window, lambda r: r["infl_yoy"] > .10),
                   "labour_split_all_window_rows": labour_split(window)},
        "full_longest_headline_gt_ten_percent": longest(rows, lambda r: r["infl_yoy"] is not None and r["infl_yoy"] > .10),
        "eras": eras, "actual_summary_score": actual_score,
        "definitions": {
            "rates": "Fractions; multiply100 for percent. Default-target neutral real=nominal-.02.",
            "ceiling_floor": "Exact exported neutral==.06/.02; longest streak requires adjacent months.",
            "labour_split": "tight ugap>.002; inband abs(ugap)<=.002; slack ugap<-.002; era split is all era rows.",
            "nonfloor": "Arithmetic headline YOY average on rows with policy_rate>0; policy_zero counts <=0.",
            "A1": "Same endpoint index CAGR as score.py ann(240,2400); no arithmetic YOY substitution.",
            "limits": "One authorized seed, not the80-run ensemble; cannot satisfy A1's12-seed count. No population comparison."}}
    if len(ceilings) != sum(result["window"]["ceiling_labour_split"][x] for x in ("tight","inband","slack")):
        raise ValueError("Ceiling labour split does not reconcile")
    parsed.output.parent.mkdir(parents=True, exist_ok=True)
    parsed.output.write_text(json.dumps(result, indent=2, allow_nan=False)+"\n", encoding="utf-8")
    print(json.dumps(result, indent=2, allow_nan=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
