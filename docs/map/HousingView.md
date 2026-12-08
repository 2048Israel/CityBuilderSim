# HousingView.java - 340 lines · 28 methods · 4 constants · model

`ham/citybuildersim/HousingView.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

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
> 
> WHAT THE MODEL DOES NOT HOLD, and this therefore does not show (the notes, docs/queue/REU1-notes.md): months to completion
> by form (only the landlords' months of work on site, RealEstate.monthsOfWorkOnSite()); the households left out for a layout
> apart from those left out for want of a free door (HousingChoice's noSuitable holds both); the manager's own expense for
> its service apart from the landlords' other costs.
> 
> Pure: it reads the city and changes nothing. A record compares by value, so a pane told the same view paints nothing.

**Uses:** [HomeMarket](HomeMarket.md) (22), [HousingInventory](HousingInventory.md) (7), [HousingMarket](HousingMarket.md) (5), [Parking](Parking.md) (4), [HousingForms](HousingForms.md) (4), [RealEstate](RealEstate.md) (2), [Game](Game.md) (1), [BuildingManager](BuildingManager.md) (1), [HousingRecipe](HousingRecipe.md) (1), [HousingChoice](HousingChoice.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [Sector](Sector.md) (1), [Statement](Statement.md) (1)

**Used by (3):** [HousingPicture](HousingPicture.md), [HousingViewCheck](HousingViewCheck.md), [SectorScreen](SectorScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `HousingView.DUST` | `1e-6` | A difference in homes, bays or households below which two counts are the same count (the inventory's own tolerance is finer). |
| 41 | `HousingView.Tenure.NONE` | `new Tenure(0, 0, 0, 0)` |  |
| 186 | `HousingView.REAL_ESTATE` | `"Real Estate"` | The landlords' word for themselves as a seller. |
| 293 | `HousingView.SELLERS` | `1 + HomeMarket.Kind.values().length` | The sellers HomeMarket counts its closes by (its SELLERS), in its order: Real Estate, then a cohort of each kind (HO2 added the traders). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 309 | **type** `public final class HousingView` | The city's homes as the Real Estate page draws them (REU1; docs/queue/REU1.md, docs/studies/spec-real-estate.md sections 8, 10 and 14): every residential form standing or on site with its dwelling classes, each class'... |
| 34 | 1 | `private HousingView()` |  |
| 40 | 12 | **type** `public record Tenure(double owned, double occupied, double listedVacant, double listedOccupied)` | Who holds a share of one class's homes, and how much of it is lived in and listed for sale (HousingInventory's own figures). |
| 44 | 1 | `public double vacant()` _(in HousingView.Tenure)_ | What of it stands empty (HousingInventory.vacant()). |
| 46 | 1 | `public double listed()` _(in HousingView.Tenure)_ |  |
| 48 | 3 | `Tenure plus(Tenure t)` _(in HousingView.Tenure)_ |  |
| 70 | 11 | **type** `public record Home(Key key, String id, int bedrooms, double area, double quality, int perBuilding, int capa...` | One dwelling class of a form (a HousingInventory.Key): what the catalogue builds of it, how many stand and are on site, who holds them, and the month's market for it. |
| 76 | 1 | `public Tenure all()` _(in HousingView.Home)_ | Every holder's share at once: the homes standing (the inventory's owned() add up to its stock). |
| 79 | 1 | `public Tenure mustSell()` _(in HousingView.Home)_ | The estates' and the leavers' together: homes that must be sold (HomeMarket's cohorts sit under these two owners). |
| 91 | 2 | **type** `public record Common(double share, double cash, double callDue, double due, double received, double paid, d...` | A form's common account (HomeMarket.Account), copied as figures, and what the landlords' own unsold homes carry of the same month's budget (HomeMarket.commonDue()). |
| 103 | 8 | **type** `public record Form(int recipe, String code, String name, int floors, long buildings, long onSite, double ho...` | One residential form standing or on site: its catalogue (HousingForms.Form), its buildings, its classes, its parking pool (null when it has none) and its common account (null when it has none). |
| 106 | 1 | `public Tenure realEstate()` _(in HousingView.Form)_ |  |
| 107 | 1 | `public Tenure household()` _(in HousingView.Form)_ |  |
| 108 | 1 | `public Tenure mustSell()` _(in HousingView.Form)_ |  |
| 109 | 1 | `public Tenure all()` _(in HousingView.Form)_ |  |
| 123 | 1 | **type** `public record Listing(String seller, Key key, String form, String id, double homes, double ask, int age, bo...` | A row of homes listed for sale at one ask (HomeMarket's Exit for the landlords, Cohort for those who must sell), summed over the cells that hold the same seller, class, ask and age. |
| 126 | 6 | **type** `public record Sales(List<Double> homes, List<Double> value, double proceeds, double bought, double boughtHo...` | The month's sales (HomeMarket's flows): homes and money by seller, in HomeMarket's SELLERS order, and RES5's exits. |
| 129 | 1 | `public double soldHomes()` _(in HousingView.Sales)_ |  |
| 130 | 1 | `public double soldValue()` _(in HousingView.Sales)_ |  |
| 134 | 2 | **type** `public record Left(double kept, double suitable, double crowded, double unaffordable, double noSuitable, do...` | Who the month's housing clearing left out and who shares (HousingMarket.result() and its crowding counts), households. |
| 138 | 2 | **type** `public record Bills(double billed, double paid, double principal, double interest, double tax, double fees,...` | What the city's owners paid and owe on their homes this month (HouseholdBalance's owner bills), model money. |
| 146 | 3 | **type** `public record Books(double revenue, double rents, Map<String, Double> parts, double upkeepAsAgent, double p...` | The landlords' books for the month (their Sector statement, as SectorView reads it) and their homes' rents. |
| 156 | 9 | **type** `public record View(boolean drawn, List<Form> forms, double homes, double onSiteHomes, long buildings, long ...` | The city's homes as figures. |
| 159 | 1 | `public Tenure realEstate()` _(in HousingView.View)_ |  |
| 160 | 1 | `public Tenure household()` _(in HousingView.View)_ |  |
| 161 | 1 | `public Tenure mustSell()` _(in HousingView.View)_ |  |
| 162 | 1 | `public Tenure all()` _(in HousingView.View)_ |  |
| 163 | 1 | `public double listedHomes()` _(in HousingView.View)_ |  |
| 167 | 6 | **type** `public record Parked(int pools, double supply, double included, double leased, double vacant, double privat...` | The parking pools summed: S = I + L + V over the shared bays, the private bays beside them, and the month's demand and bills. |
| 171 | 1 | `public double gap()` _(in HousingView.Parked)_ | S - (I + L + V): 0 when the pools reconcile (Parking keeps V = max(0, S - I - L)). |
| 175 | 9 | `static String sellerOf(HomeMarket.Kind k)` | The words for a cohort's kind, as a seller. |
| 189 | 65 | `public static View of(Game game)` | The city's homes this month (pure). |
| 255 | 3 | `static Tenure tenure(HousingInventory inv, Key k, Owner o)` |  |
| 259 | 5 | `static double callOf(HomeMarket homes)` |  |
| 266 | 25 | `static List<Listing> listings(HomeMarket homes, List<Form> forms)` | The homes listed for sale: the landlords' exits and the cohorts that must sell, each summed over its cells by seller, class, ask and age. |
| 295 | 11 | `static Sales sales(HomeMarket homes)` |  |
| 307 | 5 | `static Left left(HousingMarket m)` |  |
| 313 | 5 | `static Bills bills(HouseholdBalance hb)` |  |
| 319 | 10 | `static Books books(ham.citybuildersim.sectors.RealEstate re)` |  |
| 330 | 10 | `static Parked parked(Parking p)` |  |

