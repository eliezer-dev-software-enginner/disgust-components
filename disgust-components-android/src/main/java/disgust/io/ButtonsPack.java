package disgust.io;

import disgust.icons.Icon;
import java.util.Objects;
import megalodonte.common_platform.ButtonSize;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.Button;
import megalodonte.props.ButtonProps;

/** Disgust button factories backed by Megalodonte's native Android renderer. */
public final class ButtonsPack {
    private ButtonsPack() { }

    public static final class Props {
        private ButtonVariant variant = ButtonVariant.PRIMARY;
        private ButtonStyle style = ButtonStyle.FILLED;
        private ButtonSize size = ButtonSize.MEDIUM;
        private boolean fillWidth;
        private Icon iconStart;
        private Icon iconEnd;
        private Runnable onClick;

        public Props variant(ButtonVariant value) { variant = Objects.requireNonNull(value); return this; }
        public Props style(ButtonStyle value) { style = Objects.requireNonNull(value); return this; }
        public Props size(ButtonSize value) { size = Objects.requireNonNull(value); return this; }
        public Props filled() { return style(ButtonStyle.FILLED); }
        public Props outlined() { return style(ButtonStyle.OUTLINED); }
        public Props text() { return style(ButtonStyle.TEXT); }
        public Props small() { return size(ButtonSize.SMALL); }
        public Props medium() { return size(ButtonSize.MEDIUM); }
        public Props large() { return size(ButtonSize.LARGE); }
        public Props fillWidth() { fillWidth = true; return this; }
        public Props iconStart(Icon value) { iconStart = Objects.requireNonNull(value); return this; }
        public Props iconEnd(Icon value) { iconEnd = Objects.requireNonNull(value); return this; }
        public Props onClick(Runnable value) { onClick = Objects.requireNonNull(value); return this; }
    }

    private static Button button(String text, Props props) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(props, "props");
        if (props.onClick == null) throw new IllegalStateException("Defina onClick(...) em Props");
        if (props.iconStart != null && props.iconEnd != null) {
            throw new IllegalStateException("Use apenas um entre iconStart e iconEnd");
        }

        var nativeProps = new ButtonProps()
                .variant(props.variant)
                .style(props.style)
                .size(props.size);
        if (props.fillWidth) nativeProps.fillWidth();
        if (props.iconEnd != null) nativeProps.iconOnRight();
        var result = new Button(text, nativeProps).onClick(props.onClick);
        Icon icon = props.iconStart != null ? props.iconStart : props.iconEnd;
        if (icon != null) result.icon(icon.create(18));
        return result;
    }

    public static Button ContainedButton(String text, Props props) {
        return button(text, props.filled());
    }

    public static Button ContainedButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).filled().onClick(onClick));
    }

    public static Button ContainedButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).filled().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    public static Button OutlinedButton(String text, Props props) {
        return button(text, props.outlined());
    }

    public static Button OutlinedButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).outlined().onClick(onClick));
    }

    public static Button OutlinedButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).outlined().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    public static Button TextButton(String text, Props props) {
        return button(text, props.text());
    }

    public static Button TextButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).text().onClick(onClick));
    }

    public static Button TextButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).text().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    public static Button IconButton(Icon icon, String accessibleLabel, Runnable onClick) {
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel é obrigatório");
        }
        return button("", new Props().iconStart(icon).onClick(onClick))
                .accessibleLabel(accessibleLabel);
    }
}
