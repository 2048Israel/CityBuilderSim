# MKT1 — price the debt market before drawing a page

## What the page was doing

[SPD1](SPD1.md) ends with this change to the simulation. The starting
point is c66a9cade. The unchanged fast build passed with zero firm
Stale findings and 262 soft ones.

[UX20](UX20-notes.md) observed the Finances hub at month 6,097. Borrow
at home showed 9.66% before making the rollover card and 9.71% after.
The press had changed the treasury balance after the last market price.
Asking for the plan called a bill quote which handed the new inputs to
the market. The hub worked around this by making the last card first.

A domestic auction preview, a call spread or saving, the book, a
buyback preview, the effect of borrowing and a building's lifetime
rate also reached a write. Some updated the cached short rate too.
Even reading the minimum issue size used the tax calculation that
posts wage taxes and contributions. The tax calculation already has a
read-only form, EconomyManager.getTaxIncomeNow.

## The two month methods

Game.nextMonth runs the calendar, the rollover and settlement around
SimulationEngine.simulateMonth. CalendarCheck also calls the latter
directly without advancing the calendar. The full press prices inputs
after the economy update for settlement, strikes the cost of funds and
rate later for capital flows, then revalues foreign debt, closes the
treasury, reports the month, records history and may autosave. A price
before revaluation or before the last treasury changes can still
leave those readers with different figures.

★ Keep the opening inflation and expected inflation on which the
month's curve was struck. A closing price needs the final treasury,
output, tax and book. Reconstructing the opening expectations from
the price index at close would lose information. The existing save
already carries all seven figures.

## The finding in the harnesses

The first run used the original model at c66a9cade. BorrowCheck sold a
short domestic bill, let it mature with the treasury overdrawn, and
saw the city roll it. Before any preview the ledger still priced zero
overdraft. The city was short 1,294.1548607892655. Its posted short rate
was 3.076289778469086% and pricing the closing debt gave
3.1050798258104043%. GDP, tax, advances and the opening expectations
agreed. Another sale left a real bill in the next plan.

★ Reading in both orders catches a disappearing or changing figure.
It can miss a write when two prices happen to be equal. BorrowCheck
also installs a distinct price before each read, compares the whole
saved market bit for bit afterwards, and restores the actual price in
a finally block. The rollover plan, bill quote, borrowing effect, book
desk, book line and building lifetime rate each overwrote the probe.
Together with the two closing figures these gave eight failures.
CalendarCheck separately caught the stale price on return from a
standalone simulation. The two checks kept all their earlier laws.
The fixtures are in eb9f63986, before merging GM1.

## Where the market is published

★ Game.publishDebtMarket hands GDP, the tax take, the overdraft and
central bank advances to the ledger and prices the short rate on what
the city owes. The full press does that after exchange revaluation
and the last settlement, before the report, history and any autosave.
The earlier calculation that pays taxes in finalUpdateEconomy and the
market inputs for debt service remain in place. So does the rate for
capital flows. Looking up the tax take for pricing or sizing a loan
no longer posts wage tax or contributions.

★ The engine returns from its standalone month after services. Inside
a press this point would be too early. A transient flag covers settlement
after the opening builds, fund transfer and rollover. It delays the
engine's publication and the updates for individual cash movements
until the full close. The caller clears it even on an exception.

A treasury transfer that changes the overdraft between presses updates
the market, including when a receipt takes it back to zero. Sales and
repurchases publish their new book. Borrowing still checks the offered
terms against a fresh quote at booking, and the rollover starts from
the treasury after the fund's transfer. The second issue can see the
first. The manual policy dial refreshes the rate when the dial moves.
In review we split that comparison from the decision log's tolerance.
A log can omit a very small move which the market can price.

★ Keep the opening inflation figures and the inputs of the last
published market on reload. The two reviews below cover the revenue
used for that price and the completed flows a save needs.

BorrowCheck and CalendarCheck passed on the laptop with the production
change, before the dial comparison was split. Stale reported zero firm
findings. The first compile attempt needed JAVA_HOME set for Maven.

## Finances

The hub now reads its doors and ladder before the standing orders.
The panel can read its alert bands before the heading. The cards and
controls still appear in the same places.

★ FPA1 and KBQ1 used to need an empty book whose rate only changed
when the heading asked for it. Keep the same treasury movements and
the bisection that finds the pin. Require the correct overdraft and
exact rate before drawing, require every band reading to agree, then
compare the raw bits of every saved market field afterwards. This
covers the new and kept pages, in the panel and wide, in both
directions. The unchanged draws must still make no nodes.

On 8f7f8f9e6 the laptop passed FinancesPanelCheck, HeldQuotesCheck,
ReadPathCheck, BorrowCheck and CalendarCheck. Stale had zero firm
findings. Review also found the panel's separate ordering workaround
and included it with the hub change.

## A quote through to the sale

Review of d05991ae8 found two ways a fresh preview and its booking
could disagree. Changing a payroll dial immediately changes what the
staffed payroll would yield. And a supported save from before MKT1
can have a price based on an earlier overdraft.

★ Publish at founding and on the live wage tax, wage offset, combined
income tax, contributions, EI and health premium writers. A policy
copy has no callback, and restoring the saved dials leaves publication
to the loader. BorrowCheck exercises each writer, including a change
of 5e-13, without changing the month's four collections. A copied
policy leaves even a deliberately different market intact.

★ A press on Issue takes a fresh quote at the published market.
Rebuilding its inputs from scratch just before booking could change
terms for a player who did nothing between reading and accepting.
Keep the comparison and refusal on a moved quote. Publish again with
the resulting cash and book. BorrowCheck makes the offered bill
differ from a recalculated one, books it and follows the proceeds and
face to the cent. SaveFileCheck proves the cash setter now changes
the overdraft, then recreates the older save by reinstating its
pre-move market. It still requires a different price without that
block, the exact standing and ten-year rates and overdraft with it,
and now the full saved array as well.

The laptop passed BorrowCheck, SaveFileCheck, ReadPathCheck and
CalendarCheck on 011ecdf4f. Merge 5f524d8df took HA1-CLOCK from
133b0425a. Its two lines in Game advance the world market's next
January between annual solves.

## Checks on the merged branch

On the gate box 19 of the 20 named checks passed on 5f524d8df.
KeptCheck saw the exact posted rate on both sides of the pin and
passed the new, kept, panel and wide comparisons. The other passes
were FinancesPanelCheck, SaveFileCheck, AuctionCheck, ReadPathCheck,
HeldQuotesCheck, NewGameCheck, LandNationsCheck, BuildAdviceCheck,
TreasuryCheck, BorrowCheck, DeskCheck, CurveCheck, PolicyPreviewCheck,
BuybackCheck, CallCheck, GapFundingCheck, PolicyCheck and CalendarCheck.

BorrowScreenCheck had two failures. Its panel and wide fixtures both
expected an overdraft to leave the standing rate behind the rate on
the live debt. This was the same late price as in the first finding.
The screen still needs to distinguish those rates when an older save
actually carries them. The check now requires the larger overdraft
and higher exact rate before drawing, then reinstates the earlier
market against the changed cash. It keeps the strip's quote, rating
and empty-ask checks on that difference. It compares raw market bits
after the draws on both surfaces. The box passed it on this change
(8e29598f4). The failed run's Monocle pixel buffer exceptions during
resize also appear in main-suite's green BorrowScreenCheck log, as
in the filtered PPF1 finding. No renderer or exception handling changed.

## The played city

Windows LongPlaytest on 8e29598f4 passed every monthly money audit
and reload with zero findings. The reference is the default 1900 run
on 4c11ea35b from HA1-CLOCK. GM1 also recorded unchanged traces and
the same month hash prefix. The comparison used the raw MD5 manifests
and byte comparisons of all eight files. See comparison.tsv and
summary.txt in %TEMP%/cbs-MKT1-evidence/trace.

Seven files matched byte for byte, including all 28 borrowing rows.
Only overdraft and cityRate changed in the month file. At month 78
both treasuries held −3,640.314. The reported overdraft went from
zero to 3,640.314, and the rate from 5.9907% to 6.0657%. This was
the sole overdraft change and the largest of 507 rate changes in
2,404 rows. The largest later change was 0.25 basis points in month
1,099. Both cities ended in month 2,405 at 3,805,288 people.

The rate movement calls for the 80 after review. The last fast build
on 65f2896db regenerated a clean tree, zero firm Stale findings and
262 soft. The pick is ALL, 324 harnesses. No limit was raised.

## For the manual

The rate for the city's paper reflects the debt and treasury at the
end of the month. A sale, a change to the overdraft or a change in
payroll taxes can update it between months. Opening Finances, reading
a quote or checking the rollover plan leaves it where it is. To see
this, compare Borrow at home before and after opening the rollover
card, including in a month when the treasury went into deficit.

Making transit free changes fares for the next month. The last paid
rides still appear on the next household settlement even if the
city is saved and opened again. A tuition grant uses the new fees
when the next month opens.

