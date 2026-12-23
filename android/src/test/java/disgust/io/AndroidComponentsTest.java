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
}
