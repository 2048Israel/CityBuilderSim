# The order the month runs in

Generated 2026-12-12 by `ham.citybuildersim.tools.MonthOrder` - the top-level statements of each method below, in order, with the comment above each and where each call goes. Do not edit; regenerate with `Regenerate maps.bat`.

`Game.nextMonth()` is what the clock and the button call; it does the bookkeeping either side of `SimulationEngine.simulateMonth()`, which is the spine. Read the two together. A statement shown as `if (...) {` or `for (...) {` is a whole block; open the source at that line for its body.

## Game.nextMonth() - Game.java lines 15058-16098 (1041 lines)

1. **L15060** `restorePendingMap();` → [Game.restorePendingMap](map/Game.md) (L2761)  
   _Restore the optional saved picture before this month's purchases or construction can change its land stamp._
2. **L15068** `autoSalesThisMonth.clear();`  
   _AUTOMATIC BUILDING FIRST (0.7.73; AutoBuilder), when the player has it on: between the presses, where the player's own Build lands, on the city the last press left and at the prices it was quoted -..._
3. **L15069** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(false);`
4. **L15070** `autoBuilder.pass(this);` → [AutoBuilder.pass](map/AutoBuilder.md) (L1311)
5. **L15071** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(true);`
6. **L15080** `expectations.strikeLevel();` → [Expectations.strikeLevel](map/Expectations.md) (L175)  
   _THE MONTH'S MONEY CONSTANTS, struck before anything in it is priced (0.7.42, THE ANCHOR): at the expected price level the last month ended on, so the month lives at one level from here to the next ..._
7. **L15081** `restrikeMoneyConstants();` → [Game.restrikeMoneyConstants](map/Game.md) (L18530)
8. **L15093** `fundYearEnd();` → [Game.fundYearEnd](map/Game.md) (L6376)  
   _WHAT FALLS DUE IS ROLLED FIRST (0.7.13), before the calendar turns - in the gap between two presses, where a player's own issue lands, so it settles to its buyers and crosses the audit window exact..._
9. **L15094** `rollMaturities();` → [Game.rollMaturities](map/Game.md) (L14831)
10. **L15096** `updateConstructionCost();` → [Game.updateConstructionCost](map/Game.md) (L16957)
11. **L15105** `month++;`  
   _A TREASURY BELOW ZERO USED TO BORROW HERE, before the month began: an emergency note for the gap, six months, sold to the bank._
