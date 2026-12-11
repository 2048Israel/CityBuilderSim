# WRS1: a lot's sale takes whole rows, oldest first; a seller who must cuts to the market

The brief: QUEUE.md's WRS1 row and `docs/queue/SSP1-notes.md` Step 3. Jerus, 12-11: "Move wrs1 closer, thats
important"; his aim, 12-09: a month that costs in proportion to the city.

**Every price kept, except that a seller who must sell cuts an ask stranded over the market down to the class's
market point.** That is the brief's "every price kept to the bit", as the orchestrator restated it on 12-11
(10:22) on the measure below.

## 1. The brief's account against the source: the cause differs

The brief: a sale takes a share of every row (pro rata), so a row never empties; whole rows, oldest first, would
bound them. Built first (8e6cbbaca, `HomeMarket.sellLot`) and measured on KeptCheck's city on the laptop (probe
`target/wrs1/probe/.../WrsProbe.java`, minimum wage at the going rate, main and the batch side by side):

| month | main rows | whole rows alone | ask / quote, whole rows alone (median, 90%) |
|---|---|---|---|
| 929 | 333 | 22,337 | 1.65, 4.05 |
| 1,129 | 4,431 | 143,837 (1,158 homes) | 11.8, 36.9 |
| 1,229 | 50,750 (377 homes) | 147,681 (729 ms a month, wall) | 293, 946 |

Whole rows alone did not bound the rows. **The measured cause:** in a falling market a seller's rows keep their
own schedule (MARKDOWN, 1% a month) over the market and stay unsold, while each month its fresh homes enter at
the market as a new row (`entering()` joins only within JOIN_STEPS points). The rows grow with the months of
decline times the sellers: 2,757 sellers holding 52 rows each at 1,129, 94,323 rows listed 60 to 239 months.
The pro rata only slowed it. I built to that cause and said so to the orchestrator, which said go on (12-11,
10:22) with the five conditions below.

## 2. What changed

- **`HomeMarket.sellLot`** (new; `close()` and `closeBatch()` call it): a lot's rows are sold whole, oldest
  first (months listed, `Cohort.age`); rows listed as many months share what is left pro rata. Each row is
  paid its homes at its own ask: a lot is one ask to the bit, and the money is split by homes, the last row
  taking the remainder so the gross is paid to the cent. `settle()` and `settleRemnants()` are main's.
- **`HomeMarket.markAsksDown`**: after the month's step, `if (market > 0 && c.ask > market) c.ask = market`,
  with `market = struck(key)` = `gridFloor(quote)`, booked in MARKDOWN_COHORTS with the step. Cohorts only:
  Real Estate's exits keep their schedule.
- **`HomeMarket.holdQuotes(boolean)`**: a harness switch, package-private and not saved; `strikeTrades()`
  leaves each class's quote where the harness set it.
- **Harnesses:** HomeRowsCheck (new, sections 1-9, in AllChecks after RES5Check); RES5Check's fixtures held
  (sections 3, 18, 19 and `joinedMonths`) and 19's leaver restated; PackageCheck section 8's fixture
  restated (section 4 below). FCX1's brief lists HomePowerCheck 11 (i) as its known red.

## 3. The five conditions

**1. Who counts as a seller who must.** The cohorts, `HomeMarket.Kind`, every one a vacated home whose
household no longer lives in it (`takeIn()` moves the titles off the households):
- ESTATE, a dead owner's home sold by the estate: probate. An executor sells at the market; Cal. Prob. Code
  §10309, a private sale at no less than 90% of an appraisal made within a year.
- OUTBOUND, a leaver's home: relocation. An employer's relocation buyout is at the appraised value.
- DEFAULT, the lender's foreclosed home (REO): listed at a broker price opinion and cut while unsold. HUD's
  homes are sold the same way.
- SPARE (the spare home of two households that became one) and TRADE (the old home of an owner who bought
  the next, HO2): vacant and carried beside the home lived in. Vacant homes sell for less, their owners
  bearing the holding costs (Turnbull and Zahirovic-Herbert 2011, "Why do vacant houses sell for less",
  *Real Estate Economics*).

