package ham.citybuildersim.ui;

import ham.citybuildersim.ChartModel;
import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.DecisionLog;
import ham.citybuildersim.Formats;
import ham.citybuildersim.GameLog;
import ham.citybuildersim.ResearchView;
import ham.citybuildersim.YearBook;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleFunction;
import java.util.function.DoubleUnaryOperator;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/**
 * A chart of months (0.7.23): lines over a window the player drags, wheels
 * and ranges through, years on its axis, recessions named on their bands,
 * the episodes on a lane under it, the player's decisions as flags, a
 * crosshair that reads every line, and an overview of the whole history
 * with the window on it - or, small, the same lines and years without the
 * controls, and since 0.7.38 the decisions it is handed on a smaller lane.
 *
 * WHY. Jerus: "in teh graphs you should be able to pan the chart just like
 * yahoo finance does if you get what i mean, and it actually have interactive
 * graph, and like also the crisis labels and all". City History drew a
 * JavaFX LineChart - a node per point, three chips for the window, a month
 * number on the axis that nobody could read as a date, grey bands nothing
 * named - and a LineChart has no pan, no wheel and one y-axis. This draws on
 * a canvas: one pass a frame, every month of a four-thousand-month city
 * without thinning it to keep the node count down, two axes of its own, and
 * the bands, lanes and flags in the same coordinates as the lines.
 *
 * NOTHING HERE IS ARITHMETIC ABOUT THE CITY. The window, the ticks, the
 * scales, the lanes and the flags are ChartModel's, which ChartCheck holds
 * to, and since 0.7.50 so are the copy of what it is handed that it draws
 * from and the stack's runs and reach (setData(); ChartModel, WHAT A CHART
 * DRAWS FROM); the bands and episodes YearBook's; the decisions the
 * DecisionLog's; each line's values the screen's, in its stored units, with
 * the screen's own formatter to read them. This draws and listens.
 */
final class TimeChart extends VBox {

    /* ----------------------------- the dials ----------------------------- */

    /** How wide a y-axis's labels are held. */
    static final double AXIS_W = 64;

    /** The margin on a side with no axis. */
    static final double NO_AXIS_W = 14;

    /** The row above the plot that recessions' names sit in. */
    static final double BAND_ROW = 20;

    /** The row under the plot that the years sit in. */
    static final double TIME_ROW = 20;

    /** One row of the episode lane. */
    static final double EPISODE_ROW = 18;

    /** The decision lane. */
    static final double FLAG_ROW = 24;

    /** ...on a small chart handed decisions (0.7.38): the same lane, smaller. */
    static final double SMALL_FLAG_ROW = 18;

    /** The overview strip under the lanes. */
    static final double OVERVIEW = 52;

    /** How close, in pixels, the pointer must be to the overview window's edge to take it. */
    static final double HANDLE = 7;

    /** A flag closer than this many pixels to the first of the group before it is drawn in that group, as one flag with the count. */
    static final double FLAG_GAP = 16;

    /**
     * No word a chart draws on its plot - a flag's, a mark's, a band's name - stands nearer than this to the plot's left or right
     * edge (UXE1; Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is unprofessional").
     */
    static final double EDGE_PAD = 4;

    /** A flag's words stand this far clear of the next flag, or of the next flag's words turned to its left (UXE1). */
    static final double FLAG_WORDS_GAP = 8;

    /** A flag's pennant is this wide, and its words stand this far from its stem, on the big chart's lane (a small chart's at its own height). */
    static final double PENNANT = 10, WORDS_OFF = 13;

    /** How strongly a recession is shaded: enough to see, not enough to read as a colour. */
    static final double RECESSION_SHADE = .10;

    /** How far a press may wander and still be a click rather than a drag. */
    static final double DRAG_SLOP = 3;

    /** How long the window must rest before the page under the chart is redrawn for it, in milliseconds. */
    static final double SETTLE_MS = 280;

    /** The card's widest. */
    static final double CARD_W = 300;

    /** A wheel notch, in the pixels JavaFX reports it as. */
    static final double NOTCH = 40;

    /** Which node owns the wheel: the window's page-scroll filter leaves a wheel over this alone (UserInterface). */
    static final String WHEEL_OWNER = "TimeChart.wheel";

    /** How far above and below its own box the chart's clip reaches (0.7.40): it cuts the sides only. */
    static final double OVERHANG = 2000;

    /** The gap between two panes on a big chart (UX23-C): the lower pane's title stands in it, clear of both panes' end figures. */
    static final double PANE_GAP = 30;

    /** The gap between two panes on a small chart, which titles none: room for the tick words, centred on their ticks, at the foot of one pane and the head of the next (6 let the central bank's "$0" and "$1M" overlap). */
    static final double SMALL_PANE_GAP = 14;

    /** The first pane's height against each other pane's: it carries both axes and, on City History, the layers. */
    static final double FIRST_PANE_WEIGHT = 2;

    /** The least height a pane keeps while the gaps between panes can make room for it. */
    static final double MIN_PANE_H = 12;

    /* ------------------------- what it is handed ------------------------- */

    /**
     * One line: its key and name, its colour, the axis it reads against (0
     * left, 1 right), its values in their stored units aligned to the months,
     * what turns a stored value into the axis's units, how a stored value is
     * read out, and what the legend says its unit is.
     */
    record Line(String key, String label, String colour, int side, double[] values,
                DoubleUnaryOperator toPlot, DoubleFunction<String> reads, String unitWords, boolean dashed,
                String unit, Axis axis, boolean ruled) {
        /** ...as every line was until UX23-C: on the side the screen gave it, read against that side's axis. */
        Line(String key, String label, String colour, int side, double[] values,
             DoubleUnaryOperator toPlot, DoubleFunction<String> reads, String unitWords, boolean dashed) {
            this(key, label, colour, side, values, toPlot, reads, unitWords, dashed, null, null, false);
        }

        /** ...drawn solid, as every line was until 0.7.45. */
        Line(String key, String label, String colour, int side, double[] values,
             DoubleUnaryOperator toPlot, DoubleFunction<String> reads, String unitWords) {
            this(key, label, colour, side, values, toPlot, reads, unitWords, false);
        }

        /** The same line drawn dashed (0.7.45): what people expect beside what happened. */
        Line asDashed() { return new Line(key, label, colour, side, values, toPlot, reads, unitWords, true, unit, axis, ruled); }

        /**
         * The same line laid by the own-pane rule (UX23-C; ChartModel.lay()): in this unit, read against
         * this axis wherever the rule puts it - City History's lines and every line the picker adds. A
         * screen's own lines stay on the side it gave them until the player moves one from its chip.
         */
        Line ruled(String unit, Axis axis) {
            return new Line(key, label, colour, side, values, toPlot, reads, unitWords, dashed, unit, axis, true);
        }

        /** The same line with its own copy of its values, exactly n months long (0.7.50; ChartModel.aligned()). */
        Line alignedTo(int n) {
            return new Line(key, label, colour, side, ChartModel.aligned(values, n), toPlot, reads, unitWords, dashed, unit, axis, ruled);
        }

        /** What the own-pane rule compares: its unit, or for a screen's own line the side it was given. */
        String unitKey() { return unit != null ? unit : "side " + side; }
    }

    /** One series the picker offers (HistoryScreen.TRACES): its key, its name, the group it is listed in, and its unit. */
    record Pick(String key, String label, String group, String unit) { }

    /** A topic, a preset that fills a chart's picker (HistoryScreen.PRESETS): its name, its line, and its lines' keys. */
    record Topic(String name, String blurb, List<String> keys) { }

    /**
     * Where a chart's picker finds its series (UX23-C): every series the history keeps, City History's
     * topics, a series as a line on a chart drawn over some months, and the full-size view a small chart
     * opens. HistoryScreen is the one; a chart handed none has no "+ a series" and no full-size view.
     */
    interface Source {
        /** Every series the picker offers, in its groups' order. */
        List<Pick> catalogue();

        /** The topics, each a preset that fills the picker. */
        List<Topic> topics();

        /** The series with this key as a line laid by the own-pane rule, aligned to these months, in this colour; null for none. */
        Line line(String key, String colour, List<Integer> months);

        /** A series' area, the colour it is drawn in first (Palette.lineColours()). */
        String area(String key);

        /** Lays this pane over the window under its header, its clock line kept on the clock; `leave` is called with true on Esc. */
        void openFull(Region pane, Label clock, java.util.function.Consumer<Boolean> leave);

        /** Takes the pane off the window, and redraws the page under it when asked. */
        void closeFull(boolean redraw);
    }

    /** What a gridline says: from its value, the step between two of them, and the largest on its axis, whose unit every one of them takes (UX8). */
    interface Tick { String says(double v, double step, double top); }

    /** One value axis: what a gridline says; and whether it starts at zero. */
    record Axis(Tick tick, boolean fromZero) { }

    /** Layers stacked from zero under the first line (GDP in layers, 0.7.6): their values, names and colours. */
    record Stack(double[][] layers, String[] names, String[] colours, DoubleUnaryOperator toPlot,
                 DoubleFunction<String> reads) {
        /** The same stack with its own copy of every layer, exactly n months long (0.7.50; ChartModel.aligned()). */
        Stack alignedTo(int n) {
            return new Stack(ChartModel.aligned(layers == null ? new double[0][] : layers, n),
                    names == null ? new String[0] : names.clone(), colours == null ? new String[0] : colours.clone(),
                    toPlot, reads);
        }

        /** Layer p's name, or nothing for a layer handed no name. */
        String name(int p) { return p < names.length ? names[p] : ""; }

        /** Layer p's colour, or the muted ink for a layer handed none. */
        String colour(int p) { return p < colours.length ? colours[p] : Palette.TEXT_3; }
    }

    private final ChartModel window;
    private final Set<String> hidden;
    private final boolean main;

    /**
     * What the player has made of this chart (UX23-C; ChartModel.Setup): the lines added, where each goes,
     * the index, the picker - by the chart's key for the session, or this chart's own for one made without.
     */
    private final ChartModel.Setup setup;
    /** The chart's key, or null for one made without (its setup lives and goes with it). */
    private final String key;
    /** Where the picker finds its series, or null: no "+ a series", no full-size view. */
    private Source source;

    /**
     * What the picker reads and toggles: the setup's added lines, or (City History's, picks()) the
     * screen's own picks, which are every line it draws.
     */
    private java.util.function.Supplier<java.util.Collection<String>> picked;
    private java.util.function.Consumer<String> toggle;
    private java.util.function.Consumer<List<String>> fill;

    /** The lines as the screen handed them, before the picker's are added: what a full-size twin is handed in turn. */
    private List<Line> handed = List.of();
    /** Everything setData() was last handed but the lines, for the twin: {left, right, log, stack, bands, episodes, flags, marks, empty}. */
    private Object[] handedRest;

    private List<Integer> months = List.of();

    /**
     * How many of the months, from the first, are folded years (0.7.55;
     * HistorySave.yearlyPoints()): each drawn at its year's last month, as
     * the history keeps it, and read in the crosshair as its year. 0 for a
     * chart that is never handed a history that old.
     */
    private int yearly;
    private List<Line> lines = List.of();
    private Axis left, right;
    private boolean log;
    private Stack stack;
    private List<YearBook.Band> bands = List.of();
    private List<YearBook.Episode> episodes = List.of();
    private int[] lanes = new int[0];
    private List<ChartModel.Flag> flags = List.of();
    /** What the model did on its own that a line answers to (0.7.45: the basket's links), drawn over the plot on the big chart. */
    private List<ChartModel.Mark> marks = List.of();
    private String emptySays = "";

    /**
     * A word the last frame drew on the plot or its lanes (UXE1): what it belongs to ("flag", "mark", "band"), the words drawn
     * ("" for a flag drawn bare) and the whole they say, the x of its flag's stem, mark or band, and its box on the canvas (a bare
     * flag's: at its stem, its whole words' width, no height).
     */
    record Drawn(String what, String text, String whole, double at, double x, double y, double w, double h) { }
    /**
     * The last frame's words, cleared at each paint: what DrawnEdgeCheck reads (ui.EdgeBench), never what the chart draws from. Kept
     * as drawn, at the baseline in the font, and measured only when read (drawnWords()): a frame pays nothing for the check.
     */
    private final List<Said> drawn = new ArrayList<>();
    /** A word as a frame drew it: at its baseline y, in its font; a bare flag's in none, its box its whole words' width `w` there. */
    private record Said(String what, String text, String whole, double at, double x, double y, double w, Font f) { }
    /** The months of the flags whose pennant the last frame turned to the left (drawFlags()): the hover reaches their tips (itemAt()). */
    private final java.util.Set<Integer> turnedFlags = new java.util.HashSet<>();
    /** The mark's word's width in the font it was last measured in: the word never changes, so it is measured once per font. */
    private Font markFont;
    private double markWidth;

    /* ------------------------- how it is laid (UX23-C) ------------------------- */

    /**
     * Where each line is drawn, the own-pane rule's answer (ChartModel.lay()): its pane and its side;
     * null for a hidden line, and null as a whole until first laid. Laid again at each frame but while a
     * drag is in hand, so a pane does not come and go under the pointer.
     */
    private ChartModel.Lay[] lays;
    /** Each line rebased to 100 at the window's start while the index is on (ChartModel.indexed()); null for a line that cannot be, and all null with the index off. */
    private double[][] idx = new double[0][];
    /** How far each line moved in the window when last laid, in its axis's units (NaN for none): what lay() was handed. */
    private double[] moves = new double[0];

    /** One pane as drawn: its top, its height, and its two scales (null for a side with nothing on it). */
    private record PaneAt(double y, double h, ChartModel.Scale[] scale) {
        double bottom() { return y + h; }
    }

    /** The panes of the last frame, the first at the top. */
    private PaneAt[] panes = new PaneAt[0];

    /* ------------------------------ its nodes ------------------------------ */

    /** Not private: KeptBench fires the pointer's moves on it (KeptCheck's crosshair). */
    final Canvas plot = new Canvas();
    /** Not private: ChartBench drags a span on it. */
    final Canvas strip = new Canvas();
    private final Pane over = new Pane();
    /** Not private: ChartBench reads the cursor's card. */
    final VBox card = new VBox(2);
    /** Not private: KeptBench puts the kept chips back after a page is built new. */
    final FlowPane legend = new FlowPane(6, 6);
    final HBox ranges = new HBox(2);
    private final HBox lead = new HBox(10);
    private final Label fullButton = new Label();
    private final Label spanSays = new Label();
    private final Label hint = new Label();
    private final HBox toolbar;
    /**
     * The legend's chips and the range buttons, kept from one setData() to the next (study UP4, KP1):
     * a chip under the pointer is not made again every month, so it keeps its hover and its tooltip.
     * The chart's own pool, not the page's: the chart outlives the page's draws. Not final: KeptBench swaps it
     * for an empty one to build a page new.
     */
    Kept.Pool chipPool = new Kept.Pool();

    /* ------------------------------ geometry ------------------------------ */

    private double width = 760, plotH = 380;
    private double plotLeft, plotRight, top;

    /* ---------------------------- interaction ---------------------------- */

    private double hoverX = Double.NaN, hoverY = Double.NaN;
    private Object pinned;
    private double pinnedX;
    private double pressX = Double.NaN, pressY;
    private double pressLo, pressHi, pressMonth;
    private boolean dragging;
    /** What a press on the overview holds: 0 nothing, 1 the window, 2 its left handle, 3 its right, 4 a span from outside it (UX23-C). */
    private int stripMode;
    /** Where a span's press was, and whether it has become a drag yet (a click without one centres). */
    private double stripPressX;
    private boolean spanned;
    private boolean full;
    private final List<Runnable> followers = new ArrayList<>();
    private Runnable onSettled, onFullScreen;
    private final javafx.animation.PauseTransition settle =
            new javafx.animation.PauseTransition(javafx.util.Duration.millis(SETTLE_MS));

    /**
     * @param window the window of months it shows - shared with the charts that follow it
     * @param hidden the keys of lines the legend has switched off - shared with the screen, so a redraw keeps them
     * @param main   the big chart: the controls, both lanes, the overview, and pan and zoom (a small
     *               one draws the decision lane alone, and only when it is handed flags)
     */
    TimeChart(ChartModel window, Set<String> hidden, boolean main) {
        this(null, null, window, hidden, main);
    }

    /**
     * A keyed chart as a page's draw keeps it (UX23-C): in a scope of its own key, so a chart made for
     * one key is never handed to another's place when the charts on a page change; made once there and
     * found again at every draw (KP5's way). Every screen but City History makes its charts here.
     */
    static TimeChart kept(String key, Source source, ChartModel window, Set<String> hidden, boolean main) {
        return Kept.scope("chart " + key, () -> Kept.of(TimeChart.class, () -> new TimeChart(key, source, window, hidden, main)));
    }

    /** A chart's key from its screen and its lines' keys: for a screen whose one way of drawing a chart draws several. */
    static String keyOf(String screen, List<Line> lines) {
        StringBuilder b = new StringBuilder(screen).append(':');
        for (int i = 0; i < lines.size(); i++) b.append(i == 0 ? "" : ",").append(lines.get(i).key());
        return b.toString();
    }

