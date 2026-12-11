# ME2 notes: the manual's edition

Docs only, untagged. Published as Version 23, `1796956099-dfc2`, on
10 December 2026; the publication and pull both matched the checked output.
The edition follows `ME2.md` and folds in WG1-M. No model, save, harness, screen
or generated manual file has been edited by Codex.

## Source and scope

Started on `batch/ME2`, main `98a7b0ab5`, build 0.9.310. `git fetch origin` and
`git merge origin/main` reported up to date. The last manual commit is ME1's
`48ed06530`: Version 22, `1794279014-df0c`, was the latest publication when the
edition was built. Its input was `docs/manual.html`, copied to
`target/ME2/manual-before.html`; the current generated file is the Version 23 pull.
The frozen Version 22 input is 1,189,494 bytes, UTF-8 LF, SHA256
`4c9e70845d42ea4a36b718bdb2140d59c7d73b1e2ad315704262eeb95d22aca7`.
Removing only ManualToMarkdown's standalone wrapper gives ME1's recorded
1,189,331-byte published page, SHA256
`f9a4e6b699f0c962f26c6a504eb9a04815a608ef8dc473bc44162ea547e6a8ae`.

The input was outlined and selected excerpts read, never opened whole. Its
26 sections, contents and separators are ordered, all 406 internal links
resolve, and its tags balance. The source audit identified 113 notes files
with post-ME1 manual sections, plus WG1-M. It distinguishes player text from
check-only/internal changes and superseded proposals. The final table belongs
in the inventory below.

## Method and calls

- ★ Preserve ME1's historical masthead and first footer lines. Updating their
  version would claim the whole old manual had been checked. ME2's footer
  names this edition's date, source build and exactly the texts checked.
- ★ Reconstruct ME1's anchored method. Its notes describe a script and six
  fragments, but neither is in its commits (`206d7e55d` and `48ed06530`), nor
  among tracked files. ME2 commits its script, fragments and checked outputs.
- ★ Reject a different input hash. Claude must wrap the live pull with
  ManualToMarkdown first and compare it with the recorded input. A live change
  requires review rather than a patch that guesses where to land.
- `ME2/edit.py` changes a scratch copy only. It checks each replacement anchor
  and section anchor occurs exactly once, inserts fragments, validates links,
  section/contents/separator order, tag balance and the original character set,
  and emits both wrapped and publication forms with byte counts and SHA256s.
- The manual discrepancy is a document fixture: the old page against today's
  source, not a played-city finding. No model months or monetary trajectory
  applies. The source audit records the actual methods and surviving figures.
- ★ Correct WG1-M at the live page's actual anchor, `#labour` (section 11),
  rather than section 2 named in the brief. Its target also includes today's
  cost-of-living multiplier, as the code does; the brief's shortened formula
  leaves it out. This is a stale document, not a changed model law.
- Delegated the notes/source audit to one foreground helper as contract §4
  requires. The installed `cbs-bus` has no `start` command, so the available
  collaboration helper is used; decisions, review and commits stay here.

## Checks and publication

`./batch-check.sh --fast` ran under 51.38% committed memory (PID 20164), with
the required Earth/world data properties: exit 0, compile OK (100 seconds),
maps unchanged, Stale 0 firm findings (258 soft). Its log is
`target/ME2-fast.txt`. No box run, dry run or ensemble is owed
by this docs-only brief. No save slot has been read or written.

The source page's baseline structure passed the script's validator. The final
edition passes all nine negative controls and reproduces all three outputs
byte for byte on a second build. There are 19 HTML fragment files (18 existing
sections and the footer), plus eight exact replacements: 27 balanced added or
replacement fragments, 26 ordered sections, 404 resolved internal links, no
external content links and three unchanged font resources. Both the literal
and decoded character sets remain subsets of the source page's.

`./batch-check.sh --pick`: exit 0, NONE of 319 harnesses, review not needed
(no money, saves or threading in the diff), compile OK (9 seconds), maps
unchanged, Stale 0 firm findings / 258 soft. Log `target/ME2-pick.txt`, owned
PID 28864, started at 55.81% committed memory. The script skipped the suite;
no box slot, ensemble or dry run was used. These are documentation checks,
not a claim that the whole game suite was run. Claude alone publishes
and pulls `docs/manual.html` and `docs/manual.md` using ManualToMarkdown's two
commands, `--wrap` first. No browser or Computer Use is part of ME2.

## For the manual

This batch is the edition itself. Its footer is its scope record; it leaves no
additional player text for a later edition.

## Owed-text inventory and source evidence

Inventory at the edition freeze (`98a7b0ab5`, build 0.9.310): 113 notes files with a For the manual heading since ME1, plus WG1-M. Versions come from the shipped changelog block, including folded members.

The old-page column concerns the frozen ME1 Version 22 input. Yes names its old claim; No: update omitted means an addition missing from the old page rather than an opposite claim on it. No-op notes make no new player claim. The dated historical measurements stay dated; they are not asserted to be today's simulation.

