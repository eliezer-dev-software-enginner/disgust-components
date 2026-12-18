/**
 * Disgust desktop components: JavaFX compositions on top of Megalodonte. Exports the generic
 * factories in {@code disgust.io} ({@code Pack}, {@code ButtonsPack}, {@code InputsPack},
 * {@code Material}, {@code Tooltip}, {@code StatusButton}) and the Brazilian masked inputs in
 * {@code disgust.io.br}. Megalodonte, JavaFX and the icons module are required transitively, so an
 * application that requires this module can also use the types that appear in the factories'
 * signatures; {@code pack.utilities} is a private dependency used for the BR masks.
 */
module disgust.components {
    requires transitive megalodonte.base.desktop;
    requires transitive megalodonte.components.desktop;
    requires transitive megalodonte.reactivity.desktop;

    requires transitive javafx.base;
    requires transitive javafx.graphics;
    requires transitive javafx.controls;

    requires transitive disgust.icons;

    requires pack.utilities;

    exports disgust.io;
    exports disgust.io.br;
}
