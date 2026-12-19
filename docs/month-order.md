# The order the month runs in

Generated 2026-12-19 by `ham.citybuildersim.tools.MonthOrder` - the top-level statements of each method below, in order, with the comment above each and where each call goes. Do not edit; regenerate with `Regenerate maps.bat`.

`Game.nextMonth()` is what the clock and the button call; it does the bookkeeping either side of `SimulationEngine.simulateMonth()`, which is the spine. Read the two together. A statement shown as `if (...) {` or `for (...) {` is a whole block; open the source at that line for its body.

## Game.nextMonth() - Game.java lines 16307-17335 (1029 lines)

1. **L16309** `restorePendingMap();` → [Game.restorePendingMap](map/Game.md) (L3166)  
   _Restore the optional saved picture before this month's purchases or construction can change its land stamp._
2. **L16317** `reformTheMoneys();` → [Game.reformTheMoneys](map/Game.md) (L27667)  
   _THE MONEYS REFORM THEMSELVES (CUR1), in the gap between two presses where the player's own reform lands, before anything in the coming month is built, struck or priced: at a shared date every money..._
3. **L16325** `autoSalesThisMonth.clear();`  
   _AUTOMATIC BUILDING FIRST (0.7.73; AutoBuilder), when the player has it on: between the presses, where the player's own Build lands, on the city the last press left and at the prices it was quoted -..._
4. **L16326** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(false);`
5. **L16327** `autoBuilder.pass(this);` → [AutoBuilder.pass](map/AutoBuilder.md) (L1336)
6. **L16328** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(true);`
7. **L16337** `expectations.strikeLevel();` → [Expectations.strikeLevel](map/Expectations.md) (L175)  
   _THE MONTH'S MONEY CONSTANTS, struck before anything in it is priced (0.7.42, THE ANCHOR): at the expected price level the last month ended on, so the month lives at one level from here to the next ..._
8. **L16338** `restrikeMoneyConstants();` → [Game.restrikeMoneyConstants](map/Game.md) (L19793)
9. **L16350** `fundYearEnd();` → [Game.fundYearEnd](map/Game.md) (L6993)  
   _WHAT FALLS DUE IS ROLLED FIRST (0.7.13), before the calendar turns - in the gap between two presses, where a player's own issue lands, so it settles to its buyers and crosses the audit window exact..._
10. **L16351** `rollMaturities();` → [Game.rollMaturities](map/Game.md) (L16074)
11. **L16352** `settlingMonth = true;`
12. **L16354** `updateConstructionCost();` → [Game.updateConstructionCost](map/Game.md) (L18208)
13. **L16363** `month++;`  
   _A TREASURY BELOW ZERO USED TO BORROW HERE, before the month began: an emergency note for the gap, six months, sold to the bank._
