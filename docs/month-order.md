# The order the month runs in

Generated 2026-12-04 by `ham.citybuildersim.tools.MonthOrder` - the top-level statements of each method below, in order, with the comment above each and where each call goes. Do not edit; regenerate with `Regenerate maps.bat`.

`Game.nextMonth()` is what the clock and the button call; it does the bookkeeping either side of `SimulationEngine.simulateMonth()`, which is the spine. Read the two together. A statement shown as `if (...) {` or `for (...) {` is a whole block; open the source at that line for its body.

## Game.nextMonth() - Game.java lines 14700-15729 (1030 lines)

1. **L14708** `autoSalesThisMonth.clear();`  
   _AUTOMATIC BUILDING FIRST (0.7.73; AutoBuilder), when the player has it on: between the presses, where the player's own Build lands, on the city the last press left and at the prices it was quoted -..._
2. **L14709** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(false);`
3. **L14710** `autoBuilder.pass(this);` → [AutoBuilder.pass](map/AutoBuilder.md) (L1309)
4. **L14711** `if (autoBuildProbeForTest != null) autoBuildProbeForTest.accept(true);`
5. **L14720** `expectations.strikeLevel();` → [Expectations.strikeLevel](map/Expectations.md) (L175)  
   _THE MONTH'S MONEY CONSTANTS, struck before anything in it is priced (0.7.42, THE ANCHOR): at the expected price level the last month ended on, so the month lives at one level from here to the next ..._
6. **L14721** `restrikeMoneyConstants();` → [Game.restrikeMoneyConstants](map/Game.md) (L18030)
7. **L14733** `fundYearEnd();` → [Game.fundYearEnd](map/Game.md) (L6118)  
   _WHAT FALLS DUE IS ROLLED FIRST (0.7.13), before the calendar turns - in the gap between two presses, where a player's own issue lands, so it settles to its buyers and crosses the audit window exact..._
8. **L14734** `rollMaturities();` → [Game.rollMaturities](map/Game.md) (L14473)
9. **L14736** `updateConstructionCost();` → [Game.updateConstructionCost](map/Game.md) (L16566)
10. **L14745** `month++;`  
   _A TREASURY BELOW ZERO USED TO BORROW HERE, before the month began: an emergency note for the gap, six months, sold to the bank._
11. **L14746** `monthsSinceAutosave++;`
12. **L14753** `policyHearsTheMonth();` → [Game.policyHearsTheMonth](map/Game.md) (L1194)  
   _THE CITY HEARS THE MONTH FIRST (R0): the dollar its gold years, the households the pension, the buildings their recipes and forms, before anything in this month is taxed or paid (every Policy lever..._
13. **L14755** `basketHearsTheYear();` → [Game.basketHearsTheYear](map/Game.md) (L18091)  
   _...and the homes' lamp and stove shares of the year (R0e), in a city founded the 1900 way, before this month's fuel is struck (6d)._
14. **L14761** `closeDemolished();` → [Game.closeDemolished](map/Game.md) (L10955)  
   _The buildings the player ordered demolished between the presses close now, as the month after the order starts - the first it is in force for - before anything in it reads the city (0.7.22; THE PLA..._
15. **L14767** `strikeResearchPosts();` → [Game.strikeResearchPosts](map/Game.md) (L1477)  
   _THE RESEARCH POSTS ARE STRUCK NEXT (R3), AFTER THE DEMOLITIONS (R3b): what the month's grants buy within the schools' room, at the wages the labour market has now._
16. **L14771** `servicesManager.getUtilitiesHandler().strikeWiresShare();` → [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374)  
   _...and the grid units' posts beside them (ASH1, REV-ASH1 1): the share of the wires' carry they are offered at for the month, struck from the last dispatch before the posts are counted and held to ..._
17. **L14774** `bank.setMonth(month);` → [Bank.setMonth](map/Bank.md) (L2560)  
   _The bank's clock, for its preferred's anniversaries, and the fund's month (0.7.14)._
18. **L14775** `fund.startMonth();` → [TreasuryFund.startMonth](map/TreasuryFund.md) (L749)
19. **L14778** `equity.startMonth();` → [Equity.startMonth](map/Equity.md) (L420)  
   _The register's month: nothing offered, nothing paid, until it is._
20. **L14779** `exchange.startMonth(month);` → [Exchange.startMonth](map/Exchange.md) (L535)
21. **L14780** `bondMarket.startMonth();` → [BondMarket.startMonth](map/BondMarket.md) (L1279)
22. **L14781** `economyManager.clearEquityFlows();` → [EconomyManager.clearEquityFlows](map/EconomyManager.md) (L1890)
23. **L14799** `treasuryOpening = treasuryRecorded ? treasuryClosing : cash;`  
   _THE WINDOW IS PRESS TO PRESS, not tick to tick._
24. **L14827** `cityDebtRaisedForBank = cityDebtRaisedThisMonth;`  
   _=================================================================== THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21)_
25. **L14828** `cityDiscountForBank = cityDiscountThisMonth;`
26. **L14829** `cityDebtRaisedThisMonth = 0;`
27. **L14830** `cityDiscountThisMonth = 0;`
28. **L14831** `cityPrincipalRepaidThisMonth = 0;`
29. **L14832** `bankPrincipalRepaidThisMonth = 0;`
30. **L14835** `couponsToHouseholds = principalToHouseholds = householdsBoughtPaper = 0;`  
   _The holders' month (0.7.1): what the households were paid on their paper and paid for it._
31. **L14836** `couponsToFirms = principalToFirms = firmsBoughtPaper = 0;`
32. **L14837** `couponsToWorld = principalToWorld = worldBoughtPaper = paperBoughtFromWorld = 0;`
33. **L14838** `outward.startMonth();` → [OutwardInvestment.startMonth](map/OutwardInvestment.md) (L480)
34. **L14839** `foreignDebtRaisedThisMonth = 0;`
35. **L14840** `foreignPrincipalRepaidThisMonth = 0;`
36. **L14841** `foreignInterestPaidThisMonth = 0;`
37. **L14846** `cityInterestPaid = 0;`  
   _Its domestic twin, cleared in the same breath._
38. **L14847** `economyManager.getBusinessDebtManager().startAuditMonth();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
39. **L14848** `sectorInvested.clear();`
40. **L14849** `salvageThisMonth.clear();`
41. **L14850** `salvageBySector.clear();`
42. **L14851** `salvageUsedThisMonth = 0;`
43. **L14852** `householdBalance.beginTaxMonth();` → [HouseholdBalance.beginTaxMonth](map/HouseholdBalance.md) (L453)
44. **L14853** `estateCustody.beginMonth();` → [EstateCustody.beginMonth](map/EstateCustody.md) (L39)
45. **L14854** `double[] poolsBefore = MoneyAudit.pools(this);` → [MoneyAudit.pools](map/MoneyAudit.md) (L616)
46. **L14855** `double householdsBefore = MoneyAudit.householdsHeld(this);` → [MoneyAudit.householdsHeld](map/MoneyAudit.md) (L380)
47. **L14856** `double pooledBefore = 0;`
48. **L14857** `for (double p : poolsBefore) pooledBefore += p;`
49. **L14858** `double interestDue = economyManager.getInterestAccrued();` → [EconomyManager.getInterestAccrued](map/EconomyManager.md) (L2375)
50. **L14860** `bank.startMonth();` → [Bank.startMonth](map/Bank.md) (L1540)
51. **L14861** `foreign.startMonth();` → [ForeignAccounts.startMonth](map/ForeignAccounts.md) (L2877)
52. **L14862** `centralBank.startMonth();` → [CentralBank.startMonth](map/CentralBank.md) (L311)
53. **L14873** `buybackToHouseholds = buybackToHouseholdsUnsettled;`  
   _A BUYBACK BETWEEN THE PRESSES IS DECLARED HERE (0.7.1)._
54. **L14874** `buybackAbroad = buybackAbroadUnsettled;`
55. **L14875** `buybackToHouseholdsUnsettled = buybackAbroadUnsettled = 0;`
56. **L14876** `centralBank.settleRedemptions();` → [CentralBank.settleRedemptions](map/CentralBank.md) (L723)
57. **L14879** `settleTheEdge();` → [Game.settleTheEdge](map/Game.md) (L6531)  
   _...and the dollars the vault took at the strong edge of a band or a peg at the last reprice are paid for here, by their payer (XR2)._
58. **L14881** `centralBank.settleGoldRedeemed();` → [CentralBank.settleGoldRedeemed](map/CentralBank.md) (L915)  
   _...and the D$ the gold the mint paid out at the last reprice took back are retired, M0 down with the gold (FB14)._
59. **L14913** `ForeignAccounts.Regime fxRegime = foreign.getRegime();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722)  
   _THE AUTOPILOT (0.7.0), before anything is priced: with the rule's hand on the dial, the dial goes where the rule says - DebtManager .advisedPolicyRate() on the year's inflation - and holds where it..._
60. **L14914** `if (fxRegime == ForeignAccounts.Regime.PEG) {   // Canada's gold (R0f) is a peg to the US$ at par, so it is tied here...` → [DebtManager.setPolicyRate](map/DebtManager.md) (L79), [DebtManager.tiedRate](map/DebtManager.md) (L364), [ForeignAccounts.currencyGap](map/ForeignAccounts.md) (L1824), [DebtManager.followDial](map/DebtManager.md) (L211), [DebtManager.currencyTermInDial](map/DebtManager.md) (L228), [DebtManager.isAutopilot](map/DebtManager.md) (L116), [DebtManager.getAim](map/DebtManager.md) (L324), [DebtManager.goldRate](map/DebtManager.md) (L380), [Game.getGoldCover](map/Game.md) (L6445), [DebtManager.currencyRate](map/DebtManager.md) (L353), [Game.theRuleCanHoldTheDial](map/Game.md) (L16329), [DebtManager.ruleMonth](map/DebtManager.md) (L242), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
61. **L14935** `strikeTheCurve();` → [Game.strikeTheCurve](map/Game.md) (L16314)  
   _THE CURVE'S EXPECTATIONS, struck once a month after the dial is set (autopilot or not): see strikeTheCurve()._
62. **L14942** `settleTreasury();` → [Game.settleTreasury](map/Game.md) (L21448)  
   _The central bank settles with the treasury: last month's profit remitted, the advances' interest charged, repaid from cash above zero or advanced the shortfall._
63. **L14950** `rollCentralBankAtIssue();` → [Game.rollCentralBankAtIssue](map/Game.md) (L20814)  
   _The central bank's own maturing paper, replaced at issue by its add-on to what the city sold between the presses, par for par (0.7.15, round 2): after the settle, so its money waits for the maturit..._
64. **L14955** `openMarketOperation();` → [Game.openMarketOperation](map/Game.md) (L20330)  
   _The holdings dial (0.7.1): the central bank buys or sells the city's term paper toward its target, after the settle above and before the market is priced._
65. **L14974** `payStudentGrants(studentGrantBill());` → [Game.payStudentGrants](map/Game.md) (L21580), [Game.studentGrantBill](map/Game.md) (L17763)  
   _THE STUDENTS' GRANT, PAID IN THE MONTH IT IS CREDITED (0.7.1)._
66. **L14988** `payEiBenefits();` → [Game.payEiBenefits](map/Game.md) (L21607)  
   _...AND EI, THE SAME WAY (0.7.3)._
67. **L15006** `economyManager.setBankTax(bank.chargeTax(bankProfitTaxRate()));` → [EconomyManager.setBankTax](map/EconomyManager.md) (L1959), [Bank.chargeTax](map/Bank.md) (L4611), [Game.bankProfitTaxRate](map/Game.md) (L5060)  
   _THE BANK PAYS ITS PROFIT TAX, on the month that has just finished._
68. **L15010** `getMarkets().startSellerPricedMonth();` → [Game.getMarkets](map/Game.md) (L3233)  
   _FB3 (FW6-C): the seller-priced goods' markets begin their month here, as the traded goods' do in their clearing: their trades and tally grew for the city's whole life._
69. **L15011** `startOfMonthUpdate();` → [Game.startOfMonthUpdate](map/Game.md) (L15731)
70. **L15012** `simulationEngine.simulateMonth(this);` → [SimulationEngine.simulateMonth](map/SimulationEngine.md) (L32)
71. **L15013** `finalUpdateEconomy();` → [Game.finalUpdateEconomy](map/Game.md) (L16406)
72. **L15014** `economyManager.setPreviousGdp(historySave);` → [EconomyManager.setPreviousGdp](map/EconomyManager.md) (L2761)
73. **L15015** `priceTheDebtMarket();` → [Game.priceTheDebtMarket](map/Game.md) (L16295)
74. **L15019** `if (settleProbeForTest != null) settleProbeForTest.accept(false);`  
   _The paper sold between the presses settles to its holders: the households first, before the month's coupon (0.7.1)._
75. **L15020** `householdsTakeTheirShare();` → [Game.householdsTakeTheirShare](map/Game.md) (L20096)
76. **L15021** `estateCustody.consolidatePaper();` → [EstateCustody.consolidatePaper](map/EstateCustody.md) (L107)
77. **L15022** `if (settleProbeForTest != null) settleProbeForTest.accept(true);`
78. **L15023** `debtManager.processAllDebts(this);` → [DebtManager.processAllDebts](map/DebtManager.md) (L1763)
79. **L15027** `strikeGovernmentBooks();` → [Game.strikeGovernmentBooks](map/Game.md) (L16351)  
   _The government's books, over the same window as the treasury bridge and after the month's coupon has actually been paid._
80. **L15038** `BusinessDebtManager lender = economyManager.getBusinessDebtManager();` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)  
   _THE BANK SETTLES, BEFORE THE AUDIT LOOKS._
