# Icons.java - 1,300 lines · 11 methods · 229 constants · interface

`ham/citybuildersim/ui/Icons.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The rail's icons, as vector outlines - and since 0.7.24 the Build tab's, one
> per category, the few the frame draws (the money block, the "Needs you"
> chip, the construction tab), and since UX6 the buildings' (BuildingLook says
> whose is whose).
> 
> WHY PATHS AND NOT PICTURES
> 
> There is still no image file anywhere in this project, and these did not add
> one. A PNG would have to be packaged into the jar, found at runtime, shipped
> at two or three sizes for different screens, and re-exported in a second
> colour for the active tab. An SVG path is a string: it draws crisp at any
> size, it takes its colour from whoever draws it, and it cannot fail to load.
> 
> WHAT REPLACED WHAT
> 
> The rail used geometric glyphs from the Unicode block - and the trouble with
> picking eleven marks out of one block is that they all look alike. Three of
> them were diamonds and four were filled squares, so the rail was learned by
> POSITION rather than read, which is fine for the person who built the game
> and useless for anybody in their first ten minutes of it.
> 
> These are eleven different objects: a building, a plot of land, a group of
> people, a heartbeat, a factory, a parliament, a coin, a globe, a set of
> scales, a graph, a gear. Nobody has to learn them - and since 0.7.21 each
> has its name under it on the rail, the gear is three lines (Menu), and the
> header's envelope and the (i) beside a short line are drawn the same way.
> 
> SOURCE AND LICENCE
> 
> Lucide (lucide.dev), the ISC licence, and for the outlines Lucide has from
> Feather the MIT licence: free to use in a game that is sold, and each asks
> that its copyright line and notice be in every copy, so the game shows both
> in full on its Credits page and ships them beside the exe (Credits.LUCIDE,
> CRL1; until then this said no attribution was needed). The outlines are
> those of Lucide 1.84.0, but for INFRASTRUCTURE's and TROPHY's, earlier
> drawings of Lucide's "route" and "trophy", and BANK, its "landmark" changed;
> the rest are drawn here (docs/queue/CRL1-notes.md, section 1, has the list).
> 
> Each icon is drawn on a 24x24 grid with
> a 2px stroke, round caps and round joins, and is STROKED rather than filled:
> see UserInterface.railButton(), which sets fill to null.
> 
> MULTI-PART ICONS ARE ONE STRING. Lucide draws several of these with a mix of
> <path>, <circle> and <rect> elements. JavaFX SVGPath takes a single path, so
> the parts are concatenated - every "M" starts a fresh subpath and all of them
> get stroked - and the circles and rectangles are written out as arcs, because
> SVGPath has no notion of either.

**Uses:** [Sectors](Sectors.md) (25), [DecisionLog](DecisionLog.md) (10), [Good](Good.md) (1), [Sector](Sector.md) (1), [FamilyStructure](FamilyStructure.md) (1), [PayTier](PayTier.md) (1), [EducationType](EducationType.md) (1)

**Used by (45):** [AlertRow](AlertRow.md), [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingLook](BuildingLook.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChainPane](ChainPane.md), [ConstructionScreen](ConstructionScreen.md), [EconomyPage](EconomyPage.md), [FinancesScreen](FinancesScreen.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MapCards](MapCards.md), [MapView](MapView.md), [NeedsBar](NeedsBar.md), [OpeningPolicies](OpeningPolicies.md), [PanelPagesCheck](PanelPagesCheck.md), [PanelPieces](PanelPieces.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [Tour](Tour.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 187 | THE BUILD TAB'S AND THE FRAME'S (0.7.24) |
| 697 | THE BUILDINGS' (UX6, 2026-11-30) |
| 708 | · power, the grid and water |
| 753 | · roads, transit, bridges and ports |
| 795 | · care and schools |
| 857 | · homes |
| 896 | · shops |
| 906 | · food |
| 923 | · metals |
| 988 | · fabrication |
| 1001 | · stone, cement, wood and building |
| 1058 | · coal, oil and refining |
| 1103 | · offices, farms, freight, vehicles, luxury and meals |
| 1173 | · the paper the city sells, and the borrow screen's own (UX15): Lucide's (ISC), each one path |
| 1205 | · UX22's icons (docs/studies/ux19/c/README.md, "The new icons"): Lucide's outlines, 1.84.0, but CEILING, |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 59 | `Icons.BUILD` | `"M12 10h.01 M12 14h.01 M12 6h.01 M16 10h.01 M16 14h.01 M16 6h.01" + "M8 10h.0...` | A building. |
| 76 | `Icons.LAND` | `"M2 4 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0" + "M14 5 l3-3 3 3 M14 10 l3-3 3 3 M17 1...` | A tent and trees - ground, rather than a map of it. |
| 81 | `Icons.POPULATION` | `"M17 21a5 5 0 0 0-10 0" + "M22 10.5a3.5 3.5 0 0 0-5.507-2.868" + "M7.507 7.63...` | Three people, one in front. |
| 90 | `Icons.SERVICES` | `"M2 9.5a5.5 5.5 0 0 1 9.591-3.676.56.56 0 0 0.818 0A5.49 5.49 0 0 1 22 9.5" +...` | A heart with a pulse through it. |
| 96 | `Icons.SECTOR` | `"M12 16h.01 M16 16h.01 M8 16h.01" + "M3 19a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V8.5...` | A factory. |
| 103 | `Icons.GOVERNMENT` | `"M10 18v-7 M14 18v-7 M18 18v-7 M6 18v-7 M3 22h18" + "M11.119 2.205a2 2 0 0 1 ...` | A parliament, columns and all. |
| 108 | `Icons.FINANCES` | `"M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0" + "M16 8h-6a2 2 0 1 0 0 4h4a2 2 ...` | A coin with a dollar in it. |
| 124 | `Icons.BANK` | `"M3 22h18 M4 18v-7 M9 18v-7 M15 18v-7 M20 18v-7" + "M2 18h20" + "M11.5 2.4a1 ...` | A bank: a pediment on columns, with a doorway. |
| 137 | `Icons.INFRASTRUCTURE` | `"M3 19 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0" + "M15 5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 ...` | A route: two waypoints and the road that winds between them. |
| 143 | `Icons.TRADE` | `"M2 12 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0" + "M12 2a14.5 14.5 0 0 0 0 20 14...` | A globe. |
| 149 | `Icons.FLAG` | `"M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z M4 22v-7"` | A flag on a pole (Lucide "flag"): Trade's Partners page, the nations the city trades with (WN6). |
| 152 | `Icons.POLICY` | `"M12 3v18 M7 21h10" + "M3 7h1a17 17 0 0 0 8-2 17 17 0 0 0 8 2h1" + "M19 8 l3 ...` | Scales. |
| 159 | `Icons.REPORTS` | `"M3 3v16a2 2 0 0 0 2 2h16" + "M19 9 l-5 5 -4-4 -3 3"` | A line on axes. |
| 164 | `Icons.TROPHY` | `"M6 9H4.5a2.5 2.5 0 0 1 0-5H6 M18 9h1.5a2.5 2.5 0 0 0 0-5H18 M4 22h16" + "M10...` | A trophy with its two handles and its stem: the Rankings tab (LB2), Lucide's, every subpath an absolute move. |
| 171 | `Icons.SAVE` | `"M15.2 3a2 2 0 0 1 1.4.6l3.8 3.8a2 2 0 0 1.6 1.4V19a2 2 0 0 1-2 2H5a2 2 0 0 1...` | A floppy disk: a saved city's row on the Rankings board (LB3), Lucide's save (ISC), every subpath an absolute move. |
| 177 | `Icons.MENU` | `"M4 7h16 M4 12h16 M4 17h16"` | Three lines: the game menu, at the foot of the rail since 0.7.21 (it was the gear). |
| 180 | `Icons.MAIL` | `"M4 6h16v12H4z M4 7l8 6 8-6"` | An envelope: the inbox, in the header since 0.7.21. |
| 183 | `Icons.INFO` | `"M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0" + "M12 11v5 M12 8h.01"` | A circled i: the (i) that opens a line's full text (0.7.21; Pieces.infoButton()). |
| 197 | `Icons.OVERVIEW` | `"M4 4h7v7H4z M13 4h7v7h-7z M4 13h7v7H4z M13 13h7v7h-7z"` | Four squares: the Build overview. |
| 200 | `Icons.UTILITIES` | `"M13 3L5 13h6l-1 8 8-10h-6l1-8z"` | A bolt: Utilities. |
| 203 | `Icons.ROADS` | `"M8 3L5 21 M16 3l3 18 M12 4v3 M12 10.5v3 M12 17v3"` | Two kerbs and a dashed line: Roads & transit. |
| 206 | `Icons.HEALTH` | `"M9 3h6v6h6v6h-6v6H9v-6H3V9h6z"` | A cross: Healthcare. |
| 209 | `Icons.EDUCATION` | `"M2 9l10-5 10 5-10 5z M6 11v5c0 1.5 2.7 3 6 3s6-1.5 6-3v-5 M22 9v6"` | A mortarboard: Education. |
| 212 | `Icons.FLASK` | `"M9 3h6 M10 3v6L4.5 18.5A1.6 1.6 0 0 0 6 21h12a1.6 1.6 0 0 0 1.5-2.5L14 9V3 M...` | A flask: Research, Policy's sixth area (R5; research-design's mockup 3 draws it). |
| 215 | `Icons.SAFETY` | `"M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z M9 12l2 2 4-4"` | A shield with a tick: Safety. |
| 218 | `Icons.HOMES` | `"M4 20V10l8-6 8 6v10z M10 20v-5h4v5"` | A house: Homes. |
| 221 | `Icons.SHOPS` | `"M4 9l1.5-5h13L20 9" + "M4 9h16v1.5a2.7 2.7 0 0 1-5.3 0 2.7 2.7 0 0 1-5.4 0A2...` | An awning over a shopfront: Shops. |
| 226 | `Icons.INDUSTRY` | `"M3 20h18 M4 20V10l5 3V10l5 3V7h3l.6-3h1.2l.6 3v13"` | Saw-tooth roofs and a chimney: Industry. |
| 229 | `Icons.OFFICES` | `"M5 20V4h10v16 M15 9h4v11 M3 20h18" + "M8 7h1 M11 7h1 M8 10h1 M11 10h1 M8 13h...` | An office block: Offices. |
| 233 | `Icons.FARMS` | `"M12 21V9" + "M12 9c-2.4-.8-3.6-2.8-3.6-5.4 2.4.3 3.6 2.4 3.6 5.4z" + "M12 9c...` | An ear of wheat: Farms. |
| 242 | `Icons.RAIL` | `"M7 3h10a2 2 0 0 1 2 2v9a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V5a2 2 0 0 1 2-2z" + "M...` | A train's face: Rail, and the Freight sector whose railway it is. |
| 246 | `Icons.VEHICLES` | `"M5 16v-4l2-5h10l2 5v4z M3 12h18" + "M6 17 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0" + ...` | A car: Vehicles. |
| 251 | `Icons.LUXURY` | `"M6 4h12l3 5-9 11L3 9z M3 9h18 M9 4l3 16 3-16"` | A cut stone: Luxury shops. |
| 254 | `Icons.FOOD` | `"M7 3v7a2 2 0 0 0 2 2v9 M5 3v5 M9 3v5 M17 21V3c-2 1-3.2 4-3.2 8H17"` | A fork and a knife: Restaurants. |
| 257 | `Icons.CRANE` | `"M6 21V5 M3 5h17 M6 5l4-3 M18 5v5 M17 10h2v2h-2z M3 21h7"` | A tower crane: what is on site - the overview's tiles and the construction tab. |
| 260 | `Icons.COIN` | `"M4 12 a8 8 0 1 0 16 0 a8 8 0 1 0 -16 0" + "M14.5 9.2c-.6-.8-1.5-1.2-2.5-1.2-...` | A coin: the header's money block. |
| 265 | `Icons.ALERT` | `"M12 4l9 16H3z M12 10v4 M12 17h.01"` | A warning triangle: the header's "Needs you" chip. |
| 268 | `Icons.STAFF` | `"M8.5 7 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0" + "M5 21c0-4 3-6.5 7-6.5s7 2....` | A person: a Build card's staff bar, the posts the city can't fill. |
| 272 | `Icons.PIN` | `"M12 17v5" + "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0...` | A pin: the drawer that stays open (Lucide's pin). |
| 278 | `Icons.CLOSE` | `"M6 6l12 12 M18 6L6 18"` | A cross: close. |
| 281 | `Icons.BACK` | `"M15 18l-6-6 6-6"` | A chevron to the left: the path line's Back, a level up (UX2, Frame). |
| 284 | `Icons.PLUS` | `"M12 5v14 M5 12h14"` | A plus: the map's zoom in, in its gutter (UX2, Frame). |
| 287 | `Icons.MINUS` | `"M5 12h14"` | A minus: the map's zoom out (UX2, Frame). |
| 294 | `Icons.ORE` | `"M4 20L16 8 M9.5 4.5Q19.5 4.5 19.5 14.5Q17 7 9.5 4.5z"` | A pick: ore - the land office's Ore card (0.7.26). |
| 304 | `Icons.BIRTH` | `"M9 7a3 3 0 1 0 6 0a3 3 0 1 0-6 0 M6 20c0-4 3-6 6-6s6 2 6 6 M19 3v4 M17 5h4"` | A head and shoulders with a plus: born. |
| 307 | `Icons.DEATH` | `"M7 21V9a5 5 0 0 1 10 0v12 M4 21h16 M12 10v5 M10 12h4"` | A headstone on the ground: died. |
| 310 | `Icons.ARRIVE` | `"M3 12h11 M10 8l4 4-4 4 M15 4h5v16h-5"` | An arrow into a door: moved in. |
| 313 | `Icons.LEAVE` | `"M21 12H10 M17 8l4 4-4 4 M9 4H4v16h5"` | An arrow out of a door: moved out. |
| 316 | `Icons.CHILD` | `"M10 6a2 2 0 1 0 4 0a2 2 0 1 0-4 0 M8 20v-6l4-3 4 3v6"` | A small figure: a child, the orphans' tile. |
| 319 | `Icons.TICK` | `"M5 12.5l4.5 4.5L19 7.5"` | A tick: nothing needed (the "Needs you" chip, a ring's middle). |
| 328 | `Icons.DROP` | `"M12 3c-3.5 5-6 8-6 11a6 6 0 0 0 12 0c0-3-2.5-6-6-11z"` | A drop: water. |
| 331 | `Icons.CANE` | `"M9 8a3 3 0 0 1 6 0v13"` | A walking cane, its crook at the top: senior care. |
| 334 | `Icons.CELL` | `"M5 4h14v16H5z M9 4v16 M12 4v16 M15 4v16"` | A door of bars: the prisons. |
| 337 | `Icons.BUS` | `"M8 6v6 M15 6v6 M2 12h19.6" + " M18 18h3s0.5 -1.7 0.8 -2.8c0.1 -0.4 0.2 -0.8 ...` | A bus, from the side (0.7.29, Lucide's bus): the Infrastructure tab's Transit page. |
| 343 | `Icons.LORRY` | `"M14 18V6a2 2 0 0 0 -2 -2H4a2 2 0 0 0 -2 2v11a1 1 0 0 0 1 1h2 M15 18H9" + " M...` | A lorry (0.7.29, Lucide's truck): the Infrastructure tab's Freight page, and the fleets on it. |
| 356 | `Icons.MILL` | `"M9.5 21l1-8h3l1 8z M11 21v-2.5h2V21" + " M12 10L6.5 4.5 M12 10l5.5-5.5 M12 1...` | A windmill, its sails crossed over the tower: Industry, the food mills. |
| 360 | `Icons.CAN` | `"M6 6.5 a6 2.5 0 1 0 12 0 a6 2.5 0 1 0 -12 0" + " M6 6.5v11 a6 2.5 0 0 0 12 0...` | A tin, its lid an ellipse: Food Processing. |
| 364 | `Icons.INGOT` | `"M2 18h20l-3-6H5z M5 12l2.5-4h9l2.5 4"` | An ingot, its top face over its side: Heavy Industry, the steel. |
| 367 | `Icons.GEAR` | `"M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915" + "a2.34 2...` | A gear: Manufacturing (the settings gear's outline, drawn since 0.7.30). |
| 377 | `Icons.PICK` | `ORE` | A pick: Mining, and an investors' word about ore (the land office's ORE). |
| 388 | `Icons.PAPER` | `"M15 2H6a2 2 0 0 0 -2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2V7z" + " M14 2v4a2 ...` | A sheet of paper with its lines: the city's paper, The book. |
| 392 | `Icons.BANKNOTE` | `"M4 6h16a2 2 0 0 1 2 2v8a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V8a2 2 0 0 1 2 -2z" ...` | A banknote: the money itself, M0 and M2. |
| 396 | `Icons.SAFE` | `"M5 3h14a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z"...` | A safe on two feet, its dial and its handle: the city's fund. |
| 407 | `Icons.WELL` | `"M3 21h18 M8 21l3-9 3 9 M2 9l14-4 3 3-14 4z M16 5v3 M5 12v4"` | A land well, its beam nodding over the pad: the pictogram's land wells. |
| 410 | `Icons.PLATFORM` | `"M2 20c2 0 2-1.5 4-1.5S8 20 10 20s2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 4-1.5" + " M6...` | A platform on its legs over the waves: the pictogram's platform wells. |
| 414 | `Icons.TANKER` | `"M2 15l2 4h16l2-4z M5 15v-3h9v3 M16 15V8h3v7"` | A tanker, low in the water: imported crude. |
| 417 | `Icons.VESSEL` | `"M8 7a4 4 0 0 1 8 0v10a4 4 0 0 1 -8 0z M8 9h8 M8 15h8"` | A process vessel, a column with its trays: a conversion unit's box. |
| 420 | `Icons.TANK` | `"M4 9l8-4 8 4 M4 9v11h16V9 M4 14h16"` | A storage tank, its roof a shallow cone: what goes into the refiners' tanks, and a Tank Farm's crude. |
| 423 | `Icons.FLAME` | `"M12 3c3 4 5 6.5 5 10a5 5 0 0 1 -10 0c0-2 1-3.5 2.5-5.5 2 1.5 3 2.5 3 -1-3 -....` | A flame: the furnaces, where residue no diesel can cut is burned. |
| 426 | `Icons.EXCHANGE` | `"M8 3L4 7l4 4 M4 7h16 M16 21l4-4-4-4 M20 17H4"` | Two arrows passing, one each way (Lucide's arrow-left-right): money changed from one currency to the other - the Trade tab's exchange (0.7.35). |
| 666 | `Icons.DICE` | `"M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z"...` | A die showing five (Lucide "dice-5"): the founding screen's roll of a new world (0.7.56). |
| 670 | `Icons.MAP` | `"M3 6l6-3 6 3 6-3v15l-6 3-6-3-6 3z M9 3v15 M15 6v15"` | A folded map (Lucide "map", its earlier three-panel form): the land office's map, expanded over the window, and Build's shortcut, "Buy the best: North 3 · ..." (0.7.61; "Buy the best land" until 0.7.69). |
| 673 | `Icons.LAYERS` | `"M12 2 L22 8 L12 14 L2 8 Z M2 12 L12 18 L22 12 M2 16 L12 22 L22 16"` | Three stacked planes: the map's lenses (UX14), drawn on this same 24 px grid. |
| 676 | `Icons.ZONING` | `"M12 8l6-3-6-3v10" + " M8 11.99l-5.5 3.14a1 1 0 0 0 0 1.74l8.5 4.86a2 2 0 0 0...` | A flag on a plot (Lucide "land-plot", its relative moves written absolute): Policy's Zoning area, its chip, its card and a zoning decision's flag (0.7.109, batch Z2). |
| 681 | `Icons.TREES` | `"M10 10v.2A3 3 0 0 1 8.9 16H5a3 3 0 0 1-1-5.8V10a3 3 0 0 1 6 0Z M7 16v6 M13 1...` | Two trees (Lucide "trees"): the forest law - its tab, its card and its page (0.7.109, batch Z2). |
| 685 | `Icons.EXPAND` | `"M15 3h6v6 M9 21H3v-6 M21 3l-7 7 M3 21l7-7"` | Two arrows out to the corners (Lucide "maximize-2"): the land office's Expand (0.7.61). |
| 688 | `Icons.SETTINGS` | `"M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915" + "a2.34 2...` | A gear. |
| 711 | `Icons.COOLING_TOWER` | `"M7 8c1 4 1 8-2 13h14c-3-5-3-9-2-13z M8 4c1.3-1.5 2.7-1.5 4 0s2.7 1.5 4 0"` | A cooling tower, its steam over it. |
| 714 | `Icons.BOILER_HOUSE` | `"M2 21h20 M4 21v-9l5-3 5 3v9 M9 21v-4 M17 21V6h3v15 M18.5 2.5h.01"` | A boiler house beside its stack. |
| 717 | `Icons.WIND_TURBINE` | `"M12 9C10.8 7.5 10.6 4.5 12 1.6 13.4 4.5 13.2 7.5 12 9z M12 9C13.9 8.71 16.6 ...` | A wind turbine, three blades on its tower. |
| 721 | `Icons.DAM` | `"M11 11.31c1.17.56 1.54 1.69 3.5 1.69 2.5 0 2.5-2 5-2 1.3 0 1.9.5 2.5 1 M11.7...` | A dam, the water held behind it (Lucide "dam"). |
| 726 | `Icons.OIL_STATION` | `"M2 21h20 M4 21V8l4 3V8l4 3v10 M18 8c-1.8 2.4-3 4-3 5.6a3 3 0 0 0 6 0c0-1.6-1...` | A saw-toothed works and a drop of oil. |
| 729 | `Icons.GENERATOR` | `"M3 9h13v9H3z M16 12h4v3h-4 M6 9V5h4 M5 21v-3 M14 21v-3 M10 11l-2 3h3l-2 3"` | An engine on its feet, a bolt on its side. |
| 732 | `Icons.TURBINE` | `"M10.827 16.379a6.082 6.082 0 0 1 -8.618-7.002l5.412 1.45a6.082 6.082 0 0 1 7...` | A turbine's blades (Lucide "fan"). |
| 736 | `Icons.LEAF` | `"M11 20a10 10 0 0 0 10-10 25.9 25.9 0 0 0 -1.04-7.281 1 1 0 0 0 -1.755-.325C1...` | A leaf (Lucide "leaf"). |
| 740 | `Icons.SOLAR_PANEL` | `"M11 2h2 M14.28 14l-4.56 8 M21 22l-1.558-4H4.558 M3 10v2 M6.245 15.04A2 2 0 0...` | A solar panel under the sun (Lucide "solar-panel"). |
| 744 | `Icons.PYLON` | `"M12 2L7 22 M12 2l5 20 M5 7h14 M4 12h16 M5 7v2 M19 7v2 M4 12v2 M20 12v2 M8.3 ...` | A pylon, its arms and their insulators. |
| 747 | `Icons.POWER_POLE` | `"M12 2v20 M2 5h20 M3 3v2 M7 3v2 M17 3v2 M21 3v2 M19 5l-7 7-7-7"` | A pole and its wires (Lucide "utility-pole"). |
| 750 | `Icons.SEA_WATER` | `"M12 2c-2.4 3-4 5-4 7a4 4 0 0 0 8 0c0-2-1.6-4-4-7z M2 18c2 0 2-1.5 4-1.5s2 1....` | A drop over the sea. |
| 756 | `Icons.GRAVEL` | `"M8 3L5 21 M16 3l3 18 M12 5h.01 M10.5 9.5h.01 M13.5 12.5h.01 M10 16h.01 M14 1...` | Two kerbs and the gravel between them. |
| 759 | `Icons.FLYOVER` | `"M2 7h20 M2 11h20 M7 11v10 M17 11v10 M4 21h6 M14 21h6"` | A deck on its piers. |
| 762 | `Icons.TRAM` | `"M6 3h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2-2v-12a2 2 0 0 1 2-2...` | A tram's face (Lucide "tram-front"). |
| 766 | `Icons.METRO` | `"M2 22V12a10 10 0 1 1 20 0v10 M15 6.8v1.4a3 2.8 0 1 1 -6 0V6.8 M10 15h.01 M14...` | A train in its tunnel (Lucide "train-front-tunnel"). |
| 770 | `Icons.BRIDGE` | `"M10 9.728V16 M14 9.728V16 M18 20V4 M22 11l-4-4A7.5 7.5 0 0 1 6 7l-4 4 M22 16...` | A suspension bridge (Lucide "bridge"). |
| 773 | `Icons.TRUSS_BRIDGE` | `"M2 17h20 M5 17l3-9h8l3 9 M8 8l4 9 4-9 M4 17v4 M20 17v4"` | A truss bridge. |
| 776 | `Icons.ARCH_BRIDGE` | `"M2 8h20 M3 20c0-5 4-8 9-8s9 3 9 8 M6.5 8v5.5 M12 8v4 M17.5 8v5.5"` | A deck on an arch. |
| 779 | `Icons.ANCHOR` | `"M12 6v16 M19 13l2-1a9 9 0 0 1 -18 0l2 1 M9 11h6 M10 4 a2 2 0 1 0 4 0 a2 2 0 ...` | An anchor (Lucide "anchor"). |
| 782 | `Icons.CONTAINER` | `"M22 7.7c0-.6-.4-1.2-.8-1.5l-6.3-3.9a1.72 1.72 0 0 0 -1.7 0l-10.3 6c-.5.2-.9....` | A shipping container (Lucide "container"). |
| 786 | `Icons.SHIPLOADER` | `"M2 21h20 M4 21l7-7 7 7 M7.5 8.5l12-5 1.2 2.8-12 5z"` | A loading boom over its heap. |
| 789 | `Icons.HEAP` | `"M2 17h20 M6 17l6-9 6 9 M2 22c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4...` | A heap on the quay. |
| 792 | `Icons.BARREL` | `"M10.5 2a34.5 34.5 0 0 0 0 20 M13.5 2a34.5 34.5 0 0 1 0 20 M4.67 17h14.67 M4....` | A barrel (Lucide "barrel"). |
| 798 | `Icons.STETHOSCOPE` | `"M11 2v2 M5 2v2 M5 3H4a2 2 0 0 0 -2 2v4a6 6 0 0 0 12 0V5a2 2 0 0 0 -2-2h-1 M8...` | A stethoscope (Lucide "stethoscope"). |
| 802 | `Icons.HEART_PULSE` | `"M2 9.5a5.5 5.5 0 0 1 9.591-3.676.56.56 0 0 0.818 0A5.49 5.49 0 0 1 22 9.5c0 ...` | A heart and its pulse (Lucide "heart-pulse"). |
| 806 | `Icons.HOSPITAL` | `"M12 7v4 M14 21v-3a2 2 0 0 0 -4 0v3 M14 9h-4 M18 11h2a2 2 0 0 1 2 2v6a2 2 0 0...` | A hospital (Lucide "hospital"). |
| 810 | `Icons.HOUSE_HEART` | `"M8.62 13.8A2.25 2.25 0 1 1 12 10.836a2.25 2.25 0 1 1 3.38 2.966l-2.626 2.856...` | A heart in a house (Lucide "house-heart"). |
| 814 | `Icons.ARMCHAIR` | `"M19 9V6a2 2 0 0 0 -2-2H7a2 2 0 0 0 -2 2v3 M3 16a2 2 0 0 0 2 2h14a2 2 0 0 0 2...` | An armchair (Lucide "armchair"). |
| 818 | `Icons.BED` | `"M3 20v-8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v8 M5 10V6a2 2 0 0 1 2-2h10a2 2 0 0 1...` | A bed (Lucide "bed-single"). |
| 821 | `Icons.WHEELCHAIR` | `"M15 4 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 M18 19l1-7-6 1 M5 8l3-3 5.5 3-2.36 3.5 ...` | A person in a wheelchair (Lucide "accessibility"). |
| 825 | `Icons.URN` | `"M12 2v3 M8 5h8v3H8z M8 8c-3.5 4-1.5 8.5 1.5 10h5c3-1.5 5-6 1.5-10 M9.5 18v3 ...` | An urn. |
| 828 | `Icons.APPLE` | `"M12 6.528V3a1 1 0 0 1 1-1h0 M18.237 21A15 15 0 0 0 22 11a6 6 0 0 0 -10-4.472...` | An apple (Lucide "apple"). |
| 832 | `Icons.BACKPACK` | `"M4 10a4 4 0 0 1 4-4h8a4 4 0 0 1 4 4v10a2 2 0 0 1 -2 2H6a2 2 0 0 1 -2-2z M8 1...` | A backpack (Lucide "backpack"). |
| 836 | `Icons.SCHOOLHOUSE` | `"M14 21v-3a2 2 0 0 0 -4 0v3 M18 4.933V21 M4 6l7.106-3.79a2 2 0 0 1 1.788 0L20...` | A school, its clock over the door (Lucide "school"). |
| 840 | `Icons.BOOKS` | `"M16 6l4 14 M12 6v14 M8 8v12 M4 4v16"` | Books on a shelf (Lucide "library"). |
| 843 | `Icons.CAP_CROSS` | `"M2 7l10-4 10 4-10 4z M22 7v5 M12 14v8 M8 18h8"` | A mortarboard over a cross. |
| 846 | `Icons.GAVEL` | `"M14 13l-8.381 8.38a1 1 0 0 1 -3.001-3l8.384-8.381 M16 16l6-6 M21.5 10.5l-8-8...` | A gavel (Lucide "gavel"). |
| 849 | `Icons.BRIEFCASE` | `"M12 12h.01 M16 6V4a2 2 0 0 0 -2-2h-4a2 2 0 0 0 -2 2v2 M22 13a18.15 18.15 0 0...` | A briefcase (Lucide "briefcase-business"). |
| 853 | `Icons.ATOM` | `"M11 12 a1 1 0 1 0 2 0 a1 1 0 1 0 -2 0 M20.2 20.2c2.04-2.03.02-7.36-4.5-11.9-...` | An atom (Lucide "atom"). |
| 860 | `Icons.HOUSE_WING` | `"M2 20h20 M3.5 20V10.5L9 5l5.5 5.5V20 M14.5 12h4l2 2.5V20 M7 20v-5h4v5"` | A house with a wing. |
| 863 | `Icons.HOUSE_TWO` | `"M2 20V11l5-5 5 5 5-5 5 5v9z M12 11v9 M7 20v-4 M17 20v-4"` | Two houses under one wall. |
| 866 | `Icons.TERRACE` | `"M2 20v-8l3.3-4 3.4 4 3.3-4 3.3 4 3.4-4 3.3 4v8z M8.7 12v8 M15.3 12v8"` | A row of three. |
| 869 | `Icons.WALK_UP` | `"M3 21h18 M7 21V7l5-4 5 4v14 M10.5 9.5h3 M10.5 13.5h3 M12 21v-3.5"` | A gabled walk-up of three floors. |
| 872 | `Icons.STUDIOS` | `"M3 21h18 M5 21V4h14v17 M8.5 8h.01 M12 8h.01 M15.5 8h.01 M8.5 12h.01 M12 12h....` | A block of small windows. |
| 876 | `Icons.LOW_RISE` | `"M2 20h20 M3 20V8h18v12 M7 12h2 M11 12h2 M15 12h2 M7 16h2 M15 16h2 M12 20v-3.5"` | A wide low block. |
| 879 | `Icons.MID_RISE` | `"M3 21h18 M7 21V3h10v18 M10.5 7h3 M10.5 11h3 M10.5 15h3"` | A block of five floors. |
| 882 | `Icons.TOWER_PODIUM` | `"M2 21h20 M8 14V2h8v12 M4 21v-7h16v7 M12 6h.01 M12 10h.01 M8 17.5h8"` | A tower on its podium. |
| 885 | `Icons.TWO_WINGS` | `"M2 21h20 M3 21V6h6v15 M15 21V6h6v15 M9 11h6 M6 10h.01 M6 14h.01 M18 10h.01 M...` | A block of two wings. |
| 888 | `Icons.HIGH_RISE` | `"M2 21h20 M4 21V3h8v18 M12 9h8v12 M8 7h.01 M8 11h.01 M8 15h.01 M16 13h.01 M16...` | A high-rise and a lower one. |
| 891 | `Icons.SPIRE` | `"M3 21h18 M12 2v3 M9 21V8l3-3 3 3v13 M6 21v-9h3 M18 21v-9h-3 M12 11.5h.01 M12...` | A very tall tower under its spire. |
| 894 | `Icons.GEM_TOWER` | `"M3 21h18 M8 21V10h8v11 M4.5 13H8 M4.5 17H8 M16 13h3.5 M16 17h3.5 M10 2h4l1.5...` | A tower of balconies under a cut stone. |
| 899 | `Icons.BASKET` | `"M15 11l-1 9 M19 11l-4-7 M2 11h20 M3.5 11l1.6 7.4a2 2 0 0 0 2 1.6h9.8a2 2 0 0...` | A shopping basket (Lucide "shopping-basket"). |
| 903 | `Icons.FUEL_PUMP` | `"M14 13h2a2 2 0 0 1 2 2v2a2 2 0 0 0 4 0v-6.998a2 2 0 0 0 -.59-1.42L18 5 M14 2...` | A fuel pump (Lucide "fuel"). |
| 909 | `Icons.CROISSANT` | `"M10.2 18H4.774a1.5 1.5 0 0 1 -1.352-.97 11 11 0 0 1.132-6.487 M18 10.2V4.774...` | A croissant (Lucide "croissant"). |
| 915 | `Icons.HAM` | `"M13.144 21.144A7.274 10.445 45 1 0 2.856 10.856 M13.144 21.144A7.274 4.365 4...` | A ham (Lucide "ham"). |
| 920 | `Icons.BOTTLE` | `"M8 2h8 M9 2v2.789a4 4 0 0 1 -.672 2.219l-.656.984A4 4 0 0 0 7 10.212V20a2 2 ...` | A bottle (Lucide "milk"). |
| 926 | `Icons.PIT` | `"M2 5h4v5h4v6h4v-6h4V5h4"` | A pit in benches. |
| 929 | `Icons.MAGNET` | `"M6 3v8a6 6 0 0 0 12 0V3h-4v8a2 2 0 0 1 -4 0V3z M6 7h4 M14 7h4 M7 21h.01 M12 ...` | A horseshoe magnet over ore. |
| 932 | `Icons.GOLD_BARS` | `"M2 20l2-6h5l2 6z M13 20l2-6h5l2 6z M7.5 10l2-6h5l2 6z"` | Three bars. |
| 935 | `Icons.GOLD_PAN` | `"M2 12h20 M4 12a8 6 0 0 0 16 0 M8 12l1.5-3h3l1 3 M13.5 12l1-2h2l1 2"` | A prospector's pan with two nuggets (UX21): Gold Mining's own, apart from Iron & Steel's ingot. |
| 938 | `Icons.ARC_FURNACE` | `"M3 10h18v5a6 6 0 0 1 -6 6H9a6 6 0 0 1 -6-6z M8 10V3 M12 10V3 M16 10V3 M7.5 1...` | A furnace under its three electrodes, the melt in it. |
| 941 | `Icons.RECYCLE` | `"M7 19H4.815a1.83 1.83 0 0 1 -1.57-.881 1.785 1.785 0 0 1 -.004-1.784L7.196 9...` | Three arrows round (Lucide "recycle"). |
| 947 | `Icons.PELLETS` | `"M3.2 18.5 a2.3 2.3 0 1 0 4.6 0 a2.3 2.3 0 1 0 -4.6 0 M9.7 18.5 a2.3 2.3 0 1 ...` | A heap of pellets. |
| 952 | `Icons.COKE_OVENS` | `"M2 21h20 M3 21V12h18v9 M9 12v9 M15 12v9 M12 2c2 2.2 2.8 3.4 2.8 4.6a2.8 2.8 ...` | A battery of ovens, a flame over it. |
| 955 | `Icons.BLAST_FURNACE` | `"M3 21h18 M11 2v3 M8 5h6 M8 5L6 13l2 4v4 M14 5l2 8-2 4v4 M14 7h5v14"` | A blast furnace and its downcomer. |
| 958 | `Icons.CONVERTER` | `"M12 2v9 M9 6l-4 6v3a6 6 0 0 0 6 6h2a6 6 0 0 0 6-6v-3l-4-6 M2 14h3 M19 14h3 M...` | A converter on its trunnions, the lance in it. |
| 961 | `Icons.HYDROGEN` | `"M5 6 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M13 6 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M11...` | A pair of atoms over an ingot. |
| 964 | `Icons.PICKAXE` | `"M14 13l-8.381 8.38a1 1 0 0 1 -3.001-3L11 9.999 M15.973 4.027A13 13 0 0 0 5.9...` | A pickaxe (Lucide "pickaxe"). |
| 970 | `Icons.FLASK_ROUND` | `"M10 2v6.292a7 7 0 1 0 4 0V2 M5 15h14 M8.5 2h7"` | A round flask (Lucide "flask-round"). |
| 973 | `Icons.TEST_TUBES` | `"M9 2v17.5A2.5 2.5 0 0 1 6.5 22A2.5 2.5 0 0 1 4 19.5V2 M20 2v17.5a2.5 2.5 0 0...` | Two test tubes (Lucide "test-tubes"). |
| 977 | `Icons.LADLE` | `"M4 4h16 M6 4l1.2 7.3a2 2 0 0 0 2 1.7h5.6a2 2 0 0 0 2-1.7L18 4 M12 13v4 M5.5 ...` | A ladle over its mould. |
| 980 | `Icons.PLATING_BATH` | `"M3 9v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V9 M7 4h3v12H7z M14 4h3v12h-3z"` | Two plates in a bath. |
| 983 | `Icons.REMELT` | `"M12 2v8 M8.5 7l3.5 3.5L15.5 7 M2 21h20l-3-7H5z"` | Old metal into an ingot. |
| 986 | `Icons.ROLLS` | `"M8.5 5.5 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 M8.5 18.5 a3.5 3.5 0 1 0 7 0...` | A bar between two rolls. |
| 991 | `Icons.WRENCH` | `"M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.106-3.105c.32-.322.863-....` | A wrench (Lucide "wrench"). |
| 995 | `Icons.GIRDER` | `"M5 4h14v4h-5v8h5v4H5v-4h5V8H5z"` | A girder's section. |
| 998 | `Icons.CABLE` | `"M17 19a1 1 0 0 1 -1-1v-2a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2a1 1 0 0 1 -1 1z M17...` | A cable, a plug at each end (Lucide "cable"). |
| 1004 | `Icons.STONE` | `"M11.264 2.205A4 4 0 0 0 6.42 4.211l-4 8a4 4 0 0 0 1.359 5.117l6 4a4 4 0 0 0 ...` | A cut block (Lucide "stone"). |
| 1008 | `Icons.CUBE` | `"M21 8a2 2 0 0 0 -1-1.73l-7-4a2 2 0 0 0 -2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1...` | A cube (Lucide "box"). |
| 1012 | `Icons.ROTARY_KILN` | `"M3 5l18 4.5v6L3 11z M8 6.3v6 M15 8v6.2 M6 12v9 M17 14.7V21 M3 21h18"` | A rotary kiln on its piers. |
| 1015 | `Icons.SHAFT_KILN` | `"M8 3h8 M9 3c0 5-4 7-4 12v6h14v-6c0-5-4-7-4-12 M10 21v-4a2 2 0 0 1 4 0v4"` | A shaft kiln. |
| 1018 | `Icons.AXE` | `"M14 12l-8.381 8.38a1 1 0 0 1 -3.001-3L11 9 M15 15.5a.5.5 0 0 0.5.5A6.5 6.5 0...` | An axe (Lucide "axe"). |
| 1023 | `Icons.LOGS` | `"M3 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M13 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M...` | Three logs, end on. |
| 1027 | `Icons.TREE` | `"M8 19a4 4 0 0 1 -2.24-7.32A3.5 3.5 0 0 1 9 6.03V6a3 3 0 1 1 6 0v.04a3.5 3.5 ...` | A tree (Lucide "tree-deciduous"). |
| 1030 | `Icons.SAW_BLADE` | `"M12 2.2L13.6 5L18.9 5.1L18.1 8.1L21.8 12L19 13.6L18.9 18.9L15.9 18.1L12 21.8...` | A saw's blade. |
| 1034 | `Icons.SHEETS` | `"M12.83 2.18a2 2 0 0 0 -1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 ...` | Sheets in a stack (Lucide "layers"). |
| 1039 | `Icons.VAT` | `"M3 7h18 M5 7v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7 M12 2v13 M9 15h6"` | A vat and its stirrer. |
| 1042 | `Icons.SCROLL` | `"M19 17V5a2 2 0 0 0 -2-2H4 M8 21h12a2 2 0 0 0 2-2v-1a1 1 0 0 0 -1-1H11a1 1 0 ...` | A roll of paper (Lucide "scroll"). |
| 1046 | `Icons.WOOD_PELLETS` | `"M4.5 15h5a2.5 2.5 0 0 1 0 5h-5a2.5 2.5 0 0 1 0-5z M14.5 15h5a2.5 2.5 0 0 1 0...` | Three pellets of pressed wood. |
| 1050 | `Icons.BRICKS` | `"M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2-2v-14a2 2 0 0 1 2-2...` | A brick wall (Lucide "brick-wall"). |
| 1054 | `Icons.HAMMER` | `"M15 12l-9.373 9.373a1 1 0 0 1 -3.001-3L12 9 M18 15l4-4 M21.5 11.5l-1.914-1.9...` | A hammer (Lucide "hammer"). |
| 1061 | `Icons.MINE_CART` | `"M3 10h18l-2.5 7h-13z M6 10l2.5-4 3 2L15 4l3 6 M6.8 20.3 a1.2 1.2 0 1 0 2.4 0...` | A mine cart, heaped. |
| 1065 | `Icons.HEADFRAME` | `"M7 5.5 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0 M8.5 8.2L6 21 M11.5 8.2L14 21 M13 6l8 ...` | A headframe and its wheel. |
| 1068 | `Icons.HOPPER` | `"M3 3h18l-7 8v5h-4v-5z M7 21h.01 M12 21h.01 M17 21h.01"` | A hopper, its lumps under it. |
| 1071 | `Icons.DERRICK` | `"M12 2L8 15 M12 2l4 13 M10.5 7h3 M9.3 11h5.4 M5 15h14 M2 21c2 0 2-1.5 4-1.5s2...` | A derrick over the waves. |
| 1075 | `Icons.PIPELINE` | `"M2 7h11a5 5 0 0 1 5 5v8 M2 13h8a2 2 0 0 1 2 2v5 M10 20h10 M6 5v10"` | A pipe and its flanges. |
| 1078 | `Icons.REFINERY` | `"M2 21h20 M4 21V9h4v12 M11 21V5a2 2 0 0 1 4 0v16 M8 14h3 M15 12h4 M19 21V10 M...` | Two columns and a flare. |
| 1082 | `Icons.FIRED_HEATER` | `"M5 21V10l4-3h6l4 3v11z M12 7V2 M12 11.5c1.9 2 2.6 3.1 2.6 4.1a2.6 2.6 0 0 1 ...` | A fired heater under its stack. |
| 1085 | `Icons.TWIN_VESSELS` | `"M3 9a3 3 0 0 1 6 0v8a3 3 0 0 1 -6 0z M15 6a3 3 0 0 1 6 0v11a3 3 0 0 1 -6 0z ...` | Two vessels, a line each way. |
| 1088 | `Icons.H_VESSEL` | `"M5 7a7 5 0 0 1 14 0v10a7 5 0 0 1 -14 0z M10 8.5v7 M14 8.5v7 M10 12h4"` | A thick vessel of hydrogen. |
| 1091 | `Icons.DRUM` | `"M6 8h12a4 4 0 0 1 0 8H6a4 4 0 0 1 0-8z M7 16v5 M17 16v5 M9 8V4 M15 8V4"` | A drum on its saddles. |
| 1094 | `Icons.COKE_DRUMS` | `"M4 10h5v7l-2.5 4L4 17z M15 10h5v7l-2.5 4-2.5-4z M6.5 10V5L12 2l5.5 3v5"` | Two coke drums under their frame. |
| 1097 | `Icons.OIL_CAN` | `"M3 11h11v9H3z M14 15l6-7h2 M6 11V7h5v4 M21 13h.01"` | An oil can. |
| 1100 | `Icons.ROLLER` | `"M2.5 17 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M15 18 a3 3 0 1 0 6 0 a3 3 0 1 0 -6 0...` | A road roller. |
| 1106 | `Icons.HEADSET` | `"M3 11h3a2 2 0 0 1 2 2v3a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2-2v-5Zm0 0a9 9 0 1 1 18...` | A headset (Lucide "headset"). |
| 1110 | `Icons.FILES` | `"M15 2h-4a2 2 0 0 0 -2 2v11a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V8 M16.706 2.706A2.4...` | Files (Lucide "files"). |
| 1114 | `Icons.COMPASS` | `"M12.99 6.74l1.93 3.44 M19.136 12a10 10 0 0 1 -14.271 0 M21 21l-2.16-3.84 M3 ...` | A drafting compass (Lucide "drafting-compass"). |
| 1118 | `Icons.MICROSCOPE` | `"M6 18h8 M3 22h18 M14 22a7 7 0 1 0 0-14h-1 M9 14h2 M9 12a2 2 0 0 1 -2-2V6h6v4...` | A microscope (Lucide "microscope"). |
| 1122 | `Icons.COLUMNS` | `"M13 17V9 M18 17V5 M3 3v16a2 2 0 0 0 2 2h16 M8 17v-3"` | Rising columns (Lucide "chart-column-increasing"). |
| 1125 | `Icons.SCALES` | `"M12 3v18 M19 8l3 8a5 5 0 0 1 -6 0zV7 M3 7h1a17 17 0 0 0 8-2 17 17 0 0 0 8 2h...` | Scales (Lucide "scale"). |
| 1128 | `Icons.TRACTOR` | `"M10 11l11.9a1 1 0 0 1.8 1.1l-.665 4.158a1 1 0 0 1 -.988.842H20 M16 18h-5 M18...` | A tractor (Lucide "tractor"). |
| 1133 | `Icons.GREENHOUSE` | `"M3 21V12a9 9 0 0 1 18 0v9z M12 3v18 M3 14h18"` | A greenhouse. |
| 1136 | `Icons.COW` | `"M7 9C4.5 9 3 7.5 2.5 5 M17 9c2.5 0 4-1.5 4.5-4 M7 14V9c0-2.5 2-4 5-4s5 1.5 5...` | A cow's head. |
| 1140 | `Icons.SIDING` | `"M6 22V2 M12 22V2 M3 6h12 M3 12h12 M3 18h12 M12 19c5 0 8-3.5 8-9V2"` | A track and its siding. |
| 1143 | `Icons.TRACK` | `"M2 17 17 2 M2 14l8 8 M5 11l8 8 M8 8l8 8 M11 5l8 8 M14 2l8 8 M7 22 22 7"` | A railway track (Lucide "train-track"). |
| 1146 | `Icons.WAREHOUSE` | `"M18 21V10a1 1 0 0 0 -1-1H7a1 1 0 0 0 -1 1v11 M22 19a2 2 0 0 1 -2 2H4a2 2 0 0...` | A shed (Lucide "warehouse"). |
| 1150 | `Icons.ROBOT_ARM` | `"M4 21h9 M8.5 21v-5 M6.5 14 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 M9.6 12.3l3-4.7 M1...` | A robot's arm. |
| 1154 | `Icons.VAN` | `"M13 6v5a1 1 0 0 0 1 1h6.102a1 1 0 0 1.712.298l.898.91a1 1 0 0 1.288.702V17a1...` | A van (Lucide "van"). |
| 1159 | `Icons.LOCOMOTIVE` | `"M8 3.1V7a4 4 0 0 0 8 0V3.1 M9 15l-1-1 M15 15l1-1 M9 19c-2.8 0-5-2.2-5-5v-4a8...` | A locomotive's face (Lucide "train-front"). |
| 1163 | `Icons.SHIRT` | `"M20.38 3.46 16 2a4 4 0 0 1 -8 0L3.62 3.46a2 2 0 0 0 -1.34 2.23l.58 3.47a1 1 ...` | A shirt (Lucide "shirt"). |
| 1167 | `Icons.BAG` | `"M16 10a4 4 0 0 1 -8 0 M3.103 6.034h17.794 M3.4 5.467a2 2 0 0 0 -.4 1.2V20a2 ...` | A shopping bag (Lucide "shopping-bag"). |
| 1171 | `Icons.CUP` | `"M10 2v2 M14 2v2 M16 8a1 1 0 0 1 1 1v8a4 4 0 0 1 -4 4H7a4 4 0 0 1 -4-4V9a1 1 ...` | A cup of coffee (Lucide "coffee"). |
| 1176 | `Icons.BILL` | `"M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z M16 ...` | A bill: a note of money (Lucide "receipt"). |
| 1179 | `Icons.BOND` | `"M15 12h-5 M15 8h-5 M19 17V5a2 2 0 0 0-2-2H4 M8 21h12a2 2 0 0 0 2-2v-1a1 1 0 ...` | A bond: a certificate, rolled at its foot (Lucide "scroll-text"). |
| 1182 | `Icons.AMORTIZING` | `"M3 3v16a2 2 0 0 0 2 2h16 M8 17V5 M13 17V9 M18 17v-3"` | An amortizing bond: what is owed, falling away (Lucide "chart-column-decreasing"). |
| 1185 | `Icons.FLOATING` | `"M2 6c.6.5 1.2 1 2.5 1C7 7 7 5 9.5 5c2.6 0 2.4 2 5 2 2.5 0 2.5-2 5-2 1.3 0 1....` | A floating-rate note: the waves the dial makes (Lucide "waves"). |
| 1188 | `Icons.LINKED` | `"M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71 M14 11a5 5 0 0 0...` | An inflation-linked bond: two links (Lucide "link"). |
| 1191 | `Icons.CALLABLE` | `"M9 14 4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5a5.5 5.5 0 0 1-5.5 5.5H11"` | Callable: an arrow turning back (Lucide "undo-2"). |
| 1194 | `Icons.QUICK` | `"M4 14a1 1 0 0 1-.78-1.63l9.9-10.2a.5.5 0 0 1.86.46l-1.92 6.02A1 1 0 0 0 13 1...` | An amount one press sets (Lucide "zap"). |
| 1197 | `Icons.SLIDERS` | `"M21 4h-7 M10 4H3 M21 12h-9 M8 12H3 M21 20h-5 M12 20H3 M14 2v4 M8 10v4 M16 18v4"` | The rarer settings (Lucide "sliders-horizontal"). |
| 1200 | `Icons.DOWN` | `"m6 9 6 6 6-6"` | A fold shut (Lucide "chevron-down"). |
| 1203 | `Icons.UP` | `"m18 15-6-6-6 6"` | A fold open (Lucide "chevron-up"). |
| 1209 | `Icons.RIGHT` | `"m9 18 6-6-6-6"` | A row's chevron, pointing on (Lucide "chevron-right"); the education ladder's steps (UX20). |
| 1212 | `Icons.BACKC` | `"m15 18-6-6 6-6"` | The panel's back (Lucide "chevron-left"). |
| 1215 | `Icons.CALENDAR` | `"M8 2v4 M16 2v4 M3 10h18 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2...` | A date: what falls due, a year ago (Lucide "calendar"). |
| 1218 | `Icons.ROLL` | `"M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8 M21 3v5h-5 M21 12a9 9 0 0...` | The rollover (Lucide "refresh-cw"). |
| 1221 | `Icons.LIFEBUOY` | `"M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0 M4...` | A rescue: the bank's, the fund's (Lucide "life-buoy"). |
| 1224 | `Icons.CEILING` | `"M3 4h18 M12 20V9 M8 13l4-4 4 4"` | A ceiling or a cap: an arrow up to a line (drawn here). |
| 1227 | `Icons.GLOBE` | `"M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0 M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5...` | The currency, the world (Lucide "globe"). |
| 1230 | `Icons.CANDLES` | `"M9 5v4 M9 15v4 M7 9h4v6H7z M17 3v3 M17 12v6 M15 6h4v6h-4z"` | The bond market (Lucide "candlestick-chart"). |
| 1233 | `Icons.PIE` | `"M21 12A9 9 0 1 1 12 3v9z M15 2.5A9 9 0 0 1 21.5 9H15z"` | Owners, shares of a whole, the Picture view (Lucide "pie-chart"). |
| 1236 | `Icons.SEARCH` | `"M3 11a8 8 0 1 0 16 0a8 8 0 1 0-16 0 M21 21l-4.3-4.3"` | A search box (Lucide "search"). |
| 1239 | `Icons.ARROW_IN` | `"M12 3v12 M7 10l5 5 5-5 M5 21h14"` | Money into the city: an arrow down onto a line (drawn here). |
| 1242 | `Icons.ARROW_OUT` | `"M12 21V9 M7 14l5-5 5 5 M5 3h14"` | ...and out of it: an arrow up off a line (drawn here). |
| 1245 | `Icons.THERMO` | `"M14 4v10.54a4 4 0 1 1-4 0V4a2 2 0 0 1 4 0z"` | Inflation (Lucide "thermometer"). |
| 1248 | `Icons.HANDSHAKE` | `"M11 17l2 2a1 1 0 1 0 3-3 M14 14l2.5 2.5a1 1 0 1 0 3-3l-3.88-3.88a3 3 0 0 0-4...` | Trust (Lucide "handshake"). |
| 1251 | `Icons.VAULT` | `"M3 3h18v18H3z M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M12 12h.01 M7 21v1 M17 21v1"` | The vault of reserves (Lucide "vault"). |
| 1254 | `Icons.PERCENT` | `"M19 5 5 19 M6.5 4a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5 M17.5 15a2.5 2.5 0 1 0...` | The policy rate's dial (Lucide "percent"). |
| 1257 | `Icons.MAPTINT` | `"M14.1 6.3 9.9 4.2a2 2 0 0 0-1.8 0L3.6 6.4A1 1 0 0 0 3 7.3v12.1a1 1 0 0 0 1.4...` | A map tint (Lucide "map"). |
| 1260 | `Icons.PERSON` | `"M19 21v-2a4 4 0 0 0 -4-4H9a4 4 0 0 0 -4 4v2 M12 3 a4 4 0 1 0 0 8 a4 4 0 1 0 ...` | One person (Lucide "user"): the single adult (UX20; Icons.ofShape). |
| 1263 | `Icons.COUPLE` | `"M16 21v-2a4 4 0 0 0 -4-4H6a4 4 0 0 0 -4 4v2 M9 3 a4 4 0 1 0 0 8 a4 4 0 1 0 0...` | Two people (Lucide "users"): the couple (UX20; Icons.ofShape). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 1247 | **type** `public final class Icons` | The rail's icons, as vector outlines - and since 0.7.24 the Build tab's, one per category, the few the frame draws (the money block, the "Needs you" chip, the construction tab), and since UX6 the buildings' (BuildingL... |
| 56 | 1 | `private Icons()` |  |

### THE BUILD TAB'S AND THE FRAME'S (0.7.24) (lines 187-696)

| line | len | member | says |
|---:|---:|---|---|
| 446 | 44 | `public static String ofGood(ham.citybuildersim.Good good)` | The icon of a good (0.7.35, the Trade tab's rows): its own where the set has one, and its family's otherwise. |
| 492 | 33 | `public static String ofSector(ham.citybuildersim.Sector sector)` | The icon of a sector (0.7.30): its Build category's, or one of the five above where the category is shared. |
| 531 | 13 | `public static String ofShape(ham.citybuildersim.FamilyStructure shape)` | The icon of a household's shape (UX20, Jerus 12-02: a shape carries its pictogram): the single adult one person, a couple two, the families with children the child, the baby, the teen's backpack or the crowd, the flat... |
| 549 | 10 | `public static String ofTier(ham.citybuildersim.PayTier tier)` | The icon of a pay tier (UX20): the spanner for the unskilled, the gear for the skilled, the books for the college's, the briefcase for the professional, the files for the senior professional, the tower for the elite. |
| 566 | 13 | `public static String ofSchool(ham.citybuildersim.EducationType type)` | The icon of a school or a qualification (UX20, mockup 6): the apple for the elementary, the backpack for the middle school, the schoolhouse for the high school's diploma, the spanner for no diploma (the unskilled tier... |
| 581 | 21 | `public static String ofCategory(String name)` | The icon of a Build category, by its name (BuildAdvice's). |
| 609 | 13 | `public static String ofTax(String tax)` | The icon of a tax, by the name the Policy screen or TaxPolicy gives it (UX23: every row that names a tax carries it): profit the sector, sales the shops, wage the bill, property the homes, fuel duty the pump, port due... |
| 630 | 11 | `public static String ofEpisode(String kind)` | The icon of a named episode's kind (0.7.37, City History's hard times): a recession or a depression the History chart's own line, a slump the out of work, an epidemic the cross, a financial crisis the bank, the money'... |
| 649 | 15 | `public static String ofDecision(String kind)` | The icon of a decision's kind (0.7.37, City History's decisions), as its flag is coloured by the area it is about: a tax the government's, a promise the policy scales, the central bank and the bank the bank's, the mon... |

### THE BUILDINGS' (UX6, 2026-11-30) (lines 697-707)

### power, the grid and water (lines 708-752)

### roads, transit, bridges and ports (lines 753-794)

### care and schools (lines 795-856)

### homes (lines 857-895)

### shops (lines 896-905)

### food (lines 906-922)

### metals (lines 923-987)

### fabrication (lines 988-1000)

### stone, cement, wood and building (lines 1001-1057)

### coal, oil and refining (lines 1058-1102)

### offices, farms, freight, vehicles, luxury and meals (lines 1103-1172)

### the paper the city sells, and the borrow screen's own (UX15): Lucide's (ISC), each one path (lines 1173-1204)

### UX22's icons (docs/studies/ux19/c/README.md, "The new icons"): Lucide's outlines, 1.84.0, but CEILING, (lines 1205-1300)

| line | len | member | says |
|---:|---:|---|---|
| 1271 | 29 | `public static String placed(String path, double scale, double dx, double dy)` | An outline made smaller and moved on its grid, as path data: every coordinate times `scale`, then moved by (dx, dy) - the stroke, which the drawing sets and not the path, stays the grid's two units. |