14. **L16364** `if (monthFaultForTest != null) { Runnable f = monthFaultForTest; monthFaultForTest = null; f.run(); }`
15. **L16365** `volatilityHistoryPending = true;`
16. **L16366** `monthsSinceAutosave++;`
17. **L16373** `policyHearsTheMonth();` → [Game.policyHearsTheMonth](map/Game.md) (L1503)  
   _THE CITY HEARS THE MONTH FIRST (R0): the dollar its gold years, the households the pension, the buildings their recipes and forms, before anything in this month is taxed or paid (every Policy lever..._
18. **L16375** `basketHearsTheYear();` → [Game.basketHearsTheYear](map/Game.md) (L19854)  
   _...and the homes' lamp and stove shares of the year (R0e), in a city founded the 1900 way, before this month's fuel is struck (6d)._
19. **L16381** `closeDemolished();` → [Game.closeDemolished](map/Game.md) (L12249)  
   _The buildings the player ordered demolished between the presses close now, as the month after the order starts - the first it is in force for - before anything in it reads the city (0.7.22; THE PLA..._
20. **L16387** `strikeResearchPosts();` → [Game.strikeResearchPosts](map/Game.md) (L1786)  
   _THE RESEARCH POSTS ARE STRUCK NEXT (R3), AFTER THE DEMOLITIONS (R3b): what the month's grants buy within the schools' room, at the wages the labour market has now._
21. **L16391** `servicesManager.getUtilitiesHandler().strikeWiresShare();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _...and the grid units' posts beside them (ASH1, REV-ASH1 1): the share of the wires' carry they are offered at for the month, struck from the last dispatch before the posts are counted and held to ..._
22. **L16394** `bank.setMonth(month);` → [Bank.setMonth](map/Bank.md) (L2645)  
   _The bank's clock, for its preferred's anniversaries, and the fund's month (0.7.14)._
23. **L16395** `fund.startMonth();` → [TreasuryFund.startMonth](map/TreasuryFund.md) (L940)
24. **L16398** `equity.startMonth();` → [Equity.startMonth](map/Equity.md) (L420)  
   _The register's month: nothing offered, nothing paid, until it is._
25. **L16399** `exchange.startMonth(month);` → [Exchange.startMonth](map/Exchange.md) (L542)
26. **L16400** `bondMarket.startMonth();` → [BondMarket.startMonth](map/BondMarket.md) (L1352)
27. **L16401** `economyManager.clearEquityFlows();` → [EconomyManager.clearEquityFlows](map/EconomyManager.md) (L1995)
28. **L16419** `treasuryOpening = treasuryRecorded ? treasuryClosing : cash;`  
   _THE WINDOW IS PRESS TO PRESS, not tick to tick._
29. **L16447** `cityDebtRaisedForBank = cityDebtRaisedThisMonth;`  
   _=================================================================== THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21)_
30. **L16448** `cityDiscountForBank = cityDiscountThisMonth;`
31. **L16449** `cityDebtRaisedThisMonth = 0;`
32. **L16450** `cityDiscountThisMonth = 0;`
33. **L16451** `cityPrincipalRepaidThisMonth = 0;`
34. **L16452** `bankPrincipalRepaidThisMonth = 0;`
35. **L16455** `couponsToHouseholds = principalToHouseholds = householdsBoughtPaper = 0;`  
   _The holders' month (0.7.1): what the households were paid on their paper and paid for it._
36. **L16456** `couponsToFirms = principalToFirms = firmsBoughtPaper = 0;`
37. **L16457** `couponsToWorld = principalToWorld = worldBoughtPaper = paperBoughtFromWorld = 0;`
38. **L16458** `outward.startMonth();` → [OutwardInvestment.startMonth](map/OutwardInvestment.md) (L480)
39. **L16459** `foreignDebtRaisedThisMonth = 0;`
40. **L16460** `foreignPrincipalRepaidThisMonth = 0;`
41. **L16461** `foreignInterestPaidThisMonth = 0;`
42. **L16466** `cityInterestPaid = 0;`  
   _Its domestic twin, cleared in the same breath._
43. **L16467** `economyManager.getBusinessDebtManager().startAuditMonth();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
44. **L16468** `sectorInvested.clear();`
45. **L16469** `for (Sector sector : getSectors().all()) sector.clearSpendingResidue();` → [Game.getSectors](map/Game.md) (L3729)
46. **L16470** `salvageThisMonth.clear();`
47. **L16471** `salvageBySector.clear();`
48. **L16472** `salvageUsedThisMonth = 0;`
49. **L16473** `householdBalance.beginTaxMonth();` → [HouseholdBalance.beginTaxMonth](map/HouseholdBalance.md) (L456)
50. **L16474** `estateCustody.beginMonth();` → [EstateCustody.beginMonth](map/EstateCustody.md) (L39)
51. **L16475** `double[] poolsBefore = MoneyAudit.pools(this);` → [MoneyAudit.pools](map/MoneyAudit.md) (L640)
52. **L16476** `double householdsBefore = MoneyAudit.householdsHeld(this);` → [MoneyAudit.householdsHeld](map/MoneyAudit.md) (L387)
53. **L16477** `double pooledBefore = 0;`
54. **L16478** `for (double p : poolsBefore) pooledBefore += p;`
55. **L16479** `double interestDue = economyManager.getInterestAccrued();` → [EconomyManager.getInterestAccrued](map/EconomyManager.md) (L2480)
56. **L16481** `bank.startMonth();` → [Bank.startMonth](map/Bank.md) (L1603)
57. **L16482** `foreign.startMonth();` → [ForeignAccounts.startMonth](map/ForeignAccounts.md) (L2897)
58. **L16483** `centralBank.startMonth();` → [CentralBank.startMonth](map/CentralBank.md) (L334)
59. **L16494** `buybackToHouseholds = buybackToHouseholdsUnsettled;`  
   _A BUYBACK BETWEEN THE PRESSES IS DECLARED HERE (0.7.1)._
60. **L16495** `buybackAbroad = buybackAbroadUnsettled;`
61. **L16496** `buybackToHouseholdsUnsettled = buybackAbroadUnsettled = 0;`
62. **L16497** `double redemptionDue = centralBank.getRedemptionDue();` → [CentralBank.getRedemptionDue](map/CentralBank.md) (L893)
63. **L16498** `centralBankLentBack(redemptionDue - centralBank.settleRedemptions());` → [Game.centralBankLentBack](map/Game.md) (L23797), [CentralBank.settleRedemptions](map/CentralBank.md) (L882)
64. **L16501** `settleTheEdge();` → [Game.settleTheEdge](map/Game.md) (L7461)  
   _...and the dollars the vault took at the strong edge of a band or a peg at the last reprice are paid for here, by their payer (XR2)._
65. **L16503** `buyToTheFloor();` → [Game.buyToTheFloor](map/Game.md) (L19613)  
   _...and the floor under the vault (UX22), a standing order off by default: after the edge's dollars, so it buys only what they left short._
66. **L16505** `centralBank.settleGoldRedeemed();` → [CentralBank.settleGoldRedeemed](map/CentralBank.md) (L1073)  
   _...and the D$ the gold the mint paid out at the last reprice took back are retired, M0 down with the gold (FB14)._
67. **L16537** `ForeignAccounts.Regime fxRegime = foreign.getRegime();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1741)  
   _THE AUTOPILOT (0.7.0), before anything is priced: with the rule's hand on the dial, the dial goes where the rule says - DebtManager .advisedPolicyRate() on the year's inflation - and holds where it..._
68. **L16538** `if (fxRegime == ForeignAccounts.Regime.PEG) {   // Canada's gold (R0f) is a peg to the US$ at par, so it is tied here...` → [DebtManager.setPolicyRate](map/DebtManager.md) (L79), [DebtManager.tiedRate](map/DebtManager.md) (L364), [ForeignAccounts.currencyGap](map/ForeignAccounts.md) (L1843), [DebtManager.followDial](map/DebtManager.md) (L211), [DebtManager.currencyTermInDial](map/DebtManager.md) (L228), [DebtManager.isAutopilot](map/DebtManager.md) (L116), [DebtManager.getAim](map/DebtManager.md) (L324), [DebtManager.goldRate](map/DebtManager.md) (L380), [Game.getGoldCover](map/Game.md) (L7370), [DebtManager.currencyRate](map/DebtManager.md) (L353), [Game.theRuleCanHoldTheDial](map/Game.md) (L17960), [DebtManager.ruleMonth](map/DebtManager.md) (L242), [PriceIndex.ruleInflation](map/PriceIndex.md) (L695)
69. **L16559** `strikeTheCurve();` → [Game.strikeTheCurve](map/Game.md) (L17945)  
   _THE CURVE'S EXPECTATIONS, struck once a month after the dial is set (autopilot or not): see strikeTheCurve()._
70. **L16566** `settleTreasury();` → [Game.settleTreasury](map/Game.md) (L23739)  
   _The central bank settles with the treasury: last month's profit remitted, the advances' interest charged, repaid from cash above zero or advanced the shortfall._
71. **L16574** `rollCentralBankAtIssue();` → [Game.rollCentralBankAtIssue](map/Game.md) (L23062)  
   _The central bank's own maturing paper, replaced at issue by its add-on to what the city sold between the presses, par for par (0.7.15, round 2): after the settle, so its money waits for the maturit..._
72. **L16579** `openMarketOperation();` → [Game.openMarketOperation](map/Game.md) (L22444)  
   _The holdings dial (0.7.1): the central bank buys or sells the city's term paper toward its target, after the settle above and before the market is priced._
73. **L16581** `treasuryAhead = true;`  
   _The next press is next month's: its settlement with the treasury is ahead again (pressRoom(); GM1)._
74. **L16600** `payStudentGrants(studentGrantBill());` → [Game.payStudentGrants](map/Game.md) (L23888), [Game.studentGrantBill](map/Game.md) (L19479)  
   _THE STUDENTS' GRANT, PAID IN THE MONTH IT IS CREDITED (0.7.1)._
75. **L16614** `payEiBenefits();` → [Game.payEiBenefits](map/Game.md) (L23915)  
   _...AND EI, THE SAME WAY (0.7.3)._
76. **L16632** `economyManager.setBankTax(bank.chargeTax(bankProfitTaxRate()));` → [EconomyManager.setBankTax](map/EconomyManager.md) (L2064), [Bank.chargeTax](map/Bank.md) (L4815), [Game.bankProfitTaxRate](map/Game.md) (L5774)  
   _THE BANK PAYS ITS PROFIT TAX, on the month that has just finished._
77. **L16636** `getMarkets().startSellerPricedMonth();` → [Game.getMarkets](map/Game.md) (L3734)  
   _FB3 (FW6-C): the seller-priced goods' markets begin their month here, as the traded goods' do in their clearing: their trades and tally grew for the city's whole life._
78. **L16637** `startOfMonthUpdate();` → [Game.startOfMonthUpdate](map/Game.md) (L17337)
79. **L16638** `simulationEngine.simulateMonth(this);` → [SimulationEngine.simulateMonth](map/SimulationEngine.md) (L32)
80. **L16639** `finalUpdateEconomy();` → [Game.finalUpdateEconomy](map/Game.md) (L18037)
81. **L16640** `economyManager.setPreviousGdp(historySave, month);` → [EconomyManager.setPreviousGdp](map/EconomyManager.md) (L2894)
82. **L16641** `priceTheDebtMarket();` → [Game.priceTheDebtMarket](map/Game.md) (L17907)
83. **L16645** `if (settleProbeForTest != null) settleProbeForTest.accept(false);`  
   _The paper sold between the presses settles to its holders: the households first, before the month's coupon (0.7.1)._
84. **L16646** `householdsTakeTheirShare();` → [Game.householdsTakeTheirShare](map/Game.md) (L22210)
85. **L16647** `estateCustody.consolidatePaper();` → [EstateCustody.consolidatePaper](map/EstateCustody.md) (L107)
86. **L16648** `if (settleProbeForTest != null) settleProbeForTest.accept(true);`
87. **L16649** `debtManager.processAllDebts(this);` → [DebtManager.processAllDebts](map/DebtManager.md) (L1761)
88. **L16653** `strikeGovernmentBooks();` → [Game.strikeGovernmentBooks](map/Game.md) (L17982)  
   _The government's books, over the same window as the treasury bridge and after the month's coupon has actually been paid._
89. **L16664** `BusinessDebtManager lender = economyManager.getBusinessDebtManager();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)  
   _THE BANK SETTLES, BEFORE THE AUDIT LOOKS._
90. **L16666** `cityPaperSettled = cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper - worldBoughtPaper;`  
   _The residual buyer (0.7.1): what the households, the businesses and the world did not pay for._
91. **L16667** `bank.lend(lender.getLentThisMonth() + cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper` → [Bank.lend](map/Bank.md) (L3598)
92. **L16671** `bank.takeLoanFees(lender.getFeesThisMonth());` → [Bank.takeLoanFees](map/Bank.md) (L3815)  
   _...and the fee on what it lent the businesses, which they were handed their loans net of (0.7.7): pool to pool, so it cancels._
93. **L16672** `bank.takeRepayment(lender.getRepaidThisMonth() + bankPrincipalRepaidThisMonth);` → [Bank.takeRepayment](map/Bank.md) (L3592)
94. **L16688** `bank.takeDiscount(debtManager.getAccretedForBank() + legacyDiscountDue);` → [Bank.takeDiscount](map/Bank.md) (L3256), [DebtManager.getAccretedForBank](map/DebtManager.md) (L3382)  
   _THE DISCOUNT ACCRETES (0.7.1)._
95. **L16689** `legacyDiscountDue = 0;`
96. **L16692** `centralBank.takeAccretion(debtManager.getAccretedForCentralBank());` → [CentralBank.takeAccretion](map/CentralBank.md) (L835), [DebtManager.getAccretedForCentralBank](map/DebtManager.md) (L3387)  
   _CBAC1: ...and the central bank's, struck beside it: its paper at amortised cost, the premium it paid amortised (a discount accreted) into its profit by the interest method, before closeMonth() stri..._
97. **L16696** `cityDebtRaisedForBank = 0;`  
   _Settled: the bank has paid for the paper, so it owes nothing for it and MoneyAudit's closing pool is its cash._
98. **L16697** `cityDiscountForBank = 0;`
99. **L16699** `double sectorInterestPaid = 0;`
100. **L16700** `for (Sector s : getSectors().all()) sectorInterestPaid += s.statement().interest;` → [Game.getSectors](map/Game.md) (L3729)
101. **L16706** `double issuerCoupons = bondMarket.getCouponsStruck();` → [BondMarket.getCouponsStruck](map/BondMarket.md) (L1229)  
   _The city's coupons and the businesses' interest, kept by who paid them since 0.7.9 - the same cash and income as their sum, to the bit._
102. **L16707** `bank.takeInterest(interestDue, sectorInterestPaid - issuerCoupons);` → [Bank.takeInterest](map/Bank.md) (L3235)
103. **L16708** `bondMarket.recordCouponIssuerCharge(issuerCoupons);` → [BondMarket.recordCouponIssuerCharge](map/BondMarket.md) (L294)
104. **L16709** `double bankCoupon = bondMarket.getCouponsDueToBank();` → [BondMarket.getCouponsDueToBank](map/BondMarket.md) (L1237)
105. **L16710** `bank.takeBondCoupons(bankCoupon);` → [Bank.takeBondCoupons](map/Bank.md) (L703)
106. **L16711** `bondMarket.recordCouponBankPayment(bankCoupon);` → [BondMarket.recordCouponBankPayment](map/BondMarket.md) (L302)
107. **L16713** `refreshBank();` → [Game.refreshBank](map/Game.md) (L6127)
108. **L16714** `lender.projectLoansSettled();`
109. **L16717** `provideForLosses();` → [Game.provideForLosses](map/Game.md) (L6326)  
   _...and what it sets aside against it, now every loan and write-off of the month is on the books (0.7.8)._
110. **L16740** `bank.payRunning(economyManager.getBankPayroll(), bankMaintenanceDue,` → [Bank.payRunning](map/Bank.md) (L3706), [EconomyManager.getBankPayroll](map/EconomyManager.md) (L158), [EconomyManager.bankOperatingCost](map/EconomyManager.md) (L1519), [BuildingManager.countByName](map/BuildingManager.md) (L8672), [EconomyManager.bankOperatingCostPerLaterBranch](map/EconomyManager.md) (L1526)  
   _...and what its branches cost to run, the ones standing now (0.7.19), the charter exempt from the operating cost (revised), with what a later branch carries of it for the branch rule to read._
111. **L16745** `getSectors().businessServices().sellBankUpkeep(bank.getOperatingCost());` → [Game.getSectors](map/Game.md) (L3729), [Bank.getOperatingCost](map/Bank.md) (L3754)  
   _...and its running cost is bought of Business Services, as the city's upkeep is (HL1; buyUpkeep()): the bank paid it out of its own cash above._
112. **L16746** `bankMaintenanceDue = 0;`
113. **L16754** `capitaliseBank(bank.openBranches(buildingManager.countByName("Commercial Bank")));` → [Game.capitaliseBank](map/Game.md) (L5741), [Bank.openBranches](map/Bank.md) (L3173), [BuildingManager.countByName](map/BuildingManager.md) (L8672)  
   _Capital for whatever branches opened this month._
114. **L16799** `double carryRate = bank.carryRate(debtManager.getPolicyRate());` → [Bank.carryRate](map/Bank.md) (L1465), [DebtManager.getPolicyRate](map/DebtManager.md) (L77)  
   _================================================================= AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD._
115. **L16801** `hotMoney.setRiskOff(worldRiskOffLevel());` → [CapitalFlows.setRiskOff](map/CapitalFlows.md) (L719), [Game.worldRiskOffLevel](map/Game.md) (L2749)  
   _The risk-off the world is in (XR4): handed once here, it holds for the hot money's month below as well._
116. **L16802** `double carryMoved = hotMoney.carryTakeMonth(` → [CapitalFlows.carryTakeMonth](map/CapitalFlows.md) (L554), [DebtManager.worldRate](map/DebtManager.md) (L1031), [DebtManager.countryPremium](map/DebtManager.md) (L1357), [Bank.headroom](map/Bank.md) (L6549)
117. **L16808** `if (carryMoved > 0)      bank.lendCarry(carryMoved);` → [Bank.lendCarry](map/Bank.md) (L790)
118. **L16809** `else if (carryMoved < 0) bank.repayCarry(-carryMoved);` → [Bank.repayCarry](map/Bank.md) (L798)
119. **L16810** `bank.takeCarryInterest(hotMoney.carryInterestOn(carryRate));` → [Bank.takeCarryInterest](map/Bank.md) (L815), [CapitalFlows.carryInterestOn](map/CapitalFlows.md) (L620)
120. **L16814** `refreshBank();` → [Game.refreshBank](map/Game.md) (L6127)  
   _The book just moved, so the capacity every line below reads has to be the one that includes it - strain, and what funding costs._
121. **L16824** `bank.setForeignFundingRate(debtManager.localWholesaleRate(Bank.WHOLESALE_TERM_MONTHS));` → [Bank.setForeignFundingRate](map/Bank.md) (L4129), [DebtManager.localWholesaleRate](map/DebtManager.md) (L1379)  
   _WHAT THE WORLD WOULD PAY TO PARK HERE was handed to the bank here as a function until 0.7.7, for the deposit rate's bid for hot money (rule 3, off CapitalFlows.arrivalsAt(), deleted in 0.7.8 with n..._
122. **L16825** `bank.fundToCover(debtManager.getPolicyRate(), centralBank.getWindowDeferred(), centralBank.getAdvancesToBank());` → [Bank.fundToCover](map/Bank.md) (L4149), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [CentralBank.getWindowDeferred](map/CentralBank.md) (L436), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1172)
123. **L16838** `centralBank.payInterestOnReserves(bank.getPlacementIncome());` → [CentralBank.payInterestOnReserves](map/CentralBank.md) (L439), [Bank.getPlacementIncome](map/Bank.md) (L4455)  
   _...AND THE CENTRAL BANK'S END OF IT (0.7.0), off the bank's own two figures so the two cannot disagree: the policy rate on its reserves, paid in money made; the window's interest, paid back and des..._
124. **L16839** `bank.payWindowInterest(centralBank.chargeWindow(bank.getWindowFundingCost()));` → [Bank.payWindowInterest](map/Bank.md) (L3976), [CentralBank.chargeWindow](map/CentralBank.md) (L452), [Bank.getWindowFundingCost](map/Bank.md) (L4047)
125. **L16840** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L413), [Bank.windowFunding](map/Bank.md) (L4004)
126. **L16841** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L4083), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1172)
127. **L16846** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2195)  
   _...and if that left it owing more than it owns, it has failed - and waits for the city, which resolves it now if its setting is automatic (0.7.14; resolveIfAutomatic())._
128. **L16847** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L6464)
129. **L16851** `bank.closeMonth();` → [Bank.closeMonth](map/Bank.md) (L4615)  
   _The month is final, so the figure next month's tax is charged on is final too._
130. **L16855** `centralBank.closeMonth();` → [CentralBank.closeMonth](map/CentralBank.md) (L612)  
   _...and the central bank's: its profit struck, to be remitted at the top of next month, or its loss carried._
131. **L16872** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L17893)  
   _...AND THE PRICE OF MONEY IS FINAL WITH IT._
132. **L16873** `debtManager.updateInterest();` → [DebtManager.updateInterest](map/DebtManager.md) (L3582)
133. **L16883** `householdBalance.creditDepositInterest(bank.getDepositInterestToHouseholds());` → [HouseholdBalance.creditDepositInterest](map/HouseholdBalance.md) (L6483), [Bank.getDepositInterestToHouseholds](map/Bank.md) (L3876)  
   _...AND THE SAVERS ARE PAID._
134. **L16884** `creditSectorDepositInterest(bank.getDepositInterestToSectors());` → [Game.creditSectorDepositInterest](map/Game.md) (L5861), [Bank.getDepositInterestToSectors](map/Bank.md) (L3877)
135. **L16901** `payDividends();` → [Game.payDividends](map/Game.md) (L5925)  
   _...AND THE OWNERS ARE PAID, before the sectors decide where to keep what is left._
136. **L16902** `tradeShares();` → [Game.tradeShares](map/Game.md) (L6005)
137. **L16912** `settleThePreferred();` → [Game.settleThePreferred](map/Game.md) (L6682)  
   _...and the city's preferred (0.7.14): every block at its third anniversary repaid whole at par with its unpaid dividends, from the bank's capital over its target and the rest by an offering of new ..._
138. **L16922** `bondMarket.takeMonth(month, exchange.cityMarketValue(equity));` → [BondMarket.takeMonth](map/BondMarket.md) (L1386), [Exchange.cityMarketValue](map/Exchange.md) (L2035)  
   _...AND THE BONDS TRADE (0.7.12): the month's coupons paid to their holders, last month's orders withdrawn, every bond valued and every participant's orders posted again - after the shares, and befo..._
139. **L16923** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L6258)
140. **L16928** `outward.setPaperBook(debtManager.firmBookRatio(), debtManager.firmBookYield());` → [OutwardInvestment.setPaperBook](map/OutwardInvestment.md) (L455), [DebtManager.firmBookRatio](map/DebtManager.md) (L3323), [DebtManager.firmBookYield](map/DebtManager.md) (L3329)  
   _The businesses' paper at today's curve, struck here as the households' book yield is a few lines below, so paper bought at this month's settle is read at its own yield and not at the short rate it ..._
141. **L16929** `outward.takeMonth(bank.depositRate(), debtManager.worldRate(),` → [OutwardInvestment.takeMonth](map/OutwardInvestment.md) (L248), [Bank.depositRate](map/Bank.md) (L3869), [DebtManager.worldRate](map/DebtManager.md) (L1031), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)
142. **L16933** `householdBalance.investAbroad(bank.depositRate(), debtManager.worldRate(), foreign.getRate());` → [HouseholdBalance.investAbroad](map/HouseholdBalance.md) (L5257), [Bank.depositRate](map/Bank.md) (L3869), [DebtManager.worldRate](map/DebtManager.md) (L1031), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)  
   _...and the households, by the same rule, with what the owners were just paid._
143. **L16934** `estateCustody.payForeignCoupon(debtManager.worldRate(), foreign.getRate());` → [EstateCustody.payForeignCoupon](map/EstateCustody.md) (L111), [DebtManager.worldRate](map/DebtManager.md) (L1031), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)
144. **L16937** `householdBalance.sellPaperForSpread(debtManager.householdBookYield(), bank.depositRate());` → [HouseholdBalance.sellPaperForSpread](map/HouseholdBalance.md) (L5598), [DebtManager.householdBookYield](map/DebtManager.md) (L3352), [Bank.depositRate](map/Bank.md) (L3869)  
   _...and the city's paper, when the spread that brought them in has gone (0.7.1): home to the bank's desk, a little a month._
145. **L16955** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2195)  
   _...AND IF WHAT LANDED AFTER THE CLOSE BROKE IT, IT HAS FAILED THIS MONTH (0.7.8)._
146. **L16956** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L6464)
147. **L16991** `double hotBefore = hotMoney.getStock();` → [CapitalFlows.getStock](map/CapitalFlows.md) (L646)  
   _================================================================= AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD._
148. **L16992** `hotMoney.setMonth(month);` → [CapitalFlows.setMonth](map/CapitalFlows.md) (L779)
149. **L16995** `hotMoney.setDoubt(foreign.getDoubtShare());` → [CapitalFlows.setDoubt](map/CapitalFlows.md) (L663), [ForeignAccounts.getDoubtShare](map/ForeignAccounts.md) (L1855)  
   _The hot money takes the break chance of itself home under a peg (XR2): the share the last reprice left, 0 under every other regime._
150. **L16996** `hotMoney.takeMonth(` → [CapitalFlows.takeMonth](map/CapitalFlows.md) (L380), [Bank.depositRate](map/Bank.md) (L3869), [DebtManager.getRate](map/DebtManager.md) (L1591), [DebtManager.worldRate](map/DebtManager.md) (L1031), [DebtManager.countryPremium](map/DebtManager.md) (L1357), [EconomyManager.getMonthGdpOverYear](map/EconomyManager.md) (L2888), [ForeignAccounts.getReserves](map/ForeignAccounts.md) (L2837), [Game.yearlyDepreciation](map/Game.md) (L19929), [Bank.isInsolvent](map/Bank.md) (L2103), [DebtManager.getMonthsSinceForeignDefault](map/DebtManager.md) (L1529)
151. **L17018** `double hotMoved = hotMoney.getStock() - hotBefore;` → [CapitalFlows.getStock](map/CapitalFlows.md) (L646)  
   _THE MONEY MOVES FOR REAL, and now it moves where the audit can see it._
152. **L17019** `if (hotMoved > 0)      bank.receiveHotMoney(hotMoved);` → [Bank.receiveHotMoney](map/Bank.md) (L1979)
153. **L17020** `else if (hotMoved < 0) bank.returnHotMoney(-hotMoved);` → [Bank.returnHotMoney](map/Bank.md) (L1993)
154. **L17021** `bank.setForeignDeposits(hotMoney.getStock());` → [Bank.setForeignDeposits](map/Bank.md) (L1967), [CapitalFlows.getStock](map/CapitalFlows.md) (L646)
155. **L17023** `worldPaperLeavesWithTheMoney(hotBefore);` → [Game.worldPaperLeavesWithTheMoney](map/Game.md) (L22181)  
   _...and the city's paper the world holds leaves with it (CD2, slice 5): sold to the bank's desk, inside the window._
156. **L17027** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L413), [Bank.windowFunding](map/Bank.md) (L4004)  
   _CBK3: trading and hot withdrawals follow the first settle._
157. **L17028** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L4083), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1172)
158. **L17033** `bank.strikePayoutStance();` → [Bank.strikePayoutStance](map/Bank.md) (L5518)  
   _BKH1: THE BANK'S CLOSE IS READ FOR ITS CAPITAL PLAN, and its offer follows it: after the late losses, the resolution and the hot money, whose deposits raise the minimum while they leave the equity ..._
159. **L17034** `considerPreferredOffer();` → [Game.considerPreferredOffer](map/Game.md) (L6572)
160. **L17036** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L831)
161. **L17037** `keepHandOn(lastMoneyAudit);` → [Game.keepHandOn](map/Game.md) (L23624)
162. **L17038** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L486)
163. **L17047** `foreign.takeMonth(lastMoneyAudit, economyManager.getMonthGdpOverYear());` → [ForeignAccounts.takeMonth](map/ForeignAccounts.md) (L2679), [EconomyManager.getMonthGdpOverYear](map/EconomyManager.md) (L2888)  
   _...AND THE SAME MONTH, READ AS A BALANCE OF PAYMENTS._
164. **L17079** `foreign.setParity(priceIndex.getParityLevel(), world.getPriceLevel(),` → [ForeignAccounts.setParity](map/ForeignAccounts.md) (L246), [PriceIndex.getParityLevel](map/PriceIndex.md) (L623), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315), [PriceIndex.inflation](map/PriceIndex.md) (L666), [WorldEconomy.realisedInflation](map/WorldEconomy.md) (L362)  
   _THE CAPPED LEVEL, not the index (XR1, star 2: "Basket, rent capped")._
165. **L17098** `foreign.setRealRateDifferential(realRateDifferential());` → [ForeignAccounts.setRealRateDifferential](map/ForeignAccounts.md) (L375), [Game.realRateDifferential](map/Game.md) (L15362)  
   _...AND WHAT THE CITY IS PAYING TO BORROW, AGAINST THE WORLD - IN REAL TERMS (0.7.2)._
166. **L17104** `handTheWorldToTheD();` → [Game.handTheWorldToTheD](map/Game.md) (L2870)  
   _The rate follows parity's trend, the real gap's level, the balance, the cover, the market and the interventions felt (ForeignAccounts, THE FLOAT), and since XR2 the regime holds it where it says (T..._
167. **L17105** `double rateBeforeReprice = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)
168. **L17106** `boolean onGoldBeforeReprice = foreign.getRegime() == ForeignAccounts.Regime.GOLD \|\| foreign.isCanadaGold();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1741), [ForeignAccounts.isCanadaGold](map/ForeignAccounts.md) (L1551)
169. **L17107** `foreign.setMoneyBase(centralBank.m0(), centralBank.goldRetirable());   // M0 is the gold cover's base, handed right b...` → [ForeignAccounts.setMoneyBase](map/ForeignAccounts.md) (L1638), [CentralBank.m0](map/CentralBank.md) (L1189), [CentralBank.goldRetirable](map/CentralBank.md) (L1199)
170. **L17108** `foreign.repriceCurrency();` → [ForeignAccounts.repriceCurrency](map/ForeignAccounts.md) (L930)  
   _M0 is the gold cover's base, handed right before the reprice (GD3), and what a sale can retire of it (FB14)_
171. **L17116** `if (foreign.brokeThisMonth()) {` → [ForeignAccounts.brokeThisMonth](map/ForeignAccounts.md) (L1857), [Expectations.pegBroke](map/Expectations.md) (L354), [GameLog.note](map/GameLog.md) (L206), [ForeignAccounts.getLastBreakCause](map/ForeignAccounts.md) (L1862), [Game.getCurrency](map/Game.md) (L3466), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276), [DebtManager.dropGoldAim](map/DebtManager.md) (L386)  
   _...AND A PEG THAT BROKE (XR2, star 4): credibility takes its dent, and the log says so - by the vault or by doubt, and where the D$ landed._
172. **L17125** `noteTheWorldMoneys(rateBeforeReprice);` → [Game.noteTheWorldMoneys](map/Game.md) (L2878)  
   _...AND THE WORLD'S NEWS (WN4): money that ran to safety abroad, a world peg that broke._
173. **L17136** `if (foreign.getRegime() == ForeignAccounts.Regime.GOLD) centralBank.goldPaidOut(foreign.getDefenceLocal());` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1741), [CentralBank.goldPaidOut](map/CentralBank.md) (L1064), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L886)  
   _...and what the vault's dollars fetched, if the reprice defended the currency: the central bank's equity line, booked here, after the audit, because no pool moves on it - a capital transaction agai..._
174. **L17137** `else centralBank.dollarsSold(foreign.getDefenceLocal());` → [CentralBank.dollarsSold](map/CentralBank.md) (L1007), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L886)
175. **L17155** `economyManager.getNationalAccounts().setDebtExchangeGain(debtManager.revalueForeign(foreign.getRate()));` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [DebtManager.revalueForeign](map/DebtManager.md) (L1115), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)  
   _CD7: the same press books the exchange gain (loss) on the dollar paper - each piece's carrying value in dollars times the move from the rate it was last valued at - on the month the strike already ..._
176. **L17156** `foreign.takeForeignDebt(debtManager.getForeignPrincipalUsd(), foreign.getRate());` → [ForeignAccounts.takeForeignDebt](map/ForeignAccounts.md) (L2783), [DebtManager.getForeignPrincipalUsd](map/DebtManager.md) (L1136), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)
177. **L17163** `foreign.revalueVault();` → [ForeignAccounts.revalueVault](map/ForeignAccounts.md) (L3238)  
   _...AND THE VAULT IS WORTH WHAT IT IS WORTH, the same line in the same place (2026-09-21): the vault is kept in dollars, so the reprice just moved its local value, and this books the move as a reval..._
178. **L17164** `debtManager.setTrade(foreign.monthlyExports(), foreign.importCover());` → [DebtManager.setTrade](map/DebtManager.md) (L1265), [ForeignAccounts.monthlyExports](map/ForeignAccounts.md) (L2655), [ForeignAccounts.importCover](map/ForeignAccounts.md) (L2636)
179. **L17165** `debtManager.ageForeignStanding();` → [DebtManager.ageForeignStanding](map/DebtManager.md) (L1522)
180. **L17166** `checkForeignSolvency();` → [Game.checkForeignSolvency](map/Game.md) (L15336)
181. **L17179** `priceIndex.takeMonth(indexPrices(), indexSpends(), indexFees(), indexFeeSpends(), month);` → [PriceIndex.takeMonth](map/PriceIndex.md) (L263), [Game.indexPrices](map/Game.md) (L19682), [Game.indexSpends](map/Game.md) (L19719), [Game.indexFees](map/Game.md) (L19740), [Game.indexFeeSpends](map/Game.md) (L19756)  
   _...AND WHAT THE MONTH COST A FAMILY._
182. **L17191** `double target = debtManager.getInflationTarget();` → [DebtManager.getInflationTarget](map/DebtManager.md) (L433)  
   _The lean is measured against what holding the target takes - the Standard rule's advice and the neutral rate - at any strictness (0.7.52, DebtManager's HOW STRICT); at Standard they are the rule's ..._
183. **L17195** `centralBank.turnFinancing();` → [CentralBank.turnFinancing](map/CentralBank.md) (L1277)  
   _...and what the central bank has lent the treasury at auction lately, against the year's GDP the strip shows (CBK2; financedShareOfGdp(), GDV2): trust lost and a premium on what people expect, pric..._
184. **L17196** `expectations.financed(financedShareOfGdp());` → [Expectations.financed](map/Expectations.md) (L311), [Game.financedShareOfGdp](map/Game.md) (L3043)
185. **L17197** `expectations.takeMonth(priceIndex, target, debtManager.getPolicyRate(),` → [Expectations.takeMonth](map/Expectations.md) (L199), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [DebtManager.neutralRate](map/DebtManager.md) (L707), [DebtManager.holdingPath](map/DebtManager.md) (L655), [PriceIndex.hasRate](map/PriceIndex.md) (L674), [PriceIndex.ruleInflation](map/PriceIndex.md) (L695)
186. **L17200** `handOnExpectations();` → [Game.handOnExpectations](map/Game.md) (L19819)  
   _at what the rule reads, the core (ASH2), on its path (ASH2-H)_
187. **L17206** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L413), [Bank.windowFunding](map/Bank.md) (L4004)  
   _WM2: foreign repricing (and the index/rule it hands on) can lower the window's collateral after the settle the currency's audit read._
