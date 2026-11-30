<!-- readiness: provisional -->
## changelog
### {next} — KT2, the Sectors list's kept month — 2026-11-30, ready, see docs/queue/KT2-notes.md
The nightly of 2026-11-29 read the Sectors list's kept month at 47.1 ms against KEPT_SECTORS_MS 18, from 6.16 on 0.9.215.
On the quiet gate box 0.9.215 reads 5.3 to 5.7 ms, RES3 (0.9.216, the next merge) 46.0, main 65.9 to 71.6. Each card shows
its sector's word, and asked `BuildCard.sectorInvestors()` for it, which weighed every market building of the sector; the
first-month line asked again. Since RES3 weighing a home is the whole housing forecast, run again for each of the
landlords' 14 forms: 2.1 ms each, 30 ms a list, twice a draw (1,012 of the profile's 1,077 samples). The word weighs nothing
now: `sectorInvestors()` reads what the sector filed and what is on its sites, and `sectorBuildings()` weighs each building
for the Investors page, which shows it. The list's kept month is 3.0 to 3.7 ms, budget 18 unchanged. The list and
each sector's Operations and Investors pages are node for node and pixel for pixel as before (308 drawings); the trace's
eight md5s are main's. BuildCardCheck section 8 and KeptCheck section 47 count the weighings. The landlords' Investors page
and the Homes cards still pay one forecast a home: KT3.
## queued
| KT3 | One housing forecast a draw, not one a home: the landlords' Investors page, the Build tab's Homes cards and the investors' statement weigh each of the 14 homes on a `HousingMarket.forecast()` of its own (2.1 ms each on the box, 30 ms a page; KT2) | [KT3](docs/queue/KT3.md) |
