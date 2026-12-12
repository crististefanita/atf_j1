package atf.ui.playwright.selection;

import atf.ui.playwright.AtfLocator;
import atf.ui.playwright.PlaywrightActionSequence.ObservationBudget;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.SelectOption;
import java.time.Duration;
import java.util.Objects;

/** Read-only native readiness precedes one selection; an uncertain native result is never replayed. */
public final class PlaywrightSelectAction {
    private static final long READINESS_RECHECK_NANOS = Duration.ofMillis(20).toNanos();
    private static final String OPTION_READY = """
            (node, label) => {
              const {width, height} = node.getBoundingClientRect();
              const disabled = node.closest('[aria-disabled]');
              return width > 0 && height > 0 && getComputedStyle(node).visibility === 'visible'
                && !node.matches(':disabled') && disabled?.getAttribute('aria-disabled') !== 'true'
                && (!(node instanceof HTMLSelectElement) || label === null
                  || Array.from(node.options).some(option => option.label === label));
            }
            """;
    private final AtfLocator element;
    private final ObservationBudget budget;

    public PlaywrightSelectAction(AtfLocator element, ObservationBudget budget) {
        this.element = Objects.requireNonNull(element, "element");
        this.budget = Objects.requireNonNull(budget, "budget");
    }

    public void select(String label) {
        Locator target = element.locator();
        while (!Boolean.TRUE.equals(target.evaluate(OPTION_READY, label,
                new Locator.EvaluateOptions().setTimeout(remainingMilliseconds())))) {
            long nextRead = System.nanoTime() + READINESS_RECHECK_NANOS;
            target.page().waitForCondition(() -> System.nanoTime() - nextRead >= 0,
                    new Page.WaitForConditionOptions().setTimeout(remainingMilliseconds()));
        }
        // Native strictness and selection remain authoritative. No exception or empty result permits another call.
        var selected = target.selectOption(new SelectOption().setLabel(label),
                new Locator.SelectOptionOptions().setTimeout(remainingMilliseconds()));
        if (selected.isEmpty()) throw new IllegalStateException(
                "Select option returned no confirmed selected value: " + element.selector());
        remainingMilliseconds();
    }

    private double remainingMilliseconds() {
        try {
            return budget.remainingMilliseconds();
        } catch (IllegalStateException exhausted) {
            throw new TimeoutError("Select option exhausted its original deadline", exhausted);
        }
    }
}
