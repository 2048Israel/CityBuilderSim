# REU1 - The Real Estate page: pictograms and the model's figures: notes

Branch batch/REU1, cut from main 174179489 (RES5, 0.9.292). The requirement is REU1's row and
`docs/queue/REU1.md`, under RES1's design (`docs/studies/spec-real-estate.md` 8, 10, 14), on the
industries' shape: IndustryView, IndustryPicture and industryCard/IndustryPane in ui/SectorScreen.
UI only: no model step, no saved field, no format bump, no ensemble owed.

## 1. What main does (the brief's account checked against the source)

On main (174179489, the young town's picture in section 5), Real Estate's The month opens with
UX25's SectorView picture, THE OFFICES THIS MONTH: the money from what the offices bought to who
took it, each form as works "x60, runs 97%", and cells of the same. It shows no class, owner,
listing, staleness, left-out household, common account or parking.
The brief describes a page that is missing, not a defect, so there is no red to reproduce. The
fixtures in section 3 cause each condition the page must show, and HousingViewCheck reads them.

## 2. What was built

- **HousingView** (pure, new): the model's homes as figures. Every form standing or on site, with
  its classes (bedrooms, area, quality, homes a building). Each class carries the four owners'
  titles (Real Estate, households, estates, leavers), each let/lived in, empty and listed; the
  rent, ask and let homes with the rent's staleness; the quote, last sale, homes sold and value
  with the sale's staleness; Real Estate's ordinary listed lots; and the owner's charge
  (HomeMarket.charge). Per form there is the catalogue (floors, cash, points, materials, staff,
  power, water), the parking pool and the common account. For the city there are the listings by
  seller, ask and age; the month's sales by the five sellers with the markdowns; who the month
  left out (HousingMarket's result, hosted, crowded, boarders, sharing); the owners' bills
  (HouseholdBalance); Real Estate's books (its Statement); and the parking sums. Every figure is a
  public getter's. The view sums and never prices.
- **HousingPicture** (pure, new): the view laid out to one scale. A row per form has one mark (the
  form's Build icon), its name and buildings, and its homes as five parts: lived in by their
  owners, owned by households and empty, held by estates and leavers, Real Estate's let, Real
  Estate's empty. The homes listed are hatched inside their part, the on-site homes dashed after.
  The parking block shows shared bays S = I + L + V with a dashed box for cars with no bay, and the
  private bays used and free. The legend flows under it. Below come the strip of eight cells (Let
  and sold, For sale, Who the month left out, Real Estate's books, What owners paid, Common
  accounts, Parking, On site), the listings (first 12 rows, the rest summed) and the table of
  every class. Aggregate throughout: one mark a form, one box a part, never a box a home or person.
- **ui/SectorScreen**, banner "THE MONTH · THE HOMES (REU1)": housingCard (in the panel the
  sub-line, the strip and "The homes as a picture"; on the wide page the picture, strip, listings
  and table), housingStrip, housingListings, housingTable, tableCell, paintHousing and HousingPane
  (a Pane drawn through a Kept.Pool, as IndustryPane). All of it goes through Kept, scoped by
  content: a cell by its name, a line by its words, a table line by its class key.
- **HomeMarket.commonDue(game, recipe)**: a read-only getter (see ★3).
- **KeptBench**: housingPane() and HousingPane in painted(). **KeptCheck 50** keeps the homes pane
  on Real Estate's Operations page. **KeptTimingCheck 52** times that page. **AllChecks** lists
  HousingViewCheck after RES5Check. **docs/tree.md** has the three new files.

## 3. The checks

HousingViewCheck, ten sections. Each fixture causes its condition before the view is read:

1. the empty city
2. the mixed city's counts against the inventory and the building manager, plus HomeMarketCheck.costCity's played village
3. the market, the left-out and the books against their rows
4. to scale, one mark a form
5. four times the buildings, the same shapes
6. parking short, S = I + L + V and the unserved cars
7. the listings: lots, exits and cohorts, no door added
8. a form its households own whole, and commonDue's conservation
9. the saved and loaded twin
10. the words

Sections 1, 2, 6, 7 and 8 are the brief's five fixtures (empty, mixed, parking-short, unsold, fully
household-owned). Section 9 reconciles them to the city as saved and loaded.

Results (batch-check, the named set, with compile, maps, Stale 0 firm and tree 0 changed each time):

- **On the gate box at 1eb9353e9** (merged with main 0.9.295), `batch-check.sh KeptCheck
  HousingViewCheck`: exit 3, known reds only.
  - HousingViewCheck: 314 checks, 0 failed.
  - KeptCheck: 17 FAIL lines, all main's (KBM1's bond and Search lines, KLB1's land office after
    a plot bought). The landlords' pages kept:
    - every Real Estate page (Operations, The month, The books and Investors, each as a
      statement too) gives "the redraw and the next equal a page built new" OK;
    - section 50's homes picture is on the page; each month's redraw hands back 6 of 6
      pictures and 510 of 510 parts; a month whose view moved repaints it; a redraw in the same
      month paints nothing; the page equals a page built new at every month (0 differ).
  - The page tripped neither KMW1 nor KLB1.
- **On this laptop at a09d66fc1** (merged with main 0.9.293; the box had CL7's dry run):
  HousingViewCheck 314/0, RES5Check 140/0, SectorPictureCheck all passed (514 s), HomeMarketCheck
  and PanelPagesCheck green. KeptCheck had three NEW lines, "the kept page and the new page are the
  same picture at 3 months, to SHADE_LEVELS", in sections 83 (Household money), 108 (Sectors, The
  chain, picture) and 109 (Retail's The month, wide). None of them is Real Estate's page. Section
  83 was already red in the laptop's run at c224d43ff, before either merge, and all three are
  green on the box. They are the laptop's played city: KeptCheck's pixel fixtures are tuned to
  the box. KeptTimingCheck soft-skipped its timing on the laptop. Its hard verdict on section 52's
  new page is the ALL dry run's: the game was open on the laptop, so a laptop `--timing` run was
  stopped as noise.
- **HousingViewCheck at 387076a42**, run directly on the laptop: 314 checks, 0 failed, 12 s.

## 4. Calls (★ = a design choice of mine)

- ★1 **Real Estate's ordinary lots are read from the inventory**, for the classes it is not
  exiting. HomeMarket.list() lists an exit and no ordinary lot beside it (around line 2165), and
  ClassRow's listedVacant/listedOccupied already include the exits, so summing both would count an
  exit twice. A lot's row has the class's quote as its ask and age 0 ("listed this month"),
  because the model keeps no age for a lot.
- ★2 **The households' own listings have no rows.** No model step lists a household's title;
  only a fixture can. Such homes are hatched in the owners' parts and counted in For sale's
  "listed by owners", which appears only when it is over zero. They have no row because the model
  holds no ask or age for them. Section 7 asserts rows = the inventory's listings less the
  households' own.
- ★3 **HomeMarket.commonDue(game, recipe)**, read-only, in the owning class. It gives the owners'
  part and Real Estate's unsold part of a form's common budget at this month's prices. The account
  keeps only last settlement's due, and the brief asks for "RE unsold contributions". It reads
  infos() and dueOf(), both pure. Section 8 proves the two parts sum to the budget and equal the
  account's due right after settleCommon.
- ★4 **The homes card comes first on Real Estate's The month, above UX25's money picture.** It is
  the landlords' page, and at 1080 px the card sat below the fold. SectorPictureCheck 8 reads the
  first SectorPane, not the first card, so it is unaffected (section 3).
- ★5 **"Free shared" parking is Parking.Pool.vacant**, V = max(0, S - I - L): the model's own
  free bays, so S = I + L + V holds by construction and section 6 asserts it on every pool.
- ★6 **The books' lines stand alone.** Revenue is not rent plus the named parts (the Statement's
  parts are not a partition), so no line under rent is prefixed "..." to suggest a sum.
- ★7 **A part of a home reads as a part** (HousingPicture.count). The model trades and lists
  fractions of a home. The young town's first picture read "homes sold 0 for $522" and listings
  of "0 homes", so a count now keeps a tenth below ten, and a part under a tenth reads "<0.1",
  never 0. Section 10 asserts the format.
- ★8 **The strip is four cells a row on the wide page** (HousingPicture.STRIP_ACROSS). Eight in a
  row clipped their lines at 1480 px. housingStrip sits beside cellStrip and leaves cellStrip
  unchanged for the industries' strips. In the panel it is two across, as every strip.
- **Missing figures, stated here and left off the page** (no formula invented in the view):
  - months to completion by form (only Real Estate's monthsOfWorkOnSite, shown in On site);
  - the split of "no free home of a layout they can take" into layout and vacancy shortage
    (HousingChoice's noSuitable lumps them);
  - the manager's own service expense, apart from Real Estate's other costs (its revenue shows
    as "billed on as the owners' agent");
  - an absolute last-trade month (the staleness in months is shown instead);
  - "funded completion" as a named figure (the on-site homes and buildings are shown as funded
    construction);
  - quoted assumptions: none are shown.
- **Shared pieces:** none added to or changed in ui/Pieces or ui/Frame. housingStrip is new
  beside cellStrip and reuses stripTop and industryCell unchanged.
- **KMW1 and KLB1** (queued, not built on): the page did not trip either (section 3's
  KeptCheck on the box). I mended in my own nodes, not by taking either row's fix. Every property set on a
  kept node of mine (tableCell's min width, max width and alignment, the labels' min width, the
  pane's heights) is set on every use, on both sides of any condition, so a reused node carries
  nothing from its last use.
- **Review:** none needed. No money, saves or threading, and Kept itself is unchanged.

## 5. Pictures (the trailer)

PagePictures on this laptop, one JVM at a time (33-36% committed), each set on the same main
(174179489): the before sets from a spare worktree at main, the after sets from this branch at
387076a42. They show The month, in the panel and wide:

- the young town is `playtest 48 0` (month 52, 434 homes in 5 forms);
- the big city is `playtest 1200 0` (month 1,205: 4,575 homes in 10 forms, 620 on site, 852
  shared bays with 265 cars short).

The eight PNGs (before-young, before-big, after-young, after-big; each `-the-month` and
`-the-month-wide`) are in `Documents/Civic Ledger/trailer-pictures/REU1`. Main's PagePictures also
writes a `-wide-whole` picture when the page's largest scroller overflows by 40 px. Main's two
were barely taller than the window (1790 x 1038) and had no pair on the branch, so they are left
out of the folder.

## 6. The ALL dry run on 40837db2b (main 84bfdac62, 0.9.295), on the orchestrator's go (12-07)

- **cbs-gate-REU1-hauI6OTC:** the suite finished in 3,395 s, exit 3, known reds only (ChainPictureCheck,
  DenominationCheck, GroundSkipCheck, HousingDoorCheck, KeptCheck, MonetaryCheck, OrderDoorCheck,
  PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck), with 0 unnamed lines. The run then stopped at
  "cannot read origin's batch/REU1 before commit": the network dropped, the box could not resolve
  github.com and the laptop's ssh was reset, so it gave exit 1 for no check's reason.
- **cbs-gate-REU1-xasyRzrt:** `--reuse` of that run, on the same two commits, gave gate exit 0.
  The ship file's gate-run line names this one, which holds its own checks and their hashes.
- **Timing:** KeptTimingCheck ran soft in the gate ("SKIPPED soft timing: every section is a
  clock's verdict"), as every timing harness does there, so its sections, the new landlords'
  page included, have no hard verdict from the dry run. A laptop `--timing` run is noise. The hard
  verdict needs the held box (`--timing` in a scratch clone there) or the nightly.

## For the manual (not this batch's to publish: the page's next edition)

Real Estate's The month opens with THE HOMES. A bar a form shows every home standing, split by
who holds it and whether it is lived in: lived in by its owners, owned by households and empty,
held by estates and leavers waiting to sell, Real Estate's let, and Real Estate's empty. Homes
listed for sale are hatched inside their part, homes still on site are dashed after the bar, and
every bar is to one scale, written at the top right. Under the bars the parking block shows the
shared bays as S = I + L + V (included with homes, let separately, free) beside the cars that
found no bay, and the private bays in use. Eight cells follow. Let and sold, For sale, Who the
month left out, Real Estate's books, What owners paid, Common accounts, Parking and On site each
show the model's own figure for the month. On the wide page come the homes listed for sale, by
seller, ask and months listed, and a table of every class of home with its rent, its quote, its
last sale and how stale each is. A figure the model does not keep is not drawn.
