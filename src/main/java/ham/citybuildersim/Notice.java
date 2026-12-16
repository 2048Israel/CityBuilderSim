package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * One thing the city needs told about, and whether anybody has looked at it.
 *
 * WHY THE TEXT IS STORED RATHER THAN REBUILT
 *
 * Every other panel in this game derives its words from the city as it is now,
 * and that is right for a panel, because a panel describes the present. A
 * notice does not. A notice says "on month 340 your builders started being laid
 * off, and here is what it was costing", and by the time the player reads it
 * the city may have moved on - so rebuilding the sentence from today's figures
 * would rewrite history, and a RESOLVED notice could not be rebuilt at all: the
 * condition it describes is gone, and the numbers behind it with it.
 *
 * So the body is written when the notice is raised and refreshed every month it
 * is still true, which keeps a live warning current and freezes a resolved one
 * at the last thing it actually said.
 *
 * THREE MONTHS, AND THEY MEAN DIFFERENT THINGS
 *
 * raised   - when the city first said it. Never changes.
 * read     - when the player opened it. 0 while unread, and unread is what
 *            makes a notice force the inbox open.
 * resolved - when the condition stopped being true. 0 while it still is. A
 *            resolved notice stays in the list, greyed, for two years.
 *
 * @author Jerus
 */
public class Notice implements Cloneable {

    /* Which condition this is. The inbox keys on it, so a city can never hold
     * two live notices about the same thing, and the screen maps it to the
     * place that fixes it. */
    private String key;

    private String title;
    private List<MoneyText> body = new ArrayList<>();
    private boolean wrapped;
    private transient Currency currency;

    private int raised;
    private int read;
    private int resolved;

    /** Immutable subject of a disk-pair warning; absent in notices written by older builds. */
    private SaveContext saveContext;

    /** A repair belongs to one actual destination and founding city, independently of a fork's timeline. */
    record SaveContext(String target, String cityId) {
        static SaveContext of(java.nio.file.Path target, String cityId) {
            return new SaveContext(target.toAbsolutePath().normalize().toString(), cityId);
        }
    }

    SaveContext saveContext() { return saveContext; }

    /** Unknown old autosave subjects concern slot zero; an unknown saved-history subject remains conservative. */
    boolean concernsSave(SaveContext context, int slot) {
        if (saveContext != null) return saveContext.equals(context);
        return getKey().equals("saved-history") || slot == GameFiles.AUTOSAVE_SLOT;
    }

    /** Unknown saved-history origins cannot be settled by a proof about a known different subject. */
    boolean repairedBy(SaveContext context, int slot) {
        return saveContext != null ? saveContext.equals(context)
                : context == null || slot == GameFiles.AUTOSAVE_SLOT && !getKey().equals("saved-history");
    }

    /** Gson needs it. */
    Notice() { }

    Notice(String key, String title, List<String> body, int month) {
        this(key, title, body.stream().map(MoneyText::text).toList(), month, false, null);
    }

    Notice(String key, String title, List<MoneyText> body, int month, boolean wrapped, Currency currency) {
        this.key = key;
        refreshWords(title, body, wrapped, currency);
        this.raised = month;
    }

    Notice(String key, String title, List<String> body, int month, SaveContext context) {
        this(key, title, body, month);
        saveContext = context;
    }

    /**
     * A copy that shares nothing with this notice (UP1, 2026-10-22): the
     * autosave is written on another thread while markRead(), markResolved()
     * and refresh() go on changing the live ones. A clone, so a field added
     * later is in the copy; the body is the one mutable part.
     */
    Notice copy() {
        try {
            Notice c = (Notice) super.clone();
            if (body != null) c.body = new ArrayList<>(body.stream().map(MoneyText::copy).toList());
            return c;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public String getKey()   { return key == null ? "" : key; }
    public String getTitle() { return title == null ? "" : title; }

    /** Never null, even on a notice from a save written before the field existed. */
    public List<String> getBody() {
        if (body == null || body.isEmpty()) return new ArrayList<>();
        Currency own = currency == null ? Currency.writing() : currency;
        List<String> lines = new ArrayList<>();
        for (MoneyText line : body) {
            String rendered = line.render(own);
            if (wrapped && !rendered.isEmpty()) lines.addAll(Inbox.wrapped(rendered, Inbox.BODY_COLUMNS));
            else lines.add(rendered);
        }
        return lines;
    }

    public int getRaised()   { return raised; }
    public int getRead()     { return read; }
    public int getResolved() { return resolved; }

    public boolean isRead()     { return read > 0; }
    public boolean isResolved() { return resolved > 0; }

    /** Unread AND still true: the only state that interrupts the player. */
    public boolean isUrgent() { return read <= 0 && resolved <= 0; }

    void refresh(String title, List<String> body) {
        refreshWords(title, body.stream().map(MoneyText::text).toList(), false, currency);
    }

    void refreshWords(String title, List<MoneyText> body, boolean wrapped, Currency currency) {
        this.title = title;
        this.body = new ArrayList<>(body);
        this.wrapped = wrapped;
        useCurrency(currency);
    }

    void useCurrency(Currency currency) {
        this.currency = currency != null && body != null && body.stream().anyMatch(line -> line != null && line.hasAmounts())
                ? currency : null;
    }

    void redenominate(double scale) {
        if (body != null) body.replaceAll(line -> line.scaled(scale));
    }

    void markRead(int month) {
        if (read <= 0) read = Math.max(1, month);
    }

    void markResolved(int month) {
        if (resolved <= 0) resolved = Math.max(1, month);
    }

    /** Standing again, as it was raised (PT1-M2: the wait on ground back within its year, Inbox.takeMonth()). */
    void reopen() {
        resolved = 0;
    }

    /**
     * How old the resolution is, for the two-year cull.
     *
     * Live notices are never stale, however old they are - a city that has had
     * no cemetery for thirty years still has no cemetery.
     */
    int monthsSinceResolved(int month) {
        return resolved <= 0 ? 0 : month - resolved;
    }
}
