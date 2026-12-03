# The order the month runs in

Generated 2026-12-03 by `ham.citybuildersim.tools.MonthOrder` - the top-level statements of each method below, in order, with the comment above each and where each call goes. Do not edit; regenerate with `Regenerate maps.bat`.

`Game.nextMonth()` is what the clock and the button call; it does the bookkeeping either side of `SimulationEngine.simulateMonth()`, which is the spine. Read the two together. A statement shown as `if (...) {` or `for (...) {` is a whole block; open the source at that line for its body.

## Game.nextMonth() - Game.java lines 14573-15602 (1030 lines)

1. **L14581** `autoSalesThisMonth.clear();`  
   _AUTOMATIC BUILDING FIRST (0.7.73; AutoBuilder), when the player has it on: between the presses, where the player's own Build lands, on the city the last press left and at the prices it was quoted -..._
2. **L14582** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(false);`
3. **L14583** `autoBuilder.pass(this);` → [AutoBuilder.pass](map/AutoBuilder.md) (L1309)
4. **L14584** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(true);`
5. **L14593** `expectations.strikeLevel();` → [Expectations.strikeLevel](map/Expectations.md) (L141)  
   _THE MONTH'S MONEY CONSTANTS, struck before anything in it is priced (0.7.42, THE ANCHOR): at the expected price level the last month ended on, so the month lives at one level from here to the next ..._
6. **L14594** `restrikeMoneyConstants();` → [Game.restrikeMoneyConstants](map/Game.md) (L17899)
7. **L14606** `fundYearEnd();` → [Game.fundYearEnd](map/Game.md) (L6037)  
   _WHAT FALLS DUE IS ROLLED FIRST (0.7.13), before the calendar turns - in the gap between two presses, where a player's own issue lands, so it settles to its buyers and crosses the audit window exact..._
8. **L14607** `rollMaturities();` → [Game.rollMaturities](map/Game.md) (L14346)
9. **L14609** `updateConstructionCost();` → [Game.updateConstructionCost](map/Game.md) (L16436)
10. **L14618** `month++;`  
   _A TREASURY BELOW ZERO USED TO BORROW HERE, before the month began: an emergency note for the gap, six months, sold to the bank._
