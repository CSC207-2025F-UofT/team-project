# Paper Trading App

[![CI](https://github.com/EfrenMedina/team-project/actions/workflows/ci.yml/badge.svg)](https://github.com/EfrenMedina/team-project/actions/workflows/ci.yml)

A desktop app for practising stock trading with simulated money. You sign up with $100,000.00,
look up real stocks, buy and sell shares, and track your portfolio and profit or loss. Every
movement of cash is recorded in a double-entry ledger, so every balance can be explained.

Built in Java 17 with Swing (FlatLaf), SQLite and Maven, following Clean Architecture. CSC207 team
project.

![Login screen](docs/screenshots/01-login.png)

## Quick start

You need JDK 17 and Maven 3.9 or newer.

```bash
git clone https://github.com/EfrenMedina/team-project.git
```

```bash
cd team-project
```

```bash
mvn compile exec:java
```

The app opens on the login screen. Click **Sign up**, pick a username and password, and you're in.
It starts in fake data mode, so it needs no API keys and no setup.

In IntelliJ, run `app.Main` instead. To build and run every test and check:

```bash
mvn clean verify
```

## Features

| User story | Feature | Owner | Status |
|---|---|---|---|
| US-01 | Sign up | Efren Medina Arias | Done |
| US-02 | Log in and log out | Efren Medina Arias | Done |
| US-03 | Search stocks | Lifeable | In review |
| US-04 | Stock details and chart | Andrei Mazin | Screen built, not yet in the app window |
| US-05 | Buy shares, with no double-buys | Efren Medina Arias | Done |
| US-06 | Sell shares | Abdulhadi Alnowailaty | To do |
| US-07 | Portfolio and profit/loss | Abdulhadi Alnowailaty | To do |
| US-08 | Trade history | Abdulhadi Alnowailaty | Done |
| US-09 | Watchlist | Lifeable | To do |
| US-12 | Realized gains report | Abdulhadi Alnowailaty | To do |

Screens that aren't built yet show a placeholder that names their user story and wireframe.
Planning and tickets are on the team's Jira board (project `SCRUM`).

**Dropped from scope:** limit orders (US-10), the account statement (US-11), stop-loss orders
(US-13), the performance chart (US-14), price refresh every 60 seconds, offline demo mode and the
randomized money tests. Their user story numbers are not reused.

| Dashboard | Buy | Trade history |
|---|---|---|
| ![Dashboard](docs/screenshots/02-dashboard.png) | ![Order filled](docs/screenshots/05-buy.png) | ![Trade history](docs/screenshots/08-trade-history.png) |

The Stock detail screen, shown on its own because it isn't in the app window yet:

![Stock detail screen showing Apple's price, 1M chart and key stats](docs/screenshots/04-stock-detail.png)

## Accessibility

Every screen can be used without a mouse, and no information is shown by colour alone: gains
and losses always have a + or − sign, and errors are written out. All text is at least 13 pt
and every text colour has at least 4.5:1 contrast with its background.
[`AccessibilityTest`](src/test/java/app/AccessibilityTest.java) checks the text sizes, contrast
and control names on every screen.

### Keyboard

| Keys | What they do |
|---|---|
| Tab, Shift+Tab | Move between controls. A screen opens on its own first control, then the sidebar comes after its last one |
| Enter | Log in, sign up, search, buy or sell, apply the Trade history filters, open the selected holding in Portfolio |
| Arrow keys | Switch between Buy and Sell, change the chart range, move between table rows |
| Delete or Backspace | Remove the selected stock from the watchlist |
| Shift+F10, or the menu key | Open the selected watchlist stock's menu |
| Esc | Close a menu or message |
| Ctrl+1 to Ctrl+5 (⌘ on a Mac) | Open Dashboard, Search, Portfolio, History, Realized gains |
| Ctrl+T (⌘T on a Mac) | Open a new, empty trade ticket on the Buy side |

### Checklist

✅ done, — doesn't apply to the screen.

| Screen | Usable without a mouse | Sensible Tab order | Enter submits | Every control named | Text 13 pt or more | Not colour alone |
|---|---|---|---|---|---|---|
| Login and sign up | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Dashboard | ✅ | ✅ | — | ✅ | ✅ | ✅ |
| Search | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Stock detail | ✅ | ✅ | — | ✅ | ✅ | ✅ |
| Trade ticket | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Portfolio | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Trade history | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Realized gains | ✅ | ✅ | — | ✅ | ✅ | ✅ |

The names are checked by `AccessibilityTest`; the app hasn't been tried with a screen reader.

## Fake and real data

`data.mode` picks where the app keeps its data:

| Mode | Users and trades | Stock prices |
|---|---|---|
| `fake` (default) | In memory, gone when the app closes | Recorded data for AAPL, MSFT, GOOGL, AMZN and NVDA |
| `real` | SQLite, in `data/papertrade.db` | Live, from Finnhub and Twelve Data |

The window title says "(fake data)" in fake mode.

To use real mode, copy [`config.example.properties`](config.example.properties) to
`config.properties` in the project root and fill it in. `config.properties` is git-ignored, so your
keys are never committed. Free keys come from [finnhub.io](https://finnhub.io/register) and
[twelvedata.com](https://twelvedata.com/pricing).

```properties
data.mode=real
finnhub.api.key=YOUR_KEY
twelvedata.api.key=YOUR_KEY
```

The `FINNHUB_API_KEY` and `TWELVEDATA_API_KEY` environment variables override the keys in the file.
Real mode needs both keys; without them it uses the recorded stock data and says so when it starts.

To switch for one run without editing the file, pass `-Ddata.mode=real` or `-Ddata.mode=fake`. The
command line wins over the file:

```bash
mvn compile exec:java -Ddata.mode=real
```

The database is created on the first real-mode run from
[`src/main/resources/schema.sql`](src/main/resources/schema.sql). Delete `data/papertrade.db` to
start again. If the app says the database "was made by a different version of the app", the tables
changed since it was created: delete the file. After changing an existing table yourself, raise
`SqliteDatabase.SCHEMA_VERSION` so old files are refused with that message.

## APIs

| API | Used for |
|---|---|
| [Finnhub](https://finnhub.io/docs/api) | Quotes, symbol search, company profile |
| [Twelve Data](https://twelvedata.com/docs) | Daily price history for charts, and fallback quotes |

Both work on their free plans. Finnhub allows 60 requests a minute and Twelve Data 8 a minute, so
daily history is cached and fetched at most once a day. Use cases reach both through
`usecase.shared.StockDataGateway`: `RealStockDataGateway` in real mode, and `FakeStockDataGateway`
in fake mode and in tests.
[`docs/stock-data.md`](docs/stock-data.md) has the test results, rate limits, fallbacks, and how to
re-record the fake's data.

## Project structure

```text
src/main/java/
  entity/            Business objects: User, Account, Order, Trade, Money, the ledger
  usecase/           One package per use case (signup, login, buy, ...) and usecase/shared
  interfaceadapter/  Controllers, presenters, states and view models
  dataaccess/        In-memory and SQLite DAOs, the stock data gateways
  view/              Swing screens; view/ui has shared table and formatting helpers
  app/               Main, AppBuilder (wires everything together) and AppConfig
src/main/resources/  schema.sql and the recorded stock data
src/test/java/       Tests, in the same packages, plus architecture/ArchitectureTest
docs/                Wireframes, screenshots and the guides listed below
spike/               MarketDataSpike, which tests the APIs and records the fake's data
```

Each use case follows the same pattern: `InputBoundary`, `InputData`, `Interactor`,
`OutputBoundary`, `OutputData` and `DataAccessInterface` in `usecase/<name>/`, and `Controller`,
`Presenter`, `State` and `ViewModel` in `interfaceadapter/<name>/`.

## Contributing and testing

### How we work

- Every change goes through a pull request into `main`, with one approval and a passing build.
- Branch names start with the Jira key, e.g. `SCRUM-19-ledger-entities`, so they link to the ticket.
- Package names have no underscores, because Google Checkstyle rejects them. Interfaces shared by
  several use cases (such as `StockDataGateway`) go in `usecase.shared`.
- Money is stored as integer cents; never use `double` or `REAL` for money. Every movement of cash
  is a journal entry; [`docs/ledger.md`](docs/ledger.md) explains debits, credits and the ledger
  classes.

### Adding a screen or use case

`app/AppBuilder` has one `addXView()` method per screen and one `addXUseCase()` method per use case.
Change only your own methods:

1. Replace the `PlaceholderView` in your `addXView()` with your real view. Screen names are in
   `interfaceadapter/ViewNames`.
2. Add `addXUseCase()`, which creates the interactor, presenter and controller and gives the
   controller to the view. Call it from `app/Main` after the views.
3. If your use case needs a new data access interface, add a field for it in `AppBuilder` and set it
   in both branches of the constructor, which picks the in-memory or SQLite DAO from the data mode.

[`docs/ui-guide.md`](docs/ui-guide.md) says which theme and helpers to use, so every screen looks
the same.

### Architecture rules

[`ArchitectureTest`](src/test/java/architecture/ArchitectureTest.java) checks these on every build,
so breaking one fails `mvn clean verify` and CI. The failure names each class and the dependency
that broke the rule. Only production code is checked; tests may use anything.

| Rule | Allowed | Not allowed |
|---|---|---|
| `entity` only uses Java | `entity`, `java.*` | everything else, including `usecase` |
| `usecase` only uses entities and Java | `usecase`, `entity`, `java.*` | `interfaceadapter`, `dataaccess`, `view`, libraries |
| Neither `entity` nor `usecase` touches the UI, network, JSON, database or files | | Swing, AWT, OkHttp, `java.net`, org.json, `java.sql`, `java.io`, `java.nio.file` |
| `view` never uses `dataaccess` | | any `dataaccess` class (screens go through controllers and use cases) |

If a feature needs something a rule forbids, put that code in an outer layer behind an interface
the use case owns (like `StockDataGateway`), rather than changing the rule.

### Testing

- `mvn clean verify` runs the JUnit 5 tests, the architecture rules, the coverage report
  (`target/site/jacoco/index.html`) and Checkstyle (`target/checkstyle-result.xml`). CI runs the
  same command on every pull request and uploads both reports.
- Copy the pattern in [`ExampleInteractorTest`](src/test/java/app/ExampleInteractorTest.java) when
  testing a use case:
  - an **in-memory DAO** instead of SQLite, so tests are fast and need no files;
  - a **fake presenter** that records what the interactor sent, so tests check output data, not the
    UI;
  - a **fixed `Clock`**, so time-based logic gives the same result every run.
- Model actions as types (records and enums, e.g. `OrderSide.BUY`), never as strings that need
  parsing.
- Name tests after behaviour: `action_condition_expectedResult`, e.g.
  `placeOrder_zeroQuantity_presentsErrorAndSavesNothing`.
- Test the success path and each failure path of every interactor.
- Never call the real stock APIs in tests; use `FakeStockDataGateway`.

## More docs

- [`docs/wireframes/`](docs/wireframes/): a design for every screen, with the navigation map,
  user stories and owners.
- [`docs/ui-guide.md`](docs/ui-guide.md): theme, shared helpers and how screens behave.
- [`docs/stock-data.md`](docs/stock-data.md): the APIs, rate limits, fallbacks and the fake
  gateway.
- [`docs/ledger.md`](docs/ledger.md): the double-entry ledger, with a worked example.
- [`TeamContract.md`](TeamContract.md): how the team works together.