12. **L15106** `monthsSinceAutosave++;`
13. **L15113** `policyHearsTheMonth();` → [Game.policyHearsTheMonth](map/Game.md) (L1227)  
   _THE CITY HEARS THE MONTH FIRST (R0): the dollar its gold years, the households the pension, the buildings their recipes and forms, before anything in this month is taxed or paid (every Policy lever..._
14. **L15115** `basketHearsTheYear();` → [Game.basketHearsTheYear](map/Game.md) (L18591)  
   _...and the homes' lamp and stove shares of the year (R0e), in a city founded the 1900 way, before this month's fuel is struck (6d)._
15. **L15121** `closeDemolished();` → [Game.closeDemolished](map/Game.md) (L11295)  
   _The buildings the player ordered demolished between the presses close now, as the month after the order starts - the first it is in force for - before anything in it reads the city (0.7.22; THE PLA..._
16. **L15127** `strikeResearchPosts();` → [Game.strikeResearchPosts](map/Game.md) (L1510)  
   _THE RESEARCH POSTS ARE STRUCK NEXT (R3), AFTER THE DEMOLITIONS (R3b): what the month's grants buy within the schools' room, at the wages the labour market has now._
17. **L15131** `servicesManager.getUtilitiesHandler().strikeWiresShare();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _...and the grid units' posts beside them (ASH1, REV-ASH1 1): the share of the wires' carry they are offered at for the month, struck from the last dispatch before the posts are counted and held to ..._
18. **L15134** `bank.setMonth(month);` → [Bank.setMonth](map/Bank.md) (L2629)  
   _The bank's clock, for its preferred's anniversaries, and the fund's month (0.7.14)._
19. **L15135** `fund.startMonth();` → [TreasuryFund.startMonth](map/TreasuryFund.md) (L870)
20. **L15138** `equity.startMonth();` → [Equity.startMonth](map/Equity.md) (L420)  
   _The register's month: nothing offered, nothing paid, until it is._
21. **L15139** `exchange.startMonth(month);` → [Exchange.startMonth](map/Exchange.md) (L535)
22. **L15140** `bondMarket.startMonth();` → [BondMarket.startMonth](map/BondMarket.md) (L1285)
23. **L15141** `economyManager.clearEquityFlows();` → [EconomyManager.clearEquityFlows](map/EconomyManager.md) (L1982)
24. **L15159** `treasuryOpening = treasuryRecorded ? treasuryClosing : cash;`  
   _THE WINDOW IS PRESS TO PRESS, not tick to tick._
25. **L15187** `cityDebtRaisedForBank = cityDebtRaisedThisMonth;`  
   _=================================================================== THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21)_
26. **L15188** `cityDiscountForBank = cityDiscountThisMonth;`
27. **L15189** `cityDebtRaisedThisMonth = 0;`
28. **L15190** `cityDiscountThisMonth = 0;`
29. **L15191** `cityPrincipalRepaidThisMonth = 0;`
30. **L15192** `bankPrincipalRepaidThisMonth = 0;`
31. **L15195** `couponsToHouseholds = principalToHouseholds = householdsBoughtPaper = 0;`  
   _The holders' month (0.7.1): what the households were paid on their paper and paid for it._
32. **L15196** `couponsToFirms = principalToFirms = firmsBoughtPaper = 0;`
33. **L15197** `couponsToWorld = principalToWorld = worldBoughtPaper = paperBoughtFromWorld = 0;`
34. **L15198** `outward.startMonth();` → [OutwardInvestment.startMonth](map/OutwardInvestment.md) (L480)
35. **L15199** `foreignDebtRaisedThisMonth = 0;`
36. **L15200** `foreignPrincipalRepaidThisMonth = 0;`
37. **L15201** `foreignInterestPaidThisMonth = 0;`
38. **L15206** `cityInterestPaid = 0;`  
   _Its domestic twin, cleared in the same breath._
39. **L15207** `economyManager.getBusinessDebtManager().startAuditMonth();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
40. **L15208** `sectorInvested.clear();`
41. **L15209** `salvageThisMonth.clear();`
42. **L15210** `salvageBySector.clear();`
43. **L15211** `salvageUsedThisMonth = 0;`
44. **L15212** `householdBalance.beginTaxMonth();` → [HouseholdBalance.beginTaxMonth](map/HouseholdBalance.md) (L455)
45. **L15213** `estateCustody.beginMonth();` → [EstateCustody.beginMonth](map/EstateCustody.md) (L39)
46. **L15214** `double[] poolsBefore = MoneyAudit.pools(this);` → [MoneyAudit.pools](map/MoneyAudit.md) (L640)
47. **L15215** `double householdsBefore = MoneyAudit.householdsHeld(this);` → [MoneyAudit.householdsHeld](map/MoneyAudit.md) (L387)
48. **L15216** `double pooledBefore = 0;`
49. **L15217** `for (double p : poolsBefore) pooledBefore += p;`
50. **L15218** `double interestDue = economyManager.getInterestAccrued();` → [EconomyManager.getInterestAccrued](map/EconomyManager.md) (L2467)
51. **L15220** `bank.startMonth();` → [Bank.startMonth](map/Bank.md) (L1600)
52. **L15221** `foreign.startMonth();` → [ForeignAccounts.startMonth](map/ForeignAccounts.md) (L2879)
53. **L15222** `centralBank.startMonth();` → [CentralBank.startMonth](map/CentralBank.md) (L326)
54. **L15233** `buybackToHouseholds = buybackToHouseholdsUnsettled;`  
   _A BUYBACK BETWEEN THE PRESSES IS DECLARED HERE (0.7.1)._
55. **L15234** `buybackAbroad = buybackAbroadUnsettled;`
56. **L15235** `buybackToHouseholdsUnsettled = buybackAbroadUnsettled = 0;`
57. **L15236** `centralBank.settleRedemptions();` → [CentralBank.settleRedemptions](map/CentralBank.md) (L788)
58. **L15239** `settleTheEdge();` → [Game.settleTheEdge](map/Game.md) (L6835)  
   _...and the dollars the vault took at the strong edge of a band or a peg at the last reprice are paid for here, by their payer (XR2)._
59. **L15241** `buyToTheFloor();` → [Game.buyToTheFloor](map/Game.md) (L18350)  
   _...and the floor under the vault (UX22), a standing order off by default: after the edge's dollars, so it buys only what they left short._
60. **L15243** `centralBank.settleGoldRedeemed();` → [CentralBank.settleGoldRedeemed](map/CentralBank.md) (L980)  
   _...and the D$ the gold the mint paid out at the last reprice took back are retired, M0 down with the gold (FB14)._
61. **L15275** `ForeignAccounts.Regime fxRegime = foreign.getRegime();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1724)  
   _THE AUTOPILOT (0.7.0), before anything is priced: with the rule's hand on the dial, the dial goes where the rule says - DebtManager .advisedPolicyRate() on the year's inflation - and holds where it..._
62. **L15276** `if (fxRegime == ForeignAccounts.Regime.PEG) {   // Canada's gold (R0f) is a peg to the US$ at par, so it is tied here...` → [DebtManager.setPolicyRate](map/DebtManager.md) (L79), [DebtManager.tiedRate](map/DebtManager.md) (L364), [ForeignAccounts.currencyGap](map/ForeignAccounts.md) (L1826), [DebtManager.followDial](map/DebtManager.md) (L211), [DebtManager.currencyTermInDial](map/DebtManager.md) (L228), [DebtManager.isAutopilot](map/DebtManager.md) (L116), [DebtManager.getAim](map/DebtManager.md) (L324), [DebtManager.goldRate](map/DebtManager.md) (L380), [Game.getGoldCover](map/Game.md) (L6749), [DebtManager.currencyRate](map/DebtManager.md) (L353), [Game.theRuleCanHoldTheDial](map/Game.md) (L16709), [DebtManager.ruleMonth](map/DebtManager.md) (L242), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
63. **L15297** `strikeTheCurve();` → [Game.strikeTheCurve](map/Game.md) (L16694)  
   _THE CURVE'S EXPECTATIONS, struck once a month after the dial is set (autopilot or not): see strikeTheCurve()._
64. **L15304** `settleTreasury();` → [Game.settleTreasury](map/Game.md) (L22007)  
   _The central bank settles with the treasury: last month's profit remitted, the advances' interest charged, repaid from cash above zero or advanced the shortfall._
65. **L15312** `rollCentralBankAtIssue();` → [Game.rollCentralBankAtIssue](map/Game.md) (L21341)  
   _The central bank's own maturing paper, replaced at issue by its add-on to what the city sold between the presses, par for par (0.7.15, round 2): after the settle, so its money waits for the maturit..._
66. **L15317** `openMarketOperation();` → [Game.openMarketOperation](map/Game.md) (L20850)  
   _The holdings dial (0.7.1): the central bank buys or sells the city's term paper toward its target, after the settle above and before the market is priced._
67. **L15336** `payStudentGrants(studentGrantBill());` → [Game.payStudentGrants](map/Game.md) (L22139), [Game.studentGrantBill](map/Game.md) (L18217)  
   _THE STUDENTS' GRANT, PAID IN THE MONTH IT IS CREDITED (0.7.1)._
68. **L15350** `payEiBenefits();` → [Game.payEiBenefits](map/Game.md) (L22166)  
   _...AND EI, THE SAME WAY (0.7.3)._
69. **L15368** `economyManager.setBankTax(bank.chargeTax(bankProfitTaxRate()));` → [EconomyManager.setBankTax](map/EconomyManager.md) (L2051), [Bank.chargeTax](map/Bank.md) (L4680), [Game.bankProfitTaxRate](map/Game.md) (L5266)  
   _THE BANK PAYS ITS PROFIT TAX, on the month that has just finished._
70. **L15372** `getMarkets().startSellerPricedMonth();` → [Game.getMarkets](map/Game.md) (L3319)  
   _FB3 (FW6-C): the seller-priced goods' markets begin their month here, as the traded goods' do in their clearing: their trades and tally grew for the city's whole life._
71. **L15373** `startOfMonthUpdate();` → [Game.startOfMonthUpdate](map/Game.md) (L16100)
72. **L15374** `simulationEngine.simulateMonth(this);` → [SimulationEngine.simulateMonth](map/SimulationEngine.md) (L32)
73. **L15375** `finalUpdateEconomy();` → [Game.finalUpdateEconomy](map/Game.md) (L16786)
74. **L15376** `economyManager.setPreviousGdp(historySave);` → [EconomyManager.setPreviousGdp](map/EconomyManager.md) (L2859)
75. **L15377** `priceTheDebtMarket();` → [Game.priceTheDebtMarket](map/Game.md) (L16675)
76. **L15381** `if (settleProbeForTest != null) settleProbeForTest.accept(false);`  
   _The paper sold between the presses settles to its holders: the households first, before the month's coupon (0.7.1)._
77. **L15382** `householdsTakeTheirShare();` → [Game.householdsTakeTheirShare](map/Game.md) (L20616)
78. **L15383** `estateCustody.consolidatePaper();` → [EstateCustody.consolidatePaper](map/EstateCustody.md) (L107)
79. **L15384** `if (settleProbeForTest != null) settleProbeForTest.accept(true);`
80. **L15385** `debtManager.processAllDebts(this);` → [DebtManager.processAllDebts](map/DebtManager.md) (L1763)
81. **L15389** `strikeGovernmentBooks();` → [Game.strikeGovernmentBooks](map/Game.md) (L16731)  
   _The government's books, over the same window as the treasury bridge and after the month's coupon has actually been paid._
82. **L15400** `BusinessDebtManager lender = economyManager.getBusinessDebtManager();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)  
   _THE BANK SETTLES, BEFORE THE AUDIT LOOKS._
83. **L15402** `cityPaperSettled = cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper - worldBoughtPaper;`  
   _The residual buyer (0.7.1): what the households, the businesses and the world did not pay for._
84. **L15403** `bank.lend(lender.getLentThisMonth() + cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper` → [Bank.lend](map/Bank.md) (L3463)
85. **L15407** `bank.takeLoanFees(lender.getFeesThisMonth());` → [Bank.takeLoanFees](map/Bank.md) (L3680)  
   _...and the fee on what it lent the businesses, which they were handed their loans net of (0.7.7): pool to pool, so it cancels._
86. **L15408** `bank.takeRepayment(lender.getRepaidThisMonth() + bankPrincipalRepaidThisMonth);` → [Bank.takeRepayment](map/Bank.md) (L3457)
87. **L15424** `bank.takeDiscount(debtManager.getAccretedForBank() + legacyDiscountDue);` → [Bank.takeDiscount](map/Bank.md) (L3121), [DebtManager.getAccretedForBank](map/DebtManager.md) (L3371)  
   _THE DISCOUNT ACCRETES (0.7.1)._
88. **L15425** `legacyDiscountDue = 0;`
89. **L15428** `centralBank.takeAccretion(debtManager.getAccretedForCentralBank());` → [CentralBank.takeAccretion](map/CentralBank.md) (L746), [DebtManager.getAccretedForCentralBank](map/DebtManager.md) (L3376)  
   _CBAC1: ...and the central bank's, struck beside it: its paper at amortised cost, the premium it paid amortised (a discount accreted) into its profit by the interest method, before closeMonth() stri..._
90. **L15432** `cityDebtRaisedForBank = 0;`  
   _Settled: the bank has paid for the paper, so it owes nothing for it and MoneyAudit's closing pool is its cash._
91. **L15433** `cityDiscountForBank = 0;`
92. **L15435** `double sectorInterestPaid = 0;`
93. **L15436** `for (Sector s : getSectors().all()) sectorInterestPaid += s.statement().interest;` → [Game.getSectors](map/Game.md) (L3314)
94. **L15442** `double issuerCoupons = bondMarket.getCouponsStruck();` → [BondMarket.getCouponsStruck](map/BondMarket.md) (L1162)  
   _The city's coupons and the businesses' interest, kept by who paid them since 0.7.9 - the same cash and income as their sum, to the bit._
95. **L15443** `bank.takeInterest(interestDue, sectorInterestPaid - issuerCoupons);` → [Bank.takeInterest](map/Bank.md) (L3100)
96. **L15444** `bondMarket.recordCouponIssuerCharge(issuerCoupons);` → [BondMarket.recordCouponIssuerCharge](map/BondMarket.md) (L294)
97. **L15445** `double bankCoupon = bondMarket.getCouponsDueToBank();` → [BondMarket.getCouponsDueToBank](map/BondMarket.md) (L1170)
98. **L15446** `bank.takeBondCoupons(bankCoupon);` → [Bank.takeBondCoupons](map/Bank.md) (L700)
99. **L15447** `bondMarket.recordCouponBankPayment(bankCoupon);` → [BondMarket.recordCouponBankPayment](map/BondMarket.md) (L302)
100. **L15449** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5564)
101. **L15450** `lender.projectLoansSettled();`
102. **L15453** `provideForLosses();` → [Game.provideForLosses](map/Game.md) (L5763)  
   _...and what it sets aside against it, now every loan and write-off of the month is on the books (0.7.8)._
103. **L15476** `bank.payRunning(economyManager.getBankPayroll(), bankMaintenanceDue,` → [Bank.payRunning](map/Bank.md) (L3571), [EconomyManager.getBankPayroll](map/EconomyManager.md) (L145), [EconomyManager.bankOperatingCost](map/EconomyManager.md) (L1506), [BuildingManager.countByName](map/BuildingManager.md) (L8527), [EconomyManager.bankOperatingCostPerLaterBranch](map/EconomyManager.md) (L1513)  
   _...and what its branches cost to run, the ones standing now (0.7.19), the charter exempt from the operating cost (revised), with what a later branch carries of it for the branch rule to read._
104. **L15481** `getSectors().businessServices().sellBankUpkeep(bank.getOperatingCost());` → [Game.getSectors](map/Game.md) (L3314), [Bank.getOperatingCost](map/Bank.md) (L3619)  
   _...and its running cost is bought of Business Services, as the city's upkeep is (HL1; buyUpkeep()): the bank paid it out of its own cash above._
105. **L15482** `bankMaintenanceDue = 0;`
106. **L15490** `capitaliseBank(bank.openBranches(buildingManager.countByName("Commercial Bank")));` → [Game.capitaliseBank](map/Game.md) (L5244), [Bank.openBranches](map/Bank.md) (L3038), [BuildingManager.countByName](map/BuildingManager.md) (L8527)  
   _Capital for whatever branches opened this month._
107. **L15535** `double carryRate = bank.carryRate(debtManager.getPolicyRate());` → [Bank.carryRate](map/Bank.md) (L1462), [DebtManager.getPolicyRate](map/DebtManager.md) (L77)  
   _================================================================= AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD._
108. **L15537** `hotMoney.setRiskOff(worldRiskOffLevel());` → [CapitalFlows.setRiskOff](map/CapitalFlows.md) (L719), [Game.worldRiskOffLevel](map/Game.md) (L2419)  
   _The risk-off the world is in (XR4): handed once here, it holds for the hot money's month below as well._
109. **L15538** `double carryMoved = hotMoney.carryTakeMonth(` → [CapitalFlows.carryTakeMonth](map/CapitalFlows.md) (L554), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [Bank.headroom](map/Bank.md) (L6394)
110. **L15544** `if (carryMoved > 0)      bank.lendCarry(carryMoved);` → [Bank.lendCarry](map/Bank.md) (L787)
111. **L15545** `else if (carryMoved < 0) bank.repayCarry(-carryMoved);` → [Bank.repayCarry](map/Bank.md) (L795)
112. **L15546** `bank.takeCarryInterest(hotMoney.carryInterestOn(carryRate));` → [Bank.takeCarryInterest](map/Bank.md) (L812), [CapitalFlows.carryInterestOn](map/CapitalFlows.md) (L620)
113. **L15550** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5564)  
   _The book just moved, so the capacity every line below reads has to be the one that includes it - strain, and what funding costs._
114. **L15560** `bank.setForeignFundingRate(debtManager.localWholesaleRate(Bank.WHOLESALE_TERM_MONTHS));` → [Bank.setForeignFundingRate](map/Bank.md) (L3994), [DebtManager.localWholesaleRate](map/DebtManager.md) (L1378)  
   _WHAT THE WORLD WOULD PAY TO PARK HERE was handed to the bank here as a function until 0.7.7, for the deposit rate's bid for hot money (rule 3, off CapitalFlows.arrivalsAt(), deleted in 0.7.8 with n..._
115. **L15561** `bank.fundToCover(debtManager.getPolicyRate(), centralBank.getWindowDeferred(), centralBank.getAdvancesToBank());` → [Bank.fundToCover](map/Bank.md) (L4014), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [CentralBank.getWindowDeferred](map/CentralBank.md) (L428), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1077)
116. **L15574** `centralBank.payInterestOnReserves(bank.getPlacementIncome());` → [CentralBank.payInterestOnReserves](map/CentralBank.md) (L431), [Bank.getPlacementIncome](map/Bank.md) (L4320)  
   _...AND THE CENTRAL BANK'S END OF IT (0.7.0), off the bank's own two figures so the two cannot disagree: the policy rate on its reserves, paid in money made; the window's interest, paid back and des..._
117. **L15575** `bank.payWindowInterest(centralBank.chargeWindow(bank.getWindowFundingCost()));` → [Bank.payWindowInterest](map/Bank.md) (L3841), [CentralBank.chargeWindow](map/CentralBank.md) (L444), [Bank.getWindowFundingCost](map/Bank.md) (L3912)
118. **L15576** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L405), [Bank.windowFunding](map/Bank.md) (L3869)
119. **L15577** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3948), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1077)
120. **L15582** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2192)  
   _...and if that left it owing more than it owns, it has failed - and waits for the city, which resolves it now if its setting is automatic (0.7.14; resolveIfAutomatic())._
121. **L15583** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5901)
122. **L15587** `bank.closeMonth();` → [Bank.closeMonth](map/Bank.md) (L4480)  
   _The month is final, so the figure next month's tax is charged on is final too._
123. **L15591** `centralBank.closeMonth();` → [CentralBank.closeMonth](map/CentralBank.md) (L540)  
   _...and the central bank's: its profit struck, to be remitted at the top of next month, or its loss carried._
124. **L15608** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16661)  
   _...AND THE PRICE OF MONEY IS FINAL WITH IT._
125. **L15609** `debtManager.updateInterest();` → [DebtManager.updateInterest](map/DebtManager.md) (L3571)
126. **L15619** `householdBalance.creditDepositInterest(bank.getDepositInterestToHouseholds());` → [HouseholdBalance.creditDepositInterest](map/HouseholdBalance.md) (L6416), [Bank.getDepositInterestToHouseholds](map/Bank.md) (L3741)  
   _...AND THE SAVERS ARE PAID._
127. **L15620** `double sectorInterest = bank.getDepositInterestToSectors();` → [Bank.getDepositInterestToSectors](map/Bank.md) (L3742)
128. **L15627** `economyManager.clearDepositInterest();` → [EconomyManager.clearDepositInterest](map/EconomyManager.md) (L1830)  
   _Cleared before it is handed out, not after, so a month in which the bank pays nothing leaves zeroes behind rather than last month's figures._
129. **L15636** `Parking trust = getSectors().realEstate().parking();` → [Game.getSectors](map/Game.md) (L3314)  
   _The parking pools' trust accounts are depositors too (REV-RES4 4), on the same base the bank charged this on (getSectorDeposits()): their share goes to the accounts pro rata to their cash and is re..._
130. **L15638** `double totalSectorCash = 0, trustCash = trust.commonCash(), homeAccountCash = getSectors().realEstate().homeMarket()....` → [Game.getSectors](map/Game.md) (L3314)  
   _HO1: ...and the homes' common accounts, the same kind of depositor (HomeMarket.creditInterest())._
131. **L15639** `for (String s : Sectors.KEYS) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L792)
132. **L15642** `double depositBase = totalSectorCash + trustCash + homeAccountCash;`
133. **L15643** `trust.creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * trustCash / depositBase : 0);`
134. **L15644** `getSectors().realEstate().homeMarket().creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * homeAc...` → [Game.getSectors](map/Game.md) (L3314)
135. **L15645** `if (sectorInterest > 0 && totalSectorCash > 0) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L792), [EconomyManager.setSectorCash](map/EconomyManager.md) (L797), [EconomyManager.recordDepositInterest](map/EconomyManager.md) (L1832)
136. **L15670** `payDividends();` → [Game.payDividends](map/Game.md) (L5380)  
   _...AND THE OWNERS ARE PAID, before the sectors decide where to keep what is left._
137. **L15671** `tradeShares();` → [Game.tradeShares](map/Game.md) (L5452)
138. **L15681** `settleThePreferred();` → [Game.settleThePreferred](map/Game.md) (L6096)  
   _...and the city's preferred (0.7.14): every block at its third anniversary repaid whole at par with its unpaid dividends, from the bank's capital over its target and the rest by an offering of new ..._
139. **L15691** `bondMarket.takeMonth(month, exchange.cityMarketValue(equity));` → [BondMarket.takeMonth](map/BondMarket.md) (L1319), [Exchange.cityMarketValue](map/Exchange.md) (L2027)  
   _...AND THE BONDS TRADE (0.7.12): the month's coupons paid to their holders, last month's orders withdrawn, every bond valued and every participant's orders posted again - after the shares, and befo..._
140. **L15692** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5695)
141. **L15697** `outward.setPaperBook(debtManager.firmBookRatio(), debtManager.firmBookYield());` → [OutwardInvestment.setPaperBook](map/OutwardInvestment.md) (L455), [DebtManager.firmBookRatio](map/DebtManager.md) (L3312), [DebtManager.firmBookYield](map/DebtManager.md) (L3318)  
   _The businesses' paper at today's curve, struck here as the households' book yield is a few lines below, so paper bought at this month's settle is read at its own yield and not at the short rate it ..._
142. **L15698** `outward.takeMonth(bank.depositRate(), debtManager.worldRate(),` → [OutwardInvestment.takeMonth](map/OutwardInvestment.md) (L248), [Bank.depositRate](map/Bank.md) (L3734), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
143. **L15702** `householdBalance.investAbroad(bank.depositRate(), debtManager.worldRate(), foreign.getRate());` → [HouseholdBalance.investAbroad](map/HouseholdBalance.md) (L5203), [Bank.depositRate](map/Bank.md) (L3734), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the households, by the same rule, with what the owners were just paid._
144. **L15703** `estateCustody.payForeignCoupon(debtManager.worldRate(), foreign.getRate());` → [EstateCustody.payForeignCoupon](map/EstateCustody.md) (L111), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
145. **L15706** `householdBalance.sellPaperForSpread(debtManager.householdBookYield(), bank.depositRate());` → [HouseholdBalance.sellPaperForSpread](map/HouseholdBalance.md) (L5544), [DebtManager.householdBookYield](map/DebtManager.md) (L3341), [Bank.depositRate](map/Bank.md) (L3734)  
   _...and the city's paper, when the spread that brought them in has gone (0.7.1): home to the bank's desk, a little a month._
146. **L15724** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2192)  
   _...AND IF WHAT LANDED AFTER THE CLOSE BROKE IT, IT HAS FAILED THIS MONTH (0.7.8)._
147. **L15725** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5901)
148. **L15760** `double hotBefore = hotMoney.getStock();` → [CapitalFlows.getStock](map/CapitalFlows.md) (L646)  
   _================================================================= AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD._
149. **L15761** `hotMoney.setMonth(month);` → [CapitalFlows.setMonth](map/CapitalFlows.md) (L779)
150. **L15764** `hotMoney.setDoubt(foreign.getDoubtShare());` → [CapitalFlows.setDoubt](map/CapitalFlows.md) (L663), [ForeignAccounts.getDoubtShare](map/ForeignAccounts.md) (L1838)  
   _The hot money takes the break chance of itself home under a peg (XR2): the share the last reprice left, 0 under every other regime._
151. **L15765** `hotMoney.takeMonth(` → [CapitalFlows.takeMonth](map/CapitalFlows.md) (L380), [Bank.depositRate](map/Bank.md) (L3734), [DebtManager.getRate](map/DebtManager.md) (L1590), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2853), [ForeignAccounts.getReserves](map/ForeignAccounts.md) (L2819), [Game.yearlyDepreciation](map/Game.md) (L18657), [Bank.isInsolvent](map/Bank.md) (L2100), [DebtManager.getMonthsSinceForeignDefault](map/DebtManager.md) (L1528)
152. **L15787** `double hotMoved = hotMoney.getStock() - hotBefore;` → [CapitalFlows.getStock](map/CapitalFlows.md) (L646)  
   _THE MONEY MOVES FOR REAL, and now it moves where the audit can see it._
153. **L15788** `if (hotMoved > 0)      bank.receiveHotMoney(hotMoved);` → [Bank.receiveHotMoney](map/Bank.md) (L1976)
154. **L15789** `else if (hotMoved < 0) bank.returnHotMoney(-hotMoved);` → [Bank.returnHotMoney](map/Bank.md) (L1990)
155. **L15790** `bank.setForeignDeposits(hotMoney.getStock());` → [Bank.setForeignDeposits](map/Bank.md) (L1964), [CapitalFlows.getStock](map/CapitalFlows.md) (L646)
156. **L15792** `worldPaperLeavesWithTheMoney(hotBefore);` → [Game.worldPaperLeavesWithTheMoney](map/Game.md) (L20587)  
   _...and the city's paper the world holds leaves with it (CD2, slice 5): sold to the bank's desk, inside the window._
157. **L15796** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L405), [Bank.windowFunding](map/Bank.md) (L3869)  
   _CBK3: trading and hot withdrawals follow the first settle._
158. **L15797** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3948), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1077)
159. **L15802** `bank.strikePayoutStance();` → [Bank.strikePayoutStance](map/Bank.md) (L5383)  
   _BKH1: THE BANK'S CLOSE IS READ FOR ITS CAPITAL PLAN, and its offer follows it: after the late losses, the resolution and the hot money, whose deposits raise the minimum while they leave the equity ..._
160. **L15803** `considerPreferredOffer();` → [Game.considerPreferredOffer](map/Game.md) (L6009)
161. **L15805** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L831)
162. **L15806** `keepHandOn(lastMoneyAudit);` → [Game.keepHandOn](map/Game.md) (L21896)
163. **L15807** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L486)
164. **L15816** `foreign.takeMonth(lastMoneyAudit, economyManager.getMonthGdp());` → [ForeignAccounts.takeMonth](map/ForeignAccounts.md) (L2662), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2853)  
   _...AND THE SAME MONTH, READ AS A BALANCE OF PAYMENTS._
165. **L15848** `foreign.setParity(priceIndex.getParityLevel(), world.getPriceLevel(),` → [ForeignAccounts.setParity](map/ForeignAccounts.md) (L246), [PriceIndex.getParityLevel](map/PriceIndex.md) (L611), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315), [PriceIndex.inflation](map/PriceIndex.md) (L654), [WorldEconomy.realisedInflation](map/WorldEconomy.md) (L362)  
   _THE CAPPED LEVEL, not the index (XR1, star 2: "Basket, rent capped")._
166. **L15867** `foreign.setRealRateDifferential(realRateDifferential());` → [ForeignAccounts.setRealRateDifferential](map/ForeignAccounts.md) (L375), [Game.realRateDifferential](map/Game.md) (L14127)  
   _...AND WHAT THE CITY IS PAYING TO BORROW, AGAINST THE WORLD - IN REAL TERMS (0.7.2)._
167. **L15873** `handTheWorldToTheD();` → [Game.handTheWorldToTheD](map/Game.md) (L2540)  
   _The rate follows parity's trend, the real gap's level, the balance, the cover, the market and the interventions felt (ForeignAccounts, THE FLOAT), and since XR2 the regime holds it where it says (T..._
168. **L15874** `double rateBeforeReprice = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
169. **L15875** `boolean onGoldBeforeReprice = foreign.getRegime() == ForeignAccounts.Regime.GOLD \|\| foreign.isCanadaGold();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1724), [ForeignAccounts.isCanadaGold](map/ForeignAccounts.md) (L1534)
170. **L15876** `foreign.setMoneyBase(centralBank.m0(), centralBank.goldRetirable());   // M0 is the gold cover's base, handed right b...` → [ForeignAccounts.setMoneyBase](map/ForeignAccounts.md) (L1621), [CentralBank.m0](map/CentralBank.md) (L1094), [CentralBank.goldRetirable](map/CentralBank.md) (L1104)
171. **L15877** `foreign.repriceCurrency();` → [ForeignAccounts.repriceCurrency](map/ForeignAccounts.md) (L913)  
   _M0 is the gold cover's base, handed right before the reprice (GD3), and what a sale can retire of it (FB14)_
172. **L15885** `if (foreign.brokeThisMonth()) {` → [ForeignAccounts.brokeThisMonth](map/ForeignAccounts.md) (L1840), [Expectations.pegBroke](map/Expectations.md) (L354), [GameLog.note](map/GameLog.md) (L206), [ForeignAccounts.getLastBreakCause](map/ForeignAccounts.md) (L1845), [Game.getCurrency](map/Game.md) (L3058), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [DebtManager.dropGoldAim](map/DebtManager.md) (L386)  
   _...AND A PEG THAT BROKE (XR2, star 4): credibility takes its dent, and the log says so - by the vault or by doubt, and where the D$ landed._
173. **L15894** `noteTheWorldMoneys(rateBeforeReprice);` → [Game.noteTheWorldMoneys](map/Game.md) (L2548)  
   _...AND THE WORLD'S NEWS (WN4): money that ran to safety abroad, a world peg that broke._
174. **L15905** `if (foreign.getRegime() == ForeignAccounts.Regime.GOLD) centralBank.goldPaidOut(foreign.getDefenceLocal());` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1724), [CentralBank.goldPaidOut](map/CentralBank.md) (L971), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)  
   _...and what the vault's dollars fetched, if the reprice defended the currency: the central bank's equity line, booked here, after the audit, because no pool moves on it - a capital transaction agai..._
175. **L15906** `else centralBank.dollarsSold(foreign.getDefenceLocal());` → [CentralBank.dollarsSold](map/CentralBank.md) (L914), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)
176. **L15924** `economyManager.getNationalAccounts().setDebtExchangeGain(debtManager.revalueForeign(foreign.getRate()));` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [DebtManager.revalueForeign](map/DebtManager.md) (L1114), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _CD7: the same press books the exchange gain (loss) on the dollar paper - each piece's carrying value in dollars times the move from the rate it was last valued at - on the month the strike already ..._
177. **L15925** `foreign.takeForeignDebt(debtManager.getForeignPrincipalUsd(), foreign.getRate());` → [ForeignAccounts.takeForeignDebt](map/ForeignAccounts.md) (L2765), [DebtManager.getForeignPrincipalUsd](map/DebtManager.md) (L1135), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
178. **L15932** `foreign.revalueVault();` → [ForeignAccounts.revalueVault](map/ForeignAccounts.md) (L3220)  
   _...AND THE VAULT IS WORTH WHAT IT IS WORTH, the same line in the same place (2026-09-21): the vault is kept in dollars, so the reprice just moved its local value, and this books the move as a reval..._
179. **L15933** `debtManager.setTrade(foreign.monthlyExports(), foreign.importCover());` → [DebtManager.setTrade](map/DebtManager.md) (L1264), [ForeignAccounts.monthlyExports](map/ForeignAccounts.md) (L2638), [ForeignAccounts.importCover](map/ForeignAccounts.md) (L2619)
180. **L15934** `debtManager.ageForeignStanding();` → [DebtManager.ageForeignStanding](map/DebtManager.md) (L1521)
181. **L15935** `checkForeignSolvency();` → [Game.checkForeignSolvency](map/Game.md) (L14101)
182. **L15948** `priceIndex.takeMonth(indexPrices(), indexSpends(), indexFees(), indexFeeSpends(), month);` → [PriceIndex.takeMonth](map/PriceIndex.md) (L251), [Game.indexPrices](map/Game.md) (L18419), [Game.indexSpends](map/Game.md) (L18456), [Game.indexFees](map/Game.md) (L18477), [Game.indexFeeSpends](map/Game.md) (L18493)  
   _...AND WHAT THE MONTH COST A FAMILY._
183. **L15960** `double target = debtManager.getInflationTarget();` → [DebtManager.getInflationTarget](map/DebtManager.md) (L432)  
   _The lean is measured against what holding the target takes - the Standard rule's advice and the neutral rate - at any strictness (0.7.52, DebtManager's HOW STRICT); at Standard they are the rule's ..._
184. **L15964** `expectations.financed(centralBank.turnFinancing(economyManager.getNationalAccounts().getAnnualGdp()));` → [Expectations.financed](map/Expectations.md) (L311), [CentralBank.turnFinancing](map/CentralBank.md) (L1178), [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)  
   _...and what the central bank has lent the treasury at auction lately, against the last twelve months' GDP (CBK2; the national accounts' rolling year - EconomyManager.getYearGdp() is struck only at ..._
185. **L15965** `expectations.takeMonth(priceIndex, target, debtManager.getPolicyRate(),` → [Expectations.takeMonth](map/Expectations.md) (L199), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [DebtManager.neutralRate](map/DebtManager.md) (L706), [DebtManager.holdingPath](map/DebtManager.md) (L654), [PriceIndex.hasRate](map/PriceIndex.md) (L662), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
186. **L15968** `handOnExpectations();` → [Game.handOnExpectations](map/Game.md) (L18556)  
   _at what the rule reads, the core (ASH2), on its path (ASH2-H)_
187. **L15974** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L405), [Bank.windowFunding](map/Bank.md) (L3869)  
   _WM2: foreign repricing (and the index/rule it hands on) can lower the window's collateral after the settle the currency's audit read._
188. **L15975** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L831)
189. **L15976** `keepHandOn(lastMoneyAudit);` → [Game.keepHandOn](map/Game.md) (L21896)
190. **L15977** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L486)
191. **L15980** `ownersWipedAbroadThisMonth = 0;`  
   _Declared by BOTH strikes (0.7.14): retain the month's valuation until the final audit has read it, including a resolution before a press._
192. **L15983** `rateHistory[month % 12] = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _A year of the rate, so next year can tell a drift from a run._
193. **L15984** `if (rateHistoryFilled < 12) rateHistoryFilled++;`
194. **L15986** `economyManager.getNationalAccounts().setInvestmentTaxes(householdBalance.getCapitalGainsTax(), householdBalance.getDi...` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalGainsTax](map/HouseholdBalance.md) (L539), [HouseholdBalance.getDividendTax](map/HouseholdBalance.md) (L540)
195. **L15987** `strikeHomeLines();` → [Game.strikeHomeLines](map/Game.md) (L21627)
196. **L15989** `economyManager.getNationalAccounts().setFeesUnpaid(feesUnpaidToCity);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)  
   _HL2 (REV-HL2): ...and the city's own charges no household could pay, written off on the budget's line._
197. **L15990** `economyManager.getNationalAccounts().setCapitalTaxClaims(householdBalance.getCapitalTaxAssessed(),` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalTaxAssessed](map/HouseholdBalance.md) (L543), [HouseholdBalance.getCapitalTaxOutstanding](map/HouseholdBalance.md) (L548), [HouseholdBalance.getCapitalTaxWrittenOff](map/HouseholdBalance.md) (L544), [HouseholdBalance.getCapitalTaxConsolidated](map/HouseholdBalance.md) (L545)
198. **L15992** `economyManager.getNationalAccounts().setEstateCustody(estateCustody);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)
199. **L15993** `takeTreasuryMonth();` → [Game.takeTreasuryMonth](map/Game.md) (L21635)
200. **L15994** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [HouseholdBalance.closeTaxMonth](map/HouseholdBalance.md) (L460)
201. **L15994** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [EstateCustody.closeMonth](map/EstateCustody.md) (L43)
202. **L15996** `dataSave.setCash(cash);` → [DataSave.setCash](map/DataSave.md) (L1025)
203. **L16030** `postAuditDrift = 0;`  
   _================================================================= NOTHING AFTER THE AUDIT MAY MOVE A POOL._
204. **L16031** `if (lastMoneyAudit != null && lastMoneyAudit.poolsAtClose != null) {` → [MoneyAudit.pools](map/MoneyAudit.md) (L640)
205. **L16050** `printEndOfTurn();` → [Game.printEndOfTurn](map/Game.md) (L21932)
206. **L16052** `deferBorrowingCosts();` → [Game.deferBorrowingCosts](map/Game.md) (L4060)  
   _What each business's borrowing cost it up front this month, deferred to be expensed (0.7.102, A16)._
207. **L16054** `tallyThePartners();` → [Game.tallyThePartners](map/Game.md) (L2097)  
   _The month's trade split to the world's nations (WN3; THE WORLD MARKET), after its last draw: before the history and the autosave._
208. **L16055** `recordMonth();` → [Game.recordMonth](map/Game.md) (L18989)
209. **L16057** `monthRun = true;`  
   _A month has run since the city was founded or loaded: its flows are this month's (0.7.102)._
210. **L16059** `reconcileMap();` → [Game.reconcileMap](map/Game.md) (L3035)  
   _The city map takes the month's buildings (0.7.60): THE CITY MAP._
211. **L16065** `getMarkets().closeMonth();` → [Game.getMarkets](map/Game.md) (L3319)  
   _The month's draws were shown with its fills; a draw from here on is the next month's (FW5, 2026-10-25)._
212. **L16086** `reportSaves();` → [Game.reportSaves](map/Game.md) (L19172)  
   _THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52)._
213. **L16087** `SaveWriter.Job autosaved = null;`
214. **L16088** `if (monthsSinceAutosave >= AUTOSAVE_MONTHS) {` → [Game.autosaveJob](map/Game.md) (L19090)
215. **L16097** `recordForReplay(autosaved);` → [Game.recordForReplay](map/Game.md) (L19912)  
   _A recorded city keeps this whole month, beside the autosave (TR1; THE RECORDING), from the autosave's fill when it made one (TR2)._

## Game.startOfMonthUpdate() - Game.java lines 16100-16448 (349 lines)

1. **L16152** `ensureWorldMarket();` → [Game.ensureWorldMarket](map/Game.md) (L2009)  
   _THE RATE TIMES THE WORLD'S OWN PRICE LEVEL._
2. **L16153** `world.advanceMonth(month);` → [WorldEconomy.advanceMonth](map/WorldEconomy.md) (L270)
3. **L16154** `economyManager.strikeExchangeRate(foreign.getRate(), world.getPriceLevel());` → [EconomyManager.strikeExchangeRate](map/EconomyManager.md) (L395), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315)
4. **L16156** `strikeTheWorldMarket();` → [Game.strikeTheWorldMarket](map/Game.md) (L2062)  
   _...AND THE WORLD'S BAND BEHIND IT (WN3): the January solve when the year has turned, then every good's floor and ceiling from last month's trade; before any market clears._
5. **L16158** `double gold = goldUsdPerOunce(WorldMoneys.monthIndex(month));` → [Game.goldUsdPerOunce](map/Game.md) (L2393), [WorldMoneys.monthIndex](map/WorldMoneys.md) (L274)  
   _Bullion's nominal US$ path and spot exchange already include the dollar's price path (GD4)._
6. **L16159** `if (Double.isFinite(gold) && gold > 0) {` → [EconomyManager.getMarkets](map/EconomyManager.md) (L51), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
7. **L16178** `if (priceIndex.isBased()) {` → [PriceIndex.isBased](map/PriceIndex.md) (L583), [LabourMarket.updateCostOfLiving](map/LabourMarket.md) (L479), [PriceIndex.getIndex](map/PriceIndex.md) (L581), [Expectations.monthlyExpected](map/Expectations.md) (L181)  
   _...half of it from what people expect, once the basket is based (0.7.42): see LabourMarket, HALF WHAT PEOPLE EXPECT, HALF THE CHASE._
8. **L16185** `labourMarket.followAverageWage(populationManager.getAverageWage());` → [LabourMarket.followAverageWage](map/LabourMarket.md) (L986), [PopulationManager.getAverageWage](map/PopulationManager.md) (L175)  
   _The floor's tie to the average wage (WG1) is struck once a month from last month's wages, before repriceLabour() walks them._
9. **L16205** `landManager.updateMarket(populationManager.getPopulation());` → [LandManager.updateMarket](map/LandManager.md) (L756), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _what the next parcel costs, are both inputs to everything below._
10. **L16207** `economyManager.setLandPricePerSqFt(landManager.getPricePerSqFt());` → [EconomyManager.setLandPricePerSqFt](map/EconomyManager.md) (L423), [LandManager.getPricePerSqFt](map/LandManager.md) (L634)
11. **L16208** `pushLandByRelief();` → [Game.pushLandByRelief](map/Game.md) (L12137)
12. **L16218** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16661)  
   _THE BANK PRICES THE MONEY, BEFORE ANYTHING IS PRICED OFF IT._
13. **L16223** `economyManager.getBusinessDebtManager().setLendingOpen(` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.getBranches](map/Bank.md) (L6044), [Bank.isInsolvent](map/Bank.md) (L2100)  
   _A failed bank lends nothing._
14. **L16236** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5695)  
   _...its bonds and its book's concentration re-read first (0.7.12), so the rule and the prices below read the book as it stands._
15. **L16237** `double growth = bank.lendingGrowthLimit();` → [Bank.lendingGrowthLimit](map/Bank.md) (L5680)
16. **L16238** `boolean keepGoingOnly = bank.lendsOnlyToKeepBorrowersGoing();` → [Bank.lendsOnlyToKeepBorrowersGoing](map/Bank.md) (L5714)
17. **L16243** `economyManager.getBusinessDebtManager().setCapitalRule(growth, keepGoingOnly, bank.leverageBinds());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.leverageBinds](map/Bank.md) (L5280)  
   _...the insured mortgages with the rest while the leverage ratio binds (0.7.11, round 2): then a mortgage uses the capital the bank is short of like any loan (BusinessDebtManager, THE LANDLORDS' MOR..._
18. **L16244** `economyManager.getBusinessDebtManager().setProjectBudget(bank);` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
19. **L16245** `householdBalance.setCapitalRule(growth, keepGoingOnly);` → [HouseholdBalance.setCapitalRule](map/HouseholdBalance.md) (L1060)
20. **L16252** `economyManager.getBusinessDebtManager().setConcentrationCharges(concentrationCharges());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Game.concentrationCharges](map/Game.md) (L5746)  
   _...and every business's spread sits on the bank's prime (0.7.7; the city's rate until then), on the dial as it stands this month - and the landlords' insured mortgages are written and renewed at th..._
21. **L16253** `economyManager.updateBusinessCredit(bank.prime(debtManager.getPolicyRate()),` → [EconomyManager.updateBusinessCredit](map/EconomyManager.md) (L815), [Bank.prime](map/Bank.md) (L1323), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [Bank.insuredMortgageRate](map/Bank.md) (L1344)
22. **L16257** `bondMarket.strikeCoupons();` → [BondMarket.strikeCoupons](map/BondMarket.md) (L1113)  
   _...and the bonds' coupons struck on the same face the interest bills just were, by who holds each now (0.7.12)._
23. **L16262** `economyManager.chargePropertyTax();` → [EconomyManager.chargePropertyTax](map/EconomyManager.md) (L995)  
   _Property tax with the interest bill, and for the same reason: both are owed before the month's statements run, so what each sector banks is already net of them._
24. **L16266** `chargeBuildingMaintenance();` → [Game.chargeBuildingMaintenance](map/Game.md) (L9632)  
   _The repair bill on the housing stock, before EITHER statement runs - it is an expense on one of them and revenue on the other._
25. **L16271** `buyPowerFuel();` → [Game.buyPowerFuel](map/Game.md) (L6936)  
   _The fuel the utility burned last month, bought from the market before the strike banks its sellers' ledgers (PW1; buyPowerFuel()), and here, just before the haul and not after it: the plants' fuel ..._
26. **L16275** `chargeFreight();` → [Game.chargeFreight](map/Game.md) (L9581)  
   _...and the freight bill on the month's trade, for exactly the same reason: an expense on eleven sets of books and revenue on a twelfth._
27. **L16278** `outward.payCoupons(debtManager.worldRate(), foreign.getRate(), economyManager);` → [OutwardInvestment.payCoupons](map/OutwardInvestment.md) (L218), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the coupon on the dollars its businesses hold abroad, struck as a line of their profit and kept abroad: the profit tax and the dividend see it, the till pays them (HD1, 2026-10-29; HD2, 2026..._
28. **L16292** `ham.citybuildersim.sectors.Construction construction = getSectors().construction();` → [Game.getSectors](map/Game.md) (L3314)  
   _THE MONTH'S BUILDING WORK, AS THE STATEMENT WILL CARRY IT._
29. **L16293** `double constructionWorkDone = construction.getRecognisedThisMonth();`
30. **L16295** `if (construction.getFittingThisMonth() != 0) constructionWorkDone += construction.getFittingThisMonth();`  
   _...and the equipment the builders were paid to fit to standing buildings since the last strike banked its ledger (R1b): capital too, on the builders' side, once._
31. **L16304** `economyManager.strikeSectors();` → [EconomyManager.strikeSectors](map/EconomyManager.md) (L1534)  
   _EVERY SECTOR'S STATEMENT, STRUCK AND BANKED, and the month's VAT settled from the same figures between the two halves._
32. **L16306** `getMarkets().rowDrawsBeforeStrike(getSectors());` → [Game.getMarkets](map/Game.md) (L3319), [Game.getSectors](map/Game.md) (L3314)  
   _...the month's draws before the strike - the railway's diesel, its trucks', bitumen ordered between the presses - back on their sellers' rows the strike just cleared (FW5, 2026-10-25)._
33. **L16308** `settleReserve();` → [Game.settleReserve](map/Game.md) (L6968)  
   _...and the strategic reserve's month, beside the businesses it traded with (0.7.85)._
34. **L16310** `settlePublicLicences();` → [Game.settlePublicLicences](map/Game.md) (L6985)  
   _...and the licences the city's own patented works accrued last month (R2c-P), paid abroad in the same strike._
35. **L16314** `for (Sector s : getSectors().all()) {` → [Game.getSectors](map/Game.md) (L3314)  
   _...and the sales tax a business claimed back on the buildings it bought reached its till at the bank (Sector.bank()) as cash back on them, so the month's building spending is net of it (0.7.19)._
36. **L16320** `economyManager.setCityCrude(reserve.getTonnes(), reserve.getSettledImports(), reserve.getSettledExports());` → [EconomyManager.setCityCrude](map/EconomyManager.md) (L97), [StrategicReserve.getTonnes](map/StrategicReserve.md) (L81), [StrategicReserve.getSettledImports](map/StrategicReserve.md) (L101), [StrategicReserve.getSettledExports](map/StrategicReserve.md) (L102)  
   _The reserve's crude among the goods held, and what it bought and shipped among the trade (0.7.85)._
37. **L16322** `economyManager.setUtilityImports(servicesManager.getUtilitiesHandler().getFuelImported() + servicesManager.getUtiliti...` → [EconomyManager.setUtilityImports](map/EconomyManager.md) (L106), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _...and the coal the utility bought from the world and the upkeep it paid abroad (PW1; buyPowerFuel())._
38. **L16324** `economyManager.updateNationalAccounts(` → [EconomyManager.updateNationalAccounts](map/EconomyManager.md) (L2491), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Crime.getGrossCost](map/Crime.md) (L469), [Education.getGrossCost](map/Education.md) (L1023), [EconomyManager.getResearchBill](map/EconomyManager.md) (L2364), [EconomyManager.getTransitBill](map/EconomyManager.md) (L2405), [EconomyManager.getCityMaintenanceBill](map/EconomyManager.md) (L1488), [LandManager.getLandSalesThisMonth](map/LandManager.md) (L636), [LandManager.getLandPurchasesThisMonth](map/LandManager.md) (L638), [EconomyManager.getTotalPropertyTax](map/EconomyManager.md) (L1006)  
   _...and the plants' outside haulage, paid abroad (REV-PFR1 P2)_
39. **L16388** `monthlyMaterialImports = 0;`  
   _THE CAPITAL AND LAND ACCUMULATORS ARE NOT CLEARED HERE ANY MORE._
40. **L16389** `monthlyMaterialImportBill = 0;`
41. **L16394** `updateHouseholdAccounts();` → [Game.updateHouseholdAccounts](map/Game.md) (L4446)  
   _The households' month - and with it the bank's account fees and (0.7.19) its customers, the fees over the fee, which the branch rule in runPrivateInvestment() below reads._
42. **L16396** `economyManager.bookHomesPower(householdBalance.getLastPowerBilled());` → [EconomyManager.bookHomesPower](map/EconomyManager.md) (L2821), [HouseholdBalance.getLastPowerBilled](map/HouseholdBalance.md) (L6019)  
   _PW8 (REV-PW8 P1-3): ...and the homes' power it billed into the month's C: the accounts were struck above, before the settlement._
43. **L16404** `motoring.month(this);` → [Motoring.month](map/Motoring.md) (L342)  
   _...AND THEY SPEND SOME OF IT ON A CAR._
44. **L16411** `getSectors().realEstate().homeMarket().month(this);` → [Game.getSectors](map/Game.md) (L3314)  
   _...AND THE HOMES CHANGE HANDS (HO1): what the month's estates, leavers and defaulters must sell, what Real Estate lists, who buys with what savings and a loan, and the charges struck for the next s..._
45. **L16418** `bank.packages().month(this);` → [Bank.packages](map/Bank.md) (L732)  
   _...AND THE BANK PASSES ON WHAT ITS BUYERS ARE OWED, AND SELLS THE MONTH'S NEW LOANS (LP1): the packages' interest, principal and losses, and the loans' shares of the market's pool, read off the loa..._
46. **L16426** `luxuryCounter.shop(this);` → [LuxuryCounter.shop](map/LuxuryCounter.md) (L121)  
   _...AND THEY SPEND THE REST OF IT ON SOMETHING THEY DO NOT NEED._
47. **L16435** `luxuryCounter.dine(this);` → [LuxuryCounter.dine](map/LuxuryCounter.md) (L72)  
   _...AND THE KITCHENS, right after, because they are the same kind of purchase out of the same surplus._
48. **L16439** `economyManager.settleBusinessCredit(month);` → [EconomyManager.settleBusinessCredit](map/EconomyManager.md) (L1765)  
   _Then advance the loans, take back matured principal, and lend to whichever sector the month left short._
49. **L16445** `runPrivateInvestment();` → [Game.runPrivateInvestment](map/Game.md) (L4107)  
   _Businesses get their turn: shrink first - where the bank's branches past what this month's fees cover at last month's cost close (0.7.19, runRetirement()) - then look at demand, forecast it forward..._
50. **L16447** `printStartOfMonth();` → [Game.printStartOfMonth](map/Game.md) (L16449)

## SimulationEngine.simulateMonth() - SimulationEngine.java lines 32-166 (135 lines)

1. **L33** `game.moneyHearsTheMonth();` → [Game.moneyHearsTheMonth](map/Game.md) (L1216)
2. **L68** `int siteOutput = game.workTheFittings();` → [Game.workTheFittings](map/Game.md) (L1754)  
   _...less the fittings the crews work first (R1b; Game.workTheFittings()): after the repairs, before the sites, struck here once and used for the advance and for the work the sector is paid for below._
3. **L73** `game.investorsHandAbroad();` → [Game.investorsHandAbroad](map/Game.md) (L9416)  
   _The foreign contractor's month beside the city's own (FC1; FC2): the queue at home past the threshold handed to him, and his month on his book - see Game, THE FOREIGN CREWS._
4. **L74** `Game.ForeignOffer foreign = game.foreignCrewsOffer();` → [Game.foreignCrewsOffer](map/Game.md) (L9352)
5. **L78** `game.getBusinessInvestment().beforeSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L4030)  
   _His points are in the month the sites take, and not on a rushed site's overtime (FC1b): his crews are not the city's._
6. **L79** `java.util.List<BuildingManager.Completion> opened = buildingManager.advanceConstruction(siteOutput + foreign.points()...` → [BuildingManager.advanceConstruction](map/BuildingManager.md) (L5927)
7. **L80** `game.getBusinessInvestment().afterSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L4030)
8. **L81** `game.recordCompletions(opened);` → [Game.recordCompletions](map/Game.md) (L17901)
9. **L84** `game.fitWhatFinished(opened);` → [Game.fitWhatFinished](map/Game.md) (L1412)  
   _...and what the buildings that opened come with (R1b): in a city founded the 1900 way, only the equipment that pays for a new building; nothing in a city founded the default way, where every buildi..._
10. **L100** `game.getRecipes().apply(game);   // the ways the buildings run, at the counts the month leaves (R1c): first, the stea...` → [Game.getRecipes](map/Game.md) (L1286)  
   _...AND THE 1900 FORMS AT REST (R1b; R1's stranger's review, 2026-11-05): the shares the counts set, said again now that the month has changed the counts' weights._
11. **L101** `game.getEquipmentForms().apply(game);` → [Game.getEquipmentForms](map/Game.md) (L1292)  
   _the ways the buildings run, at the counts the month leaves (R1c): first, the steam form below weighs each building by its electricity_
12. **L109** `game.drawSiteMaterials(buildingManager.takeMaterialsDue());` → [Game.drawSiteMaterials](map/Game.md) (L10845), [BuildingManager.takeMaterialsDue](map/BuildingManager.md) (L6056)  
   _...and the material that work drew on, bought now, and the work itself recognised on the same figure the sites advanced by._
13. **L113** `double overtime = buildingManager.getOvertimePoints();` → [BuildingManager.getOvertimePoints](map/BuildingManager.md) (L6212)  
   _The site output the crews had: what the sites were left after the repairs, and - on the city's rushed sites (0.7.22) - the hours they worked over it, or the hours a tired crew lost._
14. **L114** `double ownMonth = overtime == 0 ? siteOutput : siteOutput + overtime;`
15. **L116** `game.settleForeignCrews(foreign, buildingManager.getPointsBuilt() - Math.max(0, ownMonth));` → [Game.settleForeignCrews](map/Game.md) (L9375), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6072)  
   _...and the contractor is paid for what the sites took past the city's own month (FC1)._
16. **L118** `game.settleCrewsOnSites();` → [Game.settleCrewsOnSites](map/Game.md) (L9558)  
   _...and the crews on the sites handed them (FC2b), billed as FC1's are; their points are not in getPointsBuilt()._
17. **L119** `game.recogniseSiteWork(buildingManager.takeRevenueDue(), buildingManager.getPointsBuilt(),` → [Game.recogniseSiteWork](map/Game.md) (L10953), [BuildingManager.takeRevenueDue](map/BuildingManager.md) (L8471), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6072)
18. **L125** `game.settleSiteContracts(buildingManager.takeContractsDue());` → [Game.settleSiteContracts](map/Game.md) (L10893), [BuildingManager.takeContractsDue](map/BuildingManager.md) (L8480)  
   _...and each owner pays the material its work drew at the price it was drawn at, less what its quote allowed (0.7.19): the escalation clause, settled on the same month's work._
19. **L130** `game.settleConstructionControl(buildingManager.takeControlEvents());` → [Game.settleConstructionControl](map/Game.md) (L11627), [BuildingManager.takeControlEvents](map/BuildingManager.md) (L6205)  
   _...and what the player's hand on the queue left (0.7.22): the overtime on the city's rushed sites paid and paid out as wages, a cancelled order's refund, and a finished demolition's material and gr..._
20. **L139** `servicesManager.updateInfrastructure();` → [ServicesManager.updateInfrastructure](map/ServicesManager.md) (L278)  
   _Roads, before anything reads them._
21. **L146** `updatePopulation(game);` → [SimulationEngine.updatePopulation](map/SimulationEngine.md) (L168)  
   _Recount the posts and refresh the wage arrays._
22. **L162** `game.advanceDemographics();` → [Game.advanceDemographics](map/Game.md) (L17131)  
   _THE POPULATION STEP._
23. **L164** `updateEconomy(game);` → [SimulationEngine.updateEconomy](map/SimulationEngine.md) (L182)
24. **L165** `updateServices(game);` → [SimulationEngine.updateServices](map/SimulationEngine.md) (L255)

## SimulationEngine.updatePopulation() - SimulationEngine.java lines 168-180 (13 lines)

1. **L173** `game.strikeBuildersCrews();` → [Game.strikeBuildersCrews](map/Game.md) (L9223)  
   _The builders strike their crews before the posts are counted (0.7.17): the work ahead says how many of their posts they offer, and the labour market fills what is offered._
2. **L174** `game.updatePopulation();` → [Game.updatePopulation](map/Game.md) (L16981)
3. **L175** `populationManager.updateJobs(game.getJobs());` → [PopulationManager.updateJobs](map/PopulationManager.md) (L124), [Game.getJobs](map/Game.md) (L16994)
4. **L178** `game.repriceLabour();` → [Game.repriceLabour](map/Game.md) (L18894)  
   _Between these two on purpose: the market prices against this month's posts, and the wage bill below multiplies by the price it sets._
5. **L179** `populationManager.UpdateTotalWagePerType();` → [PopulationManager.UpdateTotalWagePerType](map/PopulationManager.md) (L376)

## Game.advanceDemographics() - Game.java lines 17131-17734 (604 lines)

> Ages the city, moves people in and out, and rebuilds the households.

1. **L17136** `migration.recordWages(populationManager.getStaffedWagePerTier(),` → [Migration.recordWages](map/Migration.md) (L705), [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280), [PriceIndex.getIndex](map/PriceIndex.md) (L581)  
   _In REAL terms - see Migration.recordWages()._
2. **L17150** `double[] fill = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _WHAT THE HEALTH SERVICE COULD ACTUALLY DO THIS MONTH, measured before anybody ages, is born, dies or moves._
3. **L17151** `double childcareCoverage = careCoverage(CareType.CHILDCARE, fill);` → [Game.careCoverage](map/Game.md) (L17793)
4. **L17152** `double seniorCoverage    = careCoverage(CareType.SENIOR, fill);` → [Game.careCoverage](map/Game.md) (L17793)
5. **L17153** `double generalCoverage   = careCoverage(CareType.GENERAL, fill);` → [Game.careCoverage](map/Game.md) (L17793)
6. **L17154** `double generalCapacity   =` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9539)
7. **L17156** `double servedThisMonth   = cohorts.total();` → [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
8. **L17170** `double[] affordable = new double[CareType.values().length];`  
   _...AND WHAT THE PRICE AT THE DOOR TAKES OFF IT (2026-09-19)._
9. **L17171** `java.util.Arrays.fill(affordable, 1);`
10. **L17172** `for (CareType care : CareType.values()) {` → [Game.careAffordability](map/Game.md) (L17812)
11. **L17175** `childcareCoverage *= affordable[CareType.CHILDCARE.ordinal()];`
12. **L17176** `seniorCoverage    *= affordable[CareType.SENIOR.ordinal()];`
13. **L17177** `generalCoverage   *= affordable[CareType.GENERAL.ordinal()];`
14. **L17180** `healthcare.noteCoverage(childcareCoverage, generalCoverage, seniorCoverage);` → [Healthcare.noteCoverage](map/Healthcare.md) (L646)  
   _...and the service keeps the three, so a screen shows the coverage the month read rather than one it worked out from the beds._
15. **L17192** `MedicalRows medicalRows = medicalRows();` → [Game.medicalRows](map/Game.md) (L1629)  
   _...AND THE MEDICINE THE CITY KNOWS (R2f, research-design Q17)._
16. **L17193** `sickness.setMedicine(medicalRows, month, generalCoverage);` → [Sickness.setMedicine](map/Sickness.md) (L241)
17. **L17196** `double[] served = new double[CareType.values().length];`  
   _What the beds could do; the service takes the priced-out off it._
18. **L17197** `for (CareType care : CareType.values()) {` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9539)
19. **L17211** `generalCapacity = served[CareType.GENERAL.ordinal()]`  
   _...AND WHAT THE SICK RATE READS IS THE PEOPLE TREATED, not the beds built: the people the beds could take, less the ones the fee turned away, over the people._
20. **L17224** `double[] mortalityFactors = Healthcare.mortalityFactors(` → [Healthcare.mortalityFactors](map/Healthcare.md) (L406)  
   _BOTH ENDS OF A LIFE, and now the beginning of one too._
21. **L17235** `double[] unhousedByBand = families.unhousedPeopleByBand();` → [FamilyModel.unhousedPeopleByBand](map/FamilyModel.md) (L346)  
   _THE UNHOUSED AND THE ORPHANS DIE SOONER (2026-09-11)._
22. **L17236** `unhousedByBand[AgeBand.ADULT.ordinal()] += unemployment.getUnhoused();` → [Unemployment.getUnhoused](map/Unemployment.md) (L152)
23. **L17237** `double[] orphansByBand = new double[AgeBand.values().length];`
24. **L17238** `double[] inBand = new double[AgeBand.values().length];`
25. **L17239** `for (AgeBand b : AgeBand.values()) {` → [FamilyModel.getOrphans](map/FamilyModel.md) (L262), [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
26. **L17243** `double[] careFactors = mortalityFactors;`
27. **L17244** `mortalityFactors = Unemployment.blendMortality(mortalityFactors,` → [Unemployment.blendMortality](map/Unemployment.md) (L490), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
28. **L17256** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [CausesOfDeath.baseFactor](map/CausesOfDeath.md) (L1121)  
   _...AND TODAY'S CAUSES' HISTORY (MED2)._
29. **L17269** `if (!sickness.isSeeded()) {` → [Sickness.isSeeded](map/Sickness.md) (L416), [Sickness.seed](map/Sickness.md) (L342), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _...AND THE PEOPLE WHO STAYED SICK (2026-09-11)._
30. **L17273** `double[] illness = sickness.deathRates();` → [Sickness.deathRates](map/Sickness.md) (L276)
31. **L17280** `double[] violence = new double[AgeBand.values().length];`  
   _...AND THE PEOPLE VIOLENCE KILLED (2026-09-11)._
32. **L17281** `double adultsBefore = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
33. **L17282** `violence[AgeBand.ADULT.ordinal()] = adultsBefore > 0` → [Crime.getKilled](map/Crime.md) (L430)
34. **L17308** `double[] kidneyUnserved = causesOfDeath.isHeldOff() ? null` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [KidneyPool.month](map/KidneyPool.md) (L318)  
   _...AND WHAT THEY DIE OF (R0b)._
35. **L17310** `double[][] causeRates = causesOfDeath.rates(month, inBand, mortalityFactors,` → [CausesOfDeath.rates](map/CausesOfDeath.md) (L1409), [Game.getWaterRatio](map/Game.md) (L3305), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6363), [Health.getOutbreakSeverity](map/Health.md) (L364), [PopulationCohorts.getLastBirths](map/PopulationCohorts.md) (L134)
36. **L17313** `double[] causeTotals = CausesOfDeath.bandTotals(causeRates);` → [CausesOfDeath.bandTotals](map/CausesOfDeath.md) (L898)
37. **L17316** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [CausesOfDeath.keptFactor](map/CausesOfDeath.md) (L854)  
   _...held off for a harness fixture (R0b call 7): no cause, and the swing whole._
38. **L17321** `cohorts.advanceMonth(mortalityFactors, illness, violence, causeTotals,` → [PopulationCohorts.advanceMonth](map/PopulationCohorts.md) (L242), [Healthcare.birthFactor](map/Healthcare.md) (L425)
39. **L17324** `causesOfDeath.book(month, causeRates, cohorts.getCauseDeaths(),` → [CausesOfDeath.book](map/CausesOfDeath.md) (L1512), [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154), [CausesOfDeath.baseDeaths](map/CausesOfDeath.md) (L1312)  
   _MED2: the base's dead named too, by the shares the factor was struck at._
40. **L17326** `sickness.setLastDeaths(cohorts.getIllnessDeaths());` → [Sickness.setLastDeaths](map/Sickness.md) (L448), [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
41. **L17330** `double[] dyingByBand = new double[AgeBand.values().length];`  
   _Who among them were orphans, and who had no home - for the running totals on the graphs._
42. **L17331** `for (AgeBand b : AgeBand.values()) dyingByBand[b.ordinal()] = cohorts.getDying(b);` → [PopulationCohorts.getDying](map/PopulationCohorts.md) (L143)
43. **L17332** `double[] spreadDead = cohorts.getIllnessDeaths();` → [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
44. **L17333** `double[] killedDead = cohorts.getKilled();` → [PopulationCohorts.getKilled](map/PopulationCohorts.md) (L145)
45. **L17334** `double[] causedDead = cohorts.getCauseDeaths();` → [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154)
46. **L17335** `for (int b = 0; b < spreadDead.length; b++) spreadDead[b] += killedDead[b] + causedDead[b];`
47. **L17336** `double[] outsideDead = Unemployment.attributeDeaths(careFactors,` → [Unemployment.attributeDeaths](map/Unemployment.md) (L526), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
48. **L17339** `lastOrphanDeaths = outsideDead[0];`
49. **L17340** `lastUnhousedDeaths = outsideDead[1];`
50. **L17350** `double leftBroke = unemployment.takeEvicted();` → [Unemployment.takeEvicted](map/Unemployment.md) (L218)  
   _...AND THE EVICTED WHO GIVE UP ON THE CITY LEAVE._
51. **L17351** `cohorts.leave(AgeBand.ADULT, leftBroke);` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522)
52. **L17352** `double[] withThem = families.childrenOfAlone(leftBroke);` → [FamilyModel.childrenOfAlone](map/FamilyModel.md) (L671)
53. **L17353** `for (AgeBand band : AgeBand.values()) {` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522)
54. **L17358** `lastAdultMortality = AgeBand.monthlyFromAnnual(` → [AgeBand.monthlyFromAnnual](map/AgeBand.md) (L172)  
   _Kept for the skills step below: the graduates die at the rate the adults do, and that rate depends on the clinics._
55. **L17372** `double adultsAlreadyHere = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)  
   _Who works this month: the adults who were already living here, read off before migration moves anybody._
56. **L17379** `HouseholdBalance.BankruptcyDepartures discharged = householdBalance.prepareBankruptcyDepartures(cohorts);` → [HouseholdBalance.prepareBankruptcyDepartures](map/HouseholdBalance.md) (L6073)  
   _The families the bank discharged last month are leaving._
57. **L17380** `migration.setBankruptcyDepartures(discharged.people());` → [Migration.setBankruptcyDepartures](map/Migration.md) (L1052)
58. **L17390** `double askedBurden = getSectors().realEstate().housingMarket().askedBurden(this, households.getDisposableIncome());` → [Game.getSectors](map/Game.md) (L3314), [HouseholdAccounts.getDisposableIncome](map/HouseholdAccounts.md) (L464)  
   _...and what a flat costs here, which is a PULL rather than a push and so is set in the same place for a different reason._
59. **L17391** `migration.setRentBurden(Double.isFinite(askedBurden) ? askedBurden : households.getRentBurden());` → [Migration.setRentBurden](map/Migration.md) (L325), [HouseholdAccounts.getRentBurden](map/HouseholdAccounts.md) (L520)
60. **L17395** `migration.setCrimeVsCanada(crime.getRateVsCanada());` → [Migration.setCrimeVsCanada](map/Migration.md) (L368), [Crime.getRateVsCanada](map/Crime.md) (L453)  
   _...and what last month's crime says about living here._
61. **L17400** `migration.setDoors(buildingManager.homesBySize());` → [Migration.setDoors](map/Migration.md) (L932), [BuildingManager.homesBySize](map/BuildingManager.md) (L9010)  
   _...and the doors standing today, which the room the placement has left is asked against (0.7.17): arrivals are bounded by it._
62. **L17401** `getSectors().realEstate().housingMarket().prepareMigration(this);` → [Game.getSectors](map/Game.md) (L3314)
63. **L17405** `migration.setYearMix(foundedUnfitted() ? ArrivalMix.at(month) : null);` → [Migration.setYearMix](map/Migration.md) (L1277), [Game.foundedUnfitted](map/Game.md) (L1302), [ArrivalMix.at](map/ArrivalMix.md) (L145)  
   _...and, in a city founded the 1900 way, what the world's movers hold this year (R0d; ArrivalMix): the skills the month's arrivals are drawn from._
64. **L17407** `double netMigration = migration.monthlyNet(` → [Migration.monthlyNet](map/Migration.md) (L945), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137), [Game.getHouseholdCapacity](map/Game.md) (L16985), [BuildingManager.getTotalHomes](map/BuildingManager.md) (L8999), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)
65. **L17421** `discharged = householdBalance.limitBankruptcyDepartures(discharged, migration.getLastBankruptcyDepartures());` → [HouseholdBalance.limitBankruptcyDepartures](map/HouseholdBalance.md) (L6103), [Migration.getLastBankruptcyDepartures](map/Migration.md) (L1056)
66. **L17422** `cohorts.migrate(netMigration, discharged);` → [PopulationCohorts.migrate](map/PopulationCohorts.md) (L463)
67. **L17424** `kidneyPool.follow(cohorts, discharged.ages());` → [KidneyPool.follow](map/KidneyPool.md) (L360)  
   _MED5: kidney failure's pool ages and leaves with the cohorts once their month is whole, so a save keeps it moved_
68. **L17426** `population = populationManager.applyPopulation(` → [PopulationManager.applyPopulation](map/PopulationManager.md) (L119), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
69. **L17438** `applyMigrationSkills();` → [Game.applyMigrationSkills](map/Game.md) (L18928)  
   _AND THE SKILLS MOVE WITH THE PEOPLE._
70. **L17440** `double[] jobsByTier = new double[PayTier.values().length];`
71. **L17441** `double[] fillRate = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
72. **L17442** `long[] posts = populationManager.getJobs();` → [PopulationManager.getJobs](map/PopulationManager.md) (L1282)
73. **L17444** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
74. **L17456** `double[] postsByTier = new double[PayTier.values().length];`  
   _WHO IS OUT OF WORK, AND WHO THEY WERE._
75. **L17457** `double[] wageByTier = new double[PayTier.values().length];`
76. **L17458** `double[] staffedWage = populationManager.getStaffedWagePerTier();` → [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280)
77. **L17459** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
78. **L17462** `for (int t = 0; t < wageByTier.length; t++) {`
79. **L17478** `double officers = buildingManager.getStaffedSafetyCapacity(SafetyType.POLICE, fill);` → [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9619)  
   _CRIME, AND WHO GOES TO PRISON FOR IT (2026-09-11)._
80. **L17479** `double[] offenderWeight = new double[householdBalance.cellCount()];` → [HouseholdBalance.cellCount](map/HouseholdBalance.md) (L1450)
81. **L17480** `Crime.Causes causes = offending.causes(this, Crime.coverageOf(officers, cohorts.total()), offenderWeight);` → [Offending.causes](map/Offending.md) (L54), [Crime.coverageOf](map/Crime.md) (L245), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
82. **L17481** `crime.advanceMonth(causes, cohorts.total(), officers,` → [Crime.advanceMonth](map/Crime.md) (L287), [PopulationCohorts.total](map/PopulationCohorts.md) (L193), [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9619), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Game.unskilledWage](map/Game.md) (L18191)
83. **L17489** `unemployment.imprison(crime.getPressure() > 0` → [Unemployment.imprison](map/Unemployment.md) (L244), [Crime.getPressure](map/Crime.md) (L385), [Crime.getAdmitted](map/Crime.md) (L442)  
   _Who went in: out of the pool by the pool's share of the pressure, group by group; the rest leave the families, by the labour market's own identity, when the supply shrinks by them below._
84. **L17491** `populationManager.setImprisoned(crime.prisoners());` → [PopulationManager.setImprisoned](map/PopulationManager.md) (L900), [Crime.prisoners](map/Crime.md) (L370)
85. **L17493** `double ownerAdults = ownerAdultsWanted();` → [Game.ownerAdultsWanted](map/Game.md) (L17746)  
   _The owner families take no job (BO1): two adults a company with a family, at most a share of the adults (BO1-S)._
86. **L17494** `populationManager.setOwners(ownerAdults);` → [PopulationManager.setOwners](map/PopulationManager.md) (L905)
87. **L17495** `offending.steal(this, offenderWeight);` → [Offending.steal](map/Offending.md) (L140)
88. **L17497** `double outOfWork = populationManager.getUnemployed();` → [PopulationManager.getUnemployed](map/PopulationManager.md) (L1255)
89. **L17498** `double studying = populationManager.getStudyingTotal();` → [PopulationManager.getStudyingTotal](map/PopulationManager.md) (L911)
90. **L17499** `unemployment.setRetiringShare(cohorts.promotedShare(AgeBand.ADULT));   // HS2` → [Unemployment.setRetiringShare](map/Unemployment.md) (L290), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161)
91. **L17500** `unemployment.advanceMonth(outOfWork, jobsByTier, postsByTier, wageByTier,` → [Unemployment.advanceMonth](map/Unemployment.md) (L306), [Game.unskilledWage](map/Game.md) (L18191), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _HS2_
92. **L17504** `unemployment.noteArrivals(migration.getLastArrivals() * cohorts.share(AgeBand.ADULT));` → [Unemployment.noteArrivals](map/Unemployment.md) (L285), [Migration.getLastArrivals](map/Migration.md) (L594), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)  
   _The month's adult arrivals look for work next month._
93. **L17516** `double housedOutOfWork = Math.max(0, Math.min(outOfWork, unemployment.getHoused()));` → [Unemployment.getHoused](map/Unemployment.md) (L155)  
   _...and the owner families: two adults a company with a family, outside the families too (BO1), the same adults as above._
94. **L17517** `families.rebuild(cohorts, jobsByTier, crime.prisoners(), outOfWork - housedOutOfWork + studying, ownerAdults,` → [FamilyModel.rebuild](map/FamilyModel.md) (L478), [Crime.prisoners](map/Crime.md) (L370)
95. **L17519** `families.setSeekers(unemployment.getHoused(), studying);` → [FamilyModel.setSeekers](map/FamilyModel.md) (L277), [Unemployment.getHoused](map/Unemployment.md) (L155)
96. **L17523** `householdBalance.setGraduates(education.getFinished());` → [HouseholdBalance.setGraduates](map/HouseholdBalance.md) (L5877), [Education.getFinished](map/Education.md) (L1082)  
   _The student body above is last month's education step, and so are the ones who finished: they leave it with their loans at this month's census._
97. **L17526** `householdBalance.setFlows(cohorts);` → [HouseholdBalance.setFlows](map/HouseholdBalance.md) (L2857)  
   _...and the month's flows, the pyramid's own (HS1): who retired, died and left carries their money at this month's census, before the pool._
98. **L17530** `families.beginTypedHousing(buildingManager.homesBySize());` → [FamilyModel.beginTypedHousing](map/FamilyModel.md) (L2243), [BuildingManager.homesBySize](map/BuildingManager.md) (L9010)  
   _One quote and clearing: suitable affordable moves first, then explicit emergency crowding and actually placed sharing groups (RES3)._
99. **L17531** `businessInvestment.setFamilies(families);` → [BusinessInvestment.setFamilies](map/BusinessInvestment.md) (L1679)
100. **L17532** `businessInvestment.setBank(bank);` → [BusinessInvestment.setBank](map/BusinessInvestment.md) (L1684)
101. **L17533** `clearTypedHousing();` → [Game.clearTypedHousing](map/Game.md) (L18099)
102. **L17571** `healthcare.setFeeScale(economyManager.getTaxPolicy().getHealthFeeScale());` → [Healthcare.setFeeScale](map/Healthcare.md) (L161), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's fee scale (2026-09-19), and with the share of each kind of care's people who could pay - see Healthcare.advanceMonth()._
103. **L17572** `healthcare.advanceMonth(` → [Healthcare.advanceMonth](map/Healthcare.md) (L483), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9705), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9794), [PopulationCohorts.getLastDeaths](map/PopulationCohorts.md) (L135), [Game.burialShare](map/Game.md) (L17875), [BuildingManager.getCareCapacity](map/BuildingManager.md) (L9502), [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9539)
104. **L17582** `economyManager.setHealthcare(healthcare.getGrossCost(), healthcare.getFees());` → [EconomyManager.setHealthcare](map/EconomyManager.md) (L2326), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Healthcare.getFees](map/Healthcare.md) (L732)
105. **L17597** `tellTheSchoolsTheirPrices(economyManager.getTaxPolicy());` → [Game.tellTheSchoolsTheirPrices](map/Game.md) (L4508), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's tuition scale (2026-09-21), told here as the clinic's scale is above, so the fees this step charges are this month's - kind by kind since 0.7.6, each school at its own price._
106. **L17598** `education.advanceMonth(` → [Education.advanceMonth](map/Education.md) (L560), [BuildingManager.getStaffedEducationPlaces](map/BuildingManager.md) (L9582), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9705), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9794), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Migration.getLastDepartures](map/Migration.md) (L601)
107. **L17617** `for (EducationType kind : EducationType.values()) {` → [Education.setCostOf](map/Education.md) (L1057), [BuildingManager.getSchoolPayroll](map/BuildingManager.md) (L9756), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getSchoolUpkeep](map/BuildingManager.md) (L9769)  
   _...AND WHAT EACH KIND OF SCHOOL COST (0.7.6), for the Schools page's row per kind: the same payroll and upkeep the total above was struck from, narrowed to the buildings teaching each course, at th..._
108. **L17624** `populationManager.applyBandFlow(education.getGraduates());` → [PopulationManager.applyBandFlow](map/PopulationManager.md) (L1131), [Education.getGraduates](map/Education.md) (L923)
109. **L17627** `if (foundedUnfitted()) populationManager.apprentice(cohorts.getPromoted(AgeBand.TEEN), ArrivalMix.tradeShareAt(getMon...` → [Game.foundedUnfitted](map/Game.md) (L1302), [PopulationManager.apprentice](map/PopulationManager.md) (L1165), [PopulationCohorts.getPromoted](map/PopulationCohorts.md) (L137), [ArrivalMix.tradeShareAt](map/ArrivalMix.md) (L170), [Game.getMonth](map/Game.md) (L1206), [Education.getNewDiplomas](map/Education.md) (L942)  
   _...and in a city founded the 1900 way the young who came of age learn the year's trade at work (R1g; PopulationManager, THE APPRENTICES)._
110. **L17628** `populationManager.addLicences(education.getLicences());` → [PopulationManager.addLicences](map/PopulationManager.md) (L1057), [Education.getLicences](map/Education.md) (L939)
111. **L17631** `populationManager.setStudying(education.getStudying());` → [PopulationManager.setStudying](map/PopulationManager.md) (L910), [Education.getStudying](map/Education.md) (L762)  
   _And whoever is in a lecture theatre is out of the labour supply until they come out of it - see PopulationManager.workforceByBand()._
112. **L17634** `populationManager.trimLicencesToBand();` → [PopulationManager.trimLicencesToBand](map/PopulationManager.md) (L1099)  
   _A licence holder is a graduate first, and the graduate count has just moved._
113. **L17636** `economyManager.setEducation(education.getGrossCost(), education.getFees());` → [EconomyManager.setEducation](map/EconomyManager.md) (L2335), [Education.getGrossCost](map/Education.md) (L1023), [Education.getFees](map/Education.md) (L1031)
114. **L17645** `settleResearchBill(fill);` → [Game.settleResearchBill](map/Game.md) (L1567)  
   _...AND THE RESEARCH (R3): beside the schools because their staff are its faculty and its room, at the same wages and fill they were paid at._
115. **L17646** `workTheResearch(fill);` → [Game.workTheResearch](map/Game.md) (L1589)
116. **L17652** `crime.setCosts(` → [Crime.setCosts](map/Crime.md) (L362), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9705), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9794)  
   _6c._
117. **L17656** `economyManager.setSafety(crime.getGrossCost());` → [EconomyManager.setSafety](map/EconomyManager.md) (L2348), [Crime.getGrossCost](map/Crime.md) (L469)
118. **L17689** `getInfrastructureManager().setCommute(householdBalance.captiveShare(),` → [Game.getInfrastructureManager](map/Game.md) (L3324), [HouseholdBalance.captiveShare](map/HouseholdBalance.md) (L4037), [Motoring.journeyFuel](map/Motoring.md) (L264)  
   _...AT THE PUMP SINCE 0.7.83 (batch O6): the forecourts' price on the sign, and the drivers' litres bought from them (sectors.Retail, THE FORECOURTS)._
119. **L17691** `servicesManager.updateTransitFare(economyManager.getTaxPolicy().getTransitFare());` → [ServicesManager.updateTransitFare](map/ServicesManager.md) (L334), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)
120. **L17692** `motoring.drawFuel(this, getInfrastructureManager().getDrivers() * TaxPolicy.JOURNEYS_A_MONTH);` → [Motoring.drawFuel](map/Motoring.md) (L289), [Game.getInfrastructureManager](map/Game.md) (L3324)
121. **L17697** `if (homeFuel.isOn() \|\| homeFuel.hasSale()) homeFuel.strike(this, homeFuelHomes());` → [HomeFuel.isOn](map/HomeFuel.md) (L79), [HomeFuel.hasSale](map/HomeFuel.md) (L82), [HomeFuel.strike](map/HomeFuel.md) (L99), [Game.homeFuelHomes](map/Game.md) (L5141)  
   _...and the homes' lamp oil and coal (R0c, the home form; HomeFuel): the homes that light with a lamp and heat with a stove ask Retail for their month's JET and THERMAL_COAL, drawn and sold at the p..._
