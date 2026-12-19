# RW1 — When the world shares a discovery

18 December 2026 · [Brief](../queue/RW1.md) · [Runs and checks](../queue/RW1-notes.md) · Study only

**Give a 1900 city ten years to get ahead and twenty years to catch up.**
For the gasoline tractor, work could start in June 1907. The world gets it
in June 1917. A city that finishes in 1924 can use it then. A city that
does nothing waits until June 1937. Even then the farms still have to pay
for tractors. In the delayed playtest the last horses left another 61 months
later.

This gives research a second use. Of 285 local results in a staffed test,
221 came at or after the world date. Two things matter before building it.
A twenty-year wait consumes the game's entire patent term. And the small
founding faculty alone won **zero** races in 16 trials, even with the extra
time. Make the distinction between invention and local adoption visible
before a player spends money.

## What the dates mean

Jerus asked on 22 November whether a city could find a discovery ten years
early and otherwise get it about twenty years after the world. The
[original design, §§1.3 and 1.6](research-design.md) uses two different
kinds of evidence.

* **How early can work start?** [Mansfield, 1991, table 3](https://www.edegan.com/pdfs/Mansfield%20(1991)%20-%20Academic%20Research%20and%20Industrial%20Innovation.pdf#page=6)
  measured time from academic research to first commercial introduction.
  For innovations that depended on the research the industry mean was
  7 years, with instruments at 4.2, electrical at 5.3, drugs at 8.8 and
  metals at 9.8. That supports a decade as an upper opportunity window.
  It gives no estimate for law or business and measures neither a city's
  lead nor its probability of success. The present 7/9/4/4 years are a
  reasonable alternative, especially for medicine.
* **How long before adoption?** [Comin and Hobijn, 2010](https://www.aeaweb.org/articles?id=10.1257/aer.100.5.2031)
  estimated a mean of 45 years for 15 technologies across 166 countries.
  In [Comin and Mestieri, 2014 draft, table 1](https://www.wipo.int/edocs/mdocs/mdocs/en/wipo_ip_econ_ge_2_14/wipo_ip_econ_ge_2_14_ref_comin.pdf#page=16)
  the 44 years quoted in the brief cover **all** 1,306 observations.
  The mean for tractors was 59 years from 1892, with the 10th percentile
  at 18. Their 1950-and-later means range from 7 (internet) to 18
  (liver transplant), including oxygen steel at 14. The catalogue starts
  PE14 at the Fordson in 1917. Its proposed 1937 arrival is 45 years
  after the study's 1892 origin. The choice of origin matters.

★ **Keep one published interval of 240 months.** Recent technologies really
did spread faster. Twenty years is long for them and short for many early
machines. Here it is the fallback for a city doing no work. It leaves room
for faster adoption through local effort and for slower installation after
knowledge arrives. A calendar cut at 1950 could put a later code ahead of
its parent. A separate random draw per code could do the same and would
make planning harder. Keep the seed in the size of each problem. Use no
extra draw, era break or reset when a prerequisite arrives.

## One catalogue, three dates

On main, `DiscoveryCheck.sectionSeven` is the right control. With its empty
researcher map and seed 20261010, all 113 codes arrived exactly once on
their historical month. PE14 opened at month 126 (June 1910), was unknown
at 209, and arrived at 210. The proposed test failed on **113 of 113**
dates. The brief is right about free access. A city already forgoes any
early use and can owe foreign licence fees today.

| Event | Present | Proposed for a 1900 city |
|---|---|---|
| World date W | `ResearchCatalog.Entry.worldMonth()` | Unchanged, including projected dates and their uncertainty |
| Earliest work | W less 7 years engineering, 9 medicine, 4 business or law | Later of month 1 and W − 120, subject to every `needs` code |
| Automatic arrival A | W | W + 240 for a post-founding code |
| Known locally | Earlier of local completion and W | Earlier of local completion and A |
| End of foreign patent | W + `LicenceFees.TERM_MONTHS` | Same, exclusive |

★ **Open all four fields up to ten years early.** This is the earliest
work can begin. The player still needs people, time and prerequisites.
Keep `Research.teamCap`, hidden size, the field split, existing work and
the cost of a post. No automatic win ten years early. Preserve literal
years such as the Bakery's electric drive, founding knowledge, empty codes
and the unknown-code sentinel. Never add 240 to an unrecognised date.

★ **Keep prerequisites in order.** All 37 dependency links on 31 entries
already have the parent no later than the child. The same shift preserves
them all. Check that ordering and acyclicity on catalogue load and in
`ResearchCheck`. An invalid future row must not confer knowledge out of
order. If two dates coincide, release parents first that month. There is
no extra twenty years per link. PE17 (combine) has a science date of month
102 but needs PE14. With no local work it can open at 450 and arrives at
462. With PE14 completed locally at 300, PE17 can open at 300 when tested
after that completion. Keep the existing per-field snapshot of open work.
There is no second allocation of the same month's researchers.

**Where to change the rule.** Keep the catalogue and its global date cache
historical. Put the city's arrival and knowledge dates behind `Research`.
`Research.isOpen` already tests every need. `Research.month` currently
clears both piles and raises the foreign notice at W. Do both at A, before
distributing work. A wins a tie, pays no prize and never repeats a local
find. W itself must leave work intact. A local finish in [W, A) counts as
local adoption, earns the promised prize once and cancels the later notice.
Use A for the deadline in `beforeTheWorld`, lab selection, the purse quote
and `ResearchPreview`. The preview must keep its independent distribution
of sizes. Its ten-year forecast horizon is a separate number.

In the month, `Game.strikeResearchPosts` precedes hiring. After the bill,
`workTheResearch` uses the actual fill. Calendar knowledge is available
on its due month even to readers earlier in the month. A local result
changes decisions only from the research step forward. Do not replay
production, a fitting order or this month's payroll.

## What a city forgoes

**The strict comparison removes all research time.** No local finds or
piles were allowed. Zero grants alone leave faculty working. The scratch
copy ran the same LongPlaytest player on both sides, with the R1g opening,
SCH1 jobs and all audits. Only the research inputs were zeroed in both
arms. In the second arm dates moved as above, including code-based medical
timing. No setting in the game was changed. All pairs below read **current
→ delayed**. GDP is the sum of the last 12 monthly readings in billions
of 2015 US dollars, using the model at `6ed91a2b4`.

| Start, seed 0 | People at month 2,400 | Unemployment | Real GDP |
|---|---:|---:|---:|
| 1900 | 3,701,695 → 3,686,205 | 12.53% → 15.79% | 121.561 → 104.444 |
| Today's fitted start | 9,065,477 → 7,795,529 | 21.75% → 13.51% | 225.512 → 288.297 |

| Short comparison | Seed | People | Real GDP | Farm land still worked with horses |
|---|---:|---:|---:|---:|
| 1900, month 600 | 0 | 12,153 → 9,620 | 0.254 → 0.315 | 0% → 0% |
| | 1 | 30,359 → 25,936 | 0.454 → 0.926 | 0% → 4.27% |
| | 2 | 65,691 → 16,027 | 1.849 → 0.817 | 0% → 14.15% |
| Today, month 1,020 | 0 | 958,540 → 944,656 | 37.856 → 39.148 | 0% → 0% |
| | 1 | 1,775,969 → 1,760,155 | 72.315 → 74.860 | 0% → 0% |
| | 2 | 1,738,927 → 1,738,927 | 67.067 → 67.067 | 0% → 0% |

* **1900.** The first difference in measured output was month 8, long
  before the tractor. The first postponed code was PE2 at month 6.
  At month 241 the city lacked 26 codes already known abroad, the peak.
  By month 600 it had received 35 instead of 48. Over 2,400 months it
  waited a total of 27,120 months across 113 codes. Both sides eventually
  got all 113. On seed 0 the horse share first fell below 100% at
  210 → 450 and reached zero at 239 → 511. Population was lower in all
  three short pairs. Output moved both ways.
* **Two delayed short runs failed layout checks.** At month 600 seeds 1
  and 2 had too little industry close to the centre. Seed 2 also had too
  much beyond the homes. All four long runs passed. Keep these seeds and
  the original cutoffs in the builder's comparison. The [counts and
  thresholds](../queue/RW1-notes.md#what-the-layout-checks-caught) matter
  more than a three-city average.
* **Today is a legacy control.** Both clocks start in January 1900.
  New cities start unfitted. The older fitted start has its equipment,
  modern medicine, no research timeline and no local or foreign events.
  Yet applying the delay to the shared date lookup changed its population
  at 973. `Game` checks electricity templates even here. Wind (E16) is
  due at 972. Moving **only E16** reproduced all 1,020 months of seed 0's
  delayed population, unemployment, GDP and horse share. The solar tracker
  E25 also reads city knowledge. This is why the short run goes past 972.
  ★ **Exempt the fitted start**, including wind and tracking. Its player
  has no way to beat the delay. The measured right-hand values above show
  what a global change would accidentally do. Require exact parity there.

These are paired paths in a changing economy. The comparison measures the
cost in **time without access** directly. The differences in city size,
employment and output include every later choice the player and firms made.
They cannot price one tractor or promise a particular GDP gain from a grant.

## Can a small city escape the wait?

**EDU2 has shipped.** [Its founding faculty](../queue/EDU2-notes.md)
supplies 0.4 researcher in each of engineering and medicine per 1900
endowment, and room for two paid posts in each. A grant creates posts.
It does not supply qualified workers. Business and law need their own
staff. A player who builds schools can expand that capacity.

Here are total local completions over 16 research seeds, with the same
number of researchers in **each** of engineering and medicine, no labs,
and none in the other fields. Constant staffing isolates the window from
the labour market. Each cell splits **before W / at or after W**.

| Staff per field | Current | Ten years early only | Delay only | Both |
|---:|---:|---:|---:|---:|
| 0.4 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 |
| 2.4 | 1 / 0 | 1 / 0 | 1 / 4 | 1 / 6 |
| 22 | 146 / 0 | 150 / 0 | 57 / 242 | 64 / 221 |
| 100 | 489 / 0 | 520 / 0 | 465 / 216 | 498 / 192 |

At 22 per field, local tractors went from 1 to 7 cities with both changes.
Earlier starts also spread people over more open problems. With the delay
alone this group completed 299 projects, against 285 with both changes.
At 2.4, **10 of 16** still completed nothing. ★ Do not wait for EDU2 or
promise a win from the first grant. Show the projected chance and actual
staff. Keep the small-city result as a test of the value of a grant.

## Machines, fees, medicine and law

★ **No shortcut through imports.** Buying machinery abroad can supply the
goods. Operating a new process also takes local skills. Both channels
matter in the [OECD account of technology transfer](https://www.oecd.org/content/dam/oecd/en/publications/reports/2013/05/greening-global-value-chains-innovation-and-the-international-diffusion-of-technologies-and-knowledge_g17a229f/5k483jn87hnv-en.pdf#page=6)
and the [World Bank discussion of adoption capabilities](https://documents1.worldbank.org/curated/en/138681585111567659/pdf/Technology-Transfer-and-Innovation-for-Low-Carbon-Development.pdf#page=154).
Use the existing local test on orders and refits, even for imported inputs.
Allow the machine before the gift **if the city has completed the code**.
There is no free code in a shipment. The real Grain Farm tractor passed a
profitable fitting quote at 210 today. Under the delay it still returned
`NOT_KNOWN` at 449 and `PAYS` at 450.

`Equipment.knownAt` and `Recipe.knownAt` take the minimum of cached
history and a local find. Route their city overloads through the same
knowledge date as `BuildingsTemplate` and `RecipeChange`. Keep catalogue-only
lookups historical. Preserve `EquipmentFit` profitability, the contracted
`Fitout`, supplies, construction and actual fittings. [SCH1](../queue/SCH1-notes.md)
then changes diploma requirements when a machine is fitted. A Fabrication
Shop needs 9, then 43 with high-speed tools, then 62 with carbide too.
Its crew does not change on an announcement. Jobs without equipment keep
their calendar rule.

★ **Keep the world patent clock.** The existing term is also 240 months.
All 73 fee-bearing codes would already be out of patent on arrival, and
`LicenceFees.payable` currently exempts every local find. Simply moving
the date would eliminate both routes to a bill. Give the exemption to a
city that finished **before W**. A city that adapts an existing foreign
invention in [W, A) can use it and pays the usual share of positive gain
while the original term runs. Count a tie at W as adaptation. No fee for
waiting, an unused idea, a free code or a non-positive gain. Keep the
existing accrual, settlement and public/private split.

In the 22-per-field trial, 29 early and 166 later local completions carried
a fee flag. On 100 of eligible gain the current exemption charged zero
on all 195. Testing priority by date kept the 29 exempt and charged 25
on each of the 166 while in term. Seed 0 adapted rotary drilling (PE3)
at 72 after W = 13. It paid 25 on the test gain at 72 and 252, zero
at 253. This tests the rule for a quote. A live bill still needs actual
use. The no-research runs contain no such adaptations.

**Other consumers.** `Sickness` already asks if a row is known. For the
timed medical effects, let `MedicalRows` supply the signed difference
between W and the city's date. `CausesOfDeath` currently skips all
non-positive shifts. Skip only zero, and check both sides of the named
and general ramps, including L6 and `KidneyPool`'s M4. Preserve unrelated
historical trends. Apply L8 when the 1900 city's bank hears the capital
rule. Leave OP1 policy controls open from founding and keep gold dates,
literal years, offer limits and the projected status of future rows intact.

## What the player sees

Keep the existing Policy > Research page. The timeline is a record of
what has happened. Its current `monthHere` and `sourceOf` would report
even a saved local PE14 finish at 300 as **from abroad at 210**. Use the
actual local month and compare the finish with A for the source. Read
these figures from `ResearchView` everywhere.

| Situation | Visible words and figures | Detail on demand |
|---|---|---|
| Choosing work | Gasoline tractor · From abroad Jun 1937 | World 1917 · Research from Jun 1907 · missing prerequisites if any |
| Locally first | Invented here · Jun 1912 | 5 years before the world · 25 years before automatic arrival |
| Locally after W | Adopted here · Dec 1924 | 12½ years before automatic arrival · licence end if applicable |
| Waited | From abroad · Jun 1937 | World 1917 · available for fitting |

Keep the catalogue's printed precision and projection wording on the
world date. A simulation deadline can name a month even when the history
only gives a year. Use the same origin in the Inbox, chart flags, Build
and Sector. Keep the dot at the actual event. If drawing time gained, end
the line at A, clipped to the current month. Show a single local or foreign
notice. Never say a city was “−7.5 years ahead”. Keep costs and warnings
visible, with the explanation in an (i) tooltip. No new text below controls.

## What survives a save

★ **Derive A. Save no arrival date, draw or new progress counter.**
`DataSave.ResearchRecord` already keeps finds by code and month, piles,
lab work, grants, prizes, pots, posts and the month's counts. Keep those,
the saved bills, Inbox and `HistorySave` series. A loaded city must not
replay a notice or award. A scratch JSON round trip of the research record
at 209, 210, 300, 449 and 450 continued with matching piles, finds and
events for 1,646 monthly comparisons. That covers the core working state.
The builder still owes a full save, reload and next-month audit.

**An unchanged record shape does not make old saves safe.** A format-69
city at 300 can already have tractors, no local PE14 find and no pile.
Reading that city under the new rule takes the code away for 150 months.
★ Before launch bump `SAVE_FORMAT` and `OLDEST_LOADABLE_FORMAT` together
if adopting this rule now. After the launch floor is pinned, keep the
floor and ship a tested converter. Preserve prior rights with an old-city
cutoff at the saved month, granting on W for W up to that cutoff, without
fabricating local finds. That migration alone would need a persisted
distinction. Test the next save too. Keep original backups and historical
fixtures intact. RW1 changes no format.

## Proposed builder rows for Jerus's decision

These are proposals only. The first row prepares the rule without changing
play. Switch it on only with all consumers and the player information ready.

| Proposed row | What a player sees | Files | Save | Checks |
|---|---|---|---|---|
| RW2 — Research dates and work | Same play until activation. The preview can distinguish invention, adoption and waiting. | ResearchCatalog, Research, ResearchPreview, ResearchView | Derive the dates from existing codes and local months. No active rule change. | ResearchCheck, DiscoveryCheck, PrizeCheck, ResearchPreviewCheck. Exercise W−121/120, W−1/W, A−1/A, ties, needs, labs, both piles and exactly one prize or arrival. Keep today's control. |
| RW3 — Use discoveries and show their dates | Ten years early, twenty years late in the 1900 city. A local adaptation can start production under licence. Policy > Research, Build, Sector, flags and notices agree. | Game, Equipment, EquipmentFit, Fitout, Recipe, RecipeChange, BuildingsTemplate, LicenceFees, MedicalRows, Sickness, CausesOfDeath, KidneyPool, ResearchView, Inbox, ui/ResearchScreen, ui/BuildScreen, ui/SectorScreen, GameVersion and load path | Activate with the compatibility rule above. DataSave and HistorySave retain flows. Converter and cutoff only if the floor is pinned. | EquipmentCheck, FittingCheck, FitoutCheck, HistoricalRecipeCheck, LicenceFeesCheck, HistoricalLicenceCheck, PublicLicenceCheck, MedicineCheck, CausesOfDeathCheck, PolicyOpenCheck, ResearchViewCheck, InboxCheck, ReadPathCheck, SaveFileCheck, SaveCompatibilityCheck. Cause actual billed production through expiry, fitting and SCH1 job changes. Repeat both starts, the two layout failures, full money audits and the played ensemble. |