11. **L14619** `monthsSinceAutosave++;`
12. **L14626** `policyHearsTheMonth();` → [Game.policyHearsTheMonth](map/Game.md) (L1182)  
   _THE CITY HEARS THE MONTH FIRST (R0): the dollar its gold years, the households the pension, the buildings their recipes and forms, before anything in this month is taxed or paid (every Policy lever..._
13. **L14628** `basketHearsTheYear();` → [Game.basketHearsTheYear](map/Game.md) (L17960)  
   _...and the homes' lamp and stove shares of the year (R0e), in a city founded the 1900 way, before this month's fuel is struck (6d)._
14. **L14634** `closeDemolished();` → [Game.closeDemolished](map/Game.md) (L10854)  
   _The buildings the player ordered demolished between the presses close now, as the month after the order starts - the first it is in force for - before anything in it reads the city (0.7.22; THE PLA..._
15. **L14640** `strikeResearchPosts();` → [Game.strikeResearchPosts](map/Game.md) (L1465)  
   _THE RESEARCH POSTS ARE STRUCK NEXT (R3), AFTER THE DEMOLITIONS (R3b): what the month's grants buy within the schools' room, at the wages the labour market has now._
16. **L14644** `servicesManager.getUtilitiesHandler().strikeWiresShare();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374)  
   _...and the grid units' posts beside them (ASH1, REV-ASH1 1): the share of the wires' carry they are offered at for the month, struck from the last dispatch before the posts are counted and held to ..._
17. **L14647** `bank.setMonth(month);` → [Bank.setMonth](map/Bank.md) (L2553)  
   _The bank's clock, for its preferred's anniversaries, and the fund's month (0.7.14)._
18. **L14648** `fund.startMonth();` → [TreasuryFund.startMonth](map/TreasuryFund.md) (L749)
19. **L14651** `equity.startMonth();` → [Equity.startMonth](map/Equity.md) (L420)  
   _The register's month: nothing offered, nothing paid, until it is._
20. **L14652** `exchange.startMonth(month);` → [Exchange.startMonth](map/Exchange.md) (L535)
21. **L14653** `bondMarket.startMonth();` → [BondMarket.startMonth](map/BondMarket.md) (L1276)
22. **L14654** `economyManager.clearEquityFlows();` → [EconomyManager.clearEquityFlows](map/EconomyManager.md) (L1890)
23. **L14672** `treasuryOpening = treasuryRecorded ? treasuryClosing : cash;`  
   _THE WINDOW IS PRESS TO PRESS, not tick to tick._
24. **L14700** `cityDebtRaisedForBank = cityDebtRaisedThisMonth;`  
   _=================================================================== THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21)_
25. **L14701** `cityDiscountForBank = cityDiscountThisMonth;`
26. **L14702** `cityDebtRaisedThisMonth = 0;`
27. **L14703** `cityDiscountThisMonth = 0;`
28. **L14704** `cityPrincipalRepaidThisMonth = 0;`
29. **L14705** `bankPrincipalRepaidThisMonth = 0;`
30. **L14708** `couponsToHouseholds = principalToHouseholds = householdsBoughtPaper = 0;`  
   _The holders' month (0.7.1): what the households were paid on their paper and paid for it._
31. **L14709** `couponsToFirms = principalToFirms = firmsBoughtPaper = 0;`
32. **L14710** `couponsToWorld = principalToWorld = worldBoughtPaper = paperBoughtFromWorld = 0;`
33. **L14711** `outward.startMonth();` → [OutwardInvestment.startMonth](map/OutwardInvestment.md) (L480)
34. **L14712** `foreignDebtRaisedThisMonth = 0;`
35. **L14713** `foreignPrincipalRepaidThisMonth = 0;`
36. **L14714** `foreignInterestPaidThisMonth = 0;`
37. **L14719** `cityInterestPaid = 0;`  
   _Its domestic twin, cleared in the same breath._
38. **L14720** `economyManager.getBusinessDebtManager().startAuditMonth();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
39. **L14721** `sectorInvested.clear();`
40. **L14722** `salvageThisMonth.clear();`
41. **L14723** `salvageBySector.clear();`
42. **L14724** `salvageUsedThisMonth = 0;`
43. **L14725** `householdBalance.beginTaxMonth();` → [HouseholdBalance.beginTaxMonth](map/HouseholdBalance.md) (L453)
44. **L14726** `estateCustody.beginMonth();` → [EstateCustody.beginMonth](map/EstateCustody.md) (L39)
45. **L14727** `double[] poolsBefore = MoneyAudit.pools(this);` → [MoneyAudit.pools](map/MoneyAudit.md) (L616)
46. **L14728** `double householdsBefore = MoneyAudit.householdsHeld(this);` → [MoneyAudit.householdsHeld](map/MoneyAudit.md) (L380)
47. **L14729** `double pooledBefore = 0;`
48. **L14730** `for (double p : poolsBefore) pooledBefore += p;`
49. **L14731** `double interestDue = economyManager.getInterestAccrued();` → [EconomyManager.getInterestAccrued](map/EconomyManager.md) (L2375)
50. **L14733** `bank.startMonth();` → [Bank.startMonth](map/Bank.md) (L1534)
51. **L14734** `foreign.startMonth();` → [ForeignAccounts.startMonth](map/ForeignAccounts.md) (L2877)
52. **L14735** `centralBank.startMonth();` → [CentralBank.startMonth](map/CentralBank.md) (L311)
53. **L14746** `buybackToHouseholds = buybackToHouseholdsUnsettled;`  
   _A BUYBACK BETWEEN THE PRESSES IS DECLARED HERE (0.7.1)._
54. **L14747** `buybackAbroad = buybackAbroadUnsettled;`
55. **L14748** `buybackToHouseholdsUnsettled = buybackAbroadUnsettled = 0;`
56. **L14749** `centralBank.settleRedemptions();` → [CentralBank.settleRedemptions](map/CentralBank.md) (L713)
57. **L14752** `settleTheEdge();` → [Game.settleTheEdge](map/Game.md) (L6450)  
   _...and the dollars the vault took at the strong edge of a band or a peg at the last reprice are paid for here, by their payer (XR2)._
58. **L14754** `centralBank.settleGoldRedeemed();` → [CentralBank.settleGoldRedeemed](map/CentralBank.md) (L905)  
   _...and the D$ the gold the mint paid out at the last reprice took back are retired, M0 down with the gold (FB14)._
59. **L14786** `ForeignAccounts.Regime fxRegime = foreign.getRegime();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722)  
   _THE AUTOPILOT (0.7.0), before anything is priced: with the rule's hand on the dial, the dial goes where the rule says - DebtManager .advisedPolicyRate() on the year's inflation - and holds where it..._
60. **L14787** `if (fxRegime == ForeignAccounts.Regime.PEG) {   // Canada's gold (R0f) is a peg to the US$ at par, so it is tied here...` → [DebtManager.setPolicyRate](map/DebtManager.md) (L79), [DebtManager.tiedRate](map/DebtManager.md) (L364), [ForeignAccounts.currencyGap](map/ForeignAccounts.md) (L1824), [DebtManager.followDial](map/DebtManager.md) (L211), [DebtManager.currencyTermInDial](map/DebtManager.md) (L228), [DebtManager.isAutopilot](map/DebtManager.md) (L116), [DebtManager.getAim](map/DebtManager.md) (L324), [DebtManager.goldRate](map/DebtManager.md) (L380), [Game.getGoldCover](map/Game.md) (L6364), [DebtManager.currencyRate](map/DebtManager.md) (L353), [Game.theRuleCanHoldTheDial](map/Game.md) (L16199), [DebtManager.ruleMonth](map/DebtManager.md) (L242), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
61. **L14808** `strikeTheCurve();` → [Game.strikeTheCurve](map/Game.md) (L16184)  
   _THE CURVE'S EXPECTATIONS, struck once a month after the dial is set (autopilot or not): see strikeTheCurve()._
62. **L14815** `settleTreasury();` → [Game.settleTreasury](map/Game.md) (L21316)  
   _The central bank settles with the treasury: last month's profit remitted, the advances' interest charged, repaid from cash above zero or advanced the shortfall._
63. **L14823** `rollCentralBankAtIssue();` → [Game.rollCentralBankAtIssue](map/Game.md) (L20682)  
   _The central bank's own maturing paper, replaced at issue by its add-on to what the city sold between the presses, par for par (0.7.15, round 2): after the settle, so its money waits for the maturit..._
64. **L14828** `openMarketOperation();` → [Game.openMarketOperation](map/Game.md) (L20198)  
   _The holdings dial (0.7.1): the central bank buys or sells the city's term paper toward its target, after the settle above and before the market is priced._
65. **L14847** `payStudentGrants(studentGrantBill());` → [Game.payStudentGrants](map/Game.md) (L21448), [Game.studentGrantBill](map/Game.md) (L17632)  
   _THE STUDENTS' GRANT, PAID IN THE MONTH IT IS CREDITED (0.7.1)._
66. **L14861** `payEiBenefits();` → [Game.payEiBenefits](map/Game.md) (L21473)  
   _...AND EI, THE SAME WAY (0.7.3)._
67. **L14879** `economyManager.setBankTax(bank.chargeTax(bankProfitTaxRate()));` → [EconomyManager.setBankTax](map/EconomyManager.md) (L1959), [Bank.chargeTax](map/Bank.md) (L4536), [Game.bankProfitTaxRate](map/Game.md) (L4990)  
   _THE BANK PAYS ITS PROFIT TAX, on the month that has just finished._
68. **L14883** `getMarkets().startSellerPricedMonth();` → [Game.getMarkets](map/Game.md) (L3221)  
   _FB3 (FW6-C): the seller-priced goods' markets begin their month here, as the traded goods' do in their clearing: their trades and tally grew for the city's whole life._
69. **L14884** `startOfMonthUpdate();` → [Game.startOfMonthUpdate](map/Game.md) (L15604)
70. **L14885** `simulationEngine.simulateMonth(this);` → [SimulationEngine.simulateMonth](map/SimulationEngine.md) (L32)
71. **L14886** `finalUpdateEconomy();` → [Game.finalUpdateEconomy](map/Game.md) (L16276)
72. **L14887** `economyManager.setPreviousGdp(historySave);` → [EconomyManager.setPreviousGdp](map/EconomyManager.md) (L2761)
73. **L14888** `priceTheDebtMarket();` → [Game.priceTheDebtMarket](map/Game.md) (L16165)
74. **L14892** `if (settleProbeForTest != null) settleProbeForTest.accept(false);`  
   _The paper sold between the presses settles to its holders: the households first, before the month's coupon (0.7.1)._
75. **L14893** `householdsTakeTheirShare();` → [Game.householdsTakeTheirShare](map/Game.md) (L19964)
76. **L14894** `estateCustody.consolidatePaper();` → [EstateCustody.consolidatePaper](map/EstateCustody.md) (L107)
77. **L14895** `if (settleProbeForTest != null) settleProbeForTest.accept(true);`
78. **L14896** `debtManager.processAllDebts(this);` → [DebtManager.processAllDebts](map/DebtManager.md) (L1763)
79. **L14900** `strikeGovernmentBooks();` → [Game.strikeGovernmentBooks](map/Game.md) (L16221)  
   _The government's books, over the same window as the treasury bridge and after the month's coupon has actually been paid._
80. **L14911** `BusinessDebtManager lender = economyManager.getBusinessDebtManager();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)  
   _THE BANK SETTLES, BEFORE THE AUDIT LOOKS._
81. **L14913** `cityPaperSettled = cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper - worldBoughtPaper;`  
   _The residual buyer (0.7.1): what the households, the businesses and the world did not pay for._
82. **L14914** `bank.lend(lender.getLentThisMonth() + cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper` → [Bank.lend](map/Bank.md) (L3387)
83. **L14918** `bank.takeLoanFees(lender.getFeesThisMonth());` → [Bank.takeLoanFees](map/Bank.md) (L3604)  
   _...and the fee on what it lent the businesses, which they were handed their loans net of (0.7.7): pool to pool, so it cancels._
84. **L14919** `bank.takeRepayment(lender.getRepaidThisMonth() + bankPrincipalRepaidThisMonth);` → [Bank.takeRepayment](map/Bank.md) (L3381)
85. **L14935** `bank.takeDiscount(debtManager.getAccretedForBank() + legacyDiscountDue);` → [Bank.takeDiscount](map/Bank.md) (L3045), [DebtManager.getAccretedForBank](map/DebtManager.md) (L3342)  
   _THE DISCOUNT ACCRETES (0.7.1)._
86. **L14936** `legacyDiscountDue = 0;`
87. **L14940** `cityDebtRaisedForBank = 0;`  
   _Settled: the bank has paid for the paper, so it owes nothing for it and MoneyAudit's closing pool is its cash._
88. **L14941** `cityDiscountForBank = 0;`
89. **L14943** `double sectorInterestPaid = 0;`
90. **L14944** `for (Sector s : getSectors().all()) sectorInterestPaid += s.statement().interest;` → [Game.getSectors](map/Game.md) (L3216)
91. **L14950** `double issuerCoupons = bondMarket.getCouponsStruck();` → [BondMarket.getCouponsStruck](map/BondMarket.md) (L1153)  
   _The city's coupons and the businesses' interest, kept by who paid them since 0.7.9 - the same cash and income as their sum, to the bit._
92. **L14951** `bank.takeInterest(interestDue, sectorInterestPaid - issuerCoupons);` → [Bank.takeInterest](map/Bank.md) (L3024)
93. **L14952** `bondMarket.recordCouponIssuerCharge(issuerCoupons);` → [BondMarket.recordCouponIssuerCharge](map/BondMarket.md) (L294)
94. **L14953** `double bankCoupon = bondMarket.getCouponsDueToBank();` → [BondMarket.getCouponsDueToBank](map/BondMarket.md) (L1161)
95. **L14954** `bank.takeBondCoupons(bankCoupon);` → [Bank.takeBondCoupons](map/Bank.md) (L694)
96. **L14955** `bondMarket.recordCouponBankPayment(bankCoupon);` → [BondMarket.recordCouponBankPayment](map/BondMarket.md) (L302)
97. **L14957** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5273)
98. **L14958** `lender.projectLoansSettled();`
99. **L14961** `provideForLosses();` → [Game.provideForLosses](map/Game.md) (L5451)  
   _...and what it sets aside against it, now every loan and write-off of the month is on the books (0.7.8)._
100. **L14984** `bank.payRunning(economyManager.getBankPayroll(), bankMaintenanceDue,` → [Bank.payRunning](map/Bank.md) (L3495), [EconomyManager.getBankPayroll](map/EconomyManager.md) (L145), [EconomyManager.bankOperatingCost](map/EconomyManager.md) (L1415), [BuildingManager.countByName](map/BuildingManager.md) (L8330), [EconomyManager.bankOperatingCostPerLaterBranch](map/EconomyManager.md) (L1422)  
   _...and what its branches cost to run, the ones standing now (0.7.19), the charter exempt from the operating cost (revised), with what a later branch carries of it for the branch rule to read._
101. **L14989** `getSectors().businessServices().sellBankUpkeep(bank.getOperatingCost());` → [Game.getSectors](map/Game.md) (L3216), [Bank.getOperatingCost](map/Bank.md) (L3543)  
   _...and its running cost is bought of Business Services, as the city's upkeep is (HL1; buyUpkeep()): the bank paid it out of its own cash above._
102. **L14990** `bankMaintenanceDue = 0;`
103. **L14998** `capitaliseBank(bank.openBranches(buildingManager.countByName("Commercial Bank")));` → [Game.capitaliseBank](map/Game.md) (L4971), [Bank.openBranches](map/Bank.md) (L2962), [BuildingManager.countByName](map/BuildingManager.md) (L8330)  
   _Capital for whatever branches opened this month._
104. **L15043** `double carryRate = bank.carryRate(debtManager.getPolicyRate());` → [Bank.carryRate](map/Bank.md) (L1396), [DebtManager.getPolicyRate](map/DebtManager.md) (L77)  
   _================================================================= AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD._
105. **L15045** `hotMoney.setRiskOff(worldRiskOffLevel());` → [CapitalFlows.setRiskOff](map/CapitalFlows.md) (L707), [Game.worldRiskOffLevel](map/Game.md) (L2374)  
   _The risk-off the world is in (XR4): handed once here, it holds for the hot money's month below as well._
106. **L15046** `double carryMoved = hotMoney.carryTakeMonth(` → [CapitalFlows.carryTakeMonth](map/CapitalFlows.md) (L542), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [Bank.headroom](map/Bank.md) (L6234)
107. **L15052** `if (carryMoved > 0)      bank.lendCarry(carryMoved);` → [Bank.lendCarry](map/Bank.md) (L730)
108. **L15053** `else if (carryMoved < 0) bank.repayCarry(-carryMoved);` → [Bank.repayCarry](map/Bank.md) (L738)
109. **L15054** `bank.takeCarryInterest(hotMoney.carryInterestOn(carryRate));` → [Bank.takeCarryInterest](map/Bank.md) (L755), [CapitalFlows.carryInterestOn](map/CapitalFlows.md) (L608)
110. **L15058** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5273)  
   _The book just moved, so the capacity every line below reads has to be the one that includes it - strain, and what funding costs._
111. **L15068** `bank.setForeignFundingRate(debtManager.localWholesaleRate(Bank.WHOLESALE_TERM_MONTHS));` → [Bank.setForeignFundingRate](map/Bank.md) (L3855), [DebtManager.localWholesaleRate](map/DebtManager.md) (L1378)  
   _WHAT THE WORLD WOULD PAY TO PARK HERE was handed to the bank here as a function until 0.7.7, for the deposit rate's bid for hot money (rule 3, off CapitalFlows.arrivalsAt(), deleted in 0.7.8 with n..._
112. **L15069** `bank.fundToCover(debtManager.getPolicyRate(), centralBank.getWindowDeferred(), centralBank.getAdvancesToBank());` → [Bank.fundToCover](map/Bank.md) (L3875), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [CentralBank.getWindowDeferred](map/CentralBank.md) (L412), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1002)
113. **L15082** `centralBank.payInterestOnReserves(bank.getPlacementIncome());` → [CentralBank.payInterestOnReserves](map/CentralBank.md) (L415), [Bank.getPlacementIncome](map/Bank.md) (L4176)  
   _...AND THE CENTRAL BANK'S END OF IT (0.7.0), off the bank's own two figures so the two cannot disagree: the policy rate on its reserves, paid in money made; the window's interest, paid back and des..._
114. **L15083** `bank.payWindowInterest(centralBank.chargeWindow(bank.getWindowFundingCost()));` → [Bank.payWindowInterest](map/Bank.md) (L3763), [CentralBank.chargeWindow](map/CentralBank.md) (L428), [Bank.getWindowFundingCost](map/Bank.md) (L3823)
115. **L15084** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3786)
116. **L15085** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3826), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1002)
117. **L15090** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2123)  
   _...and if that left it owing more than it owns, it has failed - and waits for the city, which resolves it now if its setting is automatic (0.7.14; resolveIfAutomatic())._
118. **L15091** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5580)
119. **L15095** `bank.closeMonth();` → [Bank.closeMonth](map/Bank.md) (L4336)  
   _The month is final, so the figure next month's tax is charged on is final too._
120. **L15099** `centralBank.closeMonth();` → [CentralBank.closeMonth](map/CentralBank.md) (L513)  
   _...and the central bank's: its profit struck, to be remitted at the top of next month, or its loss carried._
121. **L15116** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16151)  
   _...AND THE PRICE OF MONEY IS FINAL WITH IT._
122. **L15117** `debtManager.updateInterest();` → [DebtManager.updateInterest](map/DebtManager.md) (L3537)
123. **L15127** `householdBalance.creditDepositInterest(bank.getDepositInterestToHouseholds());` → [HouseholdBalance.creditDepositInterest](map/HouseholdBalance.md) (L6075), [Bank.getDepositInterestToHouseholds](map/Bank.md) (L3665)  
   _...AND THE SAVERS ARE PAID._
124. **L15128** `double sectorInterest = bank.getDepositInterestToSectors();` → [Bank.getDepositInterestToSectors](map/Bank.md) (L3666)
125. **L15135** `economyManager.clearDepositInterest();` → [EconomyManager.clearDepositInterest](map/EconomyManager.md) (L1738)  
   _Cleared before it is handed out, not after, so a month in which the bank pays nothing leaves zeroes behind rather than last month's figures._
126. **L15144** `Parking trust = getSectors().realEstate().parking();` → [Game.getSectors](map/Game.md) (L3216)  
   _The parking pools' trust accounts are depositors too (REV-RES4 4), on the same base the bank charged this on (getSectorDeposits()): their share goes to the accounts pro rata to their cash and is re..._
127. **L15146** `double totalSectorCash = 0, trustCash = trust.commonCash(), homeAccountCash = getSectors().realEstate().homeMarket()....` → [Game.getSectors](map/Game.md) (L3216)  
   _HO1: ...and the homes' common accounts, the same kind of depositor (HomeMarket.creditInterest())._
128. **L15147** `for (String s : Sectors.KEYS) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L701)
129. **L15150** `double depositBase = totalSectorCash + trustCash + homeAccountCash;`
130. **L15151** `trust.creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * trustCash / depositBase : 0);`
131. **L15152** `getSectors().realEstate().homeMarket().creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * homeAc...` → [Game.getSectors](map/Game.md) (L3216)
132. **L15153** `if (sectorInterest > 0 && totalSectorCash > 0) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L701), [EconomyManager.setSectorCash](map/EconomyManager.md) (L706), [EconomyManager.recordDepositInterest](map/EconomyManager.md) (L1740)
133. **L15178** `payDividends();` → [Game.payDividends](map/Game.md) (L5104)  
   _...AND THE OWNERS ARE PAID, before the sectors decide where to keep what is left._
134. **L15179** `tradeShares();` → [Game.tradeShares](map/Game.md) (L5176)
135. **L15189** `settleThePreferred();` → [Game.settleThePreferred](map/Game.md) (L5771)  
   _...and the city's preferred (0.7.14): every block at its third anniversary repaid whole at par with its unpaid dividends, from the bank's capital over its target and the rest by an offering of new ..._
136. **L15199** `bondMarket.takeMonth(month, exchange.cityMarketValue(equity));` → [BondMarket.takeMonth](map/BondMarket.md) (L1309), [Exchange.cityMarketValue](map/Exchange.md) (L1975)  
   _...AND THE BONDS TRADE (0.7.12): the month's coupons paid to their holders, last month's orders withdrawn, every bond valued and every participant's orders posted again - after the shares, and befo..._
137. **L15200** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5394)
138. **L15205** `outward.setPaperBook(debtManager.firmBookRatio(), debtManager.firmBookYield());` → [OutwardInvestment.setPaperBook](map/OutwardInvestment.md) (L455), [DebtManager.firmBookRatio](map/DebtManager.md) (L3283), [DebtManager.firmBookYield](map/DebtManager.md) (L3289)  
   _The businesses' paper at today's curve, struck here as the households' book yield is a few lines below, so paper bought at this month's settle is read at its own yield and not at the short rate it ..._
139. **L15206** `outward.takeMonth(bank.depositRate(), debtManager.worldRate(),` → [OutwardInvestment.takeMonth](map/OutwardInvestment.md) (L248), [Bank.depositRate](map/Bank.md) (L3658), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
140. **L15210** `householdBalance.investAbroad(bank.depositRate(), debtManager.worldRate(), foreign.getRate());` → [HouseholdBalance.investAbroad](map/HouseholdBalance.md) (L5039), [Bank.depositRate](map/Bank.md) (L3658), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the households, by the same rule, with what the owners were just paid._
141. **L15211** `estateCustody.payForeignCoupon(debtManager.worldRate(), foreign.getRate());` → [EstateCustody.payForeignCoupon](map/EstateCustody.md) (L111), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
142. **L15214** `householdBalance.sellPaperForSpread(debtManager.householdBookYield(), bank.depositRate());` → [HouseholdBalance.sellPaperForSpread](map/HouseholdBalance.md) (L5380), [DebtManager.householdBookYield](map/DebtManager.md) (L3312), [Bank.depositRate](map/Bank.md) (L3658)  
   _...and the city's paper, when the spread that brought them in has gone (0.7.1): home to the bank's desk, a little a month._
143. **L15232** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2123)  
   _...AND IF WHAT LANDED AFTER THE CLOSE BROKE IT, IT HAS FAILED THIS MONTH (0.7.8)._
144. **L15233** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5580)
145. **L15268** `double hotBefore = hotMoney.getStock();` → [CapitalFlows.getStock](map/CapitalFlows.md) (L634)  
   _================================================================= AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD._
146. **L15269** `hotMoney.setMonth(month);` → [CapitalFlows.setMonth](map/CapitalFlows.md) (L748)
147. **L15272** `hotMoney.setDoubt(foreign.getDoubtShare());` → [CapitalFlows.setDoubt](map/CapitalFlows.md) (L651), [ForeignAccounts.getDoubtShare](map/ForeignAccounts.md) (L1836)  
   _The hot money takes the break chance of itself home under a peg (XR2): the share the last reprice left, 0 under every other regime._
148. **L15273** `hotMoney.takeMonth(` → [CapitalFlows.takeMonth](map/CapitalFlows.md) (L380), [Bank.depositRate](map/Bank.md) (L3658), [DebtManager.getRate](map/DebtManager.md) (L1590), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2755), [ForeignAccounts.getReserves](map/ForeignAccounts.md) (L2817), [Game.yearlyDepreciation](map/Game.md) (L18026), [Bank.isInsolvent](map/Bank.md) (L2031), [DebtManager.getMonthsSinceForeignDefault](map/DebtManager.md) (L1528)
149. **L15295** `double hotMoved = hotMoney.getStock() - hotBefore;` → [CapitalFlows.getStock](map/CapitalFlows.md) (L634)  
   _THE MONEY MOVES FOR REAL, and now it moves where the audit can see it._
150. **L15296** `if (hotMoved > 0)      bank.receiveHotMoney(hotMoved);` → [Bank.receiveHotMoney](map/Bank.md) (L1907)
151. **L15297** `else if (hotMoved < 0) bank.returnHotMoney(-hotMoved);` → [Bank.returnHotMoney](map/Bank.md) (L1921)
152. **L15298** `bank.setForeignDeposits(hotMoney.getStock());` → [Bank.setForeignDeposits](map/Bank.md) (L1895), [CapitalFlows.getStock](map/CapitalFlows.md) (L634)
153. **L15300** `worldPaperLeavesWithTheMoney(hotBefore);` → [Game.worldPaperLeavesWithTheMoney](map/Game.md) (L19935)  
   _...and the city's paper the world holds leaves with it (CD2, slice 5): sold to the bank's desk, inside the window._
154. **L15304** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3786)  
   _CBK3: trading and hot withdrawals follow the first settle._
155. **L15305** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3826), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1002)
156. **L15310** `bank.strikePayoutStance();` → [Bank.strikePayoutStance](map/Bank.md) (L5239)  
   _BKH1: THE BANK'S CLOSE IS READ FOR ITS CAPITAL PLAN, and its offer follows it: after the late losses, the resolution and the hot money, whose deposits raise the minimum while they leave the equity ..._
157. **L15311** `considerPreferredOffer();` → [Game.considerPreferredOffer](map/Game.md) (L5684)
158. **L15313** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L807)
159. **L15314** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L454)
160. **L15323** `foreign.takeMonth(lastMoneyAudit, economyManager.getMonthGdp());` → [ForeignAccounts.takeMonth](map/ForeignAccounts.md) (L2660), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2755)  
   _...AND THE SAME MONTH, READ AS A BALANCE OF PAYMENTS._
161. **L15355** `foreign.setParity(priceIndex.getParityLevel(), world.getPriceLevel(),` → [ForeignAccounts.setParity](map/ForeignAccounts.md) (L246), [PriceIndex.getParityLevel](map/PriceIndex.md) (L611), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315), [PriceIndex.inflation](map/PriceIndex.md) (L654), [WorldEconomy.realisedInflation](map/WorldEconomy.md) (L362)  
   _THE CAPPED LEVEL, not the index (XR1, star 2: "Basket, rent capped")._
162. **L15374** `foreign.setRealRateDifferential(realRateDifferential());` → [ForeignAccounts.setRealRateDifferential](map/ForeignAccounts.md) (L375), [Game.realRateDifferential](map/Game.md) (L13642)  
   _...AND WHAT THE CITY IS PAYING TO BORROW, AGAINST THE WORLD - IN REAL TERMS (0.7.2)._
163. **L15380** `handTheWorldToTheD();` → [Game.handTheWorldToTheD](map/Game.md) (L2495)  
   _The rate follows parity's trend, the real gap's level, the balance, the cover, the market and the interventions felt (ForeignAccounts, THE FLOAT), and since XR2 the regime holds it where it says (T..._
164. **L15381** `double rateBeforeReprice = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
165. **L15382** `boolean onGoldBeforeReprice = foreign.getRegime() == ForeignAccounts.Regime.GOLD \|\| foreign.isCanadaGold();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722), [ForeignAccounts.isCanadaGold](map/ForeignAccounts.md) (L1532)
166. **L15383** `foreign.setMoneyBase(centralBank.m0(), centralBank.goldRetirable());   // M0 is the gold cover's base, handed right b...` → [ForeignAccounts.setMoneyBase](map/ForeignAccounts.md) (L1619), [CentralBank.m0](map/CentralBank.md) (L1015), [CentralBank.goldRetirable](map/CentralBank.md) (L1025)
167. **L15384** `foreign.repriceCurrency();` → [ForeignAccounts.repriceCurrency](map/ForeignAccounts.md) (L913)  
   _M0 is the gold cover's base, handed right before the reprice (GD3), and what a sale can retire of it (FB14)_
168. **L15392** `if (foreign.brokeThisMonth()) {` → [ForeignAccounts.brokeThisMonth](map/ForeignAccounts.md) (L1838), [Expectations.pegBroke](map/Expectations.md) (L315), [GameLog.note](map/GameLog.md) (L161), [ForeignAccounts.getLastBreakCause](map/ForeignAccounts.md) (L1843), [Game.getCurrency](map/Game.md) (L2960), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [DebtManager.dropGoldAim](map/DebtManager.md) (L386)  
   _...AND A PEG THAT BROKE (XR2, star 4): credibility takes its dent, and the log says so - by the vault or by doubt, and where the D$ landed._
169. **L15401** `noteTheWorldMoneys(rateBeforeReprice);` → [Game.noteTheWorldMoneys](map/Game.md) (L2503)  
   _...AND THE WORLD'S NEWS (WN4): money that ran to safety abroad, a world peg that broke._
170. **L15412** `if (foreign.getRegime() == ForeignAccounts.Regime.GOLD) centralBank.goldPaidOut(foreign.getDefenceLocal());` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722), [CentralBank.goldPaidOut](map/CentralBank.md) (L896), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)  
   _...and what the vault's dollars fetched, if the reprice defended the currency: the central bank's equity line, booked here, after the audit, because no pool moves on it - a capital transaction agai..._
171. **L15413** `else centralBank.dollarsSold(foreign.getDefenceLocal());` → [CentralBank.dollarsSold](map/CentralBank.md) (L839), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)
172. **L15431** `economyManager.getNationalAccounts().setDebtExchangeGain(debtManager.revalueForeign(foreign.getRate()));` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [DebtManager.revalueForeign](map/DebtManager.md) (L1114), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _CD7: the same press books the exchange gain (loss) on the dollar paper - each piece's carrying value in dollars times the move from the rate it was last valued at - on the month the strike already ..._
173. **L15432** `foreign.takeForeignDebt(debtManager.getForeignPrincipalUsd(), foreign.getRate());` → [ForeignAccounts.takeForeignDebt](map/ForeignAccounts.md) (L2763), [DebtManager.getForeignPrincipalUsd](map/DebtManager.md) (L1135), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
174. **L15439** `foreign.revalueVault();` → [ForeignAccounts.revalueVault](map/ForeignAccounts.md) (L3179)  
   _...AND THE VAULT IS WORTH WHAT IT IS WORTH, the same line in the same place (2026-09-21): the vault is kept in dollars, so the reprice just moved its local value, and this books the move as a reval..._
175. **L15440** `debtManager.setTrade(foreign.monthlyExports(), foreign.importCover());` → [DebtManager.setTrade](map/DebtManager.md) (L1264), [ForeignAccounts.monthlyExports](map/ForeignAccounts.md) (L2636), [ForeignAccounts.importCover](map/ForeignAccounts.md) (L2617)
176. **L15441** `debtManager.ageForeignStanding();` → [DebtManager.ageForeignStanding](map/DebtManager.md) (L1521)
177. **L15442** `checkForeignSolvency();` → [Game.checkForeignSolvency](map/Game.md) (L13616)
178. **L15455** `priceIndex.takeMonth(indexPrices(), indexSpends(), indexFees(), indexFeeSpends(), month);` → [PriceIndex.takeMonth](map/PriceIndex.md) (L251), [Game.indexPrices](map/Game.md) (L17788), [Game.indexSpends](map/Game.md) (L17825), [Game.indexFees](map/Game.md) (L17846), [Game.indexFeeSpends](map/Game.md) (L17862)  
   _...AND WHAT THE MONTH COST A FAMILY._
179. **L15467** `double target = debtManager.getInflationTarget();` → [DebtManager.getInflationTarget](map/DebtManager.md) (L432)  
   _The lean is measured against what holding the target takes - the Standard rule's advice and the neutral rate - at any strictness (0.7.52, DebtManager's HOW STRICT); at Standard they are the rule's ..._
180. **L15471** `expectations.financed(centralBank.turnFinancing(economyManager.getNationalAccounts().getAnnualGdp()));` → [Expectations.financed](map/Expectations.md) (L273), [CentralBank.turnFinancing](map/CentralBank.md) (L1097), [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)  
   _...and what the central bank has lent the treasury at auction lately, against the last twelve months' GDP (CBK2; the national accounts' rolling year - EconomyManager.getYearGdp() is struck only at ..._
181. **L15472** `expectations.takeMonth(priceIndex, target, debtManager.getPolicyRate(),` → [Expectations.takeMonth](map/Expectations.md) (L165), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [DebtManager.neutralRate](map/DebtManager.md) (L706), [DebtManager.holdingPath](map/DebtManager.md) (L654), [PriceIndex.hasRate](map/PriceIndex.md) (L662), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
182. **L15475** `handOnExpectations();` → [Game.handOnExpectations](map/Game.md) (L17925)  
   _at what the rule reads, the core (ASH2), on its path (ASH2-H)_
183. **L15481** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3786)  
   _WM2: foreign repricing (and the index/rule it hands on) can lower the window's collateral after the settle the currency's audit read._
184. **L15482** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L807)
185. **L15483** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L454)
186. **L15486** `ownersWipedAbroadThisMonth = 0;`  
   _Declared by BOTH strikes (0.7.14): retain the month's valuation until the final audit has read it, including a resolution before a press._
187. **L15489** `rateHistory[month % 12] = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _A year of the rate, so next year can tell a drift from a run._
188. **L15490** `if (rateHistoryFilled < 12) rateHistoryFilled++;`
189. **L15492** `economyManager.getNationalAccounts().setInvestmentTaxes(householdBalance.getCapitalGainsTax(), householdBalance.getDi...` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalGainsTax](map/HouseholdBalance.md) (L537), [HouseholdBalance.getDividendTax](map/HouseholdBalance.md) (L538)
190. **L15493** `strikeHomeLines();` → [Game.strikeHomeLines](map/Game.md) (L20968)
191. **L15494** `economyManager.getNationalAccounts().setCapitalTaxClaims(householdBalance.getCapitalTaxAssessed(),` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalTaxAssessed](map/HouseholdBalance.md) (L541), [HouseholdBalance.getCapitalTaxOutstanding](map/HouseholdBalance.md) (L546), [HouseholdBalance.getCapitalTaxWrittenOff](map/HouseholdBalance.md) (L542), [HouseholdBalance.getCapitalTaxConsolidated](map/HouseholdBalance.md) (L543)
192. **L15496** `economyManager.getNationalAccounts().setEstateCustody(estateCustody);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)
193. **L15497** `takeTreasuryMonth();` → [Game.takeTreasuryMonth](map/Game.md) (L20976)
194. **L15498** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [HouseholdBalance.closeTaxMonth](map/HouseholdBalance.md) (L458)
195. **L15498** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [EstateCustody.closeMonth](map/EstateCustody.md) (L43)
196. **L15500** `dataSave.setCash(cash);` → [DataSave.setCash](map/DataSave.md) (L1021)
197. **L15534** `postAuditDrift = 0;`  
   _================================================================= NOTHING AFTER THE AUDIT MAY MOVE A POOL._
198. **L15535** `if (lastMoneyAudit != null && lastMoneyAudit.poolsAtClose != null) {` → [MoneyAudit.pools](map/MoneyAudit.md) (L616)
199. **L15554** `printEndOfTurn();` → [Game.printEndOfTurn](map/Game.md) (L21242)
200. **L15556** `deferBorrowingCosts();` → [Game.deferBorrowingCosts](map/Game.md) (L3903)  
   _What each business's borrowing cost it up front this month, deferred to be expensed (0.7.102, A16)._
201. **L15558** `tallyThePartners();` → [Game.tallyThePartners](map/Game.md) (L2052)  
   _The month's trade split to the world's nations (WN3; THE WORLD MARKET), after its last draw: before the history and the autosave._
202. **L15559** `recordMonth();` → [Game.recordMonth](map/Game.md) (L18358)
203. **L15561** `monthRun = true;`  
   _A month has run since the city was founded or loaded: its flows are this month's (0.7.102)._
204. **L15563** `reconcileMap();` → [Game.reconcileMap](map/Game.md) (L2938)  
   _The city map takes the month's buildings (0.7.60): THE CITY MAP._
205. **L15569** `getMarkets().closeMonth();` → [Game.getMarkets](map/Game.md) (L3221)  
   _The month's draws were shown with its fills; a draw from here on is the next month's (FW5, 2026-10-25)._
206. **L15590** `reportSaves();` → [Game.reportSaves](map/Game.md) (L18541)  
   _THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52)._
207. **L15591** `SaveWriter.Job autosaved = null;`
208. **L15592** `if (monthsSinceAutosave >= AUTOSAVE_MONTHS) {` → [Game.autosaveJob](map/Game.md) (L18459)
209. **L15601** `recordForReplay(autosaved);` → [Game.recordForReplay](map/Game.md) (L19262)  
   _A recorded city keeps this whole month, beside the autosave (TR1; THE RECORDING), from the autosave's fill when it made one (TR2)._

## Game.startOfMonthUpdate() - Game.java lines 15604-15940 (337 lines)

1. **L15656** `ensureWorldMarket();` → [Game.ensureWorldMarket](map/Game.md) (L1964)  
   _THE RATE TIMES THE WORLD'S OWN PRICE LEVEL._
2. **L15657** `world.advanceMonth(month);` → [WorldEconomy.advanceMonth](map/WorldEconomy.md) (L270)
3. **L15658** `economyManager.strikeExchangeRate(foreign.getRate(), world.getPriceLevel());` → [EconomyManager.strikeExchangeRate](map/EconomyManager.md) (L348), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315)
4. **L15660** `strikeTheWorldMarket();` → [Game.strikeTheWorldMarket](map/Game.md) (L2017)  
   _...AND THE WORLD'S BAND BEHIND IT (WN3): the January solve when the year has turned, then every good's floor and ceiling from last month's trade; before any market clears._
