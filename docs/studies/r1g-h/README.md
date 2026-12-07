# R1g-H: the 1900 home once mortgages exist, bought or rented (2026-12-07)

Jerus, 2026-11-20: "perhaps try once people mortgages exist? idk". The measure, its record and its answer are
`docs/queue/R1g-H-notes.md`; the cause it found is queued as VB1 (`docs/queue/VB1.md`).

**The answer.** A Canadian city of 1901-1931 owned about .30 to .49 of its homes, mostly outright, on loans of about half
the price for about five years, interest only. The playtest's 1900 city owns .004-.131 by window: its working households
run past their take-home (food .5-.95 of it from about 1905 to 1960, against 42.5% of a 1901 budget), so the buyers' cash
test fails at any price, and a home costs more to keep than to rent. The mortgage's terms do not move it (the loosest the
dials allow add a fifth to the share; the record's halve it). Nothing in the model changed.

**The probe.** `R1gHProbe.java` runs the playtest itself (`LongPlaytest.main`) and reads the city after every month through
`LongPlaytest.passiveObserver`, writing nothing to it:

    javac -cp "target/classes;$(cat target/classpath.txt)" -d target/r1gh docs/studies/r1g-h/R1gHProbe.java
    java -cp "target/r1gh;target/classes;$(cat target/classpath.txt)" -Dr1gh.out=target/r1gh-1900.csv ham.citybuildersim.R1gHProbe

with `-Dplaytest.founded=today` for today's city, `-Dplaytest.months=N` for a shorter run, `-Dr1gh.tests=12,60,...` for
the buyers' tests, the stages and the classes at those months (`-Dr1gh.testsOut`), and
`-Dr1gh.rules=minDown,months,stress,gds,tds` to set the city's credit rules before its first month. In a worktree the JVM
needs the data files named (`JDK_JAVA_OPTIONS`, `docs/contract.md` 3).
