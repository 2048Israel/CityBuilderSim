# NGR1 notes: a new city in a played game is the city founded in a fresh one (with LPM1)

Builder: Claude (Opus), headless, batch/NGR1 on origin/main 29afb5583 (0.9.232), UX3 (0.9.233) merged. The finding is
`docs/queue/HBS1-notes.md`, section 4. LPM1 is fa1ceb67d, its own commit. ★ marks a design choice.

## 1. Reproduced on main

Two games side by side, one fresh and one played, both founded with the defaults through `newGame(Founding)` (the Found
button's door, `UserInterface.foundCity()`), every field read by reflection before a press, then two or three presses.
0.9.232's classes:

| the game had played | fields off before a press | 1 on | 2 on | 3 on |
|---|---|---|---|---|
| nothing | 1 (`mapGeneration`, a count) | equal | equal | equal |
| one month | 62 | equal in cash, people and pools | equal | equal |
| 13 months | 104 | cash equal; bank -829.4448, construction -0.00002 | cash -829.2954, bank -1.50, real estate -0.004 (322 fields) | cash -828.0157, people 23 for 14, 7 pools |

The brief's account holds: about 100 fields, the founders' issue not made because `Bank.customers` and `openingEquity`
stand (the bank opens its books only where it has none), 829.30 at the second month, 9 people at the third. The months
before a city has branches and customers (one press) keep fields but no money, so the trouble grows with the life, not
with the act of founding twice.

**The cause** is `buildWorld()` itself. Its comment says it rebuilds the object graph so that "no field added in future can
leak", but what was declared `final` (Bank, HouseholdBalance, TreasuryFund, Equity, Rollover, the journal, some 50 fields)
could not be rebuilt and was cleared by a list of `reset()` calls, each owner's reset itself a list of fields. FX4 (the unit
of a reformed city, 2026-10-19) was the same class, and HBS1's `Bank.reset()` mend too. A load runs the same door, so it
had the same trouble: HBS1's "used" loads needed 50 named exemptions (`WholeState.PLAYED`).

## 2. The mend, in the model

