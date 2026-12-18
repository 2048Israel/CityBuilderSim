# CUR2 – The founding currency

## Step 0, before building

On 1c0ecd9af, Nations.Year already has money() and rateToUsd() in local
units per US dollar. Today means Nations.HISTORY_LAST_YEAR (2025), on
HISTORICAL, independent of the new city's path, seed and 1900 start.
Nations fills gaps and can model the tail of a series. This is the latest
year in the game's world data, never a live quote. The probe in target/Probe.java
found 196 of 196 nations with a code and a positive finite rate, 145 codes,
0.30645483333333334 to 89,500. Colombia was COP 4053.0248389999997, Canada
CAD 1.3983484166666666, Japan JPY 149.6516365 and the US USD 1.
EarthData.Place.country() gives a name (Bogota, Colombia and Ottawa, Canada).
WorldData.ownerAt on those coordinates gives nation numbers 38 and 30.
No new rate table or licence is needed.

## Reproduction on unchanged main

Before.java under target used OpeningBench at 1280 by 720 and scratch games.
The unplayed city is Game.FOUNDING_MONTH (1, zero elapsed months). On seed
4127 the only founding available for all three requested rates paid
2588.3463842978417 cash and 0.08955678489670532 unskilled wage, with
647.0865960744604 US dollars, unit 1 and rate 1. At 60 the first two should
have been 155300.7830578705 and 5.373407093802319. At 0.5 they should
halve. There was no rate argument. Searching for Bogota gave “the Bogota
dollar, $, BOG”. codeProblem accepted COP and Eurville got EUR.
The picture route showed an empty city name and disabled Start. Holding
one quick-start answer, typing 1234 into the seed and releasing the answer
left “Choosing a place…” visible. The answer was discarded as intended,
but seeking still equalled cardAsked. target/before.txt holds the results.
Main --fast passed. LongPlaytest --here wrote eight target/curbase CSVs.

## The unit

★ Finish the same purchases, vault, gold cover and bank in base dollars,
then apply the shared reform conversion once, before posting the debt
quote. Skip it at par. Both newGame and a fresh run do this. The founding
record and the preset bounds keep base dollars. The spendable treasury
and prices are local. No reform, notice or epoch change at founding.
★ The unit is 1/rate, including for rates below one. Accept 0.0001 through
1,000,000, comfortably beyond both ends of the bake, leaving room for
reform within MAX_UNIT. HistorySave already rounds in base dollars.
The automatic date needs the factor since founding, separate from the unit,
or a 60 quote by itself sheds a zero. The manual CPI test is unchanged.
★ Use the existing denomination array. An optional third value is the
opening rate, needed even after reforms. Two values mean par and par
writes the same two. Older saves keep their meaning without conversion
or a format increase. The saved currency still loads verbatim.

NewGameCheck green on the first conversion. All 598 figures in its opening
snapshot agreed at each rate. At 60 cash and wage were 155300.783058 and
5.37340709, at 0.5 they were 1294.173192 and 0.04477839, with US$647.086596
at both. Both endpoints and par passed too. All five first months conserved
money. A later reform at 60 survived save and reload. Six bad rates were
refused. The other entry through the constructor and run converted once.

## The country and the page

★ Reserve the codes in the world file (including past moneys) and in
the vault, including gold. Try later letters, then the old X pad, then
free suffixes. A reserved entry in the code box takes the city code,
while the model still refuses
a reserved code entered directly. Fresh Eurville gets EUV. A legacy
Danzik dollar still reads DZD. Currency never changes a saved name or code.
★ The table uses the land office's cached world reader, now in WorldData.
Only the last historical Nations.Year supplies rates. The name on a place
takes precedence near a border, with the land owner for clicks and names
that do not match. A missing country gives the local dollar. A generated
world starts at par. Java supplies names and domestic signs. Use a short
drawable sign, falling back to the code. One row per country preserves
the different quotes a shared money can have. Search by country, currency
or code.
★ Keep the exact source rate behind four significant figures. The first
edit to any currency part holds the selection across moves. Opening
the fields alone keeps following the place. A table choice or Dollar 1:1
also holds. Set your own amounts keeps both inputs in US$ millions so a
rate change leaves the chosen resources alone. The untouched Standard
amounts behind the shorter readings stay exact.

OpeningBench repeated both GLB1-B failures. Danzik now enables Start in
the picture route. Changing the seed cancels a pending choice and clears
the progress line, including after the held answer lands. OpeningPoliciesCheck
uses the same window for these and the currency cases. A separate walk
of all 28 table pages at 1280×720 caught Bosnia's long name, then passed
with seven rows per page. The six pictures are under target/CUR2-pictures,
sent twice to desk-chat. After his first look, label Treasury and Vault
separately, qualify the local sign, shorten the rates and custom amounts,
match the labels, remove repeated codes and make the whole table row a button.
No shared Pieces or Frame method changed.

## Default trace