A wage-tax cut to zero starts with the next payroll. The last
levy still comes off the pay of the tiers that owed it. A currency
reform also divides past cash surpluses, so a grant funded from
last month's surplus keeps the same purchasing power. Format 69
is the first readable save. Use the earlier build named on a
refused save to open it there.

After a currency reform, compare the land price on an automatic
order in Build with the price shown when you hover over the order.
Both use the new unit. The city's decision history, saved messages
and the reasons businesses gave for investing also use the new
unit. Foreign amounts stay in the currency that was paid.

On a sector’s Investors page, Fit shows the price the treasury
would pay. The equipment card estimates the investment for the
business. If the city cannot afford the order, the message gives
the balance and cost at that press. Currency reform converts both
figures even when you reopen the page in the same month.
The city saves the latest monthly investment report. Small prices
keep their significant digits after reform. The fuel duty has
100 steps across its range in the current unit.

The smallest fund and currency exchange steps change with the
money. On a bond buyback, a quarter or a half keeps the exact
fraction of the face available. Buying half leaves half the
principal outstanding and halves its remaining coupon payments.
A new currency keeps the price index. Once the cumulative unit
reaches a trillion founding units, the bank offers no further
reform.

History records the cash wage shown when setting the floor, including
the current cost of living and adjustment. A currency reform changes
the unit on amounts in the history and on new domestic issues. If a
rollover cannot raise cash, the report says how the city paid the
maturity. No replacement debt is issued for that failed sale.

## REV-MKT1 review 1 on dbe43ba96

**The next payroll settlement.** The same scratch probe on unmodified
main 133b0425a and MKT1 dbe43ba96 reproduced the same missing money.
On a staffed payroll at month 3, change just one dial from zero, save,
reload and play month 4. NationalAccounts still reported zero taken,
but reloading added $114.70 of health premium, $229.40 of CPP or
$114.70 of EI to what households paid. Uninterrupted play charged
zero on that already completed payroll. The independent runs are in
target/mkt/payprobe under main and branch.

★ A dial can affect the tax base for a new loan immediately. It cannot
change a deduction on wages already paid. When the government month
is restored, EconomyManager now takes the recorded wage tax,
contributions, EI and health premiums back from NationalAccounts.
This replaces the reconstruction at today's rates. No new field or
format is needed.

SaveFileCheck changes each of the three dials separately on successive
payrolls. Each save is made in the month of the change, before pressing
again. Each reload is compared with the uninterrupted city through
the next settlement, including the actual deductions, disposable
income, savings and treasury cash, to tighter than a cent. The new
premiums and contributions must then be collected on the new payroll.
Fourteen assertions failed on the original code. All pass now.

**The sale and its projection.** The earlier test checked that the
bill sold on the posted terms. It missed what the city's rate and
rating would be *after* that sale. The added BorrowCheck assertions
failed three times on the original code. A saved market still used
440.97151679266370 of revenue after the dial took it to
444.96599599467976. The preview projected 3.19940197%, then the city
booked 3.19889074%.

★ Review 1 restored opening expectations and repriced a market if
its revenue differed from the live tax take. Review 2 below replaces
that test. A matching market crossed the save exactly, including
the earlier overdraft fixture. Even when a test installs deliberately
different terms, the preview prices the resulting book with the same
GDP and live tax take that booking will publish. Both paths use
DebtManager.rateOwing. BorrowCheck compares both projected rates and
ratings with the sales and still follows face and proceeds.

On the repaired code the laptop passed BorrowCheck, SaveFileCheck,
ReadPathCheck, BorrowScreenCheck, CalendarCheck and HeldQuotesCheck.
LongPlaytest on 22f12dd76 passed every audit and reload. All eight
files matched 8e29598f4 byte for byte, including month.csv. See
review1 under the trace evidence directory above. The TXS1-B merge
88396844a took its tax controls and KeptCheck changes. Only generated
indexes conflicted and were rebuilt. The merged fast check passed
with zero firm Stale findings and 262 soft. KeptCheck, PolicyPagesCheck,
SaveFileCheck and BorrowCheck passed on the box.

## REV-MKT1 review 2 on 5cb5ff1b5

Changing the fare to zero after a paying month left the collection
intact in live play. Load applied free transit to journeys already
made. It erased the receipt and changed who drove. Review 1's revenue
comparison then replaced the market. The next household settlement
charged no fares.

★ Save the actual receipt and the fare dial the road network applied
at step 6d. Both can be zero. Restore the applied dial before counting
drivers and the collection before refreshing household charges or
pricing debt. The policy holds the order for the next 6d. A currency
reform scales the applied fare with the cost of driving.

★ Keep the saved market's GDP, priced overdraft, advances and opening
expectations. Always price the debt with getTaxIncomeNow once the
month's books have been restored. This uses the same receipts and
current payroll rates on staffed wages as a sale. There is no mismatch
test. A missing market keeps the bootstrap. The earlier overdraft and
pre-publication payroll fixtures both pass.

### Audit of the load path

I followed readTheSave through keepTheFoundingState or
rebuildSimulationState, then the government and sector restores, the
last household refresh and the closing price. The rebuild supplies
provisional figures. Here is what a played city with the saved blocks
uses after those steps.

| Policy or charge | Source of the completed month and of any calculation |
|---|---|
| Wage floor, adjustment and tie | The saved workforce, wage ladder, staffed wages and payrolls give the wage base. The rebuild takes the labour market as it stands without advancing wages. The floor settings govern later pay. |
| Wage tax, band offsets, CPP, EI and health premiums | The government block replaces the provisional strike in the accounts and the four economy deductions. Public pay, wage tax and pensions also have saved amounts to hand on. Pricing a loan reads live payroll rates without posting them. |
| Pension replacement and EI benefit | Government carries the payments. EI paid and the pension handoff come from the save. Coverage and the cost of today's pension promise use the current replacement rate. |
| Profit, sales, property, sector offsets and farmland relief | Sector statements, bank tax, the sales tax ledger and sector bills carry the charges and credits. The recorded property total replaces the temporary assessment. The combined tax control writes the same rate inputs. |
| Capital gains, fuel duty and port dues | Household and equity records carry the claims and the government carries gains tax. The duty and dues in revenue derive from recorded Retail and Freight transactions. |
| Transit | The staff bill and collection are saved. The applied fare, saved captive share, fuel cost, roads, capacity and commute give the rider split. The household statement and rows are restored. The next press charges the completed receipt once. |
| Clinic fees, school fees and tuition subsidy | Health, education and public safety carry staffing, payroll and upkeep. The fee books carry collections and waivers. The last refresh sets prices for later service. Government unpaid fees restore the Game counter that refresh cleared. |
| Grants, student loans and food aid | Government supplies grants paid and interest collected. The save carries principal advanced, repaid and written off. Food assistance is paid in full as a treasury promise. Restore cash from the budget and baskets from the saved sale. |
| Sector support, research and licences | The payments map survives separately from the switches. Research carries grant and prize settings, posts, payroll, costs and prizes paid. The budget supplies total subsidies including prizes. Restore the template licence fees and pending and paid public royalties again after the sector rebuild. |
| Power, water and repairs | Service net derives from restored pending bills, sector purchases and sales and the homes' recorded power payment. The budget carries the net, repairs, settled arrears and reserve trades. Outstanding arrears have their own ledger. |
| Fund and central bank | Transfer, remittance and interest come from the government block. Fund contribution and draw rules, asset target and advance ceiling govern future orders. Credit quotes use restored contracts and the bank's cost of funds. |
| Debt service, policy rate and rollover | The remaining paper cannot give back the expense of a matured bill. Save the ledger's accrued interest alongside its breakdown by kind. The government block supplies amortisation, inflation uplift and cash uplift. The standing coupon and a new auction quote are derived. |

★ The sweep also caught tuition. A grant based on tuition pays on
the opening student body at today's course prices (EducationCheck,
the grant menu). Only reload had told the schools the new scales
before paying it. The first grant after changing college fees was
2.622422745 uninterrupted and 5.217845905 on reload. The grant
calculation and basis conversion now price that body directly with
the current policy scales. This preserves the order of the money
table update, grant and intake. The preceding payment stays on the
books.

The review 2 attempt kept format 68 and used the current fare if
the save lacked the pair. Review 3 below supersedes that choice.

### Proof for review 2

The first fixture had paying riders but its street limit held both
fares to 800 riders. I added two Paved Roads after the earlier bus
check and priced a ride near the cost of driving. The test requires
paying captive and choice riders, drivers and spare seats at zero.
The first research town returned two empty quotes for the prize
change. The bus town had bidders. The sweep requires a nonempty
bill in both arms for every dial.

I put 331345129's SaveFileCheck alone on the production code from
5cb5ff1b5. A real six-month bill put debt below the revenue spread
cap. Reload dropped the collection from 1.343151108 to zero. The split
failed and the quote's market rate rose from 3.00159006% to 3.00162239%.
The next press left savings at 437.169129140 against 436.913746724
and treasury cash at 16,283.024362479 against 16,283.031501836. Both
tuition changes failed too. The sweep also found missing interest,
fees, loan flows and food purchases. Its first version caught the
subsidy total at zero against 40.608911512. I kept a direct comparison
in the existing town with a forced loss and subsidy, and checked the
debt totals in the town that had accrued interest.