    /**
     * A chart kept for the session by its key (UX23-C): its window, its hidden lines and what the player
     * made of it are the key's ChartModel.Setup, so a page built new, a screen come back to, or the chart
     * opened full size is the chart the player left; `source` gives it "+ a series" and the full-size view.
     */
    TimeChart(String key, Source source, boolean main) {
        this(key, source, null, null, main);
    }

    /**
     * ...over a window and hidden lines the screen keeps itself (City History's, which its small charts
     * follow; a fund's): the rest of the setup is still the key's.
     */
    TimeChart(String key, Source source, ChartModel window, Set<String> hidden, boolean main) {
        super(main ? 8 : 0);
        this.key = key;
        this.source = source;
        ChartModel.Setup keyed = key == null ? null : ChartModel.setup(key);
        this.window = window != null ? window : keyed != null ? keyed.window() : new ChartModel();
        // A screen that hands Set.of() has no legend to hide with; the set the chart hides through is one it can change.
        Set<String> h = hidden != null ? hidden : keyed != null ? keyed.hidden() : new java.util.HashSet<>();
        if (h.getClass().getName().startsWith("java.util.ImmutableCollections")) h = new java.util.HashSet<>(h);
        this.hidden = h;
        this.setup = keyed != null ? keyed : new ChartModel.Setup(this.window, this.hidden);
        this.main = main;
        // The big chart zooms on the wheel; a small one leaves it to the page.
        if (main) getProperties().put(WHEEL_OWNER, Boolean.TRUE);
        /*
         * NEVER WIDER THAN IT IS GIVEN (0.7.40). A VBox's minimum width is its
         * widest child's and a canvas's is its width, so a chart drawn a pixel
         * wider than what held it pushed that out a pixel - and City History,
         * which sized its charts off the page's own width, did it again every
         * pulse (Jerus: "the graphs tend to go to the right endlessly"). The
         * chart's minimum is nothing, and what is past its sides is cut off.
         * Only the sides: a hover card may hang below a short chart, as it
         * always could.
         */
        setMinWidth(0);
        javafx.scene.shape.Rectangle sides = new javafx.scene.shape.Rectangle();
        sides.setY(-OVERHANG);
        sides.widthProperty().bind(widthProperty());
        sides.heightProperty().bind(heightProperty().add(2 * OVERHANG));
        setClip(sides);
        // Taken off the screen, it lets go of the pointer (0.7.50): a page torn down no longer tells what is on
        // it that the pointer left (UserInterface.clearMenu, A PAGE TORN DOWN HEARS NOTHING), and City History
        // keeps its charts for the next page - one would come back with a crosshair where the pointer was.
        sceneProperty().addListener((o, was, now) -> { if (now == null) hoverX = hoverY = Double.NaN; });

        card.setStyle(Palette.block(Palette.PINNED, Palette.EDGE) + " -fx-padding: 7 10 8 10;");
        card.setMaxWidth(CARD_W);
        Kept.give(card.visibleProperty(), false);
        Kept.give(card.mouseTransparentProperty(), true);
        over.getChildren().add(card);
        Kept.give(over.mouseTransparentProperty(), true);
        over.setPickOnBounds(false);
        StackPane plotStack = new StackPane(plot, over);
        plotStack.setAlignment(Pos.TOP_LEFT);

        // ...and not while a button is down anywhere in the window (0.7.40): the redraw would take
        // a click's node from under its release (UserInterface, A PRESS IS NEVER REBUILT AWAY).
        settle.setOnFinished(e -> {
            if (onSettled == null || dragging) return;
            if (UserInterface.pressHeld(this)) settle.playFromStart();
            else onSettled.run();
        });

        if (main) {
            setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 10;"
                    + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 10; -fx-border-width: 1;"
                    + " -fx-padding: 12 14 10 14;");
            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            legend.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(legend, Priority.SOMETIMES);
            ranges.setAlignment(Pos.CENTER_RIGHT);
            ranges.setMinWidth(Region.USE_PREF_SIZE);
            fullButton.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(fullButton.onMouseClickedProperty(), e -> { if (onFullScreen != null) onFullScreen.run(); });
            lead.setAlignment(Pos.CENTER_LEFT);
            lead.setMinWidth(Region.USE_PREF_SIZE);
            toolbar = new HBox(8, lead, legend, gap, ranges, fullButton);
            toolbar.setAlignment(Pos.CENTER_LEFT);
            hint.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            spanSays.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            Region gap2 = new Region();
            HBox.setHgrow(gap2, Priority.ALWAYS);
            HBox caption = new HBox(8, hint, gap2, spanSays);
            caption.setAlignment(Pos.CENTER_LEFT);
            // Everything above the plot is one box (UX23-C): the toolbar, the window's row, the picker when open.
            VBox head = new VBox(6, toolbar, windowRow(), picker());
            getChildren().addAll(head, plotStack, strip, caption);
            listen();
            listenToStrip();
            setFull(false);
        } else {
            toolbar = null;
            getChildren().add(plotStack);
            Kept.give(plot.onMouseMovedProperty(), guarded(e -> { hoverX = e.getX(); hoverY = e.getY(); draw(); }));
            Kept.give(plot.onMouseExitedProperty(), guarded(e -> { hoverX = hoverY = Double.NaN; draw(); }));
            // The way to the chart full size, with every control (UX23-C), at the plot's top right.
            StackPane.setAlignment(openButton, Pos.TOP_RIGHT);
            plotStack.getChildren().add(openButton);
            openButton();
        }
    }

    /* =====================================================================
       WHAT IT DRAWS, HANDED OVER ON EVERY REBUILD
       ===================================================================== */

    /**
     * Everything the chart draws. The months are the history's axis; every
     * line's values and the stack's layers are aligned to them. The window
     * is told the data's ends, and follows the newest month if it was on it.
     *
     * ONE SNAPSHOT, TAKEN HERE (0.7.50; ChartModel, WHAT A CHART DRAWS FROM).
     * The chart keeps copies: the months, every line's values and every
     * layer exactly as many months long, and the bands, episodes, flags and
     * marks as lists of their own. It used to keep the history's month list
     * itself, which grew under a chart still on screen when a month landed,
     * and the next redraw read past the end of the stack's layers.
     */
    void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed,
                 boolean log, Stack stack, List<YearBook.Band> bands, List<YearBook.Episode> episodes,
                 List<ChartModel.Flag> flags, String emptySays) {
        setData(months, lines, left, right, squashed, log, stack, bands, episodes, flags, List.of(), emptySays);
    }

    /**
     * ...and the marks over the plot (0.7.45): the basket's links, which City
     * History hands the big chart while it draws an index line. A mark is not
     * a decision - the model did it, not the player - so it is a hairline
     * through the plot, not a flag on the lane.
     */
    void setData(List<Integer> months, List<Line> lines, Axis left, Axis right, boolean squashed,
                 boolean log, Stack stack, List<YearBook.Band> bands, List<YearBook.Episode> episodes,
                 List<ChartModel.Flag> flags, List<ChartModel.Mark> marks, String emptySays) {
        this.marks = fixed(marks);
        this.months = ChartModel.fixedMonths(months);
        int n = this.months.size();
        List<Line> own = new ArrayList<>();
        if (lines != null) for (Line l : lines) own.add(l.alignedTo(n));
        this.handed = Collections.unmodifiableList(new ArrayList<>(own));
        this.handedRest = new Object[] {left, right, log, stack, bands, episodes, flags, marks, emptySays};
        own.addAll(added(own));
        this.lines = Collections.unmodifiableList(own);
        this.left = left;
        this.right = right;
        // `squashed` is read no more (UX23-C): a line that would be drawn flat gets a pane of its own (ChartModel.lay()).
        this.log = log;
        this.stack = stack == null ? null : stack.alignedTo(n);
        this.bands = fixed(bands);
        this.episodes = fixed(episodes);
        this.lanes = ChartModel.lanes(this.episodes);
        this.flags = fixed(flags);
        this.emptySays = emptySays == null ? "" : emptySays;
        if (!this.months.isEmpty()) window.setData(this.months.get(0), this.months.get(this.months.size() - 1));
        // A pinned card on something that is no longer drawn goes with it.
        if (pinned instanceof YearBook.Band b && !this.bands.contains(b)) pinned = sameBand(b);
        if (pinned instanceof YearBook.Episode ep && !this.episodes.contains(ep)) pinned = null;
        lays = null;
        layFrame();
        chipsAgain();
        if (!main) {
            boolean open = source != null;
            Kept.give(openButton.visibleProperty(), open);
            openButton.setManaged(open);
        }
        layoutCanvases();
        if (twin != null) {
            twin.handedRest = handedRest;
            twin.handed = handed;
            twin.months = this.months;
            twin.reload();
            twin.refit();
        }
    }

    /**
     * The lines the picker put on this chart, each its series aligned to the months and in a colour no
     * line already on the chart has (UX23-C): none without a source, or where the screen's lines are the
     * picks (City History's), or for a key the chart already draws.
     */
    private List<Line> added(List<Line> own) {
        if (source == null || picked != null || setup.added().isEmpty()) return List.of();
        java.util.Set<String> have = new java.util.HashSet<>();
        java.util.Set<String> used = new java.util.HashSet<>();
        List<String> areas = new ArrayList<>();
        for (Line l : own) { have.add(l.key()); used.add(l.colour()); areas.add(null); }
        List<String> keys = new ArrayList<>();
        for (String k : setup.added()) if (!have.contains(k)) { keys.add(k); areas.add(source.area(k)); }
        String[] colours = Palette.lineColours(areas);
        List<Line> out = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            String colour = colours[own.size() + i];
            if (used.contains(colour)) for (String c : Palette.CATEGORIES) if (!used.contains(c)) { colour = c; break; }
            used.add(colour);
            Line l = source.line(keys.get(i), colour, months);
            if (l != null) out.add(l.alignedTo(months.size()));
        }
        return out;
    }

    /** A list as the chart keeps it: its own copy, so the caller's can change afterwards. */
    private static <T> List<T> fixed(List<T> list) {
        return list == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(list));
    }

    private Object sameBand(YearBook.Band b) {
        for (YearBook.Band n : bands) if (n.fromMonth() == b.fromMonth()) return n;
        return null;
    }

    /** The width the chart is drawn at, and the plot's height; the lanes and the overview take what they need. */
    void setSize(double width, double plotHeight) {
        this.width = Math.max(240, width);
        this.plotH = Math.max(80, plotHeight);
        layoutCanvases();
    }

    /**
     * The height everything but the plot takes, for a caller fitting the chart to a space (full
     * screen): the chart's own preferred height at the width it is drawn at - the toolbar as its
     * legend wraps there, the lanes, the overview, the caption, the padding, the border and the
     * spacing, as JavaFX lays them - less the plot's. The chart is made current first (its CSS
     * applied and the legend's wrap length set for the width, setSize() and fitTo() do that), so
     * the measure is of what will be laid out.
     *
     * MEASURED, NOT SUMMED (FW10, 2026-10-25). This was a sum of constants that counted the toolbar
     * as one row of 34: with many lines picked the legend wrapped to two rows, three, six, and the
     * full-screen chart came out that much taller than the window gave it, its foot (the overview
     * and the caption) cut off at the bottom; and the one row was really 27, so a chart with two
     * lines stopped 8 pixels short of where the screen meant it to.
     */
    double heightBesidePlot() {
        if (getScene() != null) applyCss();
        javafx.geometry.Insets in = getInsets();
        return Math.max(0, prefHeight(width + in.getLeft() + in.getRight()) - plotH);
    }

    /**
     * The chart drawn this wide and, all of it, this high (FW10): the width first, which sets how the
     * legend wraps; then what stands beside the plot, measured at that wrap; then the plot whatever
     * the height leaves - and one draw, not one for the width and another for the height.
     */
    void fitTo(double width, double height) {
        this.width = Math.max(240, width);
        geometry();
        double beside = heightBesidePlot();
        this.plotH = Math.max(80, Math.floor(height - beside));
        geometry();
        draw();
    }

    /** The plot's height as the chart was last given it (setSize), for the harness that checks a fit. */
    double plotHeight() { return plotH; }

    /** Whether the pointer's crosshair is on the plot (what KeptCheck reads after a month is redrawn over the chart). */
    boolean hovering() { return !Double.isNaN(hoverX); }

    /** How many rows the laid-out legend holds: the distinct layoutY of its visible chips (0 with none). */
    int legendRows() {
        java.util.Set<Long> rows = new java.util.HashSet<>();
        for (javafx.scene.Node chip : legend.getChildren()) if (chip.isVisible()) rows.add(Math.round(chip.getLayoutY()));
        return rows.size();
    }

    /** Called with nothing when the window moves - a chart that shows the same window redraws. */
    void follow(TimeChart leader) { leader.followers.add(this::draw); }

    /** What runs once the window has rested: the screen's redraw, for the readings that follow the window. */
    void onSettled(Runnable r) { this.onSettled = r; }

    /** What the full-screen button does. */
    void onFullScreen(Runnable r) { this.onFullScreen = r; }

    /** A big chart on another tab (0.7.35: Trade's rate over time) has no full-screen button: only City History lays a chart out full screen. */
    void withoutFullScreen() { if (toolbar != null) toolbar.getChildren().remove(fullButton); }

    /**
     * The toolbar as three lines - the title, the span chips, the legend wrapped to `wrap` - for a big chart in
     * a narrow panel (Trade's rate over time, UX12). It was TradeScreen's, which set the chart's first child; since
     * UX23-C that child is the head (the toolbar over the window's row and the picker), so the chart does it in
     * its head. Once done the head holds no toolbar row and this leaves it alone.
     */
    void stackToolbar(double wrap) {
        if (toolbar == null || !(getChildren().get(0) instanceof VBox head) || head.getChildren().isEmpty()
                || head.getChildren().get(0) != toolbar) return;
        legend.setPrefWrapLength(wrap);
        ranges.setAlignment(Pos.CENTER_LEFT);
        head.getChildren().set(0, new VBox(6, lead, ranges, legend));
    }

    /** What a main chart's frame takes of its width beside the plot: its padding and its border, both sides. */
    static final double FRAMED = 30;

    /** In the panel (UX11): the words under the plot are what fits there. A wide page's are the whole. */
    void inPanel() { if (main && !full) hint.setText("Drag to pan · scroll to zoom"); }

    /** The keys of the lines it draws: those it has, less those its legend has hidden. */
    List<String> shownLines() {
        List<String> out = new ArrayList<>();
        for (Line l : lines) if (!hidden.contains(l.key())) out.add(l.key());
        return out;
    }

    /** True while a drag is in hand on a chart that is on screen: a month's redraw waits for the release. */
    boolean isDragging() { return dragging && getScene() != null; }

    /**
     * Leaves the chart at rest (after the docs pass): no drag in hand, no
     * overview edge held, no redraw waiting. Called whenever City History's
     * page or its full screen goes away. A release that never reaches a chart
     * taken out of the scene - Esc or P with the button held - would leave
     * the page waiting on it; and a settle still counting down would draw
     * City History over whatever screen replaced it.
     */
    void letGo() {
        settle.stop();
        dragging = false;
        stripMode = 0;
        pressX = Double.NaN;
        Kept.give(plot.cursorProperty(), Cursor.DEFAULT);
    }

    /** The slot at the left of the toolbar: the title and the date, in full screen. */
    HBox lead() { return lead; }

    /** Full screen or not: the button's words and icon. The window itself is the screen's to lay out. */
    void setFull(boolean full) {
        this.full = full;
        if (!main) return;
        javafx.scene.shape.SVGPath icon = new javafx.scene.shape.SVGPath();
        icon.setContent(full ? "M9 4v5H4M15 4v5h5M9 20v-5H4M15 20v-5h5" : "M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5");
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web(Palette.TEXT));
        icon.setStrokeWidth(1.8);
        icon.setScaleX(.7);
        icon.setScaleY(.7);
        fullButton.setGraphic(icon);
        fullButton.setText(full ? "Exit full screen · Esc" : "Full screen");
        fullButton.setGraphicTextGap(4);
        fullButton.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT) + " -fx-padding: 4 10 4 6;"
                + " -fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 6; -fx-cursor: hand;");
        HistoryScreen.tip(fullButton, full ? "Back to the page (Esc). F11 is the window's own full screen, separately."
                : "The whole window for the chart. Esc comes back.");
        hint.setText(full
                ? "Drag to pan · scroll to zoom · double-click to reset · click a band or a flag for what happened"
                : "Drag to pan · scroll to zoom · double-click to reset · drag the window below to move through the years");
    }

    /* =====================================================================
       THE CHART FOR EVERY CHART (UX23-C)

       Jerus, 12-02: "Graph is customizable right? Aka exact timefrane and
       all? Ability to put multiple stuff and for example even if two are
       percentages one doesn't get flattened", "Also one can still select
       specific stuff not just the defaults right?". Every chart in the game
       is one of these, so it is built here once: the window typed to the
       month in two boxes (or dragged as a span on the overview), "+ a series"
       and the picker over every series the history keeps with City History's
       topics as presets that fill it, a chip per line that puts it on the
       left axis, the right or a pane of its own and takes an added line off
       by its cross, the index switch, and the own-pane rule that keeps a line
       off another's axis where it would be drawn flat (ChartModel.lay()).
       What the player makes of a chart is its ChartModel.Setup, kept for the
       session by its key, never saved.

       A SMALL CHART KEEPS ITS LOOK. The charts a page draws beside its
       figures have no toolbar and no room for one; a small button at the
       plot's top right opens the same chart full size - a twin, main, over
       the same window and setup, handed what the small one is handed every
       month - with every control, and what the player sets there is drawn on
       the small chart when they come back.
       ===================================================================== */

    /** The window's two boxes, typed to the month. Not private: ChartBench types into them. */
    final javafx.scene.control.TextField fromBox = new javafx.scene.control.TextField(),
            toBox = new javafx.scene.control.TextField();
    /** What the boxes last showed, so leaving one untouched does not take the window off its range. */
    private String fromShown = "", toShown = "";
    private final Label spanWords = new Label();
    /** The index switch. Not private: a harness presses it. */
    final Label indexChip = new Label();

    /** The picker, open under the toolbar: its box over every series, the topics that fill it, the groups. */
    private final VBox pickerBox = new VBox(6);
    /** Not private: a harness types into it. */
    final javafx.scene.control.TextField filterBox = new javafx.scene.control.TextField();
    private final Label found = new Label();
    /** The picker's topics and its groups, kept (the chart's pool). Not private: a harness reads them. */
    final FlowPane topics = new FlowPane(6, 6);
    final VBox groups = new VBox(2);

    /** A small chart's way to itself full size. Not private: a harness presses it. */
    final Label openButton = new Label();
    /** What re-fits the chart to the space it is laid in when what stands beside the plot changes (a full screen's). */
    private Runnable onRefit;
    /** The small chart's twin while it is open full size, and the pane it is laid in; the twin's small chart. */
    private TimeChart twin, owner;
    private VBox twinPane;
    /** What the small chart's page calls it, for its twin's toolbar. */
    private String title = "";

    /** The chart's key (null for one made without), for a harness. */
    String key() { return key; }

    /** The setup this chart draws from (UX23-C). */
    ChartModel.Setup setup() { return setup; }

    /** The window it shows (ChartBench). */
    ChartModel window() { return window; }

    /** The lines it draws now - the screen's, then the picker's (ChartBench). */
    List<Line> lines() { return lines; }

    /** Whether the picker is drawn open (ChartBench). */
    boolean pickerShown() { return pickerBox.isVisible(); }

    /**
     * Whether the player is typing in one of the chart's boxes - From, To or the picker's search - so a page's
     * redraw leaves the focus where it is (City History's hands it to the page otherwise, which would end the
     * typing and commit half a month).
     */
    boolean typing() {
        return fromBox.isFocused() || toBox.isFocused() || filterBox.isFocused();
    }

    /** The series the open picker shows a row for, in its order (ChartBench). */
    List<String> pickerRows() {
        List<String> out = new ArrayList<>();
        for (javafx.scene.Node g : groups.getChildren()) {
            if (g instanceof FlowPane f) for (javafx.scene.Node r : f.getChildren()) if (r.getUserData() instanceof String k) out.add(k);
        }
        return out;
    }

    /** The open picker's nodes - its box, its topics, its groups and every row - for KeptCheck to see they stay the same. */
    List<javafx.scene.Node> pickerNodes() {
        List<javafx.scene.Node> out = new ArrayList<>(pickerBox.getChildren());
        out.add(filterBox);
        out.addAll(topics.getChildren());
        for (javafx.scene.Node g : groups.getChildren()) {
            out.add(g);
            if (g instanceof FlowPane f) out.addAll(f.getChildren());
        }
        return out;
    }

    /** The open picker's row for a series, or null where it shows none (ChartBench presses it). */
    javafx.scene.Node pickerRow(String key) {
        for (javafx.scene.Node g : groups.getChildren()) {
            if (g instanceof FlowPane f) for (javafx.scene.Node r : f.getChildren()) if (key.equals(r.getUserData())) return r;
        }
        return null;
    }

    /** Where the picker finds its series: what the screen hands, for a chart made before it had one. */
    void from(Source source) { this.source = source; }

    /** What the small chart is called on its page: its twin's title. */
    void titled(String title) { this.title = title == null ? "" : title; }

    /** What re-fits the chart when what stands beside its plot changes - the picker opened, say (a full screen's fit). */
    void onRefit(Runnable r) { this.onRefit = r; }

    /**
     * What the picker reads and toggles, when the screen's own lines ARE the picks (City History's):
     * the picks, one toggled, and a topic's keys filling them. Without, the picker adds to the setup.
     */
    void picks(java.util.function.Supplier<java.util.Collection<String>> picked, java.util.function.Consumer<String> toggle,
               java.util.function.Consumer<List<String>> fill) {
        this.picked = picked;
        this.toggle = toggle;
        this.fill = fill;
    }

    /** The keys the picker shows as on this chart. */
    java.util.Collection<String> picks() { return picked != null ? picked.get() : setup.added(); }

    /** A series put on the chart or taken off, as its row in the picker or its chip's cross would. */
    void toggleLine(String key) {
        if (toggle != null) {
            toggle.accept(key);
        } else {
            if (!setup.added().remove(key)) setup.added().add(key);
            refresh();
        }
    }

    /** A topic's lines on the chart in place of what the picker had put there, as its chip would. */
    void fillWith(List<String> keys) {
        if (fill != null) {
            fill.accept(keys);
        } else {
            setup.added().clear();
            setup.added().addAll(keys);
            refresh();
        }
    }

    /** The picker opened or closed, as "+ a series" and its cross would. */
    void openPicker(boolean open) {
        setup.pickerOpen(open);
        chipsAgain();
        refit();
    }

    /** The index switched, as its chip would. */
    void index(boolean on) {
        setup.index(on);
        relay();
    }

    /** A line put on the left axis, the right or a pane of its own, or handed back to the rule (AUTO), as its chip would. */
    void place(String key, ChartModel.Place p) {
        setup.place(key, p);
        relay();
    }

    /**
     * The lines laid again and drawn - the chips too, where where they are drawn changed - and the small
     * chart of a twin, which shares the setup.
     */
    private void relay() {
        lays = null;
        draw();
        if (lays == null) chipsAgain();     // nothing painted (no width yet): the chips all the same
        if (owner != null) {
            owner.lays = null;
            owner.draw();
        }
    }

    /**
     * The chart drawn again from what it was last handed, the picker's lines as they are now. A twin's
     * small chart is drawn again instead, which hands the twin its data in turn (setData()).
     */
    void refresh() {
        if (owner != null) owner.reload(); else reload();
        refit();
    }

    /** setData() again with what it was last handed. */
    private void reload() {
        if (handedRest != null) {
            Object[] r = handedRest;
            @SuppressWarnings("unchecked")
            List<YearBook.Band> b = (List<YearBook.Band>) r[4];
            @SuppressWarnings("unchecked")
            List<YearBook.Episode> e = (List<YearBook.Episode>) r[5];
            @SuppressWarnings("unchecked")
            List<ChartModel.Flag> f = (List<ChartModel.Flag>) r[6];
            @SuppressWarnings("unchecked")
            List<ChartModel.Mark> m = (List<ChartModel.Mark>) r[7];
            setData(months, handed, (Axis) r[0], (Axis) r[1], false, (Boolean) r[2], (Stack) r[3], b, e, f, m, (String) r[8]);
        }
    }

    private void refit() { if (onRefit != null) onRefit.run(); }

    /** The legend, the ranges and the picker drawn again from the chart's own pool. */
    private void chipsAgain() {
        if (!main) return;
        Kept.draw(chipPool, () -> {
            buildLegend();
            buildRanges();
            buildPicker();
        });
    }

    /** The window's row: from and to, typed; how long that is; and the index switch. */
    private HBox windowRow() {
        Label from = new Label("From"), to = new Label("to");
        for (Label l : new Label[] {from, to}) l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        for (javafx.scene.control.TextField f : new javafx.scene.control.TextField[] {fromBox, toBox}) {
            f.setPrefColumnCount(9);
            f.setMinWidth(Region.USE_PREF_SIZE);
            f.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT) + " -fx-background-color: " + Palette.CONTROL + ";"
                    + " -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6; -fx-padding: 3 8 3 8;");
            f.setOnAction(guarded(e -> commitWindow()));
            f.focusedProperty().addListener((o, was, now) -> { if (!now) commitWindow(); });
        }
        // Typed: a box's text changing while it has the focus, which only the player does (Kept.text never sets a focused field).
        fromBox.textProperty().addListener((o, was, now) -> { if (fromBox.isFocused()) fromEdited = true; });
        toBox.textProperty().addListener((o, was, now) -> { if (toBox.isFocused()) toEdited = true; });
        HistoryScreen.tip(fromBox, "The window's first month, to the month: \"Mar 2093\", \"3/2093\" or a year. Enter, or leaving the box, shows it.");
        HistoryScreen.tip(toBox, "The window's last month: \"Dec 2096\", \"12/2096\" or a year (its December). A window that ends on the newest month follows it.");
        spanWords.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        spanWords.setMinWidth(Region.USE_PREF_SIZE);
        indexChip.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(indexChip.onMouseClickedProperty(), guarded(e -> index(!setup.index())));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(6, from, fromBox, to, toBox, spanWords, gap, indexChip);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * The boxes' months as the player left them: the window set to what they typed, or - nothing typed, or
     * a month that is not one - the boxes put back to the window as it stands. A box the player only
     * focused commits nothing, though a month landing meanwhile moved the window past what it still shows
     * (the review's P2: the window left its range).
     */
    private void commitWindow() {
        boolean typed = fromEdited || toEdited;
        if (!typed || fromBox.getText().equals(fromShown) && toBox.getText().equals(toShown)) {
            putBoxesBack();
            return;
        }
        int from = ChartModel.parseMonth(fromBox.getText(), false), to = ChartModel.parseMonth(toBox.getText(), true);
        if (from < 0 || to < 0) {
            putBoxesBack();
            return;
        }
        fromEdited = toEdited = false;
        window.setExact(from, to);
        moved(true);
    }

    /** Whether the player has typed in the From box, or the To box, since what was typed there was last taken or put back. */
    private boolean fromEdited, toEdited;

    /** Words typed into the From or the To box, as the player's typing leaves it (ChartBench, which types with no window to focus). */
    void typed(javafx.scene.control.TextField box, String text) {
        box.setText(text);
        if (box == fromBox) fromEdited = true;
        if (box == toBox) toEdited = true;
    }

    /** The boxes showing the window as it stands, nothing typed in either. */
    private void putBoxesBack() {
        if (!fromBox.getText().equals(fromShown)) fromBox.setText(fromShown);
        if (!toBox.getText().equals(toShown)) toBox.setText(toShown);
        fromEdited = toEdited = false;
    }

    /** The boxes, the span's words and the index switch as the window and the setup stand (not while the player types). */
    private void paintWindowRow() {
        fromShown = CityCalendar.formatShort(window.firstMonthShown());
        toShown = CityCalendar.formatShort(window.lastMonthShown());
        Kept.text(fromBox, fromShown);
        Kept.text(toBox, toShown);
        int n = window.monthsShown();
        spanWords.setText("· " + (n % 12 == 0 && n >= 24 ? n / 12 + " years" : String.format("%,d months", n))
                + (window.onRange() ? "" : " · double-click resets"));
        boolean on = setup.index();
        indexChip.setText(on ? indexSays() : "Index");
        indexChip.setStyle(Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT : Palette.TEXT_2)
                + " -fx-padding: 4 10 4 10; -fx-background-radius: 6; -fx-cursor: hand; -fx-background-color: "
                + (on ? Palette.CONTROL : "transparent") + "; -fx-border-color: " + (on ? Palette.ACCENT : Palette.EDGE)
                + "; -fx-border-radius: 6;");
        // Its tooltip is the one installed with the row, its text set where the switch flips: a frame - each hover,
        // drag and wheel step paints one - makes none (the review's P2; Kept.tip outside a draw installs a new one).
        String tipSays = on ? INDEX_ON_TIP : INDEX_OFF_TIP;
        javafx.scene.control.Tooltip tip = Kept.tipOf(indexChip);
        if (tip == null) HistoryScreen.tip(indexChip, tipSays);
        else if (!tipSays.equals(tip.getText())) tip.setText(tipSays);
    }

    /** The index switch's tooltip while it is on. */
    private static final String INDEX_ON_TIP = "Every line is 100 at the window's first recorded month, to compare shapes; "
            + "a line that starts at zero or below keeps its own unit. Press for each line in its own unit.";

    /** The index switch's tooltip while it is off. */
    private static final String INDEX_OFF_TIP = "Rebases every line to 100 at the window's start, to compare their shapes.";

    /** The picker's frame, made once: its head, its box and what it found; the topics and the groups are drawn into it. */
    private VBox picker() {
        Label head = new Label("Add a series");
        head.setStyle(Palette.Fonts.sansSemiBold() + " -fx-font-size: " + Palette.SIZE_BODY + "px; -fx-text-fill: " + Palette.TEXT + ";");
        Label sub = new Label("any figure the history keeps, on this chart");
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label close = new Label("×");
        close.setStyle(Palette.words(Palette.SIZE_BODY + 2, Palette.TEXT_2) + " -fx-padding: 0 6 0 6; -fx-cursor: hand;");
        Kept.give(close.onMouseClickedProperty(), guarded(e -> openPicker(false)));
        HistoryScreen.tip(close, "Closes the picker; the lines stay.");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = new HBox(8, head, sub, gap, close);
        top.setAlignment(Pos.CENTER_LEFT);
        filterBox.setPromptText("Search every series by its name");
        filterBox.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT) + " -fx-background-color: " + Palette.STAGE + ";"
                + " -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6; -fx-padding: 4 8 4 8;");
        filterBox.textProperty().addListener((o, was, now) -> {
            if (java.util.Objects.equals(now, setup.filter())) return;
            setup.filter(now);
            chipsAgain();
            refit();
        });
        HBox.setHgrow(filterBox, Priority.ALWAYS);
        found.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        found.setMinWidth(Region.USE_PREF_SIZE);
        HBox find = new HBox(8, filterBox, found);
        find.setAlignment(Pos.CENTER_LEFT);
        topics.setAlignment(Pos.CENTER_LEFT);
        pickerBox.getChildren().addAll(top, find, topics, groups);
        pickerBox.setStyle(Palette.block(Palette.PINNED, Palette.EDGE) + " -fx-padding: 8 12 10 12;");
        pickerBox.setVisible(false);
        pickerBox.setManaged(false);
        return pickerBox;
    }

    /** The series whose names hold what is typed (any case), in the catalogue's order; all of them for nothing typed. */
    static List<Pick> find(List<Pick> catalogue, String typed) {
        String t = typed == null ? "" : typed.trim().toLowerCase(java.util.Locale.ROOT);
        if (t.isEmpty()) return catalogue;
        List<Pick> out = new ArrayList<>();
        for (Pick p : catalogue) if (p.label().toLowerCase(java.util.Locale.ROOT).contains(t)) out.add(p);
        return out;
    }

    /** The picker's topics and groups, drawn in the chart's pool (KP1's way): a group a scope, a series a scope. */
    private void buildPicker() {
        boolean open = main && source != null && setup.pickerOpen();
        pickerBox.setVisible(open);
        pickerBox.setManaged(open);
        if (!open) {
            Kept.set(topics.getChildren(), List.of());
            Kept.set(groups.getChildren(), List.of());
            return;
        }
        Kept.text(filterBox, setup.filter());
        java.util.Collection<String> on = picks();
        List<javafx.scene.Node> t = new ArrayList<>();
        t.add(Kept.scope("topics", () -> {
            Label l = Kept.label("Presets fill the chart:");
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            return l;
        }));
        for (Topic topic : source.topics()) {
            t.add(Kept.scope("topic:" + topic.name(), () -> {
                boolean lit = on.size() == topic.keys().size() && on.containsAll(topic.keys());
                Label c = Kept.label(topic.name());
                c.setStyle(pickStyle(lit, lit ? Palette.ACCENT : Palette.EDGE));
                HistoryScreen.tip(c, topic.blurb() + ". Fills the chart with these lines; any other can be added after.");
                Kept.give(c.onMouseClickedProperty(), guarded(e -> fillWith(topic.keys())));
                return c;
            }));
        }
        Kept.set(topics.getChildren(), t);

        List<Pick> all = source.catalogue();
        List<Pick> matches = find(all, setup.filter());
        boolean finding = !setup.filter().isBlank();
        java.util.Map<String, Integer> sizes = new java.util.LinkedHashMap<>();
        for (Pick p : all) sizes.merge(p.group(), 1, Integer::sum);
        java.util.Map<String, List<Pick>> byGroup = new java.util.LinkedHashMap<>();
        for (Pick p : matches) byGroup.computeIfAbsent(p.group(), g -> new ArrayList<>()).add(p);
        found.setText(finding ? String.format("%,d found in %d group%s", matches.size(), byGroup.size(), byGroup.size() == 1 ? "" : "s")
                : String.format("%,d series in %d groups", all.size(), sizes.size()));
        List<javafx.scene.Node> rows = new ArrayList<>();
        for (java.util.Map.Entry<String, List<Pick>> g : byGroup.entrySet()) {
            String group = g.getKey();
            int here = 0;
            for (Pick p : all) if (p.group().equals(group) && on.contains(p.key())) here++;
            boolean gOpen = finding || setup.groupOpen(group, here > 0);
            int onHere = here, size = sizes.get(group);
            rows.add(Kept.scope("group:" + group, () -> groupHead(group, size, onHere, gOpen, finding)));
            if (gOpen) rows.add(Kept.scope("rows:" + group, () -> groupRows(g.getValue(), on)));
        }
        if (rows.isEmpty()) rows.add(Kept.scope("none", () -> {
            Label l = Kept.label("No series is called that.");
            l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            return l;
        }));
        Kept.set(groups.getChildren(), rows);
    }

    /** A group's head: its name, how many of its series are on the chart; a click opens or closes it (open while something is typed). */
    private Label groupHead(String group, int size, int on, boolean open, boolean finding) {
        Label head = Kept.label((open ? "▾  " : "▸  ") + group + "   " + on + " of " + size + " on the chart");
        head.setStyle(Palette.words(Palette.SIZE_LABEL, on > 0 ? Palette.TEXT : Palette.TEXT_2)
                + " -fx-padding: 4 0 2 0;" + (finding ? "" : " -fx-cursor: hand;"));
        if (!finding) Kept.give(head.onMouseClickedProperty(), guarded(e -> {
            setup.openGroup(group, !open);
            chipsAgain();
            refit();
        }));
        return head;
    }

    /** A group's series, a chip each: on the chart, ticked and edged in its line's colour; a click puts it on or takes it off. */
    private FlowPane groupRows(List<Pick> picks, java.util.Collection<String> on) {
        FlowPane row = Kept.flow(5, 5);
        row.setStyle("-fx-padding: 2 0 6 14;");
        row.setPrefWrapLength(Math.max(200, width - 60));
        List<javafx.scene.Node> chips = new ArrayList<>();
        for (Pick p : picks) {
            chips.add(Kept.scope("pick:" + p.key(), () -> {
                boolean here = on.contains(p.key());
                String colour = null;
                for (Line l : lines) if (l.key().equals(p.key())) colour = l.colour();
                Label c = Kept.label((here ? "✓ " : "+ ") + p.label());
                c.setUserData(p.key());     // the series it puts on: ChartBench reads it
                c.setStyle(pickStyle(here, colour != null ? colour : here ? Palette.ACCENT : Palette.EDGE));
                HistoryScreen.tip(c, (here ? "On the chart: press to take it off." : "Puts it on the chart.") + " " + p.group().toLowerCase(java.util.Locale.ROOT)
                        + " · " + p.unit());
                Kept.give(c.onMouseClickedProperty(), guarded(e -> toggleLine(p.key())));
                return c;
            }));
        }
        Kept.set(row.getChildren(), chips);
        return row;
    }

    private static String pickStyle(boolean on, String edge) {
        return Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT : Palette.TEXT_2)
                + " -fx-padding: 3 9 3 8; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-width: 1;"
                + " -fx-border-color: " + edge + "; -fx-cursor: hand; -fx-background-color: "
                + (on ? Palette.CONTROL : "transparent") + ";";
    }

    /** A small chart's button to itself full size: drawn when it has a source to give the full-size chart its picker. */
    private void openButton() {
        javafx.scene.shape.SVGPath icon = new javafx.scene.shape.SVGPath();
        icon.setContent("M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5");
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web(Palette.TEXT_2));
        icon.setStrokeWidth(1.8);
        icon.setScaleX(.6);
        icon.setScaleY(.6);
        openButton.setGraphic(icon);
        openButton.setStyle("-fx-padding: 1 2 1 2; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 5;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 5; -fx-cursor: hand;");
        openButton.setOpacity(.8);
        StackPane.setMargin(openButton, new javafx.geometry.Insets(2, 2, 0, 0));
        HistoryScreen.tip(openButton, "This chart full size: an exact window, any series beside these, each line on its own "
                + "axis or pane, the index. What you set there stays on this chart.");
        Kept.give(openButton.onMouseClickedProperty(), guarded(e -> openFull()));
        openButton.setVisible(false);
        openButton.setManaged(false);
    }

    /** Whether this small chart is open full size (for a harness). */
    boolean isOpenFull() { return twin != null; }

    /** The small chart's twin while it is open full size (for a harness), or null. */
    TimeChart twin() { return twin; }

    /**
     * The small chart full size: a main twin over the same window, hidden lines and setup, handed what
     * this chart was handed and every month after while it is open, laid over the window as City
     * History's full screen is (its pane, its title and clock line, its fit). Esc, its button or another
     * screen takes it off; the small chart draws what the player set there.
     */
    void openFull() {
        if (main || source == null || twin != null) return;
        TimeChart t = new TimeChart(key, source, window, hidden, true);
        t.owner = this;
        t.picked = picked;
        t.toggle = toggle;
        t.fill = fill;
        Label name = HistoryScreen.newFullTitle();
        name.setText(title.isEmpty() ? (lines.isEmpty() ? "The chart" : lines.get(0).label()) : title);
        Label clock = HistoryScreen.newFullClock();
        t.lead().getChildren().setAll(name, clock);
        t.setFull(true);
        VBox pane = HistoryScreen.newFullPane();
        pane.getChildren().setAll(t);
        twin = t;
        twinPane = pane;
        t.onFullScreen(() -> closeFull(true));
        t.onRefit(this::fitTwin);
        pane.widthProperty().addListener((o, was, now) -> fitTwin());
        pane.heightProperty().addListener((o, was, now) -> fitTwin());
        if (handedRest != null) {
            Object[] r = handedRest;
            t.handedRest = r;
            t.handed = handed;
            t.months = months;
            t.reload();
        }
        source.openFull(pane, clock, this::closeFull);
        fitTwin();
    }

    /** The twin fitted to the window it is laid over. */
    private void fitTwin() {
        if (twin == null || twinPane == null) return;
        javafx.scene.Scene s = twinPane.getScene();
        HistoryScreen.fitToWindow(twin, s != null ? s.getWidth() : twinPane.getWidth(), s != null ? s.getHeight() : twinPane.getHeight());
    }

    /** The twin taken off the window; the small chart draws what was set there, and the page is drawn again when asked. */
    void closeFull(boolean redraw) {
        if (twin == null) return;
        twin.letGo();
        twin.owner = null;
        twin = null;
        twinPane = null;
        source.closeFull(redraw);
        refresh();
    }

    /* =====================================================================
       THE LEGEND AND THE RANGES
       ===================================================================== */

    /**
     * What line k's chip says of its unit after its name (the review's P2): its unit's words; with the
     * index on, that it is an index, 100 at the window's start - or, for a line the index cannot rebase,
     * that it keeps its own unit and why. Package-private: ChartCheck reads it.
     */
    String chipUnit(int k) {
        Line l = lines.get(k);
        String own = l.unitWords() == null || l.unitWords().isEmpty() ? "" : "  " + l.unitWords();
        if (!setup.index()) return own;
        if (k < idx.length && idx[k] != null) return "  index, 100 at the window's start";
        boolean nothing = ChartModel.indexBase(l.values(), months, window.lo(), window.hi()) < 0;
        return own + (nothing ? "  · its own unit: nothing recorded in the window" : "  · its own unit: starts at zero or below");
    }

    /**
     * The legend, a chip a line (KP1: kept). Each chip is a scope keyed by its line, so a line picked
     * or unpicked does not slide the others onto its neighbours' nodes; a draw of the chart's own pool.
     */
    private void buildLegend() {
        indexFrame();
        List<javafx.scene.Node> chips = new ArrayList<>();
        java.util.Collection<String> removable = source == null && picked == null ? List.of() : picks();
        boolean placing = lines.size() >= 2;
        for (int k = 0; k < lines.size(); k++) {
            Line l = lines.get(k);
            ChartModel.Lay lay = lays != null && k < lays.length ? lays[k] : null;
            String unitSays = chipUnit(k);
            chips.add(Kept.scope(l.key(), () -> {
                boolean on = !hidden.contains(l.key());
                Region bar = Kept.region();
                bar.setMinSize(12, 3);
                Pieces.prefSize(bar, 12, 3);
                bar.setMaxSize(12, 3);
                bar.setStyle("-fx-background-color: " + (on ? l.colour() : Palette.TEXT_SPENT) + "; -fx-background-radius: 2;");
                Label name = Kept.label(l.label() + unitSays);
                name.setStyle(Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT : Palette.TEXT_SPENT));
                List<javafx.scene.Node> kids = new ArrayList<>(List.of(bar, name));
                HBox chip = Kept.row(6);
                chip.setAlignment(Pos.CENTER_LEFT);
                // UX23-C: where it is drawn, the player's to change - left, right or its own pane - and an added line's cross.
                if (placing && on) {
                    ChartModel.Place chosen = setup.place(l.key());
                    int lit = lay == null ? -1 : lay.pane() > 0 ? 2 : lay.side();
                    String[] words = {"left", "right", "own"};
                    ChartModel.Place[] as = {ChartModel.Place.LEFT, ChartModel.Place.RIGHT, ChartModel.Place.OWN};
                    HBox place = Kept.row(1);
                    List<javafx.scene.Node> ws = new ArrayList<>();
                    for (int s = 0; s < 3; s++) {
                        int side = s;
                        Label w = Kept.label(words[s]);
                        boolean here = lit == s;
                        w.setStyle(Palette.words(Palette.SIZE_CAPTION, here ? Palette.TEXT : Palette.TEXT_MUTED)
                                + " -fx-padding: 0 5 0 5; -fx-background-radius: 5; -fx-cursor: hand; -fx-background-color: "
                                + (here ? (chosen == as[s] ? Palette.ACCENT_FILL : Palette.CONTROL) : "transparent") + ";");
                        HistoryScreen.tip(w, here && chosen == as[s] ? "Put here by you: press to hand it back to the rule."
                                : here ? "Drawn here by the rule: a line shares an axis with another of its unit unless it moves under a third as far."
                                : side == 2 ? "A pane of its own, under the same years." : "On the " + words[s] + " axis.");
                        Kept.give(w.onMouseClickedProperty(), guarded(e -> {
                            e.consume();
                            place(l.key(), here && chosen == as[side] ? ChartModel.Place.AUTO : as[side]);
                        }));
                        ws.add(w);
                    }
                    Kept.set(place.getChildren(), ws);
                    kids.add(place);
                }
                if (removable.contains(l.key())) {
                    Label cross = Kept.label("×");
                    cross.setStyle(Palette.words(Palette.SIZE_LABEL + 1, Palette.TEXT_2) + " -fx-padding: 0 0 0 2; -fx-cursor: hand;");
                    HistoryScreen.tip(cross, "Takes this line off the chart.");
                    Kept.give(cross.onMouseClickedProperty(), guarded(e -> {
                        e.consume();
                        toggleLine(l.key());
                    }));
                    kids.add(cross);
                }
                Kept.set(chip.getChildren(), kids);
                chip.setStyle("-fx-padding: 3 9 3 8; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-width: 1;"
                        + " -fx-border-color: " + (on ? l.colour() : Palette.EDGE) + "; -fx-cursor: hand;");
                HistoryScreen.tip(chip, (on ? "Hides" : "Shows") + " this line; the axes fit what is shown.");
                Kept.give(chip.onMouseClickedProperty(), guarded(e -> {
                    if (!hidden.remove(l.key())) hidden.add(l.key());
                    // The chip's own look changed even where the lays did not: the chips as setData() draws them
                    // (a draw lets go of what it does not ask for, the range buttons too), then the lines laid again.
                    chipsAgain();
                    relay();
                }));
                return chip;
            }));
        }
        if (source != null) {
            chips.add(Kept.scope("+ a series", () -> {
                boolean open = setup.pickerOpen();
                Label add = Kept.label(open ? "+ a series ▴" : "+ a series");
                add.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-padding: 3 10 3 10; -fx-background-radius: 12;"
                        + " -fx-border-radius: 12; -fx-border-width: 1; -fx-border-style: dashed; -fx-border-color: " + Palette.ACCENT + ";"
                        + " -fx-cursor: hand; -fx-background-color: " + (open ? Palette.CONTROL : "transparent") + ";");
                HistoryScreen.tip(add, open ? "Closes the picker; the lines stay."
                        : "Any figure the history keeps, on this chart: a search over every series, and City History's topics.");
                Kept.give(add.onMouseClickedProperty(), guarded(e -> openPicker(!setup.pickerOpen())));
                return add;
            }));
        }
        Kept.set(legend.getChildren(), chips);
    }

    private void buildRanges() {
        List<javafx.scene.Node> buttons = new ArrayList<>();
        for (int i = 0; i < ChartModel.RANGE_NAMES.length; i++) {
            int months = i < ChartModel.RANGES.length ? ChartModel.RANGES[i] : ChartModel.ALL;
            Label r = Kept.label(ChartModel.RANGE_NAMES[i]);
            r.setUserData(months);
            Kept.give(r.onMouseClickedProperty(), guarded(e -> { window.showRange(months); moved(true); }));
            buttons.add(r);
        }
        Kept.set(ranges.getChildren(), buttons);
        paintRanges();
    }

    /** The range button lit is the one the window still shows exactly; a pan or a wheel lights none. */
    private void paintRanges() {
        for (javafx.scene.Node n : ranges.getChildren()) {
            int months = (Integer) n.getUserData();
            boolean on = window.range() == months && window.onRange();
            n.setStyle(Palette.figure(Palette.SIZE_LABEL, on ? Palette.TEXT : Palette.TEXT_2)
                    + " -fx-padding: 4 9 4 9; -fx-background-radius: 6; -fx-cursor: hand;"
                    + " -fx-background-color: " + (on ? Palette.CONTROL : "transparent") + ";");
        }
    }

    /* =====================================================================
       THE GEOMETRY
       ===================================================================== */

    private int laneRows() { return Math.max(1, ChartModel.laneCount(lanes)); }

    /** Whether the first pane draws a right axis: a shown line laid there (before the first lay, one handed for it). */
    private boolean anyOnRight() {
        if (lays == null) {
            if (right == null) return false;
            for (Line l : lines) if (l.side() == 1) return true;
            return false;
        }
        for (ChartModel.Lay y : lays) if (y != null && y.pane() == 0 && y.side() == 1) return true;
        return false;
    }

    private double plotBottom()     { return top + plotH; }
    private double episodesTop()    { return plotBottom() + TIME_ROW + 4; }
    private double flagsTop()       { return main ? episodesTop() + laneRows() * EPISODE_ROW + 4 : plotBottom() + TIME_ROW; }
    private double canvasHeight()   { return main ? flagsTop() + FLAG_ROW + 2 : plotBottom() + TIME_ROW + (flagLane() ? SMALL_FLAG_ROW + 2 : 0); }

    /**
     * Whether the decision lane is drawn: always on the big chart, and on a
     * small one handed a decision to show (0.7.38: the Bank's rates and
     * Finances' debt and rate were handed theirs and drew none).
     */
    private boolean flagLane()      { return main || !flags.isEmpty(); }

    /** The lane's height: the big chart's, or a small chart's. */
    private double flagRow()        { return main ? FLAG_ROW : SMALL_FLAG_ROW; }

    private void layoutCanvases() {
        geometry();
        draw();
    }

    /** The canvases' sizes and the legend's wrap length for the width and the plot's height, without the draw (fitTo() measures between the two). */
    private void geometry() {
        top = main ? BAND_ROW : 6;
        plotLeft = AXIS_W;
        plotRight = width - (anyOnRight() ? AXIS_W : NO_AXIS_W);
        plot.setWidth(width);
        plot.setHeight(canvasHeight());
        Pieces.prefSize(over, width, canvasHeight());
        if (main) {
            strip.setWidth(width);
            strip.setHeight(OVERVIEW);
            legend.setPrefWrapLength(Math.max(200, width - 380));
        }
        setPrefWidth(main ? width + 30 : width);
        setMaxWidth(main ? width + 30 : width);
    }

    private double plotW() { return Math.max(1, plotRight - plotLeft); }

    private double xOf(double month) { return ChartModel.x(month, window.lo(), window.hi(), plotLeft, plotW()); }

    private double monthAt(double x) { return ChartModel.month(x, window.lo(), window.hi(), plotLeft, plotW()); }

    /* =====================================================================
       THE SCALES, FIT TO WHAT IS SHOWN
       ===================================================================== */

    private boolean shown(Line l) { return !main || !hidden.contains(l.key()); }

    /**
     * Line k's value at index i in its axis's units, or NaN: its index while the index is on and it
     * has one (ChartModel.indexed()), else through toPlot; then the log, on a log scale.
     */
    private double plotted(int k, int i) {
        double[] ix = k < idx.length ? idx[k] : null;
        double v = ChartModel.at(ix != null ? ix : lines.get(k).values(), i);
        if (Double.isNaN(v)) return Double.NaN;
        double p = ix != null ? v : lines.get(k).toPlot().applyAsDouble(v);
        if (log) return p > 0 ? Math.log10(p) : Double.NaN;
        return p;
    }

    /** Whether the stack is drawn: handed one, and the index off (an index of layers stacked from zero means nothing). */
    private boolean stackDrawn() { return stack != null && !setup.index(); }

    /** Line k's lay, or - before the first, or for a line laid since - its pane's first, on the side it was handed. */
    private ChartModel.Lay layOf(int k) {
        if (lays != null && k < lays.length) return lays[k];
        return shown(lines.get(k)) ? new ChartModel.Lay(0, lines.get(k).side(), -1) : null;
    }

    /** Each line rebased to 100 at the window's start, while the index is on. */
    private void indexFrame() {
        idx = new double[lines.size()][];
        if (!setup.index()) return;
        for (int k = 0; k < lines.size(); k++) idx[k] = ChartModel.indexed(lines.get(k).values(), months, window.lo(), window.hi());
    }

    /** How far line k moves inside the window - its high less its low, in its axis's units - or NaN for nothing recorded there. */
    private double move(int k) {
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (int i = 0; i < months.size(); i++) {
            int m = months.get(i);
            if (m < window.lo() - 1e-9) continue;
            if (m > window.hi() + 1e-9) break;
            double p = plotted(k, i);
            if (Double.isNaN(p) || Double.isInfinite(p)) continue;
            lo = Math.min(lo, p);
            hi = Math.max(hi, p);
        }
        return hi < lo ? Double.NaN : hi - lo;
    }

    /**
     * What a line is measured in, for the rule: "100 at the start" for a line the index rebases, the
     * unit a picked or City History line carries, else the screen's axis it was handed (its side).
     */
    private String unitOf(int k) {
        return k < idx.length && idx[k] != null ? INDEXED : lines.get(k).unitKey();
    }

    /** The unit every indexed line shares. */
    private static final String INDEXED = "100 at the start";

    /**
     * The own-pane rule run on the shown lines as the window stands (UX23-C, ChartModel.lay()): true
     * when where they are drawn, or which of them the index rebases, changed.
     *
     * A screen's own lines are laid by the rule too (the review's P1: the central bank's M0 was drawn
     * flat on $0 under M2). Each side's largest mover keeps the side the screen handed it, and with it
     * every line of that side that shares with it, does not move in the window, or is dashed - a
     * threshold, a band's edge, a floor, what is expected: drawn to be read against the line beside it.
     * A line that would be drawn flat there is the rule's (its unit the screen's side, so it is read in
     * the screen's words for that side), and takes a pane of its own. The player's place and the index
     * are as for any line.
     */
    private boolean layFrame() {
        indexFrame();
        int n = lines.size();
        double[] mv = new double[n];
        List<Integer> on = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            mv[k] = Double.NaN;
            if (shown(lines.get(k))) {
                on.add(k);
                mv[k] = move(k);
            }
        }
        // Each side's largest mover among the screen's own lines that move.
        double[] anchor = {Double.NaN, Double.NaN};
        for (int k : on) {
            Line l = lines.get(k);
            if (!screensOwn(l) || l.dashed() || !(mv[k] > 0)) continue;
            int s = l.side() == 1 ? 1 : 0;
            if (Double.isNaN(anchor[s]) || mv[k] > anchor[s]) anchor[s] = mv[k];
        }
        String[] units = new String[on.size()];
        double[] moved = new double[on.size()];
        boolean[] apart = new boolean[on.size()];
        // The lines the rule last put in a pane of their own, kept in the key's setup (KFS1, ChartModel.Setup.apart()): a chart made new lays as the one left.
        java.util.Set<String> remembered = setup.apart(main);
        ChartModel.Place[] places = new ChartModel.Place[on.size()];
        for (int j = 0; j < on.size(); j++) {
            int k = on.get(j);
            Line l = lines.get(k);
            units[j] = unitOf(k);
            moved[j] = mv[k];
            apart[j] = remembered.contains(l.key());
            ChartModel.Place p = setup.place(l.key());
            if (p == ChartModel.Place.AUTO && screensOwn(l)) {
                int s = l.side() == 1 ? 1 : 0;
                if (l.dashed() || !(mv[k] > 0) || ChartModel.shares(mv[k], anchor[s], apart[j])) {
                    p = s == 1 ? ChartModel.Place.RIGHT : ChartModel.Place.LEFT;
                }
            }
            places[j] = p;
        }
        ChartModel.Lay[] laid = ChartModel.lay(units, moved, places, apart);
        ChartModel.Lay[] now = new ChartModel.Lay[n];
        java.util.Set<String> nowApart = new java.util.HashSet<>();
        for (int j = 0; j < on.size(); j++) {
            ChartModel.Lay y = laid[j];
            // `under` names a line of the shown ones; the chart's index of it.
            now[on.get(j)] = new ChartModel.Lay(y.pane(), y.side(), y.under() < 0 ? -1 : on.get(y.under()));
            if (y.under() >= 0) nowApart.add(lines.get(on.get(j)).key());
        }
        boolean[] rebased = new boolean[n];
        for (int k = 0; k < n && k < idx.length; k++) rebased[k] = idx[k] != null;
        boolean changed = !java.util.Arrays.equals(now, lays) || !java.util.Arrays.equals(rebased, rebasedLast);
        lays = now;
        moves = mv;
        remembered.clear();
        remembered.addAll(nowApart);
        rebasedLast = rebased;
        return changed;
    }

    /** A screen's own line, which the rule lays against the side it was handed: not one of City History's or the picker's, and not while the index rebases every line. */
    private boolean screensOwn(Line l) { return !l.ruled() && !setup.index(); }

    /** Which lines the index rebased when last laid: a line whose base falls to zero or below as the window moves has its chip say so. */
    private boolean[] rebasedLast = new boolean[0];

    /** The lays as last drawn (ChartCheck); null before the first. */
    ChartModel.Lay[] lays() { return lays == null ? null : lays.clone(); }

    /** How many panes the last frame drew (ChartCheck). */
    int paneCount() { return panes.length; }

    /** The words a pane's side is read in, as the last frame drew it (ChartCheck: a screen's line in a pane of its own reads in the screen's words). */
    Axis axisOf(int pane, int side) { return axisAt(pane, side); }

    /** Whether the last frame's panes all end inside the plot (ChartCheck: many panes on a small chart). */
    boolean panesInsidePlot() {
        return panes.length == 0 || panes[panes.length - 1].y() + panes[panes.length - 1].h() <= plotBottom() + .5;
    }

    /**
     * What the chart says of the index while it is on - "Index · 100 at Mar 1925", the window's first
     * month - and null while it is off: the switch's words on a big chart, and on a small one, which has
     * no switch, written on its plot (the review's P2: a small chart read 100...150 with no unit).
     * Package-private: ChartCheck reads it.
     */
    String indexSays() {
        return setup.index() ? "Index · 100 at " + CityCalendar.formatShort(window.firstMonthShown()) : null;
    }

    /** What a small chart last wrote on its plot of the index (null: nothing; ChartCheck). */
    String indexWritten;

    /** On a small chart with the index on, indexSays() at the plot's top left, over a strip of its ground so a line under it does not cut it. */
    private void drawIndexWords(GraphicsContext g) {
        indexWritten = indexSays();
        if (indexWritten == null || panes.length == 0) return;
        g.setFont(Palette.Fonts.sansFont(10));
        double w = Math.min(plotW() - 4, textWidth(indexWritten, g.getFont()) + 8);
        g.setFill(Color.web(Palette.STAGE, .85));
        g.fillRect(plotLeft + 2, panes[0].y() + 2, w, 14);
        g.setFill(Color.web(Palette.TEXT_2));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(fit(indexWritten, w - 8, g.getFont()), plotLeft + 6, panes[0].y() + 9);
        g.setTextBaseline(VPos.BASELINE);
    }

    /**
     * The panes for the plot's height: each line's pane from its lay, the first FIRST_PANE_WEIGHT times
     * the height of each other, a gap between two for the lower one's title - the plot as tall as it was,
     * divided, so the page around it never moves.
     */
    private PaneAt[] paneFrame() {
        int count = 1;
        if (lays != null) count = Math.max(1, ChartModel.paneCount(lays));
        double gap = main ? PANE_GAP : SMALL_PANE_GAP;
        // Every pane keeps MIN_PANE_H while the gaps can give it up; past that (many panes on a small chart) the
        // gaps close and the panes share what is left, so the last never runs past the plot (the review's P3).
        if (count > 1 && plotH - (count - 1) * gap < count * MIN_PANE_H) gap = Math.max(0, (plotH - count * MIN_PANE_H) / (count - 1));
        double room = Math.max(0, plotH - (count - 1) * gap);
        double one = room / (FIRST_PANE_WEIGHT + count - 1);
        PaneAt[] out = new PaneAt[count];
        double y = top;
        for (int p = 0; p < count; p++) {
            double h = p == 0 ? one * FIRST_PANE_WEIGHT : one;
            out[p] = new PaneAt(y, h, scales(p, h));
            y += h + gap;
        }
        return out;
    }

    /** A pane's two scales for the window: {left, right}; null for a side with nothing on it. */
    private ChartModel.Scale[] scales(int pane, double h) {
        ChartModel.Scale[] out = new ChartModel.Scale[2];
        int ticks = (int) Math.max(pane == 0 ? 3 : 2, Math.min(9, Math.round(h / 52)));
        for (int side = 0; side < 2; side++) {
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            boolean any = false;
            for (int k = 0; k < lines.size(); k++) {
                ChartModel.Lay y = layOf(k);
                if (y == null || y.pane() != pane || y.side() != side) continue;
                any = true;
                for (int i = 0; i < months.size() && i < lines.get(k).values().length; i++) {
                    int m = months.get(i);
                    if (m < window.lo() - 1e-9 || m > window.hi() + 1e-9) continue;
                    double p = plotted(k, i);
                    if (Double.isNaN(p) || Double.isInfinite(p)) continue;
                    lo = Math.min(lo, p);
                    hi = Math.max(hi, p);
                }
            }
            if (pane == 0 && side == 0 && stackDrawn()) {
                any = true;
                double[] reach = stackReach();
                lo = Math.min(lo, reach[0]);
                hi = Math.max(hi, reach[1]);
            }
            if (!any || hi < lo) continue;
            Axis a = axisAt(pane, side);
            out[side] = log ? ChartModel.logScale(lo, hi)
                    : ChartModel.niceScale(lo, hi, ticks, a != null && a.fromZero());
        }
        return out;
    }

    /**
     * The words a pane's side is read in: the axis its lines share - a picked line's own, or the one the
     * screen handed for the side a screen's line came on - or null, for bare figures, where its lines'
     * units differ (the player put them together) or they are indexed.
     */
    private Axis axisAt(int pane, int side) {
        Object said = null;
        Axis words = null;
        boolean any = false;
        for (int k = 0; k < lines.size(); k++) {
            ChartModel.Lay y = layOf(k);
            if (y == null || y.pane() != pane || y.side() != side) continue;
            Line l = lines.get(k);
            if (k < idx.length && idx[k] != null) return null;
            Axis a = l.axis() != null ? l.axis() : l.side() == 0 ? left : right;
            Object key = l.unit() != null ? l.unit() : a;
            if (!any) { said = key; words = a; any = true; }
            else if (!java.util.Objects.equals(said, key)) return null;
        }
        if (!any && pane == 0 && side == 0 && stackDrawn()) return left;
        return words;
    }

    /** What the stack's first three layers reach in the window, summed from zero (ChartModel.stackReach()). */
    private double[] stackReach() {
        return ChartModel.stackReach(months, stack.layers(), 3, window.lo(), window.hi(), stack.toPlot());
    }

    /* =====================================================================
       DRAWING
       ===================================================================== */

    /**
     * Draws the chart, its overview and its card, and lights the range button
     * the window still matches.
     *
     * A FAULT HERE NEVER REACHES JAVAFX (0.7.50). This runs from the
     * pointer's handlers, and JavaFX fires one of them - the pointer leaving
     * - from inside its own removal of a page. Jerus's 0.7.49 chart threw
     * there, and the exception went up through the page's children list half
     * way through the change: the page's children before the one holding the
     * chart had been taken off the scene and were still in the list. So a
     * frame that fails is skipped:
     * the canvas is cleared, the card hidden, and the fault written to the
     * log with its stack trace, once for this chart.
     */
    void draw() {
        try {
            paint();
        } catch (RuntimeException e) {
            skipFrame(e);
        }
    }

    /** Whether this chart has written a fault to the log: once a chart, so a fault on every frame is one entry (0.7.50). */
    private boolean faultLogged;

    /** A fault in this chart, written to the log with its stack trace the first time only. */
    private void fault(String what, RuntimeException e) {
        if (faultLogged) return;
        faultLogged = true;
        GameLog.failure("A chart failed " + what + " (TimeChart; this chart reports no more of its faults)", e);
    }

    /**
     * A frame that failed, skipped: the state a drawing step saved put back
     * (each saves one at a time, and a restore with nothing saved does
     * nothing), the canvases cleared, the card hidden, and the fault logged.
     */
    private void skipFrame(RuntimeException e) {
        try {
            GraphicsContext g = plot.getGraphicsContext2D();
            g.restore();
            g.setLineDashes((double[]) null);
            g.setTextAlign(TextAlignment.LEFT);
            g.setTextBaseline(VPos.BASELINE);
            g.clearRect(0, 0, plot.getWidth(), plot.getHeight());
            if (main) strip.getGraphicsContext2D().clearRect(0, 0, strip.getWidth(), strip.getHeight());
            Kept.give(card.visibleProperty(), false);
        } catch (RuntimeException ignored) {
            // The fault below is what is worth reading.
        }
        fault("drawing, and the frame was skipped", e);
    }

    /**
     * A handler that cannot throw into JavaFX's event dispatch (0.7.50): what
     * it throws is the chart's fault, logged once, and the event is dropped.
     * Every pointer, wheel and click handler on the chart is one of these.
     */
    private <T extends javafx.event.Event> javafx.event.EventHandler<T> guarded(javafx.event.EventHandler<T> h) {
        return e -> {
            try {
                h.handle(e);
            } catch (RuntimeException ex) {
                fault("handling " + e.getEventType() + ", and the event was dropped", ex);
            }
        };
    }

    /** How many frames this chart has painted (KeptCheck counts them: a chart on a kept page is told its data at every draw). */
    int paints;

    /** One frame: draw()'s, which catches what it throws. */
    private void paint() {
        if (!(width > 0)) return;
        paints++;
        drawn.clear();
        // Laid again for the window as it stands, but not under a drag in hand (the panes stay put while it moves).
        if (lays == null || !dragging) {
            if (layFrame()) chipsAgain();
        } else {
            indexFrame();
        }
        plotRight = width - (anyOnRight() ? AXIS_W : NO_AXIS_W);
        GraphicsContext g = plot.getGraphicsContext2D();
        g.clearRect(0, 0, plot.getWidth(), plot.getHeight());
        g.setTextBaseline(VPos.BASELINE);

        panes = paneFrame();
        double bottom = plotBottom();

        // Each pane's ground, and the gridlines of whichever of its axes carries them.
        List<ChartModel.Tick> ticks = ChartModel.timeTicks(window.lo(), window.hi(), plotW());
        for (PaneAt p : panes) {
            ChartModel.Scale grid = p.scale()[0] != null ? p.scale()[0] : p.scale()[1];
            g.setFill(Color.web(Palette.STAGE, main ? .35 : .55));
            g.fillRect(plotLeft, p.y(), plotW(), p.h());
            if (grid != null) {
                g.setStroke(Color.web(Palette.EDGE));
                g.setLineWidth(1);
                for (double t : grid.ticks()) {
                    double y = Math.floor(grid.y(t, p.bottom(), p.h())) + .5;
                    g.strokeLine(plotLeft, y, plotRight, y);
                }
            }
            // The years, down each pane faintly; under the last in words.
            g.setStroke(Color.web(Palette.EDGE, .55));
            for (ChartModel.Tick t : ticks) {
                if (!t.year()) continue;
                double x = Math.floor(xOf(t.month())) + .5;
                g.strokeLine(x, p.y(), x, p.bottom());
            }
        }

        drawBands(g, bottom);
        if (main) drawMarks(g, bottom);
        if (stackDrawn() && panes[0].scale()[0] != null) drawStack(g, panes[0].scale()[0], panes[0]);
        boolean drewAny = drawLines(g);
        drawAxes(g);
        if (main) drawPaneTitles(g);
        else drawIndexWords(g);
        drawTime(g, ticks, bottom);
        if (main) drawEpisodes(g);
        if (flagLane()) drawFlags(g);
        if (!drewAny) {
            // What the screen said when nothing was ever recorded or picked;
            // otherwise the legend has hidden it all, or this window holds none of it.
            boolean allHidden = !lines.isEmpty();
            for (Line l : lines) allHidden &= !shown(l);
            String says = !emptySays.isEmpty() ? emptySays
                    : allHidden ? "every line is hidden - its chip above shows it again"
                    : "nothing recorded in these months";
            g.setFill(Color.web(Palette.TEXT_SPENT));
            g.setFont(Palette.Fonts.sansFont(main ? 13 : 11));
            g.setTextAlign(TextAlignment.CENTER);
            g.fillText(says, plotLeft + plotW() / 2, top + plotH / 2);
            g.setTextAlign(TextAlignment.LEFT);
        }
        drawCrosshair(g, bottom);
        if (main) {
            drawStrip();
            spanSays.setText(CityCalendar.formatShort(window.firstMonthShown()) + " – "
                    + CityCalendar.formatShort(window.lastMonthShown()) + " · "
                    + String.format("%,d months", window.monthsShown()));
            paintRanges();
            paintWindowRow();
        }
        fillCard();
    }

    private void drawBands(GraphicsContext g, double bottom) {
        double lastLabelEnd = -1;
        g.setFont(Palette.Fonts.sansStrongFont(full ? 12 : 11));
        for (YearBook.Band b : bands) {
            double a = Math.max(window.lo(), b.fromMonth() - .5), z = Math.min(window.hi(), b.toMonth() + .5);
            if (z <= a) continue;
            double xa = xOf(a), xz = xOf(z);
            boolean lit = pinned == b || (pinned == null && hovered() == b);
            g.setFill(Color.web(Palette.TEXT_2, lit ? RECESSION_SHADE * 1.8 : RECESSION_SHADE));
            g.fillRect(xa, top, Math.max(1, xz - xa), plotH);
            if (!main) continue;
            // The band's name on it, where the band begins in view - unless the last name is still there.
            double start = xOf(Math.max(window.lo(), b.fromMonth() - .5));
            g.setStroke(Color.web(Palette.TEXT_3, .8));
            g.setLineWidth(1);
            g.setLineDashes(2, 3);
            g.strokeLine(Math.floor(start) + .5, top - 6, Math.floor(start) + .5, bottom);
            g.setLineDashes((double[]) null);
            String name = b.name();
            double w = textWidth(name, g.getFont());
            // Whole and inside the plot, or not at all (UXE1: it ran to the axis's gutter, and past the canvas with no axis there).
            if (start + 4 > lastLabelEnd && start + 4 + w <= plotRight - EDGE_PAD) {
                g.setFill(Color.web(lit ? Palette.TEXT : Palette.TEXT_2));
                g.fillText(name, start + 4, top - 6);
                drawn("band", name, start, start + 4, top - 6, g.getFont());
                lastLabelEnd = start + 4 + w + 10;
            }
        }
    }

    /** How near a mark the pointer must be, in pixels, for the card to say it (0.7.45). */
    static final double MARK_REACH = 5;

    /** The marks in view: a dashed hairline in the muted ink through the plot, and its word at the plot's top (0.7.45). */
    private void drawMarks(GraphicsContext g, double bottom) {
        if (marks.isEmpty()) return;
        g.setFont(Palette.Fonts.sansFont(10));
        g.setTextAlign(TextAlignment.LEFT);
        for (ChartModel.Mark mk : marks) {
            if (mk.month() < window.lo() - .5 || mk.month() > window.hi() + .5) continue;
            double x = Math.floor(xOf(mk.month())) + .5;
            boolean near = !Double.isNaN(hoverX) && Math.abs(hoverX - x) <= MARK_REACH && inPlot(hoverX, hoverY);
            g.setStroke(Color.web(Palette.TEXT_MUTED, near ? 1 : .75));
            g.setLineWidth(1);
            g.setLineDashes(4, 4);
            g.strokeLine(x, top, x, bottom);
            g.setLineDashes((double[]) null);
            g.setFill(Color.web(near ? Palette.TEXT_2 : Palette.TEXT_MUTED));
            // Its word to the line's right, or turned to its left where the plot's edge is nearer than the word (UXE1: "ba").
            String word = "basket";
            if (!g.getFont().equals(markFont)) {
                markFont = g.getFont();
                markWidth = textWidth(word, markFont);
            }
            double w = markWidth;
            double wx = x + 4 + w <= plotRight - EDGE_PAD ? x + 4 : x - 4 - w;
            if (wx < plotLeft + EDGE_PAD) continue;
            g.fillText(word, wx, top + 12);
            drawn("mark", word, x, wx, top + 12, g.getFont());
        }
    }

    /** A word this frame drew at baseline (x, y), left-aligned, in `f`, for drawnWords(). */
    private void drawn(String what, String word, double at, double x, double y, Font f) {
        drawn.add(new Said(what, word, word, at, x, y, 0, f));
    }

    /** The words the last frame drew on the plot and its lanes, each its box measured now (UXE1; DrawnEdgeCheck through ui.EdgeBench). */
    List<Drawn> drawnWords() {
        List<Drawn> out = new ArrayList<>(drawn.size());
        for (Said s : drawn) {
            if (s.f() == null) {
                out.add(new Drawn(s.what(), s.text(), s.whole(), s.at(), s.x(), s.y(), s.w(), 0));
                continue;
            }
            MEASURE.setFont(s.f());
            MEASURE.setText(s.text());
            javafx.geometry.Bounds b = MEASURE.getLayoutBounds();
            out.add(new Drawn(s.what(), s.text(), s.whole(), s.at(), s.x(), s.y() + b.getMinY(), b.getWidth(), b.getHeight()));
        }
        return List.copyOf(out);
    }

    /** Whether the last frame turned the pennant of the flag at `month` to the left (UXE1; DrawnEdgeCheck through ui.EdgeBench). */
    boolean flagTurned(int month) { return turnedFlags.contains(month); }

    /** What the pointer at the tip of the pennant of the flag at `month` finds, as the hover does: that cluster's month, else -1. */
    int foundAtPennantTip(int month) {
        double r = flagRow() / FLAG_ROW, x = Math.floor(xOf(month)) + .5;
        double tip = turnedFlags.contains(month) ? x - PENNANT * r : x + PENNANT * r;
        return itemAt(tip, flagsTop() + 3 + 4 * r) instanceof ChartModel.Cluster c ? c.month() : -1;
    }

    /** The last frame's plot, its left and right edges, the canvas it is drawn on, and its flag lane's scale: {left, right, canvas width, canvas height, r}. */
    double[] plotEdges() { return new double[] {plotLeft, plotRight, plot.getWidth(), plot.getHeight(), flagRow() / FLAG_ROW}; }

    /** The chart's key (TimeChart.kept()'s): which chart a reading is of. */
    String chartKey() { return key; }

    /** The mark within MARK_REACH of the pointer, or null. */
    private ChartModel.Mark markAt(double x) {
        if (marks.isEmpty() || Double.isNaN(x)) return null;
        for (ChartModel.Mark mk : marks) {
            if (mk.month() < window.lo() - .5 || mk.month() > window.hi() + .5) continue;
            if (Math.abs(x - (Math.floor(xOf(mk.month())) + .5)) <= MARK_REACH) return mk;
        }
        return null;
    }

    private void drawStack(GraphicsContext g, ChartModel.Scale s, PaneAt pane) {
        int n = Math.min(3, stack.layers().length);
        g.save();
        clipTo(g, pane);
        for (int p = n - 1; p >= 0; p--) {
            Color c = Color.web(stack.colour(p));
            g.setFill(c.deriveColor(0, 1, 1, .78));
            g.setStroke(c);
            g.setLineWidth(1);
            // One polygon per unbroken run of months: the top of this layer, then back along the one under it.
            // The runs are ChartModel's (0.7.50, ChartCheck walks them); this only places them.
            for (List<double[]> run : ChartModel.stackRuns(months, stack.layers(), p, window.lo(), window.hi(), stack.toPlot())) {
                List<double[]> at = new ArrayList<>(run.size());
                for (double[] r : run) at.add(new double[] {xOf(r[0]), s.y(r[1], pane.bottom(), pane.h()), s.y(r[2], pane.bottom(), pane.h())});
                fillRun(g, at);
            }
        }
        g.restore();
    }

    private void fillRun(GraphicsContext g, List<double[]> run) {
        g.beginPath();
        g.moveTo(run.get(0)[0], run.get(0)[1]);
        for (int k = 1; k < run.size(); k++) g.lineTo(run.get(k)[0], run.get(k)[1]);
        for (int k = run.size() - 1; k >= 0; k--) g.lineTo(run.get(k)[0], run.get(k)[2]);
        g.closePath();
        g.fill();
        g.beginPath();
        g.moveTo(run.get(0)[0], run.get(0)[1]);
        for (int k = 1; k < run.size(); k++) g.lineTo(run.get(k)[0], run.get(k)[1]);
        g.stroke();
    }

    private void clipToPlot(GraphicsContext g) {
        g.beginPath();
        g.rect(plotLeft, top - 1, plotW(), plotH + 2);
        g.clip();
    }

    /** ...or to one pane: a line drawn in its pane never strays into the next one's. */
    private void clipTo(GraphicsContext g, PaneAt p) {
        g.beginPath();
        g.rect(plotLeft, p.y() - 1, plotW(), p.h() + 2);
        g.clip();
    }

    /** The pane a line is drawn in, or null for a line not drawn. */
    private PaneAt paneOf(int k) {
        ChartModel.Lay y = layOf(k);
        return y == null || y.pane() >= panes.length ? null : panes[y.pane()];
    }

    /** The scale a line reads against in its pane, or null for a line not drawn. */
    private ChartModel.Scale scaleOf(int k) {
        PaneAt p = paneOf(k);
        return p == null ? null : p.scale()[layOf(k).side()];
    }

    /** The lines, each month a point, or each bucket of months one where they outnumber the pixels; each in its pane. */
    private boolean drawLines(GraphicsContext g) {
        boolean drew = false;
        int bucket = ChartModel.bucket(window.span(), plotW());
        for (int k = 0; k < lines.size(); k++) {
            Line l = lines.get(k);
            PaneAt pane = paneOf(k);
            ChartModel.Scale s = scaleOf(k);
            if (!shown(l) || s == null) continue;
            g.save();
            clipTo(g, pane);
            g.setLineWidth(main ? 2 : 1.8);
            g.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            g.setStroke(Color.web(l.colour()));
            if (l.dashed()) g.setLineDashes(6, 4); else g.setLineDashes((double[]) null);
            g.beginPath();
            boolean open = false;
            double sum = 0;
            int n = 0, group = Integer.MIN_VALUE;
            double groupMonth = 0;
            for (int i = 0; i <= months.size(); i++) {
                boolean in = i < months.size() && months.get(i) >= window.lo() - bucket && months.get(i) <= window.hi() + bucket;
                int gIdx = i < months.size() ? Math.floorDiv(months.get(i), bucket) : Integer.MAX_VALUE;
                if (gIdx != group || !in) {
                    if (n > 0) {
                        double y = s.y(sum / n, pane.bottom(), pane.h());
                        double x = xOf(groupMonth / n);
                        if (open) g.lineTo(x, y); else { g.moveTo(x, y); open = true; }
                        drew = true;
                    } else if (group != Integer.MIN_VALUE) {
                        open = false;     // a bucket of nothing breaks the line
                    }
                    sum = 0; n = 0; groupMonth = 0; group = gIdx;
                }
                if (!in) { if (i < months.size() && months.get(i) > window.hi() + bucket) break; continue; }
                double p = i < l.values().length ? plotted(k, i) : Double.NaN;
                if (Double.isNaN(p) || Double.isInfinite(p)) continue;
                sum += p;
                groupMonth += months.get(i);
                n++;
            }
            g.stroke();
            g.setLineDashes((double[]) null);
            g.restore();
        }
        return drew || (stackDrawn() && panes.length > 0 && panes[0].scale()[0] != null);
    }

    /** Each pane's axes: in the words its lines share (axisAt()), or bare figures where they share none. */
    private void drawAxes(GraphicsContext g) {
        g.setFont(Palette.Fonts.monoFont(main ? 10.5 : 10));
        for (int pane = 0; pane < panes.length; pane++) {
            PaneAt p = panes[pane];
            for (int side = 0; side < 2; side++) {
                ChartModel.Scale s = p.scale()[side];
                if (s == null) continue;
                Axis a = axisAt(pane, side);
                // An axis carrying one line is read in that line's colour.
                String ink = Palette.TEXT_3;
                int on = 0;
                for (int k = 0; k < lines.size(); k++) {
                    ChartModel.Lay y = layOf(k);
                    if (y != null && y.pane() == pane && y.side() == side) { on++; ink = lines.get(k).colour(); }
                }
                if (on != 1) ink = Palette.TEXT_3;
                g.setFill(Color.web(ink));
                g.setTextAlign(side == 0 ? TextAlignment.RIGHT : TextAlignment.LEFT);
                g.setTextBaseline(VPos.CENTER);
                double x = side == 0 ? plotLeft - 7 : plotRight + 7;
                List<Double> ticks = s.ticks();
                List<String> words = a == null ? null : log ? logTicks(a.tick(), ticks) : ticks(a.tick(), ticks, s.step());
                for (int i = 0; i < ticks.size(); i++) {
                    double t = ticks.get(i);
                    g.fillText(words != null ? words.get(i) : log ? trim(Math.pow(10, t)) : trim(t), x, s.y(t, p.bottom(), p.h()));
                }
            }
        }
        g.setTextBaseline(VPos.BASELINE);
        g.setTextAlign(TextAlignment.LEFT);
    }

    /** Each pane under the first titled in its gap: its lines, and why it is a pane of its own (paneTitle()). */
    private void drawPaneTitles(GraphicsContext g) {
        g.setFont(Palette.Fonts.sansFont(11));
        g.setFill(Color.web(Palette.TEXT_3));
        g.setTextAlign(TextAlignment.LEFT);
        for (int pane = 1; pane < panes.length; pane++) {
            String says = fit(paneTitle(pane), plotW() - 8, g.getFont());
            g.fillText(says, plotLeft + 4, panes[pane].y() - 11);
        }
    }

    /**
     * A pane's title (UX23-C): the lines in it, and why they are not in the first pane - moved under a
     * third as far as another of their unit (the two moves said in the unit), put there by the player,
     * or both the first pane's axes read other units. Package-private: ChartCheck reads it.
     */
    String paneTitle(int pane) {
        List<String> names = new ArrayList<>();
        String why = "";
        for (int k = 0; k < lines.size(); k++) {
            ChartModel.Lay y = layOf(k);
            if (y == null || y.pane() != pane) continue;
            Line l = lines.get(k);
            names.add(l.label());
            if (!why.isEmpty()) continue;
            if (setup.place(l.key()) == ChartModel.Place.OWN) {
                why = "as you put it";
            } else if (y.under() >= 0 && y.under() < lines.size()) {
                boolean known = k < moves.length && y.under() < moves.length;
                double mine = known ? moves[k] : Double.NaN, theirs = known ? moves[y.under()] : Double.NaN;
                // Within the band the rule holds a split line apart in (OWN_PANE_SHARE to OWN_PANE_REJOIN), it says so.
                boolean held = known && Math.min(mine, theirs) >= ChartModel.OWN_PANE_SHARE * Math.max(mine, theirs);
                why = "moved " + moveWords(k) + " to " + lines.get(y.under()).label() + "'s " + moveWords(y.under())
                        + (held ? String.format(", under %.0f%% as far: kept in its own pane until it is back past that",
                                   100 * ChartModel.OWN_PANE_REJOIN)
                           : mine > theirs ? ", over three times as far: a pane each, so the other is not drawn flat"
                           : ", under a third as far: its own pane, so it is not drawn flat");
            } else if (pane > 0) {
                why = "both axes above read other units";
            }
        }
        return String.join(" · ", names) + (why.isEmpty() ? "" : "  -  " + why);
    }

    /** How far line k moved in the window, in its own unit (its index's points while indexed). */
    private String moveWords(int k) {
        double[] v = k < idx.length && idx[k] != null ? idx[k] : lines.get(k).values();
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (int i = 0; i < months.size() && i < v.length; i++) {
            int m = months.get(i);
            if (m < window.lo() - 1e-9 || m > window.hi() + 1e-9 || Double.isNaN(v[i])) continue;
            lo = Math.min(lo, v[i]);
            hi = Math.max(hi, v[i]);
        }
        if (hi < lo) return "nothing";
        if (k < idx.length && idx[k] != null) return String.format("%.0f points", hi - lo);
        return lines.get(k).reads().apply(hi - lo);
    }

    /** An axis's gridlines as it says them, each in the unit its largest takes (UX8). */
    static List<String> ticks(Tick says, List<Double> ticks, double step) {
        double top = 0;
        for (double t : ticks) top = Math.max(top, Math.abs(t));
        List<String> out = new ArrayList<>();
        for (double t : ticks) out.add(says.says(t, step, top));
        return out;
    }

    /** The most characters a gridline's words have beside the plot: AXIS_W less its gap, at the axis's face. */
    static final int TICK_CHARS = 9;

    /**
     * ...a log axis's, given the powers of ten its gridlines are: all in one
     * unit too, the largest's ("$0.001T · $0.01T · $0.1T · $1T"), or where a
     * city's whole rise is on the axis and the smallest would not fit beside
     * the plot, the largest unit under it in which every one does (and where
     * ten powers of ten fit in none, the one that is shortest).
     */
    static List<String> logTicks(Tick says, List<Double> powers) {
        double top = 0;
        for (double t : powers) top = Math.max(top, Math.pow(10, t));
        List<String> shortest = null;
        int least = Integer.MAX_VALUE;
        for (int u = Formats.Unit.of(top).ordinal(); u >= 0; u--) {
            double unit = shortest == null ? top : 10 * Formats.Unit.values()[u].size;   // ten of a unit are written in it, a thousand dollars are not yet "$1k"
            List<String> out = new ArrayList<>();
            int most = 0;
            for (double t : powers) {
                String text = says.says(Math.pow(10, t), Math.pow(10, t), unit);
                most = Math.max(most, text.length());
                out.add(text);
            }
            if (most <= TICK_CHARS) return out;
            if (most < least) { least = most; shortest = out; }
        }
        return shortest;
    }

    private void drawTime(GraphicsContext g, List<ChartModel.Tick> ticks, double bottom) {
        g.setFont(Palette.Fonts.monoFont(10.5));
        g.setTextAlign(TextAlignment.CENTER);
        g.setStroke(Color.web(Palette.TEXT_3));
        g.setLineWidth(1);
        double lastEnd = -1e9;
        for (ChartModel.Tick t : ticks) {
            double x = xOf(t.month());
            if (x < plotLeft - .5 || x > plotRight + .5) continue;
            double xr = Math.floor(x) + .5;
            g.strokeLine(xr, bottom, xr, bottom + (t.year() ? 5 : 3));
            double w = textWidth(t.label(), g.getFont());
            double from = Math.max(plotLeft - AXIS_W + 4, Math.min(x - w / 2, width - w - 2));
            if (from < lastEnd + 6) continue;
            g.setFill(Color.web(t.year() ? Palette.TEXT_2 : Palette.TEXT_3));
            g.fillText(t.label(), from + w / 2, bottom + 16);
            lastEnd = from + w;
        }
        g.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * An episode's colour: a crisis or a depression is bad news, the rest are
     * a watch - verdicts, which is what these are. The rule is the model's
     * since 0.7.37 (YearBook.isSevere()), so City History's RUNNING NOW leads
     * with what this draws red; public for the screens that name episodes.
     */
    public static String episodeColour(String kind) {
        return YearBook.isSevere(kind) ? Palette.BAD : Palette.WARN;
    }

    private void drawEpisodes(GraphicsContext g) {
        double y0 = episodesTop();
        g.setFont(Palette.Fonts.sansFont(10));
        g.setFill(Color.web(Palette.TEXT_3));
        g.setTextAlign(TextAlignment.RIGHT);
        g.fillText("episodes", plotLeft - 8, y0 + 12);
        g.setTextAlign(TextAlignment.LEFT);
        g.save();
        g.beginPath();
        g.rect(plotLeft, y0 - 1, plotW(), laneRows() * EPISODE_ROW + 2);
        g.clip();
        g.setFont(Palette.Fonts.sansStrongFont(10));
        for (int i = 0; i < episodes.size(); i++) {
            YearBook.Episode e = episodes.get(i);
            double a = e.fromMonth() - .5, z = e.toMonth() + .5;
            if (z < window.lo() || a > window.hi()) continue;
            double xa = Math.max(plotLeft, xOf(a)), xz = Math.min(plotRight, xOf(z));
            double y = y0 + lanes[i] * EPISODE_ROW;
            Color c = Color.web(episodeColour(e.kind()));
            boolean lit = pinned == e || (pinned == null && hovered() == e);
            g.setFill(c.deriveColor(0, 1, 1, lit ? .38 : .2));
            g.fillRoundRect(xa, y + 1, Math.max(2, xz - xa), EPISODE_ROW - 3, 6, 6);
            g.setStroke(c);
            g.setLineWidth(1);
            g.strokeRoundRect(xa + .5, y + 1.5, Math.max(1, xz - xa - 1), EPISODE_ROW - 4, 6, 6);
            String name = fit(e.name(), xz - xa - 10, g.getFont());
            if (!name.isEmpty()) {
                g.setFill(c.deriveColor(0, 1, 1.15, 1));
                g.fillText(name, xa + 6, y + 12.5);
            }
        }
        g.restore();
    }

    /**
     * A flag's colour: the area its decision is about - money blue, people
     * teal, building pink - and since 0.7.109 (batch Z2) zoning's in the
     * ground's sand (Palette.ORE, the land office's colour for what the
     * ground holds), a colour no other kind takes. Never a verdict. Since R5 a
     * discovery's flag (ResearchView.FLAG_KIND) is the research violet
     * (Palette.DISCOVERY), which no decision's is.
     */
    static String flagColour(String kind) {
        return switch (kind) {
            case DecisionLog.PROMISE -> Palette.PEOPLE;
            case DecisionLog.CONSTRUCTION -> Palette.BUILDING;
            case DecisionLog.ZONING -> Palette.ORE;
            case ResearchView.FLAG_KIND -> Palette.DISCOVERY;
            default -> Palette.MONEY;
        };
    }

    private List<ChartModel.Cluster> clusters() {
        return ChartModel.clusters(flags, window.lo(), window.hi(), plotW(), FLAG_GAP);
    }

    private void drawFlags(GraphicsContext g) {
        double y0 = flagsTop();
        // A small chart's lane is the big chart's drawing at its own height: r is 1 on the big one (0.7.38).
        double r = flagRow() / FLAG_ROW, type = main ? 10 : 9, base = y0 + 3 + 8 * r;
        Font sans = Palette.Fonts.sansFont(type), mono = Palette.Fonts.monoFont(type);
        g.setFont(sans);
        g.setFill(Color.web(Palette.TEXT_3));
        g.setTextAlign(TextAlignment.RIGHT);
        g.fillText("you", plotLeft - 8, y0 + 15 * r);
        g.setTextAlign(TextAlignment.LEFT);
        List<ChartModel.Cluster> cs = clusters();
        Object lit = pinned != null ? pinned : hovered();
        // Each flag's words, whole: a group's count, or one decision's own words (UXE1: placed by placeFlagWords(), never cut).
        double[] xs = new double[cs.size()], ws = new double[cs.size()];
        String[] says = new String[cs.size()];
        for (int k = 0; k < cs.size(); k++) {
            ChartModel.Cluster c = cs.get(k);
            xs[k] = Math.floor(xOf(c.month())) + .5;
            String words = c.count() > 1 ? String.valueOf(c.count()) : c.flags().get(0).entries().get(0).label();
            says[k] = words == null ? "" : words;
            ws[k] = says[k].isEmpty() ? 0 : textWidth(says[k], c.count() > 1 ? mono : sans);
        }
        FlagPlace[] at = placeFlagWords(xs, ws, plotLeft, plotRight, r);
        turnedFlags.clear();
        for (int k = 0; k < cs.size(); k++) {
            ChartModel.Cluster c = cs.get(k);
            double x = xs[k];
            if (at[k].mirrored()) turnedFlags.add(c.month());
            String kind = c.flags().get(0).entries().get(0).kind();
            Color ink = Color.web(flagColour(kind));
            boolean on = lit instanceof ChartModel.Cluster lc && lc.month() == c.month();
            if (on) {
                // The flag's month up through the plot, for the one in hand.
                g.setStroke(ink.deriveColor(0, 1, 1, .7));
                g.setLineDashes(3, 3);
                g.strokeLine(x, top, x, y0 + 2);
                g.setLineDashes((double[]) null);
            }
            g.setStroke(ink);
            g.setFill(ink);
            g.setLineWidth(1.5);
            g.strokeLine(x, y0 + 3, x, y0 + flagRow() - 3);
            // The pennant points to its words: left where they are turned, and where a bare flag stands at the plot's right edge.
            double tip = at[k].mirrored() ? x - PENNANT * r : x + PENNANT * r;
            g.fillPolygon(new double[] {x, tip, x}, new double[] {y0 + 3, y0 + 3 + 4 * r, y0 + 3 + 8 * r}, 3);
            if (!at[k].drawn()) {
                drawn.add(new Said("flag", "", says[k], x, x, base, ws[k], null));   // bare: its whole words' width, none drawn
                continue;
            }
            Font f = c.count() > 1 ? mono : sans;
            g.setFont(f);
            g.setFill(c.count() > 1 ? ink : ink.deriveColor(0, 1, 1, on ? 1 : .85));
            g.fillText(says[k], at[k].x(), base);
            drawn("flag", says[k], x, at[k].x(), base, f);
        }
    }

    /** Where a flag's words stand (UXE1): whether they are drawn, whether turned to the flag's left (its pennant with them), and their left edge. */
    record FlagPlace(boolean drawn, boolean mirrored, double x) { }

    /**
     * Each flag's words placed whole inside the plot (UXE1), for flags at xs, left to right, whose words are ws wide (0 for none),
     * on a lane drawn at r of the big chart's height. To the flag's right, as they read, where they end EDGE_PAD inside the plot's
     * right edge and FLAG_WORDS_GAP clear of the next flag and its words; else turned to its left, the pennant with them, where
     * they clear the pennant of the flag before (and the plot's left edge for the first); else not drawn, the flag bare and its
     * card saying them: never cut (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside"). Laid from the
     * right, so the latest decision has its room first, and words turned left take it from the flag before, whose own then fit
     * what is left or go. A bare flag at the plot's right edge turns its pennant in, so nothing of a flag stands past the plot.
     */
    static FlagPlace[] placeFlagWords(double[] xs, double[] ws, double left, double right, double r) {
        FlagPlace[] out = new FlagPlace[xs.length];
        double limit = right - EDGE_PAD;
        for (int k = xs.length - 1; k >= 0; k--) {
            double x = xs[k], w = ws[k];
            double after = x + WORDS_OFF * r, before = x - WORDS_OFF * r;
            double floor = k > 0 ? xs[k - 1] + PENNANT * r + FLAG_WORDS_GAP : left + EDGE_PAD;
            if (w > 0 && after + w <= limit) {
                out[k] = new FlagPlace(true, false, after);
                limit = x - FLAG_WORDS_GAP;
            } else if (w > 0 && before - w >= floor) {
                out[k] = new FlagPlace(true, true, before - w);
                limit = before - w - FLAG_WORDS_GAP;
            } else {
                boolean in = x + PENNANT * r > right;
                out[k] = new FlagPlace(false, in, x);
                limit = (in ? x - PENNANT * r : x) - FLAG_WORDS_GAP;
            }
        }
        return out;
    }

    /** The month under the pointer through every pane, and a dot where each line crosses it, in its own pane. */
    private void drawCrosshair(GraphicsContext g, double bottom) {
        if (!inPlot(hoverX, hoverY) || months.isEmpty() || dragging) return;
        int i = ChartModel.nearest(months, monthAt(hoverX));
        if (i < 0) return;
        double x = Math.floor(xOf(months.get(i))) + .5;
        if (x < plotLeft || x > plotRight) return;
        g.setStroke(Color.web(Palette.TEXT, .6));
        g.setLineWidth(1);
        g.strokeLine(x, top, x, bottom);
        for (int k = 0; k < lines.size(); k++) {
            Line l = lines.get(k);
            PaneAt pane = paneOf(k);
            ChartModel.Scale s = scaleOf(k);
            if (!shown(l) || s == null || i >= l.values().length) continue;
            double p = plotted(k, i);
            if (Double.isNaN(p) || Double.isInfinite(p)) continue;
            double y = s.y(p, pane.bottom(), pane.h());
            g.setFill(Color.web(Palette.STAGE));
            g.fillOval(x - 4, y - 4, 8, 8);
            g.setStroke(Color.web(l.colour()));
            g.setLineWidth(2);
            g.strokeOval(x - 4, y - 4, 8, 8);
        }
    }

    /* ---------------------------- the overview ---------------------------- */

    private double stripX(double month) {
        return ChartModel.x(month, window.first(), window.last(), 0, strip.getWidth());
    }

    private double stripMonth(double x) {
        return ChartModel.month(x, window.first(), window.last(), 0, strip.getWidth());
    }

    private void drawStrip() {
        double w = strip.getWidth(), h = strip.getHeight();
        GraphicsContext g = strip.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(Color.web(Palette.STAGE));
        g.fillRoundRect(0, 0, w, h, 8, 8);
        double lo = window.first(), hi = window.last();
        if (!(hi > lo)) return;
        // The recessions, faintly, over the whole run.
        g.setFill(Color.web(Palette.TEXT_2, .08));
        for (YearBook.Band b : bands) {
            double xa = stripX(b.fromMonth() - .5), xz = stripX(b.toMonth() + .5);
            g.fillRect(xa, 0, Math.max(1, xz - xa), h);
        }
        // The first line shown, over the whole history, on its own scale.
        Line first = null;
        for (Line l : lines) if (shown(l)) { first = l; break; }
        double ground = h - 16;
        if (first != null) {
            double[] r = new double[] {Double.MAX_VALUE, -Double.MAX_VALUE};
            for (int i = 0; i < months.size() && i < first.values().length; i++) {
                double v = first.values()[i];
                if (Double.isNaN(v)) continue;
                double p = first.toPlot().applyAsDouble(v);
                r[0] = Math.min(r[0], p);
                r[1] = Math.max(r[1], p);
            }
            if (r[1] >= r[0]) {
                double span = r[1] > r[0] ? r[1] - r[0] : 1;
                Color c = Color.web(first.colour());
                int bucket = ChartModel.bucket(hi - lo, w);
                List<double[]> pts = new ArrayList<>();
                double sum = 0, at = 0;
                int n = 0, group = Integer.MIN_VALUE;
                for (int i = 0; i <= months.size(); i++) {
                    int gIdx = i < months.size() ? Math.floorDiv(months.get(i), bucket) : Integer.MAX_VALUE;
                    if (gIdx != group) {
                        if (n > 0) pts.add(new double[] {stripX(at / n), 4 + (ground - 6) * (1 - (sum / n - r[0]) / span)});
                        sum = 0; at = 0; n = 0; group = gIdx;
                    }
                    if (i >= months.size() || i >= first.values().length || Double.isNaN(first.values()[i])) continue;
                    sum += first.toPlot().applyAsDouble(first.values()[i]);
                    at += months.get(i);
                    n++;
                }
                if (pts.size() >= 2) {
                    g.setFill(c.deriveColor(0, 1, 1, .12));
                    g.beginPath();
                    g.moveTo(pts.get(0)[0], ground);
                    for (double[] p : pts) g.lineTo(p[0], p[1]);
                    g.lineTo(pts.get(pts.size() - 1)[0], ground);
                    g.closePath();
                    g.fill();
                    g.setStroke(c);
                    g.setLineWidth(1.4);
                    g.beginPath();
                    g.moveTo(pts.get(0)[0], pts.get(0)[1]);
                    for (double[] p : pts) g.lineTo(p[0], p[1]);
                    g.stroke();
                }
            }
        }
        // The years along its foot.
        g.setFont(Palette.Fonts.monoFont(9.5));
        g.setFill(Color.web(Palette.TEXT_3));
        g.setTextAlign(TextAlignment.CENTER);
        double lastEnd = -1e9;
        for (ChartModel.Tick t : ChartModel.timeTicks(lo, hi, w)) {
            double x = stripX(t.month());
            double tw = textWidth(t.label(), g.getFont());
            double from = Math.max(2, Math.min(x - tw / 2, w - tw - 2));
            if (from < lastEnd + 8) continue;
            g.fillText(t.label(), from + tw / 2, h - 4);
            lastEnd = from + tw;
        }
        g.setTextAlign(TextAlignment.LEFT);
        // Outside the window dimmed; the window framed, with a handle at each edge.
        double xl = stripX(window.lo()), xr = stripX(window.hi());
        g.setFill(Color.web(Palette.STAGE, .55));
        g.fillRect(0, 0, Math.max(0, xl), h);
        g.fillRect(xr, 0, Math.max(0, w - xr), h);
        g.setStroke(Color.web(Palette.TEXT));
        g.setLineWidth(1.5);
        g.strokeRoundRect(xl, 1, Math.max(2, xr - xl), h - 2, 6, 6);
        g.setFill(Color.web(Palette.TEXT));
        g.fillRoundRect(xl - 3, h / 2 - 9, 6, 18, 3, 3);
        g.fillRoundRect(xr - 3, h / 2 - 9, 6, 18, 3, 3);
    }

    /* =====================================================================
       WHAT IS UNDER THE POINTER, AND THE CARD
       ===================================================================== */

    private boolean inPlot(double x, double y) {
        return !Double.isNaN(x) && x >= plotLeft && x <= plotRight && y >= top && y <= plotBottom();
    }

    /** The band, the episode or the flag under the pointer, or null. */
    private Object hovered() { return itemAt(hoverX, hoverY); }

    private Object itemAt(double x, double y) {
        if (Double.isNaN(x) || x < plotLeft || x > plotRight) return null;
        double m = monthAt(x);
        if (main && y >= 0 && y <= plotBottom()) {
            for (YearBook.Band b : bands) if (m >= b.fromMonth() - .5 && m <= b.toMonth() + .5) return b;
            return null;
        }
        if (!main && y >= top && y <= plotBottom()) {
            for (YearBook.Band b : bands) if (m >= b.fromMonth() - .5 && m <= b.toMonth() + .5) return b;
            return null;
        }
        if (!main && !flagLane()) return null;
        double e0 = episodesTop();
        if (main && y >= e0 && y < e0 + laneRows() * EPISODE_ROW) {
            int row = (int) ((y - e0) / EPISODE_ROW);
            for (int i = 0; i < episodes.size(); i++) {
                YearBook.Episode e = episodes.get(i);
                if (lanes[i] == row && m >= e.fromMonth() - .5 && m <= e.toMonth() + .5) return e;
            }
            return null;
        }
        double f0 = flagsTop();
        if (y >= f0 && y <= f0 + flagRow()) {
            ChartModel.Cluster best = null;
            double bestD = FLAG_GAP, r = flagRow() / FLAG_ROW;
            for (ChartModel.Cluster c : clusters()) {
                double d = x - xOf(c.month());
                // A pennant turned to the left reaches as far that way as its tip, and a little past it (UXE1).
                double from = turnedFlags.contains(c.month()) ? -(PENNANT * r) - 2 : -6;
                if (d >= from && d < bestD) { best = c; bestD = d; }
            }
            return best;
        }
        return null;
    }

    /** Fills the card for what is pinned, or else what is under the pointer; hides it when there is nothing. */
    private void fillCard() {
        card.getChildren().clear();
        Object item = pinned;
        double at = pinnedX;
        boolean crosshair = false;
        if (item == null && !dragging && !Double.isNaN(hoverX)) {
            item = hovered();
            at = hoverX;
            crosshair = inPlot(hoverX, hoverY);
        }
        if (crosshair) {
            crosshairCard((item instanceof YearBook.Band b) ? b : null);
        } else if (item instanceof YearBook.Band b) {
            bandCard(b);
        } else if (item instanceof YearBook.Episode e) {
            episodeCard(e);
        } else if (item instanceof ChartModel.Cluster c) {
            flagCard(c);
        }
        if (card.getChildren().isEmpty()) {
            Kept.give(card.visibleProperty(), false);
            return;
        }
        if (pinned != null) card.getChildren().add(caption("Click anywhere else to close.", Palette.TEXT_SPENT));
        Kept.give(card.visibleProperty(), true);
        card.applyCss();
        double w = Math.min(CARD_W, card.prefWidth(-1)), h = card.prefHeight(w);
        card.resize(w, h);
        double x = at + 14 + w <= width ? at + 14 : at - 14 - w;
        double y = top + 8;
        if (item instanceof YearBook.Episode) y = Math.max(0, episodesTop() - h - 6);
        if (item instanceof ChartModel.Cluster) y = Math.max(0, flagsTop() - h - 6);
        card.relocate(Math.max(0, x), y);
    }

    private static Label caption(String text, String colour) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(CARD_W - 20);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, colour));
        return l;
    }

    private static Label head(String text) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(CARD_W - 20);
        l.setStyle(Palette.Fonts.sansSemiBold() + " -fx-font-size: " + Palette.SIZE_BODY + "px; -fx-text-fill: " + Palette.TEXT + ";");
        return l;
    }

    private static HBox row(String colour, String name, String value) {
        Region dot = new Region();
        dot.setMinSize(8, 8);
        Pieces.prefSize(dot, 8, 8);
        dot.setMaxSize(8, 8);
        dot.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 4;");
        Label n = new Label(name);
        n.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_2));
        n.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label v = new Label(value);
        v.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
        v.setMinWidth(Region.USE_PREF_SIZE);
        HBox r = new HBox(6, dot, n, gap, v);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setMinWidth(180);
        return r;
    }

    /** The folded years at the front of the months this chart is handed (0.7.55; HistorySave.yearlyPoints()). */
    void setYearly(int years) { yearly = Math.max(0, years); }

    /**
     * What the card reads at month index i (UX23-C): each shown line in its own unit, as the line reads
     * itself - never another line's axis, nor a pane's - and, while the index is on, its index beside it.
     * {colour, name, value} each. Package-private: ChartCheck reads it.
     */
    List<String[]> readings(int i) {
        List<String[]> out = new ArrayList<>();
        for (int k = 0; k < lines.size(); k++) {
            Line l = lines.get(k);
            if (!shown(l)) continue;
            double v = i >= 0 && i < l.values().length ? l.values()[i] : Double.NaN;
            String says = Double.isNaN(v) ? "not recorded" : l.reads().apply(v);
            double[] ix = k < idx.length ? idx[k] : null;
            if (ix != null && i >= 0 && i < ix.length && !Double.isNaN(ix[i])) says += String.format("  ·  index %.1f", ix[i]);
            out.add(new String[] {l.colour(), l.label(), says});
        }
        return out;
    }

    private void crosshairCard(YearBook.Band in) {
        int i = ChartModel.nearest(months, monthAt(hoverX));
        if (i < 0) return;
        int m = months.get(i);
        // A folded year reads as its year: a month's average for a flow, its
        // end for a level, its average for a rate (0.7.55).
        String when = i < yearly ? "the year " + CityCalendar.yearOf(m) + ", kept whole" : CityCalendar.formatShort(m);
        card.getChildren().add(head(when + (in == null ? "" : "  ·  " + in.name())));
        for (String[] r : readings(i)) card.getChildren().add(row(r[0], r[1], r[2]));
        if (stack != null) {
            for (int p = 0; p < stack.layers().length; p++) {
                double v = ChartModel.at(stack.layers()[p], i);
                card.getChildren().add(row(stack.colour(p),
                        "  " + stack.name(p), Double.isNaN(v) ? "not recorded" : stack.reads().apply(v)));
            }
        }
        ChartModel.Mark mark = main ? markAt(hoverX) : null;
        if (mark != null) {
            // A mark under the pointer (0.7.45): what the model did that month, in its own words.
            card.getChildren().add(caption(CityCalendar.formatShort(mark.month()) + ": " + mark.words() + ".", Palette.TEXT_2));
        }
        if (in != null) {
            // The band's rule and its numbers, from the year book's record of it; a click keeps them.
            card.getChildren().add(caption(YearBook.trigger("recession") + ": "
                    + YearBook.worstWords("recession", in.depth()) + " at worst ("
                    + CityCalendar.formatShort(in.depthMonth()) + "), " + months(in.months())
                    + ". Click the band for more.", Palette.TEXT_3));
        }
    }

    private void bandCard(YearBook.Band b) {
        YearBook.Episode e = b.episode();
        String kind = e == null ? "recession" : e.kind();
        card.getChildren().add(head(b.name()));
        card.getChildren().add(caption("Named because " + YearBook.trigger(kind) + ", "
                + YearBook.triggerFooter() + ".", Palette.TEXT_2));
        card.getChildren().add(caption("This band: " + CityCalendar.formatShort(b.fromMonth()) + " – "
                + CityCalendar.formatShort(b.toMonth()) + ", " + months(b.months()) + ".", Palette.TEXT));
        card.getChildren().add(caption("Depth: " + YearBook.worstWords("recession", b.depth())
                + " (" + CityCalendar.formatShort(b.depthMonth()) + ").", Palette.TEXT));
        if (e != null && (e.fromMonth() != b.fromMonth() || e.toMonth() != b.toMonth())) {
            card.getChildren().add(caption("The whole " + (kind.equals("depression") ? "depression" : "recession")
                    + ": " + CityCalendar.formatShort(e.fromMonth()) + " – " + CityCalendar.formatShort(e.toMonth())
                    + ", " + months(e.months()) + "; at worst " + YearBook.worstWords(kind, e.worst())
                    + " (" + CityCalendar.formatShort(e.worstMonth()) + ").", Palette.TEXT_2));
        }
    }

    private void episodeCard(YearBook.Episode e) {
        card.getChildren().add(head(e.name()));
        card.getChildren().add(caption("Named because " + YearBook.trigger(e.kind()) + ", "
                + YearBook.triggerFooter() + ".", Palette.TEXT_2));
        card.getChildren().add(caption(CityCalendar.formatShort(e.fromMonth()) + " – "
                + CityCalendar.formatShort(e.toMonth()) + ", " + months(e.months()) + ".", Palette.TEXT));
        card.getChildren().add(caption((YearBook.worstIsHigh(e.kind()) ? "Peak: " : "Depth: ")
                + YearBook.worstWords(e.kind(), e.worst()) + " (" + CityCalendar.formatShort(e.worstMonth()) + ").",
                Palette.TEXT));
    }

    /** At most this many decisions are listed on a flag's card; the rest are counted. */
    static final int CARD_DECISIONS = 10;

    /** A flag's head counts, the two kinds apart (pure): "2 decisions", "1 discovery", "2 decisions · 1 discovery"; none of either reads "0 decisions". */
    static String flagCounts(int decisions, int discoveries) {
        String d = decisions + (decisions == 1 ? " decision" : " decisions");
        String x = discoveries + (discoveries == 1 ? " discovery" : " discoveries");
        if (discoveries == 0) return d;
        return decisions == 0 ? x : d + " · " + x;
    }

    private void flagCard(ChartModel.Cluster c) {
        // The months its decisions were made in (0.7.37): a founding-month flag sits on the axis's first
        // month (ChartModel.onAxis()), and its card still says when each was decided.
        int first = Integer.MAX_VALUE, last = Integer.MIN_VALUE;
        for (ChartModel.Flag f : c.flags()) {
            for (DecisionLog.Entry e : f.entries()) {
                first = Math.min(first, e.month());
                last = Math.max(last, e.month());
            }
        }
        // The flag counts its decisions and its discoveries apart (R5): "2 decisions", "1 discovery", "2 decisions · 1 discovery".
        int discoveries = 0;
        for (ChartModel.Flag f : c.flags()) {
            for (DecisionLog.Entry e : f.entries()) if (ResearchView.FLAG_KIND.equals(e.kind())) discoveries++;
        }
        card.getChildren().add(head(CityCalendar.formatShort(first)
                + (last != first ? " – " + CityCalendar.formatShort(last) : "")
                + "  ·  " + flagCounts(c.count() - discoveries, discoveries)));
        int shown = 0;
        for (ChartModel.Flag f : c.flags()) {
            for (DecisionLog.Entry e : f.entries()) {
                if (shown++ >= CARD_DECISIONS) continue;
                Label l = caption((last != first ? CityCalendar.formatShort(e.month()) + "  " : "") + e.label(), Palette.TEXT);
                Region dot = new Region();
                dot.setMinSize(6, 6);
                dot.setMaxSize(6, 6);
                dot.setStyle("-fx-background-color: " + flagColour(e.kind()) + "; -fx-background-radius: 3;");
                HBox r = new HBox(6, dot, l);
                r.setAlignment(Pos.CENTER_LEFT);
                card.getChildren().add(r);
            }
        }
        if (shown > CARD_DECISIONS) {
            card.getChildren().add(caption("and " + (shown - CARD_DECISIONS) + " more - zoom in to part them.",
                    Palette.TEXT_3));
        }
    }

    private static String months(int n) { return n == 1 ? "1 month" : String.format("%,d months", n); }

    /* =====================================================================
       LISTENING: THE DRAG, THE WHEEL, THE CLICK, THE OVERVIEW
       ===================================================================== */

    private void listen() {
        Kept.give(plot.onMouseMovedProperty(), guarded(e -> {
            hoverX = e.getX();
            hoverY = e.getY();
            Object item = itemAt(hoverX, hoverY);
            Kept.give(plot.cursorProperty(), inPlot(hoverX, hoverY) ? Cursor.OPEN_HAND
                    : item != null ? Cursor.HAND : Cursor.DEFAULT);
            draw();
        }));
        Kept.give(plot.onMouseExitedProperty(), guarded(e -> {
            hoverX = hoverY = Double.NaN;
            draw();
        }));
        Kept.give(plot.onMousePressedProperty(), guarded(e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            pressX = e.getX();
            pressY = e.getY();
            pressLo = window.lo();
            pressHi = window.hi();
        }));
        Kept.give(plot.onMouseDraggedProperty(), guarded(e -> {
            if (Double.isNaN(pressX) || !inPlot(pressX, pressY)) return;
            if (!dragging && Math.abs(e.getX() - pressX) < DRAG_SLOP) return;
            dragging = true;
            Kept.give(plot.cursorProperty(), Cursor.CLOSED_HAND);
            double perPixel = (pressHi - pressLo) / plotW();
            window.setWindow(pressLo - (e.getX() - pressX) * perPixel, pressHi - (e.getX() - pressX) * perPixel);
            hoverX = e.getX();
            hoverY = e.getY();
            moved(false);
        }));
        Kept.give(plot.onMouseReleasedProperty(), guarded(e -> {
            boolean was = dragging;
            dragging = false;
            double px = pressX;
            pressX = Double.NaN;
            if (e.getButton() != MouseButton.PRIMARY || Double.isNaN(px)) return;
            if (was) {
                Kept.give(plot.cursorProperty(), Cursor.OPEN_HAND);
                moved(true);
                return;
            }
            if (e.getClickCount() >= 2 && inPlot(e.getX(), e.getY())) {
                // The double-click: back to the range last picked.
                pinned = null;
                window.reset();
                moved(true);
                return;
            }
            Object item = itemAt(e.getX(), e.getY());
            pinned = item == pinned ? null : item;
            pinnedX = e.getX();
            draw();
        }));
        Kept.give(plot.onScrollProperty(), guarded(this::wheel));
    }

    private void wheel(ScrollEvent e) {
        double x = e.getX();
        if (e.getSource() == strip) x = xOf(stripMonth(e.getX()));
        if (e.getDeltaY() != 0) {
            window.zoom(Math.pow(ChartModel.ZOOM_STEP, e.getDeltaY() / NOTCH), monthAt(x));
        } else if (e.getDeltaX() != 0) {
            window.pan(-e.getDeltaX() * window.span() / plotW());
        } else {
            return;
        }
        e.consume();
        moved(true);
    }

    private void listenToStrip() {
        Kept.give(strip.onMouseMovedProperty(), guarded(e -> {
            double xl = stripX(window.lo()), xr = stripX(window.hi());
            Kept.give(strip.cursorProperty(), Math.abs(e.getX() - xl) <= HANDLE || Math.abs(e.getX() - xr) <= HANDLE ? Cursor.H_RESIZE
                    : e.getX() > xl && e.getX() < xr ? Cursor.MOVE : Cursor.HAND);
        }));
        Kept.give(strip.onMousePressedProperty(), guarded(e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            double xl = stripX(window.lo()), xr = stripX(window.hi());
            if (Math.abs(e.getX() - xl) <= HANDLE) stripMode = 2;
            else if (Math.abs(e.getX() - xr) <= HANDLE) stripMode = 3;
            else if (e.getX() <= xl || e.getX() >= xr) {
                // Outside the window (UX23-C): a drag from here is the new window, the months it spans; a
                // click without one centres the window there, as it always did - on the release.
                stripMode = 4;
                spanned = false;
            } else {
                stripMode = 1;
            }
            dragging = true;
            stripPressX = e.getX();
            pressMonth = stripMonth(e.getX());
            pressLo = window.lo();
            pressHi = window.hi();
        }));
        Kept.give(strip.onMouseDraggedProperty(), guarded(e -> {
            if (stripMode == 0) return;
            double dm = stripMonth(e.getX()) - pressMonth;
            double min = Math.min(ChartModel.MIN_SPAN, window.last() - window.first());
            switch (stripMode) {
                case 1 -> window.setWindow(pressLo + dm, pressHi + dm);
                case 2 -> window.setWindow(Math.min(pressLo + dm, pressHi - min), pressHi);
                case 3 -> window.setWindow(pressLo, Math.max(pressHi + dm, pressLo + min));
                default -> {
                    if (!spanned && Math.abs(e.getX() - stripPressX) < DRAG_SLOP) return;
                    spanned = true;
                    int a = (int) Math.round(pressMonth), z = (int) Math.round(stripMonth(e.getX()));
                    window.setExact(Math.min(a, z), Math.max(a, z));
                }
            }
            moved(false);
        }));
        Kept.give(strip.onMouseReleasedProperty(), guarded(e -> {
            if (stripMode == 0) return;
            if (stripMode == 4 && !spanned) window.pan(pressMonth - (window.lo() + window.hi()) / 2);
            stripMode = 0;
            dragging = false;
            moved(true);
        }));
        Kept.give(strip.onScrollProperty(), guarded(this::wheel));
    }

    /** The window moved: this chart, the charts that follow it, and - once it rests - the page. */
    private void moved(boolean settled) {
        draw();
        // A small chart and its twin full size share one window: the other draws it too (UX23-C).
        if (owner != null) owner.draw();
        if (twin != null) twin.draw();
        for (Runnable r : followers) r.run();
        if (settled) settle.playFromStart();
    }

    /** Drops a pinned card: going into full screen and coming out of it, Esc's way out included (HistoryScreen.setChartFull()). */
    void unpin() {
        pinned = null;
        draw();
    }

    /* ------------------------------ small helpers ------------------------------ */

    /** One Text node, reused to measure a string's width in a font (textWidth()). */
    private static final javafx.scene.text.Text MEASURE = new javafx.scene.text.Text();

    static double textWidth(String s, Font f) {
        MEASURE.setFont(f);
        MEASURE.setText(s);
        return MEASURE.getLayoutBounds().getWidth();
    }

    /** The text, cut with an ellipsis to fit `room` pixels; empty when not even a few letters fit. */
    static String fit(String text, double room, Font f) {
        if (text == null || room < 18) return "";
        if (textWidth(text, f) <= room) return text;
        for (int n = text.length() - 1; n >= 3; n--) {
            String cut = text.substring(0, n).trim() + "…";
            if (textWidth(cut, f) <= room) return cut;
        }
        return "";
    }

    private static String trim(double v) {
        String s = String.format("%.2f", v);
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
