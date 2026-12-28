package disgust.io;

import disgust.icons.AndroidIcon;
import disgust.icons.Icon;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.Button;
import megalodonte.components.Image;
import megalodonte.components.Rectangle;
import megalodonte.components.SpacerVertical;
import megalodonte.components.Swipeable;
import megalodonte.components.Text;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Row;
import megalodonte.props.ColumnProps;
import megalodonte.props.ImageProps;
import megalodonte.props.RowProps;
import megalodonte.props.ShapeProps;
import megalodonte.props.TextProps;

/**
 * Sequence of images shown one at a time, each with a text below it and one indicator per slide.
 * <p>Dragging the image to the left shows the next slide and to the right the previous one; dragging
 * stops at the first and last slides, while automatic advance goes from the last back to the first.
 * The index belongs to the caller: keep it in a screen field so it survives a new {@code render()},
 * and set it to change the slide from outside.</p>
 * <pre>{@code
 * private final State<Integer> slide = State.of(0);
 *
 * Carousel.of(List.of(
 *         new Carousel.Slide("welcome.png", "Everything ready to start"),
 *         new Carousel.Slide("sync.png", "Follow each operation in real time")),
 *     slide, new Carousel.Props().imageSize(320, 350).autoPlayMillis(4000));
 * }</pre>
 */
public final class Carousel {
    /** Static factory; not instantiable. */
    private Carousel() { }

    /**
     * One slide. The text is what screen readers announce; the image is treated as decorative, so
     * the same content is not read twice.
     * @param image asset path, file path or drawable name, as accepted by {@link Image}
     * @param text text shown below the image
     */
    public record Slide(String image, String text) {
        /**
         * Validates the slide.
         * @throws NullPointerException when an argument is null
         * @throws IllegalArgumentException when an argument is blank
         */
        public Slide {
            if (Objects.requireNonNull(image, "image").isBlank())
                throw new IllegalArgumentException("image é obrigatório");
            if (Objects.requireNonNull(text, "text").isBlank())
                throw new IllegalArgumentException("text é obrigatório");
        }
    }

    /**
     * Mutable, chainable options. Defaults: 300 x 300 dp image, no automatic advance, no buttons,
     * and indicators in the theme primary and border colors.
     */
    public static final class Props {
        private double imageWidth = 300;
        private double imageHeight = 300;
        private long autoPlayMillis;
        private String activeColor;
        private String inactiveColor;
        private String previousLabel;
        private String nextLabel;

        /** Sets the box each image is fitted into, keeping its aspect ratio. The box does not shrink
         * on narrow screens, so its width should fit the smallest screen the app supports.
         * @param width width in dp
         * @param height height in dp
         * @return these props, for chaining
         * @throws IllegalArgumentException when a dimension is not positive
         */
        public Props imageSize(double width, double height) {
            if (!(width > 0) || !(height > 0))
                throw new IllegalArgumentException("As dimensões da imagem devem ser positivas");
            imageWidth = width;
            imageHeight = height;
            return this;
        }

        /** Shows the next slide by itself after some time, only while the screen shows the carousel.
         * Changing the slide by hand restarts the time. Screen readers may announce each new text, and
         * the time also runs during a drag and while the app is in the background.
         * @param value time each slide stays on screen, in milliseconds; zero or less disables it
         * @return these props, for chaining
         */
        public Props autoPlayMillis(long value) { autoPlayMillis = value; return this; }

        /** Sets the indicator color of the current slide.
         * @param value CSS color
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props activeColor(String value) { activeColor = Objects.requireNonNull(value); return this; }

        /** Sets the indicator color of the other slides.
         * @param value CSS color
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props inactiveColor(String value) { inactiveColor = Objects.requireNonNull(value); return this; }

        /** Shows previous and next buttons beside the indicators, so the slide can be changed without
         * dragging, e.g. with a screen reader. They stop at the first and last slides.
         * @param previous name of the previous button, read by screen readers
         * @param next name of the next button, read by screen readers
         * @return these props, for chaining
         * @throws IllegalArgumentException when a name is null or blank
         */
        public Props navigationButtons(String previous, String next) {
            if (previous == null || previous.isBlank() || next == null || next.isBlank())
                throw new IllegalArgumentException("Os nomes dos botões são obrigatórios");
            previousLabel = previous;
            nextLabel = next;
            return this;
        }
    }

