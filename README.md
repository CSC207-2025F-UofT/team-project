# QuercusPro

QuercusPro is a desktop planner for University of Toronto students. It keeps course deadlines, personal events, assignment marks, and grade calculations together in one Swing application. Students can enter events, import assessment dates from a syllabus or Quercus, and search for deadlines by title, course, or category.

The project does not include a campus map. The current deliverable focuses on calendar and grade workflows.

## What students can do

- Add, edit, delete, categorize, and complete academic or personal events.
- View events in a monthly calendar and a table, and filter by course or category.
- Import assignments and weights from plain text, CSV-style lines, a bundled offline sample, or Quercus.
- See a course grade breakdown and calculate a running or predicted grade, including the average needed on remaining work to reach a target.
- Search with ranked title, course-code, and category suggestions; selecting a suggestion filters the calendar and table to that event.

### MVP

The working MVP is an interactive monthly calendar and event table. A student can create an event, choose its course and categories, optionally add grade information, and then find it in both views. Events can be edited, deleted, completed, filtered, and saved for the next launch. The grade area displays stored assessments and calculates course averages.

## User stories and provisional ownership

The leads below are inferred from Git author history and feature commits, not confirmed team assignments. Team members should verify the names and ownership before presenting.

| User story | Provisional lead | Evidence used |
|---|---|---|
| Import assessment names, due dates, and weights from a syllabus. | Ali Mallick | Parser, source strategies, and import flow commits |
| Mark an assignment complete. | Ayushman Gupta | Event completion and persistence work; confirm the new UI ownership |
| Categorize academic and personal events, including marked status. | Ali Mallick | Event category and event workflow commits |
| Filter events by course/category and find events with search. | Ali Mallick | Filter, calendar integration, and prefix search commits |
| See a running course grade and assessment breakdown. | Lucas Ye | Grade table and calculator history |
| Try hypothetical marks and see what is needed for a target. | Lucas Ye | Grade calculator history and target-grade support |

The repository also records work by Judy F. and Anita Navid. The current Git history does not reliably map every contribution to a story, so the team should confirm how to describe each member’s contribution. Presentation notes reserve a speaking turn for each of the five names found in the repository and team materials.

## API use

Quercus is U of T’s Canvas LMS. When the user chooses Quercus as an import source, `HttpCanvasAssignmentApi` makes authenticated `GET` requests to:

- `https://q.utoronto.ca/api/v1/courses/{courseId}/assignment_groups?include[]=assignments&per_page=100`
- `https://q.utoronto.ca/api/v1/courses/{courseId}/assignments?per_page=100`

The first response supplies assignment-group weights and included assignment data; the assignments response supplies due dates and points. `QuercusSyllabusSource` adapts the API response into the same text-row format used by the syllabus parser. This fits the product because students already have their course and assignment information in Quercus, while the app can keep a local calendar and grade view.

Set `QUERCUS_API_KEY` in the environment before launching to enable this source. No token is stored in the repository. Without a token or network access, choose the bundled sample syllabus in the import dialog. The API client currently fetches the first 100 items for each endpoint; pagination beyond that is not implemented.

## Import and search behavior

Syllabus import supports a bundled plain-text sample and user-selected text/CSV-style files. The parser recognizes common ISO, slash, and month-name dates and percentage weights. It previews parsed rows before confirmation; rows can be selected and corrected. Duplicate course/name/date rows are skipped. **PDF text extraction is not implemented.**

Search sanitizes text to lowercase letters, digits, and spaces. Suggestions are ranked with a simple weight: incomplete events receive 2 and completed events receive 1, then earlier dates and titles break ties. The compressed prefix tree is built from the stored events on startup and rebuilt after event changes. Each indexed path includes the event ID; the current implementation rebuilds the trees after a change instead of removing a broad shared prefix, so similar event titles remain indexed.

## Persistence

Courses and events are stored in SQLite. Event rows include the name, ISO date, completion state, course ID, and optional grade weight, total, and earned marks. The schema is initialized safely at launch and the DAOs load saved rows to rebuild the workspace and search index.

