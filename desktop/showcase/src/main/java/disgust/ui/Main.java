package disgust.ui;

import megalodonte.application.MegalodonteApp;
import megalodonte.base.theme.ThemeManager;
import megalodonte.theme.DefaultTheme;

/**
 * Demo launcher of the Disgust component showcase. It is a local Megalodonte application with no
 * domain services or persistence, used to try the components by hand; it is not part of the
 * library API.
 */
public final class Main {
    /**
     * Entry-point holder; not instantiable.
     */
    private Main() {}

    /**
     * Starts the showcase: applies Megalodonte's default theme (before any component reads theme
     * sizes), opens a 1180 by 820 window with a minimum of 1040 by 650, and closes the showcase's
     * tooltips when the window is closed.
     * @param args JavaFX command-line arguments
     */
    public static void main(String[] args) {
        ThemeManager.setTheme(new DefaultTheme());
        MegalodonteApp.appName("Disgust UI");
        var showcase = new ShowcaseScreen();
        MegalodonteApp.run(args, context -> {
            context.useView(showcase);
            var stage = context.javafxStage();
            stage.setTitle("Disgust UI · Mostruário de componentes");
            stage.setWidth(1180);
            stage.setHeight(820);
            stage.setMinWidth(1040);
            stage.setMinHeight(650);
        }, event -> showcase.onDestroy());
    }
}