81. **L15040** `cityPaperSettled = cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper - worldBoughtPaper;`  
   _The residual buyer (0.7.1): what the households, the businesses and the world did not pay for._
82. **L15041** `bank.lend(lender.getLentThisMonth() + cityDebtRaisedForBank - householdsBoughtPaper - firmsBoughtPaper` → [Bank.lend](map/Bank.md) (L3394)
83. **L15045** `bank.takeLoanFees(lender.getFeesThisMonth());` → [Bank.takeLoanFees](map/Bank.md) (L3611)  
   _...and the fee on what it lent the businesses, which they were handed their loans net of (0.7.7): pool to pool, so it cancels._
84. **L15046** `bank.takeRepayment(lender.getRepaidThisMonth() + bankPrincipalRepaidThisMonth);` → [Bank.takeRepayment](map/Bank.md) (L3388)
85. **L15062** `bank.takeDiscount(debtManager.getAccretedForBank() + legacyDiscountDue);` → [Bank.takeDiscount](map/Bank.md) (L3052), [DebtManager.getAccretedForBank](map/DebtManager.md) (L3342)  
   _THE DISCOUNT ACCRETES (0.7.1)._
86. **L15063** `legacyDiscountDue = 0;`
87. **L15067** `cityDebtRaisedForBank = 0;`  
   _Settled: the bank has paid for the paper, so it owes nothing for it and MoneyAudit's closing pool is its cash._
88. **L15068** `cityDiscountForBank = 0;`
89. **L15070** `double sectorInterestPaid = 0;`
90. **L15071** `for (Sector s : getSectors().all()) sectorInterestPaid += s.statement().interest;` → [Game.getSectors](map/Game.md) (L3228)
91. **L15077** `double issuerCoupons = bondMarket.getCouponsStruck();` → [BondMarket.getCouponsStruck](map/BondMarket.md) (L1156)  
   _The city's coupons and the businesses' interest, kept by who paid them since 0.7.9 - the same cash and income as their sum, to the bit._
92. **L15078** `bank.takeInterest(interestDue, sectorInterestPaid - issuerCoupons);` → [Bank.takeInterest](map/Bank.md) (L3031)
93. **L15079** `bondMarket.recordCouponIssuerCharge(issuerCoupons);` → [BondMarket.recordCouponIssuerCharge](map/BondMarket.md) (L294)
94. **L15080** `double bankCoupon = bondMarket.getCouponsDueToBank();` → [BondMarket.getCouponsDueToBank](map/BondMarket.md) (L1164)
95. **L15081** `bank.takeBondCoupons(bankCoupon);` → [Bank.takeBondCoupons](map/Bank.md) (L700)
96. **L15082** `bondMarket.recordCouponBankPayment(bankCoupon);` → [BondMarket.recordCouponBankPayment](map/BondMarket.md) (L302)
97. **L15084** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5343)
98. **L15085** `lender.projectLoansSettled();`
99. **L15088** `provideForLosses();` → [Game.provideForLosses](map/Game.md) (L5532)  
   _...and what it sets aside against it, now every loan and write-off of the month is on the books (0.7.8)._
100. **L15111** `bank.payRunning(economyManager.getBankPayroll(), bankMaintenanceDue,` → [Bank.payRunning](map/Bank.md) (L3502), [EconomyManager.getBankPayroll](map/EconomyManager.md) (L145), [EconomyManager.bankOperatingCost](map/EconomyManager.md) (L1415), [BuildingManager.countByName](map/BuildingManager.md) (L8512), [EconomyManager.bankOperatingCostPerLaterBranch](map/EconomyManager.md) (L1422)  
   _...and what its branches cost to run, the ones standing now (0.7.19), the charter exempt from the operating cost (revised), with what a later branch carries of it for the branch rule to read._
101. **L15116** `getSectors().businessServices().sellBankUpkeep(bank.getOperatingCost());` → [Game.getSectors](map/Game.md) (L3228), [Bank.getOperatingCost](map/Bank.md) (L3550)  
   _...and its running cost is bought of Business Services, as the city's upkeep is (HL1; buyUpkeep()): the bank paid it out of its own cash above._
102. **L15117** `bankMaintenanceDue = 0;`
103. **L15125** `capitaliseBank(bank.openBranches(buildingManager.countByName("Commercial Bank")));` → [Game.capitaliseBank](map/Game.md) (L5041), [Bank.openBranches](map/Bank.md) (L2969), [BuildingManager.countByName](map/BuildingManager.md) (L8512)  
   _Capital for whatever branches opened this month._
104. **L15170** `double carryRate = bank.carryRate(debtManager.getPolicyRate());` → [Bank.carryRate](map/Bank.md) (L1402), [DebtManager.getPolicyRate](map/DebtManager.md) (L77)  
   _================================================================= AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD._
105. **L15172** `hotMoney.setRiskOff(worldRiskOffLevel());` → [CapitalFlows.setRiskOff](map/CapitalFlows.md) (L707), [Game.worldRiskOffLevel](map/Game.md) (L2386)  
   _The risk-off the world is in (XR4): handed once here, it holds for the hot money's month below as well._
106. **L15173** `double carryMoved = hotMoney.carryTakeMonth(` → [CapitalFlows.carryTakeMonth](map/CapitalFlows.md) (L542), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [Bank.headroom](map/Bank.md) (L6317)
107. **L15179** `if (carryMoved > 0)      bank.lendCarry(carryMoved);` → [Bank.lendCarry](map/Bank.md) (L736)
108. **L15180** `else if (carryMoved < 0) bank.repayCarry(-carryMoved);` → [Bank.repayCarry](map/Bank.md) (L744)
109. **L15181** `bank.takeCarryInterest(hotMoney.carryInterestOn(carryRate));` → [Bank.takeCarryInterest](map/Bank.md) (L761), [CapitalFlows.carryInterestOn](map/CapitalFlows.md) (L608)
110. **L15185** `refreshBank();` → [Game.refreshBank](map/Game.md) (L5343)  
   _The book just moved, so the capacity every line below reads has to be the one that includes it - strain, and what funding costs._
111. **L15195** `bank.setForeignFundingRate(debtManager.localWholesaleRate(Bank.WHOLESALE_TERM_MONTHS));` → [Bank.setForeignFundingRate](map/Bank.md) (L3925), [DebtManager.localWholesaleRate](map/DebtManager.md) (L1378)  
   _WHAT THE WORLD WOULD PAY TO PARK HERE was handed to the bank here as a function until 0.7.7, for the deposit rate's bid for hot money (rule 3, off CapitalFlows.arrivalsAt(), deleted in 0.7.8 with n..._
112. **L15196** `bank.fundToCover(debtManager.getPolicyRate(), centralBank.getWindowDeferred(), centralBank.getAdvancesToBank());` → [Bank.fundToCover](map/Bank.md) (L3945), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [CentralBank.getWindowDeferred](map/CentralBank.md) (L412), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1012)
113. **L15209** `centralBank.payInterestOnReserves(bank.getPlacementIncome());` → [CentralBank.payInterestOnReserves](map/CentralBank.md) (L415), [Bank.getPlacementIncome](map/Bank.md) (L4251)  
   _...AND THE CENTRAL BANK'S END OF IT (0.7.0), off the bank's own two figures so the two cannot disagree: the policy rate on its reserves, paid in money made; the window's interest, paid back and des..._
114. **L15210** `bank.payWindowInterest(centralBank.chargeWindow(bank.getWindowFundingCost()));` → [Bank.payWindowInterest](map/Bank.md) (L3772), [CentralBank.chargeWindow](map/CentralBank.md) (L428), [Bank.getWindowFundingCost](map/Bank.md) (L3843)
115. **L15211** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3800)
116. **L15212** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3879), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1012)
117. **L15217** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2130)  
   _...and if that left it owing more than it owns, it has failed - and waits for the city, which resolves it now if its setting is automatic (0.7.14; resolveIfAutomatic())._
118. **L15218** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5661)
119. **L15222** `bank.closeMonth();` → [Bank.closeMonth](map/Bank.md) (L4411)  
   _The month is final, so the figure next month's tax is charged on is final too._
120. **L15226** `centralBank.closeMonth();` → [CentralBank.closeMonth](map/CentralBank.md) (L523)  
   _...and the central bank's: its profit struck, to be remitted at the top of next month, or its loss carried._
121. **L15243** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16281)  
   _...AND THE PRICE OF MONEY IS FINAL WITH IT._
122. **L15244** `debtManager.updateInterest();` → [DebtManager.updateInterest](map/DebtManager.md) (L3537)
123. **L15254** `householdBalance.creditDepositInterest(bank.getDepositInterestToHouseholds());` → [HouseholdBalance.creditDepositInterest](map/HouseholdBalance.md) (L6075), [Bank.getDepositInterestToHouseholds](map/Bank.md) (L3672)  
   _...AND THE SAVERS ARE PAID._
124. **L15255** `double sectorInterest = bank.getDepositInterestToSectors();` → [Bank.getDepositInterestToSectors](map/Bank.md) (L3673)
125. **L15262** `economyManager.clearDepositInterest();` → [EconomyManager.clearDepositInterest](map/EconomyManager.md) (L1738)  
   _Cleared before it is handed out, not after, so a month in which the bank pays nothing leaves zeroes behind rather than last month's figures._
126. **L15271** `Parking trust = getSectors().realEstate().parking();` → [Game.getSectors](map/Game.md) (L3228)  
   _The parking pools' trust accounts are depositors too (REV-RES4 4), on the same base the bank charged this on (getSectorDeposits()): their share goes to the accounts pro rata to their cash and is re..._
127. **L15273** `double totalSectorCash = 0, trustCash = trust.commonCash(), homeAccountCash = getSectors().realEstate().homeMarket()....` → [Game.getSectors](map/Game.md) (L3228)  
   _HO1: ...and the homes' common accounts, the same kind of depositor (HomeMarket.creditInterest())._
