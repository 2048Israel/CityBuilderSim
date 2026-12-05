package ham.citybuildersim;

import ham.citybuildersim.sectors.ExtractionSector;
import ham.citybuildersim.sectors.ProcessingSector;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it
 * bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector here would make - read
 * from each sector's SectorFlow, changing nothing, keeping nothing and working out no figure the model already has.
 *
 * WHY. The economy page says what the businesses make in the city and the list says how each runs, but neither says where
 * the money leaves the town: how much of what the businesses buy is bought abroad, which goods those are, and whether a
 * sector here makes them and what stops it, was nowhere in one place (study ux19 b, mockups 6 and 18). What is a stage,
 * what is a break and which sector is its maker are decisions about the model's figures, so they live here where a
 * harness (ChainViewCheck) holds them and the screen only draws them. It imports nothing of the ui package. The picture
 * and the Sankey are a later batch's (UX26).
 */
public final class ChainView {

    private ChainView() { }

    /** The Build categories whose sectors the chain draws as shops and services, by the names BuildCard.categoryOf() answers (Freight's is BuildAdvice.RAIL). */
    public static final Set<String> SERVICE_CATEGORIES = Set.of(BuildAdvice.SHOPS, BuildAdvice.LUXURY, BuildAdvice.RESTAURANTS,
            BuildAdvice.OFFICES, BuildAdvice.HOMES, BuildAdvice.RAIL);

    /** The chain's four stages, in the order it runs, each with the words a screen heads its line in. */
    public enum Stage {
        GROUND("from the ground"), WORKS("works"), MAKERS("makers"), SHOPS("shops and services");

        private final String label;

        Stage(String label) { this.label = label; }

        public String label() { return label; }
    }

    /**
     * The stage a sector stands in, the one rule: what lifts its good from the ground (an ExtractionSector, or a sector
     * whose Build category is Farms) is GROUND, then a ProcessingSector is WORKS, then a sector whose Build category is
     * one of SERVICE_CATEGORIES is SHOPS, and every other is MAKERS - in that order of test. The oil wells and the
     * refinery (0.7.62) came before the two bases (0.7.126) and extend Sector itself: the wells lift their crude from the
     * ground and the refinery works it, so each stands where its base would put it (UX21's call).
     */
    public static Stage stage(Game game, Sector s) {
        String category = BuildCard.categoryOf(game, s);
        if (s instanceof ExtractionSector || s instanceof ham.citybuildersim.sectors.Oil || BuildAdvice.FARMS.equals(category)) return Stage.GROUND;
        if (s instanceof ProcessingSector || s instanceof ham.citybuildersim.sectors.Refining) return Stage.WORKS;
        if (category != null && SERVICE_CATEGORIES.contains(category)) return Stage.SHOPS;
        return Stage.MAKERS;
    }

    /** Money in the city and money abroad, in thousands like every sum of the model's. */
    public record Side(double city, double abroad) {
        public double total() { return city + abroad; }
        /** What share of the whole went abroad; NaN with a total of 0. */
        public double abroadShare() { return total() == 0 ? Double.NaN : abroad / total(); }
        Side plus(Side o) { return new Side(city + o.city, abroad + o.abroad); }
    }

    /**
     * One sector's place in the chain.
     *
     * @param sector   the sector
     * @param stage    its stage
     * @param bought   everything that went in, goods and services alike: the sums of its flow's In rows' moneyHome and moneyAbroad
     * @param sold     everything that came out, goods and work alike: the sums of its flow's Out rows'
     * @param standing whether any building of its own stands (SectorFlow.Plant.standing() above 0)
     */
    public record Link(Sector sector, Stage stage, Side bought, Side sold, boolean standing) { }

    /**
     * A good the town buys abroad that a sector here makes: where the chain breaks.
     *
     * @param good     the good
     * @param name     what it is called
     * @param abroad   what every sector's In rows of it paid abroad this month
     * @param total    what they paid for it, at home and abroad
     * @param maker    the sector here that makes it: of those whose own templates put it out, the first in Sectors.KEYS order
     * @param gate     the first gate the maker's best building meets (SectorsView.bestOfMonth(): the weighing the list's folds hold); null where it meets none, or there is no building
     * @param gateWord ...that gate's head in the investors' words (SectorsView.reasonOf())
     * @param word     the maker's investors' word this month (BuildCard.sectorInvestors().word())
     */
    public record Break(Good good, String name, double abroad, double total, Sector maker, BuildCard.GateKind gate,
                        String gateWord, String word) {
        /**
         * What share of what the businesses paid for the good went abroad, 0 to 1; NaN with a total of 0. The screen says it
         * as a whole percent ("95% abroad"), and says "all abroad" where {@link #allAbroad()}.
         */
        public double abroadShare() { return total == 0 ? Double.NaN : abroad / total; }

        /** Whether the share rounds to 100% as a whole percent, the one case the screen says "all abroad" in: abroadShare() at ALL_ABROAD or over. */
        public boolean allAbroad() { return abroadShare() >= ALL_ABROAD; }
    }

    /** The share of a good bought abroad from which the chain says "all abroad" and not "100% abroad": the least that rounds to 100% as a whole percent. */
    public static final double ALL_ABROAD = .995;

