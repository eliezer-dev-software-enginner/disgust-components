package disgust.io;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.util.Duration;
import megalodonte.base.components.Component;
import java.util.Objects;

/**
 * Tooltip composition that preserves the child's node, layout and event handlers.
 * <p>The tooltip does not wrap the child: it adopts the child's JavaFX node as its own and installs
 * a native JavaFX tooltip on it (styled with the {@code disgust-tooltip} CSS class, text wrapped at
 * 320px). It appears on hover after the enter delay and, for keyboard users, immediately when the
 * node gains focus, 6px below it. A node holds at most one Disgust tooltip: creating another one
 * for the same node closes the previous one. Call {@link #close()} when the screen is destroyed to
 * remove the listeners.</p>
 */
public final class Tooltip extends Component implements AutoCloseable {
    /**
     * Key under which the node's properties record the tooltip that owns it, so a second tooltip on
     * the same node can close the first.
     */
    private static final Object OWNER_KEY = new Object();
    /**
     * Native tooltip installed on the node; also exposed by {@link #getJavaFxTooltip()}.
     */
    private final javafx.scene.control.Tooltip popup = new javafx.scene.control.Tooltip();
    /**
     * Shows the tooltip when the node gains keyboard focus and hides it when focus leaves.
     */
    private final ChangeListener<Boolean> focusListener = (observable, oldValue, focused) -> {
        if (focused) showForKeyboard(); else popup.hide();
    };
    /**
     * Hides the tooltip when the node moves to another scene or is removed from one, so it does not
     * stay on screen without its owner.
     */
    private final ChangeListener<Scene> sceneListener = (observable, oldScene, newScene) -> popup.hide();
    /**
     * Whether the native tooltip is currently installed, i.e. the title is not blank.
     */
    private boolean installed;
    /**
     * Set by {@link #close()}; afterwards the setters throw and the focus handler does nothing.
     */
    private boolean closed;
    
    /**
     * Distance in pixels between the node and the tooltip.
     */
    private static final double GAP = 6;

    /**
     * Attaches a tooltip to a component. The tooltip adopts the child's node instead of wrapping it, so
     * the child and the returned tooltip are the same node in the layout; add either one. Any Disgust tooltip already attached to the same
     * node is closed.
     * @param title text of the tooltip; a blank title creates the tooltip without showing it
     * @param child component that receives the tooltip
     * @throws NullPointerException when {@code title} or {@code child} is null
     */
    public Tooltip(String title, Component child) {
        super(Objects.requireNonNull(child, "child").getJavaFxNode());
        Objects.requireNonNull(title, "title");
        if (node.getProperties().get(OWNER_KEY) instanceof Tooltip previous) previous.close();
        node.getProperties().put(OWNER_KEY, this);
        popup.setWrapText(true);
        popup.setMaxWidth(320);
        popup.getStyleClass().add("disgust-tooltip");
        
        javafx.application.Platform.runLater(()->relocate(GAP));
        
        node.focusedProperty().addListener(focusListener);
        node.sceneProperty().addListener(sceneListener);
        title(title);
    }

    /**
     * Replaces the text. A blank title uninstalls the native tooltip, so nothing pops up, and a
     * non-blank title installs it again. An open tooltip is hidden by the change.
     * @param title new text
     * @return this tooltip, for chaining
     * @throws NullPointerException when {@code title} is null
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip title(String title) {
        ensureOpen();
        popup.setText(Objects.requireNonNull(title, "title"));
        popup.hide();
        boolean enabled = !title.isBlank();
        if (enabled && !installed) {
            javafx.scene.control.Tooltip.install(node, popup);
            installed = true;
        } else if (!enabled && installed) {
            javafx.scene.control.Tooltip.uninstall(node, popup);
            installed = false;
        }
        return this;
    }

    /**
     * Sets how long the pointer must rest on the node before the tooltip appears. Keyboard focus
     * ignores this delay.
     * @param milliseconds delay, finite and non-negative
     * @return this tooltip, for chaining
     * @throws IllegalArgumentException when the value is negative, infinite or NaN
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip enterDelay(double milliseconds) {
        ensureOpen();
        popup.setShowDelay(duration(milliseconds));
        return this;
    }

    /**
     * Sets how long the tooltip stays after the pointer leaves the node.
     * @param milliseconds delay, finite and non-negative
     * @return this tooltip, for chaining
     * @throws IllegalArgumentException when the value is negative, infinite or NaN
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip leaveDelay(double milliseconds) {
        ensureOpen();
        popup.setHideDelay(duration(milliseconds));
        return this;
    }

    /**
     * Sets the maximum time the tooltip stays open while the pointer rests on the node.
     * @param milliseconds duration, finite and non-negative
     * @return this tooltip, for chaining
     * @throws IllegalArgumentException when the value is negative, infinite or NaN
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip showDuration(double milliseconds) {
        ensureOpen();
        popup.setShowDuration(duration(milliseconds));
        return this;
    }
    
    /**
     * Side of the node where the tooltip is placed, centered on that side.
     */
    public enum Position{TOP, BOTTOM, LEFT, RIGHT}
    /**
     * Side used by {@code relocate}; bottom by default.
     */
    private Position position = Position.BOTTOM;
    