| Batch | Shipped version | Page anchor | Page still says the old thing? | Disposition and source check |
|---|---|---|---|---|
| AP10 | 0.9.242 | none | No new player claim | Drop: performance only; identical city figures. Evidence: `Notes explicitly promise no player text`. |
| AP12 | 0.9.254 | none | No new player claim | Drop: performance only; identical rules and figures. Evidence: `Notes explicitly promise no player text`. |
| AP13 | 0.9.289 | none | No new player claim | Drop: cached survey only; bridge words and figures unchanged. Evidence: `Notes explicitly promise no player text`. |
| ARL1 | 0.9.243 | #people | Yes: under-half cells hold nothing and are paid nothing | Keep occupied-cell fees; skip test-player borrowing. Evidence: `HouseholdBalance.spareForPaper; Household.isEmpty`. |
| ASH1 | 0.9.218 | #services, #builders | Yes: founding power described as free and price fixed | Keep grid carry, peak staffing and site clock. Evidence: `BuildingManager.monthsLeft; Substations.Costs; UtilitiesHandler.getWiresUsed`. |
| ASH2 | 0.9.226 | #centralbank | No: update omitted | Keep smoothed core rule and market path. Evidence: `DebtManager.holdingPath; YieldCurve.expectedPath; PriceIndex.coreInflation`. |
| ASH3 | 0.9.224 | #labour, #goods, #debt | No: update omitted | Keep school licences, operating surplus, shop count tests; book gains in bank. Evidence: `Retail.TARGET_HEADROOM; Rollover; Education.eligibleFor`. |
| ASH4-A | 0.9.236 | #debt | No: update omitted | Keep household auction budget. Evidence: `Auction; HouseholdBalance.spareForPaper; buyAtIssue`. |
| ASH4 | 0.9.223 | #people, #debt | No: update omitted | Keep ordinary-outgoing cushion and foreign curve. Evidence: `HouseholdBalance.cushion; spendingCushion; YieldCurve`. |
| BKH1 | 0.9.245 | #bank | No: update omitted | Keep twelve-month plan and preferred offer. Evidence: `Bank.onCapitalPlan; strikePayoutStance; Bank.preferredOfferSize; Bank.RESTORATION_MONTHS`. |
| BMD1 | 0.9.241 | #labour | No: update omitted | Keep four labs; omit harness exit. Evidence: `ResearchScreen.labsWords; ResearchView`. |
| BPM1 | 0.9.227 | #bank | No: update omitted | Keep commercial paper amortised cost. Evidence: `Bank.takeDiscount; DebtManager.accrete`. |
| CBAC1 | 0.9.286 | #centralbank | No: update omitted | Keep central-bank amortised cost. Evidence: `CentralBank.takeAccretion; getPaperCarried`. |
| CBK2 | 0.9.220 | #centralbank | No: update omitted | Keep four holdings rules and financing premium. Evidence: `HoldingsRules; CentralBank.turnFinancing; Expectations.financed`. |
| CBK3 | 0.9.219 | #bank, #centralbank | No: update omitted | Keep collateral, stable funding and controls; actual Policy credit home follows UX23. Evidence: `Bank.wholesaleSpread; BankRules; CreditRules.Dial`. |
| CL7 | 0.9.294 | none | No new player claim | Drop: harness ring watch only. Evidence: `Notes explicitly promise no player text`. |
| CRL1 | 0.9.234 | #meta | No: update omitted | Keep icon credits. Evidence: `ui/Icons; Credits.sections`. |
| CRL2 | 0.9.256 | #saves, #currency, #meta | Yes: dated save-format account and removed reserve option | Keep format-68 refusal, reserve options and credits. Evidence: `GameVersion.SAVE_FORMAT; OLDEST_LOADABLE_FORMAT; ForeignAccounts.getReserveMix`. |
| DK1 | 0.9.282 | #bank | No: update omitted | Keep desk room at book resolution. Evidence: `Exchange.resolvedRoom; deskLimits; LargeExposures.grant`. |
| DM5 | 0.9.250 | #land | No: update omitted | Keep rebuilding off resource fields. Evidence: `CityMap; DistrictPlan`. |
| EDU2 | 0.9.245 | #labour | No: update omitted | Keep free founding places; DROP no high school, superseded by EDU3. Evidence: `Education.foundingPlaces; foundingStaff`. |
| EDU3 | 0.9.275 | #labour | No: update omitted | Keep annual attendance and founding high school; no-student grant guard. Evidence: `SchoolAttendance.at; Education.foundingPlaces; FOUNDING_HIGH_1900`. |
| FAR1 | 0.9.238 | #money | No: update omitted | Keep grouped write-downs. Evidence: `FundLedger.Activity; FundScreen.recordCards; TreasuryFund`. |
| FC3 | 0.9.237 | #builders | No: update omitted | Keep foreign crews own share only. Evidence: `BuildingManager.abroadTermsOf; Construction contract`. |
| FO2 | 0.9.241 | #founding | No: update omitted | Keep policies; current combined page follows UX23. Evidence: `OpeningPolicies; PromisesFlow`. |
| GB8 | untagged | none | No new player claim | Drop: publisher CLI only. Evidence: `Notes explicitly promise no player text`. |
| GCL1 | untagged | none | No new player claim | Drop: harness JVM workaround only. Evidence: `Notes explicitly promise no player text`. |
| GSS1 | 0.9.310 | #meta | No: update omitted | Keep pixel place law and foot exceptions. Evidence: `Kept.Places.grownUnder; FrameCheck`. |
| HBS1 | 0.9.232 | none | No new player claim | Drop: restore correctness before first month; no new control. Evidence: `Notes explicitly promise no player text`. |
| HCT1 | 0.9.270 | #people | No: update omitted | Keep reform unchanged placement; residue no household. Evidence: `HousingChoice.allocate; HousingMarket`. |
| HF1 | 0.9.284 | #people | Yes: families built only from working adults | Keep job-loss family, eviction children and new family placement. Evidence: `HouseholdBalance.addHomes; FamilyModel; HouseholdAccounts`. |
| HG1 | 0.9.221 | #meta | No: update omitted | Keep food thresholds and basket inception; DROP NEEDS YOU row, replaced by UX3 marks. Evidence: `PriceIndex; CityNeeds; Alerts`. |
| HO1 | 0.9.247 | #people | No: update omitted | Keep home ownership; DROP old ask floor at lender value, superseded RES5. Evidence: `HomeLoan; HomeMarket.trades; markAsksDown`. |
| HO2 | 0.9.300 | #people | No: update omitted | Keep funded stage trade, heirs and leavers. Evidence: `HomeMarket.trades; HouseholdBalance.addHomes`. |
| HO4 | 0.9.262 | #bank | Yes: household credit text caps rate at 36% | Keep seven household lending dials; current Credit home per UX23. Evidence: `CreditRules.Dial; HomeLoan`. |
| HO5 | 0.9.302 | #people, #bank | No: update omitted | Keep home and household debt cards. Evidence: `HousingView.homes; PeopleScreen; BankScreen`. |
| HT1-H | untagged | none | No new player claim | Drop: fixture repairs only. Evidence: `Notes explicitly promise no player text`. |
| HT1-H2 | untagged | #debt | No: update omitted | Keep commercial paper first and bank capital auction constraint; no fixture text. Evidence: `Game.openMarketOperation; Auction`. |
| KBM1 | untagged | none | No new player claim | Drop: fixture repair only. Evidence: `Notes explicitly promise no player text`. |
| KCP1 | untagged | none | No new player claim | Drop: hidden layout/check identity only. Evidence: `Notes explicitly promise no player text`. |
| KFS1 | 0.9.273 | #meta | No: update omitted | Keep pane state across screen and full-size reopen. Evidence: `TimeChart.kept; ChartModel.Setup`. |
| KLB1 | 0.9.301 | none | No new player claim | Drop: empty-label layout correction; no changed words. Evidence: `Notes explicitly promise no player text`. |
| KMW1 | 0.9.299 | none | No new player claim | Drop: stale-size correction; no changed words. Evidence: `Notes explicitly promise no player text`. |
| KPZ1 | 0.9.258 | none | No new player claim | Drop: kept-layout seams; same figure/rule. Evidence: `Notes explicitly promise no player text`. |
| KT2 | 0.9.231 | none | No new player claim | Drop: check timing only. Evidence: `Notes explicitly promise no player text`. |
| KT3 | 0.9.238 | none | No new player claim | Drop: check timing only. Evidence: `Notes explicitly promise no player text`. |
| KTO1 | 0.9.234 | none | No new player claim | Drop: harness child exit only. Evidence: `Notes explicitly promise no player text`. |
| LE1 | 0.9.276 | #bank | No: update omitted | Keep concentration rule, one-year wholesale ladder and arrears increment. Evidence: `LargeExposures.grant; Bank.wholesaleSpread; CentralBank.WINDOW_ARREARS_PENALTY`. |
| LP1 | 0.9.309 | #bank | No: update omitted | Keep sales, servicing, retention, laxity and buyer stop; LP4 remains in flight. Evidence: `LoanPackage.appetite; Bank.sellPackage; CreditRules.Dial.RETENTION`. |
| LQ2 | 0.9.266 | #goods, #money, #labour | Yes: old luxury price/planner and one withdrawal rule | Keep price, stock and transfer base; student loans remain available. Evidence: `LuxuryRetail; TreasuryFund.withdrawalOn; Education`. |
| LQ3 | 0.9.304 | none | No new player claim | Drop: study of proposed future behavior, not implemented. Evidence: `Notes explicitly promise no player text`. |
| MA2 | 0.9.288 | #bank, #centralbank, #currency | No: update omitted | Keep cash-inclusive recap quote, local input world prices and stance; includes star24. Evidence: `Bank.resolutionExitEquity; WorldMarket.solveYear; Expectations.takeMonth`. |
| MA3 | 0.9.303 | #advisor | No: update omitted | Keep other purchases, costs and 117 posts; avoid promising export profit. Evidence: `BusinessInvestment.forecastTerms; Manufacturing.estimatedMonthlyProfit; buildings.json ids49-51,65-67`. |
| MED2 | 0.9.274 | #health | No: update omitted | Keep current named causes and dated history; kidney rate follows MED5. Evidence: `CausesOfDeath; MedicalRows`. |
| MED3 | 0.9.291 | #health | No: update omitted | Keep listed finds; distinguish inert dated entries. Evidence: `CausesOfDeath.aheadNamed; MedicalRows; research.json`. |
| MED4 | 0.9.293 | #health | No: update omitted | Keep annual polio and discovery ramp. Evidence: `CausesOfDeath.polioPer100k; polioShares; SALK_POLIO`. |
| MED5 | 0.9.298 | #health | No: update omitted | Keep dialysis capacity, survival and 12.9 rate. Evidence: `CausesOfDeath.undialysed; restUndialysed; KidneyPool.ramp`. |
| MKR1 | 0.9.228 | #goods | No: update omitted | Keep whole local fill and pro-rata shortage; no implementation detail. Evidence: `GoodsMarket`. |
| MKR2 | 0.9.242 | #people | No: update omitted | Keep sale-measured hunger denominator; reform fix needs no extra prose. Evidence: `HouseholdBalance; PeopleScreen`. |
| MSB1 | 0.9.259 | none | No new player claim | Drop: deduplicated resource box drawing; no changed rule. Evidence: `Notes explicitly promise no player text`. |
| MTI1 | 0.9.263 | #advisor, #currency | No: update omitted | Keep three forecast readings and distinguish current trades from closed books. Evidence: `BusinessInvestment.forecastTerms; TradeFoot; SalesFoot`. |
| MWT1 | 0.9.240 | none | No new player claim | Drop: deferred globe rendering; same view. Evidence: `Notes explicitly promise no player text`. |
| MWT2 | 0.9.257 | #land | No: update omitted | Keep asynchronous card readiness and stale-result suppression. Evidence: `LandMap; LandScreen; MapView`. |
| NGR1 | 0.9.241 | #founding | No: update omitted | Keep founding/load clock stopped. Evidence: `Game; UserInterface`. |
| NRD1 | 0.9.281 | #currency | No: update omitted | Keep no hot-money movement on unstruck books. Evidence: `CapitalFlows.takeMonth`. |
| NRG1 | 0.9.308 | none | No new player claim | Drop: ring harness only. Evidence: `Notes explicitly promise no player text`. |
| OBK1 | 0.9.265 | none | No new player claim | Drop: bond storage representation only. Evidence: `Notes explicitly promise no player text`. |
| OX2 | 0.9.242 | #people | No: update omitted | Keep arrivals together; DROP preserve working families only, HF1 broadens to jobless adults. Evidence: `FamilyModel; HouseholdAccounts`. |
| PFR1 | 0.9.272 | #services, #transport | No: update omitted | Keep delivered fuel, fleet priority and export margin. Evidence: `Game.buyPowerFuel; Sector.runPowerCost; UtilitiesHandler.FuelRow`. |
| PL1 | 0.9.239 | #services | No: update omitted | Keep output-linked draw and standing shares. Evidence: `Sector.powerBought; UtilitiesHandler`. |
| PW8 | 0.9.307 | #people, #services | Yes: fixed-power-price account lacks household tariff/bill | Keep yearly residential tariff and direct home bill; DROP notes dearest-working-offer wording, current code uses cost of service per delivered kWh plus wires. Evidence: `RateCase.record; UtilitiesHandler.getTariffPricePerKwh; HouseholdBalance.powerBill; HomeMarket.commonDue`. |
| PW9-G | 0.9.222 | #services | No: update omitted | Keep plants with dated wires and protected opening. Evidence: `AutoBuilder.wiresCarry; AutoBuilder.wiresCarry; wiresFinal`. |
| PX2 | 0.9.297 | #land | No: update omitted | Keep edge stubs; no model claim. Evidence: `DistrictPlan.shore`. |
| R1g-H | 0.9.295 | #people | No adopted current claim | Drop diagnostic ownership percentage: observed played paths, not invariant, PW8 changed bills after study. Evidence: `docs/studies/luxury-budget.md; docs/queue/R1g-H-notes.md`. |
| RES4 | 0.9.225 | #people | No: update omitted | Keep parking bill, capacity and motoring cost. Evidence: `Parking; Motoring; HomeMarket.commonDue`. |
| RES5 | 0.9.292 | #advisor, #people | No: update omitted | Keep standing exits, own ask cuts, tenant sale and funded closes. Evidence: `HomeMarket.markAsksDown; ration; MARKDOWN; ASK_TICK`. |
| REU1 | 0.9.296 | #advisor | No: update omitted | Keep homes picture and recorded cells. Evidence: `HousingView.homes; HousingPicture`. |
| SFP1 | 0.9.253 | #services | No: update omitted | Keep grid-sale revenue; skip regression fixtures. Evidence: `SectorFlow; SectorStatements`. |
| SW1 | 0.9.234 | #builders | No: update omitted | Keep held-auto reason; wording now alert marks, not old drawer. Evidence: `AutoBuilder; Alerts`. |
| SW2 | 0.9.243 | #builders | No: update omitted | Keep default water priority; explicit player order prevails. Evidence: `BuildingManager.waterFirst`. |
| SW3 | 0.9.267 | #builders | No: update omitted | Keep first-works opening threshold and clocks; omit future SW5-SW7 claims. Evidence: `WorksValue; BuildingManager.siteMonthsWith; AutoBuilder.wiresCarry; wiresFinal`. |
| UX1 | untagged | #meta | No adopted current claim | Drop prototype prescriptions; incorporate shipped controls via UX2-UX27; no placing ghost after UX18. Evidence: `Frame; BottomConsole; BuildPanel`. |
| UX10 | 0.9.246 | #money, #meta | Yes: GDP door described as Government Output | Keep budget arithmetic; DROP GDP opens Government Output, superseded UX20. Evidence: `GovernmentFlow; BudgetLines; GovernmentScreen`. |
| UX11 | 0.9.248 | #meta, #money | Yes: previous Finances navigation | Keep fund cash and names; DROP seven doors, UX22 balance-sheet entry. Evidence: `FinancesScreen.drawPage; TreasuryFund`. |
| UX12 | 0.9.252 | #bank, #centralbank, #meta | Yes: previous bank/central-bank navigation | Keep panel/Wide and dials; page layout updated by UX22. Evidence: `BankScreen.drawPage; TradeScreen; CentralBankScreen`. |
| UX14 | 0.9.260 | #meta, #debt | Yes: old frame has no bottom console | Keep console, quick orders and settings. Evidence: `BottomConsole; GamePrefs`. |
| UX15 | 0.9.244 | #debt | Yes: previous borrowing page | Keep quote door, quarter-point tolerance and debt/GDP. Evidence: `Borrowing; BorrowBench`. |
| UX16 | 0.9.269 | #catalogue | No: update omitted | Keep gap choices, terms and ceiling. Evidence: `GapFunding; GapFunding`. |
| UX17 | 0.9.251 | #meta, #founding | Yes: old Needs you drawer and prior alert semantics | Keep alert steps and opening previews; no old NEEDS YOU instructions. Evidence: `Alerts; CityNeeds; OpeningPolicies`. |
| UX18 | 0.9.264 | #catalogue | No: old page has no map-placement ghost instruction | Keep one build button and no placement ghost. Evidence: `BuildPanel; BuildScreen.placeRun`. |
| UX2 | 0.9.229 | #meta | Yes: new/load opens Build Overview; pages replace map | Keep map entry, crumbs, keyboard and strip; console supplements old strip. Evidence: `Frame; UserInterface`. |
| UX20 | 0.9.278 | #people, #services, #money, #meta | Yes: old People/services/budget layout and Output destination | Keep current people/services/budget/output pages. Evidence: `HouseholdFlow; GovernmentFlow; BudgetLines; ServicesScreen.drawPage`. |
| UX21 | 0.9.280 | #meta, #land, #transport | Yes: old sector/infrastructure/land page layout | Keep three sector pages/four infrastructure modes; economy moved by UX20, chain picture by UX26. Evidence: `SectorScreen.drawPage; InfrastructureScreen.drawPage; LandScreen.drawOffice`. |
| UX22 | 0.9.279 | #meta, #bank, #money, #currency | Yes: old Finances entry and bank/bond-market location | Keep balance-sheet entry, fund payout, bank switch and vault floor; add LP1 package interest to now-incomplete dividends-and-coupons wording. Evidence: `FinancesScreen.drawPage; TreasuryFund.earnedOwed; WithdrawalRule; VaultFloor`. |
| UX23-C | 0.9.268 | #meta | Yes: old History-only chart controls | Keep shared chart controls and pane hysteresis. Evidence: `TimeChart.kept; ChartModel.Setup`. |
| UX23 | 0.9.287 | #meta, #founding | Yes: old policy/history/rankings/alert/construction layout | Keep policy, history, ranks, alert, map-card and opening pages. Evidence: `PolicyScreen.drawPage; OpeningPolicies; RankingsScreen; ConstructionScreen`. |
| UX24 | 0.9.261 | #meta, #currency | No: shared flow and trade-river update omitted | Keep trade river and shared camera; DROP sector-month money Sankey, replaced UX25. Evidence: `SankeyPane; TradeRiver`. |
| UX25 | 0.9.285 | #meta | Yes: old summary picture only describes refinery/materials | Keep every sector picture, money/tonnes/load semantics. Evidence: `SectorView; SectorPicture`. |
| UX26 | 0.9.290 | #meta | No: combined chain picture omitted | Keep chain picture and goods/BOP distinction. Evidence: `ChainPane; SankeyPane`. |
| UX27 | 0.9.271 | #meta | No: update omitted | Keep money wing, quick orders and wing settings. Evidence: `BottomConsole; BuildPanel`. |
| UX3 | 0.9.233 | #meta | Yes: old Needs you drawer and inbox instructions | Keep marks; current red ordering follows UX23, no old newest-first claim. Evidence: `AlertRow; Alerts`. |
| UX4 | 0.9.238 | #meta | Yes: old needs drawer instead of map-side rings | Keep rings and service law; monthly power shortfall clarified UX17. Evidence: `NeedsBar; CityNeeds`. |
| UX5 | 0.9.241 | #meta | No: new map-card lighting controls omitted | Keep cards and lighting; current content UX23. Evidence: `MapCards`. |
| UX6 | 0.9.230 | #catalogue | No: update omitted | Keep family colours and size bar. Evidence: `ui/Icons`. |
| UX7 | 0.9.249 | #catalogue | No: tile/ghost changes absent from ME1; ghost dropped after UX18 | Keep tiles, filters and counts; DROP ghost, superseded UX18. Evidence: `BuildPanel`. |
| UX8 | 0.9.238 | #meta | No: update omitted | Keep compact money and chosen sign. Evidence: `Formats; Denomination`. |
| UX9 | 0.9.246 | #services, #meta | Yes: former full-page services/infrastructure/land layout | Keep shared panel and founding constabulary; DROP old homes layout, year-filtered causes and five infrastructure pages, superseded UX20/21/MED2. Evidence: `PeopleScreen.drawPage; ServicesScreen.drawPage`. |
| UXE1 | 0.9.277 | #meta | No: update omitted | Keep in-plot flags, toast placement and quick-build More. Evidence: `TimeChart; BottomConsole; Pieces`. |
| UXE2 | 0.9.305 | #meta | No: update omitted | Keep edge-label behavior. Evidence: `ResearchScreen; RankingsScreen; MapCards`. |
| UXE3 | 0.9.306 | #meta | No: update omitted | Keep selected figures fit; no new controls. Evidence: `BottomConsole`. |
| UXM1 | 0.9.283 | #meta, #transport | No: update omitted | Keep pointed-sector lighting and traffic; chain now picture UX26. Evidence: `MapLenses; SectorScreen; MapCards`. |
| WM1 | 0.9.235 | none | No new player claim | Drop: playtest observation only. Evidence: `Notes explicitly promise no player text`. |
| WM2 | 0.9.255 | #currency | No: update omitted | Keep same-month margin call and unpaid liability. Evidence: `Bank; CentralBank`. |
| WG1-M | 0.9.83 | #labour (11, not brief's section 2) | Yes: `minimumWage` and "minimum wage is the base" | Replace formula and floor paragraph against `LabourMarket.advanceMonth`, `cashMinimumWage`, `followAverageWage`, `DEFAULT_FLOOR_SHARE=.85`; include `costOfLiving`, which brief's shorthand omitted. |

