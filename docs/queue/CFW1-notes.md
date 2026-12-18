# CFW1 — Care fee waiver

## Reproduction

Main 15c8d0293 (0.9.359), HealthCheck on the box. MED2 §7 excluded
OFF_EI and UNHOUSED from the rich city's full-payment claim in sections
14 and 15. The exclusion alone no longer gives a reliable test. At months
67 and 68 the town had 0.039838 and 0.012148 OFF_EI households with
16.1757 and 16.1295 to spend against baskets of 0.009750 and 0.009757.
Both paid in full. Nobody had lost their home.

I took section 15's month 67 save twice, left a third of claims on EI,
exhausted a third and put the last third out of housing. Draining only
the unemployed left the two groups with 0.01823 and 0.01921 as stocks
followed people into those cells. So both twins use section 13's drain
before month 68, including the closed card lender. The premium is zero,
fees at the founding scale. Both run the unmodified month.

| Month 68 | Households | Spendable | Basket | Bill skipped | Paid |
|---|---:|---:|---:|---:|---:|
| On EI | 1.693130 | 0.0002018372 | 0.0097572081 | 0.0005500017 | 0% |
| EI run out | 1.705278 | 0.0002151663 | 0.0097572081 | 0.0005500017 | 0% |
| Lost their home | 10.641217 | 0.0001169831 | 0.0097572081 | 0.0008061728 | 0% |

Both priced out 573.446590 places and collected 1.906618915 of
2.527565241. Both claims for full access in the second twin failed.
Household.affordCare adds the bill already charged back to spending
power, sets food aside first and caps access at what the balance buys.
The two eligible groups had nothing left. The on-EI group gives the
same shortfall outside the test of eligibility.

★ Offer an on/off waiver for exactly the two groups in MED2. Leave it
off at founding and on older saves. A mayor who set the fees to finance
care keeps that budget until choosing to cover them. Even in the same
status a household may have savings, as the first run shows. The waiver
covers the whole treatment fee for those groups regardless of savings.
