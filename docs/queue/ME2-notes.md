# ME2 notes: the manual's edition

Docs only, untagged. The publication handoff is pending; this is not yet a ship.
The edition follows `ME2.md` and folds in WG1-M. No model, save, harness, screen
or generated manual file has been edited by Codex.

## Source and scope

Started on `batch/ME2`, main `98a7b0ab5`, build 0.9.310. `git fetch origin` and
`git merge origin/main` reported up to date. The last manual commit is ME1's
`48ed06530`: Version 22, `1794279014-df0c`. No subsequent publication is present
in git. The input is `docs/manual.html`, copied to `target/ME2/manual-before.html`.
It is 1,189,494 bytes, UTF-8 LF, SHA256
`4c9e70845d42ea4a36b718bdb2140d59c7d73b1e2ad315704262eeb95d22aca7`.
Removing only ManualToMarkdown's standalone wrapper gives ME1's recorded
1,189,331-byte published page, SHA256
`f9a4e6b699f0c962f26c6a504eb9a04815a608ef8dc473bc44162ea547e6a8ae`.

The input was outlined and selected excerpts read, never opened whole. Its
26 sections, contents and separators are ordered, all 406 internal links
resolve, and its tags balance. The full pending-text inventory and today's
source evidence are being assembled in `ME2/audit.md`; the final table belongs
below before readiness.

## Method and calls

- ★ Preserve ME1's historical masthead and first footer lines. Updating their
  version would claim the whole old manual had been checked. ME2's footer will
  name this edition's date, source build and exactly the texts checked.
- ★ Reconstruct ME1's anchored method. Its notes describe a script and six
  fragments, but neither is in its commits (`206d7e55d` and `48ed06530`), nor
  among tracked files. ME2 commits its script, fragments and checked outputs.
- ★ Reject a different input hash. Claude must wrap the live pull with
  ManualToMarkdown first and compare it with the recorded input. A live change
  requires review rather than a patch that guesses where to land.
- `ME2/edit.py` changes a scratch copy only. It checks each replacement anchor
  and section anchor occurs exactly once, inserts fragments, validates links,
  section/contents/separator order, tag balance and the original character set,
  and emits both wrapped and publication forms with byte counts and SHA256s.
- The manual discrepancy is a document fixture: the old page against today's
  source, not a played-city finding. No model months or monetary trajectory
  applies. The source audit records the actual methods and surviving figures.
- Delegated the notes/source audit to one foreground helper as contract §4
  requires. The installed `cbs-bus` has no `start` command, so the available
  collaboration helper is used; decisions, review and commits stay here.

## Checks and publication

`./batch-check.sh --fast` was started under 51.38% committed memory (PID 20164),
with the required Earth/world data properties. Compile passed; remaining
results will be recorded when it ends. No box run, dry run or ensemble is owed
by this docs-only brief. No save slot has been read or written.

The source page's baseline structure passed the script's validator. The
edition's output, negative controls, byte-for-byte rebuild and Claude's publish
compare will be recorded here before final readiness. Claude alone publishes
and pulls `docs/manual.html` and `docs/manual.md` using ManualToMarkdown's two
commands, `--wrap` first. No browser or Computer Use is part of ME2.

## For the manual

This batch is the edition itself. Its footer is its scope record; it leaves no
additional player text for a later edition.