188. **L17207** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L831)
189. **L17208** `keepHandOn(lastMoneyAudit);` → [Game.keepHandOn](map/Game.md) (L23624)
190. **L17209** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L486)
191. **L17212** `ownersWipedAbroadThisMonth = 0;`  
   _Declared by BOTH strikes (0.7.14): retain the month's valuation until the final audit has read it, including a resolution before a press._
192. **L17215** `rateHistory[month % 12] = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)  
   _A year of the rate, so next year can tell a drift from a run._
193. **L17216** `if (rateHistoryFilled < 12) rateHistoryFilled++;`
194. **L17218** `economyManager.getNationalAccounts().setInvestmentTaxes(householdBalance.getCapitalGainsTax(), householdBalance.getDi...` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalGainsTax](map/HouseholdBalance.md) (L540), [HouseholdBalance.getDividendTax](map/HouseholdBalance.md) (L541)
195. **L17219** `strikeHomeLines();` → [Game.strikeHomeLines](map/Game.md) (L23352)
196. **L17221** `economyManager.getNationalAccounts().setFeesUnpaid(feesUnpaidToCity);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)  
   _HL2 (REV-HL2): ...and the city's own charges no household could pay, written off on the budget's line._
197. **L17222** `economyManager.getNationalAccounts().setCapitalTaxClaims(householdBalance.getCapitalTaxAssessed(),` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalTaxAssessed](map/HouseholdBalance.md) (L544), [HouseholdBalance.getCapitalTaxOutstanding](map/HouseholdBalance.md) (L549), [HouseholdBalance.getCapitalTaxWrittenOff](map/HouseholdBalance.md) (L545), [HouseholdBalance.getCapitalTaxConsolidated](map/HouseholdBalance.md) (L546)
198. **L17224** `economyManager.getNationalAccounts().setEstateCustody(estateCustody);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)
199. **L17225** `takeTreasuryMonth();` → [Game.takeTreasuryMonth](map/Game.md) (L23360)
200. **L17226** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [HouseholdBalance.closeTaxMonth](map/HouseholdBalance.md) (L461)
201. **L17226** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [EstateCustody.closeMonth](map/EstateCustody.md) (L43)
202. **L17228** `dataSave.setCash(cash);` → [DataSave.setCash](map/DataSave.md) (L1148)
203. **L17262** `postAuditDrift = 0;`  
   _================================================================= NOTHING AFTER THE AUDIT MAY MOVE A POOL._
204. **L17263** `if (lastMoneyAudit != null && lastMoneyAudit.poolsAtClose != null) {` → [MoneyAudit.pools](map/MoneyAudit.md) (L640)
205. **L17283** `publishDebtMarket();` → [Game.publishDebtMarket](map/Game.md) (L17917)  
   _The month is closed: price its last cash, advances and debt after FX revaluation._
206. **L17284** `printEndOfTurn();` → [Game.printEndOfTurn](map/Game.md) (L23664)
207. **L17286** `deferBorrowingCosts();` → [Game.deferBorrowingCosts](map/Game.md) (L4526)  
   _What each business's borrowing cost it up front this month, deferred to be expensed (0.7.102, A16)._
208. **L17288** `tallyThePartners();` → [Game.tallyThePartners](map/Game.md) (L2427)  
   _The month's trade split to the world's nations (WN3; THE WORLD MARKET), after its last draw: before the history and the autosave._
209. **L17289** `if (historyRecordProbeForTest != null) historyRecordProbeForTest.accept(0);`
210. **L17290** `volatilityHistoryPending = false;`
211. **L17291** `recordMonth();` → [Game.recordMonth](map/Game.md) (L20323)
212. **L17292** `if (historyRecordProbeForTest != null) historyRecordProbeForTest.accept(2);`
213. **L17294** `monthRun = true;`  
   _A month has run since the city was founded or loaded: its flows are this month's (0.7.102)._
214. **L17296** `reconcileMap();` → [Game.reconcileMap](map/Game.md) (L3442)  
   _The city map takes the month's buildings (0.7.60): THE CITY MAP._
215. **L17302** `getMarkets().closeMonth();` → [Game.getMarkets](map/Game.md) (L3734)  
   _The month's draws were shown with its fills; a draw from here on is the next month's (FW5, 2026-10-25)._
216. **L17323** `reportSaves();` → [Game.reportSaves](map/Game.md) (L20538)  
   _THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52)._
217. **L17324** `SaveWriter.Job autosaved = null;`
218. **L17325** `if (monthsSinceAutosave >= AUTOSAVE_MONTHS) {` → [Game.autosaveJob](map/Game.md) (L20439)
219. **L17334** `recordForReplay(autosaved);` → [Game.recordForReplay](map/Game.md) (L21395)  
   _A recorded city keeps this whole month, beside the autosave (TR1; THE RECORDING), from the autosave's fill when it made one (TR2)._

## Game.startOfMonthUpdate() - Game.java lines 17337-17680 (344 lines)

1. **L17389** `ensureWorldMarket();` → [Game.ensureWorldMarket](map/Game.md) (L2337)  
   _THE RATE TIMES THE WORLD'S OWN PRICE LEVEL._
2. **L17390** `world.advanceMonth(month);` → [WorldEconomy.advanceMonth](map/WorldEconomy.md) (L270)
3. **L17391** `economyManager.strikeExchangeRate(foreign.getRate(), world.getPriceLevel());` → [EconomyManager.strikeExchangeRate](map/EconomyManager.md) (L408), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315)
4. **L17393** `strikeTheWorldMarket();` → [Game.strikeTheWorldMarket](map/Game.md) (L2390)  
   _...AND THE WORLD'S BAND BEHIND IT (WN3): the January solve when the year has turned, then every good's floor and ceiling from last month's trade; before any market clears._
5. **L17395** `double gold = goldUsdPerOunce(WorldMoneys.monthIndex(month));` → [Game.goldUsdPerOunce](map/Game.md) (L2723), [WorldMoneys.monthIndex](map/WorldMoneys.md) (L274)  
   _Bullion's nominal US$ path and spot exchange already include the dollar's price path (GD4)._
6. **L17396** `if (Double.isFinite(gold) && gold > 0) {` → [EconomyManager.getMarkets](map/EconomyManager.md) (L51), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)
7. **L17417** `strikeTheFloor();` → [Game.strikeTheFloor](map/Game.md) (L20194)  
   _The floor's tie to the average wage (WG1) is struck once a month from last month's wages, before repriceLabour() walks them._
8. **L17437** `landManager.updateMarket(populationManager.getPopulation());` → [LandManager.updateMarket](map/LandManager.md) (L780), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _what the next parcel costs, are both inputs to everything below._
9. **L17439** `economyManager.setLandPricePerSqFt(landManager.getPricePerSqFt());` → [EconomyManager.setLandPricePerSqFt](map/EconomyManager.md) (L436), [LandManager.getPricePerSqFt](map/LandManager.md) (L658)
10. **L17440** `pushLandByRelief();` → [Game.pushLandByRelief](map/Game.md) (L13106)
11. **L17450** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L17893)  
   _THE BANK PRICES THE MONEY, BEFORE ANYTHING IS PRICED OFF IT._
12. **L17455** `economyManager.getBusinessDebtManager().setLendingOpen(` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.getBranches](map/Bank.md) (L6187), [Bank.isInsolvent](map/Bank.md) (L2103)  
   _A failed bank lends nothing._
13. **L17468** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L6258)  
   _...its bonds and its book's concentration re-read first (0.7.12), so the rule and the prices below read the book as it stands._
14. **L17469** `double growth = bank.lendingGrowthLimit();` → [Bank.lendingGrowthLimit](map/Bank.md) (L5823)
15. **L17470** `boolean keepGoingOnly = bank.lendsOnlyToKeepBorrowersGoing();` → [Bank.lendsOnlyToKeepBorrowersGoing](map/Bank.md) (L5857)
16. **L17475** `economyManager.getBusinessDebtManager().setCapitalRule(growth, keepGoingOnly, bank.leverageBinds());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.leverageBinds](map/Bank.md) (L5415)  
   _...the insured mortgages with the rest while the leverage ratio binds (0.7.11, round 2): then a mortgage uses the capital the bank is short of like any loan (BusinessDebtManager, THE LANDLORDS' MOR..._
17. **L17476** `economyManager.getBusinessDebtManager().setProjectBudget(bank);` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
18. **L17477** `householdBalance.setCapitalRule(growth, keepGoingOnly);` → [HouseholdBalance.setCapitalRule](map/HouseholdBalance.md) (L1090)
19. **L17484** `economyManager.getBusinessDebtManager().setConcentrationCharges(concentrationCharges());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Game.concentrationCharges](map/Game.md) (L6309)  
   _...and every business's spread sits on the bank's prime (0.7.7; the city's rate until then), on the dial as it stands this month - and the landlords' insured mortgages are written and renewed at th..._
20. **L17485** `economyManager.updateBusinessCredit(bank.prime(debtManager.getPolicyRate()),` → [EconomyManager.updateBusinessCredit](map/EconomyManager.md) (L828), [Bank.prime](map/Bank.md) (L1326), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [Bank.insuredMortgageRate](map/Bank.md) (L1347)
21. **L17489** `bondMarket.strikeCoupons();` → [BondMarket.strikeCoupons](map/BondMarket.md) (L1180)  
   _...and the bonds' coupons struck on the same face the interest bills just were, by who holds each now (0.7.12)._
22. **L17494** `economyManager.chargePropertyTax();` → [EconomyManager.chargePropertyTax](map/EconomyManager.md) (L1008)  
   _Property tax with the interest bill, and for the same reason: both are owed before the month's statements run, so what each sector banks is already net of them._
23. **L17498** `chargeBuildingMaintenance();` → [Game.chargeBuildingMaintenance](map/Game.md) (L10454)  
   _The repair bill on the housing stock, before EITHER statement runs - it is an expense on one of them and revenue on the other._
24. **L17503** `buyPowerFuel();` → [Game.buyPowerFuel](map/Game.md) (L7562)  
   _The fuel the utility burned last month, bought from the market before the strike banks its sellers' ledgers (PW1; buyPowerFuel()), and here, just before the haul and not after it: the plants' fuel ..._
25. **L17507** `chargeFreight();` → [Game.chargeFreight](map/Game.md) (L10403)  
   _...and the freight bill on the month's trade, for exactly the same reason: an expense on eleven sets of books and revenue on a twelfth._
26. **L17510** `outward.payCoupons(debtManager.worldRate(), foreign.getRate(), economyManager);` → [OutwardInvestment.payCoupons](map/OutwardInvestment.md) (L218), [DebtManager.worldRate](map/DebtManager.md) (L1031), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1276)  
   _...and the coupon on the dollars its businesses hold abroad, struck as a line of their profit and kept abroad: the profit tax and the dividend see it, the till pays them (HD1, 2026-10-29; HD2, 2026..._
27. **L17524** `ham.citybuildersim.sectors.Construction construction = getSectors().construction();` → [Game.getSectors](map/Game.md) (L3729)  
   _THE MONTH'S BUILDING WORK, AS THE STATEMENT WILL CARRY IT._
28. **L17525** `double constructionWorkDone = construction.getRecognisedThisMonth();`
29. **L17527** `if (construction.getFittingThisMonth() != 0) constructionWorkDone += construction.getFittingThisMonth();`  
   _...and the equipment the builders were paid to fit to standing buildings since the last strike banked its ledger (R1b): capital too, on the builders' side, once._
30. **L17536** `economyManager.strikeSectors();` → [EconomyManager.strikeSectors](map/EconomyManager.md) (L1547)  
   _EVERY SECTOR'S STATEMENT, STRUCK AND BANKED, and the month's VAT settled from the same figures between the two halves._
31. **L17538** `getMarkets().rowDrawsBeforeStrike(getSectors());` → [Game.getMarkets](map/Game.md) (L3734), [Game.getSectors](map/Game.md) (L3729)  
   _...the month's draws before the strike - the railway's diesel, its trucks', bitumen ordered between the presses - back on their sellers' rows the strike just cleared (FW5, 2026-10-25)._
32. **L17540** `settleReserve();` → [Game.settleReserve](map/Game.md) (L7594)  
   _...and the strategic reserve's month, beside the businesses it traded with (0.7.85)._
33. **L17542** `settlePublicLicences();` → [Game.settlePublicLicences](map/Game.md) (L7611)  
   _...and the licences the city's own patented works accrued last month (R2c-P), paid abroad in the same strike._
34. **L17546** `for (Sector s : getSectors().all()) {` → [Game.getSectors](map/Game.md) (L3729)  
   _...and the sales tax a business claimed back on the buildings it bought reached its till at the bank (Sector.bank()) as cash back on them, so the month's building spending is net of it (0.7.19)._
35. **L17552** `economyManager.setCityCrude(reserve.getTonnes(), reserve.getSettledImports(), reserve.getSettledExports());` → [EconomyManager.setCityCrude](map/EconomyManager.md) (L97), [StrategicReserve.getTonnes](map/StrategicReserve.md) (L81), [StrategicReserve.getSettledImports](map/StrategicReserve.md) (L101), [StrategicReserve.getSettledExports](map/StrategicReserve.md) (L102)  
   _The reserve's crude among the goods held, and what it bought and shipped among the trade (0.7.85)._
36. **L17554** `economyManager.setUtilityImports(servicesManager.getUtilitiesHandler().getFuelImported() + servicesManager.getUtiliti...` → [EconomyManager.setUtilityImports](map/EconomyManager.md) (L106), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _...and the coal the utility bought from the world and the upkeep it paid abroad (PW1; buyPowerFuel())._
37. **L17556** `economyManager.updateNationalAccounts(` → [EconomyManager.updateNationalAccounts](map/EconomyManager.md) (L2504), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383), [Healthcare.getGrossCost](map/Healthcare.md) (L761), [Crime.getGrossCost](map/Crime.md) (L469), [Education.getGrossCost](map/Education.md) (L1023), [EconomyManager.getResearchBill](map/EconomyManager.md) (L2377), [EconomyManager.getTransitBill](map/EconomyManager.md) (L2418), [EconomyManager.getCityMaintenanceBill](map/EconomyManager.md) (L1501), [LandManager.getLandSalesThisMonth](map/LandManager.md) (L660), [LandManager.getLandPurchasesThisMonth](map/LandManager.md) (L662), [EconomyManager.getTotalPropertyTax](map/EconomyManager.md) (L1019)  
   _...and the plants' outside haulage, paid abroad (REV-PFR1 P2)_
38. **L17620** `monthlyMaterialImports = 0;`  
   _THE CAPITAL AND LAND ACCUMULATORS ARE NOT CLEARED HERE ANY MORE._
39. **L17621** `monthlyMaterialImportBill = 0;`
40. **L17626** `updateHouseholdAccounts();` → [Game.updateHouseholdAccounts](map/Game.md) (L4926)  
   _The households' month - and with it the bank's account fees and (0.7.19) its customers, the fees over the fee, which the branch rule in runPrivateInvestment() below reads._
41. **L17628** `economyManager.bookHomesPower(householdBalance.getLastPowerBilled());` → [EconomyManager.bookHomesPower](map/EconomyManager.md) (L2834), [HouseholdBalance.getLastPowerBilled](map/HouseholdBalance.md) (L6081)  
   _PW8 (REV-PW8 P1-3): ...and the homes' power it billed into the month's C: the accounts were struck above, before the settlement._
42. **L17636** `motoring.month(this);` → [Motoring.month](map/Motoring.md) (L342)  
   _...AND THEY SPEND SOME OF IT ON A CAR._
43. **L17643** `getSectors().realEstate().homeMarket().month(this);` → [Game.getSectors](map/Game.md) (L3729)  
   _...AND THE HOMES CHANGE HANDS (HO1): what the month's estates, leavers and defaulters must sell, what Real Estate lists, who buys with what savings and a loan, and the charges struck for the next s..._
44. **L17650** `bank.packages().month(this);` → [Bank.packages](map/Bank.md) (L735)  
   _...AND THE BANK PASSES ON WHAT ITS BUYERS ARE OWED, AND SELLS THE MONTH'S NEW LOANS (LP1): the packages' interest, principal and losses, and the loans' shares of the market's pool, read off the loa..._
45. **L17658** `luxuryCounter.shop(this);` → [LuxuryCounter.shop](map/LuxuryCounter.md) (L121)  
   _...AND THEY SPEND THE REST OF IT ON SOMETHING THEY DO NOT NEED._
46. **L17667** `luxuryCounter.dine(this);` → [LuxuryCounter.dine](map/LuxuryCounter.md) (L72)  
   _...AND THE KITCHENS, right after, because they are the same kind of purchase out of the same surplus._
47. **L17671** `economyManager.settleBusinessCredit(month);` → [EconomyManager.settleBusinessCredit](map/EconomyManager.md) (L1778)  
   _Then advance the loans, take back matured principal, and lend to whichever sector the month left short._
48. **L17677** `runPrivateInvestment();` → [Game.runPrivateInvestment](map/Game.md) (L4580)  
   _Businesses get their turn: shrink first - where the bank's branches past what this month's fees cover at last month's cost close (0.7.19, runRetirement()) - then look at demand, forecast it forward..._
49. **L17679** `printStartOfMonth();` → [Game.printStartOfMonth](map/Game.md) (L17681)

## SimulationEngine.simulateMonth() - SimulationEngine.java lines 32-167 (136 lines)

1. **L33** `game.moneyHearsTheMonth();` → [Game.moneyHearsTheMonth](map/Game.md) (L1492)
2. **L68** `int siteOutput = game.workTheFittings();` → [Game.workTheFittings](map/Game.md) (L2079)  
   _...less the fittings the crews work first (R1b; Game.workTheFittings()): after the repairs, before the sites, struck here once and used for the advance and for the work the sector is paid for below._
3. **L73** `game.investorsHandAbroad();` → [Game.investorsHandAbroad](map/Game.md) (L10238)  
   _The foreign contractor's month beside the city's own (FC1; FC2): the queue at home past the threshold handed to him, and his month on his book - see Game, THE FOREIGN CREWS._
4. **L74** `Game.ForeignOffer foreign = game.foreignCrewsOffer();` → [Game.foreignCrewsOffer](map/Game.md) (L10174)
5. **L78** `game.getBusinessInvestment().beforeSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L4489)  
   _His points are in the month the sites take, and not on a rushed site's overtime (FC1b): his crews are not the city's._
6. **L79** `java.util.List<BuildingManager.Completion> opened = buildingManager.advanceConstruction(siteOutput + foreign.points()...` → [BuildingManager.advanceConstruction](map/BuildingManager.md) (L5958)
7. **L80** `game.getBusinessInvestment().afterSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L4489)
8. **L81** `game.recordCompletions(opened);` → [Game.recordCompletions](map/Game.md) (L19163)
9. **L84** `game.fitWhatFinished(opened);` → [Game.fitWhatFinished](map/Game.md) (L1688)  
   _...and what the buildings that opened come with (R1b): in a city founded the 1900 way, only the equipment that pays for a new building; nothing in a city founded the default way, where every buildi..._
10. **L100** `game.getRecipes().apply(game);   // the ways the buildings run, at the counts the month leaves (R1c): first, the stea...` → [Game.getRecipes](map/Game.md) (L1562)  
   _...AND THE 1900 FORMS AT REST (R1b; R1's stranger's review, 2026-11-05): the shares the counts set, said again now that the month has changed the counts' weights._
11. **L101** `game.getEquipmentForms().apply(game);` → [Game.getEquipmentForms](map/Game.md) (L1568)  
   _the ways the buildings run, at the counts the month leaves (R1c): first, the steam form below weighs each building by its electricity_
12. **L109** `game.drawSiteMaterials(buildingManager.takeMaterialsDue());` → [Game.drawSiteMaterials](map/Game.md) (L11789), [BuildingManager.takeMaterialsDue](map/BuildingManager.md) (L6092)  
   _...and the material that work drew on, bought now, and the work itself recognised on the same figure the sites advanced by._
13. **L113** `double overtime = buildingManager.getOvertimePoints();` → [BuildingManager.getOvertimePoints](map/BuildingManager.md) (L6256)  
   _The site output the crews had: what the sites were left after the repairs, and - on the city's rushed sites (0.7.22) - the hours they worked over it, or the hours a tired crew lost._
14. **L114** `double ownMonth = overtime == 0 ? siteOutput : siteOutput + overtime;`
15. **L116** `game.settleForeignCrews(foreign, buildingManager.getPointsBuilt() - Math.max(0, ownMonth));` → [Game.settleForeignCrews](map/Game.md) (L10197), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6108)  
   _...and the contractor is paid for what the sites took past the city's own month (FC1)._
16. **L118** `game.settleCrewsOnSites();` → [Game.settleCrewsOnSites](map/Game.md) (L10380)  
   _...and the crews on the sites handed them (FC2b), billed as FC1's are; their points are not in getPointsBuilt()._
17. **L119** `game.recogniseSiteWork(buildingManager.takeRevenueDue(), buildingManager.getPointsBuilt(),` → [Game.recogniseSiteWork](map/Game.md) (L11897), [BuildingManager.takeRevenueDue](map/BuildingManager.md) (L8608), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6108)
18. **L125** `game.settleSiteContracts(buildingManager.takeContractsDue());` → [Game.settleSiteContracts](map/Game.md) (L11837), [BuildingManager.takeContractsDue](map/BuildingManager.md) (L8617)  
   _...and each owner pays the material its work drew at the price it was drawn at, less what its quote allowed (0.7.19): the escalation clause, settled on the same month's work._
19. **L130** `game.settleConstructionControl(buildingManager.takeControlEvents());` → [Game.settleConstructionControl](map/Game.md) (L12581), [BuildingManager.takeControlEvents](map/BuildingManager.md) (L6249)  
   _...and what the player's hand on the queue left (0.7.22): the overtime on the city's rushed sites paid and paid out as wages, a cancelled order's refund, and a finished demolition's material and gr..._
20. **L139** `servicesManager.updateInfrastructure();` → [ServicesManager.updateInfrastructure](map/ServicesManager.md) (L278)  
   _Roads, before anything reads them._
21. **L146** `updatePopulation(game);` → [SimulationEngine.updatePopulation](map/SimulationEngine.md) (L169)  
   _Recount the posts and refresh the wage arrays._
22. **L162** `game.advanceDemographics();` → [Game.advanceDemographics](map/Game.md) (L18382)  
   _THE POPULATION STEP._
23. **L164** `updateEconomy(game);` → [SimulationEngine.updateEconomy](map/SimulationEngine.md) (L183)
24. **L165** `updateServices(game);` → [SimulationEngine.updateServices](map/SimulationEngine.md) (L256)
25. **L166** `game.publishDebtMarketBetweenPresses();` → [Game.publishDebtMarketBetweenPresses](map/Game.md) (L17923)

## SimulationEngine.updatePopulation() - SimulationEngine.java lines 169-181 (13 lines)

1. **L174** `game.strikeBuildersCrews();` → [Game.strikeBuildersCrews](map/Game.md) (L10045)  
   _The builders strike their crews before the posts are counted (0.7.17): the work ahead says how many of their posts they offer, and the labour market fills what is offered._
2. **L175** `game.updatePopulation();` → [Game.updatePopulation](map/Game.md) (L18232)
3. **L176** `populationManager.updateJobs(game.getJobs());` → [PopulationManager.updateJobs](map/PopulationManager.md) (L124), [Game.getJobs](map/Game.md) (L18245)
4. **L179** `game.repriceLabour();` → [Game.repriceLabour](map/Game.md) (L20228)  
   _Between these two on purpose: the market prices against this month's posts, and the wage bill below multiplies by the price it sets._
5. **L180** `populationManager.UpdateTotalWagePerType();` → [PopulationManager.UpdateTotalWagePerType](map/PopulationManager.md) (L376)

## Game.advanceDemographics() - Game.java lines 18382-18986 (605 lines)

> Ages the city, moves people in and out, and rebuilds the households.

1. **L18387** `migration.recordWages(populationManager.getStaffedWagePerTier(),` → [Migration.recordWages](map/Migration.md) (L705), [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280), [PriceIndex.getIndex](map/PriceIndex.md) (L593)  
   _In REAL terms - see Migration.recordWages()._
2. **L18401** `double[] fill = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1243)  
   _WHAT THE HEALTH SERVICE COULD ACTUALLY DO THIS MONTH, measured before anybody ages, is born, dies or moves._
3. **L18402** `double childcareCoverage = careCoverage(CareType.CHILDCARE, fill);` → [Game.careCoverage](map/Game.md) (L19045)
4. **L18403** `double seniorCoverage    = careCoverage(CareType.SENIOR, fill);` → [Game.careCoverage](map/Game.md) (L19045)
5. **L18404** `double generalCoverage   = careCoverage(CareType.GENERAL, fill);` → [Game.careCoverage](map/Game.md) (L19045)
6. **L18405** `double generalCapacity   =` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9766)
7. **L18407** `double servedThisMonth   = cohorts.total();` → [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
8. **L18421** `double[] affordable = new double[CareType.values().length];`  
   _...AND WHAT THE PRICE AT THE DOOR TAKES OFF IT (2026-09-19)._
9. **L18422** `double[] eligible = new double[affordable.length];`
10. **L18423** `java.util.Arrays.fill(affordable, 1);`
11. **L18424** `for (CareType care : CareType.values()) {` → [Game.careAffordability](map/Game.md) (L19064)
12. **L18427** `childcareCoverage *= affordable[CareType.CHILDCARE.ordinal()];`
13. **L18428** `seniorCoverage    *= affordable[CareType.SENIOR.ordinal()];`
14. **L18429** `generalCoverage   *= affordable[CareType.GENERAL.ordinal()];`
15. **L18432** `healthcare.noteCoverage(childcareCoverage, generalCoverage, seniorCoverage);` → [Healthcare.noteCoverage](map/Healthcare.md) (L671)  
   _...and the service keeps the three, so a screen shows the coverage the month read rather than one it worked out from the beds._
16. **L18444** `MedicalRows medicalRows = medicalRows();` → [Game.medicalRows](map/Game.md) (L1905)  
   _...AND THE MEDICINE THE CITY KNOWS (R2f, research-design Q17)._
17. **L18445** `sickness.setMedicine(medicalRows, month, generalCoverage);` → [Sickness.setMedicine](map/Sickness.md) (L241)
18. **L18448** `double[] served = new double[CareType.values().length];`  
   _What the beds could do; the service takes the priced-out off it._
19. **L18449** `for (CareType care : CareType.values()) {` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9766)
20. **L18463** `generalCapacity = served[CareType.GENERAL.ordinal()]`  
   _...AND WHAT THE SICK RATE READS IS THE PEOPLE TREATED, not the beds built: the people the beds could take, less the ones the fee turned away, over the people._
21. **L18476** `double[] mortalityFactors = Healthcare.mortalityFactors(` → [Healthcare.mortalityFactors](map/Healthcare.md) (L406)  
   _BOTH ENDS OF A LIFE, and now the beginning of one too._
22. **L18487** `double[] unhousedByBand = families.unhousedPeopleByBand();` → [FamilyModel.unhousedPeopleByBand](map/FamilyModel.md) (L346)  
   _THE UNHOUSED AND THE ORPHANS DIE SOONER (2026-09-11)._
23. **L18488** `unhousedByBand[AgeBand.ADULT.ordinal()] += unemployment.getUnhoused();` → [Unemployment.getUnhoused](map/Unemployment.md) (L152)
24. **L18489** `double[] orphansByBand = new double[AgeBand.values().length];`
25. **L18490** `double[] inBand = new double[AgeBand.values().length];`
26. **L18491** `for (AgeBand b : AgeBand.values()) {` → [FamilyModel.getOrphans](map/FamilyModel.md) (L262), [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
27. **L18495** `double[] careFactors = mortalityFactors;`
28. **L18496** `mortalityFactors = Unemployment.blendMortality(mortalityFactors,` → [Unemployment.blendMortality](map/Unemployment.md) (L490), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
29. **L18508** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [CausesOfDeath.baseFactor](map/CausesOfDeath.md) (L1121)  
   _...AND TODAY'S CAUSES' HISTORY (MED2)._
30. **L18521** `if (!sickness.isSeeded()) {` → [Sickness.isSeeded](map/Sickness.md) (L416), [Sickness.seed](map/Sickness.md) (L342), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _...AND THE PEOPLE WHO STAYED SICK (2026-09-11)._
31. **L18525** `double[] illness = sickness.deathRates();` → [Sickness.deathRates](map/Sickness.md) (L276)
32. **L18532** `double[] violence = new double[AgeBand.values().length];`  
   _...AND THE PEOPLE VIOLENCE KILLED (2026-09-11)._
33. **L18533** `double adultsBefore = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
34. **L18534** `violence[AgeBand.ADULT.ordinal()] = adultsBefore > 0` → [Crime.getKilled](map/Crime.md) (L430)
35. **L18560** `double[] kidneyUnserved = causesOfDeath.isHeldOff() ? null` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [KidneyPool.month](map/KidneyPool.md) (L318)  
   _...AND WHAT THEY DIE OF (R0b)._
36. **L18562** `double[][] causeRates = causesOfDeath.rates(month, inBand, mortalityFactors,` → [CausesOfDeath.rates](map/CausesOfDeath.md) (L1409), [Game.getWaterRatio](map/Game.md) (L3720), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6430), [Health.getOutbreakSeverity](map/Health.md) (L364), [PopulationCohorts.getLastBirths](map/PopulationCohorts.md) (L134)
37. **L18565** `double[] causeTotals = CausesOfDeath.bandTotals(causeRates);` → [CausesOfDeath.bandTotals](map/CausesOfDeath.md) (L898)
38. **L18568** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L1384), [CausesOfDeath.keptFactor](map/CausesOfDeath.md) (L854)  
   _...held off for a harness fixture (R0b call 7): no cause, and the swing whole._
39. **L18573** `cohorts.advanceMonth(mortalityFactors, illness, violence, causeTotals,` → [PopulationCohorts.advanceMonth](map/PopulationCohorts.md) (L242), [Healthcare.birthFactor](map/Healthcare.md) (L425)
40. **L18576** `causesOfDeath.book(month, causeRates, cohorts.getCauseDeaths(),` → [CausesOfDeath.book](map/CausesOfDeath.md) (L1512), [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154), [CausesOfDeath.baseDeaths](map/CausesOfDeath.md) (L1312)  
   _MED2: the base's dead named too, by the shares the factor was struck at._
41. **L18578** `sickness.setLastDeaths(cohorts.getIllnessDeaths());` → [Sickness.setLastDeaths](map/Sickness.md) (L448), [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
42. **L18582** `double[] dyingByBand = new double[AgeBand.values().length];`  
   _Who among them were orphans, and who had no home - for the running totals on the graphs._
43. **L18583** `for (AgeBand b : AgeBand.values()) dyingByBand[b.ordinal()] = cohorts.getDying(b);` → [PopulationCohorts.getDying](map/PopulationCohorts.md) (L143)
44. **L18584** `double[] spreadDead = cohorts.getIllnessDeaths();` → [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
45. **L18585** `double[] killedDead = cohorts.getKilled();` → [PopulationCohorts.getKilled](map/PopulationCohorts.md) (L145)
46. **L18586** `double[] causedDead = cohorts.getCauseDeaths();` → [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154)
47. **L18587** `for (int b = 0; b < spreadDead.length; b++) spreadDead[b] += killedDead[b] + causedDead[b];`
48. **L18588** `double[] outsideDead = Unemployment.attributeDeaths(careFactors,` → [Unemployment.attributeDeaths](map/Unemployment.md) (L526), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
49. **L18591** `lastOrphanDeaths = outsideDead[0];`
50. **L18592** `lastUnhousedDeaths = outsideDead[1];`
51. **L18602** `double leftBroke = unemployment.takeEvicted();` → [Unemployment.takeEvicted](map/Unemployment.md) (L218)  
   _...AND THE EVICTED WHO GIVE UP ON THE CITY LEAVE._
52. **L18603** `cohorts.leave(AgeBand.ADULT, leftBroke);` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522)
53. **L18604** `double[] withThem = families.childrenOfAlone(leftBroke);` → [FamilyModel.childrenOfAlone](map/FamilyModel.md) (L671)
54. **L18605** `for (AgeBand band : AgeBand.values()) {` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522)
55. **L18610** `lastAdultMortality = AgeBand.monthlyFromAnnual(` → [AgeBand.monthlyFromAnnual](map/AgeBand.md) (L172)  
   _Kept for the skills step below: the graduates die at the rate the adults do, and that rate depends on the clinics._
56. **L18624** `double adultsAlreadyHere = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)  
   _Who works this month: the adults who were already living here, read off before migration moves anybody._
57. **L18631** `HouseholdBalance.BankruptcyDepartures discharged = householdBalance.prepareBankruptcyDepartures(cohorts);` → [HouseholdBalance.prepareBankruptcyDepartures](map/HouseholdBalance.md) (L6135)  
   _The families the bank discharged last month are leaving._
58. **L18632** `migration.setBankruptcyDepartures(discharged.people());` → [Migration.setBankruptcyDepartures](map/Migration.md) (L1052)
59. **L18642** `double askedBurden = getSectors().realEstate().housingMarket().askedBurden(this, households.getDisposableIncome());` → [Game.getSectors](map/Game.md) (L3729), [HouseholdAccounts.getDisposableIncome](map/HouseholdAccounts.md) (L521)  
   _...and what a flat costs here, which is a PULL rather than a push and so is set in the same place for a different reason._
60. **L18643** `migration.setRentBurden(Double.isFinite(askedBurden) ? askedBurden : households.getRentBurden());` → [Migration.setRentBurden](map/Migration.md) (L325), [HouseholdAccounts.getRentBurden](map/HouseholdAccounts.md) (L577)
61. **L18647** `migration.setCrimeVsCanada(crime.getRateVsCanada());` → [Migration.setCrimeVsCanada](map/Migration.md) (L368), [Crime.getRateVsCanada](map/Crime.md) (L453)  
   _...and what last month's crime says about living here._
62. **L18652** `migration.setDoors(buildingManager.homesBySize());` → [Migration.setDoors](map/Migration.md) (L932), [BuildingManager.homesBySize](map/BuildingManager.md) (L9186)  
   _...and the doors standing today, which the room the placement has left is asked against (0.7.17): arrivals are bounded by it._
63. **L18653** `getSectors().realEstate().housingMarket().prepareMigration(this);` → [Game.getSectors](map/Game.md) (L3729)
64. **L18657** `migration.setYearMix(foundedUnfitted() ? ArrivalMix.at(month) : null);` → [Migration.setYearMix](map/Migration.md) (L1277), [Game.foundedUnfitted](map/Game.md) (L1578), [ArrivalMix.at](map/ArrivalMix.md) (L145)  
   _...and, in a city founded the 1900 way, what the world's movers hold this year (R0d; ArrivalMix): the skills the month's arrivals are drawn from._
65. **L18659** `double netMigration = migration.monthlyNet(` → [Migration.monthlyNet](map/Migration.md) (L945), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137), [Game.getHouseholdCapacity](map/Game.md) (L18236), [BuildingManager.getTotalHomes](map/BuildingManager.md) (L9175), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)
66. **L18673** `discharged = householdBalance.limitBankruptcyDepartures(discharged, migration.getLastBankruptcyDepartures());` → [HouseholdBalance.limitBankruptcyDepartures](map/HouseholdBalance.md) (L6165), [Migration.getLastBankruptcyDepartures](map/Migration.md) (L1056)
67. **L18674** `cohorts.migrate(netMigration, discharged);` → [PopulationCohorts.migrate](map/PopulationCohorts.md) (L463)
68. **L18676** `kidneyPool.follow(cohorts, discharged.ages());` → [KidneyPool.follow](map/KidneyPool.md) (L360)  
   _MED5: kidney failure's pool ages and leaves with the cohorts once their month is whole, so a save keeps it moved_
69. **L18678** `population = populationManager.applyPopulation(` → [PopulationManager.applyPopulation](map/PopulationManager.md) (L119), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
70. **L18690** `applyMigrationSkills();` → [Game.applyMigrationSkills](map/Game.md) (L20262)  
   _AND THE SKILLS MOVE WITH THE PEOPLE._
71. **L18692** `double[] jobsByTier = new double[PayTier.values().length];`
72. **L18693** `double[] fillRate = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1243)
73. **L18694** `long[] posts = populationManager.getJobs();` → [PopulationManager.getJobs](map/PopulationManager.md) (L1308)
74. **L18696** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
75. **L18708** `double[] postsByTier = new double[PayTier.values().length];`  
   _WHO IS OUT OF WORK, AND WHO THEY WERE._
76. **L18709** `double[] wageByTier = new double[PayTier.values().length];`
77. **L18710** `double[] staffedWage = populationManager.getStaffedWagePerTier();` → [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280)
78. **L18711** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
79. **L18714** `for (int t = 0; t < wageByTier.length; t++) {`
80. **L18730** `double officers = buildingManager.getStaffedSafetyCapacity(SafetyType.POLICE, fill);` → [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9846)  
   _CRIME, AND WHO GOES TO PRISON FOR IT (2026-09-11)._
81. **L18731** `double[] offenderWeight = new double[householdBalance.cellCount()];` → [HouseholdBalance.cellCount](map/HouseholdBalance.md) (L1488)
82. **L18732** `Crime.Causes causes = offending.causes(this, Crime.coverageOf(officers, cohorts.total()), offenderWeight);` → [Offending.causes](map/Offending.md) (L54), [Crime.coverageOf](map/Crime.md) (L245), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
83. **L18733** `crime.advanceMonth(causes, cohorts.total(), officers,` → [Crime.advanceMonth](map/Crime.md) (L287), [PopulationCohorts.total](map/PopulationCohorts.md) (L193), [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9846), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Game.unskilledWage](map/Game.md) (L19453)
84. **L18741** `unemployment.imprison(crime.getPressure() > 0` → [Unemployment.imprison](map/Unemployment.md) (L244), [Crime.getPressure](map/Crime.md) (L385), [Crime.getAdmitted](map/Crime.md) (L442)  
   _Who went in: out of the pool by the pool's share of the pressure, group by group; the rest leave the families, by the labour market's own identity, when the supply shrinks by them below._
85. **L18743** `populationManager.setImprisoned(crime.prisoners());` → [PopulationManager.setImprisoned](map/PopulationManager.md) (L926), [Crime.prisoners](map/Crime.md) (L370)
86. **L18745** `double ownerAdults = ownerAdultsWanted();` → [Game.ownerAdultsWanted](map/Game.md) (L18998)  
   _The owner families take no job (BO1): two adults a company with a family, at most a share of the adults (BO1-S)._
87. **L18746** `populationManager.setOwners(ownerAdults);` → [PopulationManager.setOwners](map/PopulationManager.md) (L931)
88. **L18747** `offending.steal(this, offenderWeight);` → [Offending.steal](map/Offending.md) (L140)
89. **L18749** `double outOfWork = populationManager.getUnemployed();` → [PopulationManager.getUnemployed](map/PopulationManager.md) (L1281)
90. **L18750** `double studying = populationManager.getStudyingTotal();` → [PopulationManager.getStudyingTotal](map/PopulationManager.md) (L937)
91. **L18751** `unemployment.setRetiringShare(cohorts.promotedShare(AgeBand.ADULT));   // HS2` → [Unemployment.setRetiringShare](map/Unemployment.md) (L290), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161)
92. **L18752** `unemployment.advanceMonth(outOfWork, jobsByTier, postsByTier, wageByTier,` → [Unemployment.advanceMonth](map/Unemployment.md) (L306), [Game.unskilledWage](map/Game.md) (L19453), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _HS2_
93. **L18756** `unemployment.noteArrivals(migration.getLastArrivals() * cohorts.share(AgeBand.ADULT));` → [Unemployment.noteArrivals](map/Unemployment.md) (L285), [Migration.getLastArrivals](map/Migration.md) (L594), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)  
   _The month's adult arrivals look for work next month._
94. **L18768** `double housedOutOfWork = Math.max(0, Math.min(outOfWork, unemployment.getHoused()));` → [Unemployment.getHoused](map/Unemployment.md) (L155)  
   _...and the owner families: two adults a company with a family, outside the families too (BO1), the same adults as above._
95. **L18769** `families.rebuild(cohorts, jobsByTier, crime.prisoners(), outOfWork - housedOutOfWork + studying, ownerAdults,` → [FamilyModel.rebuild](map/FamilyModel.md) (L478), [Crime.prisoners](map/Crime.md) (L370)
96. **L18771** `families.setSeekers(unemployment.getHoused(), studying);` → [FamilyModel.setSeekers](map/FamilyModel.md) (L277), [Unemployment.getHoused](map/Unemployment.md) (L155)
97. **L18775** `householdBalance.setGraduates(education.getFinished());` → [HouseholdBalance.setGraduates](map/HouseholdBalance.md) (L5936), [Education.getFinished](map/Education.md) (L1082)  
   _The student body above is last month's education step, and so are the ones who finished: they leave it with their loans at this month's census._
98. **L18778** `householdBalance.setFlows(cohorts);` → [HouseholdBalance.setFlows](map/HouseholdBalance.md) (L2905)  
   _...and the month's flows, the pyramid's own (HS1): who retired, died and left carries their money at this month's census, before the pool._
99. **L18782** `families.beginTypedHousing(buildingManager.homesBySize());` → [FamilyModel.beginTypedHousing](map/FamilyModel.md) (L2243), [BuildingManager.homesBySize](map/BuildingManager.md) (L9186)  
   _One quote and clearing: suitable affordable moves first, then explicit emergency crowding and actually placed sharing groups (RES3)._
100. **L18783** `businessInvestment.setFamilies(families);` → [BusinessInvestment.setFamilies](map/BusinessInvestment.md) (L1757)
101. **L18784** `businessInvestment.setBank(bank);` → [BusinessInvestment.setBank](map/BusinessInvestment.md) (L1762)
102. **L18785** `clearTypedHousing();` → [Game.clearTypedHousing](map/Game.md) (L19361)
103. **L18823** `healthcare.setFeeScale(economyManager.getTaxPolicy().getHealthFeeScale());` → [Healthcare.setFeeScale](map/Healthcare.md) (L161), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's fee scale (2026-09-19), and with the share of each kind of care's people who could pay - see Healthcare.advanceMonth()._
104. **L18824** `healthcare.advanceMonth(` → [Healthcare.advanceMonth](map/Healthcare.md) (L483), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9932), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L10021), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54), [PopulationCohorts.getLastDeaths](map/PopulationCohorts.md) (L135), [Game.burialShare](map/Game.md) (L19134), [BuildingManager.getCareCapacity](map/BuildingManager.md) (L9729), [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9766)
105. **L18834** `economyManager.setHealthcare(healthcare.getGrossCost(), healthcare.getFees());` → [EconomyManager.setHealthcare](map/EconomyManager.md) (L2339), [Healthcare.getGrossCost](map/Healthcare.md) (L761), [Healthcare.getFees](map/Healthcare.md) (L763)
106. **L18849** `tellTheSchoolsTheirPrices(economyManager.getTaxPolicy());` → [Game.tellTheSchoolsTheirPrices](map/Game.md) (L4988), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's tuition scale (2026-09-21), told here as the clinic's scale is above, so the fees this step charges are this month's - kind by kind since 0.7.6, each school at its own price._
107. **L18850** `education.advanceMonth(` → [Education.advanceMonth](map/Education.md) (L560), [BuildingManager.getStaffedEducationPlaces](map/BuildingManager.md) (L9809), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9932), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L10021), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Migration.getLastDepartures](map/Migration.md) (L601)
108. **L18869** `for (EducationType kind : EducationType.values()) {` → [Education.setCostOf](map/Education.md) (L1057), [BuildingManager.getSchoolPayroll](map/BuildingManager.md) (L9983), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getSchoolUpkeep](map/BuildingManager.md) (L9996)  
   _...AND WHAT EACH KIND OF SCHOOL COST (0.7.6), for the Schools page's row per kind: the same payroll and upkeep the total above was struck from, narrowed to the buildings teaching each course, at th..._
