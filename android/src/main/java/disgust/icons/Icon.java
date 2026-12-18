package disgust.icons;

import megalodonte.components.ResourceIcon;

/**
 * Factory for Android drawable-backed icons.
 * <p>{@link AndroidIcon} covers the platform drawables. Being a functional interface, an
 * application can also pass a lambda for its own drawable, for example
 * {@code (size, tint) -> new ResourceIcon("drawable/logo", "Logo", size, tint)}.</p>
 */
@FunctionalInterface
public interface Icon {
    /** Creates the icon component.
     * @param size icon width and height, in dp
     * @param tint CSS color applied to the drawable, or {@code null} to let the host decide: an
     *             Input icon follows the theme secondary text color, a button icon follows the
     *             button text color, and a standalone icon keeps the drawable's own colors
     * @return a new icon component; each call returns a separate instance
     */
    ResourceIcon create(int size, String tint);

    /** Creates the icon without a tint; delegates to {@link #create(int, String)}.
     * @param size icon width and height, in dp
     * @return a new untinted icon component
     */
    default ResourceIcon create(int size) { return create(size, null); }
    /** Creates the icon at the default 20dp size without a tint; delegates to {@link #create(int, String)}.
     * @return a new 20dp untinted icon component
     */
    default ResourceIcon create() { return create(20, null); }
}
