package disgust.ui;

import disgust.icons.Feather;
import disgust.io.ButtonsPack;
import disgust.io.Material;
import disgust.io.Pack;
import disgust.io.Tooltip;
import megalodonte.base.components.Component;
import megalodonte.base.components.ScreenComponent;
import megalodonte.base.state.State;
import megalodonte.components.Card;
import megalodonte.components.Text;
import megalodonte.components.TextFlow;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Row;
import megalodonte.components.inputs.Input;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.props.*;
import megalodonte.props.InputProps;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

/**
 * Demo screen of the showcase: interactive examples composed entirely through the Megalodonte
 * Component API. A side navigation lists the sections; each section is built on first visit,
 * cached and wrapped in a scroll pane. Actions write a sentence to the status bar at the bottom
 * instead of changing any data. Texts are in Portuguese, the language of the applications that
 * use the library.
 */
public final class ShowcaseScreen implements ScreenComponent {
    /**
     * Sections of the side navigation, in display order, with their title and icon.
     */
    enum Section {
        BUTTONS("Botões", Feather.MOUSE_POINTER),
        TOOLTIPS("Tooltip & IconButton", Feather.MESSAGE_SQUARE),
        ICONS("Ícones Feather", Feather.GRID),
        FORMS("Campos de formulário", Feather.EDIT_3),
        BRAZIL("Máscaras brasileiras", Feather.DOLLAR_SIGN),
        COMPOSITION("Texto & composição", Feather.LAYERS),
        MATERIAL("Material", Feather.SQUARE);

        final String title;
        final Feather icon;
        /**
         * Associates a section with its navigation entry.
         * @param title text of the navigation button and of the section heading
         * @param icon icon of the navigation button
         */
        Section(String title, Feather icon) { this.title = title; this.icon = icon; }
    }

    /**
     * Status-bar message updated by the examples' actions.
     */
    private final State<String> feedback = State.of("Explore os exemplos e experimente os componentes.");
    /**
     * Summary of the icon search, such as {@code "12 de 286 ícones"}.
     */
    private final State<String> iconCount = State.of("");
    /**
     * Text of the icon search field.
     */
    private final State<String> iconQuery = State.of("");
    private final PreviewHost content = new PreviewHost();
    private final PreviewHost iconResults = new PreviewHost();
    /**
     * Sections already built, so returning to one keeps the values typed in its fields.
     */
    private final EnumMap<Section, Component> previews = new EnumMap<>(Section.class);
    /**
     * Tooltips created by the examples, closed in {@link #onDestroy()}.
     */
    private final List<Tooltip> tooltips = new ArrayList<>();
    /**
     * Screen layout, built once by {@link #render()}.
     */
    private Component root;

    /**
     * Builds the screen on the first call: dark header, navigation column (240px) with one text button
     * per section, content area and status bar; then opens the Buttons section. Later calls return
     * the same tree.
     * @return the root component of the screen
     */
    @Override
    public Component render() {
        if (root != null) return root;
        var navigation = new Column(new ColumnProps().width(240).spacingOf(10).paddingAll(20).bgColor("#ffffff"))
                .c_child(label("COMPONENTES", 11, "#64748b"));
        for (Section section : Section.values()) {
            var item = ButtonsPack.TextButton(section.title, new ButtonsPack.Props()
                    .fillWidth().iconStart(section.icon).onClick(() -> select(section)));
            item.getJavaFxNode().setId("nav-" + section.name().toLowerCase(Locale.ROOT));
            navigation.c_child(item);
        }
        navigation.c_child(label("Megalodonte · JavaFX", 12, "#94a3b8"));

        var header = new Column(new ColumnProps().paddingAll(24).spacingOf(8).bgColor("#0f172a"))
                .c_child(label("Disgust UI", 30, "#ffffff"))
                .c_child(label("Mostruário de componentes · exemplos vivos para experimentar", 14, "#cbd5e1"));
        var body = new Row(new RowProps().fillHeight().fillWidth().spacingOf(20).paddingAll(20))
                .r_child(navigation)
                .r_child(new Column(new ColumnProps().fillWidth().fillHeight()).c_child(content));
        var status = new Column(new ColumnProps().paddingAll(16).bgColor("#e2e8f0"))
                .c_child(new Text(feedback, new TextProps().fontSize(13).textColor("#334155")));
        root = new Column(new ColumnProps().fillHeight().bgColor("#f1f5f9"))
                .children(header, body, status);
        select(Section.BUTTONS);
        return root;
    }

