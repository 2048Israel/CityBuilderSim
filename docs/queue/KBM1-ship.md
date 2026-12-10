<!-- readiness: provisional -->
## changelog
### KBM1 — KeptCheck causes its own bond market — 2026-12-09, ready, see docs/queue/KBM1-notes.md
KeptCheck's bond pages (section 60, 62's held bond, KF63's let-go month, Search's pages and the panel's Finances) no longer depend on
the played city having a bond market: KeptBondMarket sells minimum-size native business bonds through BondMarket.issue, by the sector
with the most equity the market quotes, at its clearing coupon, until each page's premise holds, and sells nothing where it already
holds (main's city). Each issue, and the bank's new shares sold through Game.capitaliseBank where its capital is what the book lacks,
closes the books in KPB1's window at the original tolerances. On MED4's empty-market tree the 15 KBM1 rows of known-reds go green
with it (one red left there, KLB1's, known on that tree); with the plan's bond room mutated to nothing they are red. Test-only:
no model, save or screen file; the eight default CSVs unchanged by construction.