109. **L18876** `populationManager.applyBandFlow(education.getGraduates());` → [PopulationManager.applyBandFlow](map/PopulationManager.md) (L1157), [Education.getGraduates](map/Education.md) (L923)
110. **L18879** `if (foundedUnfitted()) populationManager.apprentice(cohorts.getPromoted(AgeBand.TEEN), ArrivalMix.tradeShareAt(getMon...` → [Game.foundedUnfitted](map/Game.md) (L1578), [PopulationManager.apprentice](map/PopulationManager.md) (L1191), [PopulationCohorts.getPromoted](map/PopulationCohorts.md) (L137), [ArrivalMix.tradeShareAt](map/ArrivalMix.md) (L170), [Game.getMonth](map/Game.md) (L1482), [Education.getNewDiplomas](map/Education.md) (L942)  
   _...and in a city founded the 1900 way the young who came of age learn the year's trade at work (R1g; PopulationManager, THE APPRENTICES)._
111. **L18880** `populationManager.addLicences(education.getLicences());` → [PopulationManager.addLicences](map/PopulationManager.md) (L1083), [Education.getLicences](map/Education.md) (L939)
112. **L18883** `populationManager.setStudying(education.getStudying());` → [PopulationManager.setStudying](map/PopulationManager.md) (L936), [Education.getStudying](map/Education.md) (L762)  
   _And whoever is in a lecture theatre is out of the labour supply until they come out of it - see PopulationManager.workforceByBand()._