128. **L15274** `for (String s : Sectors.KEYS) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L701)
129. **L15277** `double depositBase = totalSectorCash + trustCash + homeAccountCash;`
130. **L15278** `trust.creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * trustCash / depositBase : 0);`
131. **L15279** `getSectors().realEstate().homeMarket().creditInterest(sectorInterest > 0 && depositBase > 0 ? sectorInterest * homeAc...` → [Game.getSectors](map/Game.md) (L3228)
132. **L15280** `if (sectorInterest > 0 && totalSectorCash > 0) {` → [EconomyManager.getSectorCash](map/EconomyManager.md) (L701), [EconomyManager.setSectorCash](map/EconomyManager.md) (L706), [EconomyManager.recordDepositInterest](map/EconomyManager.md) (L1740)
133. **L15305** `payDividends();` → [Game.payDividends](map/Game.md) (L5174)  
   _...AND THE OWNERS ARE PAID, before the sectors decide where to keep what is left._
134. **L15306** `tradeShares();` → [Game.tradeShares](map/Game.md) (L5246)
135. **L15316** `settleThePreferred();` → [Game.settleThePreferred](map/Game.md) (L5852)  
   _...and the city's preferred (0.7.14): every block at its third anniversary repaid whole at par with its unpaid dividends, from the bank's capital over its target and the rest by an offering of new ..._
136. **L15326** `bondMarket.takeMonth(month, exchange.cityMarketValue(equity));` → [BondMarket.takeMonth](map/BondMarket.md) (L1312), [Exchange.cityMarketValue](map/Exchange.md) (L1975)  
   _...AND THE BONDS TRADE (0.7.12): the month's coupons paid to their holders, last month's orders withdrawn, every bond valued and every participant's orders posted again - after the shares, and befo..._
137. **L15327** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5464)
138. **L15332** `outward.setPaperBook(debtManager.firmBookRatio(), debtManager.firmBookYield());` → [OutwardInvestment.setPaperBook](map/OutwardInvestment.md) (L455), [DebtManager.firmBookRatio](map/DebtManager.md) (L3283), [DebtManager.firmBookYield](map/DebtManager.md) (L3289)  
   _The businesses' paper at today's curve, struck here as the households' book yield is a few lines below, so paper bought at this month's settle is read at its own yield and not at the short rate it ..._
139. **L15333** `outward.takeMonth(bank.depositRate(), debtManager.worldRate(),` → [OutwardInvestment.takeMonth](map/OutwardInvestment.md) (L248), [Bank.depositRate](map/Bank.md) (L3665), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
140. **L15337** `householdBalance.investAbroad(bank.depositRate(), debtManager.worldRate(), foreign.getRate());` → [HouseholdBalance.investAbroad](map/HouseholdBalance.md) (L5039), [Bank.depositRate](map/Bank.md) (L3665), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the households, by the same rule, with what the owners were just paid._
141. **L15338** `estateCustody.payForeignCoupon(debtManager.worldRate(), foreign.getRate());` → [EstateCustody.payForeignCoupon](map/EstateCustody.md) (L111), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
142. **L15341** `householdBalance.sellPaperForSpread(debtManager.householdBookYield(), bank.depositRate());` → [HouseholdBalance.sellPaperForSpread](map/HouseholdBalance.md) (L5380), [DebtManager.householdBookYield](map/DebtManager.md) (L3312), [Bank.depositRate](map/Bank.md) (L3665)  
   _...and the city's paper, when the spread that brought them in has gone (0.7.1): home to the bank's desk, a little a month._
143. **L15359** `bank.resolveIfFailed();` → [Bank.resolveIfFailed](map/Bank.md) (L2130)  
   _...AND IF WHAT LANDED AFTER THE CLOSE BROKE IT, IT HAS FAILED THIS MONTH (0.7.8)._
144. **L15360** `resolveIfAutomatic();` → [Game.resolveIfAutomatic](map/Game.md) (L5661)
145. **L15395** `double hotBefore = hotMoney.getStock();` → [CapitalFlows.getStock](map/CapitalFlows.md) (L634)  
   _================================================================= AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD._
146. **L15396** `hotMoney.setMonth(month);` → [CapitalFlows.setMonth](map/CapitalFlows.md) (L748)
147. **L15399** `hotMoney.setDoubt(foreign.getDoubtShare());` → [CapitalFlows.setDoubt](map/CapitalFlows.md) (L651), [ForeignAccounts.getDoubtShare](map/ForeignAccounts.md) (L1836)  
   _The hot money takes the break chance of itself home under a peg (XR2): the share the last reprice left, 0 under every other regime._
148. **L15400** `hotMoney.takeMonth(` → [CapitalFlows.takeMonth](map/CapitalFlows.md) (L380), [Bank.depositRate](map/Bank.md) (L3665), [DebtManager.getRate](map/DebtManager.md) (L1590), [DebtManager.worldRate](map/DebtManager.md) (L1030), [DebtManager.countryPremium](map/DebtManager.md) (L1356), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2755), [ForeignAccounts.getReserves](map/ForeignAccounts.md) (L2817), [Game.yearlyDepreciation](map/Game.md) (L18157), [Bank.isInsolvent](map/Bank.md) (L2038), [DebtManager.getMonthsSinceForeignDefault](map/DebtManager.md) (L1528)
149. **L15422** `double hotMoved = hotMoney.getStock() - hotBefore;` → [CapitalFlows.getStock](map/CapitalFlows.md) (L634)  
   _THE MONEY MOVES FOR REAL, and now it moves where the audit can see it._
150. **L15423** `if (hotMoved > 0)      bank.receiveHotMoney(hotMoved);` → [Bank.receiveHotMoney](map/Bank.md) (L1914)
151. **L15424** `else if (hotMoved < 0) bank.returnHotMoney(-hotMoved);` → [Bank.returnHotMoney](map/Bank.md) (L1928)
152. **L15425** `bank.setForeignDeposits(hotMoney.getStock());` → [Bank.setForeignDeposits](map/Bank.md) (L1902), [CapitalFlows.getStock](map/CapitalFlows.md) (L634)
153. **L15427** `worldPaperLeavesWithTheMoney(hotBefore);` → [Game.worldPaperLeavesWithTheMoney](map/Game.md) (L20067)  
   _...and the city's paper the world holds leaves with it (CD2, slice 5): sold to the bank's desk, inside the window._
154. **L15431** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3800)  
   _CBK3: trading and hot withdrawals follow the first settle._
155. **L15432** `bank.settleForeignFunding(centralBank.getAdvancesToBank());` → [Bank.settleForeignFunding](map/Bank.md) (L3879), [CentralBank.getAdvancesToBank](map/CentralBank.md) (L1012)
156. **L15437** `bank.strikePayoutStance();` → [Bank.strikePayoutStance](map/Bank.md) (L5314)  
   _BKH1: THE BANK'S CLOSE IS READ FOR ITS CAPITAL PLAN, and its offer follows it: after the late losses, the resolution and the hot money, whose deposits raise the minimum while they leave the equity ..._
157. **L15438** `considerPreferredOffer();` → [Game.considerPreferredOffer](map/Game.md) (L5765)
158. **L15440** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L807)
159. **L15441** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L454)
160. **L15450** `foreign.takeMonth(lastMoneyAudit, economyManager.getMonthGdp());` → [ForeignAccounts.takeMonth](map/ForeignAccounts.md) (L2660), [EconomyManager.getMonthGdp](map/EconomyManager.md) (L2755)  
   _...AND THE SAME MONTH, READ AS A BALANCE OF PAYMENTS._
161. **L15482** `foreign.setParity(priceIndex.getParityLevel(), world.getPriceLevel(),` → [ForeignAccounts.setParity](map/ForeignAccounts.md) (L246), [PriceIndex.getParityLevel](map/PriceIndex.md) (L611), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315), [PriceIndex.inflation](map/PriceIndex.md) (L654), [WorldEconomy.realisedInflation](map/WorldEconomy.md) (L362)  
   _THE CAPPED LEVEL, not the index (XR1, star 2: "Basket, rent capped")._
162. **L15501** `foreign.setRealRateDifferential(realRateDifferential());` → [ForeignAccounts.setRealRateDifferential](map/ForeignAccounts.md) (L375), [Game.realRateDifferential](map/Game.md) (L13769)  
   _...AND WHAT THE CITY IS PAYING TO BORROW, AGAINST THE WORLD - IN REAL TERMS (0.7.2)._
163. **L15507** `handTheWorldToTheD();` → [Game.handTheWorldToTheD](map/Game.md) (L2507)  
   _The rate follows parity's trend, the real gap's level, the balance, the cover, the market and the interventions felt (ForeignAccounts, THE FLOAT), and since XR2 the regime holds it where it says (T..._
164. **L15508** `double rateBeforeReprice = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
165. **L15509** `boolean onGoldBeforeReprice = foreign.getRegime() == ForeignAccounts.Regime.GOLD \|\| foreign.isCanadaGold();` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722), [ForeignAccounts.isCanadaGold](map/ForeignAccounts.md) (L1532)
166. **L15510** `foreign.setMoneyBase(centralBank.m0(), centralBank.goldRetirable());   // M0 is the gold cover's base, handed right b...` → [ForeignAccounts.setMoneyBase](map/ForeignAccounts.md) (L1619), [CentralBank.m0](map/CentralBank.md) (L1025), [CentralBank.goldRetirable](map/CentralBank.md) (L1035)
167. **L15511** `foreign.repriceCurrency();` → [ForeignAccounts.repriceCurrency](map/ForeignAccounts.md) (L913)  
   _M0 is the gold cover's base, handed right before the reprice (GD3), and what a sale can retire of it (FB14)_
168. **L15519** `if (foreign.brokeThisMonth()) {` → [ForeignAccounts.brokeThisMonth](map/ForeignAccounts.md) (L1838), [Expectations.pegBroke](map/Expectations.md) (L354), [GameLog.note](map/GameLog.md) (L161), [ForeignAccounts.getLastBreakCause](map/ForeignAccounts.md) (L1843), [Game.getCurrency](map/Game.md) (L2972), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [DebtManager.dropGoldAim](map/DebtManager.md) (L386)  
   _...AND A PEG THAT BROKE (XR2, star 4): credibility takes its dent, and the log says so - by the vault or by doubt, and where the D$ landed._
169. **L15528** `noteTheWorldMoneys(rateBeforeReprice);` → [Game.noteTheWorldMoneys](map/Game.md) (L2515)  
   _...AND THE WORLD'S NEWS (WN4): money that ran to safety abroad, a world peg that broke._
170. **L15539** `if (foreign.getRegime() == ForeignAccounts.Regime.GOLD) centralBank.goldPaidOut(foreign.getDefenceLocal());` → [ForeignAccounts.getRegime](map/ForeignAccounts.md) (L1722), [CentralBank.goldPaidOut](map/CentralBank.md) (L906), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)  
   _...and what the vault's dollars fetched, if the reprice defended the currency: the central bank's equity line, booked here, after the audit, because no pool moves on it - a capital transaction agai..._
171. **L15540** `else centralBank.dollarsSold(foreign.getDefenceLocal());` → [CentralBank.dollarsSold](map/CentralBank.md) (L849), [ForeignAccounts.getDefenceLocal](map/ForeignAccounts.md) (L869)
172. **L15558** `economyManager.getNationalAccounts().setDebtExchangeGain(debtManager.revalueForeign(foreign.getRate()));` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [DebtManager.revalueForeign](map/DebtManager.md) (L1114), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _CD7: the same press books the exchange gain (loss) on the dollar paper - each piece's carrying value in dollars times the move from the rate it was last valued at - on the month the strike already ..._
173. **L15559** `foreign.takeForeignDebt(debtManager.getForeignPrincipalUsd(), foreign.getRate());` → [ForeignAccounts.takeForeignDebt](map/ForeignAccounts.md) (L2763), [DebtManager.getForeignPrincipalUsd](map/DebtManager.md) (L1135), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
174. **L15566** `foreign.revalueVault();` → [ForeignAccounts.revalueVault](map/ForeignAccounts.md) (L3179)  
   _...AND THE VAULT IS WORTH WHAT IT IS WORTH, the same line in the same place (2026-09-21): the vault is kept in dollars, so the reprice just moved its local value, and this books the move as a reval..._
175. **L15567** `debtManager.setTrade(foreign.monthlyExports(), foreign.importCover());` → [DebtManager.setTrade](map/DebtManager.md) (L1264), [ForeignAccounts.monthlyExports](map/ForeignAccounts.md) (L2636), [ForeignAccounts.importCover](map/ForeignAccounts.md) (L2617)
176. **L15568** `debtManager.ageForeignStanding();` → [DebtManager.ageForeignStanding](map/DebtManager.md) (L1521)
177. **L15569** `checkForeignSolvency();` → [Game.checkForeignSolvency](map/Game.md) (L13743)
178. **L15582** `priceIndex.takeMonth(indexPrices(), indexSpends(), indexFees(), indexFeeSpends(), month);` → [PriceIndex.takeMonth](map/PriceIndex.md) (L251), [Game.indexPrices](map/Game.md) (L17919), [Game.indexSpends](map/Game.md) (L17956), [Game.indexFees](map/Game.md) (L17977), [Game.indexFeeSpends](map/Game.md) (L17993)  
   _...AND WHAT THE MONTH COST A FAMILY._
179. **L15594** `double target = debtManager.getInflationTarget();` → [DebtManager.getInflationTarget](map/DebtManager.md) (L432)  
   _The lean is measured against what holding the target takes - the Standard rule's advice and the neutral rate - at any strictness (0.7.52, DebtManager's HOW STRICT); at Standard they are the rule's ..._
180. **L15598** `expectations.financed(centralBank.turnFinancing(economyManager.getNationalAccounts().getAnnualGdp()));` → [Expectations.financed](map/Expectations.md) (L311), [CentralBank.turnFinancing](map/CentralBank.md) (L1107), [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)  
   _...and what the central bank has lent the treasury at auction lately, against the last twelve months' GDP (CBK2; the national accounts' rolling year - EconomyManager.getYearGdp() is struck only at ..._
181. **L15599** `expectations.takeMonth(priceIndex, target, debtManager.getPolicyRate(),` → [Expectations.takeMonth](map/Expectations.md) (L199), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [DebtManager.neutralRate](map/DebtManager.md) (L706), [DebtManager.holdingPath](map/DebtManager.md) (L654), [PriceIndex.hasRate](map/PriceIndex.md) (L662), [PriceIndex.ruleInflation](map/PriceIndex.md) (L683)
182. **L15602** `handOnExpectations();` → [Game.handOnExpectations](map/Game.md) (L18056)  
   _at what the rule reads, the core (ASH2), on its path (ASH2-H)_
183. **L15608** `centralBank.settleWindow(bank.windowFunding());` → [CentralBank.settleWindow](map/CentralBank.md) (L389), [Bank.windowFunding](map/Bank.md) (L3800)  
   _WM2: foreign repricing (and the index/rule it hands on) can lower the window's collateral after the settle the currency's audit read._
184. **L15609** `lastMoneyAudit = MoneyAudit.strike(this, pooledBefore, poolsBefore, interestDue);` → [MoneyAudit.strike](map/MoneyAudit.md) (L807)
185. **L15610** `lastHouseholdsAudit = MoneyAudit.households(this, householdsBefore, lastMoneyAudit);` → [MoneyAudit.households](map/MoneyAudit.md) (L454)
186. **L15613** `ownersWipedAbroadThisMonth = 0;`  
   _Declared by BOTH strikes (0.7.14): retain the month's valuation until the final audit has read it, including a resolution before a press._
187. **L15616** `rateHistory[month % 12] = foreign.getRate();` → [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _A year of the rate, so next year can tell a drift from a run._
188. **L15617** `if (rateHistoryFilled < 12) rateHistoryFilled++;`
189. **L15619** `economyManager.getNationalAccounts().setInvestmentTaxes(householdBalance.getCapitalGainsTax(), householdBalance.getDi...` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalGainsTax](map/HouseholdBalance.md) (L537), [HouseholdBalance.getDividendTax](map/HouseholdBalance.md) (L538)
190. **L15620** `strikeHomeLines();` → [Game.strikeHomeLines](map/Game.md) (L21100)
191. **L15621** `economyManager.getNationalAccounts().setCapitalTaxClaims(householdBalance.getCapitalTaxAssessed(),` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56), [HouseholdBalance.getCapitalTaxAssessed](map/HouseholdBalance.md) (L541), [HouseholdBalance.getCapitalTaxOutstanding](map/HouseholdBalance.md) (L546), [HouseholdBalance.getCapitalTaxWrittenOff](map/HouseholdBalance.md) (L542), [HouseholdBalance.getCapitalTaxConsolidated](map/HouseholdBalance.md) (L543)
192. **L15623** `economyManager.getNationalAccounts().setEstateCustody(estateCustody);` → [EconomyManager.getNationalAccounts](map/EconomyManager.md) (L56)
193. **L15624** `takeTreasuryMonth();` → [Game.takeTreasuryMonth](map/Game.md) (L21108)
194. **L15625** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [HouseholdBalance.closeTaxMonth](map/HouseholdBalance.md) (L458)
195. **L15625** `householdBalance.closeTaxMonth(); estateCustody.closeMonth();` → [EstateCustody.closeMonth](map/EstateCustody.md) (L43)
196. **L15627** `dataSave.setCash(cash);` → [DataSave.setCash](map/DataSave.md) (L1021)
197. **L15661** `postAuditDrift = 0;`  
   _================================================================= NOTHING AFTER THE AUDIT MAY MOVE A POOL._
198. **L15662** `if (lastMoneyAudit != null && lastMoneyAudit.poolsAtClose != null) {` → [MoneyAudit.pools](map/MoneyAudit.md) (L616)
199. **L15681** `printEndOfTurn();` → [Game.printEndOfTurn](map/Game.md) (L21374)
200. **L15683** `deferBorrowingCosts();` → [Game.deferBorrowingCosts](map/Game.md) (L3973)  
   _What each business's borrowing cost it up front this month, deferred to be expensed (0.7.102, A16)._
201. **L15685** `tallyThePartners();` → [Game.tallyThePartners](map/Game.md) (L2064)  
   _The month's trade split to the world's nations (WN3; THE WORLD MARKET), after its last draw: before the history and the autosave._
202. **L15686** `recordMonth();` → [Game.recordMonth](map/Game.md) (L18489)
203. **L15688** `monthRun = true;`  
   _A month has run since the city was founded or loaded: its flows are this month's (0.7.102)._
204. **L15690** `reconcileMap();` → [Game.reconcileMap](map/Game.md) (L2950)  
   _The city map takes the month's buildings (0.7.60): THE CITY MAP._
205. **L15696** `getMarkets().closeMonth();` → [Game.getMarkets](map/Game.md) (L3233)  
   _The month's draws were shown with its fills; a draw from here on is the next month's (FW5, 2026-10-25)._
206. **L15717** `reportSaves();` → [Game.reportSaves](map/Game.md) (L18672)  
   _THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52)._
