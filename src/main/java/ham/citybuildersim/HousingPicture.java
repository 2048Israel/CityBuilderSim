package ham.citybuildersim;

import ham.citybuildersim.HousingView.Form;
import ham.citybuildersim.HousingView.Home;
import ham.citybuildersim.HousingView.Tenure;
import ham.citybuildersim.HousingView.View;
import ham.citybuildersim.RefineryView.Align;
import ham.citybuildersim.RefineryView.Box;
import ham.citybuildersim.RefineryView.Face;
import ham.citybuildersim.RefineryView.Line;
import ham.citybuildersim.RefineryView.Place;
import ham.citybuildersim.RefineryView.Words;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The city's homes laid out as a picture, to scale (REU1): a row for each residential form standing or on site, its building's
 * pictogram and its name, and one bar of its homes to the city's one scale, split by who holds them and whether anyone lives
 * there, what of each part is listed for sale hatched inside it, and what is on site dashed after it; the shared parking bays
 * as S = I + L + V beside the private bays and the cars with no bay; and a legend with every part's count. Under it the
 * strip's cells (the market, who is left out, the books, the owners' bills, the common accounts, the parking, the site) and
 * the table of every class of home, all as words.
 *
 * WHY. Jerus asked for Real Estate to have the Industry picture's "pictograms and stuff" (★4, docs/studies/spec-real-estate.md
 * section 8). A tile a home would be a hundred thousand tiles in a big city; the study's rule is aggregate pictograms,
 * proportional and labelled with their counts, never a tile per home or person, with a precise legend. So a form is ONE
 * pictogram and ONE bar whatever its size, every box's width is its count times the picture's scale, and every count it
 * stands for is written beside it.
 *
 * Pure: it lays out HousingView's figures and computes none (a sum for a scale's widest bar is the only arithmetic), as
 * IndustryPicture does; ui/SectorScreen paints it with the materials' painter. HousingViewCheck holds both.
 */
public final class HousingPicture {

    private HousingPicture() { }

    /* ----- the parts and their colours (the legend's order) ----- */

    /** The parts a form's bar is split into, in the order they are drawn, left to right. */
    public enum Part {
        /** Homes their owners live in (HousingInventory's HOUSEHOLD titles, occupied). */
        OWNER_LIVED("lived in by their owners", "#4fb3a9"),
        /** Homes households own that stand empty. */
        OWNER_EMPTY("owned by households, empty", "#2c6b66"),
        /** Homes an estate or a leaver holds and must sell (the ESTATE and OUTBOUND titles). */
        MUST_SELL("held by estates and leavers", "#c9a227"),
        /** Real Estate's homes, let. */
        LET("Real Estate's, let", "#5b8def"),
        /** Real Estate's homes, empty. */
        EMPTY("Real Estate's, empty", "#3a4a63");

        public final String words, colour;

        Part(String words, String colour) {
            this.words = words;
            this.colour = colour;
        }

        /** The homes of this part in a holding's figures. */
        public double of(Tenure realEstate, Tenure household, Tenure mustSell) {
            return switch (this) {
                case OWNER_LIVED -> household.occupied();
                case OWNER_EMPTY -> household.vacant();
                case MUST_SELL -> mustSell.owned();
                case LET -> realEstate.occupied();
                case EMPTY -> realEstate.vacant();
            };
        }

        /** ...and what of it is listed for sale: the occupied listings inside a lived-in or let part, the vacant ones inside an empty one. */
        public double listed(Tenure realEstate, Tenure household, Tenure mustSell) {
            return switch (this) {
                case OWNER_LIVED -> household.listedOccupied();
                case OWNER_EMPTY -> household.listedVacant();
                case MUST_SELL -> mustSell.listed();
                case LET -> realEstate.listedOccupied();
                case EMPTY -> realEstate.listedVacant();
            };
        }

        public double of(Form f) { return of(f.realEstate(), f.household(), f.mustSell()); }
        public double listed(Form f) { return listed(f.realEstate(), f.household(), f.mustSell()); }
        public double of(View v) { return of(v.realEstate(), v.household(), v.mustSell()); }
        public double listed(View v) { return listed(v.realEstate(), v.household(), v.mustSell()); }
    }

    /** The dashed outline of what is on site, and the hatching of what is listed (in each part's own colour). */
    public static final String ON_SITE = "#8a9bb0";