    /**
     * Chooses the side of the node where the tooltip is placed, 6px away. See
     * {@link #position(Position, double)} for when it takes effect.
     * @param position side of the node
     * @return this tooltip, for chaining
     * @throws NullPointerException when {@code position} is null
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip position(Position position) {
        return this.position(position, 6);
    }
    
    /**
     * Chooses the side of the node where the tooltip is placed. The side is stored, but the tooltip is
     * only moved if it is showing at the time of the call; the gap is not stored. Hover and
     * keyboard-focus popups are positioned by JavaFX and by the focus handler (6px below the node), so
     * a position set while the tooltip is hidden currently has no visible effect.
     * @param position side of the node
     * @param gap distance in pixels used for the immediate move
     * @return this tooltip, for chaining
     * @throws NullPointerException when {@code position} is null
     * @throws IllegalStateException when the tooltip has been closed
     */
    public Tooltip position(Position position, double gap) {
        ensureOpen();
    	this.position = Objects.requireNonNull(position, "position");

        if (popup.isShowing()) {
            relocate(gap);
        }
        return this;
    }
    
    /**
     * Moves the open tooltip next to the node on the chosen side, centered on it: for {@code BOTTOM}
     * the top-left corner goes to {@code (centerX - width / 2, maxY + gap)}, for {@code RIGHT} to
     * {@code (maxX + gap, centerY - height / 2)}, and symmetrically for the other sides. Does nothing
     * when the tooltip is closed or hidden, or when the node is not on screen.
     * @param gap distance in pixels between the node and the tooltip
     */
    private void relocate(double gap) {
        if (closed || !popup.isShowing()) return;

        Bounds bounds = node.localToScreen(node.getBoundsInLocal());
        if (bounds == null) return;

        double width = popup.getWidth();
        double height = popup.getHeight();

        double x;
        double y;

        switch (position) {
            case TOP -> {
                x = bounds.getCenterX() - width / 2;
                y = bounds.getMinY() - height - gap;
            }
            case BOTTOM -> {
                x = bounds.getCenterX() - width / 2;
                y = bounds.getMaxY() + gap;
            }
            case LEFT -> {
                x = bounds.getMinX() - width - gap;
                y = bounds.getCenterY() - height / 2;
            }
            case RIGHT -> {
                x = bounds.getMaxX() + gap;
                y = bounds.getCenterY() - height / 2;
            }
            default -> throw new IllegalStateException(
                "Unexpected position: " + position
            );
        }

        popup.setX(x);
        popup.setY(y);
    }

    /**
     * Exposes the native control for CSS, graphics and further JavaFX configuration.
     * @return the JavaFX tooltip installed on the node
     */
    public javafx.scene.control.Tooltip getJavaFxTooltip() { return popup; }

    /**
     * Converts and validates a delay given in milliseconds.
     * @param milliseconds amount of time
     * @return the JavaFX duration
     * @throws IllegalArgumentException when the value is negative, infinite or NaN
     */
    private static Duration duration(double milliseconds) {
        if (!Double.isFinite(milliseconds) || milliseconds < 0) {
            throw new IllegalArgumentException("Duration must be finite and non-negative");
        }
        return Duration.millis(milliseconds);
    }

    /**
     * Shows the tooltip immediately below the node, left-aligned and 6px away, when the node gains
     * focus from the keyboard. Skipped when the tooltip is closed or has a blank title, when the node
     * is disabled, or when its window is not showing.
     */
    private void showForKeyboard() {
        if (closed || !installed || node.isDisabled() || node.getScene() == null) return;

        var window = node.getScene().getWindow();
        Bounds bounds = node.localToScreen(node.getBoundsInLocal());

        if (window != null && window.isShowing() && bounds != null) {
            popup.show(node, bounds.getMinX(), bounds.getMaxY() + GAP);
        }
    }

    /**
     * Guards the setters against use after {@link #close()}.
     * @throws IllegalStateException when the tooltip has been closed
     */
    private void ensureOpen() {
        if (closed) throw new IllegalStateException("Tooltip has been closed");
    }

    /**
     * Detaches listeners, uninstalls the native tooltip, dismisses the popup and releases the node's
     * owner mark. Safe to call repeatedly; after the first call the setters throw
     * {@link IllegalStateException}.
     */
    @Override
    public void close() {
        if (closed) return;
        closed = true;
        if (installed) javafx.scene.control.Tooltip.uninstall(node, popup);
        installed = false;
        popup.hide();
        node.focusedProperty().removeListener(focusListener);
        node.sceneProperty().removeListener(sceneListener);
        node.getProperties().remove(OWNER_KEY, this);
    }
}