5. **L15662** `double gold = goldUsdPerOunce(WorldMoneys.monthIndex(month));` → [Game.goldUsdPerOunce](map/Game.md) (L2348), [WorldMoneys.monthIndex](map/WorldMoneys.md) (L274)  
   _Bullion's nominal US$ path and spot exchange already include the dollar's price path (GD4)._
6. **L15663** `if (Double.isFinite(gold) && gold > 0) {` → [EconomyManager.getMarkets](map/EconomyManager.md) (L51), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
7. **L15682** `if (priceIndex.isBased()) {` → [PriceIndex.isBased](map/PriceIndex.md) (L583), [LabourMarket.updateCostOfLiving](map/LabourMarket.md) (L479), [PriceIndex.getIndex](map/PriceIndex.md) (L581), [Expectations.monthlyExpected](map/Expectations.md) (L147)  
   _...half of it from what people expect, once the basket is based (0.7.42): see LabourMarket, HALF WHAT PEOPLE EXPECT, HALF THE CHASE._
8. **L15689** `labourMarket.followAverageWage(populationManager.getAverageWage());` → [LabourMarket.followAverageWage](map/LabourMarket.md) (L986), [PopulationManager.getAverageWage](map/PopulationManager.md) (L175)  
   _The floor's tie to the average wage (WG1) is struck once a month from last month's wages, before repriceLabour() walks them._
