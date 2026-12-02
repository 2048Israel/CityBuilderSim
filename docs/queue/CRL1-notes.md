# CRL1 - the Credits page names Lucide: notes

Batch CRL1, built by a headless Opus session from the orchestrator's brief (the queue's row and
`docs/queue/UX6-notes.md` section 8), on `batch/CRL1` cut from main at 126953b8a (0.9.230, UX6). Every call
this batch took without Jerus is marked ★. No model class: no figure can move, no ensemble.

## 1. What was found

**The licence.** `https://raw.githubusercontent.com/lucide-icons/lucide/1.84.0/LICENSE` (fetched 2026-11-30):
the ISC License, "Copyright (c) 2026 Lucide Icons and Contributors", then the list of the outlines it has from
Feather under the MIT License, "Copyright (c) 2013-present Cole Bemis". SHA-256 b495047b...329c57; the main
branch's LICENSE and the one inside the npm package lucide-static 1.84.0 are the same bytes. Both licences ask
that their copyright line and permission notice be in every copy.

**Which version's outlines `Icons` carries.** Every constant of `ui/Icons.java` (198, the sizes UX6 makes by
`placed` left out) was measured against the SVGs of nineteen releases of lucide-static (0.263.0 to 1.84.0, from
npm) and feather-icons 4.29.2, by the geometry drawn, not by the string (the concatenated subpaths and the circles
written as arcs never match as text). 89 match one to within a quarter of a unit all along both outlines. Of the 109
that match none, BANK is an adaptation of Lucide's, its "landmark" with the base changed (REV-CRL1's P1: an earlier
line here counted it among the drawings), and 108 are drawn here.

- UX6's 58: all in 1.84.0, which is the release UX6 fetched (its scratch folder's package record says 1.84.0).
  Three of them are in no release before 1.50 (leaf, bridge) or 1.67 (barrel).
  ANCHOR, APPLE, ARMCHAIR, ATOM, AXE, BACKPACK, BAG, BARREL, BASKET, BED, BOOKS, BOTTLE, BRICKS, BRIDGE, BRIEFCASE,
  CABLE, COLUMNS, COMPASS, CONTAINER, CROISSANT, CUBE, CUP, DAM, FILES, FLASK_ROUND, FUEL_PUMP, GAVEL, HAM, HAMMER,
  HEADSET, HEART_PULSE, HOSPITAL, HOUSE_HEART, LEAF, LOCOMOTIVE, METRO, MICROSCOPE, PICKAXE, POWER_POLE, RECYCLE,
  SCALES, SCHOOLHOUSE, SCROLL, SHEETS, SHIRT, SOLAR_PANEL, STETHOSCOPE, STONE, TEST_TUBES, TRACK, TRACTOR, TRAM, TREE,
  TURBINE, VAN, WAREHOUSE, WHEELCHAIR, WRENCH.
- The 31 before UX6: 29 are in 1.84.0 unchanged; INFRASTRUCTURE is "route" as 0.292 to 1.67 drew it and TROPHY
  "trophy" as it was drawn to 1.18. Both are the same project's under the same licence.
  BACK, BANKNOTE, BUILD, BUS, CLOSE, DICE, EXCHANGE, EXPAND, FINANCES, FLAG, GEAR, GOVERNMENT, INFRASTRUCTURE, LAND,
  LORRY, MAP, MINUS, PAPER, PIN, PLUS, POLICY, POPULATION, REPORTS, SAVE, SECTOR, SERVICES, SETTINGS, TRADE, TREES,
  TROPHY, ZONING.
- Feather's own drawing, unchanged: BACK, CLOSE, PLUS, MINUS, EXPAND, SAVE, FLAG, TRADE, CUBE, BAG, and DICE's
  square. Lucide's list in the LICENSE leaves some of those out (save, flag, globe, box, maximize-2); the notice
  Feather asks for is in the text either way, so nothing more is owed.

`RankingsScreen`, `Pieces`, `ReplayMode`, `TimeChart` and `UserInterface` hold a few outlines of their own (the
replay's keys, a tick, the chart's corners); read by eye, they are drawn here.

## 2. What was built

- `tools/credits/lucide/LICENSE`, the release's file unchanged, in the jar as `/credits/lucide/LICENSE`, its release,
  address and SHA-256 in `sources.properties`, and its line in `pom.xml`'s list of files a build may not lack.
- `Credits`: the section "The icons" after "The fonts", the licence in full under a line naming both works, both
  copyright lines and both licences. `GAME_NOTICE` and the page's first line say icons beside the data, the type
  and the libraries.
- `tools.Packaging`: `legal/lucide/LICENSE` is staged beside the exe and held to the jar's text.
- `Icons`' header: "no attribution required" is gone; it says what both licences ask and where the game does it.
- `CreditsCheck` section 12 (twelve assertions), the sections' order, `PackagingCheck`'s list of lost files.
- Three credits in `tools/world/ATTRIBUTION.txt` (section 3), their rows in `docs/studies/licences.md`.

### The calls ★

1. ★ **The section is "The icons"**, named for what the player sees, as "The fonts" is; its line names Lucide and
   Feather first thing.
