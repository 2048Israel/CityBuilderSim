package ham.citybuildersim.ui;

import ham.citybuildersim.Denomination;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Statement.STATEMENT;
import static ham.citybuildersim.ui.Levers.*;

/**
 * One dial, drawn the one way: a "−" worth one step, a slider that snaps to
 * the step, a "+" worth one step, the reading, and a line under them saying
 * where the ends are, what one step is and what the city is charging.
 *
 * WHY THIS IS A CLASS (0.7.6). Jerus: "all the dials in the policy in the
 * promises section, make them a slider with steps, and a + − on the ends,
 * basically i think it's better if you create an object or class of slider,
 * and then whenever you need it you just call that class and plug in the
 * specific sensitivity, max, min and steps type and all no? or is that
 * already in place?" Half of it was. PolicyScreen.taxLadder was this shape
 * for the tax pages; stageSlider was the same slider without the buttons,
 * for the wage floor, the policy rate, the promises and the fare; and the
 * inflation target, the central bank's holdings and its ceiling were chips,
 * one of them with an ad-hoc pair of buttons of its own. Three shapes of one
 * control, each with its own idea of how wide the reading was and whether
 * the ends were said. This replaced all three: every dial on the policy tab,
 * and the fare on Services, uses the same Ladder with a grid in its own units.
 *
 * THE SENSITIVITY IS THE STEP, AND NOTHING ELSE. The buttons move one step,
 * the slider snaps to it, and the ends line says what it is. There is no
 * second knob - a drag coarser than a click would be two dials in one.
 *
 * STAGED, OR AT ONCE - exactly one of the two. A staged ladder hands the
 * value to its stage callback, which puts it in the policy tab's staged set
 * (or takes it out, back at the city's value) and redraws; the foot bar, or
 * the page's own apply bar, is what makes it real, as it always was. An
 * apply-at-once ladder hands the value to the model straight away - the
 * monetary page's target, holdings and ceiling, which move no price this
 * month and apply at once by design (PolicyScreen's ruleCard(), holdingsCard()
 * and ceilingCard(); THE TARGET, AS A DIAL until 0.7.36).
 * Either way the ladder knows neither the staged set nor the model: it hands
 * a snapped value inside the ends to the callback it was given, and the
 * callback redraws the screen.
 *
 * THE READING TRACKS THE THUMB, THE CALLBACK WAITS FOR THE RELEASE.
 * Restaging on every pixel of a drag would redraw the whole screen under the
 * pointer, which is both slow and how you lose the thing you were dragging.
 * Since 0.7.36 a caller can follow the thumb too (onTrack()): the Policy
 * tab's dial cards redraw their own "before -> after" rows on it, and the
 * page waits for the release as before.
 *
 * AND THREE THINGS THE POLICY TAB ASKED FOR (0.7.36): named marks on the
 * track (marks() - the three income rates once they have parted, the rule's
 * rate, the clinic's break-even); words the reading says before the dial is
 * moved (idle() - "three rates", where a figure would be one of three and
 * read as the whole: the Policy spec's B1); and the onTrack() above.
 *
 * KEPT, THE FIRST CONTROL (KP2). On a kept page (Infrastructure's fare) the
 * slider is handed back month after month, and a month can land while the
 * player has the thumb in hand. So the thumb and the range are set only
 * where they differ and never while Kept.held() says the player holds it,
 * the listener is added once and reads the ladder of the latest build from
 * the slider's properties, and shown() tells a dial card what value to
 * draw its effects at: the held thumb's, not the staged one.
 */
public final class Ladder {

    /** How wide the reading is held, so the slider does not shift as the figure's width does. */
    static final double READING = 118;

    /** How wide and tall each step button is: square, and room for the glyph. */
    static final double BUTTON = 28;

    /** The gap between the buttons, the slider and the reading. */
    static final double GAP = 10;

    /** The room left of the marks under a slider, as wide as the step button and the gap: one object (KP2b), since a padding made again at each draw is a change at each. */
    private static final javafx.geometry.Insets MARKS_ROOM = new javafx.geometry.Insets(0, 0, 0, BUTTON + GAP);

