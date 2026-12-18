# GapFunding.java - 147 lines · 16 methods · 2 constants · model

`ham/citybuildersim/GapFunding.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> How the gap past the cash is paid on the page every "on credit" button opens (UX16): on the overdraft, by a bill or a bond for the gap
> at the term the card's dropdown names, each quoted with its rate and what it costs a month by the model's own doors, and booked by them.
> 
> WHY (UX16, 2026-12-03). Jerus, 2026-11-27: the page a short order opens "should also be updated and show a few more options atleast
> no?", and "a quick (change duration) dropdown or something". Build's funding page and the land office's offered a 20-year bond and a
> 6-month bill for the gap and nothing else, each page quoting them its own way; the brief took the gap to go on the overdraft, but no
> player order ever did - the overdraft was the month's bills' alone. Now both pages read one model: the overdraft as far as the central
> bank advances (Game.overdraftRoom()), a bill of 3, 6 or 12 months and a bond of 5, 10, 20 or 30 years, each figure Game's own for the
> same terms (the borrow screen's, Borrowing.quote(), for a bill's cash or a bond's face), and today's two cards at today's terms.

**Uses:** [Game](Game.md) (9), [Auction](Auction.md) (6), [Borrowing](Borrowing.md) (5), [DebtQuote](DebtQuote.md) (3), [MoneyDraft](MoneyDraft.md) (2), [CentralBank](CentralBank.md) (2)

**Used by (13):** [BuildScreen](BuildScreen.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GapFundingCheck](GapFundingCheck.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapWaitCheck](MapWaitCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [PagePictures](PagePictures.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 25 | `GapFunding.Way.OVERDRAFT` |  |
| 25 | `GapFunding.Way.BILL` |  |
| 25 | `GapFunding.Way.BOND` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 19 | `GapFunding.BILL_MONTHS` | `{ 3, 6, 12 }` | The bill's terms the funding page's dropdown offers, in months: Jerus's 3, 6 or 12 (UX16), Game.BUILD_NOTE_MONTHS among them. |
| 22 | `GapFunding.BOND_YEARS` | `{ 5, 10, 20, 30 }` | The bond's terms the dropdown offers, in years: Jerus's 5, 10 or 30 (UX16), and Game.BUILD_BOND_YEARS, the term the page has always offered. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 134 | **type** `public final class GapFunding` | How the gap past the cash is paid on the page every "on credit" button opens (UX16): on the overdraft, by a bill or a bond for the gap at the term the card's dropdown names, each quoted with its rate and what it costs... |
| 16 | 1 | `private GapFunding()` |  |
| 25 | 1 | **type** `public enum Way` | The ways the page pays the gap that borrow: the overdraft and the two kinds of paper. |
| 33 | 14 | **type** `public record Quote(Way way, int term, double gap, double rate, double monthly, double room, DebtQuote pape...` | One way to pay the gap, quoted. |
| 36 | 1 | `public MoneyDraft sum()` _(in GapFunding.Quote)_ | The gap as the sum it was quoted in: the money's epoch when the quote was struck (REV-CUR1 delta 4). |
| 39 | 1 | `public Quote pressedIn(int press)` _(in GapFunding.Quote)_ | This quote as a press lets it go: the older of its epoch and the press's (REV-CUR1 delta 5), so a press taken before a reform raises nothing. |
| 42 | 4 | `public boolean covers()` _(in GapFunding.Quote)_ | The overdraft pays the gap when its room holds it; paper when it raises the gap. |
| 49 | 7 | `public static int[] termsInMonths(Way way)` | The terms a way's card offers, in months (REV-WGB1: the shorter of them are the only terms its credit line may name as cheaper): none for the overdraft. |
| 58 | 7 | `public static int defaultTerm(Way way)` | The term a card opens at, today's (UX16: a one-click order behaves as it always has): the bill's BUILD_NOTE_MONTHS, the bond's BUILD_BOND_YEARS. |
| 67 | 3 | `public static int[] terms(Way way)` | The terms the dropdown offers for this kind of paper, in its own units; none for the overdraft. |
| 72 | 5 | `public static boolean offered(Way way, int term)` | True when this term is one the dropdown offers for this kind of paper. |
| 79 | 6 | `public static Quote overdraft(Game g, double invoice)` | The overdraft for an order of this invoice: what it adds past the cash, the room left, the advances' rate and a month's interest on it. |
| 87 | 4 | `public static Quote bill(Game g, double gap, int months, Auction.Cap cap)` | A bill for the gap at this term and cap: Game's own quote (quoteTBill(), the borrow screen's for a bill of this cash), the lot the page has always used. |
| 93 | 4 | `public static Quote bond(Game g, double gap, int years, Auction.Cap cap)` | A bond for the gap at this term and cap: Game's own quote sized to raise it (quoteLongBondForCash()), the lot the page has always used. |
| 99 | 3 | `public static Quote paper(Game g, Way way, double gap, int term, Auction.Cap cap)` | The paper at this term: a bill's months or a bond's years. |
| 108 | 8 | `public static String issue(Game g, Quote q, Auction.Cap cap)` | Issues the paper a quote is of, for its gap, term and cap through Game's own door - the same call that struck the quote, so what is booked is what was quoted - and returns Game's receipt; the overdraft issues nothing ... |
| 123 | 6 | `public static boolean issueThen(Game g, Quote q, Auction.Cap cap, Runnable then)` | The paper and what it pays for, as one (REV-CUR1 delta 4, 1 and 2): the quote's paper issued, then the order or the purchase run - or, when the quote was struck before a reform, neither, with the one line in the inbox. |
| 131 | 7 | `public static String name(Way way, int term)` | "6-month bill", "20-year bond", "the overdraft". |
| 143 | 4 | `public static Borrowing.Ask moreAsk(Game g, double gap, int years, Auction.Cap cap)` | The borrow screen's ask for the gap (UX16's "more…"): a bond at this term whose sale raises the gap, the ask the screen's own "cover the gap" sets (Borrowing.raising()), at this cap; the gap itself when nothing is short. |