9. **L15709** `landManager.updateMarket(populationManager.getPopulation());` → [LandManager.updateMarket](map/LandManager.md) (L756), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _what the next parcel costs, are both inputs to everything below._
10. **L15711** `economyManager.setLandPricePerSqFt(landManager.getPricePerSqFt());` → [EconomyManager.setLandPricePerSqFt](map/EconomyManager.md) (L376), [LandManager.getPricePerSqFt](map/LandManager.md) (L634)
11. **L15712** `pushLandByRelief();` → [Game.pushLandByRelief](map/Game.md) (L11696)
12. **L15722** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16151)  
   _THE BANK PRICES THE MONEY, BEFORE ANYTHING IS PRICED OFF IT._
13. **L15727** `economyManager.getBusinessDebtManager().setLendingOpen(` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.getBranches](map/Bank.md) (L5884), [Bank.isInsolvent](map/Bank.md) (L2031)  
   _A failed bank lends nothing._
14. **L15740** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5394)  
   _...its bonds and its book's concentration re-read first (0.7.12), so the rule and the prices below read the book as it stands._
15. **L15741** `double growth = bank.lendingGrowthLimit();` → [Bank.lendingGrowthLimit](map/Bank.md) (L5536)
16. **L15742** `boolean keepGoingOnly = bank.lendsOnlyToKeepBorrowersGoing();` → [Bank.lendsOnlyToKeepBorrowersGoing](map/Bank.md) (L5570)
17. **L15747** `economyManager.getBusinessDebtManager().setCapitalRule(growth, keepGoingOnly, bank.leverageBinds());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.leverageBinds](map/Bank.md) (L5136)  
   _...the insured mortgages with the rest while the leverage ratio binds (0.7.11, round 2): then a mortgage uses the capital the bank is short of like any loan (BusinessDebtManager, THE LANDLORDS' MOR..._
18. **L15748** `economyManager.getBusinessDebtManager().setProjectBudget(bank);` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
19. **L15749** `householdBalance.setCapitalRule(growth, keepGoingOnly);` → [HouseholdBalance.setCapitalRule](map/HouseholdBalance.md) (L1032)
20. **L15756** `economyManager.getBusinessDebtManager().setConcentrationCharges(concentrationCharges());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Game.concentrationCharges](map/Game.md) (L5434)  
   _...and every business's spread sits on the bank's prime (0.7.7; the city's rate until then), on the dial as it stands this month - and the landlords' insured mortgages are written and renewed at th..._
21. **L15757** `economyManager.updateBusinessCredit(bank.prime(debtManager.getPolicyRate()),` → [EconomyManager.updateBusinessCredit](map/EconomyManager.md) (L724), [Bank.prime](map/Bank.md) (L1266), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [Bank.insuredMortgageRate](map/Bank.md) (L1287)
22. **L15761** `bondMarket.strikeCoupons();` → [BondMarket.strikeCoupons](map/BondMarket.md) (L1106)  
   _...and the bonds' coupons struck on the same face the interest bills just were, by who holds each now (0.7.12)._
23. **L15766** `economyManager.chargePropertyTax();` → [EconomyManager.chargePropertyTax](map/EconomyManager.md) (L904)  
   _Property tax with the interest bill, and for the same reason: both are owed before the month's statements run, so what each sector banks is already net of them._
24. **L15770** `chargeBuildingMaintenance();` → [Game.chargeBuildingMaintenance](map/Game.md) (L9214)  
   _The repair bill on the housing stock, before EITHER statement runs - it is an expense on one of them and revenue on the other._
25. **L15774** `chargeFreight();` → [Game.chargeFreight](map/Game.md) (L9163)  
   _...and the freight bill on the month's trade, for exactly the same reason: an expense on eleven sets of books and revenue on a twelfth._
26. **L15777** `outward.payCoupons(debtManager.worldRate(), foreign.getRate(), economyManager);` → [OutwardInvestment.payCoupons](map/OutwardInvestment.md) (L218), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the coupon on the dollars its businesses hold abroad, struck as a line of their profit and kept abroad: the profit tax and the dividend see it, the till pays them (HD1, 2026-10-29; HD2, 2026..._
27. **L15791** `ham.citybuildersim.sectors.Construction construction = getSectors().construction();` → [Game.getSectors](map/Game.md) (L3216)  
   _THE MONTH'S BUILDING WORK, AS THE STATEMENT WILL CARRY IT._
28. **L15792** `double constructionWorkDone = construction.getRecognisedThisMonth();`
29. **L15794** `if (construction.getFittingThisMonth() != 0) constructionWorkDone += construction.getFittingThisMonth();`  
   _...and the equipment the builders were paid to fit to standing buildings since the last strike banked its ledger (R1b): capital too, on the builders' side, once._
30. **L15797** `buyPowerFuel();` → [Game.buyPowerFuel](map/Game.md) (L6548)  
   _The coal the utility burned last month, bought from the market before the strike banks its sellers' ledgers (PW1; buyPowerFuel())._
31. **L15806** `economyManager.strikeSectors();` → [EconomyManager.strikeSectors](map/EconomyManager.md) (L1443)  
   _EVERY SECTOR'S STATEMENT, STRUCK AND BANKED, and the month's VAT settled from the same figures between the two halves._
32. **L15808** `getMarkets().rowDrawsBeforeStrike(getSectors());` → [Game.getMarkets](map/Game.md) (L3221), [Game.getSectors](map/Game.md) (L3216)  
   _...the month's draws before the strike - the railway's diesel, its trucks', bitumen ordered between the presses - back on their sellers' rows the strike just cleared (FW5, 2026-10-25)._
33. **L15810** `settleReserve();` → [Game.settleReserve](map/Game.md) (L6578)  
   _...and the strategic reserve's month, beside the businesses it traded with (0.7.85)._
34. **L15812** `settlePublicLicences();` → [Game.settlePublicLicences](map/Game.md) (L6595)  
   _...and the licences the city's own patented works accrued last month (R2c-P), paid abroad in the same strike._
35. **L15816** `for (Sector s : getSectors().all()) {` → [Game.getSectors](map/Game.md) (L3216)  
   _...and the sales tax a business claimed back on the buildings it bought reached its till at the bank (Sector.bank()) as cash back on them, so the month's building spending is net of it (0.7.19)._
36. **L15822** `economyManager.setCityCrude(reserve.getTonnes(), reserve.getSettledImports(), reserve.getSettledExports());` → [EconomyManager.setCityCrude](map/EconomyManager.md) (L97), [StrategicReserve.getTonnes](map/StrategicReserve.md) (L81), [StrategicReserve.getSettledImports](map/StrategicReserve.md) (L101), [StrategicReserve.getSettledExports](map/StrategicReserve.md) (L102)  
   _The reserve's crude among the goods held, and what it bought and shipped among the trade (0.7.85)._
37. **L15824** `economyManager.setUtilityImports(servicesManager.getUtilitiesHandler().getFuelImported() + servicesManager.getUtiliti...` → [EconomyManager.setUtilityImports](map/EconomyManager.md) (L106), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374)  
   _...and the coal the utility bought from the world and the upkeep it paid abroad (PW1; buyPowerFuel())._
38. **L15825** `economyManager.updateNationalAccounts(` → [EconomyManager.updateNationalAccounts](map/EconomyManager.md) (L2399), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Crime.getGrossCost](map/Crime.md) (L452), [Education.getGrossCost](map/Education.md) (L936), [EconomyManager.getResearchBill](map/EconomyManager.md) (L2272), [EconomyManager.getTransitBill](map/EconomyManager.md) (L2313), [EconomyManager.getCityMaintenanceBill](map/EconomyManager.md) (L1397), [LandManager.getLandSalesThisMonth](map/LandManager.md) (L636), [LandManager.getLandPurchasesThisMonth](map/LandManager.md) (L638), [EconomyManager.getTotalPropertyTax](map/EconomyManager.md) (L915)
39. **L15889** `monthlyMaterialImports = 0;`  
   _THE CAPITAL AND LAND ACCUMULATORS ARE NOT CLEARED HERE ANY MORE._
