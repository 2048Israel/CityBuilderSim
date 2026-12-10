# ME2: the manual's edition (Jerus's request, 2026-12-09)

Jerus, 2026-12-09 ~22:55 by phone, asked whether WG1-M (the manual's section 2, owed since 0.9.83) should wait for an edition: "Manual have codex do it upon reset or now if you think usage wont be hit by reset". So this is an edition he asked for (docs/orchestrator.md: "A manual edition only at a milestone or Jerus's request"), drafted on Codex from its weekly reset.

## The member folded in

- **WG1-M**: the manual's section 2 (0.9.83): the wage formula on the going rate, and the paragraph's "the minimum wage is the base" made a real minimum with its tie. The text is in WG1's notes §6 (docs/queue/WG1-notes.md).

## What it does

1. **The texts owed.** Every batch since ME1 (0.9.85, 2026-11-09) whose notes carry a "For the manual" section (docs/queue/*-notes.md), plus WG1-M. List each with its version and whether the page still says the old thing. Read the page's own words against the code's (tools.Where, docs/dials.md), never the notes alone; check reality first. A text that no longer holds on 0.9.309 is dropped, with the reason.
2. **The fragments and one script**, as ME1 did (docs/queue/ME1-notes.md §3):
   - the live page pulled to a file, never read whole into a session;
   - outlined with grep;
   - edited by one script that inserts or replaces fragments at anchors each found exactly once;
   - the result checked: no dead link; sections, contents and separators in order; the added tags balanced; no character the page did not use before.
   - The masthead and footer follow ME1's call ★: say exactly what this edition checked.
3. **The publish is Claude's, not Codex's.** The page is the published claude.ai artifact "CityBuilderSim" (https://claude.ai/artifact/BkBAN1RDiQTpCj79WPbpCp). Only Claude's Artifact tool republishes it, and only from a session that has read every line of the live version. So the builder stops at a ready script and its checked output, and mails the orchestrator. The orchestrator starts a Claude step that reads the live page, rebuilds it from the script, compares the result byte for byte, and publishes in place to the same URL (no second artifact). Never Computer Use, never a browser.
4. **The pull.** `docs/manual.html` and `docs/manual.md` come from the published version, by `tools.ManualToMarkdown`'s two lines (`--wrap` first), committed with the notes.

Docs only: no model change, no ensemble, untagged. The notes record the page's versions before and after, and its size.