### Source method reads

The root's `--fast` compile was green. Selected `tools.Where Name -print` reads are kept in `target/ME2/where-*.txt`, run sequentially, each after a fresh committed-memory reading below 85%; their owned PIDs and readings are in `target/ME2/audit-pids.txt`. Method-map and dial checks supplement these reads. No game/check/model/save code changed.

#### What the current methods and dials actually showed

- `LabourMarket.baseWage` L547 returns `goingRate * ratio(job) * costOfLiving`. `advanceMonth` L599 adjusts toward that base times the bounded band/licence multiple, then clamps to `cashMinimumWage` when the floor binds. `DEFAULT_FLOOR_SHARE=.85`, `ADJUST_RATE=.12`; `followAverageWage` follows the selected tie. The brief's formula shorthand omitted cost of living; the replacement includes it once. The actual page anchor is section 11, `#labour`, despite WG1-M calling it section 2.
- `BankRules.Dial` L19 names the window spread/share, capital, buffer, leverage, reserves, rental mortgage loan/cost and net-rent multiple, business loan/assets and large-exposure controls. Their referenced dials are `.0025`, `1`, `.08`, `0`, `.03`, `0`, `.85`, `0` (off), `.9`, `0` (off). This separates the rental mortgage cap from a family's minimum down payment.
- `CreditRules.Dial` L25 references the card cap `.35`, minimum `.03`, principal alongside interest `.01`, stress addition `.02`, GDS `.39`, TDS `.44`, minimum down `.05`, insurance below `.20`, and amortization `360` months. Retention is `.05`; insured packages need none because the city bears their losses.
- `Bank.recapitalisationNeeded` L2295 solves the leverage effect of paid cash after overdraft repayment, using `leverageMinimum() * RESOLUTION_EXIT_BUFFER`; `resolutionExitEquity` L2247 retains both the ratio requirement and branch floor. `preferredOfferSize` L2675 clamps its need between `.01` and `.03` of risk-weighted assets. `strikePayoutStance` L5383 resets the adequate count on a breach and ends restoration only at `RESTORATION_MONTHS=12` adequate closes.
- `Bank.takeDiscount` L3121 accepts signed premium/discount amortisation into interest income, internal interest and discount accreted. `CentralBank.takeAccretion` likewise carries the signed amortisation; `getPaperCarried` is amortised cost. BPM1 applies to the commercial bank, CBAC1 separately to the central bank.
- `Bank.wholesaleSpread` L3938 adds `WHOLESALE_CAPITAL_SPREAD` times the shortfall below capital target. `WHOLESALE_TERM_MONTHS=12`; collateral haircuts `.30`, `.85`, `.05` leave the documented 70%, 15%, 95%. `CentralBank.WINDOW_ARREARS_PENALTY=.05` is separate from the initial quarter-point spread.
- `HomeMarket.trades` L2303 reads actual stage moves, rejects nonpositive old-home equity, tests the desired replacement under `HomeLoan.regions`, and records only funded trader searches. `markAsksDown` L1285 cuts each offered unsold cohort/exit on its own grid; `MARKDOWN=.01`, `ASK_TICK=PriceLevel.atFounding(.01)`. `ration` L2574 constrains buyers by listing quantity and shared bank room, and landlord sales by spare cash for released-debt gaps. Thus HO1's former lender-value floor is superseded by RES5.
- `RateCase.record` L45 records cost and delivered kWh for twelve months then sets `tariff=cost/kwh`. **PW8's owed text is stale on the price basis:** `UtilitiesHandler.getTariffPricePerKwh` L1073 is `getPlantsCostOfService()/deliveredKwh + transmissionPrice + distributionPrice`, not the dearest working offer. `getPlantsCostOfService` L1085 adds plant payroll excluding wire payroll, actual struck plant-running cost, and the useful share of plant capital/repairs. The edition says cost of service. `Game.measureHomePower` L4976 measures lived-in leases and owner homes at `1-homeFuel.getLampShare`; `HouseholdBalance.powerBill` only accepts finite positive bills. Vacant/lamp-lit draw remains with Real Estate as the PW8 allocation says.
- `TreasuryFund.earnedOwed` L538 returns earned due plus the month's dividends, coupons **and package interest**. Therefore UX22's dividends-and-coupons-only wording became incomplete after LP1; the edition includes package interest, net of servicing. `LoanPackage.appetite` uses `PAY_LESS=1.25`, `STAY_AWAY=1.5`, with insured packages exempt from the buyer stop. `Bank.sellPackage` takes sold balances and their risk weight out of its household books.
- `Education.foundingPlaces` L374 reads `FOUNDING_HIGH_1900=.102`; EDU2's no-high-school sentence is dropped in favour of EDU3. `SchoolAttendance.at` L126 interpolates calendar knots and reaches today's share at the last knot, with common-school and high-school anchors as in the notes. `BusinessInvestment.TARGET_HEADROOM=.05`, not a new manual parameter. Building id50's jobs are `20+71+23+3=117`; ids49-51 and65-67 have the other-purchase consumables MA3 describes. Id173 has 5,000 kW and cash13,200 against id155's 100,000 kW and cash264,000, exactly the one-twentieth substation price.
- `CausesOfDeath.polioPer100k` L430 uses the Canadian annual series; `SALK_POLIO=1-.997`, with the dated vaccine ramp. `undialysed` L1233 and `restUndialysed` L1269 remove dialysis-related deaths from the history's named/rest components before the separate pool accounts for them. `KidneyPool.ramp` L297 advances the historical ramp by discovery lead. `KidneyPool.month` L318 keeps existing patients while coverage is positive, drops them at zero, adds served new failures, and returns unserved failures as that month's deaths. The edition does not invent a year-long delay; it qualifies MED2's named-share statement with the later patient pool.
- `Expectations.takeMonth` L199 explicitly smooths `(policy-expected)-(neutral-target)` over `STANCE_MONTHS` before subtracting the stance response from the anchor. `PriceIndex.coreInflation` and `DebtManager.holdingPath`, plus `RULE_HALF_LIFE=9` and quarter-point `RULE_STEP`, support the core/smoothing text. `Game.holdingsPlan` L20723 respects pace minus runoff and makes the sell step zero for runoff-only.
- `BusinessInvestment.forecastTerms` L1276 returns the demand trend, actual take and construction book readings; `WorldMarket.solveYear` reads made goods from their location's input costs. `TradeFoot` and `SalesFoot` distinguish closed accounts from current goods-sale records. `LuxuryRetail.MARGIN_CEILING=2.5`; the planner's estimated-profit method is still present and the shop capacities/stock are unchanged from LQ2.
- Current UI method reads were `SectorScreen.drawPage`, `PeopleScreen.drawPage`, `ServicesScreen.drawPage`, `FinancesScreen.drawPage`, `BankScreen.drawPage`, `PolicyScreen.drawPage`, `LandScreen.drawOffice`, `InfrastructureScreen.drawPage`, `BottomConsole.draw`, and `TimeChart.kept`. They dispatch panel/Wide scopes, economy/list/chain, one-page fund and debt ticket mapping, the Bank's three places, remapped Policy doors, Zoning within Land, independent console wings and kept chart setup. The relevant method maps and named UI notes supplied the subordinate cards/labels; earlier ghost, five-page Infrastructure, Government Output and sector-month Sankey instructions are not reintroduced.