40. **L15890** `monthlyMaterialImportBill = 0;`
41. **L15895** `updateHouseholdAccounts();` → [Game.updateHouseholdAccounts](map/Game.md) (L4287)  
   _The households' month - and with it the bank's account fees and (0.7.19) its customers, the fees over the fee, which the branch rule in runPrivateInvestment() below reads._
42. **L15903** `motoring.month(this);` → [Motoring.month](map/Motoring.md) (L342)  
   _...AND THEY SPEND SOME OF IT ON A CAR._
43. **L15910** `getSectors().realEstate().homeMarket().month(this);` → [Game.getSectors](map/Game.md) (L3216)  
   _...AND THE HOMES CHANGE HANDS (HO1): what the month's estates, leavers and defaulters must sell, what Real Estate lists, who buys with what savings and a loan, and the charges struck for the next s..._
44. **L15918** `luxuryCounter.shop(this);` → [LuxuryCounter.shop](map/LuxuryCounter.md) (L121)  
   _...AND THEY SPEND THE REST OF IT ON SOMETHING THEY DO NOT NEED._
45. **L15927** `luxuryCounter.dine(this);` → [LuxuryCounter.dine](map/LuxuryCounter.md) (L72)  
   _...AND THE KITCHENS, right after, because they are the same kind of purchase out of the same surplus._
46. **L15931** `economyManager.settleBusinessCredit(month);` → [EconomyManager.settleBusinessCredit](map/EconomyManager.md) (L1673)  
   _Then advance the loans, take back matured principal, and lend to whichever sector the month left short._
47. **L15937** `runPrivateInvestment();` → [Game.runPrivateInvestment](map/Game.md) (L3950)  
   _Businesses get their turn: shrink first - where the bank's branches past what this month's fees cover at last month's cost close (0.7.19, runRetirement()) - then look at demand, forecast it forward..._
48. **L15939** `printStartOfMonth();` → [Game.printStartOfMonth](map/Game.md) (L15941)

## SimulationEngine.simulateMonth() - SimulationEngine.java lines 32-166 (135 lines)

1. **L33** `game.moneyHearsTheMonth();` → [Game.moneyHearsTheMonth](map/Game.md) (L1171)
2. **L68** `int siteOutput = game.workTheFittings();` → [Game.workTheFittings](map/Game.md) (L1709)  
   _...less the fittings the crews work first (R1b; Game.workTheFittings()): after the repairs, before the sites, struck here once and used for the advance and for the work the sector is paid for below._
3. **L73** `game.investorsHandAbroad();` → [Game.investorsHandAbroad](map/Game.md) (L8998)  
   _The foreign contractor's month beside the city's own (FC1; FC2): the queue at home past the threshold handed to him, and his month on his book - see Game, THE FOREIGN CREWS._
4. **L74** `Game.ForeignOffer foreign = game.foreignCrewsOffer();` → [Game.foreignCrewsOffer](map/Game.md) (L8934)
5. **L78** `game.getBusinessInvestment().beforeSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L3873)  
   _His points are in the month the sites take, and not on a rushed site's overtime (FC1b): his crews are not the city's._
6. **L79** `java.util.List<BuildingManager.Completion> opened = buildingManager.advanceConstruction(siteOutput + foreign.points()...` → [BuildingManager.advanceConstruction](map/BuildingManager.md) (L5866)
7. **L80** `game.getBusinessInvestment().afterSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L3873)
8. **L81** `game.recordCompletions(opened);` → [Game.recordCompletions](map/Game.md) (L17357)
9. **L84** `game.fitWhatFinished(opened);` → [Game.fitWhatFinished](map/Game.md) (L1367)  
   _...and what the buildings that opened come with (R1b): in a city founded the 1900 way, only the equipment that pays for a new building; nothing in a city founded the default way, where every buildi..._
10. **L100** `game.getRecipes().apply(game);   // the ways the buildings run, at the counts the month leaves (R1c): first, the stea...` → [Game.getRecipes](map/Game.md) (L1241)  
   _...AND THE 1900 FORMS AT REST (R1b; R1's stranger's review, 2026-11-05): the shares the counts set, said again now that the month has changed the counts' weights._
11. **L101** `game.getEquipmentForms().apply(game);` → [Game.getEquipmentForms](map/Game.md) (L1247)  
   _the ways the buildings run, at the counts the month leaves (R1c): first, the steam form below weighs each building by its electricity_
12. **L109** `game.drawSiteMaterials(buildingManager.takeMaterialsDue());` → [Game.drawSiteMaterials](map/Game.md) (L10423), [BuildingManager.takeMaterialsDue](map/BuildingManager.md) (L5995)  
   _...and the material that work drew on, bought now, and the work itself recognised on the same figure the sites advanced by._
13. **L113** `double overtime = buildingManager.getOvertimePoints();` → [BuildingManager.getOvertimePoints](map/BuildingManager.md) (L6151)  
   _The site output the crews had: what the sites were left after the repairs, and - on the city's rushed sites (0.7.22) - the hours they worked over it, or the hours a tired crew lost._
14. **L114** `double ownMonth = overtime == 0 ? siteOutput : siteOutput + overtime;`
15. **L116** `game.settleForeignCrews(foreign, buildingManager.getPointsBuilt() - Math.max(0, ownMonth));` → [Game.settleForeignCrews](map/Game.md) (L8957), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6011)  
   _...and the contractor is paid for what the sites took past the city's own month (FC1)._
16. **L118** `game.settleCrewsOnSites();` → [Game.settleCrewsOnSites](map/Game.md) (L9140)  
   _...and the crews on the sites handed them (FC2b), billed as FC1's are; their points are not in getPointsBuilt()._
17. **L119** `game.recogniseSiteWork(buildingManager.takeRevenueDue(), buildingManager.getPointsBuilt(),` → [Game.recogniseSiteWork](map/Game.md) (L10531), [BuildingManager.takeRevenueDue](map/BuildingManager.md) (L8274), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6011)
18. **L125** `game.settleSiteContracts(buildingManager.takeContractsDue());` → [Game.settleSiteContracts](map/Game.md) (L10471), [BuildingManager.takeContractsDue](map/BuildingManager.md) (L8283)  
   _...and each owner pays the material its work drew at the price it was drawn at, less what its quote allowed (0.7.19): the escalation clause, settled on the same month's work._
