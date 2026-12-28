# Material-style components

`disgust.io.Material` provides native compositions inspired by the
[Material UI component catalog](https://mui.com/material-ui/all-components/).
It is an API for Megalodonte applications, not a port of React or CSS. Configure
`ThemeManager` before constructing components. Every returned visual component
comes from `megalodonte-components`; Disgust supplies consistent composition.

| Catalog area | Disgust API or existing Megalodonte control |
| --- | --- |
| Inputs | `ButtonsPack`, `Material.buttonGroup`, `Material.floatingActionButton`, `Material.switchControl`, `Material.slider`, `Material.radioGroup`; framework `Input`, `PasswordInput`, `TextAreaInput`, `Checkbox`, `Select`, `DatePicker` |
| Data display | `Material.avatar`, `Material.badge`, `Material.chip`, `Material.divider`, `Material.breadcrumbs`, `Tooltip`; framework `Text`, `SimpleTable`, `PaginatedTable`, `DataList`, `Image` |
| Feedback | `Material.alert`, `Material.dialog`, `Material.snackbar`, `Material.progress`; framework `Modal` |
| Surfaces | `Material.accordion`, `Material.paper`; framework `Card`, `Container` |
| Navigation | `Material.tabs`, `Material.breadcrumbs`; framework `Menu`, `MenuBar`, `Scroll` |
| Layout | framework `Row`, `Column`, `Stack`, `GridFlow`, `Container` |

The new switch, slider, radio group, accordion and tabs are implemented in
`megalodonte-components`, where platform controls belong. They bind to
Megalodonte `State` objects; Disgust only exposes them through a themed API.
`Material.snackbar` is controlled by a boolean state and is placed over a screen
component; the caller dismisses it, or passes `durationMillis` to have it close
by itself. `Material.badge` caps display at `99+`.

Factories that show text also accept `ReadableState<String>`, and the component
follows the state: `alert`, `chip`, `avatar`, `breadcrumbs`, `snackbar`,
`floatingActionButton`, `accordion`, `tabs` (through `Material.TabPage`),
`switchControl` and `radioGroup` (group name only). `badge` accepts
`ReadableState<Integer>`. Only the value at creation is validated.

```java
ThemeManager.setTheme(new DefaultTheme());
var notifications = State.of(false);
var volume = State.of(35.0);

var controls = new Column().children(
    Material.alert(Material.Severity.INFO, "Preferences saved"),
    Material.switchControl("Notifications", notifications),
    Material.slider(0, 100, volume),
    Material.chip("Ready", Material.Severity.SUCCESS)
);
```

On Android, `disgust.io.Material` has the same names and parameters for `alert`,
`chip`, `badge`, `avatar`, `breadcrumbs`, `buttonGroup`, `floatingActionButton`,
`divider`, `paper`, `dialog`, `snackbar`, `switchControl` and `progress`. It also
has `alertDialog`, a popup with title, message and two buttons, and lets every
`alert` and self-closing `snackbar` replace the severity name with a title of
their own, e.g. in the user's language. `accordion`, `tabs`, `slider` and `radioGroup` are desktop-only until Megalodonte
Android has those controls. `disgust.io.Carousel` is the opposite: it is
Android-only because it depends on the framework `Swipeable`. It pages through
images and is unrelated to `slider`, which picks a number.

Autocomplete, rating, transfer lists, data grids, pickers, charts,
tree views, timeline and advanced overlays are not yet part of this API. They
should be added only with concrete application use cases and native control
behavior, rather than copying browser-specific abstractions.
