package disgust.icons;

import megalodonte.components.ResourceIcon;

/** Factory for Android drawable-backed icons. */
@FunctionalInterface
public interface Icon {
    ResourceIcon create(int size, String tint);

    default ResourceIcon create(int size) { return create(size, null); }
    default ResourceIcon create() { return create(20, null); }
}