A household that lives in its home is never a row: no cohort holds an occupied home. **The seller that can
wait** is Real Estate's exits (`Exit`, ORDINARY and DISTRESSED alike). Their homes stand tenanted, keep their
tenants and their bills, and earn rent while listed (`exit()`'s javadoc). A stranded exit ask keeps RES5's
schedule, a point a month, uncut. Its rows do not regrow: an exit row is one per class, intent and ask (no
cell, no insured), and `exit()` never lists more than Real Estate's titles not already listed. Measured: 5, 5
and 4 exit rows at months 929, 1,129 and 1,229 on the batch, against 0, 2 and 18 on main.

**2. Down only, booked as markdown, money conserved.** The cut is `min(ask, market)` after the step, so no ask
rises. It goes through the step's own line: `add(MARKDOWN_COHORTS, homes x (was - ask))`. HomeRowsCheck 7
asserts, for each of the five kinds: a row over the market asks exactly the market point after the month (raw
bits); a row under it steps one point and is not cut; no ask rose; the asked value's fall equals the month's
MARKDOWN_COHORTS (3,248.915 in the fixture); and no money moved (Real Estate's cash, the households' savings
and the bank's mortgages are unchanged by the markdown). HomeRowsCheck 9 raises the held quote 20% a month
for six months, and no row's ask rises in any month.

**3. Not SSP1's bound.** SSP1's reviewer rejected a bound that joined a ninth row to the nearest row at
*that row's* ask, lifting an old ask across any gap, and through repeated meetings losing each home's
lifetime markdown bound. The cut joins no row to another's ask. It lands on the class's market point, the
grid point at the quote (HomeRowsCheck 7: with a second seller's row standing between the old ask and the
market, the cut row asks the market point, not that row's ask), and it moves only down. Rows of one seller cut
to one point meet in `rekey()` at an ask equal to the bit, as RES5's rows always have. The markdown history:
months listed (`age`) run on through the cut (HomeRowsCheck 9), as an MLS listing's cumulative days on market
carry through a price change. The schedule resets at the cut, as a repriced listing's does: from the cut the
home's own schedule is `min(own x (1 - MARKDOWN), quote)`, cut again 1% a month while unsold. RES5Check 19
holds every leaver's home within JOIN_STEPS of that schedule, every month of a falling year and a walk.

**4. RES5Check 19's restatement.** The old form asserted each leaver's intake steps one grid point a month on
its own schedule, never otherwise, through a year whose market fell 4% a month: a leaver asking over a market
that had fallen under it, month after month. That is the stranded row that grew to 50,750 on main. A leaver
prices to the market (relocation at the appraisal), so the leaver's expectations now read "each intake its
entry less a point a month listed, or the market's point". Two new assertions show the cut happens: it cut
the leaver in 12 of the falling year's 12 months, and the leaver's rows at the year's end (15) are no more
than at its start (20) plus JOIN_STEPS + 1. Every exit expectation and every other RES5 assertion stands as it
was: labels, thresholds, constants. Sections 3, 18 and `joinedMonths` changed only their fixtures. Each
states a held quote as its premise ("at a quote held two years", "the quote's rise"), yet main's
`strikeTrades()` leaned the 50x quote they set about 8% back within the month. With the cut, that lean put
the market under their rows. `holdQuotes(true)` gives them the premise they state.

**5. Main and the batch measured alike.** KeptCheck's city on the laptop, main (f8bf3cd03's classes) and the
batch (26f641ce4's) run side by side, 12-11 10:56 to 11:15, the same load on both. Each window runs from the
stop before: the month's ms wall and CPU (the playing thread), and the cohorts' ask against their class's
quote.

| month | people (main / batch) | rows main | rows batch | ms a month, wall / CPU: main | batch | ask/quote median (90%): main | batch |
|---|---|---|---|---|---|---|---|
| 129 | 1,735 / 1,749 | 120 | 123 | 144 / 122 | 143 / 121 | 0.974 (0.982) | 0.964 (0.978) |
| 229 | 2,483 / 2,482 | 456 | 182 | 127 / 117 | 128 / 117 | 0.956 (0.966) | 0.962 (0.971) |
| 429 | 4,884 / 5,258 | 283 | 337 | 134 / 122 | 142 / 129 | 0.988 (1.011) | 0.980 (0.984) |
| 629 | 8,811 / 9,840 | 673 | 873 | 185 / 172 | 203 / 189 | 0.948 (0.967) | 0.992 (0.998) |
| 729 | 11,556 / 13,659 | 972 | 1,168 | 208 / 199 | 230 / 221 | 0.977 (1.105) | 0.995 (0.996) |
| 929 | 14,371 / 11,168 | 333 | 977 | 231 / 212 | 203 / 184 | 0.958 (0.999) | 0.881 (0.970) |
| 1,129 | 21,472 / 15,893 | 4,431 | 2,503 | 247 / 233 | 227 / 213 | 1.018 (1.126) | 0.691 (0.915) |
| 1,229 | 17,133 / 15,991 | 50,750 | 1,154 | 326 / 284 | 283 / 245 | 2.021 (3.288) | 0.915 (0.994) |

The rows stay in the hundreds to low thousands (2.3 a seller at 1,229, at most 3), against main's 50,750
(24.1 a seller, at most 42). The homes in them: 82 against 377. The batch's month follows the people: 117 to 129
ms CPU below 5,300 people, 184 to 221 between 9,800 and 13,700, and 213 to 245 at 16,000. The last window rose
15% at the same people (1,129 to 1,229) while the rows fell from 2,503 to 1,154, so that rise is not the home
market. SSP1's Step 4 names what else grows with a city's age (BondFaces' lookups, the census's projection).
Main's month, at 50,750 rows, is 284. Asks under the quote (median 0.69 at 1,129): a row cut to a fallen
market stays down when the quote recovers (down only), until it sells or its schedule takes it lower. The
paths part from about month 400, as any change to who buys moves them. The ensemble judges the paths.

## 4. Checks

- `./batch-check.sh --fast`: exit 0 (compile, maps, Stale 0 firm).
- On the box: HomeRowsCheck 107 checks, 0 failed; RES5Check 142, 0; HomeMarketCheck 1,718, 0;
  HousingViewCheck 559, 0; SaveFileCheck and ReadPathCheck all passed.
- HomeRowsCheck red on main, as built: sections 1-6 fail 12 checks on main's pro rata; 7-9 fail 12 without
  the cut. RES5Check 19 fails 4 without the cut.
- **PackageCheck 8** ("a home destroyed on vintages no package owns"): red with the cut (main, and whole rows
  alone, green; three trees on the laptop). In the owner village, households now buy, in the three played
  months, homes the sellers who must sell at the market, of the very template the fixture burns. They buy on
  the new insured contracts 19 and 20, which the bank then packages, so 2 live packages stood on the lost
  positions' contracts. That is real behaviour, and the fixture had assumed it away. Choosing a template
  nobody bought in the three months found none: with the cut, households bought every template they owe on
  (5 of 5). So the fire now comes before the three months of buying, not after. The section's own javadoc
  says "the vintages are made by when the fire comes", so the lost positions carry loans on the old contracts
  alone by construction, and the buying and the bank's five months of selling follow as sellingCity() has
  them. Restated, it is green on both trees (laptop, 372 checks, 0 failed, main's classes and the batch's):
  the lost positions sit on contracts 0-13 in both, none under a live package, with 5 packages (main) and 6
  (batch) on the others.
- **HomePowerCheck 11 (i)** premise ("played to the month it opens, a House more stands"): red with the cut,
  green on main and on whole rows alone. Probe `target/wrs1/hp/.../WrsHouse.java`: the 1930 village's builders
  have 1,182 points at every post and **0 after repairs** (main's village: 2,464 and 214). The quoted House
  (0.0025 months at every post) does not advance. Main's latent fault, the class FC2-R names (repairs past the
  builders' month leave the sites nothing), already queued as FCX1. It passes by name: the ship file's
  known-reds row names FCX1, and FCX1's brief lists it.
- The pick is ALL (AllChecks gained HomeRowsCheck's line): 320 harnesses, left to the dry run as R3b-R did.
  Named besides, every other harness that reads HomeMarket, on the laptop (the box held HL2's ensemble):
  HousingCheck, HousingMarketCheck, MoneyPagesCheck, ParkingCheck, WholesaleFundingCheck and LongPlaytest
  (2,400 months audited), all green (exit 0).

## 5. The calls

- ★ **Oldest first, ties pro rata.** Within a lot (one class, one seller kind, one ask) the rows are
  different sellers (cells, insured) or one seller's intakes. Price-time priority sells the longest listed
  first, and rows listed as many months share alike: an exchange's rule, pro rata for ties at one time.
- ★ **The cut lands on the market point, cohorts only.** Recommended over a cap on rows (SSP1's, rejected)
  and over cutting Real Estate's exits (tenanted, earning, able to wait).
- ★ **`holdQuotes` for RES5's fixtures** rather than restating their asks: they state a held quote as their
  premise, and holding it keeps every one of their assertions as written.
- ★ **PackageCheck 8 restated, HomePowerCheck 11 (i) passed by name**: the first is the batch's real
  behaviour reaching the fixture's premise; the second is main's repair trap (FCX1).

## 6. Left

- The stranger's review, then the batch's 80 on the box (after HL2's), then the dry run (the pick is ALL).
- Scratch on the laptop: `target/wrs1/` (the probes, the class trees main, batch, final, the A/B logs
  `ab-main.txt` and `ab-final.txt`, the House probe `hp-*.txt`).

## For the manual

The housing market's sellers who must sell (estates, leavers, the bank's foreclosures, spare and traded homes)
never ask over the market: a home left unsold as prices fall is cut to the market's price, and is never put
back up. Real Estate's own homes for sale, tenanted, keep their 1% a month markdown. A sale takes the
longest-listed homes of a price first.