    /**
     * Shows a section in the content area, building it on first use. Package-private so tests can
     * navigate without clicking.
     * @param section section to show
     */
    void select(Section section) {
        Component preview = previews.computeIfAbsent(section, this::preview);
        content.show(preview);
    }

    /**
     * Builds the content of a section: its heading and examples in a padded column inside
     * {@code Pack.ScrollPaneDefault}.
     * @param section section to build
     * @return the scrollable section content
     */
    private Component preview(Section section) {
        Component examples = switch (section) {
            case BUTTONS -> buttons();
            case TOOLTIPS -> tooltipExamples();
            case ICONS -> icons();
            case FORMS -> forms();
            case BRAZIL -> brazil();
            case COMPOSITION -> composition();
            case MATERIAL -> material();
        };
        return Pack.ScrollPaneDefault(new Column(new ColumnProps().spacingOf(20).paddingAll(8))
                .c_child(label(section.title, 26, "#0f172a"))
                .c_child(examples));
    }

    /**
     * Shows every button style (filled, outlined, text) in five semantic variants, plus leading and
     * trailing icons, a custom Component icon and a disabled button.
     * @return the examples column
     */
    private Component buttons() {
        var examples = new Column(new ColumnProps().spacingOf(20));
        for (ButtonStyle style : ButtonStyle.values()) {
            var row = row();
            for (ButtonVariant variant : List.of(ButtonVariant.PRIMARY, ButtonVariant.SECONDARY,
                    ButtonVariant.SUCCESS, ButtonVariant.WARNING, ButtonVariant.DANGER)) {
                var props = new ButtonsPack.Props().variant(variant)
                        .onClick(() -> feedback.set("Botão " + style + " · " + variant + " acionado."));
                row.r_child(switch (style) {
                    case FILLED -> ButtonsPack.ContainedButton(name(variant), props);
                    case OUTLINED -> ButtonsPack.OutlinedButton(name(variant), props);
                    case TEXT -> ButtonsPack.TextButton(name(variant), props);
                });
            }
            examples.c_child(example(switch (style) {
                case FILLED -> "Preenchidos";
                case OUTLINED -> "Contorno";
                case TEXT -> "Texto";
            }, "As mesmas ações com diferentes estilos e cores semânticas.", row));
        }
        examples.c_child(example("Ícones e estados", "Ícone inicial, final, personalizado e botão desabilitado.", row()
                .r_child(ButtonsPack.ContainedButton("Salvar", new ButtonsPack.Props().iconStart(Feather.SAVE)
                        .onClick(() -> feedback.set("Exemplo de salvar acionado."))))
                .r_child(ButtonsPack.OutlinedButton("Avançar", new ButtonsPack.Props().iconEnd(Feather.ARROW_RIGHT)
                        .onClick(() -> feedback.set("Exemplo de avançar acionado."))))
                .r_child(ButtonsPack.TextButton("Favorito", new ButtonsPack.Props()
                        .iconStart(new Text("★", new TextProps().fontSize(20).textColor("#f59e0b")))
                        .onClick(() -> feedback.set("Ícone personalizado como Component."))))
                .r_child(ButtonsPack.ContainedButton("Indisponível", new ButtonsPack.Props().variant(ButtonVariant.DISABLED)
                        .onClick(() -> {})))));
        return examples;
    }