113. **L18886** `populationManager.trimLicencesToBand();` → [PopulationManager.trimLicencesToBand](map/PopulationManager.md) (L1125)  
   _A licence holder is a graduate first, and the graduate count has just moved._
114. **L18888** `economyManager.setEducation(education.getGrossCost(), education.getFees());` → [EconomyManager.setEducation](map/EconomyManager.md) (L2348), [Education.getGrossCost](map/Education.md) (L1023), [Education.getFees](map/Education.md) (L1031)
115. **L18897** `settleResearchBill(fill);` → [Game.settleResearchBill](map/Game.md) (L1843)  
   _...AND THE RESEARCH (R3): beside the schools because their staff are its faculty and its room, at the same wages and fill they were paid at._
116. **L18898** `workTheResearch(fill);` → [Game.workTheResearch](map/Game.md) (L1865)
117. **L18904** `crime.setCosts(` → [Crime.setCosts](map/Crime.md) (L362), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9932), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L10021)  
   _6c._
118. **L18908** `economyManager.setSafety(crime.getGrossCost());` → [EconomyManager.setSafety](map/EconomyManager.md) (L2361), [Crime.getGrossCost](map/Crime.md) (L469)
119. **L18941** `getInfrastructureManager().setCommute(householdBalance.captiveShare(),` → [Game.getInfrastructureManager](map/Game.md) (L3739), [HouseholdBalance.captiveShare](map/HouseholdBalance.md) (L4085), [Motoring.journeyFuel](map/Motoring.md) (L264)  
   _...AT THE PUMP SINCE 0.7.83 (batch O6): the forecourts' price on the sign, and the drivers' litres bought from them (sectors.Retail, THE FORECOURTS)._