    /** The parking bars' parts: S = I + L + V, then the cars with no bay; the private bays used and not. */
    public static final String INCLUDED = "#7e6bd6", LEASED = "#5b8def", FREE = "#3a4a63", UNSERVED = "#e0714f",
            PRIVATE_USED = "#4fb3a9", PRIVATE_FREE = "#2c6b66";

    /* ----- the geometry ----- */

    /** A form's row, px; its bar's height; its pictogram's size. */
    public static final double ROW = 30, BAR = 14, ICON = 22;

    /** Where a row's bar starts (its pictogram and name stand left of it), and the room kept right of the widest bar for its count. */
    public static final double BAR_X = 230, COUNT_ROOM = 170;

    /** The picture's top and bottom margins, the gap over the parking and over the legend, a legend line. */
    public static final double TOP = 8, BOTTOM = 8, GAP = 14, LEGEND_LINE = 18;

    /** The least the picture is drawn at: a bar needs some room right of the names. */
    public static final double LEAST_WIDTH = BAR_X + COUNT_ROOM + 120;

    /** The words' size and the names' and the counts'. */
    static final double NAME_SIZE = 11, COUNT_SIZE = 10.5, LEGEND_SIZE = 10.5;

    /** Keys: a form's pictogram ("form:" and its template id, which the screen draws by BuildingLook), the parking's ("parking"). */
    public static String formKey(int recipe) { return "form:" + recipe; }
    public static final String PARKING = "parking";

    /** A part's box of a form, by key (for a check to find): "part:<recipe>:<PART>", its listed share "listed:<recipe>:<PART>", what is on site "site:<recipe>". */
    public static String partKey(int recipe, Part p) { return "part:" + recipe + ":" + p; }
    public static String listedKey(int recipe, Part p) { return "listed:" + recipe + ":" + p; }
    public static String siteKey(int recipe) { return "site:" + recipe; }
    /** The parking's boxes: "bays:I", "bays:L", "bays:V", "bays:unserved", "bays:private-used", "bays:private-free". */
    public static String baysKey(String part) { return "bays:" + part; }

