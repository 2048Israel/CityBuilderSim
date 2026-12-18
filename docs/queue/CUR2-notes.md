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

★ Reserve the codes in the world file (including past moneys) and the vault
eight. Try later letters, then the old X pad, then free suffixes. A reserved
entry in the code box takes the city code, while the model still refuses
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
