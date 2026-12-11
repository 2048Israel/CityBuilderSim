<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-HL2-grHezX6t -->
<!-- readiness: provisional -->
## changelog
### {next} — HL2, the households' own faults mended — 2026-12-10, ready, see docs/queue/HL2-notes.md
A family whose savings cover its card debt now repays it and is not declared bankrupt, shut out of
credit or sent away: per household, bankruptcies and the families leaving over them fall by 34% and
50% on two seeds. A sale nobody paid for is no longer a sale: what the households were billed and
could not pay goes back to whoever billed it, where before it was money made from nothing. It falls
on the shopping first, as a family in distress pays the rent or the mortgage and cuts the food (a
homeowner whose income covers its mortgage is no longer counted behind on it): the shops take back
the shopping and the petrol, and past it the landlords the rent and the parking ("Sales nobody paid
for" on their statements), the bank its fees, the utility the power, and the city its own fees and
fuel duty (a spending line of its own, "Fees nobody paid"); the card's unpaid interest stays on the
card, late, and a student instalment on the loan; the tax comes back only on what was taxed. The public pay, pensions and wage tax reach the
households as the month struck them, a bond's holders follow the families who hold it, and the fuel
duty reaches the households' books in step. The households' own lines are held at nought every month
of the long play, and the eight lines no measured city struck each have a caused month. The
80-city ensemble passes every hard criterion against 0.9.309 (23 of 25 in all, R2 unmoved): the
cities on autopilot end larger, and fewer of their banks fail. Early on they are smaller: in December
1910 (month 120) 0.87 times the size they were on the four builds before (16 seeds), 0.93 times
main's over 32 seeds replayed, and 0.97 times by month 240. Most of it comes from the families who
now repay their card debt out of their savings: with that alone switched off, the month-120 cities
are 1.14 times as large.
## cost
No rise: 18.56 yardsticks a month (103.2 ms) on the box in the ALL dry run on 61bd72969 against main's 26.42 (161.7 ms, 0.9.314); 17.18 on the first dry run, 67606461e. The fall is not isolated: the city is another one (3,315,885 people and 473 home-market rows at m2405 against 4,404,729 and 7,299), and nothing here was made for speed.
## queued
| HSV1 | A family solvent on its home, shares or bonds is not discharged. HL2's ★2 (Household.chargeOff) tests the savings alone, so a family whose savings fall short of its card debt but whose property covers it is still declared bankrupt, shut out and sent away; the People page counts it. Canada's Bankruptcy and Insolvency Act (s. 2) admits only an "insolvent person": one who cannot meet obligations as they fall due, or whose property at a fair valuation would not pay them all; a family with the property sells or borrows against it first. Found by REV-HL2 (P3), outside HL2's brief | docs/queue/HL2-notes.md, the review |
## known-reds
KeptCheck | Lending in the panel, the families' two books: ...the scroll is where it was put after every month | KAN1 | 2026-12-10 | Main's foot hold (GSS1), the slide KAN1's row names (REV-GSS1 1: a foot place slides by a row above the window), not HL2's code: on HL2's path Retail's firms default at m7388 and its row comes into WHO OWES IT in Construction's place, 57 px taller (the list's foot 719 -> 776 px), wholly above the window (2275-2990 of 2990); the place went 2275 -> 2332, the new foot, every word in the window 57 px lower with it (Retail's price row 2428 -> 2485). Traced on the box with the page's landmarks each month.
KeptCheck | Lending wide, the families' two books: ...the scroll is where it was put after every month | KAN1 | 2026-12-11 | The panel's foot slide above, on the wide page: on HL2's final path at m7389 the foot place went 1769 -> 1841 px (+72), to the page's new foot (the panel's at m7383, 2401 -> 2432 px). Main's foot hold (GSS1), the slide KAN1's row names (REV-GSS1 1), not HL2's code. The panel's was traced (m7388 on REV-HL2 r2's path: all 57 px grew in WHO OWES IT, above the window); this one is the same page's and was not traced apart.
KeptCheck | KPB1: nonbank subscriptions start after a completed solvent below-floor loss | CKP1 | 2026-12-11 | KeptPaperFixture's premise, not HL2's code: its third RE loss month (m1132 -> 1133) is sized to leave the bank solvent under CAPITAL_MINIMUM's floor, but on HL2's final path the month's own settlement raised bank capital at home (getCapitalFromHome 46,838 at m1133 against 0 at m1132) and the bank closed at 4.70% of its weighted book (17,377 of 370,082) against the 4% floor, the 64,848 loss notwithstanding. Households buying a bank's new shares is reality; the fixture must cause its shortfall in its own month (CKP1's scope). Green on REV-HL2 r2's path.
KeptCheck | KPB1: after the RE write-off month the solvent bank is below even CAPITAL_MINIMUM's floor | CKP1 | 2026-12-11 | The same premise as the row above, read again after the nonbank purchases.
KeptCheck | KPB1: sizing only the issuer leaves the real positive bank under-floor with zero paper room | CKP1 | 2026-12-11 | The same premise as the rows above, read with only the issuer sized.
CausesOfDeathCheck | 1951: adults die within 40% | HDT1 | 2026-12-11 | The default city's path on HL2's households, smaller and with thinner care in December 1951: 2,697 people against main's 3,992, senior care 3.3% against 14.9%, general care 0.655 against 0.795, 38% priced out of care against 22%, the sick 28.4% against 25.5%: the default city's care, which ELDERS_1951_ABOVE's note names (both cities' dead are unburied at the 0.15 cap, so that is not the gap). Which of HL2's flows moved the path is not isolated; not the treasury (-1,749 against main's -3,605), nor the fees the city gives back (141 in all by then), and the households' own lines are nought there (+80.1% against main's +37.9%)
CausesOfDeathCheck | 1951: seniors die within 50% | HDT1 | 2026-12-11 | Follows the adults' line: the same thinner care (+51.1% against main's +34.7%)
CausesOfDeathCheck | 1951: elders die within 25% under and 40% over | HDT1 | 2026-12-11 | Follows the adults' line: the same thinner care (+48.4% against main's +25.6%)
