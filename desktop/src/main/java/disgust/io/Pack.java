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
 * Componentes genéricos de composição, sem dependência de tipos de domínio de
 * aplicações específicas. Locale/formatação BR (CPF, CNPJ, CEP, moeda) vive
 * separadamente em {@code disgust.io.br.Pack}.
 */
public final class Pack {

    private Pack() {}
    public static final int FORM_FIELD_WIDTH = 220;

    // ---------------- Ícones ----------------

    public static Component icon(Icon icon, double size, String color) {
        return icon.create(size, Color.web(color));
    }

    // ---------------- Texto / exibição ----------------

    public static Component imageWithTextRow(String imgPath, String text) {
        return new Row().children(
                new Image(imgPath, new ImageProps().size(25)),
                new SpacerHorizontal(5),
                new Text(text, new TextProps().textColor("white").fontSize(14))
        );
    }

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

    public static Row TextWithDetails(String label, Object value) {
        return TextWithDetails(label, value, false);
    }

    public static Column TextColumn(String label, String value) {
        return new Column(new ColumnProps())
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()))
                .c_child(new Text(value, new TextProps().fontSize(ThemeManager.theme().typography().body())));
    }

    public static Component TextWithValue(String label, ReadableState<String> valueState) {
        return new Row()
                .r_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().body()).bold()))
                .r_child(new Text(valueState, new TextProps().fontSize(ThemeManager.theme().typography().body())));
    }

    public static Text FormTitle(String title, String textColor) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold().textColor(textColor));
    }

    public static Text FormTitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold());
    }

    public static Text FormSubtitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle())
                .textColor(color));
    }

    public static Text FormSubtitle(String title) {
        return FormSubtitle(title, "black");
    }

    // ---------------- Scroll / layout util ----------------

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

    public static Component DatePickerColumn(State<LocalDate> localDateState, String label) {
        return DatePickerColumn(localDateState, label, null);
    }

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

    public static Column ImageSelector(String title, State<String> imageState,
                                       ImageProps props,
                                       RunnableThrowing callback) {
        return new Column()
                .c_child(new Image(imageState, props))
                .c_child(new SpacerVertical(10))
                .c_child(PrimaryActionButton(title, callback));
    }

    /**
     * Card com preview de imagem + botão de troca. {@code label} descreve o que a
     * imagem representa (ex.: "Foto do produto", "Avatar", "Logo").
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

    static final ButtonProps propsPrimaryAction = new ButtonProps().fillWidth().height(31)
            .fontSize(ThemeManager.theme().typography().small()).textColor("white").bgColor("#2563eb");

    public static Button PrimaryActionButton(String text, RunnableThrowing onClick) {
        return new Button(text, propsPrimaryAction).onClick(onClick);
    }

    public static Component PrimaryActionButton(ComputedState<String> text, RunnableThrowing onClick) {
        return new Button(text, propsPrimaryAction).onClick(onClick);
    }

    public static Component actionButtons(ComputedState<String> btnText, RunnableThrowing onClick) {
        return new Button(btnText,
                new ButtonProps()
                        .fillWidth()
                        .height(31)
                        .fontSize(16)
                        .textColor("white").bgColor("#10b981")
        ).onClick(onClick);
    }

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

    private final static SelectProps selectProps = new SelectProps()
            .minWidth(100)
            .height(31);

    /** Builds a labeled select that grows with a form column.
     * @param label text shown above the control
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

    public static <T> Component SelectColumn(String label, State<List<T>> listState, State<T> stateSelected, Function<T, String> display) {
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Select<T>(selectProps)
                        .items(listState)
                        .value(stateSelected)
                        .displayText(display)
                );
    }

    public static <T> Component SelectColumn(String label, List<T> list, State<T> stateSelected, Function<T, String> display) {
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(new Select<T>(selectProps)
                        .items(list)
                        .value(stateSelected)
                        .displayText(display)
                );
    }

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
    public static InputProps getInputProps(String placeholder) {
        return new InputProps()
                .placeHolder(placeholder).fontSize(ThemeManager.theme().typography().small());
    }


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

    /** ISO date entry (yyyy-MM-dd); rejects letters and limits the stored value to ten characters. */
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

    /** Decimal entry stored with a dot separator, suitable for BigDecimal models. */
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

    /** Two decimal places while typing: 333 displays 3,33 and stores 3.33. */
    public static Component InputColumnDecimalFixedTwo(String label, State<String> inputState, String placeholder) {
        return inputColumnDecimalFixedScale(label, inputState, placeholder, 2);
    }

    /** Three decimal places for measurements in metres: 2130 displays 2,130. */
    public static Component InputColumnDecimalFixedThree(String label, State<String> inputState, String placeholder) {
        return inputColumnDecimalFixedScale(label, inputState, placeholder, 3);
    }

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

    public static Component InputColumnComEnterHandler(String label, ReadableState<String> inputState, String placeholder, Runnable onEnter) {
        return InputColumnComEnterHandler(label, inputState, placeholder, onEnter, null);
    }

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

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput,
                                     String labelColor, Integer width, Integer height) {
        return InputColumn(label, inputState, placeholder, disableInput, ThemeManager.theme().border().width(),
                ThemeManager.theme().border().radiusMd(),
                ThemeManager.theme().colors().border(), labelColor, width, height);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput,
                                     String labelColor, Integer width) {
        return InputColumn(label, inputState, placeholder, disableInput, ThemeManager.theme().border().width(),
                ThemeManager.theme().border().radiusMd(),
                ThemeManager.theme().colors().border(), labelColor, width, null);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput, String labelColor) {
        return InputColumn(label, inputState, placeholder, disableInput, labelColor, null);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput) {
        return InputColumn(label, inputState, placeholder, disableInput, null, null);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, boolean disableInput, Integer width) {
        return InputColumn(label, inputState, placeholder, disableInput, null, width);
    }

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

    public static Column InputColumnAuth(String label, ReadableState<String> inputState, String placeholder, int width) {
        return InputColumn(label, inputState, placeholder, false, width);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder, Integer width) {
        return InputColumn(label, inputState, placeholder, false, width);
    }

    public static Column InputColumn(String label, ReadableState<String> inputState, String placeholder) {
        return InputColumn(label, inputState, placeholder, false);
    }

    /** Builds a labeled input that grows with a form column.
     * @param label text shown above the control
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

    /** Builds an enabled labeled input that fills its parent.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @return a full-width labeled input
     */
    public static Column InputColumnFullWidth(String label, State<String> state, String placeholder) {
        return InputColumnFullWidth(label, state, placeholder, false);
    }

    public static Component InputWithButtonRow(String label, String placeholder, String btnTitle, State<String> inputState, RunnableThrowing onClick) {
        return new Row(new RowProps().bottomVertically())
                .r_child(InputColumn(label, inputState, placeholder))
                .r_child(new Button(btnTitle, new ButtonProps().height(32).textColor("#FFF")
                        .borderRadius(ThemeManager.theme().border().radiusSm()).borderWidth(ThemeManager.theme().border().width()).borderColor(ThemeManager.theme().colors().primary())
                ).onClick(onClick));
    }

    /**
     * Input de busca com ícone. {@code fillWidth=true} estica na largura do pai;
     * caso contrário usa {@code fixedWidth} (padrão 300 se não informado).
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

    public static Component searchInput(State<String> stateInput, String placeholder) {
        return searchInput(stateInput, placeholder, false, null);
    }

    // ---------------- TextArea ----------------

    public static Component TextAreaColumn(String label, State<String> inputState, String placeholder) {
        return TextAreaColumn(label, inputState, placeholder, 80);
    }

    public static Component TextAreaColumnWidthNoRestricted(String label, State<String> inputState, String placeholder, int height) {
        TextAreaInput textAreaInput = new TextAreaInput(inputState,
                new megalodonte.props.InputProps().height(height)
                        .placeHolder(placeholder).fontSize(ThemeManager.theme().typography().small())
        );

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(textAreaInput);
    }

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

    // Variante que cresce com o conteúdo em vez de ficar travado numa altura fixa.
    // Não reaproveita o helper de height único: InputProps.applyTextAreaTheme
    // prioriza "height" sobre "maxHeight" quando os dois estão setados, então o
    // campo ficaria travado em vez de crescer.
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