The first repair applied a fare even at founding. The existing
field comparison found a fare share of 0.95 against 1 in 25 founding
cases. A founding has no completed ride. Its network keeps the
original defaults until the first strike, including on reform.
The comparison and its field list stayed intact.

SaveFileCheck makes 39 individual changes between presses. It checks
the completed government block bit for bit, the entire quote, the
rider split, each budget line, cash, surplus, household charges,
disposable income and savings. The payment comparisons before and
after the next press require a difference below 1e-9 in game units.
Each control must move. Some payments are conditional. For instance,
the prize still needs a discovery.

The box passed SaveFileCheck, BorrowCheck, EducationCheck, ReadPathCheck,
CalendarCheck, HeldQuotesCheck, TreasuryCheck and PolicyPreviewCheck
on 8f9fc6d43. InterestAbroadCheck passed in the earlier run. RoadCheck's
two paving decisions and DenominationCheck's seven decade comparisons
were main's named reds. No limit or known-red row changed.

Windows LongPlaytest on 8f9fc6d43 passed. All eight traces matched
review 1 by MD5 and byte comparison, including month.csv. See delta3
in the trace directory above. The original rate change against main
still calls for the 80 after review. With the extra aggregate assertions
the box passed SaveFileCheck, BorrowCheck, ReadPathCheck, EducationCheck,
BorrowScreenCheck, PolicyCheck and KeptCheck. The fast build on
5f2f0bbc8 passed with zero firm and 262 soft Stale findings.

## REV-MKT1 review 3 on 81ff2d450

### The last format without a fare receipt

★ Format 68 cannot tell us how much a paying passenger paid once
the fare is set to zero. It kept the policy, total government
accounts and the quoted debt market. It kept neither the fare in
force nor the banked receipt. The journal omits ordinary budget
flows. The households' last payment belongs to the preceding
settlement. The price index may skip the fare, history rounds, and
the market can predate a change to the payroll rates. Even a
subtraction from an aggregate would lose the low bits. No inverse
gives both the exact collection and the traveller split. Preserving
the old market alone would still give households a free ride the
treasury had already collected for.

Under the pre-launch instruction of 14 December, raise the format
and reading floor together to 69. No conversion. The refusal test starts
with a paying month, real borrowing below the cap and a change to
free travel. Strip the later receipts and applied fare from the
scratch file, keep its priced market and debt, and give it the
shipped header. On the 81ff2d450 loader the header, refusal and
message checks all failed. The new loader must leave the running
city and both files untouched and name the build and range. The
native 67 test stays.

### The wage tax already paid

With all offsets zero, going from a positive rate to zero left
the aggregate levy at 18.986764. The sum on the rows was 0, both
uninterrupted and through a save. Scaling a zero vector in
shiftedBy could never put that money on the rows.

★ Keep the pay-tier amounts with the positive levy at keepHandOn,
using the same payroll and rates as the strike. Copy them into
DataSave, restore the copy and divide each amount in a reform.
Use them when no live tier bears tax. Otherwise HL2's existing
proportional rule applies. The fixture checks the saved vector and
sums the settled rows against the aggregate and the original levy
in each arm. The next month must raise no new levy.

### Changing the unit of money

At 100 to 1, a staffed university with a positive cash surplus and
no non-cash items quoted 647.086596 in grants against 6.47086596.
The next month paid 264.229737 against 6.47086596. The other
reproducer was a paid bus month. The reform and reload gave a
transit spending line of 0.505099446 against 50.509944602 in
continuous play. The same wrong unit reached the budget totals
read by automatic building. Both defects predate MKT1.

★ I used two tests. One takes the finished decade city after its
comparisons, fills empty amounts and inspects the model's declared
fields. It is never advanced or saved again. The other takes two
loads of the same played bus town with students, supplies a positive
cash surplus where necessary and runs a real press in both. Only
one changes unit. The latter compares the projected and paid grant,
treasury cash, budget totals, bus receipts, operating bills,
household spending and each row's bills with the unreformed city
divided by 100. The tolerance is below half a cent.

ReformFields reads numeric fields directly, including arrays and
numeric maps. Local money is the default. The unit table names
exceptions such as head counts, foreign money, rates and the slot
numbers in mixed ledgers. The check fails on a stale exception
name or a change to the length of a mixed array. Immutable records
are read back from the owner's current ledger rather than from a
discarded reference. Adding a double to a covered owner exercises
it automatically. Add a new owner to city, ledgers or civicBooks,
supply a real key for an empty typed map and give a mixed record
its own samples. There is no universal unit metadata in this model.

The initial sweeps went red on the treasury, NationalAccounts,
the gold mint and monetary bases, credit records, auction faces,
utility dispatch, allowance inputs, households, industry reports
and building orders. Each sector uses the common Sector method.
The fixture populates that base on Retail, exercises the subclasses'
own fields separately, and samples a household ledger, its bond
and the equity listing as well as the aggregate books. It does
not visit every instance or descend into arbitrary object graphs.
Temporary buffers consumed inside a locked press, load-only inputs
and derived rates are outside the money comparison. The original
trajectory, history and trade checks run independently.

★ Divide the opening, closing, borrowing, repayment and surplus
together, including the figure read by the next grant. Divide
published transit spending, fares and inventory write-offs in
NationalAccounts as well as the operating accounts. Retain the
faces and actual auction terms, the payback history used by automatic
building, its orders, the latest power offer, imported fuel costs
by good, the saved salvage bill, and the sector and household
receipts at the new scale. Scale the mint's local price and parity
with the local currency. Leave world upkeep, interest rates,
maturities, coverage ratios, physical building work and the count
of traders keeping their homes in their own units. Historical
payments are never re-struck. Keep the final publication of the
current debt quote using the new unit's live revenue as load does.

On 95bf5bc2d the box checked 9,524 values, including 3,962 populated
slots. The new field and next-bill checks passed. All seven existing
decade differences matched the pre-repair run on the box, down to
the printed figures. SaveFileCheck, ReadPathCheck and BorrowCheck
passed.

### The saved controls

★ I kept the individual replays, then added tests that distinguish
the entries of each indexed control. PolicySaveInventory starts
with DataSave's serializable declarations, including nullable fields
absent in the example city. It opens the policy records and checks
the actual lengths and positions of the mixed policy arrays. The
holdings, bank and credit rules enumerate their own saved dials.
The other controls map to named keys or slot ranges. A new key
or position needs a successful replay or a reason for exclusion.
Keep these mappings beside the exclusion groups in
PolicySaveInventory. If an excluded book gains a user control,
open that carrier there and map the setting.

The exclusions are grouped by owner. Names, display, recording,
founding choices, dated event replies, the paths of the outside
world, calculated values, stocks, completed flows and one-off
orders are outside the policy sweep. These orders include trades,
injections, manual rescues, per-site construction queues, land
purchases and foreign exchange. The standing settings that fund
and govern orders are included.

The 99 individual cases cover the original controls and the zero
wage rate, wage tie share, monetary rule, currency regimes and
bands, reserve mix and vault floor, gold, debt rollover and rescue,
payment source, zoning and forests, building controls, strategic
reserve, reform and bank rules. Sixteen more saves distinguish
research grants and prizes, all four wage bands, all three offsets
for each sector, school prices, and each zone's size, unit, price
and removal. Five of these saves give each sector's support
switch a different pattern of on and off values. Only Agriculture
has the farmland switch. The nine schools each get their own
tuition. NONE is a sentinel. The bank and deposit insurance have
no separate sector offset dials.

The first indexed tuition trial had no bidders at the end of the
college run. Both cities offered zero proceeds on an ask of
32.83619314353798. Forking the earlier month with paying students
and bidders let the check require the exact quote and next grant.
With the four newly added groups of policy calls temporarily
deleted, SaveFileCheck failed both on the missing moves and on
the uncovered keys and slots. I removed that mutation. All 115
save and settlement comparisons passed, each with a nonempty bill.

### Proof for review 3

HHS1 merged at 5d903ccfd. The source merged cleanly and I regenerated
the conflicting maps. The box ran 19 named checks on e821718b2.
SaveFileCheck, ReadPathCheck, BorrowCheck, EducationCheck,
TreasuryCheck, PolicyPreviewCheck, PolicyCheck, AutoBuildCheck,
AuctionCheck, GoldStandardCheck, ForestryCheck, PowerDispatchCheck,
LuxuryRetailCheck, HeldQuotesCheck, CalendarCheck and BorrowScreenCheck
passed. DenominationCheck had just the seven decade comparisons,
KeptCheck the General care row and HomePowerCheck the month 362
House premise. All appear in main's known reds. No threshold or
known-red entry changed.

Windows LongPlaytest passed on e821718b2. The eight CSVs matched
review 2 by MD5 and byte comparison, including month.csv. See
%TEMP%/cbs-MKT1-evidence/trace/delta4. The earlier change to
the debt rate still calls for the 80 after review. The fast build
on 5406868cf regenerated a clean tree with zero firm and 262 soft
Stale findings. The pick is ALL, 324 harnesses.