120. **L18943** `servicesManager.updateTransitFare(economyManager.getTaxPolicy().getTransitFare());` → [ServicesManager.updateTransitFare](map/ServicesManager.md) (L334), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)
121. **L18944** `motoring.drawFuel(this, getInfrastructureManager().getDrivers() * TaxPolicy.JOURNEYS_A_MONTH);` → [Motoring.drawFuel](map/Motoring.md) (L289), [Game.getInfrastructureManager](map/Game.md) (L3739)
122. **L18949** `if (homeFuel.isOn() \|\| homeFuel.hasSale()) homeFuel.strike(this, homeFuelHomes());` → [HomeFuel.isOn](map/HomeFuel.md) (L79), [HomeFuel.hasSale](map/HomeFuel.md) (L82), [HomeFuel.strike](map/HomeFuel.md) (L99), [Game.homeFuelHomes](map/Game.md) (L5638)  
   _...and the homes' lamp oil and coal (R0c, the home form; HomeFuel): the homes that light with a lamp and heat with a stove ask Retail for their month's JET and THERMAL_COAL, drawn and sold at the p..._
123. **L18953** `economyManager.setTransit(` → [EconomyManager.setTransit](map/EconomyManager.md) (L2414), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9932), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L10021), [Game.portsBill](map/Game.md) (L10425), [Game.getInfrastructureManager](map/Game.md) (L3739), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _...AND THE PORTS' REPAIRS (0.7.86, batch O9; the dockers left it in FR3 for Freight's payroll): a terminal's upkeep added to the bill, nothing with no terminal (star O9-2)._
124. **L18961** `economyManager.setTransitUpkeep(buildingManager.getUpkeepByCategory(BuildingType.INFRASTRUCTURE) + portsBill());` → [EconomyManager.setTransitUpkeep](map/EconomyManager.md) (L2424), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L10021), [Game.portsBill](map/Game.md) (L10425)  
   _...and the upkeep part of that bill, which the treasury pays Business Services (HL1; buyUpkeep()), the rest being the crews' wages._
