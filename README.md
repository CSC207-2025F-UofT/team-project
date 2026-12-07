# DataViz (Data Visualizer)

## Team Information

| Member | GitHub |
|--------|--------|
| Rex (Sheng-Chieh) Huang | [@sc-1101-rex](https://github.com/sc-1101-rex) |
| Shaorui Wu | [@ShaoruiWu](https://github.com/ShaoruiWu) |
| Shuhan Yuan | [@Shuhan6017](https://github.com/Shuhan6017) |
| Alexander Abesteh | [@alexanderabesteh](https://github.com/alexanderabesteh) |

Team contract: [TeamContract.md](TeamContract.md)

---

## Project Domain

**Domain:** Education / Data Analysis

DataViz is a Java Swing desktop app for students working with lab data. A student imports a `.csv` file of
numeric measurements, and the app plots it as a scatter plot. The student can filter, sort or log-transform
the data; choose a colour and marker shape for each category; and save the cleaned data and the chart as a
CSV, JPG or PDF file. Students doing the same experiment can join a shared *room* by entering a room code.
The app then draws the class's average trend line over their own data, so each student can see how their
results compare with their peers'.

### Specification

A **student** imports a **dataset** from a CSV file. The dataset is a **data table** with named
**columns** and rows of numbers. The student's current version of the data is the **working set**.
The student applies **operations** to the working set: a **threshold filter** keeps the rows where a
column satisfies a **comparison** with a value, a **sort** orders the rows by a column, and a
**log transform** replaces a column with its natural log. The app **plots** two columns as a scatter plot.
If the student picks a **category column**, each **category** is drawn with its own **style**, a colour and a
**marker shape**. The student **exports** the data and chart to a file. The student can also **join** a
**room** with a **room code**. The app then uploads a **trend line** fitted to the student's data and
draws the room's average trend line on the chart.

---

## User Stories

1. **Filter (Alexander):** As a user, I want to filter my imported dataset based on specific conditions so that I can focus on relevant subsets of data during my analysis. → *Use Case 4*
2. **Visualize and customize (Shuhan):** As a user, I want to see my imported data as a scatter plot, with a colour and shape I choose for each category, so that I can tell groups apart at a glance. → *Use Case 2*
3. **Compare with peers (Rex):** As a user, I want to compare my experimental dataset with my peers who are in the same class and doing the same experiment, so that I know how my data deviates or relates to that of my peers. → *Use Case 5*
4. **Export (Shaorui):** As a user, I want to save my cleaned dataset and charts as CSV, JPG or PDF so I can reference them later. → *Use Case 3*

*Use Case 1 (Import CSV) supports all four stories: every other use case needs imported data.*

---

## Use Cases

The use case numbers below match the numbers used in our branch names, issues and pull requests.

### Use Case 1: Import CSV Data

**Lead:** Rex Huang

**Primary Actor:** A user importing their data.

**Preconditions:**
- The file is a `.csv` file.
- The file has one header row of column names, followed by rows that contain only numbers (our convention).
- Every row has one value for each column.

**Trigger:** The user selects *Choose File* on the welcome screen.

**Success Outcome:** The data is stored as the current working set and is shown as a scatter plot.

**Main Success Scenario:**
1. The user selects *Choose File* and picks a file with the file chooser.
2. The user selects *Visualize!*.
3. The system checks that the file is a `.csv` file.
4. The system reads the header row as the column names and reads each following row as numbers.
5. The system stores the data as the working set.
6. The system switches to the graph screen, which plots the data automatically (Use Case 2).

**Extensions:**

**3a.** The file is not a `.csv` file.
   1. The system notifies the user: "File is not of type .csv."

**4a.** The file cannot be read, has no header row, contains a non-numeric value, or has a row with the wrong number of values.
   1. The system notifies the user: "Failed to load contents from .csv."

---

### Use Case 2: Data Visualization and Customization

**Lead:** Shuhan Yuan

**Primary Actor:** A user analysing an imported dataset.

**Preconditions:**
- A dataset has been imported.
- The dataset has at least two numeric columns.
- For customization, the dataset has a column whose values identify categories (e.g. `group` = 1, 2).

**Trigger:** The user imports a file, or selects *Compile* on the graph screen.

**Success Outcome:** The data is shown as a scatter plot, with each category drawn in the colour and shape the user chose.

**Main Success Scenario:**
1. The system displays a scatter plot of the first two columns of the dataset.
2. The user optionally chooses the X column, Y column and a *Colour by* column, and selects *Compile*.
3. The system validates the columns and plots the Y column against the X column.
4. The user selects *Customize colours*.
5. The user selects a category column; the system lists the category values found in the data.
6. For each category, the user chooses a colour and a shape and selects *Add category*.
7. The user selects *Apply*; the system saves the styles and returns to the graph.
8. The system redraws the scatter plot with each category in its chosen colour and shape, with a legend.

**Extensions:**

**1a.** No dataset is loaded.
   1. The system shows "No dataset loaded. Import a CSV file first."

**1b.** The dataset has fewer than two columns or no rows.
   1. The system shows an error message and does not plot.

**3a.** A chosen column does not exist.
   1. The system shows an error message and keeps the previous chart.

**5a.** No column has 12 or fewer distinct values.
   1. The system shows that no column can be used as categories.

**7a.** No category has been added.
   1. The system shows an error message and nothing is saved.

**8a.** A category has no chosen style.
   1. The system draws it in the chart's default colour and shape.

**Alternative:** The user may select *Back to graph* at any time to return without applying changes.

---

### Use Case 3: Export Data and Charts

**Lead:** Shaorui Wu

**Primary Actor:** A user who has finished analysing data and wants to keep or share their work.

**Preconditions:**
- The user has imported a dataset and a chart is shown on the graph screen.

**Trigger:** The user selects *Export* on the graph screen.

**Success Outcome:** The data and/or chart is saved to the user's chosen location in the selected format, and a success message is shown.

**Main Success Scenario:**
1. The user selects *Export* on the graph screen.
2. The system opens an export window with a preview of the data in a table.
3. The user selects a format from the dropdown: `CSV_DATA` (data only), `JPG_CHART_ONLY` (chart only) or `PDF_WITH_CHART` (data and chart).
4. The user optionally leaves *Open file after export* checked (it is checked by default).
5. The user selects *Export* and picks a location and file name with the file chooser.
6. The system adds the correct file extension if it is missing.
7. The system validates the file path and checks that the data and/or chart needed for the format are present.
8. The system writes the file. JPG and PDF files get a "DataViz" watermark.
9. The system shows "Export successful!".
10. If *Open file after export* is checked, the system opens the file in the computer's default application.

**Extensions:**

**2a.** No data has been loaded.
   1. The system shows "No data loaded yet! Please import data first" when the user selects *Export*.

**5a.** The user cancels the file chooser.
   1. The system cancels the export without showing an error.

**7a.** The file path is empty.
   1. The system shows "Export failed: File path cannot be empty."

**7b.** The format is CSV or PDF but the dataset is empty.
   1. The system shows "Export failed: No data to export."

**7c.** The format is JPG or PDF but there is no chart.
   1. The system shows "Export failed: No chart image to export."

**8a.** The file cannot be written (for example, no permission to write to the folder).
   1. The system shows "Export failed:" followed by the reason.

**10a.** The file was saved but cannot be opened automatically.
   1. The system shows a warning that the export succeeded but the file could not be opened.

---

### Use Case 4: Filter and Transform Data

**Lead:** Alexander Abesteh

**Primary Actor:** A user who wants to focus on part of an imported dataset.

**Preconditions:**
- A dataset has been imported.

**Trigger:** The user selects *Filter data* on the graph screen.

**Success Outcome:** The working set contains only the rows the user kept (or the rows sorted, or a column log-transformed), and the graph uses the updated data.

**Main Success Scenario:**
1. The user selects *Filter data*.
2. The system shows the current data in a table, with the number of rows.
3. The user chooses an operation: *Threshold filter*, *Sort* or *Log transform*.
4. The user chooses a column and enters the operation's settings:
   - *Threshold filter:* a comparison (`>`, `>=`, `<`, `<=`, `==`, `!=`) and a number.
   - *Sort:* ascending or descending.
   - *Log transform:* no settings.
5. The user selects *Apply*.
6. The system validates the settings and applies the operation to the working set.
7. The system shows the updated table and the message "Operation applied: N rows."
8. The user selects *Back to graph*, and the system plots the updated data (Use Case 2).

Operations change the working set in memory, never the CSV file on disk. Operations build on each other;
to start over, the user imports the file again.

**Extensions:**

**2a.** No dataset is loaded.
   1. The system shows "No dataset loaded. Import a CSV file first."

**6a.** The comparison value is empty or not a number.
   1. The system shows an error message (e.g. "'abc' is not a valid number.") and the working set is unchanged.

**6b.** *Log transform* is applied to a column that contains zero or a negative value.
   1. The system shows an error message naming the value, and the working set is unchanged.

**6c.** No rows satisfy the threshold filter.
   1. The system shows an empty table and the message "No matching records found."

---

### Use Case 5: Collaborative Room Trend Line

**Lead:** Rex Huang

**Primary Actor:** A user in a class where everyone is doing the same experiment.

**Preconditions:**
- The user has imported data (Use Case 1) and a chart is shown.
- The computer is connected to the internet.

**Trigger:** The user enters a room code and selects *Join Room*, *Sync Room* or *Leave Room* on the graph screen.

**Success Outcome:** The room's up-to-date average trend line is drawn on the chart (or removed, after leaving).

**Main Success Scenario (Join Room):**
1. The user enters a room code and selects *Join Room*.
2. The system checks the room code: it must start with a lowercase letter and contain only lowercase letters and numbers.
3. The system checks that data has been imported and is not empty.
4. The system fetches the room's current data from Firebase.
5. The system fits a least-squares trend line to the user's data, using the current X and Y columns.
6. The system computes the room's new average trend line, including the user's line.
7. The system uploads the room's new trend line and the user's own trend line to Firebase.
8. The system draws the room's trend line on the chart. The button changes to *Sync Room* and *Leave Room* appears.

**Alternative: Sync Room.** The user selects *Sync Room*. The system validates the room code (step 2), fetches the room's latest trend line from Firebase and redraws it.

**Alternative: Leave Room.** The user selects *Leave Room*. The system deletes the user's trend line from the room, recomputes the room's average from the remaining members and uploads it (or deletes the room if nobody is left), and removes the trend line from the chart.

**Extensions:**

**2a.** The room code is invalid.
   1. The system shows "Invalid Room Code: Room codes must start with a lowercase letter and only contain lowercase letters and numbers!"

**3a.** No data has been imported, or the data is empty.
   1. The system tells the user to import a CSV file first. (Users normally cannot reach this, since the graph screen is only shown after an import.)

---

## Minimum Viable Product (MVP)

| Use Case | Lead |
|----------|------|
| Use Case 1: Import CSV Data (required by all other use cases) | Rex Huang |
| Use Case 2: Data Visualization and Customization | Shuhan Yuan |
| Use Case 3: Export Data and Charts | Shaorui Wu |
| Use Case 4: Filter and Transform Data | Alexander Abesteh |
| Use Case 5: Collaborative Room Trend Line | Rex Huang |

All five use cases are implemented.

---

## Entities

All entities are in `src/main/java/data_visualizer_app/entity`.

### Shared data (used by every use case)

**`DataTable`**: an immutable table of numbers with named columns.
- Instance variables: `columnNames: List<String>`, `rows: List<List<Double>>`
- Methods: `getColumnNames()`, `getRows()`, `getRowCount()`, `isEmpty()`, `indexOf(String columnName)` (throws `InvalidOperationException` if the column does not exist), `equals()`, `hashCode()`, `toString()`
- The constructor rejects a row that does not have one value per column.

**`WorkingSet`**: the data the user is currently working on. Operations never change a `DataTable`; the working set swaps in the new table they return.
- Instance variables: `data: DataTable`
- Methods: `getData()`, `setData(DataTable data)`

**`Dataset`**: an imported dataset that never changes. It is only used in tests so far; it is meant to keep the original import so a *reset filters* feature can be added.
- Instance variables: `name: String`, `data: DataTable`
- Methods: `getName()`, `getData()`

**`InvalidOperationException`** (extends `RuntimeException`): thrown when an operation cannot be applied; its message is shown to the user.

### Operations (Use Case 4)

**`DataOperation`** (interface): `apply(DataTable input): DataTable` returns a new table and never changes the input.

**`ThresholdFilterOperation`** implements `DataOperation`: keeps the rows where the column satisfies the comparison.
- Instance variables: `column: String`, `operator: ComparisonOperator`, `value: double`

**`SortOperation`** implements `DataOperation`: sorts the rows by a column.
- Instance variables: `column: String`, `direction: SortDirection`

**`LogTransformOperation`** implements `DataOperation`: replaces each value in a column with its natural log; rejects values ≤ 0.
- Instance variables: `column: String`

**`ComparisonOperator`** (enum): `GREATER_THAN (>)`, `GREATER_THAN_OR_EQUAL (>=)`, `LESS_THAN (<)`, `LESS_THAN_OR_EQUAL (<=)`, `EQUAL (==)`, `NOT_EQUAL (!=)`
- Instance variables: `symbol: String`
- Methods: `getSymbol()`, `test(double left, double right)`, `static fromSymbol(String symbol)`

**`SortDirection`** (enum): `ASCENDING`, `DESCENDING`

### Styles (Use Case 2)

**`StyleMapping`**: the colours and shapes chosen for the categories of one column.
- Instance variables: `columnName: String`, `stylesByCategory: Map<String, CategoryStyle>`
- Methods: `addStyle(CategoryStyle style)`, `getColumnName()`, `getStyle(String category)`, `getStyles()`

**`CategoryStyle`**: the colour and shape of one category.
- Instance variables: `category: String`, `colourHex: String` (`#RRGGBB`), `shape: MarkerShape`
- Methods: `getCategory()`, `getColourHex()`, `getShape()`
- The constructor rejects a blank category, an invalid colour or a missing shape.

**`MarkerShape`** (enum): `CIRCLE`, `SQUARE`, `TRIANGLE`, `DIAMOND`

**`CategoryLabel`**: turns a category value from the data into the label shown to the user (e.g. `2.0` becomes `2`), so the graph and the customization screen always match.
- Methods: `static of(double value): String`

### Entity diagram

```mermaid
classDiagram
    WorkingSet --> DataTable
    Dataset --> DataTable
    DataOperation ..> DataTable : apply
    DataOperation <|.. ThresholdFilterOperation
    DataOperation <|.. SortOperation
    DataOperation <|.. LogTransformOperation
    ThresholdFilterOperation --> ComparisonOperator
    SortOperation --> SortDirection
    StyleMapping "1" --> "*" CategoryStyle
    CategoryStyle --> MarkerShape
    <<interface>> DataOperation
    <<enumeration>> ComparisonOperator
    <<enumeration>> SortDirection
    <<enumeration>> MarkerShape
```

---

## API Usage

### Firebase Realtime Database (REST API)

**Documentation:** [Firebase Realtime Database REST API reference](https://firebase.google.com/docs/reference/rest/database) and [getting started with the REST API](https://firebase.google.com/docs/database/rest/start)

**Status:** ✅ Successfully called. Joining, syncing and leaving rooms has been tested end to end against our database, and `RoomInteractorTest` calls the real database.

**How it is used (Use Case 5):**
- The database stores one entry per room: `rooms/<roomCode>/coefficients` holds the room's average trend line, and `rooms/<roomCode>/groups/<clientId>` holds each member's own trend line.
- **Join Room:** `GET` the room, compute the new average, then `PUT` the new average and the user's own trend line.
- **Sync Room:** `GET` the room's current average trend line.
- **Leave Room:** `DELETE` the user's own trend line, recompute the average from the remaining members and `PUT` it (or `DELETE` the room if it is empty).
- Requests use Java's built-in `java.net.http.HttpClient`; JSON is read and written with `org.json`.

### Libraries

These are Java libraries, not web APIs; they are listed here for completeness.
- [JFreeChart](https://www.jfree.org/jfreechart/) 1.5.4: draws the scatter plots and trend lines.
- [OpenPDF](https://github.com/LibrePDF/OpenPDF) 1.3.30: writes PDF exports.
- [org.json](https://github.com/stleary/JSON-java): parses and builds JSON for Firebase.
- [JUnit 5](https://junit.org/junit5/): unit tests.

### Data persistence

- Room data is stored in Firebase, so it is shared across users and devices and stays after the app closes.
- Users save their data and charts to CSV, JPG and PDF files (Use Case 3).

---

## Design

### Clean Architecture layers

| Layer | Package | Contents |
|-------|---------|----------|
| Entities | `entity`, `entity.operation` | Business objects and rules (`DataTable`, `WorkingSet`, operations, styles) |
| Use cases | `use_case.<use case>` | Interactors, input/output boundaries, input/output data, data access interfaces |
| Interface adapters | `interface_adapter.<use case>` | Controllers, presenters, view models and states |
| Frameworks and drivers | `view`, `data_access` | Swing views, in-memory stores, file export, Firebase access |
| Setup | `AppBuilder`, `FilterViewBuilder`, `Main` | Create every object and connect the layers |

### Design patterns

- **Builder:** `AppBuilder` and `FilterViewBuilder` build the app step by step and connect each use case's controller, interactor, presenter and data access object.
- **Factory:** `DataOperationFactory` / `DefaultDataOperationFactory` turn a filter request into the right `DataOperation`. Adding an operation does not change the interactor.
- **Strategy:** each `DataOperation` (threshold filter, sort, log transform) is a separate strategy behind one interface. On the screen, each `OperationPanel` provides the inputs for one operation.
- **Observer:** each view model keeps a list of listeners (the views) and notifies them when its state changes; `ViewManagerModel` notifies `ViewManager` to switch screens.
- **Adapter:** `DataTableAdapter` adapts the export data to Swing's `TableModel` for the export preview.
- **Dependency injection:** every interactor receives its data access interfaces and presenter through its constructor, so tests can pass in fakes.

---

## How to Run

**Requirements:** Java 11 or newer, and Maven (IntelliJ IDEA includes Maven). Use Case 5 needs an internet connection.

**In IntelliJ IDEA:**
1. Open the `team-project-207` folder as a Maven project and let IntelliJ download the dependencies.
2. Run `src/main/java/data_visualizer_app/Main.java`.

**From the command line:**
```bash
mvn compile exec:java -Dexec.mainClass=data_visualizer_app.Main
```

**Run the tests:**
```bash
mvn test
```

**Sample data:** `src/main/resources` has sample files. `fake_data.csv` has two columns; `fake_data_2.csv` to
`fake_data_5.csv` also have a category column (e.g. `gender`, `section`) to use with *Colour by* and
*Customize colours*.

**CSV format:** the first row is the column names; every other row has only numbers, one per column, for example:
```
force_N,extension_cm
0.49,2.1
0.98,3.8
```

---

## Future Improvements

- **Reset filters:** keep the original import (the `Dataset` entity) so the user can undo all operations without importing the file again.
- **Save styles:** chosen colours and shapes are kept in memory only and are lost when the app closes; they could be saved to a file.
- **Curved trend lines:** trend lines are stored as a list of polynomial coefficients, so the room could support curves as well as straight lines.
- **More import sources:** load data from a URL or from a shared room, not only from a local CSV file.