The regular app database is `~/.quercuspro/quercuspro.db`. The presentation launcher uses a separate `~/.quercuspro-demo/quercuspro-demo.db`, so demo setup does not modify a student’s regular database. The demo loader inserts one CSC207 course, three academic events, and one personal event only when the demo event table is empty; subsequent launches retain the demo edits.

## Architecture

The application follows Clean Architecture. Source dependencies point inward; use cases depend on ports, and framework code provides SQLite, HTTP, Swing, and file implementations.

```mermaid
flowchart LR
    View[frameworks_and_drivers.view<br/>Swing views] --> Adapters[interface_adapters<br/>controllers, presenters, view models]
    Adapters --> UseCases[use_cases<br/>interactors and ports]
    UseCases --> Entities[entities<br/>Event, Course, GradeInfo]
    Data[frameworks_and_drivers.data_access<br/>SQLite, Canvas, file sources] -. implements ports .-> UseCases
    App[app<br/>Main and wiring] --> View
    App --> Adapters
    App --> Data
```

**Dependency Rule audit:** no imports from `entities` or `use_cases` into Swing, adapters, SQL, or HTTP were found by the Phase 6 import audit. Framework adapters implement use-case ports such as `ImportSyllabusDataAccessInterface` and `SearchEventsDataAccessInterface`.

## Design and extensibility

- **Strategy:** `SimplePrefixTree` and `CompressedPrefixTree` implement the same `Autocompleter` contract. Syllabus inputs use the `SyllabusSource` strategy with file, sample, and Quercus implementations.
- **Factory:** `PrefixTreeFactory` chooses the configured tree. `SyllabusSourceFactory` selects the user’s import source.
- **Adapter:** `QuercusSyllabusSource` and `HttpCanvasAssignmentApi` adapt Canvas responses to parser input; `SqliteCalendarDataAccessAdapter` maps DAOs to use-case ports.
- **Observer:** `CalendarViewModel` notifies its listeners when presenters update shared screen state. The search index is rebuilt from the data source after mutations.
- **Composite structure:** `AbstractPrefixTree` stores nodes containing child nodes and leaves. The compressed implementation merges one-child internal paths.

**SOLID examples:** `ImportSyllabusInteractor` and `SyllabusParser` each have a focused responsibility (SRP). `SearchEventsInteractor` depends on its data access interface and `Autocompleter` abstraction rather than SQLite or a concrete tree (DIP). To add another syllabus source, implement `SyllabusSource` and register it in `SyllabusSourceFactory`; the parser and import interactor remain unchanged (an OCP extension point).

## Code quality and collaboration

- Tests mirror production packages under `src/test/java`; they cover entity validation, SQLite round trips, event use cases, import parsing/API adaptation, grades, mark-complete, and both prefix-tree implementations.
- `mvn verify` runs JUnit and the project Checkstyle configuration (`config/checkstyle/checkstyle.xml`). The Phase 6 run passed 43 tests with zero Checkstyle violations; the demo-loader test was added afterward and passed on its own. A final full run is recorded in the release notes from the current branch.
- `.github/workflows/ci.yml` runs `mvn --batch-mode verify` on pushes and pull requests.
- The repository history includes pull request #9, `fix/event-ungraded-setters`, which made invalid graded-field changes on ungraded events fail clearly. Reviewers should continue using short feature branches and pull requests for changes.

## Build, run, and test

Use Java 26 and Maven. In IntelliJ, import the project as a Maven project and run `app.Main`. Leave program arguments empty for the regular database; pass `--demo` for the isolated pre-seeded presentation database. To build and verify from a terminal:

```text
mvn clean verify
```

The application requires a graphical desktop environment. Quercus API import additionally requires network access and `QUERCUS_API_KEY`; the bundled sample works offline. The demo syllabus fixture is [`src/main/resources/sample-syllabus.txt`](src/main/resources/sample-syllabus.txt).

## Code provenance

The prefix-tree design is adapted from my own CSC148 Assignment 2 work, ported from Python to Java and rewritten for this project. The Java implementation uses the assignment’s stated semantics; no CSC148 data files or handout text are included.

## Screenshots

Current screenshots should be captured from the running application and saved under [`docs/screenshots/`](docs/screenshots/README.md). The repository does not yet contain presentation screenshots; the screenshot checklist identifies the requested captures.
