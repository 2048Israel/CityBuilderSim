<!-- readiness: provisional -->
## changelog
### {next} — WRS1, a lot's sale takes whole rows, oldest first; a seller who must cuts to the market, an owner no lower than its debts — 2026-12-11, ready, see docs/queue/WRS1-notes.md
The home market's rows no longer grow with a city's age. A lot's sale takes its rows whole, oldest first (rows
listed as long share pro rata), each paid at its own ask; every price kept, except that a seller who must sell
cuts an ask stranded over the market down to the class's market point. The estates, the leavers and the bank's
foreclosures are cut to the market whatever is owed; the spare and traded homes, whose owners live on, no lower
than what their homes owe, so no cut sells them short. Real Estate's tenanted exits keep their 1% a month. The
cut is down only, booked as markdown. KeptCheck's city on the laptop at month 1,229: 1,526 rows against main's
50,750 (604 of them traders', over the market, walking down from their debts), the month 215 ms CPU against 256. HomeRowsCheck (new) proves
the sale, the prices, the money, the saves, the cut and the floor; RES5Check 19's leaver restated to the
market; PackageCheck 8's fire comes before its three months of buying, and its burned lot's market stands six months
unsold first (the rows a sale leaves are its newest); PromisesFlowCheck 4 counts the playtest's own Construction
subsidy as a protected month; AutoBuildCheck 3 takes a sea terminal
its own port measure ordered, where its cargo pays it back (FR3's rule). Past 1,229 KeptCheck's city swings
between about 30,000 and 146,000 rows here to 7,382, mostly under the market (WRS2 queued), and past 300,000 on main;
LongPlaytest's holds two a seller. The 80-city ensemble passes every hard criterion against 0.9.316
(23 of 25 in all, R2 unmoved; two seeds' deflation spells of 21 and 14 months in the dip every seed has at
month 2,365, which main's 0.9.303 ran 16 months).
## queued
| WRS2 | A seller's rows under the market meet, so a city's rows follow its sellers, not its months. After WRS1 a seller's rows over the market are cut to it, but rows under the market neither sell nor meet: each month's intake enters at the market's point and the older rows walk down 1% a month in step, so a rising quote leaves each month's row apart for good. KeptCheck's city on the laptop swings from month 1,700 on both trees, between about 30,000 and 146,000 rows on the batch to 7,382 and past 316,000 on main by 4,731 (the batch 137,233 at 3,233, 60,933 estates' and 74,346 defaults', none over the market; main 100,600 at 1,734, over it, and 316,839 at 4,731, 48,808 over it), and the batch's month at about 7,000 people went from 172 ms CPU at 1,646 rows to 373 at 137,233. Trace the shape row by row first. It passes the filter: Jerus asked for a month that costs in proportion (12-09) | docs/queue/WRS1-notes.md section 3 (5), "Past 1,229" |
| PTW1 | A terminal of a kind already standing is ordered on what no berth takes, not on the kind's whole trade. `Ports.payingTerminal()` (Ports.java:330) chooses the largest terminal whose break-even the kind's whole sea trade reaches, the berths standing included, so once Bulk Terminals stand, any uncovered tonnes that pay back a Bulk Berth order another Bulk Terminal (REV-WRS1 r4). LongPlaytest's own run on the laptop (12-11, probe `target/wrs1/term/`) ordered 6 so on main, at 4% to 57% of the terminal's month uncovered (month 1,517 to 2,145, with 2 to 16 of them standing), and 3 on WRS1's tree. Those cities' trade grew into them within a year (the kind's berths 90% to 100% busy a year on), but the order is under the terminal's own break-even, and the advice's card and the auto-builder choose by the same function. It passes the filter: a player sees the advice and the auto-builder buy a terminal the cargo no berth takes does not pay back, which a city whose trade stalls leaves idle. SL1's first terminal (none of its name standing) is the rule and stays; PortCheck's SL1 section (:621-654) holds it | docs/queue/WRS1-notes.md section 4, "PTW1" |
## known-reds
HomePowerCheck | played to the month it opens, a House more stands | BTL1 | 2026-12-11 | WRS1's path, still red on main with HL2 (0.9.316), which dropped HL2's own row when its final model passed on the box (month 363 of 363, Houses 725 to 726): on the merge here month 362 of 362, Houses 704 to 704. Before the merge the 1930 village's builders had 1,182 points at every post and none after repairs (main's 2,464 and 214), so the House its card quotes at one month never advances: the card quotes the crews at every post while the order's month has today's crews less the repairs, BTL1's premise as HL2 filed it (docs/queue/WRS1-notes.md section 4)