    /**
     * Creates a carousel with the default options.
     * @param slides slides in display order; at least one
     * @param current caller-owned index of the visible slide
     * @return the carousel
     * @throws NullPointerException when an argument or a slide is null
     * @throws IllegalArgumentException when there are no slides
     */
    public static Column of(List<Slide> slides, State<Integer> current) {
        return of(slides, current, new Props());
    }

    /**
     * Creates a carousel. An index that is null or out of range shows the nearest valid slide,
     * without changing the state. With a single slide there are no indicators, buttons or timer.
     * @param slides slides in display order; at least one
     * @param current caller-owned index of the visible slide
     * @param props options
     * @return the carousel
     * @throws NullPointerException when an argument or a slide is null
     * @throws IllegalArgumentException when there are no slides
     */
    public static Column of(List<Slide> slides, State<Integer> current, Props props) {
        return of(slides, current, props, AutoDismiss.MAIN_THREAD);
    }

    /**
     * Creates a carousel with a given timer.
     * @param slides slides in display order
     * @param current caller-owned index
     * @param props options
     * @param timer runs the automatic advance
     * @return the carousel
     */
    static Column of(List<Slide> slides, State<Integer> current, Props props, AutoDismiss.Timer timer) {
        List<Slide> items = List.copyOf(slides);
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(props, "props");
        if (items.isEmpty()) throw new IllegalArgumentException("Informe ao menos um slide");
        int count = items.size();

        Runnable previous = () -> current.set(clamp(clamp(current.get(), count) - 1, count));
        Runnable next = () -> current.set(clamp(clamp(current.get(), count) + 1, count));

        // Only the image follows the timed view, so there is a single timer per carousel on screen.
        ReadableState<Integer> timed = props.autoPlayMillis > 0 && count > 1
                ? new AutoAdvance(current, count, props.autoPlayMillis, timer) : current;
        double width = props.imageWidth, height = props.imageHeight;
        var images = new Column(new ColumnProps().fillWidth().centerHorizontally()).items(
                timed.map(index -> List.of(items.get(clamp(index, count)))),
                slide -> new Image(slide.image(), new ImageProps().width(width).height(height)));

        var carousel = new Column(new ColumnProps().fillWidth().centerHorizontally()).children(
                new Swipeable(images).onSwipeLeft(next).onSwipeRight(previous),
                new SpacerVertical(16),
                new Row(new RowProps().fillWidth().centerHorizontally().paddingLeft(24).paddingRight(24)).children(
                        new Text(current.map(index -> items.get(clamp(index, count)).text()),
                                new TextProps().fontSize(16).center())));
        if (count == 1) return carousel;

        Row indicators = indicators(current, count, props);
        return carousel.children(new SpacerVertical(20), props.previousLabel == null ? indicators
                : new Row(new RowProps().spacingOf(12).centerHorizontally().centerVertically()).children(
                        arrow(AndroidIcon.BACK, props.previousLabel, previous),
                        indicators,
                        arrow(AndroidIcon.FORWARD, props.nextLabel, next)));
    }

    /**
     * Creates one bar per slide, wider and in the active color for the current one.
     * @param current index of the visible slide
     * @param count number of slides
     * @param props options with the colors
     * @return the row of bars
     */
    private static Row indicators(State<Integer> current, int count, Props props) {
        var colors = ThemeManager.theme().colors();
        String active = props.activeColor == null ? colors.primary() : props.activeColor;
        String inactive = props.inactiveColor == null ? colors.border() : props.inactiveColor;
        return new Row(new RowProps().spacingOf(6).centerHorizontally()).items(
                current.map(index -> IntStream.range(0, count).mapToObj(i -> i == clamp(index, count)).toList()),
                selected -> new Rectangle(selected ? 24 : 16, 6,
                        new ShapeProps().bgColor(selected ? active : inactive).borderRadius(3)));
    }

    /**
     * Creates a navigation button.
     * @param icon arrow
     * @param label name read by screen readers
     * @param action change of slide
     * @return the button
     */
    private static Button arrow(Icon icon, String label, Runnable action) {
        return ButtonsPack.TextButton("", new ButtonsPack.Props()
                .variant(ButtonVariant.PRIMARY).iconStart(icon).onClick(action)).accessibleLabel(label);
    }

    /**
     * Brings an index into the valid range.
     * @param index index, or null for the first slide
     * @param count number of slides
     * @return index from 0 to {@code count - 1}
     */
    static int clamp(Integer index, int count) {
        return index == null ? 0 : Math.max(0, Math.min(index, count - 1));
    }
}
