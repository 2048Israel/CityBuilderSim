# HousingView.java - 515 lines · 48 methods · 5 constants · model

`ham/citybuildersim/HousingView.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The city's homes as the Real Estate page draws them (REU1; docs/queue/REU1.md, docs/studies/spec-real-estate.md sections 8, 10
> and 14): every residential form standing or on site with its dwelling classes, each class's homes split by who holds them and
> whether anyone lives there, what is listed for sale and at what ask and age, the rents and sales the month cleared, the
> charges an owner is struck, the common accounts and their arrears, the parking pools' S = I + L + V, who the month left out,
> and the landlord's books.
> 
> WHY. Until REU1 the landlords' page drew SectorView's money picture and one ring, "of the homes it owns are let": no form,
> no class, no owner, no listing, no parking. Jerus asked for Real Estate to have Industry-style "pictograms and stuff"
> (2026-11-20, study RES1, ★4) once the model behind them had shipped: RES2's inventory, RES3's classes and rents, RES4's
> parking, HO1's owners and common costs, RES5's listings. This is that model's month as figures, read and never recomputed:
> every figure is a public getter's (HousingInventory, HousingMarket, HomeMarket, Parking, the landlords' Sector statement,
> HouseholdBalance's owner bills); what this adds is sums of them, never a formula of its own. HousingPicture lays it out.
> Since HO5 it is also the study's HomeMarketView (homes()): who owns, the market the households buy in, the owners moving on,
> and the bank's card and mortgage books, for Household money and the Bank's Lending.
> 
> WHAT THE MODEL DOES NOT HOLD, and this therefore does not show (the notes, docs/queue/REU1-notes.md): months to completion
> by form (only the landlords' months of work on site, RealEstate.monthsOfWorkOnSite()); the households left out for a layout
> apart from those left out for want of a free door (HousingChoice's noSuitable holds both); the manager's own expense for
> its service apart from the landlords' other costs.
> 
> Pure: it reads the city and changes nothing. A record compares by value, so a pane told the same view paints nothing.

**Uses:** [HomeMarket](HomeMarket.md) (33), [HousingInventory](HousingInventory.md) (7), [Game](Game.md) (5), [HousingMarket](HousingMarket.md) (5), [Household](Household.md) (5), [Parking](Parking.md) (4), [HousingForms](HousingForms.md) (4), [HouseholdBalance](HouseholdBalance.md) (3), [RealEstate](RealEstate.md) (2), [BuildingManager](BuildingManager.md) (1), [HousingRecipe](HousingRecipe.md) (1), [HousingChoice](HousingChoice.md) (1), [Sector](Sector.md) (1), [Statement](Statement.md) (1), [DebtStatistics](DebtStatistics.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [Bank](Bank.md) (1)

**Used by (9):** [BankScreen](BankScreen.md), [HousingPicture](HousingPicture.md), [HousingViewCheck](HousingViewCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PeopleScreen](PeopleScreen.md), [ReformPanelTwin](ReformPanelTwin.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 348 | THE HOUSEHOLDS' HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, the market they buy in, the |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `HousingView.DUST` | `1e-6` | A difference in homes, bays or households below which two counts are the same count (the inventory's own tolerance is finer). |
| 42 | `HousingView.MONEY_DUST` | `1e-6` | A housing statement amount too small to call out, in founding thousands. |
| 46 | `HousingView.Tenure.NONE` | `new Tenure(0, 0, 0, 0)` |  |
| 193 | `HousingView.REAL_ESTATE` | `"Real Estate"` | The landlords' word for themselves as a seller. |
| 300 | `HousingView.SELLERS` | `1 + HomeMarket.Kind.values().length` | The sellers HomeMarket counts its closes by (its SELLERS), in its order: Real Estate, then a cohort of each kind (HO2 added the traders). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 482 | **type** `public final class HousingView` | The city's homes as the Real Estate page draws them (REU1; docs/queue/REU1.md, docs/studies/spec-real-estate.md sections 8, 10 and 14): every residential form standing or on site with its dwelling classes, each class'... |
| 36 | 1 | `private HousingView()` |  |
| 45 | 12 | **type** `public record Tenure(double owned, double occupied, double listedVacant, double listedOccupied)` | Who holds a share of one class's homes, and how much of it is lived in and listed for sale (HousingInventory's own figures). |
| 49 | 1 | `public double vacant()` _(in HousingView.Tenure)_ | What of it stands empty (HousingInventory.vacant()). |
| 51 | 1 | `public double listed()` _(in HousingView.Tenure)_ |  |
| 53 | 3 | `Tenure plus(Tenure t)` _(in HousingView.Tenure)_ |  |
| 75 | 11 | **type** `public record Home(Key key, String id, int bedrooms, double area, double quality, int perBuilding, int capa...` | One dwelling class of a form (a HousingInventory.Key): what the catalogue builds of it, how many stand and are on site, who holds them, and the month's market for it. |
| 81 | 1 | `public Tenure all()` _(in HousingView.Home)_ | Every holder's share at once: the homes standing (the inventory's owned() add up to its stock). |
| 84 | 1 | `public Tenure mustSell()` _(in HousingView.Home)_ | The estates' and the leavers' together: homes that must be sold (HomeMarket's cohorts sit under these two owners). |
| 96 | 2 | **type** `public record Common(double share, double cash, double callDue, double due, double received, double paid, d...` | A form's common account (HomeMarket.Account), copied as figures, and what the landlords' own unsold homes carry of the same month's budget (HomeMarket.commonDue()). |
| 108 | 8 | **type** `public record Form(int recipe, String code, String name, int floors, long buildings, long onSite, double ho...` | One residential form standing or on site: its catalogue (HousingForms.Form), its buildings, its classes, its parking pool (null when it has none) and its common account (null when it has none). |
| 111 | 1 | `public Tenure realEstate()` _(in HousingView.Form)_ |  |
| 112 | 1 | `public Tenure household()` _(in HousingView.Form)_ |  |
| 113 | 1 | `public Tenure mustSell()` _(in HousingView.Form)_ |  |
| 114 | 1 | `public Tenure all()` _(in HousingView.Form)_ |  |
| 128 | 1 | **type** `public record Listing(String seller, Key key, String form, String id, double homes, double ask, int age, bo...` | A row of homes listed for sale at one ask (HomeMarket's Exit for the landlords, Cohort for those who must sell), summed over the cells that hold the same seller, class, ask and age. |
| 131 | 6 | **type** `public record Sales(List<Double> homes, List<Double> value, double proceeds, double bought, double boughtHo...` | The month's sales (HomeMarket's flows): homes and money by seller, in HomeMarket's SELLERS order, and RES5's exits. |
| 134 | 1 | `public double soldHomes()` _(in HousingView.Sales)_ |  |
| 135 | 1 | `public double soldValue()` _(in HousingView.Sales)_ |  |
| 139 | 2 | **type** `public record Left(double kept, double suitable, double crowded, double unaffordable, double noSuitable, do...` | Who the month's housing clearing left out and who shares (HousingMarket.result() and its crowding counts), households. |
| 143 | 2 | **type** `public record Bills(double billed, double paid, double principal, double interest, double tax, double fees,...` | What the city's owners paid and owe on their homes this month (HouseholdBalance's owner bills), model money. |
| 151 | 3 | **type** `public record Books(double revenue, double rents, Map<String, Double> parts, double upkeepAsAgent, double p...` | The landlords' books for the month (their Sector statement, as SectorView reads it) and their homes' rents. |
| 162 | 10 | **type** `public record View(boolean drawn, List<Form> forms, double homes, double onSiteHomes, long buildings, long ...` | The city's homes as figures. |
| 165 | 1 | `public double moneyDust()` _(in HousingView.View)_ |  |
| 166 | 1 | `public Tenure realEstate()` _(in HousingView.View)_ |  |
| 167 | 1 | `public Tenure household()` _(in HousingView.View)_ |  |
| 168 | 1 | `public Tenure mustSell()` _(in HousingView.View)_ |  |
| 169 | 1 | `public Tenure all()` _(in HousingView.View)_ |  |
| 170 | 1 | `public double listedHomes()` _(in HousingView.View)_ |  |
| 174 | 6 | **type** `public record Parked(int pools, double supply, double included, double leased, double vacant, double privat...` | The parking pools summed: S = I + L + V over the shared bays, the private bays beside them, and the month's demand and bills. |
| 178 | 1 | `public double gap()` _(in HousingView.Parked)_ | S - (I + L + V): 0 when the pools reconcile (Parking keeps V = max(0, S - I - L)). |
| 182 | 9 | `static String sellerOf(HomeMarket.Kind k)` | The words for a cohort's kind, as a seller. |
| 196 | 65 | `public static View of(Game game)` | The city's homes this month (pure). |
| 262 | 3 | `static Tenure tenure(HousingInventory inv, Key k, Owner o)` |  |
| 266 | 5 | `static double callOf(HomeMarket homes)` |  |
| 273 | 25 | `static List<Listing> listings(HomeMarket homes, List<Form> forms)` | The homes listed for sale: the landlords' exits and the cohorts that must sell, each summed over its cells by seller, class, ask and age. |
| 302 | 11 | `static Sales sales(HomeMarket homes)` |  |
| 314 | 5 | `static Left left(HousingMarket m)` |  |
| 320 | 5 | `static Bills bills(HouseholdBalance hb)` |  |
| 326 | 10 | `static Books books(ham.citybuildersim.sectors.RealEstate re)` |  |
| 337 | 10 | `static Parked parked(Parking p)` |  |

### THE HOUSEHOLDS' HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, the market they buy in, the (lines 348-515)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 21 | **type** `public record Owning(double households, double owners, double young, double youngOwners, double established...` | Who owns the home they live in (HO5), from the cells (HouseholdBalance.cells()): households and owners (Household.owners()) by the stage the market's buyers want to own by (DebtStatistics.stage(): the young, the estab... |
| 373 | 1 | `public double renters()` _(in HousingView.Owning)_ |  |
| 375 | 1 | `public double share()` _(in HousingView.Owning)_ | The share of the households that own their home. |
| 376 | 1 | `public double youngShare()` _(in HousingView.Owning)_ |  |
| 377 | 1 | `public double establishedShare()` _(in HousingView.Owning)_ |  |
| 378 | 1 | `public double retiredShare()` _(in HousingView.Owning)_ |  |
| 380 | 1 | `public double owed()` _(in HousingView.Owning)_ | Everything the owners owe on their homes, the gone ones' too. |
| 382 | 1 | `public double owedOnStanding()` _(in HousingView.Owning)_ | ...on the homes they still hold. |
| 384 | 1 | `public double bookRate()` _(in HousingView.Owning)_ | The book's mean rate a year, balance-weighted; 0 with nothing owed. |
| 386 | 1 | `public double behindShare()` _(in HousingView.Owning)_ | The share of the homes owned that are behind on their bills. |
| 388 | 1 | `public double loanToValue()` _(in HousingView.Owning)_ | What the owners owe on the homes they hold over what those homes are worth: the book's loan to value. |
| 407 | 10 | **type** `public record Market(double price, double priced, double soldHomes, double soldValue, double listed, double...` | The home market as the people meet it (HO5): what a home costs, against what a household earns, what the month sold and what stands listed, and the owners whose stage moved them on (HO2's trades). |
| 411 | 1 | `public double soldAt()` _(in HousingView.Market)_ | What a home sold for this month, on the mean; 0 with none sold. |
| 413 | 1 | `public double priceOverIncome()` _(in HousingView.Market)_ | The mean home's price over a household's gross pay a year: the years of pay a home costs; 0 with no price or no pay. |
| 415 | 1 | `public double monthsForSale()` _(in HousingView.Market)_ | The months the homes listed would take to sell at this month's sales (months' supply); infinite with none sold. |
| 431 | 8 | **type** `public record Credit(double cardBook, double cardRate, double cardCap, double cardLate, double cardAllowanc...` | The bank's two books on the households (HO5): the card (Bank's household book less its home mortgages) and the home mortgages (Bank.getHomeMortgageBook(): the owners' loans and those still owed on the homes the seller... |
| 435 | 1 | `public double uninsuredBook()` _(in HousingView.Credit)_ |  |
| 437 | 1 | `public double lateShare()` _(in HousingView.Credit)_ | The share of the card book that is late. |
| 441 | 1 | **type** `public record Homes(View view, Owning owning, Market market, Credit credit)` | The households' homes at once: the city's homes (the View), who owns, the market and the bank's books. |
| 444 | 5 | `public static Homes homes(Game game)` | The households' homes this month (pure): what Household money and the Bank's Lending draw. |
| 451 | 33 | `public static Owning owning(Game game)` | Who owns, from the cells (pure). |
| 486 | 16 | `public static Market market(Game game, View v, Owning o)` | The market as the people meet it (pure): the view's classes, listings and sales, the households' pay, HO2's flows. |
| 504 | 11 | `public static Credit credit(Game game)` | The bank's books on the households (pure). |

