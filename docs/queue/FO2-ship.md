<!-- readiness: provisional -->
## changelog
### {next} — FO2, the opening policies — 2026-11-30, ready, see docs/queue/FO2-notes.md
Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before game start, aka pension
food assistance amd ei, subsidy. like same as in policy acreen ... click and set or just skip and done". "Found the city" founds it as before
and shows the opening policies before the map: Pensions, Out of work, Food and Subsidies, the Policy tab's own cards over the same staged set
(`ui/OpeningPolicies`, drawn through `Kept`), nothing on the city until "Start the city" or Enter puts them on by the cards' own setters; "Skip"
or Esc is a founding nobody touched, with no line in the decision log. A city started with promises pays its first pensions in the first month
and collects contributions in the second, saves before the first press and plays on to the bit, and nothing of the last city is in the dials.
Nothing new is saved; the test players never see it; "Found with defaults" has been gone since 0.7.21. `OpeningPoliciesCheck` (the real window,
nine mutants red) and four promise cases in `SaveFileCheck` prove it. Main's pictures do not move but for the popup's five; the trace is main's.
## queued
| EIF1 | P3: before a city's first month the EI card reads "up to the insured maximum of $0 a month" and the pension card's figures stand against last month's payroll of $0, the Policy tab's words since OP1 and now the first a player sees, on the opening policies (FO2) | docs/queue/FO2-notes.md |
