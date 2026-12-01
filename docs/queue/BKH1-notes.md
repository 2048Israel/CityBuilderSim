# BKH1 — the bank's stance holds across its minimum

Builder: Codex (GPT-6.1-Sol) to `4ceb14a1b`; then BKH1-M (Claude), the mends after
REV-BKH1 (6 P1) on the orchestrator's calls. Branch `batch/BKH1`, with main
`db8e5f5d5` (0.9.239) merged. Brief: `docs/queue/BKH1.md`. Codex's own notes, with its
larger design and its checks, are in this file's history at `4ceb14a1b`; nothing of
that design stands here unless it is said below.

## What it is

**A capital plan.** A bank that closes a month under its minimum is on a capital
plan until it has closed `Bank.RESTORATION_MONTHS` (12) months in a row at or over
it. On the plan its stance stays `UNDER_MINIMUM`, it makes no distribution, and its
offer to the city stands. Everything else about it is read live, as main reads it.

| | under its minimum now | over it, on the plan | over it, off the plan |
|---|---|---|---|
| the stance, the words | under its minimum | "on its capital plan", a warning, n of 12 | main's |
| common dividend, buybacks | none, as main | **none** | main's |
| a due block's redemption, warrants bought back | **none** (main pays both there out of a share offering) | **none**, and no offering made | main's |
| the preferred's dividend | accrues, as main | **accrues** | main's |
| lending: the curve, keep-going, project room, branches, mortgages | main's, live | main's, live | main's, live |
| the offer's size | main's: the need between 1% and 3% of RWA | **the same rule on target − equity** | none |
| the offer | stands; declined, again after a quarter | stands; declined, again after a quarter | none (it lapsed at the release) |

Files: `Bank` (the plan, its gates, its words, its save), `Game` (the strike, the
offer), `TreasuryFund`, `Alerts`, `Inbox`, `ui/BankScreen` (words, one tone, the card
that asks for nothing), and the harnesses `BankStanceCheck` (new), `SaveFileCheck`,
`KeptCheck`, `ReadPathCheck`. `BusinessDebtManager`, `Equity`, `FundCheck` and the
dividends' place are main's whole again.

## Reality