    private final double min, max, step;
    private final DoubleFunction<String> reads;
    private DoubleFunction<String> stepReads;
    private double current;
    /** Where the thumb is asked to sit (showing()), NaN: at the city's value. */
    private double placed = Double.NaN;
    /** The value the dial showed at the last build(): see shown(). NaN before the first build. */
    private double drawn = Double.NaN;
    private DoubleConsumer stage, apply;
    private boolean offAtCurrent;
    private String itIs;
    private boolean endsLine = true;
    private boolean greyed;
    private boolean compact;
    private double wide = STATEMENT;
    private double[] markAt = new double[0];
    private String[] markNames = new String[0];
    private DoubleConsumer track;
    private String idle;
    private String resting;
    private Slider control;

    /** The money it was drawn in (Kept.epoch()): a move is handed on in it only. */
    private final int drawnIn = Kept.epoch();

    private Ladder(Grid grid, DoubleFunction<String> reads) {
        this.min = grid.min();
        this.max = grid.max();
        this.step = grid.step();
        this.reads = reads;
        this.stepReads = reads;
        this.current = min;
    }

    /** A control's bounds and step in the units its callbacks take. */
    public static final class Grid {
        private final double min, max, step;

        private Grid(double min, double max, double step) {
            this.min = min;
            this.max = Math.max(min, max);
            this.step = step;
        }

        public double min() { return min; }
        public double max() { return max; }
        public double step() { return step; }

        /** Reads the thumb, bounds and step using one formatter by default. */
        public Ladder readBy(DoubleFunction<String> reads) { return new Ladder(this, reads); }
    }

    /** A grid for counts, physical quantities, ratios or other values outside the local currency. */
    public static Grid dimensionless(double min, double max, double step) {
        return new Grid(min, max, step);
    }

    /** A grid in founding money, converted to the city's current unit. */
    public static Grid money(double min, double max, double step, Denomination denomination) {
        return new Grid(denomination.money(min), denomination.money(max), denomination.money(step));
    }

    /** What the city is charging now: the reading is in accent when the thumb is off it. */
    public Ladder current(double value) { current = value; return this; }

    /** Where the thumb sits when that is not the current value - a staged one. */
    public Ladder showing(double value) { placed = value; return this; }

    /** Staged: every move hands the value to this, which stages it (or unstages it) and redraws. */
    public Ladder stages(DoubleConsumer to) { stage = to; return this; }

    /** At once: a move off the current value hands it to this, which sets it and redraws. */
    public Ladder appliesAtOnce(DoubleConsumer to) { apply = to; return this; }

    /** How one step reads on the ends line, when the reading's own formatter would say it wrongly. */
    public Ladder stepReads(DoubleFunction<String> words) { stepReads = words; return this; }

    /**
     * Marks the dial as moved even at its current value - "Every tax at once"
     * once the three income bases have parted, "Every school at once" once
     * the nine prices have: its current is one of several, and setting them
     * all to it still changes something.
     */
    public Ladder offAtCurrent(boolean yes) { offAtCurrent = yes; return this; }

    /** What "it is" says on the ends line once the dial has moved; the current value by default. */
    public Ladder itIs(String words) { itIs = words; return this; }

    /** Whether build() draws the ends line under the slider at all; off for the founding page's Fine-tune, which has only the dial's name, the slider and its reading (GLB1-B, Jerus: "small text below buttons is basically banned"). */
    public Ladder endsLine(boolean yes) { endsLine = yes; return this; }

    /** Drawn but not moveable, and dimmed: a dial with nothing under it, such as a kind of school the city has not built. */
    public Ladder greyed(boolean yes) { greyed = yes; return this; }

    /** On money pages the reading carries the range, step, live value and timing in its tooltip. */
    Ladder compact() { compact = true; return this; }
    boolean isCompact() { return compact; }

    /** The whole ladder's width; the slider takes what the buttons and the reading leave. STATEMENT by default. */
    public Ladder wide(double width) { wide = width; return this; }

    /** Named marks on the track, in the dial's units (0.7.36): drawn under the slider where each value sits, a mark outside the ends left out. */
    public Ladder marks(double[] at, String[] names) {
        markAt = at == null ? new double[0] : at.clone();
        markNames = names == null ? new String[markAt.length] : names.clone();
        return this;
    }

    /** Hands every value the thumb passes through to this while it is dragged or stepped (0.7.36), snapped and inside the ends - before the release that stages it. */
    public Ladder onTrack(DoubleConsumer to) { track = to; return this; }

    /** What the reading says, in grey, while the thumb sits on the current value and nothing is staged (0.7.36): "three rates" for a dial whose current is one of several. */
    public Ladder idle(String words) { idle = words; return this; }