19. **L130** `game.settleConstructionControl(buildingManager.takeControlEvents());` → [Game.settleConstructionControl](map/Game.md) (L11186), [BuildingManager.takeControlEvents](map/BuildingManager.md) (L6144)  
   _...and what the player's hand on the queue left (0.7.22): the overtime on the city's rushed sites paid and paid out as wages, a cancelled order's refund, and a finished demolition's material and gr..._
20. **L139** `servicesManager.updateInfrastructure();` → [ServicesManager.updateInfrastructure](map/ServicesManager.md) (L269)  
   _Roads, before anything reads them._
21. **L146** `updatePopulation(game);` → [SimulationEngine.updatePopulation](map/SimulationEngine.md) (L168)  
   _Recount the posts and refresh the wage arrays._
22. **L162** `game.advanceDemographics();` → [Game.advanceDemographics](map/Game.md) (L16610)  
   _THE POPULATION STEP._
23. **L164** `updateEconomy(game);` → [SimulationEngine.updateEconomy](map/SimulationEngine.md) (L182)
24. **L165** `updateServices(game);` → [SimulationEngine.updateServices](map/SimulationEngine.md) (L255)

## SimulationEngine.updatePopulation() - SimulationEngine.java lines 168-180 (13 lines)

1. **L173** `game.strikeBuildersCrews();` → [Game.strikeBuildersCrews](map/Game.md) (L8805)  
   _The builders strike their crews before the posts are counted (0.7.17): the work ahead says how many of their posts they offer, and the labour market fills what is offered._
2. **L174** `game.updatePopulation();` → [Game.updatePopulation](map/Game.md) (L16460)
3. **L175** `populationManager.updateJobs(game.getJobs());` → [PopulationManager.updateJobs](map/PopulationManager.md) (L124), [Game.getJobs](map/Game.md) (L16473)
4. **L178** `game.repriceLabour();` → [Game.repriceLabour](map/Game.md) (L18263)  
   _Between these two on purpose: the market prices against this month's posts, and the wage bill below multiplies by the price it sets._
5. **L179** `populationManager.UpdateTotalWagePerType();` → [PopulationManager.UpdateTotalWagePerType](map/PopulationManager.md) (L376)

## Game.advanceDemographics() - Game.java lines 16610-17191 (582 lines)

> Ages the city, moves people in and out, and rebuilds the households.

1. **L16615** `migration.recordWages(populationManager.getStaffedWagePerTier(),` → [Migration.recordWages](map/Migration.md) (L705), [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280), [PriceIndex.getIndex](map/PriceIndex.md) (L581)  
   _In REAL terms - see Migration.recordWages()._