125. **L18967** `health.advanceMonth(generalCapacity, servedThisMonth, month,` → [Health.advanceMonth](map/Health.md) (L181), [Healthcare.getUnburied](map/Healthcare.md) (L788), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6430), [Game.unhousedShareOfCity](map/Game.md) (L19027), [Crime.getInjuredShare](map/Crime.md) (L433)  
   _7._
126. **L18984** `sickness.advanceMonth(health.getSickRate(), health.getSickRateWithoutInfluenza(),` → [Sickness.advanceMonth](map/Sickness.md) (L292), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _8._

## SimulationEngine.updateEconomy() - SimulationEngine.java lines 183-254 (72 lines)

1. **L186** `economyManager.setTotalJobs(populationManager.getTotalJobs());` → [EconomyManager.setTotalJobs](map/EconomyManager.md) (L82), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137)  
   _TBE_
2. **L187** `economyManager.setPopulation(populationManager.getPopulation());` → [EconomyManager.setPopulation](map/EconomyManager.md) (L83), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)
3. **L188** `economyManager.setHouseholds(buildingManager.getTotalHouseCapacity());` → [EconomyManager.setHouseholds](map/EconomyManager.md) (L84), [BuildingManager.getTotalHouseCapacity](map/BuildingManager.md) (L9214)
4. **L189** `economyManager.setOccupiedHomes(game.getFamilies().homesNeeded());` → [EconomyManager.setOccupiedHomes](map/EconomyManager.md) (L606), [Game.getFamilies](map/Game.md) (L18341)
5. **L195** `economyManager.setHouseholdCount(game.getFamilies().countedHouseholds());` → [EconomyManager.setHouseholdCount](map/EconomyManager.md) (L603), [Game.getFamilies](map/Game.md) (L18341)  
   _The two inputs to the rent price, which is a market now._