No helper process remains running. All three sequential source-read jobs completed with exit 0; unsuccessful guessed member lookups were replaced by current method names in the evidence above rather than treated as proof. No game was started, no save was loaded or written, no model fixture or conservation/save check was changed, and no box was used.

## Final review and handoff

- ★ Use current cost-of-service pricing in PW8's paragraph. Its notes still
  describe the dearest working plant's offer; today's tariff getter does not.
- ★ Include net loan-package interest in What it earns. UX22's earlier
  dividends-and-coupons text became incomplete after LP1.
- The final review qualifies the loan-package buyer stop: it covers uninsured
  mortgages and cards; insured packages are exempt. The source audit identifies
  the matching `LoanPackage.appetite` rule. Other supersessions and no-op texts
  are dropped individually in the table, rather than printed as current rules.
- Every changed path ends in `.md`, except the edition artifacts under
  `docs/queue/ME2/`: `edit.py` (the one script), `replacements.json` (replacement
  fragments), `fragments/*.html` (HTML fragments), `manual.publish.html` and
  `manual.checked.html` (checked outputs), and `checks.json` (the check report).
  The other changed non-Markdown path is `docs/manual.html`, generated by
  Claude's publish pull; its Markdown companion is `docs/manual.md`. Codex
  has not edited either generated file.

