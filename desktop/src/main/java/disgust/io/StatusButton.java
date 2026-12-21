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

/**
 * Reusable outlined action with a corner dot for pending or running work, for example a "Sincronizar"
 * button that signals unsent changes.
 */
public final class StatusButton {
    /**
     * Static factory; not instantiable.
     */
    private StatusButton() { }

    /**
     * Composes an outlined primary button and a status dot driven by the supplied states. The dot is a
     * 5px-radius circle in the theme primary color, placed 2px inside the top-right corner; it is
     * visible while either state is true (null counts as false) and ignores the mouse, so clicks still
     * reach the button under it.
     * @param label button text
     * @param pending true while there is work waiting to be done
     * @param busy true while the work is running
     * @param action action run on click
     * @return a Stack with the button and the conditional dot
     * @throws IllegalStateException when {@code action} is null
     */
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
