<!-- readiness: provisional -->
## changelog
### {next} — HO2, Owners through life — 2026-12-07, ready, see docs/queue/HO2-notes.md
An owner whose stage of life changes now trades its home. When the young turn 35 or a couple retires, the homes they
bring into the new stage are weighed against the door that stage would choose. Where it has more bedrooms the owners trade
up, where fewer, down. Those who can buy that door at its quote, their home's equity put down beside their savings under the
city's lending rules, seek a home of that size, and those who buy one put the old home up for sale, as a mover lists once
it has its next door, under a new kind of seller, a trade (HomeMarket.Kind.TRADE). It is listed from the next month and
closed when a buyer funds it: the loan is paid first and the rest goes to the cell's savings (MoneyAudit's
HomeSaleProceeds). An owner who cannot buy, who finds no door that month, or whose home is worth less than it owes, keeps
it. Estates and leavers already sold through the market (HO1). HomeMarketCheck section 45 proves the trades on a live
village, every month audited and each guard red by its own mutation; it is red without them. No saved field, no format bump.
## pending
| HO2-A | Owning outright ({next}): every owning position still carries a loan, since a new buyer's loan blends into its cell's average; R1g-H's record has 31-46% of owners mortgaged. Recommended: (b) prepaying from savings above a buffer, a few per cent of the balance a year; or (a) positions by vintage | a change to HO1's books that moves the playtest; not in HO2's design | [HO2 notes 6](docs/queue/HO2-notes.md) |
## queued
| HO5 | HO3, the screens, split from HO2: the Household money page's tenure and home market (price, price over income, sales, months for sale, the stage traders) and the Bank tab's card and mortgage books, through Kept, on REU1's HousingView extended where a figure is missing (the study's HomeMarketView is that view) | [spec-credit-housing §7](docs/studies/spec-credit-housing.md#7-proposed-batches) · [HO2 notes 5](docs/queue/HO2-notes.md) |
| KCP1 | UI: KLB1's class on the construction page (fold it into KLB1 if KLB1 builds the general fix). On HO2's path KeptCheck 41's construction page at month 1316 keeps a hidden Region (#e6edf3) at 3 x 20, (1141, 13), and the hidden empty Plex Mono label after it, where a fresh page lays them out at 0 x 0, so the kept page's signature differs at 25 months while the picture is the same (3 of 3 months). The fix comes with a caused fixture, red on main; the laws stay as they are | [HO2 notes 8](docs/queue/HO2-notes.md) |
## known-reds
KeptCheck | the kept page's signature equals the new page's at every month (25 differ) | KCP1 | 2026-12-07 | HO2's stage trades move KeptCheck's played city (LongPlaytest.probeTodayCity) from its first decade, the first trades (trades() is the only behaviour HO2 changes: the 1900 playtest with it taken out is main's to the digit), and at month 1316 section 41's construction page keeps a hidden Region at 3 x 20 and a hidden empty label after it that a fresh page lays out at 0 x 0; the same picture at 3 of 3 months; latent in the kept drawing (KLB1's class), HO2 touches no construction-page file
KeptCheck | ...and the next kept draw sets it right again | KCP1 | 2026-12-07 | Follows the line above: section 41's signature never matched, so the next draw after the one figure made wrong cannot set it right either