The output files and hashes are:

| File | Bytes | SHA256 |
|---|---:|---|
| `ME2/manual.publish.html` | 1,225,371 | `decf8b15628e095c41f43eb5e82bf4b8730d63280808d92cb42293782792962d` |
| `ME2/manual.checked.html` | 1,225,534 | `ce5d300d781fe92253646af631e97970555a01547b7c4f9ea943b67a77c50fd6` |

The desk chat completed the Claude Artifact step at 22:20 local on
10 December 2026, reported by the orchestrator in mail
`20261211-092151-585-orchestrator-a6b0`. The live input was Version 22,
`1794279014-df0c`. The rebuild matched the 1,225,371-byte publish payload,
SHA256 `decf8b15628e095c41f43eb5e82bf4b8730d63280808d92cb42293782792962d`,
byte for byte. It was published in place as Version 23, `1796956099-dfc2`,
on the same public artifact `BkBAN1RDiQTpCj79WPbpCp`, with its title unchanged.
ManualToMarkdown's `--wrap` pull matched the 1,225,534-byte checked wrapper,
SHA256 `ce5d300d781fe92253646af631e97970555a01547b7c4f9ea943b67a77c50fd6`,
byte for byte. Its second command regenerated `docs/manual.md` (26 sections).
Both generated files were committed and pushed as `39db0d4b9`, then confirmed
locally with `git pull --ff-only origin batch/ME2`; the wrapped pull still
matches the committed checked output exactly.