    /** The thumb represents just one of several different rates until the player moves it. */
    Ladder resting(String words) { resting = words; return this; }

    /** The actual slider after build, for pages that follow a held thumb through a redraw. */
    Slider control() { return control; }

    /** Follow a built dial alongside its own estimate, including a thumb held through a redraw. */
    void alsoTrack(DoubleConsumer next) {
        track = track == null ? next : track.andThen(next);
        if (Kept.held(control)) next.accept(shown());
    }

    /** The keys a slider keeps the latest build's ladder and reading label under, for the listener added once to read. */
    private static final String LADDER = "kept.ladder", READING_LABEL = "kept.reading";

    /** The dial: the row of −, slider, + and reading over the ends line. */
    public VBox build() {
        return build(false, null, Double.NaN, null);
    }

    /** A dial in a table (TXS2). The same slider, steps, reading and hand, with its range in the
     * row's optional details. A reference tick is in slider units (zero for a tax offset). */
    VBox inline(String previous, double reference, VBox details) {
        return build(true, previous, reference, details);
    }

    private VBox build(boolean inline, String previous, double reference, VBox details) {

        if ((stage == null) == (apply == null)) {
            throw new IllegalStateException("a ladder either stages or applies at once - exactly one callback");
        }
        double at = bounded(Double.isNaN(placed) ? current : placed);
        boolean off = moved(at, current, step) || offAtCurrent;

        // Kept (KP2): the first control on a kept page. The slider is handed back with the player's hand
        // on it left alone: while it is held (a month landed mid-drag) neither its range nor its thumb
        // is set, and the reading says what the listener would for the thumb's own snapped value.
        Slider bar = Kept.of(Slider.class, () -> new Slider(min, max, at));
        control = bar;
        Kept.grip(bar);
        bar.getProperties().put(LADDER, this);
        bar.setBlockIncrement(step);
        bar.setMajorTickUnit(step > 0 ? step : 1e-9);
        bar.setMinorTickCount(0);
        bar.setSnapToTicks(true);
        double readingWidth = inline ? 58 : READING;
        double slider = Math.max(60, wide - readingWidth - 2 * BUTTON - 3 * GAP);
        bar.setPrefWidth(slider);
        bar.setMaxWidth(slider);
        Kept.give(bar.disableProperty(), greyed);
        boolean held = Kept.held(bar);
        double thumb = held ? bounded(snapped(bar.getValue(), min, step)) : at;
        if (!held) settle(bar, min, max, at);
        drawn = thumb;

        // The reading's words and style are worked out first and set once each (KP2b): a label made empty and then told its words is two
        // changes of its text a draw, and the CSS and layout they ask for run every month.
        Said says = !held && resting != null ? new Said(resting, Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED))
                : said(thumb, held ? moved(thumb, current, step) : off);
        Label reading = Kept.label(says.text());
        reading.setStyle(says.style());
        reading.setPrefWidth(readingWidth);
        reading.setMinWidth(readingWidth);
        reading.setAlignment(Pos.CENTER_RIGHT);
        reading.setWrapText(true);
        bar.getProperties().put(READING_LABEL, reading);

        // Added once, and it reads the ladder and the reading of the latest build: what the first build
        // captured is last month's. The ladder's own sets at a draw are not the player's, and say nothing.
        // The money the hand took the thumb in (REV-CUR1 delta 4, 6): a page drawn while it is held - Space pressed mid-drag runs the clock - hands
        // the release to the latest ladder, drawn in the new money, while the thumb stands where the old money put it; the press says which.
        // The mouse's press and each key's are kept apart, each ended by its own release (Kept, THE PRESS; delta 5, 6): an arrow let go
        // mid-drag, its press taken by the clock's speed, ends nothing of the drag's.
        Kept.armed(bar);
        if (Kept.isNew(bar)) {
            // The hand's gesture is the primary button's (REV-CUR1 delta 6, 1): another button pressed, alone or mid-drag, moves no thumb and
            // commits nothing; its release is not the drag's.
            bar.addEventFilter(javafx.scene.input.MouseEvent.ANY, e -> {
                javafx.event.EventType<? extends javafx.scene.input.MouseEvent> t = e.getEventType();
                if (t == javafx.scene.input.MouseEvent.MOUSE_DRAGGED ? !e.isPrimaryButtonDown()
                        : (t == javafx.scene.input.MouseEvent.MOUSE_PRESSED || t == javafx.scene.input.MouseEvent.MOUSE_RELEASED
                                || t == javafx.scene.input.MouseEvent.MOUSE_CLICKED) && e.getButton() != javafx.scene.input.MouseButton.PRIMARY) e.consume();
            });
            bar.valueProperty().addListener((o, was, now) -> {
                if (Kept.drawing()) return;
                Ladder l = (Ladder) bar.getProperties().get(LADDER);
                double v = l.bounded(snapped(now.doubleValue(), l.min, l.step));
                l.read((Label) bar.getProperties().get(READING_LABEL), v, moved(v, l.current, l.step));
                if (l.track != null) l.track.accept(v);
            });
        }
        java.util.function.IntConsumer commit = in -> {
            if (!Kept.current(in)) {   // taken in the old money: let go, told, the thumb back where the new money draws it
                settle(bar, min, max, at);
                read(reading, at, off);
                return;
            }
            hand(bar.getValue(), in);
        };
        Kept.give(bar.onMouseReleasedProperty(), e -> commit.accept(Kept.pressedIn(bar, drawnIn)));
        // A key's release hands on only the move its own press made here.
        bar.setOnKeyReleased(e -> { Integer in = Kept.released(bar); if (in != null) commit.accept(Math.min(in, drawnIn)); });

