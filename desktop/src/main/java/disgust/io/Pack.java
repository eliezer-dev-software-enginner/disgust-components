package disgust.io;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;
import megalodonte.ComputedState;
import megalodonte.application.ErrorReporter;
import megalodonte.base.async.RunnableThrowing;
import megalodonte.base.components.Component;
import megalodonte.base.components.IconInterface;
import megalodonte.base.components.Ref;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.*;
import megalodonte.components.Button;
import megalodonte.components.DatePicker;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.inputs.TextAreaInput;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Container;
import megalodonte.components.layout_components.Row;
import megalodonte.components.inputs.Input;
import megalodonte.props.*;
import megalodonte.props.InputProps;
import megalodonte.v2.ListState;
import disgust.icons.Icon;
import disgust.icons.Feather;


import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * Generic JavaFX form and display compositions for Disgust desktop applications, free of any
 * application domain type. Brazilian locale formatting (CPF, CNPJ, CEP, phone, currency) lives
 * separately in {@code disgust.io.br.Pack}.
 * <p>Most form factories return a {@link Column} with a small label above the control. Font sizes,
 * border width, radius and border color are read from {@link ThemeManager} at the moment the
 * component is created, so the theme must be configured before the first call and a later theme
 * switch does not restyle components already built. Fixed-width fields use
 * {@link #FORM_FIELD_WIDTH} (220px) unless a width is supplied.</p>
 * <p>Overload chains: {@code InputColumn} variants all end in the ten-argument
 * {@link #InputColumn(String, ReadableState, String, boolean, int, int, String, String, Integer, Integer)};
 * {@code searchInput}, {@code TextWithDetails}, {@code DatePickerColumn} and the short
 * {@code InputColumnComEnterHandler} delegate to their longest variant. The {@code SelectColumn}
 * overloads are independent copies that differ only in the item source and options.</p>
 */
public final class Pack {

    /**
     * Static factory; not instantiable.
     */
    private Pack() {}
    /**
     * Default width, in pixels, of fixed-width form inputs (numeric, decimal, date, masked BR fields
     * and {@code InputColumn} when no width is given), so fields stacked in a form line up.
     */
    public static final int FORM_FIELD_WIDTH = 220;

    // ---------------- Ícones ----------------

    /**
     * Renders an icon definition as a component.
     * @param icon icon definition, for example a {@code Feather} constant
     * @param size glyph size in pixels; must be finite and positive for Feather icons
     * @param color CSS color understood by {@link Color#web(String)}, such as {@code "#2563eb"} or {@code "red"}
     * @return a new icon component, owned by the caller
     * @throws IllegalArgumentException when {@code color} is not a valid web color
     */
    public static Component icon(Icon icon, double size, String color) {
        return icon.create(size, Color.web(color));
    }

    // ---------------- Texto / exibição ----------------

    /**
     * Builds a row with a 25px image, a 5px gap and white 14px text. The white text is meant for
     * dark backgrounds such as a sidebar or header; it is not taken from the theme.
     * @param imgPath image location accepted by Megalodonte's {@code Image}
     * @param text caption shown to the right of the image
     * @return a Row with the image, the gap and the caption
     */
    public static Component imageWithTextRow(String imgPath, String text) {
        return new Row().children(
                new Image(imgPath, new ImageProps().size(25)),
                new SpacerHorizontal(5),
                new Text(text, new TextProps().textColor("white").fontSize(14))
        );
    }

    /**
     * Builds a single line with a bold label followed by a value, both at the theme body size. No space
     * is inserted between them, so include it in {@code label} (e.g. {@code "Total: "}).
     * @param label bold leading text
     * @param value value shown through {@code toString()}; null is shown as empty
     * @param wrapText when true the value is placed in a {@code TextFlow}, so long values wrap instead
     * of being cut at the row width
     * @return a Row with the label and the value
     */
    public static Row TextWithDetails(String label, Object value, boolean wrapText) {
        var comp = new Text(value == null ? "" : value.toString(),
                new TextProps().fontSize(ThemeManager.theme().typography().body()));

        var textValueComponent = wrapText ? new TextFlow(comp) : comp;

        return new Row()
                .children(
                        new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()),
                        textValueComponent
                );
    }

    /**
     * Same as {@link #TextWithDetails(String, Object, boolean)} without wrapping: long values stay on one
     * line.
     * @param label bold leading text; include the trailing space yourself
     * @param value value shown through {@code toString()}; null is shown as empty
     * @return a Row with the label and the value
     */
    public static Row TextWithDetails(String label, Object value) {
        return TextWithDetails(label, value, false);
    }

    /**
     * Builds a bold label with its value on the line below, both at the theme body size.
     * Unlike {@code TextWithDetails}, a null value is passed to {@code Text} as is (not replaced by an
     * empty string).
     * @param label bold heading
     * @param value text shown below the heading
     * @return a Column with the two texts
     */
    public static Column TextColumn(String label, String value) {
        return new Column(new ColumnProps())
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()))
                .c_child(new Text(value, new TextProps().fontSize(ThemeManager.theme().typography().body())));
    }

    /**
     * Builds a bold label followed by a reactive value that updates whenever the state changes. As in
     * {@link #TextWithDetails(String, Object)}, no space is added between them.
     * @param label bold leading text
     * @param valueState state whose current text is shown
     * @return a Row with the two texts
     */
    public static Component TextWithValue(String label, ReadableState<String> valueState) {
        return new Row()
                .r_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()))
                .r_child(new Text(valueState, new TextProps().fontSize(ThemeManager.theme().typography().body())));
    }

    /**
     * Creates a bold form heading at the theme title size.
     * @param title heading text
     * @param textColor CSS color of the text
     * @return the heading text component
     */
    public static Text FormTitle(String title, String textColor) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold().textColor(textColor));
    }

    /**
     * Creates a bold form heading at the theme title size in the default text color.
     * @param title heading text
     * @return the heading text component
     */
    public static Text FormTitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold());
    }

    /**
     * Creates a regular-weight subtitle at the theme subtitle size, typically placed under
     * {@code FormTitle}.
     * @param title subtitle text
     * @param color CSS color of the text
     * @return the subtitle text component
     */
    public static Text FormSubtitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle())
                .textColor(color));
    }

    /**
     * Creates a subtitle in black, delegating to {@link #FormSubtitle(String, String)}. The color is
     * fixed rather than read from the theme, so it does not adapt to dark themes.
     * @param title subtitle text
     * @return the subtitle text component
     */
    public static Text FormSubtitle(String title) {
        return FormSubtitle(title, "black");
    }

    // ---------------- Scroll / layout util ----------------

    /**
     * Wraps a component in a transparent JavaFX {@code ScrollPane} that grows vertically inside a
     * VBox ({@code Priority.ALWAYS}) and stretches its content to the viewport width and height, so
     * only content taller than the viewport scrolls. The background is cleared through both
     * {@code -fx-background-color} and the {@code -fx-background} lookup because the skin's viewport
     * and corner paint their own opaque background from modena.css.
     * @param child content to scroll; its JavaFX node is moved into the scroll pane
     * @return a component wrapping the scroll pane
     */
    public static Component ScrollPaneDefault(Component child) {
        var scroll = new ScrollPane();
        scroll.setContent(child.getJavaFxNode());
        VBox.setVgrow(scroll, Priority.ALWAYS);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        // -fx-background-color no node raiz não alcança a subestrutura do skin
        // (.viewport, .corner) — cada um tem seu próprio background opaco herdado
        // do modena.css. -fx-background é a variável que o modena.css usa
        // internamente tanto pro scroll-pane quanto pro viewport.
        scroll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: transparent;" +
                        "-fx-border-color: transparent;"
        );

        return Component.CreateFromJavaFxNode(scroll);
    }

    // ---------------- Date picker ----------------

    /**
     * Builds a labeled Brazilian date picker without an icon; see
     * {@link #DatePickerColumn(State, String, IconInterface)}.
     * @param localDateState caller-owned selected date
     * @param label text shown above the picker
     * @return a Column with the label and the picker
     */
    public static Component DatePickerColumn(State<LocalDate> localDateState, String label) {
        return DatePickerColumn(localDateState, label, null);
    }

    /**
     * Builds a labeled date picker in the Brazilian format: {@code dd/MM/yyyy}, pt-BR locale for month
     * and weekday names, placeholder {@code dd/mm/yyyy}, 140px wide and theme small font. The text is not
     * editable, so a date can only be chosen from the calendar popup; this avoids parsing partial
     * typed dates.
     * @param localDateState caller-owned selected date, updated when the user picks a day
     * @param label text shown above the picker, at the theme small size
     * @param icon optional icon for the picker button; null keeps the default
     * @return a Column with the label and the picker
     */
    public static Component DatePickerColumn(State<LocalDate> localDateState, String label, IconInterface icon) {
        var datePicker = new DatePicker(localDateState,
                new DatePickerProps().fontSize(ThemeManager.theme().typography().small())
                        .placeHolder("dd/mm/yyyy")
                        .locale(new Locale("pt", "BR"))
                        .pattern("dd/MM/yyyy")
                        .width(140)
                        .editable(false)
        );

        if (icon != null) {
            datePicker.icon(icon);
        }

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(datePicker);
    }

    // ---------------- Imagem ----------------

    /**
     * Builds an image preview with a full-width primary button 10px below it, for screens that let the
     * user replace an image.
     * @param title text of the button
     * @param imageState image source shown in the preview; changing it updates the preview
     * @param props image size and other image options
     * @param callback action run when the button is clicked, usually opening a file chooser that
     * updates {@code imageState}
     * @return a Column with the image, the spacer and the button
     */
    public static Column ImageSelector(String title, State<String> imageState,
                                       ImageProps props,
                                       RunnableThrowing callback) {
        return new Column()
                .c_child(new Image(imageState, props))
                .c_child(new SpacerVertical(10))
                .c_child(PrimaryActionButton(title, callback));
    }

    /**
     * Builds a 300px-high card with an image preview and an "Inserir imagem" button. {@code label}
     * describes what the image represents (e.g. "Foto do produto", "Avatar", "Logo"). Content is
     * centered with 15px spacing; the 120px image sits under the bold label and a filling spacer pushes
     * the light-blue ({@code #A6B1E1}) button to the bottom of the card.
     * @param label bold caption at the theme body size
     * @param imagemState image source shown in the preview
     * @param handleChangeImage action run by the button, usually opening a file chooser that updates
     * {@code imagemState}
     * @return the card
     */
    public static Card CardImageSelector(String label, State<String> imagemState, RunnableThrowing handleChangeImage) {
        return new Card(
                new Column(new ColumnProps().centerHorizontally().spacingOf(15))
                        .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()))
                        .c_child(new Image(imagemState, new ImageProps().size(120)))
                        .c_child(new SpacerVertical().fill())
                        .c_child(new Button("Inserir imagem",
                                new ButtonProps().fontSize(ThemeManager.theme().typography().small()).bgColor("#A6B1E1"))
                                .onClick(handleChangeImage)
                        ),
                new CardProps().height(300).paddingAll(20)
        );
    }

    // ---------------- Botões ----------------

    /**
     * Shared props of {@code PrimaryActionButton}: full width, 31px high, white text on blue
     * {@code #2563eb}. Built once when the class is loaded, so the font size comes from the theme in
     * effect at that moment and the theme must be set before {@code Pack} is first used.
     */
    static final ButtonProps propsPrimaryAction = new ButtonProps().fillWidth().height(31)
            .fontSize(ThemeManager.theme().typography().small()).textColor("white").bgColor("#2563eb");

    /**
     * Creates the main call-to-action button of a form: full width, 31px high, theme small font, white
     * text on blue {@code #2563eb}.
     * @param text button label
     * @param onClick action run on click
     * @return the button
     */
    public static Button PrimaryActionButton(String text, RunnableThrowing onClick) {
        return new Button(text, propsPrimaryAction).onClick(onClick);
    }

    /**
     * Same as {@link #PrimaryActionButton(String, RunnableThrowing)} with a label that follows a
     * computed state, e.g. "Salvar" versus "Atualizar" depending on the edit mode.
     * @param text state providing the current label
     * @param onClick action run on click
     * @return the button
     */
    public static Component PrimaryActionButton(ComputedState<String> text, RunnableThrowing onClick) {
        return new Button(text, propsPrimaryAction).onClick(onClick);
    }

    /**
     * Creates a full-width, 31px-high green ({@code #10b981}) action button with white 16px text and
     * a reactive label. The font size is fixed, not taken from the theme.
     * @param btnText state providing the current label
     * @param onClick action run on click
     * @return the button
     */
    public static Component actionButtons(ComputedState<String> btnText, RunnableThrowing onClick) {
        return new Button(btnText,
                new ButtonProps()
                        .fillWidth()
                        .height(31)
                        .fontSize(16)
                        .textColor("white").bgColor("#10b981")
        ).onClick(onClick);
    }

    /**
     * Builds a clickable menu tile: a card with a 25px icon centered above its title (6px apart).
     * {@code Clickable} dims the tile on hover and press to signal that it is interactive.
     * @param title caption under the icon, at the theme small size
     * @param definition icon to draw
     * @param color CSS color of the icon
     * @param onClick action run when the tile is clicked
     * @return the clickable tile
     */
    public static Component MenuItem(String title, Icon definition, String color, Runnable onClick) {
        var icon = definition.create(25, Color.web(color));

        return new Clickable(new Card(
                new Column(new ColumnProps().centerHorizontally())
                        .c_child(icon)
                        .c_child(new SpacerVertical(6))
                        .c_child(new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().small())))
        ), onClick);
    }

    // ---------------- Select ----------------

    /**
     * Shared props of the {@code SelectColumn} family: at least 100px wide and 31px high, matching the
     * height of inputs and buttons in the same row.
     */
    private final static SelectProps selectProps = new SelectProps()
            .minWidth(100)
            .height(31);

    /**
     * Builds a labeled select of plain strings that grows with a form column. Unlike
     * {@code SelectColumn}, both the column and the select fill the available width; each item is
     * shown as is.
     * @param label text shown above the control, at the theme small size
     * @param items available choices
     * @param selected caller-owned selected value
     * @return a full-width labeled select
     */
    public static Component SelectColumnFullWidth(String label, List<String> items, State<String> selected) {
        return new Column(new ColumnProps().fillWidth())
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Select<String>(new SelectProps().fillWidth().height(31))
                        .items(items).value(selected).displayText(value -> value));
    }

    /**
     * Builds a labeled select whose choices follow a list state, so replacing the list (for example
     * after loading from a repository) updates the options. Selection uses {@code equals}.
     * @param <T> item type
     * @param label text shown above the control, at the theme small size
     * @param listState state holding the choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @return a Column with the label and the select
     */
    public static <T> Component SelectColumn(String label, State<List<T>> listState, State<T> stateSelected, Function<T, String> display) {
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Select<T>(selectProps)
                        .items(listState)
                        .value(stateSelected)
                        .displayText(display)
                );
    }

    /**
     * Builds a labeled select over a fixed list of choices. Selection uses {@code equals}.
     * @param <T> item type
     * @param label text shown above the control, at the theme small size
     * @param list available choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @return a Column with the label and the select
     */
    public static <T> Component SelectColumn(String label, List<T> list, State<T> stateSelected, Function<T, String> display) {
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Select<T>(selectProps)
                        .items(list)
                        .value(stateSelected)
                        .displayText(display)
                );
    }

    /**
     * Builds a labeled select over a list state, optionally matching the selected item by its
     * {@code id} field. Comparing by id lets a selection loaded from one query match the equal-id
     * instance in a freshly loaded list when the class does not override {@code equals}.
     * @param <T> item type
     * @param label text shown above the control, at the theme small size
     * @param list state holding the choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @param compareById when true, items are compared through a declared field named {@code id}
     * (read by reflection) instead of {@code equals}
     * @return a Column with the label and the select
     */
    public static <T> Component SelectColumn(String label, State<List<T>> list, State<T> stateSelected, Function<T, String> display, boolean compareById) {
        var select = new Select<T>(selectProps)
                .items(list)
                .value(stateSelected)
                .displayText(display);

        if (compareById) select.compareById();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(select);
    }

    /**
     * Builds a labeled select over a {@code ListState} that can also open its popup by itself, for
     * example to show search results as soon as they arrive.
     * @param <T> item type
     * @param label text shown above the control, at the theme small size
     * @param list list state holding the choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @param compareById when true, items are compared through their {@code id} field instead of
     * {@code equals}
     * @param expandAutomatically optional state; true opens the popup and false closes it. Null
     * disables this behavior
     * @return a Column with the label and the select
     */
    public static <T> Component SelectColumn(String label, ListState<T> list, State<T> stateSelected, Function<T, String> display,
                                             boolean compareById, ReadableState<Boolean> expandAutomatically) {
        var select = new Select<T>(selectProps)
                .items(list)
                .displayText(display)
                .value(stateSelected);

        if (compareById) select.compareById();
        if (expandAutomatically != null) select.expandWhen(expandAutomatically);

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(select);
    }

    /**
     * Builds a labeled select over a {@code ListState}, optionally comparing items by their {@code id}
     * field (see {@link #SelectColumn(String, State, State, Function, boolean)}).
     * @param <T> item type
     * @param label text shown above the control, at the theme small size
     * @param list list state holding the choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @param compareById when true, items are compared through their {@code id} field instead of
     * {@code equals}
     * @return a Column with the label and the select
     */
    public static <T> Component SelectColumn(String label, ListState<T> list, State<T> stateSelected, Function<T, String> display, boolean compareById) {
        var select = new Select<T>(selectProps)
                .items(list)
                .value(stateSelected)
                .displayText(display);

        if (compareById) select.compareById();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(select);
    }

    /**
     * Builds a labeled select with a button on its right, for flows such as "choose a category or add a
     * new one". The row aligns children at the bottom, so the 31px button lines up with the select and
     * not with its label; children are 2px apart and a 2px spacer closes the row. The select is built by
     * {@link #SelectColumn(String, ListState, State, Function, boolean)}.
     * @param <T> item type
     * @param label text shown above the select
     * @param list list state holding the choices
     * @param stateSelected caller-owned selected item
     * @param display converts an item to the text shown in the list
     * @param compareById when true, items are compared through their {@code id} field
     * @param btnText button label, shown in white
     * @param handleClick action run by the button
     * @return a Row with the select column, the button and the spacer
     */
    public static <T> Component SelectColumnWithButton(
            String label, ListState<T> list, State<T> stateSelected,
            Function<T, String> display, boolean compareById,
            String btnText, RunnableThrowing handleClick) {

        var rowProps = new RowProps().spacingOf(2).bottomVertically();

        return new Row(rowProps)
                .r_child(SelectColumn(label, list, stateSelected, display, compareById))
                .r_child(new Button(btnText, new ButtonProps().height(31)
                        .textColor("#FFF")).onClick(handleClick)
                ).r_child(new SpacerVertical(2));
    }

    // ---------------- Input genérico ----------------
    /**
     * Creates the base props shared by the form inputs of this pack and of {@code disgust.io.br.Pack}:
     * placeholder plus the theme small font. Callers add width, borders or other options.
     * @param placeholder hint shown while the field is empty
     * @return new props, owned by the caller
     */
    public static InputProps getInputProps(String placeholder) {
        return new InputProps()
                .placeHolder(placeholder).fontSize(ThemeManager.theme().typography().small());
    }


    /**
     * Builds a labeled integer field that accepts digits only: every other character is dropped while
     * typing (for example {@code "12a3"} becomes {@code "123"}). Display and state hold the same digits,
     * with no length limit and leading zeros kept. The caret stays at the end because the field is
     * rewritten on each key. Width is {@link #FORM_FIELD_WIDTH}.
     * @param label text shown above the field
     * @param inputState caller-owned digits
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     */
    public static Component InputColumnNumeric(String label, State<String> inputState, String placeholder) {
        var inputProps = getInputProps(placeholder).width(FORM_FIELD_WIDTH);

        var input = new Input(inputState, inputProps)
                .onChange(value -> {
                    String numeric = value.replaceAll("[^0-9]", "");
                    if (numeric.isEmpty()) return OnChangeResult.of("", "");
                    return OnChangeResult.of(numeric, numeric);
                })
                .lockCursorToEnd();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled ISO date field ({@code yyyy-MM-dd}). Letters and separators typed by the user are
     * discarded, at most eight digits are kept and the dashes are inserted after the year and the month,
     * so {@code "20261121"} becomes {@code "2026-11-21"}. Display and state hold the same text. The
     * value is not validated as a calendar date ({@code "2026-13-40"} is accepted). Width is
     * {@link #FORM_FIELD_WIDTH} and the placeholder is {@code AAAA-MM-DD}.
     * @param label text shown above the field
     * @param inputState caller-owned date text, at most ten characters
     * @return a Column with the label and the field
     */
    public static Component InputColumnIsoDate(String label, State<String> inputState) {
        var input = new Input(inputState, getInputProps("AAAA-MM-DD").width(FORM_FIELD_WIDTH))
                .onChange(value -> {
                    String date = IsoDateInputFormat.normalize(value);
                    return OnChangeResult.of(date, date);
                })
                .lockCursorToEnd();
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled free decimal field: the user types in the pt-BR form and the state keeps a dot
     * separator, ready for {@code new BigDecimal(value)}. The comma is the decimal separator and dots
     * are only thousands separators: {@code "1.234,5"} displays as {@code "1.234,5"} and is stored as
     * {@code "1234.5"}, while {@code "1.5"} is read as {@code "15"}. The number of decimal places is
     * not limited. The stored value is formatted for display when the field is bound. Width is
     * {@link #FORM_FIELD_WIDTH}.
     * @param label text shown above the field
     * @param inputState caller-owned decimal text with a dot separator, or empty
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     */
    public static Component InputColumnDecimal(String label, State<String> inputState, String placeholder) {
        var input = new Input(inputState, getInputProps(placeholder).width(FORM_FIELD_WIDTH))
                .onInitialize(value -> OnChangeResult.of(DecimalInputFormat.display(value), value == null ? "" : value))
                .onChange(value -> {
                    String normalized = DecimalInputFormat.normalize(value);
                    return OnChangeResult.of(DecimalInputFormat.display(normalized), normalized);
                })
                .lockCursorToEnd();
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled decimal field with exactly two places, filled from the right like a cash
     * register: typing {@code 3}, {@code 3}, {@code 3} shows {@code 0,03}, {@code 0,33} and
     * {@code 3,33}, and stores {@code "3.33"}. Suited to money without a currency symbol.
     * @param label text shown above the field
     * @param inputState caller-owned value with a dot separator and two places
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     */
    public static Component InputColumnDecimalFixedTwo(String label, State<String> inputState, String placeholder) {
        return inputColumnDecimalFixedScale(label, inputState, placeholder, 2);
    }

    /**
     * Builds a labeled decimal field with exactly three places, for measurements in metres: typing
     * {@code 2130} displays {@code 2,130} and stores {@code "2.130"}.
     * @param label text shown above the field
     * @param inputState caller-owned value with a dot separator and three places
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     */
    public static Component InputColumnDecimalFixedThree(String label, State<String> inputState, String placeholder) {
        return inputColumnDecimalFixedScale(label, inputState, placeholder, 3);
    }

    /**
     * Builds the fixed-scale decimal field behind {@code InputColumnDecimalFixedTwo} and
     * {@code InputColumnDecimalFixedThree}. Every keystroke keeps only the digits and places the
     * decimal separator {@code scale} digits from the right ({@code "333"} with scale 2 becomes
     * {@code 3.33}); the state receives the dot form and the field shows it with pt-BR separators
     * ({@code 1234.56} shows as {@code 1.234,56}). A value already in the state, such as {@code "3.3"}
     * loaded from a database, is rounded half-up to the scale when bound, and the state is rewritten
     * with the padded value ({@code "3.30"}).
     * @param label text shown above the field
     * @param inputState caller-owned value with a dot separator
     * @param placeholder hint shown while the field is empty
     * @param scale number of decimal places, 2 or 3 in this pack
     * @return a Column with the label and the field
     * @throws NumberFormatException when the state already holds a non-numeric value at bind time
     */
    private static Component inputColumnDecimalFixedScale(String label, State<String> inputState, String placeholder, int scale) {
        var input = new Input(inputState, getInputProps(placeholder).width(FORM_FIELD_WIDTH))
                .onInitialize(value -> {
                    String stored = DecimalInputFormat.fixedScaleFromStored(value, scale);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                })
                .onChange(value -> {
                    String stored = DecimalInputFormat.fixedScaleFromInput(value, scale);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                })
                .lockCursorToEnd();
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled field that runs an action when Enter is pressed, typically to search or to add
     * an item without a button; see the overload with a {@link Ref}.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param onEnter action run on each Enter key press
     * @return a Column with the label and the field
     */
    public static Component InputColumnComEnterHandler(String label, ReadableState<String> inputState, String placeholder, Runnable onEnter) {
        return InputColumnComEnterHandler(label, inputState, placeholder, onEnter, null);
    }

    /**
     * Builds a labeled field, {@link #FORM_FIELD_WIDTH} wide with theme border width, color and medium
     * radius, that runs an action on each Enter key press. The optional reference exposes the
     * {@code Input}, e.g. to give it focus again after the action.
     * @param label text shown above the field
     * @param inputState caller-owned text; it is cast to {@link State}, so a read-only state fails
     * @param placeholder hint shown while the field is empty
     * @param onEnter action run on each Enter key press
     * @param ref receives the created input; may be null
     * @return a Column with the label and the field
     * @throws ClassCastException when {@code inputState} is not a {@link State}
     */
    public static Component InputColumnComEnterHandler(String label, ReadableState<String> inputState, String placeholder,
                                                       Runnable onEnter, Ref<Input> ref) {
        var input = new Input((State<String>) inputState,
                getInputProps(placeholder).width(FORM_FIELD_WIDTH).borderWidth(ThemeManager.theme().border().width())
                        .borderColor(ThemeManager.theme().colors().border()).borderRadius(ThemeManager.theme().border().radiusMd())
        ).onEnter(onEnter);
        if (ref != null) input.ref(ref);

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled text field with every option explicit; all other {@code InputColumn} overloads
     * end here, passing the theme border width, medium radius and border color. The label uses the
     * theme small size.
     * @param label text shown above the field
     * @param inputState caller-owned text; it is cast to {@link State}, so a read-only state fails
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field is shown disabled and cannot be edited
     * @param borderWidth border width in pixels
     * @param borderRadius corner radius in pixels
     * @param borderColor CSS color of the border
     * @param labelColor CSS color of the label; null keeps the default text color
     * @param width field width in pixels; null uses 220 ({@link #FORM_FIELD_WIDTH})
     * @param height field height in pixels; null keeps the natural height
     * @return a Column with the label and the field
     * @throws ClassCastException when {@code inputState} is not a {@link State}
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput,
                                     int borderWidth, int borderRadius, String borderColor, String labelColor,
                                     Integer width, Integer height) {
        var props = getInputProps(placeholder);
        if (disableInput) props.disable();
        props.width(width != null ? width : 220);

        if(height!=null) props.height(height);

        TextProps labelProps = new TextProps().fontSize(ThemeManager.theme().typography().small());
        if (labelColor != null) {
            labelProps.textColor(labelColor);
            labelProps.textColor(labelColor);
        }

        return new Column()
                .c_child(new Text(label, labelProps))
                .c_child(new megalodonte.components.inputs.Input((State<String>) inputState,
                        props.borderWidth(borderWidth).borderColor(borderColor).borderRadius(borderRadius)
                ));
    }

    /**
     * Builds a labeled text field with theme borders and an optional label color, width and height.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field cannot be edited
     * @param labelColor CSS color of the label; null keeps the default
     * @param width field width in pixels; null uses 220
     * @param height field height in pixels; null keeps the natural height
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput,
                                     String labelColor, Integer width, Integer height) {
        return InputColumn(label, inputState, placeholder, disableInput, ThemeManager.theme().border().width(),
                ThemeManager.theme().border().radiusMd(),
                ThemeManager.theme().colors().border(), labelColor, width, height);
    }

    /**
     * Builds a labeled text field with theme borders, natural height and an optional label color and
     * width.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field cannot be edited
     * @param labelColor CSS color of the label; null keeps the default
     * @param width field width in pixels; null uses 220
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput,
                                     String labelColor, Integer width) {
        return InputColumn(label, inputState, placeholder, disableInput, ThemeManager.theme().border().width(),
                ThemeManager.theme().border().radiusMd(),
                ThemeManager.theme().colors().border(), labelColor, width, null);
    }

    /**
     * Builds a labeled text field, 220px wide with theme borders, with a custom label color.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field cannot be edited
     * @param labelColor CSS color of the label; null keeps the default
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput, String labelColor) {
        return InputColumn(label, inputState, placeholder, disableInput, labelColor, null);
    }

    /**
     * Builds a labeled text field, 220px wide with theme borders, that can be shown read-only.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field cannot be edited
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput) {
        return InputColumn(label, inputState, placeholder, disableInput, null, null);
    }

    /**
     * Builds a labeled text field with theme borders and a custom width, optionally read-only.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param disableInput when true the field cannot be edited
     * @param width field width in pixels; null uses 220
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput, Integer width) {
        return InputColumn(label, inputState, placeholder, disableInput, null, width);
    }

    /**
     * Builds a labeled field for login and sign-up screens: the column fills the parent width, the
     * field is 35px high and at most 300px wide, the label uses the theme body size (larger than the
     * other form labels) and borders come from the theme.
     * @param label text shown above the field
     * @param inputState caller-owned text; it is cast to {@link State}, so a read-only state fails
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     * @throws ClassCastException when {@code inputState} is not a {@link State}
     */
    public static Column InputColumnAuthFill(String label, ReadableState<String> inputState, String placeholder) {
        var props = getInputProps(placeholder);
        props.height(35);

        TextProps labelProps = new TextProps().fontSize(ThemeManager.theme().typography().body());

        return new Column(new ColumnProps().fillWidth())
                .c_child(new Text(label, labelProps))
                .c_child(new Input((State<String>) inputState,
                        props.borderWidth(ThemeManager.theme().border().width())
                                .borderColor(ThemeManager.theme().colors().border())
                                .borderRadius(ThemeManager.theme().border().radiusMd())
                                .maxWidth(300)
                ));
    }

    /**
     * Builds an enabled labeled field with a fixed width for authentication screens. It is the regular
     * {@code InputColumn} (small label, theme borders); see {@link #InputColumnAuthFill} for the
     * larger variant.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param width field width in pixels
     * @return a Column with the label and the field
     */
    public static Column InputColumnAuth(String label, ReadableState<String> inputState, String placeholder, int width) {
        return InputColumn(label, inputState, placeholder, false, width);
    }

    /**
     * Builds an enabled labeled text field with theme borders and a custom width.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @param width field width in pixels; null uses 220
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, Integer width) {
        return InputColumn(label, inputState, placeholder, false, width);
    }

    /**
     * Builds the most common form field: enabled, 220px wide, theme borders, small label.
     * @param label text shown above the field
     * @param inputState caller-owned text; must be a writable {@link State}
     * @param placeholder hint shown while the field is empty
     * @return a Column with the label and the field
     */
    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder) {
        return InputColumn(label, inputState, placeholder, false);
    }

    /**
     * Builds a labeled input that grows with a form column: both the column and the field fill the
     * available width. It uses the base {@link #getInputProps(String)} without explicit borders, so the
     * field keeps the default input style.
     * @param label text shown above the control, at the theme small size
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param disabled whether editing is unavailable
     * @return a full-width labeled input
     */
    public static Column InputColumnFullWidth(String label, State<String> state, String placeholder, boolean disabled) {
        var props = getInputProps(placeholder).fillWidth();
        if (disabled) props.disable();
        return new Column(new ColumnProps().fillWidth())
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Input(state, props));
    }

    /**
     * Builds an enabled labeled input that fills its parent; see
     * {@link #InputColumnFullWidth(String, State, String, boolean)}.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @return a full-width labeled input
     */
    public static Column InputColumnFullWidth(String label, State<String> state, String placeholder) {
        return InputColumnFullWidth(label, state, placeholder, false);
    }

    /**
     * Builds a labeled 220px field with a button on its right, bottom-aligned so the 32px button lines
     * up with the field and not with its label. The button has white text and a small-radius border in
     * the theme primary color.
     * @param label text shown above the field
     * @param placeholder hint shown while the field is empty
     * @param btnTitle button label
     * @param inputState caller-owned text of the field
     * @param onClick action run by the button
     * @return a Row with the field column and the button
     */
    public static Component InputWithButtonRow(String label, String placeholder, String btnTitle, State<String> inputState, RunnableThrowing onClick) {
        return new Row(new RowProps().bottomVertically())
                .r_child(InputColumn(label, inputState, placeholder))
                .r_child(new Button(btnTitle, new ButtonProps().height(32).textColor("#FFF")
                        .borderRadius(ThemeManager.theme().border().radiusSm()).borderWidth(ThemeManager.theme().border().width()).borderColor(ThemeManager.theme().colors().primary())
                ).onClick(onClick));
    }

    /**
     * Builds an unlabeled, 31px-high search field with a 20px Feather search icon on the left, drawn
     * in the theme secondary color. Unlike the form fields it does not use
     * {@link #getInputProps(String)}, so the font keeps the input default size.
     * @param stateInput caller-owned search text, updated on every keystroke
     * @param placeholder hint shown while the field is empty
     * @param fillWidth when true the field stretches to the width of its parent and
     * {@code fixedWidth} is ignored
     * @param fixedWidth width in pixels when not filling; null uses 300
     * @return the search input
     */
    public static Component searchInput(State<String> stateInput, String placeholder, boolean fillWidth, Integer fixedWidth) {
        var icon = Feather.SEARCH.create(20, Color.web(ThemeManager.theme().colors().secondary()));
        var props = new InputProps().placeHolder(placeholder).height(31);

        if (fillWidth) {
            props.fillWidth();
        } else {
            props.width(fixedWidth != null ? fixedWidth : 300);
        }

        return new Input(stateInput, props).left(icon.getJavaFxNode());
    }

    /**
     * Builds a 300px-wide search field with a search icon; see
     * {@link #searchInput(State, String, boolean, Integer)}.
     * @param stateInput caller-owned search text
     * @param placeholder hint shown while the field is empty
     * @return the search input
     */
    public static Component searchInput(State<String> stateInput, String placeholder) {
        return searchInput(stateInput, placeholder, false, null);
    }

    // ---------------- TextArea ----------------

    /**
     * Builds a labeled multi-line field 400px wide and 80px high; see
     * {@link #TextAreaColumn(String, State, String, int)}.
     * @param label text shown above the area
     * @param inputState caller-owned text
     * @param placeholder hint shown while the area is empty
     * @return a Column with the label and the text area
     */
    public static Component TextAreaColumn(String label, State<String> inputState, String placeholder) {
        return TextAreaColumn(label, inputState, placeholder, 80);
    }

    /**
     * Builds a labeled multi-line field with a fixed height and no width constraint, so it takes the
     * width its parent gives it instead of the 400px of {@code TextAreaColumn}.
     * @param label text shown above the area, at the theme small size
     * @param inputState caller-owned text
     * @param placeholder hint shown while the area is empty
     * @param height area height in pixels
     * @return a Column with the label and the text area
     */
    public static Component TextAreaColumnWidthNoRestricted(String label, State<String> inputState, String placeholder, int height) {
        TextAreaInput textAreaInput = new TextAreaInput(inputState,
                new megalodonte.props.InputProps().height(height)
                        .placeHolder(placeholder).fontSize(ThemeManager.theme().typography().small())
        );

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(textAreaInput);
    }

    /**
     * Builds a labeled multi-line field 400px wide with a fixed height and the theme small font.
     * @param label text shown above the area, at the theme small size
     * @param inputState caller-owned text
     * @param placeholder hint shown while the area is empty
     * @param height area height in pixels
     * @return a Column with the label and the text area
     */
    public static Component TextAreaColumn(String label, State<String> inputState, String placeholder, int height) {
        TextAreaInput textAreaInput = new TextAreaInput(inputState,
                new megalodonte.props.InputProps().height(height)
                        .placeHolder(placeholder).fontSize(ThemeManager.theme().typography().small())
                        .width(400)
        );

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(textAreaInput);
    }

    /**
     * Builds a labeled multi-line field, 400px wide, that grows with its content between a minimum
     * and a maximum height instead of staying at a fixed height; past the maximum it scrolls.
     * It does not reuse the fixed-height overload because {@code InputProps.applyTextAreaTheme}
     * gives {@code height} priority over {@code maxHeight} when both are set, which would lock the
     * field instead of letting it grow.
     * @param label text shown above the area, at the theme small size
     * @param inputState caller-owned text
     * @param placeholder hint shown while the area is empty
     * @param minHeight initial and smallest height in pixels
     * @param maxHeight largest height in pixels before the area scrolls
     * @return a Column with the label and the text area
     */
    public static Component TextAreaColumn(String label, State<String> inputState, String placeholder, int minHeight, int maxHeight) {
        TextAreaInput textAreaInput = new TextAreaInput(inputState,
                new megalodonte.props.InputProps()
                        .placeHolder(placeholder)
                        .fontSize(ThemeManager.theme().typography().small())
                        .minHeight(minHeight)
                        .maxHeight(maxHeight)
                        .width(400)
        );

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(textAreaInput);
    }
}
