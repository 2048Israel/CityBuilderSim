# LND1 - the land office and its map

Jerus's own row (2026-12-14, desk chat, five screenshots), no place taken. Section 1 is a go; section 2 has his "yes better" with houses taken out (the second mail below). It shares the land office's funding page with BRW1, so one lane does BRW1 and then LND1, or LND1 merges BRW1 first. Below, desk-chat's two mails, verbatim (20261214-193043-504 and -193345-302).

---

Jerus on the land office and its map, with five screenshots (month 142). His own row, nothing leaves for it. The drawing is mine; he is being shown it now, so wait for his word on it. Section 1 can go ahead.

HIS WORDS (2026-12-14, desk chat): "here is a bunch of issues with land office, first of all the tiles look ugly dont they, and all over the place, next the land office is really crowded, and also when on credit i press and nothing happens cause you gotta scroll to choose borrowing option which is wierd, and also to select what land to buy on the map instead of random its a tiny obscure button and when you click it for some reason its the only play where you can modify the overlays for resources, nations, borders, trade routes, and its a smaller screen"

FILES: C:\Users\Jerus\Documents\Civic Ledger\land-office-2026-12-14 (today-1.png to today-5.png, mockup.png, mockup.html).

Everything about the code below is read, not run.

1. TWO WRONG THINGS IN HIS PICTURES, whatever he says on the rest.
   - "Bought 24 plots, 0.556 km² in all ... The last: Bought 0 m² for US$1,553.01". LandParcel.getSizeSqFt() is dry ground only, so a plot of water is bought as "0 m²", and the "in all" leaves the water out. Say what was bought: so much dry, so much water.
   - "Buy the best 24" buys every offer standing, the ones marked "no dry ground" too: Game.nextLandParcels() takes the first n of landShelf(), cheapest dry ground first, with no stop where the dry ground ends. His city is 7.0 km² and only 2.9 of it is dry. That is a good part of why it looks "all over the place". The best N should stop at the offers that have dry ground.

2. THE REST, in the drawing. His point is that buying should happen on the map he already has in front of him.
   - It is already the same map. MapView.expand() turns on landTools over the one canvas and adds a head, which is what makes it smaller. So: opening the land office turns the buying tools on over the main map, beside the panel, and the separate "Land office › Map" page, its head and the "Pick on the map" button go. Closing the land office puts the tools away.
   - The 24 numbered, hatched rectangles and their NEW tags are not drawn. BL1's free pick does it all: hover lights one square with its price and what it is, click adds it, drag takes several, and the pick is one solid shape with its price on it.
   - "Pick it for me" replaces the stepper, the best card, the four sides and the plot list: three buttons by how much room he wants (+100, +300, +1,000 houses), each with its price. Each lays a pick of the cheapest dry land joined to the city, compact, on the map, where he can change it before buying. Water only when he picks it himself.
   - The panel: room left, Pick it for me, Your pick (size, room, cash left, Cash or Vault, Buy). Everything else it shows today (the world's price, crowding, what the ground is worth, landmasses, ore and oil, details) goes behind "Prices and every number". Nothing is lost.
   - Short of cash, Buy opens BRW1's ticket over the map at once, with the purchase on its strip. Nothing unfolds further down the page.
   - Resources, Borders, Nations and Trade routes go under the layers button at the bottom right of the main map, on every page, with today's lenses one click further. They are GamePrefs already; today only the land tools' head has the switches. Trade routes are drawn only while `expanded`, so check that one.
   - This touches a rule of his: "six offers a side, never rerolled" (2026-10-07), with prices frozen at listing. A free pick is priced at the day's price. I suggest leaving the offers in the model and only not drawing them, but please look at what else leans on them (the tutorial in TOUR2, Enter and Ctrl+A, the keys, saves) and tell me if something he would notice goes.
   - It meets BRW1 in LandScreen, so one after the other, or together.
   Figures in the drawing: plot 12's own price in his picture ($26,189 for 0.115 km², all dry) times the squares, and his own room per km². The +1,000 price is the same rate, so an example.

---

Land office (my mail 20261214-193043-504), section 2. Shown the mock-up, Jerus answered (2026-12-14, desk chat): "yes better, but, not relative to houses, that is wierd, remove the house ocmparision, and let the builder come up with what is more relevant and better for this one. definitly the as soon as you click land office you can buy on the main map, thing tho thats better."

- Go: buying on the main map as soon as the land office opens, and the rest of the drawing.
- Out: every figure in houses (the room left, "+310 houses" on the pick and its tag, and the +100 / +300 / +1,000 buttons' unit). He does not want land measured in houses.
- What says how much room there is, and what the quick picks are counted in, is the builder's to decide, in his words "what is more relevant and better". Today's line "No sector waits on ground. The best 24 would take the room from 2,490 houses to 3,502" goes with it.
I have not shown him another drawing of this. Please send me the builder's picture before it ships, so he sees what it chose.