        double tolerance = step * 1e-9;
        boolean canStep = !greyed && step > 0;
        javafx.scene.Node rate = reading;
        if (previous != null) rate = Kept.scope("previous", () -> {
            javafx.scene.text.Text was = Kept.text();
            was.setText(previous);
            was.setStrikethrough(true);
            was.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-fill: " + Palette.TEXT_MUTED + ";");
            VBox pair = Kept.column(0, was, reading);
            pair.setAlignment(Pos.CENTER_RIGHT);
            return pair;
        });
        HBox row = Kept.row(GAP,
                stepButton("−", canStep && at - step >= min - tolerance, () -> hand(at - step)),
                bar,
                stepButton("+", canStep && at + step <= max + tolerance, () -> hand(at + step)),
                rate);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(wide);
        if (reference >= min && reference <= max && max > min) {
            // Leave the thumb clear, including when it sits on the reference itself.
            javafx.scene.layout.Region tick = Kept.region();
            Kept.give(tick.managedProperty(), false);
            Kept.give(tick.mouseTransparentProperty(), true);
            tick.setStyle("-fx-border-color: " + Palette.TEXT_LABEL + "; -fx-border-width: 5 0 5 0;");
            tick.resize(2, BUTTON);
            tick.relocate(BUTTON + GAP + Marks.INSET - 1 + (slider - 2 * Marks.INSET) * (reference - min) / (max - min), 0);
            row.getChildren().add(tick);
        }
        boolean showEnds = endsLine && !compact;
        if (compact) {
            Kept.tip(reading, reads.apply(min) + " – " + reads.apply(max) + "  ·  Step " + stepReads.apply(step)
                    + (off ? "  ·  Current " + (itIs != null ? itIs : reads.apply(current)) : "")
                    + (apply != null ? "  ·  Immediate" : ""), 150);
        }
        if (inline && (!showEnds || details == null)) return Kept.column(0, row);

        Label ends = !showEnds ? null : Kept.label(reads.apply(min) + " to " + reads.apply(max)
                + "   ·   one step is " + stepReads.apply(step)
                + (off ? "   ·   it is " + (itIs != null ? itIs : reads.apply(current)) : "")
                + (apply != null ? "   ·   set at once" : ""));
        if (ends != null) ends.setStyle(Palette.words(Palette.SIZE_CAPTION,
                greyed ? Palette.TEXT_SPENT : off ? Palette.ACCENT : Palette.TEXT_SPENT));
        if (inline) {
            ends.setWrapText(true);
            details.getChildren().add(ends);
            return Kept.column(0, row);
        }

