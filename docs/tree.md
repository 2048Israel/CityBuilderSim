# The shape of the tree, long form

What each part of `src/main/java/ham/citybuildersim/` is and how it came to
be, one entry per file or family, moved word for word out of `CLAUDE.md` on
2026-10-13 so that every session stops paying for it on every turn. Open it
when you need a part's history; for where a method is, `docs/map/README.md`
and `docs/map/NAME.md` are the index. A batch that adds or reshapes a file
adds its line here, not in `CLAUDE.md`.


    src/main/java/ham/citybuildersim/
        ChainView.java             UX21's four business stages and breaks; UX26's combined picture, every sector's View structure, every seller/buyer/good sale-record edge, named work and explicit closing bands; the abroad figures and recipe-path lighting, pure and unsaved
        ui/ChainPane.java          UX26: the combined Picture on the existing SankeyPane drawer and camera, sector works and tanks, three sale-record tiles, Only abroad, the good's path, live hairline foot and the after-load structure; view state only
        Alerts.java                every open condition the game warns of, one entry a kind (38), its state, figure and steps, the page that mends it, and what the player has put away: measure() reads the city, takeMonth() moves the standings, view() is the row (UX3)
        AlertsCheck.java           one mark a kind, bad before warnings, eight then +N, a dismissed alert out while its figure holds and back a step worse or twelve months on, gone when its condition clears, the dismissed set through a save, and each kind caused on a founded city (UX3)
        NeedsBarCheck.java         the needs sidebar (UX4): every kind's verdict from nothing met to three times over (its ring, colour and word agreeing, never "served" under a short ring nor red from 100%), the eleven circles on a town and on caused needs, and in the real window at 1,920 and 1,536 the bar's rows, hovers, clicks and lit circle, clear of the zoom, the map's key and its cards, the same need on Build and Services, and still through a month
        BooksPanelCheck.java       Sectors and Government in the panel (UX10): the list's order, red and fold, every Government headline the sum of the rows under it, a deficit never green, the strip's GDP to Output, one banner and one way to Investors, and nothing past its card, cut or over another on any page of either, folds open, in the real window (ui.BooksBench)
        PanelPagesCheck.java       People, Household money, Services, Infrastructure and the land office in the panel (UX9): every page of the four tabs in the real window, nothing past its side, cut or under its size, then each page's figures against the model's, the books whole, a page with nothing built one line, one build action, the alarms in the first row, and a click on an offer on the map (ui.PanelBench)
        FrameCheck.java            the frame (UX2): the city opens on its map, the 52 px strip and its six figures, a rail button's page wide at today's width over the dimmed map, the map's place kept, the path line's crumbs and Back, Esc, the number keys, the panel on a fixture page, the zoom, in the real window (ui.FrameBench)
        Borrowing.java             the model behind the borrow screen (UX15): the ask, what is on offer and why not, the presets, the terms and moneys with their rates, the one quote (Game's), what it does to the city (its debt, debt to GDP, rate, rating and cash the moment after), and the one door that books the quote shown and nothing else
        BorrowCheck.java           that model: every option's quote Game's own, what it says the quote does what the books say after, every option issued to the cent, a stale quote booking nothing, each preset its getter's, what is not on offer saying why, the months after closing in the money audit
        BorrowScreenCheck.java     the borrow screen in the real window: every tile, term and money pressed on the page (panel and wide) and the ticket and quoted line for line as Game quotes it, the button booking what is shown, the doors between the two, a quote that moved refused, where each stands at three window sizes
        GapFunding.java            how the gap past the cash is paid on the page every "on credit" button opens (UX16): the overdraft, a bill of 3, 6 or 12 months, a bond of 5, 10, 20 or 30 years, each Game's own quote and booking, the default today's
        GapFundingCheck.java       that model: the default today's to the bit, each term the model's, each way books what it quoted, the overdraft's room, what the cash covers, the borrow screen's ask
        FundingPageCheck.java      Build's and the land office's funding pages in the real window (UX16), with ui/FundingBench.java: every card the model's at the term it names, every button books what its card shows
        FinancesPanelCheck.java    Finances' pages in the panel and the wide sheet (UX11), in the real window: every page's headline figures against the getter and the row each must equal, the tables' rows and totals, the fund's chart against the return over it, debt service's one measure, the rates' names, settings as settings, the doors first, a table not written for
        MapBuildings.java          what the map says of a building and which buildings a page lights (UX5): whose a kind is, a card's figures, the sets - a sector's works, a system's kinds, a need's, one kind's - off the model's getters, read-only
        MapHooksCheck.java         the map's hooks (UX5): whose each kind is, the card's figures against the getters, what stands where against the painter plot for plot, a click on every kind the window's map draws (ui.MapBench), the card's closing, a set lit and nothing else, the pages' and the needs' sets, the key's fold
        OpeningPoliciesCheck.java  the opening policies (FO2): the popup on a founding by Found and by Enter, its cards the PROMISES pages' word for word, promises set and started against the same set on the pages, a skip against newGame() save for save, nothing of the last city, a save before the first press, still at 1,536 and 1,920, in the real window (ui.OpeningBench)
        LaunchNoteCheck.java       the launch note and Send feedback (LN1): the note at a player's launch only, its five points by their words, fits at 1536 x 864 and 1920 x 1080; the box's limits, and its post to a faked loopback site: stored, refused, not live, a redirect, the dial's timeout and cut, the four fields, never on the screen's thread; no post off this machine outside a player's game; no key of the box in a recorded city's input log
        DemoCapCheck.java          the demo's cap (CAP1): the switch the build's (a jar's marker, Build EXE.bat demo's alone, read by CityBuilderSim.main alone), January 1950; in the real window on a played city the clock stops at the cap with the closing screen, which fits at 1536 x 864 and 1920 x 1080; no month past it, the store noted and never opened; a save at the cap held there in the demo and played on into 1951 in the paid build; a new city founded and run
        SoundCheck.java            the game's sound (SND1), with ui/SoundBench.java (ui/Sound.java with a recording speaker, swapped into the real window): every effect in the build, short, quiet and tools.SoundEffects' own byte for byte; every audio file listed with its licence and credited; the volumes kept on scratch and their gain; a missing or unplayable file silent with one line; the shuffle; the gaps; never on the caller's thread; the month's sting and chime; silent in every harness; the window's hooks and Settings' rows
        Substations.java           the city's 100 MW district grids and their capital, repair and filled-post costs in the wires' tariff (PW5)
        SubstationCheck.java       both carry edges, grid shortages, peak-growth orders, cost-based bills and the saved closing costs (PW5)
        TownGridCheck.java         power for a small town: the POWER row at the lesser of plants and wires, the 5 MW unit ordered as a town grows past 10 MW, the grid units' posts at the load, the months on the way at the site's pace, and the money audit over them (ASH1)
        PowerWiresCheck.java       the wires ordered with the power (a plant is held to what the wires carry at its date, the wires placed first through the grid's own gates), and the grid's peak at its date and latitude (PW9-G)
        WaterPowerCheck.java       the water priced at its margin works' power, its bills once and its save, PW1-L's licence power and PW1-G's recipe surplus (PW1-W)
        PowerPlantsCheck.java      the oil, diesel, turbine, biomass and solar rows and the refigured coal and wind: the study's figures, the sun's hours, each fuel bought once, the cooling gate, the build-time floor and each row from its year (PW2)
        PowerPlanCheck.java        the power planner: the south's season and the sun by place and rack, the credit falling with its share, the firm supply, the reserve test by slice, wind never passing it, the spread and an order's ground assembled (PW3)
        PowerDraw.java             a building's power draw at an activity (PL1): the standing share of each sector's draw that no output moves (MECS 2022, CBECS 2018, the DOE's mining study, ACEEE) and the rest in proportion to what it makes; the activity is Sector.settleActivity()'s
        PowerDrawCheck.java        PL1: one works staffed then idle to 1e-9 (its draw, the load, the bill), a refinery's units and a coal preparation plant, a works' surplus and its high voltage share, staffing, a brownout, the planned load, the electrolysers' saving, every held figure against its bare reading over played months, the save
        CityBuilderSim.java        launcher (deliberately not an Application subclass; stays here for the jar's main class)
        Game.java                  the month, the seam every system meets at; over 17,000 lines, 45 banner sections
        Motoring.java, LuxuryCounter.java, Offending.java, CityBasket.java
                                   mechanics moved out of Game on 2026-09-18, behaviour unchanged: each is
                                   called from the month and read through Game's delegating getters (the
                                   project's splitting-game.md)
        OldMetal.java              the city's old steel (0.7.123, batch I4): its scrapped cars (Motoring),
                                   demolitions, fabrication offcuts and worn wagon sets, 85% recovered,
                                   kept by seller; Iron & Steel's Scrap Yards buy it at 70% of scrap's
                                   export price, the rest to landfill - saved under one key, MaterialsCheck
                                   12 and LongPlaytest hold it (docs/studies/spec-materials.md 2.9); since 0.7.133
                                   (batch I8) its old copper in a pool of its own beside it (copper():
                                   23 kg a car, 0.1 t a unit of a demolished building's material), which
                                   Copper Refining's Scrap Copper Refineries buy the same way at 70% of
                                   COPPER_SCRAP's export price before they bid for scrap -
                                   CopperRefiningCheck and LongPlaytest hold it
        OutlivesTheCity.java       the annotation a field of Game carries when the next city finds it (NGR1, 2026-11-30):
                                   every other field is put back by Game.forgetTheCity() as a city is founded or loaded, and
                                   NewGameCheck 17-18 hold it
        SimulationEngine.java      the order the month runs in (200 lines - read it whole)
        Sector.java / Sectors.java the template every business extends, and the registry
        CopperBufferCheck.java     CPB1's empty-yard refinery regression: no feed for an undemanded
                                   loss-making buffer, with domestic/captive demand, stock sales,
                                   recipe identity and the national accounts kept intact
        UndemandedFeedCheck.java   CPB2: no feed for undemanded output that cannot cover it - the
                                   allocated-cost export spare beside a rod mill and the plants of
                                   goods with no world buyer, with demand, stock sales and sunk feed kept
        GroundInputCheck.java      NG1: a works the ground limits buys the inputs of what its ground
                                   gives - iron diesel, coal diesel, leach acid, a gold mill's acid and
                                   diesel - none on worked-out ground, ample ground kept to the bit, held vans in HELD
        MarketClearCheck.java      MKR1: a market whose offers cover the bids fills each whole and imports
                                   nothing to the bit - a bid whose old share x * fill / bid is a step low, the
                                   city's, a sector's, the lone seller's, two sellers'; the short fill pro rata
        HousingDoorCheck.java      HN1's landlords at the lender's door: the ensemble's AUTO2 seed 12
                                   played to m500, no landlord whose till buys one of the homes the
                                   plan passed held with none, and LongPlaytest's homeless watch
        CreditCrunchCheck.java     MC1's credit crunch: the bank's leverage ratio binding, a
                                   mortgage desk with no room, and the landlords' owners asked
                                   for the whole order (the ensemble's seed 13, its bank held in
                                   its band from m150), no month with over one household homeless
        OrderDoorCheck.java        HN1-A and HN1-B at the door (FB15): a landlord's order and its
                                   down payment at the door's own price, one block and two, and a
                                   shop's order the bank said no to built at half (seed 12, m200-420)
        GapOrderCheck.java         OG1: a planner orders to the gap, not one a month - the builders' target
                                   the work a typical month sends them (a median, their own depots left out,
                                   saved), bounded by CEILING; several depots and six Bottling Plants ordered
        HousingForms.java          RES3's fixed fourteen forms and thirty-two dwelling/form classes, with
                                   geometry, parking, build inputs and partitions of the actual project quote
        HousingChoice.java         bounded cell/class matching: valid incumbents, compatible affordable
                                   placements before soft preferences, equivalent ties split pro rata
        HousingMarket.java         one monthly quote and clearing, explicit emergency sharing, class asks
                                   and actual trades, saved flows, and one-count attainable builder income
        HomeLoan.java              HO1's mortgage policy and the region kernel: down payments, the financed premium,
                                   GDS/TDS/stress and the full cash test, and the closed-form shares of a cell each
                                   home's thresholds admit (income and savings independent, the approximation)
        HomeMarket.java            HO1's one month of buying and selling homes: charges, quotes and V_L, seller
                                   cohorts (estate, outbound, default) in lots, the closing in aggregate, the common
                                   accounts' ownership shares, and what is saved; no person, home or loan has a record
        HomeContracts.java         the owners' loans by contract: one month's loans of a kind, rate and amortization, what a
                                   dollar first lent on each owes and pays; held by every position that carries it, saved
        HomeMarketCheck.java       HO1: sections 1-42, from the annuity to sixty-six months of a trading city's books
        RES5Check.java             RES5: sections 1-13, exits listed standing, the declining ask, the funded close, the rows bounded
        HomeRowsCheck.java         WRS1: sections 1-9, a lot's sale takes whole rows, oldest first; a seller who must is cut to the market
        HousingViewCheck.java      REU1: sections 1-10, five fixtures reconciled to the inventory, the market and the books, to scale; HO5: 11-13, who owns, the market as the people meet it, the bank's card and mortgage books
        HousingChoiceCheck.java, HousingMarketCheck.java
                                   caused choice, rent, budget, construction and native continuation proofs;
                                   actual historical/present-day catalogue report and integrated profiles
        ForeignChoiceCheck.java    FC2b: a payer hands a site's remaining work to the foreign crews - a business when its extra is under its saving, the city from its card; a half-built site, a shared stack, the money booked once, saved and loaded
        sectors/                   twenty-four sector classes, RefineryFlow (0.7.80: the refinery's units, the
                                   flow through them) and SpreadPlanner (0.7.82: what a processing sector
                                   orders - the best earnings on cost at the city's own prices, past the
                                   feed, ground, staff and money gates - and the idle-then-shed rule; the
                                   refinery its first client, the materials chains' works next; since
                                   0.7.105 its prices at the margin, and Refining's run rule beside it: the
                                   crude units run only the barrels that pay; since 0.7.112 the whole cost
                                   tested whoever pays, Jerus's decision A, and outValue/inValue, the margin
                                   split at the month's trade); ProcessingSector and ExtractionSector (0.7.112,
                                   batch I2: the materials chains' two bases - a works built by SpreadPlanner,
                                   with captive use and idle-then-shed, and Mining's rule for a mine, Mining
                                   moved onto it; since 0.7.120, batch I3, Heavy Industry - labelled Iron &
                                   Steel, its arc furnaces on SCRAP - a ProcessingSector, and Mining - Iron
                                   Mining - asked the planner's money gate on the whole cost; since 0.7.123,
                                   batch I4, Iron & Steel's integrated route - the Scrap Yard, pellets, coke
                                   ovens, blast furnaces, the oxygen shop and the large mini-mill - its coke,
                                   pig iron and scrap captive and its works' power its own; since 0.7.124,
                                   batch I5, Iron Mining's four mines by type and size - hematite and
                                   magnetite, one site or twenty of one field - the plan among those that
                                   fit, LandManager.fits(), the dig and the retirement by type; since
                                   0.7.126, batch I6, CoalMining, the eighteenth sector on the end of
                                   Sectors.KEYS - its four buildings, a coking mine's raw coal washed by a
                                   preparation plant in CoalMining.flow(), its stockable coals' dig at the
                                   month's end; since 0.7.131, batch I7, Quarrying and CementConcrete, the
                                   nineteenth and twentieth - quarries on ANY stone packed onto limestone
                                   first, the limestone no buyer takes carried into aggregate, and the
                                   kilns and cement plants on ProcessingSector; since 0.7.133, batch I8,
                                   CopperMining and CopperRefining, the twenty-first and twenty-second -
                                   a sulphide field's concentrate dug as the month makes it and an oxide
                                   field's cathode leached at the mine, and the smelters, refineries and
                                   rod mills on ProcessingSector, the smelter's acid sold to the leach
                                   plants and the city's old copper bought first by the scrap
                                   refineries; Manufacturing's Wire & Cable Works draws their rod;
                                   since 0.7.138, batch I9, Forestry, the twenty-third - crews on the
                                   forest the law lets them cut, no sites, added only while it lasts
                                   120 months of every crew's cut (E), the forest regrowing a 240th of
                                   what was cut and its planted stands' growth, a Tree Plantation or a
                                   Woodlot planted on its zone while its cut outgrows the regrowth, and
                                   the standing wood a building clears sold as its salvage cut,
                                   billed by the builders; since 0.7.140, batch I10, WoodProducts,
                                   the twenty-fourth - sawmills, a panel, pulp, paper and pellet
                                   mill on ProcessingSector, the sawmills' residues and the pulp
                                   mill's pulp to its own mills first, the pulp mill's liquor its
                                   own power and 13,500 kW sold, the paper mill on fuel oil, and
                                   Forestry's logs bought before the world's) - each new sector held
                                   by its own check: CoalMiningCheck, QuarryingCheck and
                                   CementConcreteCheck, CopperMiningCheck and CopperRefiningCheck,
                                   ForestryCheck and WoodProductsCheck; GD4 adds GoldMining,
                                   the twenty-fifth, on ExtractionSector, with gold fields by geology,
                                   declining recovered grades, and the mint buying under Gold;
                                   GoldMiningCheck holds its exports, mint and money audit;
                                   Mining.java is the shape to copy for a mine (on ExtractionSector
                                   since 0.7.112), CementConcrete.java the shortest of all (0.7.131,
                                   on ProcessingSector) and Materials.java the shortest on Sector;
                                   since 0.8.5 (batch FR2; spec-freight 3.1) Freight in the
                                   railway's slot of Sectors.KEYS, where the Rail sector was - the city's
                                   carrier, its railway the Rail division - and Haulage, its trucks,
                                   the city leg of every bulk tonne billed once (HaulageCheck); since
                                   0.8.6 (batch FR7) the Rail Depot and a station before any track
                                   (RailDepotCheck); since 0.8.7 (batch FR3) PortDivision, its third
                                   division, the crews that work the city's berths and pay it port
                                   dues (LandlordPortCheck); since 0.8.9 (batch FR6) the city's own
                                   bulk and the port yard on the railway (HomeRailCheck)
                                   itself
        BondMarket.java, CorporateBond.java, OrderBook.java, InterimLoan.java
                                   the businesses' bonds (0.7.12): the market and each participant's rule, the
                                   bond, the limit-order book the bonds and (since round 2) the shares trade on
                                   - Exchange is the shares' side - and the loan lent after a default (the
                                   project's the-firms-sell-bonds.md)
        Rollover.java              the treasury's rollover of what falls due next month (0.7.13): the setting,
                                   the ledger of the surplus it has netted and the record; Game's ROLLING WHAT
                                   FALLS DUE reads the city and books the issues (the project's
                                   rolling-what-falls-due.md); since 0.8.17 (batch CD2) its own cap
        Auction.java, AuctionTally.java, CapSetting.java
                                   the city's paper sold at auction (0.8.17, batch CD2): the bidders, each by
                                   its own rule (the households, the firms, the world, the bank), the one
                                   clearing yield, capped or Fill it; the tally of the sales booked (D33);
                                   a cap as the save keeps it (docs/studies/spec-city-debt.md 4; AuctionCheck)
        IssueCapCheck.java         ASH4-A: one issue of the city's paper takes at most a quarter of the households' spare (Auction.MAX_SPARE_IN_ONE_ISSUE) - each cell's payment through the production sale and settle, the rest to the other bidders and the short sale as before, a small issue to the bit as on main, the bidders read bare after every writer, and the cap counted in a played city
        HeldQuotesCheck.java       AP10: the auctions, bidders and orders one reading of the advice holds (WorksValue, THE QUOTES HELD FOR ONE READING) are the bare ones to the bit and go at its end; a households' cap that cannot bind reads no table (Auction.Dearest)
        MoneyPagesCheck.java       UX12: the Bank, the central bank and Trade in the panel - every page fits at two windows, after a month, in a city of millions, with its banks in danger, on a peg and in a band; each dial is one control that says the value the model holds, its ends, its step and what the law refuses; the doors land; danger coloured at the model's own lines; one alert once; nothing held or earned one line (ui.MoneyBench); Trade's figures and doors, and the bank's home book
        SankeyCheck.java           UX24: the one Sankey drawer - the arithmetic on fixtures, the layout to scale, every width summed to the figures it splits on the young town month by month and on the city of millions (Trade's river and every sector's Operations), and with SankeyPaneSections.java the pane kept across the clock and its camera (fit, 200%, 400%, the hairlines, a double-click)
        SectorPictureCheck.java    UX25: every sector's picture - each key taken by exactly one of the refinery's, the ten industries' and SectorView's; every works and good footing, again by its own sums; every figure the model's (the input and output rows, the trade record's fills, the build card's one more, the plant's ratios); from where, the study's rows with no counterpart drawn as they say; the layout to scale at 1,200, Wide's and 2,400; the money form footing to SectorFlow and the income statement; after a load; the pane kept on the bench with its camera held - on the young town given every sector and the big city; since SCT1 (2026-12-12) also UX26's whole chain picture, ChainPictureCheck's until then, on the same big city (section 9): every trade and named bill, stage, structure and run getter, dollar width, abroad measure, recipe path, scratch reload and the kept camera, a sector with nothing drawing no edge; ui/ChainPaneCheck.java proves the pane by pixels and actual lighting
        YieldCurve.java            the city's curve (0.8.15, batch CD1; docs/studies/spec-city-debt.md 3): a
                                   discount factor for every month to fifty years, the forward the dial the
                                   market expects plus the credit spreads, compounded, with the term
                                   premium less the central bank's compression on top - every payment of a
                                   piece discounted at its own month's factor, so a piece's yield is solved
                                   from its price; pure, DebtManager builds it from the city - CurveCheck
                                   holds it
        TreasuryFund.java          the city's fund (0.7.14): its cash, its two dials (what goes in, and since
                                   0.7.48 what it withdraws), its rule's statics, the
                                   rescues and the bank's preferred offer as a record; the books themselves
                                   are the register's and the bonds' city holdings, and Game's THE CITY'S
                                   FUND AND THE BANK'S RESCUE runs it
        FundLedger.java, FundView.java
                                   the fund's cost basis (0.7.39): each holding's adjusted cost base by the
                                   average-cost method, what it realized and paid, and the record of what the
                                   fund did, booked where its holdings move - bookkeeping, saved inside the
                                   fund's state - and the pure door the fund's pages read it all through
                                   (positions, the return, search, a ticket's quote, the record); FundLedgerCheck
                                   holds both (the project's spec-fund-0739.md)
        ConstructionControl.java   the player's hand on the construction queue (0.7.22): the city's order of
                                   its own sites, rushes on overtime, cancels and the shells they leave,
                                   demolitions and buy-outs (since 0.7.106 a demolition recovers
                                   SALVAGE_SHARE, a quarter, of its material), and since 0.7.70 its gravel
                                   roads paved - the state, saved under one key, and each rule's
                                   arithmetic with its source; BuildingManager applies the crews and Game's
                                   THE PLAYER'S HAND ON THE QUEUE moves the money. Since 0.7.129 (batch
                                   T1-B) the model's own rule beside the hand: while anybody lies unburied,
                                   the city's death-care sites head its order and take its share of the
                                   crews first (BuildingManager, DEATH CARE FIRST WHILE THE DEAD WAIT;
                                   DeathCareFirstCheck holds it on a fixture that causes the trap); and
                                   since 0.7.130 (batch T1-C) a depot on site, the builders' own or one
                                   the city bought, that the crews' rule would keep there past the months
                                   the builders expand at, and the city could staff, is built off the top
                                   of the builders' whole month, with that death care beside it at one
                                   priority (BuildingManager, THE BUILDERS' OWN DEPOTS FIRST;
                                   BuildersFirstCheck holds it on a fixture that causes the stall); and
                                   since SW2 (2026-11-30), while water is short and the player has set no
                                   order, the city's water works that would cover it come next, out of the
                                   city's share (BuildingManager, THE WATER WORKS FIRST WHILE WATER IS
                                   SHORT; WaterFirstCheck holds it on a town it keeps short)
        WaterSettled.java          the city's water as its last month settled it (SW2): what that rule reads, struck
                                   once the month's services settle, saved, and moved by nothing else
        BuildersShort.java         the builders short (FC1, 2026-11-02): the premium every order's work pays as the
                                   queue outgrows what the repairs leave the sites, and the foreign contractor that
                                   takes the orders at twice the price once they leave none, builds the builders'
                                   own depots first and is paid abroad (BuildingManager.orderPriceMultiplier(),
                                   Game's THE FOREIGN CREWS, Construction's book); ConstructionTrapCheck holds it
                                   on a city whose repairs take all but a sliver of the builders' month
        StrategicReserve.java      the city's strategic reserve of crude (0.7.85): what its tanks hold and cost,
                                   the fill ordered and the release standing, the city's side of crude's
                                   clearing (Markets.CityTrader) and the month the next strike settles;
                                   Game's THE STRATEGIC RESERVE pulls the levers and pays - OilCheck 16
                                   holds it (docs/studies/spec-oil.md 2.8)
        FuelSplit.java             FUEL split into the PETROL and DIESEL it became (0.7.76): a save written
                                   before then converted once, on its load, before anything is restored -
                                   every FUEL figure by the drivers' share of the month's litres, the
                                   railway's own all diesel, no money moving; OilCheck 10 holds it
                                   (docs/studies/spec-oil.md 3)
        Ports.java, BoatSchedule.java
                                   the city's sea terminals (0.7.86): each kind of cargo's berths, the share
                                   of its goods they take before or after the railway, the band they narrow
                                   (Ports.factor(), at the railway's step 5) and the month's tonnes by sea,
                                   saved under one key; and the month's ships as a pure function of time -
                                   the calls those tonnes make, each boat's place on its route, a frame's
                                   query - never saved, the map's to draw (since 0.7.97). PortCheck holds
                                   both, MapCheck 9 the boats on the map (docs/studies/spec-oil.md
                                   2.9-2.10); since 0.8.7 (batch FR3) the Bulk Berth, the Handysize and
                                   Supramax classes a berth's ships list admits, and a berth that pays
                                   back on the port dues (berthPaysBack(), payingTerminal()) -
                                   LandlordPortCheck holds them
        DecisionLog.java           what the player decided, and when (0.7.23): every change of a policy and
                                   every spend at scale, recorded where it is applied, held while a city is
                                   founded or loaded, saved under one key; the History chart's flags
        ChartModel.java            a time chart's arithmetic without the toolkit (0.7.23): the window and how
                                   pan, zoom and ranges move it, the year ticks, nice value scales, the
                                   episode lane's rows and the flags, and since 0.7.50 the copy a chart
                                   draws from and the stack's runs; ui/TimeChart.java draws it, ChartCheck
                                   holds it
        CityNeeds.java             NEEDS YOU, measured (0.7.24): everything with a lever against its own line,
                                   in the panel's order - moved out of ui/SummaryScreen whole, so the left
                                   panel, the header's "Needs you" chip (both gone with UX3: the alert row reads it
                                   through Alerts) and the Build overview read one list;
                                   and SERVED (0.7.41), the one verdict every service gauge is read by -
                                   supply over demand, its lines turned over; since 0.7.106 a care row's
                                   supply the staffed beds less the priced out; since UX4 every kind's
                                   (met()), the eleven circles of the needs sidebar (rings()) and the one need
                                   that speaks for a group (least())
        BuildAdvice.java           the Build tab's categories and measures, each measure's figure before and
                                   after an order by the model's own arithmetic, and the rule behind the
                                   overview's WHAT WOULD HELP MOST (0.7.24; since 0.7.51 priced with its
                                   ground and sized to the businesses' projection, since 0.7.70 a road
                                   over its life, since 0.7.71 a care building the size that fits the
                                   need, since 0.7.101 every building its order over its life for what
                                   it will serve - power, water, roads and care as the city grows into
                                   it - and an iron field's pay-back, the test player's rule; since 0.7.106
                                   care's places the beds less the priced out); advice, not a model
                                   change - BuildAdviceCheck, RoadCheck and ChildcareCheck hold it
        AutoBuilder.java           automatic building (0.7.73): the player's switch and two dials (a
                                   spare margin, a debt limit - since 0.7.81 the city's debt over a year
                                   of GDP, since 0.7.101 all it owes over the year it has recorded, 240%
                                   by default and to 600%, and "Build from cash anyway" for when it is
                                   over), and the month's pass that orders the build advice's own cards
                                   for the city's works within the builders and the limit (a first of a
                                   kind from the cash alone) - since 0.7.104 power, water, care and death
                                   care whatever they cost to run, a school, station, prison or line only
                                   as far as it pays back over its life (the budget until then) - since
                                   0.7.77 buying the bare ground they lack as Build's land shortcut would,
                                   since 0.7.101 only an order's own, and the next card in the advice's
                                   ranking where the money, the ground or the payback will not run to the
                                   first - borrowing on the funding page's bond; its log, its inbox
                                   notices - AutoBuildCheck holds it; since AL1 (2026-11-09) the pass
                                   that met an order short of ground links the island the city owns
                                   ground on (BuildAdvice.linkFor(): a Highway or Road Bridge where the
                                   survey finds a crossing, else the cheapest terminal on the island's
                                   shore and one at home) - IslandLinkCheck holds it, with the test
                                   player's linkIslands() (LongPlaytest) that reads the same rule
        BuildCard.java             one build card's figures for all 143 buildings (0.7.25): what it gives the
                                   city and in what unit, its money and scarce-resource bars, the group it is
                                   compared within and its tags, the investors' word and the first gate it
                                   fails for them (since 0.7.75 every gate, with what it would earn, cost and
                                   take to pay back: appraise(); since 0.7.122 the last of them consider()'s
                                   brake, the interest on its whole cost - INTEREST, through
                                   Game.interestTest() - a landlord's home not asked it), the verdict on an
                                   order; since 0.7.142 (batch I13) a materials building's own lines - where
                                   it stands on its typed field, how its sector's planner weighs it on its
                                   whole cost with its lorries (the investors' "this one:" its gate), its
                                   own power, the old metal a yard buys, who here buys what it makes, a
                                   crew's E - and the nine industries' pages' chain (chainLines()); since
                                   UX7 its group's supply, what is on site by who pays, whether the city
                                   needs or can staff one, and the most per $ of those that pay; pure -
                                   BuildCardCheck holds it
        SectorFlow.java            one business's month as a flow (0.7.30): each good in and out, its units off
                                   the production rows and its money off the statement, the plant's six
                                   throttles and the rate they multiply to; what the Sectors screen's
                                   Operations page draws; pure - SectorFlowCheck holds it
        RefineryView.java          the refinery's month as a picture (0.7.95): the crude and where it was bought,
                                   the column's cuts, each unit's run, spread and gate, the products and who took
                                   them, the flow traced cut to unit to product, and the pictogram's layout to
                                   scale with its words and colours; what Refining's Operations page paints;
                                   pure - RefineryViewCheck holds it (docs/studies/spec-oil.md 2.12)
        OilView.java               the oil industry on one page (0.7.96): the wells by kind and what they would
                                   lift over ten years if nothing new were built, each pool within its oil;
                                   every kind of refinery unit with its spread and the gate that stops one
                                   more; every product's price and month off the refinery picture's; the
                                   strategic reserve and its levers' reach; the chart and every word; what
                                   Oil's Operations page paints - pure, OilViewCheck holds it
                                   (docs/studies/spec-oil.md 2.13)
        IndustryView.java          each materials industry's month as a picture (0.7.141, batch I11): for the
                                   nine - Iron Mining to Wood Products - the fields by type as vessels filled to
                                   what remains, or the forest; each feed by where it came from (its own works,
                                   each seller here off the month's fills, the old metal, the world); each kind
                                   of building with its run, the last one's earnings as the idle book counts
                                   them and one more weighed at every gate in SpreadPlanner's words
                                   (ProcessingSector.appraise(), ExtractionSector.appraise()); each product
                                   made, kept, sold by buyer, carried and shipped; the power made, drawn and
                                   sold; Forestry's settling point and planting line; its words, colours and a
                                   roof per industry - pure, IndustryViewCheck holds it (every good balancing
                                   against its warehouse's move); IndustryPicture lays it out and
                                   ui/SectorScreen draws it (docs/studies/spec-materials.md 2.13)
        IndustryPicture.java       the nine's pictures laid out to scale (0.7.143, batch I12): IndustryView's
                                   month traced end to end (trace(): each good split over the kinds that made
                                   and used it) and laid out as RefineryView's picture is - a mine's fields as
                                   vessels filled to what is left, or a works' feeds by origin, the imports
                                   hatched; the works in ranks; the tank under the industry's roof (pit, camp,
                                   furnace, kiln, mill); the takers; one scale, in tonnes (the forest's m3) -
                                   and the strip of cells under it; pure, ui/SectorScreen's OPERATIONS paints
                                   it with the refinery's painter, IndustryViewCheck 12 holds it
        SectorView.java            every other sector's month as a picture's figures (UX25): fourteen sectors
                                   with no picture of their own (not the refinery, not IndustryView's ten),
                                   the goods makers in units and tonnes, the rest in money; each feed by
                                   seller off the trade record, the world, its own works and its store; each
                                   kind of works at its run with one more weighed by BuildCard.investors();
                                   each product by taker; the closing bands (recipe, store, fleet, idle,
                                   added) that make every works and good foot; the tank; the added value in
                                   the income statement's rows; booksGap(), the books' sales less the
                                   record's, named and not mended - pure, SectorPictureCheck holds it
        SectorPicture.java         SectorView laid out to one scale (UX25): feeds by seller, the works filled
                                   to their run, the tank under the sector's roof (shop, kitchen, office,
                                   site, depot and the materials' five), the takers; ribbon tips, the strip
                                   and the words - pure, ui/SectorScreen's The month paints it first on the
                                   page (SectorPane, on UX24's camera; on Real Estate's under the homes card,
                                   REU1), SectorPictureCheck 5 holds it
        HousingView.java           the landlords' homes as the model holds them (REU1): every form standing or
                                   on site, its classes' four owners' titles let, empty and listed, rents,
                                   quotes, last trades and their staleness, the listings by seller and age,
                                   who the month left out, Real Estate's books, the owners' bills, the common
                                   accounts and the parking pool's S = I + L + V - pure, every figure a model
                                   getter's, HousingViewCheck holds it; since HO5 also homes(), the study's
                                   HomeMarketView: who owns, the market the households buy in, the bank's
                                   card and mortgage books, for Household money and the Bank's Lending
        HousingPicture.java        HousingView laid out to one scale (REU1): a bar a form in its owners' parts,
                                   the listed hatched, the on-site dashed, one mark a form; the parking block,
                                   the legend, the strip of eight cells, the listings and the table of classes
                                   - pure, ui/SectorScreen's THE MONTH · THE HOMES paints it (HousingPane)
        Sankey.java                one flow as nodes and links (UX24): the links put by the builder (a zero
                                   draws nothing, a negative is refused and listed, close() adds the one
                                   CLOSING band a node needs to foot), what does not foot (foot()), and the
                                   layout to scale - columns, a node as tall as the larger of its ins and
                                   outs, the bands stacked in order, MIN_PX hairlines counted, the labels
                                   set apart; pure, ui/SankeyPane draws it, SankeyCheck holds it
        TradeRiver.java            Trade's month as a Sankey (UX24, was TradeScreen.bopRiver): sold abroad,
                                   income and capital in on the left, bought abroad, income and capital out
                                   on the right, THE MONTH between and the deficit or surplus its closing
                                   band; pure, every figure ForeignAccounts' own
        HouseholdFlow.java         a household's month as a Sankey (UX20, mockup 11): pay, pensions and
                                   transfers in; taxes, rent, the basket, the fee parts, fuel, fares and
                                   parking out; what is left over, or the short the savings or a loan
                                   cover, its closing band - for a shape and band, or a pay tier's row;
                                   pure, People > Household money draws it, SankeyCheck holds it
        HouseholdBooks.java        a household's books' figures (HHS1, REV-HHS1 delta 3): the shares of
                                   take-home, the months owed, the ledger's gap, a tier's take-home, the
                                   plan held below the want, a cell's part of the city; the model's getters
                                   put together, pure, PeopleScreen formats them, PanelPagesCheck 12d holds it
        GovernmentFlow.java, BudgetLines.java
                                   Government's month as a Sankey (UX20, mockup 14): each tax and income
                                   in, each line of spending out, the surplus or the deficit its closing
                                   band, the gains no cash paid beside it; BudgetLines is the one list of
                                   Revenue's and Spending's lines both the flow and the pages read; pure,
                                   SankeyCheck and BooksPanelCheck hold them
        FreightView.java, TradeBand.java
                                   the freight screens' figures (0.8.11, batch FR4; spec-freight 6): the
                                   Freight sector's divisions as its page's strip (All, Haulage, Rail,
                                   Ports) and Infrastructure › Freight and › Ports draw them - the month's
                                   tonnes by leg and mode, each division's fleet against its need, its
                                   quote and its bill - and a works' own strip of how its tonnes move; and
                                   the Trade tab's freight band split into its legs (the world's margin,
                                   the long haul by mode, the quay, the city leg), a good's gap a unit and
                                   the whole over the month's trade; pure, every figure a model getter's -
                                   FreightViewCheck and TradeBandCheck hold them
        SectorStatements.java      one business's month as formal statements (0.7.74): profit or loss through
                                   gross and operating profit, the classified sheet, the cash flow in three
                                   sections, the changes in equity (since 0.7.75 in columns, share capital and
                                   what it kept) and the debt schedule by kind - and the bank's - each a list of
                                   rows, its format by Sector.statementFormat(); every bottom line the model's
                                   own (since 0.7.102 the sheet read at the month's close, and what borrowing
                                   cost up front expensed over each debt's life); pure - ui/StatementView
                                   draws it, SectorStatementCheck holds it
        GovernmentView.java        the government's net financial wealth in years of recorded revenue, its band and
                                   the three existing policy doors (GV1); GovernmentViewCheck holds the bridge and previews
        GovernmentPlayer.java      the test player's January response to that band (GV1/GV2), shared by LongPlaytest,
                                   the ensemble and WealthRun; never called by a live city; GovernmentPlayerCheck holds it
        SchoolingLadder.java       WG3/WS2's qualification pay after course fees, wages forgone and waiting,
                                   over HS2's expected remaining working stages; historical WageLadder is unchanged;
                                   SchoolingLadderCheck's independent monthly ledgers and EducationCheck hold it,
                                   SchoolingPageCheck through ui/SchoolingProbe holds Policy's actual bar inputs
        PolicyPreview.java         what a staged set of the Policy tab's dials would do (0.7.36): the tax take
                                   under another policy line by line, and THE BUDGET before and after, each
                                   line its owner's read of a detached TaxPolicy.copy() - since 0.7.48
                                   the fund's withdrawal, and since 0.7.52 the rule at each step of its
                                   strictness (CentralBankCheck 21); advice, not a model change -
                                   PolicyPreviewCheck holds it
        PolicyDates.java           when Canada first had each Policy lever, as pure data (R0, 2026-11-04;
                                   research-1900.md 7.1): the Lever enum's year and month (canadaMonth(),
                                   a year-only date in January; the levers a city had before 1900 at month
                                   1, each with its reason), the study's entry key, the act and its first
                                   terms; and the dollar's gold years (GOLD_SUSPENDED, GOLD_RETURN,
                                   GOLD_END, goldPeriod(), R0f). From R0 to OP1 (2026-11-19) the levers
                                   opened on those dates and a law find brought one forward; since OP1
                                   every lever is open from the founding (TaxPolicy.openAtFounding()) and
                                   the dates are history's record, which the law rows of research.json carry
        PolicyOpenCheck.java       every lever open from month 1 (OP1, replacing R0's PolicyDatesCheck):
                                   the table of 7.1 typed out as the record, the opening rates in a 1900
                                   city and a default one, every setter taking in month 1 and standing a
                                   month on, Money the player's from the founding, a law find opening
                                   nothing, no screen or notice telling a date, no gate member declared
        HomeFuel.java              the homes' lamp oil and coal (R0c, 2026-11-05; research-1900.md 4): the
                                   shares of the homes lit by a lamp and heated by a stove, the litres and
                                   tonnes a home burns, and the month's sale Retail.sellHomeFuel() strikes;
                                   both shares 0 in a default city; the year's in one founded the 1900 way
                                   since R0e, its held sale saved - Forms1900Check holds it
        Forms1900Check.java        the 1900 forms, built off (R0c): the twins at 0 to the bit, the farm's
                                   horses eating its own crop captive and their hands, steam off the grid
                                   onto coal, Haulage's horse and wagon (no diesel, crops, carters, fewer
                                   trucks, the quote), the homes' lamp oil and coal, and the money's audit
                                   with each on
        BasketYearCheck.java       the household's basket by year (R0e, 2026-11-07; research-1900.md 5.4
                                   item 5): consumption.json's years, read only in a city founded the 1900
                                   way - bread baked at home from grain, the homes' lamp and stove shares,
                                   the cap on the cars, the held fuel sale through a save, today's from the
                                   last knot, and a default city reading none of it
        Village1900Check.java      why the 1900 city stalls (R1g, 2026-11-19; docs/queue/R1g-notes.md):
                                   the playtest's village founded the 1900 way beside today's twin, played
                                   the playtest's way for five years - the rent over its target at 1901's
                                   wages, the diploma posts beyond the workers, the exporters' staffing
                                   gate, nobody arriving, and the treasury owing nothing
        FoundingSchools.java       the schools and the faculty a city is founded with (EDU2, 2026-11-30;
                                   docs/queue/EDU2-notes.md): none, 1900's or today's, an endowment as the
                                   founding care is, sized by Education's THE FOUNDING SCHOOLS dials, read
                                   by BuildingManager's places and Game.foundingFaculty(), saved by name
        FoundingSchoolsCheck.java  each preset both ways against a twin without them, the endowments, a
                                   school built beside them, what they teach and charge, the faculty's
                                   posts, the save and an older one, and the first university not listed
                                   for them
        SchoolAttendance.java      who goes to school by year (EDU3, 2026-12-02; docs/queue/EDU3-notes.md):
                                   the share of a basic stage's age who would take a seat, in a city
                                   founded the 1900 way, from NCES's Digest (tables 201.20 and 201.10), the
                                   year's ratio over today's held at one; Education strikes its seats on it
        SchoolAttendanceCheck.java the two series against their tables, today's city's schools to the bit,
                                   1900's high school teaching a tenth of its teens, those taught and not
                                   conserving by age, the advice's need, and the share through a save
        Equipment.java             a piece of equipment a template carries (R1, 2026-11-05; research-design
                                   2.1-2.2): its id, since (a year, or a catalogue code: since R2 known
                                   from its entry's month in research.json),
                                   the 1900 form it ends (STEAM, FARM_HORSES, CART_HORSES), what fitting it
                                   buys, its work and life; read from buildings.json's "equipment"; since
                                   R1c a piece may end no form, its template's recipe piece
        Recipe.java                a way a building runs (R1c, 2026-11-05; research-design 2.1): what it
                                   uses and makes, its posts, draw, gen, water and consumables, its since
                                   and the piece it needs; read from buildings.json's "recipes", the top
                                   level the default
        Recipes.java               the best recipe each part of a stack can run at the city's prices, only
                                   in a city founded the 1900 way, set on the template as the mix of its
                                   fitted and unfitted parts; chosen where the Policy hears the month,
                                   applied again after the sites advance and on a load; saved by template id
        RecipeChange.java          R2d's sourced signed undo for one discovery, independent of other pieces.
        RecipeChanges.java         Composes those changes, preserving saved process choices and each piece's fitted count.
        NewUnit.java               QN1's one new building as it would run (its fitted pieces and process), a value beside
                                   its template, which every order, stack and key keeps; what future readers read
        HistoricalRecipeCheck.java R2d's per-row date/fitting fixtures, both fitting orders, default and real-clock checks.
        PostwarRecipeCheck.java    R2e's postwar row transitions, independent and catalyst-stage composition, wood dates and default control.
        ModernRowsCheck.java       R6f's M12, B10 and L8 on both sides of their months: the stays factor, the Contact Centre's agents,
                                   the bank's conservation buffer; a default city unchanged; a held city across a save
        NewUnitCheck.java          QN1's new-building readers: the rejected robot's 300 posts, staffing, the order bar, the bank's
                                   clerks and fee boundary, identities, what is on site and the power ahead
        HistoricalLicenceCheck.java Independent recipe/piece and rail patent invoices, closed audits, saved bills and exemptions.
        RecipeCheck.java           R1c's recipes: the data read, a default city choosing nothing, the best
                                   recipe at the city's prices, known and runnable, the mix, the piece's
                                   gain, the save, New Game, and the shipped rows in a 1900 town
        LicenceFees.java           imported patent rent in 1900-way cities (R2c): net planner and fitting
                                   gains, firms' IP service imports at the strike, saved statement and history
        LicenceFeesCheck.java      positive payments, same-month money and foreign accounts, expiry,
                                   exemptions, equal-gross ranking and nonzero save/read fixtures
        MedicalRows.java           which medical rows (M, PM) a 1900-way city knows in a month and how far
                                   ahead of the world it found each (R2f, 2026-11-16; research-design Q17);
                                   TODAY in a default city. CausesOfDeath's steps and Sickness's undone
                                   constants read it
        MedicineCheck.java         R2f's rows: every medical row mapped, the steps history's, no find to the
                                   bit, a find ahead brings a step forward, the undone constants switch at
                                   the row's month or a find, a ring and a real 1900 city read them
        ResearchCatalog.java       the research catalogue (R2, 2026-11-05; research-design 4, research-1900
                                   8): research.json's 89 discoveries, each with its field, kind, history's
                                   month (the law rows PolicyDates' own), what it needs, its fee and its
                                   work by the study's rule; knownFrom() the one reading of a "since"
        ResearchCheck.java         R2's catalogue: the file read whole, the needs dated no later, history's
                                   months against the tables and PolicyDates, the work rule, the reader's
                                   refusals, buildings.json's codes and each known from its entry's month
        ResearchView.java          what the research screens draw (R5, 2026-11-06; research-design 5.5,
                                   6.2): every discovery on a timeline, found here or from abroad, the
                                   recipes in use, the equipment rows with each verdict, a building's
                                   origin and NEW, City History's discovery flags; empty in a default city
                                   (R3b: also the Overview and Funding pages' reads - a field's reach,
                                   its card, a staged grant - and the cached preview with its words; since FB13 the
                                   licence line a building's card draws, from LicenceFees' own reads)
        ResearchViewCheck.java     R5's reads on a default city and a 1900 one, the series kept, and
                                   researchTown(), the 1900 city the research screens' KeptCheck shares
                                   (R3b: sections 11-19, the Overview, the Funding card, the preview, the dials, the schools, R5's
                                   gate-review reads and a default city, held to the model's own reads)
        ResearchPreview.java       what a set of research dials would find here over ten years (R3b,
                                   2026-11-06; research-design 5.4, 6.2): Research.month() on arrays over
                                   400 draws of the hidden sizes, never the city's own - the dial card's
                                   preview; a path over given sizes the harness holds to month()
        ResearchPreviewCheck.java  R3b's preview: the study's two cities (June 1955, June 1979) against its
                                   figures and its model written again, the path against Research.month()
                                   over the same sizes, the draw, reproducible and cached, the words
        EquipmentForms.java        R0c's shares set from the buildings still without the piece that ends
                                   each form (BuildingsStacks' unfitted counts, saved by template id),
                                   weighted by draw, land or truck room, only where a count is or was;
                                   called where the Policy hears the month and again on a load (R1), and
                                   since R1b once more right after the month's sites advance (at rest)
        EquipmentFit.java          the payback rule (research-design 2.2 steps 1-4) as each piece's verdict
                                   (FITTED, NOT_KNOWN, PAYS, NOT_YET) at the city's prices, the rate and
                                   hurdle of a building order of its whole cost, and the sector's rank by
                                   earnings on cost (R1); since R1b a new building's verdict and choose(),
                                   a sector's next building against its best fitting in SpreadPlanner.best()
        Fittings.java              the fittings on site (R1b): one job a building and a piece, worked by the
                                   builders' crews after the repairs and before the sites, first ordered
                                   first (Game.fit(), workTheFittings(), fitForCity()); saved
        FittingCheck.java          R1b's fit acted on: the forms at rest and cleared, the 1900 founding, what
                                   a new building comes with, the order ranked with the buildings, its money,
                                   goods and work, one at a time, the depot's trucks, the player's Fit, the save
        Fitout.java                R1e's new building's equipment as its order fixes it: the pieces it comes
                                   without (fittedForNew() at the quote), what that makes its cash and points
                                   (each built-in piece its goods at the catalogue's prices and its work);
                                   on site as BuildingsStacks' lots, delivered at the finish, saved
        FitoutCheck.java           R1e's orders: the split, the default city, two orders, a discovery on site,
                                   a save mid-build, the receipts, VAT and investment, the shell, R1d kept
        DriverlessTruckCheck.java  R6b's FE1: the driven share's dials, the kit unknown then known by history or
                                   a find, its gain, the depots fitted (tonnes a truck, the drivers struck), the
                                   room-weighted share, a city founded today's way at 1, a played count
        SulphideLeachCheck.java    R6b's FE2: the Sulphide Leach & SX-EW Plant's row, known from FE2's month in a
                                   1900 city and never in one founded today's way, its cathode on a sulphide
                                   field with no smelter, the plan against the Mine & Mill, a played count
        HydrogenSteelCheck.java    R6b's FE4: the Hydrogen Steel Works' row, known from FE4's month, where it
                                   pays and where it does not on the grid's price, its captive pellets, nothing
                                   moved without it, a played count
        EquipmentCheck.java        R1's equipment: the data read, none unfitted in a played city, the counts
                                   setting the forms and the save carrying them, the rule's arithmetic, the
                                   verdicts at the city's prices, and the verdict changing nothing
        Expectations.java          the anchor (0.7.42): expected inflation, the central bank's credibility and
                                   the expected price level every money constant that prices something is
                                   struck at, at the top of every month (Game.restrikeMoneyConstants());
                                   ExpectationsCheck holds it (docs/studies/spec-inflation.md)
        SupplierCredit.java        the grocers' trade credit (0.7.44): what the shops owe their suppliers for
                                   stock bought on credit when the till could not pay, struck at the clearing
                                   and repaid at the next strike out of the sale it stocked, on both sides'
                                   books, the world's share in the money audit; SupplierCreditCheck holds it
        World.java, Resource.java, Deposit.java, CityLand.java, LandDrawing.java
                                   the world a city stands on (0.7.56: one seed's coast, lakes, river and
                                   fields of seven resources; since 0.7.99 a tenth as many fields, each ten
                                   times bigger, in clusters, and no iron asked of a founding) and the
                                   city's land on it (0.7.57; since 0.7.67 whole blocks of a grid, six
                                   offers a side; HA1 removes obsolete load converters, and since 0.7.99 the ground
                                   it brings holding the old world's fields; since 0.7.106 a new city's
                                   centre its rings and its founding lake's blocks, one water plant's fresh
                                   water; since 0.7.110 each field of a type, Deposit.type() and
                                   Resource.typesOf(); since 0.7.115 a world's key, World.Key: the
                                   generated world a seed makes, or the real Earth round a spot; since
                                   0.7.127 seven kinds of ground, ICE and DESERT after the five, and one
                                   rule for dry ground, World.dry(), that every test of it asks; since
                                   0.7.142 an offer's fields by type, CityLand.fieldsOnByType(), the land
                                   office's hover) - LandManager and LandMarket sell it, WorldCheck and
                                   LandCheck hold it
                                   (docs/studies/spec-land.md and spec-grid.md)
        EarthProj.java, EarthData.java, EarthTerrain.java, Geology.java
                                   the real Earth for "the world as planet Earth" (0.7.111, batch E1;
                                   docs/studies/spec-earth.md): Lambert's azimuthal equal-area projection
                                   centred on a city's spot (forward, inverse, plots in metres, a cell's
                                   area on the planet, a tile's corners blended), and the reader of
                                   earth-1.bin (its layers, 1-degree tiles inflated into an LRU, shares,
                                   rivers, small lakes, geology, places, the file's identity), ported from
                                   tools/earth's earthread.py - EarthCheck holds both, on a fixture and on
                                   the full file; and since 0.7.115 (batch E2) an Earth world's ground,
                                   spec-earth 3's rule: a tile, line, plot or region drawn from the data's
                                   shares, rivers and small lakes with the seed's detail below them, the
                                   cells pass, the founding snap - World reaches it through an Earth key,
                                   which only harnesses made until E4 (0.7.121); EarthTerrainCheck holds
                                   it; and since 0.7.117 (batch E3) its deposits on real geology: Geology
                                   classes each USGS province (the rules' class, and a hand-checked table
                                   over them), holds spec-earth 4's weights, the Z that keeps the land's
                                   count of fields today's and the types' odds; an Earth cell's fields are
                                   drawn on its land times its provinces' weights, oil's with its
                                   petroleum and its offshore sea, and a field's type leans on the class
                                   under it (EarthTerrainCheck 10 to 14); and since 0.7.119 (batch E5) the
                                   map on Earth: a far node drawn from the data
                                   (EarthTerrain.farTerrain(): the rivers stroked from their vectors at
                                   least a pixel wide, thinned by width as the view widens, the small
                                   lakes from their points, the forest dithered, the void past the
                                   planet's rim; MapTiles.nodeTerrain() by key) and the hover card's
                                   nearest place and geologic province (LandMap.earthWords()) - MapCheck
                                   10; and since 0.7.121 (batch E4) the sea's depth there, the generated
                                   world's rule with the distance from the coast for the elevation earth-1
                                   does not have (EarthTerrain.SHELF_WIDTH_M, measured on the data);
                                   and since 0.7.127 (batch E7, docs/studies/spec-globe.md 3.9) ice and
                                   desert drawn from land cover's two bits, each its half-contour frayed
                                   by its own noise - ice never dry, the desert dry as grass is, each
                                   with its colour, name and legend entry (EarthTerrainCheck 15); and
                                   since 0.7.132 (batch E8, docs/studies/spec-globe.md 3.5) the
                                   orthographic projection round a view centre with a roll
                                   (EarthProj.Ortho) and the far rule through a camera
                                   (EarthTerrain.Camera): the city's plane, the far nodes byte for byte
                                   as before; a latitude-longitude grid, the planet's picture's; the
                                   globe's, its forest dithered from a fixed latitude-longitude grid
                                   (GlobeCheck); and since 0.8.12 (batch EG1, docs/studies/
                                   spec-earth2-terrain.md 8.5) oil and iron where the geology says: oil's
                                   weight a province's known petroleum a km2 against the Earth's mean
                                   (with an allowance where none is known, and a hand table for the
                                   provinces the USGS left at nought), iron's a shield's, a tenth of its
                                   class's elsewhere and twenty in a recorded iron district
                                   (Geology.multiplierAt()), the Sydney coalfield patched into its basin,
                                   an Earth field wider and fewer, a cluster kept on its province's ground;
                                   a generated world as before (EarthDepositsCheck)
        EarthSite.java             founding a city on the real Earth (0.7.121, batch E4; spec-earth.md 2
                                   and 6): whether the game has the Earth's data (gameData(), the file at
                                   EarthData.DATA_FILE, which is not in git - data/ is ignored; since
                                   f99d62c the release earth-1's asset, tools/earth/get-earth.bat fetching
                                   it - and the game runs without it), the place search, Random spot and
                                   the founding card - the snap's site, the ground within 5 km on the
                                   world's plots, the province's multipliers, the nearest iron, the
                                   refusals (the sea, ice) and warnings (a desert, no fresh water near);
                                   and why an Earth save cannot be loaded here. ui/FoundingScreen draws it
                                   (Earth | Generated, the globe, the card), Founding carries the spot,
                                   DataSave its four fields (SAVE_FORMAT 38) - EarthFoundingCheck holds it;
                                   since 0.7.127 the card's ice is the site's plot's class, and an Earth
                                   save from before ice (format 39, ICE_FORMAT) is refused
        WorldData.java             the nations' world as data (batch WN0, 2026-10-28; docs/studies/
                                   spec-nations.md 3.3): the reader of world-1.bin, the earth file's
                                   container under the magic "WORLD-1
" and its own header and index -
                                   the 196 nations (the 193 UN members, TWN, HKG, MAC) and the areas no
                                   nation holds, their money histories and monthly rates, the paths
                                   2000-2100 and each good's price path, the goods and the base year's
                                   trade by pair with make and use and the kernel's cost and pref, the
                                   freight table and the edges it is the closure of (closure()), the
                                   owner raster a 15" cell (the 1-degree tiles inflated into a small
                                   LRU) and Natural Earth's boundary lines, with the file's identity
                                   (name:SHA-256) and numbers 1-based as in the file; the kind 2 layers
                                   are read whole when it opens. locate() finds the file by -Dcbs.world
                                   or data/world-1.bin, which is not in git - tools/earth/get-earth.bat
                                   with "world-1" fetches it from the release world-1. Nothing in the
                                   model calls it yet
        WorldDataCheck.java        WorldData held to tools/world's worldread.py figure for figure on a
                                   fixture (the twelve nations and the Rotterdam window, WN0) and, when
                                   the file is named, on world-1.bin; and the file held to FORMAT.txt's
                                   promises - the 196 against the UN's list, make and use closing, the
                                   freight triangle rule, the kernel solved from a = b = 1 giving BACI's
                                   flows, a nation for every land cell of the earth file inside a border
                                   tile, the moneys and paths whole
        Nations.java               the nations beyond the city on the world's path (batch WN1,
                                   2026-10-28; docs/studies/spec-nations.md 7): each nation's year -
                                   output, people, prices, its money's rate - and each good's real price,
                                   a pure function of the path (Historical or Random, Path), the seed and
                                   the world file. Historical replays the file to 2025, then the game's
                                   rule with half-size seeded shocks; Random draws its own from 2000: a
                                   trend that converges on the US, world, region and own shocks, crises
                                   at Barro's rate, prices by income group, moneys by relative parity or
                                   their peg. Founding carries the path and seed, DataSave saves them
                                   (worldPath, pathSeed), ui/FoundingScreen picks them; Game.getNations()
                                   builds it lazily, and WN3's WorldMarket reads it every January
        NationsCheck.java          Nations held to its dials: one seed one path, Historical equal to the
                                   file to 2025, Random's swings and crises against their dials over a
                                   thousand seeded years, goods' swings, pegs held, output never negative,
                                   the ease past 2100 and a missing figure filled (WN1)
        WorldChain.java            the world market's chain (batch CU2; docs/studies/spec-world-prices.md 3):
                                   forty rows, each made good on its works' inputs at their shares of its
                                   price in buildings.json, and the order the January solves the goods in,
                                   inputs first, so a made good's price follows what it is made of (CU1
                                   found rod priced apart from its cathode)
        WorldMarket.java           the world market (batch WN3; docs/studies/spec-nations.md 4): each traded
                                   good's mill price in each of the 196 nations on a smooth spatial
                                   equilibrium (a CES gravity model on the base year's flows, exact hat
                                   algebra), solved every January from the nations' growth and the good's
                                   real price path (Anderson-accelerated, warm), and the city's band in it
                                   - the import ceiling it pays, the export floor it nets - from its site's
                                   freight to the nations, the sale fill over the binding suppliers (each at
                                   its best buyer's netback, its sales' own slope over its displacement
                                   share, capped at what that buyer uses) and the purchase fill from the
                                   cheapest landed sellers (capped at what they make), and the world's
                                   answer to its tonnes. Base is
                                   the file's, once a process (pairs, freight, the calibration that keeps
                                   the literals the prices at Halifax in 2025); WorldMarket is one city's.
                                   Game's THE WORLD MARKET solves it every January and strikes its band
                                   into each traded good's GoodsMarket every month (WN3). Since CU2 the
                                   January is chained (WorldChain): a root anchored on its reference band,
                                   a made good its inputs' landed cost plus its own part, the copper charge
                                   as money (Nations' swing), a guard against a non-finite pass
        WorldMarketCheck.java      WorldMarket held to its equations: every maker clears and the level
                                   meets the path (recomputed from the file's pairs), the reference city
                                   sees Good's literals to 1e-9, the floor never above the ceiling in every
                                   good, year, path and site, a small city a price-taker and a big one not,
                                   the month's step against a re-solve with the city's tonnes in, seeds
                                   repeat to the bit, the save round trip, the stand-in, the timings (WN3);
                                   the chained January, the recipe table against buildings.json, the guard
                                   and the copper charge (CU2)
        WorldMeasures.java         the Rankings' real-world figures (batch LB1, 2026-10-30; docs/studies/
                                   spec-leaderboards.md 6-8): the reader of the resource
                                   world/world-2025.json, tools/world/measures.py's file - the 196 nations
                                   and 62 city regions, the 70 measures, each place's latest figure of each
                                   with its year, mark and source (an estimate with its rule), the sources'
                                   licences, the two city boundaries and the CPI-U of 2015-2025 that turns a
                                   real US$ into a 2015 one. A figure the file lacks is absent (null, NaN),
                                   never 0; the format is tools/world/FORMAT-2025.txt. Rankings' Real
                                   world 2025 board reads it (LB2); the game fetches nothing
        WorldMeasuresCheck.java    WorldMeasures held to FORMAT-2025.txt: problems() is the file's rules in
                                   one method (every nation of world-1.bin once, a missing figure absent and
                                   never 0, every mark, source and rule resolving, a licence on every source,
                                   a region's shares under 1, the 2015-over-2025 ratio the CPI-U's to the
                                   last bit), the real file has none and a copy of it changed in one place
                                   has exactly that one, and the money figures agree with each other (LB1)
        CityMeasures.java          the city's figure for 51 of the Rankings' 70 measures (batch LB2,
                                   2026-10-31; spec-leaderboards 6): a pure function of a HistorySave and
                                   three figures it does not keep (the land, the age bands, the wage floor),
                                   money in whole units of the city's money (the model's thousands times
                                   THOUSANDS), a flow a year, each absent measure's reason in the javadoc;
                                   the life table is here. LB3 runs it on a saved city's history file
        Rankings.java              the Rankings board as the screen draws it (batch LB2; spec-leaderboards
                                   3, 4, 9): one pivot into US$ of 2015, then the display in the money
                                   picked (D1, D29), at this month's rate, constant 2015 or PPP (D14); Real
                                   world 2025 from WorldMeasures, Your world from Nations at the city's year
                                   on D15's ten with the city regions by share; ties share a rank, lower is
                                   better ranks ascending, no row for no figure; the lock, the sentence and
                                   the drawer. Pure; ui/RankingsScreen paints it
        RankingsCheck.java         Rankings and CityMeasures held to the study's identities: the city's own
                                   figure comes back in its own money, Money never reorders a board, real
                                   US$ is game US$ at founding, Constant holds a steady real figure, Your
                                   world's rows are Nations', the real rows' pivot, ties, lower-is-better,
                                   no figure no row, the city's figures against the history's own readers (LB2)
        PartnerTrade.java          the city's trade by partner (batch WN3; spec-nations 6 and 8): the
                                   month's and the year's trade with each nation and by good, split from the
                                   month's own fills by WorldMarket.allocate() (Game, tallyThePartners()),
                                   the finished years' tables for the history, an immutable snapshot
                                   published through a volatile for the screens (it is TradeLanes.Feed),
                                   and the save's State
        TradeFoot.java             the partners' month against the balance of payments' month (batch TPF1,
                                   built in MTI1, 2026-12-02): per side, PartnerTrade's month, what was
                                   traded after the statements' strike, what the accounts took late of last
                                   month, the services no nation is named for and the city's own goods in
                                   both, against ForeignAccounts' month, the bridge to the cent. Read
                                   between months; held by PartnersCheck 9 and LongPlaytest's TPF1 and
                                   MTI1 section on the young town and the big city
        SalesFoot.java             a sector's goods in the trade record against its books (batch CCB1, built
                                   in MTI1, 2026-12-02): per side, the month's fills, Retail's resale the
                                   markets never record (the pump, the homes' fuel), what was booked since
                                   the strike and what the statement on show took late of last month's,
                                   against the statement's goods, the bridge to the cent. Held by
                                   SectorStatementCheck's CCB1 section and LongPlaytest's TPF1, MTI1 and
                                   CCB1 section
        TradeLanes.java            the city's trade as routes on the map, without the toolkit (batch WN3,
                                   slice C; docs/studies/spec-nations.md 8, board 1): the partners over
                                   MIN_LANE as a tree of great-circle lanes from the city, a partner joining
                                   the nearest vertex of a nearer one's lane within BUNDLE_DETOUR of its
                                   direct way, each edge kept once with its sums and widths; built once
                                   a month, culled to the view, projected from unit vectors and cut as one
                                   run list a width (NationsMap.Cut), timed (LANE_FRAME_MS); the card's
                                   trade rows (NationsMap.card) and a generated world's partners as
                                   arrows at the edge (Arrows); Feed is what ui/MapView is given. Tested
                                   by GlobeCheck 13 and 14, beside NationsMap (WN2) which cuts its borders
        CallPartners.java          who each ship and train of the month calls on (batch WN7; spec-nations
                                   9): a nation drawn by the month's tonnes of the call's kind of cargo
                                   in its direction (PartnerTrade.Snapshot.cargoTonnes()), by land for a
                                   train (the host, and nodes within WorldMarket.MAX_LAND_KM), and the
                                   compass bearing of its node; immutable, one binary search a pick,
                                   read by BoatSchedule's exits and TrainSchedule's partners; held by
                                   PartnerCallsCheck
        WorldMoneys.java           the world's moneys against the US$, a month at a time (batch WN4;
                                   docs/studies/spec-exchange-rates.md 3.7, XR3 folded in): each money's
                                   PPP path, the dollar cycle, the risk-off, its nation's terms of trade from
                                   the January solve, its own swing; pegs held and soft ones broken by
                                   ForeignAccounts.hazard(); Historical the file's monthly rates to 2025;
                                   every draw a pure function of (seed, money, month); saved
                                   (DataSave.worldMoneys). Game's THE WORLD'S MONEYS IN THE MONTH steps it
                                   with the market and hands the D$ its world (ForeignAccounts, THE WORLD
                                   REACHES THE D$), the vault its cross rates (THE VAULT IN EIGHT) and the
                                   dollar the US's price path (WorldEconomy, THE US DOLLAR ON THE US'S PATH)
        WorldMoneysCheck.java      WorldMoneys held to its dials and the file: one seed one path and a
                                   reload continues it, Historical the file to the month, each swing's sd
                                   and persistence over 1,000 paths, pegs and breaks against the hazard,
                                   a risk-off by its loadings, the terms of trade a third a month, cross
                                   rates, parity, and a city on the file in step and reloaded (WN4)
        VaultMoneysCheck.java      the vault in eight (WN4): all US$ the old vault to the bit at every site,
                                   a buy by the mix, a sale from the largest, the cross revaluation, the
                                   trade mix's mapping through the pegs, the save
        PegAnchorCheck.java        the peg's anchor (WN4b): a US$ anchor the peg as it was to the bit, the
                                   held rate the peg over the anchor's price, the gap against it, choosing
                                   the anchor, a devaluation, the break, the dial's tie, the save, a city
        RealDollar.java            the real US$ of 2015 (WN4, D29; spec-exchange-rates 3.9): the D$ per 2015
                                   US$, real GDP in 2015 US$ and the real effective rate, pure functions
                                   behind Game's three getters; nothing in the model reads them (WN6 shows)
        RealDollarCheck.java       the dollar on the US's path to 1e-12, the walk with no world file, the
                                   import shock, and RealDollar's three figures on fixtures (WN4)
        PolicyRates.java           the eight central banks' policy rates (batch XR4; spec-exchange-rates
                                   3.8): Historical replays the real 2000-2025 rates of
                                   resources/policy-rates.tsv, then a Taylor rule on each anchor's inflation
                                   in quarter-point steps (Random from February 2000); saved
                                   (DataSave.policyRates). The US's is DebtManager.worldRate(), the world's
                                   price of money, handed by Game with the moneys' step
        InterestAbroadCheck.java   the table, the replay and the rule, the city reading the US's rate, no
                                   world the constant, the save, the vault earning each money's rate to the
                                   cent, and a risk-off unwinding the hot money and the carry by their
                                   stocks with the audit closing (XR4)
        GoldPrice.java             gold's price, US$ a fine troy ounce a month (batch GD1; spec-gold-money
                                   4.1): the 1900 par to March 1933, a ten-month path to Proclamation
                                   2072's $35, $35 to July 1971, then on Historical the USGS's annual price
                                   to 2025 (resources/gold-usd-annual.csv), and an AR(1) in gold's real
                                   price after (on Random from August 1971); pure, never saved, read by
                                   nothing yet (GD2 hands it to the vault)
        GoldPriceCheck.java        the pars to the digit, the table's months, a broken table refused, the
                                   rule's sigma and pull, a reload continuing the path, the paths agreeing
                                   to 1971 (GD1)
        GlobeFrame.java, GlobePicture.java
                                   the Earth's map as a globe, its model half (0.7.132, batch E8;
                                   docs/studies/spec-globe.md 3): the view - its centre in latitude and
                                   longitude, its km a pixel and its roll; zoom at the pointer, a drag,
                                   Fit; the tiers PICTURE, GROUND and PLANE; the handoff to the city's
                                   plane at HANDOFF_PLOTS, close views within REACH_KM, the roll eased
                                   to the plane's up over ROLL_NOTCHES - and the planet's picture, a
                                   class a texel at 4' made by the far rule through the grid's camera,
                                   12' first, never saved, and a frame from it in bands of rows a core;
                                   pure; since 0.7.135 (batch E9) on screen: ui/MapView's expanded map
                                   on Earth and ui/FoundingScreen's globe draw by them - W, A, S and D
                                   turning it (keyPan()), the GROUND tier near the city the plane's own
                                   far nodes through the camera (ground(), out to planeDrawsKm()) and
                                   the far rule through it past that, the last picture carried (Carry),
                                   the swap crossfaded (crossfade()), the roll eased past the reach,
                                   every frame's bands on one pool (GlobePicture.bands()), the founding
                                   globe's view() and its half-pixel handoff - GlobeCheck and MapCheck
                                   13 hold them
        LandManager.java, LandMarket.java
                                   the city's land: what it owns, what is built on and what it sells - the
                                   ore and oil its ground holds less what is taken out, since 0.7.93 the
                                   oil in two pools, the ground's and the sea's (THE TWO OIL POOLS), and
                                   since 0.7.106 the land a new city is founded with (foundingLand()),
                                   since 0.7.107 the zones and the forest law (ZONES AND THE FOREST LAW),
                                   since 0.7.110 the ground by type (THE GROUND BY TYPE) and since 0.7.138
                                   the salvage cut a clearing leaves Forestry and its planted stands'
                                   growth (THE PLANTED STANDS) - and the land office's window, six offers
                                   a side, an offer's forest priced since 0.7.138; LandCheck holds them
        LandFactors.java, LandSellers.java
                                   land bought from its nation (batch WN5; spec-nations 6): LandSellers the
                                   seller of each plot of a real-Earth world, from world-1.bin's owner layer
                                   (an area's seller, else the host; a foreign nation's sea only within 12
                                   nautical miles of its land), and an offer's ground split by seller, exact
                                   to CityLand's count; LandFactors each nation's land price against
                                   Canada's (exactly 1) from world/land-2024.json, moving with its output a
                                   head; the land office prices each part by it, Game pays each part in its
                                   seller's money and tallies what the city bought from whom. A generated
                                   world is the host's at 1, as before
        Zoning.java                zoning and the forest law (0.7.107, batch Z1): zones by sector, each a
                                   share of the dry ground or km2 at a share of the going price, and the
                                   law's two shares of the forest; LandManager's ZONES AND THE FOREST LAW
                                   works out what each zone holds, clears the forest built on and sells,
                                   assesses and buys back zoned ground at the zone's price; the zone's
                                   taxes are the sector's own offsets (Game.setZoneTax()); ZoningCheck
                                   holds it (docs/studies/spec-zoning.md and spec-materials.md 2.15).
                                   The farmland reserve (RG1): the fields' zone, by policy, holds its
                                   ground for every farm (the fields, Wind and Solar Farms) at the
                                   farmland price, LandMarket.getFarmlandPricePerSqFt() off the nation's
                                   farm land a hectare, outside the crowding premium (Game.
                                   setFarmlandReserve()); FarmlandReserveCheck holds it
        ZoningView.java            Policy › Zoning as figures (0.7.109, batch Z2): the hub's four (zoned,
                                   held, the price given up, the forest kept), the dry ground as one bar
                                   cut so its parts add up to it, a zone's row, a sector's page and the
                                   forest law's before and after a staged copy - every figure a model
                                   read; pure, ui/ZoningScreen paints it, ZoningViewCheck holds it
        LandGrid.java, GridOffers.java
                                   the block grid (0.7.65 to 0.7.67): the ground owned as a quadtree of
                                   blocks lined up with the world, the six places a side and their
                                   rectangles, and the current plotted-ground helpers in LandDrawing; old
                                   save conversion is gone (HA1) - GridCheck and LandCheck hold them
        CityMap.java, TilePainter.java, TileRaster.java, BuildingVisual.java, DistrictPicture.java
                                   the city map (0.7.60): the buildings by type in 7.68 km districts,
                                   each drawn once on its own land; since 0.7.88 a tile painted from
                                   its district's street plan, what a plan cannot hold carried to the
                                   next district and the rest packed at the city's edge (since 0.7.89
                                   within bands of CHAIN_BAND districts), and rastered when a screen
                                   asks; since 0.7.128 (batch MM1) each district's 32 x 32 picture,
                                   a pixel for 8 x 8 plots picked by a fixed hash, drawn with its plan
                                   and kept by its plots - what the far nodes draw from (MapTiles), a
                                   district under 4 of their pixels dithered by its shares, the runs
                                   and the city's edge a pixel wide at every scale; the sidecar
                                   beside the save (no picture in it); since 0.8.0 (batch I14) the
                                   materials drawn as themselves - every type of iron, oil, coal,
                                   stone and copper on its own sites by type of field, a works on
                                   as many as it takes (a Large Open-Pit Mine on twenty), each kind
                                   its look (BuildingVisual.LOOKS: pits, shafts, quarries, a leach
                                   plant, the wash plant, camps, planted forest), each processing
                                   industry's works one campus as the refinery's (GROUPS), and the
                                   zones tinted by district (CityMap.zoneTint(), ui/MapView), the
                                   sidecar FORMAT 7; since 0.8.1 (batch FR0, spec-freight 4) the
                                   network as itself - rail as ballast, sleepers and rails, double on
                                   the main line, level crossings and arterials bridging it; yards as
                                   fans of sidings with a shed, ore or boxes and wagons (the eleventh
                                   class, TRANSPORT); junctions by rule (signals, roundabouts,
                                   diamonds, a highway's end, stacks); the world line past the
                                   gateway and the far view's skeleton - the sidecar FORMAT 8;
                                   since 0.8.4 (batch FX3) a yard's fan on its line's longest clear
                                   stretch, one layout the drawing and the trains both read
                                   (TileRaster.yardLayout()); since 0.8.6 (batch FR7) the interchanges'
                                   ground (InterchangeGround), access roads from every yard, sea
                                   terminal and Truck Depot, and gravel drawn grey; since 0.8.8 (batch
                                   FR5) the trucks' routes (CityMap.truckRoutes(), accessRoutesIn());
                                   since 0.8.14 (batch CL3) each district's log of its count changes month
                                   by month, kept in the sidecar (FORMAT 9), its plan placing them in the
                                   order they came, and since 0.8.16 (batch FX6) its ground dated from the
                                   land's own records, so nothing that stands moves; since 0.8.18 (batch
                                   FX5) the railway's corners and the yards' ladders as curves the trains
                                   run along (TrackCurves), trains their real length, yards as long as a
                                   unit train along their line and drawn whole across tiles, one junction a
                                   crossing, and "Unmade street" for the legend's track (FORMAT 10); since
                                   0.8.20 (batch CL4) the four avenues and the curved streets drawn as
                                   smooth bands (TileRaster's THE AVENUES, THE CURVES); since 0.8.24
                                   (batch FX7, THE RUNS DATED) each district's journal of the plots whose
                                   kind of fixed ground (highway, track, yard) a month changed, handed to
                                   its plan and kept in the sidecar (FORMAT 11) - MapCheck 2d; since 0.8.27
                                   (batch UP3) the minimap's far node kept as three layers, land, districts
                                   and runs, each redrawn only when its key moved (MapTiles.KeptNode), and
                                   what any far node is drawn from hashed (MapTiles.nodeKey()) - MapCheck
                                   18; nothing in the model reads it - MapCheck holds it (15 the
                                   materials), RailDrawCheck and JunctionCheck the drawing
        MiniMapFrame.java          the minimap's arithmetic (0.7.134, batch MM2; docs/studies/spec-globe.md
                                   8.3): what the stamp at the rail's foot and its hover preview frame -
                                   the ground the city owns in its districts with buildings, its centre
                                   and MARGIN round them, owned ground with nothing built on it left out
                                   - at the least whole number of plots a pixel that holds it, its pixels
                                   the far nodes (MapTiles.nodePixels()) from the district pictures, and
                                   what a click opens the expanded map on; pure - ui/MiniMap drew it until UX2
                                   took the stamp away, and its frame still opens the map on the built-up
                                   ground (UserInterface.openMapOn(), Infrastructure's map links); MapCheck 12 holds it
        DepositMarks.java          the deposits the land office's map marks zoomed far out (batch LM1,
                                   2026-11-11; Jerus: "super hard to find resources"): each resource's
                                   mark, the deposits found for a box twice the view and kept until it
                                   leaves it, thinned to the one with most sites in each ICON_PX square,
                                   none past ICON_CELLS_MOST cells across; pure - ui/MapView draws the
                                   icons, MapCheck LM1 holds it; since MWT1 (2026-11-30) the world's part
                                   is read by the map's worker and drawn when it is there (Away, Near)
        EarthMemory.java           what the Earth's data and worlds keep in memory, looked up with no lock,
                                   and the ceiling that none of their locks is held under (MWT1)
        MapWaitCheck.java, ui/MapWaitBench.java
                                   the map never waits for the Earth's picture (MWT1): reads held as
                                   long as the check needs, the order of events judged and no time
        CityRuns.java              the city's highways and railway (0.7.89): laid city-wide, month by
                                   month, on corridors from the founding site's lines - straight by
                                   preference, never moved, the newest end taken first - with the
                                   rail yards near the mines; kept in the map's sidecar, each
                                   district's plan drawn round them (spec-roads-and-ports.md 2.7,
                                   2.8) - MapCheck 8 holds it; since 0.8.1 (batch FR0,
                                   docs/studies/spec-freight-and-infrastructure.md 4) each net's spine
                                   laid toward the gateway, its gateway arm first, the bearing in the
                                   sidecar (FORMAT 8), and the main line from the gateway to the
                                   freight station (the yard nearest it), double with a Freight Line -
                                   GatewayCheck and MainLineCheck hold them; since 0.8.18 (batch FX5) each
                                   yard laid along its line as long as a unit train where the ground allows
                                   (YARD_LONG), across a cell's ring street, and a station alone laying its
                                   main line (MainLineCheck); since 0.8.24 (batch FX7) it tells a witness of
                                   each district a month's layTo() is about to change, so the map can date
                                   the runs; since 0.8.30 (batch CL5) a stuck highway net opens its next
                                   corridor by a link that searches its way over the dry ground, and every
                                   piece of ground the water parts that holds buildings grows its own net
                                   (CityMap's pieces), the sidecar FORMAT 12 - IslandNetCheck holds it;
                                   (batch RI1) the railway too has a piece on each of them, its track
                                   dealt by the same weights from a rail hub nearest the piece's anchor,
                                   a new yard to a piece that has none, its sidings and branches from the
                                   island's line, the freight station and the trains staying home -
                                   IslandRailCheck holds it;
                                   (batch ET6) a long bridge the model builds is handed to the map
                                   (CityMap.bridgePicture()) and laid whole as a fixed path of its kind -
                                   the highways', the railway's, or a road bridge's ground kept clear as a
                                   reserve - never grown, taken back or moved, and no part of a net's
                                   plots - BridgeMapCheck holds it
        Gateways.java              the land's offing (0.8.1, batch FR0; spec-freight 4.1): the bearing
                                   with the longest run of land from the founding site, ties by its
                                   hash; on the Earth toward the nearest larger place along land; none
                                   for an island founding - found once by the map, kept in its runs;
                                   pure - GatewayCheck holds it
        DistrictPlan.java          a district's street plan (0.7.87): the cells it opens and their
                                   layouts, every street with its kind and width - the model's road
                                   drawn as the streets' surface - and every building's box; pure, a
                                   port of the study's roads prototype (docs/studies/spec-roads-and-ports.md 2);
                                   the painter draws from it since 0.7.88; since 0.7.90 an estate
                                   cell's streets sized to what opens it, since 0.7.92 the outer
                                   kinds on industry's leftover ground when no cell is left, since
                                   0.7.97 the refinery's units first of industry in touching cells (one
                                   campus); since 0.8.13 (batch CL2) a homes cell's streets one of three
                                   layouts by a hash of its place (the comb, dropped crossings, brick);
                                   since 0.8.14 (batch CL3) a district with a log planned in the order its
                                   buildings came (THE ORDER OF ARRIVAL), so what is placed never moves,
                                   and since 0.8.16 (batch FX6) on its ground as bought, month by month
                                   (THE GROUND BOUGHT); since 0.8.20 (batch CL4) four avenues at 45 degrees
                                   from the founding site, laid as each cell opens, and the curves - far
                                   crescents and the streets along a cut, drawn smooth (StreetCurves);
                                   since 0.8.24 (batch FX7, THE RUNS DATED) its history replayed on the runs
                                   of each month, not today's, so a box under a run laid later stays and
                                   ground a run leaves is room again (PlanCheck 15) - PlanCheck holds it
        TrackCurves.java, StreetCurves.java
                                   the map's curves as one geometry (0.8.18, batch FX5; 0.8.20, batch
                                   CL4): a polyline's corners rounded with arcs - the railway's bends and
                                   its yards' S-curve ladders, which the trains' routes run along and the
                                   tiles draw, and the highways' 45-degree joints - and a street's smooth
                                   line from the plots a cut lays it on, simplified and rounded with
                                   TrackCurves, with the plots its band reaches, which the district plan
                                   keeps free and the painter draws across: one geometry read by both
                                   (FX3's rule); pure - RailDrawCheck 25 and 26, MapCheck 9 and PlanCheck 14
                                   hold them
        CityShore.java, SeaRoutes.java, ShipShapes.java
                                   the map at the water (0.7.97): the sea terminals, tank farms and the
                                   reserve's tanks laid once on the shore, a terminal by water that opens
                                   to the sea, its quay to its berth, kept in the map's sidecar (FORMAT 6);
                                   each terminal's route out to the world, found once on a 480 m sea grid
                                   and pulled straight to the offing and the abyss; a boat's hull, deck
                                   and colours by its class - the map's, nothing in the model reads them
                                   (spec-roads-and-ports.md 2.8, 4) - MapCheck 9 holds them
        HarbourYard.java, QuayRail.java, QuayCrane.java
                                   the harbour's near view (batch HB2, 2026-11-09), the map's alone and
                                   toolkit-free: a shore work's open yard as a picture at 8 px a plot, its
                                   stock at the step its kind's terminals were busy (Ports.busy()), the
                                   quay track, its leads and a train by its rail bits; which terminals the
                                   railway reaches - CityRuns lays one quay spur a quay line
                                   (CityShore.quayLines()) from behind, a QUAY arm on none of the model's
                                   track - and the plots of track between the boxes; a crane's line, hook
                                   and load over a docked boat at a share of its time at the quay
                                   (BoatSchedule.atQuay()). MapView draws all three from
                                   MapFrame.DETAIL_FROM in - PortCheck 11, QuayRailCheck and
                                   QuayCraneCheck hold them (docs/queue/HB2-notes.md)
        TrainSchedule.java, TrainShapes.java
                                   the trains (0.8.2, batch FR1; spec-freight 4.4): the month's trains as
                                   a pure function of time, BoatSchedule's shape - the railway's tonnes
                                   by kind over a train's payload, each train's place on its route from
                                   the world line to a yard's siding (CityMap.trainRoutes(),
                                   CityRuns.wayTo()), a frame's query - never saved; a vehicle's body,
                                   mark and colours, the ships' four - the map's, nothing in the model
                                   reads them - MapCheck 9 holds them, RailCheck 7 the tonnes by kind
        TruckSchedule.java, TruckShapes.java
                                   the trucks (0.8.8, batch FR5; spec-freight 4.7, D21): Haulage's loads
                                   as a pure function of time, TrainSchedule's shape - Freight's saved
                                   tally of the month's truck tonnes by load, one truck per N loads to
                                   at most 1,000, each on a highway route from the world line
                                   (CityMap.truckRoutes()) or an access road to its gate - drawn at the
                                   near view alone and while the setting is on; a truck's body and
                                   colour by its load - the map's - TruckRouteCheck hold them
        InterchangeGround.java     the ground a highway interchange keeps (0.8.6, batch FR7; spec-freight
                                   4.6, D19): a 19 x 19 reserve on a highway crossing (a cloverleaf), an
                                   11 x 11 one where an arm ends at another highway (a trumpet), else a
                                   stack - found locally from the runs and the ground, never saved, and
                                   street ground to a plan (CityRuns.F_RESERVE); the map's alone
        ui/                        the interface: UserInterface.java is the window (about 6,000 lines: the header
                                   and its clock, the rail, the main menu, the panels, dialogs), one
                                   <Name>Screen.java per tab (split 2026-09-18 - the project's
                                   splitting-the-interface.md), Money/Statement/Pieces/Levers (what the screens
                                   share), StatementView.java (0.7.74: SectorStatements' rows set as an
                                   accountant sets them, and the Summary | Statement switch the sector pages
                                   and the bank's share), Ladder.java (every dial, since 0.7.6), Palette.java (the colours, and
                                   its nested Fonts, which loads IBM Plex since 0.7.21), Icons.java (the outlines),
                                   BuildingLook.java (UX6: a building's icon and colour, asked in one place; UX1's families), and
                                   the Build tab's (UX7, 2026-12-01): BuildTiles.java (a category's page without drawing it - families,
                                   groups, a tile a building with the city's count told from the market's, marks, filters, sorts;
                                   BuildCardCheck 16), BuildPanel.java (the page in the panel: the categories, the tiles, the one card
                                   at the foot) and BuildCatalogue.java (the page opened wide: every kind in one sortable table); UX7's
                                   placing on the map went in UX18 (2026-12-03): Build orders where the map puts it; and
                                   FoundingScreen.java (New city's page, 0.7.10, one panel since 0.7.21, two
                                   columns on the real Earth since 0.7.121 - its globe and the founding card,
                                   EarthSite's, the globe the map's own since 0.7.135 (GlobeFrame,
                                   GlobePicture); the record it fills is Founding.java), and OpeningPolicies.java
                                   (FO2: the popup after it, the PROMISES pages' own cards staged before the
                                   first month, Start or Skip) with OpeningBench.java (the real window from its
                                   main menu for OpeningPoliciesCheck), and LaunchNoteScreen.java and
                                   FeedbackScreen.java (LN1, 2026-12-10: the launch note a player's window
                                   opens on, and Send feedback's box) with LaunchNoteBench.java (the window
                                   made as a player's launch or a bench's makes it, for LaunchNoteCheck,
                                   and DemoCapCheck's played city and clock), DemoEndScreen.java (CAP1,
                                   2026-12-12: the demo's closing screen at January 1950, DemoCap's words),
                                   and Sound.java (SND1, 2026-12-11: the one class that plays anything - the
                                   effects as AudioClips, the music as MediaPlayers on shuffle from
                                   audio/credits.tsv, on a daemon thread of its own, silent unless
                                   CityBuilderSim.main marked a player's game) with SoundBench.java,
                                   and InputFence.java (TOUR2, 2026-12-13: a filter on the stage, risen at
                                   each change of screen, card or popup, so a key held or a double-click
                                   begun before the change acts on nothing after it),
                                   and LeastWindow.java (TOUR2, 2026-12-14: the window's least, a scene of
                                   1280 x 720 since WIN1 (960 x 540 before) or the screen's visual
                                   bounds, kept on whichever screen and scale the window is on),
                                   and ConstructionScreen.java (the Build
                                   tab's construction page, 0.7.22), and TimeChart.java (City History's
                                   charts, 0.7.23: pan, zoom, ranges, an overview, named crises, the
                                   decision flags, full screen), and SankeyPane.java (UX24: the one Sankey
                                   drawer, through Kept, with its camera - fit, zoom, pan, an overview, a
                                   double-click to focus - and the one ribbon painter the refinery and the
                                   industries paint with too; Trade's river and every Operations card), and
                                   EconomyPage.java (UX20: Sectors' first tab, The economy - Government's
                                   Output moved, mockup 12: the year's output, the month as one bar, the
                                   imports by who buys them, the rolling-year chart), and
                                   FundScreen.java (the city's fund as a
                                   brokerage, 0.7.39: Finances dispatches its area to it), and MapView.java
                                   (the city map on a canvas, 0.7.61: small in the land office, over the
                                   window on Expand; its arithmetic is the model's MapFrame, LandMap and
                                   MapTiles, which MapCheck holds; since 0.7.135 W, A, S and D pan it,
                                   and on Earth it is the globe - GlobeFrame and GlobePicture - in three
                                   tiers by its scale, MapCheck 13; since 0.7.137, batch M6, land is
                                   bought on it - a click on an offer opens its card, shift-click and a
                                   Shift-drag box pick several, Enter buys, short the card issues the
                                   funding page's bond - the card LandScreen's words, its figures, the
                                   picks and the box LandMap's, MapCheck 14; since 0.8.0, batch I14, the
                                   zones' districts tinted under the offers and named in its legend -
                                   CityMap.zoneTint(), LandMap.zoneAreas(), MapCheck 15; since 0.8.1,
                                   batch FR0, the world line past the gateway, faded to the view's edge
                                   and labelled "to the world" (worldLines()), and the legend's
                                   TRANSPORT, the railway in four entries and the gateway its own; since
                                   0.8.8, batch FR5, Haulage's trucks at the near view (trucks(),
                                   TruckShapes), while GamePrefs' trucksOnMap is on; since 0.8.27, batch
                                   UP3, a far node re-coloured only when its MapTiles.nodeKey() moved),
                                   and ZoningScreen.java (Policy's fifth
                                   area, Zoning, 0.7.109: PolicyScreen dispatches the area to it and keeps
                                   the staged set and the tray), and ResearchScreen.java (Policy's sixth,
                                   Research, R5: the Found page, its timeline a picture of kept dots; R3b: the Overview and Funding pages, the hub's sixth card), and Frame.java (UX2, 2026-11-29: the window's frame - the city's map as the ground under
                                   every page, the 560 px panel beside the rail, the wide sheet over the dimmed map, the path
                                   line on top, Esc and the number keys, the zoom in the map's gutter; the rail's minimap,
                                   0.7.134 to UX2, went with it, MiniMapFrame's arithmetic staying for the map) with
                                   FrameBench.java (the real window at 1920x1080 for FrameCheck, the frame read and pressed
                                   from outside; since SSP1 a press waits on Arrival.java, the page read once it is still - no
                                   animation playing, the map's and the interface's workers idle, its nodes unmoved - or at the
                                   old fixed wait, whichever comes first), and MapCards.java (UX5: the clicked building's card and the lit set's legend over
                                   the ground, the pages' sets, "On the map") with MapLit.java (the set drawn over the map's own
                                   picture: outlines, tiles past 4,000 boxes, districts far out) and MapBench.java (the map clicked
                                   and read in FrameBench's window for MapHooksCheck, UiSteadyCheck and the pictures), and NeedsBar.java (UX4, 2026-11-30: the needs sidebar at the window's right
                                   edge - eleven circles, words and figures, CityNeeds.rings(), each need's one verdict as
                                   Build's and the Services rings read it - the circles alone in the gutter under the wide
                                   sheet) with NeedsBench.java (its handles, and the other screens' rings, for
                                   NeedsBarCheck), and HeadlineRow.java and HeadlineTile.java (UX2: the strip's
                                   figures, out of UserInterface; a figure's line yields to the tooltip when the
                                   row lacks the room, as at the laptop's 1,536 window), and AlertRow.java (UX3: a
                                   mark per open warning under the strip, red before amber, eight and then "+N", its
                                   card under the pointer; beside the panel, or in the wide sheet's path line) with
                                   AlertsScreen.java (the panel a mark opens: one alert with its figure, its two years
                                   against its steps, what to do and "Dismiss until it worsens"; the open, the dismissed
                                   and the history lists), and PanelPieces.java (UX9: a panel page's tabs, figures, rows and
                                   "open wide" line, one drawing of each; the pages of People, Household money, Services,
                                   Infrastructure, Freight and the land office have a form each for the panel in their own
                                   screens' classes, beside the wide one) with PanelBench.java (the four tabs in the real window
                                   for PanelPagesCheck), and SectorPanel.java and GovernmentPanel.java
                                   (UX10, 2026-12-01: the Sectors tab's list and a business's head and balance sheet, and the
                                   Government tab's figures, walk and lists, in the panel; every card else is SectorScreen's
                                   and GovernmentScreen's own at the panel's width, StatementView.narrow() and narrowNow()
                                   saying which) with BooksBench.java (the two tabs in the real window for BooksPanelCheck:
                                   their words, doors, and what runs out, is cut or is written over), and
                                   BorrowScreen.java (UX15: Finances > Borrow, one amount, one term, one click - the
                                   presets, the terms as bars, every kind by its icon, home or abroad and the money,
                                   the rarer settings under More; its quote docked over the map beside the panel, or the
                                   wide page's second column) with BorrowTicket.java (the same ask and quote as one strip
                                   over the map: what the console's Borrow opens, UserInterface.openBorrowTicket()) and
                                   BorrowBench.java (both in the real window, read and pressed, for BorrowScreenCheck),
                                   and FinanceFigures.java (UX11: each Finances page's headline figures, once, with the getter
                                   behind each, drawn by the panel and the wide sheet alike), FinancesPanel.java (a Finances
                                   page's frame in the panel: the figures in a row, its pages, what is behind Wide),
                                   SheetTable.java (the wide sheet's table: a first column that stays, columns in groups,
                                   shaded rows, a totals row, rows that are doors), FinanceSheets.java (the tables of it
                                   Finances has: the bonds, the fund's holdings and activity, a line's months),
                                   Settings.java (a setting as a list of rows with a mark, never chips that look like tabs)
                                   and FinancesBench.java (the pages in FrameBench's window, for FinancesPanelCheck),
                                   and
                                   BankPanel.java (UX12, 2026-12-01: the Bank tab in the panel - its figures, chips and tabs
                                   over BankScreen's own pages drawn narrow), CentralDials.java (the central bank's one page of
                                   dials, a ladder or chips each, the only place its powers are set beside Policy),
                                   TradePanel.java (the Trade tab in the panel), WalkRows.java (a waterfall as rows with bars,
                                   for 560 px), Danger.java (the tone of a figure in danger, read from the model's own lines)
                                   and MoneyBench.java (the three tabs in the real window, read and pressed, for
                                   MoneyPagesCheck), and
                                   CapChips.java (0.8.17, batch CD2: the highest yield a
                                   sale takes as three chips and a yield box - fair plus a point, a yield
                                   named, or Fill it - one for each cap: Borrow's, the rollover's,
                                   automatic building's and the build screen's funding card's), and
                                   UiProbe.java (0.8.25, batch UP1: the window's probe - each rail screen's
                                   build and layout, the clock at 50x, the FX thread's shares under JFR, on
                                   the playtest's city grown to the months it is given; a main() run by hand
                                   on the PC, not in AllChecks), and Kept.java (0.8.26, study UP4,
                                   docs/studies/spec-screens-in-place.md: a page kept between redraws - the
                                   screen's own drawing code run over the nodes it made last time, by scope
                                   and order, its boxes setting their children in one call where they
                                   differ; People's page the pilot, through UserInterface.keepMenu()) with
                                   KeptBench.java (the People page on a scene of its own, drawn kept and
                                   built new, for KeptCheck), and ChartFitBench.java (FW10: City History's
                                   full-screen chart on a scene of its own at a window's size, through the
                                   screen's own fitToWindow(), for ChartFitCheck), and ChartBench.java (UX23-C: a
                                   chart's own pane rule, window, index, cursor, keeping and picker pressed
                                   on the FX thread, for ChartCheck 10-14 and HistoryCheck 8), and Branding.java (BR1,
                                   2026-10-27: the game's identity on screen - the icon on the window, every
                                   size of resources/icons/ handed to the stage, and the title art on the
                                   start screen; BrandingCheck holds the files and the store's title art to
                                   it), and IslandChip.java (MT1: the chip on a landmass no port links,
                                   two lines of amber caption on a dark rounded plate, drawn by
                                   MapView.islandChips(); public so tools/ChipRender draws the same plate
                                   over a hatch for review), and ToastRoom.java (TS1: the page's foot
                                   takes a bottom padding as tall as the toasts while one shows and gives
                                   it back, the place held in pixels (Kept.Places); ToastCheck lays the
                                   same nodes out on a scene of its own). The model never imports it.
        *Check.java                144 harnesses, each a main() with static helpers
        HouseholdFlowCheck.java    HS1's money follows people: each flow's stocks to the cent, the estates, the leavers, a real run
        HouseholdStageCheck.java   HS2's two adult stages: residence of 204 and 420 months, ageing carries the money, no teen shape
                                   among the young, the pool's group (tier, stage), the 108 working cells
        GdpOverYearCheck.java      GDV2's GDP read over twelve months in today's money: the month over the year, the debt market, the bond buyers and the foreign accounts on it through a burst, a currency reform mid-year and a city founded at a rate, per person over the year's people
        LaunchNote.java            the launch note (LN1, 2026-12-10): its switch, its words, and Send feedback's address, timeout and limits;
                                   Feedback.java the post itself, on a thread of its own (HttpURLConnection: the exe's runtime has no java.net.http),
                                   cut at the dial, its own ending told; off this machine only in a player's game (CityBuilderSim.main marks it)
        DemoCap.java               the demo's cap (CAP1, 2026-12-12): January 1950, the demo build's switch read from a marker in its jar
                                   (Build EXE.bat demo puts it there, docs/steam/demo.md), stops(month) for Game.ourMonth and the clock,
                                   the closing screen's words and its fifty years' table, the full game's store address; nothing saved
        Credits.java               the Credits page's sections (CR1, 2026-11-09): the Earth and nations attribution files and the
                                   fonts' OFL notice read from the jar, as the exe ships them, and cut into paragraphs for the
                                   screen (UserInterface.showCreditsMenu(), from the title screen and the Esc menu); no JavaFX
                                   (CR1-L: Gson and OpenJFX; CR1-J: the Java runtime's runtime/legal read from the image it runs on,
                                   Microsoft's Visual C++ runtime terms, and source/README.txt for the two source archives beside the exe; CRL1: Lucide's
                                   licence, the icons')
        CreditsCheck.java          the page held to the files: every ATTRIBUTION copy in Build EXE.bat is a section whose text is
                                   the file exactly, the fonts' notice over OFL.txt in full, a missing file named beside the exe,
                                   the paragraphs losing no line, and both files saying "Credits page"
                                   (CR1-J: a fixture runtime's legal folder in order, its references resolved, a dangling one missing;
                                   the Microsoft terms whole and every DLL in OpenJFX's jar named; the source section the README)
        PackagingCheck.java        tools.Packaging on fixture images (CR1-J): a complete one passes; a missing or changed source
                                   archive, a lost notice, a dangling legal reference, an Oracle or NFTC runtime, another OpenJFX
                                   build, an unnamed Microsoft DLL each fail; the pins held to pom.xml and Build EXE.bat's order
        DistressBleedCheck.java    the distress rule for a lent price taker (AQ1), on a town of eight Contact Centres and a minimum wage
                                   lifted until Business Services loses money on its operations: nothing sold under the dial, one a
                                   step from the dial while the desk lends, never faster than BLEED_MONTHS, nothing sold on a loss that
                                   is only interest, the quarter once overdrawn, and only a sector with no demand reading bleeds
        MarketCheck.java           the efficient market (EM1), each case on a fixture that causes it: one value for a share, one
                                   yardstick, two shares alike but for price, the buyback finding its sellers, a share earning
                                   less than dollars abroad sold, a quiet market, the save
        DebtExchangeCheck.java     the exchange gain (loss) on the foreign-currency debt (batch CD7): each dollar piece's carrying
                                   value times the D$'s move from the rate it was last valued at, booked at the reprice below the
                                   operating lines, taken out of the bridge as not cash and out of the cash rules, saved and
                                   reloaded; the D$ made to fall and rise 10% by ForeignAccounts.pinRate() before the press
        BondPremiumCheck.java      the bank's purchased bond premiums carried (BPM1): a line reopened at a premium past the
                                   bank's own discount carried at cost, no capital loss, the yield lot by lot by the interest
                                   method, maturity, the call (to the first call, whole when callable), the buyback and the
                                   central bank's sale, the four desks at cost, the bridge and audit to the cent, a save, the
                                   held pair, and CBK3's ZERO_HOT seed 4 replayed on the ensemble's founding
        CentralBankCostCheck.java  the central bank's paper at amortised cost (CBAC1): a purchase over face books nothing, the
                                   premium amortised by the interest method (struck apart, the yield level, not straight-line),
                                   a two-year line carried to its face at maturity, a sale and a call against what it carried,
                                   a discount accreted, every purchase path at cost, a save and an old save, the held pair, its
                                   statements, and the audit and the remittance every month
        DebtMoneysCheck.java       the city's paper in any of the eight moneys (batch CD8): a euro bond and a yen bill each priced
                                   on its money's curve (its bank's policy rate, the country premium, the term premium), kept in
                                   its own money and read in D$ at the month's rate, its coupons paid, revalued, bought back,
                                   rolled and held as reserves in it, over a save and a load; US$ paper as it was, to the bit
        ForeignCouponView.java     what the Government screen says of the coupons the city pays abroad (batch FB13, CD9-G): the
                                   note on its "...of which paid abroad" row, D$ and the moneys the foreign paper is written in
        FB13Check.java             FB13's three texts asked of the model that says them: the island's words (table, chip, notice,
                                   door, the Build tab's card) naming a bridge where the survey allows one, the coupons' note, and
                                   the build card's licence line; a screen's read moves nothing of the rule's
        GroundSkipCheck.java       the test player keeps its ground across its long skips (batch LP-G1): a growing village at its
                                   line skipped sixty months the old way runs its reserve out and holds the landlords for land;
                                   the watched skip (LongPlaytest.skipWatchingGround()) looks each BuildAdvice.HORIZON months,
                                   buys within the cash share and pays, and an offer the share cannot pay still waits
        InterventionCheck.java     a purchase or sale of dollars moves the D$ a bounded amount (batch XI1): ForeignAccounts'
                                   interventionMove() and its inverse equal the old linear expressions to the bit up to
                                   INTERVENTION_LINEAR of a year's GDP and are logarithmic past it, continuous in value and slope;
                                   Rotterdam's 4.5 years of output in a month moves the D$ x2.6 and not x8,100, on a bare currency
                                   and on a played town; the default run's defence never reaches the bound
        AllChecks.java             the runner; its HARNESSES list is the registry - a harness not in it does not run;
                                   since TM1 it hands -Dcbs.timing to each harness and --timing runs the timing ones;
                                   since SP1 three at a time (PARALLEL), each JVM under -Xmx HEAP_MB, ended at once when it runs out (KTO1)
        Timing.java                the one helper every timing assertion goes through (TM1, 2026-10-18): under
                                   -Dcbs.timing=soft a figure over its budget says SOFT and is not counted, so
                                   two batches' suites check side by side; TimingCheck holds it
        KeptTimingCheck.java       KeptCheck's timed sections (FS4, KT1): each kept page's month against the same
                                   month built new, within its KEPT_*_MS budget, on KeptCheck's city played on to
                                   the month each budget was measured at; nothing when soft, judged hard nightly
        KeptSizesCheck.java        a kept node's sizes are its draw's (KMW1, 2026-12-07): a label handed on to
                                   other code than set its min, preferred or max size comes out as a node built
                                   new would, and what the code sets again, the node was born with or a listener
                                   gave it stays; its pages are ui/KeptSizesBench.java's
        KeptTextCheck.java         a kept label emptied after it had words, and a kept Text laid out after a
                                   label of its words, are what a node built new is (KLB1, 2026-12-07): a
                                   SegmentBar's segment label through Pieces.segmentBar() and a picture's run
                                   through SectorScreen.text(), against JavaFX 21's wrap size and its string
                                   cache; its pages are ui/KeptTextBench.java's
        Observation.java           played-path readings, dependent-law skips and locked nightly last-held records (PO1)
        ObservationCheck.java      a held-off premise, its skipped law, hard independent failures and child-JVM forwarding
        DeterminismCheck.java      the month reads nothing of the machine (batch DT1, 2026-11-05): three child
                                   JVMs play FloatLinkCheck's town and the Earth city - as AllChecks gives the
                                   machine, on the opposite machine (identity hash 1, one processor, C1 alone,
                                   serial collector, an autosave every due month) and, the control, with no
                                   world file, which is another city; and WorldData.locate() says on stderr
                                   when the file is not named
        TempDirs.java              the one place a harness or a scratch city gets a temporary folder from
                                   (batch TD1, 2026-10-21): one folder per JVM under
                                   <java.io.tmpdir>/citybuildersim-tmp/<pid>, deleted by a shutdown hook
                                   when the JVM exits, and the next JVM's first call sweeping the folders
                                   of processes that are gone; in place of Files.createTempDirectory,
                                   whose folders nothing deleted (37 GB of the PC's disk)
        SaveWriter.java            the one thread saves are written on (batch UP1, 0.8.25): the autosave is
                                   filled on the FX thread and its snapshot written behind the months, one
                                   file at a time, a newer job replacing the one waiting; a load, a numbered
                                   save, a skip and Quit wait for it; at most one autosave in 30 s of real
                                   time (FLOOR_SECONDS). SaveCopy.java beside it: the lists and maps the
                                   save's setters copy, so the save holds no live object. SaveSlotCheck 7c
        ClockPace.java             the window clock's arithmetic (batch UP2, 0.8.28): a redraw waits three times
                                   what the last cost (120 ms at least), a frame stops running months past 40 ms
                                   and drops what it owed past one, and the speed's reading says when the city
                                   falls a tenth short of the rung; pure, no JavaFX, ClockCheck drives it on a
                                   clock of its own
        LongPlaytest.java          2,400 months at the gate, 4,000 nightly (GT1), audited every one; also the fixture builder harnesses borrow;
                                   its player asks the build advice which road (0.7.70) and how many (0.7.103);
                                   since 0.7.139 it says what childcare it stands at m1,000 to m4,000, and
                                   -Dplaytest.budget=N prints the treasury's month line by line; since
                                   0.8.14 (batch CL3) its layout watch: how many boxes the map moved
                                   between month pairs, and where industry and the homes stand
        tools/                     the index generators, the two look-up tools, Stale (the prose check), Names (a branch's names checked, RV1), ManualToMarkdown (the manual into docs/), Packaging (CR1-J: Build EXE.bat's JDK check, the source archives fetched, staged and the image verified), LandTable (world/land-2024.json from tools/world/land.tsv, WN5) and IslandRailRenders (RI1-C: IslandRailCheck's linked island and its railway drawn, docs/queue/RI1/), SoundEffects (SND1: the game's sound effects made in code, written to src/main/resources/audio/effects); nothing in the game uses them
    src/main/resources/buildings.json    the balance file (ids permanent); consumption.json the basket;
                                         research.json the research catalogue (R2; codes permanent);
                                         fonts/ the eight IBM Plex files and their licence, OFL.txt (0.7.21);
                                         conversion-saves.json the five saves' land ConversionCheck converts (0.7.66);
                                         icons/ the game's icon (BR1, 2026-10-27): icon.svg and icon-small.svg,
                                         the PNGs at 16 to 256 and icon.ico for the exe, all written by
                                         tools/branding/make_icons.py
                                         earth/ EarthCheck's fixture, cut from earth-1.bin (0.7.111), which
                                         EarthTerrainCheck draws the Earth's ground on (0.7.115)
                                         world/ WorldDataCheck's fixture, cut from world-1.bin by
                                         tools/world/fixture.py, and the .expect file beside it (WN0); and
                                         world-2025.json, the Rankings' real-world measures (LB1), made by
                                         tools/world/measures.py and read by WorldMeasures; and land-2024.json,
                                         each nation's land a hectare (WN5), made by tools.LandTable from
                                         tools/world/land.tsv and read by LandFactors
    tools/credits/                       the libraries' notices the jar carries under credits/ (CR1-L), Lucide's licence (CRL1), Microsoft's VC++ and SDK terms
                                         and our notice (CR1-J), sources.properties their provenance, source-archives.properties
                                         the OpenJFX, Temurin and temurin-build archives pinned by version and SHA-256 (CR1-J)
    tools/earth/                         E0's pipeline that bakes earth-1.bin (Python, outside the game; the file
                                         itself is not in the repository), its FORMAT.txt and ATTRIBUTION.txt, and
                                         fixture.py, which cuts EarthCheck's fixture from it; and since f99d62c
                                         get-earth.bat, which fetches the file into data/ from the GitHub release
                                         earth-1 and checks it against earth-1.sha256 (Play CityBuilderSim.bat
                                         and Build EXE.bat call it first); since WN0 its second argument
                                         "world-1" fetches data/world-1.bin from the release world-1
    tools/world/                         WN0's pipeline that bakes world-1.bin, the nations' world (Python,
                                         outside the game; the file is not in the repository): FORMAT.txt the
                                         layout and the expect file's, worldread.py the reference reader
                                         WorldData is ported from, common.py the shared ground (the 196, the
                                         years, the freight dials), the stages that make each layer, bake.py
                                         that joins them, and fixture.py, which cuts WorldDataCheck's fixture;
                                         and since LB1 the Rankings' measures file beside it: FORMAT-2025.txt
                                         its contract, measures.tsv the 70 measures and their sources,
                                         regions.tsv the 62 city regions, measures_fetch.py the downloads (WDI,
                                         OECD, BIS, WUP 2025, EIA, BLS) and measures.py, which writes
                                         world-2025.json
    tools/deepseek/                      agent.py, the DeepSeek coding agent a batch's Claude session hands a slice
                                         to, and system.md, its standing instructions (Python, outside the game;
                                         2026-10-17, after the FR0 test in 6fd8dda); docs/deepseek.md is the how
    tools/ensemble/                      the 16-seed x 5-policy ensemble (EN1, 2026-10-20; until then only in
                                         workbench/workbench-delta-20261010.zip and each session's copy):
                                         the driver (class Ensemble), compiled at run time against a snapshot of
                                         target/classes; ensemble.sh the runner, on the gate box first, eight
                                         at once, else five on the laptop (GB3, 2026-11-20, "Gatebox first");
                                         score.py the scorer (pandas); README.md. Its scores, one a version
                                         whose trace moved, are docs/ensemble/<version>.md; EnsembleCheck keeps
                                         the driver compiling against the tree and the newest score readable
    tools/branding/                      the game's icon and title art (BR1, 2026-10-27; Jerus's picks of four
                                         concepts each, "towers as a chart" and "the ledger's total"):
                                         make_icons.py writes the two SVGs, the PNGs and icon.ico into
                                         src/main/resources/icons/, make_title.py the store's title art into
                                         branding/, make_steam.py Steam's nine pictures into branding/steam/ (BR2),
                                         pngio.py renders with Edge or Chrome headless and reads and
                                         writes PNGs (Python, standard library only)
    branding/                            the game's store art (BR1): title.svg with its font inside and its PNGs
                                         600, 1200 and 2400 wide (tools/branding/make_title.py), the itch.io cover,
                                         steam/ (BR2: the capsules, hero, logo and background at Steamworks' sizes,
                                         make_steam.py), and README.md - the name, what is where, how to remake it, the releases
    tools/jvms.ps1                       counts the other batches' JVMs and the game's processes on the PC, for
                                         Batch check.bat, which times soft while either runs, and deepseek/agent.py
                                         (TM1; GP1 took out TM2's -Quiet wait, SP1 batch-check.sh's soft-run line)
    tools/pick.sh                        the harnesses that read what a branch changed, picked from its diff against
                                         main through docs/harnesses.md's reverse index, with no JVM: one line, the
                                         names, ALL or NONE, for batch-check.sh --pick, and on stderr whether the
                                         diff touches money, saves or threading (BP1, 2026-10-24)
    tools/day.sh                         the orchestrator's morning in one call: main's version against the last tag,
                                         main's recorded reds, the queue's next rows and Pending, and each unmerged
                                         batch branch as ready, working, stuck or off-queue; --due only the
                                         ready and the stuck, for the hourly check-in (BP1, 2026-10-24)
    tools/wait.sh                        waits inside one command, so a session need not end its turn: until a
                                         batch's row has left origin/main's queue (--row), or a line of a file
                                         matches (--line); --for MIN gives up after so long (BP1, 2026-10-24;
                                         its --ship, GP1's, went in SSP1, unused since OB1)
    tools/check-box.sh                   batch-check.sh's suite, pick or names on the gate box while it is free: the tree
                                         as it stands goes there, the verdict and logs come home; a job that comes stops
                                         it; --reserve and --release keep new ones off (GB7, 2026-11-29); --status says what runs there (GB8)
    tools/check-box-selftest.sh          every way in, on a faked box and here: one verdict; the box's order, its failures
                                         and what a stopped run leaves; run on both machines after a change (GB7)
    tools/gate-id.sh                     the first word of a call to gate.sh or gate-box.sh: a batch's id (its branch on origin,
                                         or its ship file) or the usage and no run opened here or there (GB8, 2026-11-30)
    tools/bus.sh                         the one way to MemWatch's bus: cbs-bus ($CBS_BUS, else MemWatch's own),
                                         nothing where there is none, exit 0 always (BW1, 2026-11-18)
    tools/ship-selftest.sh               ship.sh run against a throwaway local origin with a stub batch-check.sh, so
                                         no JVM: its stops and its records in about two minutes; run it after any
                                         change to ship.sh (BP1's review, 2026-10-25)
    tools/wait-selftest.sh               wait.sh against a throwaway local origin, no JVM: --row once its ids leave
                                         the Queued table, day.sh, the nightly's due; about 30 seconds;
                                         run it after any change to wait.sh (GP1, 2026-10-27)

`KnownReds` judges exact gate records and harness-scoped repository approvals for AllChecks, batch-check and ship (GR2).

        FormatsCheck.java          SX1: ordinary percentages stay exact; large ratios and returns use one formatter,
                                   with a compound yearly rate over an observed span or a compact multiple

BF1: BankFailureCheck causes the hands-off bank's mill-sales, closing-debt and
new-credit failures, distinguishes consolidations from missing shares, and
audits 24 default Random cities for 120 months apiece.

`MoneyDatesCheck.java` (R0f; OP1): founded cities cross Canada's two gold episodes with Money the player's from the first month, a player who leaves gold staying off it, and the Bank of Canada's date passing as data; exhausted reserves remain off gold after JSON and the next month.

`LargeExposures.java` (LE1) is the commercial bank's borrowers and connected
groups: each industry's debt to the bank owed by its four largest firms, sized
by the Census's CR4 split by Zipf's law, and the rest of its firms, with four
vertical groups one company controls; `grant()` is asked before a loan, an
interim loan or the bank's bond bid, `book()` told as it enters the book, against
`BankRules.Dial.LARGE_EXPOSURE` (off; Basel's 25% of Tier 1 its reference).
`LargeExposureCheck.java` causes repeated tickets, a linked pair, every
instrument and the sovereign's exemption, each door's refusal, the save and the
audited months with the limit binding.

`WholesaleFundingCheck.java` (BFW1 and BWP1) causes the bank's own wholesale
spread widening as its capital thins, the twelve-month ladder's locked rate
through opening, roll, new money and repayment, a market closed to an insolvent
bank and one in resolution with the window asked for the rest, the gross pool
conserved through each, the past-due increment on overdue window principal, the
saves, and 120 audited months of a city carrying foreign wholesale.

`BankRules.java` (CBK3) owns the saved banking settings used by the bank,
business lender and mortgage order tests. `ui/BankRulesPane.java` draws that
same model through Kept and Ladder on Policy and the central bank page.
`BankRulesCheck.java` causes collateral and stable-funding limits, tighter
credit controls, missing-key defaults and actual save/load round trips; its
optional evidence mode plays only a fresh copy of the supplied autosave.
Its sections 3f to 3h (WM1) reprice the window's collateral after its last settle
by a peg's break, the dollar debt's revaluation and a rate rise, and show the
playtest's audit judging the window under the settle that struck it and the
margin call at the settle that makes it (`LongPlaytest.WindowWatch`, read through
`CentralBank.windowProbeForTest`), and flagging one lent past it or never made.