    /**
     * The chain.
     *
     * @param links  one for each sector, in Build's market order (SectorsView.marketOrder())
     * @param bought the links' bought, summed
     * @param sold   the links' sold, summed
     * @param breaks the goods bought abroad that a sector here makes, the most paid abroad first
     */
    public record Chain(List<Link> links, Side bought, Side sold, List<Break> breaks) { }

    /** The chain as the sectors' flows stand now. */
    public static Chain of(Game game) {
        List<Link> links = new ArrayList<>();
        Side bought = new Side(0, 0), sold = new Side(0, 0);
        Map<Good, Side> paid = new LinkedHashMap<>();   // per good, over every sector: its city and abroad money in (a service has no good, so none)
        for (Sector s : SectorsView.marketOrder(game)) {
            SectorFlow.Flow f = SectorFlow.of(game, s);
            double inHome = 0, inAbroad = 0, outHome = 0, outAbroad = 0;
            for (SectorFlow.In i : f.inputs()) {
                inHome += i.moneyHome();
                inAbroad += i.moneyAbroad();
                if (!i.service()) paid.merge(i.good(), new Side(i.moneyHome(), i.moneyAbroad()), Side::plus);
            }
            for (SectorFlow.Out o : f.outputs()) {
                outHome += o.moneyHome();
                outAbroad += o.moneyAbroad();
            }
            Link link = new Link(s, stage(game, s), new Side(inHome, inAbroad), new Side(outHome, outAbroad), f.plant().standing() > 0);
            links.add(link);
            bought = bought.plus(link.bought());
            sold = sold.plus(link.sold());
        }
        return new Chain(links, bought, sold, breaks(game, paid));
    }

    /** The goods paid for abroad that a sector here makes, with their makers' gates and words, the most abroad first (a tie in the order the goods were first paid for, in the market order). */
    private static List<Break> breaks(Game game, Map<Good, Side> paid) {
        Map<Good, Sector> makers = makers(game);
        Map<Sector, BuildCard.Investors> best = new LinkedHashMap<>();
        List<Break> breaks = new ArrayList<>();
        for (Map.Entry<Good, Side> e : paid.entrySet()) {
            if (!(e.getValue().abroad() > 0)) continue;
            Sector maker = makers.get(e.getKey());
            if (maker == null) continue;
            BuildCard.Investors building = best.computeIfAbsent(maker, m -> SectorsView.bestOfMonth(game, m));
            breaks.add(new Break(e.getKey(), e.getKey().label(), e.getValue().abroad(), e.getValue().total(), maker,
                    SectorsView.gateOf(building), SectorsView.reasonOf(building), BuildCard.sectorInvestors(game, maker).word()));
        }
        breaks.sort((a, b) -> Double.compare(b.abroad(), a.abroad()));
        return breaks;
    }

    /**
     * Each good a sector's own market buildings put out (the catalogue's templates, as SectorsView.bestBuilding() reads
     * them), and the sector that makes it. Where two sectors make one good it is the first in Sectors.KEYS order, the
     * order game.getSectors().all() keeps.
     */
    private static Map<Good, Sector> makers(Game game) {
        Map<Good, Sector> makers = new LinkedHashMap<>();
        for (Sector s : game.getSectors().all()) {
            for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
                if (game.getSectors().ownerOf(t) != s || BuildCard.citys(t)) continue;
                for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
                    if (e.getValue() > 0) makers.putIfAbsent(e.getKey(), s);
                }
            }
        }
        return makers;
    }

    /** The chain's links in a stage, in the order they come. */
    public static List<Link> inStage(Chain c, Stage st) {
        List<Link> out = new ArrayList<>();
        for (Link l : c.links()) if (l.stage() == st) out.add(l);
        return out;
    }

    /** The stage's sectors with nothing standing: the screen draws them as icons on the stage's line. */
    public static List<Sector> bare(Chain c, Stage st) {
        List<Sector> out = new ArrayList<>();
        for (Link l : c.links()) if (l.stage() == st && !l.standing()) out.add(l.sector());
        return out;
    }

    /**
     * Why the stage's bare sectors (bare()) stand bare: the reason of each, read as SectorsView.reasonOf(SectorsView.bestOfMonth())
     * says it for the list's folds, the most shared first and each once (reasons shared by as many in the order the sectors come in
     * the market order); a null reason is skipped. The stage's line says its count and the first one or two of these.
     */
    public static List<String> bareReasons(Game game, Chain c, Stage st) {
        List<String> reasons = new ArrayList<>();
        for (Sector s : bare(c, st)) reasons.add(SectorsView.reasonOf(SectorsView.bestOfMonth(game, s)));
        return mostShared(reasons);
    }

    /** Each reason once (a null one skipped), the one said most often first and a tie in the order its first came. */
    static List<String> mostShared(List<String> reasons) {
        Map<String, Integer> count = new LinkedHashMap<>();
        for (String r : reasons) if (r != null) count.merge(r, 1, Integer::sum);
        List<String> out = new ArrayList<>(count.keySet());
        out.sort((a, b) -> Integer.compare(count.get(b), count.get(a)));
        return out;
    }
}
