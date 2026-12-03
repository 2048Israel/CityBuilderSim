# The central bank Money page keeps the nodes its content still needs

After LQ2, before UX22. The orchestrator assigns this main-class finding
to a new queued fix in mail 20261203-045843-435. LQ2 does not build it.

LQ2's first ALL dry run, source 8544e904d on main 621594042, reports
MoneyPagesCheck's central-bank Money month retention at **160 of 258**,
with **98 nodes made by the month**. Same-month identity and fresh-page
equality pass. The old count was not captured: these figures alone do
not establish that 98 old nodes were replaced. Distinguish legitimate
new content from unstable pool keys before choosing a repair.

Reproduce on main after LQ2 with the unchanged full MoneyPagesCheck
fixture. Capture one actual before/after node identity, logical tree
path, Kept scope/key, text and row topology, plus old/new/retained/lost/
added counts. Inspect CentralBankScreen.moneyPage, StatementView.tableOf
and their pool scopes. A prepared read-only probe is recorded in
docs/queue/LQ2-notes.md; the exact node remains unlocalized there.

Repair the main cause. Keep all nodes whose logical content survives a
month; legitimate added or removed statement rows must be represented
correctly by the judge. Retain same-month identity and equality with a
freshly drawn page. Add caused sections to MoneyPagesCheck, show the
repair red by mutation, and leave all money and save laws intact.