122. **L17701** `economyManager.setTransit(` → [EconomyManager.setTransit](map/EconomyManager.md) (L2401), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9705), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9794), [Game.portsBill](map/Game.md) (L9603), [Game.getInfrastructureManager](map/Game.md) (L3324), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _...AND THE PORTS' REPAIRS (0.7.86, batch O9; the dockers left it in FR3 for Freight's payroll): a terminal's upkeep added to the bill, nothing with no terminal (star O9-2)._
123. **L17709** `economyManager.setTransitUpkeep(buildingManager.getUpkeepByCategory(BuildingType.INFRASTRUCTURE) + portsBill());` → [EconomyManager.setTransitUpkeep](map/EconomyManager.md) (L2411), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9794), [Game.portsBill](map/Game.md) (L9603)  
   _...and the upkeep part of that bill, which the treasury pays Business Services (HL1; buyUpkeep()), the rest being the crews' wages._
124. **L17715** `health.advanceMonth(generalCapacity, servedThisMonth, month,` → [Health.advanceMonth](map/Health.md) (L181), [Healthcare.getUnburied](map/Healthcare.md) (L757), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6363), [Game.unhousedShareOfCity](map/Game.md) (L17775), [Crime.getInjuredShare](map/Crime.md) (L433)  
   _7._
