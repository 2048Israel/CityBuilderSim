<!-- readiness: provisional -->
## changelog
### {next} — LP4, The player's hand on loan packages — 2026-12-10, ready, see docs/queue/LP4-notes.md
The fund's page has THE BANK'S LOANS: what the bank sold this month of each kind (insured mortgages, uninsured
mortgages, card balances), what the fund bought at what price per 100 and what went abroad, what the fund holds of
each, and the room its rule has left for insured loans (10% of its worth less the loans it holds). The player orders
a kind for next month's sale: it buys ahead of the rule at the fund's own price, where that is at par or better or the
bank is short of capital, its cash held until then; what the sale does not take is dropped, and Cancel withdraws it.
Insured loans bought by order count against the rule's room; the order is held to the fund's cash, not to the room, and
the ticket says it can take the fund past its share. The card stands on the loans' own page too. Before,
the only order was of any kind and the month's insured sale took it first (REV-LP1 P2-9). The orders by kind are
saved beside LP1's (no format bump). The default playtest's eight trace CSVs are byte-identical to 0.9.309's: no 80
owed. PackageCheck 9 and 10 (the hand played), FinancesPanelCheck 17, SaveFileCheck's LP4 lines.
## queued
| LP5 | The fund's bid on THE BANK'S LOANS (LP4's pictures, 12-09): the book keeps a price only for a sale (LoanPackage.Book.monthPrice), so where the fund's own price is under par (a city whose rates stand above the world's) and the bank is not short of capital, the player's order is dropped unfilled while abroad takes the loans, and the card cannot say why; keep the fund's bid by kind each month (saved or not, its call) and say it on each row ("the fund's price 98.40, under par: abroad took it"), with its check in FinancesPanelCheck 17 | [LP4 notes, Pictures](docs/queue/LP4-notes.md) |
