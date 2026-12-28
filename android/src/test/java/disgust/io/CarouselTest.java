package disgust.io;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Button;
import megalodonte.components.Image;
import megalodonte.components.Rectangle;
import megalodonte.components.Swipeable;
import megalodonte.components.Text;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CarouselTest {
    private static final List<Carousel.Slide> SLIDES = List.of(
            new Carousel.Slide("a.png", "Um"), new Carousel.Slide("b.png", "Dois"), new Carousel.Slide("c.png", "Três"));

    private final List<Runnable> pending = new ArrayList<>();
    private final AutoDismiss.Timer timer = (task, delay) -> {
        assertEquals(4000, delay);
        pending.add(task);
        return () -> pending.remove(task);
    };

    @BeforeAll static void theme() { ThemeManager.setTheme(new DefaultTheme()); }

    @Test void swipesBetweenSlidesAndStopsAtTheEdges() {
        var current = State.of(0);
        var swipe = all(Carousel.of(SLIDES, current), Swipeable.class).get(0);
        swipe.performSwipe(false);
        assertEquals(0, current.get());
        swipe.performSwipe(true);
        swipe.performSwipe(true);
        assertEquals(2, current.get());
        swipe.performSwipe(true);
        assertEquals(2, current.get());
        swipe.performSwipe(false);
        assertEquals(1, current.get());
    }

    @Test void showsTheCurrentSlideWithADecorativeImageAndThemeColors() {
        var carousel = Carousel.of(SLIDES, State.of(1), new Carousel.Props().imageSize(320, 200));
        var image = all(carousel, Image.class).get(0);
        assertEquals("b.png", image.source.get());
        assertEquals("", image.description);
        assertEquals(320, image.width);
        assertEquals(200, image.height);
        assertEquals("Dois", all(carousel, Text.class).get(0).value());

        var colors = ThemeManager.theme().colors();
        assertEquals(List.of(colors.border(), colors.primary(), colors.border()),
                all(carousel, Rectangle.class).stream().map(bar -> bar.props().getBgColor()).toList());
        var custom = Carousel.of(SLIDES, State.of(0), new Carousel.Props().activeColor("#111111").inactiveColor("#222222"));
        assertEquals(List.of("#111111", "#222222", "#222222"),
                all(custom, Rectangle.class).stream().map(bar -> bar.props().getBgColor()).toList());
    }

    @Test void toleratesAnInvalidIndexWithoutChangingTheState() {
        var current = State.of(9);
        var carousel = Carousel.of(SLIDES, current);
        assertEquals(9, current.get());
        assertEquals("Três", all(carousel, Text.class).get(0).value());
        current.set(null);
        assertEquals("Um", all(carousel, Text.class).get(0).value());
        all(carousel, Swipeable.class).get(0).performSwipe(true);
        assertEquals(1, current.get());
    }

    @Test void navigationButtonsAreOptionalAndNamed() {
        var current = State.of(0);
        assertTrue(all(Carousel.of(SLIDES, current), Button.class).isEmpty());
        var buttons = all(Carousel.of(SLIDES, current,
                new Carousel.Props().navigationButtons("Anterior", "Próximo")), Button.class);
        assertEquals(List.of("Anterior", "Próximo"), buttons.stream().map(Button::accessibleLabel).toList());
        buttons.get(1).dispatchClick();
        assertEquals(1, current.get());
        buttons.get(0).dispatchClick();
        buttons.get(0).dispatchClick();
        assertEquals(0, current.get());
    }

    @Test void singleSlideHasNoIndicatorsButtonsOrTimer() {
        var carousel = Carousel.of(SLIDES.subList(0, 1), State.of(0),
                new Carousel.Props().autoPlayMillis(4000).navigationButtons("Anterior", "Próximo"), timer);
        assertTrue(all(carousel, Rectangle.class).isEmpty());
        assertTrue(all(carousel, Button.class).isEmpty());
        assertTrue(pending.isEmpty());
    }

    @Test void autoAdvanceWrapsRestartsAndStopsWithTheScreen() {
        var current = State.of(1);
        var shown = new ArrayList<Integer>();
        var subscription = new AutoAdvance(current, 3, 4000, timer).observe(shown::add);
        assertEquals(1, pending.size());
        pending.get(0).run();
        pending.get(0).run();
        assertEquals(List.of(1, 2, 0), shown);

        var beforeSwipe = pending.get(0);
        current.set(1);
        assertEquals(1, pending.size());
        assertNotSame(beforeSwipe, pending.get(0));

        subscription.close();
        assertTrue(pending.isEmpty());
        current.set(2);
        assertTrue(pending.isEmpty());
    }

    @Test void validatesItsArguments() {
        var props = new Carousel.Props();
        assertThrows(IllegalArgumentException.class, () -> Carousel.of(List.of(), State.of(0)));
        assertThrows(IllegalArgumentException.class, () -> new Carousel.Slide("a.png", " "));
        assertThrows(IllegalArgumentException.class, () -> new Carousel.Slide("", "Um"));
        assertThrows(IllegalArgumentException.class, () -> props.imageSize(0, 10));
        assertThrows(IllegalArgumentException.class, () -> props.navigationButtons("Anterior", " "));
        assertThrows(NullPointerException.class, () -> Carousel.of(SLIDES, null));
    }

    private static <T extends Component> List<T> all(Component root, Class<T> type) {
        var found = new ArrayList<T>();
        if (type.isInstance(root)) found.add(type.cast(root));
        for (var child : root.children()) found.addAll(all(child, type));
        return found;
    }
}