207. **L15718** `SaveWriter.Job autosaved = null;`
208. **L15719** `if (monthsSinceAutosave >= AUTOSAVE_MONTHS) {` → [Game.autosaveJob](map/Game.md) (L18590)
209. **L15728** `recordForReplay(autosaved);` → [Game.recordForReplay](map/Game.md) (L19394)  
   _A recorded city keeps this whole month, beside the autosave (TR1; THE RECORDING), from the autosave's fill when it made one (TR2)._

## Game.startOfMonthUpdate() - Game.java lines 15731-16070 (340 lines)

1. **L15783** `ensureWorldMarket();` → [Game.ensureWorldMarket](map/Game.md) (L1976)  
   _THE RATE TIMES THE WORLD'S OWN PRICE LEVEL._
2. **L15784** `world.advanceMonth(month);` → [WorldEconomy.advanceMonth](map/WorldEconomy.md) (L270)
3. **L15785** `economyManager.strikeExchangeRate(foreign.getRate(), world.getPriceLevel());` → [EconomyManager.strikeExchangeRate](map/EconomyManager.md) (L348), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259), [WorldEconomy.getPriceLevel](map/WorldEconomy.md) (L315)
4. **L15787** `strikeTheWorldMarket();` → [Game.strikeTheWorldMarket](map/Game.md) (L2029)  
   _...AND THE WORLD'S BAND BEHIND IT (WN3): the January solve when the year has turned, then every good's floor and ceiling from last month's trade; before any market clears._
5. **L15789** `double gold = goldUsdPerOunce(WorldMoneys.monthIndex(month));` → [Game.goldUsdPerOunce](map/Game.md) (L2360), [WorldMoneys.monthIndex](map/WorldMoneys.md) (L274)  
   _Bullion's nominal US$ path and spot exchange already include the dollar's price path (GD4)._
6. **L15790** `if (Double.isFinite(gold) && gold > 0) {` → [EconomyManager.getMarkets](map/EconomyManager.md) (L51), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)
7. **L15809** `if (priceIndex.isBased()) {` → [PriceIndex.isBased](map/PriceIndex.md) (L583), [LabourMarket.updateCostOfLiving](map/LabourMarket.md) (L479), [PriceIndex.getIndex](map/PriceIndex.md) (L581), [Expectations.monthlyExpected](map/Expectations.md) (L181)  
   _...half of it from what people expect, once the basket is based (0.7.42): see LabourMarket, HALF WHAT PEOPLE EXPECT, HALF THE CHASE._
8. **L15816** `labourMarket.followAverageWage(populationManager.getAverageWage());` → [LabourMarket.followAverageWage](map/LabourMarket.md) (L986), [PopulationManager.getAverageWage](map/PopulationManager.md) (L175)  
   _The floor's tie to the average wage (WG1) is struck once a month from last month's wages, before repriceLabour() walks them._
9. **L15836** `landManager.updateMarket(populationManager.getPopulation());` → [LandManager.updateMarket](map/LandManager.md) (L756), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _what the next parcel costs, are both inputs to everything below._
10. **L15838** `economyManager.setLandPricePerSqFt(landManager.getPricePerSqFt());` → [EconomyManager.setLandPricePerSqFt](map/EconomyManager.md) (L376), [LandManager.getPricePerSqFt](map/LandManager.md) (L634)
11. **L15839** `pushLandByRelief();` → [Game.pushLandByRelief](map/Game.md) (L11797)
12. **L15849** `pushCostOfFundsToTheDebtMarket();` → [Game.pushCostOfFundsToTheDebtMarket](map/Game.md) (L16281)  
   _THE BANK PRICES THE MONEY, BEFORE ANYTHING IS PRICED OFF IT._
13. **L15854** `economyManager.getBusinessDebtManager().setLendingOpen(` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.getBranches](map/Bank.md) (L5967), [Bank.isInsolvent](map/Bank.md) (L2038)  
   _A failed bank lends nothing._
14. **L15867** `strikeBankBonds();` → [Game.strikeBankBonds](map/Game.md) (L5464)  
   _...its bonds and its book's concentration re-read first (0.7.12), so the rule and the prices below read the book as it stands._
