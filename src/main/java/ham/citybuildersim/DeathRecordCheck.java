package ham.citybuildersim;

/**
 * The running totals of the dead, by age and for the orphans and the unhoused.
 *
 * Jerus, 2026-09-11: "in history/graphs track how many of each category have
 * died cumulative over time" - by age band, and the orphans and the unhoused;
 * graphs only. The months are recorded, the totals derived. Every claim sets
 * its own cause.
 */
public class DeathRecordCheck {

    static int fails = 0;

    static void check(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) fails++;
        System.out.printf("%-80s %12.4f  expected %12.4f  %s%n", label, actual, expected, ok ? "OK" : "FAIL");
    }

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-80s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void quietly(Runnable work) {
        java.io.PrintStream out = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { work.run(); } finally { System.setOut(out); }
    }

    /** Section 3's city: a founding with its houses, shops, mill and works stood free, 48 months played; a second one is its twin (same months, same path). */
    static Game town(java.nio.file.Path root, String data, String legacy) {
        return town(root, data, legacy, 48);
    }

    /** The same founding at a named month, keeping the buildings and the layoff unchanged (LD3). */
    static Game town(java.nio.file.Path root, String data, String legacy, int month) {
        Game g = new Game(new GameFiles(root.resolve(data), root.resolve(legacy)));
        quietly(() -> {
            g.run();
            BuildingManager b = g.getBuildingManager();
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 100_000_000L);
            b.addStack(b.getTemplateByName("House"), 600, true);
            b.addStack(b.getTemplateByName("Convenience Store"), 14, true);
            b.addStack(b.getTemplateByName("Industrial Bakery"), 6, true);
            b.addStack(b.getTemplateByName("Coal Power Plant"), 1, true);
            b.addStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
            g.simulateMonths(month);
        });
        return g;
    }

    static double last(HistorySave h, String key) {
        java.util.List<? extends Number> s = h.seriesByName().get(key);
        return s == null || s.isEmpty() ? Double.NaN : s.get(s.size() - 1).doubleValue();
    }

    /** The out of work, housed and not. Main read them as the adults at home, outside the families; since HF1 the housed are at a family's table, so a wave is the pool's. */
    static double outOfWork(Game g) { return g.getUnemployment().getPool(); }

    /** LD3 measures the twins in the same month, across the whole two-year layoff window. */
    static void layoffsBesideTwin(java.nio.file.Path root) {
        System.out.println("--- the layoff beside its twin, each month of two years ---");
        // Month 60 keeps the original wave and one-orphan allowance. Month 48's rehire
        // spike stays under its original hard law in section 3, owned by OX1.
        Game closed = town(root, "layoff-data", "layoff-no-legacy", 60);
        Game open = town(root, "layoff-open-data", "layoff-open-no-legacy", 60);
        double orphansBefore = closed.getFamilies().getOrphansTotal();
        double atHomeBefore = outOfWork(closed);
        /*
         * CU2: THE WAVE AGAINST THE TWIN, as the orphans are. The out of work at home is read over the open twin's in the same month, not over
         * the closed town's own count at the closing: on the chained world prices this town stands 351 out of work at month 60, and the twin's
         * count moves as far as the closed one's in the months after (420 against 221 in the first, 143 against 209 in the second), so the
         * town's own count at the closing says nothing of what the closing did. The twin is the same city to the month with the mill standing.
         *
         * DRC1 (2026-12-02): THE BROKE TAKE THEIR CHILDREN. Those whose EI has run out and who cannot pay their rent lose their homes, and a
         * quarter of them leave the city; HO1's towns evicted 174 at month 72 and the adults went alone (10.7 orphans at once), so HO1 gave both
         * towns' out of work a year's pay and asserted nobody was evicted. Since DRC1 the leavers take their household's children with them
         * (Unemployment.takeEvicted() into PopulationCohorts.leave(), FamilyModel.childrenOfAlone()), so the fixture gives the year's pay up
         * and reads both towns as they stand, evictions and all; section 3b causes the evictions and holds the leavers to their children.
         *
         * HO1: ONE ORPHAN WHILE THE WAVE LASTS. The closing's wave is over in the month, after its widest, the closed town has no more out of work
         * than its twin: from there the pair differ by what each town hires (the slump ended in both in month 19, and the closed town went on
         * taking its people back, 222 out of work to 128 in the last five months, as the twin laid off, 236 to 300), and their orphans by the
         * residue the builder leaves of the month's newcomers (1.6 against .1; OX2's notes read the same steady 1.84 at start 72 with nobody out
         * of work at all, and call it the builder's; ORB1, 2026-12-02, places the pool's children while its adults last, so one orphan holds
         * after the wave as in it). A child's parents finding work orphans nobody, and none is lost there: in every month of
         * the two years, in both towns, each child back is placed with the adults who came back, and each who arrived with theirs, to 1e-9.
         * Section 4 holds the year after a wave to one orphan, where nothing but the wave can part the twins.
         */
        double[] evicted = { 0 }, unplaced = { 0, 0 }, came = { 0, 0 };
        double[] excessOut = new double[24], excessOrphans = new double[24];
        double[] peakExcess = { 0 }, peakAtHome = { atHomeBefore }, childrenAtPeak = { 0 }, oldRuleOrphans = { 0 }, mostAdded = { 0 };
        StringBuilder trace = new StringBuilder("   orphans by month, the closed town / its open twin (out of work at home, closed / open)"
                + " [children back with their adults / placed with them, closed; open]:");
        quietly(() -> {
            BuildingsTemplate mill = closed.getBuildingManager().getTemplateByName("Industrial Bakery");
            closed.getBuildingManager().retire(mill, closed.getBuildingManager().getQuantity(mill.getId()));
            for (int m = 0; m < 24; m++) {
                closed.simulateMonths(1);
                open.simulateMonths(1);
                evicted[0] += closed.getUnemployment().getNewlyUnhoused() + open.getUnemployment().getNewlyUnhoused();
                FamilyModel families = closed.getFamilies();
                excessOut[m] = outOfWork(closed) - outOfWork(open);
                excessOrphans[m] = families.getOrphansTotal() - open.getFamilies().getOrphansTotal();
                for (FamilyModel f : new FamilyModel[] { families, open.getFamilies() }) {
                    came[0] += f.getLastBackChildren();
                    came[1] += f.getLastArrivedChildren();
                    unplaced[0] = Math.max(unplaced[0], Math.abs(f.getLastBackChildren() - f.getLastBackChildrenHome()));
                    unplaced[1] = Math.max(unplaced[1], Math.abs(f.getLastArrivedChildren() - f.getLastArrivedChildrenHome()));
                }
                trace.append(String.format(" %.1f/%.1f(%.0f/%.0f)", families.getOrphansTotal(), open.getFamilies().getOrphansTotal(),
                        outOfWork(closed), outOfWork(open)));
                FamilyModel twin = open.getFamilies();
                if (families.getLastBackChildren() > 0 || twin.getLastBackChildren() > 0)
                    trace.append(String.format("[%.2f/%.2f; %.2f/%.2f]", families.getLastBackChildren(), families.getLastBackChildrenHome(),
                            twin.getLastBackChildren(), twin.getLastBackChildrenHome()));
                double excess = excessOut[m];
                if (excess > peakExcess[0]) {
                    peakExcess[0] = excess;
                    peakAtHome[0] = outOfWork(closed);
                    childrenAtPeak[0] = families.getOutsideDependantsTotal();
                    oldRuleOrphans[0] = excess * families.dependantsPerOutsideHousehold();
                }
            }
        });
        int widest = 0;
        for (int m = 0; m < 24; m++) if (excessOut[m] > excessOut[widest]) widest = m;
        int over = widest;
        while (over < 24 && excessOut[over] > 0) over++;
        double afterIt = 0;
        for (int m = 0; m < 24; m++) if (m <= over) mostAdded[0] = Math.max(mostAdded[0], excessOrphans[m]); else afterIt = Math.max(afterIt, excessOrphans[m]);
        System.out.printf("   out of work %.0f at the closing, %.0f at the widest over the twin (%.0f more than it), children with them %.3f, old rule %.3f against %.3f orphans;"
                        + " the wave widest in month %d and over %s; greatest same-month excess %.3f in it, %.3f after it; %.1f children back, %.1f arrived; %.1f evicted%n",
                atHomeBefore, peakAtHome[0], peakExcess[0], childrenAtPeak[0], oldRuleOrphans[0], orphansBefore, widest + 1,
                over < 24 ? "in month " + (over + 1) : "in none of the 24 months", mostAdded[0], afterIt, came[0], came[1], evicted[0]);
        System.out.println(trace);
        assertTrue("fixture: the paired city's closing put adults out of work: more out of work than its twin in the same month", peakExcess[0] > 0);
        assertTrue("...and the old rule would have at least doubled its orphans", oldRuleOrphans[0] > orphansBefore);
        assertTrue("the children of the out of work outside the families went with them", childrenAtPeak[0] > 0);
        /*
         * HF1 (REV-HF1 P1, 2026-12-03): THE WAVE NEED NOT END IN TWO YEARS. Once the out of work at a family's table bid for a home on their
         * EI and not on a wage nobody paid them, a layoff lowers what the town's families can pay, and the trace moved: at month 60 this town
         * stands 130 out of work (362 on the old bid), its widest is 330 over the twin in month 7, and the closed town then carries a few
         * more than its twin to the end of the two years (152 against 146), its mill gone for good. A fixture asked for a month after the
         * widest with no more out of work than the twin, so that the months after the wave were read. A region that loses jobs for good
         * comes back to its unemployment over years, not months (Blanchard and Katz, "Regional Evolutions", Brookings Papers 1992:1), so
         * the wave's end is printed and not asked for; the bound is the same in it and after it, so every month of the two years is held
         * to one orphan whichever side of the wave's end it falls.
         */
        System.out.println(over < 24 ? "   the wave is over in month " + (over + 1)
                : "   the wave is not over within the two years: every month of them is in it");
        assertTrue("the layoff adds at most one orphan against its twin in every month of its wave, the one it is over in with them", mostAdded[0] <= 1);
        assertTrue("...and after it, when it ends within the two years, the pair is held to one orphan in every month, the builder leaving no"
                + " newcomer's child over (ORB1; " + String.format("%.3f", afterIt) + " here)", afterIt <= 1);
        // Since HF1 the housed out of work never leave the table, so in this pair nobody need come back to it: OX1's law for those who do is
        // section 4's, on its bare model, which causes the wave.
        assertTrue("fixture: children arrived with their adults", came[1] > 0);
        check("in every month of the two years, in both towns, each child back is placed with the adults who came back", unplaced[0], 0, 1e-9);
        check("...and each child who arrived with the adults who came", unplaced[1], 0, 1e-9);
    }

    /*
     * 3b. THE BROKE TAKE THEIR CHILDREN (DRC1, 2026-12-02). Unemployment.takeEvicted() moved the quarter of the evicted who leave the city
     * into PopulationCohorts.leave() as adults alone, so an eviction made orphans whatever the family match did: HO1's town evicted 174 at
     * month 72 and made 10.7 orphans at once. Since DRC1 the leavers take the children of the households they were (FamilyModel
     * .childrenOfAlone(): only the out of work who live alone can be evicted, HF1). The fixture causes the evictions: the founding town at
     * month 24, when people in it are past EI, its households past EI left nothing saved before each of six months, against its twin,
     * which keeps its own and evicts as it does. The law: in every month the children who left are the children of the leavers'
     * households, band by band, to 1e-9; the adults who left are the evicted who left; and the town carries no more orphans than its twin
     * by more than the pair's one (section 3).
     */
    static void brokeTakeTheirChildren(java.nio.file.Path root) {
        System.out.println("\n--- 3b. the broke leave the city with their children (DRC1) ---");
        Game broke = town(root, "broke-data", "broke-no-legacy", 24);
        Game twin = town(root, "broke-twin-data", "broke-twin-no-legacy", 24);
        AgeBand[] kids = { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN };
        double left = 0, twinLeft = 0, childrenLeft = 0, worstChildren = 0, worstAdults = 0, worstOrphans = 0;
        StringBuilder trace = new StringBuilder("   by month, adults who left broke (the twin's) / the children with them / orphans, the town and its twin:");
        for (int m = 0; m < 6; m++) {
            FamilyModel f = broke.getFamilies();
            double alone = f.getAloneOutOfWork();
            double[] theirs = new double[AgeBand.values().length];
            for (AgeBand b : kids) theirs[b.ordinal()] = f.getAloneDependants(b);
            broke.getHouseholdBalance().unemployed(UnemployedHousehold.Status.OFF_EI).savings = 0;
            quietly(() -> { broke.simulateMonths(1); twin.simulateMonths(1); });
            double gone = broke.getUnemployment().getLeftWhenBroke(), share = alone > 0 ? Math.min(1, gone / alone) : 0, with = 0;
            for (AgeBand b : kids) {
                worstChildren = Math.max(worstChildren, Math.abs(broke.getCohorts().getLeft(b) - theirs[b.ordinal()] * share));
                with += broke.getCohorts().getLeft(b);
            }
            worstAdults = Math.max(worstAdults, Math.abs(broke.getCohorts().getLeft(AgeBand.ADULT) - gone));
            worstOrphans = Math.max(worstOrphans, broke.getFamilies().getOrphansTotal() - twin.getFamilies().getOrphansTotal());
            left += gone;
            twinLeft += twin.getUnemployment().getLeftWhenBroke();
            childrenLeft += with;
            trace.append(String.format(" %.2f (%.2f) / %.3f / %.3f, %.3f;", gone, twin.getUnemployment().getLeftWhenBroke(), with,
                    broke.getFamilies().getOrphansTotal(), twin.getFamilies().getOrphansTotal()));
        }
        System.out.println(trace);
        assertTrue("fixture: with nothing saved, households past EI lost their homes and left the city ("
                + String.format("%.2f adults; the twin's %.2f", left, twinLeft) + ")", left > 0);
        assertTrue("...and some of them had children", childrenLeft > 0);
        check("in every month the children who left are the children of the leavers' households, band by band", worstChildren, 0, 1e-9);
        check("...and the adults who left are the evicted who left", worstAdults, 0, 1e-9);
        assertTrue("the evictions orphan nobody: no more orphans than the twin by more than the pair's one, in every month ("
                + String.format("%.3f", worstOrphans) + " at most)", worstOrphans <= 1);
    }

    /*
     * 3c. THE NEWCOMERS' CHILDREN ARE PLACED WHILE THEIR ADULTS LAST (ORB1, 2026-12-02). With the memory on, the builder kept last month's
     * households and built the rest out of the people left over, each shape taking half of what it could, and what it left of their
     * children stood in the orphans: section 3's pair parted by 1.6 after the wave, and OX2 read a steady 1.84 with nobody out of work, a
     * town that hires carrying more of them than its twin for the months it does. Since ORB1 the people left over place their children
     * first, in whole households of the month's own shapes while their adults last (FamilyModel.placePool()). A bare model with the
     * memory on, as Game has it, so nothing but the newcomers can part the twins: a town of adults that families arrive in, a fiftieth
     * of a city of 800 babies, 900 children, 650 teens and 6,000 adults a month and the jobs with them, against its twin, which none
     * arrive in. On main the newcomers left 6.0 orphans in the first month and 11.4 by the 23rd, the twin none. The law: in every month
     * every child left over is placed, to 1e-9, and the town carries no orphan its twin does not.
     */
    static void childrenLeftOverPlaced() {
        System.out.println("\n--- 3c. the newcomers' children are placed while their adults last (ORB1) ---");
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.UNSKILLED.ordinal()] = 600;
        jobs[PayTier.SKILLED.ordinal()] = 300;
        jobs[PayTier.values().length - 1] = 100;
        double adults = 6000, seniors = 1700, share = .02;
        PopulationCohorts still = new PopulationCohorts();
        still.restore(new double[] {0, 0, 0, adults, seniors, 0, 0, 0});
        FamilyModel grows = new FamilyModel(), stays = new FamilyModel();
        grows.rememberHouseholds(true);
        stays.rememberHouseholds(true);
        double worstUnplaced = 0, mostOver = 0, leftOver = 0, arrived = 0;
        StringBuilder trace = new StringBuilder("   orphans by month, the town families arrive in / its twin [children left over, placed]:");
        for (int m = 0; m < 24; m++) {
            double f = share * m;
            PopulationCohorts grown = new PopulationCohorts();
            grown.restore(new double[] {800 * f, 900 * f, 650 * f, adults * (1 + f), seniors, 0, 0, 0});
            double[] hired = jobs.clone();
            for (int t = 0; t < hired.length; t++) hired[t] *= 1 + f;
            grows.rebuild(grown, hired);
            stays.rebuild(still, jobs);
            arrived = (800 + 900 + 650) * f;
            if (m == 0) continue;
            worstUnplaced = Math.max(worstUnplaced, Math.abs(grows.getLastPoolChildren() - grows.getLastPoolChildrenHome()));
            mostOver = Math.max(mostOver, grows.getOrphansTotal() - stays.getOrphansTotal());
            leftOver += grows.getLastPoolChildren();
            if (m % 4 == 1) trace.append(String.format(" %d: %.3f/%.3f[%.1f, %.1f]", m, grows.getOrphansTotal(), stays.getOrphansTotal(),
                    grows.getLastPoolChildren(), grows.getLastPoolChildrenHome()));
        }
        System.out.println(trace);
        assertTrue("fixture: " + String.format("%,.0f", arrived) + " children arrived, and the builder had children left over to place every month",
                arrived > 0 && leftOver > 0);
        check("in every month every child left over is placed while the adults last", worstUnplaced, 0, 1e-9);
        check("...and the town families arrive in carries no orphan its twin does not", Math.max(0, mostOver), 0, 1e-9);
    }

    /*
     * 4. A WAVE OF THE OUT OF WORK THAT ENDS AT ONCE (OX1, 2026-11-17). The played town of section 3 took its 319 out of work back in one
     * month and its orphans peaked at 27.7 against its open twin's 21.5: the children who had gone out with their parents came back to the
     * builder together, its half a shape left part of them over, and the households' memory, which already held every adult, kept them
     * waiting for months. A bare model with the memory on, as Game has it, on one pyramid that never moves, so nothing but the wave can
     * part the twins: a fifth of the adults out of work for six months, then all of them back in one month, against a twin that never laid
     * anybody off. The allowance is section 3's, one orphan.
     */
    static void waveEndsAtOnce() {
        System.out.println("\n--- a wave of the out of work that ends at once: the children go home with their parents ---");
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.UNSKILLED.ordinal()] = 600;
        jobs[PayTier.SKILLED.ordinal()] = 300;
        jobs[PayTier.values().length - 1] = 100;
        double babies = 800, children = 900, teens = 650, adults = 6000;
        PopulationCohorts city = new PopulationCohorts();
        city.restore(new double[] {babies, children, teens, adults, 1700, 0, 0, 0});
        double outOfWork = adults / 5;
        FamilyModel closed = new FamilyModel(), open = new FamilyModel();
        closed.rememberHouseholds(true);
        open.rememberHouseholds(true);
        for (int m = 0; m < 36; m++) {
            closed.rebuild(city, jobs, 0, 0);
            open.rebuild(city, jobs, 0, 0);
        }
        double before = closed.getOrphansTotal();
        double mostDuring = 0, mostAfter = 0, atTheEnd = 0, backAdults = 0, backChildren = 0, backHome = 0;
        boolean nobodyOutAfter = false;
        for (int m = 0; m < 6; m++) {
            closed.rebuild(city, jobs, 0, outOfWork);
            open.rebuild(city, jobs, 0, 0);
            mostDuring = Math.max(mostDuring, closed.getOrphansTotal() - open.getOrphansTotal());
        }
        double childrenOut = closed.getOutsideDependantsTotal();
        check("fixture: a fifth of the adults went out of work, and their children with them at the city's own rate",
                childrenOut, (babies + children + teens) * outOfWork / adults, 1e-9);
        StringBuilder trace = new StringBuilder("   orphans by month after the wave ends, the laid-off model / its twin:");
        for (int m = 0; m < 12; m++) {
            closed.rebuild(city, jobs, 0, 0);
            open.rebuild(city, jobs, 0, 0);
            double excess = closed.getOrphansTotal() - open.getOrphansTotal();
            if (m == 0) {
                nobodyOutAfter = closed.getAtHomeAdults() == 0 && closed.getOutsideDependantsTotal() == 0;
                atTheEnd = excess;
                backAdults = closed.getLastBackAdults();
                backChildren = closed.getLastBackChildren();
                backHome = closed.getLastBackChildrenHome();
            }
            mostAfter = Math.max(mostAfter, excess);
            trace.append(String.format(" %.2f/%.2f", closed.getOrphansTotal(), open.getOrphansTotal()));
        }
        System.out.printf("   orphans %.2f before the wave; %.2f children went out with %.0f adults; over the twin %.3f at most during it, %.3f the month it ended, %.3f at most in the year after%n",
                before, childrenOut, outOfWork, mostDuring, atTheEnd, mostAfter);
        System.out.println(trace);
        assertTrue("fixture: the wave ended at once: the month after, the model has nobody out of work at home and no child out with them",
                nobodyOutAfter);
        check("the month it ends, every adult who was out of work is back in the families", backAdults, outOfWork, 1e-9);
        check("...and every child who went out with them came back with them", backChildren, childrenOut, 1e-9);
        check("...and is placed in a household with them", backHome, backChildren, 1e-9);
        assertTrue("the wave adds at most one orphan against its twin in any month of it", mostDuring <= 1);
        assertTrue("the month it ends adds at most one orphan against the twin: the children went home with their parents", atTheEnd <= 1);
        assertTrue("...and so does every month of the year after it", mostAfter <= 1);
    }

    /*
     * 4b. THE AT-HOME COUNT FALLS WITH NOBODY COMING HOME (REV-OX1-1, 2026-11-17). Section 4's wave, but it ends without a job: its out
     * of work go to prison (away, still in the pyramid), or leave the city with the children who were out with them. The adults at home
     * fall by the whole wave, as they do when it ends in work, and the families do not grow by one adult; nobody may be brought home, or
     * the pool's children are placed with the pool's adults as if they were the ones who came back.
     */
    static void nobodyComesHome() {
        System.out.println("\n--- the adults at home fall and nobody comes home: prison, and the jobless leaving ---");
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.UNSKILLED.ordinal()] = 600;
        jobs[PayTier.SKILLED.ordinal()] = 300;
        jobs[PayTier.values().length - 1] = 100;
        double babies = 800, children = 900, teens = 650, adults = 6000;
        double outOfWork = adults / 5, rate = outOfWork / adults;
        PopulationCohorts city = new PopulationCohorts();
        city.restore(new double[] {babies, children, teens, adults, 1700, 0, 0, 0});
        // the jobless gone, and the children who were out with them
        PopulationCohorts left = new PopulationCohorts();
        left.restore(new double[] {babies * (1 - rate), children * (1 - rate), teens * (1 - rate), adults - outOfWork, 1700, 0, 0, 0});
        FamilyModel jailed = new FamilyModel(), gone = new FamilyModel();
        jailed.rememberHouseholds(true);
        gone.rememberHouseholds(true);
        for (int m = 0; m < 36; m++) {
            jailed.rebuild(city, jobs, 0, 0);
            gone.rebuild(city, jobs, 0, 0);
        }
        for (int m = 0; m < 6; m++) {
            jailed.rebuild(city, jobs, 0, outOfWork);
            gone.rebuild(city, jobs, 0, outOfWork);
        }
        double hadJailed = jailed.getAtHomeAdults(), hadGone = gone.getAtHomeAdults();
        jailed.rebuild(city, jobs, outOfWork, 0);
        gone.rebuild(left, jobs, 0, 0);
        System.out.printf("   adults at home %.0f then %.0f (prison), %.0f then %.0f (leaving); brought home %.6f adults with %.6f children (prison), %.6f with %.6f (leaving)%n",
                hadJailed, jailed.getAtHomeAdults(), hadGone, gone.getAtHomeAdults(), jailed.getLastBackAdults(), jailed.getLastBackChildren(),
                gone.getLastBackAdults(), gone.getLastBackChildren());
        check("fixture: the wave went to prison, and the adults at home fell by all of it", hadJailed - jailed.getAtHomeAdults(), outOfWork, 1e-9);
        check("...and the wave that left the city took the adults at home down by all of it", hadGone - gone.getAtHomeAdults(), outOfWork, 1e-9);
        assertTrue("nobody is brought home when the out of work go to prison", jailed.getLastBackAdults() <= 1e-6 && jailed.getLastBackChildren() <= 1e-6);
        assertTrue("...nor when they leave the city", gone.getLastBackAdults() <= 1e-6 && gone.getLastBackChildren() <= 1e-6);
    }

    /** Sections 5 and 6's city: section 4's pyramid and jobs, with the memory on, settled for SETTLE months. */
    static FamilyModel settled(PopulationCohorts city, double[] jobs, double ownerAdults) {
        FamilyModel f = new FamilyModel();
        f.rememberHouseholds(true);
        for (int m = 0; m < SETTLE; m++) f.rebuild(city, jobs, 0, 0, ownerAdults);
        return f;
    }

    /** The months sections 5 and 6 settle their bare models for: section 4's 36 leave the orphan section still falling (54 to 4 in the next 50). */
    static final int SETTLE = 120;

    static double[] sectionFourJobs() {
        double[] jobs = new double[PayTier.values().length];
        jobs[PayTier.UNSKILLED.ordinal()] = 600;
        jobs[PayTier.SKILLED.ordinal()] = 300;
        jobs[PayTier.values().length - 1] = 100;
        return jobs;
    }

    static PopulationCohorts sectionFourCity() {
        PopulationCohorts city = new PopulationCohorts();
        city.restore(new double[] {800, 900, 650, 6000, 1700, 0, 0, 0});
        return city;
    }

    /** How far the households of adults alone kept from every adult the families left them, up to what they need, the adults who took in the children left over aside (ORB1). */
    static double aloneKeptShort(FamilyModel f) {
        return Math.abs(f.getLastAloneAdultsKept() + f.getLastAloneAdultsTakingIn()
                - Math.min(f.getLastAloneAdultsNeeded(), f.getLastAloneAdultsLeft()));
    }

    /**
     * Every person of the pyramid's working and younger bands is somewhere: in a household of the families, in the orphan section, with an
     * adult outside the families, or (an adult) outside them or unhoused. Returns the largest gap over the bands, which is zero.
     */
    static double peopleGap(FamilyModel f, PopulationCohorts city) {
        double gap = 0;
        for (AgeBand band : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN, AgeBand.ADULT }) {
            double placed = 0;
            for (FamilyStructure s : FamilyStructure.values()) placed += f.totalOf(s) * s.membersOf(band);
            double elsewhere = band == AgeBand.ADULT ? f.getUnhousedAdults() + f.getOutsideAdults()
                    : f.getOrphans(band) + f.getOutsideDependants(band);
            gap = Math.max(gap, Math.abs(placed + elsewhere - city.get(band)));
        }
        return gap;
    }

    /*
     * 5. THE ARRIVALS' CHILDREN COME WITH THEIR ADULTS (OX2, 2026-11-29). The city's newcomers arrive in its own proportions, and their
     * children went to the builder as loose children, where the half a shape left part of them over: DeathRecordCheck's twin towns parted
     * by it (section 3's month line, re-filed by OX1), the closed town's arrivals rising two months before its twin's. A bare model with the
     * memory on, settled, takes a wave of arrivals, 2% of the city a month for six months, against a twin that takes none; then the same
     * arrivals in a month a fifth of the adults are laid off, against the same layoff without them, where the kept households are short of
     * adults and would take every one the arrivals came with. On 0.9.224's model the wave read 10.66 orphans over the twin (OX2's notes).
     */
    static void arrivalsComeAsFamilies() {
        System.out.println("\n--- a wave of arrivals: the children come with their adults ---");
        double[] jobs = sectionFourJobs();
        PopulationCohorts grows = sectionFourCity(), still = sectionFourCity();
        FamilyModel arriving = settled(grows, jobs, 0), twin = settled(still, jobs, 0);
        double before = twin.getOrphansTotal(), childrenBefore = grows.get(AgeBand.BABY) + grows.get(AgeBand.CHILD) + grows.get(AgeBand.TEEN);
        double mostDuring = -Double.MAX_VALUE, mostAfter = -Double.MAX_VALUE, worstArrived = 0, worstHome = 0, arrivedChildren = 0, gap = 0;
        StringBuilder trace = new StringBuilder("   orphans by month, the arriving model / its twin (children arrived, placed with them):");
        for (int m = 0; m < 18; m++) {
            boolean wave = m < 6;
            grows.migrate(wave ? .02 * grows.total() : 0);
            arriving.rebuild(grows, jobs, 0, 0);
            twin.rebuild(still, jobs, 0, 0);
            double excess = arriving.getOrphansTotal() - twin.getOrphansTotal();
            if (wave) {
                mostDuring = Math.max(mostDuring, excess);
                // The model's rule read back: the families' people at the month's net arrivals' share of the city, nobody being at home.
                double share = grows.getLastMigration() / grows.total();
                double children = grows.get(AgeBand.BABY) + grows.get(AgeBand.CHILD) + grows.get(AgeBand.TEEN);
                worstArrived = Math.max(worstArrived, Math.abs(arriving.getLastArrivedChildren() - children * share)
                        + Math.abs(arriving.getLastArrivedAdults() - grows.get(AgeBand.ADULT) * share));
                worstHome = Math.max(worstHome, arriving.getLastArrivedChildren() - arriving.getLastArrivedChildrenHome());
                arrivedChildren += arriving.getLastArrivedChildren();
            } else {
                mostAfter = Math.max(mostAfter, excess);
            }
            gap = Math.max(gap, Math.max(peopleGap(arriving, grows), peopleGap(twin, still)));
            trace.append(String.format(" %.2f/%.2f", arriving.getOrphansTotal(), twin.getOrphansTotal()));
            if (wave) trace.append(String.format("(%.2f, %.2f)", arriving.getLastArrivedChildren(), arriving.getLastArrivedChildrenHome()));
        }
        double childrenAfter = grows.get(AgeBand.BABY) + grows.get(AgeBand.CHILD) + grows.get(AgeBand.TEEN);
        System.out.printf("   orphans %.2f before the wave; %.2f children arrived; over the twin %.3f at most during it, %.3f at most in the year after%n",
                before, arrivedChildren, mostDuring, mostAfter);
        System.out.println(trace);
        assertTrue("fixture: the wave brought children: the arriving city has more of them", childrenAfter > childrenBefore);
        check("each month of it, the arrivals are the families' people at the month's share of the city", worstArrived, 0, 1e-9);
        check("...and every child who arrived is placed in a household with the adults who came", worstHome, 0, 1e-9);
        assertTrue("the arrivals add at most one orphan against the twin in any month of the wave", mostDuring <= 1);
        assertTrue("...and in any month of the year after it", mostAfter <= 1);
        check("every person is in a household, the orphan section or outside the families, each month", gap, 0, 1e-6);

        /*
         * ...AND IN A MONTH THE KEPT HOUSEHOLDS ARE SHORT OF ADULTS (REV-OX2): the newcomers are placed before them, whole; the
         * households of adults alone keep every adult the families with children left them, up to what they need, none let go so
         * that another household can form; and every band is still somewhere. Both months' kept households use every adult, so the
         * children still waiting are the orphans, and the arrivals' month has more of them: +1.14, AN UNEXPLAINED RESIDUAL OF THE MODEL.
         * That it is positive, and under the children who came, are PINS on this fixture, so a change to it is seen: no demographic law,
         * and no proof of a cause (no source gives one; OX2's notes, "Reality").
         */
        PopulationCohorts arrive = sectionFourCity(), stay = sectionFourCity();
        FamilyModel laidOff = settled(arrive, jobs, 0), alone = settled(stay, jobs, 0);
        double outOfWork = arrive.get(AgeBand.ADULT) / 5;
        arrive.migrate(.02 * arrive.total());
        laidOff.rebuild(arrive, jobs, 0, outOfWork);
        alone.rebuild(stay, jobs, 0, outOfWork);
        double excess = laidOff.getOrphansTotal() - alone.getOrphansTotal();
        double aloneShort = Math.max(aloneKeptShort(laidOff), aloneKeptShort(alone));
        double adultsOver = Math.max(laidOff.getUnhousedAdults(), alone.getUnhousedAdults());
        System.out.printf("   a layoff of %.0f with %.2f children arriving: %.2f of them placed with their adults; the households of adults alone kept"
                        + " %.2f adults of the %.2f the families left them (%.2f needed); adults left over %.6f; orphans %.2f against %.2f, the same"
                        + " layoff with none%n",
                outOfWork, laidOff.getLastArrivedChildren(), laidOff.getLastArrivedChildrenHome(), laidOff.getLastAloneAdultsKept(),
                laidOff.getLastAloneAdultsLeft(), laidOff.getLastAloneAdultsNeeded(), adultsOver, laidOff.getOrphansTotal(), alone.getOrphansTotal());
        assertTrue("fixture: the layoff left the kept households short of adults", laidOff.getLastNoLongerFit() > 0 && alone.getLastNoLongerFit() > 0);
        assertTrue("...and children arrived in it", laidOff.getLastArrivedChildren() > 0);
        assertTrue("...and the households of adults alone were among those short", laidOff.getLastAloneAdultsLeft() < laidOff.getLastAloneAdultsNeeded());
        check("the month a layoff lands, every child who arrived is placed with the adults who came", laidOff.getLastArrivedChildrenHome(),
                laidOff.getLastArrivedChildren(), 1e-9);
        check("...the households of adults alone keep every adult the families left them, up to what they need, but those who take in a child left over",
                aloneShort, 0, 1e-9);
        check("...so no adult is left over in either month while a child waits: each is in a household or outside the families", adultsOver, 0, 1e-6);
        // ORB1: the +1.14 pinned here as unexplained (excess > 0, under the children who came) was the pool's children with no adult left
        // them; since ORB1 they are placed while the adults last, and take in an adult of a household alone when none is left.
        check("...and no child waits in either month (ORB1; the +1.14 OX2 pinned, unexplained)",
                Math.max(laidOff.getOrphansTotal(), alone.getOrphansTotal()) + Math.abs(excess), 0, 1e-9);
        check("...and every person is still somewhere, band by band", Math.max(peopleGap(laidOff, arrive), peopleGap(alone, stay)), 0, 1e-6);
    }

    /** The share of the played city's adults who leave it at once so that it has orphans for the record (HF1), and the months it is read after. */
    static final double ADULTS_GONE = .9;
    static final int ORPHAN_MONTHS = 3;

    /** The seeded towns section 5b reads the orphan section in, and its seed. */
    static final int RESIDUE_TOWNS = 60;
    static final long RESIDUE_SEED = 11;

    /*
     * 5b. WHAT THE PLACING'S ROUNDING LEAVES OF A BAND IT PLACED WHOLE IS NO ORPHAN (PH1, MKR2, 2026-11-30). With the arrivals' children
     * placed (OX2) the builder takes every child of a band in many months, and the subtractions leave a last digit or two: a cell of
     * 2^-47 orphan households, which the month's dividends made one of 1e10 a household, and the next month's half a household was means
     * tested at them, with no voucher (docs/queue/MKR2-notes.md, E). Seeded towns, two years of arrivals and births.
     */
    static void roundingIsNoOrphan() {
        System.out.println("\n--- a band placed whole leaves nobody in the orphan section (PH1) ---");
        double[] jobs = sectionFourJobs();
        java.util.Random random = new java.util.Random(RESIDUE_SEED);
        int months = 0, whole = 0, dust = 0, kept = 0;
        double gap = 0, smallest = Double.MAX_VALUE;
        for (int town = 0; town < RESIDUE_TOWNS; town++) {
            PopulationCohorts city = new PopulationCohorts();
            city.restore(new double[] { 800 * (1 + random.nextDouble()), 900 * (1 + random.nextDouble()), 650 * (1 + random.nextDouble()),
                    6000 * (1 + random.nextDouble()), 1700 * (1 + random.nextDouble()), 0, 0, 0 });
            FamilyModel f = settled(city, jobs, 0), bare = new FamilyModel();
            for (int m = 0; m < 24; m++) {
                city.migrate((.02 - .03 * random.nextDouble()) * city.total());
                double out = random.nextDouble() * 300;
                f.rebuild(city, jobs, 0, out);
                // ...and the same town in a bare model beside it, whose fresh build leaves children over (ORB1: the memory's builder
                // places them while the adults last, so since ORB1 the bands it leaves children of are the bare build's).
                bare.rebuild(city, jobs, 0, out);
                months++;
                for (FamilyModel model : new FamilyModel[] { f, bare }) {
                    for (AgeBand band : new AgeBand[] { AgeBand.BABY, AgeBand.CHILD, AgeBand.TEEN }) {
                        double o = model.getOrphans(band);
                        if (o == 0) whole++;
                        else if (o <= 1e-9) dust++;
                        else { kept++; smallest = Math.min(smallest, o); }
                    }
                    gap = Math.max(gap, peopleGap(model, city));
                }
            }
        }
        System.out.printf("   %d towns, %d months, each with its bare model: %d bands placed whole, %d with orphans (the fewest %.2g), %d of rounding%n",
                RESIDUE_TOWNS, months, whole, kept, smallest, dust);
        assertTrue("fixture: bands the builder placed whole, and bands it left children of", whole > 0 && kept > 0);
        check("no band holds an orphan under a billionth of a child", dust, 0, 0);
        check("...and every person is somewhere, each month", gap, 0, 1e-6);
    }

    /*
     * 6. A MONTH SHORT OF ADULTS KEEPS THE FAMILIES WITH CHILDREN (OX2, 2026-11-29). Every kept household used to shrink alike by its
     * bands' shortfall, and a layoff takes the families' adults faster than their children whenever adults stand outside the families with
     * none (the owner families, the prisoners): the out of work take children at the city's own rate to every adult, and the families hold
     * more children to an adult than the city does. The families with children then shrank as far as the couples, every adult went to a
     * kept household, and their children waited in the orphan section. Section 4's wave, on a model whose owner families stand at their cap
     * (OwnerHousehold.adultsOf) in it and in its twin; on 0.9.224's model its first month read 14.14 orphans over the twin (OX2's notes).
     */
    static void familiesKeptFirst() {
        System.out.println("\n--- a layoff with adults outside the families who have no child: the families with children are kept ---");
        double[] jobs = sectionFourJobs();
        PopulationCohorts city = sectionFourCity();
        // A company for every adult, so the owner families stand at their cap.
        double adults = city.get(AgeBand.ADULT), owners = OwnerHousehold.adultsOf((int) adults, adults);
        FamilyModel closed = settled(city, jobs, owners), open = settled(city, jobs, owners);
        double outOfWork = adults / 5;
        double familyAdults = adults - closed.getOutsideAdults();
        double familyChildren = city.get(AgeBand.BABY) + city.get(AgeBand.CHILD) + city.get(AgeBand.TEEN) - closed.getOutsideDependantsTotal();
        double before = open.getOrphansTotal(), most = -Double.MAX_VALUE, gap = 0;
        double adultsFell = 0, childrenFell = 0, letGo = 0;
        double[] takeIn = new double[3];
        int takeInMonths = 0;
        StringBuilder trace = new StringBuilder("   orphans by month, the laid-off model / its twin:");
        for (int m = 0; m < 6; m++) {
            closed.rebuild(city, jobs, 0, outOfWork, owners);
            open.rebuild(city, jobs, 0, 0, owners);
            if (m == 0) {
                adultsFell = 1 - (adults - closed.getOutsideAdults()) / familyAdults;
                childrenFell = 1 - (city.get(AgeBand.BABY) + city.get(AgeBand.CHILD) + city.get(AgeBand.TEEN)
                        - closed.getOutsideDependantsTotal()) / familyChildren;
            }
            most = Math.max(most, closed.getOrphansTotal() - open.getOrphansTotal());
            gap = Math.max(gap, Math.max(peopleGap(closed, city), peopleGap(open, city)));
            trace.append(String.format(" %.2f/%.2f", closed.getOrphansTotal(), open.getOrphansTotal()));
            for (FamilyModel f : new FamilyModel[] { closed, open }) {
                for (int i = 0; i < 3; i++) takeIn[i] = Math.max(takeIn[i], takeInGaps(f)[i]);
                if (f.getLastAloneLetGo() > 0) { takeInMonths++; letGo += f.getLastAloneLetGo(); }
            }
        }
        System.out.printf("   owner adults %.0f of %.0f; the layoff took %.1f%% of the families' adults and %.1f%% of their children; orphans %.2f before, over the twin %.3f at most%n",
                owners, adults, 100 * adultsFell, 100 * childrenFell, before, most);
        System.out.println(trace);
        check("fixture: the owner families stand outside the families at their cap", closed.getOwnerAdults(), adults * OwnerHousehold.OWNER_ADULT_SHARE, 1e-9);
        assertTrue("...so the layoff took the families' adults faster than their children", adultsFell > childrenFell);
        assertTrue("the layoff adds at most one orphan against its twin in any month of it", most <= 1);
        check("...and every person is still somewhere", gap, 0, 1e-6);
        // REV-HF1 P2: the households of adults alone let go to take in the children left over, read off the households built.
        System.out.printf("   households of adults alone let go to take in a child left over: %.2f in %d model-months; gaps %.2e, %.2e, %.2e%n",
                letGo, takeInMonths, takeIn[0], takeIn[1], takeIn[2]);
        assertTrue("fixture: the layoff's children left over took adults from households of adults alone", takeInMonths > 0 && letGo > 0);
        takeInLaws(takeIn);
    }

    /*
     * THE TAKE-IN'S LAW (REV-HF1 P2, 2026-12-03). ORB1's take-in lets households of adults alone go so that the children left over have
     * adults, and the checks read it by its own sums (getLastAloneLetGo(), getLastAloneAdultsTakingIn()), so a take-in that let more go
     * than the children need passed them all. The law those sums stand for, read off the households the model built around each take-in
     * (FamilyModel's ledger): the households of adults alone fell by those let go; the adults of the households with children rose by the
     * adults let go and the pool's own it used; and no adult let go is left for the builder. So every adult let go is placed with a child
     * the month it is let go. The gaps, the worst over the months read.
     */
    static double[] takeInGaps(FamilyModel f) {
        return new double[] {
                Math.abs(f.getLastTakeInAloneFell() - f.getLastAloneLetGo()),
                Math.abs(f.getLastTakeInWithChildrenRose() - f.getLastAloneAdultsTakingIn() - f.getLastTakeInPoolUsed()),
                f.getLastTakeInLeftToBuild() };
    }

    static void takeInLaws(double[] worst) {
        check("the households of adults alone fell by those let go to take in a child left over", worst[0], 0, 1e-9);
        check("...the adults of the households with children rose by their adults and the pool's they were placed with", worst[1], 0, 1e-9);
        check("...and no adult let go is left over for the builder: every one is placed with a child that month", worst[2], 0, 1e-9);
    }

    /*
     * 7. THE LATER STARTS: THE FAMILIES' LAWS HOLD IN EVERY MONTH OF THEM (OX2, REV-OX2, 2026-11-29). Section 3's pair closed at each start
     * of 44 to 84 the probe read, the town grown, its premises unmoved: one town is played to each start, saved, and loaded twice, so a pair
     * is one city to the month, the mill closed and nothing else. Every month of two years, in the closed town and its twin: each child who
     * arrived is placed with the adults who came; the households of adults alone keep every adult the families left them, up to what they
     * need; and every band is somewhere. The orphans' two-year means are PRINTED, not asserted: a layoff does not imply equal
     * counterfactual means, and a bound between two models' readings is fitted to them (the review's second look).
     */
    static final int[] LATER_STARTS = { 44, 48, 50, 54, 56, 60, 62, 66, 68, 72, 76, 80, 84 };
    /** The scratch slot the later starts' town is saved into and loaded from twice. */
    static final int LATER_SLOT = 7;

    static void laterStarts(java.nio.file.Path root) throws java.io.IOException {
        System.out.println("\n--- the later starts: the families' laws in every month of them ---");
        Game base = town(root, "later-data", "later-no-legacy", LATER_STARTS[0]);
        boolean everyClosingLaidOff = true, everyStartArrivals = true;
        boolean everyOpeningAddedHomes = true, everyTownNativeArrivals = true;
        double worstHome = 0, worstAlone = 0, worstGap = 0, widest = 0;
        double[] takeIn = new double[3];
        int months = 0, arrivalMonths = 0, shortMonths = 0;
        int[] takeInMonths = { 0 };
        for (int start : LATER_STARTS) {
            quietly(() -> base.simulateMonths(start - base.getMonth()));
            Game closed = copyOf(base, root, "later-closed-" + start), open = copyOf(base, root, "later-open-" + start);
            long closedHomes = closed.getBuildingManager().getTotalHomes(), openHomes = open.getBuildingManager().getTotalHomes();
            // Cause the arrivals before the layoff: another stock of the founding's House doors, the same in both twins.
            // An unchanged town can have net outflow throughout this window (MA2 at starts 48 and 50); waiting for a
            // positive month made the arrivals' placement law depend on the economic path rather than its fixture.
            quietly(() -> {
                for (Game g : new Game[] { closed, open }) {
                    BuildingManager b = g.getBuildingManager();
                    BuildingsTemplate house = b.getTemplateByName("House");
                    b.addStack(house, b.getQuantity(house.getId()), true);
                }
            });
            long closedAdded = closed.getBuildingManager().getTotalHomes() - closedHomes;
            long openAdded = open.getBuildingManager().getTotalHomes() - openHomes;
            if (closedAdded <= 0 || closedAdded != openAdded) everyOpeningAddedHomes = false;
            double[] sums = new double[2], most = { 0 }, worst = new double[3];
            int[] seen = new int[3];
            int[] nativeArrivals = new int[2];
            quietly(() -> {
                BuildingsTemplate mill = closed.getBuildingManager().getTemplateByName("Industrial Bakery");
                closed.getBuildingManager().retire(mill, closed.getBuildingManager().getQuantity(mill.getId()));
                for (int m = 0; m < 24; m++) {
                    closed.simulateMonths(1);
                    open.simulateMonths(1);
                    most[0] = Math.max(most[0], outOfWork(closed) - outOfWork(open));
                    for (int t = 0; t < 2; t++) {
                        Game g = t == 0 ? closed : open;
                        FamilyModel f = g.getFamilies();
                        sums[t] += f.getOrphansTotal();
                        worst[0] = Math.max(worst[0], Math.abs(f.getLastArrivedChildren() - f.getLastArrivedChildrenHome()));
                        worst[1] = Math.max(worst[1], aloneKeptShort(f));
                        worst[2] = Math.max(worst[2], peopleGap(f, g.getCohorts()));
                        for (int i = 0; i < 3; i++) takeIn[i] = Math.max(takeIn[i], takeInGaps(f)[i]);
                        if (f.getLastAloneLetGo() > 0) takeInMonths[0]++;
                        seen[0]++;
                        if (f.getLastArrivedChildren() > 0) seen[1]++;
                        if (g.getCohorts().getLastMigration() > 0 && f.getLastArrivedChildren() > 0) nativeArrivals[t]++;
                        if (f.getLastAloneAdultsLeft() < f.getLastAloneAdultsNeeded()) seen[2]++;
                    }
                }
            });
            double apart = (sums[0] - sums[1]) / 24;
            widest = Math.max(widest, Math.abs(apart));
            System.out.printf("   start %d: mean orphans %.2f closed, %.2f open (%.3f apart); most out of work at home over the twin %.0f; of %d town-months, %d with"
                            + " children arriving (%d closed, %d open with native net inflow), %d with the households of adults alone short;"
                            + " %d/%d homes opened; unplaced %.2e, adults let go %.2e, people's gap %.2e%n",
                    start, sums[0] / 24, sums[1] / 24, apart, most[0], seen[0], seen[1], nativeArrivals[0], nativeArrivals[1], seen[2],
                    closedAdded, openAdded, worst[0], worst[1], worst[2]);
            months += seen[0];
            arrivalMonths += seen[1];
            shortMonths += seen[2];
            worstHome = Math.max(worstHome, worst[0]);
            worstAlone = Math.max(worstAlone, worst[1]);
            worstGap = Math.max(worstGap, worst[2]);
            if (most[0] <= 0) everyClosingLaidOff = false;
            if (seen[1] == 0) everyStartArrivals = false;
            if (nativeArrivals[0] == 0 || nativeArrivals[1] == 0) everyTownNativeArrivals = false;
        }
        System.out.printf("   the means stand %.3f apart at most, printed and not asserted; %d town-months, %d with children arriving, %d short of adults alone,"
                        + " %d with households of adults alone let go to take in a child; the take-in's gaps %.2e, %.2e, %.2e%n",
                widest, months, arrivalMonths, shortMonths, takeInMonths[0], takeIn[0], takeIn[1], takeIn[2]);
        assertTrue("fixture: every closing put adults out of work: more at home than the twin in some month", everyClosingLaidOff);
        assertTrue("fixture: children arrived, at every start", everyStartArrivals);
        assertTrue("fixture: the same positive stock of homes opened in both twins, at every start", everyOpeningAddedHomes);
        assertTrue("fixture: native net migration brought children to each twin, at every start", everyTownNativeArrivals);
        // HF1: on main the closings left the households of adults alone short in some months (the out of work left their families), and a
        // fixture line asked for one. Since HF1 a lost job leaves the household standing, so the played towns are not short of them (the
        // count is printed above); the law below still holds every month, and section 5 causes the shortage it is about, in a bare model.
        check("from every later start, every month, each child who arrived is placed with the adults who came", worstHome, 0, 1e-9);
        check("...the households of adults alone keep every adult the families left them, up to what they need, but those who take in a child left over",
                worstAlone, 0, 1e-9);
        check("...and every person is somewhere, band by band", worstGap, 0, 1e-6);
        // ...and the take-in's law in every month of them (REV-HF1 P2), in the months a played town lets anyone go (counted above).
        takeInLaws(takeIn);
    }

    /** The city to the month in its own folders: g saved into LATER_SLOT, its saves copied, and loaded from the copy. */
    static Game copyOf(Game g, java.nio.file.Path root, String name) throws java.io.IOException {
        quietly(() -> g.saveGame(LATER_SLOT));
        GameFiles files = new GameFiles(root.resolve(name + "-data"), root.resolve(name + "-no-legacy"));
        java.nio.file.Path from = g.getGameFiles().savesDirectory(), to = files.savesDirectory();
        java.nio.file.Files.createDirectories(to);
        try (java.util.stream.Stream<java.nio.file.Path> list = java.nio.file.Files.list(from)) {
            for (java.nio.file.Path p : (Iterable<java.nio.file.Path>) list::iterator) {
                if (java.nio.file.Files.isRegularFile(p)) java.nio.file.Files.copy(p, to.resolve(p.getFileName()));
            }
        }
        Game t = new Game(files);
        quietly(() -> t.loadGameSave(LATER_SLOT));
        return t;
    }

    public static void main(String[] args) throws Exception {

        /* ============ 1. who among the dead ============ */
        System.out.println("--- who among the month's dead were orphans, and who had no home ---");
        int n = AgeBand.values().length;
        double[] ones = new double[n];
        java.util.Arrays.fill(ones, 1);
        double[] uncared = new double[n];
        java.util.Arrays.fill(uncared, 40);
        double[] inBand = {1000, 1000, 1000, 1000, 1000};
        double[] orphans = {100, 0, 0, 0, 0};
        double[] unhoused = {0, 0, 0, 100, 0};
        double[] dying = {100, 0, 0, 100, 0};
        double[] noIllness = new double[n];

        double[] split = Unemployment.attributeDeaths(ones, uncared, inBand, unhoused, orphans, dying, noIllness);
        check("a tenth of the babies orphaned, at forty times the rate: their share of the dead",
                split[0], 100 * .1 * 40 / (.9 + .1 * 40), 1e-9);
        check("a tenth of the adults with no home, at 3.7 times: their share",
                split[1], 100 * .1 * Unemployment.UNHOUSED_MORTALITY / (.9 + .1 * Unemployment.UNHOUSED_MORTALITY), 1e-9);

        double[] illness = {10, 0, 0, 20, 0};
        double[] withIllness = Unemployment.attributeDeaths(ones, uncared, inBand, unhoused, orphans, dying, illness);
        check("the sick die alike across the band, so an orphan takes a tenth of the babies' illness deaths",
                withIllness[0], 90 * .1 * 40 / (.9 + .1 * 40) + 10 * .1, 1e-9);
        check("...and the unhoused a tenth of the adults'",
                withIllness[1], 80 * .1 * Unemployment.UNHOUSED_MORTALITY / (.9 + .1 * Unemployment.UNHOUSED_MORTALITY) + 20 * .1, 1e-9);

        double[] nobody = Unemployment.attributeDeaths(ones, uncared, inBand, new double[n], new double[n], dying, illness);
        check("a city with no orphans and nobody unhoused attributes none of its dead to them",
                nobody[0] + nobody[1], 0, 0);

        /* ============ 2. the running total ============ */
        System.out.println("\n--- the running total ---");
        double nan = Double.NaN;
        double[] summed = HistorySave.runningTotal(new double[] {nan, nan, 1, 2, nan, 3});
        assertTrue("months before a series was recorded stay unrecorded",
                Double.isNaN(summed[0]) && Double.isNaN(summed[1]));
        check("...then it sums", summed[3], 3, 0);
        check("...carries across a gap", summed[4], 3, 0);
        check("...and goes on", summed[5], 6, 0);

        /* ============ 3. a city whose employer closes ============ */
        System.out.println("\n--- a played city, and a closing that orphans children ---");
        java.nio.file.Path root = TempDirs.create("deathrecord");
        Game g = town(root, "data", "no-legacy");
        HistorySave h = g.getHistorySave();
        PopulationCohorts pyramid = g.getCohorts();
        String[] keys = {"deathsBabies", "deathsChildren", "deathsTeens",
                         "deathsAdults", "deathsSeniors", "deathsElders"};
        if (keys.length != AgeBand.values().length) {
            System.out.println("  FAIL  a band has been added with no death series beside it");
            fails++;
        }
        double bands = 0;
        for (AgeBand band : AgeBand.values()) {
            check("the graph holds this month's dead: " + band.getLabel().toLowerCase(),
                    last(h, keys[band.ordinal()]), Math.round(pyramid.getDeaths(band) * 100) / 100.0, 1e-9);
            bands += pyramid.getDeaths(band);
        }
        check("...and the bands add up to the month's dead", bands, pyramid.getLastDeaths(), 1e-9);
        double[] total = HistorySave.runningTotal(h.aligned("deaths"));
        double sum = 0;
        for (Number v : h.seriesByName().get("deaths")) sum += v.doubleValue();
        check("the running total is every month's dead since the founding", total[total.length - 1], sum, 1e-9);
        assertTrue("fixture: the city has buried somebody", sum > 0);

        /* =================================================================
           CLOSING THE MILL USED TO ORPHAN CHILDREN, AND IT NO LONGER DOES.

           This block was written on the old behaviour and its own comment said
           so: "the parents who worked there leave their families". They did -
           the families are built from the adults who WORK, so losing a job took
           an adult out of the pool and their children were left with nobody.
           On a real city at a million people that mechanism, reached through
           the university door instead, killed five to seven thousand children a
           decade.

           Since 2026-09-15 an adult who leaves work stays with their children;
           only a prisoner is genuinely away. So the premise is inverted, and
           the assertion is now a REGRESSION TEST for the fix rather than a
           fixture for the bug: a wave of layoffs must not fill the orphan
           section, and the children must be findable in the households their
           parents went to.

           The block's own subject - that a dead orphan is recorded and its
           running total grows - needs orphans to EXIST, not to be created, and
           the builder's half-of-what-is-possible throttle leaves some in every
           city. That is what it counts now.
           ================================================================= */
        double orphansBefore = g.getFamilies().getOrphansTotal();
        /*
         * ...AGAINST THE MOST THE SECTION HELD IN THE YEAR BEFORE (0.7.55),
         * not the closing month's reading alone. The builder's residual drifts
         * by about an orphan a month on its own, and this city's had been
         * falling for five months when the mill closed: 7.09 to 5.58 under
         * 0.7.55's land prices (7.53 to 6.32 under 0.7.54's), and a twin left
         * open fell on to 3.5. The closing month was a trough, and an orphan
         * over a trough is not the section filling behind a wave. The old rule
         * would have orphaned over a hundred; the allowance stays one.
         */
        double[] orphanHistory = g.getHistorySave().aligned("orphans");
        double orphansLately = orphansBefore;
        for (int i = Math.max(0, orphanHistory.length - 12); i < orphanHistory.length; i++) {
            if (!Double.isNaN(orphanHistory[i])) orphansLately = Math.max(orphansLately, orphanHistory[i]);
        }
        double atHomeBefore = outOfWork(g);
        double[] peakOutOfWork = { atHomeBefore };
        /*
         * THE CHILDREN WITH THE OUT OF WORK, READ AT THE MONTH THEIR NUMBER PEAKS (GW1, 2026-11-10). The staffing gate counts the workers a
         * building's own posts would draw (Sector.GATE_DRAW_MONTHS), so the businesses order sooner and the city takes the laid-off back into work
         * inside the two years: the out of work at home peaked at 319 and stood at 0.00 at the end, and the rate of children per outside
         * household (dependantsPerOutsideHousehold(), zero with nobody outside) and the children with them (getOutsideDependantsTotal()) read at
         * the end were 0.0. The wave is what the fixture is about and it is read where it stands: the rate and the children are kept from the
         * month the count of the out of work is highest.
         */
        double[] rateAtPeak = { g.getFamilies().dependantsPerOutsideHousehold() };
        double[] childrenAtPeak = { g.getFamilies().getOutsideDependantsTotal() };
        double[] peakOrphans = { orphansBefore };
        double[] orphanDeathsEver = new double[1];
        double[] closedTrace = new double[24];
        double[] closedAtHome = new double[24];
        quietly(() -> {
            BuildingsTemplate mill = g.getBuildingManager().getTemplateByName("Industrial Bakery");
            g.getBuildingManager().retire(mill, g.getBuildingManager().getQuantity(mill.getId()));
            for (int m = 0; m < 24; m++) {
                g.simulateMonths(1);
                orphanDeathsEver[0] += g.getLastOrphanDeaths();
                /*
                 * WATCHED ACROSS THE WINDOW, not read at the end of it. The
                 * layoff lands in one month and the migration valve has two
                 * years to wash it out, so the endpoint says nothing about
                 * either the wave or what it did - measured, the out-of-work
                 * count is LOWER two years later than before the closing,
                 * because the city shrank instead. The claim is about the
                 * months in between and has to be measured there.
                 */
                if (outOfWork(g) > peakOutOfWork[0]) {
                    peakOutOfWork[0] = outOfWork(g);
                    rateAtPeak[0] = g.getFamilies().dependantsPerOutsideHousehold();
                    childrenAtPeak[0] = g.getFamilies().getOutsideDependantsTotal();
                }
                peakOrphans[0] = Math.max(peakOrphans[0], g.getFamilies().getOrphansTotal());
                closedTrace[m] = g.getFamilies().getOrphansTotal();
                closedAtHome[m] = outOfWork(g);
            }
        });
        System.out.printf("   orphans %,.2f before the mill closed, %,.2f after; %,.2f of them died in two years%n",
                orphansBefore, g.getFamilies().getOrphansTotal(), orphanDeathsEver[0]);
        System.out.printf("   out of work but at home %,.2f before, peak %,.2f over the two years,"
                + " %,.2f after; their children %,.2f%n",
                atHomeBefore, peakOutOfWork[0], outOfWork(g),
                g.getFamilies().getOutsideDependantsTotal());
        System.out.printf("   orphans peaked at %,.2f against %,.2f before, and %,.2f at most in the year before%n",
                peakOrphans[0], orphansBefore, orphansLately);
        assertTrue("fixture: the closing put adults out of work",
                peakOutOfWork[0] > atHomeBefore);
        /*
         * ...AND BIG ENOUGH TO HAVE SHOWN THE BUG, which is the premise that
         * makes the assertion below mean anything. Under the old rule every one
         * of those adults left their children behind, so the wave would have
         * orphaned (adults) x (the city's own children per adult). Stated
         * against the model's rate rather than a number typed here, and
         * against the orphan count the city already had: if the wave could not
         * have at least doubled it, this fixture is not testing the fix.
         */
        double wouldHaveOrphaned = (peakOutOfWork[0] - atHomeBefore)
                * rateAtPeak[0];
        System.out.printf("   under the old rule the wave would have orphaned %,.1f children,"
                + " against the %,.2f the city had%n", wouldHaveOrphaned, orphansBefore);
        assertTrue("...and big enough that the old rule would have at least doubled the orphans",
                wouldHaveOrphaned > orphansBefore);
        /*
         * FC1: AGAINST ITS TWIN, which never closes. The section drifts on its own, and under FC1 this town's drifts by far more than an
         * orphan a month (3.18 at the closing, 8.11 the most in the year before, 17.47 at the peak - and 19.07 in the twin that keeps its
         * mill open, so the wave is not what filled it). The claim is that the wave does not fill it, so the wave is what is measured: the
         * same city to the month, played the same two years with the mill standing, and the orphans the closing adds over its peak. (The
         * year before's most, 0.7.55's bound above, is still printed; a twin is the exact control it stood in for.)
         */
        Game open = town(root, "open-data", "open-no-legacy");
        double[] openPeak = { open.getFamilies().getOrphansTotal() };
        double[] openTrace = new double[24];
        quietly(() -> {
            for (int m = 0; m < 24; m++) {
                open.simulateMonths(1);
                openPeak[0] = Math.max(openPeak[0], open.getFamilies().getOrphansTotal());
                openTrace[m] = open.getFamilies().getOrphansTotal();
            }
        });
        StringBuilder trace = new StringBuilder("   orphans by month, the closed town / its open twin (out of work at home):");
        for (int m = 0; m < 24; m++) trace.append(String.format(" %.1f/%.1f(%.0f)", closedTrace[m], openTrace[m], closedAtHome[m]));
        System.out.println(trace);
        System.out.printf("   the twin with the mill open: orphans peaked at %,.2f%n", openPeak[0]);
        assertTrue("the orphan section does not fill behind it, in any month of the two years",
                peakOrphans[0] <= openPeak[0] + 1);
        System.out.printf("   at the peak of the out of work the children with them were %,.2f, %,.4f to an adult%n", childrenAtPeak[0], rateAtPeak[0]);
        assertTrue("...because the children went with their parents",
                childrenAtPeak[0] > 0);
        /*
         * THE RECORD'S ORPHANS, CAUSED (HF1, 2026-12-02). Until HF1 the played city kept orphans of its own for the record to count, the
         * layoff's and the newcomers' children left over; since HF1 and ORB1 it keeps none (0.00 from the closing to the end, above). So
         * the fixture causes them: nine in ten of the city's adults leave it at once (PopulationCohorts.leave()), the families cannot hold
         * the children who stay, and the months after bury some of them.
         */
        double orphansOfItsOwn = g.getFamilies().getOrphansTotal();
        quietly(() -> {
            g.getCohorts().leave(AgeBand.ADULT, ADULTS_GONE * g.getCohorts().get(AgeBand.ADULT));
            for (int m = 0; m < ORPHAN_MONTHS; m++) {
                g.simulateMonths(1);
                orphanDeathsEver[0] += g.getLastOrphanDeaths();
            }
        });
        System.out.printf("   orphans %,.2f of the city's own at the end of the two years; %,.2f after %.0f%% of the adults left, %,.2f of them died%n",
                orphansOfItsOwn, g.getFamilies().getOrphansTotal(), 100 * ADULTS_GONE, orphanDeathsEver[0]);
        assertTrue("fixture: the adults gone, the city has orphans for the record to count",
                g.getFamilies().getOrphansTotal() > 0);
        assertTrue("...and some of them died", orphanDeathsEver[0] > 0);
        check("the graph holds this month's orphans who died", last(h, "deathsOrphans"),
                Math.round(g.getLastOrphanDeaths() * 100) / 100.0, 1e-9);
        check("...and this month's dead with no home", last(h, "deathsUnhoused"),
                Math.round(g.getLastUnhousedDeaths() * 100) / 100.0, 1e-9);
        double[] orphanTotal = HistorySave.runningTotal(h.aligned("deathsOrphans"));
        assertTrue("...and its running total grew with them",
                orphanTotal[orphanTotal.length - 1] >= Math.round(orphanDeathsEver[0] * 100) / 100.0 - .1);

        layoffsBesideTwin(root);
        brokeTakeTheirChildren(root);
        childrenLeftOverPlaced();
        waveEndsAtOnce();
        nobodyComesHome();
        arrivalsComeAsFamilies();
        roundingIsNoOrphan();
        familiesKeptFirst();
        laterStarts(root);

        System.out.println();
        System.out.println(fails == 0 ? "The dead are counted." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