    /** The picture of `v` at a width (pure): its height is its own (a row a form, the parking's two, the legend's lines). Empty when nothing stands or is on site. */
    public static IndustryPicture.Picture picture(View v, double width) {
        width = Math.max(LEAST_WIDTH, width);
        List<Box> boxes = new ArrayList<>();
        List<Line> lines = new ArrayList<>();
        List<IndustryPicture.Mark> marks = new ArrayList<>();
        List<Words> words = new ArrayList<>();
        List<Place> places = new ArrayList<>();
        if (!v.drawn()) return new IndustryPicture.Picture(width, 0, 0, "homes", List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

        double widest = 0;
        for (Form f : v.forms()) widest = Math.max(widest, f.homes() + f.onSiteHomes());
        double room = width - BAR_X - COUNT_ROOM;
        double scale = widest > 0 ? room / widest : 0;
        double y = TOP;
        for (Form f : v.forms()) {
            double mid = y + ROW / 2, top = mid - BAR / 2;
            marks.add(new IndustryPicture.Mark(IndustryPicture.Icon.WORKS, formKey(f.recipe()), 0, mid - ICON / 2, ICON, RefineryView.TEXT_2));
            words.add(new Words(f.name(), ICON + 8, mid - 1, Face.SANS_MEDIUM, NAME_SIZE, RefineryView.TEXT, Align.START, BAR_X - ICON - 14, false));
            words.add(new Words(buildingsWords(f), ICON + 8, mid + 11, Face.SANS, 9.5, RefineryView.TEXT_3, Align.START, BAR_X - ICON - 14, false));
            // The name's room says the catalogue's one building under the pointer: a box with no fill.
            boxes.add(new Box(0, y + 1, BAR_X - 8, ROW - 2, RefineryView.GROUND, 0, null, false, false, 0, catalogueWords(f)));
            double x = BAR_X;
            for (Part p : Part.values()) {
                double n = p.of(f), w = n * scale;
                if (!(n > HousingView.DUST)) continue;
                boxes.add(new Box(x, top, w, BAR, p.colour, 1, null, false, false, 0, partTip(f.name(), p, n, p.listed(f))));
                places.add(new Place(partKey(f.recipe(), p), x, top, w, BAR));
                double listed = p.listed(f);
                if (listed > HousingView.DUST) {
                    // ...what of it is listed: hatched inside the part, at its right end, never a door more than the part holds.
                    double lw = Math.min(w, listed * scale);
                    boxes.add(new Box(x + w - lw, top, lw, BAR, RefineryView.ON_BAND, .55, null, false, true, 0, partTip(f.name(), p, n, listed)));
                    places.add(new Place(listedKey(f.recipe(), p), x + w - lw, top, lw, BAR));
                }
                x += w;
            }
            if (f.onSiteHomes() > HousingView.DUST) {
                double w = f.onSiteHomes() * scale;
                boxes.add(new Box(x, top, w, BAR, ON_SITE, .12, ON_SITE, true, false, 0, siteTip(f)));
                places.add(new Place(siteKey(f.recipe()), x, top, w, BAR));
                x += w;
            }
            Words count = new Words(count(f.homes()) + " homes", x + 6, mid + 4, Face.MONO, COUNT_SIZE, RefineryView.TEXT_2, Align.START,
                    width - x - 6, false, f.onSiteHomes() > HousingView.DUST
                    ? Words.run(" + " + count(f.onSiteHomes()) + " on site", Face.MONO, COUNT_SIZE, RefineryView.TEXT_3) : null);
            words.add(count);
            y += ROW;
        }

        // The parking: the shared bays, S = I + L + V, with the cars that found none after them; the private bays under it.
        HousingView.Parked pk = v.parking();
        if (pk.supply() > HousingView.DUST || pk.privateBays() > HousingView.DUST || pk.unserved() > HousingView.DUST) {
            y += GAP;
            words.add(new Words(PARKING_HEAD, 0, y + 9, Face.SANS_STRONG, 9.5, RefineryView.TEXT_3, Align.START, width, false));
            y += 12;
            double pwidest = Math.max(pk.supply() + pk.unserved(), pk.privateBays());
            double ps = pwidest > 0 ? room / pwidest : 0;
            double mid = y + ROW / 2, top = mid - BAR / 2;
            marks.add(new IndustryPicture.Mark(IndustryPicture.Icon.WORKS, PARKING, 0, mid - ICON / 2, ICON, RefineryView.TEXT_2));
            words.add(new Words("Shared bays", ICON + 8, mid + 4, Face.SANS_MEDIUM, NAME_SIZE, RefineryView.TEXT, Align.START, BAR_X - ICON - 14, false));
            double x = BAR_X;
            x = bays(boxes, places, x, top, ps, pk.included(), INCLUDED, "I", "included with their homes, reserved");
            x = bays(boxes, places, x, top, ps, pk.leased(), LEASED, "L", "let separately");
            x = bays(boxes, places, x, top, ps, pk.vacant(), FREE, "V", "free");
            if (pk.unserved() > HousingView.DUST) {
                double w = pk.unserved() * ps;
                boxes.add(new Box(x, top, w, BAR, UNSERVED, .15, UNSERVED, true, false, 0, count(pk.unserved()) + " cars with no bay they could take"));
                places.add(new Place(baysKey("unserved"), x, top, w, BAR));
                x += w;
            }
            words.add(new Words(sharedWords(pk), x + 6, mid + 4, Face.MONO, COUNT_SIZE, RefineryView.TEXT_2, Align.START, width - x - 6, false));
            y += ROW;
            if (pk.privateBays() > HousingView.DUST) {
                mid = y + ROW / 2;
                top = mid - BAR / 2;
                words.add(new Words("Private bays", ICON + 8, mid + 4, Face.SANS_MEDIUM, NAME_SIZE, RefineryView.TEXT, Align.START, BAR_X - ICON - 14, false));
                x = BAR_X;
                x = bays(boxes, places, x, top, ps, pk.privateUsed(), PRIVATE_USED, "private-used", "private bays in use");
                x = bays(boxes, places, x, top, ps, Math.max(0, pk.privateBays() - pk.privateUsed()), PRIVATE_FREE, "private-free", "private bays empty");
                words.add(new Words(count(pk.privateBays()) + " bays, " + count(pk.privateUsed()) + " in use", x + 6, mid + 4, Face.MONO,
                        COUNT_SIZE, RefineryView.TEXT_2, Align.START, width - x - 6, false));
                y += ROW;
            }
        }

        // The legend: every part's swatch and its count over the city, flowed across the width.
        y += GAP;
        double lx = 0;
        List<Legend> legend = legend(v);
        for (Legend l : legend) {
            Words w = new Words(l.words() + " " + count(l.count()), 0, 0, Face.SANS, LEGEND_SIZE, RefineryView.TEXT_2, Align.START, width, false);
            double wide = 14 + IndustryPicture.widthOf(w) + 18;
            if (lx > 0 && lx + wide > width) {
                lx = 0;
                y += LEGEND_LINE;
            }
            boxes.add(new Box(lx, y + 2, 10, 10, l.colour(), l.dashed() ? .12 : 1, l.dashed() ? l.colour() : null, l.dashed(), l.hatched(), 2, null));
            words.add(new Words(w.text(), lx + 14, y + 11, Face.SANS, LEGEND_SIZE, RefineryView.TEXT_2, Align.START, wide - 14, false));
            lx += wide;
        }
        y += LEGEND_LINE + BOTTOM;
        return new IndustryPicture.Picture(width, y, scale, "homes", List.of(), List.copyOf(boxes), List.of(), List.copyOf(lines),
                List.copyOf(marks), List.copyOf(words), List.copyOf(places));
    }

    /** The heading over the parking's bars. */
    public static final String PARKING_HEAD = "PARKING · SHARED BAYS S = I + L + V, AND THE CARS WITH NONE";

    private static double bays(List<Box> boxes, List<Place> places, double x, double top, double scale, double n, String colour,
                               String key, String words) {
        if (!(n > HousingView.DUST)) return x;
        double w = n * scale;
        boxes.add(new Box(x, top, w, BAR, colour, 1, null, false, false, 0, count(n) + " bays " + words));
        places.add(new Place(baysKey(key), x, top, w, BAR));
        return x + w;
    }

    /** One line of the legend: a part's colour and how it is drawn, its words, and its count over the city. */
    public record Legend(String colour, boolean hatched, boolean dashed, String words, double count) { }

    /** The legend: the five parts, what of them is listed, and what is on site, each with its city count. */
    public static List<Legend> legend(View v) {
        List<Legend> out = new ArrayList<>();
        for (Part p : Part.values()) out.add(new Legend(p.colour, false, false, p.words, p.of(v)));
        double listed = 0;
        for (Part p : Part.values()) listed += p.listed(v);
        out.add(new Legend(RefineryView.TEXT_3, true, false, "of these, listed for sale (hatched)", listed));
        out.add(new Legend(ON_SITE, false, true, "on site (dashed)", v.onSiteHomes()));
        return out;
    }

    /* ----- the words ----- */

    /** A count of homes, bays or households: whole with its thousands from ten up, to a tenth below ten, since the model trades and lists
     *  parts of a home; a part under a tenth reads as under a tenth, never as none. */
    public static String count(double n) {
        if (!Double.isFinite(n)) return "—";
        double a = Math.abs(n);
        if (a <= HousingView.DUST) return "0";
        if (a < .1) return (n < 0 ? "-" : "") + "<0.1";
        if (a >= 10) return String.format("%,.0f", n);
        String s = String.format("%.1f", n);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    /** Money as the screens write it. */
    public static String money(double thousands) {
        return IndustryView.money(thousands);
    }

    /** A form's buildings: "31 buildings of 40 homes" (the doors one building holds), and those on site. */
    public static String buildingsWords(Form f) {
        long doors = 0;
        for (Home h : f.classes()) doors += h.perBuilding();
        String b = String.format("%,d building%s of %,d home%s", f.buildings(), f.buildings() == 1 ? "" : "s", doors, doors == 1 ? "" : "s");
        return f.onSite() > 0 ? b + String.format(", %,d on site", f.onSite()) : b;
    }

    /** What the catalogue says one building of a form takes (actual, not a quote): under the pointer over its name. */
    public static String catalogueWords(Form f) {
        StringBuilder s = new StringBuilder(f.name()).append(" (").append(f.code()).append(", ").append(f.floors())
                .append(f.floors() == 1 ? " floor" : " floors").append("): one building costs ").append(money(f.cash()))
                .append(String.format(", %,d points of work and %,d of materials to build; it keeps %,d staff and uses %,d kW and %,.0f of water a month.",
                        f.points(), f.materials(), f.staff(), f.power(), f.water()));
        s.append(" Its homes:");
        for (Home h : f.classes()) s.append(' ').append(h.perBuilding()).append(" x ").append(classWords(h)).append(';');
        s.setLength(s.length() - 1);
        return s.append('.').toString();
    }

    /** A class in words: "2 bedrooms, 78 m², quality 1.10, for 4". */
    public static String classWords(Home h) {
        String beds = h.bedrooms() == 0 ? "studio" : h.bedrooms() + (h.bedrooms() == 1 ? " bedroom" : " bedrooms");
        return String.format("%s, %,.0f m², quality %.2f, for %d", beds, h.area(), h.quality(), h.capacity());
    }

    static String partTip(String form, Part p, double n, double listed) {
        return form + ": " + count(n) + " homes " + p.words + (listed > HousingView.DUST ? ", " + count(listed) + " of them listed for sale" : "");
    }

    static String siteTip(Form f) {
        return f.name() + ": " + count(f.onSiteHomes()) + " homes on site in " + String.format("%,d", f.onSite())
                + (f.onSite() == 1 ? " building" : " buildings") + ", not yet homes";
    }

    /** The shared bays' count: "S 1,200 = I 400 + L 600 + V 200", and the cars with no bay. */
    public static String sharedWords(HousingView.Parked p) {
        String s = "S " + count(p.supply()) + " = I " + count(p.included()) + " + L " + count(p.leased()) + " + V " + count(p.vacant());
        return p.unserved() > HousingView.DUST ? s + "; " + count(p.unserved()) + " cars with none" : s;
    }

    /** The card's heading. */
    public static String headWords(View v) {
        return "THE HOMES";
    }

    /** Under the heading: the city's homes, buildings and what is on site, from the forms' sums. */
    public static String subWords(View v) {
        if (!v.drawn()) return "No home stands or is on site.";
        return String.format("%s homes in %,d buildings of %d forms", count(v.homes()), v.buildings(), v.forms().size())
                + (v.onSite() > 0 ? String.format("; %s more on site in %,d", count(v.onSiteHomes()), v.onSite()) : "");
    }

    /** The scale: "1 px = 12 homes". */
    public static String scaleWords(IndustryPicture.Picture p) {
        if (!(p.scale() > 0)) return "";
        double per = 1 / p.scale();
        return per >= 10 ? String.format("1 px = %,.0f homes", per) : String.format("1 px = %.1f homes", per);
    }

    /** Why nothing is drawn. */
    public static String emptyWords(View v) {
        return "No home stands or is on site in the city yet: the picture draws each form's homes once one is built or begun.";
    }

    /* ----- the strip's cells ----- */

    /** The strip's heading and its words. */
    public static final String STRIP_HEAD = "THIS MONTH, BY WHO PAYS AND WHO WAITS";
    public static final String STRIP_WORDS = "every figure the model's own; a bar's parts in the picture's colours";
    /** The strip's cells a row on the wide page: all eight in one row left each too narrow for its lines' words and figures. */
    public static final int STRIP_ACROSS = 4;

    /** The cells under the picture: the market, those left out, the landlord's books, the owners' bills, the common accounts, the parking, the site. */
    public static List<IndustryPicture.Cell> strip(View v) {
        List<IndustryPicture.Cell> out = new ArrayList<>();
        out.add(marketCell(v));
        out.add(listingsCell(v));
        out.add(leftCell(v));
        out.add(booksCell(v));
        out.add(billsCell(v));
        out.add(commonCell(v));
        out.add(parkingCell(v));
        out.add(siteCell(v));
        return out;
    }

    static IndustryPicture.Row row(String label, String figure) { return new IndustryPicture.Row(label, figure, false); }
    static IndustryPicture.Row hot(String label, String figure, boolean hot) { return new IndustryPicture.Row(label, figure, hot); }

    /** Bar segments in proportion to their counts (no bar when they sum to nothing). */
    static List<IndustryPicture.Segment> bar(double[] n, String[] colour) {
        double all = 0;
        for (double x : n) all += Math.max(0, x);
        List<IndustryPicture.Segment> out = new ArrayList<>();
        if (!(all > 0)) return out;
        for (int i = 0; i < n.length; i++) if (n[i] > 0) out.add(new IndustryPicture.Segment(n[i] / all, colour[i], 1, false));
        return out;
    }

    /** The sellers' words in HomeMarket's SELLERS order. */
    public static final String[] SELLER_WORDS = {"from Real Estate", "from estates", "from leavers", "from defaults", "spare homes", "from owners moving"};

    static IndustryPicture.Cell marketCell(View v) {
        HousingView.Sales s = v.sales();
        Tenure re = v.realEstate();
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("Real Estate's homes let", count(re.occupied())));
        rows.add(row("...empty", count(re.vacant())));
        rows.add(row("rent billed", money(v.books().rents())));
        rows.add(row("homes sold", count(s.soldHomes()) + " for " + money(s.soldValue())));
        for (int i = 0; i < HousingView.SELLERS; i++)
            if (s.homes().get(i) > HousingView.DUST) rows.add(row("..." + SELLER_WORDS[i], count(s.homes().get(i)) + " for " + money(s.value().get(i))));
        if (s.boughtHomes() > HousingView.DUST) rows.add(row("bought by Real Estate", count(s.boughtHomes()) + " for " + money(s.bought())));
        rows.add(row("closing tax and premiums paid", money(s.paidToTreasury())));
        return new IndustryPicture.Cell("Let and sold", Part.LET.colour,
                bar(new double[]{re.occupied(), re.vacant()}, new String[]{Part.LET.colour, Part.EMPTY.colour}), rows);
    }

    static IndustryPicture.Cell listingsCell(View v) {
        HousingView.Sales s = v.sales();
        // The inventory's listed homes by owner (the hatching's figures), and Real Estate's split into its ordinary lots and its exits.
        double ours = v.realEstate().listed(), theirs = v.mustSell().listed(), owners = v.household().listed(), lots = 0, exits = 0;
        for (HousingView.Listing l : v.listings()) if (HousingView.REAL_ESTATE.equals(l.seller())) { if (l.ordinary()) lots += l.homes(); else exits += l.homes(); }
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("listed by Real Estate", count(ours)));
        rows.add(row("...its lots at the quote", count(lots)));
        rows.add(row("...its exits, marked down unsold", count(exits)));
        rows.add(row("listed by estates and leavers", count(theirs)));
        if (owners > HousingView.DUST) rows.add(row("listed by owners", count(owners)));
        rows.add(row("put up this month", count(s.exitHomesIn() + s.cohortHomesIn())));
        rows.add(row("sold from Real Estate's listings", count(s.exitHomesSold())));
        if (s.exitHomesSold() > HousingView.DUST) rows.add(row("...months they waited, on average", String.format("%.1f", s.exitMonthsSold() / s.exitHomesSold())));
        rows.add(row("asks marked down this month", money(s.markdownExits() + s.markdownCohorts())));
        rows.add(row("markdown a month unsold", String.format("%.1f%%", 100 * s.markdown())));
        return new IndustryPicture.Cell("For sale", Part.MUST_SELL.colour,
                bar(new double[]{ours, theirs, owners}, new String[]{Part.EMPTY.colour, Part.MUST_SELL.colour, Part.OWNER_LIVED.colour}), rows);
    }

