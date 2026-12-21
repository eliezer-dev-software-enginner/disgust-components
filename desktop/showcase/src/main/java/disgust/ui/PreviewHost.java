package disgust.ui;

import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import megalodonte.base.components.Component;

/**
 * Internal slot for swapping Component previews without replacing the app scene. The showcase
 * uses it for the selected section and for the icon search results. It lives in the demo, not in
 * the library, because applications should compose screens through state instead of replacing
 * children directly.
 */
final class PreviewHost extends Component {
    /**
     * Creates an empty slot backed by a VBox that grows vertically to fill its parent.
     */
    PreviewHost() {
        super(new VBox());
        VBox.setVgrow(node, Priority.ALWAYS);
    }

    /**
     * Replaces whatever the slot shows with the given component.
     * @param component new content; its node is moved into the slot
     */
    void show(Component component) {
        ((VBox) node).getChildren().setAll(component.getJavaFxNode());
    }
}