    /**
     * Shows icon buttons with tooltips, a tooltip with custom enter, leave and show times, and a
     * tooltip on a whole row. The heart button toggles a local favorite flag to show state updates.
     * @return the examples column
     */
    private Component tooltipExamples() {
        var favorite = State.of(false);
        var favoriteLabel = State.of("Ainda não favoritado");
        var actions = row()
                .r_child(tooltip("Excluir registro (demonstração)", ButtonsPack.IconButton(Feather.TRASH_2, "Excluir",
                        () -> feedback.set("Excluir acionado. Este exemplo não remove dados."))))
                .r_child(tooltip("Editar registro", ButtonsPack.IconButton(Feather.EDIT_2, "Editar",
                        () -> feedback.set("Editar acionado."))))
                .r_child(tooltip("Alternar favorito", ButtonsPack.IconButton(Feather.HEART, "Favoritar", () -> {
                    favorite.set(!favorite.get());
                    favoriteLabel.set(favorite.get() ? "Favoritado!" : "Ainda não favoritado");
                })))
                .r_child(new Text(favoriteLabel));
        var delayExample = tooltip("Dica com 800 ms de espera", ButtonsPack.OutlinedButton("Passe o mouse aqui",
                new ButtonsPack.Props().onClick(() -> feedback.set("Tooltip com atraso personalizado."))))
                .enterDelay(800).leaveDelay(200).showDuration(5000);
        return new Column(new ColumnProps().spacingOf(20))
                .c_child(example("Ações com ícones", "Passe o mouse ou use Tab para ver as dicas. Enter e Espaço ativam as ações.", actions))
                .c_child(example("Atraso personalizado", "A espera do hover é configurável; o foco por teclado mostra a dica imediatamente.", delayExample))
                .c_child(example("Tooltip em um componente", "A dica pode acompanhar uma composição inteira.",
                        tooltip("Componentes podem conter outros componentes.", row()
                                .r_child(Feather.INFO.create(24, "#2563eb"))
                                .r_child(label("Informação adicional", 14, "#334155")))));
    }

    /**
     * Creates a tooltip with a short 250ms hover delay and records it so {@link #onDestroy()} can close
     * it.
     * @param title tooltip text
     * @param child component that receives the tooltip
     * @return the tooltip
     */
    private Tooltip tooltip(String title, Component child) {
        var tooltip = new Tooltip(title, child).enterDelay(250);
        tooltips.add(tooltip);
        return tooltip;
    }

    /**
     * Shows the searchable Feather catalog: a search field that filters on every keystroke, the count
     * of matches and the icon grid. Clicking an icon shows its constant name in the status bar.
     * @return the examples column
     */
    private Component icons() {
        var search = new Input(iconQuery, new InputProps().placeHolder("Buscar: search, arrow, heart…").height(38).fillWidth())
                .onChange(value -> {
                    filterIcons(value);
                    return OnChangeResult.of(value, value);
                });
        filterIcons("");
        return new Column(new ColumnProps().spacingOf(20))
                .c_child(description("Explore o catálogo Feather. Clique em um ícone para ver a constante na barra de status."))
                .c_child(search)
                .c_child(new Text(iconCount, new TextProps().fontSize(13).textColor("#64748b")))
                .c_child(iconResults);
    }

    /**
     * Filters the Feather icons and redraws the grid, five tiles per row. The query is trimmed,
     * lower-cased and has underscores turned into dashes, so both the constant name ({@code arrow_down})
     * and the description ({@code arrow-down}) match; it is a substring search on the description,
     * whose {@code fth-} prefix is hidden in the tile caption. Package-private so tests can check the
     * filter.
     * @param query text typed by the user; empty shows every icon
     * @return the matching icons, in declaration order
     */
    List<Feather> filterIcons(String query) {
        String normalized = query.strip().toLowerCase(Locale.ROOT).replace('_', '-');
        List<Feather> matches = Arrays.stream(Feather.values())
                .filter(icon -> icon.getDescription().contains(normalized)).toList();
        iconCount.set(matches.size() + " de " + Feather.values().length + " ícones");
        var grid = new Column(new ColumnProps().spacingOf(12));
        for (int i = 0; i < matches.size(); i += 5) {
            var line = row();
            for (Feather icon : matches.subList(i, Math.min(i + 5, matches.size()))) {
                var tile = new Column(new ColumnProps().width(128).centerHorizontally().spacingOf(8))
                        .c_child(ButtonsPack.IconButton((size, color) -> icon.create(28, color), icon.name(),
                                () -> feedback.set("Selecionado: Feather." + icon.name())))
                        .c_child(label(icon.getDescription().substring(4), 10, "#64748b"));
                line.r_child(new Card(tile, new CardProps().width(140).paddingAll(10)));
            }
            grid.c_child(line);
        }
        if (matches.isEmpty()) grid.c_child(description("Nenhum ícone encontrado. Experimente outro nome."));
        iconResults.show(grid);
        return matches;
    }