    static IndustryPicture.Cell leftCell(View v) {
        HousingView.Left l = v.left();
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("kept their home", count(l.kept())));
        rows.add(row("housed as they need", count(l.suitable())));
        rows.add(hot("housed in a crowded home", count(l.crowded()), l.crowded() > HousingView.DUST));
        rows.add(hot("a free home fits, too dear", count(l.unaffordable()), l.unaffordable() > HousingView.DUST));
        rows.add(hot("no free home of a layout they can take", count(l.noSuitable()), l.noSuitable() > HousingView.DUST));
        rows.add(hot("left with no home", count(l.unplaced()), l.unplaced() > HousingView.DUST));
        rows.add(row("hosted by another household", count(l.hosted())));
        rows.add(row("boarders", count(l.boarders())));
        rows.add(row("households sharing", count(l.sharingGroups())));
        rows.add(hot("people past their home's line", count(l.overcrowdedPeople()), l.overcrowdedPeople() > HousingView.DUST));
        return new IndustryPicture.Cell("Who the month left out", UNSERVED,
                bar(new double[]{l.kept() + l.suitable(), l.crowded(), l.unaffordable() + l.noSuitable() + l.unplaced()},
                        new String[]{Part.OWNER_LIVED.colour, Part.MUST_SELL.colour, UNSERVED}), rows);
    }

    static IndustryPicture.Cell booksCell(View v) {
        HousingView.Books b = v.books();
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("revenue", money(b.revenue())));
        // Lines of their own, not parts of the revenue above them: the statement's revenue holds sales the rent is not (HousingViewCheck 3).
        rows.add(row("rent billed", money(b.rents())));
        for (Map.Entry<String, Double> e : b.parts().entrySet()) rows.add(row(e.getKey(), money(e.getValue())));
        if (Math.abs(b.upkeepAsAgent()) > v.moneyDust()) rows.add(row("billed on as the owners' agent", money(b.upkeepAsAgent())));
        rows.add(row("staff", money(b.payroll())));
        rows.add(row("power", money(b.electricity())));
        rows.add(row("water", money(b.water())));
        rows.add(row("upkeep", money(b.maintenance())));
        rows.add(row("property tax", money(b.propertyTax())));
        rows.add(row("interest", money(b.interest())));
        rows.add(hot("net income", money(b.netIncome()), b.netIncome() < 0));
        rows.add(row("buildings, at book", money(b.buildingsValue())));
        rows.add(row("land, at book", money(b.landValue())));
        return new IndustryPicture.Cell("Real Estate's books", Part.LET.colour, List.of(), rows);
    }

    static IndustryPicture.Cell billsCell(View v) {
        HousingView.Bills b = v.bills();
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("billed", money(b.billed())));
        rows.add(row("paid", money(b.paid())));
        rows.add(row("...mortgage principal", money(b.principal())));
        rows.add(row("...mortgage interest", money(b.interest())));
        rows.add(row("...property tax", money(b.tax())));
        rows.add(row("...common fees", money(b.fees())));
        rows.add(row("...their own costs", money(b.costs())));
        rows.add(hot("unpaid", money(b.unpaid()), b.unpaid() > v.moneyDust()));
        return new IndustryPicture.Cell("What owners paid", Part.OWNER_LIVED.colour,
                bar(new double[]{b.paid(), b.unpaid()}, new String[]{Part.OWNER_LIVED.colour, UNSERVED}), rows);
    }

    static IndustryPicture.Cell commonCell(View v) {
        List<IndustryPicture.Row> rows = new ArrayList<>();
        double owners = 0, ours = 0;
        for (Form f : v.forms()) {
            HousingView.Common c = f.common();
            if (c == null) continue;
            owners += c.ownersDue();
            ours += c.realEstateDue();
            boolean overdue = c.callDue() > v.moneyDust();
            rows.add(hot(f.name() + ", owners " + String.format("%.0f%%", 100 * c.share()),
                    money(c.cash()) + (overdue ? " · owed " + money(c.callDue()) : ""), overdue));
        }
        rows.add(0, row("the month's budget, owners' part", money(owners)));
        rows.add(1, row("...Real Estate's unsold homes' part", money(ours)));
        rows.add(2, row("cash in the accounts", money(v.accountCash())));
        rows.add(3, hot("owed by owners", money(v.accountCall()), v.accountCall() > v.moneyDust()));
        return new IndustryPicture.Cell("Common accounts", Part.OWNER_LIVED.colour,
                bar(new double[]{owners, ours}, new String[]{Part.OWNER_LIVED.colour, Part.EMPTY.colour}), rows);
    }

    static IndustryPicture.Cell parkingCell(View v) {
        HousingView.Parked p = v.parking();
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("shared bays, S", count(p.supply())));
        rows.add(row("...included with homes, I", count(p.included())));
        rows.add(row("...let separately, L", count(p.leased())));
        rows.add(row("...free, V", count(p.vacant())));
        rows.add(row("private bays", count(p.privateBays()) + ", " + count(p.privateUsed()) + " used"));
        rows.add(row("cars wanting a bay", count(p.demand())));
        rows.add(hot("cars with no bay", count(p.unserved()), p.unserved() > HousingView.DUST));
        rows.add(row("leases paid this month", money(p.receipts())));
        rows.add(row("...to Real Estate", money(p.realEstateReceipts())));
        rows.add(row("common parking cash", money(p.commonCash())));
        rows.add(hot("owed on the facilities", money(p.callDue()), p.callDue() > v.moneyDust()));
        return new IndustryPicture.Cell("Parking", INCLUDED,
                bar(new double[]{p.included(), p.leased(), p.vacant(), p.unserved()}, new String[]{INCLUDED, LEASED, FREE, UNSERVED}), rows);
    }

    static IndustryPicture.Cell siteCell(View v) {
        List<IndustryPicture.Row> rows = new ArrayList<>();
        rows.add(row("buildings on site", String.format("%,d", v.onSite())));
        rows.add(row("homes on site", count(v.onSiteHomes())));
        double m = v.books().monthsOnSite();
        rows.add(row("months of work on site", Double.isFinite(m) ? String.format("%.1f", m) : "—"));
        rows.add(row("buildings standing", String.format("%,d", v.buildings())));
        return new IndustryPicture.Cell("On site", ON_SITE,
                bar(new double[]{v.homes(), v.onSiteHomes()}, new String[]{Part.LET.colour, ON_SITE}), rows);
    }

    /* ----- the table of every class ----- */

    /** The table's columns. */
    public static final List<String> TABLE_HEADS = List.of("form · home", "homes", "on site", "owners'", "let", "empty", "listed",
            "rent", "let now", "for sale at", "last sale", "owner's fee");

    /** A line of the table: a form's (its sums and its catalogue) or one of its classes'. */
    public record TableLine(String key, boolean form, List<String> cells) { }

    /** Every form's line and its classes' under it. */
    public static List<TableLine> table(View v) {
        List<TableLine> out = new ArrayList<>();
        for (Form f : v.forms()) {
            Tenure all = f.all(), re = f.realEstate(), hh = f.household(), ms = f.mustSell();
            out.add(new TableLine(formKey(f.recipe()), true, List.of(f.name(), count(f.homes()), count(f.onSiteHomes()),
                    count(hh.owned() + ms.owned()), count(re.occupied()), count(re.vacant()), count(all.listed()), "", "", "", "", "")));
            for (Home h : f.classes()) out.add(classLine(h));
        }
        return out;
    }

    static TableLine classLine(Home h) {
        Tenure re = h.realEstate(), all = h.all();
        double owners = h.household().owned() + h.mustSell().owned();
        return new TableLine("class:" + h.key().recipe() + ":" + h.id(), false, List.of(
                "  " + classWords(h), count(h.homes()), count(h.onSite()), count(owners), count(re.occupied()), count(re.vacant()),
                count(all.listed()),
                h.rent() > 0 ? money(h.rent()) : h.rentAsk() > 0 ? "ask " + money(h.rentAsk()) : "—",
                h.let() > HousingView.DUST ? count(h.let()) : h.rentStale() > 0 ? staleWords(h.rentStale()) : "—",
                h.quote() > 0 ? money(h.quote()) : "—",
                h.lastSale() > 0 ? money(h.lastSale()) + (h.sold() > HousingView.DUST ? ", " + count(h.sold()) + " now" : ", " + staleWords(h.saleStale())) : "—",
                h.charge().fee() > 0 ? money(h.charge().fee()) : "—"));
    }

    /** "3 mo ago". */
    public static String staleWords(int months) {
        return months <= 0 ? "now" : months + " mo ago";
    }

    /* ----- the listings ----- */

    /** The most rows of listings the page writes; the rest are summed in one line. */
    public static final int LISTINGS_MOST = 12;

    /** The listings as lines: seller, form and class, homes, ask and months listed; past LISTINGS_MOST one line sums the rest. */
    public static List<String> listingLines(View v) {
        List<String> out = new ArrayList<>();
        List<HousingView.Listing> ls = v.listings();
        for (int i = 0; i < ls.size() && i < LISTINGS_MOST; i++) {
            HousingView.Listing l = ls.get(i);
            out.add(l.ordinary()
                    ? String.format("%s · %s %s · %s homes at the quote, %s, listed this month", l.seller(), l.form(), l.id(), count(l.homes()), money(l.ask()))
                    : String.format("%s · %s %s · %s homes at %s, %d mo listed", l.seller(), l.form(), l.id(), count(l.homes()),
                    l.ask() > 0 ? money(l.ask()) : "the quote", l.age()));
        }
        if (ls.size() > LISTINGS_MOST) {
            double rest = 0;
            for (int i = LISTINGS_MOST; i < ls.size(); i++) rest += ls.get(i).homes();
            out.add(String.format("and %,d more rows: %s homes", ls.size() - LISTINGS_MOST, count(rest)));
        }
        return out;
    }
}
