package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The city's water as its last month settled it: what was asked and not
 * served, and what one more works of each kind would treat (SW2; read by
 * BuildingManager, THE WATER WORKS FIRST WHILE WATER IS SHORT).
 *
 * WHY. Which of the city's works its crews serve first turns on the shortage,
 * and the rule first read it off the utilities' own totals. Those move
 * between two months: a load strikes them again, on the land the city owns
 * then. A city whose fresh plants were held to its fresh water could buy a
 * lake, save and load, and its crews' order changed with no month run; saved
 * and not loaded, it did not (REV-SW2). So the month strikes this when its
 * services have settled (Game.finalUpdateEconomy()), the save carries it to
 * the bit, and nothing else moves it.
 */
public final class WaterSettled {

    /** A city whose month has settled none short: a new one, before its first. */
    public static final WaterSettled NONE = new WaterSettled(0, 1, 0, Map.of());

    /** Units a month asked and not served; 0 when all of it was. */
    public final double shortUnits;

    /** The share of the water asked that was served, unclamped. */
    public final double served;

    /** The fresh water left under the city's limit, units a month: what its fresh works on site could add between them. */
    public final double freshLeft;

    /** What one more building of a works' template would treat, by the template's id, before the fresh water's limit; empty while none is short. */
    private final Map<Integer, Double> treats;

    public WaterSettled(double shortUnits, double served, double freshLeft, Map<Integer, Double> treats) {
        this.shortUnits = shortUnits > 0 && Double.isFinite(shortUnits) ? shortUnits : 0;
        this.served = Double.isFinite(served) ? served : 1;
        // ...a city with no limit has every unit left; a finite figure, for the save's JSON.
        this.freshLeft = freshLeft > 0 ? Math.min(freshLeft, Double.MAX_VALUE) : 0;
        this.treats = new LinkedHashMap<>();
        if (this.shortUnits > 0) treats.forEach((id, each) -> this.treats.put(id, each > 0 && Double.isFinite(each) ? each : 0));
    }

    /** What one more building of t would treat, units a month, before the fresh water's limit; 0 for one that would treat none. */
    public double treats(BuildingsTemplate t) {
        return t == null ? 0 : Math.max(0, treats.getOrDefault(t.getId(), 0.0));
    }

    /** Struck of a city whose services have just settled (Game). */
    static WaterSettled of(Game g) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double shortUnits = Math.max(0, u.getWaterConsumption() - u.getWaterProduction());
        Map<Integer, Double> each = new LinkedHashMap<>();
        if (shortUnits > 0) for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (BuildingManager.treatsWater(t)) each.put(t.getId(), BuildAdvice.treats(g, NewUnit.of(g, t, 1)));
        }
        return new WaterSettled(shortUnits, u.getWaterServed(), u.getFreshHeadroom(), each);
    }

    /** For the save: what was short, the share served, the fresh water left, then each works' id and what one more would treat. */
    double[] toState() {
        double[] s = new double[3 + 2 * treats.size()];
        s[0] = shortUnits;
        s[1] = served;
        s[2] = freshLeft;
        int i = 3;
        for (Map.Entry<Integer, Double> e : treats.entrySet()) {
            s[i++] = e.getKey();
            s[i++] = e.getValue();
        }
        return s;
    }

    /** Read back off a save, to the bit; null when it carries none (a save from before SW2) or not the whole of it, which the load strikes. */
    static WaterSettled fromState(double[] s) {
        if (s == null || s.length < 3 || s.length % 2 == 0) return null;
        for (double v : s) if (!Double.isFinite(v)) return null;
        Map<Integer, Double> each = new LinkedHashMap<>();
        for (int i = 3; i < s.length; i += 2) each.put((int) s[i], s[i + 1]);
        return new WaterSettled(s[0], s[1], s[2], each);
    }
}