**For Jerus:** the public share link is pinned to the older Version
`1789516590-71a7`. Visitors will see Version 23 only after he updates the shared
version from the artifact's Share menu. This is his action; the edition was
published successfully and remains public. The orchestrator will tell him too.

Final local publication checks: `--verify` accepts the checked output and
rejects the old-page fixture (exit 1); it also rejects a CRLF copy of the new
page, proving that verification compares bytes. Java ManualToMarkdown's
`--wrap` of the final publish payload equals `manual.checked.html` byte for
byte (owned PID in `target/ME2/final-wrap.pid`, 54.84% committed memory).
Its second command converts that scratch wrapper with no warnings: 26 sections,
36 tables, 34 formulas, 27 notes, 15 steps of the month, 2,647 Markdown lines
(PID in `target/ME2/final-markdown.pid`, 57.39% committed memory). The logs are
`target/ME2/final-wrap-{out,err}.txt` and
`target/ME2/final-markdown-{out,err}.txt`; generated scratch Markdown is
`target/ME2/final-manual.md`. These checks do not replace Claude's live-page
comparison. The pre-publication fetch/merge reported main `98a7b0ab5`, up to date.

## Finalisation after publication

Merged current main `ad7c669fc` as `5fea2102d` on 11 December 2026. This brings
in subsequent batches for the final gate base; the published edition remains
the checked 0.9.310 text. The diff against that main contains documentation and
the edition's script/fragments/output only. The generated manual files remain
the exact pull committed by Claude. The orchestrator explicitly requested the
local fast check and no review, box run or ensemble.

`./batch-check.sh --fast --here` after the merge: exit 0, compile OK (83
seconds), Stale 0 firm findings / 258 soft. Started at 49.87% committed memory,
owned PID 15788, log `target/ME2-final-fast.txt`. The pick against current main
is NONE of 319 harnesses; its review line says no money, saves or threading
changes. `tools/known-reds.sh` validates the untagged ship file with exit 0.
The fast check regenerated 827 reference files (824 `docs/map/*.md` and
`docs/dials.md`, `docs/harnesses.md`, `docs/month-order.md`). A delegated diff
check found only the generated date changing from 2026-12-10 to 2026-12-11,
with no version, index or source-reference changes. Those routine date
regenerations were restored to main's files. Its kept diff is
`target/ME2-final-generated.diff`; the edition and pulled manual were unchanged.