15. **L15868** `double growth = bank.lendingGrowthLimit();` → [Bank.lendingGrowthLimit](map/Bank.md) (L5611)
16. **L15869** `boolean keepGoingOnly = bank.lendsOnlyToKeepBorrowersGoing();` → [Bank.lendsOnlyToKeepBorrowersGoing](map/Bank.md) (L5645)
17. **L15874** `economyManager.getBusinessDebtManager().setCapitalRule(growth, keepGoingOnly, bank.leverageBinds());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Bank.leverageBinds](map/Bank.md) (L5211)  
   _...the insured mortgages with the rest while the leverage ratio binds (0.7.11, round 2): then a mortgage uses the capital the bank is short of like any loan (BusinessDebtManager, THE LANDLORDS' MOR..._
18. **L15875** `economyManager.getBusinessDebtManager().setProjectBudget(bank);` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53)
19. **L15876** `householdBalance.setCapitalRule(growth, keepGoingOnly);` → [HouseholdBalance.setCapitalRule](map/HouseholdBalance.md) (L1032)
20. **L15883** `economyManager.getBusinessDebtManager().setConcentrationCharges(concentrationCharges());` → [EconomyManager.getBusinessDebtManager](map/EconomyManager.md) (L53), [Game.concentrationCharges](map/Game.md) (L5515)  
   _...and every business's spread sits on the bank's prime (0.7.7; the city's rate until then), on the dial as it stands this month - and the landlords' insured mortgages are written and renewed at th..._
21. **L15884** `economyManager.updateBusinessCredit(bank.prime(debtManager.getPolicyRate()),` → [EconomyManager.updateBusinessCredit](map/EconomyManager.md) (L724), [Bank.prime](map/Bank.md) (L1272), [DebtManager.getPolicyRate](map/DebtManager.md) (L77), [Bank.insuredMortgageRate](map/Bank.md) (L1293)
22. **L15888** `bondMarket.strikeCoupons();` → [BondMarket.strikeCoupons](map/BondMarket.md) (L1109)  
   _...and the bonds' coupons struck on the same face the interest bills just were, by who holds each now (0.7.12)._
23. **L15893** `economyManager.chargePropertyTax();` → [EconomyManager.chargePropertyTax](map/EconomyManager.md) (L904)  
   _Property tax with the interest bill, and for the same reason: both are owed before the month's statements run, so what each sector banks is already net of them._
24. **L15897** `chargeBuildingMaintenance();` → [Game.chargeBuildingMaintenance](map/Game.md) (L9312)  
   _The repair bill on the housing stock, before EITHER statement runs - it is an expense on one of them and revenue on the other._
25. **L15902** `buyPowerFuel();` → [Game.buyPowerFuel](map/Game.md) (L6632)  
   _The fuel the utility burned last month, bought from the market before the strike banks its sellers' ledgers (PW1; buyPowerFuel()), and here, just before the haul and not after it: the plants' fuel ..._
26. **L15906** `chargeFreight();` → [Game.chargeFreight](map/Game.md) (L9261)  
   _...and the freight bill on the month's trade, for exactly the same reason: an expense on eleven sets of books and revenue on a twelfth._
27. **L15909** `outward.payCoupons(debtManager.worldRate(), foreign.getRate(), economyManager);` → [OutwardInvestment.payCoupons](map/OutwardInvestment.md) (L218), [DebtManager.worldRate](map/DebtManager.md) (L1030), [ForeignAccounts.getRate](map/ForeignAccounts.md) (L1259)  
   _...and the coupon on the dollars its businesses hold abroad, struck as a line of their profit and kept abroad: the profit tax and the dividend see it, the till pays them (HD1, 2026-10-29; HD2, 2026..._
28. **L15923** `ham.citybuildersim.sectors.Construction construction = getSectors().construction();` → [Game.getSectors](map/Game.md) (L3228)  
   _THE MONTH'S BUILDING WORK, AS THE STATEMENT WILL CARRY IT._
29. **L15924** `double constructionWorkDone = construction.getRecognisedThisMonth();`
30. **L15926** `if (construction.getFittingThisMonth() != 0) constructionWorkDone += construction.getFittingThisMonth();`  
   _...and the equipment the builders were paid to fit to standing buildings since the last strike banked its ledger (R1b): capital too, on the builders' side, once._
31. **L15935** `economyManager.strikeSectors();` → [EconomyManager.strikeSectors](map/EconomyManager.md) (L1443)  
   _EVERY SECTOR'S STATEMENT, STRUCK AND BANKED, and the month's VAT settled from the same figures between the two halves._
32. **L15937** `getMarkets().rowDrawsBeforeStrike(getSectors());` → [Game.getMarkets](map/Game.md) (L3233), [Game.getSectors](map/Game.md) (L3228)  
   _...the month's draws before the strike - the railway's diesel, its trucks', bitumen ordered between the presses - back on their sellers' rows the strike just cleared (FW5, 2026-10-25)._
33. **L15939** `settleReserve();` → [Game.settleReserve](map/Game.md) (L6664)  
   _...and the strategic reserve's month, beside the businesses it traded with (0.7.85)._
34. **L15941** `settlePublicLicences();` → [Game.settlePublicLicences](map/Game.md) (L6681)  
   _...and the licences the city's own patented works accrued last month (R2c-P), paid abroad in the same strike._
35. **L15945** `for (Sector s : getSectors().all()) {` → [Game.getSectors](map/Game.md) (L3228)  
   _...and the sales tax a business claimed back on the buildings it bought reached its till at the bank (Sector.bank()) as cash back on them, so the month's building spending is net of it (0.7.19)._
36. **L15951** `economyManager.setCityCrude(reserve.getTonnes(), reserve.getSettledImports(), reserve.getSettledExports());` → [EconomyManager.setCityCrude](map/EconomyManager.md) (L97), [StrategicReserve.getTonnes](map/StrategicReserve.md) (L81), [StrategicReserve.getSettledImports](map/StrategicReserve.md) (L101), [StrategicReserve.getSettledExports](map/StrategicReserve.md) (L102)  
   _The reserve's crude among the goods held, and what it bought and shipped among the trade (0.7.85)._
37. **L15953** `economyManager.setUtilityImports(servicesManager.getUtilitiesHandler().getFuelImported() + servicesManager.getUtiliti...` → [EconomyManager.setUtilityImports](map/EconomyManager.md) (L106), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374)  
   _...and the coal the utility bought from the world and the upkeep it paid abroad (PW1; buyPowerFuel())._
38. **L15955** `economyManager.updateNationalAccounts(` → [EconomyManager.updateNationalAccounts](map/EconomyManager.md) (L2399), [ServicesManager.getUtilitiesHandler](map/ServicesManager.md) (L374), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Crime.getGrossCost](map/Crime.md) (L452), [Education.getGrossCost](map/Education.md) (L1016), [EconomyManager.getResearchBill](map/EconomyManager.md) (L2272), [EconomyManager.getTransitBill](map/EconomyManager.md) (L2313), [EconomyManager.getCityMaintenanceBill](map/EconomyManager.md) (L1397), [LandManager.getLandSalesThisMonth](map/LandManager.md) (L636), [LandManager.getLandPurchasesThisMonth](map/LandManager.md) (L638), [EconomyManager.getTotalPropertyTax](map/EconomyManager.md) (L915)  
   _...and the plants' outside haulage, paid abroad (REV-PFR1 P2)_
39. **L16019** `monthlyMaterialImports = 0;`  
   _THE CAPITAL AND LAND ACCUMULATORS ARE NOT CLEARED HERE ANY MORE._
40. **L16020** `monthlyMaterialImportBill = 0;`
41. **L16025** `updateHouseholdAccounts();` → [Game.updateHouseholdAccounts](map/Game.md) (L4357)  
   _The households' month - and with it the bank's account fees and (0.7.19) its customers, the fees over the fee, which the branch rule in runPrivateInvestment() below reads._
42. **L16033** `motoring.month(this);` → [Motoring.month](map/Motoring.md) (L342)  
   _...AND THEY SPEND SOME OF IT ON A CAR._
43. **L16040** `getSectors().realEstate().homeMarket().month(this);` → [Game.getSectors](map/Game.md) (L3228)  
   _...AND THE HOMES CHANGE HANDS (HO1): what the month's estates, leavers and defaulters must sell, what Real Estate lists, who buys with what savings and a loan, and the charges struck for the next s..._
44. **L16048** `luxuryCounter.shop(this);` → [LuxuryCounter.shop](map/LuxuryCounter.md) (L121)  
   _...AND THEY SPEND THE REST OF IT ON SOMETHING THEY DO NOT NEED._
45. **L16057** `luxuryCounter.dine(this);` → [LuxuryCounter.dine](map/LuxuryCounter.md) (L72)  
   _...AND THE KITCHENS, right after, because they are the same kind of purchase out of the same surplus._
46. **L16061** `economyManager.settleBusinessCredit(month);` → [EconomyManager.settleBusinessCredit](map/EconomyManager.md) (L1673)  
   _Then advance the loans, take back matured principal, and lend to whichever sector the month left short._
47. **L16067** `runPrivateInvestment();` → [Game.runPrivateInvestment](map/Game.md) (L4020)  
   _Businesses get their turn: shrink first - where the bank's branches past what this month's fees cover at last month's cost close (0.7.19, runRetirement()) - then look at demand, forecast it forward..._
48. **L16069** `printStartOfMonth();` → [Game.printStartOfMonth](map/Game.md) (L16071)

## SimulationEngine.simulateMonth() - SimulationEngine.java lines 32-166 (135 lines)

1. **L33** `game.moneyHearsTheMonth();` → [Game.moneyHearsTheMonth](map/Game.md) (L1183)
2. **L68** `int siteOutput = game.workTheFittings();` → [Game.workTheFittings](map/Game.md) (L1721)  
   _...less the fittings the crews work first (R1b; Game.workTheFittings()): after the repairs, before the sites, struck here once and used for the advance and for the work the sector is paid for below._
3. **L73** `game.investorsHandAbroad();` → [Game.investorsHandAbroad](map/Game.md) (L9096)  
   _The foreign contractor's month beside the city's own (FC1; FC2): the queue at home past the threshold handed to him, and his month on his book - see Game, THE FOREIGN CREWS._
4. **L74** `Game.ForeignOffer foreign = game.foreignCrewsOffer();` → [Game.foreignCrewsOffer](map/Game.md) (L9032)
5. **L78** `game.getBusinessInvestment().beforeSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L3943)  
   _His points are in the month the sites take, and not on a rushed site's overtime (FC1b): his crews are not the city's._
6. **L79** `java.util.List<BuildingManager.Completion> opened = buildingManager.advanceConstruction(siteOutput + foreign.points()...` → [BuildingManager.advanceConstruction](map/BuildingManager.md) (L5912)
7. **L80** `game.getBusinessInvestment().afterSitesAdvance();` → [Game.getBusinessInvestment](map/Game.md) (L3943)
8. **L81** `game.recordCompletions(opened);` → [Game.recordCompletions](map/Game.md) (L17488)
9. **L84** `game.fitWhatFinished(opened);` → [Game.fitWhatFinished](map/Game.md) (L1379)  
   _...and what the buildings that opened come with (R1b): in a city founded the 1900 way, only the equipment that pays for a new building; nothing in a city founded the default way, where every buildi..._
10. **L100** `game.getRecipes().apply(game);   // the ways the buildings run, at the counts the month leaves (R1c): first, the stea...` → [Game.getRecipes](map/Game.md) (L1253)  
   _...AND THE 1900 FORMS AT REST (R1b; R1's stranger's review, 2026-11-05): the shares the counts set, said again now that the month has changed the counts' weights._
11. **L101** `game.getEquipmentForms().apply(game);` → [Game.getEquipmentForms](map/Game.md) (L1259)  
   _the ways the buildings run, at the counts the month leaves (R1c): first, the steam form below weighs each building by its electricity_
12. **L109** `game.drawSiteMaterials(buildingManager.takeMaterialsDue());` → [Game.drawSiteMaterials](map/Game.md) (L10524), [BuildingManager.takeMaterialsDue](map/BuildingManager.md) (L6041)  
   _...and the material that work drew on, bought now, and the work itself recognised on the same figure the sites advanced by._
13. **L113** `double overtime = buildingManager.getOvertimePoints();` → [BuildingManager.getOvertimePoints](map/BuildingManager.md) (L6197)  
   _The site output the crews had: what the sites were left after the repairs, and - on the city's rushed sites (0.7.22) - the hours they worked over it, or the hours a tired crew lost._
14. **L114** `double ownMonth = overtime == 0 ? siteOutput : siteOutput + overtime;`
15. **L116** `game.settleForeignCrews(foreign, buildingManager.getPointsBuilt() - Math.max(0, ownMonth));` → [Game.settleForeignCrews](map/Game.md) (L9055), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6057)  
   _...and the contractor is paid for what the sites took past the city's own month (FC1)._
16. **L118** `game.settleCrewsOnSites();` → [Game.settleCrewsOnSites](map/Game.md) (L9238)  
   _...and the crews on the sites handed them (FC2b), billed as FC1's are; their points are not in getPointsBuilt()._
17. **L119** `game.recogniseSiteWork(buildingManager.takeRevenueDue(), buildingManager.getPointsBuilt(),` → [Game.recogniseSiteWork](map/Game.md) (L10632), [BuildingManager.takeRevenueDue](map/BuildingManager.md) (L8456), [BuildingManager.getPointsBuilt](map/BuildingManager.md) (L6057)
18. **L125** `game.settleSiteContracts(buildingManager.takeContractsDue());` → [Game.settleSiteContracts](map/Game.md) (L10572), [BuildingManager.takeContractsDue](map/BuildingManager.md) (L8465)  
   _...and each owner pays the material its work drew at the price it was drawn at, less what its quote allowed (0.7.19): the escalation clause, settled on the same month's work._
19. **L130** `game.settleConstructionControl(buildingManager.takeControlEvents());` → [Game.settleConstructionControl](map/Game.md) (L11287), [BuildingManager.takeControlEvents](map/BuildingManager.md) (L6190)  
   _...and what the player's hand on the queue left (0.7.22): the overtime on the city's rushed sites paid and paid out as wages, a cancelled order's refund, and a finished demolition's material and gr..._
20. **L139** `servicesManager.updateInfrastructure();` → [ServicesManager.updateInfrastructure](map/ServicesManager.md) (L269)  
   _Roads, before anything reads them._
21. **L146** `updatePopulation(game);` → [SimulationEngine.updatePopulation](map/SimulationEngine.md) (L168)  
   _Recount the posts and refresh the wage arrays._
22. **L162** `game.advanceDemographics();` → [Game.advanceDemographics](map/Game.md) (L16740)  
   _THE POPULATION STEP._
23. **L164** `updateEconomy(game);` → [SimulationEngine.updateEconomy](map/SimulationEngine.md) (L182)
24. **L165** `updateServices(game);` → [SimulationEngine.updateServices](map/SimulationEngine.md) (L255)

## SimulationEngine.updatePopulation() - SimulationEngine.java lines 168-180 (13 lines)

1. **L173** `game.strikeBuildersCrews();` → [Game.strikeBuildersCrews](map/Game.md) (L8903)  
   _The builders strike their crews before the posts are counted (0.7.17): the work ahead says how many of their posts they offer, and the labour market fills what is offered._
2. **L174** `game.updatePopulation();` → [Game.updatePopulation](map/Game.md) (L16590)
3. **L175** `populationManager.updateJobs(game.getJobs());` → [PopulationManager.updateJobs](map/PopulationManager.md) (L124), [Game.getJobs](map/Game.md) (L16603)
4. **L178** `game.repriceLabour();` → [Game.repriceLabour](map/Game.md) (L18394)  
   _Between these two on purpose: the market prices against this month's posts, and the wage bill below multiplies by the price it sets._
5. **L179** `populationManager.UpdateTotalWagePerType();` → [PopulationManager.UpdateTotalWagePerType](map/PopulationManager.md) (L376)

## Game.advanceDemographics() - Game.java lines 16740-17321 (582 lines)

> Ages the city, moves people in and out, and rebuilds the households.

1. **L16745** `migration.recordWages(populationManager.getStaffedWagePerTier(),` → [Migration.recordWages](map/Migration.md) (L705), [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280), [PriceIndex.getIndex](map/PriceIndex.md) (L581)  
   _In REAL terms - see Migration.recordWages()._
2. **L16759** `double[] fill = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _WHAT THE HEALTH SERVICE COULD ACTUALLY DO THIS MONTH, measured before anybody ages, is born, dies or moves._
3. **L16760** `double childcareCoverage = careCoverage(CareType.CHILDCARE, fill);` → [Game.careCoverage](map/Game.md) (L17380)
4. **L16761** `double seniorCoverage    = careCoverage(CareType.SENIOR, fill);` → [Game.careCoverage](map/Game.md) (L17380)
5. **L16762** `double generalCoverage   = careCoverage(CareType.GENERAL, fill);` → [Game.careCoverage](map/Game.md) (L17380)
6. **L16763** `double generalCapacity   =` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9524)
7. **L16765** `double servedThisMonth   = cohorts.total();` → [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
8. **L16779** `double[] affordable = new double[CareType.values().length];`  
   _...AND WHAT THE PRICE AT THE DOOR TAKES OFF IT (2026-09-19)._
9. **L16780** `java.util.Arrays.fill(affordable, 1);`
10. **L16781** `for (CareType care : CareType.values()) {` → [Game.careAffordability](map/Game.md) (L17399)
11. **L16784** `childcareCoverage *= affordable[CareType.CHILDCARE.ordinal()];`
12. **L16785** `seniorCoverage    *= affordable[CareType.SENIOR.ordinal()];`
13. **L16786** `generalCoverage   *= affordable[CareType.GENERAL.ordinal()];`
14. **L16789** `healthcare.noteCoverage(childcareCoverage, generalCoverage, seniorCoverage);` → [Healthcare.noteCoverage](map/Healthcare.md) (L646)  
   _...and the service keeps the three, so a screen shows the coverage the month read rather than one it worked out from the beds._
15. **L16801** `MedicalRows medicalRows = medicalRows();` → [Game.medicalRows](map/Game.md) (L1596)  
   _...AND THE MEDICINE THE CITY KNOWS (R2f, research-design Q17)._
16. **L16802** `sickness.setMedicine(medicalRows, month, generalCoverage);` → [Sickness.setMedicine](map/Sickness.md) (L241)
17. **L16805** `double[] served = new double[CareType.values().length];`  
   _What the beds could do; the service takes the priced-out off it._
18. **L16806** `for (CareType care : CareType.values()) {` → [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9524)
19. **L16820** `generalCapacity = served[CareType.GENERAL.ordinal()]`  
   _...AND WHAT THE SICK RATE READS IS THE PEOPLE TREATED, not the beds built: the people the beds could take, less the ones the fee turned away, over the people._
20. **L16833** `double[] mortalityFactors = Healthcare.mortalityFactors(` → [Healthcare.mortalityFactors](map/Healthcare.md) (L406)  
   _BOTH ENDS OF A LIFE, and now the beginning of one too._
21. **L16844** `double[] unhousedByBand = families.unhousedPeopleByBand();` → [FamilyModel.unhousedPeopleByBand](map/FamilyModel.md) (L345)  
   _THE UNHOUSED AND THE ORPHANS DIE SOONER (2026-09-11)._
22. **L16845** `unhousedByBand[AgeBand.ADULT.ordinal()] += unemployment.getUnhoused();` → [Unemployment.getUnhoused](map/Unemployment.md) (L152)
23. **L16846** `double[] orphansByBand = new double[AgeBand.values().length];`
24. **L16847** `double[] inBand = new double[AgeBand.values().length];`
25. **L16848** `for (AgeBand b : AgeBand.values()) {` → [FamilyModel.getOrphans](map/FamilyModel.md) (L262), [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
26. **L16852** `double[] careFactors = mortalityFactors;`
27. **L16853** `mortalityFactors = Unemployment.blendMortality(mortalityFactors,` → [Unemployment.blendMortality](map/Unemployment.md) (L490), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
28. **L16865** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L878), [CausesOfDeath.baseFactor](map/CausesOfDeath.md) (L735)  
   _...AND TODAY'S CAUSES' HISTORY (MED2)._
29. **L16878** `if (!sickness.isSeeded()) {` → [Sickness.isSeeded](map/Sickness.md) (L416), [Sickness.seed](map/Sickness.md) (L342), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _...AND THE PEOPLE WHO STAYED SICK (2026-09-11)._
30. **L16882** `double[] illness = sickness.deathRates();` → [Sickness.deathRates](map/Sickness.md) (L276)
31. **L16889** `double[] violence = new double[AgeBand.values().length];`  
   _...AND THE PEOPLE VIOLENCE KILLED (2026-09-11)._
32. **L16890** `double adultsBefore = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)
33. **L16891** `violence[AgeBand.ADULT.ordinal()] = adultsBefore > 0` → [Crime.getKilled](map/Crime.md) (L413)
34. **L16911** `double[][] causeRates = causesOfDeath.rates(month, inBand, mortalityFactors,` → [CausesOfDeath.rates](map/CausesOfDeath.md) (L903), [Game.getWaterRatio](map/Game.md) (L3219), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6022), [Health.getOutbreakSeverity](map/Health.md) (L364), [PopulationCohorts.getLastBirths](map/PopulationCohorts.md) (L134)  
   _...AND WHAT THEY DIE OF (R0b)._
35. **L16914** `double[] causeTotals = CausesOfDeath.bandTotals(causeRates);` → [CausesOfDeath.bandTotals](map/CausesOfDeath.md) (L533)
36. **L16916** `for (AgeBand b : AgeBand.values()) {` → [CausesOfDeath.isHeldOff](map/CausesOfDeath.md) (L878), [CausesOfDeath.keptFactor](map/CausesOfDeath.md) (L510)  
   _...held off for a harness fixture (R0b call 7): no cause, and the swing whole._
37. **L16921** `cohorts.advanceMonth(mortalityFactors, illness, violence, causeTotals,` → [PopulationCohorts.advanceMonth](map/PopulationCohorts.md) (L242), [Healthcare.birthFactor](map/Healthcare.md) (L425)
38. **L16924** `causesOfDeath.book(month, causeRates, cohorts.getCauseDeaths(),` → [CausesOfDeath.book](map/CausesOfDeath.md) (L982), [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154), [CausesOfDeath.baseDeaths](map/CausesOfDeath.md) (L810)  
   _MED2: the base's dead named too, by the shares the factor was struck at._
39. **L16926** `sickness.setLastDeaths(cohorts.getIllnessDeaths());` → [Sickness.setLastDeaths](map/Sickness.md) (L448), [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
40. **L16930** `double[] dyingByBand = new double[AgeBand.values().length];`  
   _Who among them were orphans, and who had no home - for the running totals on the graphs._
41. **L16931** `for (AgeBand b : AgeBand.values()) dyingByBand[b.ordinal()] = cohorts.getDying(b);` → [PopulationCohorts.getDying](map/PopulationCohorts.md) (L143)
42. **L16932** `double[] spreadDead = cohorts.getIllnessDeaths();` → [PopulationCohorts.getIllnessDeaths](map/PopulationCohorts.md) (L140)
43. **L16933** `double[] killedDead = cohorts.getKilled();` → [PopulationCohorts.getKilled](map/PopulationCohorts.md) (L145)
44. **L16934** `double[] causedDead = cohorts.getCauseDeaths();` → [PopulationCohorts.getCauseDeaths](map/PopulationCohorts.md) (L154)
45. **L16935** `for (int b = 0; b < spreadDead.length; b++) spreadDead[b] += killedDead[b] + causedDead[b];`
46. **L16936** `double[] outsideDead = Unemployment.attributeDeaths(careFactors,` → [Unemployment.attributeDeaths](map/Unemployment.md) (L526), [Healthcare.mortalityFactors](map/Healthcare.md) (L406)
47. **L16939** `lastOrphanDeaths = outsideDead[0];`
48. **L16940** `lastUnhousedDeaths = outsideDead[1];`
49. **L16947** `cohorts.leave(AgeBand.ADULT, unemployment.takeEvicted());` → [PopulationCohorts.leave](map/PopulationCohorts.md) (L522), [Unemployment.takeEvicted](map/Unemployment.md) (L218)  
   _...AND THE EVICTED WHO GIVE UP ON THE CITY LEAVE._
50. **L16950** `lastAdultMortality = AgeBand.monthlyFromAnnual(` → [AgeBand.monthlyFromAnnual](map/AgeBand.md) (L172)  
   _Kept for the skills step below: the graduates die at the rate the adults do, and that rate depends on the clinics._
51. **L16964** `double adultsAlreadyHere = cohorts.get(AgeBand.ADULT);` → [PopulationCohorts.get](map/PopulationCohorts.md) (L133)  
   _Who works this month: the adults who were already living here, read off before migration moves anybody._
52. **L16971** `HouseholdBalance.BankruptcyDepartures discharged = householdBalance.prepareBankruptcyDepartures(cohorts);` → [HouseholdBalance.prepareBankruptcyDepartures](map/HouseholdBalance.md) (L5790)  
   _The families the bank discharged last month are leaving._
53. **L16972** `migration.setBankruptcyDepartures(discharged.people());` → [Migration.setBankruptcyDepartures](map/Migration.md) (L1052)
54. **L16982** `double askedBurden = getSectors().realEstate().housingMarket().askedBurden(this, households.getDisposableIncome());` → [Game.getSectors](map/Game.md) (L3228), [HouseholdAccounts.getDisposableIncome](map/HouseholdAccounts.md) (L432)  
   _...and what a flat costs here, which is a PULL rather than a push and so is set in the same place for a different reason._
55. **L16983** `migration.setRentBurden(Double.isFinite(askedBurden) ? askedBurden : households.getRentBurden());` → [Migration.setRentBurden](map/Migration.md) (L325), [HouseholdAccounts.getRentBurden](map/HouseholdAccounts.md) (L479)
56. **L16987** `migration.setCrimeVsCanada(crime.getRateVsCanada());` → [Migration.setCrimeVsCanada](map/Migration.md) (L368), [Crime.getRateVsCanada](map/Crime.md) (L436)  
   _...and what last month's crime says about living here._
57. **L16992** `migration.setDoors(buildingManager.homesBySize());` → [Migration.setDoors](map/Migration.md) (L932), [BuildingManager.homesBySize](map/BuildingManager.md) (L8995)  
   _...and the doors standing today, which the room the placement has left is asked against (0.7.17): arrivals are bounded by it._
58. **L16993** `getSectors().realEstate().housingMarket().prepareMigration(this);` → [Game.getSectors](map/Game.md) (L3228)
59. **L16997** `migration.setYearMix(foundedUnfitted() ? ArrivalMix.at(month) : null);` → [Migration.setYearMix](map/Migration.md) (L1277), [Game.foundedUnfitted](map/Game.md) (L1269), [ArrivalMix.at](map/ArrivalMix.md) (L145)  
   _...and, in a city founded the 1900 way, what the world's movers hold this year (R0d; ArrivalMix): the skills the month's arrivals are drawn from._
60. **L16999** `double netMigration = migration.monthlyNet(` → [Migration.monthlyNet](map/Migration.md) (L945), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137), [Game.getHouseholdCapacity](map/Game.md) (L16594), [BuildingManager.getTotalHomes](map/BuildingManager.md) (L8984), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)
61. **L17013** `discharged = householdBalance.limitBankruptcyDepartures(discharged, migration.getLastBankruptcyDepartures());` → [HouseholdBalance.limitBankruptcyDepartures](map/HouseholdBalance.md) (L5820), [Migration.getLastBankruptcyDepartures](map/Migration.md) (L1056)
62. **L17014** `cohorts.migrate(netMigration, discharged);` → [PopulationCohorts.migrate](map/PopulationCohorts.md) (L463)
63. **L17016** `population = populationManager.applyPopulation(` → [PopulationManager.applyPopulation](map/PopulationManager.md) (L119), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
64. **L17028** `applyMigrationSkills();` → [Game.applyMigrationSkills](map/Game.md) (L18428)  
   _AND THE SKILLS MOVE WITH THE PEOPLE._
65. **L17030** `double[] jobsByTier = new double[PayTier.values().length];`
66. **L17031** `double[] fillRate = populationManager.getJobFillRate();` → [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
67. **L17032** `long[] posts = populationManager.getJobs();` → [PopulationManager.getJobs](map/PopulationManager.md) (L1282)
68. **L17034** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
69. **L17046** `double[] postsByTier = new double[PayTier.values().length];`  
   _WHO IS OUT OF WORK, AND WHO THEY WERE._
70. **L17047** `double[] wageByTier = new double[PayTier.values().length];`
71. **L17048** `double[] staffedWage = populationManager.getStaffedWagePerTier();` → [PopulationManager.getStaffedWagePerTier](map/PopulationManager.md) (L280)
72. **L17049** `for (JobType type : JobType.values()) {` → [PayTier.of](map/PayTier.md) (L116)
73. **L17052** `for (int t = 0; t < wageByTier.length; t++) {`
74. **L17068** `double officers = buildingManager.getStaffedSafetyCapacity(SafetyType.POLICE, fill);` → [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9604)  
   _CRIME, AND WHO GOES TO PRISON FOR IT (2026-09-11)._
75. **L17069** `double[] offenderWeight = new double[householdBalance.cellCount()];` → [HouseholdBalance.cellCount](map/HouseholdBalance.md) (L1363)
76. **L17070** `Crime.Causes causes = offending.causes(this, Crime.coverageOf(officers, cohorts.total()), offenderWeight);` → [Offending.causes](map/Offending.md) (L54), [Crime.coverageOf](map/Crime.md) (L245), [PopulationCohorts.total](map/PopulationCohorts.md) (L193)
77. **L17071** `crime.advanceMonth(causes, cohorts.total(), officers,` → [Crime.advanceMonth](map/Crime.md) (L287), [PopulationCohorts.total](map/PopulationCohorts.md) (L193), [BuildingManager.getStaffedSafetyCapacity](map/BuildingManager.md) (L9604), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Game.unskilledWage](map/Game.md) (L17737)
78. **L17079** `unemployment.imprison(crime.getPressure() > 0` → [Unemployment.imprison](map/Unemployment.md) (L244), [Crime.getPressure](map/Crime.md) (L385), [Crime.getAdmitted](map/Crime.md) (L425)  
   _Who went in: out of the pool by the pool's share of the pressure, group by group; the rest leave the families, by the labour market's own identity, when the supply shrinks by them below._
79. **L17081** `populationManager.setImprisoned(crime.prisoners());` → [PopulationManager.setImprisoned](map/PopulationManager.md) (L900), [Crime.prisoners](map/Crime.md) (L370)
80. **L17083** `double ownerAdults = ownerAdultsWanted();` → [Game.ownerAdultsWanted](map/Game.md) (L17333)  
   _The owner families take no job (BO1): two adults a company with a family, at most a share of the adults (BO1-S)._
81. **L17084** `populationManager.setOwners(ownerAdults);` → [PopulationManager.setOwners](map/PopulationManager.md) (L905)
82. **L17085** `offending.steal(this, offenderWeight);` → [Offending.steal](map/Offending.md) (L140)
83. **L17087** `double outOfWork = populationManager.getUnemployed();` → [PopulationManager.getUnemployed](map/PopulationManager.md) (L1255)
84. **L17088** `double studying = populationManager.getStudyingTotal();` → [PopulationManager.getStudyingTotal](map/PopulationManager.md) (L911)
85. **L17089** `unemployment.setRetiringShare(cohorts.promotedShare(AgeBand.ADULT));   // HS2` → [Unemployment.setRetiringShare](map/Unemployment.md) (L290), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161)
86. **L17090** `unemployment.advanceMonth(outOfWork, jobsByTier, postsByTier, wageByTier,` → [Unemployment.advanceMonth](map/Unemployment.md) (L306), [Game.unskilledWage](map/Game.md) (L17737), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _HS2_
87. **L17094** `unemployment.noteArrivals(migration.getLastArrivals() * cohorts.share(AgeBand.ADULT));` → [Unemployment.noteArrivals](map/Unemployment.md) (L285), [Migration.getLastArrivals](map/Migration.md) (L594), [PopulationCohorts.share](map/PopulationCohorts.md) (L169)  
   _The month's adult arrivals look for work next month._
88. **L17105** `families.rebuild(cohorts, jobsByTier, crime.prisoners(), outOfWork + studying, ownerAdults);` → [FamilyModel.rebuild](map/FamilyModel.md) (L477), [Crime.prisoners](map/Crime.md) (L370)  
   _...and the owner families: two adults a company with a family, outside the families too (BO1), the same adults as above._
89. **L17106** `families.setSeekers(unemployment.getHoused(), studying);` → [FamilyModel.setSeekers](map/FamilyModel.md) (L277), [Unemployment.getHoused](map/Unemployment.md) (L155)
90. **L17110** `householdBalance.setGraduates(education.getFinished());` → [HouseholdBalance.setGraduates](map/HouseholdBalance.md) (L5713), [Education.getFinished](map/Education.md) (L1075)  
   _The student body above is last month's education step, and so are the ones who finished: they leave it with their loans at this month's census._
91. **L17113** `householdBalance.setFlows(cohorts);` → [HouseholdBalance.setFlows](map/HouseholdBalance.md) (L2697)  
   _...and the month's flows, the pyramid's own (HS1): who retired, died and left carries their money at this month's census, before the pool._
92. **L17117** `families.beginTypedHousing(buildingManager.homesBySize());` → [FamilyModel.beginTypedHousing](map/FamilyModel.md) (L1830), [BuildingManager.homesBySize](map/BuildingManager.md) (L8995)  
   _One quote and clearing: suitable affordable moves first, then explicit emergency crowding and actually placed sharing groups (RES3)._
93. **L17118** `businessInvestment.setFamilies(families);` → [BusinessInvestment.setFamilies](map/BusinessInvestment.md) (L1676)
94. **L17119** `businessInvestment.setBank(bank);` → [BusinessInvestment.setBank](map/BusinessInvestment.md) (L1681)
95. **L17120** `clearTypedHousing();` → [Game.clearTypedHousing](map/Game.md) (L17654)
96. **L17158** `healthcare.setFeeScale(economyManager.getTaxPolicy().getHealthFeeScale());` → [Healthcare.setFeeScale](map/Healthcare.md) (L161), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's fee scale (2026-09-19), and with the share of each kind of care's people who could pay - see Healthcare.advanceMonth()._
97. **L17159** `healthcare.advanceMonth(` → [Healthcare.advanceMonth](map/Healthcare.md) (L483), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9690), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9779), [PopulationCohorts.getLastDeaths](map/PopulationCohorts.md) (L135), [Game.burialShare](map/Game.md) (L17462), [BuildingManager.getCareCapacity](map/BuildingManager.md) (L9487), [BuildingManager.getStaffedCareCapacity](map/BuildingManager.md) (L9524)
98. **L17169** `economyManager.setHealthcare(healthcare.getGrossCost(), healthcare.getFees());` → [EconomyManager.setHealthcare](map/EconomyManager.md) (L2234), [Healthcare.getGrossCost](map/Healthcare.md) (L730), [Healthcare.getFees](map/Healthcare.md) (L732)
99. **L17184** `tellTheSchoolsTheirPrices(economyManager.getTaxPolicy());` → [Game.tellTheSchoolsTheirPrices](map/Game.md) (L4417), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _At the player's tuition scale (2026-09-21), told here as the clinic's scale is above, so the fees this step charges are this month's - kind by kind since 0.7.6, each school at its own price._
100. **L17185** `education.advanceMonth(` → [Education.advanceMonth](map/Education.md) (L560), [BuildingManager.getStaffedEducationPlaces](map/BuildingManager.md) (L9567), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9690), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9779), [PopulationCohorts.promotedShare](map/PopulationCohorts.md) (L161), [Migration.getLastDepartures](map/Migration.md) (L601)
101. **L17204** `for (EducationType kind : EducationType.values()) {` → [Education.setCostOf](map/Education.md) (L1050), [BuildingManager.getSchoolPayroll](map/BuildingManager.md) (L9741), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getSchoolUpkeep](map/BuildingManager.md) (L9754)  
   _...AND WHAT EACH KIND OF SCHOOL COST (0.7.6), for the Schools page's row per kind: the same payroll and upkeep the total above was struck from, narrowed to the buildings teaching each course, at th..._
