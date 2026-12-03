<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-HO4-d8U9hvwS -->
<!-- readiness: provisional -->
## changelog
### {next} — HO4, the credit levers on Policy — 2026-12-03, ready, see docs/queue/HO4-notes.md
The rules the city's bank lends to households by are the player's: `CreditRules` (new, the bank's, saved in `DataSave`, no format
bump, an old save at the defaults) holds the card's rate cap and minimum payment, the stress test's add-on, GDS and TDS, the
minimum down payment and the amortization, each starting at the constant HC1 and HO1 were built on. The households' month reads
the card's two, the home market the loan's five (`HomeLoan.Terms`, closings and contracts, copied once a month); a loan already
made keeps its amortization. Policy's Bank rules page gains "Lending to households": a Ladder per rule in today's style and what
they make of a card and a first home today (`PolicyPreview.creditAt`). L9, the mortgage stress test (2016), enters
`research.json` as a Policy lever open from the founding. At the defaults the 2,405-month playtest's eight traces are main's to
the byte; each rule moves its mechanic by its constant (`CardCheck`, `HomeMarketCheck` 44, `PolicyPreviewCheck` 11,
`SaveFileCheck`), each shown red by mutation, and a market played under every rule moved conserves money. LP1's retention lever
is LP1's (LP1-R).
## queued
| LP1-R | LP1's retention lever, a line LP1 adds (spec C6: the share of a sold package the bank keeps, set on Policy, 0 to 100%, 5% by default; insured packages need none): one `CreditRules` dial appended after AMORTIZATION and its card on `CreditRulesPane`, built with LP1's packages, not a batch of its own (HO4, 2026-12-03) | [spec-credit-housing §5 C6, §7](docs/studies/spec-credit-housing.md#7-proposed-batches) |
| UC1 | A binding card cap rations credit (after HO4; found by REV-HO4, 2026-12-03): under a cap below the bank's own price for a borrower, `Bank.cardAccess` and `Household.cardAccess` still lend to everyone; real lenders stop lending to the riskier borrowers they cannot price (Rigbi 2013, Benmelech and Moskowitz 2010, Cuesta and Sepulveda): access falls where the price is over the cap, by tier or by months owed | [UC1](docs/queue/UC1.md) |
