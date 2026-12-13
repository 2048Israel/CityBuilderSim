# CUR1 - the moneys reform themselves

Jerus, 2026-12-13, desk chat. First: "whenever foreign currencies are quite
devauled due to time they should reform automatically". Then, replacing the
rule the desk chat had drawn from that: "Basically say every 150 years or
something, if one keeps it enabled in settings, all the currencies including
yours adjust, thus not affecting any charts too much". A launch row (his
request), given a lane at once (Claude).

`Denomination`'s header says a reform "never fires on its own". That was his
earlier decision; this is the newer one, and the header changes with it.

## The rule

- **One shared date** every 150 years from the founding (January 2050 for a
  1900 city). It applies to every nation's money and the city's own together.
- **Each money drops the zeros it has gained since its last unit**: the whole
  powers of ten in its rise against its own last unit. A money up less than
  ten times keeps its unit.
- **A switch in Settings, on by default.** When it is off, nothing happens by
  itself. The player's own reform button stays as it is either way.
- **The city's side** is `Game.reformCurrency()`, which already divides
  everything and redraws the history. **The nations' side** does the same to
  their rates, their charts, and every loan or vault balance held in that
  money.
- **One notice in the inbox**, and no choice to make.
- **Units only: nothing real moves.** Every conservation and steadiness check
  holds across the date. `DenominationCheck`'s twin law (a reformed city reads
  the same as an unreformed one, in real terms) covers the automatic reform
  too.

The desk chat added one thing, and told him: a nation's money that passes
1,000 times before the date may drop its zeros early, because the real data
needs it. On Historical, ZWN ends at 4.9e16 a dollar and stays there, and 31
of 158 moneys stand over 1,000 a dollar in 2026. The builder decides this with
the data, and says what it chose and why.

## Figures (the desk chat's probe, 2026-12-13)

The probe files are `ReformProbe.java` and `WorldProbe.java`, with
`world-rates-and-moneys.txt`, in `C:\Users\Jerus\cbs\studies\2026-12-13`.

On Random: six seeds and 155 moneys, with prices measured in each nation's
own money at the 150-year date.
- 97% have a zero to drop.
- 21% are up over 100 times, and 1.6% over 1,000. The worst is 27,300.

The default playtest city's prices are up 45 to 55 times at year 150 (DS-XC1's
traces), so it drops one zero.

`Denomination.FACTORS` are 10, 100 and 1000. More than three zeros need a
wider factor, or two steps on the same date.

## What must hold

- No real figure moves. A city that never reaches the date plays exactly as
  now: its traces stay byte-identical before the date.
- Saves: the state of the automatic reform (each money's last unit, the next
  date) is saved and loaded. Saves never matter until the launch build (the
  memory saves-never-matter): a floor raise needs no warning.
- EP1b (in the queue after WD1) changes the world's moneys from 1900. CUR1
  works on the file as it is, and on Random. Keep its rule independent of the
  file's start year.
- The scope line decides the suite. A batch that changes what a city does
  past its first century runs the whole suite and an 80 (the default city
  reaches year 150 in LongPlaytest's 2,400 months).