102. **L17211** `populationManager.applyBandFlow(education.getGraduates());` → [PopulationManager.applyBandFlow](map/PopulationManager.md) (L1131), [Education.getGraduates](map/Education.md) (L923)
103. **L17214** `if (foundedUnfitted()) populationManager.apprentice(cohorts.getPromoted(AgeBand.TEEN), ArrivalMix.tradeShareAt(getMon...` → [Game.foundedUnfitted](map/Game.md) (L1269), [PopulationManager.apprentice](map/PopulationManager.md) (L1165), [PopulationCohorts.getPromoted](map/PopulationCohorts.md) (L137), [ArrivalMix.tradeShareAt](map/ArrivalMix.md) (L170), [Game.getMonth](map/Game.md) (L1173), [Education.getNewDiplomas](map/Education.md) (L942)  
   _...and in a city founded the 1900 way the young who came of age learn the year's trade at work (R1g; PopulationManager, THE APPRENTICES)._
104. **L17215** `populationManager.addLicences(education.getLicences());` → [PopulationManager.addLicences](map/PopulationManager.md) (L1057), [Education.getLicences](map/Education.md) (L939)
105. **L17218** `populationManager.setStudying(education.getStudying());` → [PopulationManager.setStudying](map/PopulationManager.md) (L910), [Education.getStudying](map/Education.md) (L762)  
   _And whoever is in a lecture theatre is out of the labour supply until they come out of it - see PopulationManager.workforceByBand()._
