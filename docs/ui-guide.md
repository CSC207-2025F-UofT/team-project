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

## Accessibility

Each screen must work without a mouse and be readable for everyone (SCRUM-48). The README has
the keyboard shortcuts and the checklist per screen. `app.AccessibilityTest` fails if a new
screen breaks the first three rules below.

- No text under 13 pt. All the `Theme` label styles are at least 13, and `Theme.install()`
  raises the default font to 13 if the system's is smaller; don't pass a smaller size.
- Give every control a name a screen reader can read. A button's text counts. For a field, link
  its caption with `caption.setLabelFor(field)`; otherwise call
  `getAccessibleContext().setAccessibleName(...)`.
- Use the `Theme` text colours, which all have at least 4.5:1 contrast with the backgrounds.
- Never show information by colour alone: signs on gains and losses, words for errors.
- Make Enter submit the form, through the button (`button.doClick()`), so it does nothing while
  the button is off.
- For toggle buttons that work as one choice, call `ArrowKeyGroup.link(...)`: Swing only lets
  Tab reach the first button in a group.
- Anything done with the mouse needs a key too: a key binding, or `setComponentPopupMenu` for a
  right-click menu, which Swing also opens with Shift+F10.
