package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Scratch caused-city fixtures, shared unchanged by original and final UI classpaths. */
public final class UXE2PictureCity {
    private UXE2PictureCity() { }
    public record Fixture(Game game, LongTermBond line, String research, boolean inflated) { }

    public static Fixture pages(boolean big) throws Exception {
        GameFiles files=GameFiles.scratch("uxe2-caused-pictures");
        prefs(files);
        PrintStream before=System.out;
        Game game;
        try(PrintStream quiet=new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            // Each before/after and young/inflated fixture starts the probe's skip cycle at the same point.
            var stop=LongPlaytest.class.getDeclaredField("probeStop");stop.setAccessible(true);stop.setInt(null,0);
            game=LongPlaytest.probeCity(files,null);
            LongPlaytest.probePlay(game,68);
            while(game.getMonth()<73)LongPlaytest.run(game,1);
        } finally {System.setOut(before);}
        int now=game.getMonth();
        if(now!=73)throw new IllegalStateException("fixture: expected Jan1906 month73 after probePlay68 and the remaining months, got "+now);
        if(big)inflate(game);
        syncPopulation(game);
        ResearchCatalog.Entry entry=ResearchCatalog.get().entries().stream().filter(e -> e.worldMonth()>now).findFirst().orElseThrow();
        Research research=game.getResearch();
        Map<String,Integer> found=new LinkedHashMap<>(research.foundHere());
        found.put(entry.code(),now);
        research.restore(research.grantsForSave(),research.postsForSave(),research.piles(),found);
        if(!research.foundHere(entry.code())||research.foundHere().get(entry.code())!=now)
            throw new IllegalStateException("fixture: found-here discovery did not land at the current edge");
        double face=1_000_000.0*(big?PanelPagesCheck.TIMES:1);
        LongTermBond line=(LongTermBond)game.getDebtManager().addLongTermBond(face,120,now-12,.05);
        for(int i=0;i<13;i++)line.recordPath(now-12+i,96+i*.5,100);
        if(line.getPathFirstMonth()!=now-12||line.getPricePath().length!=13||line.getPathFirstMonth()+line.getPricePath().length-1!=now)
            throw new IllegalStateException("fixture: the line does not have thirteen Jan-Jan months ending now");
        // No nextMonth after either seed: both affected right endpoints remain the city's current month.
        System.out.println("PAGES fixture big="+big+" month="+now+" people="+game.getCohorts().total()+" research="+entry.code()
                +" world-month="+entry.worldMonth()+" path="+line.getPathFirstMonth()+".."+now+" face="+face);
        return new Fixture(game,line,entry.code(),big);
    }

    public static Game island(boolean big) throws Exception {
        byte[] bytes=EarthCheck.resource(EarthCheck.FIXTURE);
        if(bytes==null)throw new IllegalStateException("fixture: missing EarthCheck fixture");
        String id=EarthTerrain.use(EarthData.of(bytes));
        World.Key key=World.Key.earth(LandmassCheck.SEED,LandmassCheck.RLAT,LandmassCheck.RLON,id);
        LandmassCheck.Fixtures fixture=LandmassCheck.fixtures(key);
        if(!fixture.ok)throw new IllegalStateException("fixture: no owned island648 with shore");
        Game game=fixture.a.g;
        prefs(fixture.a.files);
        // LandmassCheck starts with empty cohorts; cause both population scales on this same owned island.
        game.getCohorts().migrate(2000);
        if(big)inflate(game);
        syncPopulation(game);
        if(!(game.getCohorts().total()>(big?1_000_000:0)))throw new IllegalStateException("fixture: island population scale absent");
        if(LandMap.unlinkedChips(game.getLandManager().getLandmasses(),game.getWorld(),game.getLandManager().getCityLand()).isEmpty())
            throw new IllegalStateException("fixture: no unlinked island chip");
        System.out.println("ISLAND fixture big="+big+" people="+game.getCohorts().total()+" unlinked-owned648");
        return game;
    }

    /** PanelPagesCheck's TIMES/EACH recipe; deliberately no month after inflation or after seeding. */
    static void inflate(Game game) {
        BuildingManager buildings=game.getBuildingManager();
        for(BuildingsStacks stack:List.copyOf(buildings.getStacksView()))
            buildings.addStack(stack.getBuilding(),stack.getQuantity()*(PanelPagesCheck.TIMES-1),true);
        for(BuildingsTemplate t:buildings.getTemplates()) {
            if(t.getCare()!=CareType.NONE||t.getTeaches()!=EducationType.NONE||t.getSafety()!=SafetyType.NONE
                    ||t.getCategory()==BuildingType.INFRASTRUCTURE||t.getCategory()==BuildingType.PORTS)
                buildings.addStack(t,PanelPagesCheck.EACH,true);
        }
        PopulationCohorts people=game.getCohorts();double[] saved=people.toSaveArray();
        for(int i=0;i<saved.length;i++)saved[i]*=PanelPagesCheck.TIMES;
        people.restore(PopulationCohorts.saveBands(),saved);
    }
    static void prefs(GameFiles files) {
        GamePrefs prefs=GamePrefs.load(files);prefs.setFullScreen(false);prefs.setConstructionOpen(false);prefs.save(files);
    }
    static void syncPopulation(Game game) {
        // The header reads PopulationManager's monthly cache; make the scratch fixture's scale visible there too.
        game.getPopulationManager().setPopulation(Math.round(game.getCohorts().total()));
    }
}