106. **L17221** `populationManager.trimLicencesToBand();` → [PopulationManager.trimLicencesToBand](map/PopulationManager.md) (L1099)  
   _A licence holder is a graduate first, and the graduate count has just moved._
107. **L17223** `economyManager.setEducation(education.getGrossCost(), education.getFees());` → [EconomyManager.setEducation](map/EconomyManager.md) (L2243), [Education.getGrossCost](map/Education.md) (L1016), [Education.getFees](map/Education.md) (L1024)
108. **L17232** `settleResearchBill(fill);` → [Game.settleResearchBill](map/Game.md) (L1534)  
   _...AND THE RESEARCH (R3): beside the schools because their staff are its faculty and its room, at the same wages and fill they were paid at._
109. **L17233** `workTheResearch(fill);` → [Game.workTheResearch](map/Game.md) (L1556)
110. **L17239** `crime.setCosts(` → [Crime.setCosts](map/Crime.md) (L362), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9690), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9779)  
   _6c._
111. **L17243** `economyManager.setSafety(crime.getGrossCost());` → [EconomyManager.setSafety](map/EconomyManager.md) (L2256), [Crime.getGrossCost](map/Crime.md) (L452)
112. **L17276** `getInfrastructureManager().setCommute(householdBalance.captiveShare(),` → [Game.getInfrastructureManager](map/Game.md) (L3238), [HouseholdBalance.captiveShare](map/HouseholdBalance.md) (L3873), [Motoring.journeyFuel](map/Motoring.md) (L264)  
   _...AT THE PUMP SINCE 0.7.83 (batch O6): the forecourts' price on the sign, and the drivers' litres bought from them (sectors.Retail, THE FORECOURTS)._