    /**
     * Shows the generic form fields of {@code Pack}: text inputs (one disabled), a live value, the
     * search field, a select, the date picker and a text area.
     * @return the examples column
     */
    private Component forms() {
        var name = State.of("");
        var search = State.of("");
        var notes = State.of("");
        var selected = State.of("Pequeno");
        return new Column(new ColumnProps().spacingOf(20))
                .c_child(example("Campos de texto", "Digite para experimentar o estado dos campos.",
                        new Column(new ColumnProps().spacingOf(16))
                                .c_child(Pack.InputColumn("Nome", name, "Digite seu nome", 420))
                                .c_child(Pack.TextWithValue("Valor atual: ", name))
                                .c_child(Pack.InputColumn("Campo desabilitado", State.of("Somente visualização"), "", true, 420))))
                .c_child(example("Busca", "Campo com ícone Feather integrado.", Pack.searchInput(search, "Buscar componentes", true, null)))
                .c_child(example("Seleção e data", "Escolha uma opção ou experimente o calendário.",
                        new Column(new ColumnProps().spacingOf(16))
                                .c_child(Pack.SelectColumn("Tamanho", List.of("Pequeno", "Médio", "Grande"), selected, value -> value))
                                .c_child(Pack.DatePickerColumn(State.of(LocalDate.now()), "Data"))))
                .c_child(example("Área de texto", "Notas com espaço para várias linhas.",
                        Pack.TextAreaColumn("Observações", notes, "Escreva uma observação", 100)));
    }

    /**
     * Shows the Brazilian masks of {@code disgust.io.br.Pack} with demo values: CEP, CPF, CNPJ and an
     * editable and a disabled currency field ({@code "123456"} centavos, shown as R$ 1.234,56).
     * @return the example card
     */
    private Component brazil() {
        return example("Formatação brasileira", "Digite valores para experimentar as máscaras. Os campos usam dados de demonstração.",
                new Column(new ColumnProps().spacingOf(16))
                        .c_child(disgust.io.br.Pack.InputColumnCep("CEP", State.of("01310100")))
                        .c_child(disgust.io.br.Pack.InputColumnCpf("CPF", State.of("")))
                        .c_child(disgust.io.br.Pack.InputColumnCnpjAlfanumerico("CNPJ", State.of("")))
                        .c_child(disgust.io.br.Pack.InputColumnCurrency("Valor", State.of("123456"), false))
                        .c_child(disgust.io.br.Pack.InputColumnCurrency("Valor desabilitado", State.of("123456"), true)));
    }

    /**
     * Shows the text helpers of {@code Pack} (title, subtitle, label and value), metric cards and the
     * primary action button.
     * @return the examples column
     */
    private Component composition() {
        return new Column(new ColumnProps().spacingOf(20))
                .c_child(example("Hierarquia de texto", "Título, subtítulo e informações organizadas por rótulo.",
                        new Column(new ColumnProps().spacingOf(12))
                                .c_child(Pack.FormTitle("Título do formulário"))
                                .c_child(Pack.FormSubtitle("Uma descrição curta para orientar o usuário"))
                                .c_child(Pack.TextWithDetails("Status: ", "Disponível"))
                                .c_child(Pack.TextColumn("Categoria", "Componentes de interface"))))
                .c_child(example("Composição em cards", "Rows, Columns, ícones e botões podem formar componentes maiores.",
                        row().r_child(metric("Componentes", "6 categorias", Feather.LAYERS))
                                .r_child(metric("Ícones", "286 Feather", Feather.GRID))))
                .c_child(example("Ação principal", "Um exemplo de ação com feedback local.",
                        Pack.PrimaryActionButton("Experimentar ação", () -> feedback.set("Ação principal acionada."))));
    }