## REV-MKT1 review 4 on b2fddad74

MoneyWordsCheck put two Small Steam Stations on a real automatic
order. It read the label on Build and the tooltip installed on
that very label. Both priced East 8 at $2,919. After a 100-to-1
reform, the label said $29 and the tooltip still said $2,919.
Saving and reopening the city reproduced the same failure. Both
cases went red before the repair. The final test matches the
whole land clause, including the closing parenthesis, so $29.19
would also fail beside $29.

### Where a price can outlive its unit

★ Keep the unrounded local figure, its display format and the
surrounding words together in MoneyText. A writer uses temporary
markers while composing a line. It replaces its markers with
numbers before returning the line, including numbers inside
another explanation. Neither the markers nor the rendered local
amount go into the file. A reform scales each numeric part once.
Saving copies the parts and the arrays. Drawing uses the new unit
and the original precision rule. A unit price can still show cents
when the total on the same page is rounded to a dollar.

I followed the stored explanations, reasons, notes and labels
from the model's money formatters to their readers.

| Where the line is held | What changes unit |
| --- | --- |
| Automatic orders, holds, land purchases and financing requests | Both the service order and the island link use the row's whole-dollar sum for the plot. Overdraft, borrowing room, payback, cash, commitments and proceeds keep their own amounts. |
| Decisions shown on Policy, History, charts, Bank and Fund | Bank rescue and preferred shares, cash transfers and orders, share limits, trades in reserves, local gold price and exchange rates, construction, borrowing, buybacks and calls. Also the wage floor, fixed grant, fare, fuel duty, research grant and prize. The loss on default abroad was already measured in local money. I removed the misleading US prefix. |
| Inbox, including resolved notices | Bank recapitalisation, resolution and preferred offers, write-offs and forgiven bills, theft, salvage, research prizes and their split, local gold terms, and all three automatic building reports. Wrap paragraphs after rendering. The month's two rollover reports keep proceeds, funding, needs and faces in the same form. |
| The investors' last decision for each industry | Equipment gain, cost and financing, lab funding, branch fees and costs, overdrafts, sale proceeds and salvage, new bonds and bank loans, mortgage down payments and compulsory purchase. Processing and refining keep the month's and year's earnings, price and hurdle. The farm's ground and cash, the meat price and the steel price also occur in refusals. |
| Land and Build receipts | The current month's land receipt keeps the cash converted and the exchange rate even in the last part of a multiple purchase. The Build drawer keeps the paid total, tax and unit at purchase. It draws both numbers at the ratio of that unit to the present one. |

★ A foreign face, the US gold schedule and a foreign seller's
receipts keep their own units. Shares, prices per 100 of face,
yields, percentages, dates, counts and physical quantities do
not change. The game log records events as printed at the time.
BuildLog counts, TreasuryJournal labels, alert titles, land and
bridge refusals, offshore drilling explanations and forestry labels contained no local price to
convert. The island-link steps read only by checks during the
same pass do not supply the order's tooltip.

Two nearby figures also had to move. Reform replaces the retained
demolition payments in the new unit. The island-link quote on
Build checks the unit as part of its cache key. Pending land
payments and the uncollected building receipt already scaled.
A land receipt still expires at the end of the purchase month
and is absent on reload.

### Reading the file

The first old-file run exposed a second way to lose the refusal.
Gson tried to bind an old string as a new record before it read
the version rule. That made a genuine old file look damaged.
★ Read the two stamp fields first. Both entry points now reject
an incompatible stamp before binding the rest of the file. The
menu validates the whole current record and its Earth and land
centre before rebuilding, then applies that same object. It used
to read and parse the save again. The format-68 test includes a
literal old notice body. The native older files, empty, damaged
and newer files retain their checks. Format and floor stay at
69 in this unshipped batch.

The field comparison also caught a currency attached to ordinary
decisions only on reload. Only lines with local amounts now take
a currency owner, on both paths. No field was excused.

### Maintaining the two inventories

PolicySaveInventory checks every declared DataSave key and the
slots it opens. Mapping the right press to a slot is still a
review task. Inspect the exclusions whenever a saved record gains
a control. Move that record to the open carriers, map its new
leaves and require the changed setting on replay. ReformFields
discovers numeric fields on its listed owners. Nested records need
explicit samples. Add each new owner and a sample of each nested amount to
the relevant book, with its units and any invariants. Its order
check covers numeric fields. MoneyWordsCheck now covers the
drawn row and the tooltip together.

I did not add a class-wide guard. The model uses
double for local money, foreign money, ratios and physical
quantities, often in the same array. A scan of all classes
would need its own hand-maintained owner and exclusion list
and still could not identify a control inside an excluded record.

### What the checks showed

★ I kept the automatic order's exact tooltip check separate from
the order's numeric audit. The writer for recorded lines takes
plain text directly when it has no amounts. Markers survive
trimming. They never consume the simulation’s random numbers. In reviewing
the rollover change I kept both lists per city under the normal
restart rule. The gold quote goes into the writer in its own
units without an extra divide and multiply.

The Krona check keeps a second currency on screen. An early trial
at 10 to 1 put 1.2345 exactly on a four-place rounding boundary.
Multiplication by the reciprocal and division differed by one
unit in the last binary place. The check compares the actual dial
with division within one such place, then matches the entire
formatted line against the dial. For the full 100-to-1 trial I
also required an actual compulsory purchase. A shop on order was
no guarantee of a standing shop. The fixture supplies a shop, land,
treasury cash and staffed construction depots, then requires a
successful quote and purchase. The first draft still printed the
investor's compensation in bare thousands. The decision gave the
full amount. I corrected that older unit error for compensation,
returned plots and recovered material as well. Both sides of the
purchase now read 19,722 kr, then 197.22 kr and still 197.22 kr
on reopening. The foreign bond face, US currency label, share
count and percentages stay fixed.
AuctionCheck exercises actual cash and advances shortfalls, a
filled sale with a tail, open and resolved notices and the latter
on reopening. MoneyWordsCheck passed all 77 assertions. The Build
label and tooltip both show $29 through reform and reload.
It also verifies a two-plot receipt and the demolition payment.

Across the named runs, AskProceedsCheck, AuctionCheck,
AutoBuildCheck, BorrowCheck, BuildCardCheck, BuildingStackCheck,
ChartCheck, ConstructionControlCheck, CurrencyCheck, FittingCheck,
GoldStandardCheck, InboxCheck, IslandLinkCheck, LandCheck,
LandNationsCheck, LandmassCheck, MoneyWordsCheck, NewGameCheck,
OilViewCheck, PrizeCheck, ReadPathCheck, ReloadCheck, SaveFileCheck
and SaveSlotCheck passed. The sea terminal path in AutoBuildCheck
was not reached. SaveSlotCheck reported a soft timing assertion.
DenominationCheck had only the seven known decade differences.
No threshold, exclusion or known-red row changed.

Windows LongPlaytest on 9d3861a24 passed. All eight trace files
matched review 4 by MD5 and byte comparison. The evidence is at
%TEMP%/cbs-MKT1-evidence/trace/delta5-final. The fast build on beb9f0783
gave zero firm and 262 soft Stale findings and a clean tree.
The merge through 622b6b4ee brought queue documents only.
The pick remains ALL. The 80 and the whole-suite dry follow review.

## REV-MKT1 review 5 on 37f802c0f

### Two refusals that kept the old amounts

I missed two ways to retain a price in review 4. I traced the
messages from the code that formats them to the code that keeps
them, including method returns, nested decisions, screen fields
and redraws.

★ ExtractionSector and Forestry now file the amounts that
SpreadPlanner calculated. The investor adds the name of the
building without converting earnings, cost and interest to a
string. This covers the mines, quarries and logging crews. I
removed the three-argument version of City.money that returned
formatted text. BuildCardCheck renders City.moneyText only when it
compares the displayed refusal with the planner's. Processing and
refining already kept the numbers. The two-argument version with
no building is for a current appraisal or a test city.

★ A failed Fit order keeps its original treasury balance and
quote, the building and piece, the month and the unit at the
press. SectorScreen converts from that unit when drawing the
message. The player can spend money or change a tax later in
that month. Repeating the calculation then would describe a
different order. Leaving the city clears the message. The
String entry point still returns the same words for immediate
callers. Both entry points place an order only once.

The real press exposed another difference on that very button.
The button showed 496 kr for a Bakery's electric motor drive.
The treasury needed 544.40 kr. The private estimate values
materials at city prices. The charge uses the actual local and
imported quantities and the suppliers' tax credits.
★ The button now reads Game.quoteFitting, the same quote checked
when ordering. The equipment card still gives the investor's
estimate. Neither the decision nor the charge changed.

### Where the other words go

* I followed MoneyText.render and the conversions back to literal
  text through the sector decisions, Game.consider and the saved
  investment lines, the decision log, notices and receipts. The
  other saved amounts in the review 4 inventory keep their numeric
  parts. The oil and offshore refusals, staffing and plot availability
  explanations carry no local sums. An island link's intermediate
  steps and power comparisons feed that pass and diagnostics.
  The saved Build order takes its figures from the order.