125. **L17732** `sickness.advanceMonth(health.getSickRate(), health.getSickRateWithoutInfluenza(),` → [Sickness.advanceMonth](map/Sickness.md) (L292), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _8._

## SimulationEngine.updateEconomy() - SimulationEngine.java lines 182-253 (72 lines)

1. **L185** `economyManager.setTotalJobs(populationManager.getTotalJobs());` → [EconomyManager.setTotalJobs](map/EconomyManager.md) (L82), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137)  
   _TBE_
2. **L186** `economyManager.setPopulation(populationManager.getPopulation());` → [EconomyManager.setPopulation](map/EconomyManager.md) (L83), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)
3. **L187** `economyManager.setHouseholds(buildingManager.getTotalHouseCapacity());` → [EconomyManager.setHouseholds](map/EconomyManager.md) (L84), [BuildingManager.getTotalHouseCapacity](map/BuildingManager.md) (L9038)
4. **L188** `economyManager.setOccupiedHomes(game.getFamilies().homesNeeded());` → [EconomyManager.setOccupiedHomes](map/EconomyManager.md) (L593), [Game.getFamilies](map/Game.md) (L17090)
5. **L194** `economyManager.setHouseholdCount(game.getFamilies().countedHouseholds());` → [EconomyManager.setHouseholdCount](map/EconomyManager.md) (L590), [Game.getFamilies](map/Game.md) (L17090)  
   _The two inputs to the rent price, which is a market now._
