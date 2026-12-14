# FWR1 - the fund's warrants on the bank: a false figure that moves real money

Found in Jerus's own city (2026-12-14, desk chat: "see the bug in the revenue thing"). Before the launch and at the front, as it moves money: the orchestrator started it the same evening, on Claude, ahead of BNK1 (BNK1 builds on it). Below, desk-chat's mail, verbatim (20261214-193623-749).

---

A false figure in Jerus's city that can move real money. Government > Overview, month 145 of his 0.9.337 city, treasury -$61.9k, owed $16.8M: "The government holds 194329910.9 years of its revenue · idle cash", with three ways to give money back under it. His words (2026-12-14, desk chat): "see the bug in the revenue thing". Picture: C:\Users\Jerus\Documents\Civic Ledger\taxes-and-wealth-2026-12-14\government-wealth.png. Read in the code and in his log.txt; nothing was run and his save was not opened.

CAUSE: the fund's warrants on the bank.
- Bank.issuePreferred(): warrantShares = WARRANT_SHARE x par / last month's price. The bank's share was at its floor, so each of five purchases (19:18:13 to 19:19:39) wrote warrants on 388 to 435 billion shares at a strike of "$0.000k", 2.04 trillion in all. The bank's shares then split 10 for one twice (19:20:00, 19:20:25), which is 204 trillion.
- Once the bank was recapitalised its share came back to an ordinary price. Game.fundWarrantsValue() marks them at that price, undiluted. 194.3M years of roughly $1.1M to $1.2M a year is about $220 trillion, which is about $1 a share on 204 trillion. The sizes match. I did not read the share price itself.
- GovernmentPlayer.fundHoldingsAtBook() (YTR1) already says this: "their mark is what spiked: Game.fundWarrantsValue() read 2.4e9 to 2.2e11 in seed 10 over m270-m414 ... marked undiluted at the quote". The test player got a way round it. The player's screens did not.

WHERE IT GOES (read): GovernmentView's years, band and the three ways back; the "idle cash" alert in the header and its letter; Game.fundValue(), so the fund's page, the finance sheets, the city balance, the history series and the room for loan packages.

REAL MONEY (read, please check first):
- Bank.repurchaseWarrants(): when no preferred is left, the bank buys the warrants back at that value, from spare capital and then by offering new shares for all the rest, to the households first. His bank has repaid two of the five blocks tonight ($95k and $93k), so this is close in his city.
- TreasuryFund.payTransfer(): at any dial but "what it earns", the transfer is struck on that value and takes the fund's whole cash.
- exerciseExpiredWarrants(): at expiry the city would take nearly the whole bank.

WANTED: warrants that cannot be worth more than a fair part of the bank. Yours to choose how: value them diluted, cap their count against the shares out, a strike that is not a floor price, or some of these. Cities that already hold such blocks have to come right too, his included. Then the test player's way round can read the same figure as the screens. Also the sentence for a government in debt: with the figure right, his is about 12 or 13 years of revenue in the red, and "holds -12.6 years" is not plain. "Owes 12.6 years of its revenue" is.
Suggest before the launch and near the front, since it moves money. If it fits BNK1, your call.

## His question is the test (2026-12-14, desk chat)

Added by the orchestrator from desk-chat's mail 20261214-194116-770. Jerus: "is the bank even worth 300T?" desk-chat:

2. THE BANK: his question is the test. No: the city makes $4.64M a year and the bank asks for about $90k at a time, so nothing the city holds in the bank can be worth trillions. Please make it an assertion: everything the fund holds in the bank (rescue shares, preferred and warrants) is never worth more than the bank is, at any price, through any split, and after a recovery from the floor.