[12 U.S.C. 1831o(e)(2)](https://uscode.house.gov/us/usc/119-118/t12/s1831o/): an
undercapitalized bank files a capital restoration plan and works to it; the owners'
guarantee of it stands until the bank "has been adequately capitalized on average
during each of 4 consecutive calendar quarters" ((e)(2)(C), and 12 CFR 324.404(h)).
While an enforcement order on its capital stands
([12 U.S.C. 1818(b)](https://www.law.cornell.edu/uscode/text/12/1818)) a bank declares
no dividend and repays no capital without its supervisor's leave. The growth limit ((e)(3)) binds an undercapitalized bank, and even
lets that one grow under an accepted plan: so the plan is not a limit on lending, and
the live curve (Jerus's 0 to 1% a month between minimum and target, 0.7.14) carries it.
The four quarters are the game's year of months. The published capital category itself
is not frozen: equity and both minimums are unsmoothed.

**Stricter than the law allows, both kept choices** (REV-BKH1's second look). The plan
and the order hold for four quarters; the prompt-corrective-action category and the
conservation buffer do not (1831o(d)(1) bars only a distribution that leaves the bank
undercapitalized; [12 CFR 324.11](https://www.ecfr.gov/current/title-12/chapter-III/subchapter-B/part-324/subpart-B/section-324.11)'s
buffer is graduated and is lifted when the ratio is back). So twelve closes is fair, and
these two are stricter:
- **The full hold**: nothing is paid at any equity, at 2.5 times the target too, where a
  supervisor could approve a payment; and the year starts again at one month's close
  under, where the law averages a quarter.
- **The blocked "Sell new shares to repay"**: 1831o(d)(1)(B) lets a regulator permit a
  redemption matched by an issue of at least as much. On the plan no such offering is made.

Kept, because the alternative is a supervisor's discretion the game has no one to hold,
and one rule read one way is what the batch is for.

## The calls

★ **The hold is one way and holds one thing.** Only `UNDER_MINIMUM` is held, by a
saved flag, over whatever `capitalStanceNow()` (main's rule, kept whole) reads between
it and the top. A fall is read at once wherever it is read, between two closes too;
`NO_BANK` and `FAILED` always read live (call 4), and a failure ends the plan
(`resolveIfFailed()`), so a resolved bank reads as its new capital is. This is the
smaller of two shapes: holding the whole enum from close to close, as Codex built, also
held a bank *over* its minimum through a press that put it under, which is what moved
AlertsCheck 937, FundCheck's window and SaveFileCheck's fixture. With the one-way hold
none of the harnesses that press equity under the minimum between closes needs its
premise moved (call 5: AlertsCheck's `BANK_MINIMUM`, FundCheck, SaveFileCheck's fund
city, BankCheck, BankRulesCheck, MortgageCheck, all as main has them, all run below).
The price: a press that puts a bank off its plan under the minimum and back leaves no
plan. Only a close starts one, which is the law's own quarterly reading.

★ **The strike is the month's last reading of the bank**: after the late losses, the
resolution, the hot money and the world's paper, straight before the audit
(`strikePayoutStance()`), because hot deposits raise the minimum without moving the
equity. `considerPreferredOffer()` moves there with it from beside the late resolution,
so the offer and the plan are one reading. It moves no money. In a month off the plan
this is the one place the branch can differ from main: an offer is posted on the
month's final books instead of on those before the hot money. The trace below looks
for exactly that.

★ **Distributions are every way capital leaves to holders**: common dividend,
preferred dividend (it accrues, cumulative), buyback, redemption (its share offering
is never asked), and the warrants' buyback too, which is capital repaid like the rest.

★ **The offer's size is main's rule, at main's two ends** (call 3). The one reading
added: over its minimum on the plan, the need is `targetEquity() - equity()`, where
main's `recapitalisationNeeded()` reads none over the minimum. Without it the offer
would be sized nothing in every month over the line, and its card, its inbox line and
its accept button would come and go with the line: point 3 of the brief. It is the same
target main's need is measured to, so the size is continuous across the line.

★ **At or over its target on the plan it asks for nothing** (finding 7): the card
stands and says so, the button reads "Nothing asked this month" and is disabled,
`acceptPreferredOffer()` returns false and the offer stays (it lapsed there on main,
where a size of nothing meant the bank was back over its minimum).

★ **Declined, it comes back after Jerus's quarter while the plan holds; accepted, it
does not ask again over its minimum.** Main's comment on an accepted offer: "the rest,
past 3% of its risk-weighted assets, is left to its own share issues". On main the bank
was asked again after a quarter only if still under its minimum; over it, the live
stance asked for nothing. The hold would have made an accepted bank ask each quarter of
its year of plan, at the 1% floor, for a need main never asked of the city: so a
bought offer asks again only when the bank is under its minimum again
(`!bought || bank.isUnderMinimum()`), after the quarter, as on main.

★ **Release counts closes at or over the minimum, not over the target.** A bank over
its minimum for a year and still under its target leaves the plan to `REBUILDING`.
A close under starts the year again.

**The save.** Three values after the bank's capital record: on the plan or not, the
adequate closes, the month last struck. A record of the old length starts from the
save's own restored books at the end of the load (`initializePayoutStance()`): on a
plan when they are under the minimum, its count at nothing; else off it. No format
bump: an old save reads as it did. An offer pending in an old save whose bank is over
its minimum ends at the first close, as it would have on main.

## The findings

1. Lending is main's: `creditStruckOn`, the desk refresh, the household ceiling refresh
   and the growth gates are gone; `BusinessDebtManager` is main's file. Section 4 and
   section 7's desk line pin it, mutations 14 and 15.
2. The dividend is at main's place (`Equity` and `payDividends()` are main's files and
   method), so `noteLateDividendPaid` and the second settles are gone, and the comment
   on abroad, "with what the owners were just paid", is true again. Section 7: in the
   month of the fall the dividend is paid, as main pays it, from the last strike.
3. The quarter and the 3% are Jerus's again. See the calls.
4. `NO_BANK` and `FAILED` are live; sections 2 and 7 (automatic and button), mutations 7, 8.
5. No premise moved, as above; every one of those harnesses is run below.
6. FundCheck is main's file: its equality on the size is main's. BankStanceCheck 5
   asserts the exact size at the least, inside the band and at the most, and, inside
   the band, that the equity after it is the target within a millionth.
7. Size 0 with the card kept, above.
8. The decline's note, the alert's title, its kind and its red (now `isUnderMinimum()`
   live, a warning over it), the inbox's lines; the abroad comment is true again.
9. Section 1 counts `capitalStanceNow()`'s changes beside the held ones on the same
   closes: old 12, held 1. The mutations and the traces are below.
10. Dropped by the orchestrator: the review corrected itself.

## Which months of the default playtest move

The paired traces, on main `db8e5f5d5` (0.9.239) and this branch merged onto it, every
one of LongPlaytest's eight per-month CSVs (`-Dplaytest.trace`) compared line by line,
2,405 months (scratch builds of both trees; the CSVs and the reports are in the
builder's `%TEMP%/bkh1-trace/`):

| run | against main | the plan |
|---|---|---|
| the default (1900), the hold switched off (`onCapitalPlan()` false, all else as built) | **every line of all eight CSVs the same, and the report but its clock** | none |
| the default (1900), as built | the same to m280; the stance alone m281-290; money from m291 | m281-298, m528-538, m1845, m1855, m1861-1863, m1866-1877 |
| today's founding, as built | the same to m339; the stance alone m340-351 and m1468-1474; money from m1475 | m340-351, m1468-1479, m1859-1861, m1863-1879, m2180, m2185-2195 |

The first row is the proof that **nothing else does outside the plan**: the moved
strike, the offer's rule, the words and the save change no digit of 2,405 months. So
everything that differs in the second is the plan.

In the second row the bank falls under at the close of m281, the playtest's player buys
the offer (the bank is at its target the same month, on its plan), it is under again
m282 to m287, over from m288, and released at m299's close. A row is the month after its press, so a month the player bought its
offer in shows over the line and held. Held over the minimum:
**m281, m288-298, m528-538, m1845, m1855, m1861-1863, m1866-1877**. The first money that
differs is **m291's**: main's bank, over its target nine months early, pays the city
the preferred's dividend ($19.6k) and the branch's accrues it. The path is another from
there (at m2400 the two cities have 6.99M people and 6.97M, and GDP 4% apart; the stances in the later spells are the moved path's). In today's founding the spell
at m340 is the brief's own case: twelve months held over the line, the stance the only
figure in the eight CSVs that differs, and main's bank, rebuilding in all twelve, pays
nothing in them either. The first money is m1475's, a dividend held; that plan is
released at m1480's close.
The branch's run of it has nine failures to main's none (six in one crash, m1793-1799,
from a book grown to 22 times its m1500 size; main's run has the same kind of boom at
m2100 and its bank survives it), which is one path in a chaotic model, to be judged by
the ensemble and not from here. Because the default
playtest moves, **the 80-run ensemble is owed**, after the second look's SHIP and the
orchestrator's word, M1 and F1 stopping a ship; the review's watch-list is its scorer's:
keep-going months, new building loans, mortgages and homes, dividends against buybacks,
equity over target, failures and their cost, offers made, accepted and size over RWA,
preferred arrears, sector defaults, the city's share of bank and fund income.

## Reading the 80 (REV-BKH1's list, for whoever reads the ensemble)

**What the two traces say.** The failures the traced runs show more of (today 9 v 0,
1900 3 v 2) are a path, not the hold acting. In today's founding the hold can withhold a
payout (the plan on, the equity over its target) only in m1475-1479 and m2189-2195, and
the first failure is m1793: the branch's bank equity over main's is 1.095 at m1480, 1.006
at m1520, 0.998 at m1580 and 0.65 at m1760, so it met the boom with less capital than
main's, not more. At the failures the equity was under target, where main too pays
nothing, buys nothing back and accrues the preferred (m1793 and m1795 one close into a
plan, m1796-1799 none in force, m1880 22 months in, m2182-2183 two). 1900 alike: withheld
m290-298 (equity +3% at m296, +1% at m320), its extra failures m1848 and m1856. Held
capital cannot add growth: the curve is unlimited at the target already, and the surplus
is returned a twelfth a month. Main's own 0.9.239 ensemble has 139 failures in 57 of 80
runs, the worst run 9; 0.9.237's had 160 in 63, the worst 12; a seed's count moved by up
to 7 across that ship (standard deviation 1.9 a run).

**Read in pairs by seed, this branch against the newest baseline:**

| figure | how it is read |
|---|---|
| bank failures, total | a finding over about **175** in the 80 (main's 139 + 2 x 17) |
| runs with a failure | a finding over about **65** of 80 |
| failures within 24 months after a withheld month | none wanted; from the traces of the worst three seeds |
| the stance | **not comparable**: `UNDER_MINIMUM` now counts the plan's months. Read instead, from traces of the worst three seeds (the ensemble's CSV holds neither), the months with equity under the minimum (today 9 v 3; 1900 53 v 6, 41 of them one real spell, m487-527) and the plan's months with equity over the target |
| preferred | arrears, blocks past the third anniversary, the city's preferred bought (today it rose to $492bn against $4bn) |
| the bank | share price; dividends against buybacks; equity over target; offers made, accepted, size over RWA |
| lending | keep-going months, new building loans, mortgages and homes; sector defaults |
| the city | its share of bank and fund income |
| **M1 and F1** | either stops a ship |

## Checks

Control and mutations (each model mutated in a scratch copy of one file, compiled over
the branch's classes, and `BankStanceCheck` (BSC), or the BKH1 section of
`SaveFileCheck` through a driver (SF), run): control green in both; **every mutation
red**. "red" is the count of failing proofs; a fixture's own premise is not counted.

| mutation | harness | red | the first proof that says so |
|---|---|---|---|
| 00 no change (the control) | BSC | 0 | none |
| 00 no change (the control) | SF | 0 | none |
| 01 no hold at all | BSC | 54 | the first close under enters at once and every straddling close stays |
| 02 released a month early | BSC | 3 | close 11 over its target keeps it |
| 03 released a month late | BSC | 6 | close 12 over its target ends the plan |
| 04 a new shortfall does not start the year again | BSC | 6 | a close under starts the year again |
| 05 a fall between closes is not read | BSC | 1 | between two closes, a bank put under its minimum reads it at once |
| 06 a month may be struck twice | BSC | 11 | ...and reads and a second strike move none of it |
| 07 a failed bank and none keep the plan | BSC | 2 | broken between two closes, a bank on its plan reads failed at once |
| 08 the resolution keeps the plan | BSC | 3 | ...and once resolved, reads as its new capital is, the plan gone with the failure |
| 09 common dividends paid on the plan | BSC | 14 | no common dividend on the plan |
| 10 shares bought back on the plan | BSC | 1 | no buyback on the plan |
| 11 preferred dividends paid on the plan | BSC | 3 | the preferred's dividend accrues on the plan, unpaid (0.0000000000000000 against 4.1666666666666670) |
| 12 blocks redeemed on the plan | BSC | 1 | no redemption on the plan, and no offering made for one |
| 13 warrants bought back on the plan | BSC | 2 | no warrant bought back on the plan |
| 14 the growth rule reads the plan | BSC | 5 | between the minimum and the target the month's growth is the curve's |
| 15 the keep-going rule reads the plan | BSC | 5 | between the minimum and the target it lends only to keep borrowers going when a bank with no plan does |
| 16 the offer is a quarter larger | BSC | 9 | 5000 short of its target it asks 10000 (12500.000000000000 against 10000.000000000000) |
| 17 no 3% ceiling | BSC | 3 | 60000 short of its target it asks 30000 (60000.000000000015 against 30000.000000000000) |
| 18 over the minimum on the plan it asks for nothing | BSC | 6 | 5000 short of its target it asks 10000 (0.0000000000000000 against 10000.000000000000) |
| 19 the offer ends with the line, not the plan | BSC | 13 | over its target on the plan: the offer stands, asks for nothing, and pressed, stays |
| 20 a declined offer never comes back | BSC | 2 | declined, 3 months on, over its minimum on the plan: it asks again |
| 21 a declined offer comes back at once | BSC | 2 | declined, 1 month on, over its minimum on the plan: it does not ask |
| 22 a bought offer asks again over the minimum | BSC | 1 | bought, past the quarter and over its minimum, it does not ask again on the plan |
| 23 a bought offer never asks again | BSC | 1 | ...and under its minimum again, it does |
| 24 accepted at nothing, the offer ends | BSC | 2 | over its target on the plan: the offer stands, asks for nothing, and pressed, stays |
| 25 the close struck before the hot money | BSC | 1 | the close is on the plan and posts its offer, over the minimum before the arrival |
| 26 the plan never struck | BSC | 25 | a late native loss is on the plan and posts its offer on that very close |
| 27 the plan in the save not read back | BSC | 11 | the record mid-plan restores every saved bit |
| 27 the plan in the save not read back | SF | 90 | cold/warm full Game load preserves every capital-record bit and the pending offer |
| 28 the count in the save not read back | BSC | 2 | the record mid-plan restores every saved bit |
| 28 the count in the save not read back | SF | 62 | cold/warm full Game load preserves every capital-record bit and the pending offer |
| 29 an old save's books not read at load | SF | 4 | ...the plan's three written at the saved month |
| 30 an old save keeps the played city's plan | BSC | 1 | an old record under its minimum starts a plan from its own equity |
| 30 an old save keeps the played city's plan | SF | 4 | ...the plan's three written at the saved month |
| 31 a new city keeps the last one's plan | BSC | 1 | a new city's bank carries none of it |
| 32 the common dividend paid at the close, after the late losses | BSC | 1 | ...after the dividend of a month that began off it, paid where main pays it |

Harnesses, on the merged tree (`19c9dc499`, main `db8e5f5d5`): exit 3
(`target/bkh1-n3.txt`), the only reds main's two (`FundCheck | a limit posts at its limit`,
`BondCheck | ...and the plan says what the book would have cleared the whole at`, both HT1-H
and both standing in `known-reds.txt`): BankStanceCheck, FundCheck, SaveFileCheck,
ReadPathCheck, PolicyPreviewCheck, AlertsCheck, BankRulesCheck, BondCheck, MortgageCheck,
InboxCheck, NewGameCheck, BankFailureCheck, YoungBankCheck and KeptCheck (whole, section 106
in it, no red of any kind). `BankCheck` passed before the merge, on `5a970e28b` (0.9.238),
and no line of it or of the bank came with PL1. The default LongPlaytest, traced, passes on
the merged tree (exit 0). `--fast` on the merged tree: exit 0, 0 firm Stale findings,
indexes regenerated.

With `-Dplaytest.founded=today` LongPlaytest ends in one red, "a building on the map moved",
from m1204 - **main's as well** (main m1204-1206, 3 times; the branch, whose path is another
after m1475, 12 times, m1204-2400), in a founding the gate does not play: not this batch's,
left for the orchestrator.

What the new harness proves, in its header's eight points; the fixture figures of
section 1 are printed month by month in its log (old 12, held 1). Section 7's native
city and section 8's late minimum use real writers (the desk's mark in
`Exchange.takeMonth`, the hot money in `CapitalFlows`), bounded on copies of one
snapshot: the only thing solved is the cash, never the plan. `KeptCheck` 106's proof
(`bankOfferViewportProof`) is Codex's and stands: four alternate closes over and under
the minimum, the card kept above a viewport it needs.

Not run here: `CentralBankCheck` (70 minutes on the laptop, and the box was on PL1's
gate and HO1's ensemble; I ended my own run of it at m600 of its own, by its process
id) and the ALL pick, both the box dry run's.

## Left out, with reason

- `docs/tree.md` has no entry for `BankStanceCheck`: it has none for `BankCheck` or
  `FundCheck` either; `docs/harnesses.md` and `docs/map/BankStanceCheck.md` carry it.
- No known-reds row: the two reds met already stand on main (`docs/notes/known-reds.txt`
  45 and 86).
- **BMV1 queued** ([brief](BMV1.md)): LongPlaytest with `-Dplaytest.founded=today` is red
  on main too, "a building on the map moved", m1204-1206. Met by the second trace; the
  gate's default founding passes, so it stops nothing here.
- Finding 10 is dropped. NGR1 (0.9.241, bundle B) is merged: a founding puts every field
  back but those that say they outlive the city, so `NewGameCheck` has no list for
  `restoring`, `adequateCapitalMonths` and `payoutStanceMonth` to be named in; it is green
  with them (17-19), `Bank.reset()` clears all three, and `BankStanceCheck` 6 asserts it.

## For the manual

A bank that closes a month under its minimum capital goes on a capital plan and stays
on it until it has closed twelve months in a row at or over the minimum. On it, it pays
no dividend, buys nothing back and repays the city nothing; the preferred's dividends
add up, owed. Its lending goes by its capital alone. Its offer to the city stands until
the plan ends: it asks to the target, from 1% to 3% of its risk-weighted assets, and
for nothing in a month it is at it. Declined, it asks again in three months while the
plan holds; bought, it does not, until the bank is under its minimum again. The edition
is written at a milestone or on Jerus's word.

## Left for Jerus

Nothing.