* I followed returned messages through the screen that can show
  them again. BorrowTicket closes on going to the central bank and
  clears the answer on reopening. The full borrowing result and
  the summary after advancing belong to the current draw. Leaving
  the sector clears the chain display. Leaving the map dismisses
  its card. CapChips gives a percentage. The temporary notification
  titles contain no amounts. The Build and land receipts already
  account for the unit. The check on Fit exercises a message that
  survives a redraw in the same month.
* Pending player input belongs to CUR1, including the buyback
  amount and presets in Finances. No changes to the input fields
  in CentralDials, TradeScreen, BorrowScreen or FundScreen.

### Proof for review 5

With the production code from 37f802c0f, CurrencyCheck failed nine
times. A loss and a positive return below the interest threshold
both stayed in the old unit for Surface Coal Mine and Logging Camp,
in the live record and after loading the copy. The ninth failure was a
literal Krona amount in the saved text. The coal mine still said
6,731k kr instead of 67k kr and the camp 130k kr instead of 1k kr.
The two controls, Pulp Mill and Small Cracking Unit, passed.

★ CurrencyCheck now files ten real refusals through the monthly
decision path in the same played city. In addition to the six
above, it causes a branch whose fees fall short of the cost,
unprofitable manufacturing and meat processing, and a farm that
would be ordered at current prices but fails at the export floor.
The two extraction planners use separate keys for losses so the next decision
does not overwrite the first one. The test compares the complete
wording with independently scaled figures for all ten before
reform, after it and after opening scratch slot 10. It also scans
the whole city JSON for a number followed by the local Krona
suffix and for unexpanded markers. This catches a price rendered
too soon even if the field that stores it is new. It only covers
paths exercised in this city and amounts written in this format.
A transient screen message needs its own test.

In MoneyWordsCheck the fixture now founds a scratch city and
plays a month so Investors has a report to draw. The first draft
borrowed a helper whose output stream is set only by its own
harness. It threw before the press and left JavaFX running. I
stopped that test process and made this harness exit with an
error if the draw throws. Repeating with a standing Bakery and a
treasury of 272.20 kr made the two wrong amounts visible under
the button after a 100-to-1 reform. The test failed twice. With
the refusal fixed in a9db13dfa it read 2.72 kr and 5.44 kr. Asking
for the actual price on the button still failed twice before
1e286c43e. The button rounds to whole Krona as before.

The final named run included TOUR2 from main through 5e9310975.
CurrencyCheck passed and MoneyWordsCheck passed all 88 assertions.
BorrowCheck, BuildCardCheck, CoalMiningCheck, FittingCheck,
ForestryCheck, MaterialsCheck, NewGameCheck, ReadPathCheck,
RefineryCheck, ResearchViewCheck, SaveFileCheck and SaveSlotCheck
also passed. SaveSlotCheck reported one soft timing assertion.
KeptCheck had only the known CKP1 General care result, with 25 of
26 nodes retained. I changed no allowance or known-red entry.

Windows LongPlaytest on 4c06a8cc5 passed. All eight CSV files
matched review 5 by MD5 and byte comparison. The logs and traces
are in %TEMP%/cbs-MKT1-evidence/trace/delta6. The fast build on
that commit left the tree clean with zero firm and 262 soft Stale
findings. The pick is ALL 324. The 80 and the dry run wait for
review.

## REV-MKT1 review 6 on 64f09fb47

### What the city shows and what it pays

The first run used 64f09fb47 with the new fixtures. CurrencyCheck
reported 73 failures and MoneyWordsCheck 36. The Bakery offered a
fitting for 5 kr and refused it at 5.44 kr. The Logging Camp cost
1,302.61 kr after a 100-to-1 reform. The investment report printed
1,000 kr. After a 1,000-to-1 reform the same report printed zero.
History lost both a small fuel duty and the yen peg.

★ Keep the recorded numbers and the save tags. MoneyText asks
Formats for a price, a total or a rate each time it displays one.
Below 10,000 displayed units, a reported total keeps cents, with
three significant digits below one unit. From that threshold it
uses the usual compact total. A single price keeps each whole
unit up to a million. Rates below 0.01 keep three significant
digits, with at least four decimal places. Foreign faces keep
their original unit. The bank and housing CSV writers request
the old trace spelling explicitly. No trace number changed.

BuildCard and the sector, oil and land pages now take the
investment report directly. Parsing its prices again as totals
could turn 10,049 into 10.0k. The empty Investors page explains
that the report is saved. The Fit button and the refusal both
use the city's single fitting price. The branch test, the Build
cost comparison, automatic land orders, funding gaps, construction
quotes and confirmations use the same precision as the corresponding
decisions. Investment gains are monthly totals. A fitting, a tonne
of steel and a kilo of meat each have a unit price.

CurrencyCheck now compares ten investment refusals with figures
from the original decisions, divided by 10, 100 and 1,000, both
before and after loading scratch slot 10. It reads the coal mine
and Logging Camp through the actual Build card. At 100 to 1 the
camp now shows earnings of 3.63 kr on 1,302.61 kr against 7.25 kr
of required earnings. At 1,000 to 1 the cost is 130.26 kr. The
0.01 kr fuel duty reads 0.00001 kr and the peg 0.00000712 kr
per yen in the reloaded History.

The JSON scan still detects a number followed by kr on paths
this city exercises. Bare figures, other currency formats and
screen caches escape it. MoneyWordsCheck reads the actual Fit
button and refusal in the same month and after a reload. The
544.40 kr fitting becomes 54.44, 5.44 and 0.544 kr respectively.
A failed press leaves the balance and order book untouched. With
exactly the unrounded quote in cash, pressing the button pays
that amount once, leaves zero, books one fitting and clears the
refusal.

### The money controls

★ The fuel duty step is one hundredth of the live ceiling, the
same fraction as the fixed student grant. The old cent step
exceeded the whole range after even one 10-to-1 reform. The
slider, buttons and preview now use the same step. A positive
step remains valid however small it becomes. The end tests on
the buttons and scale marks now use a fraction of that step.
The wage and research controls show the price, including on the
staged change. Research still uses the cost of a post when
available and scales its fallback ranges by the currency unit.

ReformDials runs inside MoneyWordsCheck. It presses both directions
on fuel duty, student grant, minimum wage, bus fare, research grant,
research prize, mint price, peg and band centre after each reform.
It checks the staged values and the changed readings. The six
sliders also have to keep the scaled ends, increment and ticks.
A wage step and a research grant step that previously looked
unchanged now give distinct readings.

At the maximum cumulative reform of 10^12, three more assertions
failed on fd77928f8. The mint, peg and band each moved by one
percent with no entry in History. The difference of 2 × 10^-13
was below the absolute tolerance of 10^-12. DecisionLog now
compares monetary changes in founding units. All three entries
and the fuel step appear at the limit. Rates expressed as shares
retain the original test.

### Proof for review 6

The final MoneyWordsCheck passed all 329 assertions. CurrencyCheck,
FittingCheck, MortgageCheck, BuildCardCheck, ResearchViewCheck,
FormatsCheck, MoneySignCheck, PegAnchorCheck, PolicyPagesCheck,
PolicyPreviewCheck, LabourCheck, WageLadderCheck and
ConstructionControlCheck passed. The exact price expectations in
the fitting, down payment, Build, Policy and kept Research tests
use the same underlying amounts as before.

The wider run found seven old expectations in AuctionCheck and
MaterialsCheck. They required thousands even for small sums. The
tests now calculate the displayed amounts from the actual auction
figures and the mill's yearly and monthly earnings. The mill loss
must match the entire refusal. The advances must name the amount,
maturity month and payer together. Both harnesses passed on rerun.

SaveFileCheck, SaveSlotCheck, NewGameCheck, ReadPathCheck,
BorrowCheck, ForestryCheck, CoalMiningCheck, RefineryCheck,
LandCheck, AutoBuildCheck and ChartCheck passed. SaveSlotCheck
reported one soft timing result. AutoBuildCheck did not reach the
sea terminal payback example. DenominationCheck had the seven
known decade differences. KeptCheck had only the known Government
Overview, Household money and The chain pixel differences and
the General care node count, 25 of 26. No limit or known-red row
changed.

Windows LongPlaytest passed on 4f3817cea. All eight CSV files
matched review 6 by MD5 and byte comparison. The trace directory
is %TEMP%/cbs-MKT1-evidence/trace/delta7. The remaining changes
were to AuctionCheck and MaterialsCheck, generated maps and notes.
The fast build on 26a7f6611 left a clean tree with 0 firm and
262 soft Stale findings. The pick against 5e9310975 is ALL 324.
The 80 runs alone after review, then the whole-suite dry.

## REV-MKT1 review 7 on efef519a5

### How large a reform can happen

