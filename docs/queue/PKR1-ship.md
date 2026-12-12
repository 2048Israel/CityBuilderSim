<!-- readiness: provisional -->
## changelog
### PKR1 — a batch that leaves the simulation alone runs its pick, not the whole suite — 2026-12-12, ready, see docs/queue/PKR1-notes.md
A batch that leaves the simulation alone (screens, sound, text, scripts, packaging) now runs its picked harnesses, the maps, Stale
and the changed scripts' self-tests at its dry run and its gate, where any game class, resource or pom.xml line ran the whole suite
(Jerus, 12-11 22:10: "Yes, send it"). One that touches it (the month, money, saves, sectors, buildings.json, a ui/ class the long
playtest reads) keeps the whole suite, and in doubt it does. tools/pick.sh says which on a new "scope" line, the one place the rule
is written; the merge's Gate: line and a full gate's gate.txt say what ran and why. Registering a harness in AllChecks picks the
added harness, not ALL, and a pom.xml diff that only adds a dependency or <file> lines picks PackagingCheck, CreditsCheck and the
dependency's users. Step 0: the 6 NEW reds in such batches since 11-20 were all held by their pick; SND1 would have run 32
harnesses, NewGameCheck among them. The nightly is unchanged (rule 3 dropped on his word, 23:37); before an upload to Steam or
itch the whole suite has passed on that build. Untagged; a self-test case for every rule.
