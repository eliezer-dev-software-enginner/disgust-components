package disgust.io;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import megalodonte.ComputedState;
import megalodonte.base.async.RunnableThrowing;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeManager;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.layout_components.Stack;
import megalodonte.v2.Show;

/** Reusable outlined action with a corner dot for pending or running work. */
public final class StatusButton {
    private StatusButton() { }

    /** Composes the button and a noninteractive status dot driven by the supplied states. */
    public static Component outlined(String label, ReadableState<Boolean> pending,
                                     ReadableState<Boolean> busy, RunnableThrowing action) {
        var button = ButtonsPack.OutlinedButton(label, ButtonVariant.PRIMARY, action);
        var visible = ComputedState.of(() -> Boolean.TRUE.equals(pending.get())
                || Boolean.TRUE.equals(busy.get()), pending, busy);
        Circle dot = new Circle(5, Color.web(ThemeManager.theme().colors().primary()));
        dot.setMouseTransparent(true);
        return new Stack().children(button).childInCorner(
                Show.when(visible, () -> Component.CreateFromJavaFxNode(dot)),
                Stack.Corner.TOP_RIGHT, 2);
    }
}