        VBox box = Kept.column(1, row);
        if (markAt.length > 0) {
            Marks under = Kept.of(Marks.class, Marks::new);
            under.set(min, max, tolerance, markAt, markNames, slider);
            HBox lane = Kept.row(0, under);
            lane.setPadding(MARKS_ROOM);
            lane.setMaxWidth(wide);
            box.getChildren().add(lane);
        }
        if (ends != null) box.getChildren().add(ends);
        box.setMaxWidth(wide);
        box.setStyle("-fx-padding: 6 0 10 0;");
        Kept.give(box.opacityProperty(), greyed ? .55 : 1);
        return box;
    }

    /**
     * The value the dial shows once build() has run: the thumb's own snapped value when it was held at
     * the draw (a month landed under the player's hand and the thumb was left where it was), else the
     * value the build set - the staged one, or the city's. What a dial card's effects are drawn at.
     */
    public double shown() {
        return Double.isNaN(drawn) ? bounded(Double.isNaN(placed) ? current : placed) : drawn;
    }

    /** What a reading shows: its words and its style. */
    private record Said(String text, String style) { }

    /** What the reading says for a thumb at v: the figure, in accent off the city's value, or the idle words in grey. */
    private Said said(double v, boolean away) {
        if (!away && idle != null) return new Said(idle, Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        return new Said(reads.apply(v), Palette.figure(Palette.SIZE_BODY, tone(away)));
    }

    /** The reading told what it says for a thumb at v (the listener's, between draws; a draw sets the same two once, in build()). */
    private void read(Label reading, double v, boolean away) {
        Said says = said(v, away);
        reading.setText(says.text());
        reading.setStyle(says.style());
    }

    /**
     * A slider's range and value made these, only where they differ, in an order that never clamps the
     * value through a passing range: the range widened to hold both the old and the new first, then the
     * value, then the range narrowed to the new one - the value is inside the range at every step.
     */
    private static void settle(Slider bar, double min, double max, double at) {
        double lo = Math.min(bar.getMin(), min), hi = Math.max(bar.getMax(), max);
        if (bar.getMin() != lo) bar.setMin(lo);
        if (bar.getMax() != hi) bar.setMax(hi);
        if (bar.getValue() != at) bar.setValue(at);
        if (bar.getMin() != min) bar.setMin(min);
        if (bar.getMax() != max) bar.setMax(max);
    }

    /**
     * The marks under the slider (0.7.36): a short tick where each value sits
     * on the track - the thumb's travel, inset by half the thumb at either
     * end - and its name under it, a name that would touch the one before
     * dropped a line, to the third at most. As wide as the slider.
     *
     * Kept (KP2): a picture told its figures by set(), which keeps its ticks and names while their
     * count holds and makes them afresh when it changes, and asks for a layout only when a figure the
     * layout reads moved.
     */
    static final class Marks extends javafx.scene.layout.Pane {
        /** Half the slider's thumb: the track's travel starts and ends this far in. */
        static final double INSET = 8;
        private double min, max, tolerance;
        private double[] at = new double[0];
        private final java.util.List<javafx.scene.layout.Region> ticks = new java.util.ArrayList<>();
        private final java.util.List<Label> names = new java.util.ArrayList<>();
        private boolean told;

        Marks() { }

        /** Where the mark of this name stands, as a value of the dial; NaN with none of that name (what a check reads, UX12). */
        double markedAt(String name) {
            for (int i = 0; i < at.length && i < names.size(); i++) if (name.equals(names.get(i).getText())) return at[i];
            return Double.NaN;
        }

        /** What the marks show now: the dial's ends, where each mark sits and what it is called, and the width. */
        void set(double min, double max, double tolerance, double[] at, String[] names, double width) {
            boolean moved = !told || this.min != min || this.max != max || this.tolerance != tolerance
                    || !java.util.Arrays.equals(this.at, at);
            told = true;
            this.min = min;
            this.max = max;
            this.tolerance = tolerance;
            this.at = at.clone();
            boolean built = false;
            if (ticks.size() != at.length) {
                built = true;
                ticks.clear();
                this.names.clear();
                java.util.List<javafx.scene.Node> all = new java.util.ArrayList<>();
                for (int i = 0; i < at.length; i++) {
                    javafx.scene.layout.Region t = new javafx.scene.layout.Region();
                    t.setStyle("-fx-background-color: " + Palette.TEXT_LABEL + ";");
                    ticks.add(t);
                    Label n = new Label();
                    n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                    this.names.add(n);
                    all.add(t);
                    all.add(n);
                }
                getChildren().setAll(all);
            }
            for (int i = 0; i < at.length; i++) {
                String name = i < names.length && names[i] != null ? names[i] : "";
                Label n = this.names.get(i);
                if (!name.equals(n.getText())) {
                    n.setText(name);
                    moved = true;
                }
            }
            setMinWidth(width);
            setPrefWidth(width);
            setMaxWidth(width);
            if (moved || built) requestLayout();
        }

        private double x(double v, double w) {
            double span = max - min;
            return INSET + (span > 0 ? (v - min) / span : 0) * Math.max(0, w - 2 * INSET);
        }

        /** Where each name sits, {left, line}, at a width; a name that would touch the last on its line goes one line down. */
        private double[][] placed(double w) {
            double[][] out = new double[at.length][2];
            double[] lineEnd = {-1e9, -1e9, -1e9};
            for (int i = 0; i < at.length; i++) {
                Label n = names.get(i);
                double nw = n.prefWidth(-1);
                double left = Math.max(0, Math.min(w - nw, x(at[i], w) - nw / 2));
                int line = 0;
                while (line < lineEnd.length - 1 && left < lineEnd[line] + 6) line++;
                lineEnd[line] = left + nw;
                out[i][0] = left;
                out[i][1] = line;
            }
            return out;
        }

        private int lines(double w) {
            int most = 0;
            for (double[] p : placed(w)) most = Math.max(most, (int) p[1] + 1);
            return most;
        }

        @Override protected double computePrefHeight(double width) {
            double w = width > 0 ? width : getPrefWidth();
            return 6 + lines(w) * 12;
        }

        @Override protected double computeMinHeight(double width) { return computePrefHeight(width); }

        @Override protected void layoutChildren() {
            double w = getWidth();
            double[][] p = placed(w);
            for (int i = 0; i < at.length; i++) {
                boolean on = at[i] >= min - tolerance && at[i] <= max + tolerance;
                ticks.get(i).setVisible(on);
                names.get(i).setVisible(on);
                if (!on) continue;
                ticks.get(i).resizeRelocate(Math.round(x(at[i], w)) - 1, 0, 2, 5);
                Label n = names.get(i);
                n.resizeRelocate(p[i][0], 5 + p[i][1] * 12, n.prefWidth(-1), n.prefHeight(-1));
            }
        }
    }

    /** The reading's colour: accent off the city's value, dimmed when greyed. */
    private String tone(boolean off) {
        return greyed ? Palette.TEXT_SPENT : off ? Palette.ACCENT : Palette.TEXT_HEAD;
    }

    /** A value inside the ends. */
    private double bounded(double value) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * A move, snapped and held inside the ends, handed to the one callback:
     * every move to a staged dial (back at the city's value it unstages), a
     * move off the current value to an at-once one.
     */
    private void hand(double value) { hand(value, Kept.pressedIn(drawnIn)); }

    /** ...the move taken in the money's `in`: a drag or a step drawn before a reform, or pressed before one, and let go after it holds the old
     *  money: let go, and the inbox says so (REV-CUR1 delta 3, A; delta 5). */
    private void hand(double value, int in) {
        if (greyed) return;
        if (!Kept.current(in)) return;
        double v = bounded(snapped(value, min, step));
        if (stage != null) stage.accept(v);
        else if (moved(v, current, step)) apply.accept(v);
    }

    /**
     * One notch, in the units the dial is read in.
     *
     * PADDING ZERO INLINE. The theme's .button rule carries 6 14 6 14, and on a
     * button pinned to 28px that leaves the glyph a content box narrower than
     * nothing - JavaFX draws an ellipsis. setPadding(EMPTY) does not fix it;
     * only an inline style beats a stylesheet. Third time in the interface,
     * after the build card's buttons and the shell's round ones.
     */
    static Button stepButton(String glyph, boolean live, Runnable go) {
        // Kept (KP2): the button handed back, its text set; its action set at every draw, since Kept clears it.
        Button button = Kept.of(Button.class, Button::new);
        button.setText(glyph);
        button.setMinSize(BUTTON, BUTTON);
        Pieces.prefSize(button, BUTTON, BUTTON);
        button.setMaxSize(BUTTON, BUTTON);
        Kept.give(button.disableProperty(), !live);
        button.setStyle("-fx-padding: 0; -fx-font-size: 14px; -fx-font-weight: bold;"
                + " -fx-background-radius: 4; -fx-background-insets: 0;"
                + " -fx-background-color: " + (live ? Palette.CONTROL : Palette.PANEL) + ";"
                + " -fx-text-fill: " + (live ? Palette.TEXT_HEAD : Palette.TEXT_SPENT) + ";"
                + (live ? " -fx-cursor: hand;" : ""));
        Kept.armed(button);
        Kept.give(button.onActionProperty(), e -> Kept.letGo(button, go));   // its move as its press took it (Kept, THE PRESS)
        return button;
    }
}