2. ★ **The pin is Lucide 1.84.0**, the release 87 of the 89 outlines are in and the newest one at this date. Some text
   before 1.8 (0.344 to 0.576 were read) named both holders in one copyright line. TROPHY's and INFRASTRUCTURE's
   drawings are in 1.8 and 1.18 too, under today's text, so it serves them as well. No outline was redrawn to make the
   pin exact: that would change two icons' look.
3. ★ **`pom.xml`'s guard takes the file**, as every other text of the page has it, though it makes the pick ALL.
4. ★ **Copyright lines in the lead say "(c)"** as the licence file does; the fonts' says © as IBM's does.
5. ★ **The IEA's credit is an entry**, not a wait for CRL2: the code itself says CC BY 4.0 and names the report, and
   the report's page and the IEA's own wording for a derived work were read on 2026-11-30.

## 3. Every other credited part, against its own licence

- **Fonts.** `OFL.txt` is IBM Plex's LICENSE.txt, byte for byte but for line endings; all eight files' own records
  say the SIL OFL. Nothing missing.
- **Gson 2.10.1.** The LICENSE is upstream's at its tag (the same SHA-256); the tag has no NOTICE file, so Apache 2.0
  section 4(d) asks for nothing more.
- **OpenJFX 21+31.** LICENSE, ADDITIONAL_LICENSE_INFO and ASSEMBLY_EXCEPTION are upstream's (the same SHA-256). Of its
  modules' legal folders only javafx.graphics' ships here (jpeg_fx.md, mesa3d.md, both on the page); media's and web's
  are of modules the game does not carry.
- **The Java runtime.** Read from the image itself, every file (CreditsCheck's section 8); nothing to compare.
- **Microsoft's libraries.** CR1-J's audit, pinned; every DLL in OpenJFX's jar is named.
- **The Earth data.** GEBCO's, WorldCover's, HydroLAKES', GRWL's and Natural Earth's entries carry the credit each
  asks for, GEBCO's "not for navigation" and the no-endorsement line among them. One stale word, no notice: the
  HydroLAKES entry says "earth-1 holds only derived shares" (the baker's own text in `tools/earth/sources2.py`, baked
  with the file; left).
- **The nations' data.** Three lines mended:
  - the BIS's policy rates entry said only "2025's end"; `policy-rates.tsv` ships eight banks' rates by month, and it
    now says so;
  - Statistics Canada's Open Licence asks a product made with its figures to say "Adapted from Statistics Canada,
    name of product, reference date" (its licence, read 2026-11-30): table 14-10-0461-01 said "Source:";
  - the IEA's field decline rates (`Oil.java`, "CC BY 4.0") had no entry.

## 4. Left for CRL2 (queued in the ship file)

A helper's audit of the data in the code and the resources against the two attribution files found sources with no
entry. None is a line: most need the licence settled first.

- **Statistics Canada's historical tables**, shipped as tables: `consumption.json` (Historical Statistics of Canada,
  11-516-X, M428-445, Q97-101, A248-253, T147-194; Canada Year Book 1975), `ArrivalMix` (A351-368, Year Book 1913),
  `WageLadder` (the 1901 census, Year Book 1907), `CausesOfDeath` and `Sickness` (B35, B51, B285). The code calls
  them Open Licence; `docs/studies/licences.md` rules 11-516-X "unclear: no". The conflict is to be settled first.
- **`ForeignAccounts.COFER_SHARES`**: eight shares of the IMF's COFER, whose terms `licences.md` rules "no".
- **`WorldMoneys`** (the ECB's euro reference rates, its own calculations) and **`Bank`** (the Bank of Canada's card
  rate): `licences.md` says credit and a notice for a product that is sold.
- **Single figures**, modern: Statistics Canada in `Crime`, `CareType`, `WageBand` and `BridgeWorks`; FAO in `World`
  and `Resource`; IRENA in `BuildingManager`; the OECD in `LabourMarket`; OSFI in `AgeBand`; CIHI in `Sickness`.
- The wage ladder's credit covers the modern ladder alone, not 1901's.

## 5. The checks

- `./batch-check.sh --fast`: compile OK, maps regenerated, Stale 0 firm (exit 0).
- `CreditsCheck`: green (exit 0). **Seven mutations red it**, each where it should: the section left out (5 red), the
  Feather part cut from the licence (3), the file empty (5), one word of it changed (2), the lead without Feather (1),
  the exe's legal folder without it (1), and Icons' old header (1).
- `PackagingCheck`: green (exit 0), an image without `legal/lucide/LICENSE` failing as it must.
- **The page at 1,536 x 864** by a scratch driver over `ui.PagePictures`, in a city (a copied slot of UX3's
  scratch folder) and over the title: the section stands under the fonts', its heading, line and text as the other
  sections', nothing cut at either edge. Long licence lines wrap as the other licences' do.
- The scripts and pictures were scratch (`Temp/crl1-fetch`), the packages only read, never run.

The pick is ALL (pom.xml); the review line is "needed - threading: ui/UserInterface.java (UI-wide)". The diff there is
one comment and one string.

## For the manual

The Credits page has a section "The icons": many of the game's icons are Lucide's outlines (ISC), some of them
Feather's (MIT), both licences in full. No rule of the game changes.