6. **L197** `economyManager.setHousingSeekers(game.getFamilies().studioSeekers(),` → [EconomyManager.setHousingSeekers](map/EconomyManager.md) (L594), [Game.getFamilies](map/Game.md) (L17090)  
   _...and the same count split into the two segments the rent market now prices separately._
7. **L201** `economyManager.setMarginalHousingCost(game.marginalHousingCost());` → [EconomyManager.setMarginalHousingCost](map/EconomyManager.md) (L591), [Game.marginalHousingCost](map/Game.md) (L22771)
8. **L203** `economyManager.setSeniors(game.getCohorts().get(AgeBand.SENIOR)` → [EconomyManager.setSeniors](map/EconomyManager.md) (L2436), [Game.getCohorts](map/Game.md) (L17089)
9. **L209** `economyManager.updateJobFillRate(populationManager.getJobFillRate());` → [EconomyManager.updateJobFillRate](map/EconomyManager.md) (L115), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _The fill first: every sector's payroll is discounted by it, so it has to be current before the wages are set._
10. **L210** `economyManager.updateWages(` → [EconomyManager.updateWages](map/EconomyManager.md) (L127), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getJobArrayByName](map/BuildingManager.md) (L9882)
11. **L213** `economyManager.setTotalWage(populationManager.getTotalWage());` → [EconomyManager.setTotalWage](map/EconomyManager.md) (L86), [PopulationManager.getTotalWage](map/PopulationManager.md) (L206)
12. **L220** `economyManager.setWageDetail(populationManager.getStaffedWagePerType());` → [EconomyManager.setWageDetail](map/EconomyManager.md) (L109), [PopulationManager.getStaffedWagePerType](map/PopulationManager.md) (L254)  
   _The split behind that total._