★ **Every field of `Game` is the city's unless it says otherwise.** `forgetTheCity()`, the first line of `buildWorld()` (the one
door of the constructor, `newGame()` and `loadGameSave()`), puts each back to what a new Game's own initialisers make it: a
blank `new Game(THE_CITYS)` is made, which runs the initialisers and nothing else, and each field is copied from it. There
is no list. A field that outlives the city carries `@OutlivesTheCity("why")` (27 do: where the game saves, the save
writer's hand-offs and counts, the autosave floor, the map's generation count, four objects that read the game and hold
nothing, and the harnesses' hooks). **A final field without the annotation stops the class loading**, so a founding can
never meet a field it cannot put back. The game's managers became non-final for it.
- What buildWorld() cleared by hand went with it, and so did eight `reset()` lists nothing calls now: HomeFuel, Denomination,
  HouseholdBalance, Rollover, TreasuryJournal, OutwardInvestment, Equity, PriceIndex (and `UtilitiesHandler.foundWiresShare`).
- Two holds fixtures set on city objects are carried over by name: the causes of death held off (R0g) and the owner line off.
- The save writer's lambdas captured the city's list of written saves through a field; they capture the queue itself now.

★ **Rejected:** the window making a new `Game` object (every screen, the clock, the save writer and the recorder hold it;
the model's other doors - a load, a replay, the harnesses - would still go through buildWorld()); moving the city's fields
into a state object (thousands of reads of `Game`'s own fields); a check alone over the old list (the list is the fault).

On the branch the table above is 0 in every row but three fields, all three annotated (`mapGeneration`, `lastAutosaveAt`,
`autosavedYet`): 0, 13 and 13 months with a 1900 city before; cash, people and pools 0 off for three months. 24 further fields
read off after a press when the game had played nothing are `worldMarket`'s solver scratch (`solveNanos`, `work.*`): the
second game finds its solve in the static memo, `WorldMarket.SOLVES`, which holds solves by their whole input.

## 3. Statics and caches

7 of 4,988 statics differ after play and none is the city's: `BuildingManager.POSTS_EDITS` (a count that only moves on),
`GoldPrice.table`, `PolicyRates.table`, `WorldMarket$Base.LOADED` and `ResearchCatalog.KNOWN_FROM` (data files, read once),
`SaveWriter.SHARED` (the thread), `WorldMarket.SOLVES` (a memo by the whole input). Held figures and stamps are fields of the
city's objects and go with them. `BuildAdvice.shownKept` is keyed by the game's weak identity and its stamps, which move at a founding;
`Currency.writing` is set by every city as it opens. The 12 `ThreadLocal`s are scratch buffers written before they are read
(by their declarations; not driven). The map's pictures are kept by `mapGeneration`, which is why that count outlives the city.

## 4. The window

The player's preferences and where they had left the window stay; what was half made of the last city, or read off it, goes.

★ `anotherCity()` (which each whole month of a replay runs too) still only forgets what is drawn; the new
`UserInterface.leaveTheLastCity()` runs at Found and Load alone and asks each screen for its `leaveCity()`. A replay's
loads must not wipe half-made state, since the recorded clicks that follow go on with it.

305 numbers, flags, words and choices in the window's 77 parts (poisoned one by one, another city opened, and read): 119
are put back, the rest named as the window's in `NewGameCheck.WINDOWS`, by kind: the page a tab was left on, views, filters,
folds and sorts, the window's, the pointer's and one drawing's flags, the clock's pace, how many Saves were asked (a failed
Save of the city left is still the player's news), the saved cities' board. Kept besides: the scroll of each page, the known
saves, the preferences, the pinned figures, opened rows, the charts' ranges and hidden lines, the rankings' settings and pins.

**What a player could meet on main** (each put back now): a loan's amount, term and money typed for the last city on the
new one's Borrow page; a bond or fund order's ticket, a security open by the last city's ids; the order counts on Build and Land;
the paving quantity and fund cap; the construction queue's picked row and filter; a half-made policy change and a reform's ask
on Policy; the gold and exchange asks on Trade, a partner and a good picked; the book's export, the pinned chart months and episodes seen;
the drawn-month marks of eight screens, which left a page of the last city's month on show where the two cities' months
agreed; the Sector tab drawing the LAST city's Sector object until another was picked; Rankings' own city's cached name and
books; the founding screen's "start on gold" tick from the last founding.

★ **A founding or a load now leaves the clock stopped, at the start of its day** (`leaveTheLastCity()`), as a fresh window has it. On
main a city founded or loaded while the clock ran was played on at once, part of a day already gone. Pressing play starts it.

## 5. LPM1: the land bought since the last press

Reproduced: 3.62 at a founding with one plot (5.56 in this batch's founding), the purchase in no month's land line
after a reload. ★ The row names `LandManager.landPurchasesThisMonth`; there was a second half. `ForeignAccounts` dropped its
month in progress of the dollars paid for land at a load **on purpose, to agree with the line the load cleared**, so saving the
budget's line alone would have booked land without its dollars. One key, `DataSave.landMonth` (5 figures: paid; the dollars in cash and
from the vault; their local money, the same two), brings both back (`LandManager.restoreLandPurchases`, `ForeignAccounts.restoreLandMonth`).
Older saves have no key and read none bought, as every load did; no format bump. The land receipt is not saved, as the build
receipt is not. SaveFileCheck: "plot", "plots-later" (month 7, by hand, between orders), "plot-vault", "plot-reformed" (bought,
then a reform before the press: the whole-state walk and the two months hold), and `anOldSaveBoughtNone`.

## 6. The checks

- **NewGameCheck 17**: a founding after each of ten lives - nothing, one press, five years, a load, a failed bank under an
  overdrawn treasury, a month that threw, a reform, 1900 on gold then today, today then 1900 on gold, another money, ground and world -
  has every field of a fresh game's and is it for two months to the bit: cash, people, every pool, every leaf of the save.
  **18**: no field of the city's is final, each kept one has its reason, and after every city field is set to what no city has
  a founding is fresh. **19**: section 4 above, by the same poison.
- **SaveFileCheck**: HBS1's loads into a used game need no exemption: `PLAYED` is gone. ★ **The whole-state walk reads which object, too**: it skipped an object it
  had met, so a manager still holding the last city's bank, or a lambda holding the blank game, passed. Now an object held in two
  places is one object in both games, map keys are read, and a lambda's holdings are, last; no new name was needed. No city
  object on the branch points at another's.
- **Mutations**, each red: forgetTheCity() not called, 40 FAILs (bank 820.69 for 829.44); `bank` kept, 44 (bank 0 for 829.4448);
  `decisions` left as the blank game made it, 1 (`decisions.clock() another game than the city's`; two played months and the old walk
  both passed it); the window's `borrowAsk = 0` gone, section 19 names `FinancesScreen.borrowAsk`; LPM1's two restores gone, 19
  (landMonth 0 for 5.5649 at a founding, 9.2896 and 11.2593 at month 7, no cash off).

**For every later batch:** a new field of `Game` is put back with nothing to do; a new `final` one stops the class with a sentence saying
what to do; a new number, flag or word on a screen is red in NewGameCheck 19 until it is put back in the screen's `leaveCity()` or
`forget()`, or named in `WINDOWS`. Whatever holds `Bank`, `HouseholdBalance` and the like across a founding or a load asks the game for it again.

## 7. Runs

Both data files named; on the laptop, one JVM at a time (the gate box was taken at each ask).

- **The default playtest's eight traces** (`-Dplaytest.trace`, 2,405 months, the branch at b60c5b9c6, "All checks passed."): the
  eight md5s are main's (HBS1's and UX3's notes have them): t-bank b17dc762..., t-bonds e7d8202f..., t-borrow 85e65a1f..., t-build
  6f749e8b..., t-house 666ae162..., t-labour c9d7ad5b..., t-month e599abf6..., t-pop 8b933a09.... No ensemble. After it only main's
  merges came in (0.9.234, WM1, ASH4-A) and records; ASH4-A's new `auctionProbeForTest` took its annotation in the merge.
- A founding in a fresh game, main's classes against the branch's, every field: 0 off at month 0 (default, 1900, 1900 on gold, run()); at
  30 months the clock readings alone.
- **Green:** NewGameCheck, SaveFileCheck (312 s), LandCheck, ReloadCheck, ReadPathCheck, SaveSlotCheck, AlertsCheck, CausesOfDeathCheck,
  OwnerCheck, HistoricalRecipeCheck, FittingCheck, BondCheck, ScaleCheck, ShortSellingCheck, FrameCheck, DeterminismCheck, ReplayCheck,
  InboxCheck, RankingsCheck, EarthFoundingCheck, FoundingYardCheck, GoldStandardCheck, VaultMoneysCheck, CurrencyRegimeCheck, KeptCheck,
  LongPlaytest (the trace's run). `--fast` on the merge of 2006d58fe: compile, maps, 0 firm stale. On the merge of 0.9.236 (424c231fc): `--fast`,
  NewGameCheck, SaveFileCheck, SaveSlotCheck, IssueCapCheck, BankRulesCheck, exit 0.
- **Main's known reds only (exit 3):** DenominationCheck's 16 (DK1), line for line those of main's 0.9.232 classes; HoldersCheck's 4 (HT1-H),
  gate.txt's lines. SaveSlotCheck started by hand under the builders' load read the autosave's 25 ms at 177 ms (hard timing); through batch-check it
  is green. BuildMenuCheck says 4 labs describe themselves as nothing and exits 0: BMD1's.
- The pick is ALL (Game.java); the whole suite is the dry run's.

## 8. Review

A stranger's (Game and saves): pending.

## 9. For the manual

Nothing on the rules. If the manual says what Found and Load do to the clock: the clock stands stopped at the new city's
first day.
