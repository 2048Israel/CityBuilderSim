<!-- readiness: provisional -->
## changelog
### {next} — UX8, the figures read one way — 2026-11-30, ready, see docs/queue/UX8-notes.md
Every page now writes its money the same way. A figure in text is whole dollars under $10,000, then three significant
figures in k, M, B or T, and never past T: "$948k", "$14.2M", "$2.26T" (the sheet's "$14,155,161.0k" and "$2,261.6B"
are gone). A table takes the one unit its largest row needs, said once in its head ("in $ millions, rounded"), its
cells bare figures to one decimal, an entry under that "<0.1": a sector's statements, the bank's and the central
bank's sheets, the fund's portfolio, the debt desk and the bonds. A chart's axis reads in its largest tick's unit
("$4T", not "$4000B"). The city's sign is one sign on every page ("D$" is gone), the minus stands before it, and "US$"
or another money's mark stands only where two moneys meet; a foreign mark that is the city's own sign gives way to its
code. A factor prints at most three significant figures ("×30.7k", "×0.0004"). The price of one share, bond, unit or
building keeps its cents to $10,000 and its dollars to $1M ("$10,049"); only totals and axes scale under that. What a
city keeps is written in its own money, and Zoning's pages read in km² throughout. Formats is the model's one place
and ui/Money the interface's; the planners' sentences keep their bytes and are read at the page (Formats.read()), so
an old save's read the new way too. FormatsCheck, MoneySignCheck, MoneyWordsCheck and CurrencyCheck hold it.
