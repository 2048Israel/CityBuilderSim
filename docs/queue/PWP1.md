# PWP1 - the short grid in a played city, with HDY1's household draw

From parked 2026-12-19 to a free lane (Jerus 12-18 ~15:40: "Then expand the
queue"; 12-17: "go full throttle"). Two parked rows in one batch, as XC1's
study asks ("Resolve the level-2 PW8 finding through PWP1 with HDY1"). PWP1
owns electricity supply, dispatch and price against income; HDY1 owns the
households' draw. This batch also comes before Jerus's own XC1 (the balance
pull without the cap): `docs/studies/spec-xc1.md`, "The power finding must
remain an admission condition", makes this XC1's admission condition.

## What is wrong (the parked rows, verbatim)

**PWP1.**
The short grid in a played city (PW8's reality check): main's 1900 playtest's wires carry the founding 10 MW, no Substation built, against an 11.4-11.8 MW draw, so 4 of its 6 half-blocks are short from 1964 at 175-202¢ a kWh and the struck book serves .87-.91 of the load; the Diesel Station (19 MW, its offer 41.56¢ a kWh in 1964 and 16.10¢ in 1979) is never run (on PW8's merge with 0.9.304 it is the dearest plant that ran in every month of 1999-2024); the works, offering at nothing, are paid VOLL for what they sell, and the free founding grid serves 75% of the kWh; the struck price is 111-416¢ a kWh from 1969, about 100 times a home's real one, and every sector pays it. Trace why the grid stays short and the Diesel Station idle. The homes' tariff measured on PW8's 1999-2024 at the dearest standing offer, 3.15-7.38% of the households' spending, and two other rules scaled from it: at the kWh-weighted offer of the plants that ran 0.97-2.22%, at the kept cost 0.91-1.90%; the wires 14-35% of the rule

**HDY1.**
The homes' draw at today's customer and the electrified share (PW8 folded the early draw in: a 1900 city's home draws its building's draw times the year's US customer over today's, EIA's 10,791 kWh a year, to December 2000, notes §11 and §12): from then a home draws its building's own, a House 720 kWh a month. Before the fold the 1900 playtest's homes were served 311-373 kWh a household a month before 1950, 7 to 16 times a US home's (22 in 1912, 46 in 1930), and 165-308 after, a fifth of today's 860. LongPlaytest's band floor is 1% for the draw alone (`HOMES_POWER_SHARE_LOW`: 212-273 kWh a home a month in 1999-2024 against a real home's 899, EIA 2022; on the merge before the last mends, another path, 321-365, and 9 years past 4%, which the median band passes, PW8 notes §8): when the draw is real the band returns to every year at 2-4%. At a real draw PW8's tariff (the offer of the dearest plant that ran) would put the share at 7.38-14.29% (the playtest prints it beside each year), so weigh the price level against income too, with PWP1

**XC1's seed 2** (`docs/studies/spec-xc1.md`): the uncapped run's home power
share above the band, the study's two controlled fleets (ordinary coal
2.28%, diesel 3.97% of a common spending benchmark), and its rule: "A diesel
label or division by kept-cost markup grants no exemption."

## What

1. **Step 0, on main.** Reproduce the short grid in the 1900 playtest and in
   XC1's seed-2 fixture, with months and figures in the notes. Trace why the
   wires stay at the founding 10 MW with no Substation, and why the Diesel
   Station stays idle while the struck price sits about 100 times a real
   home's. The builder settles the cause from the source; the brief's
   account may be wrong.
2. **Mend the cause in the model** (supply, dispatch, the wires, or the
   auto-builder's orders), so a played city that grows past its founding
   grid builds or runs what a real utility would.
3. **HDY1, the households' draw:** a home draws what a real home of its
   year draws (EIA's customer series, cited), not a fifth of it.
4. **Price against income:** home electricity's share of spending in the
   ordinary-grid band (1-4%), checked against the played case's actual
   tariff components and an independent comparable ordinary-service
   control, as spec-xc1.md sets out. Restate LongPlaytest's power bands
   (`HOMES_POWER_SHARE_LOW`, `_HIGH`, `_CEILING`) only if reality says so,
   and cite it.

## Done means

- Main's 1900 playtest is no longer short for decades. The struck price is
  in a real range (cited), and the Diesel Station or the city's other plants
  run when the grid is short.
- Every accounting identity holds: the money audit, MoneyCheck, the
  conservation checks, and HomePowerCheck's assertions (168 on spec-xc1's
  prototype), none weakened.
- The trace moves: run an 80 and judge it (`docs/contract.md` 4).
- XC1's seed-2 fixture re-run: its power share after the mend, and XC1's
  admission stated as met, or what remains.
- No save format raise unless an old save would read wrongly (main is at 69).

Never: retune the exchange rate to hide a power figure, soften a check, or
add a dial without its sentence. Not this batch's: XC1 itself (its own
parked row after this), uranium (PW4), the manual, Steam. Queue no rows.