★ Treat the maximum as reachable. The 4,000-month builder never
presses Issue, so that run's unit stays at one. At month 1300
the previous Windows LongPlaytest already showed px 30.34.
The 4,000-month nightly ended at month 4005 with px 25078.01
(%USERPROFILE%/.cbs-nightly.log, 15 December). The unlock price
index is 10. PriceIndex.redenominate divides the money behind the
index and leaves the index itself alone. A player can confirm four
1,000-to-1 reforms in that same eligible month. That takes the
unit through 10^3, 10^6 and 10^9 to Denomination.MAX_UNIT, 10^12.
The central bank card now gives the cap as the reason it stops.

### What failed before the changes

The new ReformPayments cases with the efef519a5 model
(target/mkt/d8/payments/before.log) lost the small rollover,
retired a whole bond for the price of half and allowed an
unfunded fitting and a construction shortfall. The unpaid fitting
also prevented the later funded order. The FX run with the old
controls and figures (target/mkt/d8/d8-ui-red2) offered +1.0M
and +1,000 kr, showed Pay in 272 kr against 272.20 moved, put
0 and 1 into the buyback box and lost both the 0.40 kr gap and
the Logging Camp's 0.363 kr monthly earnings. On review of the
fixture I had the camp sell sawlogs alone to isolate that return
and had the check read the exchange's own chips and actual cash.

### What moves

★ Keep the original arithmetic margins in founding units wherever
the model needs an absolute term. A relative test alone decides
whether the last face has gone. A positive invoice against an
empty till must be funded however small it is. The issue floor,
rollover cutoff, fallback issue lot and solver's progress test use
the denomination of the proceeds. Foreign principal keeps its
own units. At 100 to 1 the 20,000 maturity rolls. At 10^12 buying
half the settled face leaves half the principal, the same payment
dates and half the next coupon. At 10^9 the fitting and construction
cases refuse the unfunded order and book the funded one.

★ Keep the nominal arithmetic floors separate from the prices
restruck each month. The treasury, banks, fund, corporate bond
book, exchange, home market, contractors, education, credit,
households, automatic works and CPI use scaled floors or a
relative comparison. Share counts, physical quantities, normalized
loan pools, rates and the services price relative do not divide.
The last serial payment subtracts the entire balance. Zero there
is exact. A real corporate bond trade in FundLedgerCheck sells
half the face at a unit of 10^12 and keeps half its basis. The basket
check uses paid food, rent and tuition from the 60-month fixture,
rebases at 10^12, reloads scratch slot 10 and doubles the prices.
Both the index and the fee relative double.

Load restores the denomination before the prices and home lots.
These cutoffs are derived and need no new save keys. The first
SaveFileCheck run caught an unseeded copy in estate custody in
all four reformed fixtures. Both restores of that ledger and the
treasury's own restore now seed the cutoff beside the read. The
field comparison and every conservation check stand unchanged.

### What the player sees

★ MoneyText owns the precision for both saved amounts and live
figures. Formats and ui/Money delegate. Whole totals can stay
whole. A fractional total under 10,000 gets the same precision
as a price, down to three significant digits below one. Single
orders keep individual prices through the button, caption and
funding page. Larger aggregates still use compact units. Rounded
columns keep their common heading and mark signed amounts below
their first digit. Only exact zero gets a dash on statements.
The window binds its live denomination beside the currency sign
so an optional detail folds at the same founding amount. The
trade route tip reads the published floor when opened. The bridge
comparison quotes the US-dollar calibration in its source money.
The trace writer retains its historical spelling separately.

★ Ladder accepts a grid in founding money with a Denomination,
or a dimensionless grid. The step-only controls use the same
grids. MagnitudeSteps distinguishes counts, live paper lots and
local money. The latter scales both steps before capping them
at the amount in reach. Research rounds in founding units.
Buyback presets use plain editable decimals that round-trip the
model figure. The cash chip also checks the cost of the slices.

The buttons now select 1,000 kr of the available 2,000 kr and
1 kr at the exchange. The pay-in button says 272.20 kr, which
moves to the fund and appears in History. On checking that run I
found the console still printed 0k kr. The log now also records
272.20 kr. Detailed debt quotes keep the full grouped figure.
The globe hover gives the local rate at the same precision as
Trade. The sector ribbon uses the same total as the ledger.
Diagnostic tables and the historical CSV spelling are separate
from the pages.

### What the guards cover

StepsCheck inspects the constructors and factories and exercises
arbitrary grids with a nondecimal factor as well as the maximum
unit. MoneyWordsCheck runs MoneyRules over the Java syntax trees
of the UI and model. It rejects raw local signs and number writers,
rounded money presets, dimensionless money grids, unconverted
founding steps and floors and absolute cash comparisons. Only the
existing date and volume controls build sliders outside Ladder.
Sixteen isolated bad examples include both former comparisons
using a billionth times the larger of one and the amount. Positive
examples cover permitted typed grids, foreign money, rates,
physical goods and relative comparisons.

This is a syntax check. It can recognize the calls, expressions and
names it sees. It cannot infer units through arbitrary aliases or
prove that a variable is the one actually paid. The real orders,
statements and settlements check that part. The source check
caught a dollar zero on Policy and a fixed discount cutoff on a
debt quote. The separate saved-string guard still cannot detect
bare figures, other currency marks or a screen's own cached text.
This batch leaves cancelling in-flight edits to CUR1.

### Review of the merges

FWR1 landed at a7c63d5d0. Keep its diluted partial warrant
redemption and use a scaled tolerance. The preferred offer can
say why an offering has no warrants. Both that offer and the
repair notice keep numbers. The latter renders in the loaded
city's currency even before the window switches over.

WGB1 landed at da2501283. Keep the floor's hold and dates in
the preview, the typed wage grid and the recorded numeric wage
in History. PolicyPagesCheck found the widely spaced example
wrapped at 480 px. It passed the screenshot's dollar wages to
a formatter in thousands. The test now draws 20 and 22 dollars
as 0.020 and 0.022 model thousands and scales the entire axis
accordingly. Both widths, the gap, the one-row requirement and
all 120 permutations stand. The hover, crowded example and
screenshot checks passed.

### Proof for review 7

MoneyWordsCheck passed 373 assertions. The limit case first tried
to change an empty CPI history. It now prices a basket through
the settling period and takes the last permitted reform through
the ordinary button's model call. It verifies the refusal with
prices still high. MoneySignCheck now requires the fraction and
its sign. The fitting check distinguishes the actual price from
the old whole number and requires the current receipt to agree.

Across the runs in target/mkt/d8, the following passed, including
the reruns of the corrected cases.

- SaveFileCheck, ReadPathCheck, CurrencyCheck, FundLedgerCheck,
  FundCheck, BankCheck, BankStanceCheck, YoungBankCheck,
  CentralBankCheck, PackageCheck, BondCheck and ExchangeCheck.
- BuybackCheck, DebtExchangeCheck, DebtMoneysCheck, BorrowCheck,
  AuctionCheck, GapFundingCheck, FundingPageCheck, BorrowScreenCheck,
  FinancesPanelCheck, BooksPanelCheck and MoneyPagesCheck.
- BasketYearCheck, HomeMarketCheck, LabourCheck, EducationCheck,
  GovernmentPlayerCheck, GovernmentViewCheck, AutoBuildCheck,
  TradeCostCheck, FreightViewCheck and ResearchViewCheck.
  AutoBuildCheck did not reach the sea terminal payback example.
- PolicyPagesCheck, PolicyPreviewCheck, FormatsCheck, MoneySignCheck,
  MoneyWordsCheck, StepsCheck, GlobeCheck, SectorPictureCheck and
  ChartCheck.

DenominationCheck had only the seven known decade differences.
KeptCheck after the merges had the known General care count,
25 of 26. No new red, limit change or known-red entry.

Windows LongPlaytest passed three times. In
%TEMP%/cbs-MKT1-evidence/trace, all eight files in delta8
(d64f330ed) match delta7 byte for byte and by MD5. The merged
run in delta8merged (1f540df32) first changes fundValue at month
883, 67787.138 to 67711.838. This is the exact month, column and
values reported independently in FWR1-notes. The final run in
delta8final (90ead8263), including the receipt fixes, matches all
eight merged files by MD5 and byte comparison. The month 78
overdraft is 3640.314, the closing rate 6.0657%. The merged city
ends at month 2405 with 4,613,920 people.

The fast build at 649a07ee0 left a clean tree, 0 firm and 262
soft Stale findings. The pick against da2501283 is ALL 324.
After review, the 80 runs alone, then the whole-suite dry.

## Review 8, 15 December 2026

A unit of 10^12 is reachable. Reform leaves a high price index
high, so the player can confirm four 1,000-to-1 reforms in the
same month. The test must still find the same face, cash, warning
and diagram at each size. ReformTwin runs inside DenominationCheck.
It compares the plain city with one reformed in stages to 10^3,
10^9 and 10^12, converting local money back to founding amounts
for relative comparisons at 1e-9. Counts, ratios and foreign
amounts stay in their own units.

### Proceeds and the history used at the next rollover

At 3cea629b8 the domestic issue and rollover comparison failed
138 times. At 10^9, for example, the short rollover raised zero
against 1.5540431691 founding thousands in its twin. A fixed
rounding step could turn the proceeds into nothing after the
bids had cleared.

