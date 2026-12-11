# TreasuryLine.java - 185 lines · 2 methods · 0 constants · model

`ham/citybuildersim/TreasuryLine.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Every kind of payment the treasury makes, and whether it is a promise.
> 
> WHY (0.7.0). The treasury's overdraft used to be an emergency note with no
> limit on it, so a broke city paid every bill it had by borrowing at whatever
> the note cost - 27-36% once its bank really paid for the paper - and
> compounded to $193 quadrillion. Now the overdraft is advances from the
> central bank, and they stop at a ceiling in months of revenue (the player's
> dial since 0.7.2, CentralBank.DEFAULT_ADVANCES_MONTHS until it is moved).
> Past that something has to go unpaid, and Jerus chose what, the night the
> rule was written: "pay promises first, cut the rest."
> 
> A PROMISE is paid whatever the treasury holds, drawing advances past the
> ceiling if it must: pensions, EI, health, the schools, the city's own wages,
> and the coupons and principal on its paper (a default is a different rule).
> Everything else is DISCRETIONARY: once the ceiling has bound, and while any
> arrears are still owed, it is paid only from cash at or above zero
> (Game.discretionaryRoom()). A discretionary line that is not a purchase and
> is refused becomes ARREARS - owed, interest-free, paid down first when cash
> returns (Game.settleTreasury()); a refused PURCHASE is simply not made.
> 
> Every payment goes through Game.treasuryPays() (the two that do not are
> named in TreasuryJournal's list), which reads these two flags and nothing
> else. A constant's sentence says why it sits on its side.

**Used by (12):** [BankCheck](BankCheck.md), [CentralBankCheck](CentralBankCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EducationCheck](EducationCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GapFundingCheck](GapFundingCheck.md), [GroceryCheck](GroceryCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LongPlaytest](LongPlaytest.md), [PrizeCheck](PrizeCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 31 | `TreasuryLine.INTEREST` | The coupons on the city's own paper, accrued through the month: a coupon is a promise, and not paying one is a default. |
| 34 | `TreasuryLine.PRINCIPAL` | Principal on the city's own paper, as each piece falls due - the same promise as the coupon. |
| 37 | `TreasuryLine.FOREIGN_INTEREST` | A dollar coupon abroad; not paying it is the default rule in Game.checkForeignSolvency(), not this one. |
| 40 | `TreasuryLine.FOREIGN_PRINCIPAL` | Dollar principal abroad, for the coupon's reason. |
| 43 | `TreasuryLine.CENTRAL_BANK_INTEREST` | What the treasury pays on its advances: a coupon to its own central bank, and remitted back to it less what reserves cost. |
| 46 | `TreasuryLine.PENSIONS` | Pensions: a promise made to people who have stopped working. |
| 49 | `TreasuryLine.EI_BENEFITS` | EI benefits: a promise made to the people out of work. |
| 52 | `TreasuryLine.HEALTHCARE` | The health service's bill: its staff and its upkeep. |
| 55 | `TreasuryLine.SCHOOLS` | The schools' bill: their staff and their upkeep. |
| 58 | `TreasuryLine.SAFETY` | The police and the prisons - the city's own wages again. |
| 61 | `TreasuryLine.CITY_SERVICES` | The utilities and transit, when they cost more than they collect: the city's own wages and running costs. |
| 64 | `TreasuryLine.STUDENT_LOANS` | Student loans lent: the ledger lent it at enrolment, so refusing the cash would leave a student owing money never received. |
| 73 | `TreasuryLine.MORTGAGE_INSURANCE_CLAIMS` | What the city's mortgage insurance pays the bank when a landlord's insured mortgage is written down (0.7.11): a guarantee, and the reason the bank weighs the loan at nothing - a claim the insurer might not pay would n... |
| 82 | `TreasuryLine.BANK_RESOLUTION` | A failed bank's resolution (0.7.14): the hole and the capital to reopen, for every common share (Game.resolveBank()). |
| 85 | `TreasuryLine.CONSTRUCTION_SUBSIDY` | The standing policy's top-up of the builders to break-even - the construction subsidy. |
| 88 | `TreasuryLine.BUSINESS_SUBSIDIES` | The standing policy's top-up of any other protected sector to break-even. |
| 91 | `TreasuryLine.STUDENT_GRANTS` | Grants to students: a policy the city chose and can owe. |
| 94 | `TreasuryLine.CITY_REPAIRS` | The city's share of the repair bill on its own buildings: work done, and owed to the builders if it cannot be paid. |
| 101 | `TreasuryLine.BUILDING_ESCALATION` | The material the crews drew for the city's own orders, at the price the month they drew it, less what the quote allowed for it (0.7.19; Game, MATERIAL AT THE PRICE WHEN IT IS USED): the material was used, so it is owe... |
| 107 | `TreasuryLine.BUILDING_OVERTIME` | The overtime premium on the city's rushed sites (0.7.22; ConstructionControl, B. |
| 110 | `TreasuryLine.LAND` | Land the city buys, from the land office or back from a sector; refused, it stays unbought. |
| 113 | `TreasuryLine.BUILDINGS` | Buildings the city orders; refused, they are not ordered. |
| 116 | `TreasuryLine.BANK_CAPITAL` | Capital put into the commercial bank: since 0.7.14 the preferred a standing bank under its minimum asks the city for (Game.acceptPreferredOffer()); refused, it is not bought. |
| 119 | `TreasuryLine.RESERVE_PURCHASES` | Foreign currency bought for the vault. |
| 122 | `TreasuryLine.BUYBACKS` | A bond bought back before it is due. |
| 132 | `TreasuryLine.FOOD_ASSISTANCE` | Food assistance (0.7.43): the vouchers the households spent at the shops this month, paid in the month of the sale. |
| 141 | `TreasuryLine.TRANSIT` | Transit's wages and upkeep (0.7.49, B9): the buses' and trains' crews and what the lines cost to keep running, struck at advanceDemographics() 6d since 2026-09-16 and paid by nobody until now. |
| 151 | `TreasuryLine.OIL_RESERVE` | Crude for the strategic reserve (0.7.85; StrategicReserve): bought in the month's crude market on the player's order, which the treasury could pay for when it was placed (Game.fillReserve()), and paid at the next stri... |
| 158 | `TreasuryLine.RESEARCH` | The research grants' bill (R3; Game.settleResearchBill()): the posts the grants bought and the laboratories they run. |
| 166 | `TreasuryLine.PRIZES` | The labs' share of a research prize (R4; Game.finalUpdateEconomy()): what a find in a field with a prize owes the Research Labs that did the work, paid into Business Services' till. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 169 | `public final String label` | The player's words for it, for the Government tab's arrears list and the playtest. |
| 172 | `public final boolean promise` | Paid whatever the treasury holds, past the ceiling if it must be. |
| 175 | `public final boolean purchase` | Refused, it is simply not made; nothing is owed. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 28 | 158 | **type** `public enum TreasuryLine` | Every kind of payment the treasury makes, and whether it is a promise. |
| 177 | 5 | `TreasuryLine(String label, boolean promise, boolean purchase)` |  |
| 184 | 1 | `public boolean accruesArrears()` | True for a discretionary line whose refusal is owed as arrears. |

