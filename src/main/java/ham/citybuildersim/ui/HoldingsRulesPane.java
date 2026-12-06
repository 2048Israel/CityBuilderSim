package ham.citybuildersim.ui;

import ham.citybuildersim.Expectations;
import ham.citybuildersim.Game;

/**
 * The central bank's financing line, under its holdings' rules on its dials
 * (CentralDials): what it has lent the treasury at auction lately, and what
 * that adds to the inflation people expect.
 * WHY (CBK2): the dial was a target the book reached at a pace that was not
 * the player's, and the bank could not bid at an auction past its own
 * rollover; the rules became the player's, and this line says what the law
 * on direct purchases has cost. Its page of the four rules as cards (build),
 * Policy › Money's, went with UX23: CentralDials draws the rules.
 */
final class HoldingsRulesPane {

    /** One plain line: what it has lent the treasury at auction lately against a year's GDP, and what that adds to expected inflation. */
    static String financingLine(Game game) {
        double gdp = game.getEconomyManager().getNationalAccounts().getAnnualGdp();
        double lately = game.getCentralBank().getFinancedLately();
        double premium = game.getExpectations().getFinancingPremium();
        if (!(lately > 0)) return "It has lent the treasury nothing at auction lately. Up to "
                + PolicyScreen.pct0(Expectations.FINANCING_ANCHORED) + " of GDP a year costs no trust; "
                + PolicyScreen.pct0(Expectations.FINANCING_UNANCHORED) + " a year costs its full, as in Argentina 2020 and Ghana 2022.";
        return "It has lent the treasury " + (gdp > 0 ? Money.pct2(lately / gdp) + " of a year's GDP" : "money")
                + " at auction lately, which adds " + Money.points(premium) + " to the inflation people expect.";
    }
}