13. **L223** `UtilitiesHandler utility = servicesManager.getUtilitiesHandler();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _The struck book (PW1): this month's ratio, the prices its bills strike at when the statements are struck at the top of next month, and the fuel the utility buys then._
14. **L224** `utility.strikePower();`
15. **L225** `economyManager.setPowerPrices(utility.getPricePerWatt(), utility.getIndustryPricePerWatt(), utility.getWorksPricePerW...` → [EconomyManager.setPowerPrices](map/EconomyManager.md) (L177)
16. **L227** `economyManager.setPowerSeason(utility.getPowerSeason());` → [EconomyManager.setPowerSeason](map/EconomyManager.md) (L185)  
   _...and its season, the kWh a kW drawn is billed on (PW1-R)._
17. **L229** `economyManager.setPricePerWaterUnit(utility.getPricePerWaterUnit(), utility.getMeanPricePerWaterUnit());` → [EconomyManager.setPricePerWaterUnit](map/EconomyManager.md) (L190)  
   _...and the water's, its tariff and the works' power the same book struck (PW1-W): the sectors billed at the season, the planners at the mean (PW1-R)._
18. **L230** `economyManager.setEnergyRatio(servicesManager.getEnergyRatio());` → [EconomyManager.setEnergyRatio](map/EconomyManager.md) (L200), [ServicesManager.getEnergyRatio](map/ServicesManager.md) (L391)
19. **L231** `economyManager.setWaterRatio(servicesManager.getWaterRatio());` → [EconomyManager.setWaterRatio](map/EconomyManager.md) (L201), [ServicesManager.getWaterRatio](map/ServicesManager.md) (L395)
20. **L246** `economyManager.setRoadRatio(game.getInfrastructureManager(), buildingManager);` → [EconomyManager.setRoadRatio](map/EconomyManager.md) (L203), [Game.getInfrastructureManager](map/Game.md) (L3324)  
   _THE ROAD, PER SECTOR, AND IT HAS TO BE THE SAME CALL AS ON THE LOAD PATH._
21. **L249** `economyManager.setHealthRatio(game.getHealth().getWorkRatio());` → [EconomyManager.setHealthRatio](map/EconomyManager.md) (L231), [Game.getHealth](map/Game.md) (L17106)  
   _The fourth ratio._
22. **L250** `economyManager.updateEcon();` → [EconomyManager.updateEcon](map/EconomyManager.md) (L2012)

## SimulationEngine.updateServices() - SimulationEngine.java lines 255-262 (8 lines)

1. **L256** `servicesManager.updateServiceWages(populationManager.getWagesPerType());` → [ServicesManager.updateServiceWages](map/ServicesManager.md) (L357), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238)
2. **L257** `servicesManager.updateJobFillRate(populationManager.getJobFillRate());` → [ServicesManager.updateJobFillRate](map/ServicesManager.md) (L375), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
3. **L260** `servicesManager.setPopulation(populationManager.getPopulation());` → [ServicesManager.setPopulation](map/ServicesManager.md) (L452), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _must precede updateServices(): the residents' draw is part of the water demand the ratio is computed against_
4. **L261** `servicesManager.updateServices();` → [ServicesManager.updateServices](map/ServicesManager.md) (L143)

## Game.run() - Game.java lines 754-765 (12 lines)

1. **L755** `boolean starting = !initialized;`
2. **L756** `if (starting) {` → [Game.layTheLadder](map/Game.md) (L1372), [Game.basketHearsTheYear](map/Game.md) (L18591)
3. **L760** `initialize();` → [Game.initialize](map/Game.md) (L767)
4. **L761** `foundingBank();` → [Game.foundingBank](map/Game.md) (L911)
5. **L762** `foundingYard();` → [Game.foundingYard](map/Game.md) (L997)
6. **L763** `if (starting && founding.isUnfitted()) unfitTheFounding();` → [Founding.isUnfitted](map/Founding.md) (L480), [Game.unfitTheFounding](map/Game.md) (L1311)
7. **L764** `if (starting) foundOnGold();` → [Game.foundOnGold](map/Game.md) (L1336)

