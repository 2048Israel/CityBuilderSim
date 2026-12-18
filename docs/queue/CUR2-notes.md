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