LongPlaytest --here at 1c0ecd9af (source unchanged) and 185509f2e,
same laptop, Java and data. All eight CSVs byte-identical by SHA-256,
target/curbase-* and target/curfinal-*. Months 2 through 2405, 4,992,216
people at the end. Month CSV SHA-256
1274ca73bdebe09618c46122b5ed088e6f1ac913e3aebb7edeb25ba31e905358.
No ensemble due.

Repeated after the load fixes and the LND1-B merge, source 727c64928.
All eight target/cursaved-* CSVs again matched target/curbase-* byte
for byte, including the month hash and end population above.

## Load findings

OpeningPoliciesCheck on the laptop exposed a fare above the old dollar
limit on a randomly chosen Earth site. At month 1 the original policy's
slot 12 was 0.03765581268852523. The copy read 0.001294173192148921.
The saved bytes and the twins disagreed, then the applied fare differed
through months 1 and 2 (target/opening-red.log). TaxPolicy set the unit
to one before calling the capped setters. The fuel duty and fixed grant
had the same risk. A separate direct reload before play also multiplied
the network's already local fare a second time.

★ Restore the saved unit and wage ladder before applying the limits.
Keep the limits. Set the founding network dial from its saved amount,
with the opening fare in local currency as the fallback. No month has
yet charged it. NewGameCheck repeats both paths at 60, with a later
10-for-1 reform. The direct month 1 reload used to change 0.0038825196
to 0.2329511746. At month 2 the fare, fuel duty and fixed grant used
to fall from 0.0058237794, 0.0001164756 and 0.4030055320 to
0.0012941732, 0.0000258835 and 0.0895567849. All four now reload
exactly (target/direct-red.txt and target/direct-green.txt).

## Checks at the mends

On 8ff394ae7 plus CUR2, --fast passed with zero firm findings after
updating the count of UI files in CLAUDE.md (one line in, one out).
The named run on the box took 282 s, 1,030.2 s summed. All five
display checks ran on Monocle. OpeningPoliciesCheck, FirstHourCheck,
NewGameCheck, FoundingSchoolsCheck, FoundingYardCheck, UiSteadyCheck,
NewUnitCheck, MoneyReformCheck, MoneyWordsCheck, SaveFileCheck,
ReadPathCheck and PolicyCheck passed.

DenominationCheck alone was red. At one and twelve months its played
plain and reformed cities agree within 1e-9. At 120 months the gaps in
output, annual output, rent, prices, currency, treasury and bank are
6.37e-5, 1.45e-4, 3.93e-5, 1.79e-4, 2e-4, 7.92e-6 and 2.29e-4.
All seven pairs match main's 0.9.355 gate exactly. The existing HCT2
entries cover them. The underlying decade drift remains unresolved.
The named suite reported known red only. No expectation, tolerance,
save comparison or conservation check changed. The pick is ALL.

## For the manual

On Earth, choose a place to start with a local version of the country's
money. The rate is local units per US dollar in the last historical
year of the game's data. The game keeps the full rate until you edit it.
A rate of 60 gives 60 local units for US$1. At 0.5 one local unit buys
US$2. The starting resources stay the same. The city has its own code
and its exchange rate can change once play begins.

Changing the place updates the currency until you edit its name, code,
sign or rate, choose a row under More options → Currency table, or click
Dollar 1:1. That last choice is also the start on a generated world.
Name it yourself lets you set the sign before or after amounts. A code
already in use gives the city a free code from its name.

## SCH1 and LST1 merges

Merged SCH1 2812cd1db on the orchestrator's instruction. Only generated
docs conflicted. Regenerated them. On beca134361, --fast, NewGameCheck,
CurrencyCheck, FoundingSchoolsCheck, OpeningPoliciesCheck and SaveFileCheck
passed. Format 69 still reads a variable-length array. SCH1's taxPayroll
is separate. SCH1 reads a third denomination value without complaint but
would discard the quote on a downgrade and resave. Reported that to
the orchestrator. CUR2 reads both old pairs and new triples. Merged LST1
102a9f230 between review rounds, again with generated conflicts only.

## REV-CUR2 round 1

The receipt files below are in target on the laptop. Policy inventory,
code and unit-limit failures were in review-save-red.log and
review-model-red.log. The five screen findings produced eleven failures
in ui-red.txt and none in ui-green3.txt at 1280×720.

1. The policy inventory flagged [denomination[2]] on the off-par save.
   ★ Classify exactly one extra value as a founding choice, fixed for
   life. Run the same inventory on both actual array shapes. A fourth
   value would still fail.
2. XAU passed the code check. ★ Use ForeignAccounts.CODES, including
   gold, for all nine vault codes. Proved both Xauville and typed xau.
3. A rate or table pick before the city had a name left the code free
   to go from BOG to OTT. ★ Bind to the first named place in that case.
   Both ways now hold the first money while the city becomes Ottawa.
