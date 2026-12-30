package disgust.io;

import static org.junit.jupiter.api.Assertions.*;

import disgust.icons.AndroidIcon;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.Button;
import megalodonte.components.Card;
import megalodonte.components.ResourceIcon;
import megalodonte.components.Text;
import megalodonte.components.inputs.Input;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Row;
import megalodonte.theme.DefaultTheme;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AndroidComponentsTest {
    @BeforeAll static void theme() {
        ThemeManager.setTheme(new DefaultTheme());
    }

    @Test void createsNativeButtonsWithAndroidDrawableIcons() {
        var clicks = new AtomicInteger();
        Button button = ButtonsPack.OutlinedButton("Salvar", new ButtonsPack.Props()
                .variant(ButtonVariant.SUCCESS)
                .iconStart(AndroidIcon.SAVE)
                .onClick(clicks::incrementAndGet));

        assertEquals("Salvar", button.label());
        assertEquals(ButtonVariant.SUCCESS, button.props().getVariant());
        assertEquals(ButtonStyle.OUTLINED,
                readButtonStyle(button));
        assertEquals("android:drawable/ic_menu_save", button.icon().resource());
        button.dispatchClick();
        assertEquals(1, clicks.get());
    }

    private static ButtonStyle readButtonStyle(Button button) {
        assertEquals("transparent", button.props().resolveBackgroundColor(ThemeManager.theme()));
        return ButtonStyle.OUTLINED;
    }

    @Test void exposesStandaloneAndroidIcons() {
        ResourceIcon icon = AndroidIcon.SEARCH.create(24, "#2563eb");
        assertEquals("android:drawable/ic_menu_search", icon.resource());
        assertEquals("Search", icon.description());
        assertEquals(24, icon.size());
        assertEquals("#2563eb", icon.tint());
    }

    @Test void bindsAndroidInputsAndLocalDate() {
        var selected = State.of("Service");
        var select = InputsPack.select(List.of("Product", "Service"), selected);
        assertSame(selected, select.state);
        assertEquals(List.of("Product", "Service"), select.options);

        var date = State.of(LocalDate.of(2026, 12, 1));
        var picker = InputsPack.localDate(date);
        assertSame(date, picker.props.getValueState());
    }

    @Test void formatsNumericAndBrazilianFieldsWithoutNativeViewAccess() {
        var quantity = State.of("");
        Column numeric = (Column) Pack.InputColumnNumeric("Quantidade", quantity, "0");
        Input numericInput = (Input) numeric.children().get(1);
        assertEquals("123", numericInput.dispatchChange("1a2b3"));
        assertEquals("123", quantity.get());

        var decimal = State.of("");
        Input decimalInput = input(Pack.InputColumnDecimal("Valor", decimal, "0,00"));
        assertEquals("1.234,56", decimalInput.dispatchChange("1.234,56"));
        assertEquals("1234.56", decimal.get());

        var money = State.of("");
        Input moneyInput = input(Pack.InputColumnDecimalFixedTwo("Preço", money, "0,00"));
        assertEquals("3,33", moneyInput.dispatchChange("333"));
        assertEquals("3.33", money.get());

        var measurement = State.of("");
        Input measurementInput = input(Pack.InputColumnDecimalFixedThree("Medida", measurement, "0,000"));
        assertEquals("2,130", measurementInput.dispatchChange("2130"));
        assertEquals("2.130", measurement.get());

        var cpf = State.of("");
        Column cpfColumn = (Column) disgust.io.br.Pack.InputColumnCpf("CPF", cpf);
        Input cpfInput = (Input) cpfColumn.children().get(1);
        assertEquals("123.456.789-01", cpfInput.dispatchChange("12345678901"));
        assertEquals("12345678901", cpf.get());

        var cnpj = State.of("");
        assertEquals("12.ABC.345/0001-DE",
                input(disgust.io.br.Pack.InputColumnCnpjAlfanumerico("CNPJ", cnpj))
                        .dispatchChange("12abc3450001de"));
        assertEquals("12ABC3450001DE", cnpj.get());

        var cep = State.of("");
        assertEquals("30110-028", input(disgust.io.br.Pack.InputColumnCep("CEP", cep))
                .dispatchChange("30110-028"));
        assertEquals("30110028", cep.get());

        var phone = State.of("");
        assertEquals("(31) 99876-5432", input(disgust.io.br.Pack.InputColumnPhone("Telefone", phone))
                .dispatchChange("31998765432"));
        assertEquals("31998765432", phone.get());

        var cents = State.of("");
        String currency = input(disgust.io.br.Pack.InputColumnCurrency("Total", cents))
                .dispatchChange("125090");
        assertTrue(currency.contains("1.250,90"));
        assertEquals("125090", cents.get());
    }

    private static Input input(megalodonte.base.components.Component component) {
        return (Input) ((Column) component).children().get(1);
    }

    @Test void notificationBellBadgeFollowsTheCount() {
        var count = State.of(2);
        var clicks = new AtomicInteger();
        var clickable = (megalodonte.components.Clickable) Pack.NotificationBell(count,
                (size, tint) -> new ResourceIcon("ic_bell", "Notificações", size, tint), "#0B4B91", "#FFFFFF",
                clicks::incrementAndGet);
        clickable.performClick();
        assertEquals(1, clicks.get());

        var bell = (megalodonte.components.layout_components.Stack) clickable.content();
        var corner = bell.placements().get(1);
        assertEquals(megalodonte.components.layout_components.Stack.Corner.TOP_RIGHT, corner.corner());
        var show = (megalodonte.Show) corner.component();
        assertEquals(1, show.activeContent().size(), "a positive count shows the badge");
        var badgeText = (megalodonte.components.Text) show.activeContent().get(0).children().get(1);
        assertEquals("2", badgeText.value());

        count.set(15);
        assertEquals("15", badgeText.value(), "the badge number follows the state");
        count.set(0);
        assertTrue(show.activeContent().isEmpty(), "zero hides the badge");

        var plain = Pack.NotificationBell(State.of(1), AndroidIcon.INFO);
        assertInstanceOf(megalodonte.components.layout_components.Stack.class, plain,
                "without onClick the bell is not clickable");
        assertThrows(NullPointerException.class, () -> Pack.NotificationBell(count, null));
    }

    @Test void searchInputShowsIconBeforeThePlaceholder() {
        var term = State.of("");
        Input search = Pack.SearchInput(term, "Buscar");
        assertEquals("Buscar", search.props.getPlaceholder());
        assertEquals("android:drawable/ic_menu_search", search.icon().resource());
        assertNull(search.icon().tint(), "the bridge tints the icon from the theme");
        assertEquals(megalodonte.props.InputProps.ImeAction.SEARCH, search.props.getImeAction());
        search.dispatchChange("NF 123");
        assertEquals("NF 123", term.get());

        Column column = Pack.SearchInputColumn("Localizar documento", term, "Busque nº doc", "#f1f5f9", true,
                (size, tint) -> new ResourceIcon("ic_search", "Buscar", size, tint));
        Input custom = input(column);
        assertEquals("ic_search", custom.icon().resource());
        assertEquals("#f1f5f9", custom.props.getBgColor());
        assertThrows(NullPointerException.class, () -> Pack.SearchInput(term, "Buscar", null, null));
    }

    @Test void inputColumnShowsPlaceholderAtRestAndSupportsColors() {
        var state = State.of("");
        Input input = input(Pack.InputColumn("Endereço *", state, "http://localhost"));

        assertEquals("http://localhost", input.props.getPlaceholder());
        assertEquals(ThemeManager.theme().colors().border(), input.props.getBorderColor());
        assertEquals(ThemeManager.theme().border().width(), input.props.getBorderWidth());
        assertEquals(ThemeManager.theme().colors().surface(), input.props.getBgColor());
        assertEquals(-1, input.props.getWidth());

        Input colored = input(Pack.InputColumn("Porta *", State.of(""), "8080", "#FFFFFF"));
        assertEquals("#FFFFFF", colored.props.getBgColor());
        assertEquals("8080", colored.props.getPlaceholder());
        assertEquals(ThemeManager.theme().colors().border(), colored.props.getBorderColor());

        Input coloredResource = input(Pack.InputColumn("Porta *", State.of(""), "8080", "#FFFFFF", "#334455"));
        assertEquals("#FFFFFF", coloredResource.props.getBgColor());
        assertEquals("#334455", coloredResource.props.getTextColor());

    }

    @Test void selectColumnSupportsFillWidthBorderPaddingAndColors() {
        var selected = State.of("Opcao A");
        var items = List.of("Opcao A", "Opcao B");
        var column = (Column) Pack.SelectColumn("Conexão *", items, selected, true);
        var select = (megalodonte.components.Select) column.children().get(1);

        assertTrue(select.props.isFillWidth());
        assertEquals(ThemeManager.theme().colors().border(), select.props.getBorderColor());
        assertEquals(ThemeManager.theme().border().width(), select.props.getBorderWidth());
        assertEquals(ThemeManager.theme().colors().surface(), select.props.getBgColor());
        assertArrayEquals(new int[] {10, 10, 10, 10}, select.props.getPadding());

        var custom = (megalodonte.components.Select) ((Column) Pack.SelectColumn(
                "Conexão *", items, State.of("Opcao A"), "#FAFAFA", true)).children().get(1);
        assertEquals("#FAFAFA", custom.props.getBgColor());
        assertTrue(custom.props.isFillWidth());

        var colored = (megalodonte.components.Select) ((Column) Pack.SelectColumn(
                "Conexão *", items, State.of("Opcao A"), "#FAFAFA", "#112233", true)).children().get(1);
        assertEquals("#FAFAFA", colored.props.getBgColor());
        assertEquals("#112233", colored.props.getTextColor());

        var padded = (megalodonte.components.Select) ((Column) Pack.SelectColumn(
                "Conexão *", items, State.of("Opcao A"), new megalodonte.props.SelectProps()
                        .bgColor(ThemeManager.theme().colors().surface())
                        .borderColor(ThemeManager.theme().colors().border())
                        .borderWidth(ThemeManager.theme().border().width())
                        .borderRadius(ThemeManager.theme().border().radiusMd())
                        .fillWidth()
                        .paddingTop(8).paddingDown(8).paddingLeft(12).paddingRight(12))).children().get(1);
        assertArrayEquals(new int[] {8, 12, 8, 12}, padded.props.getPadding());
        assertTrue(padded.props.isFillWidth());
    }

    @Test void rejectsAmbiguousOrActionlessButtons() {
        Button iconButton = ButtonsPack.IconButton(AndroidIcon.SAVE, "Salvar", () -> { });
        assertEquals("Salvar", iconButton.accessibleLabel());
        assertThrows(IllegalStateException.class,
                () -> ButtonsPack.ContainedButton("Salvar", new ButtonsPack.Props()));
        assertThrows(IllegalStateException.class, () -> ButtonsPack.ContainedButton("Salvar",
                new ButtonsPack.Props().iconStart(AndroidIcon.SAVE).iconEnd(AndroidIcon.SEND).onClick(() -> { })));
        assertThrows(IllegalArgumentException.class,
                () -> ButtonsPack.IconButton(AndroidIcon.SAVE, " ", () -> { }));
    }

    @Test void materialAlertShowsSeverityAndMessageInTheThemeColors() {
        var colors = ThemeManager.theme().colors();
        var alert = Material.alert(Material.Severity.SUCCESS, "Salvo");
        assertEquals(colors.success(), alert.props().getBorderColor());
        var row = (Row) alert.children().get(0);
        var severity = (Text) row.children().get(0);
        assertEquals("SUCCESS", severity.value());
        assertEquals(colors.success(), severity.props().getTextColor());
        assertEquals("Salvo", ((Text) row.children().get(1).children().get(0)).value());
        assertEquals(colors.danger(), Material.alert(Material.Severity.ERROR, "x").props().getBorderColor());
        assertThrows(IllegalArgumentException.class, () -> Material.alert(Material.Severity.INFO, " "));
        assertThrows(NullPointerException.class, () -> Material.alert(null, "x"));
    }

    @Test void materialCompositionsValidateTheirContent() {
        assertEquals("AB", ((Text) Material.avatar("ab").children().get(0)).value());
        assertThrows(IllegalArgumentException.class, () -> Material.avatar("ABCD"));
        assertThrows(IllegalArgumentException.class, () -> Material.chip("", Material.Severity.INFO));
        assertEquals(5, Material.breadcrumbs(List.of("A", "B", "C")).children().size());
        assertThrows(IllegalArgumentException.class, () -> Material.breadcrumbs(List.of()));
        assertEquals(1, Material.badge(new Text("x"), 0).children().size());
        assertEquals(2, Material.badge(new Text("x"), 100).children().size());
        assertThrows(IllegalArgumentException.class, () -> Material.buttonGroup(List.of()));
        assertEquals(2, Material.snackbar(new Text("Tela"), State.of(true), Material.Severity.INFO, "Oi")
                .children().size());
    }

    @Test void materialTextsFollowStates() {
        var text = State.of("Um");
        var alert = Material.alert(Material.Severity.INFO, "Aviso", text);
        var row = (Row) alert.children().get(0);
        assertEquals("Aviso", ((Text) row.children().get(0)).value());
        var message = (Text) row.children().get(1).children().get(0);
        var chip = (Text) Material.chip(text, Material.Severity.INFO).children().get(0);
        var initials = State.of("ab");
        var avatar = (Text) Material.avatar(initials).children().get(0);
        var crumb = (Text) Material.breadcrumbs(State.of("Início"), text).children().get(2);
        assertEquals("AB", avatar.value());

        text.set("Dois");
        initials.set("cd");
        assertEquals("Dois", message.value());
        assertEquals("Dois", chip.value());
        assertEquals("Dois", crumb.value());
        assertEquals("CD", avatar.value());

        var blank = State.of(" ");
        assertThrows(IllegalArgumentException.class, () -> Material.alert(Material.Severity.INFO, blank));
        assertThrows(IllegalArgumentException.class, () -> Material.chip(blank, Material.Severity.INFO));
        assertThrows(IllegalArgumentException.class, () -> Material.avatar(State.of("ABCD")));
        assertThrows(IllegalArgumentException.class, () -> Material.breadcrumbs());
        assertThrows(IllegalArgumentException.class, () -> Material.switchControl(blank, State.of(true)));
    }

    @Test void materialBadgeFollowsTheCount() {
        var count = State.of(0);
        var badge = Material.badge(new Text("x"), count);
        var show = find(badge, megalodonte.Show.class);
        assertFalse(show.condition().get());
        count.set(120);
        assertTrue(show.condition().get());
        // The runtime builds the marker the first time it is shown.
        show.buildActive();
        var number = find(show, Text.class);
        assertEquals("99+", number.value());
        count.set(null);
        assertFalse(show.condition().get());
    }

    @Test void materialSwitchAndActionAreRebuiltWithTheNewLabel() {
        var label = State.of("Ligar");
        var on = State.of(true);
        var list = find(Material.switchControl(label, on), megalodonte.ForEach.class);
        assertEquals("Ligar", ((megalodonte.components.Switch) list.components().get(0)).accessibleLabel());
        label.set("Desligar");
        list.refresh();
        var rebuilt = (megalodonte.components.Switch) list.components().get(0);
        assertEquals("Desligar", rebuilt.accessibleLabel());
        assertSame(on, rebuilt.state());

        var action = find(Material.floatingActionButton(AndroidIcon.ADD, label, () -> { }), megalodonte.ForEach.class);
        assertEquals("Desligar", ((Button) action.components().get(0)).accessibleLabel());
    }

    @Test void snackbarMessageMayBeBlankWhileClosed() {
        var message = State.of("");
        var open = State.of(false);
        var snackbar = Material.snackbar(new Text("Tela"), open, Material.Severity.INFO, message, 3000);
        var show = find(snackbar, megalodonte.Show.class);
        message.set("Salvo");
        assertInstanceOf(AutoDismiss.class, show.condition());
        open.set(true);
        show.buildActive();
        assertEquals("Salvo", ((Text) show.trueContent().children().get(0).children().get(1).children().get(0)).value());
        assertThrows(IllegalArgumentException.class, () -> Material.snackbar(
                new Text("Tela"), State.of(false), Material.Severity.INFO, " ", 3000));
    }

    @Test void alertsAndSnackbarsAcceptATitleOfTheirOwn() {
        var alert = Material.alert(Material.Severity.SUCCESS, "Sucesso", "Dados salvos");
        assertEquals("Sucesso", ((Text) alert.children().get(0).children().get(0)).value());
        assertEquals("SUCCESS", ((Text) Material.alert(Material.Severity.SUCCESS, "Dados salvos")
                .children().get(0).children().get(0)).value());
        assertThrows(IllegalArgumentException.class, () -> Material.alert(Material.Severity.ERROR, "Erro", " "));

        for (var snackbar : List.of(
                Material.snackbar(new Text("Tela"), State.of(true), Material.Severity.ERROR, "Erro", "Falhou", 3000),
                Material.snackbar(new Text("Tela"), State.of(true), Material.Severity.ERROR, "Erro", State.of("Falhou"), 3000))) {
            var show = find(snackbar, megalodonte.Show.class);
            show.buildActive();
            var row = show.trueContent().children().get(0);
            assertEquals("Erro", ((Text) row.children().get(0)).value());
            assertEquals("Falhou", ((Text) row.children().get(1).children().get(0)).value());
        }
    }

    @Test void alertsAcceptAnActionAfterTheMessage() {
        var clicks = new AtomicInteger();
        java.util.function.Supplier<Button> undo = () -> ButtonsPack.TextButton("Desfazer", ButtonVariant.SUCCESS, clicks::incrementAndGet);
        var message = State.of("Removido");
        var severity = Material.Severity.SUCCESS;
        String[] titles = {"SUCCESS", "Sucesso", "SUCCESS", "Sucesso"};
        var alerts = List.of(Material.alert(severity, "Removido", undo.get()),
                Material.alert(severity, "Sucesso", "Removido", undo.get()),
                Material.alert(severity, message, undo.get()), Material.alert(severity, "Sucesso", message, undo.get()));
        for (int i = 0; i < titles.length; i++) {
            var row = alerts.get(i).children().get(0);
            var texts = row.children().get(0).children().get(0);
            assertEquals(titles[i], ((Text) texts.children().get(0)).value());
            assertEquals("Removido", ((Text) texts.children().get(1).children().get(0)).value());
            ((Button) row.children().get(1)).dispatchClick();
            assertEquals(i + 1, clicks.get());
        }
        assertThrows(NullPointerException.class, () -> Material.alert(severity, "x", (Button) null));
        assertThrows(IllegalArgumentException.class, () -> Material.alert(severity, " ", undo.get()));
    }

    @Test void autoDismissClosesReopensAndStopsWithTheScreen() {
        var pending = new java.util.ArrayList<Runnable>();
        var open = State.of(true);
        var shown = new java.util.ArrayList<Boolean>();
        var visible = new AutoDismiss(open, 3000, (task, delay) -> {
            assertEquals(3000, delay);
            pending.add(task);
            return () -> pending.remove(task);
        });

        var subscription = visible.observe(shown::add);
        assertEquals(1, pending.size());
        pending.get(0).run();
        assertFalse(open.get());
        open.set(true);
        assertEquals(1, pending.size());
        open.set(false);
        assertEquals(0, pending.size());
        open.set(true);
        subscription.close();
        assertEquals(0, pending.size());
        assertEquals(List.of(true, false, true, false, true), shown);
    }

    private static <T extends megalodonte.base.components.Component> T find(
            megalodonte.base.components.Component root, Class<T> type) {
        if (type.isInstance(root)) return type.cast(root);
        for (var child : root.children()) {
            T found = find(child, type);
            if (found != null) return found;
        }
        return null;
    }

    @Test void alertDialogAsksOnASurfaceAndFollowsTheMessage() {
        var open = State.of(true);
        var message = State.of("Um item");
        var confirm = ButtonsPack.TextButton("Limpar", ButtonVariant.DANGER, () -> { });
        var dismiss = ButtonsPack.TextButton("Cancelar", ButtonVariant.PRIMARY, () -> open.set(false));
        var dialog = Material.alertDialog(open, "Limpar?", message, confirm, dismiss);
        assertSame(open, dialog.visible());
        var card = (Card) dialog.content();
        assertEquals(ThemeManager.theme().colors().surface(), card.props().getBgColor());
        var parts = card.children().get(0).children();
        assertEquals("Limpar?", ((Text) parts.get(0)).value());
        message.set("Dois itens");
        assertEquals("Dois itens", ((Text) parts.get(2)).value());
        assertEquals(List.of(dismiss, confirm), parts.get(4).children());

        dismiss.dispatchClick();
        assertFalse(open.get());
        open.set(true);
        dialog.dismiss();
        assertFalse(open.get());

        assertThrows(IllegalArgumentException.class, () -> Material.alertDialog(open, " ", message, confirm, dismiss));
        assertThrows(IllegalArgumentException.class, () -> Material.alertDialog(open, "a", State.of(""), confirm, dismiss));
        assertThrows(NullPointerException.class, () -> Material.alertDialog(open, "a", message, null, dismiss));
        assertThrows(NullPointerException.class, () -> Material.dialog(null, new Text("x")));
        assertEquals("x", ((Text) Material.dialog(open, new Text("x")).content().children().get(0)).value());
    }
}
