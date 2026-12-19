# FundingBench.java - 578 lines · 68 methods · 0 constants · interface

`ham/citybuildersim/ui/FundingBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The two funding pages in the game's own window, for FundingPageCheck (UX16): Build's page, which every short run opens, and the land
> office's, which every short purchase does - read as the player reads them (the words on show) and pressed as the player presses them (the
> cards' buttons, the term dropdowns' chips, the door to the borrow screen).
> 
> <p>WHY. GapFundingCheck proves the model behind the pages; nothing proved that the cards are drawn from it, or that a button books what
> its card shows. This is FrameBench's window with the pages' own handles: what each screen computes for a card (BuildScreen.runOffers(),
> LandScreen.offers() and cardOffers()), where it opens (placeRun(), buyOrFund()), the terms it holds, and the words of the sheet.

**Uses:** [FrameBench](FrameBench.md) (19), [BorrowBench](BorrowBench.md) (18), [GapFunding](GapFunding.md) (11), [BuildingsTemplate](BuildingsTemplate.md) (11), [PagePictures](PagePictures.md) (10), [Pieces](Pieces.md) (9), [BuildScreen](BuildScreen.md) (4), [BuildAdvice](BuildAdvice.md) (4), [LandScreen](LandScreen.md) (4), [DebtQuote](DebtQuote.md) (2), [MapView](MapView.md) (2), [Money](Money.md) (2), [UserInterface](UserInterface.md) (1), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [BuildingType](BuildingType.md) (1), [Auction](Auction.md) (1), [MapFrame](MapFrame.md) (1), [Borrowing](Borrowing.md) (1)

**Used by (2):** [FundingPageCheck](FundingPageCheck.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 74 | · the city, changed by the model's own hand |
| 96 | · Build's page |
| 153 | · the land office's page |
| 187 | · what is on show |
| 242 | · the hand |
| 303 | · a press drawn before a reform (REV-CUR1 delta 4, 1 and 2) |
| 349 | · a press held across a reform, and the map's own controls (REV-CUR1 delta 5) |
| 558 | · Finances' Borrow page |

## Enum constants

| line | constant | says |
|---:|---|---|
| 37 | `FundingBench.Press.BOND` |  |
| 37 | `FundingBench.Press.BILL` |  |
| 37 | `FundingBench.Press.OVERDRAFT` |  |
| 37 | `FundingBench.Press.CASH` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 46 | `public final FrameBench frame` | The window the pages stand in. |
| 47 | `private final UserInterface ui` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 545 | **type** `public final class FundingBench` | The two funding pages in the game's own window, for FundingPageCheck (UX16): Build's page, which every short run opens, and the land office's, which every short purchase does - read as the player reads them (the words... |
| 37 | 1 | **type** `public enum Press` | The buttons a funding page carries, in the order they stand on it: the bond's card, the bill's, the overdraft's, and "only what the cash covers". |
| 40 | 1 | **type** `public record Card(GapFunding.Way way, int term, String name, DebtQuote quote, String rate, String ending, ...` | One paper card as its screen computes it: its way and term, its name, quote, rate line, ending and the button's words. |
| 43 | 1 | **type** `public record Look(String main, String sub, boolean held)` | One action button as it stands on the page: its words, the line under them, and whether it is held (no press does anything). |
| 49 | 4 | `public FundingBench(Game g) throws Exception` |  |
| 54 | 1 | `private static<T> T fx(Callable<T> c) throws Exception` |  |
| 57 | 11 | `private void settle() throws Exception` | Three pulses and their layout: enough for a page to be drawn again, the window's own arrival left out (FrameBench.act()). |
| 69 | 4 | `private void act(Runnable r) throws Exception` |  |

### the city, changed by the model's own hand (lines 74-95)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 1 | `public void change(Runnable r) throws Exception` | The city changed on the FX thread, and the page on show drawn again as a month's redraw draws it. |
| 80 | 9 | `public<T> T on(Callable<T> work) throws Exception` | ...and what the work returns. |
| 91 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 94 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |

### Build's page (lines 96-152)

| line | len | member | says |
|---:|---:|---|---|
| 99 | 4 | `private static BuildScreen.RunFrom from(BuildingsTemplate t, boolean cards)` | Where a run of this building is placed from, as its card's Build places it (`cards`) or as the order bar and the console do (not). |
| 105 | 5 | `public boolean place(Map<BuildingsTemplate, Long> run, BuildingsTemplate first, boolean cards) throws Exception` | A run placed as a press places it (BuildScreen.placeRun()): short, the funding page opens at today's terms and nothing is placed; true when every order was. |
| 112 | 6 | `public void buildIdle(BuildingsTemplate t) throws Exception` | Build's page of `t`'s category with no card picked: its foot says what limits a build, and offers the best plot ("Buy the best: ...", BuildScreen.idle()). |
| 120 | 1 | `public void order(String name, long n) throws Exception` | The count typed on a building's card (BuildScreen.orderQty), as the player's stepper leaves it. |
| 123 | 1 | `public long ordered(String name) throws Exception` | ...what it is now: 0 for none. |
| 126 | 9 | `public List<Card> buildCards(Map<BuildingsTemplate, Long> run, BuildingsTemplate first) throws Exception` | The two paper cards the page offers for the run, as the screen computes them now (BuildScreen.runOffers()): the bond's first, then the bill's. |
| 137 | 1 | `public GapFunding.Quote buildOverdraft(Map<BuildingsTemplate, Long> run) throws Exception` | The overdraft card's quote, as the screen computes it (BuildScreen.runOverdraft()). |
| 140 | 3 | `public String coveredWords(Map<BuildingsTemplate, Long> run, Map<BuildingsTemplate, Long> covered) throws Exception` | What "only what the cash covers" says for the run cut to `covered` (BuildScreen.coveredWords()). |
| 145 | 1 | `public Auction.Cap buildCap() throws Exception` | The cap the page's previews are quoted at (BuildScreen.fundingCap()). |
| 148 | 1 | `public int[] buildTerms() throws Exception` | The terms the page holds: the bill's months and the bond's years. |
| 151 | 1 | `public GapFunding.Way buildOpen() throws Exception` | Which paper card's dropdown is unfolded on Build's page; null for neither. |

### the land office's page (lines 153-186)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 6 | `public void openLand(List<Integer> ids) throws Exception` | The plots bought as the map's card's Buy buys them (LandScreen.buyOrFund()), from the land office: short, the funding page opens at today's terms and nothing is bought. |
| 164 | 1 | `public List<Card> landCards(List<Integer> ids) throws Exception` | The loans the funding page offers for the plots, as the screen computes them now (LandScreen.offers()): the bond's first, then the bill's. |
| 167 | 1 | `public List<Card> mapCards(List<Integer> ids) throws Exception` | The loans the map's card offers (LandScreen.cardOffers()): the same two, at today's terms whatever the page's dropdowns say. |
| 169 | 5 | `private static List<Card> cards(List<LandScreen.Offer> offers)` |  |
| 176 | 1 | `public GapFunding.Quote landOverdraft(List<Integer> ids) throws Exception` | The overdraft card's quote for the plots, as the screen computes it (LandScreen.overdraft()). |
| 179 | 1 | `public int[] landTerms() throws Exception` | The terms the land page holds: the bill's months and the bond's years. |
| 182 | 1 | `public GapFunding.Way landOpen() throws Exception` | Which paper card's dropdown is unfolded on the land page; null for neither. |
| 185 | 1 | `public List<Integer> landFunding() throws Exception` | The plots whose funding is unfolded on the land office's page (LandScreen.fundingIds); null when none is. |

### what is on show (lines 187-241)

| line | len | member | says |
|---:|---:|---|---|
| 190 | 9 | `public String styleOf(String text) throws Exception` | The style of the first line on the sheet that says exactly `text`, null when none does (WGB1: the offer card's credit line's colour). |
| 201 | 9 | `public List<String> says() throws Exception` | The words on the sheet, in order. |
| 215 | 11 | `private Node fundingRoot()` | Where the funding's buttons stand: on Build's page the whole sheet, on the land office's the funding block unfolded in the plot's row (UX21 S7b: the office carries the Buy buttons of its rows too, which the funding pa... |
| 227 | 5 | `private List<Pieces.ActionButton> actionButtons()` |  |
| 234 | 7 | `public List<Look> buttons() throws Exception` | Every action button on the page, in the order they stand. |

### the hand (lines 242-302)

| line | len | member | says |
|---:|---:|---|---|
| 245 | 10 | `public void press(Press which) throws Exception` | A button pressed as a click presses it: the press and the release through the scene's filters, then the click. |
| 257 | 13 | `public void door(String says) throws Exception` | What carries these words pressed as the mouse presses it: the node on the sheet that says them and has a hand, or stands on one. |
| 271 | 7 | `private Button chip(Predicate<String> says)` |  |
| 280 | 1 | `public static String termWords(GapFunding.Way way, int term)` | The dropdown on this card's chip: its caption, "6 months" or "20 years". |
| 283 | 8 | `public void unfold(GapFunding.Way way) throws Exception` | The card's term dropdown unfolded, as a press on its chip unfolds it (a press on it folds it again). |
| 293 | 9 | `public void pick(GapFunding.Way way, int term) throws Exception` | A term picked in the card's dropdown, through the chips the player presses: unfold it, then press the term. |

### a press drawn before a reform (REV-CUR1 delta 4, 1 and 2) (lines 303-348)

| line | len | member | says |
|---:|---:|---|---|
| 306 | 6 | `public Runnable buildAction(Map<BuildingsTemplate, Long> run, BuildingsTemplate first, GapFunding.Way way) throws Exception` | What Build's card of that way runs when pressed, as the page works it out now (its issue, then the build), for a release later. |
| 314 | 6 | `public Runnable landAction(List<Integer> ids, GapFunding.Way way, boolean map) throws Exception` | ...the land office's card of that way, or the map's (LandScreen.cardOffers(): what MapView's Buy on a loan runs). |
| 322 | 6 | `public Runnable landDollarAction(List<Integer> ids, boolean bond) throws Exception` | The land office's dollar bond (or note) paid from the vault, as the page works it out now: what its press runs, or null where it is not offered. |
| 330 | 15 | `public Runnable doorAction(String says) throws Exception` | What carries these words does when clicked, as drawn now: the handler itself, so a page drawn again before the release does not renew it. |
| 347 | 1 | `public void letGo(Runnable press) throws Exception` | A press kept from an earlier draw let go now, as the hand lets go of it. |

### a press held across a reform, and the map's own controls (REV-CUR1 delta 5) (lines 349-557)

| line | len | member | says |
|---:|---:|---|---|
| 351 | 1 | `private MapView map()` |  |
| 353 | 1 | `private Node root()` |  |
| 356 | 5 | `private Node first(Predicate<Node> which)` | The first node on show in the window that answers. |
| 363 | 4 | `public static Predicate<Node> paper(String...words)` | A live action button whose words carry each of these: a paper card's, as its card says them; the map card's bond, "Issue a" and "and buy". |
| 369 | 3 | `public static Predicate<Node> chipSays(String start)` | A label with a hand on the map's head or its card whose words start so: "Select every offer", "Fit", "Back to the land office". |
| 374 | 14 | `private void down(Node n, BorrowBench.Hold way)` | The node pressed as the pointer presses it, the focus to it where it takes focus (else off any box); in KEYS an arrow then pressed and let go at the focus. |
| 389 | 5 | `private void key(javafx.event.EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode code)` |  |
| 401 | 1 | `public int[] hold(BorrowBench.Hold way, Predicate<Node> which, Runnable reform) throws Exception` | The first node on show that answers held while `reform` lands (the window drawn again after it, as a month draws it), then let go as holding says: the mouse alone; Space pressed and let go with the hand still down (th... |
| 404 | 41 | `public int[] hold(BorrowBench.Hold way, Predicate<Node> which, Runnable reform, Runnable whileHeld) throws Exception` | ...with `whileHeld` run on the FX thread as the hand is about to let go: what the page and the inbox say with the press still down. |
| 447 | 8 | `public Boolean passes(Predicate<Node> which) throws Exception` | The first node on show that answers pressed afresh (BorrowBench.passes()): whether its press, release and click reach it; null where none is on show. |
| 457 | 12 | `public boolean click(Predicate<Node> which) throws Exception` | The first node on show that answers pressed as a click presses it, in the money it was drawn in: whether one was on show. |
| 471 | 7 | `public boolean mapTools() throws Exception` | The land office's tools on the map, as its Expand opens them (MapView.expand()): whether they are on. |
| 480 | 1 | `public boolean onMap() throws Exception` | Whether the land office's tools are on the map. |
| 483 | 3 | `public List<Integer> mapPicks() throws Exception` | The parcels in the active map pick, empty when nothing is picked (LND1-B). |
| 491 | 37 | `public List<Integer> pickLargestQuick() throws Exception` | Clicks the actual rendered largest "Pick it for me" button node in the Land office panel and waits deterministically for draft pricing and ground fields to finish before sampling parcel IDs (REV-LND1-B #23). |
| 530 | 1 | `public void leaveLandOffice() throws Exception` | Closes the Land office panel back onto plain ground (LND1-B). |
| 533 | 13 | `public List<String> mapPresses(long waitMs) throws Exception` | What the panel's Buy / funding buttons say once fields are ready (MWT2). |
| 548 | 6 | `public double[] mapView() throws Exception` | The map's view on the plane, {x, y, scale}; null on the globe. |
| 556 | 1 | `public void mapLookAt(double x, double y, double scale) throws Exception` | The map's view put on a point at a scale. |

### Finances' Borrow page (lines 558-578)

| line | len | member | says |
|---:|---:|---|---|
| 561 | 1 | `public String financesPage() throws Exception` | The page Finances shows: its area and page, "Borrow / At home". |
| 564 | 1 | `public Borrowing.Ask borrowAsk() throws Exception` | The ask the borrow screen holds (BorrowScreen.ask()). |
| 567 | 3 | `public DebtQuote borrowShown() throws Exception` | The quote the borrow screen showed at its last draw; null for none. |
| 572 | 1 | `public static String money(double thousands)` | The window's money as the pages write it. |
| 574 | 1 | `public static String pct2(double rate)` |  |
| 577 | 1 | `public void shut() throws Exception` | Closes the window: its nodes leave the scene (FrameBench.shut()). |