4. ★ Gold and Insane need separate openings. Insane has no vault, and
   Standard has no land bond. Compare their published interest rates
   with par and with the live debt quote. On gold the mint price scales,
   ounces, dollar value and 25% treasury cover hold. Insane owes the
   same US$98.652472 thousand. The branch's capital per branch scales
   at opening. Its actual paid-in capital arrives on the first press
   and is checked there. Omitting only scaleCityMoney(rate) in Game
   broke the mint, cover and principal comparisons at both rates.
   At 60, cover was 0.004167 and local debt 98.652472 instead of
   0.25 and 5919.148310. See mutation4-final-red.txt.
5. ★ Visit the actual automatic date at month 1801. With CPI 1 at 60
   the city drops no zero. With CPI 10 at 0.5 it drops one and gives
   the notice. Dividing by unit again at that one site broke both
   assertions (mutation5-final-red.txt). A fresh city starts at epoch
   zero even when the previous city reformed. No reform or refusal
   notice or decision at founding. First later reform raises the epoch.
6. Three 1000-for-1 reforms and one 100-for-1 at 0.5 left unit 2e11,
   below the ceiling but no offered factor fitted. ★ Require room for
   the smallest choice. Keep the existing exact-maximum explanation
   and give a separate reason below it. MoneyWordsCheck caught the
   difference. ReformDials now checks both cards above the CPI threshold.
   Its separate scratch city uses the existing constructor path. No
   new unguarded newGame caller or MoneyReformCheck exception.
7. A sign or code edit gave “yens”. Keep the table's original plural
   while the name is unchanged. Both edits keep “Bogota yen”.
8. ★ Show the local custom treasury beside Starting money in the size
   used for the card figures. At 60 the US$2 million field shows B$120M.
   A bad quote gives a dash on all four treasury amounts. The window
   and every panel fit and stay still. Refreshed the pictures including
   6-Custom.png for desk-chat. All 28 table pages still fit.
9. Enter picked nothing on a visible place search or a table row.
   Give the place search priority, then the focused button or the
   currency search. Tested all three without advancing a step.
10. Leaving with the table open retained the field listeners through
    the host. Drop the old controls on redraw and the host, globe and
    timer on exit. Checked the retained window after both table exits.

### Further failures seen while proving the mends

NewGameCheck's used-city reload once raced the three-month skip's
autosave.write.lock while copying into the destination. Await that
city's saves as well as the source's before the copy. The same files
and comparisons remain.

An Earth draw in OpeningPoliciesCheck differed on opening wages, then
on parity and saved figures a month and two months on (op-r2-red.log).
★ Preserve the exact multiplier on the saved founding wage table.
Seed unsaved constants and arithmetic tolerances by division through
the unit on both paths. With a rate of 49 the double reciprocal is
49.00000000000001. The unskilled wage came back as 4.388282459938561
against 4.38828245993856, and 28 internal figures differed. After
seeding prices alone there were still ten tolerance differences.
quote-red.txt, quote-all.txt and quote-green.txt show the stages.
The new deterministic 49 twin compares every field, every wage,
both saves and both following months exactly. Both original randomly
placed cities are still tested.

### Checks on the merged tip

--fast green, zero firm findings. On 102a9f230 plus CUR2, 14 named
checks on the box, 299 seconds elapsed, 1069.0 seconds summed, exit 3.
The same thirteen listed above plus CurrencyCheck. Thirteen passed,
including all 407 MoneyWordsCheck assertions. DenominationCheck alone
matched main 0.9.357's sixteen HCT2 lines exactly. Seven concern
shares available at the valuation floor and nine the ten-year drift.
One and twelve months pass. No new known-red row. Repeated --fast,
OpeningPoliciesCheck, UiSteadyCheck and FirstHourCheck after matching
the custom figure's font size. All green.

The eight-file default trace comparison above predates SCH1's change
to the played city. CUR2's additional conversion and constant seeding
are skipped at par. The new lower reform ceiling test is for units
between the last two powers of ten. Par reforms only reach powers of
ten. No change to the par simulation in the mends, no 80 requested.

## REV-CUR2 round 2

Nine findings passed. Number 3 still failed when quick start named
the city. Its successful answer already has the measured card, so it
skips pick(). The first search after the answer overwrote the name
before the currency kept it. ★ Bind the first nonblank name in
followPlace(), shared by both routes.

OpeningPoliciesCheck holds a real quick-start answer until the player
edits the rate to 60 or picks yen. It requires a name and a playable
card on releasing that answer alone, then searches for a place with
a different code. On 7d7ff4996 the Panshi dollar became the Bogota
dollar (PAN to BOG), and the Zamora yen became the Bogota yen (ZAM
to BOG). Both manual cases passed. On 47c793ab8 both paths preserve
the full currency and rate. See target/r3-red.txt and target/r3-green.txt.
The focused run was at 1280×720. --fast passed with zero firm findings.
OpeningPoliciesCheck, FirstHourCheck and UiSteadyCheck passed on the
box in 290 seconds. No changes to the simulation, saves or format.