2. **L16629** `double[] fill = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _WHAT THE HEALTH SERVICE COULD ACTUALLY DO THIS MONTH, measured before anybody ages, is born, dies or moves._
3. **L16630** `double childcareCoverage = careCoverage(CareType.CHILDCARE, fill);` → [Game.careCoverage](map/Game.md) (L17250)
4. **L16631** `double seniorCoverage    = careCoverage(CareType.SENIOR, fill);` → [Game.careCoverage](map/Game.md) (L17250)
5. **L16632** `double generalCoverage   = careCoverage(CareType.GENERAL, fill);` → [Game.careCoverage](map/Game.md) (L17250)
6. **L16633** `double generalCapacity   =` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9342)
7. **L16635** `double servedThisMonth   = cohorts.total();` → [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
8. **L16649** `double[] affordable = new double[CareType.values().length];`  
   _...AND WHAT THE PRICE AT THE DOOR TAKES OFF IT (2026-09-19)._
9. **L16650** `java.util.Arrays.fill(affordable, 1);`
10. **L16651** `for (CareType care : CareType.values()) {` → [Game.careAffordability](map/Game.md) (L17269)
11. **L16654** `childcareCoverage *= affordable[CareType.CHILDCARE.ordinal()];`
12. **L16655** `seniorCoverage    *= affordable[CareType.SENIOR.ordinal()];`
13. **L16656** `generalCoverage   *= affordable[CareType.GENERAL.ordinal()];`
14. **L16659** `healthcare.noteCoverage(childcareCoverage, generalCoverage, seniorCoverage);` → [Healthcare.noteCoverage](map/Healthcare.md) (L646)  
   _...and the service keeps the three, so a screen shows the coverage the month read rather than one it worked out from the beds._
15. **L16671** `MedicalRows medicalRows = medicalRows();` → [Game.medicalRows](map/Game.md) (L1584)  
   _...AND THE MEDICINE THE CITY KNOWS (R2f, research-design Q17)._
16. **L16672** `sickness.setMedicine(medicalRows, month, generalCoverage);` → [Sickness.setMedicine](map/Sickness.md) (L241)
17. **L16675** `double[] served = new double[CareType.values().length];`  
   _What the beds could do; the service takes the priced-out off it._
18. **L16676** `for (CareType care : CareType.values()) {` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9342)
19. **L16690** `generalCapacity = served[CareType.GENERAL.ordinal()]`  
   _...AND WHAT THE SICK RATE READS IS THE PEOPLE TREATED, not the beds built: the people the beds could take, less the ones the fee turned away, over the people._
20. **L16703** `double[] mortalityFactors = Healthcare.mortalityFactors(` → [Healthcare.mortalityFactors](map/Healthcare.md) (L406)  
   _BOTH ENDS OF A LIFE, and now the beginning of one too._
21. **L16714** `double[] unhousedByBand = families.unhousedPeopleByBand();` → [FamilyModel.unhousedPeopleByBand](map/FamilyModel.md) (L345)  
   _THE UNHOUSED AND THE ORPHANS DIE SOONER (2026-09-11)._
22. **L16715** `unhousedByBand[AgeBand.ADULT.ordinal()] += unemployment.getUnhoused();` → [Unemployment.getUnhoused](map/Unemployment.md) (L152)
23. **L16716** `double[] orphansByBand = new double[AgeBand.values().length];`
24. **L16717** `double[] inBand = new double[AgeBand.values().length];`
25. **L16718** `for (AgeBand b : AgeBand.values()) {` → [FamilyModel.getOrphans](map/FamilyModel.md) (L262), [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
26. **L16722** `double[] careFactors = mortalityFactors;`
27. **L16723** `mortalityFactors = Unemployment.blendMortality(mortalityFactors,` → [Unemployment.blendMortality](map/Unemployment.md) (L490), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
28. **L16735** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L878), [CausesOfDeath.baseFactor](map/CausesOfDeath.md) (L735)  
   _...AND TODAY'S CAUSES' HISTORY (MED2)._
29. **L16748** `if (!sickness.isSeeded()) {` → [Sickness.isSeeded](map/Sickness.md) (L416), [Sickness.seed](map/Sickness.md) (L342), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _...AND THE PEOPLE WHO STAYED SICK (2026-09-11)._
30. **L16752** `double[] illness = sickness.deathRates();` → [Sickness.deathRates](map/Sickness.md) (L276)
31. **L16759** `double[] violence = new double[AgeBand.values().length];`  
   _...AND THE PEOPLE VIOLENCE KILLED (2026-09-11)._
32. **L16760** `double adultsBefore = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
33. **L16761** `violence[AgeBand.ADULT.ordinal()] = adultsBefore > 0` → [Crime.getKilled](map/Crime.md) (L413)
34. **L16781** `double[][] causeRates = causesOfDeath.rates(month, inBand, mortalityFactors,` → [CausesOfDeath.rates](map/CausesOfDeath.md) (L903), [Game.getWaterRatio](map/Game.md) (L3207), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6022), [Health.getOutbreakSeverity](map/Health.md) (L364), [PopulationCohorts.getLastBirths](map/PopulationCohorts.md) (L134)  
   _...AND WHAT THEY DIE OF (R0b)._
35. **L16784** `double[] causeTotals = CausesOfDeath.bandTotals(causeRates);` → [CausesOfDeath.bandTotals](map/CausesOfDeath.md) (L533)
36. **L16786** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L878), [CausesOfDeath.keptFactor](map/CausesOfDeath.md) (L510)  
   _...held off for a harness fixture (R0b call 7): no cause, and the swing whole._
37. **L16791** `cohorts.advanceMonth(mortalityFactors, illness, violence, causeTotals,` → [PopulationCohorts.advanceMonth](map/PopulationCohorts.md) (L242), [Healthcare.birthFactor](map/Healthcare.md) (L425)
38. **L16794** `causesOfDeath.book(month, causeRates, cohorts.getCauseDeaths(),` → [CausesOfDeath.book](map/CausesOfDeath.md) (L982), [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154), [CausesOfDeath.baseDeaths](map/CausesOfDeath.md) (L810)  
   _MED2: the base's dead named too, by the shares the factor was struck at._
39. **L16796** `sickness.setLastDeaths(cohorts.getIllnessDeaths());` → [Sickness.setLastDeaths](map/Sickness.md) (L448), [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
40. **L16800** `double[] dyingByBand = new double[AgeBand.values().length];`  
   _Who among them were orphans, and who had no home - for the running totals on the graphs._
41. **L16801** `for (AgeBand b : AgeBand.values()) dyingByBand[b.ordinal()] = cohorts.getDying(b);` → [PopulationCohorts.getDying](map/PopulationCohorts.md) (L143)
42. **L16802** `double[] spreadDead = cohorts.getIllnessDeaths();` → [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
43. **L16803** `double[] killedDead = cohorts.getKilled();` → [PopulationCohorts.getKilled](map/PopulationCohorts.md) (L145)
44. **L16804** `double[] causedDead = cohorts.getCauseDeaths();` → [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154)
45. **L16805** `for (int b = 0; b < spreadDead.length; b++) spreadDead[b] += killedDead[b] + causedDead[b];`
46. **L16806** `double[] outsideDead = Unemployment.attributeDeaths(careFactors,` → [Unemployment.attributeDeaths](map/Unemployment.md) (L526), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
47. **L16809** `lastOrphanDeaths = outsideDead[0];`
48. **L16810** `lastUnhousedDeaths = outsideDead[1];`
49. **L16817** `cohorts.leave(AgeBand.ADULT, unemployment.takeEvicted());` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522), [Unemployment.takeEvicted](map/Unemployment.md) (L218)  
   _...AND THE EVICTED WHO GIVE UP ON THE CITY LEAVE._
50. **L16820** `lastAdultMortality = AgeBand.monthlyFromAnnual(` → [AgeBand.monthlyFromAnnual](map/AgeBand.md) (L172)  
   _Kept for the skills step below: the graduates die at the rate the adults do, and that rate depends on the clinics._
51. **L16834** `double adultsAlreadyHere = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)  
   _Who works this month: the adults who were already living here, read off before migration moves anybody._
52. **L16841** `HouseholdBalance.BankruptcyDepartures discharged = householdBalance.prepareBankruptcyDepartures(cohorts);` → [HouseholdBalance.prepareBankruptcyDepartures](map/HouseholdBalance.md) (L5790)  
   _The families the bank discharged last month are leaving._
53. **L16842** `migration.setBankruptcyDepartures(discharged.people());` → [Migration.setBankruptcyDepartures](map/Migration.md) (L1052)
54. **L16852** `double askedBurden = getSectors().realEstate().housingMarket().askedBurden(this, households.getDisposableIncome());` → [Game.getSectors](map/Game.md) (L3216), [HouseholdAccounts.getDisposableIncome](map/HouseholdAccounts.md) (L432)  
   _...and what a flat costs here, which is a PULL rather than a push and so is set in the same place for a different reason._
55. **L16853** `migration.setRentBurden(Double.isFinite(askedBurden) ? askedBurden : households.getRentBurden());` → [Migration.setRentBurden](map/Migration.md) (L325), [HouseholdAccounts.getRentBurden](map/HouseholdAccounts.md) (L479)
56. **L16857** `migration.setCrimeVsCanada(crime.getRateVsCanada());` → [Migration.setCrimeVsCanada](map/Migration.md) (L368), [Crime.getRateVsCanada](map/Crime.md) (L436)  
   _...and what last month's crime says about living here._
57. **L16862** `migration.setDoors(buildingManager.homesBySize());` → [Migration.setDoors](map/Migration.md) (L932), [BuildingManager.homesBySize](map/BuildingManager.md) (L8813)  
   _...and the doors standing today, which the room the placement has left is asked against (0.7.17): arrivals are bounded by it._
58. **L16863** `getSectors().realEstate().housingMarket().prepareMigration(this);` → [Game.getSectors](map/Game.md) (L3216)
59. **L16867** `migration.setYearMix(foundedUnfitted() ? ArrivalMix.at(month) : null);` → [Migration.setYearMix](map/Migration.md) (L1277), [Game.foundedUnfitted](map/Game.md) (L1257), [ArrivalMix.at](map/ArrivalMix.md) (L145)  
   _...and, in a city founded the 1900 way, what the world's movers hold this year (R0d; ArrivalMix): the skills the month's arrivals are drawn from._
60. **L16869** `double netMigration = migration.monthlyNet(` → [Migration.monthlyNet](map/Migration.md) (L945), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137), [Game.getHouseholdCapacity](map/Game.md) (L16464), [BuildingManager.getTotalHomes](map/BuildingManager.md) (L8802), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)
61. **L16883** `discharged = householdBalance.limitBankruptcyDepartures(discharged, migration.getLastBankruptcyDepartures());` → [HouseholdBalance.limitBankruptcyDepartures](map/HouseholdBalance.md) (L5820), [Migration.getLastBankruptcyDepartures](map/Migration.md) (L1056)
62. **L16884** `cohorts.migrate(netMigration, discharged);` → [PopulationCohorts.migrate](map/PopulationCohorts.md) (L463)
63. **L16886** `population = populationManager.applyPopulation(` → [PopulationManager.applyPopulation](map/PopulationManager.md) (L119), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
64. **L16898** `applyMigrationSkills();` → [Game.applyMigrationSkills](map/Game.md) (L18297)  
   _AND THE SKILLS MOVE WITH THE PEOPLE._
65. **L16900** `double[] jobsByTier = new double[PayTier.values().length];`
66. **L16901** `double[] fillRate = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
67. **L16902** `long[] posts = populationManager.getJobs();` → [PopulationManager.getJobs](map/PopulationManager.md) (L1282)
68. **L16904** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
69. **L16916** `double[] postsByTier = new double[PayTier.values().length];`  
   _WHO IS OUT OF WORK, AND WHO THEY WERE._
70. **L16917** `double[] wageByTier = new double[PayTier.values().length];`
71. **L16918** `double[] staffedWage = populationManager.getStaffedWagePerTier();` → [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280)
72. **L16919** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
73. **L16922** `for (int t = 0; t < wageByTier.length; t++) {`
74. **L16938** `double officers = buildingManager.getStaffedSafetyCapacity(SafetyType.POLICE, fill);` → [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9422)  
   _CRIME, AND WHO GOES TO PRISON FOR IT (2026-09-11)._
75. **L16939** `double[] offenderWeight = new double[householdBalance.cellCount()];` → [HouseholdBalance.cellCount](map/HouseholdBalance.md) (L1363)
76. **L16940** `Crime.Causes causes = offending.causes(this, Crime.coverageOf(officers, cohorts.total()), offenderWeight);` → [Offending.causes](map/Offending.md) (L54), [Crime.coverageOf](map/Crime.md) (L245), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
77. **L16941** `crime.advanceMonth(causes, cohorts.total(), officers,` → [Crime.advanceMonth](map/Crime.md) (L287), [PopulationCohorts.total](map/PopulationCohorts.md) (L193), [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9422), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Game.unskilledWage](map/Game.md) (L17606)
78. **L16949** `unemployment.imprison(crime.getPressure() > 0` → [Unemployment.imprison](map/Unemployment.md) (L244), [Crime.getPressure](map/Crime.md) (L385), [Crime.getAdmitted](map/Crime.md) (L425)  
   _Who went in: out of the pool by the pool's share of the pressure, group by group; the rest leave the families, by the labour market's own identity, when the supply shrinks by them below._
79. **L16951** `populationManager.setImprisoned(crime.prisoners());` → [PopulationManager.setImprisoned](map/PopulationManager.md) (L900), [Crime.prisoners](map/Crime.md) (L370)
80. **L16953** `double ownerAdults = ownerAdultsWanted();` → [Game.ownerAdultsWanted](map/Game.md) (L17203)  
   _The owner families take no job (BO1): two adults a company with a family, at most a share of the adults (BO1-S)._
81. **L16954** `populationManager.setOwners(ownerAdults);` → [PopulationManager.setOwners](map/PopulationManager.md) (L905)
82. **L16955** `offending.steal(this, offenderWeight);` → [Offending.steal](map/Offending.md) (L140)
83. **L16957** `double outOfWork = populationManager.getUnemployed();` → [PopulationManager.getUnemployed](map/PopulationManager.md) (L1255)
84. **L16958** `double studying = populationManager.getStudyingTotal();` → [PopulationManager.getStudyingTotal](map/PopulationManager.md) (L911)
85. **L16959** `unemployment.setRetiringShare(cohorts.promotedShare(AgeBand.ADULT));   // HS2` → [Unemployment.setRetiringShare](map/Unemployment.md) (L290), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161)
86. **L16960** `unemployment.advanceMonth(outOfWork, jobsByTier, postsByTier, wageByTier,` → [Unemployment.advanceMonth](map/Unemployment.md) (L306), [Game.unskilledWage](map/Game.md) (L17606), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _HS2_
87. **L16964** `unemployment.noteArrivals(migration.getLastArrivals() * cohorts.share(AgeBand.ADULT));` → [Unemployment.noteArrivals](map/Unemployment.md) (L285), [Migration.getLastArrivals](map/Migration.md) (L594), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)  
   _The month's adult arrivals look for work next month._
88. **L16975** `families.rebuild(cohorts, jobsByTier, crime.prisoners(), outOfWork + studying, ownerAdults);` → [FamilyModel.rebuild](map/FamilyModel.md) (L477), [Crime.prisoners](map/Crime.md) (L370)  
   _...and the owner families: two adults a company with a family, outside the families too (BO1), the same adults as above._
89. **L16976** `families.setSeekers(unemployment.getHoused(), studying);` → [FamilyModel.setSeekers](map/FamilyModel.md) (L277), [Unemployment.getHoused](map/Unemployment.md) (L155)
90. **L16980** `householdBalance.setGraduates(education.getFinished());` → [HouseholdBalance.setGraduates](map/HouseholdBalance.md) (L5713), [Education.getFinished](map/Education.md) (L995)  
   _The student body above is last month's education step, and so are the ones who finished: they leave it with their loans at this month's census._
91. **L16983** `householdBalance.setFlows(cohorts);` → [HouseholdBalance.setFlows](map/HouseholdBalance.md) (L2697)  
   _...and the month's flows, the pyramid's own (HS1): who retired, died and left carries their money at this month's census, before the pool._
92. **L16987** `families.beginTypedHousing(buildingManager.homesBySize());` → [FamilyModel.beginTypedHousing](map/FamilyModel.md) (L1830), [BuildingManager.homesBySize](map/BuildingManager.md) (L8813)  
   _One quote and clearing: suitable affordable moves first, then explicit emergency crowding and actually placed sharing groups (RES3)._
93. **L16988** `businessInvestment.setFamilies(families);` → [BusinessInvestment.setFamilies](map/BusinessInvestment.md) (L1676)
94. **L16989** `businessInvestment.setBank(bank);` → [BusinessInvestment.setBank](map/BusinessInvestment.md) (L1681)
95. **L16990** `clearTypedHousing();` → [Game.clearTypedHousing](map/Game.md) (L17523)
96. **L17028** `healthcare.setFeeScale(economyManager.getTaxPolicy().getHealthFeeScale());` → [Healthcare.setFeeScale](map/Healthcare.md) (L161), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's fee scale (2026-09-19), and with the share of each kind of care's people who could pay - see Healthcare.advanceMonth()._
97. **L17029** `healthcare.advanceMonth(` → [Healthcare.advanceMonth](map/Healthcare.md) (L483), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9508), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9597), [PopulationCohorts.getLastDeaths](map/PopulationCohorts.md) (L135), [Game.burialShare](map/Game.md) (L17331), [BuildingManager.getCareCapacity](map/BuildingManager.md) (L9305), [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9342)
98. **L17039** `economyManager.setHealthcare(healthcare.getGrossCost(), healthcare.getFees());` → [EconomyManager.setHealthcare](map/EconomyManager.md) (L2234), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Healthcare.getFees](map/Healthcare.md) (L732)
99. **L17054** `tellTheSchoolsTheirPrices(economyManager.getTaxPolicy());` → [Game.tellTheSchoolsTheirPrices](map/Game.md) (L4347), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's tuition scale (2026-09-21), told here as the clinic's scale is above, so the fees this step charges are this month's - kind by kind since 0.7.6, each school at its own price._
100. **L17055** `education.advanceMonth(` → [Education.advanceMonth](map/Education.md) (L523), [BuildingManager.getStaffedEducationPlaces](map/BuildingManager.md) (L9385), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9508), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9597), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Migration.getLastDepartures](map/Migration.md) (L601)
101. **L17074** `for (EducationType kind : EducationType.values()) {` → [Education.setCostOf](map/Education.md) (L970), [BuildingManager.getSchoolPayroll](map/BuildingManager.md) (L9559), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getSchoolUpkeep](map/BuildingManager.md) (L9572)  
   _...AND WHAT EACH KIND OF SCHOOL COST (0.7.6), for the Schools page's row per kind: the same payroll and upkeep the total above was struck from, narrowed to the buildings teaching each course, at th..._
102. **L17081** `populationManager.applyBandFlow(education.getGraduates());` → [PopulationManager.applyBandFlow](map/PopulationManager.md) (L1131), [Education.getGraduates](map/Education.md) (L873)
103. **L17084** `if (foundedUnfitted()) populationManager.apprentice(cohorts.getPromoted(AgeBand.TEEN), ArrivalMix.tradeShareAt(getMon...` → [Game.foundedUnfitted](map/Game.md) (L1257), [PopulationManager.apprentice](map/PopulationManager.md) (L1165), [PopulationCohorts.getPromoted](map/PopulationCohorts.md) (L137), [ArrivalMix.tradeShareAt](map/ArrivalMix.md) (L170), [Game.getMonth](map/Game.md) (L1161), [Education.getNewDiplomas](map/Education.md) (L892)  
   _...and in a city founded the 1900 way the young who came of age learn the year's trade at work (R1g; PopulationManager, THE APPRENTICES)._
