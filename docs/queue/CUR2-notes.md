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