113. **L17278** `servicesManager.updateTransitFare(economyManager.getTaxPolicy().getTransitFare());` → [ServicesManager.updateTransitFare](map/ServicesManager.md) (L325), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)
114. **L17279** `motoring.drawFuel(this, getInfrastructureManager().getDrivers() * TaxPolicy.JOURNEYS_A_MONTH);` → [Motoring.drawFuel](map/Motoring.md) (L289), [Game.getInfrastructureManager](map/Game.md) (L3238)
115. **L17284** `if (homeFuel.isOn() \|\| homeFuel.hasSale()) homeFuel.strike(this, homeFuelHomes());` → [HomeFuel.isOn](map/HomeFuel.md) (L78), [HomeFuel.hasSale](map/HomeFuel.md) (L81), [HomeFuel.strike](map/HomeFuel.md) (L98), [Game.homeFuelHomes](map/Game.md) (L4938)  
   _...and the homes' lamp oil and coal (R0c, the home form; HomeFuel): the homes that light with a lamp and heat with a stove ask Retail for their month's JET and THERMAL_COAL, drawn and sold at the p..._
116. **L17288** `economyManager.setTransit(` → [EconomyManager.setTransit](map/EconomyManager.md) (L2309), [BuildingManager.getCategoryPayroll](map/BuildingManager.md) (L9690), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9779), [Game.portsBill](map/Game.md) (L9283), [Game.getInfrastructureManager](map/Game.md) (L3238), [EconomyManager.getTaxPolicy](map/EconomyManager.md) (L54)  
   _...AND THE PORTS' REPAIRS (0.7.86, batch O9; the dockers left it in FR3 for Freight's payroll): a terminal's upkeep added to the bill, nothing with no terminal (star O9-2)._
117. **L17296** `economyManager.setTransitUpkeep(buildingManager.getUpkeepByCategory(BuildingType.INFRASTRUCTURE) + portsBill());` → [EconomyManager.setTransitUpkeep](map/EconomyManager.md) (L2319), [BuildingManager.getUpkeepByCategory](map/BuildingManager.md) (L9779), [Game.portsBill](map/Game.md) (L9283)  
   _...and the upkeep part of that bill, which the treasury pays Business Services (HL1; buyUpkeep()), the rest being the crews' wages._
118. **L17302** `health.advanceMonth(generalCapacity, servedThisMonth, month,` → [Health.advanceMonth](map/Health.md) (L181), [Healthcare.getUnburied](map/Healthcare.md) (L757), [HouseholdBalance.getHungerRate](map/HouseholdBalance.md) (L6022), [Game.unhousedShareOfCity](map/Game.md) (L17362), [Crime.getInjuredShare](map/Crime.md) (L416)  
   _7._
119. **L17319** `sickness.advanceMonth(health.getSickRate(), health.getSickRateWithoutInfluenza(),` → [Sickness.advanceMonth](map/Sickness.md) (L292), [Health.getSickRate](map/Health.md) (L334), [Health.getSickRateWithoutInfluenza](map/Health.md) (L337)  
   _8._

## SimulationEngine.updateEconomy() - SimulationEngine.java lines 182-253 (72 lines)

1. **L185** `economyManager.setTotalJobs(populationManager.getTotalJobs());` → [EconomyManager.setTotalJobs](map/EconomyManager.md) (L82), [PopulationManager.getTotalJobs](map/PopulationManager.md) (L137)  
   _TBE_
2. **L186** `economyManager.setPopulation(populationManager.getPopulation());` → [EconomyManager.setPopulation](map/EconomyManager.md) (L83), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)
3. **L187** `economyManager.setHouseholds(buildingManager.getTotalHouseCapacity());` → [EconomyManager.setHouseholds](map/EconomyManager.md) (L84), [BuildingManager.getTotalHouseCapacity](map/BuildingManager.md) (L9023)
4. **L188** `economyManager.setOccupiedHomes(game.getFamilies().homesNeeded());` → [EconomyManager.setOccupiedHomes](map/EconomyManager.md) (L546), [Game.getFamilies](map/Game.md) (L16699)
5. **L194** `economyManager.setHouseholdCount(game.getFamilies().totalHouseholds());` → [EconomyManager.setHouseholdCount](map/EconomyManager.md) (L543), [Game.getFamilies](map/Game.md) (L16699)  
   _The two inputs to the rent price, which is a market now._
6. **L197** `economyManager.setHousingSeekers(game.getFamilies().studioSeekers(),` → [EconomyManager.setHousingSeekers](map/EconomyManager.md) (L547), [Game.getFamilies](map/Game.md) (L16699)  
   _...and the same count split into the two segments the rent market now prices separately._
7. **L201** `economyManager.setMarginalHousingCost(game.marginalHousingCost());` → [EconomyManager.setMarginalHousingCost](map/EconomyManager.md) (L544), [Game.marginalHousingCost](map/Game.md) (L22196)
8. **L203** `economyManager.setSeniors(game.getCohorts().get(AgeBand.SENIOR)` → [EconomyManager.setSeniors](map/EconomyManager.md) (L2344), [Game.getCohorts](map/Game.md) (L16698)
9. **L209** `economyManager.updateJobFillRate(populationManager.getJobFillRate());` → [EconomyManager.updateJobFillRate](map/EconomyManager.md) (L115), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)  
   _The fill first: every sector's payroll is discounted by it, so it has to be current before the wages are set._
10. **L210** `economyManager.updateWages(` → [EconomyManager.updateWages](map/EconomyManager.md) (L127), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238), [BuildingManager.getJobArrayByName](map/BuildingManager.md) (L9867)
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
20. **L246** `economyManager.setRoadRatio(game.getInfrastructureManager(), buildingManager);` → [EconomyManager.setRoadRatio](map/EconomyManager.md) (L203), [Game.getInfrastructureManager](map/Game.md) (L3238)  
   _THE ROAD, PER SECTOR, AND IT HAS TO BE THE SAME CALL AS ON THE LOAD PATH._
21. **L249** `economyManager.setHealthRatio(game.getHealth().getWorkRatio());` → [EconomyManager.setHealthRatio](map/EconomyManager.md) (L231), [Game.getHealth](map/Game.md) (L16715)  
   _The fourth ratio._
22. **L250** `economyManager.updateEcon();` → [EconomyManager.updateEcon](map/EconomyManager.md) (L1920)

## SimulationEngine.updateServices() - SimulationEngine.java lines 255-262 (8 lines)

1. **L256** `servicesManager.updateServiceWages(populationManager.getWagesPerType());` → [ServicesManager.updateServiceWages](map/ServicesManager.md) (L348), [PopulationManager.getWagesPerType](map/PopulationManager.md) (L238)
2. **L257** `servicesManager.updateJobFillRate(populationManager.getJobFillRate());` → [ServicesManager.updateJobFillRate](map/ServicesManager.md) (L366), [PopulationManager.getJobFillRate](map/PopulationManager.md) (L1217)
3. **L260** `servicesManager.setPopulation(populationManager.getPopulation());` → [ServicesManager.setPopulation](map/ServicesManager.md) (L443), [PopulationManager.getPopulation](map/PopulationManager.md) (L141)  
   _must precede updateServices(): the residents' draw is part of the water demand the ratio is computed against_
4. **L261** `servicesManager.updateServices();` → [ServicesManager.updateServices](map/ServicesManager.md) (L137)

## Game.run() - Game.java lines 738-749 (12 lines)

1. **L739** `boolean starting = !initialized;`
2. **L740** `if (starting) {` → [Game.layTheLadder](map/Game.md) (L1339), [Game.basketHearsTheYear](map/Game.md) (L18091)
3. **L744** `initialize();` → [Game.initialize](map/Game.md) (L751)
4. **L745** `foundingBank();` → [Game.foundingBank](map/Game.md) (L895)
5. **L746** `foundingYard();` → [Game.foundingYard](map/Game.md) (L981)
6. **L747** `if (starting && founding.isUnfitted()) unfitTheFounding();` → [Founding.isUnfitted](map/Founding.md) (L480), [Game.unfitTheFounding](map/Game.md) (L1278)
7. **L748** `if (starting) foundOnGold();` → [Game.foundOnGold](map/Game.md) (L1303)