    /**
     * Shows the {@code Material} compositions: alerts, chip, badge, snackbar, switch, slider, avatar,
     * breadcrumbs, divider, accordion and tabs, each bound to a local state.
     * @return the examples column
     */
    private Component material() {
        var notifications = State.of(false);
        var volume = State.of(35.0);
        var expanded = State.of(false);
        var tab = State.of(0);
        var snackbar = State.of(false);
        return new Column(new ColumnProps().spacingOf(20))
                .c_child(example("Feedback", "Alertas, chips, badge e snackbar controlado por estado.",
                        new Column(new ColumnProps().spacingOf(12))
                                .c_child(Material.alert(Material.Severity.INFO, "Uma mensagem informativa"))
                                .c_child(Material.alert(Material.Severity.SUCCESS, "Operação concluída"))
                                .c_child(row().r_child(Material.chip("Pronto", Material.Severity.SUCCESS))
                                        .r_child(Material.badge(Feather.BELL.create(28, "#2563eb"), 3)))
                                .c_child(Material.snackbar(
                                        ButtonsPack.ContainedButton("Mostrar mensagem", new ButtonsPack.Props()
                                                .onClick(() -> snackbar.set(!snackbar.get()))),
                                        snackbar, Material.Severity.INFO, "Mensagem de demonstração"))))
                .c_child(example("Entradas", "Switch e slider sincronizados com State.",
                        row().r_child(Material.switchControl("Notificações", notifications))
                                .r_child(Material.slider(0, 100, volume))))
                .c_child(example("Navegação e superfícies", "Accordion, tabs, avatar e divisória.",
                        new Column(new ColumnProps().spacingOf(12))
                                .c_child(Material.avatar("DG"))
                                .c_child(Material.breadcrumbs(List.of("Início", "Componentes", "Material")))
                                .c_child(Material.divider())
                                .c_child(Material.accordion("Detalhes", label("Conteúdo expansível", 14, "#334155"), expanded))
                                .c_child(Material.tabs(List.of(
                                        new megalodonte.components.Tabs.Page("Primeira", label("Aba um", 14, "#334155")),
                                        new megalodonte.components.Tabs.Page("Segunda", label("Aba dois", 14, "#334155"))), tab))));
    }

    /**
     * Builds a 300px card with an icon, a small caption and a large value, as on a dashboard.
     * @param title caption above the value
     * @param value highlighted value
     * @param icon icon at the top of the card
     * @return the card
     */
    private Component metric(String title, String value, Feather icon) {
        return new Card(new Column(new ColumnProps().spacingOf(12))
                .c_child(icon.create(32, "#2563eb"))
                .c_child(label(title, 13, "#64748b"))
                .c_child(label(value, 22, "#0f172a")), new CardProps().width(300).paddingAll(20));
    }

    /**
     * Frames one example in a full-width card with a title and a description above the live demo.
     * @param title example title
     * @param subtitle explanation shown under the title
     * @param demo the interactive content
     * @return the card
     */
    private Component example(String title, String subtitle, Component demo) {
        return new Card(new Column(new ColumnProps().spacingOf(14))
                .c_child(label(title, 18, "#0f172a"))
                .c_child(description(subtitle))
                .c_child(demo), new CardProps().fillWidth().paddingAll(20));
    }

    /**
     * Creates the horizontal layout used by the examples: 12px spacing, vertically centered.
     * @return a new row
     */
    private static Row row() { return new Row(new RowProps().spacingOf(12).centerVertically()); }
    /**
     * Creates a text with an explicit size and color; the showcase uses its own palette instead of the
     * theme.
     * @param text content
     * @param size font size in pixels
     * @param color CSS color
     * @return the text
     */
    private static Text label(String text, int size, String color) {
        return new Text(text, new TextProps().fontSize(size).textColor(color));
    }
    /**
     * Creates a gray 13px explanation that wraps to the available width.
     * @param text content
     * @return the wrapping text
     */
    private static Component description(String text) { return new TextFlow(label(text, 13, "#64748b")); }
    /**
     * Translates a button variant into the Portuguese label shown on the demo buttons.
     * @param variant variant to name
     * @return the label; variants without a translation use the enum name
     */
    private static String name(ButtonVariant variant) {
        return switch (variant) {
            case PRIMARY -> "Primário";
            case SECONDARY -> "Secundário";
            case SUCCESS -> "Sucesso";
            case WARNING -> "Atenção";
            case DANGER -> "Perigo";
            default -> variant.name();
        };
    }

    /**
     * Closes every tooltip created by the examples, removing their listeners from the nodes.
     */
    @Override
    public void onDestroy() {
        tooltips.forEach(Tooltip::close);
        tooltips.clear();
    }
}
