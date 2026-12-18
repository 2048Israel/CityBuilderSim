package ham.citybuildersim.ui;

import ham.citybuildersim.Currency;
import ham.citybuildersim.FoundingMoney;
import ham.citybuildersim.Nations;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** The country quotes behind More options. Only the founding page uses a country's name and sign as a template. */
final class CurrencyTable {
    private static final int ROWS = 7;
    private static final class Choices {
        static final Map<FoundingMoney.Quote, Entry> ENTRIES = entries();
    }

    static void prepare() { Choices.ENTRIES.size(); }

    record Entry(FoundingMoney.Quote quote, String name, String sign) {
        Currency forCity(String city) {
            String noun = name.substring(name.lastIndexOf(' ') + 1).toLowerCase(Locale.ROOT);
            String local = (city.trim() + " " + noun).trim();
            String plural = switch (noun) {
                case "yen", "yuan", "won", "baht", "rand", "dong" -> local;
                default -> local.endsWith("s") ? local : local + "s";
            };
            return new Currency(local, plural, Currency.deriveCode(city), sign, Currency.qualifiedFor(city, sign));
        }

        String words() {
            String mark = sign.equals(quote.code()) ? "" : "  " + sign;
            String code = name.equals(quote.code()) ? "" : "  (" + quote.code() + ")";
            return quote.country() + "  ·  " + name + mark + code;
        }
    }

    /** An untouched quote keeps all the source precision behind the four significant figures. */
    static String decimal(double rate) {
        BigDecimal rounded = BigDecimal.valueOf(rate).round(new MathContext(4)).stripTrailingZeros();
        return String.format(Locale.US, "%,." + Math.max(0, rounded.scale()) + "f", rounded);
    }

    static Entry at(String country, double lat, double lon) {
        FoundingMoney.Quote q = FoundingMoney.at(country, lat, lon);
        return q == null ? null : Choices.ENTRIES.get(q);
    }

    private static Map<FoundingMoney.Quote, Entry> entries() {
        Map<String, String> countries = new HashMap<>();
        for (String iso : Locale.getISOCountries()) countries.put(Locale.of("", iso).getISO3Country(), iso);
        List<Locale> locales = java.util.Arrays.stream(Locale.getAvailableLocales())
                .sorted(java.util.Comparator.comparing(Locale::toLanguageTag)).toList();
        Map<FoundingMoney.Quote, Entry> entries = new HashMap<>();
        for (FoundingMoney.Quote q : FoundingMoney.countries()) {
            String name = q.code(), sign = q.code();
            try {
                java.util.Currency c = java.util.Currency.getInstance(q.code());
                name = c.getDisplayName(Locale.ENGLISH);
                String country = countries.get(q.iso3());
                // The domestic mark ($ in Colombia) often differs from the English international form (COP).
                sign = java.util.stream.Stream.concat(
                                locales.stream().filter(l -> l.getCountry().equals(country)).map(c::getSymbol),
                                java.util.stream.Stream.of(c.getSymbol(Locale.US), q.code()))
                        .map(s -> java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKC).trim())
                        .filter(s -> Currency.signProblem(s) == null && SignFont.draws(s))
                        .min(java.util.Comparator.comparingInt(String::length)).orElse(q.code());
            } catch (IllegalArgumentException missing) {
                // A new currency in the bake can precede the runtime's currency list.
            }
            entries.put(q, new Entry(q, name, sign));
        }
        return entries;
    }

    private final VBox rows = new VBox(4);
    private final Button previous = new Button("‹"), next = new Button("›");
    private final Label count = new Label();
    private final TextField search = new TextField();
    private final Consumer<Entry> pick;
    private int page;

    CurrencyTable(Consumer<Entry> pick) {
        this.pick = pick;
        search.setPromptText("Country, currency or code");
        search.setId("currencySearch");
        search.textProperty().addListener((o, was, now) -> { page = 0; fill(); });
        search.setOnAction(e -> {
            if (!rows.getChildren().isEmpty()) ((Button) rows.getChildren().get(0)).fire();
        });
        previous.setOnAction(e -> { page--; fill(); });
        next.setOnAction(e -> { page++; fill(); });
        fill();
    }

    VBox body() {
        Label per = new Label("Per US$1  ·  " + Nations.HISTORY_LAST_YEAR);
        per.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        HBox.setHgrow(search, Priority.ALWAYS);
        HBox top = new HBox(12, search, per);
        top.setAlignment(Pos.CENTER_LEFT);
        HBox pages = new HBox(12, previous, count, next);
        pages.setAlignment(Pos.CENTER);
        return new VBox(12, top, rows, pages);
    }

    private void fill() {
        String needle = search.getText().strip().toLowerCase(Locale.ROOT);
        List<Entry> matches = FoundingMoney.countries().stream().map(Choices.ENTRIES::get)
                .filter(e -> e.words().toLowerCase(Locale.ROOT).contains(needle)).toList();
        int start = page * ROWS, end = Math.min(matches.size(), start + ROWS);
        previous.setDisable(start == 0);
        next.setDisable(end == matches.size());
        count.setText(matches.isEmpty() ? "No match" : (start + 1) + "–" + end + " of " + matches.size());
        rows.getChildren().clear();
        for (Entry entry : matches.subList(start, end)) {
            Label money = new Label(entry.words());
            money.setWrapText(true);
            money.setPrefWidth(402);
            money.setMinHeight(42);
            money.setMaxWidth(Double.MAX_VALUE);
            money.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.TEXT_HEAD));
            HBox.setHgrow(money, Priority.ALWAYS);
            Button choose = new Button();
            choose.setAlignment(Pos.CENTER_LEFT);
            choose.setPrefWidth(560);
            choose.setMaxWidth(Double.MAX_VALUE);
            choose.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.TEXT_HEAD)
                    + " -fx-cursor: hand; -fx-background-radius: 6; -fx-padding: 7 10;");
            choose.setOnAction(e -> pick.accept(entry));
            Label rate = new Label(decimal(entry.quote().rate()));
            rate.setMinWidth(120);
            rate.setAlignment(Pos.CENTER_RIGHT);
            rate.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 14px; -fx-text-fill: " + Palette.TEXT_HEAD + ";");
            HBox line = new HBox(8, money, rate);
            line.setPrefWidth(536);
            line.setPrefHeight(42);
            line.setAlignment(Pos.CENTER_LEFT);
            choose.setGraphic(line);
            rows.getChildren().add(choose);
        }
    }
}