6. **L198** `economyManager.setHousingSeekers(game.getFamilies().studioSeekers(),` → [EconomyManager.setHousingSeekers](map/EconomyManager.md) (L607), [Game.getFamilies](map/Game.md) (L18341)  
   _...and the same count split into the two segments the rent market now prices separately._
7. **L202** `economyManager.setMarginalHousingCost(game.marginalHousingCost());` → [EconomyManager.setMarginalHousingCost](map/EconomyManager.md) (L604), [Game.marginalHousingCost](map/Game.md) (L24503)
8. **L204** `economyManager.setSeniors(game.getCohorts().get(AgeBand.SENIOR)` → [EconomyManager.setSeniors](map/EconomyManager.md) (L2449), [Game.getCohorts](map/Game.md) (L18340)
9. **L210** `economyManager.updateJobFillRate(populationManager.getJobFillRate());` → [EconomyManager.updateJobFillRate](map/EconomyManager.md) (L128), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1243)  
   _The fill first: every sector's payroll is discounted by it, so it has to be current before the wages are set._
10. **L211** `economyManager.updateWages(` → [EconomyManager.updateWages](map/EconomyManager.md) (L140), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getJobArrayByName](map/BuildingManager.md) (L10109)
11. **L214** `economyManager.setTotalWage(populationManager.getTotalWage());` → [EconomyManager.setTotalWage](map/EconomyManager.md) (L86), [PopulationManager.getTotalWage](map/PopulationManager.md) (L206)
12. **L221** `economyManager.setWageDetail(populationManager.getStaffedWagePerType());` → [EconomyManager.setWageDetail](map/EconomyManager.md) (L109), [PopulationManager.getStaffedWagePerType](map/PopulationManager.md) (L254)  
   _The split behind that total._
13. **L224** `UtilitiesHandler utility = servicesManager.getUtilitiesHandler();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L383)  
   _The struck book (PW1): this month's ratio, the prices its bills strike at when the statements are struck at the top of next month, and the fuel the utility buys then._
14. **L225** `utility.strikePower();`
15. **L226** `economyManager.setPowerPrices(utility.getPricePerWatt(), utility.getIndustryPricePerWatt(), utility.getWorksPricePerW...` → [EconomyManager.setPowerPrices](map/EconomyManager.md) (L190)
16. **L228** `economyManager.setPowerSeason(utility.getPowerSeason());` → [EconomyManager.setPowerSeason](map/EconomyManager.md) (L198)  
   _...and its season, the kWh a kW drawn is billed on (PW1-R)._
17. **L230** `economyManager.setPricePerWaterUnit(utility.getPricePerWaterUnit(), utility.getMeanPricePerWaterUnit());` → [EconomyManager.setPricePerWaterUnit](map/EconomyManager.md) (L203)  
   _...and the water's, its tariff and the works' power the same book struck (PW1-W): the sectors billed at the season, the planners at the mean (PW1-R)._
18. **L231** `economyManager.setEnergyRatio(servicesManager.getEnergyRatio());` → [EconomyManager.setEnergyRatio](map/EconomyManager.md) (L213), [ServicesManager.getEnergyRatio](map/ServicesManager.md) (L391)
19. **L232** `economyManager.setWaterRatio(servicesManager.getWaterRatio());` → [EconomyManager.setWaterRatio](map/EconomyManager.md) (L214), [ServicesManager.getWaterRatio](map/ServicesManager.md) (L395)
20. **L247** `economyManager.setRoadRatio(game.getInfrastructureManager(), buildingManager);` → [EconomyManager.setRoadRatio](map/EconomyManager.md) (L216), [Game.getInfrastructureManager](map/Game.md) (L3739)  
   _THE ROAD, PER SECTOR, AND IT HAS TO BE THE SAME CALL AS ON THE LOAD PATH._
21. **L250** `economyManager.setHealthRatio(game.getHealth().getWorkRatio());` → [EconomyManager.setHealthRatio](map/EconomyManager.md) (L244), [Game.getHealth](map/Game.md) (L18357)  
   _The fourth ratio._
22. **L251** `economyManager.updateEcon();` → [EconomyManager.updateEcon](map/EconomyManager.md) (L2025)

## SimulationEngine.updateServices() - SimulationEngine.java lines 256-263 (8 lines)

1. **L257** `servicesManager.updateServiceWages(populationManager.getWagesPerType());` → [ServicesManager.updateServiceWages](map/ServicesManager.md) (L357), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238)
2. **L258** `servicesManager.updateJobFillRate(populationManager.getJobFillRate());` → [ServicesManager.updateJobFillRate](map/ServicesManager.md) (L375), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1243)
3. **L261** `servicesManager.setPopulation(populationManager.getPopulation());` → [ServicesManager.setPopulation](map/ServicesManager.md) (L452), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _must precede updateServices(): the residents' draw is part of the water demand the ratio is computed against_
4. **L262** `servicesManager.updateServices();` → [ServicesManager.updateServices](map/ServicesManager.md) (L143)

## Game.run() - Game.java lines 800-815 (16 lines)

1. **L801** `boolean starting = !initialized;`
2. **L802** `if (starting) {` → [Game.layTheLadder](map/Game.md) (L1648), [Game.basketHearsTheYear](map/Game.md) (L19854)
3. **L806** `initialize();` → [Game.initialize](map/Game.md) (L817)
4. **L807** `foundingBank();` → [Game.foundingBank](map/Game.md) (L964)
5. **L808** `foundingYard();` → [Game.foundingYard](map/Game.md) (L1050)
6. **L809** `if (starting && founding.isUnfitted()) unfitTheFounding();` → [Founding.isUnfitted](map/Founding.md) (L489), [Game.unfitTheFounding](map/Game.md) (L1587)
7. **L810** `if (starting) {` → [Game.foundOnGold](map/Game.md) (L1612), [Game.foundInLocalMoney](map/Game.md) (L27358), [Game.publishDebtMarket](map/Game.md) (L17917)