★ Keep the original settlement grid in founding money. A note,
serial, term, floating or linked issue rounds there and converts
back. The foreign issues round in their own money. A quote with
no positive receipts cannot create paper. The rollover reports
the failed attempt, including where the cash to pay the maturity
came from. The booked cash still comes from the treasury change.
The twin checks quotes, actual receipts, principal, unsettled
cash, partial bids, rejected bids, auction counts and the report.

Two failures remained after fixing proceeds. The operating
surplus netted against later maturities lost 1.53 and 0.40
founding thousands. HistorySave rounded each new month's balance
to hundredths of a current thousand. Because rollover reads that
series, the error changed the cash used at maturity.

★ Retain each series' existing precision but apply it before
dividing by the unit. The review paired recordMonth with
redenominate, including the exchange rate, the bank's book,
company prices and sector income. Ratios, people, dollars held
abroad and the world price of land keep their own precision.
No change to the file layout. ReformTwin compares a freshly
recorded month with the same history converted after recording.
In target/mkt/d9/issues the expanded test found 50 differences
in history-red and none in history. The two original cash
assertions stayed intact. The debt and history fix is 943cf813c.

### The wage shown by Set

The same scratch hand on main da2501283 and the review head
3cea629b8 set living costs to 2, the adjustment to zero and
the floor to 0.125 thousands. Both showed “Set $250.00” and
recorded “Wage floor to $125.00 a month”. The orchestrator
assigned the producer here on 15 December at 11:40.

9da4ca8b7 records cashMinimumWage() after the floor is set.
Earlier log entries stay as written. ChartCheck stages the
existing 10% move, proves the unclamped dial doubles the
founding amount, presses through Game and checks the count,
month, kind and full label. The scratch run in
target/mkt/d9/wage-fixed/repro.log now reads

    Set $250.00
    Wage floor to $250.00 a month

### Needs and money diagrams

★ Carry the unit with the diagram, including through changes of
label and style. Closing a Sankey and checking that its two
sides add up use the same founding cent. Goods keep their own
tolerance. SectorView uses that cent to separate sales at home
and abroad. SectorPicture also converts its search bounds for
pixels per unit of money. Treasury, budget and pension warnings
compare with the same month's tax subject to the same founding
minimum. The warning levels, actual amounts, ribbon endpoints,
widths, statement residuals and government deficit are compared
in ReformFlowTwin. With the earlier thresholds restored in a
scratch copy, 63 checks failed. All 151 passed at c938e6f6b
(target/mkt/d9/flows, red and green).

### Money on the other pages

The commercial bank uses BankView for the gains lines, business
and interim loans by sector, and the relative sizes of the bars.
The central bank passes the unit to the same residual calculation
as the sector statements. Housing separates the cutoff for a
cash balance from that for a count of homes or parking spaces.
Services scales its bar for each qualification against the
highest pay in the same money.

ReformPanelTwin tests the calculations used on those pages. It
gives the bank a business loan of 500 founding thousands, actual
gains on two kinds of paper, and fees and costs. It sets up
reported owner bills with only part paid, an outstanding common
charge, unpaid parking dues and a difference in the central
bank's opening balance. The housing strip must retain the row
and the warning colour. Reinstating the old cutoffs caused 28
failures. All 175 assertions passed with the fixes in 2714f6664
(target/mkt/d9/panels).

The search also found comparisons in the household ledger,
the household spending plan, business accounts, the debt chart,
export map, trade ledger and reserve valuation. During review
we kept the original thresholds in founding money. In particular
a row shown at half a dollar still appears at half a founding
dollar. The general screen cutoff is larger and would have lost
that row. The business debt schedule now adds every balance to
the total before deciding which individual rows warrant detail.
A holding quoted in US dollars keeps the US mark and its own
threshold.

MoneyWordsCheck reuses its Krona city for a 75-cent spending
plan and movements in claims and the vault. The old classes
missed five checks, including the US mark. The changed pages
passed all five in target/mkt/d9/details. Both scratch runs
also identified the new twin's deliberate founding issue floor
as a production reference in the previous source guard.

### Fixed amounts in the source

★ Keep one scan of the model and interface in MoneyWordsCheck.
MoneyRules parses Java expressions, follows local bindings and
simple named constants, and distinguishes current local money
from counts, world prices, founding values and rates per 100.
The scan covers comparisons, offsets including compound updates,
limits such as min and max, and rounding calls. A comparison
with exact zero works in any unit. A nonzero cash cutoff or
rounding grid must follow the denomination. The precision of
the final formatter belongs to the unit displayed.

The guard uses declaration and method names and the syntax of
their uses. It cannot infer the unit of an arbitrary return
value or follow a number through arbitrary calls. In particular
amount() may return goods. A new abbreviated name, wrapper or
mixed quantity needs a case in the guard and a comparison in
the twin. The checks on stored words still cannot identify a
bare number, every spelling of a currency, or an unvisited
screen cache.

Three copies in target/mkt/d9/proof each changed one expression
in the clean source. Each added one finding and removed none.
The unmodified scan passed. The mutations were

- Game.domesticProceeds, rounding current proceeds with cents,
  STEP_OR_FLOOR at line 13654.
- CityNeeds, restoring the 1,000 kr minimum as a raw 1 in
  thousands, TOLERANCE at line 834.
- PeopleScreen, returning to a fixed half dollar, TOLERANCE
  at line 5205.

The scan also found thresholds in the all-sectors strip and
its rows. SectorsViewCheck covers the profit, loss and muted
cases. PartnersPage keeps even a small negative price change.
The grant explanation, the fallback for a shop opening, the
net on Services and the invoice in PagePictures keep the same
meaning through a reform. BondMarket starts the largest-face
search at negative infinity. The research default is already
in founding money. A deposit in the ground is a quantity of
the resource. Neither uses the city's current unit.

### First pick and the opening screens

The first laptop pick (c93ecfdde) ran 322 harnesses. Six had
new red lines. BorrowCheck and BorrowScreenCheck distinguished
two questions. A foreign sale can find a buyer and still fail
to cover the fee. The repayment preview needs the offered
face. Issuance needs positive net proceeds. The refusal once
again says that the fixed cost used up the proceeds. All
issuance paths retain the positive-receipt check.

The two additional DenominationCheck lines were FWR1's records
of a repair at load. Cancelled warrants count shares and do
not scale. The seven amounts in the pending transfer repair
do. AlertsCheck had put a String into the automatic builder's
list of MoneyText. Its caused refusal now uses the writer's
type. The same assertions run. These changes are e360c2081.

The Health monthly bill on the wide Books page was clipped
at both tested sizes. Moving the sparkline beside the heading
leaves the full row for the bill with its cents and monthly
unit. The same picture comparison in SankeyCheck that failed
on Windows main in KAN1 also failed on this laptop. The box
passed it without an exemption or a change to the test.

The merge of WRD1-A1 keeps the new Build wording, the two
founding US-dollar bridge benchmarks, the actual order and
shortfall prices and the Land figure beside the order. The
alerts fixture uses the writer that produces a payback refusal.
The box ran 13 harnesses on 4907d2acd. The four borrowing,
repair and alert checks had only the seven registered
DenominationCheck lines. MoneyWordsCheck passed 393 assertions.
Health passed. PanelPagesCheck now reported the three figures
in the household ledger note making a fourth line at 1280 by
560. The shorter note in 23cfc1ac8 retained those figures.

### Current main and the short sale

The second pick was superseded by the required main merge. TXS2
keeps the one-row Taxes page and its previous-rate display.
HHS2 keeps the household journal and its two views. The compact
flow inherits the detailed flow's money tolerance. The journal
is a settled output in PolicySaveInventory. Both batches' save
proofs run. Windows LongPlaytest on b035d7839 passed. All eight
files in %TEMP%/cbs-MKT1-evidence/trace/delta9 match delta8final
byte for byte, including the month of the overdraft.

On 16 December the orchestrator limited further review to the
cash and debt from the short sale. The other work described
above had already been completed. dfd918d0b adds the exact
second reform to the existing rollover test. At a cumulative
unit of 10^6 the city owes 20,000 founding kr, with room to sell
10,000. One twin keeps its founding money. The other drops
three zeros twice. Both must report what they booked, principal
and proceeds, and the same draw on cash to cover the balance.

In target/mkt/d9/issues/twice-red the one-line mutation back
to rounding in current units lost all proceeds and the sale.
The city needed 18,460 founding kr in cash instead of 9,180.68.
The unmutated twin passed (twice-green). A separate build from
an archive of clean CUR1 main 60c11b625 ran the same numeric
rollovers through 10^6 in target/mkt/d9/cur-main/proof/main.
CUR1 alone fixes this example. Its city cent grid produces
10,000 founding kr in replacement principal and 9,289.316339
in proceeds, the same as MKT1 to the tested precision.
The last-place difference between the two implementations is
under 10^-11 founding kr. The merged code uses CUR1's cents
once. It tests the amount after rounding, including the case
where positive bids would leave no cash to book.

### What the merges changed