104. **L17085** `populationManager.addLicences(education.getLicences());` → [PopulationManager.addLicences](map/PopulationManager.md) (L1057), [Education.getLicences](map/Education.md) (L889)
105. **L17088** `populationManager.setStudying(education.getStudying());` → [PopulationManager.setStudying](map/PopulationManager.md) (L910), [Education.getStudying](map/Education.md) (L712)  
   _And whoever is in a lecture theatre is out of the labour supply until they come out of it - see PopulationManager.workforceByBand()._
106. **L17091** `populationManager.trimLicencesToBand();` → [PopulationManager.trimLicencesToBand](map/PopulationManager.md) (L1099)  
   _A licence holder is a graduate first, and the graduate count has just moved._
107. **L17093** `economyManager.setEducation(education.getGrossCost(), education.getFees());` → [EconomyManager.setEducation](map/EconomyManager.md) (L2243), [Education.getGrossCost](map/Education.md) (L936), [Education.getFees](map/Education.md) (L944)
108. **L17102** `settleResearchBill(fill);` → [Game.settleResearchBill](map/Game.md) (L1522)  
   _...AND THE RESEARCH (R3): beside the schools because their staff are its faculty and its room, at the same wages and fill they were paid at._
109. **L17103** `workTheResearch(fill);` → [Game.workTheResearch](map/Game.md) (L1544)
110. **L17109** `crime.setCosts(` → [Crime.setCosts](map/Crime.md) (L362), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9508), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9597)  
   _6c._
111. **L17113** `economyManager.setSafety(crime.getGrossCost());` → [EconomyManager.setSafety](map/EconomyManager.md) (L2256), [Crime.getGrossCost](map/Crime.md) (L452)
112. **L17146** `getInfrastructureManager().setCommute(householdBalance.captiveShare(),` → [Game.getInfrastructureManager](map/Game.md) (L3226), [HouseholdBalance.captiveShare](map/HouseholdBalance.md) (L3873), [Motoring.journeyFuel](map/Motoring.md) (L264)  
   _...AT THE PUMP SINCE 0.7.83 (batch O6): the forecourts' price on the sign, and the drivers' litres bought from them (sectors.Retail, THE FORECOURTS)._
113. **L17148** `servicesManager.updateTransitFare(economyManager.getTaxPolicy().getTransitFare());` → [ServicesManager.updateTransitFare](map/ServicesManager.md) (L325), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)
114. **L17149** `motoring.drawFuel(this, getInfrastructureManager().getDrivers() * TaxPolicy.JOURNEYS_A_MONTH);` → [Motoring.drawFuel](map/Motoring.md) (L289), [Game.getInfrastructureManager](map/Game.md) (L3226)
115. **L17154** `if (homeFuel.isOn() \|\| homeFuel.hasSale()) homeFuel.strike(this, homeFuelHomes());` → [HomeFuel.isOn](map/HomeFuel.md) (L78), [HomeFuel.hasSale](map/HomeFuel.md) (L81), [HomeFuel.strike](map/HomeFuel.md) (L98), [Game.homeFuelHomes](map/Game.md) (L4868)  
   _...and the homes' lamp oil and coal (R0c, the home form; HomeFuel): the homes that light with a lamp and heat with a stove ask Retail for their month's JET and THERMAL_COAL, drawn and sold at the p..._
116. **L17158** `economyManager.setTransit(` → [EconomyManager.setTransit](map/EconomyManager.md) (L2309), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9508), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9597), [Game.portsBill](map/Game.md) (L9185), [Game.getInfrastructureManager](map/Game.md) (L3226), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _...AND THE PORTS' REPAIRS (0.7.86, batch O9; the dockers left it in FR3 for Freight's payroll): a terminal's upkeep added to the bill, nothing with no terminal (star O9-2)._
117. **L17166** `economyManager.setTransitUpkeep(buildingManager.getUpkeepByCategory(BuildingType.INFRASTRUCTURE) + portsBill());` → [EconomyManager.setTransitUpkeep](map/EconomyManager.md) (L2319), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9597), [Game.portsBill](map/Game.md) (L9185)  
   _...and the upkeep part of that bill, which the treasury pays Business Services (HL1; buyUpkeep()), the rest being the crews' wages._
118. **L17172** `health.advanceMonth(generalCapacity, servedThisMonth, month,` → [Health.advanceMonth](map/Health.md) (L181), [Healthcare.getUnburied](map/Healthcare.md) (L757), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6022), [Game.unhousedShareOfCity](map/Game.md) (L17232), [Crime.getInjuredShare](map/Crime.md) (L416)  
   _7._
119. **L17189** `sickness.advanceMonth(health.getSickRate(), health.getSickRateWithoutInfluenza(),` → [Sickness.advanceMonth](map/Sickness.md) (L292), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _8._

## SimulationEngine.updateEconomy() - SimulationEngine.java lines 182-253 (72 lines)

1. **L185** `economyManager.setTotalJobs(populationManager.getTotalJobs());` → [EconomyManager.setTotalJobs](map/EconomyManager.md) (L82), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137)  
   _TBE_
2. **L186** `economyManager.setPopulation(populationManager.getPopulation());` → [EconomyManager.setPopulation](map/EconomyManager.md) (L83), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)
3. **L187** `economyManager.setHouseholds(buildingManager.getTotalHouseCapacity());` → [EconomyManager.setHouseholds](map/EconomyManager.md) (L84), [BuildingManager.getTotalHouseCapacity](map/BuildingManager.md) (L8841)
4. **L188** `economyManager.setOccupiedHomes(game.getFamilies().homesNeeded());` → [EconomyManager.setOccupiedHomes](map/EconomyManager.md) (L546), [Game.getFamilies](map/Game.md) (L16569)
5. **L194** `economyManager.setHouseholdCount(game.getFamilies().totalHouseholds());` → [EconomyManager.setHouseholdCount](map/EconomyManager.md) (L543), [Game.getFamilies](map/Game.md) (L16569)  
   _The two inputs to the rent price, which is a market now._
6. **L197** `economyManager.setHousingSeekers(game.getFamilies().studioSeekers(),` → [EconomyManager.setHousingSeekers](map/EconomyManager.md) (L547), [Game.getFamilies](map/Game.md) (L16569)  
   _...and the same count split into the two segments the rent market now prices separately._
7. **L201** `economyManager.setMarginalHousingCost(game.marginalHousingCost());` → [EconomyManager.setMarginalHousingCost](map/EconomyManager.md) (L544), [Game.marginalHousingCost](map/Game.md) (L22062)
8. **L203** `economyManager.setSeniors(game.getCohorts().get(AgeBand.SENIOR)` → [EconomyManager.setSeniors](map/EconomyManager.md) (L2344), [Game.getCohorts](map/Game.md) (L16568)
9. **L209** `economyManager.updateJobFillRate(populationManager.getJobFillRate());` → [EconomyManager.updateJobFillRate](map/EconomyManager.md) (L115), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _The fill first: every sector's payroll is discounted by it, so it has to be current before the wages are set._
10. **L210** `economyManager.updateWages(` → [EconomyManager.updateWages](map/EconomyManager.md) (L127), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getJobArrayByName](map/BuildingManager.md) (L9685)
11. **L213** `economyManager.setTotalWage(populationManager.getTotalWage());` → [EconomyManager.setTotalWage](map/EconomyManager.md) (L86), [PopulationManager.getTotalWage](map/PopulationManager.md) (L206)
12. **L220** `economyManager.setWageDetail(populationManager.getStaffedWagePerType());` → [EconomyManager.setWageDetail](map/EconomyManager.md) (L109), [PopulationManager.getStaffedWagePerType](map/PopulationManager.md) (L254)  
   _The split behind that total._
13. **L223** `UtilitiesHandler utility = servicesManager.getUtilitiesHandler();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374)  
   _The struck book (PW1): this month's ratio, the prices its bills strike at when the statements are struck at the top of next month, and the fuel the utility buys then._
14. **L224** `utility.strikePower();`
15. **L225** `economyManager.setPowerPrices(utility.getPricePerWatt(), utility.getIndustryPricePerWatt(), utility.getWorksPricePerW...` → [EconomyManager.setPowerPrices](map/EconomyManager.md) (L177)
16. **L227** `economyManager.setPowerSeason(utility.getPowerSeason());` → [EconomyManager.setPowerSeason](map/EconomyManager.md) (L185)  
   _...and its season, the kWh a kW drawn is billed on (PW1-R)._
17. **L229** `economyManager.setPricePerWaterUnit(utility.getPricePerWaterUnit(), utility.getMeanPricePerWaterUnit());` → [EconomyManager.setPricePerWaterUnit](map/EconomyManager.md) (L190)  
   _...and the water's, its tariff and the works' power the same book struck (PW1-W): the sectors billed at the season, the planners at the mean (PW1-R)._
18. **L230** `economyManager.setEnergyRatio(servicesManager.getEnergyRatio());` → [EconomyManager.setEnergyRatio](map/EconomyManager.md) (L200), [ServicesManager.getEnergyRatio](map/ServicesManager.md) (L382)
19. **L231** `economyManager.setWaterRatio(servicesManager.getWaterRatio());` → [EconomyManager.setWaterRatio](map/EconomyManager.md) (L201), [ServicesManager.getWaterRatio](map/ServicesManager.md) (L386)
20. **L246** `economyManager.setRoadRatio(game.getInfrastructureManager(), buildingManager);` → [EconomyManager.setRoadRatio](map/EconomyManager.md) (L203), [Game.getInfrastructureManager](map/Game.md) (L3226)  
   _THE ROAD, PER SECTOR, AND IT HAS TO BE THE SAME CALL AS ON THE LOAD PATH._
21. **L249** `economyManager.setHealthRatio(game.getHealth().getWorkRatio());` → [EconomyManager.setHealthRatio](map/EconomyManager.md) (L231), [Game.getHealth](map/Game.md) (L16585)  
   _The fourth ratio._
22. **L250** `economyManager.updateEcon();` → [EconomyManager.updateEcon](map/EconomyManager.md) (L1920)

## SimulationEngine.updateServices() - SimulationEngine.java lines 255-262 (8 lines)

1. **L256** `servicesManager.updateServiceWages(populationManager.getWagesPerType());` → [ServicesManager.updateServiceWages](map/ServicesManager.md) (L348), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238)
2. **L257** `servicesManager.updateJobFillRate(populationManager.getJobFillRate());` → [ServicesManager.updateJobFillRate](map/ServicesManager.md) (L366), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
3. **L260** `servicesManager.setPopulation(populationManager.getPopulation());` → [ServicesManager.setPopulation](map/ServicesManager.md) (L443), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _must precede updateServices(): the residents' draw is part of the water demand the ratio is computed against_
4. **L261** `servicesManager.updateServices();` → [ServicesManager.updateServices](map/ServicesManager.md) (L137)

## Game.run() - Game.java lines 726-737 (12 lines)

1. **L727** `boolean starting = !initialized;`
2. **L728** `if (starting) {` → [Game.layTheLadder](map/Game.md) (L1327), [Game.basketHearsTheYear](map/Game.md) (L17960)
3. **L732** `initialize();` → [Game.initialize](map/Game.md) (L739)
4. **L733** `foundingBank();` → [Game.foundingBank](map/Game.md) (L883)
5. **L734** `foundingYard();` → [Game.foundingYard](map/Game.md) (L969)
6. **L735** `if (starting && founding.isUnfitted()) unfitTheFounding();` → [Founding.isUnfitted](map/Founding.md) (L480), [Game.unfitTheFounding](map/Game.md) (L1266)
7. **L736** `if (starting) foundOnGold();` → [Game.foundOnGold](map/Game.md) (L1291)

