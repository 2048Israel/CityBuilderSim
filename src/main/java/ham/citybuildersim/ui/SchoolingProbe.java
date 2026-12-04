package ham.citybuildersim.ui;

import ham.citybuildersim.PopulationManager;
import ham.citybuildersim.SchoolingLadder;
import ham.citybuildersim.WageBand;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads the qualification ladder's actual drawing inputs without starting a JavaFX window.
 * WHY (WG3/WS2). A correct after-cost model would still mislead if a bar read
 * gross pay, clipped a negative value, or displayed a different verdict.
 *
 * <p>UX20: the ladder's page is Services' Education > After school (it was Policy > Wages > The ladder); the inputs are
 * ServicesScreen.rungFacts(), the step the page draws, and the posts under a step are People > Work's.
 */
public final class SchoolingProbe {
    private SchoolingProbe() { }

    public static List<String> differences(SchoolingLadder.View view, PopulationManager people) {
        List<String> failures = new ArrayList<>();
        // The ladder is After school's: Education lists it, and Policy > Wages no longer does (its icons stay one to a page).
        boolean listed = false;
        for (ServicesScreen.ServiceArea area : ServicesScreen.serviceAreas()) {
            if (area.name().equals("Education") && Arrays.asList(area.pages()).contains(ServicesScreen.AFTER_SCHOOL)) listed = true;
        }
        if (!listed || Arrays.asList(PolicyScreen.POLICY_WAGE_PAGES).contains("The ladder")
                || PolicyScreen.POLICY_WAGE_PAGES.length != PolicyScreen.WAGE_ICONS.length)
            failures.add("Education navigation does not expose After school, or Wages still lists the ladder");
        double scale = ServicesScreen.rungScale(view);
        double longest = 0;
        for (SchoolingLadder.Row model : view.rows()) longest = Math.max(longest, model.paid());
        if (Math.abs(scale - Math.max(longest, 1e-6)) > 1e-10) failures.add("the ladder's common scale is not its longest pay");
        for (SchoolingLadder.Row model : view.rows()) {
            ServicesScreen.RungFacts step = ServicesScreen.rungFacts(model, view, people, null);
            // One bar of two runs to a qualification: what is left of the pay after the course, and what the course costs of it.
            if (Math.abs(step.left() + step.cost() - model.paid()) > 1e-10 || step.left() != Math.max(0, model.afterCost())
                    || step.cost() < 0 || step.left() < 0)
                failures.add(model.label() + " paid bar differs from model");
            // The figure at the bar's end keeps the sign, as the model has it (a bar cannot go left of nothing).
            if (step.after() != model.afterCost() || Math.abs(step.left() - Math.max(0, model.afterCost())) > 1e-10
                    || (model.afterCost() < 0 && step.left() != 0))
                failures.add(model.label() + " after-cost bar differs from model");
            if (step.left() + step.cost() > scale + 1e-10 || step.left() < 0)
                failures.add(model.label() + " bar clipped by scale");
            // The posts are People > Work's (PopulationManager.staffablePostsByBand(), a licence's own getJobs()), the verdict is struck on the ladder's posts.
            long posts = Math.round(model.qualification().isProfessional() ? people.getJobs()[model.job().ordinal()]
                    : people.staffablePostsByBand()[WageBand.of(model.job()).ordinal()]);
            String words = step.line();
            long holders = Math.round(SchoolingLadder.holders(model, people));
            if (!words.contains(Money.people(posts) + (posts == 1 ? " post" : " posts"))
                    || !words.contains(Money.people(holders) + (holders == 1 ? " holder" : " holders"))
                    || step.verdict() != view.verdict(model.qualification(), SchoolingLadder.posts(model, people)))
                failures.add(model.label() + " posts, holders or verdict differs from model");
            if (model.months() > 0 && (!words.contains(model.months() + " months")
                    || !words.contains(Money.money(model.fees())) || !words.contains(Money.money(model.forgone()))))
                failures.add(model.label() + " course costs differ from model");
            if (model.months() == 0 && !words.contains("no course")) failures.add(model.label() + " says a course where it has none");
        }
        return List.copyOf(failures);
    }
}
