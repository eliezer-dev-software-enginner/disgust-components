package disgust.io;

import java.util.Objects;
import megalodonte.ComputedState;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeManager;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.CircleIndicator;
import megalodonte.components.layout_components.Stack;
import megalodonte.v2.Show;

/** Outlined action with a corner indicator for pending or running work. */
public final class StatusButton {
    private StatusButton() { }

    /** Composes the button and a decorative dot driven by the supplied states.
     * @param label visible button text
     * @param pending whether unsaved work exists
     * @param busy whether the action is running
     * @param action click callback
     * @return native button and reactive corner indicator
     */
    public static Component outlined(String label, ReadableState<Boolean> pending,
                                     ReadableState<Boolean> busy, Runnable action) {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(pending, "pending");
        Objects.requireNonNull(busy, "busy");
        Objects.requireNonNull(action, "action");
        var button = ButtonsPack.OutlinedButton(label, ButtonVariant.PRIMARY, action);
        var visible = ComputedState.of(() -> Boolean.TRUE.equals(pending.get())
                || Boolean.TRUE.equals(busy.get()), pending, busy);
        var dot = new CircleIndicator(10, ThemeManager.theme().colors().primary());
        return new Stack().children(button).childInCorner(
                Show.when(visible, () -> dot), Stack.Corner.TOP_RIGHT, 2);
    }
}
