# KeptBondMarket.java - 225 lines · 11 methods · 3 constants · model

`ham/citybuildersim/KeptBondMarket.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> KeptCheck's own bond market: native business bonds sold through BondMarket.issue, by a sector of the
> city at the market's clearing coupon for it, until a bond page's premise holds (KBM1).
> WHY: the bond fixtures of sections 60, 62 and 63 and of UX11's Finances in the panel found their bonds
> on the played city's path, and on two paths (RES5's first dry run TzfBbUMG, MED4's Sk65M83w) the city
> had none: 15 lines refused their choices. searchPagesLong tried to cause its own premise, but it copied
> an existing bond's issuer and coupon, so on an empty market it sold nothing. Where the bank's capital is what the
> book lacks (MED4's path at section 62), the bank's new shares are sold first, as the model sells them. Every issue here closes
> the books in KPB1's between-month window (KeptPaperFixture.FundingWindow), at the original tolerances.

**Uses:** [Game](Game.md) (10), [FundLedger](FundLedger.md) (8), [CorporateBond](CorporateBond.md) (7), [KeptCheck](KeptCheck.md) (6), [BondMarket](BondMarket.md) (4), [KeptPaperFixture](KeptPaperFixture.md) (4), [MoneyAudit](MoneyAudit.md) (4), [Bank](Bank.md) (3), [Sectors](Sectors.md) (2), [FundView](FundView.md) (1), [SectorBooks](SectorBooks.md) (1), [Sector](Sector.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (1):** [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `KeptBondMarket.LASTING` | `Math.max(2, KeptCheck.IN_THE_PANEL)` | The bonds a page needs on the market that outlast its watch: section 60 opens the book of the two that fall due last, the panel IN_THE_PANEL's. |
| 23 | `KeptBondMarket.LASTS` | `CorporateBond.TERM_MONTHS / 2` | The months a bond must still run to count as lasting: half a term, past every watch a bond page plays over it (62's two months, 63's SETTLED_WATCH). |
| 26 | `KeptBondMarket.MOST_ISSUES` | `200` | The most issues one call sells: a market that cannot fund the premise is a red line, not an endless loop. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 210 | **type** `final class KeptBondMarket` | KeptCheck's own bond market: native business bonds sold through BondMarket.issue, by a sector of the city at the market's clearing coupon for it, until a bond page's premise holds (KBM1). |
| 17 | 1 | `private KeptBondMarket()` |  |
| 29 | 5 | `static int lasting(Game g)` | The bonds on the market that run past LASTS months. |
| 36 | 8 | `static boolean heldOutside(Game g)` | Whether a lasting bond is held by the world or the bank and not by the fund: one the fund's hand can be sold (KF63's seller). |
| 46 | 3 | `static int listed(Game g)` | The securities the fund's Search lists with nothing asked. |
| 55 | 3 | `static boolean holds(Game g, int bonds, boolean outside, int listed)` | A bond page's premise, only what the page uses: `bonds` lasting bonds (section 60 and the panel LASTING, Search, 62's buy and KF63's seller one), where `outside` one the world or the bank holds and the fund does not (... |
| 63 | 18 | `static String issuer(Game g)` | The issuer: the sector with the most equity on its books (corporate bonds are the large firms' paper), first among those the market quotes a funded minimum-size coupon, else among all with books; null when no sector h... |
| 83 | 3 | `static boolean quoted(Game g, String key, double face)` | Whether the market quotes `key` a funded coupon for an issue of `face`: its bids at the book's ceiling fill it. |
| 88 | 12 | `static String bids(Game g, String key, double face)` | The book a minimum-size issue by `key` would meet at its ceiling, each bidder's part, and the bank's reasons: why it fills or not. |
| 110 | 23 | `static double bankRoom(Game g, String key, double face, String at)` | The bank's room for one issue, caused where the bank's capital is what the book lacks (MED4's path at section 62, m2397: equity 9.146e14 against a target of 1.179e15). |
| 140 | 26 | `static int cause(Game g, String at, int bonds, boolean outside, int listed)` | Issues until the premise holds (holds(g, bonds, outside, listed)), each a minimum-size issue of issuer(g) at its quote, the bank's room caused first where it is what the book lacks (bankRoom); the number sold. |
| 172 | 53 | `static CorporateBond issue(Game g, String key, String at)` | A normal minimum-size issue by `key` at the market's quote, paid by native bidders, its proceeds credited once as Game.sectorInvestor() credits them, and the books closed around it; null when the market quotes the iss... |