I repeated the two-reform experiment after merging CUR1, SAVE1
and WRD1-A. Every printed booking in the plain and reformed
pairs matches clean CUR1 byte for byte. The two runs are in
target/mkt/d9/cur-main/final-proof/{main,mkt}. At 10^6 the
rollover draws 9,180.683661 founding kr from cash. The test
also checks that a bid that rounds to zero pays no proceeds,
creates no new principal and reports a failed sale. The debt
that fell due still has to be paid. The final pick repeats
these checks in DenominationCheck.

The first laptop pick with CUR1 exposed a holding that became
visible while the fund rule was held. The fund already owned
3.3389047495706787e-16 Food Processing shares. A split of 10^10
made them visible as 3.338904749570679e-6. KeptCheck 63 now
watches the second hold from its actual start. It accounts for
the opening shares and split, observes each new ledger entry
and reconciles any fill of the one open hand order to the
increase in cumulative purchases. It saw no other buys.
ChainPaneCheck carries the same unit into the following month
when asking for the same picture. KnownRedsCheck's child saw
the extra local JVM options banner. It and the Windows Sankey
picture comparison passed on the box without edits. A later
box connection dropped and the laptop fallback was superseded
by the required main merge. I stopped only that pick's tree.

★ Keep SAVE1's preflight, identity fields and history rules.
Format 69 is the first one with all the receipts and the wage
levy by tier. CUR1 already carried the applied fare in late
format 68 files. The first readable format is 69 and the
launch floor is still unpinned. Fund returns in the calendar
test use the same minimum price in the city's unit. The five
new save identity and timeline fields are metadata.

SaveCompatibilityCheck passed on the archived files. I also
captured the young and grown 69 cities with the publisher's
capture method in target/mkt/d9/format69. I ran nativeFixtures
there with the archived 68 pair and the new pair. The first
run caught the assumption that even a matching backup lacked
identity. An exact match on city, timeline and pair restores
all 18 young rows. A history-only reload still leaves the
whole-pair warning live. The check now requires the full
digest there, and independently requires the single fresh
point on an unmarked copy. Both routes check the warning,
the untouched bytes and the four subsequent writes. The
second run passed, including three audited months from each
age. The archived fixtures are unchanged. Release capture
belongs to the publisher.

WRD1-A's policy and finance wording stays with the current
prices. The merge through 7e4c1433c preserves GLB1-A's two
UserInterface callers, WIN1's 1280 by 720 minimum and column
measurements and LND1-A's live offers and dry, water and ice
areas. LandCheck now proves that rounding to a whole unit
would lose cents in both prices. MoneyWordsCheck computes the
dry and water words from the listed parcels and checks the
converted amount and rate before and after reform. Both failed
on the merge and passed on d2ebc760f.

### Final checks before review

The box pick on d2ebc760f found the card and student loan
charge and its amount cut off in the 1280 by 720 household
statement. Wrapping the caption alone still let the amount
spill 0.8 px on Windows. The row now reserves the amount's
width and two pixels for rounding. The words and amount stay
in full. PanelPagesCheck passed on the box. ReplayCheck's
failed-worker fixture also failed once. It passed unchanged
on the laptop, on the box by name and in the next full pick.

The pick on 119515aaf was ALL. The box ran 324 harnesses in
2,766 seconds. 312 passed and 12 had only main's registered
lines, exit 3. The logs are in target/mkt/d9/pick350b. No
new exemption or change to a timing limit. The maps were
regenerated and Stale reported zero firm findings.

Windows LongPlaytest passed on 119515aaf. Compared with
b035d7839 before the CUR1 and later merges, all eight raw
files changed. The first difference is at month 657. Cash
moves from 20,915.898 to 20,915.900 in the trace's thousands,
savings from 57,892.962 to 57,892.967 and company bond face
from 3,614.868 to 3,614.867. The household, population, build
and labour files first differ at months 658 through 661. The
first different borrowing row is month 713 in place of 706.
The population at month 2,405 moves from 4,613,920 to 4,992,216.
The month 78 example is unchanged. These are measurements
across all the intervening merges. They do not isolate a
single change as the cause. The two sets of files and hashes
are in %TEMP%/cbs-MKT1-evidence/trace/{delta9,delta9final}.
The 80 follows review.

## The 80 after review

REV-MKT1 round 9 passed ef5b0d97e. On 17 December the box ran
that commit under the label MKT1. All 80 runs finished in
28.8 minutes. The local scores and CSVs are in
target/ensemble/MKT1. The [baseline](../ensemble/0.9.351.md)
records both data files and all scores against 0.9.344.

**PASS.** All ten M1 and F1 tests passed across the five
policies. No audit failed or went unread. No run reported a
LongPlaytest finding. Of 25 scored criteria, 23 passed. No
verdict changed. The two informational misses remain AUTO2's
inflation and deflation spells. The longest inflation spell
over 10% had a median of 22 months and a maximum of 44.
Deflation spells had a median of three and a maximum of 23.

There was no population lag. All 16 AUTO2 cities reached
40,000 people, at median month 738 in both runs. The ending
median rose from 5,989,456 to 6,241,213 (1.04 times the
baseline). ZERO_SLACK rose from 3,569,164 to 3,641,496.
ZERO_HOT, SHOCK and HIGH held at 4,784, 57,292 and 27,004.
Across the last 13 baselines, SHOCK ranged from 40,680 to
70,276 and HIGH from 21,759 to 28,742. No comparison called
for a second seed block.

## The cost of the larger city, 17 December

The whole-suite dry on 7d3803254 against 7e4c1433c stopped on
cost alone. The suite had only known reds and no unnamed lines.
The run is /home/jerus/cbs/runs/cbs-gate-MKT1-HbXkeo0s on
the box, copied to %TEMP%/cbs-gate-MKT1-HbXkeo0s. The month
rose from 12.26 yardsticks at matched load to 13.97 (+1.71,
14.0%). The mean time per harness rose from 30.0 to 31.5 s.

★ Measure the work on the map separately. The gate prints
the population and home rows at month 2405. Across the 400
timed months themselves, the average opening population rose
from 2,018,796 to 2,304,904 (+14.2%), standing buildings from
235,164 to 298,206 (+26.8%) and home rows from 356 to 584.
The last city's 368 rows against 823 at the end of main's run
miss that difference. Population alone cannot price the map.

I ran the default LongPlaytest on the box in disposable
checkouts of the two dry-run commits. Each pair used the
same instrumentation on both trees and kept the player's
moves, audits, simulation, clock and yardstick. All four
passed and reached each tree's gate population and home
row count. The scripts, stacks and logs are in
%TEMP%/cbs-MKT1-evidence/cost.

1. Main then MKT1 (base1, mkt1). JFR at 3 ms, model thread
   only, inside simulateMonths(1) at months 2000 through 2399.
   Of 10,799 and 12,777 samples, 701 and 2,709 were in
   Game.reconcileMap. CityRuns.layRail rose from 115 to 1,513
   samples, including 19 to 1,329 in laySidings. The calls
   checking track coverage dominate the new samples. The
   map accounts for an estimated 2.17 extra yardsticks using
   the two sample shares and the gate's matched costs.
2. MKT1 then main (mkt2, base2). With JFR off, I read the
   model thread's CPU clock around the month's reconcileMap
   and private investment, and around MKT1's closing price.
   I counted rail requests and layout changes inside the
   window. The source of reconcileMap and the entire CityMap
   and CityRuns files match byte for byte before probing.

| Mean CPU per month or work over 400 months | Main | MKT1 |
| --- | ---: | ---: |
| Whole month, ms | 66.407 | 77.734 |
| Map, ms | 3.825 | 15.848 |
| Everything outside the map, ms | 62.582 | 61.886 |
| Private investment, included above, ms | 7.186 | 8.632 |
| Yardstick, ms | 5.543 | 5.485 |
| Map share of month | 5.7603% | 20.3875% |
| Layouts changed in 400 calls | 101 | 234 |
| Calls to laySidings | 213 | 334 |
| Sum of requested siding counts across calls | 4,543 | 8,518 |

The requested counts include repeat requests. They measure
work presented to the search, not unique sidings built. The
map took 12.023 ms more per month while the whole month took
11.327 ms more. In the direct runs the rest of the month
took 11.291 and 11.283 yardsticks. Applying the measured map
shares to the stopped run gives 13.97 × 0.203875 less
12.26 × 0.057603 = **2.14 extra yardsticks** for map content.
The remaining work accounts for −0.43 at the gate's load.
This is a phase estimate. The runs have different cities.

Closing the debt market cost 0.0024 ms a month. JFR caught
34 samples in MoneyText (0.27% of MKT1), one in DebtQuote
on main and none on MKT1, and none in AuctionTally. The
auctionNow path fell from 198 samples to 70. MoneyRules runs
in the check only. Individual costs move both ways, but
there is no net rise outside the unchanged map work. The
measurement warrants a cost record without a code change
or a higher margin.

The unchanged tools/cost.sh on scratch copies of the kept
checks and ledger returned 5 with the old record and 0 with
the measured record. The kept run is untouched.

I captured the native format 69 pair and both maps on fe6d21962 because a gate reusing a dry run has no compiled classes or classpath for capture.
