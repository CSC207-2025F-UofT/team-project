# UI guide

How screens are built, so they all look and behave the same. The designs are in
[`wireframes/`](wireframes/).

## Where a screen goes

All screens live in `view/`. Each one builds only the content to the right of the sidebar;
`AppBuilder.addScreen()` wraps it in `ShellView`, which adds the sidebar.

## Theme

`view.Theme` is the app's theme. `app.Main` calls `Theme.install()` once at startup, before any
Swing component is created.

- Take colours, fonts and ready-styled components from `view.Theme`: labels (`hero`, `h1`, `h2`,
  `body`, `small`, `footnote`), buttons (`primaryButton`, `secondaryButton`, `linkButton`,
  `flatButton`) and fields (`textField`, `passwordField`). Don't hard-code colours or fonts.
- Use `RoundedPanel` for cards.
- The theme is dark. Green (`Theme.UP`, also the primary button) is the only accent, and red
  (`Theme.DOWN`) marks losses and errors. Don't add other accent colours.

## Shared helpers in `view.ui`

- **`Formatters`** for all money and percentages: `money`, `signedMoney` and `percent`. Gains and
  losses always show `+` or `−`, never colour alone.
- **`AppTable`** for tables. Call `useSignedColumns(...)` on profit and loss columns, so they are
  right-aligned and coloured green or red.

`view.ui` also has its own `Theme`, `LabeledField`, `PrimaryButton` and a `DemoScreen` from the
shared UI kit. No screen uses them; new screens should use `view.Theme` instead.

## Behaviour

- Run anything slow (network or database) in a `SwingWorker`, never on the UI thread. `LoginView`
  and `TradeTicketView` show the pattern.
- Disable a submit button while its request is running, so it can't be sent twice.
- Screens only call controllers and read view models. No business logic in `view/`.
