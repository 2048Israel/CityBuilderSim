# CUR2 - the founding money: the country's money at today's rate

Jerus's own row (2026-12-17, desk chat, on the founding screen), before the
launch. It takes no place among the 12. It builds on GLB1-B's founding step 1,
so it starts when GLB1-B ships. GLB1-B ships its founding as it is.

## His words, in order (2026-12-17)

- 17:57: "Currency picking, not just generic symbols but plenty more from
  other ASCII tables is it? Or is that too much? And well to be able to put
  say starting in yen thus 60 yen for 1 usd or atuff like that?"
- 17:57: "Ya its shouldnt be hard tho cause currency reverse already handles
  it right. And yes, even clicking more options beyond the more options for
  currency table, and even for example if you click a city in colombia tye
  game defualts to pesos with the correct symbol and todays exchange rate, and
  then you change it, with one click just going back to 1$ to 1usd if you get
  what i mean?"
- 17:57: "Basically the currency box autofills unless you change it or unless
  you modified part, so if you click colombia modify then canada it stays
  pesos but if you just click col then canada it becomes cad"
- 18:06: "But cop an cop, would be fonsuing no? I guess currency code would be
  the city name modified incase the code exists or its fine?"

## What it means (desk-chat's reading, change it if the code says otherwise)

1. Picking a place on Earth sets the city's money from that place's country:
   the city's own money modelled on the country's, at the country's rate per
   US dollar today. It is the city's own, not the country's: "the Bogota
   peso", with a code from the city's name by today's rule (BOG) and the
   country's sign. The existing rule for a sign shared with the dollar applies
   (Colombia's $ carries its initial). EarthData.Place carries a country.
2. Codes never collide (his 18:06): the world beyond the city has Colombia's
   own COP on its own path (Nations.Year.money and rateToUsd), and the city
   can borrow in WorldMoneys.EIGHT. codeProblem() refuses, besides USD, every
   code a nation or a world money in the game uses. A typed code that collides
   gets the city-name code instead, and so does a derived one (a city
   "Eurville" does not become EUR): the next free letters.
3. The rates: Nations.Year may already carry each nation's money and its rate
   to the US dollar (year average). The latest year is "today". Check that
   first; if it holds, no new data or licence is needed. If not, a dated table
   baked into the build, nothing fetched live, from a source whose licence
   allows it, credited (the World Bank's official exchange rate is CC BY 4.0).
   Names, codes and signs: java.util.Currency, no download.
4. The money follows the place until the player edits any part of it (name,
   code, sign or rate). After an edit, a new place no longer moves it. The
   one-click return and a pick from the table count as edits. Tests: Colombia
   then Canada gives Canada's; Colombia, an edit, then Canada keeps the
   edited pesos.
5. One click goes back to today's default: the city's own dollar at 1 to
   1 US$.
6. The rate is a field the player can change, both ways (his "60 yen for 1
   usd", and a money worth more than a dollar too).
7. A link past More options opens the whole currency table to pick from,
   limited to signs the font draws (SignFont). "Name it yourself" stays.
8. A generated world has no countries: the city's dollar at 1 to 1, as now.

## How

Founding at a rate is the currency reform run backwards at month 0
(Denomination: unit = 1/rate, every founding constant through money()), as
he says. The proof: twin cities on one seed, founded at 1, at 60 and at a
rate under 1. Every real quantity is equal and every nominal one is scaled,
to rounding. Keep FX4's lesson (NewGameCheck 15: a new city never keeps
another city's unit).

Watch the weakest moneys, which start 25,000 times bigger or more:
HistorySave's money columns cap at 9.22e16 cents (memory history-saturates),
Denomination.MAX_UNIT applies, and the reform button unlocks only on the
city's own tenfold price rise.

Few words on the screen (`docs/contract.md` 1): the money line, the rate
field, the 1-to-1 link, and the table behind a link.

## The batch

Founding and money. The all-dollar founding (generated world, or 1 to 1)
founds exactly today's city. An 80 only if that city moves. A save change only
if the city's money needs a field it lacks (format 70, pair captured on the
branch). Pictures of the founding money line and the table at 1280x720 to
desk-chat before the mends. Not this batch's: the manual, Steam, the store
page. Queue no rows.
